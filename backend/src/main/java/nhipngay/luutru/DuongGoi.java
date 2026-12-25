package nhipngay.luutru;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Tên tệp lấy từ gói người ngoài làm: đổi về đường dẫn tương đối nằm trong thư mục của gói, hoặc từ chối cả gói. */
final class DuongGoi {
    private static final int DAI_NHAT = 200;
    private static final Pattern THIET_BI = Pattern.compile("(CON|PRN|AUX|NUL|CONIN\\$|CONOUT\\$|(COM|LPT)[0-9¹²³])");
    private static final Set<String> CHAY_DUOC = Set.of("exe", "dll", "bat", "cmd", "com", "scr", "ps1", "vbs", "vbe", "wsf", "hta", "msi", "msix", "lnk", "url", "pif", "cpl", "reg", "jar");

    private DuongGoi() { }

    static String chuanHoa(String tho) {
        String s = tho.replace('\\', '/');
        if (s.startsWith("/") || s.indexOf(':') >= 0 || s.chars().anyMatch(c -> c < 32 || c == 127)) throw nguyHiem();
        List<String> ra = new ArrayList<>();
        for (String doan : s.split("/")) {
            if (doan.isEmpty() || doan.equals(".")) continue;
            // Windows tự bỏ dấu chấm và khoảng trắng ở cuối tên, nên ".. " cũng là ".."
            String ten = doan.replaceAll("[. ]+$", "");
            if (ten.isEmpty() || laThietBi(ten)) throw nguyHiem();
            ra.add(ten.replaceAll("[<>\"|?*]", "_"));
        }
        String duong = String.join("/", ra);
        if (duong.isEmpty() || duong.length() > DAI_NHAT) throw nguyHiem();
        return duong;
    }

    /** Tệp phụ của hệ điều hành và tệp chạy được: hình nền không cần nên không chép. */
    static boolean boQua(String duong) {
        for (String doan : duong.split("/")) if (doan.startsWith(".") || doan.equals("__MACOSX")) return true;
        String ten = ten(duong).toLowerCase(Locale.ROOT);
        return ten.equals("thumbs.db") || ten.equals("desktop.ini") || CHAY_DUOC.contains(duoi(ten));
    }

    static String ten(String duong) {
        return duong.substring(duong.lastIndexOf('/') + 1);
    }

    static String duoi(String ten) {
        int i = ten.lastIndexOf('.');
        return i < 0 ? "" : ten.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean laThietBi(String ten) {
        int i = ten.indexOf('.');
        return THIET_BI.matcher((i < 0 ? ten : ten.substring(0, i)).strip().toUpperCase(Locale.ROOT)).matches();
    }

    static TepKhongNhan nguyHiem() {
        return new TepKhongNhan("Gói này có tên tệp không an toàn nên không thêm được");
    }
}
