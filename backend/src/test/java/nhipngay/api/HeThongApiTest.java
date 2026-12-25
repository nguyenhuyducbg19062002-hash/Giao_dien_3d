package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.luutru.Kho;
import nhipngay.windows.AnhSangDem;
import nhipngay.windows.DoSang;
import nhipngay.windows.Nguon;
import nhipngay.windows.TrangThaiMay;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HeThongApiTest {
    private static JsonObject o(String s) {
        return JsonParser.parseString(s).getAsJsonObject();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"muc\":-1}", "{\"muc\":101}", "{\"muc\":null}", "{\"muc\":\"50\"}", "{\"muc\":[1]}"})
    void mucSaiThiTuChoi(String s) {
        assertThrows(YeuCauSai.class, () -> HeThongApi.muc(o(s)));
    }

    @Test void mucDungThiNhan() {
        assertEquals(0, HeThongApi.muc(o("{\"muc\":0}")));
        assertEquals(100, HeThongApi.muc(o("{\"muc\":100}")));
    }

    /** Đọc máy thật qua đúng đường giao diện đi. Lệnh ghi ở đây đều phải bị từ chối. */
    @Test
    @EnabledIfSystemProperty(named = "thu-that", matches = "co")
    void goiQuaCong(@TempDir Path tam) throws Exception {
        try (CongNoiBo cong = new CongNoiBo()) {
            new HeThongApi(new TrangThaiMay(), new DoSang(), new AnhSangDem(new Kho(tam.resolve("t.json"))), new Nguon()).dangKy(cong);
            HttpClient h = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
            h.send(HttpRequest.newBuilder(URI.create(cong.diaChi("khay"))).build(), HttpResponse.BodyHandlers.ofString());
            for (String t : new String[] {"trang-thai-may", "am-luong/ung-dung", "do-sang", "chay-ngam"}) {
                HttpResponse<String> r = h.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + t)).build(), HttpResponse.BodyHandlers.ofString());
                System.out.println(t + " " + r.body());
                assertEquals(200, r.statusCode());
            }
            String[][] sai = {{"am-luong", "{\"muc\":500}"}, {"do-sang", "{\"id\":\"la\",\"muc\":5}"}, {"chay-ngam/tat", "{\"id\":\"windows\"}"}, {"nguon", "{\"viec\":\"la\"}"}};
            for (String[] s : sai) {
                HttpRequest q = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + cong.cong() + "/api/" + s[0])).POST(HttpRequest.BodyPublishers.ofString(s[1])).build();
                HttpResponse<String> r = h.send(q, HttpResponse.BodyHandlers.ofString());
                System.out.println(s[0] + " " + r.body());
                assertEquals(400, r.statusCode());
            }
        }
    }

    @Test void thieuTruongThiTuChoi() {
        assertThrows(YeuCauSai.class, () -> HeThongApi.bat(o("{\"bat\":1}"), "bat"));
        assertThrows(YeuCauSai.class, () -> HeThongApi.chu(o("{\"id\":\"\"}"), "id"));
    }
}
