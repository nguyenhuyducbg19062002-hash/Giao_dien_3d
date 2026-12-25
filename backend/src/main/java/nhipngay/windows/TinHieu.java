package nhipngay.windows;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import java.util.UUID;

/** Tín hiệu của Windows để báo sang tiến trình khác, ở đây là bảo phiên PowerShell dừng lệnh. */
public final class TinHieu implements AutoCloseable {
    private final String ten = "Local\\NhipNgay-" + UUID.randomUUID();
    private HANDLE tay = Kernel32.INSTANCE.CreateEvent(null, true, false, ten);

    public TinHieu() {
        if (tay == null) throw new IllegalStateException("Không tạo được tín hiệu, mã " + Kernel32.INSTANCE.GetLastError());
    }

    public String ten() {
        return ten;
    }

    public synchronized void bat() {
        if (tay != null) Kernel32.INSTANCE.SetEvent(tay);
    }

    @Override
    public synchronized void close() {
        if (tay != null) Kernel32.INSTANCE.CloseHandle(tay);
        tay = null;
    }
}
