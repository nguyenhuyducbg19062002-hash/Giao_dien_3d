package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.platform.win32.GDI32;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HBITMAP;
import com.sun.jna.platform.win32.WinDef.HDC;
import com.sun.jna.platform.win32.WinGDI;
import com.sun.jna.platform.win32.WinGDI.BITMAPINFO;
import com.sun.jna.ptr.PointerByReference;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.imageio.ImageIO;

/** Ảnh nhỏ do Windows tạo (ảnh, video, PDF, Office...), giữ tạm trong bộ nhớ có giới hạn. */
public final class AnhNho {
    /** than rỗng: Windows không có ảnh nhỏ cho tệp này. */
    public record Anh(String kieu, byte[] than) {}

    private static final GUID TAO_ANH = new GUID("{BCC18B79-BA16-442F-80C4-8A59C30C463B}");
    private static final Set<String> LAY_BIEU_TUONG = Set.of("exe", "lnk", "url", "msi", "appref-ms");
    private static final int CHI_BIEU_TUONG = 0x4;
    private static final int CHI_ANH_NHO = 0x8;
    private static final int CHI_BAN_CO_SAN = 0x10;
    /** Tệp OneDrive chưa tải về: đòi ảnh nhỏ sẽ làm Windows tải cả tệp. */
    private static final int CHUA_TAI_VE = 0x1000 | 0x40000 | 0x400000;
    private static final int CHO_TOI_DA_GIAY = 6;
    private static final Anh KHONG_CO = new Anh(null, new byte[0]);

    private final long nhoToiDa;
    private final Map<String, Anh> nho = new LinkedHashMap<>(64, 0.75f, true);
    private long dangNho;
    private ExecutorService luong = ComShell.luong(3, "anh-nho");

    public AnhNho(long nhoToiDa) {
        this.nhoToiDa = nhoToiDa;
    }

