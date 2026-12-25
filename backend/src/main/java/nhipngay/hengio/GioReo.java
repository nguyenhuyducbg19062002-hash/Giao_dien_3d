package nhipngay.hengio;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

/** Tính các lần reo của một mục trong cauHinh.baoThuc. Không có lần nào thì trả -1. Thứ: 0 là Chủ Nhật. */
final class GioReo {
    static final long KHONG = -1;

    private GioReo() {}

    static boolean lap(JsonObject x) {
        return !DocJson.mang(x, "ngay").isEmpty();
    }

    /** Lần reo gần nhất không muộn hơn den. */
    static long lanCuoi(JsonObject x, long den, ZoneId mui) {
        if (!lap(x)) {
            long luc = DocJson.so(x, "luc", KHONG);
            return luc <= den ? luc : KHONG;
        }
        return tim(x, den, mui, -1);
    }

    /** Lần reo đầu tiên sau tu. */
    static long keTiep(JsonObject x, long tu, ZoneId mui) {
        if (!lap(x)) {
            long luc = DocJson.so(x, "luc", KHONG);
            return luc > tu ? luc : KHONG;
        }
        return tim(x, tu, mui, 1);
    }

    private static long tim(JsonObject x, long moc, ZoneId mui, int huong) {
        LocalTime gio = gio(x);
        JsonArray thu = DocJson.mang(x, "ngay");
        if (gio == null) return KHONG;
        LocalDate homNay = Instant.ofEpochMilli(moc).atZone(mui).toLocalDate();
        for (int i = 0; i < 8; i++) {
            LocalDate d = homNay.plusDays((long) i * huong);
            long t = d.atTime(gio).atZone(mui).toInstant().toEpochMilli();
            if ((huong > 0 ? t > moc : t <= moc) && DocJson.co(thu, d.getDayOfWeek().getValue() % 7)) return t;
        }
        return KHONG;
    }

    private static LocalTime gio(JsonObject x) {
        try {
            return LocalTime.parse(DocJson.chu(x, "time", ""));
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
