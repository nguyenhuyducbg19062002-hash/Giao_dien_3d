package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import nhipngay.luutru.Kho;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

/** Chạm vào máy thật rồi trả lại như cũ. Chỉ chạy khi gọi: mvnw test -Dthu-that=co -Dtest=ThuThatTest */
@EnabledIfSystemProperty(named = "thu-that", matches = "co")
class ThuThatTest {
    @Test void docTrangThai() {
        TrangThaiMay t = new TrangThaiMay();
        for (int i = 0; i < 5; i++) {
            long luc = System.nanoTime();
            System.out.println(t.doc() + " " + (System.nanoTime() - luc) / 1_000_000 + " ms");
        }
        int[] so = {0};
        t.soat(v -> so[0]++);
        t.soat(v -> so[0]++);
        assertEquals(1, so[0]);
    }

    @Test void amLuongTong() {
        AmLuong.Muc cu = AmLuong.doc();
        int thu = cu.muc() >= 2 ? cu.muc() - 2 : cu.muc() + 2;
        try {
            AmLuong.datMuc(thu);
            assertEquals(thu, AmLuong.doc().muc());
            AmLuong.datTatTieng(!cu.tatTieng());
            assertEquals(!cu.tatTieng(), AmLuong.doc().tatTieng());
        } finally {
            AmLuong.datMuc(cu.muc());
            AmLuong.datTatTieng(cu.tatTieng());
        }
        System.out.println("âm lượng " + cu + " -> " + thu + " -> " + AmLuong.doc());
        assertEquals(cu, AmLuong.doc());
    }

    @Test void amLuongTungUngDung() {
        List<AmLuongUngDung.Phien> cu = AmLuongUngDung.ds();
        System.out.println(cu);
        AmLuongUngDung.Phien p = cu.get(0);
        int thu = p.muc() >= 2 ? p.muc() - 2 : p.muc() + 2;
        try {
            AmLuongUngDung.datMuc(p.id(), thu);
            assertEquals(thu, AmLuongUngDung.ds().get(0).muc());
        } finally {
            AmLuongUngDung.datMuc(p.id(), p.muc());
            AmLuongUngDung.datTatTieng(p.id(), p.tatTieng());
        }
        assertEquals(cu, AmLuongUngDung.ds());
        assertThrows(LoiWindows.class, () -> AmLuongUngDung.datMuc("khong-co", 5));
    }

    @Test void doSangTungManHinh() {
        DoSang d = new DoSang();
        List<DoSang.ManHinh> cu = d.ds();
        System.out.println("trước " + cu);
        for (DoSang.ManHinh m : cu) {
            int thu = m.muc() >= 2 ? m.muc() - 2 : m.muc() + 2;
            try {
                long luc = System.nanoTime();
                d.dat(m.id(), thu);
                System.out.println("ghi " + m.ten() + " mất " + (System.nanoTime() - luc) / 1_000_000 + " ms");
                int giua = muc(d, m.id(), thu);
                System.out.println("giữa " + m.ten() + " " + giua);
                assertEquals(thu, giua);
            } finally {
                d.dat(m.id(), m.muc());
            }
            assertEquals(m.muc(), muc(d, m.id(), m.muc()));
        }
        System.out.println("sau " + d.ds());
    }

    /** Màn hình cần chút thời gian mới báo lại mức vừa nhận. */
    private static int muc(DoSang d, String id, int mong) {
        int nay = -1;
        for (int i = 0; i < 10 && nay != mong; i++) {
            nay = d.ds().stream().filter(x -> x.id().equals(id)).findFirst().orElseThrow().muc();
            if (nay != mong) ngu(200);
        }
        return nay;
    }

    @Test void anhSangDemTraLaiDungBangCu(@TempDir Path tam) {
        Kho kho = new Kho(tam.resolve("tra-lai.json"));
        AnhSangDem a = new AnhSangDem(kho);
        try {
            a.dat(true);
            String goc = kho.doc("bangMau").toString();
            assertTrue(goc.length() > 1000);
            // app chết khi đang bật: bản mới không được lấy bảng vàng làm bảng gốc
            AnhSangDem moi = new AnhSangDem(kho);
            moi.dat(true);
            assertEquals(goc, kho.doc("bangMau").toString());
            moi.traLai();
            assertTrue(kho.doc("bangMau").isJsonNull());
            moi.dat(true);
            assertEquals(goc, kho.doc("bangMau").toString(), "bảng đọc lại sau khi trả phải đúng bảng ban đầu");
        } finally {
            a.traLai();
        }
    }

    @Test void danhSachChayNgam() {
        long luc = System.nanoTime();
        List<ChayNgam.UngDung> ds = ChayNgam.ds();
        System.out.println("chạy ngầm mất " + (System.nanoTime() - luc) / 1_000_000 + " ms");
        ds.forEach(System.out::println);
        assertTrue(ds.stream().anyMatch(u -> u.id().equals("nhip-ngay") && u.heThong()));
        assertThrows(LoiWindows.class, () -> ChayNgam.tat("windows"));
        assertThrows(LoiWindows.class, () -> ChayNgam.tat("nhip-ngay"));
    }

    @Test void tatDungTienTrinhTuMo(@TempDir Path tam) throws Exception {
        Path exe = tam.resolve("nhipngay-thu.exe");
        Files.copy(Path.of(System.getenv("SystemRoot"), "System32", "ping.exe"), exe);
        // qua cmd rồi cmd thoát, để tiến trình thử không phải con cháu của bài kiểm
        new ProcessBuilder("cmd", "/c", "start", "/b", "", exe.toString(), "-n", "60", "127.0.0.1").redirectOutput(ProcessBuilder.Redirect.DISCARD).start().waitFor(5, TimeUnit.SECONDS);
        ngu(500);
        ChayNgam.UngDung u = ChayNgam.ds().stream().filter(x -> x.id().equals("nhipngay-thu.exe")).findFirst().orElseThrow();
        System.out.println(u);
        assertFalse(u.heThong());
        ChayNgam.tat(u.id());
        assertTrue(ChayNgam.ds().stream().noneMatch(x -> x.id().equals("nhipngay-thu.exe")));
        ngu(300);
    }

    @Test void docKieuNguMaKhongNgu() {
        System.out.println(new MayThat().kieuNgu());
    }

    private static void ngu(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
