package nhipngay.windows;

import com.sun.jna.CallbackReference;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.win32.StdCallLibrary.StdCallCallback;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Người canh khi Windows xóa tệp (IFileOperationProgressSink). Windows tự chuyển sang xóa hẳn khi ổ không có thùng rác
 * hoặc tệp quá to; nó báo trước điều đó và canh ở đây chặn lại.
 */
final class CanhXoa {
    static final int DUNG_LAI = 0x80004004;
    private static final int KHONG_CO_LOAI = 0x80004002;
    private static final byte[] LOAI_GOC = new GUID("{00000000-0000-0000-C000-000000000046}").getPointer().getByteArray(0, 16);
    private static final byte[] LOAI_CANH = new GUID("{04B0F1A7-9490-44BC-96E1-4296A31252E2}").getPointer().getByteArray(0, 16);
    private static final int VAO_THUNG_RAC = 0x80;
    private static final int SO_HAM = 19;

    interface Goi extends StdCallCallback {
        int goi(Pointer nay);
    }

    interface HoiLoai extends StdCallCallback {
        int goi(Pointer nay, Pointer loai, Pointer ra);
    }

    interface TruocKhiXoa extends StdCallCallback {
        int goi(Pointer nay, int co, Pointer muc);
    }

    interface SauKhiXoa extends StdCallCallback {
        int goi(Pointer nay, int co, Pointer muc, int ketQua, Pointer mucMoi);
    }

    /** Nơi nằm trong thùng rác theo đường dẫn cũ. */
    final Map<String, String> daXoa = new HashMap<>();
    final Map<String, Integer> loi = new HashMap<>();
    boolean chanXoaHan;
    private String dangXoa;
    private final Memory bang = new Memory((long) SO_HAM * Native.POINTER_SIZE);
    private final Memory doiTuong = new Memory(Native.POINTER_SIZE);
    // giữ tham chiếu để bộ dọn rác của Java không thu hồi khi Windows còn gọi
    private final Goi khongLam = nay -> 0;
    private final Goi demThamChieu = nay -> 1;
    private final HoiLoai hoiLoai = CanhXoa::traLoiLoai;
    private final TruocKhiXoa truoc = (nay, co, muc) -> truocKhiXoa(co, muc);
    private final SauKhiXoa sau = (nay, co, muc, ketQua, mucMoi) -> sauKhiXoa(ketQua, mucMoi);

    CanhXoa() {
        for (int i = 0; i < SO_HAM; i++) bang.setPointer((long) i * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(khongLam));
        bang.setPointer(0, CallbackReference.getFunctionPointer(hoiLoai));
        for (int i = 1; i <= 2; i++) bang.setPointer((long) i * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(demThamChieu));
        bang.setPointer(11L * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(truoc));
        bang.setPointer(12L * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(sau));
        doiTuong.setPointer(0, bang);
    }

    Pointer contro() {
        return doiTuong;
    }

    /** QueryInterface: nhận nhầm loại mình không có thì Windows gọi vào vùng nhớ rác. */
    private static int traLoiLoai(Pointer nay, Pointer loai, Pointer ra) {
        boolean dung = Arrays.equals(loai.getByteArray(0, 16), LOAI_GOC) || Arrays.equals(loai.getByteArray(0, 16), LOAI_CANH);
        ra.setPointer(0, dung ? nay : null);
        return dung ? 0 : KHONG_CO_LOAI;
    }

    private int truocKhiXoa(int co, Pointer muc) {
        try {
            if ((co & VAO_THUNG_RAC) == 0) {
                chanXoaHan = true;
                return DUNG_LAI;
            }
            dangXoa = new ComShell(muc).ten(ComShell.TEN_TREN_DIA);
            return 0;
        } catch (Throwable e) {
            return DUNG_LAI;
        }
    }

    private int sauKhiXoa(int ketQua, Pointer mucMoi) {
        try {
            String moi = mucMoi == null ? null : new ComShell(mucMoi).ten(ComShell.TEN_TREN_DIA);
            if (dangXoa != null && ketQua >= 0) daXoa.put(dangXoa, moi == null ? "" : moi);
            else if (dangXoa != null) loi.put(dangXoa, ketQua);
        } catch (Throwable e) {
            System.err.println("Không đọc được kết quả xóa: " + e.getMessage());
        }
        return 0;
    }
}
