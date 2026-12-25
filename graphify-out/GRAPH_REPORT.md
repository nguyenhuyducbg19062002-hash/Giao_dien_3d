# Graph Report - app  (2026-12-26)

## Corpus Check
- 529 files · ~151,928 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 3936 nodes · 11321 edges · 184 communities (120 shown, 64 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 700 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e6de0a29`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- HopLenh
- Kho
- path
- nhipngay:nhip-ngay
- CuaSoNen.java
- ve.js
- KhoTaiLen
- App.java
- cau-hinh.js
- CuaSoGiaoDien.vue
- Icon.vue
- TrinhDuyetTrongSuot
- QuanLyCuaSo
- KhoUngDung.vue
- com.google.gson.JsonObject
- TrinhDuyetTrongSuot.java
- ChayNgam
- NhanChromium.java
- dung
- MouseAdapter
- Hợp đồng giữa Vue và Java
- ThungRacTest
- GioVaLap.vue
- ThanhUngDung.vue
- hanh-dong.js
- trang/index.js
- .prettierrc.json
- app.mjs
- so-do.mjs
- BAI-HOC.md
- vitest
- MucCapNhat.vue
- scripts
- DOI-CHIEU-WINDOWS.md
- UngDung
- viec-va-bai.js
- com.google.gson.JsonElement
- org.junit.jupiter.api.Test
- Nhac.vue
- TerminalApiTest
- vue
- com.sun.jna.Pointer
- java.nio.file.FileVisitResult
- LuoiGio.vue
- DieuKhienCuaSo
- loai-tep.js
- Mang
- NhanChromium
- ChayNgam.vue
- .loc
- ChiaManHinh.vue
- .dat
- bao-thuc/du-lieu.js
- CongNoiBo
- .chay
- Nguon
- PhuongTien
- CuaSoDangMo
- App
- ComShell
- XepCuaSo
- DoSangManRoi
- nhac.js
- OGoLenh.vue
- BieuTuong
- ComVo
- .noiTinhNang
- WinHeThong
- FormHenGio.vue
- SuaNut.vue
- AnhSangDem
- HamCuaSo
- DoSang
- am-thanh.js
- MucDoiChieu.vue
- CapNhatApi
- com.sun.jna.ptr.IntByReference
- com.sun.jna.platform.win32.WinDef.HWND
- BaoThuc.vue
- TepGanDay.vue
- Tep.vue
- CuaSoKhac
- duong-dan.js
- CuaSoUngDung
- list
- YeuCauSai
- .dangKy
- TrangThaiMay
- Com.java
- Khoa
- DoSangLaptop.java
- .ten
- .dangKy
- kiem/package.json
- LichNhacTest
- HangViec
- .doc
- Terminal.vue
- CaiUngDung.vue
- xem-tep.js
- CaiGoThatTest
- ChayWinget
- ThuMucNhanh
- TheCapNhat.vue
- org.junit.jupiter.params.ParameterizedTest
- AnhNho
- org.junit.jupiter.api.Test
- ChuongTrinhMo
- GoiStore
- DanhSach.vue
- MoTep
- ViecChepTest
- loc.js
- .goThuong
- DuongAnToan
- .dangKy
- chon-tep.js
- dungThaoTac
- LichNhacTest
- org.junit.jupiter.api.BeforeEach
- .cong
- O
- DongGoi.vue
- TheTuTep.vue
- phien.js
- viec.js
- .thuMuc
- java.awt.Rectangle
- ChayNgamTest
- TepApiTest
- dong-goi.mjs
- TachDauRa
- coChu
- GomLenh
- tai-len.js
- UngDungApiTest
- SuaGiaoDien.vue
- .cua
- TienTrinh
- tep/MenuChuot.vue
- DocChu
- Loai
- xem-tep.js
- DongHoGia
- khay/nut.js
- bo-cai.mjs
- CuaSoHien
- DongLenhTest
- dungDuyet
- MotLenh.vue
- dang-chay.test.js
- com.sun.jna.platform.win32.WinNT.HANDLE
- CaiDatUngDungApiTest
- DanhSachHenGio.vue
- MenuNguon.vue
- HenGioApiTest
- tai-len.test.js
- tep/HopHoi.vue
- CauTrucTest
- Loai
- PhanVaTuDoi.vue

## God Nodes (most connected - your core abstractions)
1. `vue` - 131 edges
2. `gui()` - 79 edges
3. `CongNoiBo` - 76 edges
4. `Kho` - 64 edges
5. `dat()` - 56 edges
6. `YeuCauSai` - 52 edges
7. `cauHinh` - 48 edges
8. `QuanLyCuaSo` - 42 edges
9. `BoHenGioTest` - 42 edges
10. `vitest` - 42 edges

## Surprising Connections (you probably didn't know these)
- `Tệp (`TepApi`)` --references--> `TepApi`  [INFERRED]
  docs/API.md → backend/src/main/java/nhipngay/api/TepApi.java
- `Tệp, cài và gỡ ứng dụng (`TepApi`, `ManHinhTepApi`, `CaiDatUngDungApi`)` --references--> `ManHinhTepApi`  [INFERRED]
  docs/API.md → backend/src/main/java/nhipngay/api/ManHinhTepApi.java
- `Tệp, cài và gỡ ứng dụng (`TepApi`, `ManHinhTepApi`, `CaiDatUngDungApi`)` --references--> `TepApi`  [INFERRED]
  docs/API.md → backend/src/main/java/nhipngay/api/TepApi.java
- `Kế hoạch chuyển bản mẫu HTML sang Vue + Java` --references--> `DoSang`  [INFERRED]
  docs/KE-HOACH.md → backend/src/main/java/nhipngay/windows/DoSang.java
- `CaiGoThatTest` --calls--> `GoiStore`  [INFERRED]
  backend/src/test/java/nhipngay/windows/CaiGoThatTest.java → backend/src/main/java/nhipngay/windows/GoiStore.java

## Import Cycles
- None detected.

## Communities (184 total, 64 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.11
Nodes (24): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+16 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 4 - "Kho"
Cohesion: 0.09
Nodes (6): CauHinhApi, DaBao, Kho, HinhNenWindows, ThanhTacVu, KhoTest

### Community 5 - "path"
Cohesion: 0.07
Nodes (3): ChinhSachGoi, CanhBaoGo, TenTep

### Community 9 - "ve.js"
Cohesion: 0.24
Nodes (34): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+26 more)

### Community 10 - "KhoTaiLen"
Cohesion: 0.06
Nodes (12): TaiLenApi, Viec, DuongGoi, GoiTam, KhoTaiLen, DoVao, Muc, NguonGoi (+4 more)

### Community 12 - "cau-hinh.js"
Cohesion: 0.04
Nodes (64): cauHinh, laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), g, mau, props (+56 more)

### Community 13 - "CuaSoGiaoDien.vue"
Cohesion: 0.13
Nodes (19): bao, chon, chonMot(), dangKeo, danhSach, doiBienThe(), dung(), g (+11 more)

### Community 14 - "Icon.vue"
Cohesion: 0.06
Nodes (65): doc(), goi(), gui(), LoiJava, luu(), moLienKet(), nguoiNghe, dungLam() (+57 more)

### Community 16 - "QuanLyCuaSo"
Cohesion: 0.12
Nodes (4): CuaSoApi, CuaSoNoi, QuanLyCuaSo, Trang

### Community 17 - "KhoUngDung.vue"
Cohesion: 0.03
Nodes (106): moCuaSo(), nghe(), dat(), anhUngDung(), bo(), boGhim(), CO_SAN, cuaWindows (+98 more)

### Community 18 - "com.google.gson.JsonObject"
Cohesion: 0.14
Nodes (3): BoHenGio, LanReo, HangChuong

### Community 21 - "TrinhDuyetTrongSuot.java"
Cohesion: 0.08
Nodes (4): Khung, ComponentAdapter, FocusAdapter, KeyAdapter

### Community 22 - "ChayNgam"
Cohesion: 0.31
Nodes (3): ChayNgam, Nhom, UngDung

### Community 23 - "NhanChromium.java"
Cohesion: 0.12
Nodes (3): CefDisplayHandlerAdapter, CefLifeSpanHandlerAdapter, TaiNhan

### Community 24 - "dung"
Cohesion: 0.18
Nodes (26): choToi(), dung(), ngu(), windows(), 'tắt máy bật lại vẫn đúng cấu hình'(), 'báo thức reo đúng giờ, báo lại được, tắt được'(), doiRoiTra(), 'khay, ứng dụng đang mở, nhạc, cập nhật trả lời đúng dạng'() (+18 more)

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.17
Nodes (11): Bổ sung, Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`) (+3 more)

