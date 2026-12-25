package nhipngay.luutru;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KhoTest {
    @TempDir Path thuMuc;

    @Test void moLaiVanConDuLieu() {
        Path t = thuMuc.resolve("con/cau-hinh.json");
        new Kho(t).ghi("ten", new JsonPrimitive("Hoàng hôn bên hồ"));
        assertEquals("Hoàng hôn bên hồ", new Kho(t).doc("ten").getAsString());
    }

    @Test void tepHongThiLayBanTruocVaGiuTepHong() throws Exception {
        Path t = thuMuc.resolve("cau-hinh.json");
        Kho k = new Kho(t);
        k.ghi("a", new JsonPrimitive(1));
        k.ghi("a", new JsonPrimitive(2));
        Files.writeString(t, "{\"a\": 3, \"b");
        assertEquals(1, new Kho(t).doc("a").getAsInt());
        assertTrue(Files.exists(thuMuc.resolve("cau-hinh.json.hong")));
    }

    @Test void chiBaoKhiGiaTriDoi() {
        List<String> nhan = new ArrayList<>();
        Kho k = new Kho(thuMuc.resolve("cau-hinh.json"));
        k.nghe((khoa, v) -> nhan.add(khoa + "=" + v));
        k.ghi("a", new JsonPrimitive(1));
        k.ghi("a", new JsonPrimitive(1));
        assertEquals(List.of("a=1"), nhan);
    }
}
