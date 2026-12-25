package nhipngay;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Giữ cấu trúc code: gói nào được dùng gói nào, và không tệp nào phình quá to. */
class CauTrucTest {
    private static final Path GOC = Path.of("src/main/java/nhipngay");
    private static final int DONG_TOI_DA = 250;
    private static final Map<String, Set<String>> DUOC_DUNG = Map.of(
            "luutru", Set.of(),
            "cong", Set.of(),
            "windows", Set.of("luutru"),
            "cuaso", Set.of("windows"),
            "hengio", Set.of("luutru"),
            "api", Set.of("luutru", "cong", "windows", "cuaso", "hengio"));

    @Test void goiChiDungGoiDuocPhep() throws IOException {
        List<String> loi = new ArrayList<>();
        for (Path p : tepJava()) {
            String goi = GOC.relativize(p).getParent() == null ? null : GOC.relativize(p).getName(0).toString();
            if (goi == null) continue;
            if (!DUOC_DUNG.containsKey(goi)) loi.add("gói mới chưa khai báo: " + goi);
            Matcher m = Pattern.compile("import (?:static )?nhipngay\\.([a-z]+)\\.").matcher(Files.readString(p));
            while (m.find())
                if (!m.group(1).equals(goi) && !DUOC_DUNG.getOrDefault(goi, Set.of()).contains(m.group(1))) loi.add(p + " dùng " + m.group(1));
        }
        assertEquals(List.of(), loi);
    }

    @Test void chiGoiWindowsVaCuaSoGoiApiWindows() throws IOException {
        List<String> loi = new ArrayList<>();
        for (Path p : tepJava())
            if (Files.readString(p).contains("import com.sun.jna") && !p.startsWith(GOC.resolve("windows")) && !p.startsWith(GOC.resolve("cuaso"))) loi.add(p.toString());
        assertEquals(List.of(), loi);
    }

    @Test void tepKhongQuaDai() throws IOException {
        List<String> loi = new ArrayList<>();
        for (Path p : tepJava()) {
            int n = Files.readAllLines(p).size();
            if (n > DONG_TOI_DA) loi.add(p + ": " + n + " dòng, tách nhỏ ra");
        }
        assertEquals(List.of(), loi);
    }

    private static List<Path> tepJava() throws IOException {
        try (Stream<Path> s = Files.walk(GOC)) {
            return s.filter(p -> p.toString().endsWith(".java")).toList();
        }
    }
}
