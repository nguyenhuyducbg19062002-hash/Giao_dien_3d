package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import nhipngay.windows.ViecChep.TrangThai;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ViecChepTest {
    @TempDir Path t;
    private Path den;

    @BeforeEach void dung() throws IOException {
        den = Files.createDirectory(t.resolve("den"));
    }

    private static TrangThai lam(List<Path> tu, Path den, boolean chuyen) {
        ViecChep v = new ViecChep("v", tu, den, chuyen);
        v.run();
        return v.trangThai();
    }

    private static List<String> ten(Path p) throws IOException {
        try (Stream<Path> s = Files.list(p)) {
            return s.map(x -> x.getFileName().toString()).sorted().toList();
        }
    }

    @Test void chepTrungTenThiThemSoKhongGhiDe() throws IOException {
        Path a = Files.writeString(t.resolve("a.txt"), "mới");
        Files.writeString(den.resolve("a.txt"), "cũ");
        TrangThai k = lam(List.of(a), den, false);
        assertEquals(List.of(), k.loi());
        assertEquals(List.of(den.resolve("a (2).txt").toString()), k.ketQua());
        assertEquals("cũ", Files.readString(den.resolve("a.txt")));
        assertEquals("mới", Files.readString(den.resolve("a (2).txt")));
        assertTrue(Files.exists(a));
        assertEquals(k.tong(), k.xong());
        lam(List.of(a), t, false);
        assertEquals("mới", Files.readString(t.resolve("a (2).txt")));
    }

    @Test void chepCaThuMucKeCaTepAnVaDauTaiTuMang() throws IOException {
        Path sau = Files.createDirectories(t.resolve("nguon/sau"));
        Files.setAttribute(Files.writeString(sau.resolve("an.txt"), "x"), "dos:hidden", true);
        Path tai = Files.writeString(t.resolve("nguon/tai.exe"), "MZ");
        // mất dấu "tải từ mạng" thì Windows không còn cảnh báo khi mở
        try (RandomAccessFile r = new RandomAccessFile(tai + ":Zone.Identifier", "rw")) {
            r.writeBytes("[ZoneTransfer]");
        }
        assertEquals(List.of(), lam(List.of(t.resolve("nguon")), den, false).loi());
        assertEquals("x", Files.readString(den.resolve("nguon/sau/an.txt")));
        try (RandomAccessFile r = new RandomAccessFile(den.resolve("nguon/tai.exe") + ":Zone.Identifier", "r")) {
            assertEquals("[ZoneTransfer]", r.readLine());
        }
    }

    @Test void chuyenKhongGhiDeVaChuyenTaiChoThiThoi() throws IOException {
        Path a = Files.writeString(t.resolve("a.txt"), "A");
        Files.writeString(den.resolve("a.txt"), "cũ");
        lam(List.of(a), t, true);
        assertTrue(Files.exists(a));
        lam(List.of(a), den, true);
        assertFalse(Files.exists(a));
        assertEquals("cũ", Files.readString(den.resolve("a.txt")));
        assertEquals("A", Files.readString(den.resolve("a (2).txt")));
    }

    @Test void khongDatThuMucVaoChinhNoKeCaQuaLienKet() throws Exception {
        Path cha = Files.createDirectory(t.resolve("cha"));
        Path con = Files.createDirectory(cha.resolve("con"));
        assertThrows(LoiTep.class, () -> new ViecChep("v", List.of(cha), con, true));
        assertThrows(LoiTep.class, () -> new ViecChep("v", List.of(cha), cha, false));
        Path vong = TaoThu.junction(t.resolve("vong"), con);
        try {
            assertThrows(LoiTep.class, () -> new ViecChep("v", List.of(cha), vong, true));
        } finally {
            Files.delete(vong);
        }
        // tên giống phần đầu nhưng là thư mục khác thì được
        Path cha2 = Files.createDirectory(t.resolve("cha2"));
        assertEquals(List.of(), lam(List.of(cha), cha2, true).loi());
    }

    @Test void khongDiTheoLienKetTrongThuMuc() throws Exception {
        Path n = Files.createDirectory(t.resolve("n"));
        Path ngoai = Files.createDirectory(t.resolve("ngoai"));
        Files.writeString(ngoai.resolve("quy.txt"), "quý");
        Path vong = TaoThu.junction(n.resolve("vong"), ngoai);
        try {
            assertEquals(1, lam(List.of(n), den, false).loi().size());
            assertFalse(Files.exists(den.resolve("n/vong")));
            assertEquals("quý", Files.readString(ngoai.resolve("quy.txt")));
        } finally {
            Files.delete(vong);
        }
    }

    @Test void huyGiuaChungKhongDeLaiTepDo() throws Exception {
        long dai = 600L << 20;
        Path to = t.resolve("to.bin");
        try (RandomAccessFile r = new RandomAccessFile(to.toFile(), "rw")) {
            r.setLength(dai);
        }
        ViecChep v = new ViecChep("v", List.of(to), den, false);
        Thread l = new Thread(v);
        l.start();
        while (v.trangThai().xong() == 0 && !v.trangThai().ketThuc()) Thread.sleep(1);
        v.huy();
        l.join(20_000);
        assertTrue(v.trangThai().ketThuc());
        assertTrue(v.trangThai().xong() < dai, "phải dừng trước khi chép hết");
        assertEquals(List.of(), ten(den));
        assertEquals(List.of(), v.trangThai().loi());
        assertTrue(Files.exists(to));
    }

    /** Bản gốc phải còn trong Thùng rác, không mất hẳn. Chỉ chạy được khi thư mục tạm và mã nguồn ở hai ổ khác nhau. */
    @Test void chuyenSangODiaKhacThiBanGocVaoThungRac() throws IOException {
        Path oKhac = Files.createTempDirectory(Path.of("target").toAbsolutePath(), "o-khac");
        String ma = "nhip-ngay-thử-" + System.nanoTime();
        try {
            assumeFalse(oKhac.getRoot().equals(t.getRoot()));
            Path nguon = Files.createDirectory(t.resolve(ma));
            Files.writeString(nguon.resolve("a.txt"), "A");
            TrangThai k = lam(List.of(nguon), oKhac, true);
            assertEquals(List.of(), k.loi());
            assertEquals("A", Files.readString(oKhac.resolve(ma).resolve("a.txt")));
            assertFalse(Files.exists(nguon));
            Path rac = ThungRac.xem(50_000).muc().stream().filter(m -> m.ten().equals(ma)).map(m -> Path.of(m.duong())).findFirst().orElseThrow();
            assertEquals(List.of(), ThungRac.layRa(List.of(rac)).loi());
            assertEquals("A", Files.readString(nguon.resolve("a.txt")));
        } finally {
            Files.deleteIfExists(oKhac.resolve(ma).resolve("a.txt"));
            Files.deleteIfExists(oKhac.resolve(ma));
            Files.delete(oKhac);
        }
    }

    @Test void motTepLoiThiTepKhacVanXong() throws Exception {
        Path khoa = Files.writeString(t.resolve("khoa.txt"), "x");
        Path b = Files.writeString(t.resolve("b.txt"), "B");
        try (AutoCloseable giu = TaoThu.giuTep(khoa)) {
            assertEquals(1, lam(List.of(khoa, b), den, true).loi().size());
            assertEquals(List.of("b.txt"), ten(den));
        }
        assertTrue(Files.exists(khoa));
    }
}
