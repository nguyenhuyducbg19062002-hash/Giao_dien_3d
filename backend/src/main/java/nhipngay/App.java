package nhipngay;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import java.awt.Image;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import nhipngay.api.CheDoApi;
import nhipngay.api.CuaSoApi;
import nhipngay.api.CaiDatUngDungApi;
import nhipngay.api.CapNhatApi;
import nhipngay.api.CauHinhApi;
import nhipngay.api.HeThongApi;
import nhipngay.api.HenGioApi;
import nhipngay.api.ManHinhTepApi;
import nhipngay.api.PhuongTienApi;
import nhipngay.api.TaiLenApi;
import nhipngay.api.TepApi;
import nhipngay.api.TerminalApi;
import nhipngay.api.UngDungApi;
import nhipngay.cong.CongNoiBo;
import nhipngay.cuaso.BieuTuongKhay;
import nhipngay.cuaso.NhanChromium;
import nhipngay.cuaso.QuanLyCuaSo;
import nhipngay.hengio.BoHenGio;
import nhipngay.hengio.KhoNhac;
import nhipngay.luutru.Kho;
import nhipngay.luutru.KhoTaiLen;
import nhipngay.windows.AnhSangDem;
import nhipngay.windows.CheDo;
import nhipngay.windows.CuaSoDangMo;
import nhipngay.windows.CuaSoKhac;
import nhipngay.windows.DanhThucMay;
import nhipngay.windows.DoSang;
import nhipngay.windows.HinhNenWindows;
import nhipngay.windows.NghiMay;
import nhipngay.windows.Nguon;
import nhipngay.windows.ThanhTacVu;
import nhipngay.windows.ThuMucNhanh;
import nhipngay.windows.TrangThaiMay;
import nhipngay.windows.TuChay;
import nhipngay.windows.UngDung;

