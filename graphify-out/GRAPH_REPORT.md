# Graph Report - app  (2026-12-26)

## Corpus Check
- 530 files · ~152,122 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 12 file(s) not represented in the graph (top: (none) 3, .bat 2, .woff2 2)

## Summary
- 3941 nodes · 11325 edges · 161 communities (104 shown, 57 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 700 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a0350b4f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- package.json
- Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)
- HopLenh
- tep.test.js
- path
- nhipngay:nhip-ngay
- CuaSoNen.java
- ve.js
- KhoTaiLen
- com.google.gson.JsonElement
- cau-hinh.js
- CuaSoGiaoDien.vue
- Icon.vue
- TrinhDuyetTrongSuot
- QuanLyCuaSo
- KhoUngDung.vue
- com.google.gson.JsonObject
- path
- TrinhDuyetTrongSuot.java
- ChayNgamTest
- NhanChromium.java
- dung
- MouseAdapter
- Hợp đồng giữa Vue và Java
- ThungRacTest
- GioVaLap.vue
- vitest
- hanh-dong.js
- TheThongBao.vue
- .prettierrc.json
- com.sun.jna.WString
- so-do.mjs
- BAI-HOC.md
- BieuTuongKhay.java
- MucCapNhat.vue
- scripts
- DOI-CHIEU-WINDOWS.md
- UngDung
- viec-va-bai.js
- java.util.regex.Pattern
- org.junit.jupiter.api.Test
- Nhac.vue
- TerminalApiTest
- vue
- com.sun.jna.Pointer
- java.nio.file.FileVisitResult
- so-do.mjs
- DieuKhienCuaSo
- loai-tep.js
- .dangKy
- NhanChromium
- DoSangLaptop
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
- com.sun.jna.platform.win32.WinNT.HANDLE
- WinHeThong
- FormHenGio.vue
- SuaNut.vue
- AnhSangDem
- HamCuaSo
- .dangKy
- am-thanh.js
- MucDoiChieu.vue
- CapNhatApi
- dungKeo
- CuaSoUngDung.java
- BaoThuc.vue
- TepGanDay.vue
- Tep.vue
- CuaSoKhac
- duong-dan.js
- CuaSoUngDung
- Nhịp Ngày
- YeuCauSai
- .dangKy
- Com.java
- Khoa
- .ten
- .dangKy
- kiem/package.json
- HangViec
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
- dungThaoTac
- LichNhacTest
- .cong
- O
- DongGoi.vue
- TheTuTep.vue
- phien.js
- viec.js
- .thuMuc
- .tuHienManHinhCho
- TepApiTest
- dong-goi.mjs
- TachDauRa
- coChu
- GomLenh
- UngDungApiTest
- HeThongApiTest.java
- SuaGiaoDien.vue
- .cua
- tep/MenuChuot.vue
- DocChu
- DongHoGia
- CuaSoHien
- DongLenhTest
- MotLenh.vue
- CaiDatUngDungApiTest
- CauTrucTest
- Loai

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

## Communities (161 total, 57 thin omitted)

### Community 1 - "package.json"
Cohesion: 0.12
Nodes (22): dependencies, vue@^3.5.48, devDependencies, eslint@^10.17.0, eslint-config-prettier@^10.2.0, @eslint/js@^10.0.1, eslint-plugin-vue@^10.14.0, globals@^17.15.1 (+14 more)

### Community 2 - "Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)"
Cohesion: 0.14
Nodes (13): 1. Kết quả nghiên cứu (đo ngày 26/12/2026 trên máy này), 2. Kiến trúc, 3.1 Bật máy lại là đúng như cũ, 3.2 Phím tắt Windows dùng được hết, 3.3 Chuyển về giao diện Windows, 3.4 Cài bản mới và cập nhật, 3. Ba yêu cầu bắt buộc, 4. Các giai đoạn (+5 more)

### Community 4 - "tep.test.js"
Cohesion: 0.19
Nodes (13): buocToi(), chonHet(), chonMuc(), chuaChon(), giuLai(), khoang(), viTri(), ALT (+5 more)

