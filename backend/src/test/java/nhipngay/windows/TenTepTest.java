package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TenTepTest {
    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "a/b", "a\\b", "a:b", "a*", "a?", "a\"b", "<a>", "a|b", "a\tb", "tên.", "..", ".", "CON", "con.txt", "nul", "LPT1.pdf", "com¹", "aux .txt"})
    void tuChoiTenWindowsKhongNhan(String ten) {
        assertThrows(LoiTep.class, () -> TenTep.kiem(ten));
    }

    @Test void nhanTenThuongVaBoKhoangTrangHaiDau() {
        assertEquals("Báo cáo tháng 1.docx", TenTep.kiem("  Báo cáo tháng 1.docx "));
        assertEquals("console.txt", TenTep.kiem("console.txt"));
        assertEquals(".gitignore", TenTep.kiem(".gitignore"));
    }

    @Test void trungThiThemSoTruocPhanDuoi(@TempDir Path t) throws IOException {
        Files.createFile(t.resolve("a.txt"));
        Files.createFile(t.resolve("a (2).txt"));
        Files.createDirectory(t.resolve("v1.0"));
        Files.createFile(t.resolve(".env"));
        assertEquals(t.resolve("b.txt"), TenTep.khongTrung(t, "b.txt", false));
        assertEquals(t.resolve("a (3).txt"), TenTep.khongTrung(t, "a.txt", false));
        assertEquals(t.resolve("v1.0 (2)"), TenTep.khongTrung(t, "v1.0", true));
        assertEquals(t.resolve(".env (2)"), TenTep.khongTrung(t, ".env", false));
    }
}
