# LTMobile — Ứng dụng nhắc việc và lịch học

Android Java, XML, SQLite. Ba bảng NHOMVIEC, CONGVIEC, THOIGIAN. Giữ cấu trúc Helper, Manager, Model, Adapter từ bài thực hành.

## Cách chạy
Mở project bằng Android Studio, sync Gradle và chạy trên thiết bị Android (minSdk 24). Tạo nhóm trước ở tab Nhóm việc, sau đó thêm công việc. Không tự động nạp dữ liệu mẫu. Không xóa dữ liệu đã lưu khi cập nhật.

## Chức năng
- Công việc: chỉ ngày hiện tại, thêm/sửa/xóa, checkbox, tìm kiếm, lọc nhóm, sắp xếp và tiến độ hôm nay.
- Lịch: CalendarView hiển thị lịch tháng; chọn ngày để xem các việc trong khoảng ngày bắt đầu và kết thúc. Có nút về hôm nay và thêm công việc.
- Nhóm việc: thẻ nhóm, chọn nhóm xem công việc, menu sửa/xóa, nút thêm nhóm. Không xóa nhóm còn công việc.
- Form: RadioButton ưu tiên, Spinner nhóm, DatePickerDialog, TimePickerDialog, CheckBox cả ngày; kiểm tra ngày/giờ.
- Lưu cục bộ, không thông báo tự động hay đồng bộ mạng.

## Kiểm thử thủ công
1. Cài mới; tạo nhóm, tạo công việc hôm nay, ngày mai, và công việc kéo dài nhiều ngày.
2. Tab Công việc chỉ hiển thị việc hôm nay; thử lọc, tìm kiếm và sắp xếp.
3. Tích hoàn thành, đổi tab, khởi động lại; kiểm tra trạng thái và tiến độ.
4. Tab Lịch: chọn ngày, đổi tháng, về hôm nay, sửa ngày của công việc.
5. Thử form thiếu tên, ngày/giờ không hợp lệ, cả ngày; sửa và xem chi tiết.
6. Tạo nhóm trùng, thử xóa nhóm còn việc, xóa việc rồi xóa nhóm.
7. Kiểm tra giao diện trên màn hình nhỏ, các danh sách cuộn và thanh điều hướng.
8. Build APK và chạy androidTest trên thiết bị.

## Tình trạng xác minh
Cần build và chạy trên Android Studio/thiết bị trước khi nộp. Chưa có kết quả kiểm thử bản chỉnh sửa giao diện.
