import java.io.File;
import me.friwi.jcefmaven.CefAppBuilder;

/** Tải và giải nén nhân Chromium một lần để kèm vào bộ cài. Chạy bởi dong-goi.mjs. */
public class TaiNhan {
    public static void main(String[] a) throws Exception {
        CefAppBuilder b = new CefAppBuilder();
        b.setInstallDir(new File(a[0]));
        b.install();
    }
}
