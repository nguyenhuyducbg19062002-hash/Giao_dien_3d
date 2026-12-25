package nhipngay.cuaso;

import java.util.Map;

/** Danh sách cửa sổ mở được. Tên khoá trùng tên trang ở frontend/src/trang/index.js. */
record Trang(String ten, Loai loai, int rong, int cao) {
    enum Loai { UNG_DUNG, BANG, TOAN_MAN_HINH }

    static final Map<String, Trang> TAT_CA = Map.ofEntries(
            Map.entry("lich", new Trang("Lịch", Loai.UNG_DUNG, 1440, 860)),
            Map.entry("giao-dien", new Trang("Giao diện", Loai.UNG_DUNG, 1240, 800)),
            Map.entry("tep", new Trang("Tệp", Loai.UNG_DUNG, 1240, 780)),
            Map.entry("cai-dat", new Trang("Cài đặt", Loai.UNG_DUNG, 1080, 760)),
            Map.entry("bao-thuc", new Trang("Báo thức", Loai.UNG_DUNG, 900, 700)),
            Map.entry("nhac", new Trang("Spotify", Loai.UNG_DUNG, 460, 640)),
            Map.entry("terminal", new Trang("Terminal", Loai.UNG_DUNG, 900, 560)),
            Map.entry("cai-ung-dung", new Trang("Cài và gỡ ứng dụng", Loai.UNG_DUNG, 980, 680)),
            Map.entry("menu", new Trang("Menu", Loai.BANG, 460, 700)),
            Map.entry("khay", new Trang("Nút nhanh", Loai.BANG, 430, 760)),
            Map.entry("bang-thong-bao", new Trang("Thông báo", Loai.BANG, 400, 640)),
            Map.entry("chia", new Trang("Bộ ứng dụng", Loai.BANG, 460, 640)),
            Map.entry("kho", new Trang("Tất cả ứng dụng", Loai.TOAN_MAN_HINH, 0, 0)));
}
