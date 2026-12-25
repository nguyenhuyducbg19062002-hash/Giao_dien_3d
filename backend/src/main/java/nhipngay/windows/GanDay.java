package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.KnownFolders;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import nhipngay.windows.XemTep.Muc;

/** Tệp vừa mở, theo thư mục Recent của Windows. Người dùng tắt tính năng đó thì lấy tệp mới sửa trong các thư mục nhanh. */
public final class GanDay {
    private static final GUID TEP_LUU = new GUID("{0000010B-0000-0000-C000-000000000046}");
    private static final int LNK_XET_TOI_DA = 120;
    private static final Comparator<Muc> MOI_TRUOC = Comparator.comparingLong(Muc::sua).reversed();

    private GanDay() {}

    /** sua là lúc mở gần nhất (hoặc lúc sửa, khi lấy từ thư mục nhanh). */
    public static List<Muc> tatCa(int so) {
        Path recent = ThuMucNhanh.duong(KnownFolders.FOLDERID_Recent);
        List<Muc> ra = recent == null || !Files.isDirectory(recent) ? List.of() : tuRecent(recent, so);
        return ra.isEmpty() ? tuThuMucNhanh(so) : ra;
    }

    static List<Muc> tuRecent(Path recent, int so) {
        List<Muc> lnk = new ArrayList<>(XemTep.thuMuc(recent, 5000).muc());
        lnk.removeIf(m -> !m.ten().toLowerCase(java.util.Locale.ROOT).endsWith(".lnk"));
        lnk.sort(MOI_TRUOC);
        return ComShell.chay(() -> {
            Map<String, Muc> ra = new LinkedHashMap<>();
            for (Muc l : lnk.subList(0, Math.min(lnk.size(), LNK_XET_TOI_DA))) {
                if (ra.size() >= so) break;
                String dich = dichCua(l.duong());
                if (dich == null || !dich.matches("[A-Za-z]:\\\\.+") || oMang(dich)) continue;
                for (Muc m : XemTep.thongTin(List.of(Path.of(dich))))
                    if (!m.thuMuc()) ra.putIfAbsent(m.duong(), new Muc(m.ten(), m.duong(), false, m.co(), l.sua(), null));
            }
            return List.copyOf(ra.values());
        });
    }

    private static List<Muc> tuThuMucNhanh(int so) {
        List<Muc> ra = new ArrayList<>();
        for (ThuMucNhanh.Goc g : ThuMucNhanh.tatCa()) if (g.tong() < 0 && !g.id().equals("rac") && !g.id().startsWith("o-")) {
            try {
                ra.addAll(XemTep.thuMuc(Path.of(g.duong()), 5000).muc());
            } catch (LoiTep e) {
                // một thư mục không đọc được thì vẫn lấy ở thư mục khác
            }
        }
        ra.removeIf(Muc::thuMuc);
        ra.sort(MOI_TRUOC);
        return List.copyOf(ra.subList(0, Math.min(so, ra.size())));
    }

    private static boolean oMang(String duong) {
        return Kernel32.INSTANCE.GetDriveType(duong.substring(0, 3)) != ThuMucNhanh.O_CO_DINH;
    }

    /** Chỉ đọc đích ghi trong lnk, không nhờ Windows đi tìm (việc đó có thể treo). */
    static String dichCua(String lnk) {
        try (ComShell link = ComShell.tao("{00021401-0000-0000-C000-000000000046}", "{000214F9-0000-0000-C000-000000000046}");
             ComShell tep = link.doiLoai(TEP_LUU)) {
            if (tep == null || tep.goi(5, new WString(lnk), 0) != 0) return null;
            Memory ra = new Memory(2 * 1024);
            ra.clear();
            return link.goi(3, ra, 1024, null, 0) == 0 ? ra.getWideString(0) : null;
        }
    }
}
