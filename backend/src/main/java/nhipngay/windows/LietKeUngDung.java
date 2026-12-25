package nhipngay.windows;

import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.ArrayList;
import java.util.List;

/** Đọc shell:AppsFolder: đúng danh sách menu Start dùng, gồm cả ứng dụng Store. */
final class LietKeUngDung {
    /** exe và thamSo rỗng khi là ứng dụng Store. */
    record Tho(String aumid, String ten, String exe, String thamSo) {}

    private static final int TEN_HIEN = 0;
    private static final int TEN_TRONG_THU_MUC = 0x80018001;
    private static final Pointer IID_MUC = ComVo.guid("{7E9FB0D3-919F-4307-AB2E-9B1860310C93}");
    private static final Pointer IID_DUYET = ComVo.guid("{70629033-E363-4A28-A567-0DB78006E6D7}");
    private static final Pointer DUYET_MUC = ComVo.guid("{94F60519-2850-4924-AA5A-D15E84868039}");
    private static final Pointer DICH = ComVo.khoa("{B9B4B3FC-2B51-4A42-B5D8-324146AFCF25}", 2);
    private static final Pointer THAM_SO = ComVo.khoa("{436F2667-14E2-4FEB-B30A-146C53B5B674}", 100);

    private LietKeUngDung() {}

    static List<Tho> doc() {
        return ComVo.chay(LietKeUngDung::docTrongCom);
    }

    private static List<Tho> docTrongCom() {
        List<Tho> ra = new ArrayList<>();
        Pointer thuMuc = ComVo.muc("shell:AppsFolder", IID_MUC);
        if (thuMuc == null) throw new IllegalStateException("Không mở được shell:AppsFolder");
        PointerByReference p = new PointerByReference();
        int hr = ComVo.goi(thuMuc, 3, null, DUYET_MUC, IID_DUYET, p);
        ComVo.bo(thuMuc);
        if (hr < 0) throw new IllegalStateException("Không liệt kê được ứng dụng: " + Integer.toHexString(hr));
        Pointer duyet = p.getValue();
        try {
            PointerByReference muc = new PointerByReference();
            while (ComVo.goi(duyet, 3, 1, muc, new IntByReference()) == 0) themMuc(muc.getValue(), ra);
        } finally {
            ComVo.bo(duyet);
        }
        return ra;
    }

    private static void themMuc(Pointer muc, List<Tho> ra) {
        PointerByReference p = new PointerByReference();
        int hr = ComVo.goi(muc, 0, IID_MUC, p);
        ComVo.bo(muc);
        if (hr < 0) return;
        Pointer m = p.getValue();
        try {
            String aumid = ten(m, TEN_TRONG_THU_MUC);
            String ten = ten(m, TEN_HIEN);
            if (aumid != null && ten != null) ra.add(coDich(m, aumid, ten.strip()));
        } finally {
            ComVo.bo(m);
        }
    }

    private static String ten(Pointer muc, int kieu) {
        PointerByReference p = new PointerByReference();
        return ComVo.chu(ComVo.goi(muc, 5, kieu, p), p);
    }

    // IShellItem2::GetString báo sai kiểu với hai khóa này, phải đọc qua kho thuộc tính
    private static Tho coDich(Pointer muc, String aumid, String ten) {
        PointerByReference p = new PointerByReference();
        if (ComVo.goi(muc, 8, 0, ComVo.IID_KHO, p) < 0) return new Tho(aumid, ten, "", "");
        try {
            String exe = ComVo.thuocTinh(p.getValue(), DICH);
            String thamSo = ComVo.thuocTinh(p.getValue(), THAM_SO);
            return new Tho(aumid, ten, exe == null ? "" : exe, thamSo == null ? "" : thamSo);
        } finally {
            ComVo.bo(p.getValue());
        }
    }
}
