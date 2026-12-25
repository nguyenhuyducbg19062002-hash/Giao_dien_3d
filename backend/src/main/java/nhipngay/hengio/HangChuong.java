package nhipngay.hengio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import nhipngay.luutru.Kho;

/** Báo thức đang reo và các báo thức chờ sau nó. Lưu xuống đĩa để app tắt giữa chừng thì lần sau còn biết. */
final class HangChuong {
    static final long REO_TOI_DA = 180_000;
    /** Trang tự đóng sớm hơn Java một chút, để lệnh đóng không ẩn nhầm báo thức kế tiếp. */
    private static final int GIAY_TREN_TRANG = 177;
    private static final String KHOA = "dangReo";
    private final Kho trangThai;
    private final Consumer<JsonElement> hien;
    private final List<JsonObject> hang;

    HangChuong(Kho trangThai, Consumer<JsonElement> hien) {
        this.trangThai = trangThai;
        this.hien = hien;
        hang = DocJson.cacMuc(trangThai.doc(KHOA));
    }

    /** Lấy hết ra: báo thức còn dở của lần chạy trước, hoặc cả hàng khi máy vừa ngủ dậy. */
    List<JsonObject> layHet() {
        List<JsonObject> ra = List.copyOf(hang);
        hang.clear();
        if (!ra.isEmpty()) luu();
        return ra;
    }

    void them(JsonObject baoThuc, long gioReo, long bayGio) {
        JsonObject r = baoThuc.deepCopy();
        r.addProperty("id", "r" + UUID.randomUUID());
        r.addProperty("gioReo", gioReo);
        hang.add(r);
        if (hang.size() == 1) reo(bayGio);
        else {
            luu();
            hien(hang.get(0));
        }
    }

    JsonObject dangReo() {
        return hang.isEmpty() ? null : hang.get(0);
    }

    boolean dangReo(String id) {
        return !hang.isEmpty() && DocJson.chu(hang.get(0), "id", "").equals(id);
    }

    void sangCaiSau(long bayGio) {
        hang.remove(0);
        if (hang.isEmpty()) luu();
        else reo(bayGio);
    }

    long daReo(long bayGio) {
        return bayGio - DocJson.so(hang.get(0), "batDau", bayGio);
    }

    void luiGio(long lech) {
        for (JsonObject r : hang)
            for (String k : List.of("batDau", "gioReo"))
                if (r.has(k)) r.addProperty(k, r.get(k).getAsLong() - lech);
        if (!hang.isEmpty()) luu();
    }

    private void reo(long bayGio) {
        hang.get(0).addProperty("batDau", bayGio);
        luu();
        hien(hang.get(0));
    }

    private void hien(JsonObject r) {
        JsonObject o = new JsonObject();
        o.add("id", r.get("id"));
        o.addProperty("ten", DocJson.chu(r, "ten", ""));
        o.addProperty("am", DocJson.chu(r, "am", "nhe"));
        o.addProperty("lai", BoHenGio.phutBaoLai(r));
        o.addProperty("lan", DocJson.so(r, "lan", 0));
        o.addProperty("con", hang.size() - 1);
        o.addProperty("giay", GIAY_TREN_TRANG);
        hien.accept(o);
    }

    private void luu() {
        DocJson.ghiNeuDuoc(trangThai, KHOA, DocJson.thanhMang(hang));
    }
}
