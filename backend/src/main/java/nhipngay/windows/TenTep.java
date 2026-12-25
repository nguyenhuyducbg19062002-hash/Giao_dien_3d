package nhipngay.windows;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.regex.Pattern;

/** Tên tệp hợp lệ với Windows, và tên không trùng. */
public final class TenTep {
    private static final Pattern KY_TU_CAM = Pattern.compile("[\\\\/:*?\"<>|\\p{Cntrl}]");
    private static final Pattern TEN_RIENG = Pattern.compile("(?i)(con|prn|aux|nul|conin\\$|conout\\$|(com|lpt)[0-9¹²³])\\s*(\\..*)?");
    private static final int DUONG_DAI_NHAT = 259;

    private TenTep() {}

    /** Trả tên đã bỏ khoảng trắng hai đầu. */
    public static String kiem(String ten) {
        String s = ten == null ? "" : ten.strip();
        if (s.isEmpty()) throw new LoiTep("Hãy nhập tên.");
        if (KY_TU_CAM.matcher(s).find()) throw new LoiTep("Tên không được có các ký tự \\ / : * ? \" < > |");
        if (s.endsWith(".")) throw new LoiTep("Tên không được kết thúc bằng dấu chấm.");
        if (TEN_RIENG.matcher(s).matches()) throw new LoiTep("Windows giữ riêng tên " + s + ", hãy chọn tên khác.");
        if (s.length() > 255) throw new LoiTep("Tên này quá dài.");
        return s;
    }

    /** Trùng thì thêm (2), (3)... trước phần đuôi. */
    public static Path khongTrung(Path thuMuc, String ten, boolean laThuMuc) {
        int cham = laThuMuc ? -1 : ten.lastIndexOf('.');
        String dau = cham > 0 ? ten.substring(0, cham) : ten;
        String duoi = cham > 0 ? ten.substring(cham) : "";
        Path p = thuMuc.resolve(ten);
        for (int i = 2; Files.exists(p, LinkOption.NOFOLLOW_LINKS); i++) p = thuMuc.resolve(dau + " (" + i + ")" + duoi);
        if (p.toString().length() > DUONG_DAI_NHAT) throw new LoiTep("Đường dẫn tới " + ten + " quá dài. Hãy đặt tên ngắn hơn.");
        return p;
    }
}
