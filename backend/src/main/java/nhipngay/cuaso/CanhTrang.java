package nhipngay.cuaso;

import com.google.gson.JsonPrimitive;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.Timer;
import org.cef.browser.CefBrowser;

/**
 * JCEF đôi khi đánh rơi một lời gọi lúc tạo trình duyệt, cửa sổ sẽ trống mãi. Hỏi thăm từng trang mới mở,
 * trang nào không đáp thì tải lại.
 */
final class CanhTrang {
    private static final int HOI_MS = 2000;
    private static final int TAI_LAI_SAU = 4;
    private static final int THOI_SAU = 20;

    private record Muc(CefBrowser trinhDuyet, String trang, AtomicInteger lan) {}

    private final Map<Integer, Muc> cho = new ConcurrentHashMap<>();
    private final AtomicInteger dem = new AtomicInteger();
    private final NhanChromium nhan;

    CanhTrang(NhanChromium nhan) {
        this.nhan = nhan;
        new Timer(HOI_MS, e -> cho.forEach(this::hoi)).start();
    }

    void theoDoi(CefBrowser b, String trang) {
        cho.put(dem.incrementAndGet(), new Muc(b, trang, new AtomicInteger()));
    }

    void sanSang(int so) {
        cho.remove(so);
    }

    void bo(CefBrowser b) {
        cho.values().removeIf(m -> m.trinhDuyet() == b);
    }

    private void hoi(int so, Muc m) {
        int lan = m.lan().incrementAndGet();
        if (lan > THOI_SAU) {
            System.err.println("Cửa sổ " + m.trang() + " không lên được");
            cho.remove(so);
        } else if (lan % TAI_LAI_SAU == 0) {
            System.err.println("Tải lại cửa sổ " + m.trang());
            nhan.taiLai(m.trinhDuyet(), m.trang());
        } else nhan.bao(m.trinhDuyet(), "hoi-tham", new JsonPrimitive(so));
    }
}
