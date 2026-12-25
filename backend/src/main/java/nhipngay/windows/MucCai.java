package nhipngay.windows;

/**
 * Một ứng dụng đã cài. kb: null là không rõ; ngay: YYYY-MM-DD hoặc null; canhBao: null là gỡ bình thường;
 * khongGo: lý do không gỡ được từ đây, null là gỡ được; thanhPhan: gói Store không có biểu tượng ở menu Start.
 */
public record MucCai(String id, String ten, String hang, String phienBan, Long kb, String ngay, String canhBao, String khongGo, boolean thanhPhan) {}
