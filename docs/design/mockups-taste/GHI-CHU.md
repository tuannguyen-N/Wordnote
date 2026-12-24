# Wordnote: mockup thứ hai

Làm theo skill `design-taste-frontend`, hành vi theo [wordnote-spec.md](../../wordnote-spec.md). Bản thứ nhất ở [mockups](../mockups/index.html) được giữ nguyên. Trạng thái: chờ chủ dự án chọn.

Mở [index.html](index.html) để bấm thử, [tong-hop.html](tong-hop.html) để xem mọi màn hình cạnh nhau. Ảnh chụp ở `screens/`. Cần mạng để tải font.

## Ý tưởng

**Chữ là hình.** Không có tranh minh họa. Từ tiếng Anh được phóng lớn thay cho tranh.

- **Mực là câu hỏi, giấy là câu trả lời.** Hôm nay có mảng đen chứa chính những từ đang chờ. Mặt trước thẻ đen, lật ra thì trắng.
- **Một màu, một nghĩa.** Vàng bút dạ quang chỉ dành cho từ đã lưu khi nằm trong câu, luôn kèm gạch chân (BR-42).
- **Thiếu nghĩa Việt** báo bằng icon và chữ đậm ngay tại nghĩa đó, ô nhập nằm liền bên dưới (BR-08).
- **Pomodoro là một bình mực.** Mức mực bằng đúng phần thời gian còn lại, chữ đảo màu tại mặt mực.

## Màu

| Vai trò | Sáng | Tối | Material 3 gần nhất |
|---|---|---|---|
| `page` | `#F6F6F8` | `#1B1C1F` | `surface` |
| `paper` | `#FFFFFF` | `#26272B` | `surfaceContainerLowest` |
| `soft` | `#E9E9ED` | `#34353B` | `surfaceContainerHigh` |
| `text` / `dim` | `#17181A` / `#5A5B62` | `#F1F1F3` / `#B3B4BC` | `onSurface` / `onSurfaceVariant` |
| `line` | `#7B7C85` | `#8D8E98` | `outline` |
| `act` / `on-act` | `#17181A` / `#FFFFFF` | `#F1F1F3` / `#17181A` | `primary` / `onPrimary` |
| `ink` / `on-ink` | `#17181A` / `#FFFFFF` | `#08080A` / `#F6F6F8` | màu riêng |
| `mark` / `mark-line` | `#FFDC52` / `#8A6B00` | `#5E4B00` / `#FFDC52` | màu riêng |
| `tank` | `#17181A` | `#43444B` | màu riêng |

## Chữ

Familjen Grotesk (OFL) cho giao diện, đậm 400 đến 600. Noto Sans (OFL) cho phiên âm. App phải đóng gói cả hai vì chạy ngoại tuyến.

| Dùng cho | Cỡ (sp) |
|---|---|
| Từ ở mặt trước thẻ | 36 đến 116, tự vừa bề ngang |
| Nghĩa ở mặt sau thẻ | 52 |
| Từ đang chờ ở Hôm nay, tiêu đề bài đọc, ô nhập từ | 44 |
| Từ trong danh sách | 24 |
| Tiêu đề màn hình | 22 |
| Bài đọc | 19, dòng 1,75 |
| Nội dung | 16 |

Ở cỡ chữ 200%, các cỡ từ 28 trở lên được giảm hệ số để không vỡ từ.

## Chuyển động

Khi lật thẻ, từ thu nhỏ từ giữa màn hình về vị trí ở mặt sau (300 ms), rồi nghĩa hiện ra. Bật giảm chuyển động thì chuyển thẳng tới kết quả.

## Dữ liệu mẫu

19 từ, 5 từ tra được nhưng chưa lưu và một bài đọc, đều tự viết, không lấy từ API. Mockup không gọi mạng ngoài việc tải font. Thay đổi mất khi tải lại trang.

## Chưa làm

- Các màn hình còn lại trong đặc tả. Bấm vào sẽ hiện "Màn hình này chưa có trong mockup".
- Kết quả S-11: hết phiên thì về thẳng Hôm nay.
- Các trạng thái đang tra, mất mạng, xin quyền thông báo và hết chặng Pomodoro.
- Bố cục máy tính bảng. Chưa thử trên thiết bị Android và TalkBack.
