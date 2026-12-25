package nhipngay.api;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.Set;
import nhipngay.cong.CongNoiBo;
import nhipngay.cong.CongNoiBo.YeuCauSai;
import nhipngay.luutru.Kho;

/** Đọc và lưu cấu hình. Lưu xong mọi cửa sổ đều nhận được giá trị mới. */
public final class CauHinhApi {
    static final Set<String> KHOA = Set.of("giaoDien", "boCuc", "dock", "manHinhCho", "lich", "viecChuaXep", "baoThuc", "thongBao", "nhomUngDung", "boUngDung", "giuChayNgam", "giaoDienTaiLen", "terminal", "khayTep", "anhSangDem", "nhac");
    private final Kho kho;

    public CauHinhApi(Kho kho) {
        this.kho = kho;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET cau-hinh", v -> kho.tatCa());
        cong.dangKy("PUT cau-hinh", v -> {
            JsonObject o = v.getAsJsonObject();
            String khoa = o.get("khoa").getAsString();
            if (!KHOA.contains(khoa)) throw new YeuCauSai("Không có mục cấu hình " + khoa);
            kho.ghi(khoa, o.get("giaTri"));
            return JsonNull.INSTANCE;
        });
    }
}
