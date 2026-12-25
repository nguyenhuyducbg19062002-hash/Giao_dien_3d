package nhipngay.luutru;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Kho giao diện người dùng tải lên. Nhận vào thư mục .tam, đủ và đúng mới đổi tên sang thư mục thật. */
public final class KhoTaiLen {
    /** tep: tệp ảnh hoặc video; tepVao: trang mở đầu của gói web; anhMau: ảnh để làm hình thu nhỏ cho gói web. */
    public record Muc(String id, String ten, String kieu, String tep, String tepVao, boolean dong, String anhMau) { }

    private static final int NHIEU_NHAT_MOT_GOI = 30;
    private static final String THU_NHO = "thu-nho.jpg";
    private static final long THU_NHO_TOI_DA = 8 << 20;

    private final Path goc;
    private final Path tam;
    private final long toiDaByte;
    private final int toiDaTep;
    private final Map<String, GoiTam> dangNhan = new ConcurrentHashMap<>();
    private final SecureRandom ngau = new SecureRandom();

    public KhoTaiLen(Path goc) {
        this(goc, 2L << 30, 5000);
    }

    KhoTaiLen(Path goc, long toiDaByte, int toiDaTep) {
        this.goc = goc.toAbsolutePath().normalize();
        this.toiDaByte = toiDaByte;
        this.toiDaTep = toiDaTep;
        tam = this.goc.resolve(".tam");
        GoiTam.xoaCay(tam);
    }

    public String moi(String ten) throws IOException {
        GoiTam g = tao(ten);
        dangNhan.put(g.id, g);
        return g.id;
    }

    /** Thêm một tệp vào gói đang nhận, hoặc hình thu nhỏ vào giao diện đã xong. */
    public void ghi(String id, String ten, InputStream vao) throws IOException {
        GoiTam g = dangNhan.get(id);
        if (g == null) {
            ghiThuNho(id, ten, vao);
            return;
        }
        try {
            g.ghi(ten, vao);
        } catch (IOException | RuntimeException e) {
            dangNhan.remove(id);
            g.don();
            throw e;
        }
    }

    public List<Muc> xong(String id) throws IOException {
        GoiTam g = dangNhan.remove(id);
        if (g == null) throw daHuy();
        return dua(g, k -> { });
    }

    public List<Muc> nhanZip(String ten, InputStream vao) throws IOException {
        return dua(tao(ten), g -> {
            Path zip = tam.resolve(g.id + ".zip");
            try {
                GoiTam.chep(vao, zip, toiDaByte);
                NguonGoi.tuZip(zip, g);
            } finally {
                Files.deleteIfExists(zip);
            }
        });
    }

    public List<Muc> tuMay(String duong) throws IOException {
        Path p = NguonGoi.tuDuong(duong);
        String ten = String.valueOf(p.getFileName());
        return dua(tao(ten), g -> {
            String duoi = DuongGoi.duoi(ten);
            if (Files.isDirectory(p)) NguonGoi.tuThuMuc(p, g);
            else if (duoi.equals("zip")) NguonGoi.tuZip(p, g);
            else if (PhanLoaiGoi.ANH.contains(duoi) || PhanLoaiGoi.VIDEO.contains(duoi) || PhanLoaiGoi.WEB.contains(duoi)) {
                try (InputStream in = Files.newInputStream(p)) {
                    g.ghi(ten, in);
                }
            } else throw khongDung();
        });
    }

    public void xoa(String id) {
        kiemId(id);
        GoiTam g = dangNhan.remove(id);
        if (g != null) g.don();
        else GoiTam.xoaCay(goc.resolve(id));
    }

    @FunctionalInterface
    private interface DoVao {
        void chay(GoiTam g) throws IOException;
    }

    private List<Muc> dua(GoiTam g, DoVao doVao) throws IOException {
        List<Muc> ra = new ArrayList<>();
        try {
            doVao.chay(g);
            List<String> tep = PhanLoaiGoi.tatCa(g.thuMuc);
            String trang = PhanLoaiGoi.trangDau(tep);
            if (trang != null) {
                String anh = PhanLoaiGoi.anhMau(g.thuMuc, tep);
                PhanLoaiGoi.ganKichBan(g.thuMuc.resolve(trang));
                Files.move(g.thuMuc, goc.resolve(g.id));
                ra.add(new Muc(g.id, g.ten, "web", null, trang, false, anh));
                return ra;
            }
            List<String> hinh = PhanLoaiGoi.hinhVaPhim(tep);
            if (hinh.isEmpty()) throw khongDung();
            for (String h : hinh.subList(0, Math.min(hinh.size(), NHIEU_NHAT_MOT_GOI))) ra.add(tachRieng(g.thuMuc.resolve(h), h));
            return ra;
        } catch (IOException | RuntimeException e) {
            ra.forEach(m -> GoiTam.xoaCay(goc.resolve(m.id())));
            throw e;
        } finally {
            g.don();
        }
    }

    /** Mỗi ảnh hoặc video là một giao diện riêng, tên tệp đổi thành goc.(đuôi cũ) để đường dẫn luôn gọn. */
    private Muc tachRieng(Path tep, String ten) throws IOException {
        String duoi = DuongGoi.duoi(ten);
        String moi = "goc." + duoi;
        boolean video = PhanLoaiGoi.VIDEO.contains(duoi);
        boolean dong = !video && PhanLoaiGoi.anhDong(tep);
        GoiTam rieng = tao(ten);
        try {
            Files.move(tep, rieng.thuMuc.resolve(moi));
            Files.move(rieng.thuMuc, goc.resolve(rieng.id));
        } finally {
            rieng.don();
        }
        return new Muc(rieng.id, DuongGoi.ten(ten), video ? "video" : "anh", moi, null, dong, null);
    }

    private void ghiThuNho(String id, String ten, InputStream vao) throws IOException {
        kiemId(id);
        Path thuMuc = goc.resolve(id);
        if (!THU_NHO.equals(ten) || !Files.isDirectory(thuMuc)) throw daHuy();
        Path dangGhi = Files.createDirectories(tam).resolve(id + "-" + THU_NHO);
        try {
            GoiTam.chep(vao, dangGhi, THU_NHO_TOI_DA);
            Files.move(dangGhi, thuMuc.resolve(THU_NHO), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(dangGhi);
        }
    }

    private GoiTam tao(String ten) throws IOException {
        String id = "u" + Long.toString(System.currentTimeMillis(), 36) + Long.toString(ngau.nextLong() >>> 24, 36);
        return new GoiTam(id, ten, tam.resolve(id), toiDaByte, toiDaTep);
    }

    private static void kiemId(String id) {
        if (id == null || !id.matches("u[0-9a-z]{8,24}")) throw new TepKhongNhan("Không có giao diện này");
    }

    private static TepKhongNhan daHuy() {
        return new TepKhongNhan("Lần tải lên này đã bị hủy, hãy thử lại");
    }

    private static TepKhongNhan khongDung() {
        return new TepKhongNhan("Tệp này chưa dùng được. Hãy thử PNG, JPG, WebP, GIF, MP4, WebM hoặc gói .zip có tệp index.html.");
    }
}