### Community 29 - "GioVaLap.vue"
Cohesion: 0.09
Nodes (49): batThu(), chonNgay, doi(), doiCuoi(), doiDau(), doiKieu(), doiNgay(), kieu (+41 more)

### Community 30 - "ThanhUngDung.vue"
Cohesion: 0.11
Nodes (16): dangMo, coVua(), dungKeoDock(), ghepThuTu(), cacO(), dang, dangChay, doc (+8 more)

### Community 31 - "hanh-dong.js"
Cohesion: 0.04
Nodes (88): nhanThamSo(), bai, bam(), dangSua, props, xong(), props, them() (+80 more)

### Community 32 - "trang/index.js"
Cohesion: 0.09
Nodes (24): dongCuaSo(), datBaoThuc(), daXem(), thoi, bam(), dangReo, daXong, dung() (+16 more)

### Community 33 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, semi, singleQuote

### Community 34 - "app.mjs"
Cohesion: 0.20
Nodes (8): daCai, daGhep, exe, goc, java, nguon, thamSoNguon, cacViec

### Community 35 - "so-do.mjs"
Cohesion: 0.11
Nodes (13): dong, goc, loi, batDau, chay(), dung(), goc, graphify (+5 more)

### Community 37 - "vitest"
Cohesion: 0.10
Nodes (6): xepThe(), daLuu, xep(), xepCot(), lich, vitest

