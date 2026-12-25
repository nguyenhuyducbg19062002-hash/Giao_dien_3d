package nhipngay.cuaso;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Mở, đặt chỗ và đóng mọi cửa sổ. Mọi hàm công khai gọi được từ luồng bất kỳ. */
public final class QuanLyCuaSo {
    private final NhanChromium nhan;
    private final List<Image> bieuTuong;
    private final List<CuaSoNen> nen = new ArrayList<>();
    private final Map<String, CuaSoNoi> bang = new HashMap<>();
    private final Map<String, CuaSoUngDung> ungDung = new HashMap<>();
    private final Map<String, Rectangle> choCu = new HashMap<>();
    private final Map<String, JsonElement> thamSoDau = new java.util.concurrent.ConcurrentHashMap<>();
    private final ManHinhCho cho;
    private ThanhNoi thanh;
    private Color mau = new Color(0xffffff);
    private boolean toi;
    private String dauManHinh = "";

    public QuanLyCuaSo(NhanChromium nhan, List<Image> bieuTuong) {
        this.nhan = nhan;
        this.bieuTuong = bieuTuong;
        cho = new ManHinhCho(nhan);
    }

    public void hienGiaoDien() {
        EventQueue.invokeLater(() -> {
            if (!nen.isEmpty()) return;
            dauManHinh = dauManHinh();
            GraphicsDevice chinh = manHinhChinh();
            for (GraphicsDevice d : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) nen.add(new CuaSoNen(nhan, d, d.equals(chinh)));
            thanh = new ThanhNoi(nhan, chinh);
        });
    }

    public void goGiaoDien() {
        EventQueue.invokeLater(this::go);
    }

    private void go() {
        if (thanh != null) thanh.dong();
        thanh = null;
        nen.forEach(CuaSoNen::dong);
        nen.clear();
        bang.values().forEach(CuaSoNoi::anNeuLaBang);
    }

    /** Cắm hoặc rút màn hình, đổi độ phân giải: dựng lại cho khớp. */
    public void soatManHinh() {
        EventQueue.invokeLater(() -> {
            if (nen.isEmpty() || dauManHinh().equals(dauManHinh)) return;
            go();
            hienGiaoDien();
        });
    }

    public void datThanh(BoCucThanh b) {
        EventQueue.invokeLater(() -> {
            if (thanh != null) thanh.dat(b);
        });
    }

    public void mo(String ten, JsonElement thamSo) {
        Trang t = Trang.TAT_CA.get(ten);
        if (t == null) throw new IllegalArgumentException("Không có cửa sổ " + ten);
        thamSoDau.put(ten, thamSo);
        EventQueue.invokeLater(() -> {
            if (t.loai() == Trang.Loai.UNG_DUNG) moUngDung(ten, t, thamSo);
            else moBang(ten, t, thamSo);
        });
    }

    private void moUngDung(String ten, Trang t, JsonElement thamSo) {
        CuaSoUngDung c = ungDung.get(ten);
        if (c != null) {
            c.raTruoc();
            nhan.bao(c.trinhDuyet, "mo", thamSo);
            return;
        }
        bang.values().forEach(CuaSoNoi::anNeuLaBang);
        ungDung.put(ten, new CuaSoUngDung(nhan, ten, t.ten(), bieuTuong, choCu.getOrDefault(ten, giuaManHinh(t)), mau, toi, r -> {
            if (r != null) choCu.put(ten, r);
            dong(ten);
        }));
    }

    private void moBang(String ten, Trang t, JsonElement thamSo) {
        CuaSoNoi c = bang.computeIfAbsent(ten, k -> new CuaSoNoi(nhan, k, true, true));
        if (c.dangHien() || c.vuaTuAn()) {
            c.an();
            return;
        }
        bang.values().forEach(CuaSoNoi::anNeuLaBang);
        Rectangle m = manHinhChinh().getDefaultConfiguration().getBounds();
        c.dat(t.loai() == Trang.Loai.TOAN_MAN_HINH || thanh == null ? m : thanh.choBang(ten, t.rong(), t.cao()));
        c.hien();
        c.bao("mo", thamSo);
    }

    public void dong(String ten) {
        EventQueue.invokeLater(() -> {
            if (ten.equals("cho")) cho.dong();
            CuaSoUngDung u = ungDung.remove(ten);
            if (u != null) u.dong();
            CuaSoNoi b = bang.get(ten);
            if (b != null) b.an();
        });
    }

