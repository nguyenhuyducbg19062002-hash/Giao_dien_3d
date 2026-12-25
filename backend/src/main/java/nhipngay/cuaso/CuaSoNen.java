package nhipngay.cuaso;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import java.awt.Component;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.Rectangle;
import java.awt.Window;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import nhipngay.windows.Win;
import org.cef.browser.CefBrowser;

/** Lớp nền phủ một màn hình, nằm ngay trên hình nền Windows và dưới mọi ứng dụng. */
final class CuaSoNen {
    private static final int CHU_SO_HUU = -8;
    private static final int LAN_VE_LAI = 14;
    private final JFrame khung = new JFrame("Nhịp Ngày");
    private final NhanChromium nhan;
    final CefBrowser trinhDuyet;
    final GraphicsDevice manHinh;
    private boolean biChe;

    CuaSoNen(NhanChromium nhan, GraphicsDevice manHinh, boolean chinh) {
        this.nhan = nhan;
        this.manHinh = manHinh;
        GraphicsConfiguration g = manHinh.getDefaultConfiguration();
        trinhDuyet = nhan.taoDac(chinh ? "nen" : "nen-phu");
        khung.setUndecorated(true);
        khung.setType(Window.Type.UTILITY);
        khung.setFocusableWindowState(false);
        khung.setBackground(java.awt.Color.BLACK);
        khung.setBounds(g.getBounds());
        khung.add(trinhDuyet.getUIComponent());
        khung.addNotify();
        // chủ sở hữu là cửa sổ nền của Windows: phím Windows + D không thu nhỏ lớp này
        HWND nenGoc = User32.INSTANCE.FindWindow("Progman", null);
        if (nenGoc != null) Win.User32.GOI.SetWindowLongPtr(tay(), CHU_SO_HUU, nenGoc.getPointer());
        khung.setVisible(true);
        trinhDuyet.createImmediately();
        xuongDay();
        ganKhungVe();
    }

    /** Khi bị che, Swing không vẽ nên JCEF không gắn cửa sổ con; phải tự gọi vẽ vài lần đầu. */
    private void ganKhungVe() {
        int[] lan = {0};
        Timer t = new Timer(300, null);
        t.addActionListener(e -> {
            Component u = trinhDuyet.getUIComponent();
            if (!khung.isDisplayable() || ++lan[0] > LAN_VE_LAI) {
                t.stop();
                return;
            }
            if (u.getGraphics() != null) u.paint(u.getGraphics());
            choDayKhung();
        });
        t.start();
    }

    private void choDayKhung() {
        Rectangle r = diemAnh(manHinh);
        User32.INSTANCE.EnumChildWindows(tay(), (con, d) -> {
            char[] ten = new char[128];
            User32.INSTANCE.GetClassName(con, ten, ten.length);
            if (!Native.toString(ten).contains("D3D")) Win.User32.GOI.SetWindowPos(con, null, 0, 0, r.width, r.height, Win.GIU_THU_TU | Win.KHONG_KICH_HOAT | Win.HIEN | Win.GIU_CHO);
            return true;
        }, null);
    }

    void xuongDay() {
        Win.User32.GOI.SetWindowPos(tay(), Win.DUOI_CUNG, 0, 0, 0, 0, Win.GIU_CO | Win.GIU_CHO | Win.KHONG_KICH_HOAT);
    }

    /** Vùng màn hình theo điểm ảnh thật; java.awt trả theo tỷ lệ phóng của Windows. */
    static Rectangle diemAnh(GraphicsDevice d) {
        GraphicsConfiguration g = d.getDefaultConfiguration();
        double k = g.getDefaultTransform().getScaleX();
        Rectangle b = g.getBounds();
        return new Rectangle(b.x, b.y, (int) Math.round(b.width * k), (int) Math.round(b.height * k));
    }

    void baoChe(boolean che) {
        if (che == biChe) return;
        biChe = che;
        nhan.bao(trinhDuyet, "che-kin", new com.google.gson.JsonPrimitive(che));
    }

    HWND tay() {
        return new HWND(Native.getComponentPointer(khung));
    }

    void dong() {
        SwingUtilities.invokeLater(() -> {
            nhan.dong(trinhDuyet);
            khung.dispose();
        });
    }
}