### Community 9 - "ve.js"
Cohesion: 0.12
Nodes (51): bg(), fg(), bg(), fg(), bg(), fg(), bg(), fg() (+43 more)

### Community 10 - "KhoTaiLen"
Cohesion: 0.06
Nodes (10): DuongGoi, GoiTam, KhoTaiLen, DoVao, Muc, NguonGoi, PhanLoaiGoi, TepKhongNhan (+2 more)

### Community 11 - "com.google.gson.JsonElement"
Cohesion: 0.07
Nodes (5): CauHinhApi, CheDoApi, MoNgoai, Kho, LoiWindows

### Community 12 - "cau-hinh.js"
Cohesion: 0.04
Nodes (81): cauHinh, dat(), laDoiTuong(), MAC_DINH, taiCauHinh(), tron(), g, mau (+73 more)

### Community 13 - "CuaSoGiaoDien.vue"
Cohesion: 0.08
Nodes (38): chiaLanGui(), DUNG_LUONG_TOI_DA, quaLon(), tenDep(), tuKeoTha(), tuOChon(), bao, chon (+30 more)

### Community 14 - "Icon.vue"
Cohesion: 0.04
Nodes (72): moLienKet(), TRANG, doi(), doiTatTieng(), guiMuc, im, cuaBan(), dangGiu() (+64 more)

### Community 16 - "QuanLyCuaSo"
Cohesion: 0.11
Nodes (4): CuaSoApi, CuaSoNoi, QuanLyCuaSo, Trang

### Community 17 - "KhoUngDung.vue"
Cohesion: 0.03
Nodes (120): doc(), dongCuaSo(), goi(), gui(), guiTep(), LoiJava, luu(), moCuaSo() (+112 more)

### Community 18 - "com.google.gson.JsonObject"
Cohesion: 0.06
Nodes (13): BoHenGio, LanReo, DaBao, DocJson, GioReo, HangChuong, HopThongBao, KhoNhac (+5 more)

### Community 21 - "TrinhDuyetTrongSuot.java"
Cohesion: 0.07
Nodes (4): Khung, ComponentAdapter, FocusAdapter, KeyAdapter

### Community 22 - "ChayNgamTest"
Cohesion: 0.09
Nodes (10): ChayNgam, Nhom, UngDung, PhanLoai, Biet, Loai, ThongTinTep, TienTrinh (+2 more)

### Community 24 - "dung"
Cohesion: 0.18
Nodes (26): choToi(), dung(), ngu(), windows(), 'tắt máy bật lại vẫn đúng cấu hình'(), 'báo thức reo đúng giờ, báo lại được, tắt được'(), doiRoiTra(), 'khay, ứng dụng đang mở, nhạc, cập nhật trả lời đúng dạng'() (+18 more)

### Community 27 - "Hợp đồng giữa Vue và Java"
Cohesion: 0.17
Nodes (11): Bổ sung, Cập nhật (`CapNhatApi`), Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có), Hẹn giờ (`HenGioApi`), Hệ thống (`HeThongApi`), Hợp đồng giữa Vue và Java, Terminal, nhạc (`TerminalApi`, `PhuongTienApi`), Tải lên (`TaiLenApi`) (+3 more)

### Community 29 - "GioVaLap.vue"
Cohesion: 0.08
Nodes (51): batThu(), chonNgay, doi(), doiCuoi(), doiDau(), doiKieu(), doiNgay(), kieu (+43 more)

### Community 30 - "vitest"
Cohesion: 0.05
Nodes (33): dangMo, dieuKhienCuaSo(), xepThe(), api, guiTep, mau, xemTep, daLuu (+25 more)

### Community 31 - "hanh-dong.js"
Cohesion: 0.04
Nodes (115): laTap, props, props, loai, PHUT, ten, them(), coLich (+107 more)

### Community 32 - "TheThongBao.vue"
Cohesion: 0.83
Nodes (3): dem(), emit, giu()

### Community 33 - ".prettierrc.json"
Cohesion: 0.50
Nodes (3): printWidth, semi, singleQuote

