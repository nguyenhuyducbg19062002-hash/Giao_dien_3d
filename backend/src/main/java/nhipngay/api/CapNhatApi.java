package nhipngay.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;

/** Tìm và chạy bộ cài bản mới. Bộ cài tự gọi --tat, xóa bản cũ rồi mở lại app (dong-goi/NhipNgay.iss). */
public final class CapNhatApi {
    private static final Pattern TEN = Pattern.compile("NhipNgay-Setup-(\\d+(?:\\.\\d+){1,3})(?: ?\\(\\d+\\))?\\.exe", Pattern.CASE_INSENSITIVE);

    /** Tách ra để bài kiểm không chạy bộ cài thật. */
    public interface BoChay {
        void chay(List<String> lenh) throws IOException;
    }

    private final List<Path> noiTim;
    private final BoChay chay;

    public CapNhatApi(List<Path> noiTim, BoChay chay) {
        this.noiTim = noiTim;
        this.chay = chay;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET cap-nhat/tim", v -> tim());
        cong.dangKy("POST cap-nhat", v -> cai(v.getAsJsonObject().get("duong").getAsString()));
    }

    JsonArray tim() {
        JsonArray ra = new JsonArray();
        for (Path noi : noiTim) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(noi, "NhipNgay-Setup-*.exe")) {
                for (Path p : ds) if (phienBan(p) != null) ra.add(muc(p));
            } catch (IOException e) {
                System.err.println("Không tìm được bộ cài trong " + noi + ": " + e);
            }
        }
        return ra;
    }

    JsonElement cai(String duong) throws IOException {
        Path p;
        try {
            p = Path.of(duong);
        } catch (InvalidPathException e) {
            throw new YeuCauSai("Đường dẫn không đúng");
        }
        if (!p.isAbsolute() || phienBan(p) == null) throw new YeuCauSai("Đây không phải bộ cài Nhịp Ngày");
        if (!Files.isRegularFile(p)) throw new YeuCauSai("Không thấy tệp này. Tệp có thể đã bị xóa hoặc đổi chỗ");
        chay.chay(List.of(p.toString(), "/SILENT", "/NORESTART"));
        return muc(p);
    }

    private static JsonObject muc(Path p) {
        JsonObject o = new JsonObject();
        o.addProperty("ten", p.getFileName().toString());
        o.addProperty("duong", p.toString());
        o.addProperty("phienBan", phienBan(p));
        return o;
    }

    private static String phienBan(Path p) {
        Matcher m = p.getFileName() == null ? null : TEN.matcher(p.getFileName().toString());
        return m != null && m.matches() ? m.group(1) : null;
    }
}
