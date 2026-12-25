package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.GDI32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HBITMAP;
import com.sun.jna.platform.win32.WinDef.HDC;
import com.sun.jna.platform.win32.WinGDI;
import com.sun.jna.ptr.PointerByReference;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;

/** Biểu tượng thật của ứng dụng và cửa sổ, dạng PNG nền trong suốt. */
public final class BieuTuong {
    /** Ứng dụng chỉ có hình nhỏ thì Windows đặt hình đó giữa một khung mờ; khi ấy lấy cỡ nhỏ hơn cho hình đầy khung. */
    private static final int[] CO = {96, 48, 32};
    private static final double DAY_KHUNG = 0.6;
    private static final int CHI_BIEU_TUONG = 4;
    private static final Pointer IID_ANH = ComVo.guid("{BCC18B79-BA16-442F-80C4-8A59C30C463B}");
    private final Map<String, byte[]> nho = new ConcurrentHashMap<>();

    /** null khi Windows không có hình cho mục này. */
    public byte[] cua(UngDung.Muc m) {
        return theoDuong("shell:AppsFolder\\" + m.aumid());
    }

    public byte[] cua(CuaSoDangMo.CuaSo c) {
        byte[] b = null;
        if (c.ungDung() != null) b = theoDuong("shell:AppsFolder\\" + c.ungDung().substring(2));
        if (b == null && c.aumid() != null) b = theoDuong("shell:AppsFolder\\" + c.aumid());
        return b == null && c.exe() != null ? theoDuong(c.exe()) : b;
    }

    private byte[] theoDuong(String duong) {
        byte[] b = nho.get(duong);
        if (b != null) return b;
        b = ComVo.chay(() -> doc(duong));
        if (b != null) nho.put(duong, b);
        return b;
    }

    private static byte[] doc(String duong) {
        Pointer muc = ComVo.muc(duong, IID_ANH);
        if (muc == null) return null;
        try {
            BufferedImage lon = null;
            for (int co : CO) {
                BufferedImage anh = hinh(muc, co);
                if (anh != null && phanDay(anh) >= DAY_KHUNG) return png(anh);
                if (lon == null) lon = anh;
            }
            return lon == null ? null : png(lon);
        } finally {
            ComVo.bo(muc);
        }
    }

    private static BufferedImage hinh(Pointer muc, int canh) {
        PointerByReference p = new PointerByReference();
        // SIZE 8 byte truyền theo giá trị: trên Windows 64 bit nằm gọn trong một thanh ghi
        long co = (long) canh << 32 | canh;
        if (ComVo.goi(muc, 3, co, CHI_BIEU_TUONG, p) < 0 || p.getValue() == null) return null;
        HBITMAP b = new HBITMAP(p.getValue());
        try {
            return docDiem(b);
        } finally {
            GDI32.INSTANCE.DeleteObject(b);
        }
    }

    /** Cạnh dài của phần có hình so với cả khung, không tính đường viền mờ sát mép. */
    static double phanDay(BufferedImage a) {
        int le = Math.max(2, a.getWidth() / 24);
        int trai = a.getWidth();
        int phai = -1;
        int tren = a.getHeight();
        int duoi = -1;
        for (int y = le; y < a.getHeight() - le; y++)
            for (int x = le; x < a.getWidth() - le; x++)
                if (a.getRGB(x, y) >>> 24 > 24) {
                    trai = Math.min(trai, x);
                    phai = Math.max(phai, x);
                    tren = Math.min(tren, y);
                    duoi = Math.max(duoi, y);
                }
        return Math.max(phai - trai + 1.0, duoi - tren + 1.0) / a.getWidth();
    }

    private static BufferedImage docDiem(HBITMAP b) {
        WinGDI.BITMAP kt = new WinGDI.BITMAP();
        GDI32.INSTANCE.GetObject(b, kt.size(), kt.getPointer());
        kt.read();
        int w = kt.bmWidth.intValue();
        int h = Math.abs(kt.bmHeight.intValue());
        WinGDI.BITMAPINFO i = new WinGDI.BITMAPINFO();
        i.bmiHeader.biWidth = w;
        i.bmiHeader.biHeight = -h;
        i.bmiHeader.biPlanes = 1;
        i.bmiHeader.biBitCount = 32;
        Memory diem = new Memory(4L * w * h);
        HDC dc = User32.INSTANCE.GetDC(null);
        try {
            if (GDI32.INSTANCE.GetDIBits(dc, b, 0, h, diem, i, WinGDI.DIB_RGB_COLORS) == 0) return null;
        } finally {
            User32.INSTANCE.ReleaseDC(null, dc);
        }
        BufferedImage anh = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        anh.setRGB(0, 0, w, h, boNhanSan(diem.getIntArray(0, w * h)), 0, w);
        return anh;
    }

    private static byte[] png(BufferedImage anh) {
        ByteArrayOutputStream ra = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream dong = new MemoryCacheImageOutputStream(ra)) {
            ImageIO.write(anh, "png", dong);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return ra.toByteArray();
    }

    /**
     * Windows trả màu đã nhân sẵn với độ trong; PNG cần màu gốc, không chia lại thì viền bị đen.
     * Hình kiểu cũ không có độ trong (toàn 0) thì coi là đặc; hình có màu lớn hơn độ trong là màu gốc sẵn.
     */
    static int[] boNhanSan(int[] diem) {
        boolean coDoTrong = false;
        boolean mauGoc = false;
        for (int p : diem) {
            int a = p >>> 24;
            coDoTrong |= a != 0;
            mauGoc |= a != 0 && ((p >> 16 & 255) > a || (p >> 8 & 255) > a || (p & 255) > a);
        }
        int[] ra = new int[diem.length];
        for (int k = 0; k < diem.length; k++) {
            int p = diem[k];
            int a = p >>> 24;
            if (!coDoTrong) ra[k] = p | 0xff000000;
            else if (mauGoc || a == 255 || a == 0) ra[k] = a == 0 ? 0 : p;
            else ra[k] = a << 24 | chia(p >> 16 & 255, a) << 16 | chia(p >> 8 & 255, a) << 8 | chia(p & 255, a);
        }
        return ra;
    }

    private static int chia(int c, int a) {
        return Math.min(255, (c * 255 + a / 2) / a);
    }
}
