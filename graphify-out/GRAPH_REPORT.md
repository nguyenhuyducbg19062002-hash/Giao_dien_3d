# Graph Report - app  (2026-12-26)

## Corpus Check
- 121 files · ~33,443 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 792 nodes · 1879 edges · 44 communities (23 shown, 21 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 129 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a700cef9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- App.java
- CongNoiBo
- nhipngay:nhip-ngay
- com.sun.jna.platform.win32.WinDef.HWND
- ve.js
- ThanhUngDung.vue
- CuaSoApi.java
- HinhNen.vue
- GioVaLich.vue
- cau-hinh.js
- TrinhDuyetTrongSuot
- QuanLyCuaSo
- trang/index.js
- tra-cuu.js
- .Khung
- NhanChromium.java
- BieuTuongKhay.java
- MouseAdapter
- Hợp đồng giữa Vue và Java
- dong-goi.mjs
- vue
- KeyAdapter
- api.js
- .prettierrc.json
- bai-hoc.mjs
- ref_node_fs
- BAI-HOC.md
- KE-HOACH.md
- so-do.mjs
- scripts
- DOI-CHIEU-WINDOWS.md

## God Nodes (most connected - your core abstractions)
1. `QuanLyCuaSo` - 39 edges
2. `CongNoiBo` - 34 edges
3. `Kho` - 28 edges
4. `TrinhDuyetTrongSuot` - 28 edges
5. `NhanChromium` - 25 edges
6. `many()` - 25 edges
7. `disc()` - 24 edges
8. `sin` - 22 edges
9. `glow()` - 22 edges
10. `wrap()` - 19 edges

## Surprising Connections (you probably didn't know these)
- `daGhim` --indirect_call--> `timUngDung()`  [INFERRED]
  frontend/src/tinh-nang/thanh/ThanhUngDung.vue → frontend/src/chung/ung-dung.js
- `App` --references--> `QuanLyCuaSo`  [EXTRACTED]
  backend/src/main/java/nhipngay/App.java → backend/src/main/java/nhipngay/cuaso/QuanLyCuaSo.java
- `BoCucThanh` --references--> `Mep`  [EXTRACTED]
  backend/src/main/java/nhipngay/cuaso/BoCucThanh.java → backend/src/main/java/nhipngay/windows/ThanhGiuCho.java
- `ThanhNoi` --references--> `ThanhGiuCho`  [EXTRACTED]
  backend/src/main/java/nhipngay/cuaso/ThanhNoi.java → backend/src/main/java/nhipngay/windows/ThanhGiuCho.java
- `dieuKhienCuaSo()` --calls--> `gui()`  [EXTRACTED]
  frontend/src/chung/ung-dung.js → frontend/src/api.js

## Import Cycles
- None detected.

## Communities (44 total, 21 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.13
Nodes (21): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+13 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 3 - "App.java"
Cohesion: 0.06
Nodes (12): CauHinhApi, CheDoApi, App, HopLenh, Kho, NhatKy, ThuMuc, CheDo (+4 more)

### Community 4 - "CongNoiBo"
Cohesion: 0.06
Nodes (10): CongNoiBo, Lenh, LenhDoc, LenhNhan, LenhTep, YeuCauSai, Tep, CauTrucTest (+2 more)

### Community 8 - "com.sun.jna.platform.win32.WinDef.HWND"
Cohesion: 0.07
Nodes (9): WindowAdapter, CuaSoKhac, KhungDwm, Dwm, ThanhGiuCho, Win, AppBar, Shell32 (+1 more)

### Community 9 - "ve.js"
Cohesion: 0.25
Nodes (33): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+25 more)

### Community 10 - "ThanhUngDung.vue"
Cohesion: 0.11
Nodes (26): moCuaSo(), anhUngDung(), bo(), boGhim(), CO_SAN, cuaWindows, dangMo, dieuKhienCuaSo() (+18 more)

### Community 11 - "CuaSoApi.java"
Cohesion: 0.15
Nodes (6): MoNgoai, Mep, DUOI, PHAI, TRAI, TREN

### Community 12 - "HinhNen.vue"
Cohesion: 0.12
Nodes (18): bienTheCua(), CANH, canvas, capNhat(), chay, khung, loai, moiHinh() (+10 more)

### Community 13 - "GioVaLich.vue"
Cohesion: 0.16
Nodes (17): bayGio, gioPhut, hai(), THU, thuNgay, congNgay(), coTrongNgay(), gio() (+9 more)

### Community 14 - "cau-hinh.js"
Cohesion: 0.22
Nodes (11): doc(), nghe(), laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), nhanThamSo(), taiUngDung() (+3 more)

### Community 16 - "QuanLyCuaSo"
Cohesion: 0.05
Nodes (17): CuaSoApi, BoCucThanh, CuaSoNen, CuaSoNoi, WindowAdapter, CuaSoUngDung, ManHinhCho, NhanChromium (+9 more)

### Community 18 - "tra-cuu.js"
Cohesion: 0.14
Nodes (18): cauHinh, dat(), g, mau, props, GIAO_DIEN, LOAI, doiNgauNhien() (+10 more)

### Community 21 - ".Khung"
Cohesion: 0.14
Nodes (3): Khung, ComponentAdapter, FocusAdapter

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.20
Nodes (9): Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`), Tệp (`TepApi`) (+1 more)

### Community 28 - "dong-goi.mjs"
Cohesion: 0.20
Nodes (9): backend, chay(), dist, goc, mvn(), nhan, ra, tam (+1 more)

### Community 30 - "vue"
Cohesion: 0.24
Nodes (5): ten, theoDoiGiaoDien(), canChuToi(), dungKeoDock(), vue

### Community 32 - "api.js"
Cohesion: 0.33
Nodes (8): dongCuaSo(), goi(), gui(), LoiJava, luu(), moLienKet(), nguoiNghe, theoDoiBoCuc()

### Community 33 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, semi, singleQuote

### Community 34 - "bai-hoc.mjs"
Cohesion: 0.20
Nodes (5): dong, goc, loi, CAM, loi

### Community 35 - "ref_node_fs"
Cohesion: 0.24
Nodes (5): giaLapJava(), vite@^8.4.6, @vitejs/plugin-vue@^6.1.2, vite, @vitejs/plugin-vue

### Community 40 - "so-do.mjs"
Cohesion: 0.29
Nodes (7): batDau, chay(), dung(), goc, graphify, KET_QUA, kho

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

## Knowledge Gaps
- **8 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `TRAI` (+3 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 200 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `vue` to `package.json`, `ThanhUngDung.vue`, `HinhNen.vue`, `GioVaLich.vue`, `cau-hinh.js`, `tra-cuu.js`, `api.js`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _8 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.12648221343873517 - nodes in this community are weakly interconnected._
- **Why does `CongNoiBo` connect `CongNoiBo` to `App.java`, `CuaSoApi.java`, `QuanLyCuaSo`, `App.java`, `CongNoiBo.java`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `QuanLyCuaSo` connect `QuanLyCuaSo` to `App.java`, `CuaSoApi.java`, `TrinhDuyetTrongSuot`, `App.java`, `QuanLyCuaSo.java`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `App.java` be split into smaller, more focused modules?**
  _Cohesion score 0.06202435312024353 - nodes in this community are weakly interconnected._