package nhipngay.hengio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Lịch nào cần nhắc trong một khoảng giờ. Cấu trúc và cách lặp giống frontend/src/tinh-nang/lich/du-lieu.js. */
final class LichNhac {
    record Nhac(String id, String ten, String hinh, long batDau) {}

    private static final long PHUT = 60_000;
    private static final long NGAY = 24 * 60 * PHUT;
    private static final Map<String, String> HINH = Map.of("gym", "dumbbell", "meal", "utensils", "work", "briefcase", "study", "book-open", "me", "heart");

    private LichNhac() {}

    static boolean coTrongNgay(JsonObject l, LocalDate ngay) {
        LocalDate dau = LocalDate.parse(DocJson.chu(l, "ngay", ""));
        if (ngay.isBefore(dau) || DocJson.mang(l, "boQua").contains(new JsonPrimitive(ngay.toString()))) return false;
        if (ngay.equals(dau)) return true;
        JsonElement lap = l.get("lap");
        if (lap == null) return false;
        if (lap.isJsonArray()) return DocJson.co(lap.getAsJsonArray(), ngay.getDayOfWeek().getValue() % 7);
        String kieu = DocJson.chu(l, "lap", "");
        return kieu.equals("ngay") || kieu.equals("tuan") && ngay.getDayOfWeek() == dau.getDayOfWeek();
    }

    /** Các lịch có giờ nhắc (bắt đầu trừ truoc phút) nằm sau tu và không muộn hơn den; lùi nhiều nhất một ngày. */
    static List<Nhac> canNhac(JsonElement lich, long truoc, long tu, long den, ZoneId mui) {
        long lui = truoc * PHUT;
        long tuThat = Math.max(tu, den - NGAY);
        LocalDate ngayDau = ngay(tuThat + lui, mui);
        LocalDate ngayCuoi = ngay(den + lui, mui);
        List<Nhac> ra = new ArrayList<>();
        for (JsonObject l : DocJson.cacMuc(lich)) {
            try {
                for (LocalDate d = ngayDau; !d.isAfter(ngayCuoi); d = d.plusDays(1)) {
                    long batDau = d.atStartOfDay().plusMinutes(l.get("bd").getAsLong()).atZone(mui).toInstant().toEpochMilli();
                    if (batDau - lui > tuThat && batDau - lui <= den && coTrongNgay(l, d)) ra.add(nhac(l, batDau));
                }
            } catch (DateTimeException | IllegalStateException | NullPointerException | UnsupportedOperationException | NumberFormatException boQuaLichHong) {
                continue;
            }
        }
        ra.sort(Comparator.comparingLong(Nhac::batDau));
        return ra;
    }

    private static Nhac nhac(JsonObject l, long batDau) {
        String ten = DocJson.chu(l, "ten", "").strip();
        return new Nhac(DocJson.chu(l, "id", ""), ten.isEmpty() ? "Lịch" : ten, HINH.getOrDefault(DocJson.chu(l, "loai", ""), "calendar-days"), batDau);
    }

    private static LocalDate ngay(long t, ZoneId mui) {
        return Instant.ofEpochMilli(t).atZone(mui).toLocalDate();
    }
}
