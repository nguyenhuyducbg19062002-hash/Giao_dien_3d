package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ChayNgamTest {
    private static final long APP = 900;
    private static final Function<String, PhanLoai.Loai> LOAI = d -> PhanLoai.cua(d, new ThongTinTep("", ""));
    private final Map<Integer, TienTrinh> may = new HashMap<>();

    private void them(int pid, int cha, String duong, long batDau, int mb) {
        may.put(pid, new TienTrinh(pid, cha, duong, batDau, mb * 1048576L));
    }

    private Map<String, Long> ds(Integer... coCuaSo) {
        return gom(coCuaSo).stream().map(ChayNgam.Nhom::tomTat).collect(Collectors.toMap(ChayNgam.UngDung::id, ChayNgam.UngDung::mb));
    }

    private Collection<ChayNgam.Nhom> gom(Integer... coCuaSo) {
        return ChayNgam.gom(may, Set.of(coCuaSo), APP, LOAI);
    }

    @Test void gopTienTrinhConVaoUngDungCha() {
        them(1, 0, "C:\\Windows\\explorer.exe", 1, 50);
        them(10, 1, "D:\\Ghi\\Ghi.exe", 2, 100);
        them(11, 10, "C:\\Program Files (x86)\\Microsoft\\EdgeWebView\\msedgewebview2.exe", 3, 30);
        them(12, 11, "C:\\Program Files (x86)\\Microsoft\\EdgeWebView\\msedgewebview2.exe", 4, 20);
        assertEquals(Map.of("windows", 50L, "ghi.exe", 150L), ds());
    }

    @Test void conCoCuaSoThiCaUngDungKhongPhaiChayNgam() {
        them(10, 0, "D:\\Terminal\\Terminal.exe", 1, 10);
        them(11, 10, "D:\\Viec\\viec.exe", 2, 10);
        assertEquals(Map.of(), ds(10));
        assertEquals(Map.of(), ds(11));
    }

    @Test void phuTrinhHeThongCoCuaSoVanLaHeThong() {
        them(1, 0, "C:\\Windows\\explorer.exe", 1, 50);
        assertEquals(Map.of("windows", 50L), ds(1));
    }

    @Test void pidDungLaiKhongBiNhanNhamCha() {
        them(10, 11, "D:\\A\\a.exe", 1, 10);
        them(11, 0, "D:\\B\\b.exe", 9, 10);
        assertEquals(Set.of("a.exe", "b.exe"), ds().keySet());
    }

    @Test void nhipNgayVaTienTrinhConLaHeThong() {
        them((int) APP, 1, "D:\\NhipNgay\\NhipNgay.exe", 1, 100);
        them(901, (int) APP, "D:\\NhipNgay\\jcef_helper.exe", 2, 50);
        assertEquals(Map.of("nhip-ngay", 150L), ds());
        assertThrows(LoiWindows.class, () -> ChayNgam.tat("nhip-ngay", gom()));
    }

    @Test void khongTatHeThongVaThuKhongCo() {
        them(1, 0, "C:\\Windows\\System32\\ctfmon.exe", 1, 5);
        them(2, 0, "C:\\Program Files\\NVIDIA Corporation\\nv.exe", 1, 5);
        for (String id : new String[] {"windows", "nv.exe", "khong-co.exe"}) assertThrows(LoiWindows.class, () -> ChayNgam.tat(id, gom()), id);
    }

    @Test void ungDungVuaMoCuaSoThiKhongTatDuoc() {
        them(10, 0, "D:\\Zalo\\Zalo.exe", 1, 10);
        assertThrows(LoiWindows.class, () -> ChayNgam.tat("zalo", gom(10)));
    }
}
