package nhipngay.api;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Hàng đợi giữa chỗ đọc và chỗ báo sang giao diện. Đầy thì chỗ đọc phải chờ, lệnh in ồ ạt không làm phình bộ nhớ. */
final class HangDauRa {
    /** het khác null: lệnh đã xong. */
    record Muc(String chu, boolean loi, String het) {}

    private static final int DAY = 64 * 1024;
    private final Deque<Muc> hang = new ArrayDeque<>();
    private int dai;
    private boolean dong;

    synchronized void them(String chu, boolean loi) {
        while (dai > DAY && !dong) cho();
        Muc cuoi = hang.peekLast();
        if (cuoi != null && cuoi.het() == null && cuoi.loi() == loi) {
            hang.pollLast();
            hang.add(new Muc(cuoi.chu() + chu, loi, null));
        } else hang.add(new Muc(chu, loi, null));
        dai += chu.length();
        notifyAll();
    }

    synchronized void het(String s) {
        hang.add(new Muc("", false, s));
        notifyAll();
    }

    /** Chờ tới khi có chữ rồi lấy hết. Rỗng: đã đóng. */
    synchronized List<Muc> lay() {
        while (hang.isEmpty() && !dong) cho();
        List<Muc> ra = new ArrayList<>(hang);
        hang.clear();
        dai = 0;
        notifyAll();
        return ra;
    }

    synchronized void dong() {
        dong = true;
        notifyAll();
    }

    private void cho() {
        try {
            wait();
        } catch (InterruptedException e) {
            dong = true;
        }
    }
}
