package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Chỉ so lệnh sẽ chạy, không bao giờ chạm vào MayThat. */
class NguonTest {
    private final List<String> daLam = new ArrayList<>();
    private boolean coNguDong = true;
    private final Nguon nguon = new Nguon(new Nguon.May() {
        @Override public void chay(List<String> lenh) {
            assertTrue(lenh.get(0).toLowerCase().endsWith("\\system32\\shutdown.exe"), lenh.get(0));
            daLam.add(String.join(" ", lenh.subList(1, lenh.size())));
        }

        @Override public void khoa() { daLam.add("khoa"); }

        @Override public void ngu() { daLam.add("ngu"); }

        @Override public Nguon.KieuNgu kieuNgu() { return new Nguon.KieuNgu(true, coNguDong); }
    });

    @Test void moiViecRaDungLenh() {
        for (String v : List.of("khoa", "dang-xuat", "ngu", "ngu-dong", "khoi-dong-lai", "tat")) nguon.lam(v);
        assertEquals(List.of("khoa", "/l", "ngu", "/h", "/r /t 0", "/s /t 0"), daLam);
    }

    @Test void viecLaThiTuChoi() {
        assertThrows(LoiWindows.class, () -> nguon.lam("format"));
        assertEquals(List.of(), daLam);
    }

    @Test void mayChuaBatNguDongThiBao() {
        coNguDong = false;
        assertThrows(LoiWindows.class, () -> nguon.lam("ngu-dong"));
        assertEquals(List.of(), daLam);
    }
}
