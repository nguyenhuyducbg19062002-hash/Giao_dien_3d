# Bài học từ lỗi đã gặp

Đọc trước khi code. Mỗi lỗi sửa xong thêm một dòng; cột cuối là bài kiểm bắt được lỗi đó (`tệp > tên bài`). `cong-cu/bai-hoc.mjs` kiểm bài đó có thật.

| Lỗi | Vì sao | Từ nay | Bài kiểm |
|---|---|---|---|
| Tệp cấu hình ghi dở khi mất điện làm mất hết cài đặt | Ghi đè thẳng lên tệp cũ | Ghi tệp tạm rồi đổi tên, giữ bản trước | `backend/src/test/java/nhipngay/luutru/KhoTest.java > tepHongThiLayBanTruocVaGiuTepHong` |
| Bản cũ thiếu trường mới làm giao diện lỗi | Đọc thẳng dữ liệu đã lưu | Luôn trộn với `MAC_DINH` | `frontend/src/chung/cau-hinh.test.js > bản cũ thiếu trường mới thì lấy mặc định, giữ trường đã chọn` |
| Chuông không reo khi không ghi được tệp | Lưu cấu hình trước rồi mới reo | Reo trước, lưu sau, lỗi ghi chỉ vào nhật ký | `backend/src/test/java/nhipngay/hengio/BoHenGioTest.java > khongLuuDuocVanReoVaKhongReoLapLai` |
| Gom lệnh kéo thanh trượt trả về null khi lệnh ghi xong ngay | Trả về trường đã bị luồng ghi xóa | Giữ kết quả trong biến riêng rồi mới giao việc | `backend/src/test/java/nhipngay/windows/GomLenhTest.java > ghiHongThiNguoiGoiBiet` |
| Chia màn hình không xếp được File Explorer | Lối tắt của nó trỏ tới mã lớp, không tới tệp exe | Ghép riêng với explorer.exe | `backend/src/test/java/nhipngay/windows/UngDungTest.java > nhanRaFileExplorer` |
| Kéo đổi chỗ làm mất ứng dụng ghim chưa tải xong | Lưu lại chỉ các ô đang thấy | Ghép với danh sách cũ trước khi lưu | `frontend/src/tinh-nang/thanh/keo-dock.test.js > kéo đổi chỗ không làm mất ứng dụng ghim đang chưa hiện` |
| Biểu tượng đang mở nhảy chỗ khi đổi cửa sổ | Dùng thẳng thứ tự Windows trả về | Giữ thứ tự cũ, ứng dụng mới đứng cuối | `frontend/src/tinh-nang/thanh/dang-chay.test.js > đổi cửa sổ đang dùng không làm biểu tượng nhảy chỗ` |
| Đang gõ tên lịch mà kéo luôn thì mất tên | Kéo bắt đầu trước khi ô tên kịp lưu | Mọi thao tác đổi danh sách lưu chữ đang gõ trước | `frontend/src/tinh-nang/lich/kho-lich.test.js > đang gõ dở mà tạo lịch khác thì tên vẫn được lưu` |
| Thoát app thỉnh thoảng treo, tiến trình còn giữ khóa tệp, cài bản mới sẽ kẹt | System.exit chờ AWT dọn cửa sổ, AWT lại chờ Chromium | Dọn có hạn giờ rồi kết thúc tiến trình dứt khoát | `kiem/viec/khoi-phuc.mjs > bật rồi thoát 5 lần liền, lần nào cũng thoát hẳn` |
| Lệnh hỏi người dùng nhưng terminal im lặng | Read-Host viết câu hỏi ra cửa sổ console ẩn | Tự viết câu hỏi ra đường ra chuẩn, chạy -NonInteractive | `backend/src/test/java/nhipngay/api/TerminalApiTest.java > traLoiChuongTrinhDangHoi` |
| Lệnh PowerShell lỗi mà báo mã 0 | Gộp lỗi vào Out-Default làm HadErrors và $? sai | Đọc $? ngay sau lệnh của người dùng | `backend/src/test/java/nhipngay/api/TerminalApiTest.java > loiPowerShellHienOKhungLoi` |
