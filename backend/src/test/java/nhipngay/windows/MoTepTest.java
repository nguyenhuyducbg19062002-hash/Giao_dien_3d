package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoTepTest {
    @ParameterizedTest
    @ValueSource(strings = {"exe", "EXE", "bat", "cmd", "com", "msi", "msix", "appx", "appinstaller", "ps1", "vbs", "js", "lnk", "url", "scr", "hta", "reg", "jar", "pif", "cpl"})
    void tepChayDuocPhaiHoi(String duoi) {
        assertTrue(MoTep.canHoi(Path.of("C:\\x\\Ảnh đẹp.jpg." + duoi)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a.jpg", "a.pdf", "a.docx", "a.mp4", "a.txt", "a.zip", "khong-duoi"})
    void tepThuongThiKhongHoi(String ten) {
        assertFalse(MoTep.canHoi(Path.of("C:\\x", ten)));
    }

    @Test void loiTatTrenManHinhMoLuonConChuongTrinhVanHoi() {
        Path man = Path.of(ThuMucNhanh.tatCa().get(0).duong());
        assertFalse(MoTep.canHoi(man.resolve("Ứng dụng.lnk")));
        assertFalse(MoTep.canHoi(man.resolve("Game.url")));
        assertTrue(MoTep.canHoi(man.resolve("Cài đặt.exe")));
        assertTrue(MoTep.canHoi(man.resolve("Thư mục con").resolve("a.lnk")));
    }

    @Test void nguoiDungTuChoiHopXinQuyenThiImLang() {
        assertNull(MoTep.loiMo(1223, "a.exe"));
        assertNull(MoTep.loiMo(0, "a.exe"));
        assertNotNull(MoTep.loiMo(5, "a.exe"));
        assertNotNull(MoTep.loiMo(1155, "a.la"));
    }

    @Test void chiLoaiChayDuocMoiXinQuyenQuanTri(@TempDir Path t) throws Exception {
        Path anh = Files.writeString(t.resolve("a.jpg"), "x");
        assertThrows(LoiTep.class, () -> MoTep.mo(anh, true));
    }

    /** Nháy một cửa sổ đen nên chỉ chạy khi được yêu cầu: -Dnhipngay.thu-mo=1. */
    @Test @EnabledIfSystemProperty(named = "nhipngay.thu-mo", matches = "1")
    void moBangWindowsVoiThuMucLamViecDung(@TempDir Path t) throws Exception {
        Path noi = Files.createDirectory(t.resolve("thư mục có dấu"));
        MoTep.mo(Files.writeString(noi.resolve("thu.cmd"), "@echo duoc> ket-qua.txt\r\n@exit\r\n"), false);
        for (int i = 0; i < 100 && !Files.exists(noi.resolve("ket-qua.txt")); i++) Thread.sleep(50);
        Thread.sleep(500);
        assertEquals("duoc", Files.readString(noi.resolve("ket-qua.txt")).strip());
    }
}
