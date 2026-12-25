package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ChayTepTest {
    @TempDir Path tam;

    @Test void chiNhanTepCaiDatCoThat() throws Exception {
        Path exe = Files.writeString(tam.resolve("cài đặt [1].exe"), "x").toRealPath();
        assertEquals(exe, ChayTep.kiem("  \"" + exe + "\" "));
        Path txt = Files.writeString(tam.resolve("a.txt"), "x");
        Files.createDirectory(tam.resolve("thu-muc.exe"));
        for (String s : new String[] {txt.toString(), txt + ":b.exe", tam.resolve("mat.exe").toString(), tam.resolve("thu-muc.exe").toString(), "a.exe", "\\\\may\\chung\\a.exe", "\\\\?\\" + exe, "https://vi-du.vn/a.exe", ""})
            assertThrows(LoiCaiGo.class, () -> ChayTep.kiem(s), s);
    }

    @Test void lietKeDungDuoi() throws Exception {
        for (String s : new String[] {"a.EXE", "b.msi", "c.msix", "d.zip", "e.exe.crdownload", "exe"}) Files.writeString(tam.resolve(s), "x");
        assertEquals(List.of("a.EXE", "b.msi", "c.msix"), ChayTep.trong(tam).stream().map(ChayTep.TepCai::ten).sorted().toList());
        assertEquals(List.of(), ChayTep.trong(tam.resolve("khong-co")));
    }

    @Test void docChuKyThat() throws Exception {
        Path khong = Files.writeString(tam.resolve("không ký.exe"), "x");
        String ky = ProcessHandle.current().info().command().orElseThrow();
        List<ChayTep.ChuKy> k = ChayTep.chuKy(List.of(khong.toString(), ky));
        assertFalse(k.get(0).trangThai().equals("hop-le"));
        assertEquals("hop-le", k.get(1).trangThai());
        assertTrue(k.get(1).hang().length() > 2);
    }

    @Test void docDisplayIcon() {
        String exe = DongLenh.heThong("notepad.exe");
        assertNotNull(BieuTuongDaCai.tep("\"" + exe + "\",-101"));
        assertNotNull(BieuTuongDaCai.tep(exe + ",0"));
        assertNull(BieuTuongDaCai.tep("\\\\may\\a.ico"));
        assertNull(BieuTuongDaCai.tep(""));
        assertEquals("51E058986D7FD67479E28F5F12E54489", BieuTuongDaCai.maDaoMsi("{89850E15-F7D6-476D-972E-F8F5215E4498}"));
    }

    @Test void goiStoreAnThiLaThanhPhan() {
        assertTrue(GoiStore.coUngDungHien("<Applications><Application Id=\"a\"><uap:VisualElements/></Application></Applications>"));
        assertFalse(GoiStore.coUngDungHien("<Applications><Application Id=\"a\"><uap:VisualElements AppListEntry=\"none\"/></Application></Applications>"));
        assertFalse(GoiStore.coUngDungHien("<Package></Package>"));
        assertTrue(GoiStore.TEN_GOI.matcher("Microsoft.Paint_11.2609.441.0_x64__8wekyb3d8bbwe").matches());
        assertFalse(GoiStore.TEN_GOI.matcher("a'; calc").matches());
    }
}
