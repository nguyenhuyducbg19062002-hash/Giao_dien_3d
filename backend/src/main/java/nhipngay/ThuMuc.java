package nhipngay;

import java.nio.file.Path;

/** Dữ liệu của người dùng tách khỏi bộ nhớ tạm: cài bản mới chỉ xóa phần tạm. */
record ThuMuc(Path duLieu, Path boNhoTam, Path nhanChromium) {
    static ThuMuc macDinh() {
        String rieng = System.getProperty("nhipngay.thu-muc");
        Path duLieu = rieng != null ? Path.of(rieng) : Path.of(System.getenv("APPDATA"), "NhipNgay");
        Path tam = rieng != null ? Path.of(rieng, "tam") : Path.of(System.getenv("LOCALAPPDATA"), "NhipNgay", "tam");
        String nhan = System.getProperty("nhipngay.nhan");
        return new ThuMuc(duLieu, tam, nhan != null ? Path.of(nhan) : tam.resolve("jcef"));
    }
}
