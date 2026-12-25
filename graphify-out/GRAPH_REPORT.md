# Graph Report - app  (2026-12-26)

## Corpus Check
- 374 files · ~103,037 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 2673 nodes · 7484 edges · 116 communities (75 shown, 41 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 485 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `267bec32`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- .moiNhip
- .api
- nhipngay:nhip-ngay
- CuaSoNen.java
- ve.js
- ChonUngDung.vue
- com.google.gson.JsonElement
- cau-hinh.js
- GioVaLich.vue
- Icon.vue
- TrinhDuyetTrongSuot
- CuaSoNoi
- KhoUngDung.vue
- com.google.gson.JsonObject
- TrinhDuyetTrongSuot.java
- ChayNgamTest
- NhanChromium.java
- dung
- MouseAdapter
- Hợp đồng giữa Vue và Java
- dong-goi.mjs
- GioVaLap.vue
- ThanhUngDung.vue
- lich/trang-thai.js
- Chuong.vue
- .prettierrc.json
- app.mjs
- so-do.mjs
- BAI-HOC.md
- DoSang
- vue
- scripts
- DOI-CHIEU-WINDOWS.md
- UngDung
- viec-va-bai.js
- NoiDung.vue
- org.junit.jupiter.api.Test
- Nhac.vue
- TerminalApiTest
- LuoiGio.vue
- com.sun.jna.Pointer
- nguon.js
- dung-keo.js
- DieuKhienCuaSo
- Terminal.vue
- CuaSoUngDung.java
- NhanChromium
- ChayNgam.vue
- .noiTinhNang
- ChiaManHinh.vue
- .dat
- bao-thuc/du-lieu.js
- CongNoiBo
- QuanLyCuaSo
- Nguon
- PhuongTien
- CuaSoDangMo
- App
- com.sun.jna.platform.win32.WinDef.HDC
- XepCuaSo
- DoSangManRoi
- ChonAmThanh.vue
- OGoLenh.vue
- BieuTuong
- ComVo
- com.sun.jna.platform.win32.WinNT.HANDLE
- WinHeThong
- FormHenGio.vue
- SuaNut.vue
- AnhSangDem
- HamCuaSo
- .dangKy
- am-thanh.js
- cau-hinh.js
- CapNhatApi
- com.sun.jna.ptr.IntByReference
- com.sun.jna.platform.win32.WinDef.HWND
- BaoThuc.vue
- TepGanDay.vue
- BaiMot.vue
- CuaSoKhac
- phien.js
- HenGioApiTest
- YeuCauSai
- CuaSoUngDung
- TrangThaiMay
- khay/nut.js
- DoSangLaptop
- UngDungNgam.vue
- DanhSachHenGio.vue
- kiem/package.json
- MotLenh.vue
- HeThongApi.java
- MucDoiChieu.vue
- OChu.vue
- NghiMay

## God Nodes (most connected - your core abstractions)
1. `vue` - 91 edges
2. `Kho` - 64 edges
3. `CongNoiBo` - 57 edges
4. `gui()` - 53 edges
5. `dat()` - 43 edges
6. `QuanLyCuaSo` - 42 edges
7. `BoHenGioTest` - 42 edges
8. `BoHenGio` - 38 edges
9. `HamCuaSo` - 38 edges
10. `cauHinh` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Kế hoạch chuyển bản mẫu HTML sang Vue + Java` --references--> `DoSang`  [INFERRED]
  docs/KE-HOACH.md → backend/src/main/java/nhipngay/windows/DoSang.java
- `tim()` --calls--> `doc()`  [EXTRACTED]
  frontend/src/tinh-nang/cai-dat/MucCapNhat.vue → frontend/src/api.js
- `nguon()` --calls--> `gui()`  [EXTRACTED]
  frontend/src/tinh-nang/menu/nguon.js → frontend/src/api.js
- `moUngDung()` --calls--> `moLienKet()`  [INFERRED]
  frontend/src/tinh-nang/nhac/Nhac.vue → frontend/src/api.js
- `doiTuChay()` --calls--> `lam()`  [INFERRED]
  frontend/src/tinh-nang/cai-dat/MucKhoiDong.vue → frontend/src/chung/lam.js

## Import Cycles
- None detected.

## Communities (116 total, 41 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.12
Nodes (22): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+14 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 9 - "ve.js"
Cohesion: 0.24
Nodes (34): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+26 more)

### Community 10 - "ChonUngDung.vue"
Cohesion: 0.33
Nodes (6): bamEnter(), chu, emit, nhom, oTim, props

### Community 11 - "com.google.gson.JsonElement"
Cohesion: 0.11
Nodes (5): CauHinhApi, CheDoApi, MoNgoai, Kho, UngDung

### Community 12 - "cau-hinh.js"
Cohesion: 0.06
Nodes (41): cauHinh, g, mau, props, ten, anhNho(), nen, anh (+33 more)

### Community 13 - "GioVaLich.vue"
Cohesion: 0.15
Nodes (14): bayGio, gioPhut, hai(), THU, thuNgay, lichTrongNgay(), LOAI_LICH, phutHienTai() (+6 more)

### Community 14 - "Icon.vue"
Cohesion: 0.08
Nodes (48): doc(), goi(), gui(), LoiJava, luu(), moLienKet(), nghe(), nguoiNghe (+40 more)

### Community 16 - "CuaSoNoi"
Cohesion: 0.15
Nodes (6): CuaSoNoi, Trang, Loai, BANG, TOAN_MAN_HINH, UNG_DUNG

### Community 17 - "KhoUngDung.vue"
Cohesion: 0.04
Nodes (80): moCuaSo(), anhUngDung(), bo(), boGhim(), CO_SAN, cuaWindows, dieuKhienCuaSo(), ghim() (+72 more)

### Community 18 - "com.google.gson.JsonObject"
Cohesion: 0.06
Nodes (14): HenGioApi, BoHenGio, LanReo, DaBao, DocJson, GioReo, HangChuong, HopThongBao (+6 more)

### Community 21 - "TrinhDuyetTrongSuot.java"
Cohesion: 0.07
Nodes (4): Khung, ComponentAdapter, FocusAdapter, KeyAdapter

### Community 22 - "ChayNgamTest"
Cohesion: 0.06
Nodes (12): LenhNguyHiem, ChayNgam, Nhom, PhanLoai, Biet, Loai, ThongTinTep, TienTrinh (+4 more)

### Community 24 - "dung"
Cohesion: 0.26
Nodes (18): choToi(), dung(), ngu(), windows(), 'tắt máy bật lại vẫn đúng cấu hình'(), 'app bị tắt nóng thì tệp Khoi-phuc-Windows trả lại hết'(), 'bật rồi thoát 5 lần liền, lần nào cũng thoát hẳn'(), 'đổi về giao diện Windows rồi quay lại, không cần tắt app'() (+10 more)

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.18
Nodes (10): Bổ sung, Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`) (+2 more)

