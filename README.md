# LTMobile — Ứng dụng nhắc việc và lịch học

Android Java + XML + SQLite. Giữ ba bảng NHOMVIEC, CONGVIEC, THOIGIAN và cách tổ chức Helper/Manager/Model/Adapter.

## Cách chạy
Mở project trong Android Studio, sync Gradle và chạy trên thiết bị Android (minSdk 24). Dùng cấu hình SDK của project gốc. Nếu chưa có dữ liệu: tab Nhóm việc → Nạp dữ liệu mẫu (3 nhóm, 12 công việc tương đối với ngày hiện tại). Chỉ cho nạp khi chưa có nhóm.

## Chức năng
- Công việc: chỉ ngày hiện tại, thêm/sửa/xóa, checkbox, tìm kiếm, lọc nhóm, sắp xếp, tiến độ toàn bộ công việc trong ngày.
- Lịch: chọn ngày bằng DatePickerDialog, hiển thị công việc có ngày bắt đầu <= ngày chọn <= ngày kết thúc; thêm/sửa/xóa từ danh sách.
- Nhóm việc: thêm/sửa/xóa nhóm rỗng, chọn nhóm để xem mọi công việc của nhóm.
- Form công việc: ngày bắt buộc, giờ tùy chọn (cả hai hoặc không), kiểm tra thứ tự ngày/giờ, TimePickerDialog.
- Không có thông báo tự động/đăng nhập/đồng bộ mạng; đây là sổ công việc cục bộ.

## Kiểm thử thủ công
1. Cài mới, nạp mẫu. Tab Công việc có 6 việc hôm nay, 1 hoàn thành; lọc và tìm kiếm, tiến độ không thay đổi khi lọc.
2. Tích một việc, đổi tab rồi quay lại, trạng thái còn giữ.
3. Tạo việc hôm nay, sửa sang ngày mai; không còn trong tab Công việc, xuất hiện đúng ngày ở Lịch.
4. Tạo việc nhiều ngày; kiểm tra cả ngày đầu/ngày cuối và ngày nằm ngoài khoảng.
5. Kiểm tra ngày/giờ không hợp lệ không lưu; sửa tên nhóm trùng bị từ chối.
6. Xóa công việc; bản ghi THOIGIAN bị xóa theo. Xóa nhóm còn việc phải bị từ chối.
7. Khởi động lại app; dữ liệu vẫn còn.
8. Chạy Build APK trong Android Studio và chạy androidTest trên thiết bị nếu có.

## Tình trạng xác minh
Mã nguồn cần được build và kiểm thử trên Android Studio/thiết bị thật trước khi nộp. Không tuyên bố đã chạy APK trong môi trường chỉnh sửa từ xa.
