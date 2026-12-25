package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.ShellAPI.SHELLEXECUTEINFO;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;

/** Mở tệp bằng ứng dụng mặc định, và chỉ chỗ của tệp trong Explorer. */
public final class MoTep {
    private static final Set<String> CHAY_DUOC = Set.of(("exe com scr pif bat cmd msi msp mst msix msixbundle appx appxbundle appinstaller application appref-ms "
            + "ps1 ps1xml psm1 psd1 psc1 vbs vbe vb js jse mjs ws wsf wsh wsc sct hta cpl msc jar jnlp reg inf ins isp lnk url website scf "
            + "chm hlp gadget settingcontent-ms library-ms search-ms searchconnector-ms theme themepack deskthemepack diagcab xll ade adp mde accde "
            + "py pyw pyz rb pl sh iso img vhd vhdx rdp one docm xlsm pptm").split(" "));
    private static final Set<String> QUYEN_QUAN_TRI = Set.of("exe", "msi", "bat", "cmd", "lnk");
    private static final int HIEN = 1;
    private static final int CHO_XONG = 0x100;
    private static final int KHONG_CO_UNG_DUNG = 1155;
    private static final int NGUOI_DUNG_TU_CHOI = 1223;

    interface Shell32 extends StdCallLibrary {
        Shell32 GOI = Native.load("shell32", Shell32.class, W32APIOptions.DEFAULT_OPTIONS);

        int SHParseDisplayName(WString ten, Pointer nguCanh, PointerByReference ra, int hoi, Pointer duoc);

        int SHOpenFolderAndSelectItems(Pointer thuMuc, int so, Pointer ds, int co);
    }

    interface Shlwapi extends StdCallLibrary {
        Shlwapi GOI = Native.load("shlwapi", Shlwapi.class, W32APIOptions.UNICODE_OPTIONS);

        boolean AssocIsDangerous(WString duoi);
    }

    private MoTep() {}

    /** Mở ra là chạy chương trình, nên phải hỏi người dùng trước. */
    public static boolean chayDuoc(Path p) {
        if (Files.isDirectory(p)) return false;
        String duoi = duoi(p);
        return !duoi.isEmpty() && (CHAY_DUOC.contains(duoi) || Shlwapi.GOI.AssocIsDangerous(new WString("." + duoi)));
    }

    /** Lối tắt nằm sẵn trên Màn hình thì bấm là mở luôn, như Windows. */
    public static boolean canHoi(Path p) {
        boolean loiTat = Set.of("lnk", "url").contains(duoi(p));
        return chayDuoc(p) && !(loiTat && ThuMucNhanh.trenManHinh(p));
    }

    static String duoi(Path p) {
        String ten = DuongAnToan.ten(p).toLowerCase(Locale.ROOT);
        int i = ten.lastIndexOf('.');
        return i < 0 ? "" : ten.substring(i + 1).strip();
    }

    /** Cảnh báo SmartScreen và hộp xin quyền của Windows vẫn hiện như khi mở từ Explorer. */
    public static void mo(Path p, boolean quanTri) {
        String ten = DuongAnToan.ten(p);
        if (DuongAnToan.trongThungRac(p)) throw new LoiTep("Hãy khôi phục " + ten + " trước khi mở.");
        if (quanTri && !QUYEN_QUAN_TRI.contains(duoi(p))) throw new LoiTep("Loại tệp này không chạy bằng quyền quản trị được.");
        // luồng riêng: hộp xin quyền có thể chờ rất lâu, không được chặn việc khác
        ExecutorService luong = ComShell.luong(1, "mo-tep");
        try {
            ComShell.chay(luong, () -> {
                int ma = chay(quanTri ? "runas" : null, p.toString(), p.getParent());
                if (ma == KHONG_CO_UNG_DUNG) ma = chay("openas", p.toString(), p.getParent());
                LoiTep loi = loiMo(ma, ten);
                if (loi != null) throw loi;
                return null;
            });
        } finally {
            luong.shutdown();
        }
    }

    /** null khi đã mở, hoặc khi người dùng tự bấm từ chối hộp xin quyền. */
    static LoiTep loiMo(int ma, String ten) {
        return switch (ma) {
            case 0, NGUOI_DUNG_TU_CHOI -> null;
            case KHONG_CO_UNG_DUNG -> new LoiTep("Máy chưa có ứng dụng mở được loại tệp này.");
            case 225, 1260 -> new LoiTep("Windows đã chặn " + ten + " để bảo vệ máy.");
            default -> LoiTep.theoMa(ma, ten);
        };
    }

    private static int chay(String viec, String tep, Path thuMuc) {
        SHELLEXECUTEINFO v = new SHELLEXECUTEINFO();
        v.cbSize = v.size();
        v.fMask = CHO_XONG;
        v.hwnd = cuaSoCuaApp();
        v.lpVerb = viec;
        v.lpFile = tep;
        v.lpDirectory = thuMuc == null ? null : thuMuc.toString();
        v.nShow = HIEN;
        return com.sun.jna.platform.win32.Shell32.INSTANCE.ShellExecuteEx(v) ? 0 : Math.max(1, Native.getLastError());
    }

    /** Gắn hộp xin quyền với cửa sổ đang dùng để nó hiện lên trước, không nằm chờ dưới thanh tác vụ (đang bị ẩn). */
    private static HWND cuaSoCuaApp() {
        HWND h = User32.INSTANCE.GetForegroundWindow();
        IntByReference chu = new IntByReference();
        if (h != null) User32.INSTANCE.GetWindowThreadProcessId(h, chu);
        return chu.getValue() == ProcessHandle.current().pid() ? h : null;
    }

    /** Mở Explorer ở thư mục chứa tệp và chọn sẵn tệp đó. */
    public static void hienTrongExplorer(Path p) {
        ComShell.chay(() -> {
            PointerByReference ra = new PointerByReference();
            ComShell.can(Shell32.GOI.SHParseDisplayName(new WString(p.toString()), null, ra, 0, null), "tìm tệp");
            try {
                ComShell.can(Shell32.GOI.SHOpenFolderAndSelectItems(ra.getValue(), 0, null, 0), "mở Explorer");
            } finally {
                ComShell.Ole32.GOI.CoTaskMemFree(ra.getValue());
            }
            return null;
        });
    }

    public static void moThungRac() {
        ComShell.chay(() -> chay(null, "shell:RecycleBinFolder", null));
    }
}
