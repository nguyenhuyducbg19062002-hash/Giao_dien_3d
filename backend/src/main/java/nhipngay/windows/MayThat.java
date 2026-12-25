package nhipngay.windows;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Advapi32;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinUser;
import java.io.IOException;
import java.util.List;

/** Phần chạm vào máy thật của Nguon. Không có bài kiểm tự động nào được gọi lớp này. */
final class MayThat implements Nguon.May {
    private static final int LENH_HE_THONG = 0x112;
    private static final int NGUON_MAN_HINH = 0xF170;
    private static final int TAT_MAN_HINH = 2;

    @Override
    public void chay(List<String> lenh) {
        try {
            new ProcessBuilder(lenh).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        } catch (IOException e) {
            throw new LoiWindows("Windows không chạy được lệnh này");
        }
    }

    @Override
    public void khoa() {
        if (!User32.INSTANCE.LockWorkStation().booleanValue()) throw new LoiWindows("Windows không cho khóa máy");
    }

    /** Máy đời mới (S0) ngủ khi tắt màn hình; SetSuspendState chỉ dành cho máy có kiểu ngủ S3. */
    @Override
    public void ngu() {
        if (kieuNgu().hienDai()) {
            WinHeThong.User32.GOI.SendNotifyMessage(WinUser.HWND_BROADCAST, LENH_HE_THONG, Pointer.createConstant(NGUON_MAN_HINH), Pointer.createConstant(TAT_MAN_HINH));
            return;
        }
        xinQuyenTat();
        if (WinHeThong.Powrprof.GOI.SetSuspendState((byte) 0, (byte) 0, (byte) 0) == 0) throw new LoiWindows("Windows không cho máy ngủ");
    }

    @Override
    public Nguon.KieuNgu kieuNgu() {
        try (Memory m = new Memory(128)) {
            m.clear();
            if (WinHeThong.Powrprof.GOI.GetPwrCapabilities(m) == 0) return new Nguon.KieuNgu(false, false);
            // SYSTEM_POWER_CAPABILITIES: SystemS4, HiberFilePresent, AoAc
            return new Nguon.KieuNgu(m.getByte(20) != 0, m.getByte(6) != 0 && m.getByte(8) != 0);
        }
    }

    private static void xinQuyenTat() {
        WinNT.HANDLEByReference the = new WinNT.HANDLEByReference();
        if (!Advapi32.INSTANCE.OpenProcessToken(Kernel32.INSTANCE.GetCurrentProcess(), WinNT.TOKEN_ADJUST_PRIVILEGES | WinNT.TOKEN_QUERY, the)) return;
        try {
            WinNT.TOKEN_PRIVILEGES q = new WinNT.TOKEN_PRIVILEGES(1);
            WinNT.LUID ma = new WinNT.LUID();
            if (!Advapi32.INSTANCE.LookupPrivilegeValue(null, WinNT.SE_SHUTDOWN_NAME, ma)) return;
            q.Privileges[0] = new WinNT.LUID_AND_ATTRIBUTES(ma, new com.sun.jna.platform.win32.WinDef.DWORD(WinNT.SE_PRIVILEGE_ENABLED));
            Advapi32.INSTANCE.AdjustTokenPrivileges(the.getValue(), false, q, 0, null, null);
        } finally {
            Kernel32.INSTANCE.CloseHandle(the.getValue());
        }
    }
}
