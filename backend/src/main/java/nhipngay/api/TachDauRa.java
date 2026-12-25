package nhipngay.api;

import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Tách chữ của lệnh khỏi dấu hết lệnh, bỏ mã màu. Chữ đọc về theo khúc nên dấu có thể bị cắt đôi. */
final class TachDauRa {
    private static final char MOC = 1;
    private static final Pattern MA_MAU = Pattern.compile("\\x1b(?:\\[[0-?]*[ -/]*[@-~]|\\][^\\x07\\x1b]*(?:\\x07|\\x1b\\\\)|[@-Z\\\\^_])");
    private static final Pattern MA_MAU_DO_DANG = Pattern.compile("\\x1b(?:\\[[0-?]*[ -/]*|\\][^\\x07\\x1b]{0,300})?$");
    private final String dau;
    private final Consumer<String> chu;
    private final Consumer<String> het;
    private String conLai = "";

    /** het nhận phần nằm trong dấu: "<mã thoát> <thư mục, base64>". */
    TachDauRa(String ma, Consumer<String> chu, Consumer<String> het) {
        this.dau = MOC + ma + " ";
        this.chu = chu;
        this.het = het;
    }

    void nhan(String khuc) {
        String s = conLai + khuc;
        conLai = "";
        for (int i; (i = s.indexOf(dau)) >= 0; ) {
            int j = s.indexOf(MOC, i + dau.length());
            if (j < 0) {
                ra(s.substring(0, i));
                conLai = s.substring(i);
                return;
            }
            ra(s.substring(0, i));
            het.accept(s.substring(i + dau.length(), j));
            s = s.substring(j + 1);
        }
        int giu = s.length();
        int moc = s.lastIndexOf(MOC);
        if (moc >= 0 && dau.startsWith(s.substring(moc))) giu = moc;
        var m = MA_MAU_DO_DANG.matcher(s);
        if (m.find()) giu = Math.min(giu, m.start());
        conLai = s.substring(giu);
        ra(s.substring(0, giu));
    }

    private void ra(String s) {
        String sach = MA_MAU.matcher(s).replaceAll("");
        if (!sach.isEmpty()) chu.accept(sach);
    }
}
