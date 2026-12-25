package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.luutru.Kho;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Chạy PowerShell thật. Đặt biến môi trường PWSH_KIEM để kiểm với pwsh. */
class TerminalApiTest {
    @TempDir Path tam;
    private final LinkedBlockingQueue<JsonObject> tin = new LinkedBlockingQueue<>();
    private TerminalApi t;

    private record KetQua(String ra, String loi, JsonObject cuoi) {
        int ma() { return cuoi.get("xong").getAsInt(); }
    }

    @BeforeEach void mo() throws Exception {
        Path duAn = Files.createDirectories(tam.resolve("Dự án ' & một"));
        Kho kho = new Kho(tam.resolve("cau-hinh.json"));
        JsonObject o = new JsonObject();
        o.add("thuMuc", new JsonPrimitive(duAn.toString()));
        kho.ghi("terminal", o);
        String pwsh = System.getenv("PWSH_KIEM");
        t = new TerminalApi(kho, e -> tin.add(e.getAsJsonObject()), pwsh == null ? PhienPowerShell.timExe() : Path.of(pwsh));
    }

    @AfterEach void dong() throws Exception {
        t.close();
        Thread.sleep(300);
    }

    private KetQua chay(String lenh) throws Exception {
        long id = t.chay(lenh, true).get("id").getAsLong();
        return choXong(id);
    }

    private KetQua choXong(long id) throws Exception {
        StringBuilder ra = new StringBuilder();
        StringBuilder loi = new StringBuilder();
        while (true) {
            JsonObject o = tin.poll(40, TimeUnit.SECONDS);
            assertNotNull(o, "chờ quá lâu, đã có: " + ra + loi);
            assertEquals(id, o.get("id").getAsLong());
            if (o.has("xong")) return new KetQua(ra.toString().replace("\r", ""), loi.toString().replace("\r", ""), o);
            (o.has("loi") ? loi : ra).append(o.get("chu").getAsString());
        }
    }

    private String choChu(String can) throws Exception {
        StringBuilder s = new StringBuilder();
        while (!s.toString().contains(can)) {
            JsonObject o = tin.poll(40, TimeUnit.SECONDS);
            assertNotNull(o, "không thấy " + can + " trong: " + s);
            assertTrue(o.has("chu"), "lệnh xong trước khi thấy " + can + ": " + s);
            s.append(o.get("chu").getAsString());
        }
        return s.toString();
    }

    @Test void giuThuMucBienVaTiengViet() throws Exception {
        KetQua k = chay("$tên = 'Phở bò Huế'; New-Item -ItemType Directory nhánh | Out-Null; cd nhánh; $tên");
        assertEquals("Phở bò Huế\n", k.ra());
        assertEquals("", k.loi());
        assertEquals(0, k.ma());
        assertTrue(k.cuoi().get("thuMuc").getAsString().endsWith("Dự án ' & một\\nhánh"), k.cuoi().toString());
        assertEquals("Phở bò Huế!\n", chay("function chao { \"$tên!\" }; chao").ra());
        assertEquals("Phở bò Huế!\n", chay("chao").ra());
    }

    @Test void chuongTrinhNgoaiVaMaThoat() throws Exception {
        KetQua k = chay("cmd /c \"echo Xin chào& echo hỏng 1>&2& exit 3\"");
        assertEquals("Xin chào\n", k.ra());
        assertEquals("hỏng", k.loi().trim());
        assertEquals(3, k.ma());
        assertEquals(0, chay("'ổn'").ma());
        assertEquals(0, chay("cmd /c \"echo chỉ báo 1>&2\"").ma());
    }

    @Test void loiPowerShellHienOKhungLoi() throws Exception {
        for (String lenh : new String[] {"Get-Item khong-co-tep-nay", "lenh-khong-co", "if (", "throw 'tự báo lỗi'", "Write-Error 'tự báo lỗi'", "mkdir a; New-Item a/b; Remove-Item a -Confirm"}) {
            KetQua k = chay(lenh);
            if (!lenh.startsWith("mkdir")) assertEquals("", k.ra(), lenh);
            assertFalse(k.loi().isBlank(), lenh);
            assertFalse(k.loi().contains("CLIXML") || k.loi().contains("EndInvoke"), k.loi());
            assertEquals(1, k.ma(), lenh);
        }
        assertEquals("còn sống\n", chay("'còn sống'").ra());
    }

    @Test void chuVeDanChuKhongDoiXong() throws Exception {
        long id = t.chay("'một'; Start-Sleep 2; 'hai'", true).get("id").getAsLong();
        choChu("một");
        assertTrue(t.trangThai().get("dangChay").getAsBoolean());
        assertThrows(YeuCauSai.class, () -> t.chay("'chen'", true));
        assertEquals("hai\n", choXong(id).ra());
        assertFalse(t.trangThai().get("dangChay").getAsBoolean());
    }

