package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Phần tính toán của màn hình, loa, pin; không chạm vào máy. */
class ThietBiTest {
    @Test void hauToMaManHinhHaiNguonKhopNhau() {
        assertEquals("AUOAF90\\4&26abd569&0&UID8388688", DoSangLaptop.ma("DISPLAY\\AUOAF90\\4&26abd569&0&UID8388688_0"));
        assertEquals("AUOAF90\\4&26abd569&0&UID8388688", DoSangManRoi.maTuDuong("\\\\?\\DISPLAY#AUOAF90#4&26abd569&0&UID8388688#{e6f07b5f}"));
    }

    @Test void mucSangTheoKhoangCuaManHinh() {
        assertEquals(50, DoSangManRoi.phanTram(20, 60, 100));
        assertEquals(60, DoSangManRoi.giaTri(20, 100, 50));
        assertEquals(100, DoSangManRoi.giaTri(0, 100, 100));
    }

    @Test void docTenManHinhTrongEdid() {
        byte[] e = new byte[128];
        e[54 + 18 + 3] = (byte) 0xfc;
        byte[] ten = "DT-IP2409S\n  ".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(ten, 0, e, 54 + 18 + 5, ten.length);
        // khối đầu là thời gian quét, không phải chữ
        e[54] = 1;
        assertEquals("DT-IP2409S", DoSangManRoi.tenTrongEdid(e));
        assertEquals("", DoSangManRoi.tenTrongEdid(new byte[0]));
    }

    @Test void tenLoaDeHieu() {
        assertEquals("Loa (Realtek Audio)", AmLuong.tenLoa(1, "Realtek(R) Audio"));
        assertEquals("Tai nghe", AmLuong.tenLoa(3, " "));
    }

    @Test void mayKhongPinThiPinLaNull() {
        JsonObject o = new JsonObject();
        TrangThaiMay.themPin(o, 1, 128, 255);
        assertTrue(o.get("pin").isJsonNull());
        assertEquals(false, o.get("dangSac").getAsBoolean());
        TrangThaiMay.themPin(o, 1, 8, 90);
        assertEquals(90, o.get("pin").getAsInt());
        assertTrue(o.get("dangSac").getAsBoolean());
    }

    @Test void anhSangDemChiHaLucVaLam() {
        short[] thang = new short[768];
        for (int i = 0; i < 768; i++) thang[i] = (short) ((i % 256) * 257);
        assertArrayEquals(thang, AnhSangDem.giai(AnhSangDem.goi(thang)));
        short[] v = AnhSangDem.ngaVang(thang);
        assertEquals(65535, v[255] & 0xffff);
        assertEquals(53739, v[511] & 0xffff);
        assertEquals(39321, v[767] & 0xffff);
    }
}
