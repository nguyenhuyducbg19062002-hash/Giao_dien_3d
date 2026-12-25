package nhipngay.hengio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import nhipngay.luutru.Kho;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoHenGioTest {
    private static final ZoneId MUI = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final class DongHoGia extends Clock {
        private Instant luc;
        @Override public ZoneId getZone() { return MUI; }
        @Override public Clock withZone(ZoneId z) { return this; }
        @Override public Instant instant() { return luc; }
    }

    @TempDir Path thuMuc;
    private final DongHoGia gio = new DongHoGia();
    private final List<JsonObject> chuong = new ArrayList<>();
    private final List<JsonObject> noi = new ArrayList<>();
    private Kho cauHinh;
    private BoHenGio bo;

    @BeforeEach void mo() {
        den("2026-12-25T06:59:58");
        moLai();
    }

    private void moLai() {
        cauHinh = new Kho(thuMuc.resolve("cau-hinh.json"));
        bo = new BoHenGio(cauHinh, new Kho(thuMuc.resolve("hen-gio.json")), gio, e -> chuong.add(e.getAsJsonObject()), e -> noi.add(e.getAsJsonObject()));
    }

    private void den(String luc) {
        gio.luc = LocalDateTime.parse(luc).atZone(MUI).toInstant();
    }

    private void nhip(String luc) {
        den(luc);
        bo.nhip();
    }

    /** Trôi từng giây như thật. */
    private void troi(int giay) {
        for (int i = 0; i < giay; i++) {
            gio.luc = gio.luc.plusSeconds(1);
            bo.nhip();
        }
    }

    private void dat(String khoa, String json) {
        cauHinh.ghi(khoa, JsonParser.parseString(json));
    }

    private static long ms(String luc) {
        return LocalDateTime.parse(luc).atZone(MUI).toInstant().toEpochMilli();
    }

    private String idReo() {
        return chuong.get(chuong.size() - 1).get("id").getAsString();
    }

    private List<String> daBao() {
        List<String> ra = new ArrayList<>();
        JsonElement ds = DocJson.doiTuong(cauHinh.doc("thongBao")).get("danhSach");
        for (JsonObject t : DocJson.cacMuc(ds)) ra.add(t.get("ten").getAsString() + "|" + t.get("noiDung").getAsString());
        return ra;
    }

    private static final String HANG_NGAY = "[{id:'a',k:'bt',ten:'Dậy',bat:true,am:'sang',lai:10,time:'07:00',ngay:[0,1,2,3,4,5,6]}]";

    @Test void reoDungGioMotLanMoiNgay() {
        dat("baoThuc", HANG_NGAY);
        troi(1);
        assertEquals(0, chuong.size());
        troi(1);
        assertEquals("Dậy", chuong.get(0).get("ten").getAsString());
        assertEquals("sang", chuong.get(0).get("am").getAsString());
        bo.tat(idReo());
        assertFalse(bo.dangReo());
        troi(120);
        assertEquals(1, chuong.size());
        nhip("2026-12-26T06:59:59");
        nhip("2026-12-26T07:00:00");
        assertEquals(2, chuong.size());
    }

    @Test void chiReoDungThuVaKhongReoKhiTat() {
        dat("baoThuc", "[{id:'a',bat:true,time:'07:00',ngay:[6]},{id:'b',bat:false,time:'07:00',ngay:[5]}]");
        troi(5);
        assertEquals(0, chuong.size());
        nhip("2026-12-26T06:59:59");
        nhip("2026-12-26T07:00:01");
        assertEquals(1, chuong.size());
    }

    @Test void motLanReoXongThiTuTat() {
        dat("baoThuc", "[{id:'a',bat:true,luc:" + ms("2026-12-25T07:00:00") + "}]");
        troi(3);
        assertEquals(1, chuong.size());
        assertFalse(cauHinh.doc("baoThuc").getAsJsonArray().get(0).getAsJsonObject().get("bat").getAsBoolean());
    }

    @Test void mayNguLoIt5PhutVanReo() {
        dat("baoThuc", HANG_NGAY);
        nhip("2026-12-25T07:05:00");
        assertEquals(1, chuong.size());
    }

    @Test void mayNguLoLauChiBaoMotLan() {
        dat("baoThuc", HANG_NGAY);
        nhip("2026-12-28T09:00:00");
        assertEquals(0, chuong.size());
        assertEquals(List.of("Đã lỡ báo thức|Dậy lúc 07:00"), daBao());
    }

    @Test void appTatRoiMoLaiBaoPhanDaLo() {
        dat("baoThuc", "[{id:'a',bat:true,ten:'Một lần',luc:" + ms("2026-12-25T08:00:00") + "}]");
        bo.nhip();
        den("2026-12-26T09:00:00");
        moLai();
        bo.nhip();
        assertEquals(0, chuong.size());
        assertEquals(List.of("Đã lỡ báo thức|Một lần lúc 08:00 ngày 25/12"), daBao());
    }

    @Test void appMoLaiNgayKhongReoHaiLan() {
        dat("baoThuc", HANG_NGAY);
        troi(3);
        bo.tat(idReo());
        moLai();
        bo.nhip();
        assertEquals(1, chuong.size());
    }

    @Test void appTatLucDangReoThiMoLaiReoTiep() {
        dat("baoThuc", HANG_NGAY);
        troi(3);
        moLai();
        troi(1);
        assertEquals(2, chuong.size());
        assertEquals("Dậy", chuong.get(1).get("ten").getAsString());
    }

    @Test void dongHoLuiVaiPhutKhongReoLai() {
        dat("baoThuc", HANG_NGAY);
        troi(3);
        bo.tat(idReo());
        nhip("2026-12-25T06:50:00");
        nhip("2026-12-25T07:00:00");
        assertEquals(1, chuong.size());
    }

    @Test void dongHoLuiNhieuThiReoLai() {
        dat("baoThuc", HANG_NGAY);
        nhip("2026-12-25T07:00:00");
        bo.tat(idReo());
        nhip("2026-12-24T12:00:00");
        nhip("2026-12-25T06:59:59");
        nhip("2026-12-25T07:00:00");
        assertEquals(2, chuong.size());
    }

    @Test void dongHoLuiThiBaoLaiLuiTheo() {
        dat("baoThuc", HANG_NGAY);
        troi(2);
        bo.hoan(idReo());
        nhip("2026-12-25T05:00:00");
        nhip("2026-12-25T05:09:59");
        assertEquals(1, chuong.size());
        nhip("2026-12-25T05:10:00");
        assertEquals(2, chuong.size());
    }

    @Test void dongHoTienQuaGioReoThiBaoLo() {
        dat("baoThuc", HANG_NGAY);
        nhip("2026-12-25T11:00:00");
        assertEquals(0, chuong.size());
        assertEquals(1, daBao().size());
    }

    @Test void quaCuoiThangHai() {
        den("2027-02-28T07:00:01");
        moLai();
        dat("baoThuc", HANG_NGAY);
        assertEquals(ms("2027-03-01T07:00:00"), bo.keTiep());
        nhip("2027-03-01T07:00:00");
        assertEquals(1, chuong.size());
    }

    @Test void nuaDemNamMoi() {
        den("2026-12-31T23:59:59");
        moLai();
        dat("baoThuc", "[{id:'a',bat:true,time:'00:00',ngay:[5]}]");
        troi(1);
        assertEquals(1, chuong.size());
    }

    @Test void haiBaoThucCungLucXepHang() {
        dat("baoThuc", "[{id:'a',ten:'A',bat:true,time:'07:00',ngay:[5]},{id:'b',ten:'B',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        assertEquals("A", chuong.get(chuong.size() - 1).get("ten").getAsString());
        assertEquals(1, chuong.get(chuong.size() - 1).get("con").getAsInt());
        bo.tat(idReo());
        assertEquals("B", chuong.get(chuong.size() - 1).get("ten").getAsString());
        bo.tat("id-cu");
        assertTrue(bo.dangReo());
        bo.tat(idReo());
        assertFalse(bo.dangReo());
    }

    @Test void hoanGiuNguyenAmVaReoLaiSauNPhut() {
        dat("baoThuc", HANG_NGAY);
        troi(2);
        assertEquals(ms("2026-12-25T07:10:00"), bo.hoan(idReo()));
        assertEquals(ms("2026-12-25T07:10:00"), bo.keTiep());
        troi(599);
        assertEquals(1, chuong.size());
        troi(1);
        assertEquals(2, chuong.size());
        assertEquals("sang", chuong.get(1).get("am").getAsString());
        bo.tat(idReo());
        assertEquals(1, cauHinh.doc("baoThuc").getAsJsonArray().size(), "bản báo lại phải tự mất");
    }

    @Test void khongAiTatThiTuBaoLaiBaLanRoiGhiDaLo() {
        dat("baoThuc", HANG_NGAY);
        troi(2 + 4 * 180 + 3 * 600 + 700);
        assertEquals(List.of(0, 1, 2, 3), chuong.stream().map(x -> x.get("lan").getAsInt()).toList());
        assertEquals(List.of("Đã lỡ báo thức|Dậy, đã báo lại 3 lần"), daBao());
        assertFalse(bo.dangReo());
    }

    @Test void mayNguKhiDangReoThiKhongReoDonLucDay() {
        dat("baoThuc", "[{id:'a',ten:'A',bat:true,time:'07:00',ngay:[5]},{id:'b',ten:'B',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        int n = chuong.size();
        nhip("2026-12-25T10:00:00");
        assertEquals(n, chuong.size());
        assertEquals(List.of("Đã lỡ báo thức|B lúc 07:00", "Đã lỡ báo thức|A lúc 07:00"), daBao());
    }

    @Test void khongLamPhienVanGhiVaBaoThucVanReo() {
        dat("thongBao", "{imLang:true,truoc:10,danhSach:[]}");
        dat("baoThuc", "[{id:'a',bat:true,time:'07:00',ngay:[5]},{id:'n',k:'nn',ten:'Uống nước',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        assertEquals(1, chuong.size());
        assertEquals(0, noi.size());
        assertEquals(List.of("Uống nước|Nhắc nhở lúc 07:00"), daBao());
    }

    @Test void nhacTruocLichTheoSoPhutDaChon() {
        dat("lich", "[{id:'l',ngay:'2026-12-25',bd:430,kt:500,loai:'gym',ten:'Tập thân trên',lap:'khong'}]");
        troi(5);
        assertEquals(List.of("Tập thân trên|Bắt đầu lúc 07:10, còn 10 phút"), daBao());
        assertEquals("dumbbell", noi.get(0).getAsJsonArray("ds").get(0).getAsJsonObject().get("hinh").getAsString());
        dat("thongBao", "{truoc:-1}");
        dat("lich", "[{id:'m',ngay:'2026-12-25',bd:431,kt:500,lap:'khong'}]");
        troi(3000);
        assertEquals(List.of(), daBao());
    }

    @Test void lichDaQuaLucMayNguThiBaoLo() {
        dat("lich", "[{id:'l',ngay:'2026-12-25',bd:480,kt:500,ten:'Họp',lap:'ngay'}]");
        nhip("2026-12-25T10:00:00");
        assertEquals(List.of("Đã lỡ lịch|Họp lúc 08:00"), daBao());
    }

    @Test void nhacLaiThongBaoSau10Phut() {
        dat("baoThuc", "[{id:'n',k:'nn',ten:'Gọi mẹ',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        String id = noi.get(0).getAsJsonArray("ds").get(0).getAsJsonObject().get("id").getAsString();
        bo.hoan(id);
        troi(600);
        assertEquals(List.of("Gọi mẹ|Nhắc nhở lúc 07:10", "Gọi mẹ|Nhắc nhở lúc 07:00"), daBao());
        assertEquals(-1, bo.hoan("khong-co"));
    }

    @Test void haiThongBaoLienTiepGuiKemCaHai() {
        dat("baoThuc", "[{id:'n',k:'nn',ten:'A',bat:true,time:'07:00',ngay:[5]},{id:'m',k:'nn',ten:'B',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        assertEquals(2, noi.get(1).getAsJsonArray("ds").size());
    }

    @Test void danhSachGiuToiDa50() {
        den("2026-12-25T00:00:00");
        moLai();
        dat("baoThuc", "[{id:'n',k:'nn',ten:'A',bat:true,time:'07:00',ngay:[0,1,2,3,4,5,6]}]");
        for (int i = 0; i < 60; i++) {
            gio.luc = gio.luc.plus(Duration.ofDays(1));
            bo.nhip();
        }
        assertEquals(50, daBao().size());
    }

    @Test void mucHongKhongChanMucKhac() {
        dat("baoThuc", "[7,{},{id:'x',bat:true,time:'25:99',ngay:[5]},{id:'y',bat:true,time:null,ngay:['z']},{id:'a',ten:'Tốt',bat:true,time:'07:00',ngay:[5]}]");
        troi(2);
        assertEquals("Tốt", chuong.get(0).get("ten").getAsString());
    }

    @Test void khongLuuDuocVanReoVaKhongReoLapLai() throws Exception {
        dat("baoThuc", "[{id:'a',bat:true,luc:" + ms("2026-12-25T07:00:00") + "}]");
        java.nio.file.Files.createDirectories(thuMuc.resolve("cau-hinh.json.tam"));
        java.nio.file.Files.createDirectories(thuMuc.resolve("hen-gio.json.tam"));
        troi(10);
        assertEquals(1, chuong.size());
    }

    @Test void keTiepChiTinhBaoThucDangBat() {
        dat("baoThuc", "[{id:'n',k:'nn',bat:true,time:'07:30',ngay:[5]},{id:'t',bat:false,time:'07:40',ngay:[5]},{id:'a',bat:true,time:'06:00',ngay:[5]}]");
        assertEquals(ms("2027-01-01T06:00:00"), bo.keTiep());
        dat("baoThuc", "[]");
        assertEquals(-1, bo.keTiep());
    }

    @Test void xoaNhacThiVeChuongNhe() {
        dat("baoThuc", "[{id:'a',am:'n-1'},{id:'b',am:'gap'}]");
        assertEquals(1, bo.boNhac("n-1"));
        assertEquals("nhe", cauHinh.doc("baoThuc").getAsJsonArray().get(0).getAsJsonObject().get("am").getAsString());
    }
}
