package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class NhanhGitTest {
    @TempDir Path tam;

    @Test void docNhanhOThuMucCon() throws Exception {
        Path con = Files.createDirectories(tam.resolve("a/b"));
        assertNull(NhanhGit.cua(con.toString()));
        Files.createDirectories(tam.resolve(".git"));
        Files.writeString(tam.resolve(".git/HEAD"), "ref: refs/heads/tinh-nang/nhạc\n");
        assertEquals("tinh-nang/nhạc", NhanhGit.cua(con.toString()));
        Files.writeString(tam.resolve(".git/HEAD"), "0123456789abcdef\n");
        assertEquals("0123456", NhanhGit.cua(con.toString()));
    }

    @Test void banSaoLamViecVaDuongKhongPhaiThuMuc() throws Exception {
        Files.createDirectories(tam.resolve("kho/worktrees/x"));
        Files.writeString(tam.resolve("kho/worktrees/x/HEAD"), "ref: refs/heads/x\n");
        Files.createDirectories(tam.resolve("x"));
        Files.writeString(tam.resolve("x/.git"), "gitdir: ../kho/worktrees/x\n");
        assertEquals("x", NhanhGit.cua(tam.resolve("x").toString()));
        assertNull(NhanhGit.cua("HKLM:\\SOFTWARE"));
    }
}
