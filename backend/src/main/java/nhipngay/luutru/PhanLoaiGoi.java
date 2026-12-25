package nhipngay.luutru;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Xem gói vừa nhận là trang web hay ảnh, video; trang web thì gắn thêm kịch bản dừng hình. */
final class PhanLoaiGoi {
    static final Set<String> ANH = Set.of("png", "jpg", "jpeg", "webp", "gif", "avif", "svg", "bmp");
    static final Set<String> VIDEO = Set.of("mp4", "webm");
    static final Set<String> WEB = Set.of("html", "htm");
    private static final Set<String> ANH_MAU = Set.of("png", "jpg", "jpeg", "webp", "gif");
    private static final String KICH_BAN = "nhip-dung.js";
    private static final Pattern DAU_TRANG = Pattern.compile("<head(\\s[^>]*)?>", Pattern.CASE_INSENSITIVE);
    /* ba ký tự đầu là dấu UTF-8 (EF BB BF) đọc theo ISO-8859-1 */
    private static final Pattern KHAI_BAO = Pattern.compile("\\A(ï»¿)?\\s*(<!doctype[^>]*>)?", Pattern.CASE_INSENSITIVE);
    private static final int TRANG_TOI_DA = 64 << 20;

    private PhanLoaiGoi() { }

    static List<String> tatCa(Path goc) throws IOException {
        try (Stream<Path> s = Files.walk(goc)) {
            return s.filter(Files::isRegularFile).map(p -> goc.relativize(p).toString().replace('\\', '/')).sorted().toList();
        }
    }

    /** Trang mở đầu: index.html ở thư mục ngoài cùng nhất, không có thì trang html ngoài cùng nhất. null là gói không có trang web. */
    static String trangDau(List<String> tep) {
        return tep.stream().filter(t -> WEB.contains(DuongGoi.duoi(t)))
                .min(Comparator.comparing((String t) -> !DuongGoi.ten(t).toLowerCase(Locale.ROOT).startsWith("index.htm"))
                        .thenComparing(t -> t.chars().filter(c -> c == '/').count()).thenComparing(t -> t)).orElse(null);
    }

    static List<String> hinhVaPhim(List<String> tep) {
        return tep.stream().filter(t -> ANH.contains(DuongGoi.duoi(t)) || VIDEO.contains(DuongGoi.duoi(t))).toList();
    }

    /** Ảnh đại diện của gói web: tệp tên preview hoặc thumb, không có thì ảnh nặng nhất. */
    static String anhMau(Path goc, List<String> tep) {
        return tep.stream().filter(t -> ANH_MAU.contains(DuongGoi.duoi(t)))
                .max(Comparator.comparing((String t) -> DuongGoi.ten(t).toLowerCase(Locale.ROOT).matches("(preview|thumb).*")).thenComparing(t -> co(goc.resolve(t)))).orElse(null);
    }

    private static long co(Path p) {
        try {
            return Files.size(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static boolean anhDong(Path p) throws IOException {
        String duoi = DuongGoi.duoi(p.getFileName().toString());
        if (duoi.equals("gif")) return true;
        String dau;
        try (InputStream in = Files.newInputStream(p)) {
            dau = new String(in.readNBytes(1 << 16), StandardCharsets.ISO_8859_1);
        }
        return switch (duoi) {
            case "webp" -> dau.startsWith("RIFF") && dau.indexOf("ANIM") > 0;
            case "png" -> dau.indexOf("acTL") > 0 && (dau.indexOf("IDAT") < 0 || dau.indexOf("acTL") < dau.indexOf("IDAT"));
            case "avif" -> dau.indexOf("avis") > 0 && dau.indexOf("avis") < 64;
            default -> false;
        };
    }

    static void ganKichBan(Path trang) throws IOException {
        if (Files.size(trang) > TRANG_TOI_DA) return;
        // ISO-8859-1 giữ nguyên từng byte nên không cần biết trang viết bằng bảng mã nào
        String s = Files.readString(trang, StandardCharsets.ISO_8859_1);
        if (s.startsWith("ÿþ") || s.startsWith("þÿ")) return; // UTF-16
        Matcher m = DAU_TRANG.matcher(s);
        int cho = m.find() ? m.end() : -1;
        if (cho < 0) {
            Matcher k = KHAI_BAO.matcher(s);
            cho = k.find() ? k.end() : 0;
        }
        Files.writeString(trang, s.substring(0, cho) + "<script src=\"" + KICH_BAN + "\"></script>" + s.substring(cho), StandardCharsets.ISO_8859_1);
        try (InputStream in = PhanLoaiGoi.class.getResourceAsStream(KICH_BAN)) {
            Files.write(trang.resolveSibling(KICH_BAN), in.readAllBytes());
        }
    }
}
