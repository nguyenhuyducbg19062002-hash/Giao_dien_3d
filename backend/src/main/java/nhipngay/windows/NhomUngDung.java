package nhipngay.windows;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Đoán nhóm và bỏ mục rác theo tên. Người dùng đổi nhóm được trong app nên đoán sai không sao. */
final class NhomUngDung {
    private static final Pattern TEN_RAC = Pattern.compile("\\b(uninstall\\w*|unins\\d*|go cai dat|go bo|help|tro giup|readme|read me|release notes|changelog|what s new|manuals?|user guide|documentation|module docs|faqs?|license|web ?site|homepage|home page|visit|on the web|about java|check for updates|report a (bug|problem))\\b");
    private static final Pattern DICH_RAC = Pattern.compile("^(https?|ftp|mailto):|\\.(url|html?|chm|hlp|txt|rtf|pdf|md|ini)$");
    private static final Pattern GO = Pattern.compile("\\\\unins(tall\\w*|\\d*)\\.exe$");
    /** Tài liệu hay thư mục đặt trong menu Start: mã là một đường dẫn mà không phải thứ chạy được. */
    private static final Pattern DUONG_DAN = Pattern.compile("^(\\{[0-9a-f-]+}|[a-z]:)\\\\");
    private static final Pattern CHAY_DUOC = Pattern.compile("\\.(exe|bat|cmd|com|msc|cpl|ps1|vbs|jar|lnk|appref-ms)$");
    private static final Pattern CUA_TRO_CHOI = Pattern.compile("steam://|epicgames\\.launcher://|games|\\\\game\\\\");
    private static final Pattern CUA_WINDOWS = Pattern.compile("(^|\\|)([a-z]:\\\\windows\\\\|\\{(1ac14e77-02e7|d65231b0-b2f1|f38bf404-1d43)-)");
    /* Từ có dấu = là trọn tên, còn lại là một cụm từ nằm trong tên. */
    private static final Map<String, Pattern> NHOM = new LinkedHashMap<>();

    static {
        nhom("Liên lạc", "zalo|messenger|telegram|discord|slack|teams|skype|whatsapp|viber|outlook|=mail|=thu|zoom|zoom workplace|signal|=line|wechat|phone link|lien ket dien thoai|dien thoai|google meet|=people|thunderbird|lark");
        nhom("Giải trí", "spotify|youtube|netflix|vlc|steam|epic games|riot|league of legends|valorant|minecraft|roblox|xbox|media player|trinh phat|movies|phim|music|nhac|tiktok|solitaire|itunes|zing mp3|garena|genshin|game bar|facebook|instagram|potplayer|kmplayer|games?|tro choi|bluestacks|ldplayer|nox");
        nhom("Sáng tạo", "photoshop|illustrator|premiere|after effects|lightroom|indesign|adobe express|creative cloud|figma|blender|canva|capcut|davinci|obs|obs studio|paint|paint 3d|gimp|inkscape|audacity|clipchamp|snipping tool|cong cu cat|camera|may anh|krita|coreldraw|photos|anh|sound recorder|may ghi am|voice recorder|sketchup|autocad");
        nhom("Hệ thống", "settings|cai dat|control panel|pa nen dieu khien|bang dieu khien|task manager|quan ly tac vu|file explorer|command prompt|dau nhac lenh|powershell|registry editor|windows tools|cong cu windows|windows security|bao mat windows|event viewer|=services|computer management|disk cleanup|defragment|nvidia|amd|realtek|intel|microsoft store|=run|=chay|driver|armoury|msi center|character map|7 zip|winrar|get started|quick assist|narrator|magnifier|on screen keyboard|task scheduler|recycle bin|thung rac|feedback hub|pc health check|windows backup|remote desktop connection");
        nhom("Làm việc", "word|excel|powerpoint|onenote|=access|microsoft access|=publisher|microsoft 365|office|chrome|edge|firefox|coc coc|brave|opera|notion|visual studio|visual studio code|vs code|intellij|pycharm|webstorm|android studio|docker|postman|git|github|terminal|notepad|sticky notes|calculator|may tinh|calendar|lich|to do|acrobat|adobe reader|foxit|libreoffice|wps|chatgpt|codex|cursor|copilot|ghi chu|obsidian|python|idle|node js|sublime|ultraviewer|teamviewer|anydesk|google drive|onedrive|dropbox|laragon|xampp|dbeaver|mysql|navicat|wsl|ubuntu|antigravity|gemini|ollama|inno setup compiler");
    }

    private NhomUngDung() {}

    private static void nhom(String ten, String tu) {
        StringBuilder coCum = new StringBuilder();
        StringBuilder tronTen = new StringBuilder();
        for (String t : tu.split("\\|")) {
            StringBuilder b = t.startsWith("=") ? tronTen : coCum;
            b.append(b.isEmpty() ? "" : "|").append(t.startsWith("=") ? t.substring(1) : t);
        }
        NHOM.put(ten, Pattern.compile("\\b(" + coCum + ")\\b" + (tronTen.isEmpty() ? "" : "|^(" + tronTen + ")$")));
    }

    static String doan(String aumid, String ten, String exe) {
        String t = boDau(ten);
        String nguon = (aumid + "|" + exe).toLowerCase(Locale.ROOT);
        for (Map.Entry<String, Pattern> n : NHOM.entrySet()) if (n.getValue().matcher(t).find()) return n.getKey();
        return CUA_TRO_CHOI.matcher(nguon).find() ? "Giải trí" : CUA_WINDOWS.matcher(nguon).find() ? "Hệ thống" : "Khác";
    }

    static boolean laRac(String aumid, String ten, String exe) {
        if (ten.isBlank()) return true;
        String e = exe.toLowerCase(Locale.ROOT);
        String a = aumid.toLowerCase(Locale.ROOT);
        if (DUONG_DAN.matcher(a).find() && !CHAY_DUOC.matcher(a).find()) return true;
        return DICH_RAC.matcher(e).find() || DICH_RAC.matcher(a).find() || GO.matcher(e).find() || TEN_RAC.matcher(boDau(ten)).find();
    }

    /** Chữ thường không dấu, dấu câu thành khoảng trắng. */
    static String boDau(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", " ").strip();
    }
}
