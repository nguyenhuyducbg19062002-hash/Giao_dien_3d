package nhipngay.windows;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.Win32Exception;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinReg;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Ứng dụng thường, đọc từ các khóa Uninstall giống Cài đặt của Windows. */
public final class UngDungDaCai {
    private static final String GOC = "Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall";
    static final String MA_NHIP_NGAY = "{7B2C7A52-6C1D-4E0B-9C55-3B1D0E7F4A26}_is1";

    /** Nơi có khóa Uninstall. */
    enum Noi {
        TAI_KHOAN(WinReg.HKEY_CURRENT_USER, 0),
        MAY(WinReg.HKEY_LOCAL_MACHINE, WinNT.KEY_WOW64_64KEY),
        MAY_32(WinReg.HKEY_LOCAL_MACHINE, WinNT.KEY_WOW64_32KEY);

        final WinReg.HKEY goc;
        final int xem;

        Noi(WinReg.HKEY goc, int xem) {
            this.goc = goc;
            this.xem = xem;
        }
    }

    /** Một khóa Uninstall kèm giá trị vừa đọc. */
    record Khoa(Noi noi, String ten, Map<String, Object> giaTri) {
        String id() {
            return "r:" + bam(noi + "|" + ten.toLowerCase(Locale.ROOT));
        }

        String chu(String k) {
            for (Map.Entry<String, Object> e : giaTri.entrySet())
                if (e.getKey().equalsIgnoreCase(k) && e.getValue() instanceof String s) return s.replace("\0", "").strip();
            return "";
        }

        int so(String k) {
            for (Map.Entry<String, Object> e : giaTri.entrySet())
                if (e.getKey().equalsIgnoreCase(k)) {
                    if (e.getValue() instanceof Integer n) return n;
                    if (e.getValue() instanceof String s && s.strip().matches("\\d{1,9}")) return Integer.parseInt(s.strip());
                }
            return 0;
        }

        /** Mã MSI, hoặc null khi hãng dùng trình gỡ riêng. */
        String maMsi() {
            String m = DongLenh.maMsi(chu("UninstallString"));
            if (m != null) return m;
            return so("WindowsInstaller") == 1 && ten.matches("\\{[0-9A-Fa-f-]{36}}") ? ten : null;
        }

        boolean hienRa() {
            return !chu("DisplayName").isEmpty() && so("SystemComponent") != 1 && chu("ParentKeyName").isEmpty() && chu("ReleaseType").isEmpty();
        }

        boolean conDo() {
            return Advapi32Util.registryKeyExists(noi.goc, GOC + "\\" + ten, noi.xem)
                    && Advapi32Util.registryValueExists(noi.goc, GOC + "\\" + ten, "DisplayName", noi.xem);
        }

        boolean laNhipNgay() {
            return ten.equalsIgnoreCase(MA_NHIP_NGAY);
        }
    }

    private volatile Map<String, Khoa> daThay = Map.of();

    public List<MucCai> danhSach() {
        Map<String, Khoa> moi = new LinkedHashMap<>();
        List<MucCai> ra = new ArrayList<>();
        for (Khoa k : docHet()) {
            if (!k.hienRa() || moi.putIfAbsent(k.id(), k) != null) continue;
            int kb = k.so("EstimatedSize");
            String ten = k.chu("DisplayName");
            ra.add(new MucCai(k.id(), ten, k.chu("Publisher"), k.chu("DisplayVersion"), kb == 0 ? null : Integer.toUnsignedLong(kb), ngay(k), CanhBaoGo.cho(ten), khongGo(k), false));
        }
        daThay = moi;
        return ra;
    }

    /** Khóa ứng với id Java đã phát ra, hoặc null. */
    Khoa tim(String id) {
        if (!daThay.containsKey(id)) danhSach();
        return daThay.get(id);
    }

    /** Đọc lại ngay trước khi gỡ: mục có thể đã đổi từ lúc hiện danh sách. */
    static Khoa docLai(Khoa k) {
        return k.conDo() ? doc(k.noi(), k.ten()) : null;
    }

    static List<Khoa> docHet() {
        List<Khoa> ra = new ArrayList<>();
        for (Noi n : Noi.values()) {
            if (!Advapi32Util.registryKeyExists(n.goc, GOC, n.xem)) continue;
            for (String ten : Advapi32Util.registryGetKeys(n.goc, GOC, n.xem)) {
                Khoa k = doc(n, ten);
                if (k != null) ra.add(k);
            }
        }
        return ra;
    }

    private static Khoa doc(Noi n, String ten) {
        try {
            return new Khoa(n, ten, Advapi32Util.registryGetValues(n.goc, GOC + "\\" + ten, n.xem));
        } catch (Win32Exception e) {
            System.err.println("Không đọc được mục Uninstall " + ten + ": " + e.getMessage());
            return null;
        }
    }

    /** Lý do không gỡ được từ đây, null là gỡ được. */
    static String khongGo(Khoa k) {
        if (k.laNhipNgay()) return "Nhịp Ngày đang chạy nên không tự gỡ được. Hãy thoát Nhịp Ngày trước, rồi gỡ trong Cài đặt của Windows, mục Ứng dụng đã cài.";
        if (k.so("NoRemove") == 1) return "Hãng không cho gỡ ứng dụng này.";
        if (k.maMsi() == null && k.chu("UninstallString").isEmpty()) return "Ứng dụng này không kèm trình gỡ.";
        return null;
    }

    private static String ngay(Khoa k) {
        try {
            return LocalDate.parse(k.chu("InstallDate"), DateTimeFormatter.BASIC_ISO_DATE).toString();
        } catch (DateTimeParseException e) {
            return ngayGhi(k);
        }
    }

    /** Hãng không ghi ngày cài thì lấy lần ghi cuối của khóa, như Cài đặt của Windows. */
    private static String ngayGhi(Khoa k) {
        WinReg.HKEYByReference h = Advapi32Util.registryGetKey(k.noi().goc, GOC + "\\" + k.ten(), WinNT.KEY_READ | k.noi().xem);
        try {
            long ms = Advapi32Util.registryQueryInfoKey(h.getValue(), 0).lpftLastWriteTime.toTime();
            return LocalDate.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault()).toString();
        } finally {
            Advapi32Util.registryCloseKey(h.getValue());
        }
    }

    static String bam(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)), 0, 10);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
