package nhipngay.windows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tìm, cài, cập nhật qua winget có sẵn trong Windows. */
public final class Winget {
    static final List<String> NGUON = List.of("winget", "msstore");
    private static final Pattern MA_GOI = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N}.+_-]{0,200}");
    private static final Pattern MUC = Pattern.compile("^[^\\s:：][^:：]*[:：]\\s*(.+)$");

    /** nguon: winget hoặc msstore. hang rỗng khi kho không cho biết. moi: phiên bản mới, chỉ có ở danh sách cập nhật. */
    public record Goi(String id, String ten, String hang, String ma, String phienBan, String moi, String nguon) {}

    /** canDongY: nguồn chưa đọc được vì người dùng chưa đồng ý điều khoản của nguồn đó. */
    public record DanhSach(List<Goi> goi, List<String> canDongY, List<String> loi) {}

    final String exe = Path.of(System.getenv("LOCALAPPDATA"), "Microsoft", "WindowsApps", "winget.exe").toString();
    private final Map<String, Goi> daThay = new ConcurrentHashMap<>();
    private final HangViec hang;

    public Winget(HangViec hang) {
        this.hang = hang;
    }

    /** Phiên bản winget, hoặc null khi máy không có. */
    public String phienBan() {
        try {
            ChayLenh.KetQua k = ChayLenh.chay(new ProcessBuilder(exe, "--version"), 30);
            return k.ma() == 0 ? k.chu().strip() : null;
        } catch (IOException | LoiCaiGo e) {
            return null;
        }
    }

    public DanhSach tim(String chu, boolean dongY) {
        String q = lamSach(chu);
        if (q.isEmpty()) return new DanhSach(List.of(), List.of(), List.of());
        return hoiCacNguon(List.of("search", "--query=" + q, "--count", "40"), dongY, false);
    }

    public DanhSach banMoi(boolean dongY) {
        return hoiCacNguon(List.of("upgrade"), dongY, true);
    }

    /** ProcessBuilder trên Windows không thoát được ngoặc kép và dấu gạch chéo ngược ở cuối, nên bỏ hẳn. */
    static String lamSach(String chu) {
        String s = chu.replaceAll("[\\p{Cntrl}\"]", " ").strip();
        if (s.length() > 100) s = s.substring(0, 100);
        return s.replaceAll("[\\\\\\s]+$", "");
    }

    private DanhSach hoiCacNguon(List<String> lenh, boolean dongY, boolean coBanMoi) {
        List<CompletableFuture<ChayLenh.KetQua>> cho = NGUON.stream().map(n -> CompletableFuture.supplyAsync(() -> hoi(lenh, n, dongY))).toList();
        List<List<Goi>> theoNguon = new ArrayList<>();
        List<String> canDongY = new ArrayList<>();
        List<String> loi = new ArrayList<>();
        for (int i = 0; i < NGUON.size(); i++) {
            ChayLenh.KetQua k = cho.get(i).join();
            theoNguon.add(k.ma() == 0 ? doc(k.chu(), NGUON.get(i), coBanMoi) : List.of());
            if (k.ma() == LoiWinget.CHUA_DONG_Y_NGUON) canDongY.add(NGUON.get(i));
            else if (k.ma() != 0 && k.ma() != LoiWinget.KHONG_THAY) {
                System.err.println("winget " + lenh.get(0) + " nguồn " + NGUON.get(i) + " lỗi 0x" + Integer.toHexString(k.ma()) + ": " + k.chu());
                loi.add(NGUON.get(i));
            }
        }
        List<Goi> tron = new ArrayList<>();
        for (int i = 0; theoNguon.stream().mapToInt(List::size).max().orElse(0) > i; i++)
            for (List<Goi> g : theoNguon) if (i < g.size()) tron.add(g.get(i));
        tron.forEach(g -> daThay.put(g.id(), g));
        return new DanhSach(tron, canDongY, loi);
    }

    private ChayLenh.KetQua hoi(List<String> lenh, String nguon, boolean dongY) {
        List<String> a = new ArrayList<>(List.of(exe));
        a.addAll(lenh);
        a.addAll(List.of("--source", nguon, "--disable-interactivity"));
        if (dongY) a.add("--accept-source-agreements");
        try {
            return ChayLenh.chay(new ProcessBuilder(a), 90);
        } catch (IOException | LoiCaiGo e) {
            return new ChayLenh.KetQua(-1, String.valueOf(e.getMessage()));
        }
    }

    static List<Goi> doc(String chu, String nguon, boolean coBanMoi) {
        List<Goi> ra = new ArrayList<>();
        for (String[] o : BangWinget.doc(chu)) {
            if (coBanMoi && o.length < 4) continue;
            String hang = nguon.equals("winget") && o[1].indexOf('.') > 0 ? o[1].substring(0, o[1].indexOf('.')) : "";
            ra.add(new Goi(nguon + ":" + o[1], o[0], hang, o[1], o[2].equals("Unknown") ? "" : o[2], coBanMoi ? o[3] : "", nguon));
        }
        return ra;
    }

    /** Hãng và phiên bản ghi trong kho, để người dùng xem trước khi cài. */
    public Goi chiTiet(String id) {
        Goi g = goi(id);
        ChayLenh.KetQua k = hoi(List.of("show", "--id", g.ma(), "--exact"), g.nguon(), false);
        return k.ma() == 0 ? docChiTiet(k.chu(), g) : g;
    }

    /** Tên mục đổi theo ngôn ngữ nhưng thứ tự thì không: phiên bản rồi tới hãng. */
    static Goi docChiTiet(String chu, Goi g) {
        List<String> muc = new ArrayList<>();
        boolean trongGoi = false;
        for (String d : chu.split("\\r?\\n")) {
            Matcher m = MUC.matcher(d);
            if (d.contains("[" + g.ma() + "]")) trongGoi = true;
            else if (trongGoi && m.matches()) muc.add(m.group(1).strip());
            if (muc.size() == 2) return new Goi(g.id(), g.ten(), muc.get(1), g.ma(), muc.get(0), g.moi(), g.nguon());
        }
        return g;
    }

    public HangViec.Viec cai(String id) {
        return them(goi(id), "install", "cai");
    }

    public HangViec.Viec capNhat(String id) {
        return them(goi(id), "upgrade", "cap-nhat");
    }

    private Goi goi(String id) {
        Goi g = daThay.get(id);
        if (g == null) throw new LoiCaiGo("Không còn thấy ứng dụng này. Hãy tìm lại.");
        if (!MA_GOI.matcher(g.ma()).matches()) throw new LoiCaiGo("winget không cho biết đủ mã gói của " + g.ten() + " nên không cài được từ đây.");
        return g;
    }

    /** Chỉ gọi sau khi người dùng đã đồng ý điều khoản trong hộp hỏi. */
    private HangViec.Viec them(Goi g, String lenh, String loai) {
        List<String> a = List.of(exe, lenh, "--id", g.ma(), "--exact", "--source", g.nguon(), "--disable-interactivity", "--accept-source-agreements", "--accept-package-agreements");
        return hang.them(loai, g.id(), g.ten(), t -> new ChayWinget(g.ten(), g.ma(), g.nguon(), loai.equals("cap-nhat"), t).chay(a));
    }
}
