package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** Trọn vòng gỡ trên registry thật bằng một ứng dụng giả NhipNgayThu; trình gỡ giả chỉ xóa đúng khóa đó. */
@Timeout(60)
class CaiGoThatTest {
    private static final String GOC = "Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\";
    private static final String KHOA = "NhipNgayThu_" + ProcessHandle.current().pid();
    private static final String TEN = "NhipNgayThu ứng dụng giả";

    @TempDir Path tam;
    private final List<HangViec.Viec> tin = new CopyOnWriteArrayList<>();
    private final HangViec hang = new HangViec(tin::add);
    private final UngDungDaCai daCai = new UngDungDaCai();
    private final GoUngDung go = new GoUngDung(daCai, new GoiStore(), hang, 1500, 1500);

    private void taoMuc(String lenhGo) {
        Advapi32Util.registryCreateKey(WinReg.HKEY_CURRENT_USER, GOC + KHOA);
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, GOC + KHOA, "DisplayName", TEN);
        Advapi32Util.registrySetStringValue(WinReg.HKEY_CURRENT_USER, GOC + KHOA, "UninstallString", lenhGo);
        Advapi32Util.registrySetIntValue(WinReg.HKEY_CURRENT_USER, GOC + KHOA, "EstimatedSize", 2048);
    }

    private static boolean conKhoa() {
        return Advapi32Util.registryKeyExists(WinReg.HKEY_CURRENT_USER, GOC + KHOA);
    }

    @AfterEach void don() {
        if (conKhoa()) Advapi32Util.registryDeleteKey(WinReg.HKEY_CURRENT_USER, GOC + KHOA);
    }

    /** Trình gỡ giả: đợi một nhịp rồi xóa khóa của chính nó, nằm trong thư mục có dấu cách. */
    private String trinhGo(boolean xoa) throws Exception {
        Path vbs = Files.createDirectory(tam.resolve("trinh go")).resolve("go bo.vbs");
        Files.write(vbs, ("WScript.Sleep 900\r\n" + (xoa ? "CreateObject(\"WScript.Shell\").RegDelete \"HKCU\\" + GOC + KHOA + "\\\"\r\n" : "")).getBytes(StandardCharsets.US_ASCII));
        return "wscript.exe //B \"" + vbs + "\"";
    }

    private MucCai muc() {
        return daCai.danhSach().stream().filter(m -> m.ten().equals(TEN)).findFirst().orElseThrow();
    }

    private HangViec.Viec doiXong(String ma) throws InterruptedException {
        while (true) {
            for (HangViec.Viec v : tin) if (v.viec().equals(ma) && !v.dangLam()) return v;
            Thread.sleep(50);
        }
    }

    @Test void goXongChiKhiMucBienMat() throws Exception {
        taoMuc(trinhGo(true));
        MucCai m = muc();
        assertEquals(2048, m.kb());
        HangViec.Viec v = doiXong(go.go(m.id()).viec());
        assertEquals("xong", v.trangThai(), v.chu());
        assertTrue(tin.stream().anyMatch(x -> x.chu().equals("Đang chờ trình gỡ của " + TEN)));
        assertFalse(conKhoa());
        assertTrue(daCai.danhSach().stream().noneMatch(x -> x.ten().equals(TEN)));
    }

    @Test void trinhGoDongMaMucConThiKhongBaoDaGo() throws Exception {
        taoMuc(trinhGo(false));
        HangViec.Viec v = doiXong(go.go(muc().id()).viec());
        assertEquals("chua-ro", v.trangThai());
        assertTrue(conKhoa());
    }

    @Test void trinhGoMatThiNoiRo() throws Exception {
        taoMuc("\"" + tam.resolve("mat.exe") + "\" /S");
        assertEquals("loi", doiXong(go.go(muc().id()).viec()).trangThai());
    }

    @Test void idLaThiTuChoi() {
        assertThrows(LoiCaiGo.class, () -> go.go("calc.exe"));
        assertThrows(LoiCaiGo.class, () -> go.go("r:khong-co"));
    }
}
