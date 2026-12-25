package nhipngay.windows;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Một lần chép hoặc chuyển, chạy trên luồng riêng để giao diện không phải chờ. */
public final class ViecChep implements Runnable {
    /** ketQua: đường dẫn mới của từng tệp đã xong. */
    public record TrangThai(String id, boolean chuyen, long tong, long xong, String ten, boolean ketThuc, boolean huy, List<String> loi, List<String> ketQua) {}

    private final String id;
    private final List<Path> tu;
    private final Path den;
    private final boolean chuyen;
    private final AtomicLong tong = new AtomicLong();
    private final AtomicLong xong = new AtomicLong();
    private final List<String> loi = new CopyOnWriteArrayList<>();
    private final List<String> ketQua = new CopyOnWriteArrayList<>();
    private final CountDownLatch ketThuc = new CountDownLatch(1);
    private volatile String ten = "";
    private volatile boolean huy;

    public ViecChep(String id, List<Path> tu, Path den, boolean chuyen) {
        DuongAnToan.duocGhiVao(den);
        this.id = id;
        this.tu = List.copyOf(new LinkedHashSet<>(tu));
        this.den = den;
        this.chuyen = chuyen;
        for (Path p : this.tu) kiem(p);
    }

    private void kiem(Path p) {
        if (p.getParent() == null) throw new LoiTep("Không chép được cả ổ đĩa " + p + ".");
        if (DuongAnToan.trongThungRac(p)) throw new LoiTep("Hãy khôi phục " + DuongAnToan.ten(p) + " trước.");
        if (chuyen) DuongAnToan.duocSua(p);
        if (Files.isDirectory(p) && DuongAnToan.namTrong(den, p)) throw new LoiTep("Không thể đặt thư mục " + DuongAnToan.ten(p) + " vào trong chính nó.");
    }

    @Override
    public void run() {
        try {
            for (Path p : tu) {
                if (huy) return;
                ten = DuongAnToan.ten(p);
                try {
                    if (chuyen) chuyenMot(p);
                    else chepMot(p);
                } catch (LoiTep e) {
                    loi.add(e.getMessage());
                } catch (IOException | RuntimeException e) {
                    System.err.println("Chép tệp bị lỗi: " + e);
                    loi.add("Không làm được với " + ten + ".");
                }
            }
        } finally {
            ketThuc.countDown();
        }
    }

    private void chuyenMot(Path p) throws IOException {
        if (Files.isSameFile(p.getParent(), den)) return;
        Path moi = SuaTep.chuyenKhongTrung(p, den, DuongAnToan.ten(p), Files.isDirectory(p));
        if (moi != null) {
            ketQua.add(moi.toString());
            return;
        }
        int loiTruoc = loi.size();
        if (!chepMot(p)) return;
        // khác ổ đĩa: bản gốc vào Thùng rác chứ không xóa hẳn, và chỉ khi đã chép đủ
        List<String> l = loi.size() > loiTruoc ? List.of("Có phần chưa chép được.") : ThungRac.boVao(List.of(p)).loi();
        if (!l.isEmpty()) loi.add("Đã chép " + ten + " nhưng bản gốc vẫn ở chỗ cũ. " + String.join(" ", l));
    }

    private boolean chepMot(Path p) throws IOException {
        long can = dungLuong(p);
        tong.addAndGet(can);
        if (Files.getFileStore(den).getUsableSpace() < can) throw new LoiTep("Ổ đĩa không còn đủ chỗ cho " + ten + ".");
        Path moi = new SaoChep(() -> huy, xong::addAndGet, loi).chep(p, den);
        if (moi != null) ketQua.add(moi.toString());
        return moi != null;
    }

    private static long dungLuong(Path p) throws IOException {
        long[] ra = {0};
        Files.walkFileTree(p, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path f, BasicFileAttributes a) {
                return XemTep.laLienKet(f, a) ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                ra[0] += a.size();
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFileFailed(Path f, IOException e) {
                return FileVisitResult.CONTINUE;
            }
        });
        return ra[0];
    }

    public void huy() {
        huy = true;
    }

    /** Chờ tối đa mili giây; true khi đã xong. */
    public boolean cho(long mili) throws InterruptedException {
        return ketThuc.await(mili, TimeUnit.MILLISECONDS);
    }

    public TrangThai trangThai() {
        boolean het = ketThuc.getCount() == 0;
        return new TrangThai(id, chuyen, tong.get(), xong.get(), ten, het, huy, List.copyOf(loi), List.copyOf(ketQua));
    }
}
