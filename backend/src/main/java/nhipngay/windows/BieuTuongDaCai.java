package nhipngay.windows;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinReg;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.filechooser.FileSystemView;

/** Biểu tượng của ứng dụng đã cài, dạng PNG. */
public final class BieuTuongDaCai {
    private static final int CO = 48;
    private static final String MSI = "Software\\Classes\\Installer\\Products\\";

    private final UngDungDaCai daCai;
    private final GoiStore store;
    private final Map<String, Optional<byte[]>> daVe = new ConcurrentHashMap<>();

    public BieuTuongDaCai(UngDungDaCai daCai, GoiStore store) {
        this.daCai = daCai;
        this.store = store;
    }

    /** null khi ứng dụng không có biểu tượng. */
    public byte[] png(String id) throws IOException {
        Optional<byte[]> co = daVe.get(id);
        if (co == null) {
            co = Optional.ofNullable(id.startsWith("s:") ? cuaStore(id) : cuaKhoa(daCai.tim(id)));
            daVe.put(id, co);
        }
        return co.orElse(null);
    }

    private byte[] cuaStore(String id) throws IOException {
        GoiStore.Goi g = store.tim(id);
        return g == null || g.anh() == null || !Files.isRegularFile(g.anh()) ? null : Files.readAllBytes(g.anh());
    }

    private static byte[] cuaKhoa(UngDungDaCai.Khoa k) throws IOException {
        if (k == null) return null;
        Path p = tep(k.chu("DisplayIcon"));
        if (p == null && k.maMsi() != null) p = tep(anhMsi(k.maMsi()));
        if (p == null && k.maMsi() == null) {
            DongLenh d = DongLenh.tach(k.chu("UninstallString"));
            p = d == null || d.chuongTrinh().toLowerCase().startsWith(DongLenh.heThong("").toLowerCase()) ? null : Path.of(d.chuongTrinh());
        }
        if (p == null) return null;
        Icon i = FileSystemView.getFileSystemView().getSystemIcon(p.toFile(), CO, CO);
        if (i == null) return null;
        BufferedImage anh = new BufferedImage(CO, CO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = anh.createGraphics();
        i.paintIcon(null, g, (CO - i.getIconWidth()) / 2, (CO - i.getIconHeight()) / 2);
        g.dispose();
        ByteArrayOutputStream ra = new ByteArrayOutputStream();
        ImageIO.write(anh, "png", ra);
        return ra.toByteArray();
    }

    /** DisplayIcon dạng "đường dẫn",số. Chỉ nhận tệp trên ổ đĩa của máy, không với ra mạng. */
    static Path tep(String s) {
        String t = DongLenh.moBien(s.strip()).replaceFirst(",\\s*-?\\d+$", "").replace("\"", "").strip();
        try {
            return t.matches("[A-Za-z]:[\\\\/].+") && Files.isRegularFile(Path.of(t)) ? Path.of(t) : null;
        } catch (InvalidPathException e) {
            return null;
        }
    }

    private static String anhMsi(String ma) {
        String khoa = MSI + maDaoMsi(ma);
        return Advapi32Util.registryValueExists(WinReg.HKEY_LOCAL_MACHINE, khoa, "ProductIcon", WinNT.KEY_WOW64_64KEY)
                ? Advapi32Util.registryGetStringValue(WinReg.HKEY_LOCAL_MACHINE, khoa, "ProductIcon", WinNT.KEY_WOW64_64KEY) : "";
    }

    /** Windows Installer ghi mã sản phẩm đảo ngược: ba nhóm đầu đảo cả nhóm, phần sau đảo từng cặp ký tự. */
    static String maDaoMsi(String ma) {
        String s = ma.replaceAll("[{}-]", "").toUpperCase();
        StringBuilder ra = new StringBuilder();
        int[] nhom = {8, 4, 4, 2, 2, 2, 2, 2, 2, 2, 2};
        int i = 0;
        for (int n : nhom) {
            ra.append(new StringBuilder(s.substring(i, i + n)).reverse());
            i += n;
        }
        return ra.toString();
    }
}
