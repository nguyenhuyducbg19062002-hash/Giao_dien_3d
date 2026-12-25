package nhipngay.windows;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import nhipngay.luutru.Kho;

/** Đổi hình nền thật của Windows sang ảnh tĩnh của giao diện đang dùng, giữ hình cũ để trả lại. */
public final class HinhNenWindows {
    private static final String KHOA = "hinhNen";
    private static final String REG = "Control Panel\\Desktop";
    private static final int DAT_HINH_NEN = 0x14;
    private static final int LUU_VA_BAO = 3;
    private final Kho traLai;
    private final Path thuMuc;

    public HinhNenWindows(Kho traLai, Path thuMuc) {
        this.traLai = traLai;
        this.thuMuc = thuMuc;
    }

    public synchronized void dat(byte[] jpg) throws IOException {
        Files.createDirectories(thuMuc);
        Path anh = thuMuc.resolve("nen-windows.jpg");
        giuHinhCu(anh);
        Path tam = thuMuc.resolve("nen-windows.tam");
        Files.write(tam, jpg);
        Files.move(tam, anh, StandardCopyOption.REPLACE_EXISTING);
        dat(anh.toString(), "10", "0");
    }

    public synchronized void traLai() {
        JsonElement e = traLai.doc(KHOA);
        if (!e.isJsonObject()) return;
        JsonObject o = e.getAsJsonObject();
        String goc = o.get("tep").getAsString();
        Path ban = thuMuc.resolve("nen-cu.anh");
        String dung = goc.isEmpty() || Files.exists(Path.of(goc)) || !Files.exists(ban) ? goc : ban.toString();
        dat(dung, o.get("kieu").getAsString(), o.get("lat").getAsString());
        traLai.ghi(KHOA, JsonNull.INSTANCE);
    }

    private void giuHinhCu(Path anhCuaApp) throws IOException {
        String cu = doc("WallPaper", "");
        if (cu.equalsIgnoreCase(anhCuaApp.toString())) return;
        // chạy cả khi đã có bản giữ: người dùng (hoặc app khác) vừa đổi hình nền thì hình mới là hình cần trả
        JsonObject o = new JsonObject();
        o.addProperty("tep", cu);
        o.addProperty("kieu", doc("WallpaperStyle", "10"));
        o.addProperty("lat", doc("TileWallpaper", "0"));
        if (!cu.isEmpty() && Files.exists(Path.of(cu))) Files.copy(Path.of(cu), thuMuc.resolve("nen-cu.anh"), StandardCopyOption.REPLACE_EXISTING);
        traLai.ghi(KHOA, o);
    }

    private static String doc(String ten, String macDinh) {
        return Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, REG, ten)
                ? Advapi32Util.registryGetStringValue(WinReg.HKEY_CURRENT_USER, REG, ten) : macDinh;
    }

    private static void dat(String tep, String kieu, String lat) {
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, REG, "WallpaperStyle", kieu);
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, REG, "TileWallpaper", lat);
        Win.User32.GOI.SystemParametersInfo(DAT_HINH_NEN, 0, tep, LUU_VA_BAO);
    }
}
