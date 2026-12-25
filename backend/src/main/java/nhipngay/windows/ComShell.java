package nhipngay.windows;

import com.sun.jna.Function;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Một đối tượng COM của Windows Shell, gọi hàm theo vị trí trong bảng hàm. close() trả lại tài nguyên. */
final class ComShell implements AutoCloseable {
    interface Ole32 extends StdCallLibrary {
        Ole32 GOI = Native.load("ole32", Ole32.class, W32APIOptions.DEFAULT_OPTIONS);

        int CoInitializeEx(Pointer giu, int kieu);

        void CoUninitialize();

        int CoCreateInstance(GUID lop, Pointer ngoai, int noi, GUID loai, PointerByReference ra);

        void CoTaskMemFree(Pointer p);
    }

    interface Shell32 extends StdCallLibrary {
        Shell32 GOI = Native.load("shell32", Shell32.class, W32APIOptions.DEFAULT_OPTIONS);

        int SHCreateItemFromParsingName(WString ten, Pointer nguCanh, GUID loai, PointerByReference ra);

        int SHGetKnownFolderItem(GUID thuMuc, int co, Pointer the, GUID loai, PointerByReference ra);
    }

    static final GUID MUC = new GUID("{7E9FB0D3-919F-4307-AB2E-9B1860310C93}");
    static final int TEN_TREN_DIA = 0x80058000;
    private static final int STA = 2;
    /** Việc của Shell (thùng rác, mở tệp) chạy lần lượt trên một luồng riêng đã mở COM. */
    private static final ExecutorService LUONG = luong(1, "shell-tep");

    final Pointer p;

    ComShell(Pointer p) {
        this.p = p;
    }

    static ExecutorService luong(int so, String ten) {
        return Executors.newFixedThreadPool(so, viec -> {
            Thread t = new Thread(() -> {
                Ole32.GOI.CoInitializeEx(null, STA);
                try {
                    viec.run();
                } finally {
                    Ole32.GOI.CoUninitialize();
                }
            }, ten);
            t.setDaemon(true);
            return t;
        });
    }

    static <T> T chay(Callable<T> viec) {
        return chay(LUONG, viec);
    }

    static <T> T chay(ExecutorService luong, Callable<T> viec) {
        try {
            return luong.submit(viec).get();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof RuntimeException r) throw r;
            throw new IllegalArgumentException(e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LoiTep("Việc này bị dừng giữa chừng.");
        }
    }

    static ComShell tao(String lop, String loai) {
        PointerByReference ra = new PointerByReference();
        can(Ole32.GOI.CoCreateInstance(new GUID(lop), null, 1, new GUID(loai), ra), "tạo đối tượng Shell");
        return new ComShell(ra.getValue());
    }

    /** null khi Windows không tạo được. */
    static ComShell mucCua(String duong, GUID loai) {
        PointerByReference ra = new PointerByReference();
        return Shell32.GOI.SHCreateItemFromParsingName(new WString(duong), null, loai, ra) == 0 ? new ComShell(ra.getValue()) : null;
    }

    int goi(int viTri, Object... thamSo) {
        Object[] a = new Object[thamSo.length + 1];
        a[0] = p;
        System.arraycopy(thamSo, 0, a, 1, thamSo.length);
        Pointer ham = p.getPointer(0).getPointer((long) viTri * Native.POINTER_SIZE);
        return Function.getFunction(ham, Function.ALT_CONVENTION, "UTF-16LE").invokeInt(a);
    }

    void phaiDuoc(String viec, int viTri, Object... thamSo) {
        can(goi(viTri, thamSo), viec);
    }

    /** IUnknown.QueryInterface; null khi đối tượng không có loại đó. */
    ComShell doiLoai(GUID loai) {
        PointerByReference ra = new PointerByReference();
        return goi(0, loai, ra) == 0 ? new ComShell(ra.getValue()) : null;
    }

    /** IShellItem.GetDisplayName. */
    String ten(int kieu) {
        PointerByReference ra = new PointerByReference();
        return goi(5, kieu, ra) == 0 ? layChu(ra) : null;
    }

    static String layChu(PointerByReference ra) {
        Pointer c = ra.getValue();
        if (c == null) return null;
        try {
            return c.getWideString(0);
        } finally {
            Ole32.GOI.CoTaskMemFree(c);
        }
    }

    static void can(int hr, String viec) {
        if (hr < 0) throw new IllegalArgumentException("Windows không làm được việc: " + viec + " (0x" + Integer.toHexString(hr) + ")");
    }

    @Override
    public void close() {
        goi(2);
    }
}
