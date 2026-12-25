package nhipngay.windows;

import java.util.regex.Pattern;

/** Thứ gỡ đi là máy hoặc ứng dụng khác hỏng theo: phải nói trước cho người dùng. */
final class CanhBaoGo {
    private static final Pattern THU_VIEN = Pattern.compile(
            "visual c\\+\\+|vclibs|\\.net\\b|windows ?app ?runtime|winappruntime|webview2|directx|gameinput|prerequisites|widgets platform runtime|\\bruntime\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern DRIVER = Pattern.compile(
            "driver|chipset|realtek|\\bnvidia (control|install|physx|hd audio)|intel.*graphics|amd (software|radeon|chipset)|synaptics|touchpad", Pattern.CASE_INSENSITIVE);
    private static final Pattern WINDOWS = Pattern.compile(
            "video extension|image extension|media extensions|experience pack|gói trải nghiệm|speech pack|package manager source|update health|\\(KB\\d+\\)|gaming services|store purchase|^microsoft (store|edge|defender)$|application compatibility", Pattern.CASE_INSENSITIVE);

    private CanhBaoGo() {}

    static String cho(String ten) {
        if (DRIVER.matcher(ten).find()) return "Đây là driver hoặc phần điều khiển thiết bị. Gỡ rồi màn hình, âm thanh hoặc chuột có thể chạy không đúng.";
        if (THU_VIEN.matcher(ten).find()) return "Đây là thư viện mà ứng dụng khác cần để chạy. Gỡ rồi một số ứng dụng và trò chơi có thể không mở được.";
        if (WINDOWS.matcher(ten).find()) return "Đây là một phần của Windows. Chỉ gỡ khi bạn biết chắc mình không cần.";
        return null;
    }
}
