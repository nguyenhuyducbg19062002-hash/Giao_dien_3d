package nhipngay.windows;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HKL;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.util.Locale;
import java.util.function.Consumer;

/** Mạng, âm lượng, pin, bộ gõ: những thứ hiện trên thanh trên. */
public final class TrangThaiMay {
    private static final int KHONG_CO_PIN = 128;
    private static final int KHONG_RO = 255;
    private static final int TEN_TIENG = 0x67;
    private JsonObject lanTruoc;

    public JsonObject doc() {
        JsonObject o = new JsonObject();
        Mang.Noi m = Mang.doc();
        o.addProperty("mang", m.loai());
        o.addProperty("tenMang", m.ten());
        AmLuong.Muc a = am();
        o.addProperty("amLuong", a == null ? 0 : a.muc());
        o.addProperty("tatTieng", a != null && a.tatTieng());
        o.addProperty("thietBiAm", a == null ? null : a.thietBi());
        themPin(o);
        o.addProperty("boGo", boGo());
        return o;
    }

    /** Gọi đều mỗi vài giây; khiDoi chỉ chạy khi có gì đó khác lần trước. */
    public void soat(Consumer<JsonElement> khiDoi) {
        JsonObject nay = doc();
        synchronized (this) {
            if (nay.equals(lanTruoc)) return;
            lanTruoc = nay;
        }
        khiDoi.accept(nay);
    }

    /** Loa vừa rút ra giữa lúc đọc thì coi như chưa có loa, lần sau đọc lại. */
    private static AmLuong.Muc am() {
        try {
            return AmLuong.doc();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void themPin(JsonObject o) {
        WinHeThong.Pin p = new WinHeThong.Pin();
        WinHeThong.Kernel32.GOI.GetSystemPowerStatus(p);
        themPin(o, p.dienLuoi, p.co & 0xff, p.phanTram & 0xff);
    }

    static void themPin(JsonObject o, int dienLuoi, int co, int phanTram) {
        boolean khong = phanTram == KHONG_RO || co == KHONG_RO || (co & KHONG_CO_PIN) != 0;
        o.addProperty("pin", khong ? null : (Number) Math.min(100, phanTram));
        o.addProperty("dangSac", !khong && dienLuoi == 1);
    }

    /** Tiếng của bàn phím Windows (VIE, ENG). null khi máy chỉ có một bàn phím hoặc không đọc được. */
    private static String boGo() {
        if (User32.INSTANCE.GetKeyboardLayoutList(0, null) < 2) return null;
        HWND h = User32.INSTANCE.GetForegroundWindow();
        HKL k = h == null ? null : User32.INSTANCE.GetKeyboardLayout(User32.INSTANCE.GetWindowThreadProcessId(h, null));
        if (k == null || k.getPointer() == null) return null;
        char[] ten = new char[9];
        int n = WinHeThong.Kernel32.GOI.GetLocaleInfo(k.getLanguageIdentifier(), TEN_TIENG, ten, ten.length);
        return n == 0 ? null : Native.toString(ten).toUpperCase(Locale.ROOT);
    }
}
