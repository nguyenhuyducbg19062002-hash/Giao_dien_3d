package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TamWingetTest {
    @TempDir Path goc;

    private Path tep(String thuMuc) throws Exception {
        return Files.write(Files.createDirectories(goc.resolve(thuMuc)).resolve("a.exe"), new byte[9]);
    }

    @Test void xoaDungPhanCuaLanChayNay() throws Exception {
        Path cu = tep("A.B.1.0");
        TamWinget t = new TamWinget(goc, "A.B");
        Path moi = tep("A.B.2.0");
        Path khac = tep("A.Bc.1.0");
        t.xoaDo();
        assertFalse(Files.exists(moi.getParent()));
        assertTrue(Files.exists(cu));
        assertTrue(Files.exists(khac));
    }
}
