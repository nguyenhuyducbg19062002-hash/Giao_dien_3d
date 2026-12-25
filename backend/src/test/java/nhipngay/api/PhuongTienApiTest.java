package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import nhipngay.cong.CongNoiBo.YeuCauSai;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PhuongTienApiTest {
    private static final String MA = "37i9dQZF1DXcBWIGoYBM5M";

    @Test void nhanLienKetSaoChepTuSpotify() {
        String dung = "spotify:playlist:" + MA;
        assertEquals(dung, PhuongTienApi.maSpotify(" https://open.spotify.com/playlist/" + MA + "?si=abc123 "));
        assertEquals(dung, PhuongTienApi.maSpotify("https://open.spotify.com/intl-vi/playlist/" + MA));
        assertEquals(dung, PhuongTienApi.maSpotify("https://open.spotify.com/embed/playlist/" + MA));
        assertEquals("spotify:track:" + MA, PhuongTienApi.maSpotify("spotify:track:" + MA));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "calc.exe", "http://open.spotify.com/track/" + MA, "https://open.spotify.com.xau.vn/track/" + MA, "https://xau.vn/https://open.spotify.com/track/" + MA,
        "https://open.spotify.com@xau.vn/track/" + MA, "spotify:track:" + MA + " --x", "spotify:user:" + MA, "spotify:track:../x", "https://open.spotify.com/track/ngan", "https://open.spotify.com/track/" + MA + "?a b", "file:///C:/x"})
    void tuChoiLienKetLa(String s) {
        assertThrows(YeuCauSai.class, () -> PhuongTienApi.maSpotify(s));
    }
}
