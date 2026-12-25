package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Rectangle;
import org.junit.jupiter.api.Test;

class XepCuaSoTest {
    private static Rectangle o(Rectangle vung, double x, double y, double w, double h) {
        return XepCuaSo.oDiemAnh(vung, new XepCuaSo.O(null, null, x, y, w, h));
    }

    @Test void baCotKhitNhauVaDuBeRong() {
        Rectangle v = new Rectangle(37, 30, 1883, 1001);
        double b = 1.0 / 3;
        Rectangle a = o(v, 0, 0, b, 1);
        Rectangle g = o(v, b, 0, b, 1);
        Rectangle c = o(v, 2 * b, 0, b, 1);
        assertEquals(v.x, a.x);
        assertEquals(a.x + a.width, g.x);
        assertEquals(g.x + g.width, c.x);
        assertEquals(v.x + v.width, c.x + c.width);
        assertEquals(v.height, a.height);
    }

    @Test void buDungVienTrongSuot() {
        int[] ngoai = {93, 100, 507, 407};
        int[] that = {100, 100, 500, 400};
        assertEquals(new Rectangle(-7, 0, 974, 1087), XepCuaSo.buVien(new Rectangle(0, 0, 960, 1080), ngoai, that));
    }
}
