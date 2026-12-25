package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.platform.win32.Version;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Tên và hãng ghi trong tệp exe. */
record ThongTinTep(String moTa, String hang) {
    private static final Map<String, ThongTinTep> DA_DOC = new ConcurrentHashMap<>();

    static ThongTinTep cua(String duong) {
        return DA_DOC.computeIfAbsent(duong, ThongTinTep::doc);
    }

    private static ThongTinTep doc(String duong) {
        int co = Version.INSTANCE.GetFileVersionInfoSize(duong, new IntByReference());
        if (co <= 0) return new ThongTinTep("", "");
        try (Memory m = new Memory(co)) {
            if (!Version.INSTANCE.GetFileVersionInfo(duong, 0, co, m)) return new ThongTinTep("", "");
            PointerByReference p = new PointerByReference();
            IntByReference dai = new IntByReference();
            if (!Version.INSTANCE.VerQueryValue(m, "\\VarFileInfo\\Translation", p, dai) || dai.getValue() < 4) return new ThongTinTep("", "");
            String goc = String.format("\\StringFileInfo\\%04x%04x\\", p.getValue().getShort(0) & 0xffff, p.getValue().getShort(2) & 0xffff);
            return new ThongTinTep(chu(m, goc + "FileDescription"), chu(m, goc + "CompanyName"));
        }
    }

    private static String chu(Memory m, String muc) {
        PointerByReference p = new PointerByReference();
        IntByReference dai = new IntByReference();
        return Version.INSTANCE.VerQueryValue(m, muc, p, dai) && dai.getValue() > 0 ? p.getValue().getWideString(0).strip() : "";
    }
}
