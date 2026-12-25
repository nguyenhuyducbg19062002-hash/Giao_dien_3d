package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class DongLenhTest {
    private static DongLenh tach(String dong, String... coThat) {
        return DongLenh.tach(dong, Set.of(coThat)::contains);
    }

    @Test void coNgoacKepVaThamSoGiuNguyenVan() {
        String exe = "C:\\Program Files\\Hãng Á\\setup.exe";
        assertEquals(new DongLenh(exe, "/uninstall \"C:\\a b\" --x"), tach("\"" + exe + "\"  /uninstall \"C:\\a b\" --x ", exe));
        assertEquals(new DongLenh(exe, ""), tach("\"" + exe + "\"", exe));
    }

    @Test void khongNgoacKepMaDuongDanCoDauCach() {
        String exe = "D:\\Game\\Delta Force\\launcher\\uninst.exe";
        assertEquals(new DongLenh(exe, ""), tach(exe, exe));
        assertEquals(new DongLenh(exe, "--uninstall"), tach(exe + " --uninstall", exe));
    }

    @Test void thuMucCoTenGiongChuongTrinh() {
        String exe = "C:\\a.exe tools\\go.exe";
        assertEquals(new DongLenh(exe, "/S"), tach(exe + " /S", exe));
    }

    @Test void khongChayTepLaChenOGiuaDuongDan() {
        String that = "C:\\Program Files\\App\\un.exe";
        assertEquals(that, tach(that + " /x", that, "C:\\Program.exe").chuongTrinh());
    }

    @Test void tenTranChiLayTrongThuMucHeThong() {
        String msi = DongLenh.heThong("MsiExec.exe");
        assertEquals(new DongLenh(msi, "/X{A}"), tach("MsiExec.exe /X{A}", msi));
        assertNull(tach("la.exe /x", "D:\\la.exe"));
    }

    @Test void trinhGoKhongConThiTraNull() {
        assertNull(tach("\"C:\\mat\\un.exe\" /S"));
        assertNull(tach("C:\\mat\\un.exe /S"));
        assertNull(tach("\"chưa đóng ngoặc"));
        assertNull(tach("\\\\may-la\\chung\\un.exe", "\\\\may-la\\chung\\un.exe"));
        assertNull(tach("   "));
    }

    @Test void moBienMoiTruong() {
        assertTrue(DongLenh.moBien("%SystemRoot%\\x").matches("(?i)[a-z]:\\\\windows\\\\x"));
        assertEquals("%KhongCoBienNay%", DongLenh.moBien("%KhongCoBienNay%"));
    }

    @Test void msiLuonGoBangMaSanPham() {
        String ma = "{89850E15-F7D6-476D-972E-F8F5215E4498}";
        assertEquals(ma, DongLenh.maMsi("MsiExec.exe /I" + ma));
        assertEquals(ma, DongLenh.maMsi("\"C:\\Windows\\System32\\msiexec.exe\" /x " + ma + " /qb"));
        assertNull(DongLenh.maMsi("\"C:\\Package Cache\\" + ma + "\\setup.exe\" /uninstall"));
        assertNull(DongLenh.maMsi("C:\\a\\khong-phai-msiexec-go.exe /x " + ma));
    }
}
