package nhipngay.windows;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.DosFileAttributes;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Đọc danh sách tệp. Chỉ đọc, không thay đổi gì. */
public final class XemTep {
    private static final Set<FileVisitOption> KHONG_THEO_LIEN_KET = EnumSet.noneOf(FileVisitOption.class);

    /** co là số byte, sua là mili giây. goc: nơi tệp từng nằm (chỉ có trong Thùng rác). */
    public record Muc(String ten, String duong, boolean thuMuc, long co, long sua, String goc) {}

    /** catBot: còn nữa nhưng đã dừng vì quá nhiều hoặc quá lâu. */
    public record KetQua(List<Muc> muc, boolean catBot) {}

    private XemTep() {}

    public static KetQua thuMuc(Path p, int toiDa) {
        List<Muc> ra = new ArrayList<>();
        boolean cat = doc(p, ra, toiDa);
        Path chung = ThuMucNhanh.manHinhChung(p);
        if (chung != null && Files.isDirectory(chung)) cat |= doc(chung, ra, toiDa);
        return new KetQua(ra, cat);
    }

    private static boolean doc(Path thuMuc, List<Muc> ra, int toiDa) {
        boolean[] cat = {false};
        // walkFileTree sâu 1 trả luôn thông tin từng tệp trong một lần đọc, nhanh hơn hỏi lại từng tệp
        di(thuMuc, 1, new SimpleFileVisitor<>() {
            @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                if (an(a) || SaoChep.laTam(f)) return FileVisitResult.CONTINUE;
                if (ra.size() >= toiDa) {
                    cat[0] = true;
                    return FileVisitResult.TERMINATE;
                }
                ra.add(muc(f, a));
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFileFailed(Path f, IOException e) throws IOException {
                if (f.equals(thuMuc)) throw e;
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult postVisitDirectory(Path f, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });
        return cat[0];
    }

    /** Tìm theo tên, không cần gõ dấu, cả trong thư mục con. */
    public static KetQua tim(Path goc, String chu, int toiDa, long mili) {
        String q = boDau(chu.strip());
        List<Muc> ra = new ArrayList<>();
        if (q.isEmpty()) return new KetQua(ra, false);
        long han = System.nanoTime() + mili * 1_000_000;
        boolean[] cat = {false};
        di(goc, 64, new SimpleFileVisitor<>() {
            private FileVisitResult xet(Path f, BasicFileAttributes a) {
                if (!an(a) && boDau(DuongAnToan.ten(f)).contains(q)) ra.add(muc(f, a));
                cat[0] = ra.size() >= toiDa || System.nanoTime() > han || Thread.currentThread().isInterrupted();
                return cat[0] ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult preVisitDirectory(Path f, BasicFileAttributes a) {
                if (f.equals(goc)) return FileVisitResult.CONTINUE;
                FileVisitResult r = xet(f, a);
                return r == FileVisitResult.CONTINUE && (an(a) || laLienKet(f, a)) ? FileVisitResult.SKIP_SUBTREE : r;
            }

            @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                return xet(f, a);
            }

            @Override public FileVisitResult visitFileFailed(Path f, IOException e) throws IOException {
                if (f.equals(goc)) throw e;
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult postVisitDirectory(Path f, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });
        return new KetQua(ra, cat[0]);
    }

    /** Thông tin của các tệp còn tồn tại; tệp đã mất thì bỏ qua. */
    public static List<Muc> thongTin(List<Path> ds) {
        List<Muc> ra = new ArrayList<>();
        for (Path p : ds) {
            try {
                ra.add(muc(p, Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS)));
            } catch (IOException e) {
                // tệp đã bị chuyển hoặc xóa ở nơi khác
            }
        }
        return ra;
    }

    private static void di(Path goc, int sau, SimpleFileVisitor<Path> v) {
        try {
            Files.walkFileTree(goc, KHONG_THEO_LIEN_KET, sau, v);
        } catch (AccessDeniedException e) {
            throw new LoiTep("Windows không cho phép xem thư mục " + DuongAnToan.ten(goc) + ".");
        } catch (IOException e) {
            throw new LoiTep("Không đọc được thư mục " + DuongAnToan.ten(goc) + ".");
        }
    }

    static Muc muc(Path f, BasicFileAttributes a) {
        boolean thuMuc = a.isDirectory() || a.isSymbolicLink() && Files.isDirectory(f);
        return new Muc(DuongAnToan.ten(f), f.toString(), thuMuc, thuMuc ? 0 : a.size(), a.lastModifiedTime().toMillis(), null);
    }

    static boolean an(BasicFileAttributes a) {
        return a instanceof DosFileAttributes d && (d.isHidden() || d.isSystem());
    }

    /** Java đi xuyên qua junction như thư mục thường, nên phải tự nhận ra. Thư mục OneDrive không phải liên kết. */
    static boolean laLienKet(Path f, BasicFileAttributes a) {
        if (a.isSymbolicLink()) return true;
        if (!a.isOther()) return false;
        try {
            return !f.toRealPath().equals(f.toRealPath(LinkOption.NOFOLLOW_LINKS));
        } catch (IOException e) {
            return true;
        }
    }

    static String boDau(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('đ', 'd');
    }
}
