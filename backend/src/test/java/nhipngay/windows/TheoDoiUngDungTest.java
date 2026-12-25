package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;

class TheoDoiUngDungTest {
    // Windows giữ thư mục đang được theo dõi tới khi tiến trình thoát nên không bắt JUnit xóa
    @TempDir(cleanup = CleanupMode.NEVER) Path thuMuc;

    private TheoDoiUngDung theoDoi() {
        return new TheoDoiUngDung(List.of(new TheoDoiUngDung.Cho(thuMuc, true), new TheoDoiUngDung.Cho(thuMuc.resolve("khong-co"), true)));
    }

    @Test void thayLoiTatMoiVaLoiTatBiXoaTrongThuMucCon() throws Exception {
        Path con = Files.createDirectory(thuMuc.resolve("Nhóm"));
        TheoDoiUngDung t = theoDoi();
        assertFalse(t.vuaDoi());
        Path lnk = Files.writeString(con.resolve("Ứng dụng.lnk"), "x");
        assertTrue(DieuKhienCuaSo.cho(t::vuaDoi, 3000));
        DieuKhienCuaSo.ngu(300);
        while (t.vuaDoi()) DieuKhienCuaSo.ngu(100);
        Files.delete(lnk);
        assertTrue(DieuKhienCuaSo.cho(t::vuaDoi, 3000));
    }

    @Test void baoDanhSachMotLanRoiThoi() {
        UngDung u = new UngDung(theoDoi());
        u.danhSach();
        int[] lan = {0};
        for (int i = 0; i < 5; i++) u.soatUngDung(d -> lan[0]++);
        assertEquals(1, lan[0]);
    }
}
