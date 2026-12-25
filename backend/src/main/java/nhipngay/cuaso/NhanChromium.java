package nhipngay.cuaso;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import me.friwi.jcefmaven.CefAppBuilder;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.CefSettings;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.browser.TrinhDuyetTrongSuot;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefLifeSpanHandlerAdapter;

/** Nhân Chromium dùng chung cho mọi cửa sổ, và đường gửi tin từ Java sang giao diện. */
public final class NhanChromium {
    private final CefApp app;
    private final CefClient khach;
    private final Function<String, String> diaChi;
    private final CanhTrang canh = new CanhTrang(this);
    private final List<CefBrowser> dangMo = new CopyOnWriteArrayList<>();

    public NhanChromium(Path thuMucNhan, Path boNhoTam, Function<String, String> diaChi, int congKiemThu) throws Exception {
        this.diaChi = diaChi;
        CefAppBuilder b = new CefAppBuilder();
        b.setInstallDir(new File(thuMucNhan.toString()));
        CefSettings s = b.getCefSettings();
        s.windowless_rendering_enabled = true;
        s.root_cache_path = boNhoTam.toString();
        s.locale = "vi";
        s.log_severity = CefSettings.LogSeverity.LOGSEVERITY_ERROR;
        s.log_file = boNhoTam.resolve("chromium.log").toString();
        if (congKiemThu > 0) s.remote_debugging_port = congKiemThu;
        // chung một tiến trình vẽ để đỡ tốn bộ nhớ; cho chuông báo thức kêu khi chưa bấm gì
        b.addJcefArgs("--process-per-site", "--autoplay-policy=no-user-gesture-required", "--disable-features=CalculateNativeWinOcclusion",
                "--disable-background-timer-throttling", "--disable-renderer-backgrounding");
        app = b.build();
        khach = app.createClient();
        khach.addDisplayHandler(new CefDisplayHandlerAdapter() {
            @Override public boolean onConsoleMessage(CefBrowser br, CefSettings.LogSeverity muc, String tin, String nguon, int dong) {
                if (muc == CefSettings.LogSeverity.LOGSEVERITY_ERROR) System.err.println("Giao diện: " + tin + " (" + nguon + ":" + dong + ")");
                return true;
            }
        });
        khach.addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
            @Override public boolean onBeforePopup(CefBrowser br, CefFrame f, String url, String ten) {
                if (url.startsWith("https://")) MoNgoai.mo(url);
                return true;
            }
        });
    }

    public CefBrowser taoDac(String trang) {
        return nho(khach.createBrowser(diaChi.apply(trang), false, false), trang);
    }

    public CefBrowser taoTrongSuot(String trang) {
        return nho(new TrinhDuyetTrongSuot(khach, diaChi.apply(trang)), trang);
    }

    private CefBrowser nho(CefBrowser b, String trang) {
        dangMo.add(b);
        canh.theoDoi(b, trang);
        return b;
    }

    /** Trang đã hiện xong tự báo về (src/main.js). */
    public void sanSang(int so) {
        canh.sanSang(so);
    }

    public void dong(CefBrowser b) {
        dangMo.remove(b);
        canh.bo(b);
        b.close(true);
    }

    void taiLai(CefBrowser b, String trang) {
        b.loadURL(diaChi.apply(trang));
    }

    /** Báo cho mọi cửa sổ; phía Vue nhận ở src/api.js. */
    public void bao(String viec, JsonElement duLieu) {
        for (CefBrowser b : dangMo) bao(b, viec, duLieu);
    }

    public void bao(CefBrowser b, String viec, JsonElement duLieu) {
        b.executeJavaScript("window.nhanTuJava?.(" + new JsonPrimitive(viec) + "," + duLieu + ")", "", 0);
    }

    public void tat() {
        app.dispose();
    }
}
