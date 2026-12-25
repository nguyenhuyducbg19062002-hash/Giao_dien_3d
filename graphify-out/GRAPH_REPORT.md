# Graph Report - app  (2026-12-26)

## Corpus Check
- 371 files · ~101,998 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 2658 nodes · 7438 edges · 120 communities (70 shown, 50 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 485 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ad913af6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- .ghi
- .api
- nhipngay:nhip-ngay
- CuaSoUngDung.java
- ve.js
- dat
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
- BieuTuongKhay.java
- MouseAdapter
- Hợp đồng giữa Vue và Java
- dong-goi.mjs
- GioVaLap.vue
- ThanhUngDung.vue
- lich/trang-thai.js
- api.js
- .prettierrc.json
- app.mjs
- so-do.mjs
- BAI-HOC.md
- DoSang
- gui
- scripts
- DOI-CHIEU-WINDOWS.md
- UngDung
- viec-va-bai.js
- NoiDung.vue
- org.junit.jupiter.api.Test
- Nhac.vue
- PhienPowerShell
- hanh-dong.js
- com.sun.jna.Pointer
- TerminalApiTest
- dung-keo.js
- HamCuaSo
- vue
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
- com.sun.jna.win32.StdCallLibrary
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
- .docNhanDang
- .dangKy
- am-thanh.js
- MucBoCuc.vue
- CapNhatApi
- com.sun.jna.ptr.IntByReference
- com.sun.jna.platform.win32.WinDef.HWND
- BaoThuc.vue
- TepGanDay.vue
- CongNoiBoTest
- CuaSoKhac
- LichNhacTest
- HenGioApiTest
- YeuCauSai
- UngDungApiTest
- TrangThaiMay
- GomLenh
- TachDauRa
- DoSangLaptop
- TienTrinhCon
- DanhSachHenGio.vue
- kiem/package.json
- .cua
- HopLenh
- Mang
- OChu.vue
- com.sun.jna.ptr.PointerByReference
- Viec
- CauTrucTest
- NghiMay
- DongHoGia
- NghiMayTest.java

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
- `goi()` --calls--> `gui()`  [EXTRACTED]
  frontend/src/tinh-nang/nhac/spotify-may.js → frontend/src/api.js
- `bamEscape()` --calls--> `dongCuaSo()`  [EXTRACTED]
  frontend/src/tinh-nang/chia/ChiaManHinh.vue → frontend/src/api.js
- `moUngDung()` --calls--> `moLienKet()`  [INFERRED]
  frontend/src/tinh-nang/nhac/Nhac.vue → frontend/src/api.js

## Import Cycles
- None detected.

## Communities (120 total, 50 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.12
Nodes (22): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+14 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 3 - ".ghi"
Cohesion: 0.12
Nodes (4): CheDo, HinhNenWindows, ThanhTacVu, KhoTest

### Community 8 - "CuaSoUngDung.java"
Cohesion: 0.10
Nodes (4): CuaSoNen, CuaSoUngDung, WindowAdapter, KhungDwm

### Community 9 - "ve.js"
Cohesion: 0.24
Nodes (34): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+26 more)

### Community 10 - "dat"
Cohesion: 0.06
Nodes (44): dat(), anhUngDung(), bo(), boGhim(), CO_SAN, cuaWindows, dangMo, dieuKhienCuaSo() (+36 more)

### Community 11 - "com.google.gson.JsonElement"
Cohesion: 0.09
Nodes (7): CauHinhApi, CheDoApi, MoNgoai, KhoNhac, Kho, UngDung, LoiWindows

### Community 12 - "cau-hinh.js"
Cohesion: 0.05
Nodes (49): cauHinh, laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), g, mau, props (+41 more)

### Community 13 - "GioVaLich.vue"
Cohesion: 0.17
Nodes (14): bayGio, gioPhut, hai(), THU, thuNgay, coTrongNgay(), lichTrongNgay(), LOAI_LICH (+6 more)

### Community 14 - "Icon.vue"
Cohesion: 0.06
Nodes (48): moLienKet(), TRANG, doi(), doiTatTieng(), guiMuc, im, hinhCua(), cua (+40 more)

