package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import nhipngay.windows.XemTep.KetQua;
import nhipngay.windows.XemTep.Muc;

/** Thùng rác của Windows: bỏ vào, xem, lấy ra. Cố ý không có lệnh xóa hẳn hay dọn sạch. */
public final class ThungRac {
    private static final GUID THU_MUC = new GUID("{B7534046-3ECB-4C18-BE4E-64CD4CB7D6AC}");
    private static final GUID LIET_KE = new GUID("{94F60519-2850-4924-AA5A-D15E84868039}");
    private static final GUID DANH_SACH = new GUID("{70629033-E363-4A28-A567-0DB78006E6D7}");
    private static final Memory XOA_TU = khoa("{9B174B33-40FF-11D2-A27E-00C04FC30871}", 2);
    private static final Memory XOA_LUC = khoa("{9B174B33-40FF-11D2-A27E-00C04FC30871}", 3);
    private static final int TEN_HIEN = 0;
    /**
     * Không hỏi, cho hoàn tác, luôn vào thùng rác. 0x4000 bắt Windows hỏi nếu vẫn định xóa hẳn: đã thử, thiếu cờ này
     * thì tệp to hơn thùng rác bị xóa hẳn trong im lặng dù có CanhXoa.
     */
    private static final int CO_XOA = 0x0004 | 0x0010 | 0x0040 | 0x0200 | 0x0400 | 0x4000 | 0x20000000 | 0x00080000;
    private static final int CO_LAY_RA = 0x0004 | 0x0008 | 0x0010 | 0x0200 | 0x0400;

    /** daXoa: đường cũ và nơi nằm trong thùng rác, dùng để hoàn tác. */
    public record KetQuaXoa(Map<String, String> daXoa, List<String> loi) {}

    private ThungRac() {}

    public static KetQuaXoa boVao(List<Path> ds) {
        List<String> loi = new ArrayList<>();
        List<Path> duoc = new ArrayList<>();
        for (Path p : new LinkedHashSet<>(ds)) {
            try {
                DuongAnToan.duocSua(p);
                CoThungRac.phaiCo(p);
                duoc.add(p);
            } catch (LoiTep e) {
                loi.add(e.getMessage());
            }
        }
        return duoc.isEmpty() ? new KetQuaXoa(Map.of(), loi) : ComShell.chay(() -> xoa(duoc, loi));
    }

    /** Không kiểm trước, chỉ còn CanhXoa giữ; ngoài boVao chỉ bài kiểm được gọi. */
    static KetQuaXoa xoa(List<Path> ds, List<String> loi) {
        CanhXoa canh = new CanhXoa();
        try (ComShell viec = thaoTac(CO_XOA)) {
            IntByReference dangKy = new IntByReference();
            viec.phaiDuoc("canh việc xóa", 3, canh.contro(), dangKy);
            int coViec = 0;
            for (Path p : ds)
                try (ComShell muc = ComShell.mucCua(p.toString(), ComShell.MUC)) {
                    if (muc != null && viec.goi(18, muc.p, null) >= 0) coViec++;
                }
            if (coViec > 0) viec.goi(21);
            viec.goi(4, dangKy.getValue());
        }
        Map<String, String> daXoa = new HashMap<>();
        for (Path p : ds) {
            String o = canh.daXoa.get(p.toString());
            if (Files.notExists(p, LinkOption.NOFOLLOW_LINKS)) daXoa.put(p.toString(), o == null ? "" : o);
            else if (canh.chanXoaHan) loi.add("Thùng rác không giữ được " + DuongAnToan.ten(p) + " nên Nhịp Ngày không xóa.");
            else loi.add(loiXoa(canh.loi.getOrDefault(p.toString(), 0), DuongAnToan.ten(p)));
        }
        return new KetQuaXoa(daXoa, loi);
    }

    private static String loiXoa(int hr, String ten) {
        if ((hr >>> 16) == 0x8007) return LoiTep.theoMa(hr & 0xffff, ten).getMessage();
        return "Chưa xóa được " + ten + ". Có thể tệp đang được dùng hoặc Windows không cho phép.";
    }

    public static KetQua xem(int toiDa) {
        List<Muc> ra = new ArrayList<>();
        boolean cat = ComShell.chay(() -> duyet((muc, p) -> {
            if (ra.size() >= toiDa) return false;
            ra.add(doc(muc, p));
            return true;
        }));
        return new KetQua(ra, cat);
    }

    /** Trả về chỗ cũ; chỗ cũ đã có tệp trùng tên thì thêm (2). Kết quả là nơi mới của từng tệp. */
    public static KetQuaXoa layRa(List<Path> ds) {
        return ComShell.chay(() -> {
            LinkedHashSet<Path> can = new LinkedHashSet<>(ds);
            Map<String, String> xong = new HashMap<>();
            List<String> loi = new ArrayList<>();
            duyet((muc, p) -> {
                if (can.remove(p)) layRaMot(muc, p, xong, loi);
                return !can.isEmpty();
            });
            for (Path p : can) loi.add("Không còn thấy " + DuongAnToan.ten(p) + " trong Thùng rác.");
            return new KetQuaXoa(xong, loi);
        });
    }