/** Điểm vào: đọc lệnh, nối các phần với nhau. Việc của từng phần nằm trong gói của nó. */
public final class App {
    private final ThuMuc thuMuc = ThuMuc.macDinh();
    private final Kho cauHinh = new Kho(thuMuc.duLieu().resolve("cau-hinh.json"));
    private final CheDo cheDo;
    private final HopLenh hopLenh = new HopLenh(thuMuc.duLieu());
    private final ScheduledExecutorService nhip = luong("nhip");
    private final ScheduledExecutorService nhipCham = luong("nhip-cham");
    private final ManHinhTepApi manHinhTep = new ManHinhTepApi();
    private final UngDung ungDung = new UngDung();
    private final CuaSoDangMo dangMo = new CuaSoDangMo(ungDung);
    private final TrangThaiMay may = new TrangThaiMay();
    private final AnhSangDem anhSangDem = new AnhSangDem(new Kho(thuMuc.duLieu().resolve("tra-lai-mau.json")));
    private QuanLyCuaSo cuaSo;
    private TerminalApi terminal;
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
            app.anhSangDem.traLai();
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
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            cheDo.hienThanhTacVu();
            anhSangDem.traLai();
            if (terminal != null) terminal.close();
        }, "tra-lai-windows"));
        CongNoiBo cong = new CongNoiBo();
        NhanChromium nhan = new NhanChromium(thuMuc.nhanChromium(), thuMuc.boNhoTam().resolve("web"), cong::diaChi, lenh.contains("--kiem-thu") ? 9333 : 0);
        cuaSo = new QuanLyCuaSo(nhan, bieuTuong());
        cauHinh.nghe((k, v) -> cuaSo.baoTatCa("cau-hinh:" + k, v));
        new CauHinhApi(cauHinh).dangKy(cong);
        new CuaSoApi(cuaSo).dangKy(cong);
        new CheDoApi(cheDo, cauHinh, this::doiCheDo, this::thoat).dangKy(cong);
        noiTinhNang(cong);
        BieuTuongKhay.gan(bieuTuong().get(0), cheDo::laNhipNgay, this::doiCheDo, this::thoat);
        if (cauHinh.doc("tuChay").isJsonNull()) cauHinh.ghi("tuChay", new JsonPrimitive(true));
        TuChay.dat(cauHinh.bat("tuChay", true));
        doiCheDo(!cauHinh.bat("giaoDienWindows", false));
        lap(nhip, 400, this::moiNhip);
    }

    private void noiTinhNang(CongNoiBo cong) {
        new UngDungApi(ungDung, dangMo).dangKy(cong);
        new HeThongApi(may, new DoSang(), anhSangDem, new Nguon()).dangKy(cong);
        BoHenGio henGio = new BoHenGio(cauHinh, new Kho(thuMuc.duLieu().resolve("hen-gio.json")), Clock.systemDefaultZone(), cuaSo::hienChuong, cuaSo::hienThongBao);
        new HenGioApi(henGio, new KhoNhac(thuMuc.duLieu().resolve("nhac"))).dangKy(cong);
        new CaiDatUngDungApi(v -> cuaSo.baoToi("cai-ung-dung", "cai-ung-dung", v)).dangKy(cong);
        new TepApi().dangKy(cong);
        manHinhTep.dangKy(cong);
        Path taiLen = thuMuc.duLieu().resolve("tai-len");
        new TaiLenApi(new KhoTaiLen(taiLen)).dangKy(cong);
        cong.datThuMucTaiLen(taiLen);
        new CapNhatApi(Stream.of(ThuMucNhanh.taiXuong(), ThuMucNhanh.manHinh()).filter(Objects::nonNull).toList(), lenh -> new ProcessBuilder(lenh).start()).dangKy(cong);
        terminal = new TerminalApi(cauHinh, v -> cuaSo.baoToi("terminal", "terminal", v));
        terminal.dangKy(cong);
        PhuongTienApi phuongTien = new PhuongTienApi();
        phuongTien.dangKy(cong);
        lap(nhipCham, 1000, () -> phuongTien.soat(v -> cuaSo.baoToi("nhac", "phuong-tien", v)));
        DanhThucMay danhThuc = new DanhThucMay();
        // hẹn giờ chạy cả khi đang dùng giao diện Windows
        lap(nhipCham, 1000, () -> {
            henGio.nhip();
            danhThuc.dat(henGio.keTiep());
            if (henGio.dangReo()) danhThuc.giuThuc();
        });
        lap(nhipCham, 3000, () -> {
            may.soat(v -> cuaSo.baoTatCa("trang-thai-may", v));
            anhSangDem.giu();
            tuHienManHinhCho();
        });
        lap(nhipCham, 0, this::datAnhSangDem);
    }

    private void tuHienManHinhCho() {
        JsonElement c = cauHinh.doc("manHinhCho");
        int phut = c.isJsonObject() && c.getAsJsonObject().has("sauPhut") ? c.getAsJsonObject().get("sauPhut").getAsInt() : 0;
        if (phut <= 0 || !cheDo.laNhipNgay() || NghiMay.giay() < phut * 60L) return;
        // đang xem phim hay chơi game toàn màn hình thì không che
        if (!cuaSo.dangToanManHinh(CuaSoKhac.phuKin())) cuaSo.hienManHinhCho();
    }

    /** Bật lại theo cấu hình, hoặc dọn màu còn sót từ lần app bị tắt nóng. */
    private void datAnhSangDem() {
        if (cauHinh.bat("anhSangDem", false) && cheDo.laNhipNgay()) anhSangDem.dat(true);
        else anhSangDem.traLai();
    }

    private static ScheduledExecutorService luong(String ten) {
        return Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, ten);
            t.setDaemon(true);
            return t;
        });
    }

    /** Lỗi thoát ra khỏi việc sẽ làm lịch dừng hẳn, nên chặn ở đây. ms = 0: chạy một lần. */
    private static void lap(ScheduledExecutorService l, int ms, Runnable viec) {
        Runnable chan = () -> {
            try {
                viec.run();
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        };
        if (ms == 0) l.schedule(chan, 1500, TimeUnit.MILLISECONDS);
        else l.scheduleWithFixedDelay(chan, 1000, ms, TimeUnit.MILLISECONDS);
    }

    private void moiNhip() {
        switch (hopLenh.nhan()) {
            case "tat" -> thoat();
            case "mo" -> doiCheDo(true);
            default -> { }
        }
        cheDo.giu();
        if (!cheDo.laNhipNgay()) return;
        cuaSo.soatManHinh();
        cuaSo.baoCheKin(CuaSoKhac.phuKin());
        dangMo.soat(v -> cuaSo.baoTatCa("dang-mo", v));
        manHinhTep.soatManHinh(v -> cuaSo.baoTatCa("man-hinh-tep", v));
        ungDung.soatUngDung(v -> cuaSo.baoTatCa("ung-dung", v));
    }

    private synchronized void doiCheDo(boolean nhipNgay) {
        cauHinh.ghi("giaoDienWindows", new JsonPrimitive(!nhipNgay));
        if (nhipNgay) {
            cheDo.sangNhipNgay();
            cuaSo.hienGiaoDien();
        } else {
            cuaSo.goGiaoDien();
            cheDo.veWindows();
            anhSangDem.traLai();
        }
        cuaSo.baoTatCa("che-do", JsonNull.INSTANCE);
    }

    private synchronized void thoat() {
        if (dangTat) return;
        dangTat = true;
        cheDo.veWindows();
        anhSangDem.traLai();
        cuaSo.baoTatCa("sap-dong", JsonNull.INSTANCE);
        terminal.close();
        Thread dong = new Thread(cuaSo::tat, "dong-cua-so");
        dong.setDaemon(true);
        dong.start();
        new Thread(() -> {
            try {
                dong.join(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // System.exit chờ AWT dọn xong, mà AWT có thể đang chờ Chromium: hai bên khóa nhau. Việc cần dọn đã làm ở trên.
            Runtime.getRuntime().halt(0);
        }, "thoat").start();
    }

    private static List<Image> bieuTuong() throws IOException {
        List<Image> ra = new ArrayList<>();
        for (int c : new int[] {32, 16, 48, 256}) ra.add(ImageIO.read(App.class.getResource("/bieu-tuong/" + c + ".png")));
        return ra;
    }
}