### Community 40 - "MucCapNhat.vue"
Cohesion: 0.18
Nodes (14): donDuong(), laTepCai(), so(), soBan(), capNhat(), dangCai, ds, duong (+6 more)

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

### Community 44 - "UngDung"
Cohesion: 0.29
Nodes (3): UngDung, Anh, Muc

### Community 45 - "viec-va-bai.js"
Cohesion: 0.09
Nodes (46): dangTap, bai, boHiep(), doiPhan(), emit, goChu(), goKg(), goNghi() (+38 more)

### Community 46 - "com.google.gson.JsonElement"
Cohesion: 0.26
Nodes (3): HenGioApi, ManHinhTepApi, TepManHinh

### Community 48 - "Nhac.vue"
Cohesion: 0.09
Nodes (30): dong1, dong2, props, diaChiNhung(), docLienKet(), lienKetUngDung(), LOAI, LOAI_NHAC (+22 more)

### Community 49 - "TerminalApiTest"
Cohesion: 0.06
Nodes (10): HangDauRa, Muc, PhienPowerShell, Nghe, TerminalApi, NghePhien, TienTrinhCon, TinHieu (+2 more)

### Community 50 - "vue"
Cohesion: 0.13
Nodes (23): bayGio, gioPhut, hai(), THU, thuNgay, khiCardHoiLai(), coTrongNgay(), gio() (+15 more)

### Community 51 - "com.sun.jna.Pointer"
Cohesion: 0.16
Nodes (6): AmLuong, AmLuongUngDung, Am, Phien, Com, LoiCom

### Community 52 - "java.nio.file.FileVisitResult"
Cohesion: 0.06
Nodes (13): BieuTuongKhay, SimpleFileVisitor<>, SimpleFileVisitor<>, CoThungRac, SimpleFileVisitor<>, Shell32, SimpleFileVisitor<>, SaoChep (+5 more)

### Community 53 - "LuoiGio.vue"
Cohesion: 0.08
Nodes (46): loai, PHUT, ten, them(), batDau(), cotO(), cuonMep(), dangKyLuoi() (+38 more)

### Community 54 - "DieuKhienCuaSo"
Cohesion: 0.28
Nodes (3): TheoDoiUngDung, Cho, TheoDoiUngDungTest

### Community 55 - "loai-tep.js"
Cohesion: 0.08
Nodes (41): khay, laRac, mot, props, tong, cacNguon, daHien, lan (+33 more)

