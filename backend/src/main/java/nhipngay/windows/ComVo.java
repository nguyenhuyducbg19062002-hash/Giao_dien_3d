package nhipngay.windows;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import java.util.function.Supplier;

/** Gọi các đối tượng COM của Windows Explorer mà jna-platform không bọc sẵn. */
final class ComVo {
    static final Pointer IID_KHO = guid("{886D8EEB-8CF2-4446-8D02-CDBA1DBDCF99}");
    private static final int GIAI_PHONG = 2;
    private static final int LUONG_RIENG = 2;
    private static final int DOI_CHE_DO = 0x80010106;
    private static final int KIEU_CHU = 31;

    interface Vo extends StdCallLibrary {
        Vo GOI = Native.load("shell32", Vo.class);

        int SHCreateItemFromParsingName(com.sun.jna.WString ten, Pointer ngu, Pointer iid, PointerByReference ra);

        int SHGetPropertyStoreForWindow(Pointer cuaSo, Pointer iid, PointerByReference ra);
    }

    private interface Ole extends StdCallLibrary {
        Ole GOI = Native.load("ole32", Ole.class);

        int PropVariantClear(Pointer p);
    }

    private ComVo() {}

    /**
     * Khởi tạo COM cho đúng luồng gọi rồi trả lại ngay khi xong. Không giữ một luồng COM thường trực: luồng kiểu STA
     * không bơm tin nhắn sẽ làm treo các tin phát chung của Windows.
     */
    static <T> T chay(Supplier<T> viec) {
        int hr = Ole32.INSTANCE.CoInitializeEx(Pointer.NULL, LUONG_RIENG).intValue();
        if (hr < 0 && hr != DOI_CHE_DO) throw new IllegalStateException("Không khởi tạo được COM: " + Integer.toHexString(hr));
        try {
            return viec.get();
        } finally {
            if (hr >= 0) Ole32.INSTANCE.CoUninitialize();
        }
    }

    static int goi(Pointer vat, int viTri, Object... thamSo) {
        Object[] a = new Object[thamSo.length + 1];
        a[0] = vat;
        System.arraycopy(thamSo, 0, a, 1, thamSo.length);
        Pointer ham = vat.getPointer(0).getPointer((long) viTri * Native.POINTER_SIZE);
        return Function.getFunction(ham, Function.ALT_CONVENTION).invokeInt(a);
    }

    static void bo(Pointer vat) {
        if (vat != null) goi(vat, GIAI_PHONG);
    }

    /** Mục của Explorer theo đường dẫn, null khi không có. Người gọi phải bo(). */
    static Pointer muc(String duong, Pointer iid) {
        PointerByReference ra = new PointerByReference();
        return Vo.GOI.SHCreateItemFromParsingName(new com.sun.jna.WString(duong), null, iid, ra) < 0 ? null : ra.getValue();
    }

    static Memory guid(String s) {
        GUID g = new GUID(s);
        g.write();
        Memory m = new Memory(16);
        m.write(0, g.getPointer().getByteArray(0, 16), 0, 16);
        return m;
    }

    static Memory khoa(String guid, int so) {
        Memory m = new Memory(20);
        m.write(0, guid(guid).getByteArray(0, 16), 0, 16);
        m.setInt(16, so);
        return m;
    }

    /** Đọc chuỗi do COM cấp phát rồi giải phóng. */
    static String chu(int hr, PointerByReference p) {
        Pointer s = p.getValue();
        if (hr < 0 || s == null) return null;
        try {
            return s.getWideString(0);
        } finally {
            Ole32.INSTANCE.CoTaskMemFree(s);
        }
    }

    /** IPropertyStore::GetValue với giá trị chữ, null khi không có. */
    static String thuocTinh(Pointer kho, Pointer khoa) {
        Memory v = new Memory(24);
        v.clear();
        if (goi(kho, 5, khoa, v) < 0) return null;
        try {
            return v.getShort(0) == KIEU_CHU ? v.getPointer(8).getWideString(0) : null;
        } finally {
            Ole.GOI.PropVariantClear(v);
        }
    }
}