    /** Trang vừa tải xong hỏi lại tham số mở đầu; chỉ trả một lần. */
    public JsonElement layThamSo(String ten) {
        JsonElement e = thamSoDau.remove(ten);
        return e == null ? JsonNull.INSTANCE : e;
    }

    public void sanSang(int so) {
        nhan.sanSang(so);
    }

    public void hienManHinhCho() {
        EventQueue.invokeLater(cho::hien);
    }

    /** Chuông báo thức: giữa màn hình chính, trên mọi thứ, không tự ẩn khi bấm ra ngoài. */
    public void hienChuong(JsonElement duLieu) {
        thamSoDau.put("chuong", duLieu);
        EventQueue.invokeLater(() -> {
            cho.dong();
            Rectangle m = manHinhChinh().getDefaultConfiguration().getBounds();
            hienNoi("chuong", new Rectangle(m.x + (m.width - 460) / 2, m.y + (m.height - 440) / 2, 460, 440), true, duLieu);
        });
    }

    /** Thông báo ở góc trên phải, không giành bàn phím. Trang tự gọi đóng khi hết thông báo. */
    public void hienThongBao(JsonElement duLieu) {
        thamSoDau.put("thong-bao", duLieu);
        EventQueue.invokeLater(() -> {
            Rectangle m = manHinhChinh().getDefaultConfiguration().getBounds();
            hienNoi("thong-bao", new Rectangle(m.x + m.width - 400, m.y + BoCucThanh.CAO_THANH_TREN + 6, 400, 460), false, duLieu);
        });
    }

    private void hienNoi(String ten, Rectangle cho, boolean nhanPhim, JsonElement duLieu) {
        CuaSoNoi c = bang.computeIfAbsent(ten, k -> new CuaSoNoi(nhan, k, nhanPhim, false));
        c.dat(cho);
        if (!c.dangHien()) c.hien();
        c.bao("mo", duLieu);
    }

    public void doiMau(int rgb, boolean toi) {
        EventQueue.invokeLater(() -> {
            mau = new Color(rgb);
            this.toi = toi;
            ungDung.values().forEach(u -> u.toMau(mau, toi));
        });
    }

    public void baoTatCa(String viec, JsonElement d) {
        nhan.bao(viec, d == null ? JsonNull.INSTANCE : d);
    }

    /** Chỉ gửi tới một cửa sổ ứng dụng, bỏ qua khi nó đang đóng. */
    public void baoToi(String ten, String viec, JsonElement d) {
        EventQueue.invokeLater(() -> {
            CuaSoUngDung c = ungDung.get(ten);
            if (c != null) nhan.bao(c.trinhDuyet, viec, d);
        });
    }

    /** Có ứng dụng phủ kín màn hình nào thì lớp nền màn hình đó nghỉ vẽ. */
    public void baoCheKin(java.util.function.Predicate<Rectangle> biChe) {
        EventQueue.invokeLater(() -> nen.forEach(n -> n.baoChe(biChe.test(CuaSoNen.diemAnh(n.manHinh)))));
    }

    public boolean dangToanManHinh(java.util.function.Predicate<Rectangle> phuKin) {
        for (GraphicsDevice d : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) if (phuKin.test(CuaSoNen.diemAnh(d))) return true;
        return false;
    }

    private Rectangle giuaManHinh(Trang t) {
        Rectangle m = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int lech = 26 * ungDung.size();
        int w = Math.min(t.rong(), m.width - 40);
        int h = Math.min(t.cao(), m.height - 40);
        return new Rectangle(m.x + (m.width - w) / 2 + lech, m.y + (m.height - h) / 2 + lech / 2, w, h);
    }

    static GraphicsDevice manHinhChinh() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    }

    private static String dauManHinh() {
        StringBuilder s = new StringBuilder();
        for (GraphicsDevice d : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) s.append(d.getIDstring()).append(CuaSoNen.diemAnh(d)).append(d.getDefaultConfiguration().getDefaultTransform().getScaleX());
        return s.toString();
    }

    public void tat() {
        try {
            EventQueue.invokeAndWait(() -> {
                go();
                for (Window w : Window.getWindows()) w.setVisible(false);
            });
        } catch (Exception e) {
            System.err.println("Đóng cửa sổ: " + e);
        }
        nhan.tat();
    }
}
