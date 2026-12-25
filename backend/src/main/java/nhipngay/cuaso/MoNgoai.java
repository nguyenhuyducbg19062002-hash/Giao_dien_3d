package nhipngay.cuaso;

import java.awt.Desktop;
import java.net.URI;
import java.util.Set;

/** Mở liên kết bằng ứng dụng khác trên máy. Chỉ các loại liên kết đã biết là an toàn. */
public final class MoNgoai {
    private static final Set<String> CHO_PHEP = Set.of("https", "ms-settings", "spotify", "ms-availablenetworks", "ms-screenclip");

    private MoNgoai() {}

    public static boolean mo(String url) {
        try {
            URI u = URI.create(url);
            if (u.getScheme() == null || !CHO_PHEP.contains(u.getScheme().toLowerCase(java.util.Locale.ROOT))) return false;
            Desktop.getDesktop().browse(u);
            return true;
        } catch (Exception e) {
            System.err.println("Không mở được liên kết: " + e.getMessage());
            return false;
        }
    }
}
