package nhipngay.windows;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/** Một lần winget cài hoặc cập nhật: đoán đang tải hay đang cài, dừng được tới lúc tải xong. */
final class ChayWinget {
    /** Dòng "Downloading https://..."; dòng điều khoản cũng có địa chỉ nhưng đứng sau dấu hai chấm. */
    private static final Pattern DANG_TAI = Pattern.compile("[^:：\\s]\\s+https?://\\S+$");

    enum Buoc { CHUAN_BI, TAI, CAI }

    private final String ten;
    private final String nguon;
    private final boolean capNhat;
    private final HangViec.TheoDoi t;
    private final TamWinget tam;
    private volatile Buoc buoc = Buoc.CHUAN_BI;

    ChayWinget(String ten, String ma, String nguon, boolean capNhat, HangViec.TheoDoi t) {
        this.ten = ten;
        this.nguon = nguon;
        this.capNhat = capNhat;
        this.t = t;
        tam = new TamWinget(TamWinget.macDinh(), ma);
    }

    HangViec.KetQua chay(List<String> lenh) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(lenh).redirectErrorStream(true).start();
        p.getOutputStream().close();
        CompletableFuture<Void> doc = CompletableFuture.runAsync(() -> doc(p));
        while (!p.waitFor(300, TimeUnit.MILLISECONDS)) {
            // từ khi trình cài của hãng chạy thì để nó chạy hết: dừng giữa chừng làm hỏng ứng dụng
            Buoc b = coTrinhCai(p) ? Buoc.CAI : buoc;
            boolean dungDuoc = b == Buoc.TAI || b == Buoc.CHUAN_BI && nguon.equals("winget");
            if (t.daDung() && dungDuoc) {
                p.destroyForcibly().waitFor();
                tam.xoaDo();
                return new HangViec.KetQua("huy", "Đã dừng, chưa " + (capNhat ? "cập nhật " : "cài ") + ten + ".");
            }
            t.bao(chu(b), dungDuoc);
        }
        doc.join();
        return LoiWinget.ketQua(p.exitValue(), ten, capNhat);
    }

    private String chu(Buoc b) {
        return switch (b) {
            case CHUAN_BI -> nguon.equals("msstore") ? "Đang cài " + ten + " từ Microsoft Store" : "Đang tìm bản phù hợp của " + ten;
            case TAI -> "Đang tải " + ten;
            case CAI -> "Đang cài " + ten + ". Windows có thể hỏi quyền quản trị.";
        };
    }

    private void doc(Process p) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            for (String d; (d = r.readLine()) != null; ) buoc = tiep(buoc, d);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Sau dòng tải, dòng chữ kế tiếp (đã kiểm mã tệp) nghĩa là tải xong. */
    static Buoc tiep(Buoc b, String dong) {
        if (DANG_TAI.matcher(dong.strip()).find()) return Buoc.TAI;
        return b == Buoc.TAI && dong.codePoints().anyMatch(Character::isLetter) && !dong.matches(".*\\d\\s*([KMG]?B|%).*") ? Buoc.CAI : b;
    }

    /** conhost là cửa sổ dòng lệnh ẩn của chính winget, không phải trình cài. */
    private static boolean coTrinhCai(Process p) {
        return p.descendants().anyMatch(c -> !c.info().command().orElse("").toLowerCase().endsWith("conhost.exe"));
    }
}
