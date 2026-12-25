package nhipngay.api;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import nhipngay.windows.TienTrinhCon;
import nhipngay.windows.TinHieu;

/** Một tiến trình PowerShell sống qua nhiều lệnh. Nửa bên kia là resources/terminal/phien.ps1. */
final class PhienPowerShell implements AutoCloseable {
    interface Nghe {
        void chu(String chu, boolean loi);

        void xong(int ma, String thuMuc);

        /** Tiến trình đã tắt, vì lệnh exit hoặc bị dọn. */
        void dong(int ma);
    }

    private static final int RONG = 100;
    private static final int GOM_MS = 40;
    private static final int CHO_MO_GIAY = 30;
    private final String ma = UUID.randomUUID().toString().replace("-", "");
    private final TinHieu tinHieu = new TinHieu();
    private final HangDauRa hang = new HangDauRa();
    private final CompletableFuture<Void> sanSang = new CompletableFuture<>();
    private final Nghe nghe;
    private final Process may;
    private Set<Long> coTruocLenh = Set.of();

    PhienPowerShell(Path exe, String thuMuc, Nghe nghe) throws IOException {
        this.nghe = nghe;
        try {
            // RemoteSigned chỉ cho phiên này: máy mới cài chặn cả npm vì nó là tệp .ps1.
            // NonInteractive: câu hỏi có/không của PowerShell thành lỗi thấy được, thay vì chờ ở cửa sổ ẩn
            may = new ProcessBuilder(exe.toString(), "-NoLogo", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "RemoteSigned", "-OutputFormat", "Text", "-Command", "-").start();
            CompletableFuture<Void> ra = doc(may.getInputStream(), false);
            CompletableFuture<Void> loi = doc(may.getErrorStream(), true);
            luong("terminal-bao", this::baoDan);
            may.onExit().thenRun(() -> {
                // ứng dụng mở từ terminal có thể còn giữ đường ra nên không chờ mãi
                CompletableFuture.allOf(ra, loi).completeOnTimeout(null, 1, TimeUnit.SECONDS).join();
                hang.dong();
                tinHieu.close();
            });
            viet("Invoke-Expression ([Text.Encoding]::UTF8.GetString([Convert]::FromBase64String('" + b64(kichBan(thuMuc)) + "')))");
        } catch (IOException | RuntimeException e) {
            tinHieu.close();
            throw e;
        }
    }

    /** pwsh (PowerShell 7) nếu máy có, không thì bản có sẵn trong Windows. */
    static Path timExe() {
        for (String t : (System.getenv("PATH") + ";" + System.getenv("ProgramFiles") + "\\PowerShell\\7").split(";")) {
            if (t.isBlank()) continue;
            try {
                Path p = Path.of(t.replace("\"", "").trim(), "pwsh.exe");
                if (Files.isRegularFile(p)) return p;
            } catch (java.nio.file.InvalidPathException e) {
                continue;
            }
        }
        return Path.of(System.getenv("SystemRoot"), "System32", "WindowsPowerShell", "v1.0", "powershell.exe");
    }

    void chay(String lenh) throws IOException {
        sanSang.orTimeout(CHO_MO_GIAY, TimeUnit.SECONDS).join();
        coTruocLenh = new HashSet<>(TienTrinhCon.trongDongLenh(may.toHandle()).stream().map(ProcessHandle::pid).toList());
        viet(ma + " " + b64(lenh));
    }

    /** Trả lời chương trình đang hỏi. */
    void nhap(String chu) throws IOException {
        viet(chu);
    }

    /** Dừng lệnh đang chạy, phiên vẫn sống. Báo PowerShell trước rồi mới tắt con, để lệnh sau dấu ; không kịp chạy. */
    void dung() {
        List<ProcessHandle> con = conMoi();
        tinHieu.bat();
        con.forEach(ProcessHandle::destroyForcibly);
        CompletableFuture.delayedExecutor(300, TimeUnit.MILLISECONDS).execute(() -> {
            conMoi().forEach(ProcessHandle::destroyForcibly);
            try {
                viet(""); // lệnh đang chờ người dùng gõ (Read-Host) chỉ dừng được khi có một dòng tới
            } catch (IOException e) {
                System.err.println("Phiên terminal đã đóng trước khi dừng xong");
            }
        });
    }

    private List<ProcessHandle> conMoi() {
        return TienTrinhCon.trongDongLenh(may.toHandle()).stream().filter(c -> !coTruocLenh.contains(c.pid())).toList();
    }

    @Override
    public void close() {
        List<ProcessHandle> con = TienTrinhCon.trongDongLenh(may.toHandle());
        may.destroyForcibly();
        con.forEach(ProcessHandle::destroyForcibly);
    }

    long pid() {
        return may.pid();
    }

    private synchronized void viet(String dong) throws IOException {
        OutputStream o = may.getOutputStream();
        o.write((dong + "\r\n").getBytes(StandardCharsets.UTF_8));
        o.flush();
    }

    private String kichBan(String thuMuc) throws IOException {
        try (InputStream in = PhienPowerShell.class.getResourceAsStream("/terminal/phien.ps1")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("__MA__", ma).replace("__SU_KIEN__", tinHieu.ten()).replace("__APP__", "" + ProcessHandle.current().pid())
                    .replace("__THU_MUC__", b64(thuMuc)).replace("__RONG__", "" + RONG);
        }
    }

    /** Dấu hết lệnh đi trên cả hai đường, thấy đủ hai mới là đọc hết. */
    private final java.util.concurrent.atomic.AtomicInteger daThay = new java.util.concurrent.atomic.AtomicInteger();

    private void thayHet(String s) {
        if (daThay.incrementAndGet() % 2 == 0) hang.het(s);
    }

    private CompletableFuture<Void> doc(InputStream in, boolean loi) {
        CompletableFuture<Void> xong = new CompletableFuture<>();
        luong(loi ? "terminal-loi" : "terminal-ra", () -> {
            TachDauRa tach = new TachDauRa(ma, s -> hang.them(s, loi), this::thayHet);
            char[] c = new char[8192];
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                for (int n; (n = r.read(c)) >= 0; ) tach.nhan(new String(c, 0, n));
            } catch (IOException e) {
                // đường ra đóng khi tiến trình bị tắt
            } finally {
                xong.complete(null);
            }
        });
        return xong;
    }

    private void baoDan() {
        for (List<HangDauRa.Muc> l; !(l = hang.lay()).isEmpty(); ) {
            for (HangDauRa.Muc m : l) {
                if (m.het() == null) nghe.chu(m.chu(), m.loi());
                else if (!sanSang.isDone()) sanSang.complete(null);
                else {
                    String[] p = m.het().split(" ", 2);
                    nghe.xong(Integer.parseInt(p[0]), new String(Base64.getDecoder().decode(p[1]), StandardCharsets.UTF_8));
                }
            }
            try {
                Thread.sleep(GOM_MS);
            } catch (InterruptedException e) {
                break;
            }
        }
        int so = may.onExit().join().exitValue();
        sanSang.completeExceptionally(new IllegalStateException("PowerShell tắt với mã " + so));
        nghe.dong(so);
    }

    private static void luong(String ten, Runnable viec) {
        Thread t = new Thread(viec, ten);
        t.setDaemon(true);
        t.start();
    }

    private static String b64(String s) {
        return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
}
