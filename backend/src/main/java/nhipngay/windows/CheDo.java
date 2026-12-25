package nhipngay.windows;

import java.io.IOException;

/** Chuyển qua lại giữa giao diện Nhịp Ngày và giao diện gốc của Windows. */
public final class CheDo {
    private final ThanhTacVu thanh;
    private final HinhNenWindows hinhNen;
    private volatile boolean nhipNgay;

    public CheDo(ThanhTacVu thanh, HinhNenWindows hinhNen) {
        this.thanh = thanh;
        this.hinhNen = hinhNen;
    }

    public boolean laNhipNgay() {
        return nhipNgay;
    }

    public void sangNhipNgay() {
        nhipNgay = true;
        thanh.an();
    }

    public void veWindows() {
        nhipNgay = false;
        thanh.traLai();
        hinhNen.traLai();
    }

    /** Máy tắt hoặc app bị đóng đột ngột: chỉ cần thanh tác vụ, giữ hình nền để lần mở máy sau liền mạch. */
    public void hienThanhTacVu() {
        nhipNgay = false;
        thanh.traLai();
    }

    public void giu() {
        if (nhipNgay) thanh.giuAn();
    }

    public void datHinhNen(byte[] jpg) throws IOException {
        if (nhipNgay) hinhNen.dat(jpg);
    }
}
