package nhipngay.windows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Phần đầu của tệp văn bản để xem nhanh. */
public final class DocChu {
    public record Chu(String chu, boolean catBot) {}

    private DocChu() {}

    public static Chu dau(Path p, int byteToiDa) throws IOException {
        byte[] b;
        try (InputStream in = Files.newInputStream(p)) {
            b = in.readNBytes(byteToiDa + 1);
        }
        boolean cat = b.length > byteToiDa;
        return new Chu(giaiMa(b, Math.min(b.length, byteToiDa), cat), cat);
    }

    static String giaiMa(byte[] b, int dai, boolean cat) {
        if (dai >= 2 && b[0] == (byte) 0xFF && b[1] == (byte) 0xFE) return new String(b, 2, dai - 2, StandardCharsets.UTF_16LE);
        if (dai >= 2 && b[0] == (byte) 0xFE && b[1] == (byte) 0xFF) return new String(b, 2, dai - 2, StandardCharsets.UTF_16BE);
        int dau = dai >= 3 && b[0] == (byte) 0xEF && b[1] == (byte) 0xBB && b[2] == (byte) 0xBF ? 3 : 0;
        // cắt giữa một chữ có dấu thì bỏ phần thừa ở cuối
        int cuoi = dai;
        if (cat) {
            while (cuoi > dau && (b[cuoi - 1] & 0xC0) == 0x80) cuoi--;
            if (cuoi > dau && (b[cuoi - 1] & 0x80) != 0) cuoi--;
        }
        CharsetDecoder d = StandardCharsets.UTF_8.newDecoder();
        try {
            return d.decode(ByteBuffer.wrap(b, dau, cuoi - dau)).toString();
        } catch (CharacterCodingException e) {
            return new String(b, 0, dai, Charset.forName("windows-1258"));
        }
    }
}
