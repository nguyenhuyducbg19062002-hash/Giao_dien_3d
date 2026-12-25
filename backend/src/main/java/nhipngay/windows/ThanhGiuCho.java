package nhipngay.windows;

import com.sun.jna.platform.win32.WinDef.HWND;
import java.awt.Rectangle;

/**
 * Giữ chỗ ở mép màn hình như thanh tác vụ, để ứng dụng phóng to và chia màn hình của Windows
 * không nằm đè lên thanh của app. Tọa độ là điểm ảnh thật.
 */
public final class ThanhGiuCho {
    public enum Mep { TRAI, TREN, PHAI, DUOI }

    private static final int MOI = 0;
    private static final int BO = 1;
    private static final int HOI = 2;
    private static final int DAT = 3;
    private final HWND cuaSo;
    private boolean dangGiu;

    public ThanhGiuCho(HWND cuaSo) {
        this.cuaSo = cuaSo;
    }

    /** Trả về vùng Windows cho phép, có thể bị đẩy vào nếu đã có thanh khác ở cùng mép. */
    public Rectangle giu(Mep mep, Rectangle manHinh, int day) {
        Win.AppBar d = new Win.AppBar(cuaSo);
        if (!dangGiu) {
            d.uCallbackMessage = 0x8000 + 77;
            Win.Shell32.GOI.SHAppBarMessage(MOI, d);
            dangGiu = true;
        }
        d.uEdge = mep.ordinal();
        cat(d, mep, manHinh.x, manHinh.y, manHinh.x + manHinh.width, manHinh.y + manHinh.height, day);
        Win.Shell32.GOI.SHAppBarMessage(HOI, d);
        d.read();
        cat(d, mep, d.rc.left, d.rc.top, d.rc.right, d.rc.bottom, day);
        Win.Shell32.GOI.SHAppBarMessage(DAT, d);
        d.read();
        return new Rectangle(d.rc.left, d.rc.top, d.rc.right - d.rc.left, d.rc.bottom - d.rc.top);
    }

    public void bo() {
        if (dangGiu) Win.Shell32.GOI.SHAppBarMessage(BO, new Win.AppBar(cuaSo));
        dangGiu = false;
    }

    private static void cat(Win.AppBar d, Mep mep, int trai, int tren, int phai, int duoi, int day) {
        d.rc.left = mep == Mep.PHAI ? phai - day : trai;
        d.rc.top = mep == Mep.DUOI ? duoi - day : tren;
        d.rc.right = mep == Mep.TRAI ? trai + day : phai;
        d.rc.bottom = mep == Mep.TREN ? tren + day : duoi;
        d.write();
    }
}