### Community 16 - "CuaSoNoi"
Cohesion: 0.14
Nodes (7): CuaSoNoi, WindowAdapter, Trang, Loai, BANG, TOAN_MAN_HINH, UNG_DUNG

### Community 17 - "KhoUngDung.vue"
Cohesion: 0.05
Nodes (52): moCuaSo(), moUngDung(), NHOM, timUngDung(), { loi, lam }, cuaSo, moDaCai(), moGo() (+44 more)

### Community 18 - "com.google.gson.JsonObject"
Cohesion: 0.07
Nodes (11): BoHenGio, LanReo, DaBao, DocJson, GioReo, HangChuong, HopThongBao, NhacSai (+3 more)

### Community 21 - "TrinhDuyetTrongSuot.java"
Cohesion: 0.08
Nodes (4): Khung, ComponentAdapter, FocusAdapter, KeyAdapter

### Community 22 - "ChayNgamTest"
Cohesion: 0.06
Nodes (12): LenhNguyHiem, ChayNgam, Nhom, PhanLoai, Biet, Loai, ThongTinTep, TienTrinh (+4 more)

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.18
Nodes (10): Bổ sung, Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`) (+2 more)

### Community 28 - "dong-goi.mjs"
Cohesion: 0.20
Nodes (9): backend, chay(), dist, goc, mvn(), nhan, ra, tam (+1 more)

### Community 29 - "GioVaLap.vue"
Cohesion: 0.08
Nodes (50): batThu(), chonNgay, doi(), doiCuoi(), doiDau(), doiKieu(), doiNgay(), kieu (+42 more)

### Community 30 - "ThanhUngDung.vue"
Cohesion: 0.07
Nodes (23): LUOI, daLuu, coVua(), cuaSoCua(), gopDangChay(), khoaCua(), dungKeoDock(), ghepThuTu() (+15 more)

### Community 31 - "lich/trang-thai.js"
Cohesion: 0.08
Nodes (41): coLich, cham, cho(), DUONG_CUNG, viTri(), dangKyLuoi(), moTheoMa(), themVaoGioTrong() (+33 more)

### Community 32 - "api.js"
Cohesion: 0.08
Nodes (35): doc(), dongCuaSo(), goi(), LoiJava, luu(), nghe(), nguoiNghe, nhanThamSo() (+27 more)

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

### Community 40 - "gui"
Cohesion: 0.07
Nodes (40): gui(), dungLam(), lam(), taiUngDung(), donDuong(), laTepCai(), so(), soBan() (+32 more)

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

### Community 44 - "UngDung"
Cohesion: 0.10
Nodes (8): NhomUngDung, TheoDoiUngDung, Cho, UngDung, Anh, Muc, TheoDoiUngDungTest, UngDungTest

### Community 45 - "viec-va-bai.js"
Cohesion: 0.10
Nodes (43): goGhiChu(), goTen(), bai, boHiep(), doiPhan(), emit, goChu(), goKg() (+35 more)

### Community 46 - "NoiDung.vue"
Cohesion: 0.08
Nodes (35): bai, bam(), dangSua, props, xong(), dangTap, props, them() (+27 more)

### Community 48 - "Nhac.vue"
Cohesion: 0.09
Nodes (30): dong1, dong2, props, diaChiNhung(), docLienKet(), lienKetUngDung(), LOAI, LOAI_NHAC (+22 more)

### Community 49 - "PhienPowerShell"
Cohesion: 0.11
Nodes (6): HangDauRa, Muc, PhienPowerShell, Nghe, NghePhien, TinHieu

### Community 50 - "hanh-dong.js"
Cohesion: 0.12
Nodes (30): bao(), boViecChuaXep(), cauHoi, datViec(), doiLoai(), loiLuu(), maMoi(), tatBao() (+22 more)

### Community 51 - "com.sun.jna.Pointer"
Cohesion: 0.17
Nodes (7): AmLuong, Muc, AmLuongUngDung, Am, Phien, Com, LoiCom

### Community 52 - "TerminalApiTest"
Cohesion: 0.17
Nodes (3): TerminalApi, TerminalApiTest, KetQua

### Community 53 - "dung-keo.js"
Cohesion: 0.15
Nodes (29): loai, PHUT, ten, them(), batDau(), cotO(), cuonMep(), diChuyen() (+21 more)

### Community 55 - "vue"
Cohesion: 0.08
Nodes (22): dem(), emit, giu(), dang, muc, noiDung, veWindows, DOI_CHIEU (+14 more)

### Community 57 - "NhanChromium"
Cohesion: 0.13
Nodes (6): CanhTrang, Muc, ManHinhCho, NhanChromium, CefDisplayHandlerAdapter, CefLifeSpanHandlerAdapter

### Community 58 - "ChayNgam.vue"
Cohesion: 0.13
Nodes (25): cuaBan(), dangGiu(), doiGiu(), dungLuong(), heThong(), HINH, khongCan(), windows (+17 more)

### Community 59 - ".noiTinhNang"
Cohesion: 0.15
Nodes (4): App, NhatKy, ThuMuc, TuChay

### Community 60 - "ChiaManHinh.vue"
Cohesion: 0.12
Nodes (20): bamEscape(), daChon, daLuu, datVaoO(), kieu, { loi, dangLam, lam }, luuBo(), o (+12 more)

### Community 61 - ".dat"
Cohesion: 0.14
Nodes (8): BoCucThanh, ThanhNoi, ThanhGiuCho, Mep, DUOI, PHAI, TRAI, TREN

### Community 62 - "bao-thuc/du-lieu.js"
Cohesion: 0.17
Nodes (20): khiNao(), ngay, batTat(), conLai(), cungNgay(), gioCua(), hai(), keTiep() (+12 more)

### Community 63 - "CongNoiBo"
Cohesion: 0.13
Nodes (6): HenGioApi, CongNoiBo, Lenh, LenhDoc, LenhNhan, LenhTep

### Community 65 - "Nguon"
Cohesion: 0.16
Nodes (5): MayThat, Nguon, KieuNgu, May, NguonTest

### Community 66 - "PhuongTien"
Cohesion: 0.19
Nodes (4): PhuongTienApi, PhuongTien, TrangThai, PhuongTienTest

### Community 67 - "CuaSoDangMo"
Cohesion: 0.13
Nodes (4): CuaSoDangMo, CuaSo, DoiChuY, Duyet

### Community 68 - "App"
Cohesion: 0.20
Nodes (10): App, choToi(), dung(), ngu(), windows(), chayViec(), 'tắt máy bật lại vẫn đúng cấu hình'(), 'app bị tắt nóng thì tệp Khoi-phuc-Windows trả lại hết'() (+2 more)

### Community 69 - "com.sun.jna.win32.StdCallLibrary"
Cohesion: 0.13
Nodes (6): Ole, Dwm, Win, AppBar, Shell32, Gdi32

### Community 70 - "XepCuaSo"
Cohesion: 0.18
Nodes (4): XepCuaSo, O, ViTri, XepCuaSoTest

### Community 71 - "DoSangManRoi"
Cohesion: 0.16
Nodes (4): DoSangManRoi, Doc, TepTest, ThietBiTest

### Community 72 - "ChonAmThanh.vue"
Cohesion: 0.18
Nodes (18): guiTep(), am, dangNghe, dangThem, dung(), emit, laNhac, nghe() (+10 more)

### Community 73 - "OGoLenh.vue"
Cohesion: 0.13
Nodes (15): taoLichSu(), hong, ketQua, props, tieuDe, phan, props, chu (+7 more)

### Community 75 - "ComVo"
Cohesion: 0.25
Nodes (3): ComVo, LietKeUngDung, Tho

### Community 76 - "com.sun.jna.platform.win32.WinNT.HANDLE"
Cohesion: 0.16
Nodes (4): DanhThucMay, Kernel32, Khoang, DanhThucMayTest

### Community 77 - "WinHeThong"
Cohesion: 0.12
Nodes (7): WinHeThong, Iphlpapi, Kernel32, ManHinhWin, Pin, Powrprof, User32

### Community 78 - "FormHenGio.vue"
Cohesion: 0.16
Nodes (14): formMoi(), formTu(), thuNgayDai(), emit, f, gio, laBaoThuc, lamMoi() (+6 more)

### Community 79 - "SuaNut.vue"
Cohesion: 0.18
Nodes (13): doiCho(), donNut(), NUT_MAC_DINH, banNhap(), ds, loi, luu(), macDinh() (+5 more)

### Community 82 - ".dangKy"
Cohesion: 0.29
Nodes (3): HeThongApi, Viec, HeThongApiTest

### Community 83 - "am-thanh.js"
Cohesion: 0.26
Nodes (7): dungTieng(), keu(), phatNhac(), reo(), reoChuong(), toChuong(), toNhac()

### Community 84 - "MucBoCuc.vue"
Cohesion: 0.23
Nodes (8): dangDung(), doiBen(), doiBoCuc(), KIEU_SAN, CU, giaTri, doi(), veMacDinh()

### Community 85 - "CapNhatApi"
Cohesion: 0.32
Nodes (3): CapNhatApi, BoChay, CapNhatApiTest

### Community 86 - "com.sun.jna.ptr.IntByReference"
Cohesion: 0.23
Nodes (4): ChuTienTrinh, Cua, Dwm, Dwmapi

### Community 88 - "BaoThuc.vue"
Cohesion: 0.23
Nodes (11): bat(), dangSua, ghi(), idSua, k, khiNao(), luu(), nhanTin() (+3 more)

### Community 89 - "TepGanDay.vue"
Cohesion: 0.24
Nodes (9): CO_ANH_NHO, coAnhNho(), duoi(), HINH, hinhTep(), ngayChu(), NAY, emit (+1 more)

### Community 100 - "DoSangLaptop"
Cohesion: 0.33
Nodes (5): DoSangLaptop, Cot, CURRENTBRIGHTNESS, INSTANCENAME, Doc

### Community 102 - "DanhSachHenGio.vue"
Cohesion: 0.48
Nodes (6): CHUONG, muc, props, tenAm(), gioMuc(), xepTheoGio()

### Community 103 - "kiem/package.json"
Cohesion: 0.33
Nodes (6): dependencies, playwright-core@^1.50.0, name, private, type, playwright-core

### Community 107 - "OChu.vue"
Cohesion: 0.40
Nodes (5): dangGo, emit, nhap(), o, props

### Community 109 - "Viec"
Cohesion: 0.40
Nodes (4): Viec, PHAT, SAU, TRUOC

## Knowledge Gaps
- **13 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `INSTANCENAME` (+8 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 556 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **50 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `vue` to `package.json`, `dat`, `cau-hinh.js`, `GioVaLich.vue`, `Icon.vue`, `KhoUngDung.vue`, `GioVaLap.vue`, `ThanhUngDung.vue`, `lich/trang-thai.js`, `api.js`, `gui`, `viec-va-bai.js`, `NoiDung.vue`, `Nhac.vue`, `hanh-dong.js`, `dung-keo.js`, `ChayNgam.vue`, `ChiaManHinh.vue`, `ChonAmThanh.vue`, `OGoLenh.vue`, `FormHenGio.vue`, `SuaNut.vue`, `BaoThuc.vue`, `TepGanDay.vue`, `DanhSachHenGio.vue`, `OChu.vue`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _13 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.11956521739130435 - nodes in this community are weakly interconnected._
- **Why does `TrinhDuyetTrongSuot` connect `TrinhDuyetTrongSuot` to `CuaSoUngDung.java`, `TrinhDuyetTrongSuot.java`, `NhanChromium.java`, `NhanChromium`, `BieuTuong`?**
  _High betweenness centrality (0.023) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `Kho` connect `com.google.gson.JsonElement` to `.ghi`, `path`, `com.google.gson.JsonObject`, `HeThongApiTest.java`, `list`, `org.junit.jupiter.api.Test`, `TerminalApiTest`, `.noiTinhNang`, `Nguon`, `AnhSangDem`, `CongNoiBoTest`, `HenGioApiTest`, `BieuTuong.java`?**
  _High betweenness centrality (0.021) - this node is a cross-community bridge._
- **Should `.ghi` be split into smaller, more focused modules?**
  _Cohesion score 0.12413793103448276 - nodes in this community are weakly interconnected._