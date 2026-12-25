package nhipngay.cuaso;

import com.google.gson.JsonElement;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.awt.Color;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import nhipngay.windows.Win;
import org.cef.browser.CefBrowser;

/** Cửa sổ trong suốt nằm trên các ứng dụng: thanh ứng dụng, thanh trên và các bảng. Bấm vào chỗ trong suốt thì lọt xuống dưới. */
final class CuaSoNoi {
    private final JFrame khung;
    private final NhanChromium nhan;
    final CefBrowser trinhDuyet;
    private final boolean tuAn;
    private long lucTuAn;

    CuaSoNoi(NhanChromium nhan, String trang, boolean nhanPhim, boolean tuAn) {
        this.nhan = nhan;
        this.tuAn = tuAn;
        khung = new JFrame("Nhịp Ngày " + trang);
        trinhDuyet = nhan.taoTrongSuot(trang);
        khung.setUndecorated(true);
        khung.setType(Window.Type.UTILITY);
        khung.setBackground(new Color(0, 0, 0, 0));
        khung.setAlwaysOnTop(true);
        khung.setFocusableWindowState(nhanPhim);
        khung.setLayout(new java.awt.BorderLayout());
        khung.add(trinhDuyet.getUIComponent());
        if (tuAn) khung.addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                lucTuAn = System.currentTimeMillis();
                an();
            }
        });
        khung.setBounds(0, 0, 10, 10);
        khung.addNotify();
        trinhDuyet.createImmediately();
    }

    void dat(Rectangle r) {
        khung.setBounds(r);
        khung.validate();
    }

    void hien() {
        khung.setVisible(true);
        khung.toFront();
        if (khung.isFocusableWindow()) trinhDuyet.getUIComponent().requestFocusInWindow();
        nhan.bao(trinhDuyet, "hien", com.google.gson.JsonNull.INSTANCE);
    }

    void an() {
        if (!khung.isVisible()) return;
        khung.setVisible(false);
        nhan.bao(trinhDuyet, "an", com.google.gson.JsonNull.INSTANCE);
    }

    /** Chuông và thông báo không bị đóng lây khi mở bảng khác. */
    void anNeuLaBang() {
        if (tuAn) an();
    }

    boolean dangHien() {
        return khung.isVisible();
    }

    /** Bấm lại đúng nút mở: bảng vừa tự ẩn vì mất tiêu điểm, đừng mở lại ngay. */
    boolean vuaTuAn() {
        return System.currentTimeMillis() - lucTuAn < 250;
    }

    void bao(String viec, JsonElement d) {
        nhan.bao(trinhDuyet, viec, d);
    }

    void lenTren() {
        Win.User32.GOI.SetWindowPos(tay(), Win.TREN_CUNG, 0, 0, 0, 0, Win.GIU_CO | Win.GIU_CHO | Win.KHONG_KICH_HOAT);
    }

    HWND tay() {
        return new HWND(Native.getComponentPointer(khung));
    }

    void dong() {
        nhan.dong(trinhDuyet);
        khung.dispose();
    }
}
