package nhipngay.windows;

import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.KnownFolders;
import com.sun.jna.platform.win32.Shell32Util;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Thư mục hay dùng (theo Known Folder nên đúng cả khi nằm trong OneDrive), ổ đĩa và Thùng rác. */
public final class ThuMucNhanh {
    static final int O_MANG = 4;
    static final int O_CO_DINH = 3;

    /** trong, tong: dung lượng của ổ đĩa, -1 khi không phải ổ đĩa hoặc không đọc được. */
    public record Goc(String id, String ten, String hinh, String duong, long trong, long tong) {}

    private ThuMucNhanh() {}

    public static List<Goc> tatCa() {
        List<Goc> ra = new ArrayList<>();
        them(ra, "man", "Màn hình", "monitor", KnownFolders.FOLDERID_Desktop);
        them(ra, "tai", "Tải xuống", "download", KnownFolders.FOLDERID_Downloads);
        them(ra, "lieu", "Tài liệu", "file-text", KnownFolders.FOLDERID_Documents);
        them(ra, "anh", "Ảnh", "image", KnownFolders.FOLDERID_Pictures);
        them(ra, "vid", "Video", "film", KnownFolders.FOLDERID_Videos);
        them(ra, "nhac", "Nhạc", "music", KnownFolders.FOLDERID_Music);
        for (File o : File.listRoots()) {
            // hỏi dung lượng ổ mạng đã mất kết nối có thể treo rất lâu
            boolean mang = Kernel32.INSTANCE.GetDriveType(o.getPath()) == O_MANG;
            long tong = mang ? -1 : o.getTotalSpace();
            if (!mang && tong == 0) continue;
            String chu = o.getPath().substring(0, 1).toUpperCase(java.util.Locale.ROOT);
            ra.add(new Goc("o-" + chu.toLowerCase(java.util.Locale.ROOT), "Ổ " + chu + ":", "hard-drive", o.getPath(), mang ? -1 : o.getUsableSpace(), tong));
        }
        ra.add(new Goc("rac", "Thùng rác", "trash-2", "rac", -1, -1));
        return ra;
    }

    private static void them(List<Goc> ra, String id, String ten, String hinh, GUID thuMuc) {
        Path p = duong(thuMuc);
        if (p != null && p.toFile().isDirectory()) ra.add(new Goc(id, ten, hinh, p.toString(), -1, -1));
    }

    public static Path taiXuong() {
        return duong(KnownFolders.FOLDERID_Downloads);
    }

    public static Path manHinh() {
        return duong(KnownFolders.FOLDERID_Desktop);
    }

    static Path duong(GUID thuMuc) {
        try {
            String s = Shell32Util.getKnownFolderPath(thuMuc);
            return s == null || s.isEmpty() ? null : Path.of(s);
        } catch (RuntimeException e) {
            return null;
        }
    }

    static boolean trenManHinh(Path p) {
        return p.getParent() != null && (p.getParent().equals(duong(KnownFolders.FOLDERID_Desktop)) || p.getParent().equals(duong(KnownFolders.FOLDERID_PublicDesktop)));
    }

    /** Tệp thật trên Màn hình của người dùng và Màn hình chung. */
    public static List<XemTep.Muc> tepManHinh() {
        Path p = duong(KnownFolders.FOLDERID_Desktop);
        return p == null ? List.of() : XemTep.thuMuc(p, 1000).muc();
    }

    /** Biểu tượng cài cho mọi tài khoản nằm ở đây, Windows cũng hiện chung với Màn hình. */
    static Path manHinhChung(Path xem) {
        return xem.equals(duong(KnownFolders.FOLDERID_Desktop)) ? duong(KnownFolders.FOLDERID_PublicDesktop) : null;
    }
}