### Community 28 - "dong-goi.mjs"
Cohesion: 0.20
Nodes (9): backend, chay(), dist, goc, mvn(), nhan, ra, tam (+1 more)

### Community 29 - "GioVaLap.vue"
Cohesion: 0.08
Nodes (53): batThu(), chonNgay, doi(), doiCuoi(), doiDau(), doiKieu(), doiNgay(), kieu (+45 more)

### Community 30 - "ThanhUngDung.vue"
Cohesion: 0.07
Nodes (24): dangMo, LUOI, daLuu, coVua(), cuaSoCua(), gopDangChay(), khoaCua(), dungKeoDock() (+16 more)

### Community 31 - "lich/trang-thai.js"
Cohesion: 0.06
Nodes (57): coLich, cho(), DUONG_CUNG, viTri(), kieuKeo, bao(), boViecChuaXep(), cauHoi (+49 more)

### Community 32 - "Chuong.vue"
Cohesion: 0.12
Nodes (19): dongCuaSo(), nhanThamSo(), bam(), dangReo, daXong, dung(), nhan(), nutTat (+11 more)

### Community 33 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, semi, singleQuote

### Community 34 - "app.mjs"
Cohesion: 0.14
Nodes (10): CAM, loi, daCai, daGhep, exe, goc, java, nguon (+2 more)

