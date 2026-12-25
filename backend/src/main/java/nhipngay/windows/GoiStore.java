package nhipngay.windows;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Ứng dụng Microsoft Store của tài khoản này: liệt kê và gỡ đúng gói. */
public final class GoiStore {
    static final Pattern TEN_GOI = Pattern.compile("[A-Za-z0-9.-]+_[0-9.]+_[A-Za-z0-9]+_[A-Za-z0-9.-]*_[a-z0-9]{13}");
    /** Get-AppxPackage biết gói nào không gỡ được, WinRT biết tên hiện ra và ngày cài; phải hỏi cả hai. */
    private static final String LIET_KE = "$k=@{}; Get-AppxPackage | ? { -not $_.IsFramework -and -not $_.IsResourcePackage -and -not $_.NonRemovable -and [string]$_.SignatureKind -ne 'System' } | % { $k[$_.PackageFullName]=1 };"
            + " $m=[Windows.Management.Deployment.PackageManager,Windows.Management.Deployment,ContentType=WindowsRuntime]::new();"
            + " $r=@($m.FindPackagesForUser('') | ? { $k[$_.Id.FullName] } | % { $v=$_.Id.Version; [pscustomobject]@{ goi=$_.Id.FullName; ten=$_.DisplayName; hang=$_.PublisherDisplayName;"
            + " phienBan=('{0}.{1}.{2}.{3}' -f $v.Major,$v.Minor,$v.Build,$v.Revision); ngay=$_.InstalledDate.ToString('yyyy-MM-dd'); anh=[string]$_.Logo; cho=$_.InstalledPath } });"
            + " ConvertTo-Json -Compress -InputObject $r";
    private static final String CON_KHONG = "$r=@(Get-AppxPackage | ? { $_.PackageFullName -eq $env:NN_GOI } | % { $_.PackageFullName }); ConvertTo-Json -Compress -InputObject $r";
    private static final String GO = "try { Remove-AppxPackage -Package $env:NN_GOI -ErrorAction Stop } catch { Write-Output $_.Exception.Message; exit 1 }";
    private static final Pattern UNG_DUNG = Pattern.compile("<Application[\\s>]");
    private static final Pattern AN = Pattern.compile("AppListEntry\\s*=\\s*[\"']none[\"']");

    record Goi(String tenGoi, String ten, Path anh) {}

    private volatile Map<String, Goi> daThay = Map.of();
    private final Map<String, Long> dungLuong = new ConcurrentHashMap<>();

    public List<MucCai> danhSach() throws IOException {
        List<JsonObject> ds = PowerShell.danhSach(LIET_KE, Map.of(), 60).stream().map(JsonElement::getAsJsonObject).toList();
        daThay = ds.stream().map(o -> new Goi(chu(o, "goi"), ten(o), duong(chu(o, "anh")))).collect(Collectors.toMap(g -> id(g.tenGoi()), Function.identity(), (a, b) -> a));
        return ds.parallelStream().map(this::muc).toList();
    }

    private MucCai muc(JsonObject o) {
        String goi = chu(o, "goi");
        Path cho = duong(chu(o, "cho"));
        String ten = ten(o);
        long kb = cho == null ? 0 : dungLuong.computeIfAbsent(goi, g -> kb(cho));
        return new MucCai(id(goi), ten, chu(o, "hang"), chu(o, "phienBan"), kb == 0 ? null : kb, chu(o, "ngay"), CanhBaoGo.cho(ten), null, !coBieuTuongMenu(cho));
    }

    Goi tim(String id) throws IOException {
        if (!daThay.containsKey(id)) danhSach();
        return daThay.get(id);
    }

    HangViec.KetQua go(Goi g, HangViec.TheoDoi t) throws IOException {
        if (!TEN_GOI.matcher(g.tenGoi()).matches()) throw new LoiCaiGo("Tên gói của " + g.ten() + " không hợp lệ.");
        t.bao("Đang gỡ " + g.ten(), false);
        ChayLenh.KetQua k = PowerShell.chay(GO, Map.of("NN_GOI", g.tenGoi()), 300);
        if (PowerShell.danhSach(CON_KHONG, Map.of("NN_GOI", g.tenGoi()), 60).isEmpty()) return new HangViec.KetQua("xong", "Đã gỡ " + g.ten() + ".");
        System.err.println("Gỡ gói Store " + g.tenGoi() + " lỗi: " + k.chu());
        return new HangViec.KetQua("loi", "Windows chưa gỡ được " + g.ten() + ". Hãy đóng ứng dụng này rồi thử lại.");
    }

    static String id(String goi) {
        return "s:" + UngDungDaCai.bam(goi);
    }

    private static String ten(JsonObject o) {
        String t = chu(o, "ten");
        return t.isBlank() || t.startsWith("ms-resource:") ? chu(o, "goi").replaceFirst("_.*", "") : t;
    }

    private static String chu(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e == null || e == JsonNull.INSTANCE ? "" : e.getAsString().strip();
    }

    private static Path duong(String s) {
        try {
            return s.isEmpty() ? null : s.startsWith("file:///") ? Path.of(URI.create(s.replace(" ", "%20"))) : Path.of(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean coBieuTuongMenu(Path cho) {
        try {
            return cho == null || coUngDungHien(Files.readString(cho.resolve("AppxManifest.xml")));
        } catch (IOException e) {
            return true;
        }
    }

    static boolean coUngDungHien(String manifest) {
        return UNG_DUNG.matcher(manifest).results().count() > AN.matcher(manifest).results().count();
    }

    /** Trò chơi cài ở ổ khác là liên kết trong WindowsApps nên phải đi theo liên kết. */
    private static long kb(Path cho) {
        long[] tong = {0};
        try {
            Files.walkFileTree(cho, EnumSet.of(FileVisitOption.FOLLOW_LINKS), Integer.MAX_VALUE, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path p, BasicFileAttributes a) {
                    tong[0] += a.size();
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path p, IOException e) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            return 0;
        }
        return tong[0] >> 10;
    }
}
