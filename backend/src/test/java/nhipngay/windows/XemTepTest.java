package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import nhipngay.windows.XemTep.KetQua;
import nhipngay.windows.XemTep.Muc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XemTepTest {
    @TempDir Path t;

    private static List<String> ten(KetQua k) {
        return k.muc().stream().map(Muc::ten).sorted().toList();
    }

    @Test void boTepAnVaTepHeThong() throws Exception {
        Files.writeString(t.resolve("thấy.txt"), "12345");
        Files.createDirectory(t.resolve("con"));
        Files.setAttribute(Files.createFile(t.resolve("an.txt")), "dos:hidden", true);
        Files.setAttribute(Files.createFile(t.resolve("desktop.ini")), "dos:system", true);
        KetQua k = XemTep.thuMuc(t, 100);
        assertEquals(List.of("con", "thấy.txt"), ten(k));
        Muc m = k.muc().stream().filter(x -> !x.thuMuc()).findFirst().orElseThrow();
        assertEquals(5, m.co());
        assertEquals(t.resolve("thấy.txt").toString(), m.duong());
    }

    @Test void vaiNghinTepVanNhanhVaCoGioiHan() throws Exception {
        for (int i = 0; i < 3000; i++) Files.createFile(t.resolve("tep" + i));
        long luc = System.nanoTime();
        assertEquals(3000, XemTep.thuMuc(t, 20_000).muc().size());
        assertTrue(System.nanoTime() - luc < 2_000_000_000L);
        KetQua it = XemTep.thuMuc(t, 100);
        assertEquals(100, it.muc().size());
        assertTrue(it.catBot());
    }

    @Test void timKhongCanDauTrongThuMucCon() throws Exception {
        Path sau = Files.createDirectories(t.resolve("a/b/Đồ án"));
        Files.createFile(sau.resolve("Báo cáo tháng Mười Hai.docx"));
        Files.createFile(t.resolve("khac.txt"));
        assertEquals(List.of("Báo cáo tháng Mười Hai.docx"), ten(XemTep.tim(t, "bao cao THANG", 10, 5000)));
        assertEquals(List.of("Đồ án"), ten(XemTep.tim(t, "đồ án", 10, 5000)));
        assertTrue(XemTep.tim(t, " ", 10, 5000).muc().isEmpty());
    }

    @Test void timDungDungHanSoVaHanGio() throws Exception {
        for (int i = 0; i < 50; i++) Files.createFile(t.resolve("x" + i));
        KetQua k = XemTep.tim(t, "x", 10, 5000);
        assertEquals(10, k.muc().size());
        assertTrue(k.catBot());
        assertTrue(XemTep.tim(t, "x", 1000, 0).catBot());
    }

    @Test void timKhongDiVongTheoLienKet() throws Exception {
        Path that = Files.createDirectory(t.resolve("that"));
        Files.createFile(that.resolve("kim.txt"));
        Path vong = TaoThu.junction(that.resolve("vong"), t);
        try {
            assertEquals(1, XemTep.tim(t, "kim", 100, 5000).muc().size());
            assertTrue(XemTep.thuMuc(that, 10).muc().stream().anyMatch(m -> m.thuMuc() && m.ten().equals("vong")));
        } finally {
            Files.delete(vong);
        }
    }

    @Test void thuMucKhongCoQuyenBaoCauDeHieu() {
        LoiTep e = assertThrows(LoiTep.class, () -> XemTep.thuMuc(Path.of("C:\\System Volume Information"), 10));
        assertTrue(e.getMessage().startsWith("Windows không cho phép xem"), e.getMessage());
    }

    @Test void tepDaMatThiBoQua() throws Exception {
        Path f = Files.createFile(t.resolve("a"));
        assertEquals(1, XemTep.thongTin(List.of(f, t.resolve("mat"))).size());
    }
}
