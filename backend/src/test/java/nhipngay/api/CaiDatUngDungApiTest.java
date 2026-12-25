package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import nhipngay.cong.CongNoiBo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CaiDatUngDungApiTest {
    private final HttpClient khach = HttpClient.newHttpClient();
    private CongNoiBo cong;
    private String cookie;

    @BeforeEach void mo() throws Exception {
        cong = new CongNoiBo();
        new CaiDatUngDungApi(v -> { }).dangKy(cong);
        cookie = khach.send(HttpRequest.newBuilder(URI.create(cong.diaChi("nen"))).build(), HttpResponse.BodyHandlers.discarding()).headers().firstValue("Set-Cookie").orElseThrow().split(";")[0];
    }

    @AfterEach void dong() {
        cong.close();
    }

    private HttpResponse<String> goi(String ten, String than) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/cai-dat-ung-dung/" + ten)).header("Cookie", cookie);
        if (than != null) b.POST(HttpRequest.BodyPublishers.ofString(than));
        return khach.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void biTuChoi(String ten, String than, String chu) throws Exception {
        HttpResponse<String> r = goi(ten, than);
        assertEquals(400, r.statusCode(), r.body());
        assertTrue(r.body().contains(chu), r.body());
    }

    @Test void lietKeCoIdCuaJavaVaKhongLoDongLenh() throws Exception {
        String b = goi("da-cai", null).body();
        assertTrue(b.contains("\"id\":\"r:"));
        assertTrue(!b.contains("--uninstall") && !b.toLowerCase().contains("msiexec"));
        assertEquals("[]", goi("viec", null).body());
        assertTrue(goi("tep", null).body().contains("thuMuc"));
    }

    @Test void chiNhanIdDaPhatRa() throws Exception {
        biTuChoi("go", "{\"id\":\"C:\\\\Windows\\\\System32\\\\calc.exe\"}", "Không còn thấy");
        biTuChoi("go", "{}", "Thiếu id");
        biTuChoi("cai", "{\"id\":\"winget:Git.Git\",\"dongY\":true}", "Hãy tìm lại");
        assertEquals(404, goi("anh?id=r:la", null).statusCode());
    }

    @Test void chuaDongYThiKhongCai() throws Exception {
        biTuChoi("cai", "{\"id\":\"winget:Git.Git\"}", "đồng ý");
        biTuChoi("cap-nhat", "{\"id\":[\"winget:Git.Git\"],\"dongY\":false}", "đồng ý");
    }

    @Test void tepLaBiTuChoi() throws Exception {
        biTuChoi("mo-tep", "{\"duong\":\"C:\\\\Windows\\\\win.ini\"}", "Chỉ mở được");
        biTuChoi("mo-tep", "{\"duong\":\"https://vi-du.vn/a.exe\"}", "đường dẫn đầy đủ");
    }
}
