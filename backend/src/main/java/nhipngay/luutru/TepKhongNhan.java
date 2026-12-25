package nhipngay.luutru;

/** Tệp người dùng đưa vào không dùng được. Lời nhắn hiện được cho người dùng. */
public final class TepKhongNhan extends RuntimeException {
    public TepKhongNhan(String loi) { super(loi); }
}
