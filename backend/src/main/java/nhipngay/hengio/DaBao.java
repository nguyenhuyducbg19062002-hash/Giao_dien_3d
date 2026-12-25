package nhipngay.hengio;

import com.google.gson.JsonObject;
import java.util.List;
import nhipngay.luutru.Kho;

/** Lần báo gần nhất của từng mục, để đồng hồ lùi vài phút hay app mở lại thì không báo hai lần. */
final class DaBao {
    private static final long GIU = 24 * 3_600_000L;
    private static final String KHOA = "daReo";
    private final Kho trangThai;
    private JsonObject lanCuoi;

    DaBao(Kho trangThai) {
        this.trangThai = trangThai;
        lanCuoi = DocJson.doiTuong(trangThai.doc(KHOA));
    }

    boolean co(String khoa, long luc) {
        return DocJson.so(lanCuoi, khoa, GioReo.KHONG) == luc;
    }

    void ghi(String khoa, long luc, long bayGio) {
        for (String k : List.copyOf(lanCuoi.keySet())) if (bayGio - DocJson.so(lanCuoi, k, 0) > GIU) lanCuoi.remove(k);
        lanCuoi.addProperty(khoa, luc);
        DocJson.ghiNeuDuoc(trangThai, KHOA, lanCuoi);
    }

    void quenHet() {
        lanCuoi = new JsonObject();
        DocJson.ghiNeuDuoc(trangThai, KHOA, lanCuoi);
    }
}
