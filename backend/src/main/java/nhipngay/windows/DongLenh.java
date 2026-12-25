package nhipngay.windows;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tách dòng lệnh gỡ trong registry thành chương trình và phần tham số giữ nguyên văn. */
record DongLenh(String chuongTrinh, String thamSo) {
    private static final Pattern HET_TEN = Pattern.compile("\\.(exe|com|bat|cmd|msc)(?=\\s|,|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MSI = Pattern.compile("(?i)[/-][xi]\\s*\"?(\\{[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}})");
    private static final Pattern BIEN = Pattern.compile("%([^%]+)%");

    static DongLenh tach(String dong) {
        return tach(dong, DongLenh::coTep);
    }

    /**
     * Không ngoặc kép mà đường dẫn có dấu cách thì lấy đoạn ngắn nhất vừa kết thúc bằng đuôi chương trình vừa có thật.
     * Không thử "C:\\Program.exe" như CreateProcess, vì tệp lạ đặt ở đó sẽ được chạy thay.
     */
    static DongLenh tach(String dong, Predicate<String> coThat) {
        String s = moBien(dong.strip());
        if (s.isEmpty()) return null;
        if (s.startsWith("\"")) {
            int het = s.indexOf('"', 1);
            if (het < 2) return null;
            return trong(s.substring(1, het), s.substring(het + 1), coThat);
        }
        Matcher m = HET_TEN.matcher(s);
        while (m.find()) {
            DongLenh d = trong(s.substring(0, m.end()), s.substring(m.end()), coThat);
            if (d != null) return d;
        }
        int cach = s.indexOf(' ');
        String dau = cach < 0 ? s : s.substring(0, cach);
        return trong(dau + ".exe", cach < 0 ? "" : s.substring(cach), coThat);
    }

    /** Tên trần như MsiExec.exe chỉ được lấy trong thư mục hệ thống, không dò PATH. */
    private static DongLenh trong(String tep, String thamSo, Predicate<String> coThat) {
        String t = tep.strip().replace('/', '\\');
        if (!t.contains("\\")) t = heThong(t);
        if (!t.matches("(?i)[a-z]:\\\\.+") || !coThat.test(t)) return null;
        return new DongLenh(t, thamSo.strip());
    }

    /** Mã sản phẩm khi dòng lệnh là msiexec, để gỡ bằng /x kể cả khi hãng ghi /I (mở hộp sửa chữa). */
    static String maMsi(String dong) {
        if (dong == null || !dong.strip().toLowerCase().matches("\"?([a-z]:\\\\[^\"]*\\\\)?msiexec(\\.exe)?\"?\\s.*")) return null;
        Matcher m = MSI.matcher(dong);
        return m.find() ? m.group(1) : null;
    }

    static String heThong(String ten) {
        return Path.of(System.getenv("SystemRoot"), "System32", ten).toString();
    }

    static String moBien(String s) {
        return BIEN.matcher(s).replaceAll(m -> {
            String v = System.getenv(m.group(1));
            return Matcher.quoteReplacement(v == null ? m.group() : v);
        });
    }

    private static boolean coTep(String s) {
        try {
            return Files.isRegularFile(Path.of(s));
        } catch (InvalidPathException e) {
            return false;
        }
    }
}
