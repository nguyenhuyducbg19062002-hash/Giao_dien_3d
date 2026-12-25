package nhipngay.hengio;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import nhipngay.luutru.Kho;

/** Đọc cấu hình do giao diện ghi: thiếu hoặc sai kiểu thì lấy mặc định, để một mục hỏng không chặn các mục khác. */
final class DocJson {
    private DocJson() {}

    static String chu(JsonObject o, String khoa, String macDinh) {
        JsonElement e = o.get(khoa);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : macDinh;
    }

    static long so(JsonObject o, String khoa, long macDinh) {
        JsonElement e = o.get(khoa);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsLong() : macDinh;
    }

    static boolean dung(JsonObject o, String khoa, boolean macDinh) {
        JsonElement e = o.get(khoa);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : macDinh;
    }

    static JsonArray mang(JsonObject o, String khoa) {
        JsonElement e = o.get(khoa);
        return e != null && e.isJsonArray() ? e.getAsJsonArray() : new JsonArray();
    }

    static JsonObject doiTuong(JsonElement e) {
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
    }

    static List<JsonObject> cacMuc(JsonElement e) {
        List<JsonObject> ra = new ArrayList<>();
        if (e != null && e.isJsonArray())
            for (JsonElement x : e.getAsJsonArray()) if (x.isJsonObject()) ra.add(x.getAsJsonObject());
        return ra;
    }

    static JsonArray thanhMang(List<JsonObject> ds) {
        JsonArray ra = new JsonArray();
        ds.forEach(ra::add);
        return ra;
    }

    /** Ổ đĩa đầy hay tệp đang bị khóa thì chuông vẫn phải reo, chỉ ghi lại lỗi. */
    static void ghiNeuDuoc(Kho kho, String khoa, JsonElement giaTri) {
        try {
            kho.ghi(khoa, giaTri);
        } catch (UncheckedIOException e) {
            System.err.println(e.getMessage() + ": " + e.getCause());
        }
    }

    /** Mảng số nguyên có chứa n không. */
    static boolean co(JsonArray a, int n) {
        for (JsonElement e : a) if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() && e.getAsInt() == n) return true;
        return false;
    }
}
