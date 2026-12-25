package nhipngay.windows;

import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.KnownFolders;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Đường dẫn nào được đọc, được sửa. Mọi lệnh thay đổi tệp đều phải qua đây trước. */
public final class DuongAnToan {
    private static final Set<String> VUNG_O_DIA = Set.of("$recycle.bin", "system volume information", "recovery", "$winreagent", "boot", "documents and settings");
    /** Không đụng vào bất cứ thứ gì bên trong. */
    private static final Set<Path> CAM = tuBien("SystemRoot", "ProgramFiles", "ProgramFiles(x86)", "ProgramW6432", "ProgramData");
    /** Bên trong thì được, bản thân thư mục thì không. */
    private static final Set<Path> GIU = giu();

    private DuongAnToan() {}

    private static Set<Path> tuBien(String... bien) {
        Set<Path> ra = new LinkedHashSet<>();
        for (String b : bien) {
            String s = System.getenv(b);
            if (s != null && !s.isBlank()) ra.add(that(Path.of(s)));
        }
        return ra;
    }

    private static Set<Path> giu() {
        Set<Path> ra = tuBien("USERPROFILE", "PUBLIC", "APPDATA", "LOCALAPPDATA", "OneDrive", "OneDriveConsumer", "OneDriveCommercial");
        for (GUID g : List.of(KnownFolders.FOLDERID_Desktop, KnownFolders.FOLDERID_Downloads, KnownFolders.FOLDERID_Documents,
                KnownFolders.FOLDERID_Pictures, KnownFolders.FOLDERID_Videos, KnownFolders.FOLDERID_Music, KnownFolders.FOLDERID_PublicDesktop)) {
            Path p = ThuMucNhanh.duong(g);
            if (p != null) ra.add(that(p));
        }
        return ra;
    }

    /** Chỉ nhận đường dẫn đầy đủ có tên ổ đĩa; đường dẫn mạng và đường dẫn thiết bị bị từ chối. */
    public static Path doc(String s) {
        if (s == null || !s.matches("(?s)[A-Za-z]:[\\\\/].*")) throw new LoiTep("Đường dẫn này không dùng được.");
        try {
            return Path.of(s).normalize();
        } catch (InvalidPathException e) {
            throw new LoiTep("Đường dẫn này không dùng được.");
        }
    }

    public static Path dangCo(String s) {
        Path p = doc(s);
        if (!Files.exists(p, LinkOption.NOFOLLOW_LINKS)) {
            throw new LoiTep(Files.notExists(p, LinkOption.NOFOLLOW_LINKS) ? "Không còn thấy " + ten(p) + "." : "Windows không cho phép xem " + ten(p) + ".");
        }
        return p;
    }

    public static Path thuMuc(String s) {
        Path p = dangCo(s);
        if (!Files.isDirectory(p)) throw new LoiTep(ten(p) + " không phải thư mục.");
        return p;
    }

    /** Trước khi xóa, đổi tên, chuyển đi. */
    public static void duocSua(Path p) {
        if (p.getParent() == null) throw new LoiTep("Đây là cả ổ đĩa " + p + ", không thay đổi được.");
        Path thuc = that(p.getParent()).resolve(that(p, LinkOption.NOFOLLOW_LINKS).getFileName());
        if (trongVungCam(thuc)) throw new LoiTep(ten(p) + " là của Windows hoặc của ứng dụng đã cài, Nhịp Ngày không thay đổi.");
        for (Set<Path> nhom : List.of(CAM, GIU))
            for (Path g : nhom)
                if (g.startsWith(thuc)) throw new LoiTep(ten(p) + " là thư mục Windows cần dùng, Nhịp Ngày không thay đổi.");
    }

    /** Trước khi tạo, chép, chuyển thứ gì vào thư mục này. */
    public static void duocGhiVao(Path thuMuc) {
        if (!Files.isDirectory(thuMuc)) throw new LoiTep("Không còn thấy thư mục " + ten(thuMuc) + ".");
        if (trongVungCam(that(thuMuc))) throw new LoiTep(ten(thuMuc) + " là của Windows hoặc của ứng dụng đã cài, Nhịp Ngày không ghi vào đó.");
    }

    static boolean trongThungRac(Path p) {
        return p.getNameCount() > 0 && p.getName(0).toString().equalsIgnoreCase("$Recycle.Bin");
    }

    /** true khi đích nằm trong chính nguồn, kể cả đi vòng qua liên kết. */
    static boolean namTrong(Path dich, Path nguon) {
        return that(dich).startsWith(that(nguon));
    }

    public static String ten(Path p) {
        return p.getFileName() == null ? p.toString() : p.getFileName().toString();
    }

    private static boolean trongVungCam(Path thuc) {
        if (thuc.getNameCount() > 0 && VUNG_O_DIA.contains(thuc.getName(0).toString().toLowerCase(Locale.ROOT))) return true;
        return CAM.stream().anyMatch(thuc::startsWith);
    }

    /** Tên dài đầy đủ, đã đi qua liên kết: C:\\PROGRA~1 cũng ra C:\\Program Files. */
    private static Path that(Path p, LinkOption... kieu) {
        try {
            return p.toRealPath(kieu);
        } catch (IOException e) {
            return p.toAbsolutePath().normalize();
        }
    }
}
