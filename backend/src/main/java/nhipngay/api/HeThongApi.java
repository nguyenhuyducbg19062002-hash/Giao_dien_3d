package nhipngay.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.Lenh;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.windows.AmLuong;
import nhipngay.windows.AmLuongUngDung;
import nhipngay.windows.AnhSangDem;
import nhipngay.windows.ChayNgam;
import nhipngay.windows.DoSang;
import nhipngay.windows.LoiWindows;
import nhipngay.windows.Nguon;
import nhipngay.windows.TrangThaiMay;

/** Âm lượng, độ sáng, mạng, pin, ứng dụng chạy ngầm, nguồn. */
public final class HeThongApi {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();
    private final TrangThaiMay may;
    private final DoSang doSang;
    private final AnhSangDem anhSangDem;
    private final Nguon nguon;

    public HeThongApi(TrangThaiMay may, DoSang doSang, AnhSangDem anhSangDem, Nguon nguon) {
        this.may = may;
        this.doSang = doSang;
        this.anhSangDem = anhSangDem;
        this.nguon = nguon;
    }

    public void dangKy(CongNoiBo cong) {
        them(cong, "GET trang-thai-may", v -> may.doc());
        them(cong, "GET am-luong/ung-dung", v -> GSON.toJsonTree(AmLuongUngDung.ds()));
        them(cong, "GET do-sang", v -> GSON.toJsonTree(doSang.ds()));
        them(cong, "GET chay-ngam", v -> GSON.toJsonTree(ChayNgam.ds()));
        lam(cong, "POST am-luong", o -> {
            if (o.has("muc")) AmLuong.datMuc(muc(o));
            else AmLuong.datTatTieng(bat(o, "tatTieng"));
        });
        lam(cong, "POST am-luong/ung-dung", o -> {
            if (o.has("muc")) AmLuongUngDung.datMuc(chu(o, "id"), muc(o));
            else AmLuongUngDung.datTatTieng(chu(o, "id"), bat(o, "tatTieng"));
        });
        lam(cong, "POST do-sang", o -> doSang.dat(chu(o, "id"), muc(o)));
        lam(cong, "POST chay-ngam/tat", o -> ChayNgam.tat(chu(o, "id")));
        lam(cong, "POST nguon", o -> nguon.lam(chu(o, "viec")));
        lam(cong, "POST anh-sang-dem", o -> anhSangDem.dat(bat(o, "bat")));
    }

    private interface Viec {
        void lam(JsonObject o);
    }

    private static void lam(CongNoiBo cong, String ten, Viec viec) {
        them(cong, ten, v -> {
            viec.lam(v.getAsJsonObject());
            return JsonNull.INSTANCE;
        });
    }

    private static void them(CongNoiBo cong, String ten, Lenh lenh) {
        cong.dangKy(ten, v -> {
            try {
                return lenh.chay(v);
            } catch (LoiWindows e) {
                throw new YeuCauSai(e.getMessage());
            }
        });
    }

    static int muc(JsonObject o) {
        JsonElement e = o.get("muc");
        double d = laSo(e) ? e.getAsDouble() : -1;
        if (!(d >= 0 && d <= 100)) throw new YeuCauSai("Mức phải từ 0 đến 100");
        return (int) Math.round(d);
    }

    static boolean bat(JsonObject o, String ten) {
        JsonElement e = o.get(ten);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) throw new YeuCauSai("Thiếu lựa chọn bật hay tắt");
        return e.getAsBoolean();
    }

    static String chu(JsonObject o, String ten) {
        JsonElement e = o.get(ten);
        if (e == null || !e.isJsonPrimitive() || e.getAsString().isBlank()) throw new YeuCauSai("Thiếu " + ten);
        return e.getAsString();
    }

    private static boolean laSo(JsonElement e) {
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber();
    }
}
