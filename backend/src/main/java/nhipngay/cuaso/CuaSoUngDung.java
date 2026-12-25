package nhipngay.cuaso;

import com.google.gson.JsonNull;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JFrame;
import javax.swing.Timer;
import nhipngay.windows.KhungDwm;
import org.cef.browser.CefBrowser;

/** Cửa sổ thường (Lịch, Tệp, Cài đặt...): khung thật của Windows nên chia màn hình và phím tắt chạy như mọi ứng dụng. */
final class CuaSoUngDung {
    private static final int CHO_LUU_MS = 400;
    private final JFrame khung;
    private final NhanChromium nhan;
    final CefBrowser trinhDuyet;

    CuaSoUngDung(NhanChromium nhan, String trang, String ten, List<Image> bieuTuong, Rectangle cho, Color mau, boolean toi, Consumer<Rectangle> khiDong) {
        this.nhan = nhan;
        khung = new JFrame(ten);
        trinhDuyet = nhan.taoDac(trang);
        khung.setIconImages(bieuTuong);
        khung.setMinimumSize(new Dimension(420, 360));
        khung.setBounds(cho);
        khung.setBackground(mau);
        khung.getContentPane().setBackground(mau);
        khung.add(trinhDuyet.getUIComponent());
        khung.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        khung.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { khiDong.accept(khung.getExtendedState() == Frame.NORMAL ? khung.getBounds() : null); }
        });
        khung.addNotify();
        toMau(mau, toi);
        khung.setVisible(true);
        raTruoc();
    }

    void toMau(Color mau, boolean toi) {
        KhungDwm.toMau(tay(), mau.getRGB() & 0xffffff, toi);
    }

    void raTruoc() {
        if ((khung.getExtendedState() & Frame.ICONIFIED) != 0) khung.setExtendedState(khung.getExtendedState() & ~Frame.ICONIFIED);
        khung.toFront();
        User32.INSTANCE.SetForegroundWindow(tay());
        Component u = trinhDuyet.getUIComponent();
        u.requestFocus();
        trinhDuyet.setFocus(true);
    }

    HWND tay() {
        return new HWND(Native.getComponentPointer(khung));
    }

    void dong() {
        khung.setVisible(false);
        // trang cần một nhịp để lưu chữ đang gõ dở
        nhan.bao(trinhDuyet, "sap-dong", JsonNull.INSTANCE);
        Timer t = new Timer(CHO_LUU_MS, e -> {
            nhan.dong(trinhDuyet);
            khung.dispose();
        });
        t.setRepeats(false);
        t.start();
    }
}
