package nhipngay.windows;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Độ sáng của mọi màn hình chỉnh được. Mã màn hình là mã phần cứng nên giữ nguyên qua các lần rút cắm. */
public final class DoSang {
    public record ManHinh(String id, String ten, int muc) {}

    private static final String LAPTOP = "laptop:";
    private static final String ROI = "roi:";
    private final Map<String, GomLenh<Integer>> gom = new ConcurrentHashMap<>();
    private final ExecutorService luong = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "do-sang");
        t.setDaemon(true);
        return t;
    });

    /** Rỗng khi máy không có màn hình nào chỉnh được. */
    public List<ManHinh> ds() {
        List<ManHinh> ra = new ArrayList<>();
        List<DoSangLaptop.Doc> laptop = thu(DoSangLaptop::doc);
        for (DoSangLaptop.Doc d : laptop) ra.add(new ManHinh(LAPTOP + d.ma(), "Màn hình laptop", d.muc()));
        Set<String> boQua = laptop.stream().map(DoSangLaptop.Doc::ma).collect(Collectors.toSet());
        for (DoSangManRoi.Doc d : thu(() -> DoSangManRoi.doc(boQua))) ra.add(new ManHinh(ROI + d.ma(), d.ten().isBlank() ? "Màn hình rời" : "Màn hình rời " + d.ten(), d.muc()));
        return ra;
    }

    /** Chờ tới khi màn hình nhận xong để báo lỗi được. */
    public void dat(String id, int muc) {
        if (!id.startsWith(LAPTOP) && !id.startsWith(ROI)) throw new LoiWindows("Không có màn hình này");
        try {
            gom.computeIfAbsent(id, i -> new GomLenh<>(luong, m -> ghi(i, m))).dat(muc).join();
        } catch (CompletionException e) {
            if (e.getCause() instanceof LoiWindows l) throw l;
            throw e;
        }
    }

    private static void ghi(String id, int muc) {
        if (id.startsWith(LAPTOP)) DoSangLaptop.dat(id.substring(LAPTOP.length()), muc);
        else DoSangManRoi.dat(id.substring(ROI.length()), muc);
    }

    private static <T> List<T> thu(Supplier<List<T>> doc) {
        try {
            return doc.get();
        } catch (RuntimeException e) {
            // máy bàn không có WMI độ sáng, màn hình cũ không có DDC: là chuyện thường
            return List.of();
        }
    }
}
