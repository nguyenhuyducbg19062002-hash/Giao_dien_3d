package nhipngay.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.util.ArrayList;
import java.util.List;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.cong.Tep;
import nhipngay.windows.BieuTuong;
import nhipngay.windows.CuaSoDangMo;
import nhipngay.windows.DieuKhienCuaSo;
import nhipngay.windows.UngDung;
import nhipngay.windows.XepCuaSo;

/** Ứng dụng đã cài, cửa sổ đang mở, chia màn hình. */
public final class UngDungApi {
    private static final int O_TOI_DA = 9;
    private final UngDung ungDung;
    private final CuaSoDangMo dangMo;
    private final XepCuaSo xep;
    private final BieuTuong bieuTuong = new BieuTuong();

    public UngDungApi(UngDung ungDung, CuaSoDangMo dangMo) {
        this.ungDung = ungDung;
        this.dangMo = dangMo;
        xep = new XepCuaSo(ungDung, dangMo);
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET ung-dung", v -> ungDung.json());
        cong.dangKy("POST ung-dung/mo", v -> {
            UngDung.Muc m = muc(chu(v, "id"));
            if (!ungDung.mo(m)) throw new YeuCauSai("Không mở được " + m.ten());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("GET dang-mo", v -> dangMo.json());
        cong.dangKy("POST dang-mo", this::dieuKhien);
        cong.dangKyTep("anh/ung-dung", t -> anh(bieuTuong.cua(muc(t.getOrDefault("id", "")))));
        cong.dangKyTep("anh/cua-so", t -> anh(bieuTuong.cua(cuaSo(t.getOrDefault("tay", "")))));
        cong.dangKy("POST chia/xep", v -> {
            List<String> hong = xep.xep(cacO(v));
            if (!hong.isEmpty()) throw new YeuCauSai("Chưa xếp được: " + String.join(", ", hong));
            return JsonNull.INSTANCE;
        });
    }

    private JsonElement dieuKhien(JsonElement v) {
        String viec = chu(v, "viec");
        CuaSoDangMo.CuaSo c = cuaSo(chu(v, "tay"));
        boolean duoc = switch (viec) {
            case "hien" -> DieuKhienCuaSo.hien(c);
            case "thu" -> DieuKhienCuaSo.thu(c);
            case "dong" -> DieuKhienCuaSo.dong(c);
            default -> throw new YeuCauSai("Không có việc này");
        };
        if (!duoc && viec.equals("hien")) throw new YeuCauSai("Chưa đưa được " + c.ten() + " ra trước, bạn bấm lại lần nữa");
        if (!duoc) throw new YeuCauSai(c.ten() + " chạy với quyền quản trị hoặc đang bận nên Nhịp Ngày không " + (viec.equals("dong") ? "đóng" : "thu nhỏ") + " được. Bạn bấm nút trên chính cửa sổ đó");
        return JsonNull.INSTANCE;
    }

    private List<XepCuaSo.O> cacO(JsonElement v) {
        JsonElement ds = v.getAsJsonObject().get("o");
        if (ds == null || !ds.isJsonArray() || ds.getAsJsonArray().isEmpty() || ds.getAsJsonArray().size() > O_TOI_DA) throw new YeuCauSai("Chọn từ 1 đến " + O_TOI_DA + " ứng dụng để chia màn hình");
        List<XepCuaSo.O> ra = new ArrayList<>();
        for (JsonElement e : ds.getAsJsonArray()) {
            double x = so(e, "x");
            double y = so(e, "y");
            double w = so(e, "w");
            double h = so(e, "h");
            if (!(x >= 0 && y >= 0 && w >= 0.05 && h >= 0.05 && x + w <= 1.001 && y + h <= 1.001)) throw new YeuCauSai("Ô chia màn hình không đúng");
            boolean theoTay = e.getAsJsonObject().has("tay") && !e.getAsJsonObject().get("tay").isJsonNull();
            ra.add(theoTay ? new XepCuaSo.O(null, cuaSo(chu(e, "tay")), x, y, w, h) : new XepCuaSo.O(muc(chu(e, "ungDung")), null, x, y, w, h));
        }
        return ra;
    }

    private UngDung.Muc muc(String id) {
        UngDung.Muc m = ungDung.tim(id);
        if (m == null) throw new YeuCauSai("Ứng dụng này không còn trên máy");
        return m;
    }

    private CuaSoDangMo.CuaSo cuaSo(String tay) {
        CuaSoDangMo.CuaSo c = tay.matches("\\d{1,18}") ? dangMo.tim(Long.parseLong(tay)) : null;
        if (c == null) throw new YeuCauSai("Cửa sổ này đã đóng");
        return c;
    }

    private static Tep anh(byte[] b) {
        return b == null ? null : Tep.anhPng(b);
    }

    private static JsonElement truong(JsonElement v, String ten) {
        JsonElement e = v.isJsonObject() ? v.getAsJsonObject().get(ten) : null;
        if (e == null || !e.isJsonPrimitive()) throw new YeuCauSai("Thiếu " + ten);
        return e;
    }

    private static String chu(JsonElement v, String ten) {
        return truong(v, ten).getAsString();
    }

    private static double so(JsonElement v, String ten) {
        JsonElement e = truong(v, ten);
        if (!e.getAsJsonPrimitive().isNumber()) throw new YeuCauSai("Ô chia màn hình không đúng");
        return e.getAsDouble();
    }
}
