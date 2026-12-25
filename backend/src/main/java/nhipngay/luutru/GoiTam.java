package nhipngay.luutru;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

/** Một gói đang nhận dở. Đếm byte ghi thật, không tin dung lượng ghi trong đầu tệp zip. */
final class GoiTam {
    final String id;
    final String ten;
    final Path thuMuc;
    private long conByte;
    private int conTep;

    GoiTam(String id, String ten, Path thuMuc, long toiDaByte, int toiDaTep) throws IOException {
        this.id = id;
        this.ten = ten;
        this.thuMuc = Files.createDirectories(thuMuc);
        conByte = toiDaByte;
        conTep = toiDaTep;
    }

    synchronized void ghi(String tenTho, InputStream vao) throws IOException {
        String duong = DuongGoi.chuanHoa(tenTho);
        if (--conTep < 0) throw new TepKhongNhan("Gói này có quá nhiều tệp");
        if (DuongGoi.boQua(duong)) return;
        Path dich = thuMuc.resolve(duong).normalize();
        if (!dich.startsWith(thuMuc)) throw DuongGoi.nguyHiem();
        Files.createDirectories(dich.getParent());
        conByte -= chep(vao, dich, conByte);
    }

    static long chep(InputStream vao, Path dich, long toiDa) throws IOException {
        long tong = 0;
        try (OutputStream ra = Files.newOutputStream(dich)) {
            byte[] dem = new byte[1 << 16];
            int n;
            while ((n = vao.read(dem)) > 0) {
                tong += n;
                if (tong > toiDa) throw new TepKhongNhan("Tệp quá lớn, mỗi giao diện tối đa 2 GB");
                ra.write(dem, 0, n);
            }
        }
        return tong;
    }

    void don() {
        xoaCay(thuMuc);
    }

    /** Xóa được bao nhiêu hay bấy nhiêu, tệp đang bị giữ thì còn lại. */
    static void xoaCay(Path goc) {
        try {
            Files.walkFileTree(goc, new SimpleFileVisitor<>() {
                @Override public FileVisitResult visitFile(Path p, BasicFileAttributes a) throws IOException {
                    Files.deleteIfExists(p);
                    return FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult postVisitDirectory(Path p, IOException e) throws IOException {
                    Files.deleteIfExists(p);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (NoSuchFileException e) {
            // đã không còn
        } catch (IOException e) {
            System.err.println("Chưa xóa hết " + goc + ": " + e);
        }
    }
}
