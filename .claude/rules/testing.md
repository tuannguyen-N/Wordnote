---
paths:
  - "app/src/test/**"
  - "app/src/androidTest/**"
---

# Kiểm thử

- Tên test bắt đầu bằng mã quy tắc nếu có: `br01_sameWordDifferentCase_opensExisting`.
- Kiểm tra hành vi thấy được từ bên ngoài, không kiểm tra hàm nội bộ được gọi mấy lần.
- Dùng bản giả tự viết cho kho dữ liệu thay vì mock.
- Giờ và số ngẫu nhiên được truyền vào. Không `Thread.sleep`, không phụ thuộc ngày chạy test.
- Mỗi lỗi được sửa có một test đỏ trước khi sửa.
- Xóa `ExampleUnitTest` và `ExampleInstrumentedTest` khi đã có test thật thay thế.
