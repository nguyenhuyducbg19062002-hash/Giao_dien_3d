package nhipngay.windows;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/**
 * Hẹn Windows đánh thức máy đang ngủ trước giờ báo thức một chút. Máy tắt hẳn thì không được;
 * mục "Cho phép bộ hẹn giờ đánh thức" trong Power Options tắt thì Windows bỏ qua.
 */
public final class DanhThucMay implements AutoCloseable {
    private interface Kernel32 extends StdCallLibrary {
        Kernel32 GOI = Native.load("kernel32", Kernel32.class, W32APIOptions.DEFAULT_OPTIONS);

        HANDLE CreateWaitableTimer(Pointer baoMat, boolean tuDatLai, String ten);

        boolean SetWaitableTimer(HANDLE h, LongByReference luc, int lap, Pointer ham, Pointer thamSo, boolean danhThuc);

        boolean CancelWaitableTimer(HANDLE h);

        boolean CloseHandle(HANDLE h);

        int SetThreadExecutionState(int co);
    }

    private static final long SOM = 20_000;
    private static final long TU_1601_DEN_1970 = 11_644_473_600_000L;
    private static final int KHONG_HO_TRO = 50;
    private static final int GIU_MAY_THUC = 0x1;
    private static final int GIU_MAN_HINH_SANG = 0x2;
    private HANDLE hen;
    private long daDat = -1;

    /** Gọi mỗi giây với giờ reo gần nhất (-1 là không có); chỉ gọi Windows khi giờ đó đổi. */
    public synchronized boolean dat(long lucReo) {
        if (lucReo == daDat) return true;
        daDat = lucReo;
        if (lucReo < 0) return hen == null || Kernel32.GOI.CancelWaitableTimer(hen);
        if (hen == null) hen = Kernel32.GOI.CreateWaitableTimer(null, true, null);
        if (hen == null) return baoLoi("tạo hẹn giờ");
        Native.setLastError(0);
        if (!Kernel32.GOI.SetWaitableTimer(hen, new LongByReference(sangFileTime(lucReo - SOM)), 0, null, null, true)) return baoLoi("đặt hẹn giờ");
        return Native.getLastError() != KHONG_HO_TRO || baoLoi("đánh thức máy (máy không hỗ trợ)");
    }

    /** Đang reo: giữ máy không ngủ lại và bật sáng màn hình. */
    public void giuThuc() {
        Kernel32.GOI.SetThreadExecutionState(GIU_MAY_THUC | GIU_MAN_HINH_SANG);
    }

    /** Giờ tuyệt đối theo UTC, đơn vị 100 nano giây từ năm 1601. */
    static long sangFileTime(long ms) {
        return (ms + TU_1601_DEN_1970) * 10_000;
    }

    private static boolean baoLoi(String viec) {
        System.err.println("Không " + viec + " được, mã " + Native.getLastError());
        return false;
    }

    @Override public synchronized void close() {
        if (hen != null) Kernel32.GOI.CloseHandle(hen);
        hen = null;
        daDat = -1;
    }
}
