package nhipngay.windows;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Ứng dụng đã cài. Danh sách nhớ sẵn, gọi tới đâu làm mới nền tới đó. */
public final class UngDung {
    /** id dạng w:AppUserModelID. */
    public record Muc(String id, String ten, String nhom, String exe, String thamSo) {
        String aumid() {
            return id.substring(2);
        }
    }

    private record Anh(List<Muc> tatCa, Map<String, Muc> theoId, Map<String, Muc> theoExe, long luc) {}

    /** Discord, GitHub Desktop...: exe thật chạy trong app-1.2.3, lối tắt trỏ ra thư mục ngoài. */
    private static final Pattern THU_MUC_BAN = Pattern.compile("\\\\app-\\d[^\\\\]*\\\\(?=[^\\\\]+$)");
    private static final Pattern UPDATE_MO = Pattern.compile("--processstart[= ]\"?([^\"\\\\]+?\\.exe)");
    /** Chương trình chạy hộ thứ khác: lối tắt có tham số không đại diện cho nó. */
    private static final Pattern CHAY_HO = Pattern.compile("\\\\(cmd|powershell|pwsh|rundll32|msiexec|control|mmc|wscript|cscript|mshta|pythonw?)\\.exe$");
    private static final Anh RONG = new Anh(List.of(), Map.of(), Map.of(), 0);
    private static final long CU_SAU = 20_000;
    private static final long CU_SAU_KHI_THEO_DOI = 300_000;
    /** Đọc lại hai lần sau khi có thay đổi: cho kịp thấy ngay, và một lần nữa khi trình cài đặt đã ghi xong hẳn. */
    private static final long DOC_SOM = 1500;
    private static final long DOC_CHAC = 6000;
    private volatile Anh anh = RONG;
    private volatile long lucThu;
    private final AtomicBoolean dangLam = new AtomicBoolean();
    private TheoDoiUngDung theoDoi;
    private List<Muc> daBao = List.of();
    private long docSom = Long.MAX_VALUE;
    private long docChac = Long.MAX_VALUE;

    public UngDung() {}

    UngDung(TheoDoiUngDung theoDoi) {
        this.theoDoi = theoDoi;
    }

    /** Lần đầu chờ đọc xong, từ lần sau trả ngay bản đang nhớ. */
    public List<Muc> danhSach() {
        if (anh == RONG) docLai();
        else lamMoiNeuCu(CU_SAU);
        return anh.tatCa;
    }

    public JsonElement json() {
        return json(danhSach());
    }

    private static JsonElement json(List<Muc> ds) {
        JsonArray a = new JsonArray();
        for (Muc m : ds) {
            JsonObject o = new JsonObject();
            o.addProperty("id", m.id);
            o.addProperty("ten", m.ten);
            o.addProperty("nhom", m.nhom);
            a.add(o);
        }
        return a;
    }

    /** Gọi đều từ luồng nhịp, không chờ. Báo danh sách mới sau khi có ứng dụng vừa cài hoặc gỡ. */
    public void soatUngDung(Consumer<JsonElement> khiDoi) {
        if (theoDoi == null) theoDoi = TheoDoiUngDung.macDinh();
        long nay = System.currentTimeMillis();
        if (theoDoi.vuaDoi()) {
            // trình cài đặt ghi liên tục: lần đọc sớm giữ nguyên hẹn, chỉ lần chắc chắn mới lùi theo
            docSom = Math.min(docSom, nay + DOC_SOM);
            docChac = nay + DOC_CHAC;
        }
        if (nay >= Math.min(docSom, docChac) && docNen()) {
            docSom = Long.MAX_VALUE;
            if (nay >= docChac) docChac = Long.MAX_VALUE;
        }
        lamMoiNeuCu(CU_SAU_KHI_THEO_DOI);
        List<Muc> ds = anh.tatCa;
        if (ds.isEmpty() || ds.equals(daBao)) return;
        daBao = ds;
        khiDoi.accept(json(ds));
    }

    /** Mục có mã này, null khi ứng dụng không nằm trong danh sách. */
    public Muc tim(String id) {
        danhSach();
        Muc m = anh.theoId.get(thuong(id));
        if (m == null && System.currentTimeMillis() - anh.luc > 2000) {
            docLai();
            m = anh.theoId.get(thuong(id));
        }
        return m;
    }

