package nhipngay.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.cuaso.MoNgoai;
import nhipngay.windows.PhuongTien;
import nhipngay.windows.PhuongTien.TrangThai;
import nhipngay.windows.PhuongTien.Viec;

/** Xem và điều khiển ứng dụng Spotify trên máy. */
public final class PhuongTienApi {
    private static final String LOAI = "(track|album|playlist|artist|episode|show)";
    private static final Pattern LIEN_KET = Pattern.compile(
            "https://open\\.spotify\\.com/(?:intl-[a-z]{2}(?:-[a-z]{2})?/)?(?:embed/)?" + LOAI + "/([A-Za-z0-9]{22})/?(?:[?#][^\\s]*)?"
                    + "|spotify:" + LOAI + ":([A-Za-z0-9]{22})");
    private final PhuongTien spotify;
    private JsonElement daBao = json(new TrangThai(false, false, null, null));

    public PhuongTienApi() {
        this(new PhuongTien());
    }

    PhuongTienApi(PhuongTien spotify) {
        this.spotify = spotify;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET phuong-tien", v -> json(spotify.doc()));
        cong.dangKy("POST phuong-tien", v -> {
            JsonObject o = v.getAsJsonObject();
            if (o.has("lienKet")) mo(maSpotify(o.get("lienKet").getAsString()));
            else lam(o.get("viec").getAsString());
            return JsonNull.INSTANCE;
        });
    }

    /** Gọi mỗi giây. Chỉ báo khi khác lần báo trước. */
    public synchronized void soat(Consumer<JsonElement> bao) {
        JsonElement moi = json(spotify.doc());
        if (moi.equals(daBao)) return;
        daBao = moi;
        bao.accept(moi);
    }

    private void lam(String viec) {
        switch (viec) {
            case "mo" -> mo("spotify:home");
            case "phat", "truoc", "sau" -> {
                if (!spotify.lam(Viec.valueOf(viec.toUpperCase(java.util.Locale.ROOT)))) throw new YeuCauSai("Spotify chưa mở. Bấm Mở Spotify trước.");
            }
            default -> throw new YeuCauSai("Không có nút này");
        }
    }

    private static void mo(String ma) {
        if (!PhuongTien.daCai()) throw new YeuCauSai("Máy này chưa cài Spotify. Cài từ Microsoft Store rồi thử lại.");
        if (!MoNgoai.mo(ma)) throw new YeuCauSai("Không mở được Spotify");
    }

    /** Đổi liên kết về dạng spotify:loại:mã, chỉ nhận đúng các loại đã biết. */
    static String maSpotify(String lienKet) {
        Matcher m = LIEN_KET.matcher(lienKet.trim());
        if (!m.matches()) throw new YeuCauSai("Đây không phải liên kết bài hát, album hoặc danh sách phát của Spotify");
        boolean web = m.group(1) != null;
        return "spotify:" + m.group(web ? 1 : 3) + ":" + m.group(web ? 2 : 4);
    }

    private static JsonElement json(TrangThai t) {
        JsonObject o = new JsonObject();
        o.addProperty("dangMo", t.dangMo());
        o.addProperty("dangPhat", t.dangPhat());
        o.addProperty("baiHat", t.baiHat());
        o.addProperty("ngheSi", t.ngheSi());
        return o;
    }
}
