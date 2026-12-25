package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

/** Dựng thứ cần thử mà Java không tự tạo được. */
final class TaoThu {
    private TaoThu() {}

    static Path junction(Path noi, Path dich) throws IOException, InterruptedException {
        chay("cmd", "/c", "mklink", "/J", noi.toString(), dich.toString());
        return noi;
    }

    /** Mở kiểu không cho đổi tên hay xóa, giống ứng dụng khác đang dùng tệp. */
    static AutoCloseable giuTep(Path p) throws IOException {
        return new RandomAccessFile(p.toFile(), "rw");
    }

    static void chay(String... lenh) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(lenh).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        assertEquals(0, p.waitFor(), String.join(" ", lenh));
    }
}
