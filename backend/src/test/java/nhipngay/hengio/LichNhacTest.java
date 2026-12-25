package nhipngay.hengio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Bốn bài đầu cùng trường hợp với frontend/src/tinh-nang/lich/du-lieu.test.js. 2026-12-25 là thứ Sáu. */
class LichNhacTest {
    private static final ZoneId MUI = ZoneId.of("Asia/Ho_Chi_Minh");

    private static JsonObject l(String them) {
        JsonObject o = JsonParser.parseString("{id:'1',ngay:'2026-12-25',bd:60,kt:120,lap:'khong'}").getAsJsonObject();
        JsonParser.parseString("{" + them + "}").getAsJsonObject().entrySet().forEach(e -> o.add(e.getKey(), e.getValue()));
        return o;
    }

    private static boolean co(JsonObject l, String ngay) {
        return LichNhac.coTrongNgay(l, LocalDate.parse(ngay));
    }

    private static List<String> nhac(String lich, long truoc, String tu, String den) {
        return LichNhac.canNhac(JsonParser.parseString(lich), truoc, ms(tu), ms(den), MUI).stream().map(LichNhac.Nhac::id).toList();
    }

    private static long ms(String s) {
        return LocalDateTime.parse(s).atZone(MUI).toInstant().toEpochMilli();
    }

    @Test void motLanChiODungNgay() {
        assertTrue(co(l(""), "2026-12-25"));
        assertFalse(co(l(""), "2027-01-01"));
    }

    @Test void hangTuanDungThuKhongTinhNgayTruocKhiTao() {
        assertTrue(co(l("lap:'tuan'"), "2027-01-01"));
        assertFalse(co(l("lap:'tuan'"), "2026-12-18"));
    }

    @Test void lapTheoCacThuVaBoMotNgayLe() {
        JsonObject x = l("lap:[1,5],boQua:['2026-12-28']");
        assertFalse(co(x, "2026-12-28"));
        assertTrue(co(x, "2027-01-04"));
        assertFalse(co(x, "2027-01-05"));
    }

    @Test void xepTheoGio() {
        assertEquals(List.of("a", "b"), nhac("[" + l("id:'b',bd:90") + "," + l("id:'a'") + "]", 0, "2026-12-25T00:30", "2026-12-25T02:00"));
    }

    @Test void hangNgayVaChuNhat() {
        assertTrue(co(l("lap:'ngay'"), "2027-02-28"));
        assertTrue(co(l("lap:[0]"), "2026-12-27"));
    }

    @Test void nhacTruocQuaNuaDemQuaNamMoi() {
        assertEquals(List.of("1"), nhac("[" + l("ngay:'2027-01-01',bd:5") + "]", 10, "2026-12-31T23:54", "2026-12-31T23:55"));
    }

    @Test void lichHongKhongChanLichKhac() {
        assertEquals(List.of("1"), nhac("[{id:'x'},{id:'y',ngay:'sai',bd:60},5," + l("") + "]", 0, "2026-12-25T00:59", "2026-12-25T01:00"));
    }
}
