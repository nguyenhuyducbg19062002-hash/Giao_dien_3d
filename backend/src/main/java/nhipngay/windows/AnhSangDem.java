package nhipngay.windows;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef.HDC;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import nhipngay.luutru.Kho;

/**
 * Màn hình ngả vàng bằng bảng màu của card đồ họa. Bảng màu còn nguyên cả khi app chết,
 * nên bảng gốc được ghi xuống đĩa TRƯỚC khi đổi, lần chạy sau vẫn trả lại được.
 */
public final class AnhSangDem {
    private static final String KHOA = "bangMau";
    private static final int MUC = 256;
    private static final int DANG_DUNG = 1;
    /** Đỏ, lục, lam giữ lại bao nhiêu. Windows từ chối bảng lệch quá nửa so với bình thường. */
    private static final double[] GIU = {1, 0.82, 0.6};
    private final Kho traLai;
    private volatile boolean bat;

    public AnhSangDem(Kho traLai) {
        this.traLai = traLai;
    }

    public synchronized void dat(boolean batLen) {
        if (batLen) {
            if (apDung() == 0) {
                traLai();
                throw new LoiWindows("Màn hình này không cho đổi màu, hãy dùng Ánh sáng đêm của Windows");
            }
            bat = true;
        } else traLai();
    }

    /** Gọi đều: Windows xóa bảng màu khi đổi độ phân giải, cắm màn hình hoặc ngủ dậy. */
    public synchronized void giu() {
        if (bat) apDung();
    }

    public synchronized void traLai() {
        bat = false;
        JsonElement e = traLai.doc(KHOA);
        if (!e.isJsonObject()) return;
        JsonObject goc = e.getAsJsonObject();
        for (String man : manHinh()) if (goc.has(man)) voi(man, h -> WinHeThong.Gdi32.GOI.SetDeviceGammaRamp(h, giai(goc.get(man).getAsString())));
        traLai.ghi(KHOA, JsonNull.INSTANCE);
    }

    /** Trả về số màn hình đang ngả vàng. */
    private int apDung() {
        JsonObject goc = traLai.doc(KHOA).isJsonObject() ? traLai.doc(KHOA).getAsJsonObject() : new JsonObject();
        int duoc = 0;
        for (String man : manHinh()) {
            short[] nay = new short[3 * MUC];
            if (!voi(man, h -> WinHeThong.Gdi32.GOI.GetDeviceGammaRamp(h, nay))) continue;
            if (!goc.has(man)) {
                goc.addProperty(man, goi(nay));
                traLai.ghi(KHOA, goc);
            }
            short[] am = ngaVang(giai(goc.get(man).getAsString()));
            if (Arrays.equals(nay, am) || voi(man, h -> WinHeThong.Gdi32.GOI.SetDeviceGammaRamp(h, am))) duoc++;
        }
        return duoc;
    }

    static short[] ngaVang(short[] goc) {
        short[] ra = new short[goc.length];
        for (int i = 0; i < goc.length; i++) ra[i] = (short) Math.round((goc[i] & 0xffff) * GIU[i / MUC]);
        return ra;
    }

    static String goi(short[] bang) {
        ByteBuffer b = ByteBuffer.allocate(bang.length * 2);
        b.asShortBuffer().put(bang);
        return Base64.getEncoder().encodeToString(b.array());
    }

    static short[] giai(String chu) {
        short[] ra = new short[3 * MUC];
        ByteBuffer.wrap(Base64.getDecoder().decode(chu)).asShortBuffer().get(ra);
        return ra;
    }

    private interface Viec {
        boolean lam(HDC h);
    }

    private static boolean voi(String man, Viec viec) {
        HDC h = WinHeThong.Gdi32.GOI.CreateDC(man, man, null, null);
        if (h == null) return false;
        try {
            return viec.lam(h);
        } finally {
            WinHeThong.Gdi32.GOI.DeleteDC(h);
        }
    }

    private static List<String> manHinh() {
        List<String> ra = new ArrayList<>();
        WinHeThong.ManHinhWin d = new WinHeThong.ManHinhWin();
        for (int i = 0; WinHeThong.User32.GOI.EnumDisplayDevices(null, i, d, 0); i++) {
            if ((d.co & DANG_DUNG) != 0) ra.add(Native.toString(d.ten));
            d = new WinHeThong.ManHinhWin();
        }
        return ra;
    }
}
