package nhipngay.windows;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Chạy lệnh PowerShell cố định. Dữ liệu chỉ đi qua biến môi trường, không bao giờ ghép vào lệnh. */
final class PowerShell {
    private static final String DAU_BOM = String.valueOf((char) 0xFEFF);

    private PowerShell() {}

    /** Lệnh không được chứa ngoặc kép. */
    static ChayLenh.KetQua chay(String lenh, Map<String, String> bien, int giay) throws IOException {
        if (lenh.indexOf('"') >= 0) throw new IllegalArgumentException("Lệnh PowerShell có ngoặc kép");
        ProcessBuilder b = new ProcessBuilder(List.of(DongLenh.heThong("WindowsPowerShell\\v1.0\\powershell.exe"), "-NoProfile", "-NonInteractive", "-Command",
                "$ProgressPreference='SilentlyContinue'; [Console]::OutputEncoding=[Text.Encoding]::UTF8; " + lenh));
        // đường dẫn mô-đun của PowerShell 7 làm bản 5.1 nạp nhầm mô-đun Appx
        b.environment().remove("PSModulePath");
        b.environment().putAll(bien);
        return ChayLenh.chay(b, giay);
    }

    static List<JsonElement> danhSach(String lenh, Map<String, String> bien, int giay) throws IOException {
        ChayLenh.KetQua k = chay(lenh, bien, giay);
        try {
            if (JsonParser.parseString(k.chu().replace(DAU_BOM, "").strip()) instanceof JsonArray a) {
                List<JsonElement> ra = new ArrayList<>();
                a.forEach(ra::add);
                return ra;
            }
        } catch (JsonParseException e) {
            throw new IOException("PowerShell trả về không đúng (mã " + k.ma() + "): " + k.chu(), e);
        }
        throw new IOException("PowerShell không trả về danh sách (mã " + k.ma() + "): " + k.chu());
    }
}