### Community 57 - "NhanChromium"
Cohesion: 0.17
Nodes (5): CanhTrang, Muc, WindowAdapter, ManHinhCho, NhanChromium

### Community 58 - "ChayNgam.vue"
Cohesion: 0.12
Nodes (26): cuaBan(), dangGiu(), doiGiu(), dungLuong(), heThong(), HINH, hinhCua(), khongCan() (+18 more)

### Community 60 - "ChiaManHinh.vue"
Cohesion: 0.09
Nodes (25): bamEscape(), daChon, daLuu, datVaoO(), kieu, { loi, dangLam, lam }, luuBo(), o (+17 more)

### Community 61 - ".dat"
Cohesion: 0.15
Nodes (8): BoCucThanh, ThanhNoi, ThanhGiuCho, Mep, DUOI, PHAI, TRAI, TREN

### Community 62 - "bao-thuc/du-lieu.js"
Cohesion: 0.17
Nodes (20): khiNao(), ngay, batTat(), conLai(), cungNgay(), gioCua(), hai(), keTiep() (+12 more)

### Community 63 - "CongNoiBo"
Cohesion: 0.17
Nodes (5): CongNoiBo, LenhDoc, LenhNhan, LenhTep, Tep

### Community 64 - ".chay"
Cohesion: 0.11
Nodes (6): CheDoApi, App, NhatKy, ThuMuc, CheDo, TuChay

### Community 65 - "Nguon"
Cohesion: 0.19
Nodes (5): MayThat, Nguon, KieuNgu, May, NguonTest

### Community 66 - "PhuongTien"
Cohesion: 0.14
Nodes (8): PhuongTienApi, PhuongTien, TrangThai, Viec, PHAT, SAU, TRUOC, PhuongTienTest

### Community 67 - "CuaSoDangMo"
Cohesion: 0.14
Nodes (4): CuaSoDangMo, CuaSo, NhanDang, DoiChuY

### Community 68 - "App"
Cohesion: 0.29
Nodes (3): App, chayViec(), 'tắt mở lại vẫn còn lịch và giao diện đã chọn'()

### Community 69 - "ComShell"
Cohesion: 0.15
Nodes (4): ComShell, Shell32, ThungRac, KetQuaXoa

### Community 70 - "XepCuaSo"
Cohesion: 0.27
Nodes (3): XepCuaSo, O, ViTri

### Community 71 - "DoSangManRoi"
Cohesion: 0.18
Nodes (4): DoSangManRoi, Doc, Khoang, ThietBiTest

### Community 72 - "nhac.js"
Cohesion: 0.43
Nodes (7): guiTep(), LOAI_TEP, phatDuoc(), taiNhac(), themMot(), themNhac(), xoaNhac()

### Community 73 - "OGoLenh.vue"
Cohesion: 0.24
Nodes (9): taoLichSu(), chu, gui(), lat(), lichSu, o, phat, phim() (+1 more)

### Community 74 - "BieuTuong"
Cohesion: 0.14
Nodes (3): BieuTuong, BieuTuongNhoTest, BieuTuongTest

### Community 75 - "ComVo"
Cohesion: 0.12
Nodes (8): Ole32, ComVo, Ole, Vo, Dwm, LietKeUngDung, Tho, Shell32

### Community 76 - ".noiTinhNang"
Cohesion: 0.19
Nodes (3): DanhThucMay, NghiMay, DanhThucMayTest

### Community 77 - "WinHeThong"
Cohesion: 0.10
Nodes (8): WinHeThong, Gdi32, Iphlpapi, Kernel32, ManHinhWin, Pin, Powrprof, User32

### Community 78 - "FormHenGio.vue"
Cohesion: 0.16
Nodes (14): formMoi(), formTu(), thuNgayDai(), emit, f, gio, laBaoThuc, lamMoi() (+6 more)

### Community 79 - "SuaNut.vue"
Cohesion: 0.18
Nodes (13): doiCho(), donNut(), NUT_MAC_DINH, banNhap(), ds, loi, luu(), macDinh() (+5 more)

### Community 81 - "HamCuaSo"
Cohesion: 0.08
Nodes (4): DieuKhienCuaSo, HamCuaSo, Duyet, MoBangVo

