package nhipngay.cuaso;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.awt.Color;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import org.cef.browser.CefBrowser;

/** Màn hình chờ phủ mọi màn hình. Trang "cho" tự gọi đóng khi có phím hoặc chuột. */
final class ManHinhCho {
    private final NhanChromium nhan;
    private final List<JFrame> khung = new ArrayList<>();
    private final List<CefBrowser> trinhDuyet = new ArrayList<>();

    ManHinhCho(NhanChromium nhan) {
        this.nhan = nhan;
    }

    boolean dangHien() {
        return !khung.isEmpty();
    }

    void hien() {
        if (dangHien()) return;
        GraphicsDevice chinh = QuanLyCuaSo.manHinhChinh();
        for (GraphicsDevice d : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            CefBrowser b = nhan.taoDac(d.equals(chinh) ? "cho" : "cho-phu");
            JFrame f = new JFrame("Nhịp Ngày");
            f.setUndecorated(true);
            f.setType(Window.Type.UTILITY);
            f.setBackground(Color.BLACK);
            f.getContentPane().setBackground(Color.BLACK);
            f.setAlwaysOnTop(true);
            f.setBounds(d.getDefaultConfiguration().getBounds());
            f.setCursor(Toolkit.getDefaultToolkit().createCustomCursor(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), new Point(), "an"));
            f.add(b.getUIComponent());
            f.setVisible(true);
            khung.add(f);
            trinhDuyet.add(b);
            if (d.equals(chinh)) {
                f.toFront();
                User32.INSTANCE.SetForegroundWindow(new HWND(Native.getComponentPointer(f)));
                b.getUIComponent().requestFocus();
                b.setFocus(true);
            }
        }
    }

    void dong() {
        khung.forEach(f -> f.setVisible(false));
        trinhDuyet.forEach(nhan::dong);
        khung.forEach(JFrame::dispose);
        khung.clear();
        trinhDuyet.clear();
    }
}
