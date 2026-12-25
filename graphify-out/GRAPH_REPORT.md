# Graph Report - app  (2026-12-26)

## Corpus Check
- 528 files · ~151,329 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 3927 nodes · 11303 edges · 163 communities (104 shown, 59 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 700 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1e8b7cf7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- HopLenh
- com.google.gson.JsonElement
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
- DoSangManRoi.java
- TrinhDuyetTrongSuot.java
- ChayNgamTest
- NhanChromium.java
- dung
- list
- MouseAdapter
- Hợp đồng giữa Vue và Java
- ThungRacTest
- GioVaLap.vue
- ThanhUngDung.vue
- lich/trang-thai.js
- gui
- .prettierrc.json
- app.mjs
- so-do.mjs
- BAI-HOC.md
- MucCapNhat.vue
- scripts
- DOI-CHIEU-WINDOWS.md
- UngDung
- viec-va-bai.js
- NoiDung.vue
- org.junit.jupiter.api.Test
- Nhac.vue
- TerminalApiTest
- lich/trang-thai.js
- com.sun.jna.Pointer
- java.nio.file.FileVisitResult
- dung-keo.js
- DieuKhienCuaSo
- loai-tep.js
- Mang
- NhanChromium
- ChayNgam.vue
- CheDo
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
- Terminal.vue
- AnhSangDem
- HamCuaSo
- HeThongApi.java
- am-thanh.js
- cau-hinh.js
- CapNhatApi
- com.sun.jna.ptr.IntByReference
- com.sun.jna.platform.win32.WinDef.HWND
- BaoThuc.vue
- TepGanDay.vue
- Tep.vue
- CuaSoKhac
- duong-dan.js
- CuaSoUngDung
- ThungRac.java
- YeuCauSai
- .dangKy
- TrangThaiMay
- Com.java
- Khoa
- DoSangLaptop
- .ten
- .dangKy
- kiem/package.json
- LichNhacTest
- HangViec
- .doc
- OChu.vue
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
- CuaSoNoi
- tep.test.js
- dungThaoTac
- LichNhacTest
- .cong
- O
- DongGoi.vue
- TheTuTep.vue
- .ten
- viec.js
- .thuMuc
- HangChuong
- ViecChep
- TepApiTest
- HopThongBao
- TachDauRa
- coChu
- GomLenh
- NghiMay
- UngDungApiTest
- HeThongApiTest.java
- dungKeo
- .cua
- tep/MenuChuot.vue
- DocChu
- DongHoGia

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

## Communities (163 total, 59 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.11
Nodes (24): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+16 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 4 - "com.google.gson.JsonElement"
Cohesion: 0.12
Nodes (4): ManHinhTepApi, TepManHinh, Kho, KhoTest

### Community 9 - "ve.js"
Cohesion: 0.24
Nodes (34): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+26 more)

### Community 10 - "KhoTaiLen"
Cohesion: 0.06
Nodes (12): TaiLenApi, Viec, DuongGoi, GoiTam, KhoTaiLen, DoVao, Muc, NguonGoi (+4 more)

### Community 12 - "cau-hinh.js"
Cohesion: 0.05
Nodes (63): cauHinh, laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), bayGio, gioPhut, hai() (+55 more)

### Community 13 - "CuaSoGiaoDien.vue"
Cohesion: 0.05
Nodes (53): chiaLanGui(), DUNG_LUONG_TOI_DA, quaLon(), tenDep(), tuKeoTha(), tuOChon(), bao, chon (+45 more)

### Community 14 - "Icon.vue"
Cohesion: 0.06
Nodes (46): moLienKet(), TRANG, hong, props, doi(), doiTatTieng(), guiMuc, im (+38 more)

### Community 17 - "KhoUngDung.vue"
Cohesion: 0.04
Nodes (71): moCuaSo(), dungLam(), lam(), moUngDung(), taiUngDung(), datBaoThuc(), capNhat(), cheDo (+63 more)

### Community 18 - "com.google.gson.JsonObject"
Cohesion: 0.16
Nodes (3): BoHenGio, LanReo, DaBao

### Community 19 - "DoSangManRoi.java"
Cohesion: 0.06
Nodes (3): Kernel32, Khoang, TrangThai

### Community 21 - "TrinhDuyetTrongSuot.java"
Cohesion: 0.08
Nodes (4): Khung, ComponentAdapter, FocusAdapter, KeyAdapter

### Community 22 - "ChayNgamTest"
Cohesion: 0.08
Nodes (11): ChayNgam, Nhom, UngDung, CuaSoHien, PhanLoai, Biet, Loai, ThongTinTep (+3 more)

