package nhipngay.windows;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Danh sách cửa sổ ứng dụng đang mở, xếp theo thứ tự mở để thanh ứng dụng không nhảy chỗ. */
public final class CuaSoDangMo {
    /** ungDung là mã trong danh sách ứng dụng hoặc null; nhom gom các cửa sổ cùng ứng dụng khi không có mã. */
    public record CuaSo(long tay, String ten, String ungDung, String nhom, boolean dangDung, boolean thuNho, boolean doiChuY, String aumid, String exe) {
        JsonObject json() {
            JsonObject o = new JsonObject();
            o.addProperty("tay", Long.toString(tay));
            o.addProperty("ten", ten);
            o.addProperty("ungDung", ungDung);
            o.addProperty("nhom", nhom);
            o.addProperty("dangDung", dangDung);
            o.addProperty("thuNho", thuNho);
            o.addProperty("doiChuY", doiChuY);
            return o;
        }
    }

    private static final class NhanDang {
        int pid;
        int soLan;
        String aumid;
        String exe;
    }

    private static final Pointer MA_UNG_DUNG = ComVo.khoa("{9F4C2855-9F79-4B39-A8D0-E1D42DE1D5F3}", 5);
    private static final String KHUNG_STORE = "ApplicationFrameWindow";
    private static final Set<String> LOP_CUA_WINDOWS = Set.of("Progman", "WorkerW", "Shell_TrayWnd", "Shell_SecondaryTrayWnd");
    private final UngDung ungDung;
    private final long pidApp = ProcessHandle.current().pid();
    private final Map<Long, NhanDang> nhoLai = new HashMap<>();
    private final Set<Long> thuTu = new LinkedHashSet<>();
    private final DoiChuY doiChuY = new DoiChuY();
    private JsonElement lanTruoc;

    public CuaSoDangMo(UngDung ungDung) {
        this.ungDung = ungDung;
        doiChuY.batDau();
    }

    public JsonElement json() {
        JsonArray a = new JsonArray();
        for (CuaSo c : danhSach()) a.add(c.json());
        return a;
    }

    /** Gọi đều từ luồng nhịp; chỉ báo khi danh sách khác lần trước. */
    public void soat(Consumer<JsonElement> khiDoi) {
        JsonElement nay = json();
        if (nay.equals(lanTruoc)) return;
        lanTruoc = nay;
        khiDoi.accept(nay);
    }

    /** Cửa sổ đang có trong danh sách, null khi không có hoặc tay cầm lạ. */
    public CuaSo tim(long tay) {
        for (CuaSo c : danhSach()) if (c.tay == tay) return c;
        return null;
    }

    public synchronized List<CuaSo> danhSach() {
        List<Long> tay = new ArrayList<>();
        HamCuaSo.Duyet gom = (h, them) -> {
            tay.add(h);
            return true;
        };
        HamCuaSo.EnumWindows(gom, 0);
        tay.removeIf(h -> !CuaSoKhac.trongAltTab(h, pidApp));
        thuTu.retainAll(tay);
        thuTu.addAll(tay);
        nhoLai.keySet().retainAll(thuTu);
        doiChuY.chiGiu(thuTu);
        long truoc = HamCuaSo.GetForegroundWindow();
        long gocTruoc = truoc == 0 ? 0 : HamCuaSo.GetAncestor(truoc, HamCuaSo.GOC_CHU);
        List<CuaSo> ra = new ArrayList<>();
        for (long h : thuTu) {
            NhanDang n = nhanDang(h);
            if (n == null) continue;
            boolean dangDung = h == truoc || truoc != 0 && HamCuaSo.GetAncestor(h, HamCuaSo.GOC_CHU) == gocTruoc;
            if (dangDung) doiChuY.daXem(h);
            ra.add(cuaSo(h, n, dangDung));
        }
        return ra;
    }

    private CuaSo cuaSo(long h, NhanDang n, boolean dangDung) {
        String ten = HamCuaSo.ten(h);
        boolean cuaApp = n.pid == pidApp;
        UngDung.Muc m = cuaApp ? null : ungDung.timNhanh(n.aumid, n.exe);
        String tep = n.exe == null ? "" : Path.of(n.exe).getFileName().toString().replaceFirst("(?i)\\.exe$", "");
        if (ten.isBlank()) ten = m != null ? m.ten() : tep.isEmpty() ? "Cửa sổ không tên" : tep;
        String nhom = cuaApp ? "nhip-ngay:" + ten : n.aumid != null ? n.aumid : tep.toLowerCase(java.util.Locale.ROOT);
        return new CuaSo(h, ten, m == null ? null : m.id(), nhom, dangDung, HamCuaSo.IsIconic(h), doiChuY.co(h), n.aumid, n.exe);
    }

    /** null: cửa sổ của Windows, không phải ứng dụng. */
    private NhanDang nhanDang(long h) {
        NhanDang n = nhoLai.computeIfAbsent(h, k -> new NhanDang());
        int pid = HamCuaSo.pid(h);
        if (n.pid != pid) n.soLan = 0;
        n.pid = pid;
        n.soLan++;
        // ứng dụng thường gắn mã sau khi cửa sổ đã hiện, nên hỏi lại vài lần rồi thôi
        if (n.soLan == 1 || n.soLan == 4 || n.soLan == 15) docNhanDang(h, n);
        return LOP_CUA_WINDOWS.contains(HamCuaSo.lop(h)) ? null : n;
    }

    private static void docNhanDang(long h, NhanDang n) {
        boolean khungStore = HamCuaSo.lop(h).equals(KHUNG_STORE);
        long trong = khungStore ? HamCuaSo.con(h, "Windows.UI.Core.CoreWindow") : h;
        ChuTienTrinh.Cua t = trong == 0 ? new ChuTienTrinh.Cua(null, null) : ChuTienTrinh.cua(HamCuaSo.pid(trong));
        String ma = ComVo.chay(() -> maCuaSo(h));
        if (ma != null || t.aumid() != null) n.aumid = ma != null ? ma : t.aumid();
        if (t.exe() != null) n.exe = t.exe();
    }

    private static String maCuaSo(long h) {
        PointerByReference p = new PointerByReference();
        if (ComVo.Vo.GOI.SHGetPropertyStoreForWindow(new Pointer(h), ComVo.IID_KHO, p) < 0) return null;
        try {
            String s = ComVo.thuocTinh(p.getValue(), MA_UNG_DUNG);
            return s == null || s.isBlank() ? null : s;
        } finally {
            ComVo.bo(p.getValue());
        }
    }
}