    private static void layRaMot(ComShell muc, Path p, Map<String, String> xong, List<String> loi) {
        Muc m = doc(muc, p);
        try {
            if (m.goc() == null) throw new LoiTep("Windows không nhớ chỗ cũ của " + m.ten() + ".");
            Path thuMuc = DuongAnToan.doc(m.goc());
            Files.createDirectories(thuMuc);
            DuongAnToan.duocGhiVao(thuMuc);
            Path den = TenTep.khongTrung(thuMuc, m.ten(), m.thuMuc());
            try (ComShell viec = thaoTac(CO_LAY_RA); ComShell noi = ComShell.mucCua(thuMuc.toString(), ComShell.MUC)) {
                if (noi == null) throw new LoiTep("Không mở được thư mục cũ của " + m.ten() + ".");
                viec.phaiDuoc("khôi phục", 14, muc.p, noi.p, new WString(DuongAnToan.ten(den)), null);
                viec.goi(21);
            }
            if (!Files.exists(den, LinkOption.NOFOLLOW_LINKS)) throw new LoiTep("Chưa khôi phục được " + m.ten() + ".");
            xong.put(p.toString(), den.toString());
        } catch (LoiTep e) {
            loi.add(e.getMessage());
        } catch (IOException e) {
            loi.add("Không tạo lại được thư mục cũ của " + m.ten() + ".");
        }
    }

    private static ComShell thaoTac(int co) {
        ComShell viec = ComShell.tao("{3AD05575-8857-4850-9277-11B85BDB8E09}", "{947AAB5F-0A5C-4C13-B4D6-4BF7836FC9F8}");
        viec.phaiDuoc("chọn cách làm", 5, co);
        return viec;
    }

    /** Đi qua từng mục trong thùng rác; trả true khi dừng giữa chừng. */
    private static boolean duyet(BiPredicate<ComShell, Path> xet) {
        PointerByReference ra = new PointerByReference();
        ComShell.can(ComShell.Shell32.GOI.SHGetKnownFolderItem(THU_MUC, 0, null, ComShell.MUC, ra), "mở Thùng rác");
        try (ComShell rac = new ComShell(ra.getValue())) {
            PointerByReference ds = new PointerByReference();
            if (rac.goi(3, null, LIET_KE, DANH_SACH, ds) != 0) return false;
            try (ComShell tap = new ComShell(ds.getValue())) {
                PointerByReference moi = new PointerByReference();
                while (tap.goi(3, 1, moi, null) == 0)
                    try (ComShell tho = new ComShell(moi.getValue()); ComShell muc = tho.doiLoai(ComShell.MUC)) {
                        String p = muc == null ? null : muc.ten(ComShell.TEN_TREN_DIA);
                        if (p != null && !xet.test(muc, Path.of(p))) return true;
                    }
            }
        }
        return false;
    }

    private static Muc doc(ComShell muc, Path p) {
        String goc = chu(muc, XOA_TU);
        LongByReference luc = new LongByReference();
        long sua = muc.goi(15, XOA_LUC, luc) == 0 ? luc.getValue() / 10_000 - 11_644_473_600_000L : 0;
        boolean thuMuc = false;
        long co = 0;
        try {
            BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            thuMuc = a.isDirectory();
            co = thuMuc ? 0 : a.size();
        } catch (IOException e) {
            // không đọc được cỡ thì vẫn hiện tên để khôi phục
        }
        return new Muc(tenGoc(muc.ten(TEN_HIEN), p, thuMuc), p.toString(), thuMuc, co, sua, goc);
    }

    /** Windows có thể giấu phần đuôi trong tên hiện ra, và có lúc trả cả đường dẫn cũ; tên trong thùng rác ($Rxxxx.đuôi) luôn giữ đuôi thật. */
    static String tenGoc(String hien, Path p, boolean thuMuc) {
        String t = DuongAnToan.ten(p);
        if (hien == null) return t;
        hien = hien.substring(hien.lastIndexOf('\\') + 1);
        int cham = t.lastIndexOf('.');
        if (thuMuc || cham < 0) return hien;
        String duoi = t.substring(cham);
        return hien.toLowerCase(java.util.Locale.ROOT).endsWith(duoi.toLowerCase(java.util.Locale.ROOT)) ? hien : hien + duoi;
    }

    private static String chu(ComShell muc, Memory khoa) {
        PointerByReference ra = new PointerByReference();
        return muc.goi(17, khoa, ra) == 0 ? ComShell.layChu(ra) : null;
    }

    private static Memory khoa(String nhom, int so) {
        Memory m = new Memory(20);
        m.write(0, new GUID(nhom).getPointer().getByteArray(0, 16), 0, 16);
        m.setInt(16, so);
        return m;
    }
}
