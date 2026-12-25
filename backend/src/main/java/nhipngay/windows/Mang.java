package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.OleAuto;
import com.sun.jna.platform.win32.WTypes.BSTR;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.Arrays;

/** Đang nối mạng dây, Wi-Fi hay không có mạng. Chỉ xét card mạng thật, bỏ qua mạng ảo như WARP, VPN. */
final class Mang {
    record Noi(String loai, String ten) {}

    /* vị trí các trường trong MIB_IF_ROW2 */
    private static final int CO_DONG = 1352;
    private static final int GUID = 12;
    private static final int LOAI = 1128;
    private static final int CO = 1152;
    private static final int HOAT_DONG = 1156;
    private static final int LOAI_DAY = 6;
    private static final int LOAI_WIFI = 71;

    private static final String LOP_DS_MANG = "{DCB00C01-570F-4A9B-8D69-199FDBA5723B}";
    private static final String KIEU_DS_MANG = "{DCB00000-570F-4A9B-8D69-199FDBA5723B}";

    private Mang() {}

    static Noi doc() {
        PointerByReference r = new PointerByReference();
        if (WinHeThong.Iphlpapi.GOI.GetIfTable2(r) != 0) return new Noi("khong", null);
        Pointer bang = r.getValue();
        try {
            byte[] wifi = null;
            for (int i = 0, n = bang.getInt(0); i < n; i++) {
                Pointer d = bang.share(8 + (long) i * CO_DONG);
                boolean cardThat = (d.getByte(CO) & 1) != 0;
                if (!cardThat || d.getInt(HOAT_DONG) != 1) continue;
                if (d.getInt(LOAI) == LOAI_DAY) return new Noi("day", "Mạng dây");
                if (d.getInt(LOAI) == LOAI_WIFI) wifi = d.getByteArray(GUID, 16);
            }
            return wifi == null ? new Noi("khong", null) : new Noi("wifi", tenMang(wifi));
        } finally {
            WinHeThong.Iphlpapi.GOI.FreeMibTable(bang);
        }
    }

    /** Hỏi danh sách mạng của Windows thay vì wlanapi: wlanapi đòi quyền vị trí và làm hiện biểu tượng định vị. */
    static String tenMang(byte[] card) {
        try (Com com = new Com()) {
            Pointer ds = com.lay(com.tao(LOP_DS_MANG, KIEU_DS_MANG), 9);
            while (true) {
                PointerByReference p = new PointerByReference();
                IntByReference so = new IntByReference();
                if (Com.goi(ds, 8, 1, p, so) != 0 || so.getValue() == 0) return "Wi-Fi";
                try (Memory ma = new Memory(16)) {
                    if (Com.goi(p.getValue(), 12, ma) >= 0 && Arrays.equals(ma.getByteArray(0, 16), card)) return ten(com.lay(p.getValue(), 7));
                } finally {
                    Com.goi(p.getValue(), 2);
                }
            }
        } catch (RuntimeException e) {
            return "Wi-Fi";
        }
    }

    private static String ten(Pointer mang) {
        PointerByReference chu = new PointerByReference();
        Com.phai(Com.goi(mang, 7, chu), "đọc tên mạng");
        BSTR b = new BSTR(chu.getValue());
        try {
            return b.getValue();
        } finally {
            OleAuto.INSTANCE.SysFreeString(b);
        }
    }
}