### Community 34 - "com.sun.jna.WString"
Cohesion: 0.18
Nodes (4): Shell32, Shlwapi, Kernel32, TienDo

### Community 35 - "so-do.mjs"
Cohesion: 0.10
Nodes (16): dong, goc, loi, CAM, loi, giaLapJava(), vite@^8.4.6, daCai (+8 more)

### Community 40 - "MucCapNhat.vue"
Cohesion: 0.19
Nodes (13): donDuong(), laTepCai(), so(), soBan(), dangCai, ds, duong, duongSach (+5 more)

### Community 41 - "scripts"
Cohesion: 0.29
Nodes (7): scripts, build, dev, format, gia-lap, lint, test

### Community 44 - "UngDung"
Cohesion: 0.20
Nodes (4): CuaSoDangMo, UngDung, Anh, Muc

### Community 45 - "viec-va-bai.js"
Cohesion: 0.06
Nodes (66): bai, bam(), dangSua, props, xong(), dangTap, props, them() (+58 more)

### Community 48 - "Nhac.vue"
Cohesion: 0.09
Nodes (29): dong1, dong2, props, diaChiNhung(), docLienKet(), lienKetUngDung(), LOAI, LOAI_NHAC (+21 more)

### Community 49 - "TerminalApiTest"
Cohesion: 0.06
Nodes (10): HangDauRa, Muc, PhienPowerShell, Nghe, TerminalApi, NghePhien, TienTrinhCon, TinHieu (+2 more)

### Community 50 - "vue"
Cohesion: 0.14
Nodes (19): bayGio, gioPhut, hai(), THU, thuNgay, gio(), hai(), lichTrongNgay() (+11 more)

### Community 51 - "com.sun.jna.Pointer"
Cohesion: 0.13
Nodes (8): AmLuong, AmLuongUngDung, Am, Phien, Com, LoiCom, Mang, Noi

### Community 52 - "java.nio.file.FileVisitResult"
Cohesion: 0.10
Nodes (9): SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<>, SimpleFileVisitor<> (+1 more)

### Community 53 - "so-do.mjs"
Cohesion: 0.29
Nodes (7): batDau, chay(), dung(), goc, graphify, KET_QUA, kho

### Community 54 - "DieuKhienCuaSo"
Cohesion: 0.28
Nodes (3): TheoDoiUngDung, Cho, TheoDoiUngDungTest

### Community 55 - "loai-tep.js"
Cohesion: 0.08
Nodes (42): khay, laRac, mot, props, tong, cacNguon, daHien, lan (+34 more)

### Community 57 - "NhanChromium"
Cohesion: 0.12
Nodes (6): CanhTrang, Muc, ManHinhCho, NhanChromium, CefDisplayHandlerAdapter, CefLifeSpanHandlerAdapter

### Community 58 - "DoSangLaptop"
Cohesion: 0.33
Nodes (5): DoSangLaptop, Cot, CURRENTBRIGHTNESS, INSTANCENAME, Doc

### Community 60 - "ChiaManHinh.vue"
Cohesion: 0.07
Nodes (35): bo(), locUngDung(), ds, tim(), timUngDung(), bamEscape(), cuaSo, daChon (+27 more)

### Community 61 - ".dat"
Cohesion: 0.10
Nodes (11): BoCucThanh, ThanhNoi, ThanhGiuCho, Mep, DUOI, PHAI, TRAI, TREN (+3 more)

### Community 62 - "bao-thuc/du-lieu.js"
Cohesion: 0.17
Nodes (21): ngay, muc, props, tenAm(), cungNgay(), formTu(), gioMuc(), keTiep() (+13 more)

### Community 63 - "CongNoiBo"
Cohesion: 0.13
Nodes (5): CongNoiBo, LenhDoc, LenhNhan, LenhTep, Tep

### Community 64 - ".chay"
Cohesion: 0.07
Nodes (8): App, NhatKy, ThuMuc, CheDo, HinhNenWindows, ThanhTacVu, TuChay, KhoTest

