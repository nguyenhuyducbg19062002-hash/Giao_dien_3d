package nhipngay.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.cong.Tep;
import nhipngay.windows.BieuTuongDaCai;
import nhipngay.windows.ChayTep;
import nhipngay.windows.GoUngDung;
import nhipngay.windows.GoiStore;
import nhipngay.windows.HangViec;
import nhipngay.windows.LoiCaiGo;
import nhipngay.windows.UngDungDaCai;
import nhipngay.windows.Winget;

/** Cài, cập nhật, gỡ ứng dụng ngay trong Nhịp Ngày. */
public final class CaiDatUngDungApi {
    private static final String NHOM = "cai-dat-ung-dung/";
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private final UngDungDaCai daCai = new UngDungDaCai();
    private final GoiStore store = new GoiStore();
    private final BieuTuongDaCai bieuTuong = new BieuTuongDaCai(daCai, store);
    private final HangViec hang;
    private final GoUngDung go;
    private final Winget winget;
    private final ChayTep tep;

    /** bao: gửi tin 'cai-ung-dung' tới mọi cửa sổ mỗi khi một việc đổi trạng thái. */
    public CaiDatUngDungApi(Consumer<JsonElement> bao) {
        hang = new HangViec(v -> bao.accept(GSON.toJsonTree(v)));
        go = new GoUngDung(daCai, store, hang);
        winget = new Winget(hang);
        tep = new ChayTep(hang);
    }

    public void dangKy(CongNoiBo cong) {
        dangKy(cong, "GET da-cai", v -> daCai.danhSach());
        dangKy(cong, "GET da-cai-store", v -> store.danhSach());
        cong.dangKyTep(NHOM + "anh", t -> {
            byte[] b = bieuTuong.png(t.getOrDefault("id", ""));
            return b == null ? null : Tep.anhPng(b);
        });
        dangKy(cong, "POST go", v -> go.go(chu(v, "id")));

        dangKy(cong, "GET winget", v -> {
            String pb = winget.phienBan();
            return pb == null
                    ? Map.of("co", false, "lyDo", "Máy này chưa có winget, công cụ cài ứng dụng của Windows. Hãy cài Trình cài đặt ứng dụng (App Installer) trong Microsoft Store.")
                    : Map.of("co", true, "phienBan", pb);
        });
        dangKy(cong, "POST tim", v -> winget.tim(chu(v, "chu"), dongY(v)));
        dangKy(cong, "POST chi-tiet", v -> winget.chiTiet(chu(v, "id")));
        dangKy(cong, "POST ban-moi", v -> winget.banMoi(dongY(v)));
        dangKy(cong, "POST cai", v -> {
            canDongY(v);
            return winget.cai(chu(v, "id"));
        });
        dangKy(cong, "POST cap-nhat", v -> {
            canDongY(v);
            List<HangViec.Viec> ra = new ArrayList<>();
            for (String id : danhSach(v, "id")) ra.add(winget.capNhat(id));
            return ra;
        });
        dangKy(cong, "POST mo-store", v -> {
            ChayTep.moStore();
            return null;
        });

        dangKy(cong, "GET tep", v -> {
            Path p = ChayTep.thuMucTaiXuong();
            return Map.of("thuMuc", p.toString(), "tep", ChayTep.trong(p));
        });
        dangKy(cong, "POST chu-ky", v -> ChayTep.chuKy(danhSach(v, "duong")));
        dangKy(cong, "POST mo-tep", v -> tep.mo(chu(v, "duong")));

        dangKy(cong, "GET viec", v -> hang.tatCa());
        dangKy(cong, "POST dung", v -> {
            hang.dung(chu(v, "viec"));
            return null;
        });
    }

    @FunctionalInterface
    private interface Lam {
        Object chay(JsonObject vao) throws Exception;
    }

    private static void dangKy(CongNoiBo cong, String ten, Lam l) {
        cong.dangKy(ten.replaceFirst(" ", " " + NHOM), v -> {
            try {
                Object ra = l.chay(v instanceof JsonObject o ? o : new JsonObject());
                return ra == null ? JsonNull.INSTANCE : GSON.toJsonTree(ra);
            } catch (LoiCaiGo e) {
                throw new YeuCauSai(e.getMessage());
            }
        });
    }

    private static boolean dongY(JsonObject o) {
        return o.has("dongY") && o.get("dongY").getAsBoolean();
    }

    private static void canDongY(JsonObject o) {
        if (!dongY(o)) throw new YeuCauSai("Cần đồng ý điều khoản trước khi cài.");
    }

    private static String chu(JsonObject o, String khoa) {
        JsonElement e = o.get(khoa);
        if (e == null || !e.isJsonPrimitive()) throw new YeuCauSai("Thiếu " + khoa);
        return e.getAsString();
    }

    private static List<String> danhSach(JsonObject o, String khoa) {
        if (!(o.get(khoa) instanceof com.google.gson.JsonArray a)) throw new YeuCauSai("Thiếu " + khoa);
        List<String> ra = new ArrayList<>();
        a.forEach(e -> ra.add(e.getAsString()));
        return ra;
    }
}
