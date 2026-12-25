package nhipngay.windows;

import com.google.gson.JsonObject;
import com.sun.jna.platform.win32.KnownFolders;
import com.sun.jna.platform.win32.Shell32Util;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Tệp cài đặt người dùng tự tải về: liệt kê, đọc chữ ký số, mở như bấm đúp trong Windows. */
public final class ChayTep {
    private static final Set<String> DUOI = Set.of("exe", "msi", "msix", "msixbundle", "appx", "appxbundle");
    private static final int SO_TEP_MOI_LAN = 20;
    private static final int NHIP_MS = 500;
    private static final String CHU_KY = "$r=@($env:NN_TEP.Split('|') | % { $s=Get-AuthenticodeSignature -LiteralPath $_; [pscustomobject]@{ trangThai=[string]$s.Status;"
            + " hang=$(if ($s.SignerCertificate) { $s.SignerCertificate.GetNameInfo('SimpleName',$false) } else { '' }) } }); ConvertTo-Json -Compress -InputObject $r";

    /** ngay: YYYY-MM-DD, ngày tải về. */
    public record TepCai(String ten, String duong, long kb, String ngay) {}

    /** trangThai: hop-le, khong (không ký), sai (có chữ ký nhưng hỏng hoặc không đáng tin). */
    public record ChuKy(String duong, String trangThai, String hang) {}

    private final HangViec hang;

    public ChayTep(HangViec hang) {
        this.hang = hang;
    }

    public static Path thuMucTaiXuong() {
        return ThuMucNhanh.taiXuong();
    }

    public static List<TepCai> trong(Path thuMuc) throws IOException {
        if (!Files.isDirectory(thuMuc)) return List.of();
        List<TepCai> ra = new ArrayList<>();
        try (Stream<Path> s = Files.list(thuMuc)) {
            for (Path p : s.filter(ChayTep::dungDuoi).filter(Files::isRegularFile).toList()) {
                try {
                    Instant sua = Files.getLastModifiedTime(p).toInstant();
                    ra.add(new TepCai(p.getFileName().toString(), p.toString(), Math.max(1, Files.size(p) >> 10), sua.atZone(ZoneId.systemDefault()).toLocalDate().toString()));
                } catch (IOException e) {
                    // tệp vừa bị xóa hoặc đang tải dở
                }
            }
        }
        ra.sort((a, b) -> b.ngay().compareTo(a.ngay()));
        return ra;
    }

    private static boolean dungDuoi(Path p) {
        String ten = p.getFileName().toString();
        int cham = ten.lastIndexOf('.');
        return cham > 0 && DUOI.contains(ten.substring(cham + 1).toLowerCase());
    }

    /** Đường dẫn từ giao diện: có thể dán kèm ngoặc kép như lệnh "Sao chép dưới dạng đường dẫn" của Windows. */
    static Path kiem(String duong) {
        String s = duong.strip();
        if (s.length() > 1 && s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length() - 1).strip();
        if (!s.matches("(?s)[A-Za-z]:[\\\\/].+")) throw new LoiCaiGo("Hãy dán đường dẫn đầy đủ của tệp trên máy này, ví dụ D:\\Tải xuống\\cai-dat.exe.");
        try {
            Path p = Path.of(s);
            if (!Files.isRegularFile(p)) throw new LoiCaiGo("Không tìm thấy tệp này. Kiểm tra lại đường dẫn.");
            Path that = p.toRealPath();
            if (!dungDuoi(p) || !dungDuoi(that)) throw new LoiCaiGo("Chỉ mở được tệp cài đặt .exe, .msi hoặc .msix.");
            return that;
        } catch (InvalidPathException | IOException e) {
            throw new LoiCaiGo("Đường dẫn này không đọc được.");
        }
    }

    public static List<ChuKy> chuKy(List<String> duong) throws IOException {
        if (duong.isEmpty()) return List.of();
        if (duong.size() > SO_TEP_MOI_LAN) throw new LoiCaiGo("Hỏi chữ ký quá nhiều tệp một lúc.");
        List<Path> tep = duong.stream().map(ChayTep::kiem).toList();
        List<JsonObject> kq = PowerShell.danhSach(CHU_KY, Map.of("NN_TEP", tep.stream().map(Path::toString).collect(Collectors.joining("|"))), 120).stream().map(e -> e.getAsJsonObject()).toList();
        if (kq.size() != duong.size()) throw new IOException("Đọc chữ ký trả về thiếu");
        List<ChuKy> ra = new ArrayList<>();
        for (int i = 0; i < duong.size(); i++) {
            String tt = kq.get(i).get("trangThai").getAsString();
            ra.add(new ChuKy(duong.get(i), tt.equals("Valid") ? "hop-le" : tt.equals("NotSigned") ? "khong" : "sai", kq.get(i).get("hang").getAsString()));
        }
        return ra;
    }

    public HangViec.Viec mo(String duong) {
        Path p = kiem(duong);
        String ten = p.getFileName().toString();
        return hang.them("tep", "f:" + p, ten, t -> chay(p, ten, t));
    }

    private static HangViec.KetQua chay(Path p, String ten, HangViec.TheoDoi t) throws InterruptedException {
        Set<String> truoc = daCai();
        t.bao("Đang mở " + ten + ". Windows có thể hỏi trước khi chạy.", false);
        // không đặt cờ bỏ kiểm nguồn tải: SmartScreen phải được hỏi như khi bấm đúp
        try (ChuongTrinhMo tt = ChuongTrinhMo.mo(kiem(p.toString()).toString(), null, p.getParent().toString())) {
            if (!tt.theoDoiDuoc()) return new HangViec.KetQua("chua-ro", "Đã mở " + ten + ". Làm tiếp trong cửa sổ của Windows.");
            while (tt.conChay()) {
                if (t.daDung()) return new HangViec.KetQua("chua-ro", "Đã thôi chờ. " + ten + " có thể vẫn đang mở.");
                t.bao("Đang chờ " + ten + ". Làm tiếp trong cửa sổ của nó", true);
                Thread.sleep(NHIP_MS);
            }
        } catch (ChuongTrinhMo.DaTuChoi e) {
            return new HangViec.KetQua("huy", "Đã hủy, chưa mở " + ten + ".");
        }
        Set<String> moi = daCai();
        moi.removeAll(truoc);
        return moi.isEmpty()
                ? new HangViec.KetQua("chua-ro", ten + " đã đóng. Chưa thấy ứng dụng mới trong máy; có thể nó chỉ cập nhật bản cũ, hoặc bạn đã hủy.")
                : new HangViec.KetQua("xong", "Đã cài " + String.join(", ", moi) + ".");
    }

    private static Set<String> daCai() {
        return UngDungDaCai.docHet().stream().filter(UngDungDaCai.Khoa::hienRa).map(k -> k.chu("DisplayName")).collect(Collectors.toSet());
    }

    /** Trang của Trình cài đặt ứng dụng (kèm winget) trong Microsoft Store. */
    public static void moStore() {
        try {
            ChuongTrinhMo.mo("ms-windows-store://pdp/?ProductId=9NBLGGH4NNS1", null, null).close();
        } catch (ChuongTrinhMo.DaTuChoi e) {
            throw new LoiCaiGo("Windows không mở Microsoft Store.");
        }
    }
}
