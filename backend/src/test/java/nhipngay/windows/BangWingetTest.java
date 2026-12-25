package nhipngay.windows;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class BangWingetTest {
    @Test void bangThuongCoCotTrong() {
        List<String[]> b = BangWinget.doc("""
                Name                       Id                   Version Match        Source
                ---------------------------------------------------------------------------
                VLC                        XPDM1ZW6815MQM       Unknown              msstore
                VLC media player           VideoLAN.VLC         3.0.24  Moniker: vlc winget
                VLC media player (Nightly) VideoLAN.VLC.Nightly 4.0.0                winget
                """);
        assertEquals(3, b.size());
        assertArrayEquals(new String[] {"VLC", "XPDM1ZW6815MQM", "Unknown", "", "msstore"}, b.get(0));
        assertArrayEquals(new String[] {"VLC media player", "VideoLAN.VLC", "3.0.24", "Moniker: vlc", "winget"}, b.get(1));
    }

    @Test void chuHanChiemHaiO() {
        List<String[]> b = BangWinget.doc("""
                Name            Id                     Version       Match           Source
                ---------------------------------------------------------------------------
                WeChat          Tencent.WeChat         3.9.12.57     Tag: 微信       winget
                微信开发者工具  Tencent.WeixinDevTools 2.02.2612010  Tag: 微信       winget
                """);
        assertArrayEquals(new String[] {"微信开发者工具", "Tencent.WeixinDevTools", "2.02.2612010", "Tag: 微信", "winget"}, b.get(1));
    }

    @Test void tenCotTiengKhacVaTenCotHaiChu() {
        List<String[]> b = BangWinget.doc("""
                名称   ID          版本  可用
                -----------------------------
                企业Q  Tencent.QQ  9.1   9.2
                """);
        assertArrayEquals(new String[] {"企业Q", "Tencent.QQ", "9.1", "9.2"}, b.get(0));
        b = BangWinget.doc("""
                Tên gói          Mã      Phiên bản Bản mới
                ------------------------------------------
                Visual Studio    A.B     1.0.12345 2.0
                Cloudflare One   C.D     1.0.99999 3.0
                """);
        assertArrayEquals(new String[] {"Visual Studio", "A.B", "1.0.12345", "2.0"}, b.get(0));
    }

    @Test void boDongTongKetVaDocCaBangThuHai() {
        List<String[]> b = BangWinget.doc("""
                \r   - \r                       \rName                   Id                     Version      Available
                ----------------------------------------------------------------
                MySQL Workbench 8.0 CE Oracle.MySQLWorkbench  < 26.10.0.1  26.10.0.1
                Git                    Git.Git                2.55.0.5     2.56.1.2
                2 upgrades available.

                The following packages have an upgrade available, but require explicit targeting for upgrade:
                Name    Id      Version Available
                ---------------------------------
                Discord D.D     1.0     1.1
                """);
        assertEquals(List.of("Oracle.MySQLWorkbench", "Git.Git", "D.D"), b.stream().map(o -> o[1]).toList());
        assertEquals("< 26.10.0.1", b.get(0)[2]);
    }

    @Test void khongCoBangThiRong() {
        assertEquals(0, BangWinget.doc("No package found matching input criteria.\n").size());
        assertEquals(0, BangWinget.doc("").size());
    }

    @Test void hangLayTuMaGoiCuaNguonWinget() {
        String bang = "Name Id           Version\n------------------------\nVLC  VideoLAN.VLC Unknown\n";
        Winget.Goi g = Winget.doc(bang, "winget", false).get(0);
        assertEquals("VideoLAN", g.hang());
        assertEquals("", g.phienBan());
        assertEquals("", Winget.doc(bang, "msstore", false).get(0).hang());
    }

    @Test void chiTietTheoThuTuDongKhongTheoTenMuc() {
        Winget.Goi g = Winget.doc("Name Id  Version\n----------------\nVLC  X.Y Unknown\n", "msstore", false).get(0);
        Winget.Goi ct = Winget.docChiTiet("Agreement: x\n已找到 VLC [X.Y]\n版本： 3.0.23\n发布者： VideoLAN\n", g);
        assertEquals("VideoLAN", ct.hang());
        assertEquals("3.0.23", ct.phienBan());
    }

    @Test void tuKhoaKhongPhaVoThamSo() {
        assertEquals("a b", Winget.lamSach(" a\"b\\\\ "));
        assertEquals("--help", Winget.lamSach("--help"));
    }

    @Test void doanBuocDangChay() {
        ChayWinget.Buoc b = ChayWinget.Buoc.CHUAN_BI;
        b = ChayWinget.tiep(b, "  Terms of Transaction: https://aka.ms/x");
        assertEquals(ChayWinget.Buoc.CHUAN_BI, b);
        b = ChayWinget.tiep(b, "正在下载 https://vi-du.vn/a.exe");
        assertEquals(ChayWinget.Buoc.TAI, b);
        b = ChayWinget.tiep(b, "  ██▒▒  1.2 MB / 3 MB");
        assertEquals(ChayWinget.Buoc.TAI, b);
        assertEquals(ChayWinget.Buoc.CAI, ChayWinget.tiep(b, "Successfully verified installer hash"));
    }
}
