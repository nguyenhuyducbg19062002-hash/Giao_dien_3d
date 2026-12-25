package nhipngay.windows;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Từ đường dẫn tiến trình ra tên dễ hiểu, có thuộc hệ thống không, và điều cần báo trước khi tắt. */
final class PhanLoai {
    record Loai(String id, String ten, String moTa, boolean heThong, String canhBao) {}

    private record Biet(Pattern duong, Loai loai) {}

    private static final String MAT_TIN = "Tắt thì không nhận tin nhắn mới.";
    private static final String NGUNG_DONG_BO = "Tắt thì tệp ngừng đồng bộ lên mạng.";
    private static final String CHONG_GIAN_LAN = "Muốn chơi lại game thì phải khởi động lại máy.";

    static final Loai WINDOWS = new Loai("windows", "Windows", "Các phần của Windows", true, null);
    static final Loai NHIP_NGAY = new Loai("nhip-ngay", "Nhịp Ngày", "Chính là ứng dụng này", true, null);

    private static final List<Biet> DA_BIET = List.of(
            biet("\\\\zalo\\\\", "zalo", "Zalo", "Nhắn tin và gọi điện", MAT_TIN),
            biet("riot vanguard\\\\", "vanguard", "Riot Vanguard", "Chống gian lận của game Riot", CHONG_GIAN_LAN),
            biet("easyanticheat|battleye|\\\\faceit", "chong-gian-lan", "Chống gian lận game", "Đi kèm game đã cài", CHONG_GIAN_LAN),
            biet("microsoft onedrive\\\\|\\\\onedrive\\\\", "onedrive", "OneDrive", "Đồng bộ ảnh và tài liệu", "Ảnh chụp màn hình có thể đang lưu trong OneDrive, tắt thì ngừng đồng bộ."),
            biet("\\\\google\\\\drive|\\\\dropbox\\\\", "dong-bo", "Đồng bộ tệp", "Google Drive hoặc Dropbox", NGUNG_DONG_BO),
            biet("unikey|evkey|openkey|gotiengviet", "bo-go", "Bộ gõ tiếng Việt", "Gõ chữ có dấu", "Tắt thì không gõ được chữ có dấu."),
            biet("\\\\(discord|telegram desktop|viber|slack)\\\\|whatsapp|msteams|\\\\teams\\\\", "nhan-tin", "Ứng dụng nhắn tin", "Discord, Telegram, Teams và tương tự", MAT_TIN),
            biet("client\\.webexperience|widgetsplatformruntime|startexperiencesapp", "tien-ich", "Tiện ích Windows", "Bảng tin và thời tiết của Windows", null),
            biet("spotify", "spotify", "Spotify chạy nền", "Phần khởi động sẵn, tắt được", null),
            biet("microsoft\\.yourphone|phoneexperiencehost", "dien-thoai", "Liên kết điện thoại", "Nối máy tính với điện thoại", null),
            biet("microsoft\\.gamingapp|xboxgam", "xbox", "Xbox", "Dịch vụ game của Xbox", null),
            biet("live ?wallpaper|wallpaper_engine|\\\\lively", "hinh-nen-dong", "Hình nền động khác", "Trùng việc với Nhịp Ngày, nên tắt", null),
            biet("microsoft\\.screensketch", "chup-man-hinh", "Chụp màn hình", "Công cụ chụp của Windows", null),
            biet("\\\\(node|java|javaw|python|pythonw|git|bash|sh|ssh|docker|pwsh)\\.exe$|\\\\usr\\\\bin\\\\", "lap-trinh", "Công cụ lập trình", "Lệnh đang chạy không có cửa sổ", "Có thể đang chạy dở việc của bạn, tắt là dừng luôn."));

    /** Hãng làm trình điều khiển, bảo mật, mạng riêng. */
    private static final Pattern HANG_HE_THONG = Pattern.compile("nvidia|\\bintel\\b|advanced micro devices|realtek|nahimic|a-volute|steelseries|cloudflare|synaptics|elan micro|"
            + "conexant|dolby|\\bdts\\b|waves audio|micro-star|\\bmsi\\b|\\basus|lenovo|\\bdell\\b|hewlett|\\bhp inc|\\bacer\\b|gigabyte|"
            + "kaspersky|\\beset\\b|avast|\\bavg\\b|bitdefender|norton|mcafee|malwarebytes|trend micro|sophos|bkav");
    private static final Pattern DUONG_HE_THONG = Pattern.compile("\\\\windows defender|\\\\nahimic|\\\\nvidia|\\\\cloudflare\\\\|securityhealth");

    private PhanLoai() {}

    static Loai cua(String duong) {
        return cua(duong, ThongTinTep.cua(duong));
    }

    static Loai cua(String duong, ThongTinTep tep) {
        String d = duong.toLowerCase(Locale.ROOT);
        if (d.matches("[a-z]:\\\\windows\\\\.*")) return WINDOWS;
        for (Biet b : DA_BIET) if (b.duong.matcher(d).find()) return b.loai;
        String tenTep = d.substring(d.lastIndexOf('\\') + 1);
        String ten = tep.moTa().isBlank() ? tenTep.replaceFirst("\\.exe$", "") : tep.moTa();
        boolean heThong = HANG_HE_THONG.matcher(tep.hang().toLowerCase(Locale.ROOT)).find() || DUONG_HE_THONG.matcher(d).find();
        return new Loai(tenTep, ten, tep.hang(), heThong, null);
    }

    private static Biet biet(String duong, String id, String ten, String moTa, String canhBao) {
        return new Biet(Pattern.compile(duong), new Loai(id, ten, moTa, false, canhBao));
    }
}
