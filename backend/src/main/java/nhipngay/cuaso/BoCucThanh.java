package nhipngay.cuaso;

import nhipngay.windows.ThanhGiuCho.Mep;

/** Vị trí và kích thước hai thanh, do trang thanh ứng dụng gửi sang khi người dùng đổi bố cục. */
public record BoCucThanh(Mep mep, boolean lienMep, int co, boolean tuAn, boolean tuAnTren) {
    static final int CAO_THANH_TREN = 34;

    /** Phần màn hình thanh ứng dụng giữ chỗ. */
    int giuCho() {
        return tuAn ? 0 : co + (lienMep ? 14 : 40);
    }

    boolean coThanhTren() {
        return !lienMep;
    }
}
