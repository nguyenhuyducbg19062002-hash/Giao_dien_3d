package nhipngay.windows;

import com.sun.jna.LastErrorException;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Đổi tên, tạo thư mục, chuyển trong cùng ổ đĩa. Dùng lệnh Windows không bao giờ ghi đè tệp đang có. */
public final class SuaTep {
    static final int KHAC_O_DIA = 17;
    private static final int DA_CO = 183;
    private static final int TEP_DA_CO = 80;

    interface TienDo extends StdCallLibrary.StdCallCallback {
        int goi(long tong, long xong, long tongDong, long xongDong, int dong, int lyDo, Pointer tu, Pointer den, Pointer duLieu);
    }

    interface Kernel32 extends StdCallLibrary {
        Kernel32 GOI = Native.load("kernel32", Kernel32.class, W32APIOptions.UNICODE_OPTIONS);

        boolean MoveFileEx(WString tu, WString den, int co) throws LastErrorException;

        boolean CopyFileEx(WString tu, WString den, TienDo tienDo, Pointer duLieu, IntByReference huy, int co) throws LastErrorException;
    }

    private SuaTep() {}

    public static Path doiTen(Path p, String tenMoi) {
        DuongAnToan.duocSua(p);
        String ten = TenTep.kiem(tenMoi);
        String cu = DuongAnToan.ten(p);
        if (ten.equals(cu)) return p;
        // chỉ đổi chữ hoa chữ thường thì "tệp trùng tên" chính là tệp này
        if (ten.equalsIgnoreCase(cu)) {
            Path den = p.resolveSibling(ten);
            int ma = chuyen(p, den);
            if (ma != 0) throw LoiTep.theoMa(ma, cu);
            return den;
        }
        return chuyenKhongTrung(p, p.getParent(), ten, Files.isDirectory(p));
    }

    public static Path thuMucMoi(Path trong, String ten) throws IOException {
        DuongAnToan.duocGhiVao(trong);
        Path p = TenTep.khongTrung(trong, TenTep.kiem(ten), true);
        try {
            return Files.createDirectory(p);
        } catch (java.nio.file.AccessDeniedException e) {
            throw new LoiTep("Windows không cho phép tạo thư mục ở đây.");
        }
    }

    /** Khác ổ đĩa thì trả null. */
    static Path chuyenKhongTrung(Path p, Path thuMuc, String ten, boolean laThuMuc) {
        for (int lan = 0; ; lan++) {
            Path den = TenTep.khongTrung(thuMuc, ten, laThuMuc);
            int ma = chuyen(p, den);
            if (ma == 0) return den;
            if (ma == KHAC_O_DIA) return null;
            // ai đó vừa tạo tệp cùng tên giữa lúc kiểm và lúc chuyển
            if (ma != DA_CO && ma != TEP_DA_CO || lan > 5) throw LoiTep.theoMa(ma, DuongAnToan.ten(p));
        }
    }

    private static int chuyen(Path tu, Path den) {
        try {
            Kernel32.GOI.MoveFileEx(dai(tu), dai(den), 0);
            return 0;
        } catch (LastErrorException e) {
            return e.getErrorCode();
        }
    }

    /** Dạng đường dẫn cho phép dài hơn 260 ký tự. */
    static WString dai(Path p) {
        return new WString("\\\\?\\" + p.toAbsolutePath());
    }
}