### Community 82 - "DoSang"
Cohesion: 0.18
Nodes (4): DoSang, ManHinh, ThuThatTest, Kế hoạch chuyển bản mẫu HTML sang Vue + Java

### Community 83 - "am-thanh.js"
Cohesion: 0.15
Nodes (18): CHUONG, dungTieng(), keu(), phatNhac(), reo(), reoChuong(), toChuong(), toNhac() (+10 more)

### Community 85 - "CapNhatApi"
Cohesion: 0.32
Nodes (3): CapNhatApi, BoChay, CapNhatApiTest

### Community 87 - "com.sun.jna.platform.win32.WinDef.HWND"
Cohesion: 0.07
Nodes (7): KhungDwm, Dwm, Win, AppBar, Shell32, User32, Dwmapi

### Community 88 - "BaoThuc.vue"
Cohesion: 0.20
Nodes (13): bat(), dangSua, ghi(), idSua, k, khiNao(), layNhac(), luu() (+5 more)

### Community 89 - "TepGanDay.vue"
Cohesion: 0.24
Nodes (9): CO_ANH_NHO, coAnhNho(), duoi(), HINH, hinhTep(), ngayChu(), NAY, emit (+1 more)

### Community 90 - "Tep.vue"
Cohesion: 0.06
Nodes (44): buocToi(), chonHet(), chonMuc(), chuaChon(), giuLai(), khoang(), viTri(), dungBao() (+36 more)

### Community 92 - "duong-dan.js"
Cohesion: 0.18
Nodes (17): chuThich(), dang, nhom, props, bo(), dacBiet(), gocChua(), KHAY (+9 more)

### Community 94 - "list"
Cohesion: 0.11
Nodes (5): Muc, TrangThai, XemTep, KetQua, Muc

### Community 96 - ".dangKy"
Cohesion: 0.13
Nodes (5): LoaiTep, TepApi, ThuMucMo, Viec, ViecChep

### Community 98 - "Com.java"
Cohesion: 0.21
Nodes (5): CanhXoa, Goi, HoiLoai, SauKhiXoa, TruocKhiXoa

### Community 99 - "Khoa"
Cohesion: 0.12
Nodes (7): UngDungDaCai, Khoa, Noi, MAY, MAY_32, TAI_KHOAN, NhipNgayTuGoTest

### Community 100 - "DoSangLaptop.java"
Cohesion: 0.13
Nodes (5): DoSangLaptop, Cot, CURRENTBRIGHTNESS, INSTANCENAME, Doc

### Community 101 - ".ten"
Cohesion: 0.12
Nodes (6): Shlwapi, SuaTep, Kernel32, TienDo, SuaTepTest, TenTepTest

### Community 102 - ".dangKy"
Cohesion: 0.14
Nodes (7): CaiDatUngDungApi, Lam, ChayLenh, KetQua, Winget, DanhSach, Goi

### Community 103 - "kiem/package.json"
Cohesion: 0.33
Nodes (6): dependencies, playwright-core@^1.50.0, name, private, type, playwright-core

### Community 104 - "LichNhacTest"
Cohesion: 0.16
Nodes (5): DocJson, GioReo, HopThongBao, LichNhac, Nhac

### Community 105 - "HangViec"
Cohesion: 0.16
Nodes (6): HangViec, CongViec, KetQua, Viec, LoiWinget, HangViecTest

### Community 106 - ".doc"
Cohesion: 0.22
Nodes (3): KhoNhac, NhacSai, KhoNhacTest

### Community 107 - "Terminal.vue"
Cohesion: 0.16
Nodes (13): don, thoi, chay(), bamNut(), { cacMuc, noi, hoiLai, loi, dangChay, chay, traLoi, dung, don }, dangBoiDen(), dongY(), khung (+5 more)

### Community 109 - "CaiUngDung.vue"
Cohesion: 0.11
Nodes (21): dang, hoiWinget(), quayLai(), THE, trang, winget, SAP_XEP, chu (+13 more)

### Community 110 - "xem-tep.js"
Cohesion: 0.27
Nodes (9): CO_MAU, doSang(), MAC_DINH, maHex(), mauTuDiem(), sangHsl(), toiToi(), tuHsl() (+1 more)

### Community 111 - "CaiGoThatTest"
Cohesion: 0.19
Nodes (3): GoUngDung, LoiCaiGo, CaiGoThatTest