### Community 35 - "so-do.mjs"
Cohesion: 0.12
Nodes (13): dong, goc, loi, batDau, chay(), dung(), goc, graphify (+5 more)

### Community 37 - "DoSang"
Cohesion: 0.24
Nodes (4): DoSang, ManHinh, ThuThatTest, Kế hoạch chuyển bản mẫu HTML sang Vue + Java

### Community 40 - "vue"
Cohesion: 0.09
Nodes (24): dungLam(), dang, muc, noiDung, veWindows, donDuong(), laTepCai(), so() (+16 more)

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

### Community 44 - "UngDung"
Cohesion: 0.10
Nodes (8): NhomUngDung, TheoDoiUngDung, Cho, UngDung, Anh, Muc, TheoDoiUngDungTest, UngDungTest

### Community 45 - "viec-va-bai.js"
Cohesion: 0.09
Nodes (48): dangTap, props, them(), bai, boHiep(), doiPhan(), emit, goChu() (+40 more)

### Community 46 - "NoiDung.vue"
Cohesion: 0.13
Nodes (20): goGhiChu(), goTen(), laTap, props, dem, props, gio(), go() (+12 more)

### Community 47 - "org.junit.jupiter.api.Test"
Cohesion: 0.05
Nodes (13): NhanhGit, TachDauRa, GomLenh, NhanhGitTest, TachDauRaTest, UngDungApiTest, CauTrucTest, CongNoiBoTest (+5 more)

### Community 48 - "Nhac.vue"
Cohesion: 0.09
Nodes (30): dong1, dong2, props, diaChiNhung(), docLienKet(), lienKetUngDung(), LOAI, LOAI_NHAC (+22 more)

### Community 49 - "TerminalApiTest"
Cohesion: 0.06
Nodes (10): HangDauRa, Muc, PhienPowerShell, Nghe, TerminalApi, NghePhien, TienTrinhCon, TinHieu (+2 more)

### Community 50 - "LuoiGio.vue"
Cohesion: 0.12
Nodes (15): dangKyLuoi(), keo, CAO_GIO, cacNgay, cot, cuon, khoiKeo, laDangKeo() (+7 more)

### Community 51 - "com.sun.jna.Pointer"
Cohesion: 0.12
Nodes (9): AmLuong, Muc, AmLuongUngDung, Am, Phien, Com, LoiCom, Mang (+1 more)

### Community 52 - "nguon.js"
Cohesion: 0.18
Nodes (14): { loi, dangLam, lam }, chon(), emit, hoi, lam(), mo, nutThoi, dungGiaoDienWindows() (+6 more)

### Community 53 - "dung-keo.js"
Cohesion: 0.17
Nodes (28): loai, PHUT, ten, them(), batDau(), cotO(), cuonMep(), diChuyen() (+20 more)

### Community 55 - "Terminal.vue"
Cohesion: 0.16
Nodes (13): don, thoi, chay(), bamNut(), { cacMuc, noi, hoiLai, loi, dangChay, chay, traLoi, dung, don }, dangBoiDen(), dongY(), khung (+5 more)

### Community 57 - "NhanChromium"
Cohesion: 0.12
Nodes (6): CanhTrang, Muc, ManHinhCho, NhanChromium, CefDisplayHandlerAdapter, CefLifeSpanHandlerAdapter

### Community 58 - "ChayNgam.vue"
Cohesion: 0.17
Nodes (19): cuaBan(), dangGiu(), doiGiu(), dungLuong(), heThong(), HINH, khongCan(), windows (+11 more)

### Community 59 - ".noiTinhNang"
Cohesion: 0.09
Nodes (6): App, NhatKy, ThuMuc, CheDo, HinhNenWindows, TuChay

### Community 60 - "ChiaManHinh.vue"
Cohesion: 0.09
Nodes (27): lam(), taiUngDung(), theoDoiDangMo(), capNhat(), daChon, daLuu, datVaoO(), kieu (+19 more)