### Community 65 - "Nguon"
Cohesion: 0.17
Nodes (5): MayThat, Nguon, KieuNgu, May, NguonTest

### Community 66 - "PhuongTien"
Cohesion: 0.13
Nodes (8): PhuongTienApi, PhuongTien, TrangThai, Viec, PHAT, SAU, TRUOC, PhuongTienTest

### Community 67 - "CuaSoDangMo"
Cohesion: 0.16
Nodes (3): CuaSo, DieuKhienCuaSo, DoiChuY

### Community 68 - "App"
Cohesion: 0.29
Nodes (3): App, chayViec(), 'tắt mở lại vẫn còn lịch và giao diện đã chọn'()

### Community 69 - "ComShell"
Cohesion: 0.18
Nodes (3): ComShell, ThungRac, KetQuaXoa

### Community 70 - "XepCuaSo"
Cohesion: 0.16
Nodes (4): XepCuaSo, O, ViTri, XepCuaSoTest

### Community 71 - "DoSangManRoi"
Cohesion: 0.23
Nodes (3): DoSangManRoi, Doc, TepTest

### Community 72 - "nhac.js"
Cohesion: 0.48
Nodes (6): LOAI_TEP, phatDuoc(), taiNhac(), themMot(), themNhac(), xoaNhac()

### Community 73 - "OGoLenh.vue"
Cohesion: 0.24
Nodes (9): taoLichSu(), chu, gui(), lat(), lichSu, o, phat, phim() (+1 more)

### Community 74 - "BieuTuong"
Cohesion: 0.15
Nodes (3): BieuTuong, BieuTuongNhoTest, BieuTuongTest

### Community 75 - "ComVo"
Cohesion: 0.11
Nodes (7): Ole32, Shell32, ComVo, Ole, Vo, LietKeUngDung, Tho

### Community 76 - "com.sun.jna.platform.win32.WinNT.HANDLE"
Cohesion: 0.16
Nodes (4): DanhThucMay, Kernel32, Khoang, DanhThucMayTest

### Community 77 - "WinHeThong"
Cohesion: 0.08
Nodes (11): Shell32, Dwm, User32, WinHeThong, Gdi32, Iphlpapi, Kernel32, ManHinhWin (+3 more)

### Community 78 - "FormHenGio.vue"
Cohesion: 0.13
Nodes (16): khiNao(), formMoi(), gioCua(), hai(), thuNgayDai(), emit, f, gio (+8 more)

### Community 79 - "SuaNut.vue"
Cohesion: 0.18
Nodes (13): doiCho(), donNut(), NUT_MAC_DINH, banNhap(), ds, loi, luu(), macDinh() (+5 more)

### Community 81 - "HamCuaSo"
Cohesion: 0.09
Nodes (4): NhanDang, HamCuaSo, Duyet, MoBangVo

### Community 82 - ".dangKy"
Cohesion: 0.11
Nodes (8): HeThongApi, Viec, Lenh, DoSang, ManHinh, HeThongApiTest, ThuThatTest, Kế hoạch chuyển bản mẫu HTML sang Vue + Java

### Community 83 - "am-thanh.js"
Cohesion: 0.14
Nodes (19): CHUONG, dungTieng(), keu(), phatNhac(), reo(), reoChuong(), toChuong(), toNhac() (+11 more)

### Community 85 - "CapNhatApi"
Cohesion: 0.32
Nodes (3): CapNhatApi, BoChay, CapNhatApiTest

### Community 86 - "dungKeo"
Cohesion: 0.38
Nodes (4): dungKeo(), ra(), thaVao(), xong()

### Community 87 - "CuaSoUngDung.java"
Cohesion: 0.15
Nodes (5): ChuTienTrinh, Cua, KhungDwm, Dwm, Dwmapi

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
Cohesion: 0.24
Nodes (3): WindowAdapter, CuaSoUngDung, WindowAdapter

### Community 94 - "Nhịp Ngày"
Cohesion: 0.40
Nodes (4): Chạy và đóng gói, Công nghệ, Lưu ý, Nhịp Ngày

