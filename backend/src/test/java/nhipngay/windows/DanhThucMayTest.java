package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DanhThucMayTest {
    @Test void doiGioSangFileTime() {
        assertEquals(116_444_736_000_000_000L, DanhThucMay.sangFileTime(0));
    }

    /** Đặt xa một năm rồi hủy ngay nên không đánh thức máy nào. */
    @Test void windowsNhanLenhDatVaHuy() {
        try (DanhThucMay d = new DanhThucMay()) {
            assertTrue(d.dat(System.currentTimeMillis() + 365L * 24 * 3_600_000));
            assertTrue(d.dat(-1));
        }
    }
}
