package nhipngay.hengio;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import nhipngay.luutru.Kho;

/** Nhạc của người dùng. Tên tệp trên đĩa do app đặt; tên thật chỉ nằm trong danh-sach.json. */
public final class KhoNhac {
    /** Lời nhắn hiện được cho người dùng. */
    public static final class NhacSai extends RuntimeException {
        NhacSai(String loi) { super(loi); }
    }

    static final long TOI_DA = 80L * 1000 * 1000;
    private static final Set<String> DUOI = Set.of("mp3", "wav", "ogg", "m4a", "flac");
    private static final String KHOA = "nhac";
    private final Path thuMuc;
    private final Kho danhSach;
    private final long toiDa;

    public KhoNhac(Path thuMuc) {
        this(thuMuc, TOI_DA);
    }

    KhoNhac(Path thuMuc, long toiDa) {
        this.thuMuc = thuMuc;
        this.toiDa = toiDa;
        danhSach = new Kho(thuMuc.resolve("danh-sach.json"));
        donTepDo();
    }

    public synchronized List<JsonObject> tatCa() {
        return DocJson.cacMuc(danhSach.doc(KHOA)).stream().map(KhoNhac::choGiaoDien).toList();
    }

    public JsonObject them(String tenGoc, InputStream vao) throws IOException {
        String ten = tenGoc == null ? "" : tenGoc.replaceAll("\\p{Cntrl}", " ").strip();
        int cham = ten.lastIndexOf('.');
        String duoi = ten.substring(cham + 1).toLowerCase(Locale.ROOT);
        if (cham < 0 || !DUOI.contains(duoi)) throw new NhacSai("Chỉ nhận nhạc MP3, WAV, OGG, M4A hoặc FLAC");
        String id = "n-" + UUID.randomUUID();
        String tenHien = ten.substring(0, Math.min(cham, 60)).strip();
        JsonObject n = new JsonObject();
        n.addProperty("id", id);
        n.addProperty("ten", tenHien.isEmpty() ? "Nhạc của bạn" : tenHien);
        n.addProperty("tep", id + "." + duoi);
        Files.createDirectories(thuMuc);
        Path tam = thuMuc.resolve(id + ".tam");
        try {
            chep(vao, tam);
            Files.move(tam, thuMuc.resolve(id + "." + duoi));
        } finally {
            Files.deleteIfExists(tam);
        }
        synchronized (this) {
            List<JsonObject> ds = DocJson.cacMuc(danhSach.doc(KHOA));
            ds.add(n);
            danhSach.ghi(KHOA, DocJson.thanhMang(ds));
        }
        return choGiaoDien(n);
    }

    public synchronized void xoa(String id) throws IOException {
        Path p = tep(id);
        List<JsonObject> ds = DocJson.cacMuc(danhSach.doc(KHOA));
        ds.removeIf(x -> DocJson.chu(x, "id", "").equals(id));
        danhSach.ghi(KHOA, DocJson.thanhMang(ds));
        if (p != null) Files.deleteIfExists(p);
    }

    /** null khi không có bản nhạc này. Chỉ tra trong danh sách nên id không trỏ được ra ngoài thư mục. */
    public synchronized Path tep(String id) {
        for (JsonObject x : DocJson.cacMuc(danhSach.doc(KHOA))) {
            if (!DocJson.chu(x, "id", "").equals(id)) continue;
            Path p = thuMuc.resolve(DocJson.chu(x, "tep", ""));
            return Files.isRegularFile(p) ? p : null;
        }
        return null;
    }

    private void chep(InputStream vao, Path tam) throws IOException {
        long n = 0;
        try (OutputStream ra = Files.newOutputStream(tam)) {
            byte[] dem = new byte[1 << 16];
            int k;
            while ((k = vao.read(dem)) > 0) {
                n += k;
                if (n > toiDa) throw new NhacSai("Tệp nhạc quá lớn, tối đa 80 MB");
                ra.write(dem, 0, k);
            }
        }
        if (n == 0) throw new NhacSai("Tệp nhạc này rỗng");
    }

    private void donTepDo() {
        if (!Files.isDirectory(thuMuc)) return;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(thuMuc, "n-*.tam")) {
            for (Path p : ds) Files.deleteIfExists(p);
        } catch (IOException e) {
            System.err.println("Không dọn được tệp nhạc dở: " + e.getMessage());
        }
    }

    private static JsonObject choGiaoDien(JsonObject n) {
        JsonObject o = new JsonObject();
        o.add("id", n.get("id"));
        o.add("ten", n.get("ten"));
        return o;
    }
}
