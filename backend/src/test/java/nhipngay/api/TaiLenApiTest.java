package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import nhipngay.cong.CongNoiBo;
import nhipngay.luutru.KhoTaiLen;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaiLenApiTest {
    @TempDir Path tam;
    private final HttpClient khach = HttpClient.newHttpClient();
    private CongNoiBo cong;
    private String cookie;

    @BeforeEach void mo() throws Exception {
        cong = new CongNoiBo();
        cong.datThuMucTaiLen(tam);
        new TaiLenApi(new KhoTaiLen(tam)).dangKy(cong);
        cookie = khach.send(HttpRequest.newBuilder(URI.create(cong.diaChi("nen"))).build(), HttpResponse.BodyHandlers.discarding())
                .headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterEach void dong() {
        cong.close();
    }

    private HttpResponse<String> gui(String lenh, String than) throws Exception {
        return khach.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + lenh)).header("Cookie", cookie)
                .POST(BodyPublishers.ofString(than)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test void guiTungTepRoiXongThiDocLaiDuoc() throws Exception {
        String id = JsonParser.parseString(gui("tai-len/moi", "{\"ten\":\"bo\"}").body()).getAsJsonObject().get("id").getAsString();
        assertEquals(200, gui("tai-len/tep?id=" + id + "&ten=index.html", "<head></head>").statusCode());
        assertEquals(200, gui("tai-len/tep?id=" + id + "&ten=anh%2Fn%E1%BB%81n%201.png", "ảnh").statusCode());
        JsonObject m = JsonParser.parseString(gui("tai-len/xong", "{\"id\":\"" + id + "\"}").body()).getAsJsonObject().getAsJsonArray("muc").get(0).getAsJsonObject();
        assertEquals("index.html", m.get("tepVao").getAsString());
        HttpResponse<String> r = khach.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/tai-len/" + id + "/anh/n%E1%BB%81n%201.png")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals("ảnh", r.body());
    }

    @Test void loiHienDuocChoNguoiDung() throws Exception {
        HttpResponse<String> r = gui("tai-len/tep?id=../..&ten=a.png", "x");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("Không có giao diện này"));
        assertEquals(400, gui("tai-len/tu-may", "{}").statusCode());
    }

    @Test void trinhDuyetDongGiuaChungThiKhongDeLaiTepDo() throws Exception {
        try (Socket s = new Socket("127.0.0.1", cong.cong())) {
            s.getOutputStream().write(("POST /api/tai-len/zip?ten=a.zip HTTP/1.1\r\nHost: 127.0.0.1:" + cong.cong() + "\r\nCookie: " + cookie + "\r\nContent-Length: 1000000\r\n\r\nPK").getBytes(StandardCharsets.US_ASCII));
            s.getOutputStream().flush();
            for (int i = 0; i < 50 && soTep() == 0; i++) Thread.sleep(50);
            assertEquals(1, soTep());
        }
        for (int i = 0; i < 100 && soTep() > 0; i++) Thread.sleep(50);
        assertEquals(0, soTep());
    }

    private long soTep() throws IOException {
        try (Stream<Path> s = Files.walk(tam)) {
            return s.filter(Files::isRegularFile).count();
        }
    }
}
