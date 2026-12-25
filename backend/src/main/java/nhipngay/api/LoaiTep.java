package nhipngay.api;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Loại tệp giao diện được đọc nội dung. Trang web, tập lệnh và SVG chỉ trả dạng chữ để không bao giờ chạy trong app. */
final class LoaiTep {
    static final String CHU = "text/plain; charset=utf-8";
    private static final Map<String, String> KIEU = new HashMap<>();

    static {
        them("image/jpeg", "jpg jpeg jfif");
        them("image/png", "png");
        them("image/webp", "webp");
        them("image/gif", "gif");
        them("image/avif", "avif");
        them("image/bmp", "bmp");
        them("image/x-icon", "ico");
        them("video/mp4", "mp4 m4v mov");
        them("video/webm", "webm mkv");
        them("video/ogg", "ogv");
        them("audio/mpeg", "mp3");
        them("audio/wav", "wav");
        them("audio/ogg", "ogg oga opus");
        them("audio/mp4", "m4a");
        them("audio/aac", "aac");
        them("audio/flac", "flac");
        them("application/pdf", "pdf");
        them(CHU, "txt md csv tsv log json xml html htm css js mjs ts vue java py ini cfg conf yml yaml toml sql sh bat cmd ps1 srt vtt svg properties gitignore");
    }

    private LoaiTep() {}

    private static void them(String kieu, String duoi) {
        for (String d : duoi.split(" ")) KIEU.put(d, kieu);
    }

    /** null khi loại này không xem được trong app. */
    static String cua(String ten) {
        return KIEU.get(ten.substring(ten.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT));
    }
}
