package org.cef.browser;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.AlphaComposite;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.function.Consumer;
import javax.swing.JComponent;
import org.cef.CefBrowserSettings;
import org.cef.CefClient;
import org.cef.callback.CefDragData;
import org.cef.handler.CefRenderHandler;
import org.cef.handler.CefScreenInfo;

/**
 * Trình duyệt vẽ vào ảnh có kênh trong suốt, để thanh ứng dụng và các bảng nổi có góc bo thật.
 * JCEF chỉ có bản vẽ qua OpenGL nền đặc. Nằm trong gói org.cef.browser vì CefBrowser_N không công khai.
 */
public final class TrinhDuyetTrongSuot extends CefBrowser_N implements CefRenderHandler {
    private final Khung khung = new Khung();
    private BufferedImage anh;
    private BufferedImage anhChon;
    private Rectangle cho = new Rectangle();

    public TrinhDuyetTrongSuot(CefClient khach, String url) {
        super(khach, url, null, null, null, new CefBrowserSettings());
    }

    @Override public void createImmediately() {
        if (getNativeRef("CefBrowser") == 0) createBrowser(getClient(), 0, getUrl(), true, true, null, getRequestContext());
    }

    @Override public Component getUIComponent() { return khung; }

    @Override public CefRenderHandler getRenderHandler() { return this; }

    @Override protected CefBrowser_N createDevToolsBrowser(CefClient c, String u, CefRequestContext x, CefBrowser_N cha, Point p) { return null; }

    private double tyLe() {
        GraphicsConfiguration g = khung.getGraphicsConfiguration();
        return g == null ? 1 : g.getDefaultTransform().getScaleX();
    }

    @Override public Rectangle getViewRect(CefBrowser b) {
        return new Rectangle(0, 0, Math.max(1, khung.getWidth()), Math.max(1, khung.getHeight()));
    }

    @Override public boolean getScreenInfo(CefBrowser b, CefScreenInfo t) {
        Rectangle r = getViewRect(b);
        t.Set(tyLe(), 32, 8, false, r, r);
        return true;
    }

    @Override public Point getScreenPoint(CefBrowser b, Point p) {
        Point g = khung.isShowing() ? khung.getLocationOnScreen() : new Point();
        g.translate(p.x, p.y);
        return g;
    }

    @Override public void onPopupShow(CefBrowser b, boolean hien) {
        if (!hien) {
            synchronized (khung) { anhChon = null; }
            khung.repaint();
        }
    }

    @Override public void onPopupSize(CefBrowser b, Rectangle r) { cho = r; }

    @Override public void onPaint(CefBrowser b, boolean chon, Rectangle[] ban, ByteBuffer du, int rong, int cao) {
        synchronized (khung) {
            BufferedImage a = chon ? anhChon : anh;
            boolean moi = a == null || a.getWidth() != rong || a.getHeight() != cao;
            if (moi) a = new BufferedImage(rong, cao, BufferedImage.TYPE_INT_ARGB_PRE);
            int[] diem = ((DataBufferInt) a.getRaster().getDataBuffer()).getData();
            IntBuffer nguon = du.order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
            for (Rectangle r : moi ? new Rectangle[] {new Rectangle(rong, cao)} : ban)
                for (int y = r.y; y < r.y + r.height; y++) {
                    nguon.position(y * rong + r.x);
                    nguon.get(diem, y * rong + r.x, r.width);
                }
            if (chon) anhChon = a;
            else anh = a;
        }
        khung.repaint();
    }

    @Override public void addOnPaintListener(Consumer<CefPaintEvent> c) {}

    @Override public void setOnPaintListener(Consumer<CefPaintEvent> c) {}

    @Override public void removeOnPaintListener(Consumer<CefPaintEvent> c) {}

    @Override public java.util.concurrent.CompletableFuture<BufferedImage> createScreenshot(boolean goc) {
        synchronized (khung) { return java.util.concurrent.CompletableFuture.completedFuture(anh); }
    }

    @Override public boolean onCursorChange(CefBrowser b, int kieu) {
        java.awt.EventQueue.invokeLater(() -> khung.setCursor(Cursor.getPredefinedCursor(kieu)));
        return true;
    }

    @Override public boolean startDragging(CefBrowser b, CefDragData d, int m, int x, int y) { return false; }

    @Override public void updateDragCursor(CefBrowser b, int v) {}

    /** Phần Swing: vẽ ảnh và chuyển chuột, phím vào trang. */
    private final class Khung extends JComponent {
        Khung() {
            setOpaque(false);
            setFocusable(true);
            setFocusTraversalKeysEnabled(false);
            MouseAdapter chuot = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { requestFocusInWindow(); sendMouseEvent(e); }
                @Override public void mouseReleased(MouseEvent e) { sendMouseEvent(e); }
                @Override public void mouseEntered(MouseEvent e) { sendMouseEvent(e); }
                @Override public void mouseExited(MouseEvent e) { sendMouseEvent(e); }
                @Override public void mouseMoved(MouseEvent e) { sendMouseEvent(e); }
                @Override public void mouseDragged(MouseEvent e) { sendMouseEvent(e); }
                @Override public void mouseWheelMoved(MouseWheelEvent e) { sendMouseWheelEvent(e); }
            };
            addMouseListener(chuot);
            addMouseMotionListener(chuot);
            addMouseWheelListener(chuot);
            addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) { sendKeyEvent(e); }
                @Override public void keyReleased(KeyEvent e) { sendKeyEvent(e); }
                @Override public void keyTyped(KeyEvent e) { sendKeyEvent(e); }
            });
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { setFocus(true); }
                @Override public void focusLost(FocusEvent e) { setFocus(false); }
            });
            addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) { wasResized(getWidth(), getHeight()); }
            });
        }

        @Override public Dimension getPreferredSize() { return getSize(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setComposite(AlphaComposite.SrcOver);
            double k = 1 / tyLe();
            synchronized (this) {
                if (anh != null) g.drawImage(anh, java.awt.geom.AffineTransform.getScaleInstance(k, k), null);
                if (anhChon != null) {
                    g.translate(cho.x, cho.y);
                    g.drawImage(anhChon, java.awt.geom.AffineTransform.getScaleInstance(k, k), null);
                }
            }
            g.dispose();
        }
    }
}