    /** Tìm ngay trong bản đang nhớ, không chờ. Tham số nào cũng có thể null. */
    Muc timNhanh(String aumid, String exe) {
        lamMoiNeuCu(CU_SAU_KHI_THEO_DOI);
        Anh a = anh;
        Muc m = aumid == null ? null : a.theoId.get(thuong("w:" + aumid));
        return m != null || exe == null ? m : khopExe(a.theoExe, exe);
    }

    static Muc khopExe(Map<String, Muc> theoExe, String exe) {
        String e = thuong(exe);
        Muc m = theoExe.get(e);
        return m != null ? m : theoExe.get(THU_MUC_BAN.matcher(e).replaceFirst("\\\\"));
    }

    /** false khi Windows không mở được. Chỉ nhận mục lấy từ danh sách. */
    public boolean mo(Muc m) {
        int loi = MoBangVo.mo("shell:AppsFolder\\" + m.aumid(), null);
        return loi == 0 || loi == MoBangVo.NGUOI_DUNG_TU_CHOI;
    }

    private void lamMoiNeuCu(long tuoi) {
        long nay = System.currentTimeMillis();
        // lucThu: đọc lỗi thì đợi rồi mới thử lại, không thử liên tục mỗi nhịp
        if (nay - anh.luc < tuoi || nay - lucThu < 5000) return;
        docNen();
    }

    /** false khi đang đọc dở: lần đọc đó có thể chưa thấy thay đổi mới. */
    private boolean docNen() {
        if (!dangLam.compareAndSet(false, true)) return false;
        lucThu = System.currentTimeMillis();
        Thread t = new Thread(() -> {
            try {
                docLai();
            } catch (RuntimeException e) {
                e.printStackTrace();
            } finally {
                dangLam.set(false);
            }
        }, "doc-ung-dung");
        t.setDaemon(true);
        t.start();
        return true;
    }

    private synchronized void docLai() {
        if (System.currentTimeMillis() - anh.luc < 1000) return;
        anh = lap(LietKeUngDung.doc(), System.currentTimeMillis());
    }

    private static Anh lap(List<LietKeUngDung.Tho> tho, long luc) {
        List<Muc> ds = loc(tho);
        Map<String, Muc> theoId = new HashMap<>();
        for (Muc m : ds) theoId.put(thuong(m.id), m);
        return new Anh(ds, theoId, theoExe(ds), luc);
    }

    static List<Muc> loc(List<LietKeUngDung.Tho> tho) {
        Map<String, Muc> ra = new HashMap<>();
        for (LietKeUngDung.Tho t : tho)
            if (!NhomUngDung.laRac(t.aumid(), t.ten(), t.exe()))
                ra.putIfAbsent(thuong(t.aumid()), new Muc("w:" + t.aumid(), t.ten(), NhomUngDung.doan(t.aumid(), t.ten(), t.exe()), t.exe(), t.thamSo()));
        List<Muc> ds = new ArrayList<>(ra.values());
        ds.sort(Comparator.comparing(Muc::ten, Collator.getInstance(Locale.forLanguageTag("vi"))).thenComparing(Muc::id));
        return List.copyOf(ds);
    }

    /** Một exe có thể có nhiều lối tắt: lối không tham số là chính nó. */
    static Map<String, Muc> theoExe(List<Muc> ds) {
        Map<String, Muc> ra = new HashMap<>();
        for (Muc m : ds) {
            // lối tắt của File Explorer trỏ tới một mã lớp chứ không tới tệp exe
            String e = m.id.equals("w:Microsoft.Windows.Explorer") ? thuong(System.getenv("SystemRoot")) + "\\explorer.exe" : thuong(m.exe);
            if (!e.endsWith(".exe")) continue;
            String con = tepUpdateMo(m.thamSo);
            if (e.endsWith("\\update.exe") && con != null) ra.put(e.substring(0, e.length() - 10) + con, m);
            else if (m.thamSo.isBlank()) ra.put(e, m);
            else if (!CHAY_HO.matcher(e).find()) ra.putIfAbsent(e, m);
        }
        return ra;
    }

    /** Lối tắt kiểu Update.exe --processStart Discord.exe. */
    private static String tepUpdateMo(String thamSo) {
        Matcher m = UPDATE_MO.matcher(thuong(thamSo));
        return m.find() ? m.group(1) : null;
    }

    private static String thuong(String s) {
        return s.toLowerCase(Locale.ROOT);
    }
}
