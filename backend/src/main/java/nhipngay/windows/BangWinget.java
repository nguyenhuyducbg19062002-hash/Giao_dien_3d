package nhipngay.windows;

import java.util.ArrayList;
import java.util.List;

/**
 * Đọc bảng winget in ra. Cột canh theo số ô hiển thị (chữ Hán, Hàn chiếm hai ô) và tên cột đổi theo ngôn ngữ Windows,
 * nên chỉ dựa vào vị trí: dòng ngay trên hàng gạch ngang cho biết mỗi cột bắt đầu ở đâu.
 */
final class BangWinget {
    private static final int[] LECH = {0, -1, 1, -2, 2};

    private BangWinget() {}

    /** Mỗi dòng là các ô đã bỏ khoảng trắng; cột 0 là tên, 1 là mã gói, 2 là phiên bản, 3 (nếu có) tùy lệnh. */
    static List<String[]> doc(String chu) {
        List<String[]> ra = new ArrayList<>();
        String[] dong = chu.split("\\r?\\n");
        for (int i = 0; i < dong.length; i++) dong[i] = dong[i].substring(dong[i].lastIndexOf('\r') + 1).stripTrailing();
        for (int i = 1; i < dong.length; i++) {
            if (!dong[i].matches("-{10,}")) continue;
            List<O> than = new ArrayList<>();
            int j = i + 1;
            for (; j < dong.length && !dong[j].isBlank(); j++) than.add(new O(dong[j]));
            int[] cot = cot(new O(dong[i - 1]), than);
            for (O d : than) {
                String[] o = cot.length < 3 ? null : tach(d, cot);
                if (o != null) ra.add(o);
            }
            i = j - 1;
        }
        return ra;
    }

    /** Tên cột có thể gồm nhiều chữ: chỗ nào phần lớn các dòng có chữ liền qua, hoặc không dòng nào có chữ, thì không phải đầu cột. */
    private static int[] cot(O dau, List<O> than) {
        List<Integer> ra = new ArrayList<>();
        for (int c = 0; c < dau.rong(); c++) {
            int cho = c;
            if (dau.trong(c) || c > 0 && !dau.trong(c - 1)) continue;
            boolean coChu = than.stream().anyMatch(d -> !d.trong(cho));
            if (c == 0 || coChu && than.stream().filter(d -> d.trong(cho - 1)).count() * 5 >= than.size() * 4L) ra.add(c);
        }
        return ra.stream().mapToInt(Integer::intValue).toArray();
    }

    /** null khi dòng không thuộc bảng (câu tổng kết ở cuối). Ký tự lạ có thể làm lệch một hai ô. */
    private static String[] tach(O d, int[] cot) {
        for (int lech : LECH) {
            String[] o = new String[cot.length];
            boolean khop = true;
            for (int k = 0; k < cot.length && khop; k++) {
                int tu = k == 0 ? 0 : cot[k] + lech;
                o[k] = d.lay(tu, k + 1 < cot.length ? cot[k + 1] + lech : Integer.MAX_VALUE);
                khop = k == 0 || d.trong(tu - 1) && (o[k].isEmpty() || !d.trong(tu));
            }
            if (khop && !o[0].isEmpty() && !o[1].isEmpty() && o[1].indexOf(' ') < 0) return o;
        }
        return null;
    }

    /** Một dòng nhìn theo ô hiển thị: viTri[ô] là chỗ của ký tự chiếm ô đó. */
    private static final class O {
        private final String chu;
        private final List<Integer> viTri = new ArrayList<>();

        O(String chu) {
            this.chu = chu;
            for (int i = 0; i < chu.length(); i += Character.charCount(chu.codePointAt(i)))
                for (int n = rong(chu.codePointAt(i)); n > 0; n--) viTri.add(i);
        }

        int rong() {
            return viTri.size();
        }

        boolean trong(int o) {
            return o < 0 || o >= viTri.size() || chu.charAt(viTri.get(o)) == ' ';
        }

        String lay(int tu, int den) {
            if (tu >= viTri.size()) return "";
            return chu.substring(viTri.get(tu), den >= viTri.size() ? chu.length() : viTri.get(den)).strip();
        }

        private static int rong(int c) {
            int loai = Character.getType(c);
            if (loai == Character.NON_SPACING_MARK || loai == Character.ENCLOSING_MARK || loai == Character.FORMAT) return 0;
            boolean doi = c >= 0x1100 && c <= 0x115F || c >= 0x2E80 && c <= 0x303E || c >= 0x3041 && c <= 0xA4CF || c >= 0xAC00 && c <= 0xD7A3
                    || c >= 0xF900 && c <= 0xFAFF || c >= 0xFE30 && c <= 0xFE6F || c >= 0xFF00 && c <= 0xFF60 || c >= 0xFFE0 && c <= 0xFFE6
                    || c >= 0x1F300 && c <= 0x1F64F || c >= 0x1F900 && c <= 0x1F9FF || c >= 0x20000 && c <= 0x3FFFD;
            return doi ? 2 : 1;
        }
    }
}
