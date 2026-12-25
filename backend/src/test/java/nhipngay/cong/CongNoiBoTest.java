package nhipngay.cong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CongNoiBoTest {
    private final HttpClient khach = HttpClient.newHttpClient();
    private CongNoiBo cong;
    private String cookie;

    @BeforeEach void mo() throws Exception {
        cong = new CongNoiBo();
        cong.dangKy("GET thu", v -> new com.google.gson.JsonPrimitive("được"));
        cong.dangKy("POST thu", v -> v.getAsJsonObject().get("x"));
        HttpResponse<Void> r = khach.send(HttpRequest.newBuilder(URI.create(cong.diaChi("nen"))).build(), HttpResponse.BodyHandlers.discarding());
        assertEquals(302, r.statusCode());
        assertEquals("/index.html#/nen", r.headers().firstValue("Location").orElseThrow());
        cookie = r.headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterEach void dong() {
        cong.close();
    }

    private HttpResponse<String> goi(String duong, String... dau) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + duong));
        if (dau.length > 0) b.headers(dau);
        return khach.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test void dungCookieThiChay() throws Exception {
        assertEquals("\"được\"", goi("/api/thu", "Cookie", cookie).body());
    }

    @Test void thieuHoacSaiCookieThiChan() throws Exception {
        assertEquals(403, goi("/api/thu").statusCode());
        assertEquals(403, goi("/api/thu", "Cookie", "nn=sai").statusCode());
        assertEquals(403, goi("/vao?ma=sai&trang=nen").statusCode());
    }

    @Test void trangKhacVaKhungCachLyBiChan() throws Exception {
        assertEquals(403, goi("/api/thu", "Cookie", cookie, "Origin", "https://vi-du.vn").statusCode());
        assertEquals(403, goi("/api/thu", "Cookie", cookie, "Origin", "null").statusCode());
    }

    @Test void hostLaThiChan() throws Exception {
        try (Socket s = new Socket("127.0.0.1", cong.cong()); InputStream in = s.getInputStream()) {
            s.getOutputStream().write(("GET /api/thu HTTP/1.1\r\nHost: vi-du.vn:" + cong.cong() + "\r\nCookie: " + cookie + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            assertTrue(new String(in.readAllBytes(), StandardCharsets.UTF_8).startsWith("HTTP/1.1 403"));
        }
    }

    @Test void khongDocDuocTepNgoaiThuMucGiaoDien() throws Exception {
        for (String d : new String[] {"/../nhipngay/luutru/Kho.class", "/%2e%2e/nhipngay/luutru/Kho.class", "/goi/..%5c..%5cKho.class"})
            assertEquals(404, goi(d).statusCode(), d);
    }

    @Test void duLieuSaiBaoLoiDeHieu() throws Exception {
        HttpRequest r = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/thu")).header("Cookie", cookie)
                .POST(HttpRequest.BodyPublishers.ofString("{hỏng")).build();
        HttpResponse<String> p = khach.send(r, HttpResponse.BodyHandlers.ofString());
        assertEquals(400, p.statusCode());
        assertTrue(p.body().contains("Dữ liệu gửi lên không đúng"));
    }
}
