# Thiết kế: mở nhanh (ô cài đặt nhanh + widget) và làm lại giao diện

Ngày: 2026-12-09. Phạm vi: nhỏ, một app Android (Kotlin, không đổi kiến trúc).

## Mục đích

Tài xế chạy hai máy dùng app để quét số điện thoại rồi gọi. Hiện tại mỗi lần phải tìm icon và mở app. Họ muốn mở quét nhanh hơn, và giao diện hiện tại trông "AI", khó nhìn, khó thao tác.

## Mục tiêu

- Một ô trong thanh cài đặt nhanh: chạm một lần là vào thẳng màn hình quét.
- Một widget ngoài màn hình chính với một nút lớn: chạm một lần là vào thẳng màn hình quét.
- Giao diện phẳng, một màu nhấn, nút to đặt phía dưới, chữ lớn, dễ chạm một tay.
- Công tắc sáng/tối nằm trên thanh trên cùng, cạnh nút đổi ngôn ngữ.

## Không làm

- Không quét khi máy đang khóa màn hình (cần quyền nhạy cảm).
- Không quét ngầm ở nền, không nút nổi (người dùng đã chọn ô nhanh và widget).
- Không đổi logic nhận diện số trong `PhoneNumberDetector.kt`.
- Không bỏ 7 ngôn ngữ hiện có.

## Ràng buộc

- Giữ `minSdk = 23`. Ô nhanh (`TileService`) chỉ có từ API 24, nên máy Android 6 không có ô nhưng vẫn dùng app bình thường.
- Từ Android 14, mở activity từ ô nhanh phải dùng `PendingIntent`.
- Giữ app nhỏ (bản release hiện khoảng 2,7 MB), không thêm thư viện lớn.
- App đã tự bật camera và quét khi `MainActivity` mở, nên ô nhanh và widget chỉ cần mở `MainActivity`.

## Các hướng đã cân nhắc

Người dùng đã chọn hướng ô nhanh cộng widget. Các hướng bị loại:
- Nút nổi trên màn hình: nhanh nhất nhưng cần quyền hiển thị trên app khác và dễ bị hãng tắt nền. Người dùng không chọn.
- Phím tắt vật lý (nguồn, âm lượng): phụ thuộc máy, khó làm ổn định.

## Thiết kế đã thống nhất

**Mở nhanh**
- `ScanTileService` (ô nhanh) và `ScanWidgetProvider` (widget một nút) cùng mở `MainActivity` qua `PendingIntent`.
- Khai báo trong `AndroidManifest.xml`; widget có layout và file mô tả riêng.

**Giao diện**
- Bố cục phẳng: thanh trên (tiêu đề, công tắc sáng/tối, nút ngôn ngữ), khung camera có khung ngắm, số điện thoại cỡ lớn, dòng trạng thái, các nút cao nằm dưới (Gọi, Đèn, Tạm dừng).
- Bỏ gradient, bỏ emoji trong chữ, bỏ cờ emoji ở nút ngôn ngữ.
- Một màu nhấn duy nhất. Nút "Gọi" nổi bật nhất.

**Sáng/tối**
- Công tắc gạt trên thanh trên, cạnh nút ngôn ngữ.
- Lần đầu mở: theo chế độ của hệ thống. Sau khi người dùng gạt: lưu lại trong `SharedPreferences` và dùng lựa chọn đó.
- Màu chuyển sang tài nguyên `values/colors.xml` và `values-night/colors.xml`, thay cho các mã màu viết cứng trong code.

## Việc để người xây quyết định

- Màu nhấn cụ thể, cỡ chữ, kích thước nút, và hình dạng khung ngắm (theo bố cục trên).
- Cách đặt tên file và icon của ô nhanh và widget.
- Chuỗi nhãn mới cho 7 ngôn ngữ (công tắc sáng/tối, nút "Quét số" của widget).

## Những lựa chọn do tôi tự quyết, cần bạn xem lại

- Giữ công tắc sáng/tối là một nút gạt hai trạng thái, mặc định theo hệ thống ở lần đầu.
- Widget chỉ có một nút, không hiện thông tin khác.
- Không viết test tự động cho phần giao diện. Kiểm tra bằng cách chạy app thật.
