package nhipngay.cuaso;

import java.awt.GraphicsDevice;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import nhipngay.windows.ThanhGiuCho;
import nhipngay.windows.ThanhGiuCho.Mep;

/** Thanh ứng dụng và thanh trên của màn hình chính, kèm phần giữ chỗ để ứng dụng phóng to không đè lên. */
final class ThanhNoi {
    /** Chỗ trong suốt quanh thanh để biểu tượng phóng to và nhãn tên hiện được. */
    private static final int LE = 96;
    private static final int KHE = 8;
    private final GraphicsDevice manHinh;
    private final CuaSoNoi dock;
    private final CuaSoNoi tren;
    private final ThanhGiuCho giuDock;
    private final ThanhGiuCho giuTren;
    private BoCucThanh boCuc = new BoCucThanh(Mep.DUOI, false, 52, false, false);

    ThanhNoi(NhanChromium nhan, GraphicsDevice manHinh) {
        this.manHinh = manHinh;
        dock = new CuaSoNoi(nhan, "dock", false, false);
        tren = new CuaSoNoi(nhan, "thanh-tren", false, false);
        giuDock = new ThanhGiuCho(dock.tay());
        giuTren = new ThanhGiuCho(tren.tay());
        dat(boCuc);
    }

    void dat(BoCucThanh b) {
        boCuc = b;
        Rectangle that = CuaSoNen.diemAnh(manHinh);
        if (b.coThanhTren() && !b.tuAnTren()) giuTren.giu(Mep.TREN, that, diem(BoCucThanh.CAO_THANH_TREN));
        else giuTren.bo();
        if (b.giuCho() > 0) giuDock.giu(b.mep(), that, diem(b.giuCho()));
        else giuDock.bo();
        Rectangle m = manHinh.getDefaultConfiguration().getBounds();
        int day = b.co() + LE;
        dock.dat(switch (b.mep()) {
            case DUOI, TREN -> new Rectangle(m.x, m.y + m.height - day, m.width, day);
            case TRAI -> new Rectangle(m.x, m.y + BoCucThanh.CAO_THANH_TREN, day + LE, m.height - BoCucThanh.CAO_THANH_TREN);
            case PHAI -> new Rectangle(m.x + m.width - day - LE, m.y + BoCucThanh.CAO_THANH_TREN, day + LE, m.height - BoCucThanh.CAO_THANH_TREN);
        });
        int cao = b.coThanhTren() ? BoCucThanh.CAO_THANH_TREN : b.co() + 14;
        tren.dat(new Rectangle(m.x, b.coThanhTren() ? m.y : m.y + m.height - cao, m.width, cao));
        dock.hien();
        tren.hien();
    }

    private int diem(int logic) {
        AffineTransform t = manHinh.getDefaultConfiguration().getDefaultTransform();
        return (int) Math.round(logic * t.getScaleX());
    }

    /** Bảng mở cạnh nút gọi nó: menu ở bên trái, các bảng khác ở bên phải. */
    Rectangle choBang(String ten, int rong, int cao) {
        Rectangle m = manHinh.getDefaultConfiguration().getBounds();
        int tren = m.y + (boCuc.coThanhTren() ? BoCucThanh.CAO_THANH_TREN : 0) + KHE;
        int duoi = m.y + m.height - (boCuc.mep() == Mep.DUOI ? boCuc.giuCho() : 0) - KHE;
        int h = Math.min(cao, duoi - tren);
        int trai = m.x + KHE + (boCuc.mep() == Mep.TRAI ? boCuc.giuCho() : 0);
        int phai = m.x + m.width - rong - KHE - (boCuc.mep() == Mep.PHAI ? boCuc.giuCho() : 0);
        return new Rectangle(ten.equals("menu") ? trai : phai, boCuc.coThanhTren() ? tren : duoi - h, rong, h);
    }

    void dong() {
        giuDock.bo();
        giuTren.bo();
        dock.dong();
        tren.dong();
    }
}
