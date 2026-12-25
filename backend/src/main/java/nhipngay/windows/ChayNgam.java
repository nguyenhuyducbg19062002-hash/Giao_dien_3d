package nhipngay.windows;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Ứng dụng của tài khoản này đang chạy mà không có cửa sổ nào hiện. */
public final class ChayNgam {
    public record UngDung(String id, String ten, String moTa, long mb, boolean heThong, String canhBao) {}

    record Nhom(PhanLoai.Loai loai, List<TienTrinh> may) {
        UngDung tomTat() {
            long b = may.stream().mapToLong(TienTrinh::byteDung).sum();
            return new UngDung(loai.id(), loai.ten(), loai.moTa(), Math.round(b / 1048576.0), loai.heThong(), loai.canhBao());
        }
    }

    private static final int CHO_DONG_NHE = 2000;
    private static final int CHO_BUOC_DUNG = 3000;

    private ChayNgam() {}

    public static List<UngDung> ds() {
        return chup().stream().map(Nhom::tomTat).sorted(Comparator.comparingLong(UngDung::mb).reversed()).toList();
    }

    private static Collection<Nhom> chup() {
        // hỏi cửa sổ sau khi chụp tiến trình: ứng dụng vừa mở cửa sổ không bị coi là chạy ngầm
        Map<Integer, TienTrinh> may = TienTrinh.chup();
        return gom(may, CuaSoHien.pid(), ProcessHandle.current().pid(), PhanLoai::cua);
    }

    static Collection<Nhom> gom(Map<Integer, TienTrinh> may, Set<Integer> coCuaSo, long pidApp, Function<String, PhanLoai.Loai> loai) {
        Map<String, Nhom> ra = new LinkedHashMap<>();
        Set<String> dangMo = new HashSet<>();
        Map<Integer, PhanLoai.Loai> cuaGoc = new HashMap<>();
        for (TienTrinh t : may.values()) {
            TienTrinh goc = TienTrinh.goc(t, may);
            PhanLoai.Loai l = TienTrinh.laConChau(t, pidApp, may) ? PhanLoai.NHIP_NGAY : cuaGoc.computeIfAbsent(goc.pid(), p -> loai.apply(goc.duong()));
            ra.computeIfAbsent(l.id(), i -> new Nhom(l, new ArrayList<>())).may.add(t);
            if (coCuaSo.contains(t.pid())) dangMo.add(l.id());
        }
        ra.values().removeIf(n -> !n.loai.heThong() && dangMo.contains(n.loai.id()));
        return ra.values();
    }

    /** Đóng nhẹ trước, còn sống mới buộc dừng. Xem lại danh sách ngay lúc tắt nên không tắt nhầm ứng dụng vừa mở lên. */
    public static void tat(String id) {
        tat(id, chup());
    }

    static void tat(String id, Collection<Nhom> dangChay) {
        Nhom n = dangChay.stream().filter(x -> x.loai.id().equals(id)).findFirst()
                .orElseThrow(() -> new LoiWindows("Ứng dụng này không còn chạy ngầm"));
        if (n.loai.heThong()) throw new LoiWindows(n.loai.ten() + " là phần của hệ thống, nên để chạy");
        Map<Integer, TienTrinh> cua = n.may.stream().collect(Collectors.toMap(TienTrinh::pid, t -> t));
        List<ProcessHandle> may = n.may.stream().sorted(Comparator.comparingLong(TienTrinh::batDau))
                .flatMap(t -> ProcessHandle.of(t.pid()).stream()).filter(p -> dungLa(p, cua)).toList();
        CuaSoHien.bamDong(may.stream().map(p -> (int) p.pid()).collect(Collectors.toSet()));
        if (choHet(may, CHO_DONG_NHE)) return;
        may.forEach(ProcessHandle::destroyForcibly);
        if (!choHet(may, CHO_BUOC_DUNG)) throw new LoiWindows("Windows không cho tắt " + n.loai.ten());
    }

    /** pid có thể đã được cấp cho tiến trình khác từ lúc chụp. Không đọc được giờ mở thì vẫn thử, để báo đúng là Windows không cho. */
    private static boolean dungLa(ProcessHandle p, Map<Integer, TienTrinh> cua) {
        return p.info().startInstant().map(i -> Math.abs(i.toEpochMilli() - cua.get((int) p.pid()).batDau()) < 1000).orElse(true);
    }

    private static boolean choHet(List<ProcessHandle> may, int toiDa) {
        for (int i = 0; i < toiDa / 100; i++) {
            if (may.stream().noneMatch(ProcessHandle::isAlive)) return true;
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return may.stream().noneMatch(ProcessHandle::isAlive);
    }
}
