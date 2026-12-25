package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class NhipNgayTuGoTest {
    private static UngDungDaCai.Khoa khoa(String ten, Map<String, Object> v) {
        return new UngDungDaCai.Khoa(UngDungDaCai.Noi.TAI_KHOAN, ten, v);
    }

    @Test void khongChoGoChinhNhipNgay() {
        assertTrue(UngDungDaCai.khongGo(khoa(UngDungDaCai.MA_NHIP_NGAY, Map.of("DisplayName", "Nhịp Ngày", "UninstallString", "x"))).contains("thoát Nhịp Ngày"));
        assertNull(UngDungDaCai.khongGo(khoa("NhipNgayThu", Map.of("UninstallString", "x"))));
        assertNotNull(UngDungDaCai.khongGo(khoa("Edge", Map.of("UninstallString", "x", "NoRemove", 1))));
        assertNotNull(UngDungDaCai.khongGo(khoa("Trống", Map.of("DisplayName", "a"))));
    }

    @Test void anThanhPhanVaBanVa() {
        assertTrue(khoa("a", Map.of("DisplayName", "A")).hienRa());
        assertFalse(khoa("a", Map.of("DisplayName", "A", "SystemComponent", 1)).hienRa());
        assertFalse(khoa("a", Map.of("DisplayName", "A", "ParentKeyName", "B")).hienRa());
        assertFalse(khoa("a", Map.of("DisplayName", "A", "ReleaseType", "Security Update")).hienRa());
        assertFalse(khoa("a", Map.of("DisplayName", " ")).hienRa());
    }

    @Test void canhBaoDungThu() {
        for (String s : new String[] {"Microsoft Visual C++ 2013 Redistributable (x64) - 12.0.30501", "Microsoft .NET Runtime - 8.0.1 (x64)", "NVIDIA Graphics Driver 610.78", "Realtek Audio Control", "HEIF Image Extension"})
            assertNotNull(CanhBaoGo.cho(s), s);
        for (String s : new String[] {"Google Chrome", "Zalo 26.11.12", "Spotify", "Visual Studio Code", "Paint", "Node.js"})
            assertNull(CanhBaoGo.cho(s), s);
    }
}
