# Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)

Giao diện theo bản mẫu `D:\IT\NhipNgay\mau-thiet-ke-3`. Spec này chỉ ghi cách biến nó thành app thật.

## 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này)

| Việc cần biết | Kết quả |
|---|---|
| Java hiện được bản mẫu và hình nền anime | Được. Nhân Chromium 152 nhúng trong Java 17, 102 hình/giây ở 1920×1080, dùng card RTX 3050 |
| Cửa sổ nằm sát hình nền, dưới mọi ứng dụng | Được, chỉ còn cửa sổ nền của Windows nằm dưới nó |
| Thời gian mở | Khoảng 1,3 giây; lần đầu sau khi cài lâu hơn (đã đo 44 giây, gồm tải và giải nén nhân Chromium; bản đóng gói sẽ kèm sẵn) |
| Bộ nhớ | Khoảng 550 MB với hình nền Sukuna trên một màn hình |
| Dung lượng nhân Chromium | 372 MB |
| Độ sáng | Đọc được cả màn hình laptop và màn hình rời; chưa thử chỉnh |

Chưa kiểm: hai màn hình cùng lúc, phím Windows + D, thanh ứng dụng trong suốt nổi trên ứng dụng khác, chạy sau khi khởi động lại máy thật.

## 2. Kiến trúc

- `frontend/`: Vue 3 + Vite, build vào `backend/src/main/resources/static`. Mọi lệnh gọi Java đi qua `api.js`.
- `backend/`: Java 17, Maven, không dùng Spring (app chạy thường trực nên cần nhẹ). JCEF để hiện giao diện, JNA để gọi Windows.
- Giao diện nói chuyện với Java qua cổng nội bộ `127.0.0.1`, có mã bí mật đổi mỗi lần chạy, vì cổng này tắt được máy và ứng dụng.
- Cửa sổ: một lớp nền cho mỗi màn hình; một thanh ứng dụng nổi ở màn hình chính; bảng (menu, khay, cài đặt) mở khi cần.
- Dữ liệu ở `%APPDATA%\NhipNgay`: ghi ra tệp tạm rồi đổi tên, giữ một bản trước đó để mất điện không hỏng cấu hình.
- Đóng gói: `build-package.bat` ra bộ cài `dist/NhipNgay-Setup-<phiên bản>.exe` (Inno Setup, cài cho tài khoản này, không cần quyền quản trị), có sẵn Java và Chromium.

## 3. Ba yêu cầu bắt buộc

### 3.1 Bật máy lại là đúng như cũ
- App đăng ký tự chạy cùng Windows cho tài khoản này (thấy và tắt được trong Task Manager, mục Startup).
- Mọi thay đổi (giao diện, bố cục, thanh ứng dụng, báo thức, lịch) lưu ngay, mở lại là áp dụng luôn, không hỏi.
- App đặt luôn hình nền thật của Windows thành ảnh tĩnh của giao diện đang dùng, nên lúc app chưa kịp chạy hoặc đã tắt, màn hình vẫn là hình đó. Hình nền cũ được giữ lại để trả về.

**Đạt khi:** đổi giao diện và bố cục, khởi động lại máy, không bấm gì mà màn hình giống hệt trước khi tắt.

### 3.2 Phím tắt Windows dùng được hết
- App không chặn và không đổi phím nào. Phím Windows vẫn mở menu Start gốc; menu mới mở bằng nút Nhịp Ngày.
- **Đạt khi:** thử từng phím và đều chạy như lúc chưa cài app: Windows, Windows + D, E, L, R, V, S, I, Tab, mũi tên, Z, Shift + S, số 1 đến 9, dấu chấm; Alt + Tab; Alt + F4; Ctrl + Shift + Esc.

