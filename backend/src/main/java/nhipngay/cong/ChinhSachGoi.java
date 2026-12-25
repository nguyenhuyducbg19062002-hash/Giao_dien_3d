package nhipngay.cong;

import com.sun.net.httpserver.Headers;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Giao diện web người dùng tải lên chỉ được dùng tệp của chính nó, không ra mạng, không gọi API. */
final class ChinhSachGoi {
    private static final Pattern GOI = Pattern.compile("/tai-len/([0-9a-z]+)/.*");

    private ChinhSachGoi() {}

    static void dat(Headers h, String duong, int cong) {
        // chính sách của gói không cấm được nó tự chuyển trang, nên trang ngoài phải chặn
        if (duong.equals("/index.html")) h.set("Content-Security-Policy", "frame-src 'self' https://open.spotify.com");
        if (!duong.startsWith("/tai-len/")) return;
        Matcher m = GOI.matcher(duong);
        String goi = m.matches() ? " http://127.0.0.1:" + cong + "/tai-len/" + m.group(1) + "/" : "";
        h.set("X-DNS-Prefetch-Control", "off");
        h.set("Content-Security-Policy", "sandbox allow-scripts; default-src 'none'; base-uri 'none'; form-action 'none'; script-src 'unsafe-inline' 'unsafe-eval' blob:" + goi + "; worker-src blob:" + goi
                + "; style-src 'unsafe-inline'" + goi + "; img-src data: blob:" + goi + "; font-src data:" + goi + "; media-src data: blob:" + goi + "; connect-src data: blob:" + goi);
    }
}
