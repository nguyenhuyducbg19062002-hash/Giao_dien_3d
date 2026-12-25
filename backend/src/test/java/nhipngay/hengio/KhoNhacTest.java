package nhipngay.hengio;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KhoNhacTest {
    @TempDir Path goc;
    private Path thuMuc;
    private KhoNhac kho;

    @BeforeEach void mo() {
        thuMuc = goc.resolve("nhac");
        kho = new KhoNhac(thuMuc, 100);
    }

    private JsonObject them(String ten, int dai) throws Exception {
        return kho.them(ten, new ByteArrayInputStream(new byte[dai]));
    }

    @Test void themNgheXoaVaConSauKhiMoLai() throws Exception {
        JsonObject n = them("Bài hát ../..\\đẹp.MP3", 100);
        String id = n.get("id").getAsString();
        assertEquals("Bài hát ../..\\đẹp", n.get("ten").getAsString());
        kho = new KhoNhac(thuMuc, 100);
        assertEquals(thuMuc.resolve(id + ".mp3"), kho.tep(id));
        assertArrayEquals(new byte[100], Files.readAllBytes(kho.tep(id)));
        kho.xoa(id);
        assertNull(kho.tep(id));
        assertTrue(kho.tatCa().isEmpty());
        assertFalse(Files.exists(thuMuc.resolve(id + ".mp3")));
    }

    @Test void quaLonRongHoacSaiLoaiThiTuChoiVaKhongDeLaiTep() throws Exception {
        assertThrows(KhoNhac.NhacSai.class, () -> them("a.mp3", 101));
        assertThrows(KhoNhac.NhacSai.class, () -> them("a.mp3", 0));
        assertThrows(KhoNhac.NhacSai.class, () -> them("a.exe", 5));
        assertThrows(KhoNhac.NhacSai.class, () -> them("mp3", 5));
        assertThrows(KhoNhac.NhacSai.class, () -> them(null, 5));
        try (Stream<Path> s = Files.list(thuMuc)) {
            assertEquals(0, s.count());
        }
    }

    @Test void maLaKhongDocDuocTep() throws Exception {
        Files.writeString(goc.resolve("bi-mat.mp3"), "x");
        assertNull(kho.tep("../bi-mat"));
        assertNull(kho.tep(null));
    }
}
