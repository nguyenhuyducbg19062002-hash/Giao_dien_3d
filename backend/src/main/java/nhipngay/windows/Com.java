package nhipngay.windows;

import com.sun.jna.Function;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.WTypes;
import com.sun.jna.ptr.PointerByReference;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/** Một phiên gọi COM trên luồng hiện tại. Đối tượng lấy ra bằng tao, lay, hoi được trả lại khi đóng phiên. */
final class Com implements AutoCloseable {
    private static final int LUONG_DA_KHAC_KIEU = 0x80010106;
    private static final int CO_BANG_HAM = Native.POINTER_SIZE;
    private final Deque<Pointer> giu = new ArrayDeque<>();
    private final boolean daMo;

    Com() {
        int hr = Ole32.INSTANCE.CoInitializeEx(null, Ole32.COINIT_MULTITHREADED).intValue();
        if (hr < 0 && hr != LUONG_DA_KHAC_KIEU) throw new IllegalStateException("Không mở được COM: " + Integer.toHexString(hr));
        daMo = hr >= 0;
    }

    Pointer tao(String lop, String kieu) {
        PointerByReference ra = new PointerByReference();
        phai(Ole32.INSTANCE.CoCreateInstance(new GUID(lop), null, WTypes.CLSCTX_ALL, new GUID(kieu), ra).intValue(), "tạo " + lop);
        return nho(ra.getValue());
    }

    /** Gọi hàm có tham số cuối là nơi nhận đối tượng. */
    Pointer lay(Pointer o, int hang, Object... thamSo) {
        PointerByReference ra = new PointerByReference();
        Object[] du = Arrays.copyOf(thamSo, thamSo.length + 1);
        du[thamSo.length] = ra;
        phai(goi(o, hang, du), "hàm " + hang);
        return nho(ra.getValue());
    }

    Pointer hoi(Pointer o, String kieu) {
        return lay(o, 0, new GUID(kieu));
    }

    static int goi(Pointer o, int hang, Object... thamSo) {
        Object[] du = new Object[thamSo.length + 1];
        du[0] = o;
        System.arraycopy(thamSo, 0, du, 1, thamSo.length);
        return Function.getFunction(o.getPointer(0).getPointer((long) hang * CO_BANG_HAM), Function.ALT_CONVENTION).invokeInt(du);
    }

    static void phai(int hr, String viec) {
        if (hr < 0) throw new LoiCom(hr, viec);
    }

    private Pointer nho(Pointer p) {
        if (p == null) throw new IllegalStateException("COM trả về rỗng");
        giu.push(p);
        return p;
    }

    @Override
    public void close() {
        while (!giu.isEmpty()) goi(giu.pop(), 2);
        if (daMo) Ole32.INSTANCE.CoUninitialize();
    }

    static final class LoiCom extends RuntimeException {
        final int ma;

        LoiCom(int ma, String viec) {
            super("COM lỗi " + Integer.toHexString(ma) + " khi " + viec);
            this.ma = ma;
        }
    }
}
