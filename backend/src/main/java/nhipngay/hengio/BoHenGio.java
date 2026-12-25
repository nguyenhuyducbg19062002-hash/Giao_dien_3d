package nhipngay.hengio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.time.Clock;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import nhipngay.luutru.Kho;

/** Báo thức, nhắc nhở và nhắc trước lịch. App gọi nhip() mỗi giây, kể cả khi không có cửa sổ nào mở. */
public final class BoHenGio {
    private static final long PHUT = 60_000;
    private static final long LO = 5 * PHUT;
    private static final long LUI_NHIEU = 120 * PHUT;
    private static final int BAO_LAI_TOI_DA = 3;
    private static final int NHAC_LAI = 10;
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("HH:mm");

    private record LanReo(JsonObject muc, long luc) {}

    private final Kho cauHinh;
    private final Kho trangThai;
    private final Clock dongHo;
    private final HangChuong chuong;
    private final HopThongBao thongBao;
    private final DaBao daBao;
    private long moc;
    private long mocDaLuu;

    /** trangThai: tệp riêng cho mốc kiểm cuối, tách khỏi cấu hình vì ghi mỗi phút. */
    public BoHenGio(Kho cauHinh, Kho trangThai, Clock dongHo, Consumer<JsonElement> hienChuong, Consumer<JsonElement> hienThongBao) {
        this.cauHinh = cauHinh;
        this.trangThai = trangThai;
        this.dongHo = dongHo;
        chuong = new HangChuong(trangThai, hienChuong);
        thongBao = new HopThongBao(cauHinh, hienThongBao);
        daBao = new DaBao(trangThai);
        moc = DocJson.so(trangThai.tatCa(), "moc", dongHo.millis());
        mocDaLuu = moc;
        List<JsonObject> conDo = chuong.layHet();
        if (conDo.isEmpty()) return;
        List<JsonObject> ds = baoThuc();
        for (JsonObject r : conDo) ds.add(banBaoLai(r, DocJson.so(r, "gioReo", moc), DocJson.so(r, "lan", 0)));
        luuBaoThuc(ds);
    }

    public synchronized void nhip() {
        long bayGio = dongHo.millis();
        if (bayGio < moc) luiGio(bayGio);
        long tu = moc;
        moc = bayGio;
        soatChuong(bayGio);
        xetBaoThuc(tu, bayGio);
        xetLich(tu, bayGio);
        if (moc - mocDaLuu >= PHUT || moc < mocDaLuu) luuMoc();
    }

    /** Tắt báo thức đang reo. */
    public synchronized void tat(String id) {
        if (chuong.dangReo(id)) chuong.sangCaiSau(dongHo.millis());
    }

    /** Hoãn báo thức đang reo, hoặc nhắc lại một thông báo. Trả về giờ sẽ báo, -1 khi không còn mục đó. */
    public synchronized long hoan(String id) {
        long bayGio = dongHo.millis();
        if (chuong.dangReo(id)) {
            JsonObject r = chuong.dangReo();
            return baoLai(r, bayGio, DocJson.so(r, "lan", 0));
        }
        String ten = thongBao.daXem(id);
        if (ten == null) return GioReo.KHONG;
        JsonObject x = new JsonObject();
        x.addProperty("k", "nn");
        x.addProperty("ten", ten);
        long luc = bayGio + NHAC_LAI * PHUT;
        them(banBaoLai(x, luc, 0));
        return luc;
    }

    /** Giờ reo của báo thức gần nhất để đặt đánh thức máy, -1 khi không có. */
    public synchronized long keTiep() {
        long bayGio = dongHo.millis();
        return baoThuc().stream().filter(x -> dangBat(x) && laBaoThuc(x)).mapToLong(x -> GioReo.keTiep(x, bayGio, dongHo.getZone()))
                .filter(t -> t > 0).min().orElse(GioReo.KHONG);
    }

    public synchronized boolean dangReo() {
        return chuong.dangReo() != null;
    }

    /** Nhạc bị xóa: báo thức dùng nó về chuông nhẹ. Trả về số báo thức đã đổi. */
    public synchronized int boNhac(String id) {
        List<JsonObject> ds = baoThuc();
        int n = 0;
        for (JsonObject x : ds) {
            if (!DocJson.chu(x, "am", "").equals(id)) continue;
            x.addProperty("am", "nhe");
            n++;
        }
        if (n > 0) luuBaoThuc(ds);
        return n;
    }

    static long phutBaoLai(JsonObject x) {
        return Math.max(1, Math.min(120, DocJson.so(x, "lai", 5)));
    }

    /** Đồng hồ bị chỉnh lùi: việc hẹn theo độ dài (báo lại) lùi theo; lùi ít thì báo thức vừa reo không reo lần nữa. */
    private void luiGio(long bayGio) {
        long lech = moc - bayGio;
        moc = bayGio;
        chuong.luiGio(lech);
        if (lech > LUI_NHIEU) daBao.quenHet();
        if (lech < PHUT) return;
        List<JsonObject> ds = baoThuc();
        for (JsonObject x : ds) if (DocJson.dung(x, "tam", false)) x.addProperty("luc", DocJson.so(x, "luc", bayGio) - lech);
        luuBaoThuc(ds);
    }

