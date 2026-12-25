package nhipngay.windows;

/** Đổi mã thoát của winget (xem "winget error <mã>") thành câu người dùng hiểu được. */
final class LoiWinget {
    static final int KHONG_THAY = 0x8A150014;
    static final int CHUA_DONG_Y_NGUON = 0x8A150046;

    private LoiWinget() {}

    static HangViec.KetQua ketQua(int ma, String ten, boolean capNhat) {
        String lam = capNhat ? "cập nhật" : "cài";
        return switch (ma) {
            case 0 -> xong("Đã " + lam + " xong " + ten + ".");
            case 0x8A150109 -> xong("Đã " + lam + " " + ten + ". Khởi động lại máy để dùng được.");
            case 0x8A15002B, 0x8A15004F, 0x8A150061, 0x8A15010D -> xong(ten + " đã có trong máy và không có bản mới hơn.");
            case 0x8A150005, 0x8A15010C, 0x800704C7 -> new HangViec.KetQua("huy", "Bạn đã hủy, chưa " + lam + " " + ten + ".");
            case KHONG_THAY, 0x8A15000F -> loi("Không còn thấy " + ten + " trong kho. Hãy tìm lại.");
            case 0x8A150008, 0x8A150107 -> loi("Tải " + ten + " không được. Kiểm tra mạng rồi thử lại.");
            case 0x8A150010, 0x8A150113 -> loi(ten + " không có bản dành cho máy này.");
            case 0x8A150011 -> loi("Tệp tải về không khớp với mã kiểm của kho nên đã dừng để giữ an toàn. Hãy thử lại sau.");
            case 0x8A150019 -> loi(ten + " cần quyền quản trị để " + lam + ".");
            case 0x8A150056 -> loi(ten + " không cho cài khi đang có quyền quản trị.");
            case 0x8A150101, 0x8A150103, 0x8A150111 -> loi(ten + " đang mở. Hãy đóng nó rồi thử lại.");
            case 0x8A150102 -> loi("Windows đang cài ứng dụng khác. Đợi xong rồi thử lại.");
            case 0x8A150105 -> loi("Ổ đĩa không đủ chỗ. Hãy dọn bớt rồi thử lại.");
            case 0x8A15010A -> loi("Cần khởi động lại máy trước khi " + lam + " " + ten + ".");
            case 0x8A15010F -> loi("Máy này bị chặn " + lam + " ứng dụng theo quy định của người quản lý.");
            case 0x8A150006, 0x8A150049 -> loi("Trình cài của " + ten + " báo lỗi hoặc đã bị đóng giữa chừng.");
            case CHUA_DONG_Y_NGUON, 0x8A150041 -> loi("Chưa đồng ý điều khoản nên chưa " + lam + " " + ten + ".");
            default -> loi("Chưa " + lam + " được " + ten + " (mã 0x" + Integer.toHexString(ma).toUpperCase() + ").");
        };
    }

    private static HangViec.KetQua xong(String chu) {
        return new HangViec.KetQua("xong", chu);
    }

    private static HangViec.KetQua loi(String chu) {
        return new HangViec.KetQua("loi", chu);
    }
}
