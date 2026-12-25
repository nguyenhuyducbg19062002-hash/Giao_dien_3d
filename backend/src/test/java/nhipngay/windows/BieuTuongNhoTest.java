package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class BieuTuongNhoTest {
    private static BufferedImage ve(int canh) {
        BufferedImage a = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = a.createGraphics();
        g.setColor(new Color(0, 0, 0, 30));
        g.drawRect(0, 0, 95, 95);
        g.setColor(Color.RED);
        g.fillRect((96 - canh) / 2, (96 - canh) / 2, canh, canh);
        g.dispose();
        return a;
    }

    @Test
    void hinhBeGiuaKhungTrongThiXinCoNhoHon() {
        assertTrue(AnhNho.lotThom(ve(16)));
        assertTrue(AnhNho.lotThom(ve(40)));
    }

    @Test
    void hinhDayKhungThiGiuNguyen() {
        assertFalse(AnhNho.lotThom(ve(80)));
    }
}
