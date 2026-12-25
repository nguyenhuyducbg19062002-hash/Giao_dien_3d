package nhipngay.cong;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class TepTest {
    @Test void khoangTuaVideo() {
        assertArrayEquals(new long[] {0, 99}, Tep.khoang(null, 100));
        assertArrayEquals(new long[] {10, 99}, Tep.khoang("bytes=10-", 100));
        assertArrayEquals(new long[] {10, 20}, Tep.khoang("bytes=10-20", 100));
        assertArrayEquals(new long[] {95, 99}, Tep.khoang("bytes=-5", 100));
        assertArrayEquals(new long[] {90, 99}, Tep.khoang("bytes=90-500", 100));
        assertNull(Tep.khoang("bytes=100-", 100));
    }
}
