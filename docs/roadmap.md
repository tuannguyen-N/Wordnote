# Wordnote: roadmap

Nơi duy nhất ghi **tiến độ** dự án. Quản lý cập nhật sau mỗi việc. Nội dung và điều kiện hoàn thành của từng bước lấy từ [mục 12 của đặc tả](wordnote-spec.md#12-thứ-tự-xây-dựng), không chép lại ở đây.

**Đang ở:** Bước 1, chờ chủ dự án duyệt [kế hoạch](plans/step-1.md).

## Tiến độ

Trạng thái: Chưa bắt đầu, Chờ duyệt kế hoạch, Đang làm, Chờ nghiệm thu, Xong.

| Bước | Kết quả người dùng thấy | Chức năng | Phụ thuộc | Trạng thái |
|---|---|---|---|---|
| 0 | Quy trình, tài liệu, agent sẵn sàng | – | – | Xong, [báo cáo](reports/step-0.md) |
| 1 | Lưu, tìm, sửa từ và bộ từ | F-01, F-04, F-05 | 0 | Chờ duyệt kế hoạch |
| 2 | Ôn hôm nay, Flashcard, Gõ chữ, luyện thêm | F-06 đến F-09 | 1 | Chưa bắt đầu |
| 3 | Gõ từ là có định nghĩa, nghe phát âm | F-02, F-03 | 1 | Chưa bắt đầu |
| 4 | Đọc bài và lưu từ ngay trong bài | F-10, F-11 | 3 | Chưa bắt đầu |
| 5 | Pomodoro | F-12 | 1 | Chưa bắt đầu |
| 6 | Khởi đầu, cài đặt, sẵn sàng phát hành | F-13, F-14 | 2 đến 5 | Chưa bắt đầu |

## Cần chuẩn bị trước mỗi bước

| Bước | Màn hình chưa có thiết kế | Bạn sẽ hiểu thêm về |
|---|---|---|
| 1 | S-04, S-05 | Room, Hilt, Navigation, StateFlow |
| 2 | S-08, S-10, S-11, B-01 | Thuật toán thuần Kotlin, viết test trước, quản lý phiên học |
| 3 | Trạng thái đang tra và lỗi mạng của S-06 | Retrofit, xử lý lỗi mạng, giọng đọc của máy |
| 4 | S-12, S-14, cách tra từ bằng TalkBack | Chữ có định dạng và chạm được trong Compose |
| 5 | Xin quyền và thông báo hết chặng | Chạy nền, thông báo, giới hạn của Android |
| 6 | S-01, S-07, S-16 | DataStore, ký app, phát hành |

Màn hình chưa thiết kế dùng lại thành phần có sẵn trong [tài liệu thiết kế](design/wordnote-design.md) và [mockup 0.3](design/mockups/THAY-DOI.md). Bố cục được ghi trong kế hoạch của bước để bạn duyệt trước khi viết mã.

## Quyết định đang chờ

| Mã | Câu hỏi | Cần trước |
|---|---|---|
| RM-01 | Tên gói chính thức thay cho `com.example.wordnote`? Google Play không nhận tên bắt đầu bằng `com.example`, và sau khi phát hành thì không đổi được | T1-01, đổi lúc này là rẻ nhất |
| RM-02 | Mockup 0.3 bỏ nút "Ôn bằng Gõ chữ" ở Hôm nay, còn FL-03 trong đặc tả vẫn có. Gõ chữ chỉ vào từ tab Luyện tập phải không? | Bước 2 |
| RM-03 | Mockup 0.3 hiện định nghĩa Anh ở B-03 khi từ thiếu nghĩa Việt, còn BR-08 yêu cầu ghi "Chưa có nghĩa tiếng Việt". Theo bên nào? | Bước 2 |
| RM-04 | Mockup 0.3 thay thanh Pomodoro nhỏ bằng nút tròn ở góc trên, còn BR-53 vẫn ghi thanh nhỏ ở cả 4 tab. Theo bên nào? | Bước 5 |
| OD-07 | Quyền dùng FreeDictionaryAPI.com khi phát hành | Bước 6 |
| OD-05 | Đồng bộ | Sau MVP |

## Nhật ký thay đổi roadmap

| Ngày | Thay đổi |
|---|---|
| 24/12/2026 | Tạo roadmap, hoàn thành bước 0 |
