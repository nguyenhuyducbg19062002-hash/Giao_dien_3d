package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import nhipngay.cong.CongNoiBo;
import nhipngay.windows.CuaSoDangMo;
import nhipngay.windows.UngDung;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Chạy trên Windows thật nhưng chỉ đọc, không mở và không đụng cửa sổ nào. */
class UngDungApiTest {
    private static final HttpClient KHACH = HttpClient.newHttpClient();
    private static CongNoiBo cong;
    private static String cookie;

    @BeforeAll static void mo() throws Exception {
        cong = new CongNoiBo();
        UngDung ungDung = new UngDung();
        new UngDungApi(ungDung, new CuaSoDangMo(ungDung)).dangKy(cong);
        cookie = KHACH.send(HttpRequest.newBuilder(URI.create(cong.diaChi("nen"))).build(), HttpResponse.BodyHandlers.discarding())
                .headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterAll static void dong() {
        cong.close();
    }

    private static HttpRequest.Builder goi(String ten) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + ten)).header("Cookie", cookie);
    }

    private static void tuChoi(String ten, String than, String loi) throws Exception {
        HttpResponse<String> r = KHACH.send(goi(ten).POST(HttpRequest.BodyPublishers.ofString(than)).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(400, r.statusCode(), than + " -> " + r.body());
        assertTrue(r.body().contains(loi), r.body());
    }

    @Test void lietKeUngDungKemBieuTuong() throws Exception {
        JsonArray a = JsonParser.parseString(KHACH.send(goi("ung-dung").build(), HttpResponse.BodyHandlers.ofString()).body()).getAsJsonArray();
        String id = a.get(0).getAsJsonObject().get("id").getAsString();
        assertTrue(id.startsWith("w:"));
        HttpResponse<byte[]> r = KHACH.send(goi("anh/ung-dung?id=" + java.net.URLEncoder.encode(id, "UTF-8")).build(), HttpResponse.BodyHandlers.ofByteArray());
        assertEquals("image/png", r.headers().firstValue("Content-Type").orElseThrow());
        assertEquals((byte) 'P', r.body()[1]);
    }

    @Test void chiMoUngDungCoTrongDanhSach() throws Exception {
        for (String id : new String[] {"w:C:\\\\Windows\\\\System32\\\\shutdown.exe", "shell:Startup", "w:..\\\\x", ""})
            tuChoi("ung-dung/mo", "{\"id\":\"" + id + "\"}", "không còn trên máy");
        tuChoi("ung-dung/mo", "{}", "Thiếu id");
        tuChoi("ung-dung/mo", "[]", "Thiếu id");
    }

    @Test void chiNhanCuaSoCoTrongDanhSach() throws Exception {
        for (String tay : new String[] {"1", "-1", "65535", "abc", "99999999999999999999"})
            tuChoi("dang-mo", "{\"tay\":\"" + tay + "\",\"viec\":\"dong\"}", "đã đóng");
    }

    @Test void oChiaSaiThiTuChoiTruocKhiMoGi() throws Exception {
        tuChoi("chia/xep", "{}", "Chọn từ 1 đến 9");
        tuChoi("chia/xep", "{\"o\":[]}", "Chọn từ 1 đến 9");
        tuChoi("chia/xep", "{\"o\":[{\"ungDung\":\"w:x\",\"x\":0.5,\"y\":0,\"w\":0.6,\"h\":1}]}", "Ô chia màn hình không đúng");
        tuChoi("chia/xep", "{\"o\":[{\"ungDung\":\"w:x\",\"x\":\"a\",\"y\":0,\"w\":0.6,\"h\":1}]}", "Ô chia màn hình không đúng");
        tuChoi("chia/xep", "{\"o\":[{\"ungDung\":\"w:x\",\"x\":0,\"y\":0,\"w\":0.5,\"h\":1}]}", "không còn trên máy");
    }
}
