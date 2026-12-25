package nhipngay.luutru;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/** Đổ tệp zip hoặc thư mục trên máy vào một gói tạm. */
final class NguonGoi {
    private NguonGoi() { }

    static void tuZip(Path zip, GoiTam goi) throws IOException {
        try (ZipFile z = mo(zip)) {
            for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) {
                ZipEntry m = e.nextElement();
                if (m.isDirectory()) {
                    DuongGoi.chuanHoa(m.getName());
                    continue;
                }
                try (InputStream in = z.getInputStream(m)) {
                    goi.ghi(m.getName(), in);
                }
            }
        } catch (ZipException e) {
            boolean matKhau = String.valueOf(e.getMessage()).contains("encrypted");
            throw new TepKhongNhan(matKhau ? "Tệp zip này có mật khẩu, hãy giải nén rồi chọn thư mục" : "Tệp zip này bị hỏng");
        }
    }

    /** Zip cũ đặt tên tệp không theo UTF-8 thì đọc bằng bảng mã gốc của zip. */
    private static ZipFile mo(Path zip) throws IOException {
        try {
            return new ZipFile(zip.toFile());
        } catch (ZipException e) {
            return new ZipFile(zip.toFile(), Charset.forName("IBM437"));
        }
    }

    /** Chỉ nhận đường dẫn đầy đủ trên ổ đĩa, không nhận thư mục mạng dạng hai gạch chéo. */
    static Path tuDuong(String duong) {
        try {
            Path p = Path.of(duong);
            if (p.isAbsolute() && !p.toString().startsWith("\\\\") && Files.exists(p)) return p.normalize();
        } catch (InvalidPathException e) {
            // báo chung ở dưới
        }
        throw new TepKhongNhan("Không tìm thấy tệp hoặc thư mục này");
    }

    static void tuThuMuc(Path goc, GoiTam goi) throws IOException {
        if (goc.getParent() == null) throw new TepKhongNhan("Hãy chọn một thư mục, không chọn cả ổ đĩa");
        Files.walkFileTree(goc, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path p, BasicFileAttributes a) throws IOException {
                // thư mục OneDrive cũng là isOther, chỉ bỏ loại dẫn sang chỗ khác
                boolean loiTat = !p.equals(goc) && a.isOther() && !p.toRealPath().equals(p.getParent().toRealPath().resolve(p.getFileName()));
                return loiTat ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path p, BasicFileAttributes a) throws IOException {
                if (a.isSymbolicLink()) return FileVisitResult.CONTINUE;
                try (InputStream in = Files.newInputStream(p)) {
                    goi.ghi(goc.relativize(p).toString(), in);
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