    private void soatChuong(long bayGio) {
        while (chuong.dangReo() != null && chuong.daReo(bayGio) >= HangChuong.REO_TOI_DA) {
            JsonObject r = chuong.dangReo();
            boolean mayVuaNgu = chuong.daReo(bayGio) >= HangChuong.REO_TOI_DA + LO;
            long lan = DocJson.so(r, "lan", 0);
            if (mayVuaNgu) for (JsonObject x : chuong.layHet()) baoLo(x, DocJson.so(x, "gioReo", bayGio), bayGio);
            else if (lan < BAO_LAI_TOI_DA) baoLai(r, bayGio, lan + 1);
            else {
                thongBao.them("Đã lỡ báo thức", ten(r) + ", đã báo lại 3 lần", "alarm-clock", bayGio);
                chuong.sangCaiSau(bayGio);
            }
        }
    }

    private void xetBaoThuc(long tu, long bayGio) {
        List<JsonObject> ds = baoThuc();
        List<LanReo> denGio = new ArrayList<>();
        boolean doi = false;
        for (JsonObject x : List.copyOf(ds)) {
            if (!dangBat(x)) continue;
            long luc = GioReo.lanCuoi(x, bayGio, dongHo.getZone());
            boolean lap = GioReo.lap(x);
            if (luc < 0 || lap && luc <= tu) continue;
            if (!daBao.co(DocJson.chu(x, "id", ""), luc)) denGio.add(new LanReo(x, luc));
            if (lap) continue;
            doi = true;
            if (DocJson.dung(x, "tam", false)) ds.remove(x);
            else x.addProperty("bat", false);
        }
        denGio.sort(Comparator.comparingLong(LanReo::luc));
        for (LanReo n : denGio) bao(n.muc, n.luc, bayGio);
        if (doi) DocJson.ghiNeuDuoc(cauHinh, "baoThuc", DocJson.thanhMang(ds));
    }

    private void bao(JsonObject x, long luc, long bayGio) {
        daBao.ghi(DocJson.chu(x, "id", ""), luc, bayGio);
        if (bayGio - luc > LO) baoLo(x, luc, bayGio);
        else if (laBaoThuc(x)) chuong.them(x, luc, bayGio);
        else thongBao.them(ten(x), "Nhắc nhở lúc " + gio(luc, bayGio), "bell", bayGio);
    }

    private void baoLo(JsonObject x, long luc, long bayGio) {
        boolean bt = laBaoThuc(x);
        thongBao.them(bt ? "Đã lỡ báo thức" : "Đã lỡ nhắc nhở", ten(x) + " lúc " + gio(luc, bayGio), bt ? "alarm-clock" : "bell", bayGio);
    }

    private void xetLich(long tu, long bayGio) {
        long truoc = thongBao.truoc();
        if (truoc < 0) return;
        for (LichNhac.Nhac n : LichNhac.canNhac(cauHinh.doc("lich"), truoc, tu, bayGio, dongHo.getZone())) {
            String khoa = "l:" + n.id();
            if (daBao.co(khoa, n.batDau())) continue;
            daBao.ghi(khoa, n.batDau(), bayGio);
            long con = Math.floorDiv(n.batDau() - bayGio + PHUT - 1, PHUT);
            if (bayGio - n.batDau() > LO) thongBao.them("Đã lỡ lịch", n.ten() + " lúc " + gio(n.batDau(), bayGio), n.hinh(), bayGio);
            else thongBao.them(n.ten(), con > 0 ? "Bắt đầu lúc " + gio(n.batDau(), bayGio) + ", còn " + con + " phút" : "Bắt đầu ngay bây giờ", n.hinh(), bayGio);
        }
    }

    private long baoLai(JsonObject r, long bayGio, long lan) {
        long luc = bayGio + phutBaoLai(r) * PHUT;
        them(banBaoLai(r, luc, lan));
        chuong.sangCaiSau(bayGio);
        return luc;
    }

    private static JsonObject banBaoLai(JsonObject goc, long luc, long lan) {
        JsonObject x = new JsonObject();
        for (String k : List.of("k", "ten", "am", "lai")) if (goc.has(k)) x.add(k, goc.get(k));
        x.addProperty("id", "b" + UUID.randomUUID());
        x.addProperty("bat", true);
        x.addProperty("lan", lan);
        x.addProperty("luc", luc);
        x.addProperty("tam", true);
        return x;
    }

    private void them(JsonObject x) {
        List<JsonObject> ds = baoThuc();
        ds.add(x);
        luuBaoThuc(ds);
    }

    private List<JsonObject> baoThuc() {
        return DocJson.cacMuc(cauHinh.doc("baoThuc"));
    }

    private void luuBaoThuc(List<JsonObject> ds) {
        cauHinh.ghi("baoThuc", DocJson.thanhMang(ds));
    }

    private void luuMoc() {
        DocJson.ghiNeuDuoc(trangThai, "moc", new JsonPrimitive(moc));
        mocDaLuu = moc;
    }

    private String gio(long luc, long bayGio) {
        ZonedDateTime l = Instant.ofEpochMilli(luc).atZone(dongHo.getZone());
        boolean homNay = l.toLocalDate().equals(Instant.ofEpochMilli(bayGio).atZone(dongHo.getZone()).toLocalDate());
        return GIO.format(l) + (homNay ? "" : " ngày " + l.getDayOfMonth() + "/" + l.getMonthValue());
    }

    private static boolean dangBat(JsonObject x) {
        return DocJson.dung(x, "bat", true);
    }

    private static boolean laBaoThuc(JsonObject x) {
        return !DocJson.chu(x, "k", "bt").equals("nn");
    }

    private static String ten(JsonObject x) {
        String t = DocJson.chu(x, "ten", "").strip();
        return t.isEmpty() ? laBaoThuc(x) ? "Báo thức" : "Nhắc nhở" : t;
    }
}
