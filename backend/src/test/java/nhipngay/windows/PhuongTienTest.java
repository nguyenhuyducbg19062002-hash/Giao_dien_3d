package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinUser;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import nhipngay.windows.PhuongTien.TrangThai;
import nhipngay.windows.PhuongTien.Viec;
import org.junit.jupiter.api.Test;

/** Dùng một cửa sổ ẩn giả làm Spotify, không đụng Spotify thật. */
class PhuongTienTest {
    private static final String LOP = "NhipNgayThuSpotify";
    private final BlockingQueue<Long> nhan = new LinkedBlockingQueue<>();
    private final WinUser.WindowProc xuLy = (h, tin, w, l) -> {
        if (tin == 0x0319) nhan.add(l.longValue());
        return User32.INSTANCE.DefWindowProc(h, tin, w, l);
    };

    @Test void docTieuDe() {
        TrangThai dang = PhuongTien.tuTieuDe("Đen - Nấu ăn cho em - Remix", TrangThai.DONG);
        assertEquals(new TrangThai(true, true, "Nấu ăn cho em - Remix", "Đen"), dang);
        TrangThai nghi = PhuongTien.tuTieuDe("Spotify Free", dang);
        assertEquals(new TrangThai(true, false, "Nấu ăn cho em - Remix", "Đen"), nghi);
        assertEquals(nghi, PhuongTien.tuTieuDe("Spotify Free", nghi));
        TrangThai qc = PhuongTien.tuTieuDe("Advertisement", dang);
        assertEquals(new TrangThai(true, true, "Quảng cáo", null), qc);
        assertEquals(new TrangThai(true, false, null, null), PhuongTien.tuTieuDe("Spotify Free", qc));
        assertEquals(new TrangThai(true, false, null, null), PhuongTien.tuTieuDe("Spotify", TrangThai.DONG));
    }

    @Test void timDungCuaSoVaGuiDungLenh() throws Exception {
        CompletableFuture<HWND> mo = new CompletableFuture<>();
        Thread t = new Thread(() -> chayCuaSo(mo));
        t.start();
        HWND h = mo.get(5, TimeUnit.SECONDS);
        String exe = java.nio.file.Path.of(ProcessHandle.current().info().command().orElseThrow()).getFileName().toString();
        PhuongTien p = new PhuongTien(exe, LOP);
        assertEquals("Bài", p.doc().baiHat());
        for (Viec v : new Viec[] {Viec.PHAT, Viec.SAU, Viec.TRUOC}) assertTrue(p.lam(v));
        assertEquals(14L << 16, nhan.poll(3, TimeUnit.SECONDS));
        assertEquals(11L << 16, nhan.poll(3, TimeUnit.SECONDS));
        assertEquals(12L << 16, nhan.poll(3, TimeUnit.SECONDS));
        assertFalse(new PhuongTien("khac.exe", LOP).doc().dangMo());
        User32.INSTANCE.PostMessage(h, WinUser.WM_CLOSE, null, null);
        t.join(3000);
        assertFalse(p.doc().dangMo());
        assertFalse(p.lam(Viec.PHAT));
    }

    private void chayCuaSo(CompletableFuture<HWND> mo) {
        WinUser.WNDCLASSEX c = new WinUser.WNDCLASSEX();
        c.hInstance = Kernel32.INSTANCE.GetModuleHandle(null);
        c.lpszClassName = LOP;
        c.lpfnWndProc = xuLy;
        User32.INSTANCE.RegisterClassEx(c);
        HWND h = User32.INSTANCE.CreateWindowEx(0, LOP, "Nghệ sĩ - Bài", 0, 0, 0, 10, 10, null, null, c.hInstance, null);
        mo.complete(h);
        WinUser.MSG m = new WinUser.MSG();
        while (User32.INSTANCE.IsWindow(h) && User32.INSTANCE.GetMessage(m, h, 0, 0) > 0) {
            User32.INSTANCE.TranslateMessage(m);
            User32.INSTANCE.DispatchMessage(m);
        }
        User32.INSTANCE.UnregisterClass(LOP, c.hInstance);
    }
}
