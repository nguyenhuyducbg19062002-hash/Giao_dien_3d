package nhipngay.cong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class GiuKetNoiTest {
    @Test
    void haiLenhDocLienTiepDungChungMotKetNoi() throws Exception {
        try (CongNoiBo cong = new CongNoiBo(); Socket s = new Socket("127.0.0.1", cong.cong())) {
            s.setSoTimeout(5000);
            for (int i = 0; i < 3; i++) {
                assertTrue(hoi(s, cong.cong()).startsWith("HTTP/1.1 404"), "lần " + i);
                Thread.sleep(50);
            }
        }
    }

    private static String hoi(Socket s, int cong) throws Exception {
        OutputStream ra = s.getOutputStream();
        ra.write(("GET /khong-co HTTP/1.1\r\nHost: 127.0.0.1:" + cong + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        InputStream vao = s.getInputStream();
        StringBuilder b = new StringBuilder();
        int k;
        while (b.indexOf("\r\n\r\n") < 0 && (k = vao.read()) >= 0) b.append((char) k);
        assertEquals(-1, b.toString().toLowerCase().indexOf("connection: close"));
        return b.toString();
    }
}
