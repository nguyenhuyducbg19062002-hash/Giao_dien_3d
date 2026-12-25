package nhipngay.windows;

import com.sun.jna.LastErrorException;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.LongConsumer;

/**
 * Chép một tệp hoặc thư mục ra tên tạm rồi mới đổi sang tên thật, nên dừng giữa chừng không để lại tệp dở mang tên thật.
 */
final class SaoChep {
    private static final int KHONG_GHI_DE = 1;
    private static final int DUNG = 1;
    private static final int DA_HUY = 1235;
    private static final String DAU_TAM = "~nhipngay-";
    private static final String DUOI_TAM = ".tam";

    private final BooleanSupplier huy;
    private final LongConsumer them;
    private final List<String> loi;

    /** them nhận số byte vừa chép xong; loi nhận tên những phần không chép được. */
    SaoChep(BooleanSupplier huy, LongConsumer them, List<String> loi) {
        this.huy = huy;
        this.them = them;
        this.loi = loi;
    }

    static boolean laTam(Path p) {
        String t = DuongAnToan.ten(p);
        return t.startsWith(DAU_TAM) && t.endsWith(DUOI_TAM);
    }

    /** null khi người dùng hủy. */
    Path chep(Path nguon, Path thuMuc) throws IOException {
        String ten = DuongAnToan.ten(nguon);
        BasicFileAttributes a = Files.readAttributes(nguon, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        if (XemTep.laLienKet(nguon, a)) throw new LoiTep(ten + " là liên kết tới nơi khác nên không chép được.");
        TenTep.khongTrung(thuMuc, ten, a.isDirectory());
        Path tam = thuMuc.resolve(DAU_TAM + System.nanoTime() + DUOI_TAM);
        boolean xong = false;
        try {
            if (a.isDirectory()) chepThuMuc(nguon, tam, thuMuc.resolve(ten));
            else chepTep(nguon, tam);
            if (huy.getAsBoolean()) return null;
            Path den = SuaTep.chuyenKhongTrung(tam, thuMuc, ten, a.isDirectory());
            xong = den != null;
            return den;
        } finally {
            if (!xong) donTam(tam);
        }
    }

    private void chepThuMuc(Path nguon, Path tam, Path tenThat) throws IOException {
        Files.walkFileTree(nguon, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path f, BasicFileAttributes a) throws IOException {
                if (huy.getAsBoolean()) return FileVisitResult.TERMINATE;
                if (!f.equals(nguon) && XemTep.laLienKet(f, a)) {
                    boQua(f, "là liên kết tới nơi khác");
                    return FileVisitResult.SKIP_SUBTREE;
                }
                Files.createDirectory(tam.resolve(nguon.relativize(f)));
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                if (huy.getAsBoolean()) return FileVisitResult.TERMINATE;
                Path con = nguon.relativize(f);
                if (a.isSymbolicLink()) boQua(f, "là liên kết tới nơi khác");
                else if (tenThat.resolve(con).toString().length() > 259) boQua(f, "có đường dẫn quá dài");
                else try {
                    chepTep(f, tam.resolve(con));
                } catch (LoiTep e) {
                    loi.add(e.getMessage());
                }
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFileFailed(Path f, IOException e) {
                boQua(f, "không đọc được");
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void boQua(Path f, String vi) {
        loi.add(DuongAnToan.ten(f) + " " + vi + " nên không được chép.");
    }

    private void chepTep(Path tu, Path den) {
        long[] truoc = {0};
        SuaTep.TienDo tienDo = (tong, xong, td, xd, dong, lyDo, a, b, d) -> {
            them.accept(xong - truoc[0]);
            truoc[0] = xong;
            return huy.getAsBoolean() ? DUNG : 0;
        };
        try {
            SuaTep.Kernel32.GOI.CopyFileEx(SuaTep.dai(tu), SuaTep.dai(den), tienDo, null, null, KHONG_GHI_DE);
        } catch (LastErrorException e) {
            if (e.getErrorCode() != DA_HUY) throw LoiTep.theoMa(e.getErrorCode(), DuongAnToan.ten(tu));
        }
    }

    /** Chỉ xóa bản chép dở do chính lớp này vừa tạo. */
    private static void donTam(Path tam) {
        if (!laTam(tam) || !Files.exists(tam, LinkOption.NOFOLLOW_LINKS)) return;
        try {
            Files.walkFileTree(tam, new SimpleFileVisitor<>() {
                @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) throws IOException {
                    Files.setAttribute(f, "dos:readonly", false, LinkOption.NOFOLLOW_LINKS);
                    Files.delete(f);
                    return FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult postVisitDirectory(Path f, IOException e) throws IOException {
                    Files.delete(f);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            System.err.println("Chưa dọn được bản chép dở " + tam + ": " + e.getMessage());
        }
    }
}
