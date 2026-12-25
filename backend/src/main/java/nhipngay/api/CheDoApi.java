package nhipngay.api;

import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Base64;
import java.util.function.Consumer;
import nhipngay.cong.CongNoiBo;
import nhipngay.luutru.Kho;
import nhipngay.windows.CheDo;
import nhipngay.windows.TuChay;

/** Chuyển giao diện Nhịp Ngày / Windows, tự chạy, thoát, hình nền tĩnh. */
public final class CheDoApi {
    private final CheDo cheDo;
    private final Kho kho;
    private final Consumer<Boolean> doi;
    private final Runnable thoat;

    public CheDoApi(CheDo cheDo, Kho kho, Consumer<Boolean> doi, Runnable thoat) {
        this.cheDo = cheDo;
        this.kho = kho;
        this.doi = doi;
        this.thoat = thoat;
    }

    public void dangKy(CongNoiBo cong) {
        cong.dangKy("GET che-do", v -> {
            JsonObject o = new JsonObject();
            o.addProperty("nhipNgay", cheDo.laNhipNgay());
            o.addProperty("tuChay", kho.bat("tuChay", true));
            o.addProperty("dangKyTuChay", TuChay.dangBat());
            o.addProperty("phienBan", System.getProperty("nhipngay.phien-ban", "đang phát triển"));
            return o;
        });
        cong.dangKy("POST che-do", v -> {
            doi.accept(v.getAsJsonObject().get("nhipNgay").getAsBoolean());
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST tu-chay", v -> {
            boolean bat = v.getAsJsonObject().get("bat").getAsBoolean();
            kho.ghi("tuChay", new JsonPrimitive(bat));
            TuChay.dat(bat);
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST thoat", v -> {
            thoat.run();
            return JsonNull.INSTANCE;
        });
        cong.dangKy("POST hinh-nen-tinh", v -> {
            cheDo.datHinhNen(Base64.getDecoder().decode(v.getAsJsonObject().get("jpg").getAsString()));
            return JsonNull.INSTANCE;
        });
    }
}
