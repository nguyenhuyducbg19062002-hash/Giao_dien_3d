# Nhịp Ngày

Ứng dụng máy tính cho Windows 11: lịch theo giờ, kế hoạch tập, báo thức, hình nền động, thanh ứng dụng, quản lý tệp, cài và gỡ ứng dụng, terminal. App chỉ đổi giao diện; mọi phím tắt và tính năng của Windows vẫn dùng được, và lúc nào cũng quay lại giao diện Windows được.

Tác giả: Nguyễn Huy Đức

## Công nghệ
- `frontend/`: Vue 3, Vite. Mỗi tính năng một thư mục trong `src/tinh-nang/`.
- `backend/`: Java 17, Chromium nhúng (JCEF), JNA để gọi Windows.
- `dong-goi/`: bộ cài Inno Setup. `kiem/`: bài kiểm trên app thật.

## Chạy và đóng gói
Cần JDK 17 (đặt `JAVA_HOME`), Node 24, Inno Setup 6.

```
cd frontend && npm install
cd ../kiem && npm install
cd .. && node dong-goi.mjs
```

Bộ cài nằm ở `dist/`. Kiểm: `node kiem/kiem.mjs nhanh` (lint, bài kiểm Vue và Java), `node kiem/kiem.mjs tat-ca --da-cai` (trên bản đã cài).

## Lưu ý
- Ba hình nền Katana, Nobara, Sukuna là tác phẩm của người khác nên không nằm trong kho này. Muốn có thì tự đặt vào `frontend/public/goi/`.
- Tài liệu: `docs/KE-HOACH.md`, `docs/API.md`, `docs/BAI-HOC.md`, `docs/DOI-CHIEU-WINDOWS.md`.