    @Test void dungLenhCaTienTrinhConVaLenhSauDauCham() throws Exception {
        long id = t.chay("$giữ = 7; cmd /c \"echo bat dau& ping -n 60 127.0.0.1 >nul\"; New-Item sau.txt", true).get("id").getAsLong();
        choChu("bat dau");
        long truoc = System.nanoTime();
        t.dung();
        KetQua k = choXong(id);
        assertTrue(System.nanoTime() - truoc < 4_000_000_000L, "dừng quá lâu");
        assertTrue(k.cuoi().get("daDung").getAsBoolean());
        assertFalse(k.cuoi().has("dongPhien"));
        Thread.sleep(400);
        assertEquals("7 False\n", chay("\"$giữ $(Test-Path sau.txt)\"").ra());
    }

    @Test void dungLenhCuaChinhPowerShell() throws Exception {
        long id = t.chay("'chạy'; while ($true) { Start-Sleep -Milliseconds 50 }", true).get("id").getAsLong();
        choChu("chạy");
        t.dung();
        assertEquals("", choXong(id).loi());
        assertEquals("tiếp\n", chay("'tiếp'").ra());
    }

    @Test void traLoiChuongTrinhDangHoi() throws Exception {
        long id = t.chay("$x = Read-Host 'Tên bạn'; \"Chào $x\"", true).get("id").getAsLong();
        choChu("Tên bạn");
        t.nhap("Hoa Đỗ");
        assertTrue(choXong(id).ra().contains("Chào Hoa Đỗ"));
    }

    @Test void dungKhiDangHoiVanGiuPhien() throws Exception {
        chay("$a = 9");
        long id = t.chay("$x = Read-Host 'Tên'; 'không được chạy'", true).get("id").getAsLong();
        choChu("Tên");
        t.dung();
        KetQua k = choXong(id);
        assertFalse(k.cuoi().has("dongPhien"));
        assertFalse(k.ra().contains("không được chạy"));
        assertEquals("9\n", chay("$a").ra());
    }

    @Test void lenhKhongChiuDungThiDongPhien() throws Exception {
        long id = t.chay("'ngủ'; [Threading.Thread]::Sleep(60000)", true).get("id").getAsLong();
        choChu("ngủ");
        t.dung();
        assertTrue(choXong(id).cuoi().get("dongPhien").getAsBoolean());
        assertEquals("lại\n", chay("'lại'").ra());
    }

    @Test void chuTraLoiThuaKhongThanhLenh() throws Exception {
        long id = t.chay("'chờ'; Start-Sleep 1", true).get("id").getAsLong();
        choChu("chờ");
        t.nhap("New-Item la.txt");
        choXong(id);
        assertEquals("False\n", chay("Test-Path la.txt").ra());
    }

    @Test void phienChetThiLenhSauMoPhienMoi() throws Exception {
        chay("$a = 5; exit 3");
        assertEquals("5\n", chay("$a").ra());
        KetQua k = chay("Stop-Process -Id $PID");
        assertTrue(k.cuoi().get("dongPhien").getAsBoolean());
        assertEquals("mới\n", chay("'mới'").ra());
    }

    @Test void inRatNhieuVanDuVaDungThuTu() throws Exception {
        String[] d = chay("1..20000 | % { \"dong $_\" }").ra().split("\n");
        assertEquals(20000, d.length);
        assertEquals("dong 20000", d[19999]);
    }

    @Test void dongLaDonHetTienTrinh() throws Exception {
        t.chay("'pid=' + $PID; ping -n 60 127.0.0.1", true);
        String s = choChu("127.0.0.1");
        long pid = Long.parseLong(s.substring(s.indexOf("pid=") + 4).split("\\s")[0]);
        ProcessHandle vo = ProcessHandle.of(pid).orElseThrow();
        var con = vo.descendants().toList();
        assertTrue(con.stream().anyMatch(c -> c.info().command().orElse("").toLowerCase().endsWith("ping.exe")));
        t.close();
        Thread.sleep(700);
        assertFalse(vo.isAlive());
        assertTrue(con.stream().noneMatch(ProcessHandle::isAlive));
    }

    @Test void lenhMatDuLieuThiHoiLaiVaChuaChay() throws Exception {
        JsonObject o = t.chay("rm x.txt", false);
        assertTrue(o.has("hoiLai"));
        assertFalse(o.has("id"));
        assertFalse(t.trangThai().get("dangChay").getAsBoolean());
        assertThrows(YeuCauSai.class, () -> t.chay("  ", false));
    }
}
