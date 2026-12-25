package nhipngay.windows;

/** Việc cài hoặc gỡ không làm được; lời nhắn là câu hiện thẳng cho người dùng. */
public final class LoiCaiGo extends RuntimeException {
    public LoiCaiGo(String loi) {
        super(loi);
    }
}
