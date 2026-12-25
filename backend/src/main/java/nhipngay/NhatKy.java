package nhipngay;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Ghi lỗi ra tệp để còn tra khi app chạy không có cửa sổ dòng lệnh. Giữ lần chạy này và lần trước. */
final class NhatKy {
    private NhatKy() {}

    static void ghiRaTep(Path tep) throws IOException {
        if (Files.exists(tep)) Files.move(tep, tep.resolveSibling("nhat-ky-truoc.txt"), StandardCopyOption.REPLACE_EXISTING);
        PrintStream ra = new PrintStream(Files.newOutputStream(tep), true, StandardCharsets.UTF_8);
        System.setOut(ra);
        System.setErr(ra);
    }
}
