package nhipngay.windows;

import com.sun.jna.platform.win32.COM.Wbemcli.IWbemClassObject;
import com.sun.jna.platform.win32.COM.Wbemcli.IWbemServices;
import com.sun.jna.platform.win32.COM.WbemcliUtil;
import com.sun.jna.platform.win32.COM.WbemcliUtil.WmiQuery;
import com.sun.jna.platform.win32.COM.WbemcliUtil.WmiResult;
import com.sun.jna.platform.win32.Variant.VARIANT;
import com.sun.jna.platform.win32.WTypes.BSTR;
import com.sun.jna.platform.win32.OleAuto;
import java.util.ArrayList;
import java.util.List;

/** Độ sáng màn hình gắn liền máy, qua WMI. */
final class DoSangLaptop {
    /** ma dạng "AUOAF90\\4&26abd569&0&UID8388688", khớp với mã ở DoSangManRoi. */
    record Doc(String ma, int muc) {}

    private enum Cot { INSTANCENAME, CURRENTBRIGHTNESS }

    private static final String VUNG = "ROOT\\WMI";
    private static final String LOP = "WmiMonitorBrightnessMethods";
    private static final String HAM = "WmiSetBrightness";

    private DoSangLaptop() {}

    static List<Doc> doc() {
        try (Com com = new Com()) {
            WmiResult<Cot> r = new WmiQuery<>(VUNG, "WmiMonitorBrightness", Cot.class).execute();
            List<Doc> ra = new ArrayList<>();
            for (int i = 0; i < r.getResultCount(); i++)
                ra.add(new Doc(ma((String) r.getValue(Cot.INSTANCENAME, i)), ((Number) r.getValue(Cot.CURRENTBRIGHTNESS, i)).intValue() & 0xff));
            return ra;
        }
    }

    static String ma(String tenWmi) {
        return tenWmi.replaceFirst("^DISPLAY\\\\", "").replaceFirst("_\\d+$", "");
    }

    static void dat(String ma, int muc) {
        if (doc().stream().noneMatch(d -> d.ma().equals(ma))) throw new LoiWindows("Không còn thấy màn hình laptop");
        try (Com com = new Com()) {
            IWbemServices dv = WbemcliUtil.connectServer(VUNG);
            IWbemClassObject lop = null;
            IWbemClassObject mau = null;
            IWbemClassObject vao = null;
            BSTR doiTuong = OleAuto.INSTANCE.SysAllocString(LOP + ".InstanceName=\"DISPLAY\\\\" + ma.replace("\\", "\\\\") + "_0\"");
            BSTR ham = OleAuto.INSTANCE.SysAllocString(HAM);
            try {
                lop = dv.GetObject(LOP, 0, null);
                mau = lop.GetMethod(HAM);
                vao = mau.SpawnInstance();
                Com.phai(vao.Put("Timeout", 0, new VARIANT(0), 0).intValue(), "đặt Timeout");
                Com.phai(vao.Put("Brightness", 0, new VARIANT((byte) muc), 0).intValue(), "đặt Brightness");
                Com.phai(dv.ExecMethod(doiTuong, ham, 0, null, vao.getPointer(), null, null).intValue(), "chỉnh độ sáng");
            } finally {
                OleAuto.INSTANCE.SysFreeString(doiTuong);
                OleAuto.INSTANCE.SysFreeString(ham);
                for (IWbemClassObject o : new IWbemClassObject[] {vao, mau, lop}) if (o != null) o.Release();
                dv.Release();
            }
        }
    }
}
