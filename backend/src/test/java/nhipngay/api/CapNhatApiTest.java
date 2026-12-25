package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CapNhatApiTest {
    @TempDir Path t;
    private final List<List<String>> daChay = new ArrayList<>();

    private CapNhatApi api() {
        return new CapNhatApi(List.of(t, t.resolve("khong-co")), daChay::add);
    }

    @Test
    void timRaDungBoCai() throws Exception {
        Files.createFile(t.resolve("NhipNgay-Setup-1.2.0.exe"));
        Files.createFile(t.resolve("NhipNgay-Setup-1.3.0 (1).exe"));
        Files.createFile(t.resolve("NhipNgay-Setup-la.exe"));
        assertEquals(2, api().tim().size());
    }

    @Test
    void chiChayBoCaiNhipNgayCoThat() throws Exception {
        Path tot = Files.createFile(t.resolve("NhipNgay-Setup-1.2.0.exe"));
        Path khac = Files.createFile(t.resolve("khac.exe"));
        assertThrows(YeuCauSai.class, () -> api().cai(khac.toString()));
        assertThrows(YeuCauSai.class, () -> api().cai("NhipNgay-Setup-1.2.0.exe"));
        assertThrows(YeuCauSai.class, () -> api().cai(t.resolve("NhipNgay-Setup-9.0.0.exe").toString()));
        assertTrue(daChay.isEmpty());
        api().cai(tot.toString());
        assertEquals(List.of(tot.toString(), "/SILENT", "/NORESTART"), daChay.get(0));
    }
}
