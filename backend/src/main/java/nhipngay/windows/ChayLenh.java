package nhipngay.windows;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Chạy chương trình dòng lệnh tới khi xong hoặc hết giờ, đọc đầu ra UTF-8. */
final class ChayLenh {
    record KetQua(int ma, String chu) {}

    private ChayLenh() {}

    static KetQua chay(ProcessBuilder b, int giay) throws IOException {
        Process p = b.redirectErrorStream(true).start();
        p.getOutputStream().close();
        CompletableFuture<String> chu = CompletableFuture.supplyAsync(() -> {
            try {
                return new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        try {
            if (!p.waitFor(giay, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                throw new LoiCaiGo("Windows trả lời quá lâu. Hãy thử lại.");
            }
        } catch (InterruptedException e) {
            p.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new IOException(e);
        }
        return new KetQua(p.exitValue(), chu.join());
    }
}
