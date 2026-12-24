# Kế hoạch bước 1: từ vựng và bộ từ

| | |
|---|---|
| Trạng thái | Chờ chủ dự án duyệt |
| Kết quả | Lưu, tìm, sửa, xóa từ và bộ khi không có mạng. Nghĩa nhập bằng tay |
| Quy tắc áp dụng | BR-01 đến BR-07, FL-07 (trừ bộ từ mẫu), mục 9.3 |
| Không làm | Tra từ điển, ôn tập, bộ từ mẫu, Cài đặt |

## Danh sách việc

| Mã | Việc | Người làm | Cần trước | Xong khi |
|---|---|---|---|---|
| T1-01 | Thêm Room, Hilt, Navigation, DataStore, serialization | dev-data | RM-01 | Build, test, lint đều qua. App mở được trên máy ảo. Phiên bản và lý do chọn nằm trong báo cáo |
| T1-02 | Mô hình và interface kho dữ liệu cho từ, nghĩa, bộ. Chuẩn hóa văn bản của từ | dev-data | T1-01 | Unit test cho BR-01, BR-02, BR-03 |
| T1-03 | Cơ sở dữ liệu Room và bản cài đặt kho dữ liệu | dev-data | T1-02 | Test với Room thật cho BR-01 đến BR-07. Lược đồ được xuất ra file |
| T1-04 | Màu, chữ, font, thành phần dùng chung | dev-ui | T1-01 | Khớp mockup 0.3, gồm bảng màu tối mới. Có bản xem trước sáng và tối |
| T1-05 | Khung 4 tab, đường đi giữa màn hình, quy tắc Back | dev-ui | T1-04 | Đúng mục 9.3. Tab chưa làm hiện trạng thái trống |
| T1-06 | S-03 Từ vựng: danh sách, tìm, lọc | dev-ui | T1-03, T1-05 | F-05. Tìm không thấy thì mời thêm từ vừa gõ |
| T1-07 | S-06 Thêm, sửa từ và S-05 Chi tiết từ | dev-ui | T1-06 | F-01. Trùng thì mở từ cũ. Xóa có Hoàn tác. Hỏi khi thoát mà chưa lưu |
| T1-08 | S-04 Chi tiết bộ, tạo, đổi tên, xóa bộ | dev-ui | T1-07 | F-04, FL-07 |
| T1-09 | Kiểm tra cả bước trên máy ảo | tester | T1-08 | Đi trọn luồng khi tắt mạng, chữ 200%, giao diện sáng và tối, TalkBack đọc đủ nhãn |

Mỗi việc từ T1-01 đến T1-08 đều qua tester trước khi commit.

```mermaid
flowchart LR
    T1[T1-01] --> T2[T1-02] --> T3[T1-03] --> T6[T1-06]
    T1 --> T4[T1-04] --> T5[T1-05] --> T6
    T6 --> T7[T1-07] --> T8[T1-08] --> T9[T1-09]
```

Hai nhánh T1-02, T1-03 và T1-04, T1-05 chạy song song, mỗi dev trong một worktree riêng.

## Bố cục cho hai màn hình chưa thiết kế

**S-05 Chi tiết từ**, từ trên xuống:

1. Đầu trang: nút lùi, nút Sửa, menu có Xóa.
2. Từ cỡ `displaySmall`, phiên âm, trạng thái từ.
3. Thẻ nghĩa chính: loại từ, nghĩa Việt, định nghĩa Anh, ví dụ. Thiếu nghĩa Việt thì hiện khối cảnh báo.
4. Các nghĩa khác, mỗi nghĩa một thẻ thu gọn.
5. Các bộ chứa từ, dạng chip. Ghi chú. Lịch ôn kế tiếp.

Nút phát âm và câu đã gặp được thêm ở bước 3 và 4.

**S-04 Chi tiết bộ**, từ trên xuống:

1. Đầu trang: nút lùi, menu có Đổi tên và Xóa bộ. Nút + là nút nổi, giống S-03.
2. Hình bìa, tên bộ, số từ theo trạng thái.
3. Danh sách từ, dùng lại dòng từ của S-03.
4. Bộ trống thì mời thêm từ mới hoặc chọn từ đã có.

Nút "Luyện bộ này" được thêm ở bước 2.

## Cần bạn cho phép kèm kế hoạch này

T1-04 phải tải font để đóng gói vào app, từ kho chính thức `github.com/google/fonts`, giấy phép OFL:

| File | Dung lượng |
|---|---|
| `BeVietnamPro-Regular.ttf`, `-Medium.ttf`, `-SemiBold.ttf`, `-Bold.ttf` | khoảng 135 KB mỗi file |
| `NotoSans[wdth,wght].ttf` | 2 MB. Nếu cắt bớt còn ký tự phiên âm được thì nhẹ hơn nhiều |
| `OFL.txt` của hai font | 4 KB mỗi file |
