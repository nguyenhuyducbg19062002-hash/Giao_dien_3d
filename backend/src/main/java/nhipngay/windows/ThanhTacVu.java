package nhipngay.windows;

import com.google.gson.JsonPrimitive;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.util.ArrayList;
import java.util.List;
import nhipngay.luutru.Kho;

/**
 * Ẩn thanh tác vụ của Windows và trả lại đúng như cũ.
 * Trạng thái gốc được ghi xuống đĩa TRƯỚC khi đổi, nên app chết giữa chừng vẫn trả lại được.
 */
public final class ThanhTacVu {
    private static final String KHOA = "thanhTacVu";
    private static final int DOC = 4;
    private static final int GHI = 10;
    private static final int TU_AN = 1;
    private final Kho traLai;

    public ThanhTacVu(Kho traLai) {
        this.traLai = traLai;
    }

    public void an() {
        if (thanh().isEmpty()) return;
        if (!traLai.doc(KHOA).isJsonPrimitive()) traLai.ghi(KHOA, new JsonPrimitive(trangThai()));
        // tự ẩn: để Windows trả lại phần màn hình mà thanh tác vụ đang giữ chỗ
        datTrangThai(trangThai() | TU_AN);
        giuAn();
    }

    /** Explorer tự hiện lại thanh khi mở Start, khởi động lại hoặc cắm màn hình, nên phải gọi đều. */
    public void giuAn() {
        for (HWND h : thanh()) if (User32.INSTANCE.IsWindowVisible(h)) User32.INSTANCE.ShowWindow(h, 0);
    }

    public void traLai() {
        if (traLai.doc(KHOA).isJsonPrimitive()) datTrangThai(traLai.doc(KHOA).getAsInt());
        for (HWND h : thanh()) User32.INSTANCE.ShowWindow(h, 8);
        traLai.ghi(KHOA, com.google.gson.JsonNull.INSTANCE);
    }

    private static int trangThai() {
        return (int) Win.Shell32.GOI.SHAppBarMessage(DOC, new Win.AppBar(null));
    }

    private static void datTrangThai(int so) {
        Win.AppBar d = new Win.AppBar(User32.INSTANCE.FindWindow("Shell_TrayWnd", null));
        d.lParam = Pointer.createConstant(so);
        Win.Shell32.GOI.SHAppBarMessage(GHI, d);
    }

    private static List<HWND> thanh() {
        List<HWND> ra = new ArrayList<>();
        HWND chinh = User32.INSTANCE.FindWindow("Shell_TrayWnd", null);
        if (chinh != null) ra.add(chinh);
        for (HWND h = null; (h = User32.INSTANCE.FindWindowEx(null, h, "Shell_SecondaryTrayWnd", null)) != null; ) ra.add(h);
        return ra;
    }
}
