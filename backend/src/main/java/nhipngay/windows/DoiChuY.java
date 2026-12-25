package nhipngay.windows;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LRESULT;
import com.sun.jna.platform.win32.WinUser;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Cửa sổ đang nhấp nháy đòi chú ý. Windows chỉ báo việc này qua tin nhắn nên cần một cửa sổ ẩn có luồng riêng. */
final class DoiChuY {
    private static final String LOP = "NhipNgayDoiChuY";
    private static final int NHAP_NHAY = 0x8006;
    private final Set<Long> dangDoi = ConcurrentHashMap.newKeySet();
    /** Giữ tham chiếu để hàm nhận tin không bị dọn khi Windows còn gọi. */
    private WinUser.WindowProc nhanTin;

    void batDau() {
        Thread t = new Thread(this::nghe, "doi-chu-y");
        t.setDaemon(true);
        t.start();
    }

    boolean co(long tay) {
        return dangDoi.contains(tay);
    }

    void daXem(long tay) {
        dangDoi.remove(tay);
    }

    void chiGiu(Set<Long> conMo) {
        dangDoi.retainAll(conMo);
    }

    private void nghe() {
        int tinVo = User32.INSTANCE.RegisterWindowMessage("SHELLHOOK");
        nhanTin = (h, tin, w, l) -> {
            if (tin == tinVo && w.intValue() == NHAP_NHAY) dangDoi.add(l.longValue());
            return tin == tinVo ? new LRESULT(0) : User32.INSTANCE.DefWindowProc(h, tin, w, l);
        };
        WinUser.WNDCLASSEX lop = new WinUser.WNDCLASSEX();
        lop.lpszClassName = LOP;
        lop.lpfnWndProc = nhanTin;
        lop.hInstance = Kernel32.INSTANCE.GetModuleHandle(null);
        User32.INSTANCE.RegisterClassEx(lop);
        HWND h = User32.INSTANCE.CreateWindowEx(0, LOP, "", 0, 0, 0, 0, 0, null, null, lop.hInstance, null);
        if (h == null || !HamCuaSo.RegisterShellHookWindow(Pointer.nativeValue(h.getPointer()))) {
            System.err.println("Không theo dõi được cửa sổ đòi chú ý");
            return;
        }
        WinUser.MSG m = new WinUser.MSG();
        while (User32.INSTANCE.GetMessage(m, null, 0, 0) > 0) User32.INSTANCE.DispatchMessage(m);
    }
}
