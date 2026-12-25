package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AnhNhoTest {
    @TempDir Path t;

    private Path anh(String ten, int rong, int cao) throws Exception {
        BufferedImage b = new BufferedImage(rong, cao, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, rong, cao / 2);
        g.setColor(Color.BLUE);
        g.fillRect(0, cao / 2, rong, cao);
        ImageIO.write(b, "png", t.resolve(ten).toFile());
        return t.resolve(ten);
    }

    @Test void taoAnhNhoDungTiLeDungChieuDungMau() throws Exception {
        AnhNho.Anh a = new AnhNho(1 << 20).lay(anh("a.png", 1200, 600), 256, false);
        BufferedImage b = ImageIO.read(new ByteArrayInputStream(a.than()));
        assertEquals(256, b.getWidth());
        assertEquals(128, b.getHeight());
        assertTrue(new Color(b.getRGB(128, 20)).getRed() > 200);
        assertTrue(new Color(b.getRGB(128, 110)).getBlue() > 200);
    }

    @Test void khongCoAnhThiNullTruKhiXinBieuTuong() throws Exception {
        AnhNho n = new AnhNho(1 << 20);
        Path chu = Files.writeString(t.resolve("a.khongbiet"), "x");
        assertNull(n.lay(chu, 256, false));
        assertNull(n.lay(Files.writeString(t.resolve("hong.png"), "x"), 256, false));
        assertNull(n.lay(t, 256, false));
        assertNotNull(n.lay(chu, 256, true));
        assertNotNull(n.lay(t, 256, true));
    }

    @Test void chuongTrinhThiLayBieuTuong() throws Exception {
        assertEquals("image/png", new AnhNho(1 << 20).lay(Path.of("C:\\Windows\\System32\\notepad.exe"), 256, false).kieu());
    }

    @Test void boNhoCoGioiHan() throws Exception {
        AnhNho n = new AnhNho(6000);
        for (int i = 0; i < 8; i++) n.lay(anh("b" + i + ".png", 300, 300), 256, false);
        assertTrue(n.dangNho() <= 6000, "đang nhớ " + n.dangNho());
    }
}