### Community 112 - "ChayWinget"
Cohesion: 0.15
Nodes (7): ChayWinget, Buoc, CAI, CHUAN_BI, TAI, TamWinget, TamWingetTest

### Community 114 - "ThuMucNhanh"
Cohesion: 0.19
Nodes (3): GanDay, ThuMucNhanh, Goc

### Community 120 - "TheCapNhat.vue"
Cohesion: 0.11
Nodes (20): hong, props, dangGo, emit, go(), phu, props, dangLam (+12 more)

### Community 121 - "org.junit.jupiter.params.ParameterizedTest"
Cohesion: 0.13
Nodes (4): LenhNguyHiem, LenhNguyHiemTest, PhuongTienApiTest, PhanLoaiTest

### Community 122 - "AnhNho"
Cohesion: 0.21
Nodes (3): AnhNho, Anh, AnhNhoTest

### Community 123 - "org.junit.jupiter.api.Test"
Cohesion: 0.14
Nodes (5): GiuKetNoiTest, TepTest, BangWingetTest, ChayTepTest, NghiMayTest

### Community 124 - "ChuongTrinhMo"
Cohesion: 0.11
Nodes (6): ChayTep, ChuKy, TepCai, ChuongTrinhMo, DaTuChoi, TheoDoi

### Community 125 - "GoiStore"
Cohesion: 0.20
Nodes (4): GoiStore, Goi, MucCai, PowerShell

### Community 126 - "DanhSach.vue"
Cohesion: 0.14
Nodes (17): cao, caoHang, cot, cuon, dangVe, emit, keo(), khung (+9 more)

### Community 127 - "MoTep"
Cohesion: 0.16
Nodes (3): LoiTep, MoTep, MoTepTest

### Community 129 - "loc.js"
Cohesion: 0.18
Nodes (14): emit, mo(), phu, props, tin, bo(), chuDung(), chuKyChu() (+6 more)

### Community 132 - ".dangKy"
Cohesion: 0.29
Nodes (3): HeThongApi, Viec, HeThongApiTest

### Community 133 - "chon-tep.js"
Cohesion: 0.23
Nodes (10): chiaLanGui(), DUNG_LUONG_TOI_DA, quaLon(), tenDep(), tuKeoTha(), tuOChon(), emit, nhan() (+2 more)

### Community 134 - "dungThaoTac"
Cohesion: 0.14
Nodes (25): dungKeo(), ra(), thaVao(), xong(), dem(), dungThaoTac(), chep(), dan() (+17 more)

### Community 139 - "DongGoi.vue"
Cohesion: 0.15
Nodes (13): emit, g, lam(), phu, props, them, viecChu, TEN_NGUON (+5 more)

### Community 140 - "TheTuTep.vue"
Cohesion: 0.22
Nodes (14): tai(), tim(), chuKy, dan, ds, duongDan, ghi(), hoi (+6 more)

### Community 141 - "phien.js"
Cohesion: 0.31
Nodes (8): catBot(), gonCuoi(), noiChu(), dungPhien(), thu(), traLoi(), goi, mo()

### Community 142 - "viec.js"
Cohesion: 0.30
Nodes (10): chay, donBang(), HINH, dangLam(), ghepViec(), boKhoiBang(), dungViec(), lanDoi (+2 more)

### Community 147 - "dong-goi.mjs"
Cohesion: 0.20
Nodes (9): backend, chay(), dist, goc, mvn(), nhan, ra, tam (+1 more)

### Community 149 - "coChu"
Cohesion: 0.25
Nodes (6): emit, coChu(), so(), tenHien(), phu, props

### Community 151 - "tai-len.js"
Cohesion: 0.25
Nodes (10): tha(), dangThem, guiMotLan(), PHAN, suaGiaoDien(), thanhGiaoDien(), them(), themTep() (+2 more)

### Community 154 - "SuaGiaoDien.vue"
Cohesion: 0.24
Nodes (9): GIAO_DIEN, LOAI, chac, DANG, datTen(), emit, loai, props (+1 more)

### Community 158 - "tep/MenuChuot.vue"
Cohesion: 0.40
Nodes (5): bang, cho, emit, phim(), props

