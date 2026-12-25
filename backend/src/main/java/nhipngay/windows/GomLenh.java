package nhipngay.windows;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Kéo thanh trượt sinh nhiều lệnh hơn thiết bị kịp nhận: đang ghi thì chỉ giữ giá trị mới nhất. */
final class GomLenh<T> {
    private final Executor luong;
    private final Consumer<T> ghi;
    private T cho;
    private CompletableFuture<Void> hen;

    GomLenh(Executor luong, Consumer<T> ghi) {
        this.luong = luong;
        this.ghi = ghi;
    }

    /** Xong khi giá trị này, hoặc giá trị mới hơn thay cho nó, đã ghi. */
    synchronized CompletableFuture<Void> dat(T giaTri) {
        cho = giaTri;
        if (hen != null) return hen;
        CompletableFuture<Void> xong = new CompletableFuture<>();
        hen = xong;
        luong.execute(this::ghiMotLan);
        return xong;
    }

    private void ghiMotLan() {
        T giaTri;
        CompletableFuture<Void> xong;
        synchronized (this) {
            giaTri = cho;
            xong = hen;
            hen = null;
        }
        try {
            ghi.accept(giaTri);
            xong.complete(null);
        } catch (Throwable e) {
            xong.completeExceptionally(e);
        }
    }
}
