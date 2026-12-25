package nhipngay;

import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import nhipngay.api.CheDoApi;
import nhipngay.api.CuaSoApi;
import nhipngay.api.CauHinhApi;
import nhipngay.cong.CongNoiBo;
import nhipngay.cuaso.BieuTuongKhay;
import nhipngay.cuaso.NhanChromium;
import nhipngay.cuaso.QuanLyCuaSo;
import nhipngay.luutru.Kho;
import nhipngay.windows.CheDo;
import nhipngay.windows.CuaSoKhac;
import nhipngay.windows.HinhNenWindows;
import nhipngay.windows.ThanhTacVu;
import nhipngay.windows.TuChay;

/** Điểm vào: đọc lệnh, nối các phần với nhau. Việc của từng phần nằm trong gói của nó. */
public final class App {
    private final ThuMuc thuMuc = ThuMuc.macDinh();
    private final Kho cauHinh = new Kho(thuMuc.duLieu().resolve("cau-hinh.json"));
    private final CheDo cheDo;
    private final HopLenh hopLenh = new HopLenh(thuMuc.duLieu());
    private final ScheduledExecutorService nhip = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "nhip");
        t.setDaemon(true);
        return t;
    });
    private QuanLyCuaSo cuaSo;
    private boolean dangTat;

    private App() {
        Kho traLai = new Kho(thuMuc.duLieu().resolve("tra-lai-windows.json"));
        cheDo = new CheDo(new ThanhTacVu(traLai), new HinhNenWindows(traLai, thuMuc.duLieu().resolve("hinh-nen")));
    }

    public static void main(String[] a) throws Exception {
        List<String> lenh = List.of(a);
        App app = new App();
        if (lenh.contains("--khoi-phuc") || lenh.contains("--go-bo")) {
            app.hopLenh.tatBanDangChay();
            if (lenh.contains("--go-bo")) TuChay.dat(false);
            app.cheDo.veWindows();
            System.exit(0);
        }
        if (lenh.contains("--tat")) System.exit(app.hopLenh.tatBanDangChay() ? 0 : 1);
        if (!app.hopLenh.giuQuyenChay()) {
            app.hopLenh.gui("mo");
            System.exit(0);
        }
        app.chay(lenh);
    }

    private void chay(List<String> lenh) throws Exception {
        Files.createDirectories(thuMuc.boNhoTam());
        if (!lenh.contains("--kiem-thu")) NhatKy.ghiRaTep(thuMuc.duLieu().resolve("nhat-ky.txt"));
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            System.err.println("Lỗi ở luồng " + t.getName());
            e.printStackTrace();
        });
        Runtime.getRuntime().addShutdownHook(new Thread(cheDo::hienThanhTacVu, "tra-lai-windows"));
        CongNoiBo cong = new CongNoiBo();
        NhanChromium nhan = new NhanChromium(thuMuc.nhanChromium(), thuMuc.boNhoTam().resolve("web"), cong::diaChi, lenh.contains("--kiem-thu") ? 9333 : 0);
        cuaSo = new QuanLyCuaSo(nhan, bieuTuong());
        cauHinh.nghe((k, v) -> cuaSo.baoTatCa("cau-hinh:" + k, v));
        new CauHinhApi(cauHinh).dangKy(cong);
        new CuaSoApi(cuaSo).dangKy(cong);
        new CheDoApi(cheDo, cauHinh, this::doiCheDo, this::thoat).dangKy(cong);
        BieuTuongKhay.gan(bieuTuong().get(0), cheDo::laNhipNgay, this::doiCheDo, this::thoat);
        if (cauHinh.doc("tuChay").isJsonNull()) cauHinh.ghi("tuChay", new JsonPrimitive(true));
        TuChay.dat(cauHinh.bat("tuChay", true));
        doiCheDo(!cauHinh.bat("giaoDienWindows", false));
        nhip.scheduleWithFixedDelay(this::moiNhip, 1000, 400, TimeUnit.MILLISECONDS);
    }

    private void moiNhip() {
        try {
            switch (hopLenh.nhan()) {
                case "tat" -> thoat();
                case "mo" -> doiCheDo(true);
                default -> { }
            }
            cheDo.giu();
            if (!cheDo.laNhipNgay()) return;
            cuaSo.soatManHinh();
            cuaSo.baoCheKin(CuaSoKhac.phuKin());
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    private synchronized void doiCheDo(boolean nhipNgay) {
        cauHinh.ghi("giaoDienWindows", new JsonPrimitive(!nhipNgay));
        if (nhipNgay) {
            cheDo.sangNhipNgay();
            cuaSo.hienGiaoDien();
        } else {
            cuaSo.goGiaoDien();
            cheDo.veWindows();
        }
        cuaSo.baoTatCa("che-do", JsonNull.INSTANCE);
    }

    private synchronized void thoat() {
        if (dangTat) return;
        dangTat = true;
        cheDo.veWindows();
        new Thread(() -> {
            cuaSo.tat();
            System.exit(0);
        }, "thoat").start();
    }

    private static List<Image> bieuTuong() throws IOException {
        List<Image> ra = new ArrayList<>();
        for (int c : new int[] {32, 16, 48, 256}) ra.add(ImageIO.read(App.class.getResource("/bieu-tuong/" + c + ".png")));
        return ra;
    }
}
