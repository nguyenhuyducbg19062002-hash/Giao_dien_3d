# Đối chiếu tính năng Windows

App chỉ đổi giao diện, không được làm mất tính năng nào. Trước mỗi lần bàn giao phải thử từng dòng trên **app thật đã cài**, không phải trên bản giả lập. Kết quả ghi: `Đạt`, `Hỏng` (không bàn giao), hoặc `Chưa thử` kèm lý do. Không được để trống và không suy đoán.

| Tính năng Windows | Ở Nhịp Ngày | Bài kiểm (`kiem.mjs`) | Kết quả | Bằng chứng |
|---|---|---|---|---|
| Thanh tác vụ: mở, thu nhỏ, chuyển, đóng cửa sổ | Dock | he-thong | Chưa thử đủ | Danh sách cửa sổ đọc đúng (he-thong); chưa bấm chuột thật trên thanh |
| Ghim và bỏ ghim ứng dụng | Dock, kho ứng dụng | man-hinh | Chưa thử | Cần bấm chuột thật |
| Menu Start, tìm ứng dụng, tất cả ứng dụng | Menu, kho ứng dụng; phím Windows mở Start gốc | phim-tat | Đạt | man-hinh; phím Windows và Windows + S đạt ở bản trước khi ghép ba phần cuối |
| Khay hệ thống: ứng dụng chạy ngầm, tắt ứng dụng ngầm | Khay | he-thong | Chưa thử đủ | Đọc danh sách đạt (he-thong); chưa tắt thử ứng dụng của người dùng |
| Âm lượng tổng, từng ứng dụng, tắt tiếng | Khay | he-thong | Đạt | he-thong, bản 1.0.0 đã cài: đổi và trả lại. Từng ứng dụng mới thử đọc |
| Độ sáng cả hai màn hình | Khay | he-thong | Đạt | he-thong: laptop và màn hình rời, đổi rồi trả lại |
| Wi-Fi, Bluetooth, máy bay, chiếu màn hình, trợ năng | Khay, mở đúng trang Cài đặt Windows | he-thong | Chưa thử | Cần xem trang Cài đặt mở ra khi máy không khóa |
| Pin và trạng thái mạng | Thanh trên, khay | he-thong | Đạt | he-thong: trang-thai-may |
| Ánh sáng đêm, không làm phiền | Khay | he-thong | Chưa thử |  |
| Bộ gõ, đổi ngôn ngữ: Windows + cách, Unikey | Giữ nguyên của Windows | phim-tat | Chưa thử | Cần gõ tiếng Việt thật |
| Thông báo của Windows và ứng dụng khác | Vẫn nổi lên; Windows + N mở danh sách | phim-tat | Đạt | Windows + N đạt ở bản trước khi ghép ba phần cuối |
| Lịch và đồng hồ | Thanh trên, Lịch | man-hinh | Đạt | man-hinh; he-thong giữ lịch sau khi mở lại |
| Khóa, đăng xuất, ngủ, khởi động lại, tắt máy | Menu, khay (kiểm lệnh, không chạy thật) | he-thong | Chưa thử | Không chạy thật khi máy đang dùng |
| Chia màn hình: Windows + Z, Windows + mũi tên, kéo ra mép | Giữ nguyên, thêm bảng Chia | phim-tat | Chưa thử đủ | Bài cũ đo nhầm cửa sổ gợi ý, đã sửa bài; máy khóa nên chưa chạy lại |
| Alt + Tab, Windows + Tab, màn hình ảo | Giữ nguyên của Windows | phim-tat | Chưa thử đủ | Windows + Tab đạt; Alt + Tab, màn hình ảo chưa |
| Windows + D, E, I, R, S, V, A, L, X, P, Shift + S, Print Screen, Ctrl + Shift + Esc | Giữ nguyên của Windows | phim-tat | Chưa thử đủ | D, R, S, V, A, X, P, N đạt; E, I, L, Shift + S, Print Screen, Ctrl + Shift + Esc chưa |
| Biểu tượng ngoài màn hình, tệp trên màn hình, Thùng rác | Màn hình chính, Tệp | man-hinh | Đạt | man-hinh, ảnh chụp: 18 lối tắt thật hiện đủ |
| Quản lý tệp: chép, chuyển, đổi tên, xóa, khôi phục | Tệp; Windows + E mở Explorer gốc | he-thong | Đạt | he-thong; xóa và khôi phục: ThungRacTest |
| Cài đặt Windows | Cài đặt, nhóm Cài đặt Windows | man-hinh | Chưa thử đủ | Cửa sổ mở đúng; chưa bấm từng liên kết ms-settings |
| Hai màn hình, cắm và rút màn hình | Lớp nền từng màn hình | man-hinh | Chưa thử đủ | Hai lớp nền đạt; chưa rút cắm màn hình |
| Ứng dụng toàn màn hình, trò chơi không bị che | Lớp nền dừng, thanh nhường chỗ | he-thong | Chưa thử |  |
| Explorer bị khởi động lại | Thanh và lớp nền tự về đúng chỗ | khoi-phuc | Chưa thử | Không khởi động lại Explorer khi người dùng đang có việc mở |
| Trả lại giao diện Windows: thanh tác vụ, hình nền, vùng làm việc | Cài đặt, menu nguồn, biểu tượng khay, tệp Khoi-phuc-Windows | khoi-phuc | Đạt | khoi-phuc 3/3 trên bản đã cài, cả khi app bị tắt nóng |
| Khởi động lại máy vẫn đúng cấu hình | Tự chạy cùng Windows | cau-hinh | Chưa thử đủ | cau-hinh đạt; chưa khởi động lại máy thật |
| Cài ứng dụng từ .exe, .msi, .msix ngay trong Nhịp Ngày, hộp xin quyền hiện đúng | Tệp, bấm đúp | he-thong | Chưa thử đủ | CaiGoThatTest với gói vô hại; chưa thử hộp xin quyền thật |
| Ứng dụng vừa cài tự hiện trong kho, lối tắt tự hiện ngoài màn hình | Kho ứng dụng, màn hình chính | he-thong | Chưa thử đủ | Có bài Java, chưa cài ứng dụng thật |
| Gỡ ứng dụng | Kho ứng dụng, chuột phải | he-thong | Chưa thử đủ | CaiGoThatTest với gói vô hại |
| Microsoft Store: tải, cập nhật ứng dụng | Kho ứng dụng, nút Cài ứng dụng | he-thong | Chưa thử | Tìm winget đạt |
| Tệp và lối tắt thật trên Màn hình | Màn hình chính | man-hinh | Đạt | man-hinh, ảnh chụp |

Lần thử 26/12/2026, bản 1.0.0. `Chưa thử đủ`: một phần đã đạt, phần còn lại ghi ở cột bằng chứng. Video MP4 (H.264, AAC) không phát được trong app: nhân Chromium không có bộ giải nén này, app báo đổi sang WebM.
