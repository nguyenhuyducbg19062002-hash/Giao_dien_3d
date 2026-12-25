package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinReg;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

/** Trả lời trước khi xóa: thứ này có chắc nằm lại được trong Thùng rác không. Không chắc thì từ chối. */
final class CoThungRac {
    private static final String REG = "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\BitBucket\\Volume\\";
    private static final int DUONG_DAI_NHAT = 259;

    interface Shell32 extends StdCallLibrary {
        Shell32 GOI = Native.load("shell32", Shell32.class, W32APIOptions.DEFAULT_OPTIONS);

        int SHQueryRecycleBin(String goc, Pointer ra);
    }

    private CoThungRac() {}

    static void phaiCo(Path p) {
        Path goc = p.getRoot();
        if (Kernel32.INSTANCE.GetDriveType(goc.toString()) != ThuMucNhanh.O_CO_DINH || !coThungRac(goc)) {
            throw new LoiTep("Ổ " + goc + " không có Thùng rác nên Nhịp Ngày không xóa, để tránh mất hẳn tệp.");
        }
        String khoa = khoaCuaO(goc);
        if (so(khoa, "NukeOnDelete", 0) != 0) throw new LoiTep("Ổ " + goc + " đang tắt Thùng rác nên Nhịp Ngày không xóa, để tránh mất hẳn tệp.");
        long toiDa = so(khoa, "MaxCapacity", Integer.MAX_VALUE) * (1L << 20);
        if (dungLuong(p) >= toiDa) throw new LoiTep(DuongAnToan.ten(p) + " lớn hơn Thùng rác nên Nhịp Ngày không xóa, để tránh mất hẳn.");
    }

    private static boolean coThungRac(Path goc) {
        Memory m = new Memory(24);
        m.clear();
        m.setInt(0, 24);
        return Shell32.GOI.SHQueryRecycleBin(goc.toString(), m) == 0;
    }

    private static String khoaCuaO(Path goc) {
        char[] ten = new char[64];
        if (!Kernel32.INSTANCE.GetVolumeNameForVolumeMountPoint(goc.toString(), ten, ten.length)) return null;
        String s = Native.toString(ten);
        int i = s.indexOf('{');
        return i < 0 ? null : REG + s.substring(i, s.indexOf('}') + 1);
    }

    private static long so(String khoa, String ten, int macDinh) {
        if (khoa == null || !Advapi32Util.registryValueExists(WinReg.HKEY_CURRENT_USER, khoa, ten)) return macDinh;
        return Integer.toUnsignedLong(Advapi32Util.registryGetIntValue(WinReg.HKEY_CURRENT_USER, khoa, ten));
    }

    private static long dungLuong(Path p) {
        long[] tong = {0};
        try {
            Files.walkFileTree(p, new SimpleFileVisitor<>() {
                @Override public FileVisitResult preVisitDirectory(Path f, BasicFileAttributes a) {
                    duocDai(f);
                    return XemTep.laLienKet(f, a) ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) {
                    duocDai(f);
                    tong[0] += a.size();
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new LoiTep("Có phần trong " + DuongAnToan.ten(p) + " Windows không cho phép xem nên Nhịp Ngày không xóa.");
        }
        return tong[0];
    }

    private static void duocDai(Path f) {
        if (f.toString().length() > DUONG_DAI_NHAT) throw new LoiTep(DuongAnToan.ten(f) + " có đường dẫn quá dài, Thùng rác không giữ được nên Nhịp Ngày không xóa.");
    }
}