    /** null khi không có ảnh nhỏ. bieuTuong: không có ảnh nhỏ thì lấy biểu tượng thật của Windows, kể cả thư mục. */
    public Anh lay(Path p, int co, boolean bieuTuong) throws IOException {
        BasicFileAttributes a = Files.readAttributes(p, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        if (a.isDirectory() && !bieuTuong) return null;
        String khoa = p + "|" + a.size() + "|" + a.lastModifiedTime().toMillis() + "|" + co + bieuTuong;
        Anh san;
        synchronized (nho) {
            san = nho.get(khoa);
        }
        if (san == null) {
            san = tao(p, co, bieuTuong);
            cat(khoa, san);
        }
        return san.than().length == 0 ? null : san;
    }

    private Anh tao(Path p, int co, boolean bieuTuong) {
        ExecutorService l = dangDung();
        Future<Anh> f = l.submit(() -> chup(p, co, bieuTuong));
        try {
            return f.get(CHO_TOI_DA_GIAY, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            boLuongKet(l);
            return KHONG_CO;
        } catch (ExecutionException e) {
            return KHONG_CO;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return KHONG_CO;
        }
    }

    private synchronized ExecutorService dangDung() {
        return luong;
    }

    /** Một tệp hỏng làm treo bộ tạo ảnh của Windows thì các tệp khác vẫn phải có ảnh. */
    private synchronized void boLuongKet(ExecutorService l) {
        if (l != luong) return;
        luong = ComShell.luong(3, "anh-nho");
        l.shutdown();
    }

    private void cat(String khoa, Anh anh) {
        synchronized (nho) {
            Anh cu = nho.put(khoa, anh);
            dangNho += nang(khoa, anh) - (cu == null ? 0 : nang(khoa, cu));
            var it = nho.entrySet().iterator();
            while (dangNho > nhoToiDa && it.hasNext()) {
                var e = it.next();
                dangNho -= nang(e.getKey(), e.getValue());
                it.remove();
            }
        }
    }

    private static long nang(String khoa, Anh a) {
        return a.than().length + 2L * khoa.length() + 100;
    }

    long dangNho() {
        synchronized (nho) {
            return dangNho;
        }
    }

    private static Anh chup(Path p, int co, boolean bieuTuong) throws IOException {
        int kieu = LAY_BIEU_TUONG.contains(MoTep.duoi(p)) ? CHI_BIEU_TUONG : bieuTuong ? 0 : CHI_ANH_NHO;
        int thuocTinh = com.sun.jna.platform.win32.Kernel32.INSTANCE.GetFileAttributes(p.toString());
        if (thuocTinh != -1 && (thuocTinh & CHUA_TAI_VE) != 0) kieu = bieuTuong ? CHI_BIEU_TUONG : kieu | CHI_BAN_CO_SAN;
        try (ComShell tao = ComShell.mucCua(p.toString(), TAO_ANH)) {
            if (tao == null) return KHONG_CO;
            PointerByReference ra = new PointerByReference();
            // SIZE truyền theo giá trị: hai số 32 bit nằm chung một thanh ghi
            long khung = (long) co << 32 | co;
            if (tao.goi(3, khung, kieu, ra) != 0) return KHONG_CO;
            HBITMAP h = new HBITMAP(ra.getValue());
            try {
                BufferedImage anh = docAnh(h);
                // tệp chỉ có biểu tượng nhỏ: Windows đặt nó giữa khung trống, xin đúng cỡ thì đầy ô
                if ((kieu & CHI_BIEU_TUONG) != 0 && co > 32 && lotThom(anh)) return chup(p, co / 2, bieuTuong);
                return nen(anh);
            } finally {
                GDI32.INSTANCE.DeleteObject(h);
            }
        }
    }

    /** Phần có hình không quá nửa khung, không tính đường viền mờ Windows vẽ sát mép. */
    static boolean lotThom(BufferedImage a) {
        int r = a.getWidth();
        int c = a.getHeight();
        int nen = a.getRGB(r / 8, c / 8);
        int le = Math.max(4, r / 16);
        for (int y = le; y < c - le; y++)
            for (int x = le; x < r - le; x++)
                if ((x < r / 4 || x >= r - r / 4 || y < c / 4 || y >= c - c / 4) && a.getRGB(x, y) != nen) return false;
        return true;
    }

    private static BufferedImage docAnh(HBITMAP h) throws IOException {
        WinGDI.BITMAP b = new WinGDI.BITMAP();
        GDI32.INSTANCE.GetObject(h, b.size(), b.getPointer());
        b.read();
        int rong = b.bmWidth.intValue();
        int cao = Math.abs(b.bmHeight.intValue());
        if (rong <= 0 || cao <= 0) throw new IOException("ảnh rỗng");
        BITMAPINFO tt = new BITMAPINFO();
        tt.bmiHeader.biWidth = rong;
        tt.bmiHeader.biHeight = -cao;
        tt.bmiHeader.biPlanes = 1;
        tt.bmiHeader.biBitCount = 32;
        Memory diem = new Memory(4L * rong * cao);
        HDC dc = User32.INSTANCE.GetDC(null);
        try {
            if (GDI32.INSTANCE.GetDIBits(dc, h, 0, cao, diem, tt, 0) == 0) throw new IOException("không đọc được điểm ảnh");
        } finally {
            User32.INSTANCE.ReleaseDC(null, dc);
        }
        int[] mau = diem.getIntArray(0, rong * cao);
        boolean trongSuot = false;
        boolean coAlpha = false;
        for (int m : mau) {
            coAlpha |= m >>> 24 != 0;
            trongSuot |= m >>> 24 != 255;
        }
        BufferedImage anh = new BufferedImage(rong, cao, coAlpha && trongSuot ? BufferedImage.TYPE_INT_ARGB_PRE : BufferedImage.TYPE_INT_RGB);
        anh.getRaster().setDataElements(0, 0, rong, cao, mau);
        return anh;
    }

    private static Anh nen(BufferedImage anh) throws IOException {
        boolean dac = !anh.getColorModel().hasAlpha();
        ByteArrayOutputStream ra = new ByteArrayOutputStream();
        ImageIO.write(anh, dac ? "jpg" : "png", ra);
        return new Anh(dac ? "image/jpeg" : "image/png", ra.toByteArray());
    }
}
