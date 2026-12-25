package nhipngay.api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.windows.LoiTep;
import nhipngay.windows.ThuMucNhanh;
import nhipngay.windows.XemTep.Muc;

/** Tệp và lối tắt thật trên Màn hình, để lớp nền vẽ; ứng dụng vừa cài tự hiện ra ở đây. */
public final class ManHinhTepApi {
    /** hinh dùng khi không lấy được biểu tượng thật; sua để ảnh đổi khi tệp đổi. */
    record TepManHinh(String ten, String duong, boolean thuMuc, String hinh, long sua) {}

    private static final long CACH_NHAU = 2_000_000_000L;
    private static final Set<String> TAI_LIEU = Set.of("doc", "docx", "xls", "xlsx", "ppt", "pptx");
    private static final Set<String> NEN = Set.of("zip", "rar", "7z");
    private static final Set<String> CHUONG_TRINH = Set.of("lnk", "url", "exe", "msi", "appref-ms");
    private static final Gson GSON = new Gson();
    private JsonElement lanTruoc;
    private long lucTruoc = System.nanoTime() - CACH_NHAU;

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET man-hinh/tep", v -> {
            try {
                return doc();
            } catch (LoiTep e) {
                throw new YeuCauSai(e.getMessage());
            }
        });
    }

    /** Gọi đều; chỉ báo khi danh sách đổi. */
    public synchronized void soatManHinh(Consumer<JsonElement> bao) {
        if (System.nanoTime() - lucTruoc < CACH_NHAU) return;
        lucTruoc = System.nanoTime();
        soat(ThuMucNhanh::tepManHinh, bao);
    }

    synchronized void soat(java.util.function.Supplier<List<Muc>> nguon, Consumer<JsonElement> bao) {
        JsonElement moi;
        try {
            moi = doi(nguon.get());
        } catch (LoiTep e) {
            return;
        }
        if (moi.equals(lanTruoc)) return;
        lanTruoc = moi;
        bao.accept(moi);
    }

    private static JsonElement doc() {
        return doi(ThuMucNhanh.tepManHinh());
    }

    static JsonElement doi(List<Muc> ds) {
        return GSON.toJsonTree(ds.stream().map(m -> new TepManHinh(ten(m), m.duong(), m.thuMuc(), hinh(m), m.sua())).toList());
    }

    private static String ten(Muc m) {
        String t = m.ten();
        String thuong = t.toLowerCase(Locale.ROOT);
        return !m.thuMuc() && t.length() > 4 && (thuong.endsWith(".lnk") || thuong.endsWith(".url")) ? t.substring(0, t.length() - 4) : t;
    }

    private static String hinh(Muc m) {
        if (m.thuMuc()) return "folder";
        String duoi = m.ten().substring(m.ten().lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (CHUONG_TRINH.contains(duoi)) return "layout-grid";
        if (NEN.contains(duoi)) return "file-archive";
        String kieu = LoaiTep.cua(m.ten());
        if (TAI_LIEU.contains(duoi) || kieu != null && (kieu.startsWith("text/") || kieu.endsWith("pdf"))) return "file-text";
        if (kieu == null) return "file";
        return kieu.startsWith("image/") ? "image" : kieu.startsWith("video/") ? "film" : "music";
    }
}