### Community 95 - "YeuCauSai"
Cohesion: 0.15
Nodes (5): CaiDatUngDungApi, Lam, HenGioApi, UngDungApi, YeuCauSai

### Community 96 - ".dangKy"
Cohesion: 0.15
Nodes (5): LoaiTep, TepApi, ThuMucMo, Viec, ViecChep

### Community 98 - "Com.java"
Cohesion: 0.21
Nodes (5): CanhXoa, Goi, HoiLoai, SauKhiXoa, TruocKhiXoa

### Community 99 - "Khoa"
Cohesion: 0.12
Nodes (7): UngDungDaCai, Khoa, Noi, MAY, MAY_32, TAI_KHOAN, NhipNgayTuGoTest

### Community 101 - ".ten"
Cohesion: 0.19
Nodes (3): SaoChep, SuaTep, SuaTepTest

### Community 102 - ".dangKy"
Cohesion: 0.18
Nodes (5): ChayLenh, KetQua, Winget, DanhSach, Goi

### Community 103 - "kiem/package.json"
Cohesion: 0.33
Nodes (6): dependencies, playwright-core@^1.50.0, name, private, type, playwright-core

### Community 105 - "HangViec"
Cohesion: 0.10
Nodes (10): ChayTep, ChuKy, TepCai, GoUngDung, HangViec, CongViec, KetQua, Viec (+2 more)

### Community 107 - "Terminal.vue"
Cohesion: 0.17
Nodes (12): thoi, chay(), bamNut(), { cacMuc, noi, hoiLai, loi, dangChay, chay, traLoi, dung, don }, dangBoiDen(), dongY(), khung, nut (+4 more)

### Community 109 - "CaiUngDung.vue"
Cohesion: 0.11
Nodes (21): dang, hoiWinget(), quayLai(), THE, trang, winget, SAP_XEP, chu (+13 more)

### Community 110 - "xem-tep.js"
Cohesion: 0.17
Nodes (17): CO_MAU, doSang(), MAC_DINH, maHex(), mauTuDiem(), sangHsl(), toiToi(), tuHsl() (+9 more)

### Community 112 - "ChayWinget"
Cohesion: 0.15
Nodes (7): ChayWinget, Buoc, CAI, CHUAN_BI, TAI, TamWinget, TamWingetTest

### Community 114 - "ThuMucNhanh"
Cohesion: 0.13
Nodes (6): ManHinhTepApi, TepManHinh, GanDay, ThuMucNhanh, Goc, Muc

### Community 120 - "TheCapNhat.vue"
Cohesion: 0.11
Nodes (20): hong, props, dangGo, emit, go(), phu, props, dangLam (+12 more)

### Community 121 - "org.junit.jupiter.params.ParameterizedTest"
Cohesion: 0.12
Nodes (5): LenhNguyHiem, TenTep, LenhNguyHiemTest, PhuongTienApiTest, TenTepTest

### Community 122 - "AnhNho"
Cohesion: 0.21
Nodes (3): AnhNho, Anh, AnhNhoTest

### Community 123 - "org.junit.jupiter.api.Test"
Cohesion: 0.13
Nodes (5): GiuKetNoiTest, BangWingetTest, ChayTepTest, NghiMayTest, ThietBiTest

### Community 124 - "ChuongTrinhMo"
Cohesion: 0.16
Nodes (3): ChuongTrinhMo, DaTuChoi, TheoDoi

### Community 125 - "GoiStore"
Cohesion: 0.20
Nodes (4): GoiStore, Goi, MucCai, PowerShell

### Community 126 - "DanhSach.vue"
Cohesion: 0.14
Nodes (17): cao, caoHang, cot, cuon, dangVe, emit, keo(), khung (+9 more)

### Community 127 - "MoTep"
Cohesion: 0.15
Nodes (3): LoiTep, MoTep, MoTepTest

### Community 128 - "ViecChepTest"
Cohesion: 0.14
Nodes (3): GanDayTest, TaoThu, ViecChepTest