### Community 23 - "NhanChromium.java"
Cohesion: 0.12
Nodes (3): CefDisplayHandlerAdapter, CefLifeSpanHandlerAdapter, TaiNhan

### Community 24 - "dung"
Cohesion: 0.18
Nodes (26): choToi(), dung(), ngu(), windows(), 'tắt máy bật lại vẫn đúng cấu hình'(), 'báo thức reo đúng giờ, báo lại được, tắt được'(), doiRoiTra(), 'khay, ứng dụng đang mở, nhạc, cập nhật trả lời đúng dạng'() (+18 more)

### Community 25 - "list"
Cohesion: 0.06
Nodes (3): ChinhSachGoi, CanhBaoGo, TenTep

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.17
Nodes (11): Bổ sung, Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`) (+3 more)

### Community 29 - "GioVaLap.vue"
Cohesion: 0.09
Nodes (49): batThu(), chonNgay, doi(), doiCuoi(), doiDau(), doiKieu(), doiNgay(), kieu (+41 more)

### Community 30 - "ThanhUngDung.vue"
Cohesion: 0.08
Nodes (21): daLuu, coVua(), cuaSoCua(), gopDangChay(), khoaCua(), dungKeoDock(), ghepThuTu(), bam() (+13 more)

### Community 31 - "lich/trang-thai.js"
Cohesion: 0.10
Nodes (38): them(), tha(), bao(), boViecChuaXep(), cauHoi, datViec(), loiLuu(), maMoi() (+30 more)

### Community 32 - "gui"
Cohesion: 0.06
Nodes (49): doc(), dongCuaSo(), goi(), gui(), guiTep(), LoiJava, luu(), nghe() (+41 more)

### Community 33 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, semi, singleQuote

### Community 34 - "app.mjs"
Cohesion: 0.20
Nodes (8): daCai, daGhep, exe, goc, java, nguon, thamSoNguon, cacViec

### Community 35 - "so-do.mjs"
Cohesion: 0.08
Nodes (22): dong, goc, loi, batDau, chay(), dung(), goc, graphify (+14 more)

### Community 40 - "MucCapNhat.vue"
Cohesion: 0.19
Nodes (13): donDuong(), laTepCai(), so(), soBan(), dangCai, ds, duong, duongSach (+5 more)

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

### Community 44 - "UngDung"
Cohesion: 0.12
Nodes (6): CuaSoDangMo, NhomUngDung, UngDung, Anh, Muc, UngDungTest

### Community 45 - "viec-va-bai.js"
Cohesion: 0.09
Nodes (48): dangTap, props, them(), bai, boHiep(), doiPhan(), emit, goChu() (+40 more)

### Community 46 - "NoiDung.vue"
Cohesion: 0.10
Nodes (29): bai, bam(), dangSua, props, xong(), goGhiChu(), goTen(), laTap (+21 more)

### Community 48 - "Nhac.vue"
Cohesion: 0.09
Nodes (30): dong1, dong2, props, diaChiNhung(), docLienKet(), lienKetUngDung(), LOAI, LOAI_NHAC (+22 more)

### Community 49 - "TerminalApiTest"
Cohesion: 0.06
Nodes (10): HangDauRa, Muc, PhienPowerShell, Nghe, TerminalApi, NghePhien, TienTrinhCon, TinHieu (+2 more)

### Community 50 - "lich/trang-thai.js"
Cohesion: 0.06
Nodes (53): loai, PHUT, ten, coLich, cham, cho(), DUONG_CUNG, viTri() (+45 more)

### Community 51 - "com.sun.jna.Pointer"
Cohesion: 0.16
Nodes (6): AmLuong, AmLuongUngDung, Am, Phien, Com, LoiCom

### Community 52 - "java.nio.file.FileVisitResult"
Cohesion: 0.11
Nodes (8): SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>

### Community 53 - "dung-keo.js"
Cohesion: 0.20
Nodes (23): batDau(), cotO(), cuonMep(), diChuyen(), huy(), keo, oTrong(), phim() (+15 more)

### Community 54 - "DieuKhienCuaSo"
Cohesion: 0.28
Nodes (3): TheoDoiUngDung, Cho, TheoDoiUngDungTest

### Community 55 - "loai-tep.js"
Cohesion: 0.08
Nodes (42): khay, laRac, mot, props, tong, cacNguon, daHien, lan (+34 more)

### Community 57 - "NhanChromium"
Cohesion: 0.15
Nodes (4): CanhTrang, Muc, ManHinhCho, NhanChromium

### Community 58 - "ChayNgam.vue"
Cohesion: 0.12
Nodes (27): cuaBan(), dangGiu(), doiGiu(), dungLuong(), heThong(), HINH, hinhCua(), khongCan() (+19 more)

### Community 59 - "CheDo"
Cohesion: 0.12
Nodes (5): CheDoApi, CheDo, HinhNenWindows, ThanhTacVu, AppBar

### Community 60 - "ChiaManHinh.vue"
Cohesion: 0.04
Nodes (59): anhUngDung(), bo(), boGhim(), CO_SAN, cuaWindows, dangMo, dieuKhienCuaSo(), ghim() (+51 more)

### Community 61 - ".dat"
Cohesion: 0.14
Nodes (8): BoCucThanh, ThanhNoi, ThanhGiuCho, Mep, DUOI, PHAI, TRAI, TREN

### Community 62 - "bao-thuc/du-lieu.js"
Cohesion: 0.17
Nodes (21): ngay, muc, props, tenAm(), cungNgay(), formTu(), gioMuc(), keTiep() (+13 more)

### Community 63 - "CongNoiBo"
Cohesion: 0.14
Nodes (6): CongNoiBo, Lenh, LenhDoc, LenhNhan, LenhTep, Tep

### Community 64 - ".chay"
Cohesion: 0.09
Nodes (5): App, BieuTuongKhay, NhatKy, ThuMuc, TuChay

### Community 65 - "Nguon"
Cohesion: 0.17
Nodes (5): MayThat, Nguon, KieuNgu, May, NguonTest

### Community 66 - "PhuongTien"
Cohesion: 0.13
Nodes (8): PhuongTienApi, PhuongTien, TrangThai, Viec, PHAT, SAU, TRUOC, PhuongTienTest

### Community 67 - "CuaSoDangMo"
Cohesion: 0.14
Nodes (3): CuaSo, DieuKhienCuaSo, DoiChuY

### Community 68 - "App"
Cohesion: 0.29
Nodes (3): App, chayViec(), 'tắt mở lại vẫn còn lịch và giao diện đã chọn'()

### Community 70 - "XepCuaSo"
Cohesion: 0.20
Nodes (4): XepCuaSo, O, ViTri, XepCuaSoTest

### Community 71 - "DoSangManRoi"
Cohesion: 0.16
Nodes (4): DoSangManRoi, Doc, TepTest, ThietBiTest

### Community 72 - "nhac.js"
Cohesion: 0.48
Nodes (6): LOAI_TEP, phatDuoc(), taiNhac(), themMot(), themNhac(), xoaNhac()

### Community 73 - "OGoLenh.vue"
Cohesion: 0.13
Nodes (15): taoLichSu(), hong, ketQua, props, tieuDe, phan, props, chu (+7 more)

### Community 74 - "BieuTuong"
Cohesion: 0.14
Nodes (3): BieuTuong, BieuTuongNhoTest, BieuTuongTest

### Community 75 - "ComVo"
Cohesion: 0.13
Nodes (7): Ole32, ComVo, Ole, Shell32, LietKeUngDung, Tho, Shell32

### Community 77 - "WinHeThong"
Cohesion: 0.10
Nodes (8): WinHeThong, Gdi32, Iphlpapi, Kernel32, ManHinhWin, Pin, Powrprof, User32

### Community 78 - "FormHenGio.vue"
Cohesion: 0.13
Nodes (16): khiNao(), formMoi(), gioCua(), hai(), thuNgayDai(), emit, f, gio (+8 more)

### Community 79 - "Terminal.vue"
Cohesion: 0.07
Nodes (33): catBot(), gonCuoi(), noiChu(), thoi, doiCho(), donNut(), NUT_MAC_DINH, dungPhien() (+25 more)

### Community 81 - "HamCuaSo"
Cohesion: 0.08
Nodes (5): NhanDang, HamCuaSo, Duyet, Dwm, MoBangVo

### Community 82 - "HeThongApi.java"
Cohesion: 0.10
Nodes (8): HeThongApi, Viec, DoSang, ManHinh, LoiWindows, HeThongApiTest, ThuThatTest, Kế hoạch chuyển bản mẫu HTML sang Vue + Java

### Community 83 - "am-thanh.js"
Cohesion: 0.14
Nodes (19): CHUONG, dungTieng(), keu(), phatNhac(), reo(), reoChuong(), toChuong(), toNhac() (+11 more)

### Community 84 - "cau-hinh.js"
Cohesion: 0.07
Nodes (26): dat(), daXem(), dangDung(), doiBen(), doiBoCuc(), KIEU_SAN, CU, dang (+18 more)

### Community 85 - "CapNhatApi"
Cohesion: 0.32
Nodes (3): CapNhatApi, BoChay, CapNhatApiTest

### Community 87 - "com.sun.jna.platform.win32.WinDef.HWND"
Cohesion: 0.07
Nodes (10): Shell32, Vo, KhungDwm, Dwm, Shlwapi, Kernel32, Win, Shell32 (+2 more)

### Community 88 - "BaoThuc.vue"
Cohesion: 0.18
Nodes (15): bat(), dangSua, ghi(), idSua, k, khiNao(), layNhac(), luu() (+7 more)

### Community 89 - "TepGanDay.vue"
Cohesion: 0.24
Nodes (9): CO_ANH_NHO, coAnhNho(), duoi(), HINH, hinhTep(), ngayChu(), NAY, emit (+1 more)

### Community 90 - "Tep.vue"
Cohesion: 0.06
Nodes (34): dungBao(), im(), noi(), thu(), gonManh(), chu, dongY, o (+26 more)

### Community 92 - "duong-dan.js"
Cohesion: 0.13
Nodes (30): chuThich(), dang, nhom, props, dungDuyet(), buoc(), di(), docNoi() (+22 more)

### Community 93 - "CuaSoUngDung"
Cohesion: 0.17
Nodes (7): CuaSoUngDung, WindowAdapter, Trang, Loai, BANG, TOAN_MAN_HINH, UNG_DUNG

### Community 94 - "ThungRac.java"
Cohesion: 0.15
Nodes (4): GanDay, XemTep, KetQua, Muc

### Community 96 - ".dangKy"
Cohesion: 0.16
Nodes (4): LoaiTep, TepApi, ThuMucMo, Viec

### Community 98 - "Com.java"
Cohesion: 0.21
Nodes (5): CanhXoa, Goi, HoiLoai, SauKhiXoa, TruocKhiXoa

### Community 99 - "Khoa"
Cohesion: 0.12
Nodes (7): UngDungDaCai, Khoa, Noi, MAY, MAY_32, TAI_KHOAN, NhipNgayTuGoTest

### Community 100 - "DoSangLaptop"
Cohesion: 0.33
Nodes (5): DoSangLaptop, Cot, CURRENTBRIGHTNESS, INSTANCENAME, Doc

### Community 101 - ".ten"
Cohesion: 0.15
Nodes (4): SuaTep, TienDo, SuaTepTest, TenTepTest

### Community 102 - ".dangKy"
Cohesion: 0.14
Nodes (7): CaiDatUngDungApi, Lam, ChayLenh, KetQua, Winget, DanhSach, Goi

### Community 103 - "kiem/package.json"
Cohesion: 0.33
Nodes (6): dependencies, playwright-core@^1.50.0, name, private, type, playwright-core

### Community 104 - "LichNhacTest"
Cohesion: 0.19
Nodes (4): DocJson, GioReo, LichNhac, Nhac

### Community 105 - "HangViec"
Cohesion: 0.16
Nodes (6): HangViec, CongViec, KetQua, Viec, LoiWinget, HangViecTest

### Community 106 - ".doc"
Cohesion: 0.17
Nodes (4): HenGioApi, KhoNhac, NhacSai, KhoNhacTest

### Community 107 - "OChu.vue"
Cohesion: 0.40
Nodes (5): dangGo, emit, nhap(), o, props

### Community 109 - "CaiUngDung.vue"
Cohesion: 0.11
Nodes (20): dang, hoiWinget(), quayLai(), THE, trang, winget, chu, dangTai (+12 more)

### Community 110 - "xem-tep.js"
Cohesion: 0.17
Nodes (17): CO_MAU, doSang(), MAC_DINH, maHex(), mauTuDiem(), sangHsl(), toiToi(), tuHsl() (+9 more)

### Community 111 - "CaiGoThatTest"
Cohesion: 0.19
Nodes (3): GoUngDung, LoiCaiGo, CaiGoThatTest

### Community 112 - "ChayWinget"
Cohesion: 0.15
Nodes (7): ChayWinget, Buoc, CAI, CHUAN_BI, TAI, TamWinget, TamWingetTest

### Community 120 - "TheCapNhat.vue"
Cohesion: 0.13
Nodes (18): dangGo, emit, go(), phu, props, dangLam, emit, hop (+10 more)

### Community 121 - "org.junit.jupiter.params.ParameterizedTest"
Cohesion: 0.18
Nodes (3): LenhNguyHiem, LenhNguyHiemTest, PhuongTienApiTest

### Community 122 - "AnhNho"
Cohesion: 0.22
Nodes (3): AnhNho, Anh, AnhNhoTest

### Community 123 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (6): CauTrucTest, GiuKetNoiTest, BangWingetTest, ChayTepTest, DongLenhTest, NghiMayTest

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
Cohesion: 0.17
Nodes (3): LoiTep, MoTep, MoTepTest

### Community 128 - "ViecChepTest"
Cohesion: 0.15
Nodes (3): GanDayTest, TaoThu, ViecChepTest

### Community 129 - "loc.js"
Cohesion: 0.18
Nodes (14): emit, mo(), phu, props, tin, bo(), chuDung(), chuKyChu() (+6 more)

### Community 133 - "tep.test.js"
Cohesion: 0.19
Nodes (13): buocToi(), chonHet(), chonMuc(), chuaChon(), giuLai(), khoang(), viTri(), ALT (+5 more)

### Community 134 - "dungThaoTac"
Cohesion: 0.21
Nodes (17): dem(), dungThaoTac(), chep(), dan(), doiTen(), donKhay(), duaVao(), giuLay() (+9 more)

### Community 137 - ".cong"
Cohesion: 0.13
Nodes (3): HenGioApiTest, TaiLenApiTest, CongNoiBoTest

### Community 139 - "DongGoi.vue"
Cohesion: 0.15
Nodes (13): emit, g, lam(), phu, props, them, viecChu, TEN_NGUON (+5 more)

### Community 140 - "TheTuTep.vue"
Cohesion: 0.22
Nodes (14): tai(), tim(), chuKy, dan, ds, duongDan, ghi(), hoi (+6 more)

### Community 142 - "viec.js"
Cohesion: 0.28
Nodes (11): chay, donBang(), HINH, dangLam(), ghepViec(), boKhoiBang(), dungViec(), lanDoi (+3 more)

### Community 149 - "coChu"
Cohesion: 0.25
Nodes (6): emit, coChu(), so(), tenHien(), phu, props

### Community 154 - "dungKeo"
Cohesion: 0.38
Nodes (4): dungKeo(), ra(), thaVao(), xong()

### Community 158 - "tep/MenuChuot.vue"
Cohesion: 0.40
Nodes (5): bang, cho, emit, phim(), props

## Knowledge Gaps
- **19 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `CHUAN_BI` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 778 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **59 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `cau-hinh.js` to `package.json`, `CuaSoGiaoDien.vue`, `Icon.vue`, `KhoUngDung.vue`, `GioVaLap.vue`, `ThanhUngDung.vue`, `lich/trang-thai.js`, `gui`, `MucCapNhat.vue`, `viec-va-bai.js`, `NoiDung.vue`, `Nhac.vue`, `lich/trang-thai.js`, `dung-keo.js`, `loai-tep.js`, `ChayNgam.vue`, `ChiaManHinh.vue`, `bao-thuc/du-lieu.js`, `nhac.js`, `OGoLenh.vue`, `FormHenGio.vue`, `Terminal.vue`, `am-thanh.js`, `cau-hinh.js`, `BaoThuc.vue`, `TepGanDay.vue`, `Tep.vue`, `duong-dan.js`, `OChu.vue`, `CaiUngDung.vue`, `TheCapNhat.vue`, `DanhSach.vue`, `loc.js`, `DongGoi.vue`, `TheTuTep.vue`, `viec.js`, `coChu`, `tep/MenuChuot.vue`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _19 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.11076923076923077 - nodes in this community are weakly interconnected._
- **Why does `CuaSoDangMo` connect `UngDung` to `com.google.gson.JsonElement`, `App.java`, `list`, `.chay`, `CuaSoDangMo`, `XepCuaSo`, `ComVo`, `HamCuaSo`, `YeuCauSai`, `UngDungApiTest`, `HeThongApiTest.java`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `QuanLyCuaSo` connect `QuanLyCuaSo` to `com.google.gson.JsonElement`, `CuaSoNen.java`, `App.java`, `list`, `NhanChromium`, `.dat`, `.chay`, `XepCuaSo`, `.noiTinhNang`, `CuaSoUngDung`, `CuaSoNoi`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `com.google.gson.JsonElement` be split into smaller, more focused modules?**
  _Cohesion score 0.11942959001782531 - nodes in this community are weakly interconnected._