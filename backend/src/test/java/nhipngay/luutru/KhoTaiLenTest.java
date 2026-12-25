package nhipngay.luutru;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import nhipngay.luutru.KhoTaiLen.Muc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KhoTaiLenTest {
    @TempDir Path tam;
    private Path goc;
    private KhoTaiLen kho;

    @BeforeEach void mo() {
        goc = tam.resolve("tai-len");
        kho = new KhoTaiLen(goc, 1 << 20, 20);
    }

    private static InputStream chu(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] zip(Charset bangMa, String... tenVaNoiDung) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(b, bangMa)) {
            for (int i = 0; i < tenVaNoiDung.length; i += 2) {
                z.putNextEntry(new ZipEntry(tenVaNoiDung[i]));
                z.write(tenVaNoiDung[i + 1].getBytes(StandardCharsets.UTF_8));
            }
        }
        return b.toByteArray();
    }

    private List<Muc> nhanZip(String... tenVaNoiDung) throws IOException {
        return kho.nhanZip("goi.zip", new ByteArrayInputStream(zip(StandardCharsets.UTF_8, tenVaNoiDung)));
    }

    /** Không còn gì ngoài thư mục tạm rỗng, và không có tệp nào rơi ra ngoài kho. */
    private void phaiSach() throws IOException {
        try (Stream<Path> s = Files.walk(tam)) {
            assertEquals(List.of(), s.filter(Files::isRegularFile).toList());
        }
        try (Stream<Path> s = Files.list(goc)) {
            assertEquals(List.of(goc.resolve(".tam")), s.toList());
        }
        try (Stream<Path> s = Files.list(goc.resolve(".tam"))) {
            assertEquals(List.of(), s.toList());
        }
    }

    @Test void zipCoTenNguyHiemThiTuChoiCaGoi() throws IOException {
        for (String ten : List.of("../thoat.txt", "a/../../../thoat.txt", "..\\..\\thoat.txt", "/thoat.txt", "\\thoat.txt", "\\\\may\\chung\\a.txt",
                "C:/thoat.txt", "C:thoat.txt", "a.txt:an", ".. /thoat.txt", "a/... /b.txt", "CON", "a/nul.txt", "aux.html", "COM1.jpg", "lpt¹.png", "a/CONIN$",
                "con .txt", "a\0.png", "a\n.png", "../", "a".repeat(201))) {
            assertThrows(TepKhongNhan.class, () -> nhanZip("index.html", "<head></head>", ten, "x"), ten);
            phaiSach();
        }
    }

    @Test void tepGuiLenCoTenNguyHiemThiHuyCaLan() throws IOException {
        for (String ten : List.of("../thoat.png", "C:\\thoat.png", "nul.png", "")) {
            String id = kho.moi("bo");
            kho.ghi(id, "index.html", chu("x"));
            assertThrows(TepKhongNhan.class, () -> kho.ghi(id, ten, chu("x")), ten);
            assertThrows(TepKhongNhan.class, () -> kho.xong(id));
            phaiSach();
        }
    }

    @Test void zipPhinhToHoacQuaNhieuTepThiTuChoi() throws IOException {
        assertThrows(TepKhongNhan.class, () -> nhanZip("index.html", "a".repeat(600_000), "b.txt", "b".repeat(600_000)));
        phaiSach();
        String[] nhieu = new String[42];
        for (int i = 0; i < 42; i += 2) {
            nhieu[i] = "t" + i + ".html";
            nhieu[i + 1] = "x";
        }
        assertThrows(TepKhongNhan.class, () -> nhanZip(nhieu));
        phaiSach();
    }

    @Test void nhieuTepNhoCongLaiQuaLonThiTuChoi() throws IOException {
        String id = kho.moi("bo");
        kho.ghi(id, "a.png", chu("a".repeat(700_000)));
        assertThrows(TepKhongNhan.class, () -> kho.ghi(id, "b.png", chu("b".repeat(700_000))));
        phaiSach();
    }

    @Test void dutGiuaChungThiDonSach() throws IOException {
        InputStream dut = new InputStream() {
            private int n;

            @Override public int read() throws IOException {
                if (n++ > 100_000) throw new IOException("đứt kết nối");
                return 'a';
            }
        };
        String id = kho.moi("phim.mp4");
        assertThrows(IOException.class, () -> kho.ghi(id, "phim.mp4", dut));
        phaiSach();
    }

    @Test void zipHongHoacRongThiBaoLoi() throws IOException {
        assertThrows(TepKhongNhan.class, () -> kho.nhanZip("a.zip", chu("không phải zip")));
        assertThrows(TepKhongNhan.class, () -> nhanZip("ghi-chu.txt", "x"));
        phaiSach();
    }

    @Test void goiWebGiuCayThuMucVaCoKichBanDung() throws IOException {
        List<Muc> ds = nhanZip("goi/index.html", "<!doctype html><HEAD lang=vi><title>á</title>", "goi/phu/index.html", "x", "goi/anh/to.png", "ảnh to", "goi/preview.jpg", "p",
                "goi/cai-dat.exe", "x", "__MACOSX/goi/index.html", "x", "goi/.an", "x");
        assertEquals(1, ds.size());
        Muc m = ds.get(0);
        assertEquals("web", m.kieu());
        assertEquals("goi/index.html", m.tepVao());
        assertEquals("goi/preview.jpg", m.anhMau());
        Path g = goc.resolve(m.id());
        assertEquals("<!doctype html><HEAD lang=vi><script src=\"nhip-dung.js\"></script><title>á</title>", Files.readString(g.resolve("goi/index.html")));
        assertTrue(Files.size(g.resolve("goi/nhip-dung.js")) > 0);
        assertTrue(Files.exists(g.resolve("goi/anh/to.png")));
        for (String t : List.of("goi/cai-dat.exe", "__MACOSX", "goi/.an")) assertFalse(Files.exists(g.resolve(t)), t);
    }

    @Test void trangKhongCoHeadThiGanSauKhaiBao() throws IOException {
        String bom = String.valueOf((char) 0xFEFF);
        String s = Files.readString(goc.resolve(nhanZip("a.html", bom + "<!DOCTYPE html>\n<body>x").get(0).id()).resolve("a.html"));
        assertEquals(bom + "<!DOCTYPE html><script src=\"nhip-dung.js\"></script>\n<body>x", s);
    }

    @Test void zipChiCoAnhThiMoiAnhMotGiaoDien() throws IOException {
        List<Muc> ds = nhanZip("bo/Biển đêm.PNG", "a", "bo/phim.webm", "b", "doc.txt", "c");
        assertEquals(List.of("anh", "video"), ds.stream().map(Muc::kieu).toList());
        assertEquals("Biển đêm.PNG", ds.get(0).ten());
        for (Muc m : ds) assertTrue(Files.isRegularFile(goc.resolve(m.id()).resolve(m.tep())));
        assertEquals("goc.png", ds.get(0).tep());
    }

    @Test void zipCuKhongTheoUtf8VanMoDuoc() throws IOException {
        byte[] b = zip(Charset.forName("IBM437"), "été.png", "a");
        assertEquals("été.png", kho.nhanZip("a.zip", new ByteArrayInputStream(b)).get(0).ten());
    }

    @Test void nhanBietAnhDong() throws IOException {
        Path w = Files.write(tam.resolve("a.webp"), "RIFF....WEBPVP8X..........ANIM".getBytes(StandardCharsets.ISO_8859_1));
        Path p = Files.write(tam.resolve("a.png"), "PNG IHDR IDAT acTL".getBytes(StandardCharsets.ISO_8859_1));
        assertTrue(kho.tuMay(w.toString()).get(0).dong());
        assertFalse(kho.tuMay(p.toString()).get(0).dong());
    }

    @Test void tuMayChiNhanLoaiDuocPhep() throws IOException {
        for (String t : List.of("a.txt", "a.exe", "a")) {
            Path p = Files.writeString(tam.resolve(t), "x");
            assertThrows(TepKhongNhan.class, () -> kho.tuMay(p.toString()), t);
            assertTrue(Files.deleteIfExists(p), "không được đụng tệp gốc");
        }
        for (String t : List.of("a.png", "\\\\may\\chung\\a.png", "C:\\", "C:\\khong-co\\a.png", "a\0b"))
            assertThrows(TepKhongNhan.class, () -> kho.tuMay(t), t);
        phaiSach();
    }

    @Test void tuMayKhongDiTheoLoiTatRaNgoai() throws Exception {
        Path rieng = Files.createDirectories(tam.resolve("rieng"));
        Files.writeString(rieng.resolve("bi-mat.png"), "x");
        Path bo = Files.createDirectories(tam.resolve("bo"));
        Files.writeString(bo.resolve("a.png"), "a");
        Process c = new ProcessBuilder("cmd", "/c", "mklink", "/J", bo.resolve("loi").toString(), rieng.toString()).redirectErrorStream(true).start();
        c.getInputStream().readAllBytes();
        assertEquals(0, c.waitFor());
        List<Muc> ds = kho.tuMay(bo.toString());
        assertEquals(List.of("a.png"), ds.stream().map(Muc::ten).toList());
        assertTrue(Files.exists(rieng.resolve("bi-mat.png")));
        Files.delete(bo.resolve("loi"));
    }

    @Test void thuNhoChiGhiVaoGiaoDienDaCo() throws IOException {
        Muc m = nhanZip("a.png", "a").get(0);
        kho.ghi(m.id(), "thu-nho.jpg", chu("nho"));
        assertEquals("nho", Files.readString(goc.resolve(m.id()).resolve("thu-nho.jpg")));
        assertThrows(TepKhongNhan.class, () -> kho.ghi(m.id(), "goc.png", chu("đè")));
        assertThrows(TepKhongNhan.class, () -> kho.ghi("ukhongco1234", "thu-nho.jpg", chu("x")));
    }

    @Test void xoaChiTrongKho() throws IOException {
        Path ngoai = Files.writeString(tam.resolve("ngoai.txt"), "x");
        for (String id : List.of("..", ".", "", "../ngoai.txt", ".tam", "u/../..")) assertThrows(TepKhongNhan.class, () -> kho.xoa(id), id);
        assertTrue(Files.exists(ngoai));
        Muc m = nhanZip("a.png", "a").get(0);
        kho.xoa(m.id());
        assertFalse(Files.exists(goc.resolve(m.id())));
    }

    @Test void moLaiAppThiDonPhanNhanDo() throws IOException {
        String id = kho.moi("bo");
        kho.ghi(id, "a.png", chu("a"));
        new KhoTaiLen(goc);
        assertFalse(Files.exists(goc.resolve(".tam")));
    }
}
