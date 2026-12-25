package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class PhanLoaiTest {
    private static PhanLoai.Loai cua(String duong, String hang) {
        return PhanLoai.cua(duong, new ThongTinTep("Tên trong tệp", hang));
    }

    @ParameterizedTest
    @CsvSource({
            "C:\\Users\\A\\AppData\\Local\\Programs\\Zalo\\Zalo-26.12.10\\Zalo.exe, zalo",
            "C:\\Program Files\\Microsoft OneDrive\\26.218\\FileCoAuth.exe, onedrive",
            "C:\\Program Files\\Riot Vanguard\\vgtray.exe, vanguard",
            "D:\\UniKey\\UniKeyNT.exe, bo-go",
            "D:\\Git\\usr\\bin\\tail.exe, lap-trinh"})
    void thuCanGiuThiCoCanhBao(String duong, String id) {
        PhanLoai.Loai l = cua(duong, "");
        assertEquals(id, l.id());
        assertFalse(l.heThong());
        assertNotNull(l.canhBao());
    }

    @ParameterizedTest
    @ValueSource(strings = {"NVIDIA Corporation", "Cloudflare, Inc.", "Nahimic", "Intel Corporation", "Realtek Semiconductor"})
    void trinhDieuKhienVaBaoMatLaHeThong(String hang) {
        assertTrue(cua("D:\\X\\x.exe", hang).heThong());
    }

    @Test void ungDungLaLayTenTrongTep() {
        PhanLoai.Loai l = cua("D:\\X\\La.exe", "Hãng lạ");
        assertEquals("Tên trong tệp", l.ten());
        assertEquals("la.exe", l.id());
        assertFalse(l.heThong());
        assertNull(l.canhBao());
    }

    @Test void thuMucWindowsOODiaKhacCungLaHeThong() {
        assertTrue(cua("E:\\WINDOWS\\System32\\ctfmon.exe", "").heThong());
        assertFalse(cua("D:\\WindowsGame\\game.exe", "").heThong());
    }
}
