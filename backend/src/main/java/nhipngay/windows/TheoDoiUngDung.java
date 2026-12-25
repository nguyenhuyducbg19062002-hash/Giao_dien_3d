package nhipngay.windows;

import com.sun.jna.Native;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Biết lúc có ứng dụng vừa cài hoặc gỡ mà không phải đọc lại danh sách liên tục. Hỏi không tốn gì, không chờ. */
final class TheoDoiUngDung {
    /** sau: theo dõi cả thư mục con. */
    record Cho(Path thuMuc, boolean sau) {}

    private static final int TEN_TEP = 1;
    private static final int TEN_THU_MUC = 2;
    private static final int LUC_GHI = 0x10;
    private static final long HONG = -1;

    static {
        Native.register(TheoDoiUngDung.class, "kernel32");
    }

    private final List<Long> chuong = new ArrayList<>();

    TheoDoiUngDung(List<Cho> cacCho) {
        for (Cho c : cacCho) {
            if (!Files.isDirectory(c.thuMuc)) continue;
            long h = FindFirstChangeNotificationW(Native.toCharArray(c.thuMuc.toString()), c.sau, c.sau ? TEN_TEP | TEN_THU_MUC | LUC_GHI : TEN_THU_MUC);
            if (h != HONG) chuong.add(h);
        }
    }

    private static native long FindFirstChangeNotificationW(char[] duong, boolean sau, int loc);
    private static native boolean FindNextChangeNotification(long h);
    private static native int WaitForSingleObject(long h, int ms);

    /** Hai menu Start, và nơi mỗi ứng dụng Store có một thư mục dữ liệu riêng. */
    static TheoDoiUngDung macDinh() {
        String menu = "Microsoft\\Windows\\Start Menu\\Programs";
        return new TheoDoiUngDung(List.of(
                new Cho(Path.of(System.getenv("APPDATA"), menu), true),
                new Cho(Path.of(System.getenv("ProgramData"), menu), true),
                new Cho(Path.of(System.getenv("LOCALAPPDATA"), "Packages"), false)));
    }

    /** true khi có thay đổi từ lần hỏi trước. */
    boolean vuaDoi() {
        boolean doi = false;
        for (long h : chuong)
            if (WaitForSingleObject(h, 0) == 0) {
                doi = true;
                FindNextChangeNotification(h);
            }
        return doi;
    }
}
