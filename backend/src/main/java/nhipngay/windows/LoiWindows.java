package nhipngay.windows;

/** Windows từ chối hoặc máy không có; lời nhắn hiện được cho người dùng. */
public final class LoiWindows extends RuntimeException {
    public LoiWindows(String loi) {
        super(loi);
    }
}
