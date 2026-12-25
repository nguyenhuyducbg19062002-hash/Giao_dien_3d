package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SuaTepTest {
    @TempDir Path t;

    @Test void doiTenTrungThiThemSoKhongGhiDe() throws IOException {
        Path a = Files.writeString(t.resolve("a.txt"), "A");
        Path b = Files.writeString(t.resolve("b.txt"), "B");
        Path moi = SuaTep.doiTen(a, "b.txt");
        assertEquals(t.resolve("b (2).txt"), moi);
        assertEquals("A", Files.readString(moi));
        assertEquals("B", Files.readString(b));
    }

    @Test void doiChuHoaChuThuongGiuNguyenTen() throws IOException {
        Path moi = SuaTep.doiTen(Files.createFile(t.resolve("anh.JPG")), "Anh.jpg");
        assertEquals("Anh.jpg", moi.toRealPath().getFileName().toString());
    }

    @Test void tepDangMoBaoCauDeHieu() throws Exception {
        Path a = Files.writeString(t.resolve("a.txt"), "A");
        try (AutoCloseable giu = TaoThu.giuTep(a)) {
            LoiTep e = assertThrows(LoiTep.class, () -> SuaTep.doiTen(a, "b.txt"));
            assertTrue(e.getMessage().contains("đang được ứng dụng khác dùng"), e.getMessage());
        }
    }

    @Test void thuMucMoiTrungThiThemSo() throws IOException {
        assertEquals(t.resolve("Mới"), SuaTep.thuMucMoi(t, "Mới"));
        assertEquals(t.resolve("Mới (2)"), SuaTep.thuMucMoi(t, "Mới"));
        assertThrows(LoiTep.class, () -> SuaTep.thuMucMoi(t, "a/b"));
    }
}
