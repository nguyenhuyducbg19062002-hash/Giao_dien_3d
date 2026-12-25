package nhipngay.cong;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cổng để giao diện gọi Java. Nó điều khiển được máy nên /api chỉ nhận đúng cửa sổ của app:
 * cookie bí mật đổi mỗi lần chạy, Host đúng cổng này (chặn DNS rebinding), Origin không phải trang khác.
 */
public final class CongNoiBo implements AutoCloseable {
    @FunctionalInterface
    public interface Lenh {
        JsonElement chay(JsonElement than) throws Exception;
    }

    /** Lỗi do yêu cầu sai, lời nhắn hiện được cho người dùng. */
    public static final class YeuCauSai extends RuntimeException {
        public YeuCauSai(String loi) { super(loi); }
    }

    /** Lệnh đọc có tham số trên đường dẫn. */
    @FunctionalInterface
    public interface LenhDoc {
        JsonElement chay(Map<String, String> thamSo) throws Exception;
    }

    /** Trả tệp theo tham số trên đường dẫn. null là không có. */
    @FunctionalInterface
    public interface LenhTep {
        Tep chay(Map<String, String> thamSo) throws Exception;
    }

    /** Nhận dữ liệu lớn (ảnh, video tải lên) theo dòng, không dồn vào bộ nhớ. */
    @FunctionalInterface
    public interface LenhNhan {
        JsonElement chay(Map<String, String> thamSo, InputStream than) throws Exception;
    }

    private static final int THAN_TOI_DA = 4 << 20;

