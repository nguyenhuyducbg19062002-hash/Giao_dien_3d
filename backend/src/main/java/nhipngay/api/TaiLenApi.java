package nhipngay.api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.List;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.luutru.KhoTaiLen;
import nhipngay.luutru.TepKhongNhan;

/** Nhận giao diện người dùng tải lên. Nhiều tệp: tai-len/moi, tai-len/tep từng tệp, rồi tai-len/xong. */
public final class TaiLenApi {
    private static final Gson GSON = new Gson();
    private final KhoTaiLen kho;

    public TaiLenApi(KhoTaiLen kho) {
        this.kho = kho;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("POST tai-len/moi", v -> lam(() -> {
            JsonObject o = new JsonObject();
            o.addProperty("id", kho.moi(chu(v, "ten")));
            return o;
        }));
        cong.dangKyNhan("tai-len/tep", (t, than) -> lam(() -> {
            kho.ghi(t.getOrDefault("id", ""), t.getOrDefault("ten", ""), than);
            return JsonNull.INSTANCE;
        }));
        cong.dangKyNhan("tai-len/zip", (t, than) -> lam(() -> muc(kho.nhanZip(t.getOrDefault("ten", ""), than))));
        cong.dangKy("POST tai-len/xong", v -> lam(() -> muc(kho.xong(chu(v, "id")))));
        cong.dangKy("POST tai-len/tu-may", v -> lam(() -> muc(kho.tuMay(chu(v, "duong")))));
        cong.dangKy("POST tai-len/xoa", v -> lam(() -> {
            kho.xoa(chu(v, "id"));
            return JsonNull.INSTANCE;
        }));
    }

    private static String chu(JsonElement v, String khoa) {
        JsonElement e = v.getAsJsonObject().get(khoa);
        if (e == null || e.isJsonNull()) throw new YeuCauSai("Thiếu " + khoa);
        return e.getAsString();
    }

    private static JsonElement muc(List<KhoTaiLen.Muc> ds) {
        JsonObject o = new JsonObject();
        o.add("muc", GSON.toJsonTree(ds));
        return o;
    }

    @FunctionalInterface
    private interface Viec {
        JsonElement chay() throws IOException;
    }

    private static JsonElement lam(Viec v) {
        try {
            return v.chay();
        } catch (TepKhongNhan e) {
            throw new YeuCauSai(e.getMessage());
        } catch (IOException e) {
            System.err.println("Tải giao diện lên: " + e);
            throw new YeuCauSai("Chưa lưu được tệp. Hãy xem ổ đĩa còn chỗ trống không rồi thử lại.");
        }
    }
}
