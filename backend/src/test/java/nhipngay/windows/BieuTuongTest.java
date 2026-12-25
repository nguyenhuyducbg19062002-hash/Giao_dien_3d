package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class BieuTuongTest {
    @Test void traLaiMauGocChoVienMo() {
        assertArrayEquals(new int[] {0x80FF0000, 0xFF102030, 0}, BieuTuong.boNhanSan(new int[] {0x80800000, 0xFF102030, 0}));
    }

    @Test void hinhKhongCoDoTrongThiLaDac() {
        assertArrayEquals(new int[] {0xFF102030, 0xFF000000}, BieuTuong.boNhanSan(new int[] {0x00102030, 0}));
    }

    @Test void hinhChuaNhanSanThiGiuNguyen() {
        assertArrayEquals(new int[] {0x40FF8000, 0xFFFFFFFF}, BieuTuong.boNhanSan(new int[] {0x40FF8000, 0xFFFFFFFF}));
    }

    @Test void hinhNhoGiuaKhungMoKhongTinhLaDay() {
        BufferedImage a = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < 96; i++) {
            a.setRGB(i, 0, 0xFFCCCCCC);
            a.setRGB(i, 95, 0xFFCCCCCC);
            a.setRGB(0, i, 0xFFCCCCCC);
            a.setRGB(95, i, 0xFFCCCCCC);
        }
        for (int y = 24; y < 72; y++) for (int x = 24; x < 72; x++) a.setRGB(x, y, 0xFF102030);
        assertEquals(0.5, BieuTuong.phanDay(a));
    }
}
