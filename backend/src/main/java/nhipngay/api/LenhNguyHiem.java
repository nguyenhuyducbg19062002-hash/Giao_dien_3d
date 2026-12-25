package nhipngay.api;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Nhận ra lệnh có thể làm mất dữ liệu để hỏi lại trước khi chạy. Đây là lời nhắc, không phải hàng rào an toàn. */
final class LenhNguyHiem {
    /** Chỗ một lệnh có thể bắt đầu: đầu dòng, sau dấu nối lệnh, trong ngoặc, sau cmd /c. */
    private static final String DAU = "(?:^|[;|&({\\n]|\\s/[ck]\\s)\\s*[\"']?(?:sudo\\s+)?";
    private static final Map<Pattern, String> LUAT = new LinkedHashMap<>();

    private LenhNguyHiem() {}

    static {
        luat("(?:Remove-Item|rm|ri|del|erase|rd|rmdir)\\b", "Lệnh này xóa hẳn tệp hoặc thư mục, không đưa vào Thùng rác.");
        luat("(?:Clear-RecycleBin)\\b", "Lệnh này xóa hẳn mọi thứ trong Thùng rác.");
        luat("(?:Clear-Content|clc)\\b", "Lệnh này xóa hết chữ trong tệp.");
        luat("(?:Format-Volume|Clear-Disk|Initialize-Disk|Remove-Partition|diskpart|format(?:\\.com)?\\s+[a-z]:)", "Lệnh này có thể xóa sạch ổ đĩa.");
        luat("robocopy\\b[^;|\\n]*\\s/(?:mir|purge|move?)\\b", "Lệnh này có thể xóa tệp khi chép.");
        luat("(?:Remove-ItemProperty|rp|reg(?:\\.exe)?\\s+delete)\\b", "Lệnh này xóa cài đặt của Windows.");
        luat("(?:Stop-Computer|Restart-Computer|shutdown(?:\\.exe)?)\\b", "Lệnh này tắt hoặc khởi động lại máy, việc chưa lưu sẽ mất.");
        luat("(?:Stop-Process|spps|kill|taskkill(?:\\.exe)?)\\b", "Lệnh này tắt ứng dụng đang chạy, việc chưa lưu trong đó sẽ mất.");
        luat("(?:winget\\s+(?:uninstall|remove)|Uninstall-Package|Remove-AppxPackage)\\b", "Lệnh này gỡ phần mềm khỏi máy.");
        git("reset\\s[^;|\\n]*--(?:hard|merge)|checkout\\s+(?:[^;|\\n]*\\s)?(?:--\\s|-f\\b|--force|\\.(?:\\s|$))|restore\\s|switch\\s[^;|\\n]*(?:-f\\b|--force|--discard-changes)", "Lệnh này bỏ các thay đổi chưa lưu vào git.");
        git("clean\\b", "Lệnh này xóa hẳn các tệp chưa đưa vào git.");
        git("push\\s[^;|\\n]*(?:--force|-f\\b|--mirror|--delete|\\s\\+)", "Lệnh này ghi đè hoặc xóa code trên GitHub.");
        git("(?:stash\\s+(?:drop|clear)|branch\\s[^;|\\n]*(?:-D\\b|--delete\\s+--force))", "Lệnh này xóa code đã cất trong git.");
        LUAT.put(Pattern.compile("(?i)\\|\\s*(?:iex|Invoke-Expression)\\b|(?:^|[;|&({\\n])\\s*(?:iex|Invoke-Expression)\\b.*(?:irm|iwr|curl|https?:)"), "Lệnh này tải mã trên mạng về và chạy ngay. Chỉ chạy khi tin nơi gửi.");
    }

    private static void luat(String mau, String lyDo) {
        LUAT.put(Pattern.compile("(?i)" + DAU + mau), lyDo);
    }

    /** Phân biệt hoa thường vì git branch -d và -D khác nhau. */
    private static void git(String mau, String lyDo) {
        LUAT.put(Pattern.compile(DAU + "(?i:git(?:\\.exe)?)\\s+(?:-[cC]\\s+(?:\"[^\"]*\"|\\S+)\\s+)*(?:" + mau + ")"), lyDo);
    }

    /** null: chạy luôn được. */
    static String lyDo(String lenh) {
        for (Map.Entry<Pattern, String> l : LUAT.entrySet())
            if (l.getKey().matcher(lenh).find()) return l.getValue();
        return null;
    }
}