### 3.3 Chuyển về giao diện Windows
- Nút trong Cài đặt và trong biểu tượng của app ở khay Windows. Bấm là hiện lại thanh tác vụ, hình nền cũ và biểu tượng màn hình; bấm lần nữa là quay lại. App nhớ lựa chọn này qua lần khởi động sau.
- App bị tắt đột ngột: lần chạy sau tự sửa; ngoài ra có `Khoi-phuc-Windows.bat` chạy độc lập, không cần app.
- Gỡ app trả lại mọi thứ, xóa đăng ký tự chạy, hỏi trước khi xóa lịch và báo thức.

**Đạt khi:** so sánh trước và sau khi chuyển về, cấu hình Windows giống hệt; tắt nóng app rồi chạy tệp khôi phục thì thanh tác vụ hiện lại.

### 3.4 Cài bản mới và cập nhật
- Cài bản mới: tự tắt app đang chạy, xóa sạch tệp chương trình và bộ nhớ tạm của bản cũ rồi mới chép bản mới, xong tự mở lại.
- Cài đặt, lịch, báo thức và ảnh đã tải lên **mặc định giữ lại**. Bộ cài có ô "Xóa cả cài đặt, lịch và báo thức cũ", mặc định không tích.
- Cài đặt → Cập nhật: xem phiên bản, chọn tệp `NhipNgay-Setup-*.exe` mới để nâng cấp.

**Đạt khi:** cài 0.1.0, đặt một tệp lạ vào thư mục chương trình, cài 0.1.1: tệp lạ biến mất, cấu hình còn nguyên. Tích ô xóa thì cấu hình về mặc định.

## 4. Các giai đoạn

Mỗi giai đoạn dùng được ngay, có video chạy thật.

1. **Nền tảng:** khung Vue + Java, lớp nền trên hai màn hình, lưu cấu hình, tự chạy, chuyển về Windows, khôi phục, đóng gói.
2. **Giao diện:** đủ 12 giao diện, tải ảnh / video / gói web lên, thanh ứng dụng, menu mới, bố cục, màn hình chờ, Cài đặt.
3. **Hệ thống:** ứng dụng thật, tệp thật (xóa thì vào Thùng rác), độ sáng, âm lượng, pin, mạng, ứng dụng chạy ngầm, nguồn, bộ ứng dụng chia màn hình.
4. **Lịch và âm thanh:** lịch theo giờ, bài tập, báo thức, nhắc nhở, nhạc báo thức, Spotify, terminal.

### Lịch: kéo thả khoảng thời gian (mẫu: `mau-thiet-ke-3/lich.html`)
- Kéo trên khoảng trống (xuôi hoặc ngược) tạo lịch đúng khoảng giờ đó, con trỏ vào sẵn ô tên. Bấm một cái tạo lịch 60 phút.
- Kéo mép trên / mép dưới đổi giờ bắt đầu / kết thúc; kéo thân để dời giờ, ở chế độ tuần dời được sang ngày khác.
- Bước 15 phút, ngắn nhất 15 phút, hiện giờ và độ dài khi đang kéo, tự cuộn ở mép, Escape để hủy.

## 5. Tiết kiệm máy

- Dừng vẽ khi bị che kín, khi chơi game toàn màn hình, khi khóa máy. Dùng pin thì giảm số hình mỗi giây.
- **Đạt khi:** mở ứng dụng toàn màn hình thì app gần như không dùng card đồ họa.

## 6. Bộ kiểm

Một lệnh `kiem.mjs <mục đích>`: `cau-hinh`, `man-hinh`, `phim-tat`, `khoi-phuc`, `he-thong`. Chạy trên app đã đóng gói, quay video vào `docs/video/`. Phần logic Java có test riêng chạy khi build. Khởi động lại máy thật do chủ dự án bấm.

## 7. Không làm trong bản 0.1

- Thay màn hình khóa có mật khẩu của Windows; màn hình chờ là của riêng app.
- Báo thức khi máy đã tắt hẳn.
- Sửa giao diện bên trong Cài đặt gốc của Windows.
- Bán hoặc phát hành cho người khác.
