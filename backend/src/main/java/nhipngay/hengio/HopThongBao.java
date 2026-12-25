package nhipngay.hengio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import nhipngay.luutru.Kho;

/** Danh sách thông báo trong cauHinh.thongBao và thẻ hiện nổi. */
final class HopThongBao {
    private static final int TOI_DA = 50;
    private static final long GIU_THE = 9_000;
    private final Kho cauHinh;
    private final Consumer<JsonElement> hien;
    private final List<JsonObject> vuaHien = new ArrayList<>();

    HopThongBao(Kho cauHinh, Consumer<JsonElement> hien) {
        this.cauHinh = cauHinh;
        this.hien = hien;
    }

    void them(String ten, String noiDung, String hinh, long bayGio) {
        JsonObject t = new JsonObject();
        t.addProperty("id", "t" + UUID.randomUUID());
        t.addProperty("t", bayGio);
        t.addProperty("ten", ten);
        t.addProperty("noiDung", noiDung);
        t.addProperty("hinh", hinh);
        t.addProperty("moi", true);
        List<JsonObject> ds = new ArrayList<>(danhSach());
        ds.add(0, t);
        luu(ds.subList(0, Math.min(ds.size(), TOI_DA)));
        if (DocJson.dung(thongBao(), "imLang", false)) return;
        hienNoi(t, bayGio);
    }

    /** Gửi kèm các thẻ vừa hiện: lần đầu trang còn đang tải nên chỉ nhận được lần gửi cuối. Trang bỏ thẻ trùng id. */
    private void hienNoi(JsonObject t, long bayGio) {
        vuaHien.removeIf(x -> Math.abs(bayGio - x.get("t").getAsLong()) > GIU_THE);
        vuaHien.add(t);
        JsonObject o = new JsonObject();
        o.add("ds", DocJson.thanhMang(vuaHien));
        hien.accept(o);
    }

    /** Tên thông báo, đồng thời đánh dấu đã xem. null là không có. */
    String daXem(String id) {
        String ten = null;
        List<JsonObject> ds = danhSach();
        for (JsonObject t : ds) {
            if (!DocJson.chu(t, "id", "").equals(id)) continue;
            t.addProperty("moi", false);
            ten = DocJson.chu(t, "ten", "Nhắc nhở");
        }
        if (ten != null) luu(ds);
        return ten;
    }

    long truoc() {
        return DocJson.so(thongBao(), "truoc", 10);
    }

    private JsonObject thongBao() {
        return DocJson.doiTuong(cauHinh.doc("thongBao"));
    }

    private List<JsonObject> danhSach() {
        return DocJson.cacMuc(thongBao().get("danhSach"));
    }

    private void luu(List<JsonObject> ds) {
        JsonObject o = thongBao();
        o.add("danhSach", DocJson.thanhMang(ds));
        DocJson.ghiNeuDuoc(cauHinh, "thongBao", o);
    }
}
