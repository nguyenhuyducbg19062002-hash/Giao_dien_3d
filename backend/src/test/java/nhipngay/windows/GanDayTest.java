package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import nhipngay.windows.XemTep.Muc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GanDayTest {
    @Test void giaiDuongDanCuaLnkVaBoTepDaMat(@TempDir Path t) throws Exception {
        Path dich = Files.writeString(t.resolve("Ghi chú.txt"), "x");
        Path recent = Files.createDirectory(t.resolve("recent"));
        loiTat(recent.resolve("a.lnk"), dich);
        loiTat(recent.resolve("b.lnk"), t.resolve("da-mat.txt"));
        assertEquals(List.of("Ghi chú.txt"), GanDay.tuRecent(recent, 10).stream().map(Muc::ten).toList());
        assertTrue(GanDay.tatCa(5).size() <= 5);
    }

    private static void loiTat(Path lnk, Path dich) throws Exception {
        TaoThu.chay("powershell", "-NoProfile", "-Command",
                "$l=(New-Object -ComObject WScript.Shell).CreateShortcut('" + lnk + "');$l.TargetPath='" + dich + "';$l.Save()");
    }

    @Test void docChuDungBangMa() {
        byte[] u8 = "Tiếng Việt".getBytes(StandardCharsets.UTF_8);
        assertEquals("Tiếng Việt", DocChu.giaiMa(u8, u8.length, false));
        assertEquals("Tiếng Vi", DocChu.giaiMa(u8, "Tiếng Vi".getBytes(StandardCharsets.UTF_8).length + 2, true));
        byte[] u16 = ((char) 0xFEFF + "Tiếng").getBytes(StandardCharsets.UTF_16LE);
        assertEquals("Tiếng", DocChu.giaiMa(u16, u16.length, false));
        byte[] cu = "café".getBytes(Charset.forName("windows-1258"));
        assertEquals("café", DocChu.giaiMa(cu, cu.length, false));
    }

    @Test void thuMucNhanhCoDuVaCoDungLuong() {
        List<ThuMucNhanh.Goc> ds = ThuMucNhanh.tatCa();
        assertTrue(ds.stream().map(ThuMucNhanh.Goc::id).toList().containsAll(List.of("man", "tai", "lieu", "anh", "vid", "nhac", "o-c", "rac")));
        ThuMucNhanh.Goc c = ds.stream().filter(g -> g.id().equals("o-c")).findFirst().orElseThrow();
        assertTrue(c.trong() > 0 && c.trong() < c.tong());
    }
}
