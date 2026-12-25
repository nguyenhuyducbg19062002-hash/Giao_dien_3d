package nhipngay.windows;

import java.util.List;

/** Khóa, đăng xuất, ngủ, khởi động lại, tắt máy. */
public final class Nguon {
    /** hienDai: máy ngủ kiểu S0. nguDong: có bật ngủ đông. */
    record KieuNgu(boolean hienDai, boolean nguDong) {}

    /** Tách phần chạm vào máy để kiểm được mà không tắt máy. */
    interface May {
        void chay(List<String> lenh);

        void khoa();

        void ngu();

        KieuNgu kieuNgu();
    }

    private static final String SHUTDOWN = System.getenv().getOrDefault("SystemRoot", "C:\\Windows") + "\\System32\\shutdown.exe";
    private final May may;

    public Nguon() {
        this(new MayThat());
    }

    Nguon(May may) {
        this.may = may;
    }

    public void lam(String viec) {
        switch (viec) {
            case "khoa" -> may.khoa();
            case "ngu" -> may.ngu();
            case "ngu-dong" -> {
                if (!may.kieuNgu().nguDong()) throw new LoiWindows("Máy này chưa bật ngủ đông");
                may.chay(List.of(SHUTDOWN, "/h"));
            }
            case "dang-xuat" -> may.chay(List.of(SHUTDOWN, "/l"));
            case "khoi-dong-lai" -> may.chay(List.of(SHUTDOWN, "/r", "/t", "0"));
            case "tat" -> may.chay(List.of(SHUTDOWN, "/s", "/t", "0"));
            default -> throw new LoiWindows("Không có việc nguồn " + viec);
        }
    }
}
