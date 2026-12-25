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
| Hình nền web đen mãi sau khi card đồ họa khởi động lại | Gói web không tự vẽ lại khi mất WebGL | mat-card.js báo để dựng lại khung | `frontend/src/tinh-nang/hinh-nen/mat-card.test.js > card đồ họa khởi động lại thì dựng lại hình nền, mỗi lần một lượt` |
| Đọc bảng winget bị lệch cột | Chữ Hán chiếm hai ô, tên cột đổi theo ngôn ngữ | Tính theo ô hiển thị, đối chiếu đầu cột với các dòng dưới | `backend/src/test/java/nhipngay/windows/BangWingetTest.java > tenCotTiengKhacVaTenCotHaiChu` |
| Tệp to hơn Thùng rác bị Windows xóa hẳn trong im lặng | Cờ "vào thùng rác" không đủ | Kiểm cỡ trước, và bật cờ bắt Windows hỏi | `backend/src/test/java/nhipngay/windows/ThungRacTest.java > windowsDinhXoaHanThiBiChanLai` |
| Xóa tệp làm hỏng bộ nhớ | Đối tượng COM tự viết nhận mọi loại được hỏi | QueryInterface chỉ nhận đúng loại của mình | `backend/src/test/java/nhipngay/windows/ThungRacTest.java > canhXoaChiNhanDungLoaiCuaMinh` |
| Tên trong Thùng rác hiện cả đường dẫn cũ | Windows trả tên kèm đường dẫn | Chỉ lấy phần sau dấu gạch chéo cuối | `backend/src/test/java/nhipngay/windows/ThungRacTest.java > giuDuoiKhiWindowsGiauDuoi` |
| Thỉnh thoảng một lệnh báo mất kết nối | Lệnh đọc không mở thân yêu cầu nên HttpServer cắt kết nối mà không báo | Luôn gọi getRequestBody() trước khi trả lời | `backend/src/test/java/nhipngay/cong/GiuKetNoiTest.java > haiLenhDocLienTiepDungChungMotKetNoi` |
| Biểu tượng lối tắt bé xíu giữa khung | Tệp chỉ có biểu tượng nhỏ, Windows đặt vào giữa khung lớn | Thấy hình lọt thỏm thì xin lại cỡ nhỏ hơn | `backend/src/test/java/nhipngay/windows/BieuTuongNhoTest.java > hinhBeGiuaKhungTrongThiXinCoNhoHon` |
| Không lưu được cấu hình nào | Sửa kết nối đã đọc mất byte đầu của lệnh PUT | Chỉ đọc bỏ thân của lệnh GET; sửa cổng thì phải thử cả lưu cấu hình trên app thật | `backend/src/test/java/nhipngay/cong/GiuKetNoiTest.java > lenhPutNhanDuNguyenThan` |
