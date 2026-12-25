# Bài học từ lỗi đã gặp

Đọc trước khi code. Mỗi lỗi sửa xong thêm một dòng; cột cuối là bài kiểm bắt được lỗi đó (`tệp > tên bài`). `cong-cu/bai-hoc.mjs` kiểm bài đó có thật.

| Lỗi | Vì sao | Từ nay | Bài kiểm |
|---|---|---|---|
| Tệp cấu hình ghi dở khi mất điện làm mất hết cài đặt | Ghi đè thẳng lên tệp cũ | Ghi tệp tạm rồi đổi tên, giữ bản trước | `backend/src/test/java/nhipngay/luutru/KhoTest.java > tepHongThiLayBanTruocVaGiuTepHong` |
| Bản cũ thiếu trường mới làm giao diện lỗi | Đọc thẳng dữ liệu đã lưu | Luôn trộn với `MAC_DINH` | `frontend/src/chung/cau-hinh.test.js > bản cũ thiếu trường mới thì lấy mặc định, giữ trường đã chọn` |
