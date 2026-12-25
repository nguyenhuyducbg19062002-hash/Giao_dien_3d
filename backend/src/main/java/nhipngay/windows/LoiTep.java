package nhipngay.windows;

/** Lỗi khi làm việc với tệp, lời nhắn hiện được cho người dùng. */
public final class LoiTep extends RuntimeException {
    public LoiTep(String loi) {
        super(loi);
    }

    /** Câu dễ hiểu cho mã lỗi hay gặp của Windows. */
    static LoiTep theoMa(int ma, String ten) {
        return new LoiTep(switch (ma) {
            case 2, 3 -> "Không còn thấy " + ten + ".";
            case 5, 19, 1314 -> "Windows không cho phép thay đổi " + ten + ".";
            case 32, 33 -> ten + " đang được ứng dụng khác dùng. Hãy đóng ứng dụng đó rồi thử lại.";
            case 39, 112 -> "Ổ đĩa không còn đủ chỗ trống.";
            case 80, 183 -> "Nơi đến vừa có tệp trùng tên " + ten + ". Hãy thử lại.";
            case 206 -> "Đường dẫn tới " + ten + " quá dài.";
            case 362, 389, 395 -> ten + " đang nằm trên OneDrive và chưa tải về được.";
            default -> "Không làm được với " + ten + " (mã Windows " + ma + ").";
        });
    }
}
