package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TachDauRaTest {
    private final StringBuilder chu = new StringBuilder();
    private final List<String> het = new ArrayList<>();
    private final TachDauRa t = new TachDauRa("ma", chu::append, het::add);

    @Test void dauHetLenhVaMaMauBiCatOBatKyDau() {
        String s = "a\033[31mđỏ\033[0m\033]0;tên\007b\001ma 0 QzpcXA==\001c";
        for (int i = 0; i < s.length(); i++) t.nhan(s.substring(i, i + 1));
        assertEquals("ađỏbc", chu.toString());
        assertEquals(List.of("0 QzpcXA=="), het);
    }

    @Test void chuongTrinhInRaKyTuGiongMocKhongLamKetChu() {
        t.nhan("x\001khac 0 \001y");
        t.nhan("z");
        assertEquals("x\001khac 0 \001yz", chu.toString());
        assertEquals(List.of(), het);
    }
}
