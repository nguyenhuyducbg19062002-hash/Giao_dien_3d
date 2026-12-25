package nhipngay.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.cong.Tep;
import nhipngay.windows.AnhNho;
import nhipngay.windows.DocChu;
import nhipngay.windows.DuongAnToan;
import nhipngay.windows.GanDay;
import nhipngay.windows.LoiTep;
import nhipngay.windows.MoTep;
import nhipngay.windows.SuaTep;
import nhipngay.windows.ThuMucNhanh;
import nhipngay.windows.ThungRac;
import nhipngay.windows.ThungRac.KetQuaXoa;
import nhipngay.windows.ViecChep;
import nhipngay.windows.XemTep;
import nhipngay.windows.XemTep.KetQua;

/** Tệp thật trên máy. Không có lệnh nào ở đây xóa hẳn tệp. */
public final class TepApi {
    private static final String RAC = "rac";
    private static final int XEM_TOI_DA = 20_000;
    private static final int TIM_TOI_DA = 500;
    private static final long TIM_MILI = 5_000;
    private static final int CHU_TOI_DA = 256 << 10;
    private static final long CHO_XONG_NGAY = 600;
    private static final Gson GSON = new Gson();

    private final AnhNho anhNho = new AnhNho(48L << 20);
    private final Map<String, ViecChep> viec = new ConcurrentHashMap<>();
    private final AtomicLong soViec = new AtomicLong();
    private final ExecutorService luong = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "chep-tep");
        t.setDaemon(true);
        return t;
    });

    @FunctionalInterface
    private interface Viec<V> {
        Object chay(V vao) throws Exception;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET tep/goc", v -> lam(v, x -> ThuMucNhanh.tatCa()));
        cong.dangKy("GET tep/gan-day", v -> lam(v, x -> GanDay.tatCa(30)));
        post(cong, "tep/xem", this::xem);
        post(cong, "tep/tim", o -> XemTep.tim(DuongAnToan.thuMuc(chu(o, "duong")), chu(o, "chu"), TIM_TOI_DA, TIM_MILI));
        post(cong, "tep/thong-tin", o -> new KetQua(XemTep.thongTin(duongChuaKiem(o, "duong")), false));
        post(cong, "tep/mo", this::mo);
        post(cong, "tep/hien-trong-explorer", o -> {
            if (RAC.equals(chu(o, "duong"))) MoTep.moThungRac();
            else MoTep.hienTrongExplorer(DuongAnToan.dangCo(chu(o, "duong")));
            return null;
        });
        post(cong, "tep/xoa", o -> ketQua(ThungRac.boVao(duongDangCo(o, "duong"))));
        post(cong, "tep/khoi-phuc", o -> ketQua(ThungRac.layRa(duongChuaKiem(o, "duong"))));
        post(cong, "tep/doi-ten", o -> Map.of("duong", SuaTep.doiTen(DuongAnToan.dangCo(chu(o, "duong")), chu(o, "ten")).toString()));
        post(cong, "tep/thu-muc-moi", o -> Map.of("duong", SuaTep.thuMucMoi(DuongAnToan.thuMuc(chu(o, "duong")), chu(o, "ten")).toString()));
        post(cong, "tep/chep", o -> chep(o, false));
        post(cong, "tep/chuyen", o -> chep(o, true));
        post(cong, "tep/viec/huy", o -> {
            tim(chu(o, "id")).huy();
            return null;
        });
        cong.dangKyDoc("tep/viec", t -> lam(t, x -> trangThai(tim(x.get("id")))));
        cong.dangKyDoc("tep/chu", t -> lam(t, x -> docChu(tepThuong(x))));
        cong.dangKyTep("tep/noi-dung", t -> tep(t, this::noiDung));
        cong.dangKyTep("tep/anh-nho", t -> tep(t, this::anhNho));
    }

    private Object xem(JsonObject o) {
        if (RAC.equals(chu(o, "duong"))) return new ThuMucMo(RAC, null, ThungRac.xem(XEM_TOI_DA));
        Path p = DuongAnToan.thuMuc(chu(o, "duong"));
        return new ThuMucMo(p.toString(), p.getParent() == null ? null : p.getParent().toString(), XemTep.thuMuc(p, XEM_TOI_DA));
    }

    private Object mo(JsonObject o) {
        Path p = DuongAnToan.dangCo(chu(o, "duong"));
        boolean dongY = o.has("xacNhan") && o.get("xacNhan").getAsBoolean();
        boolean quanTri = o.has("quanTri") && o.get("quanTri").getAsBoolean();
        if (!dongY && (quanTri || MoTep.canHoi(p))) return Map.of("canXacNhan", true);
        MoTep.mo(p, quanTri);
        return null;
    }

    private Object chep(JsonObject o, boolean chuyen) throws InterruptedException {
        ViecChep v = new ViecChep("v" + soViec.incrementAndGet(), duongDangCo(o, "tu"), DuongAnToan.thuMuc(chu(o, "den")), chuyen);
        viec.put(v.trangThai().id(), v);
        luong.execute(v);
        v.cho(CHO_XONG_NGAY);
        return trangThai(v);
    }

    private ViecChep tim(String id) {
        ViecChep v = id == null ? null : viec.get(id);
        if (v == null) throw new YeuCauSai("Việc này đã xong.");
        return v;
    }

    /** Báo kết thúc một lần rồi quên việc đó. */
    private ViecChep.TrangThai trangThai(ViecChep v) {
        ViecChep.TrangThai t = v.trangThai();
        if (t.ketThuc()) viec.remove(t.id());
        return t;
    }

    private static Object docChu(Path p) throws Exception {
        if (!LoaiTep.CHU.equals(LoaiTep.cua(DuongAnToan.ten(p)))) throw new YeuCauSai("Tệp này không phải văn bản.");
        return DocChu.dau(p, CHU_TOI_DA);
    }

    private Tep noiDung(Map<String, String> t) {
        Path p = tepThuong(t);
        String kieu = LoaiTep.cua(DuongAnToan.ten(p));
        return kieu == null ? null : new Tep(kieu, null, p);
    }

    private Tep anhNho(Map<String, String> t) throws Exception {
        int co = "lon".equals(t.get("co")) ? 1024 : 256;
        boolean bieuTuong = "1".equals(t.get("bieuTuong"));
        AnhNho.Anh a = anhNho.lay(bieuTuong ? DuongAnToan.dangCo(t.get("duong")) : tepThuong(t), co, bieuTuong);
        return a == null ? null : new Tep(a.kieu(), a.than(), null);
    }

    private static Path tepThuong(Map<String, String> t) {
        Path p = DuongAnToan.dangCo(t.get("duong"));
        if (Files.isDirectory(p)) throw new LoiTep(DuongAnToan.ten(p) + " là thư mục.");
        return p;
    }

    private record ThuMucMo(String duong, String cha, List<XemTep.Muc> muc, boolean catBot) {
        ThuMucMo(String duong, String cha, KetQua k) {
            this(duong, cha, k.muc(), k.catBot());
        }
    }

    /** Không làm được gì thì là lỗi; làm được một phần thì trả cả hai để giao diện nói rõ. */
    private static KetQuaXoa ketQua(KetQuaXoa k) {
        if (k.daXoa().isEmpty() && !k.loi().isEmpty()) throw new LoiTep(k.loi().get(0));
        return k;
    }

    private static List<Path> duongDangCo(JsonObject o, String khoa) {
        List<Path> ra = new ArrayList<>();
        for (Path p : duongChuaKiem(o, khoa)) ra.add(DuongAnToan.dangCo(p.toString()));
        return ra;
    }

    private static List<Path> duongChuaKiem(JsonObject o, String khoa) {
        JsonArray a = o.getAsJsonArray(khoa);
        if (a == null || a.isEmpty()) throw new YeuCauSai("Chưa chọn tệp nào.");
        List<Path> ra = new ArrayList<>();
        for (JsonElement e : a) ra.add(DuongAnToan.doc(e.getAsString()));
        return ra;
    }

    private static String chu(JsonObject o, String khoa) {
        return o.has(khoa) && o.get(khoa).isJsonPrimitive() ? o.get(khoa).getAsString() : "";
    }

    private static void post(CongNoiBo cong, String ten, Viec<JsonObject> l) {
        cong.dangKy("POST " + ten, v -> lam(v.getAsJsonObject(), l));
    }

    private static <V> JsonElement lam(V vao, Viec<V> l) throws Exception {
        try {
            Object ra = l.chay(vao);
            return ra == null ? JsonNull.INSTANCE : GSON.toJsonTree(ra);
        } catch (LoiTep e) {
            throw new YeuCauSai(e.getMessage());
        }
    }

    private static Tep tep(Map<String, String> t, CongNoiBo.LenhTep l) throws Exception {
        try {
            return l.chay(t);
        } catch (LoiTep e) {
            throw new YeuCauSai(e.getMessage());
        }
    }
}
