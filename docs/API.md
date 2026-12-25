# Hợp đồng giữa Vue và Java

Gọi qua `frontend/src/api.js`. Lỗi trả `{ loi: 'câu tiếng Việt hiện được cho người dùng' }`. Cấu hình: `cauHinh`, `dat()` ở `chung/cau-hinh.js`; khóa và mặc định ở `MAC_DINH`, danh sách cho phép ở `CauHinhApi.KHOA`.

## Cửa sổ (`CuaSoApi`, `CheDoApi`: đã có)
| Lệnh | Vào | Ra |
|---|---|---|
| POST cua-so/mo | `{ten, thamSo}` | trang nhận `nghe('mo', thamSo)` |
| POST cua-so/dong | `{ten}` | bảng và chuông nhận `nghe('an')` |
| POST man-hinh-cho | | mở trang `cho` (chính) và `cho-phu` |
| POST mo-lien-ket | `{url}` | https, ms-settings, spotify |
| GET che-do | | `{nhipNgay, tuChay, dangKyTuChay, phienBan}` |
| POST che-do | `{nhipNgay}` | |
| POST tu-chay | `{bat}` | |
| POST thoat | | |

Cửa sổ ứng dụng vừa mở lần đầu cũng nhận `mo` qua `GET cua-so/tham-so?ten=` (dùng `nhanThamSo(ten, ham)` ở `chung/tham-so.js`).

## Ứng dụng (`UngDungApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| GET ung-dung | | `[{id: 'w:<AppUserModelID>', ten, nhom}]` |
| POST ung-dung/mo | `{id}` | |
| GET dang-mo | | `[{tay, ten, ungDung: 'w:...' hoặc null, nhom, dangDung, thuNho}]` |
| POST dang-mo | `{tay, viec: 'hien' / 'thu' / 'dong'}` | |
| tệp anh/ung-dung?id= | | PNG |
| tệp anh/cua-so?tay= | | PNG |
| POST chia/xep | `{o: [{ungDung hoặc tay, x, y, w, h}]}` phần của vùng làm việc, 0 đến 1 | mở ứng dụng nếu chưa mở rồi xếp chỗ |

Tin báo: `dang-mo` (cùng dạng GET dang-mo, thêm `doiChuY` khi cửa sổ nhấp nháy), `ung-dung` (cùng dạng GET ung-dung) khi vừa cài hoặc gỡ. `tay` là chuỗi. `chia/xep` trả lời khi xếp xong, tối đa khoảng 15 giây, 1 đến 9 ô.

## Hệ thống (`HeThongApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| GET trang-thai-may | | `{mang: 'day' / 'wifi' / 'khong', tenMang, amLuong, tatTieng, thietBiAm, pin, dangSac}` |
| POST am-luong | `{muc}` hoặc `{tatTieng}` | |
| GET am-luong/ung-dung | | `[{id, ten, muc, tatTieng}]` |
| POST am-luong/ung-dung | `{id, muc}` hoặc `{id, tatTieng}` | |
| GET do-sang | | `[{id, ten, muc}]` |
| POST do-sang | `{id, muc}` | |
| GET chay-ngam | | `[{id, ten, moTa, mb, heThong, canhBao}]` |
| POST chay-ngam/tat | `{id}` | |
| POST nguon | `{viec: 'khoa' / 'dang-xuat' / 'ngu' / 'ngu-dong' / 'khoi-dong-lai' / 'tat'}` | |
| POST anh-sang-dem | `{bat}` | |

Tin báo: `trang-thai-may`, có thêm `boGo` (`VIE`, `ENG` hoặc null). `giuChayNgam`: `id` là giữ, `-id` là đã bỏ giữ.

## Tệp (`TepApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| GET tep/goc | | `[{id, ten, hinh, duong}]` thư mục nhanh và ổ đĩa |
| POST tep/xem | `{duong}`, `duong: 'rac'` là Thùng rác | `{duong, cha, muc: [{ten, duong, thuMuc, co, sua}]}` |
| POST tep/tim | `{duong, chu}` | `{muc}` |
| GET tep/gan-day | | `[{ten, duong, sua}]` |
| POST tep/mo, tep/hien-trong-explorer | `{duong}` | |
| POST tep/xoa | `{duong: [...]}` | vào Thùng rác |
| POST tep/khoi-phuc | `{duong: [...]}` | |
| POST tep/doi-ten | `{duong, ten}` | |
| POST tep/thu-muc-moi | `{duong, ten}` | |
| POST tep/chep, tep/chuyen | `{tu: [...], den}` | trùng tên thì thêm (2) |
| tệp tep/noi-dung?duong=, tep/anh-nho?duong= | | |

