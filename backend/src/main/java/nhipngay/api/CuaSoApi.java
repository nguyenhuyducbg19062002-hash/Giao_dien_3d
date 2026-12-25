package nhipngay.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import nhipngay.cong.CongNoiBo;
import nhipngay.cuaso.BoCucThanh;
import nhipngay.cuaso.MoNgoai;
import nhipngay.cuaso.QuanLyCuaSo;
import nhipngay.windows.ThanhGiuCho.Mep;

/** Mở, đóng, đặt chỗ cửa sổ. */
public final class CuaSoApi {
    private final QuanLyCuaSo cuaSo;

    public CuaSoApi(QuanLyCuaSo cuaSo) {
        this.cuaSo = cuaSo;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("POST cua-so/mo", v -> {
            JsonObject o = v.getAsJsonObject();
            JsonElement t = o.get("thamSo");
            cuaSo.mo(o.get("ten").getAsString(), t == null ? JsonNull.INSTANCE : t);
            return JsonNull.INSTANCE;
        });
        cong.dangKyDoc("cua-so/tham-so", t -> cuaSo.layThamSo(t.getOrDefault("ten", "")));
        cong.dangKy("POST cua-so/san-sang", v -> {
            cuaSo.sanSang(v.getAsJsonObject().get("so").getAsInt());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST man-hinh-cho", v -> {
            cuaSo.hienManHinhCho();
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST cua-so/dong", v -> {
            cuaSo.dong(v.getAsJsonObject().get("ten").getAsString());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST cua-so/thanh", v -> {
            JsonObject o = v.getAsJsonObject();
            int co = Math.max(32, Math.min(80, o.get("co").getAsInt()));
            cuaSo.datThanh(new BoCucThanh(Mep.valueOf(o.get("mep").getAsString().toUpperCase(Locale.ROOT)), o.get("lienMep").getAsBoolean(), co, o.get("tuAn").getAsBoolean(), o.get("tuAnTren").getAsBoolean()));
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST cua-so/mau", v -> {
            JsonObject o = v.getAsJsonObject();
            cuaSo.doiMau(Integer.parseInt(o.get("mau").getAsString().substring(1), 16), o.get("toi").getAsBoolean());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST mo-lien-ket", v -> new JsonPrimitive(MoNgoai.mo(v.getAsJsonObject().get("url").getAsString())));
    }
}
