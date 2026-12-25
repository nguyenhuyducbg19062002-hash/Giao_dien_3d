package nhipngay.windows;

import com.sun.jna.Pointer;
import com.sun.jna.ptr.FloatByReference;
import com.sun.jna.ptr.IntByReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Âm lượng riêng của từng ứng dụng đang dùng loa. Nhiều phiên âm thanh của một ứng dụng được gộp làm một. */
public final class AmLuongUngDung {
    public record Phien(String id, String ten, int muc, boolean tatTieng) {}

    private record Am(String id, String ten, Pointer am) {}

    private static final String KIEU_QUAN_LY = "{77AA99A0-1BD6-484F-8BC7-2C654C9A9B6F}";
    private static final String KIEU_PHIEN = "{BFB7FF88-7239-4FC9-8FA2-07C950BE9C6D}";
    private static final String KIEU_AM = "{87CE5498-68D6-44E5-9215-6DA47EF883D8}";
    private static final String AM_BAO = "am-bao";
    private static final int DA_HET = 2;

    private AmLuongUngDung() {}

    public static List<Phien> ds() {
        try (Com com = new Com()) {
            Map<String, Phien> ra = new LinkedHashMap<>();
            for (Am a : phien(com)) {
                FloatByReference muc = new FloatByReference();
                IntByReference tat = new IntByReference();
                Com.phai(Com.goi(a.am, 4, muc), "đọc âm lượng ứng dụng");
                Com.phai(Com.goi(a.am, 6, tat), "đọc tắt tiếng ứng dụng");
                ra.putIfAbsent(a.id, new Phien(a.id, a.ten, Math.round(muc.getValue() * 100), tat.getValue() != 0));
            }
            return new ArrayList<>(ra.values());
        }
    }

    public static void datMuc(String id, int muc) {
        voi(id, am -> {
            Com.phai(Com.goi(am, 3, muc / 100f, null), "đặt âm lượng ứng dụng");
            if (muc > 0) Com.phai(Com.goi(am, 5, 0, null), "bật tiếng ứng dụng");
        });
    }

    public static void datTatTieng(String id, boolean tat) {
        voi(id, am -> Com.phai(Com.goi(am, 5, tat ? 1 : 0, null), "tắt tiếng ứng dụng"));
    }

    private static void voi(String id, Consumer<Pointer> viec) {
        try (Com com = new Com()) {
            List<Am> dung = phien(com).stream().filter(a -> a.id.equals(id)).toList();
            if (dung.isEmpty()) throw new LoiWindows("Ứng dụng này không còn phát tiếng");
            dung.forEach(a -> viec.accept(a.am));
        }
    }

    private static List<Am> phien(Com com) {
        Pointer loa = AmLuong.loa(com);
        if (loa == null) return List.of();
        Pointer ds = com.lay(AmLuong.kichHoat(com, loa, KIEU_QUAN_LY), 5);
        IntByReference so = new IntByReference();
        Com.phai(Com.goi(ds, 3, so), "đếm phiên âm thanh");
        Map<Integer, TienTrinh> may = TienTrinh.chup();
        List<Am> ra = new ArrayList<>();
        for (int i = 0; i < so.getValue(); i++) {
            Pointer p = com.hoi(com.lay(ds, 4, i), KIEU_PHIEN);
            IntByReference trangThai = new IntByReference();
            IntByReference pid = new IntByReference();
            if (Com.goi(p, 3, trangThai) < 0 || trangThai.getValue() == DA_HET) continue;
            boolean amBao = Com.goi(p, 15) == 0;
            Com.goi(p, 14, pid);
            TienTrinh t = may.get(pid.getValue());
            if (!amBao && t == null) continue;
            PhanLoai.Loai l = amBao ? null : PhanLoai.cua(TienTrinh.goc(t, may).duong());
            ra.add(new Am(amBao ? AM_BAO : l.id(), amBao ? "Âm báo Windows" : l.ten(), com.hoi(p, KIEU_AM)));
        }
        return ra;
    }
}