### Community 129 - "loc.js"
Cohesion: 0.18
Nodes (14): emit, mo(), phu, props, tin, bo(), chuDung(), chuKyChu() (+6 more)

### Community 134 - "dungThaoTac"
Cohesion: 0.21
Nodes (17): dem(), dungThaoTac(), chep(), dan(), doiTen(), donKhay(), duaVao(), giuLay() (+9 more)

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

### Community 143 - ".thuMuc"
Cohesion: 0.22
Nodes (3): XemTep, KetQua, XemTepTest

### Community 147 - "dong-goi.mjs"
Cohesion: 0.11
Nodes (15): backend, chay(), dist, goc, mvn(), nhan, ra, tam (+7 more)

### Community 149 - "coChu"
Cohesion: 0.25
Nodes (6): emit, coChu(), so(), tenHien(), phu, props

### Community 154 - "SuaGiaoDien.vue"
Cohesion: 0.28
Nodes (8): LOAI, chac, DANG, datTen(), emit, loai, props, xoa()

### Community 158 - "tep/MenuChuot.vue"
Cohesion: 0.40
Nodes (5): bang, cho, emit, phim(), props

### Community 172 - "MotLenh.vue"
Cohesion: 0.25
Nodes (6): hong, ketQua, props, tieuDe, phan, props

### Community 182 - "Loai"
Cohesion: 0.50
Nodes (4): Loai, BANG, TOAN_MAN_HINH, UNG_DUNG

## Knowledge Gaps
- **19 isolated node(s):** `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG`, `TOAN_MAN_HINH`, `CHUAN_BI` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 789 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **57 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `vue` connect `cau-hinh.js` to `package.json`, `ve.js`, `CuaSoGiaoDien.vue`, `Icon.vue`, `KhoUngDung.vue`, `GioVaLap.vue`, `vitest`, `hanh-dong.js`, `TheThongBao.vue`, `MucCapNhat.vue`, `viec-va-bai.js`, `Nhac.vue`, `vue`, `loai-tep.js`, `ChiaManHinh.vue`, `bao-thuc/du-lieu.js`, `nhac.js`, `OGoLenh.vue`, `FormHenGio.vue`, `SuaNut.vue`, `am-thanh.js`, `BaoThuc.vue`, `TepGanDay.vue`, `Tep.vue`, `duong-dan.js`, `Terminal.vue`, `CaiUngDung.vue`, `TheCapNhat.vue`, `DanhSach.vue`, `loc.js`, `DongGoi.vue`, `TheTuTep.vue`, `phien.js`, `viec.js`, `coChu`, `SuaGiaoDien.vue`, `tep/MenuChuot.vue`, `MotLenh.vue`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **What connects `nhipngay:nhip-ngay`, `UNG_DUNG`, `BANG` to the rest of the system?**
  _19 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `package.json` be split into smaller, more focused modules?**
  _Cohesion score 0.11956521739130435 - nodes in this community are weakly interconnected._
- **Why does `QuanLyCuaSo` connect `QuanLyCuaSo` to `CuaSoNen.java`, `com.google.gson.JsonElement`, `TrinhDuyetTrongSuot`, `DoSangManRoi.java`, `BieuTuongKhay.java`, `NhanChromium`, `.dat`, `.chay`, `CuaSoUngDung`, `.tuHienManHinhCho`?**
  _High betweenness centrality (0.017) - this node is a cross-community bridge._
- **Should `Spec Nhịp Ngày 0.1 (đã duyệt 26/12/2026, làm cả 4 giai đoạn)` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `CuaSoDangMo` connect `UngDung` to `com.google.gson.JsonElement`, `.chay`, `CuaSoDangMo`, `XepCuaSo`, `ComVo`, `HamCuaSo`, `YeuCauSai`, `UngDungApiTest`, `HeThongApiTest.java`?**
  _High betweenness centrality (0.016) - this node is a cross-community bridge._
- **Should `path` be split into smaller, more focused modules?**
  _Cohesion score 0.07182524990744169 - nodes in this community are weakly interconnected._