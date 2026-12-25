package nhipngay.cuaso;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Biểu tượng ở khay Windows: đường quay lại Nhịp Ngày khi đang dùng giao diện gốc. */
public final class BieuTuongKhay {
    private BieuTuongKhay() {}

    public static void gan(Image anh, BooleanSupplier laNhipNgay, Consumer<Boolean> doi, Runnable thoat) {
        if (!SystemTray.isSupported()) return;
        PopupMenu m = new PopupMenu();
        MenuItem nhipNgay = new MenuItem("Dùng giao diện Nhịp Ngày");
        MenuItem windows = new MenuItem("Dùng giao diện Windows");
        MenuItem tat = new MenuItem("Thoát Nhịp Ngày");
        nhipNgay.addActionListener(e -> doi.accept(true));
        windows.addActionListener(e -> doi.accept(false));
        tat.addActionListener(e -> thoat.run());
        m.add(nhipNgay);
        m.add(windows);
        m.addSeparator();
        m.add(tat);
        TrayIcon t = new TrayIcon(anh, "Nhịp Ngày", m);
        t.setImageAutoSize(true);
        t.addActionListener(e -> doi.accept(!laNhipNgay.getAsBoolean()));
        try {
            SystemTray.getSystemTray().add(t);
        } catch (AWTException e) {
            System.err.println("Chưa gắn được biểu tượng ở khay: " + e.getMessage());
        }
    }
}
