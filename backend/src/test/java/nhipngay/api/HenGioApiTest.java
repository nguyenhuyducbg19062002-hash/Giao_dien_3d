package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Clock;
import nhipngay.cong.CongNoiBo;
import nhipngay.hengio.BoHenGio;
import nhipngay.hengio.KhoNhac;
import nhipngay.luutru.Kho;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HenGioApiTest {
    @TempDir Path thuMuc;
    private final HttpClient khach = HttpClient.newHttpClient();
    private CongNoiBo cong;
    private Kho cauHinh;
    private String cookie;

    @BeforeEach void mo() throws Exception {
        cong = new CongNoiBo();
        cauHinh = new Kho(thuMuc.resolve("cau-hinh.json"));
        BoHenGio bo = new BoHenGio(cauHinh, new Kho(thuMuc.resolve("hen-gio.json")), Clock.systemDefaultZone(), e -> { }, e -> { });
        new HenGioApi(bo, new KhoNhac(thuMuc.resolve("nhac"))).dangKy(cong);
        cookie = khach.send(HttpRequest.newBuilder(URI.create(cong.diaChi("bao-thuc"))).build(), HttpResponse.BodyHandlers.discarding())
                .headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterEach void dong() {
        cong.close();
    }

    private HttpResponse<String> gui(String ten, String than) throws Exception {
        return khach.send(yeuCau(ten).POST(HttpRequest.BodyPublishers.ofString(than)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder yeuCau(String ten) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + ten)).header("Cookie", cookie);
    }

    @Test void themNgheCoTuaRoiXoa() throws Exception {
        String id = JsonParser.parseString(gui("nhac/them?ten=B%C3%A0i%20h%C3%A1t.mp3", "0123456789").body()).getAsJsonObject().get("id").getAsString();
        assertTrue(khach.send(yeuCau("nhac").build(), HttpResponse.BodyHandlers.ofString()).body().contains("Bài hát"));
        HttpResponse<String> r = khach.send(yeuCau("nhac/nghe?id=" + id).header("Range", "bytes=3-5").build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(206, r.statusCode());
        assertEquals("345", r.body());
        assertEquals("audio/mpeg", r.headers().firstValue("Content-Type").orElseThrow());
        cauHinh.ghi("baoThuc", JsonParser.parseString("[{id:'a',am:'" + id + "'}]"));
        assertEquals("{\"daDoi\":1}", gui("nhac/xoa", "{\"id\":\"" + id + "\"}").body());
        assertEquals(404, khach.send(yeuCau("nhac/nghe?id=" + id).build(), HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    @Test void loiBangTiengViet() throws Exception {
        HttpResponse<String> r = gui("nhac/them?ten=a.exe", "x");
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("Chỉ nhận nhạc"));
        assertTrue(gui("chuong/hoan", "{\"id\":\"la\"}").body().contains("Mục này không còn nữa"));
        assertEquals(400, gui("chuong/tat", "{}").statusCode());
    }
}
