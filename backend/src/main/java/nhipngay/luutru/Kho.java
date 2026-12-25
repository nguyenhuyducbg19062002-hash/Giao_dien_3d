package nhipngay.luutru;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

/** Một tệp JSON trên đĩa. Mất điện giữa chừng vẫn còn bản mới hoặc bản ngay trước đó. */
public final class Kho {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create();
    private final Path tep;
    private final Path banTruoc;
    private final List<BiConsumer<String, JsonElement>> nguoiNghe = new CopyOnWriteArrayList<>();
    private JsonObject duLieu;

    public Kho(Path tep) {
        this.tep = tep;
        this.banTruoc = tep.resolveSibling(tep.getFileName() + ".truoc");
        this.duLieu = moTep();
    }

    public synchronized JsonObject tatCa() {
        return duLieu.deepCopy();
    }

    public synchronized JsonElement doc(String khoa) {
        JsonElement e = duLieu.get(khoa);
        return e == null ? JsonNull.INSTANCE : e.deepCopy();
    }

    public synchronized boolean bat(String khoa, boolean macDinh) {
        JsonElement e = duLieu.get(khoa);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : macDinh;
    }

    public void ghi(String khoa, JsonElement giaTri) {
        synchronized (this) {
            if (giaTri.equals(duLieu.get(khoa))) return;
            JsonObject moi = duLieu.deepCopy();
            moi.add(khoa, giaTri.deepCopy());
            luu(moi);
            duLieu = moi;
        }
        for (BiConsumer<String, JsonElement> n : nguoiNghe) n.accept(khoa, giaTri);
    }

    public void nghe(BiConsumer<String, JsonElement> n) {
        nguoiNghe.add(n);
    }

    private JsonObject moTep() {
        for (Path p : List.of(tep, banTruoc)) {
            try {
                if (!Files.exists(p)) continue;
                JsonElement e = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8));
                if (e.isJsonObject()) return e.getAsJsonObject();
            } catch (IOException | RuntimeException loi) {
                System.err.println("Không đọc được " + p + ": " + loi.getMessage());
            }
            giuTepHong(p);
        }
        return new JsonObject();
    }

    private static void giuTepHong(Path p) {
        try {
            Files.move(p, p.resolveSibling(p.getFileName() + ".hong"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException loi) {
            System.err.println("Không giữ lại được tệp hỏng " + p + ": " + loi.getMessage());
        }
    }

    private void luu(JsonObject moi) {
        Path tam = tep.resolveSibling(tep.getFileName() + ".tam");
        try {
            Files.createDirectories(tep.toAbsolutePath().getParent());
            try (FileChannel k = FileChannel.open(tam, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer b = ByteBuffer.wrap(GSON.toJson(moi).getBytes(StandardCharsets.UTF_8));
                while (b.hasRemaining()) k.write(b);
                k.force(true);
            }
            if (Files.exists(tep)) Files.copy(tep, banTruoc, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(tam, tep, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tam, tep, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Không lưu được " + tep, e);
        }
    }
}
