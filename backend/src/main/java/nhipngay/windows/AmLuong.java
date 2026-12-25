package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.WTypes;
import com.sun.jna.ptr.FloatByReference;
import com.sun.jna.ptr.IntByReference;

/** Âm lượng tổng của loa đang dùng. Mỗi lần gọi đều hỏi lại loa mặc định nên đổi loa vẫn đúng. */
public final class AmLuong {
    public record Muc(int muc, boolean tatTieng, String thietBi) {}

    private static final String LOP_THIET_BI = "{BCDE0395-E52F-467C-8E3D-C4579291692E}";
    private static final String KIEU_THIET_BI = "{A95664D2-9614-4F35-A746-DE8DB63617E6}";
    private static final String KIEU_AM_LUONG = "{5CDF2C82-841E-4546-9722-0CF74078229A}";
    private static final String TEN_CARD = "{026E516E-B814-414B-83CD-856D6FEF4822}";
    private static final String DANG_LOA = "{1DA5D803-D492-4EDD-8C23-E0C0FFEE7F0E}";
    private static final int KHONG_CO = 0x80070490;

    private AmLuong() {}

    /** null khi máy không có loa nào. */
    public static Muc doc() {
        try (Com com = new Com()) {
            Pointer loa = loa(com);
            if (loa == null) return null;
            Pointer am = am(com, loa);
            FloatByReference muc = new FloatByReference();
            IntByReference tat = new IntByReference();
            Com.phai(Com.goi(am, 9, muc), "đọc âm lượng");
            Com.phai(Com.goi(am, 15, tat), "đọc tắt tiếng");
            return new Muc(Math.round(muc.getValue() * 100), tat.getValue() != 0, ten(com, loa));
        }
    }

    /** Như thanh trượt của Windows: kéo lên khỏi 0 thì có tiếng lại. */
    public static void datMuc(int muc) {
        try (Com com = new Com()) {
            Pointer am = am(com, loaPhaiCo(com));
            Com.phai(Com.goi(am, 7, muc / 100f, null), "đặt âm lượng");
            if (muc > 0) Com.phai(Com.goi(am, 14, 0, null), "bật tiếng");
        }
    }

    public static void datTatTieng(boolean tat) {
        try (Com com = new Com()) {
            Com.phai(Com.goi(am(com, loaPhaiCo(com)), 14, tat ? 1 : 0, null), "tắt tiếng");
        }
    }

    static Pointer loaPhaiCo(Com com) {
        Pointer loa = loa(com);
        if (loa == null) throw new LoiWindows("Máy chưa có loa hay tai nghe nào");
        return loa;
    }

    static Pointer loa(Com com) {
        try {
            return com.lay(com.tao(LOP_THIET_BI, KIEU_THIET_BI), 4, 0, 1);
        } catch (Com.LoiCom e) {
            if (e.ma == KHONG_CO) return null;
            throw e;
        }
    }

    static Pointer kichHoat(Com com, Pointer loa, String kieu) {
        return com.lay(loa, 3, new GUID(kieu), WTypes.CLSCTX_ALL, null);
    }

    private static Pointer am(Com com, Pointer loa) {
        return kichHoat(com, loa, KIEU_AM_LUONG);
    }

    private static String ten(Com com, Pointer loa) {
        Pointer kho = com.lay(loa, 4, 0);
        Object dang = thuocTinh(kho, DANG_LOA, 0);
        Object card = thuocTinh(kho, TEN_CARD, 2);
        return tenLoa(dang instanceof Integer i ? i : -1, card instanceof String s ? s : "");
    }

    static String tenLoa(int dang, String card) {
        String loai = switch (dang) {
            case 3 -> "Tai nghe";
            case 5, 6 -> "Tai nghe có mic";
            case 9 -> "Loa màn hình";
            default -> "Loa";
        };
        String ten = card.replaceAll("\\((R|TM)\\)", "").strip();
        return ten.isEmpty() ? loai : loai + " (" + ten + ")";
    }

    private static Object thuocTinh(Pointer kho, String nhom, int so) {
        Memory khoa = new Memory(20);
        GUID g = new GUID(nhom);
        g.write();
        khoa.write(0, g.getPointer().getByteArray(0, 16), 0, 16);
        khoa.setInt(16, so);
        Memory ra = new Memory(24);
        ra.clear();
        if (Com.goi(kho, 5, khoa, ra) < 0) return null;
        try {
            return switch (ra.getShort(0)) {
                case 31 -> ra.getPointer(8).getWideString(0);
                case 19 -> ra.getInt(8);
                default -> null;
            };
        } finally {
            if (ra.getShort(0) == 31) Ole32.INSTANCE.CoTaskMemFree(ra.getPointer(8));
        }
    }
}