    private final HttpServer may;
    private final ExecutorService luong = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "cong-noi-bo");
        t.setDaemon(true);
        return t;
    });
    private final String ma;
    private final Map<String, Lenh> lenh = new ConcurrentHashMap<>();
    private final Map<String, LenhDoc> lenhDoc = new ConcurrentHashMap<>();
    private final Map<String, LenhTep> lenhTep = new ConcurrentHashMap<>();
    private final Map<String, LenhNhan> lenhNhan = new ConcurrentHashMap<>();
    private volatile Path taiLen;

    public CongNoiBo() throws IOException {
        byte[] b = new byte[32];
        new SecureRandom().nextBytes(b);
        ma = HexFormat.of().formatHex(b);
        may = HttpServer.create(new InetSocketAddress(InetAddress.getByAddress(new byte[] {127, 0, 0, 1}), 0), 0);
        may.setExecutor(luong);
        may.createContext("/", this::nhan);
        may.start();
    }

    /** ten dạng "GET cau-hinh". */
    public void dangKy(String ten, Lenh l) {
        if (lenh.putIfAbsent(ten, l) != null) throw new IllegalStateException("Trùng lệnh " + ten);
    }

    /** ten không kèm GET. */
    public void dangKyDoc(String ten, LenhDoc l) {
        if (lenhDoc.putIfAbsent(ten, l) != null) throw new IllegalStateException("Trùng lệnh đọc " + ten);
    }

    /** ten không kèm GET. Giao diện gọi bằng /api/<ten>?khoa=giaTri. */
    public void dangKyTep(String ten, LenhTep l) {
        if (lenhTep.putIfAbsent(ten, l) != null) throw new IllegalStateException("Trùng lệnh tệp " + ten);
    }

    /** ten không kèm POST; thân là dữ liệu thô. */
    public void dangKyNhan(String ten, LenhNhan l) {
        if (lenhNhan.putIfAbsent(ten, l) != null) throw new IllegalStateException("Trùng lệnh nhận " + ten);
    }

    /** Thư mục giao diện người dùng tải lên, phục vụ ở /tai-len/. */
    public void datThuMucTaiLen(Path p) {
        taiLen = p.toAbsolutePath().normalize();
    }

    public int cong() {
        return may.getAddress().getPort();
    }

    public String diaChi(String trang) {
        return "http://127.0.0.1:" + cong() + "/vao?ma=" + ma + "&trang=" + trang;
    }

    private void nhan(HttpExchange x) throws IOException {
        try (x) {
            // chưa đọc hết thân yêu cầu thì HttpServer cắt cả kết nối, lệnh gửi ngay sau trên kết nối đó bị rơi
            if (!x.getRequestMethod().equals("POST")) x.getRequestBody().readNBytes(1);
            String duong = x.getRequestURI().getPath();
            if (!("127.0.0.1:" + cong()).equals(x.getRequestHeaders().getFirst("Host"))) tra(x, 403, "text/plain", new byte[0]);
            else if (duong.equals("/vao")) vao(x);
            else if (duong.startsWith("/api/")) api(x, duong.substring(5));
            else tepTinh(x, duong);
        }
    }

    private void vao(HttpExchange x) throws IOException {
        String ma2 = "";
        String trang = "nen";
        String q = x.getRequestURI().getRawQuery();
        for (String s : (q == null ? "" : q).split("&")) {
            if (s.startsWith("ma=")) ma2 = s.substring(3);
            if (s.startsWith("trang=")) trang = s.substring(6);
        }
        if (!dungMa(ma2) || !trang.matches("[a-z0-9-]{1,40}")) {
            tra(x, 403, "text/plain", new byte[0]);
            return;
        }
        x.getResponseHeaders().add("Set-Cookie", "nn=" + ma + "; Path=/api; HttpOnly; SameSite=Strict");
        x.getResponseHeaders().add("Location", "/index.html#/" + trang);
        x.sendResponseHeaders(302, -1);
    }

    private void api(HttpExchange x, String ten) throws IOException {
        String goc = x.getRequestHeaders().getFirst("Origin");
        boolean dung = coCookie(x) && (goc == null || goc.equals("http://127.0.0.1:" + cong()));
        if (!dung) {
            traLoi(x, 403, "Không được phép");
            return;
        }
        Lenh l = lenh.get(x.getRequestMethod() + " " + ten);
        if (l == null) l = lenhCoThamSo(x, ten);
        if (l == null) {
            traLoi(x, 404, "Không có lệnh " + ten);
            return;
        }
        // nhận tệp có thể dừng giữa chừng, nên báo trước là kết nối này sẽ đóng
        if (lenhNhan.containsKey(ten)) x.getResponseHeaders().set("Connection", "close");
        try {
            if (x.getRequestMethod().equals("GET") && lenhTep.containsKey(ten)) {
                Tep t = lenhTep.get(ten).chay(Tep.thamSo(x));
                if (t == null) traLoi(x, 404, "Không có tệp này");
                else t.gui(x);
                return;
            }
            byte[] than = lenhNhan.containsKey(ten) ? new byte[0] : x.getRequestBody().readNBytes(THAN_TOI_DA + 1);
            if (than.length > THAN_TOI_DA) throw new YeuCauSai("Dữ liệu gửi lên quá lớn");
            JsonElement vao = than.length == 0 ? JsonNull.INSTANCE : JsonParser.parseString(new String(than, StandardCharsets.UTF_8));
            JsonElement ra = l.chay(vao);
            tra(x, 200, Tep.kieu("json"), (ra == null ? "null" : ra.toString()).getBytes(StandardCharsets.UTF_8));
        } catch (YeuCauSai | com.google.gson.JsonParseException | IllegalStateException | UnsupportedOperationException e) {
            traLoi(x, 400, e instanceof YeuCauSai ? e.getMessage() : "Dữ liệu gửi lên không đúng");
        } catch (Exception e) {
            e.printStackTrace();
            traLoi(x, 500, "Lệnh " + ten + " bị lỗi: " + e.getMessage());
        }
    }

    private Lenh lenhCoThamSo(HttpExchange x, String ten) {
        if (x.getRequestMethod().equals("GET") && lenhTep.containsKey(ten)) return v -> null;
        if (x.getRequestMethod().equals("GET") && lenhDoc.containsKey(ten)) return v -> lenhDoc.get(ten).chay(Tep.thamSo(x));
        LenhNhan n = x.getRequestMethod().equals("POST") ? lenhNhan.get(ten) : null;
        return n == null ? null : v -> n.chay(Tep.thamSo(x), x.getRequestBody());
    }

    private boolean coCookie(HttpExchange x) {
        for (String dong : x.getRequestHeaders().getOrDefault("Cookie", List.of()))
            for (String c : dong.split(";"))
                if (c.trim().startsWith("nn=") && dungMa(c.trim().substring(3))) return true;
        return false;
    }

    private boolean dungMa(String s) {
        return MessageDigest.isEqual(ma.getBytes(StandardCharsets.US_ASCII), s.getBytes(StandardCharsets.UTF_8));
    }

    private void tepTinh(HttpExchange x, String duong) throws IOException {
        if (duong.equals("/")) duong = "/index.html";
        // gói hình nền chạy trong khung cách ly (Origin: null) nên cần được phép đọc tệp của chính nó
        if (duong.startsWith("/goi/") || duong.startsWith("/tai-len/")) x.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        if (duong.contains("..") || duong.contains("\\") || duong.contains("//") || duong.contains(":")) {
            tra(x, 404, "text/plain", new byte[0]);
            return;
        }
        ChinhSachGoi.dat(x.getResponseHeaders(), duong, cong());
        if (duong.startsWith("/tai-len/")) {
            Path p = taiLen == null ? null : taiLen.resolve(duong.substring(9)).normalize();
            if (p != null && p.startsWith(taiLen) && Files.isRegularFile(p)) Tep.tuDia(p).gui(x);
            else tra(x, 404, "text/plain", new byte[0]);
            return;
        }
        try (InputStream in = CongNoiBo.class.getResourceAsStream("/static" + duong)) {
            if (in == null || duong.endsWith("/")) tra(x, 404, "text/plain", new byte[0]);
            else tra(x, 200, Tep.kieu(duong), in.readAllBytes());
        }
    }

    private static void traLoi(HttpExchange x, int so, String loi) throws IOException {
        JsonObject o = new JsonObject();
        o.addProperty("loi", loi);
        tra(x, so, Tep.kieu("json"), o.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static void tra(HttpExchange x, int so, String kieu, byte[] than) throws IOException {
        x.getResponseHeaders().set("Content-Type", kieu);
        x.getResponseHeaders().set("Cache-Control", "no-cache");
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        boolean khongThan = than.length == 0 || x.getRequestMethod().equals("HEAD");
        x.sendResponseHeaders(so, khongThan ? -1 : than.length);
        if (!khongThan) x.getResponseBody().write(than);
    }

    @Override
    public void close() {
        may.stop(0);
        luong.shutdownNow();
    }
}