### Community 61 - ".dat"
Cohesion: 0.14
Nodes (8): BoCucThanh, ThanhNoi, ThanhGiuCho, Mep, DUOI, PHAI, TRAI, TREN

### Community 62 - "bao-thuc/du-lieu.js"
Cohesion: 0.17
Nodes (20): khiNao(), ngay, batTat(), conLai(), cungNgay(), gioCua(), hai(), keTiep() (+12 more)

### Community 63 - "CongNoiBo"
Cohesion: 0.12
Nodes (5): CongNoiBo, Lenh, LenhDoc, LenhNhan, LenhTep

### Community 65 - "Nguon"
Cohesion: 0.16
Nodes (5): MayThat, Nguon, KieuNgu, May, NguonTest

### Community 66 - "PhuongTien"
Cohesion: 0.14
Nodes (8): PhuongTienApi, PhuongTien, TrangThai, Viec, PHAT, SAU, TRUOC, PhuongTienTest

### Community 67 - "CuaSoDangMo"
Cohesion: 0.15
Nodes (3): CuaSoDangMo, CuaSo, DoiChuY

### Community 70 - "XepCuaSo"
Cohesion: 0.21
Nodes (4): XepCuaSo, O, ViTri, XepCuaSoTest

### Community 71 - "DoSangManRoi"
Cohesion: 0.16
Nodes (4): DoSangManRoi, Doc, TepTest, ThietBiTest

### Community 72 - "ChonAmThanh.vue"
Cohesion: 0.18
Nodes (18): guiTep(), am, dangNghe, dangThem, dung(), emit, laNhac, nghe() (+10 more)

### Community 73 - "OGoLenh.vue"
Cohesion: 0.24
Nodes (9): taoLichSu(), chu, gui(), lat(), lichSu, o, phat, phim() (+1 more)

### Community 75 - "ComVo"
Cohesion: 0.15
Nodes (6): ComVo, Ole, Vo, LietKeUngDung, Tho, Iphlpapi

### Community 76 - "com.sun.jna.platform.win32.WinNT.HANDLE"
Cohesion: 0.16
Nodes (4): DanhThucMay, Kernel32, Khoang, DanhThucMayTest

### Community 77 - "WinHeThong"
Cohesion: 0.15
Nodes (6): WinHeThong, Kernel32, ManHinhWin, Pin, Powrprof, User32

### Community 78 - "FormHenGio.vue"
Cohesion: 0.16
Nodes (14): formMoi(), formTu(), thuNgayDai(), emit, f, gio, laBaoThuc, lamMoi() (+6 more)

### Community 79 - "SuaNut.vue"
Cohesion: 0.18
Nodes (13): doiCho(), donNut(), NUT_MAC_DINH, banNhap(), ds, loi, luu(), macDinh() (+5 more)

### Community 81 - "HamCuaSo"
Cohesion: 0.10
Nodes (5): NhanDang, HamCuaSo, Duyet, Dwm, MoBangVo

### Community 82 - ".dangKy"
Cohesion: 0.27
Nodes (3): HeThongApi, Viec, HeThongApiTest

### Community 83 - "am-thanh.js"
Cohesion: 0.26
Nodes (7): dungTieng(), keu(), phatNhac(), reo(), reoChuong(), toChuong(), toNhac()

### Community 84 - "cau-hinh.js"
Cohesion: 0.09
Nodes (24): dat(), laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), datBaoThuc(), daXem(), thoi (+16 more)

### Community 85 - "CapNhatApi"
Cohesion: 0.32
Nodes (3): CapNhatApi, BoChay, CapNhatApiTest

### Community 86 - "com.sun.jna.ptr.IntByReference"
Cohesion: 0.14
Nodes (5): ChuTienTrinh, Cua, KhungDwm, Dwm, Dwmapi

### Community 87 - "com.sun.jna.platform.win32.WinDef.HWND"
Cohesion: 0.17
Nodes (5): CuaSoHien, Win, AppBar, Shell32, User32

### Community 88 - "BaoThuc.vue"
Cohesion: 0.23
Nodes (11): bat(), dangSua, ghi(), idSua, k, khiNao(), luu(), nhanTin() (+3 more)

