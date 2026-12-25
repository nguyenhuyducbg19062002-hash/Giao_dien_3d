package nhipngay.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.luutru.Kho;

/** Terminal: một phiên PowerShell, mỗi lúc một lệnh, chữ in ra báo dần sang giao diện. */
public final class TerminalApi implements AutoCloseable {
    private static final int LENH_DAI_NHAT = 20_000;
    private static final int CHO_DUNG_GIAY = 5;
    private final Kho cauHinh;
    private final Consumer<JsonElement> bao;
    private final Path exe;
    private PhienPowerShell phien;
    private String thuMuc;
    private long id;
    /** null: đang rảnh. */
    private String dangChay;
    private boolean daDung;

    /** bao: gửi tin 'terminal' sang giao diện. */
    public TerminalApi(Kho cauHinh, Consumer<JsonElement> bao) {
        this(cauHinh, bao, PhienPowerShell.timExe());
    }

    TerminalApi(Kho cauHinh, Consumer<JsonElement> bao, Path exe) {
        this.cauHinh = cauHinh;
        this.bao = bao;
        this.exe = exe;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET terminal", v -> trangThai());
        cong.dangKy("POST terminal/chay", v -> {
            JsonObject o = v.getAsJsonObject();
            return chay(o.get("lenh").getAsString(), o.has("dongY") && o.get("dongY").getAsBoolean());
        });
        cong.dangKy("POST terminal/nhap", v -> {
            nhap(v.getAsJsonObject().get("chu").getAsString());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST terminal/dung", v -> {
            dung();
            return JsonNull.INSTANCE;
        });
    }

    synchronized JsonObject trangThai() {
        if (thuMuc == null) thuMuc = thuMucDau();
        JsonObject o = noi();
        o.addProperty("dangChay", dangChay != null);
        if (dangChay != null) {
            o.addProperty("id", id);
            o.addProperty("lenh", dangChay);
        }
        return o;
    }

    /** Trả {id}, hoặc {hoiLai} khi lệnh có thể làm mất dữ liệu mà người dùng chưa đồng ý. */
    JsonObject chay(String lenh, boolean dongY) {
        if (lenh.isBlank()) throw new YeuCauSai("Chưa có lệnh để chạy");
        if (lenh.length() > LENH_DAI_NHAT) throw new YeuCauSai("Lệnh quá dài");
        JsonObject o = new JsonObject();
        String lyDo = dongY ? null : LenhNguyHiem.lyDo(lenh);
        if (lyDo != null) {
            o.addProperty("hoiLai", lyDo);
            return o;
        }
        PhienPowerShell p;
        synchronized (this) {
            if (dangChay != null) throw new YeuCauSai("Lệnh trước chưa xong. Chờ hoặc bấm Dừng.");
            if (thuMuc == null) thuMuc = thuMucDau();
            if (phien == null) phien = moPhien();
            p = phien;
            dangChay = lenh;
            daDung = false;
            o.addProperty("id", ++id);
        }
        try {
            p.chay(lenh);
        } catch (IOException | RuntimeException e) {
            p.close();
            throw khongMoDuoc(e);
        }
        return o;
    }

    private PhienPowerShell moPhien() {
        try {
            return new PhienPowerShell(exe, thuMuc, new NghePhien());
        } catch (IOException | RuntimeException e) {
            throw khongMoDuoc(e);
        }
    }

    private static YeuCauSai khongMoDuoc(Exception e) {
        System.err.println("Không mở được PowerShell: " + e);
        return new YeuCauSai("Không mở được PowerShell. Hãy thử lại.");
    }

    synchronized void nhap(String chu) throws IOException {
        if (dangChay == null || chu.length() > LENH_DAI_NHAT) throw new YeuCauSai("Không có chương trình nào đang chờ trả lời");
        phien.nhap(chu);
    }

    synchronized void dung() {
        if (dangChay == null) return;
        daDung = true;
        long lan = id;
        PhienPowerShell p = phien;
        p.dung();
        CompletableFuture.delayedExecutor(CHO_DUNG_GIAY, TimeUnit.SECONDS).execute(() -> tatNeuKet(lan, p));
    }

    private synchronized void tatNeuKet(long lan, PhienPowerShell p) {
        if (dangChay != null && id == lan && phien == p) p.close();
    }

    /** Gọi khi app tắt. */
    @Override
    public synchronized void close() {
        if (phien != null) phien.close();
        phien = null;
    }

    private JsonObject noi() {
        JsonObject o = new JsonObject();
        o.addProperty("thuMuc", thuMuc);
        o.addProperty("nhanh", NhanhGit.cua(thuMuc));
        return o;
    }

    private String thuMucDau() {
        JsonElement t = cauHinh.doc("terminal");
        JsonElement d = t.isJsonObject() ? t.getAsJsonObject().get("thuMuc") : null;
        try {
            if (d != null && d.isJsonPrimitive() && Files.isDirectory(Path.of(d.getAsString()))) return d.getAsString();
        } catch (InvalidPathException e) {
            System.err.println("Thư mục terminal không đúng: " + e.getMessage());
        }
        return System.getProperty("user.home");
    }

    private final class NghePhien implements PhienPowerShell.Nghe {
        @Override public void chu(String chu, boolean loi) {
            JsonObject o = new JsonObject();
            synchronized (TerminalApi.this) {
                o.addProperty("id", id);
            }
            o.addProperty("chu", chu);
            if (loi) o.addProperty("loi", true);
            bao.accept(o);
        }

        @Override public void xong(int ma, String noiMoi) {
            het(ma, noiMoi, false);
        }

        @Override public void dong(int ma) {
            het(ma, null, true);
        }

        private void het(int ma, String noiMoi, boolean dongPhien) {
            JsonObject o;
            synchronized (TerminalApi.this) {
                if (noiMoi != null) thuMuc = noiMoi;
                if (dongPhien) phien = null;
                if (dangChay == null) return;
                dangChay = null;
                o = noi();
                o.addProperty("id", id);
                o.addProperty("xong", ma);
                if (daDung) o.addProperty("daDung", true);
                if (dongPhien) o.addProperty("dongPhien", true);
            }
            bao.accept(o);
        }
    }
}
