package nhipngay.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.cong.Tep;
import nhipngay.hengio.BoHenGio;
import nhipngay.hengio.KhoNhac;

/** Nhạc báo thức, tắt và hoãn chuông. Đặt báo thức thì giao diện ghi thẳng vào cấu hình. */
public final class HenGioApi {
    private final BoHenGio henGio;
    private final KhoNhac nhac;

    public HenGioApi(BoHenGio henGio, KhoNhac nhac) {
        this.henGio = henGio;
        this.nhac = nhac;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKyNhan("nhac/them", (t, than) -> them(t.get("ten"), than));
        cong.dangKy("POST nhac/tu-may", v -> tuMay(v.getAsJsonObject().get("duong").getAsString()));
        cong.dangKy("GET nhac", v -> {
            JsonArray a = new JsonArray();
            nhac.tatCa().forEach(a::add);
            return a;
        });
        cong.dangKy("POST nhac/xoa", v -> {
            String id = id(v);
            nhac.xoa(id);
            JsonObject o = new JsonObject();
            o.addProperty("daDoi", henGio.boNhac(id));
            return o;
        });
        cong.dangKyTep("nhac/nghe", t -> {
            Path p = nhac.tep(t.get("id"));
            return p == null ? null : Tep.tuDia(p);
        });
        cong.dangKy("POST chuong/tat", v -> {
            henGio.tat(id(v));
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST chuong/hoan", v -> {
            long luc = henGio.hoan(id(v));
            if (luc < 0) throw new YeuCauSai("Mục này không còn nữa");
            JsonObject o = new JsonObject();
            o.addProperty("luc", luc);
            return o;
        });
    }

    private JsonElement tuMay(String duong) throws Exception {
        Path p = Path.of(duong);
        if (!p.isAbsolute() || !Files.isRegularFile(p)) throw new YeuCauSai("Không thấy tệp nhạc này");
        try (InputStream vao = Files.newInputStream(p)) {
            return them(p.getFileName().toString(), vao);
        }
    }

    private JsonElement them(String ten, InputStream than) throws Exception {
        try {
            return nhac.them(ten, than);
        } catch (KhoNhac.NhacSai e) {
            throw new YeuCauSai(e.getMessage());
        }
    }

    private static String id(JsonElement v) {
        JsonElement e = v.isJsonObject() ? v.getAsJsonObject().get("id") : null;
        if (e == null || !e.isJsonPrimitive()) throw new YeuCauSai("Thiếu mã của mục cần xử lý");
        return e.getAsString();
    }
}