### Community 89 - "TepGanDay.vue"
Cohesion: 0.24
Nodes (9): CO_ANH_NHO, coAnhNho(), duoi(), HINH, hinhTep(), ngayChu(), NAY, emit (+1 more)

### Community 90 - "BaiMot.vue"
Cohesion: 0.23
Nodes (11): bai, bam(), dangSua, props, xong(), batNghi(), dat, nghiCon (+3 more)

### Community 92 - "phien.js"
Cohesion: 0.31
Nodes (8): catBot(), gonCuoi(), noiChu(), dungPhien(), thu(), traLoi(), goi, mo()

### Community 96 - "CuaSoUngDung"
Cohesion: 0.27
Nodes (3): WindowAdapter, CuaSoUngDung, WindowAdapter

### Community 99 - "khay/nut.js"
Cohesion: 0.28
Nodes (7): HINH_MANG, lienKet(), nutNhanh(), cauHinh, may, TRO_NANG, nut

### Community 100 - "DoSangLaptop"
Cohesion: 0.33
Nodes (5): DoSangLaptop, Cot, CURRENTBRIGHTNESS, INSTANCENAME, Doc

### Community 101 - "UngDungNgam.vue"
Cohesion: 0.32
Nodes (7): hinhCua(), hinh(), bamTat(), dangHoi, emit, props, vanTat()

### Community 102 - "DanhSachHenGio.vue"
Cohesion: 0.48
Nodes (6): CHUONG, muc, props, tenAm(), gioMuc(), xepTheoGio()

### Community 103 - "kiem/package.json"
Cohesion: 0.33
Nodes (6): dependencies, playwright-core@^1.50.0, name, private, type, playwright-core

### Community 104 - "MotLenh.vue"
Cohesion: 0.25
Nodes (6): hong, ketQua, props, tieuDe, phan, props

### Community 107 - "OChu.vue"
Cohesion: 0.40
Nodes (5): dangGo, emit, nhap(), o, props

## Knowledge Gaps
- **13 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `INSTANCENAME` (+8 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 560 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `vue` to `package.json`, `ChonUngDung.vue`, `cau-hinh.js`, `GioVaLich.vue`, `Icon.vue`, `KhoUngDung.vue`, `GioVaLap.vue`, `ThanhUngDung.vue`, `lich/trang-thai.js`, `Chuong.vue`, `viec-va-bai.js`, `NoiDung.vue`, `Nhac.vue`, `LuoiGio.vue`, `nguon.js`, `dung-keo.js`, `Terminal.vue`, `ChayNgam.vue`, `ChiaManHinh.vue`, `ChonAmThanh.vue`, `OGoLenh.vue`, `FormHenGio.vue`, `SuaNut.vue`, `cau-hinh.js`, `BaoThuc.vue`, `TepGanDay.vue`, `BaiMot.vue`, `phien.js`, `UngDungNgam.vue`, `DanhSachHenGio.vue`, `MotLenh.vue`, `OChu.vue`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _13 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.11956521739130435 - nodes in this community are weakly interconnected._
- **Why does `TrinhDuyetTrongSuot` connect `TrinhDuyetTrongSuot` to `TrinhDuyetTrongSuot.java`, `NhanChromium.java`, `NhanChromium`, `XepCuaSo`, `BieuTuong`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `CongNoiBo` connect `CongNoiBo` to `.api`, `path`, `com.google.gson.JsonElement`, `com.google.gson.JsonObject`, `HeThongApiTest.java`, `CongNoiBo.java`, `org.junit.jupiter.api.Test`, `TerminalApiTest`, `com.sun.jna.Pointer`, `.noiTinhNang`, `.dat`, `Nguon`, `PhuongTien`, `.dangKy`, `CapNhatApi`, `HenGioApiTest`, `YeuCauSai`, `HeThongApi.java`?**
  _High betweenness centrality (0.020) - this node is a cross-community bridge._
- **Should `.moiNhip` be split into smaller, more focused modules?**
  _Cohesion score 0.13768115942028986 - nodes in this community are weakly interconnected._