### Community 159 - "DocChu"
Cohesion: 0.27
Nodes (3): DocChu, Chu, GanDayTest

### Community 160 - "Loai"
Cohesion: 0.36
Nodes (4): PhanLoai, Biet, Loai, ThongTinTep

### Community 161 - "xem-tep.js"
Cohesion: 0.39
Nodes (8): chup(), doi(), moAnh(), moVideo(), nenTrong(), noi(), [RONG, CAO], xemTep()

### Community 164 - "khay/nut.js"
Cohesion: 0.28
Nodes (7): HINH_MANG, lienKet(), nutNhanh(), cauHinh, may, TRO_NANG, nut

### Community 168 - "bo-cai.mjs"
Cohesion: 0.22
Nodes (6): app, batDau, danhDau, duLieu, im, nhuCu()

### Community 171 - "dungDuyet"
Cohesion: 0.46
Nodes (8): dungDuyet(), buoc(), di(), docNoi(), mo(), tai(), taiLai(), tim()

### Community 172 - "MotLenh.vue"
Cohesion: 0.25
Nodes (6): hong, ketQua, props, tieuDe, phan, props

### Community 173 - "dang-chay.test.js"
Cohesion: 0.39
Nodes (4): cuaSoCua(), gopDangChay(), khoaCua(), cua()

### Community 176 - "DanhSachHenGio.vue"
Cohesion: 0.48
Nodes (6): muc, props, tenAm(), gioMuc(), xepTheoGio(), nhacCuaBan

### Community 177 - "MenuNguon.vue"
Cohesion: 0.38
Nodes (6): chon(), emit, hoi, lam(), mo, nutThoi

### Community 179 - "tai-len.test.js"
Cohesion: 0.33
Nodes (4): api, guiTep, mau, xemTep

### Community 180 - "tep/HopHoi.vue"
Cohesion: 0.33
Nodes (4): chu, dongY, o, props

### Community 182 - "Loai"
Cohesion: 0.50
Nodes (4): Loai, BANG, TOAN_MAN_HINH, UNG_DUNG

## Knowledge Gaps
- **19 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `CHUAN_BI` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 785 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **64 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `vue` to `package.json`, `cau-hinh.js`, `CuaSoGiaoDien.vue`, `Icon.vue`, `KhoUngDung.vue`, `GioVaLap.vue`, `ThanhUngDung.vue`, `hanh-dong.js`, `trang/index.js`, `MucCapNhat.vue`, `viec-va-bai.js`, `Nhac.vue`, `LuoiGio.vue`, `loai-tep.js`, `ChayNgam.vue`, `ChiaManHinh.vue`, `nhac.js`, `OGoLenh.vue`, `FormHenGio.vue`, `SuaNut.vue`, `am-thanh.js`, `BaoThuc.vue`, `TepGanDay.vue`, `Tep.vue`, `duong-dan.js`, `Terminal.vue`, `CaiUngDung.vue`, `TheCapNhat.vue`, `DanhSach.vue`, `loc.js`, `chon-tep.js`, `dungThaoTac`, `DongGoi.vue`, `TheTuTep.vue`, `phien.js`, `viec.js`, `coChu`, `tai-len.js`, `SuaGiaoDien.vue`, `tep/MenuChuot.vue`, `MotLenh.vue`, `DanhSachHenGio.vue`, `MenuNguon.vue`, `tep/HopHoi.vue`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _19 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.11076923076923077 - nodes in this community are weakly interconnected._
- **Why does `CuaSoDangMo` connect `CuaSoDangMo` to `App.java`, `arraylist`, `UngDung`, `com.google.gson.JsonElement`, `.chay`, `XepCuaSo`, `ComVo`, `YeuCauSai`, `UngDungApiTest`, `HeThongApiTest.java`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `QuanLyCuaSo` connect `QuanLyCuaSo` to `CuaSoNen.java`, `App.java`, `com.google.gson.JsonElement`, `NhanChromium`, `.dat`, `.chay`, `com.sun.jna.platform.win32.WinDef.HWND`, `CuaSoUngDung`, `java.awt.Rectangle`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `Kho` be split into smaller, more focused modules?**
  _Cohesion score 0.08970099667774087 - nodes in this community are weakly interconnected._