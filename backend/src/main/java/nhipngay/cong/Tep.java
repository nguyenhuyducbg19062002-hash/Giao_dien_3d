package nhipngay.cong;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Nội dung nhị phân trả cho giao diện: byte có sẵn, hoặc tệp trên đĩa (hỗ trợ tua video, nhạc). */
public record Tep(String kieu, byte[] than, Path tep) {
    private static final Pattern KHOANG = Pattern.compile("bytes=(\\d*)-(\\d*)");
    private static final Map<String, String> KIEU = Map.ofEntries(
            Map.entry("html", "text/html; charset=utf-8"), Map.entry("htm", "text/html; charset=utf-8"),
            Map.entry("js", "text/javascript; charset=utf-8"), Map.entry("mjs", "text/javascript; charset=utf-8"),
            Map.entry("css", "text/css; charset=utf-8"), Map.entry("json", "application/json; charset=utf-8"),
            Map.entry("svg", "image/svg+xml"), Map.entry("png", "image/png"), Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"), Map.entry("webp", "image/webp"), Map.entry("gif", "image/gif"),
            Map.entry("avif", "image/avif"), Map.entry("bmp", "image/bmp"), Map.entry("woff2", "font/woff2"),
            Map.entry("woff", "font/woff"), Map.entry("mp4", "video/mp4"), Map.entry("webm", "video/webm"),
            Map.entry("mp3", "audio/mpeg"), Map.entry("ogg", "audio/ogg"), Map.entry("wav", "audio/wav"),
            Map.entry("m4a", "audio/mp4"), Map.entry("flac", "audio/flac"), Map.entry("wasm", "application/wasm"));

    public static Tep anhPng(byte[] b) {
        return new Tep("image/png", b, null);
    }

    public static Tep tuDia(Path p) {
        return new Tep(kieu(p.getFileName().toString()), null, p);
    }

    public static String kieu(String ten) {
        return KIEU.getOrDefault(ten.substring(ten.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT), "application/octet-stream");
    }

    static Map<String, String> thamSo(HttpExchange x) {
        Map<String, String> ra = new HashMap<>();
        String q = x.getRequestURI().getRawQuery();
        for (String s : (q == null ? "" : q).split("&")) {
            int i = s.indexOf('=');
            if (i > 0) ra.put(s.substring(0, i), URLDecoder.decode(s.substring(i + 1), StandardCharsets.UTF_8));
        }
        return ra;
    }

    void gui(HttpExchange x) throws IOException {
        x.getResponseHeaders().set("Content-Type", kieu);
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        if (tep == null) {
            x.getResponseHeaders().set("Cache-Control", "private, max-age=86400");
            x.sendResponseHeaders(200, than.length == 0 ? -1 : than.length);
            if (than.length > 0) x.getResponseBody().write(than);
            return;
        }
        x.getResponseHeaders().set("Cache-Control", "no-cache");
        x.getResponseHeaders().set("Accept-Ranges", "bytes");
        long dai = Files.size(tep);
        long[] k = khoang(x.getRequestHeaders().getFirst("Range"), dai);
        if (k == null) {
            x.getResponseHeaders().set("Content-Range", "bytes */" + dai);
            x.sendResponseHeaders(416, -1);
            return;
        }
        boolean motPhan = k[1] - k[0] + 1 < dai;
        if (motPhan) x.getResponseHeaders().set("Content-Range", "bytes " + k[0] + "-" + k[1] + "/" + dai);
        long gui = dai == 0 ? 0 : k[1] - k[0] + 1;
        x.sendResponseHeaders(motPhan ? 206 : 200, gui == 0 ? -1 : gui);
        if (gui > 0) chep(k[0], gui, x.getResponseBody());
    }

    private void chep(long tu, long con, OutputStream ra) throws IOException {
        try (InputStream in = Files.newInputStream(tep)) {
            in.skipNBytes(tu);
            byte[] dem = new byte[1 << 16];
            int n;
            while (con > 0 && (n = in.read(dem, 0, (int) Math.min(dem.length, con))) > 0) {
                ra.write(dem, 0, n);
                con -= n;
            }
        }
    }

    /** Vùng byte cần gửi, hoặc null khi yêu cầu nằm ngoài tệp. */
    static long[] khoang(String dau, long dai) {
        Matcher m = dau == null ? null : KHOANG.matcher(dau.trim());
        if (m == null || !m.matches() || m.group(1).isEmpty() && m.group(2).isEmpty()) return new long[] {0, Math.max(0, dai - 1)};
        long dauTien = m.group(1).isEmpty() ? Math.max(0, dai - Long.parseLong(m.group(2))) : Long.parseLong(m.group(1));
        long cuoi = m.group(1).isEmpty() || m.group(2).isEmpty() ? dai - 1 : Math.min(dai - 1, Long.parseLong(m.group(2)));
        return dauTien > cuoi ? null : new long[] {dauTien, cuoi};
    }
}
