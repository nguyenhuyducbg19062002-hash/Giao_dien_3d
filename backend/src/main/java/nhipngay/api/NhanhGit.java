package nhipngay.api;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/** Nhánh git của một thư mục, đọc thẳng tệp HEAD để không phải chạy git sau mỗi lệnh. */
final class NhanhGit {
    private static final String NHANH = "ref: refs/heads/";

    private NhanhGit() {}

    /** null: thư mục không nằm trong kho git nào. */
    static String cua(String thuMuc) {
        try {
            for (Path p = Path.of(thuMuc).toAbsolutePath(); p != null; p = p.getParent()) {
                Path git = p.resolve(".git");
                if (Files.isRegularFile(git)) git = p.resolve(Files.readString(git).replaceFirst("^gitdir:", "").trim());
                if (!Files.isRegularFile(git.resolve("HEAD"))) continue;
                String dau = Files.readString(git.resolve("HEAD")).trim();
                return dau.startsWith(NHANH) ? dau.substring(NHANH.length()) : dau.substring(0, Math.min(7, dau.length()));
            }
        } catch (IOException | InvalidPathException e) {
            return null;
        }
        return null;
    }
}
