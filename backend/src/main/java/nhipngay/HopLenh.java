package nhipngay;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Chỉ cho một bản chạy, và cho lần chạy sau gửi lệnh tới bản đang chạy qua một tệp nhỏ. */
final class HopLenh {
    private final Path khoa;
    private final Path lenh;
    private FileLock giu;

    HopLenh(Path thuMuc) {
        khoa = thuMuc.resolve("dang-chay.khoa");
        lenh = thuMuc.resolve("lenh.txt");
    }

    boolean giuQuyenChay() throws IOException {
        Files.createDirectories(khoa.getParent());
        FileChannel k = FileChannel.open(khoa, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        giu = k.tryLock();
        if (giu == null) k.close();
        else Files.deleteIfExists(lenh);
        return giu != null;
    }

    void gui(String viec) throws IOException {
        Files.writeString(lenh, viec);
    }

    String nhan() {
        try {
            if (!Files.exists(lenh)) return "";
            String s = Files.readString(lenh).strip();
            Files.delete(lenh);
            return s;
        } catch (IOException e) {
            return "";
        }
    }

    /** true khi không còn bản nào chạy. */
    boolean tatBanDangChay() throws IOException, InterruptedException {
        for (int i = 0; i < 40; i++) {
            if (giuQuyenChay()) {
                giu.release();
                return true;
            }
            if (i == 0) gui("tat");
            Thread.sleep(500);
        }
        return false;
    }
}