## Tải lên (`TaiLenApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| nhận tai-len/tep?id=&ten= | dữ liệu thô | lưu vào `/tai-len/<id>/<ten>` |
| POST tai-len/tu-may | `{duong}` tệp hoặc thư mục trên máy | `{id, tep: [...]}` |
| POST tai-len/xoa | `{id}` | |

## Hẹn giờ (`HenGioApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| nhận nhac/them?ten= | dữ liệu thô | `{id, ten}` |
| GET nhac | | `[{id, ten}]` |
| POST nhac/xoa | `{id}` | |
| tệp nhac/nghe?id= | | hỗ trợ tua |
| POST chuong/tat, chuong/hoan | `{id}` | |

`chuong/hoan` trả `{luc}`, nhận cả id thông báo (nhắc lại sau 10 phút); `nhac/xoa` trả `{daDoi}`. Tin `mo` tới `chuong`: `{id, ten, am, lai, lan, con, giay}`; tới `thong-bao`: `{ds}`. Mục `baoThuc` có `tam: true` là bản báo lại do Java tạo.

## Terminal, nhạc (`TerminalApi`, `PhuongTienApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| POST terminal/chay | `{lenh}` | `{id}` |
| POST terminal/dung | | |
| GET terminal | | `{thuMuc, nhanh, dangChay}` |
| GET phuong-tien | | `{dangMo, dangPhat, baiHat, ngheSi}` |
| POST phuong-tien | `{viec: 'phat' / 'truoc' / 'sau' / 'mo'}` hoặc `{lienKet}` | |

Tin báo: `terminal` `{id, chu}` hoặc `{id, xong: mã, thuMuc, nhanh}`; `phuong-tien`.

## Cập nhật (`CapNhatApi`)
| Lệnh | Vào | Ra |
|---|---|---|
| POST cap-nhat | `{duong}` tệp NhipNgay-Setup-*.exe | `{phienBan}`, app tự tắt và cài |

GET cap-nhat/tim → `[{ten, duong, phienBan}]` trong Tải xuống và Màn hình.

## Bổ sung
- `POST terminal/chay {lenh, dongY?}` trả `{id}` hoặc `{hoiLai: 'lý do'}`; `POST terminal/nhap {chu}` trả lời chương trình đang hỏi; `GET terminal` có thêm `id, lenh` khi đang chạy; tin `terminal` có thêm `loi`, `daDung`, `dongPhien`. Tin `terminal` và `phuong-tien` chỉ gửi tới cửa sổ của nó.
- `cauHinh.nhac`: `[{ma: 'playlist/<22 ký tự>', ten}]`.
- Tin `hoi-tham` {số}: trang mới mở đáp `POST cua-so/san-sang {so}`, không đáp thì bị tải lại (`CanhTrang`).
- Tin `sap-dong`: cửa sổ sắp đóng, `api.js` đổi thành sự kiện `pagehide` để nơi gom chữ lưu nốt.
- `POST nhac/tu-may {duong}` trả `{id, ten}`; cửa sổ Tệp dùng rồi mở báo thức với `{nhac: id}`. Mở giao diện từ Tệp: `{taiLen: đường dẫn}`.
- `GET man-hinh/tep` và tin `man-hinh-tep`: `[{ten, duong, thuMuc, hinh, sua}]`, tệp thật trên Màn hình.
- Giao diện web tải lên chạy trong khung cách ly, chính sách ở `ChinhSachGoi`: chỉ đọc tệp của chính nó, không ra mạng.

## Tệp, cài và gỡ ứng dụng (`TepApi`, `ManHinhTepApi`, `CaiDatUngDungApi`)
Thêm so với bảng trên: `POST tep/thong-tin`, `GET tep/viec?id=`, `POST tep/viec/huy`, `GET tep/chu?duong=`. Nhóm `cai-dat-ung-dung/`: GET `da-cai`, `da-cai-store`, `winget`, `tep`, `viec`; tệp `anh?id=`; POST `go`, `tim`, `chi-tiet`, `ban-moi`, `cai`, `cap-nhat`, `mo-store`, `chu-ky`, `mo-tep`, `dung`.

- `tep/mo` có thể trả `canXacNhan` khi tệp là chương trình; gửi lại kèm `xacNhan: true`.
- Cài và gỡ chỉ nhận id do Java phát ra trong lần liệt kê hoặc tìm; `cai`, `cap-nhat` phải kèm `dongY: true`. Tiến độ gửi qua tin `cai-ung-dung`.
