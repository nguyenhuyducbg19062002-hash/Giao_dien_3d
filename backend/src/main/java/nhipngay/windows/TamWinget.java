package nhipngay.windows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Thư mục winget tải tệp cài về. Windows cấp sẵn đủ chỗ ngay khi bắt đầu tải nên cỡ tệp ở đây không cho biết đã tải bao nhiêu. */
final class TamWinget {
    private final Path goc;
    private final String dau;
    private final Set<Path> coTruoc;

    TamWinget(Path goc, String maGoi) {
        this.goc = goc;
        dau = maGoi.toLowerCase() + ".";
        coTruoc = Set.copyOf(thuMuc());
    }

    static Path macDinh() {
        return Path.of(System.getProperty("java.io.tmpdir"), "WinGet");
    }

    private List<Path> thuMuc() {
        if (!Files.isDirectory(goc)) return List.of();
        try (Stream<Path> s = Files.list(goc)) {
            return s.filter(p -> p.getFileName().toString().toLowerCase().startsWith(dau)).collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    /** Dừng giữa chừng thì bỏ tệp tải dở, chỉ trong thư mục mà lần chạy này tạo ra. */
    void xoaDo() {
        for (Path d : thuMuc()) {
            if (coTruoc.contains(d)) continue;
            for (Path p : tep(d)) p.toFile().delete();
            d.toFile().delete();
        }
    }

    private static List<Path> tep(Path d) {
        try (Stream<Path> s = Files.walk(d)) {
            return s.filter(p -> !p.equals(d)).sorted(Comparator.reverseOrder()).toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
