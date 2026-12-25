package nhipngay.api;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import nhipngay.cong.CongNoiBo;
import nhipngay.windows.XemTep;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Gọi qua cổng thật như giao diện gọi. */
class TepApiTest {
    private final HttpClient khach = HttpClient.newHttpClient();
    @TempDir Path t;
    private CongNoiBo cong;
    private String cookie;

    @BeforeEach void mo() throws Exception {
        cong = new CongNoiBo();
        new TepApi().dangKy(cong);
        cookie = khach.send(HttpRequest.newBuilder(URI.create(cong.diaChi("tep"))).build(), HttpResponse.BodyHandlers.discarding())
                .headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterEach void dong() {
        cong.close();
    }

    private HttpResponse<String> goi(String duong, JsonObject than) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + duong)).header("Cookie", cookie);
        return khach.send((than == null ? b : b.POST(HttpRequest.BodyPublishers.ofString(than.toString()))).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static JsonObject o(String khoa, Object gt) {
        JsonObject o = new JsonObject();
        o.addProperty(khoa, gt.toString());
        return o;
    }

    private static JsonArray mang(Object... ds) {
        JsonArray a = new JsonArray();
        for (Object x : ds) a.add(x.toString());
        return a;
    }

    private static String q(Path p) {
        return "?duong=" + URLEncoder.encode(p.toString(), StandardCharsets.UTF_8);
    }

    @Test void xemThuMucQuaCong() throws Exception {
        Path f = Files.writeString(t.resolve("Ghi chú.txt"), "chào");
        JsonObject r = JsonParser.parseString(goi("tep/xem", o("duong", t)).body()).getAsJsonObject();
        assertEquals(t.getParent().toString(), r.get("cha").getAsString());
        assertEquals("Ghi chú.txt", r.getAsJsonArray("muc").get(0).getAsJsonObject().get("ten").getAsString());
        assertTrue(goi("tep/chu" + q(f), null).body().contains("chào"));
    }

    @Test void loiLaCauTiengViet() throws Exception {
        HttpResponse<String> r = goi("tep/xem", o("duong", t.resolve("mất")));
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("Không còn thấy"), r.body());
        JsonObject xoa = new JsonObject();
        xoa.add("duong", mang("C:\\Windows\\win.ini"));
        r = goi("tep/xoa", xoa);
        assertEquals(400, r.statusCode());
        assertTrue(r.body().contains("của Windows"), r.body());
    }

    @Test void moChuongTrinhMaChuaHoiThiChiHoiLai() throws Exception {
        Path p = Files.writeString(t.resolve("a.cmd"), "@echo x> chay.txt");
        assertEquals("{\"canXacNhan\":true}", goi("tep/mo", o("duong", p)).body());
        JsonObject quanTri = o("duong", p);
        quanTri.addProperty("quanTri", true);
        assertEquals("{\"canXacNhan\":true}", goi("tep/mo", quanTri).body());
        Thread.sleep(300);
        assertFalse(Files.exists(t.resolve("chay.txt")));
    }

    @Test void noiDungKhongTraTrangWebChayDuoc() throws Exception {
        for (String ten : List.of("a.html", "a.svg", "a.js")) {
            HttpResponse<String> r = goi("tep/noi-dung" + q(Files.writeString(t.resolve(ten), "<script>1</script>")), null);
            assertEquals("text/plain; charset=utf-8", r.headers().firstValue("Content-Type").orElseThrow(), ten);
        }
        for (String ten : List.of("a.dll", "khong-duoi"))
            assertEquals(404, goi("tep/noi-dung" + q(Files.writeString(t.resolve(ten), "x")), null).statusCode());
    }

    @Test void chepQuaCongTraKetQua() throws Exception {
        Path den = Files.createDirectory(t.resolve("den"));
        JsonObject v = o("den", den);
        v.add("tu", mang(Files.writeString(t.resolve("a.txt"), "A")));
        assertTrue(JsonParser.parseString(goi("tep/chep", v).body()).getAsJsonObject().get("ketThuc").getAsBoolean());
        assertEquals("A", Files.readString(den.resolve("a.txt")));
    }

    @Test void manHinhAnDuoiLoiTatVaChiBaoKhiDoi() {
        List<XemTep.Muc> ds = new ArrayList<>(List.of(muc("Trò chơi.LNK", false), muc("a.docx", false), muc("b.url", true)));
        JsonArray a = ManHinhTepApi.doi(ds).getAsJsonArray();
        assertEquals(List.of("Trò chơi", "a.docx", "b.url"), a.asList().stream().map(x -> x.getAsJsonObject().get("ten").getAsString()).toList());
        assertEquals("folder", a.get(2).getAsJsonObject().get("hinh").getAsString());

        ManHinhTepApi api = new ManHinhTepApi();
        List<JsonElement> tin = new ArrayList<>();
        api.soat(() -> ds, tin::add);
        api.soat(() -> ds, tin::add);
        assertEquals(1, tin.size());
        ds.remove(0);
        api.soat(() -> ds, tin::add);
        assertEquals(2, tin.size());
    }

    private static XemTep.Muc muc(String ten, boolean thuMuc) {
        return new XemTep.Muc(ten, "C:\\x\\" + ten, thuMuc, 1, 1, null);
    }
}
