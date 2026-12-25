package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DuongAnToanTest {
    @ParameterizedTest
    @ValueSource(strings = {"", "a.txt", "..\\a", "\\\\may\\chung\\a", "\\\\?\\C:\\a", "\\\\.\\C:", "C:", "C:a", "C:\\a:b", "C:\\a?b", "http://a"})
    void chiNhanDuongDanDayDu(String s) {
        assertThrows(LoiTep.class, () -> DuongAnToan.doc(s));
    }

    @ParameterizedTest
    @ValueSource(strings = {"C:\\", "C:\\Windows", "C:\\Windows\\System32\\notepad.exe", "c:\\WINDOWS\\win.ini", "C:\\Program Files", "C:\\Program Files\\Common Files",
        "C:\\PROGRA~1\\Common Files", "C:\\Program Files (x86)", "C:\\ProgramData", "C:\\Users", "C:\\$Recycle.Bin", "C:\\Users\\..\\Windows\\notepad.exe"})
    void khongSuaDoCuaWindows(String s) {
        assertThrows(LoiTep.class, () -> DuongAnToan.duocSua(DuongAnToan.doc(s)));
    }

    @Test void khongSuaChinhThuMucCaNhan() {
        for (ThuMucNhanh.Goc g : ThuMucNhanh.tatCa())
            if (!g.duong().equals("rac")) assertThrows(LoiTep.class, () -> DuongAnToan.duocSua(Path.of(g.duong())), g.ten());
        assertThrows(LoiTep.class, () -> DuongAnToan.duocSua(Path.of(System.getenv("USERPROFILE"))));
        assertThrows(LoiTep.class, () -> DuongAnToan.duocSua(Path.of(System.getenv("LOCALAPPDATA"))));
    }

    @Test void khongGhiVaoThuMucWindowsKeCaDiVongQuaLienKet(@TempDir Path t) throws Exception {
        assertThrows(LoiTep.class, () -> DuongAnToan.duocGhiVao(Path.of("C:\\Windows\\Temp")));
        Path vong = TaoThu.junction(t.resolve("vong"), Path.of("C:\\Windows"));
        try {
            assertThrows(LoiTep.class, () -> DuongAnToan.duocGhiVao(vong));
            assertThrows(LoiTep.class, () -> DuongAnToan.duocSua(vong.resolve("win.ini")));
        } finally {
            Files.delete(vong);
        }
    }

    @Test void tepThuongThiDuoc(@TempDir Path t) throws Exception {
        Path f = Files.createFile(t.resolve("a.txt"));
        assertDoesNotThrow(() -> DuongAnToan.duocSua(f));
        assertDoesNotThrow(() -> DuongAnToan.duocGhiVao(t));
    }
}
