package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NghiMayTest {
    @Test
    void boDemQuayVongVanDung() {
        assertEquals(5000, NghiMay.giua(1000, 6000));
        assertEquals(3000, NghiMay.giua(-1000, 2000));
    }
}
