package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.jna.platform.win32.User32;
import com.sun.jna.ptr.IntByReference;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.LockSupport;
import nhipngay.windows.ThungRac.KetQuaXoa;
import nhipngay.windows.XemTep.Muc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Dùng Thùng rác thật, nhưng chỉ với tệp vừa tạo và luôn lấy lại. */
class ThungRacTest {
    private final String ma = "nhip-ngay-thử-" + UUID.randomUUID();
    @TempDir Path t;

    private static Muc trongRac(String ten) {
        return ThungRac.xem(50_000).muc().stream().filter(m -> m.ten().equals(ten)).findFirst().orElse(null);
    }

    private static KetQuaXoa layLai(KetQuaXoa x) {
        return ThungRac.layRa(x.daXoa().values().stream().map(Path::of).toList());
    }

    @Test void xoaVaoThungRacRoiLayLaiNguyenVen() throws IOException {
        Path tep = Files.writeString(t.resolve(ma + ".txt"), "nội dung");
        Path thuMuc = Files.createDirectory(t.resolve(ma));
        Files.writeString(thuMuc.resolve("con.txt"), "con");

        KetQuaXoa x = ThungRac.boVao(List.of(tep, thuMuc));
        assertEquals(List.of(), x.loi());
        assertFalse(Files.exists(tep));
        assertFalse(Files.exists(thuMuc));
        Muc m = trongRac(ma + ".txt");
        assertEquals(t.toRealPath(), Path.of(m.goc()).toRealPath());
        assertTrue(Math.abs(m.sua() - System.currentTimeMillis()) < 60_000, "ngày xóa");
        assertEquals(m.duong(), x.daXoa().get(tep.toString()));
        assertTrue(trongRac(ma).thuMuc());

        assertEquals(List.of(), layLai(x).loi());
        assertEquals("nội dung", Files.readString(tep));
        assertEquals("con", Files.readString(thuMuc.resolve("con.txt")));
        assertNull(trongRac(ma + ".txt"));
        assertNull(trongRac(ma));
    }

    @Test void layLaiKhiChoCuDaCoTepKhac() throws IOException {
        Path tep = Files.writeString(t.resolve(ma + ".txt"), "cũ");
        KetQuaXoa x = ThungRac.boVao(List.of(tep));
        Files.writeString(tep, "mới");
        layLai(x);
        assertEquals("mới", Files.readString(tep));
        assertEquals("cũ", Files.readString(t.resolve(ma + " (2).txt")));
    }

    @Test void layLaiKhiThuMucCuDaMat() throws IOException {
        Path cha = Files.createDirectory(t.resolve("cha"));
        Path tep = Files.writeString(cha.resolve(ma + ".txt"), "x");
        KetQuaXoa x = ThungRac.boVao(List.of(tep));
        Files.delete(cha);
        assertEquals(List.of(), layLai(x).loi());
        assertEquals("x", Files.readString(tep));
    }

    @Test void tepLonHonThungRacThiTuChoi() throws IOException {
        Path to = tepThua();
        KetQuaXoa k = ThungRac.boVao(List.of(to));
        assertTrue(Files.exists(to));
        assertTrue(k.loi().get(0).contains("lớn hơn Thùng rác"), k.loi().toString());
    }

    @Test void windowsDinhXoaHanThiBiChanLai() throws IOException {
        Path to = tepThua();
        Thread dong = new Thread(ThungRacTest::dongHopHoiCuaWindows);
        dong.setDaemon(true);
        dong.start();
        KetQuaXoa k = ComShell.chay(() -> ThungRac.xoa(List.of(to), new ArrayList<>()));
        dong.interrupt();
        assertTrue(Files.exists(to), "tệp đã bị xóa hẳn");
        assertEquals(1, k.loi().size());
    }

    /** Bấm hủy thay người dùng khi Windows hỏi "xóa hẳn?". */
    private static void dongHopHoiCuaWindows() {
        User32 w = User32.INSTANCE;
        for (int i = 0; i < 100 && !Thread.currentThread().isInterrupted(); i++) {
            w.EnumWindows((h, x) -> {
                IntByReference chu = new IntByReference();
                w.GetWindowThreadProcessId(h, chu);
                if (chu.getValue() == ProcessHandle.current().pid() && w.IsWindowVisible(h)) w.PostMessage(h, 0x10, null, null);
                return true;
            }, null);
            LockSupport.parkNanos(100_000_000);
        }
    }

    @Test void khongCoCoVaoThungRacThiCanhBaoDung() {
        CanhXoa c = new CanhXoa();
        assertEquals(CanhXoa.DUNG_LAI, new ComShell(c.contro()).goi(11, 0, null));
        assertTrue(c.chanXoaHan);
    }

    /** Từng trả "có" cho mọi loại Windows hỏi, làm hỏng bộ nhớ ngay khi xóa. */
    @Test void canhXoaChiNhanDungLoaiCuaMinh() {
        ComShell c = new ComShell(new CanhXoa().contro());
        assertNull(c.doiLoai(ComShell.MUC));
        assertNotNull(c.doiLoai(new com.sun.jna.platform.win32.Guid.GUID("{04B0F1A7-9490-44BC-96E1-4296A31252E2}")));
    }

    @Test void tepDangMoThiConNguyen() throws Exception {
        Path a = Files.writeString(t.resolve("dang-mo.txt"), "x");
        try (AutoCloseable giu = TaoThu.giuTep(a)) {
            assertEquals(1, ThungRac.boVao(List.of(a)).loi().size());
        }
        assertEquals("x", Files.readString(a));
    }

    @Test void giuDuoiKhiWindowsGiauDuoi() {
        assertEquals("a.txt", ThungRac.tenGoc("a", Path.of("C:\\x\\$R1.txt"), false));
        assertEquals("a.TXT", ThungRac.tenGoc("a.TXT", Path.of("C:\\x\\$R1.txt"), false));
        assertEquals("a.txt", ThungRac.tenGoc("D:\\cũ\\a", Path.of("C:\\x\\$R1.txt"), false));
        assertEquals("a", ThungRac.tenGoc("a", Path.of("C:\\x\\$R1"), true));
    }

    /** Tệp thưa: cỡ 4 TB nhưng gần như không chiếm chỗ. */
    private Path tepThua() throws IOException {
        Path p = t.resolve("thua.bin");
        try (SeekableByteChannel c = Files.newByteChannel(p, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE, StandardOpenOption.SPARSE)) {
            c.position(4L << 40).write(ByteBuffer.wrap(new byte[] {1}));
        }
        return p;
    }
}
