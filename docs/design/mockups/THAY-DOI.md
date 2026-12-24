# Wordnote mockup 0.3: thay đổi so với 0.2

Xuất từ canvas Claude Design ngày 24/12/2026. Mở [index.html](index.html) để xem tất cả. Bản cũ ở [mockups-v0.2](../mockups-v0.2/index.html) và `screens-v0.2/`.

- Mỗi màn hình có hai tệp: `<ten>.html` (sáng) và `<ten>-toi.html` (tối). Không còn dùng `?theme=dark`.
- Màu và cỡ chữ ghi trực tiếp trong từng thẻ. Tên vai trò màu xem [wordnote-design.md](../wordnote-design.md), mục 2; giá trị cột Tối ở đó đã được thay bằng bảng dưới đây.
- Ảnh chụp tương ứng: `../screens/<ten>-sang.png` và `../screens/<ten>-toi.png`, 824×1830 (412×915, 2x).

Chỗ nào tài liệu này khác `wordnote-design.md` thì theo mockup 0.3. Chỗ khác `wordnote-spec.md` xem mục cuối.

## Bảng màu giao diện tối

Bốn màu gốc: kem `#DCD2C1`, xanh xám `#4F5B64`, xanh rêu đậm `#2A343B`, xanh đen `#1E2029`. Các màu còn lại pha từ bốn màu này. Giao diện sáng giữ nguyên.

| Vai trò | 0.2 | 0.3 |
|---|---|---|
| `surface` | `#131315` | `#1E2029` |
| `surfaceContainerLowest` | `#1F1F22` | `#2A343B` |
| `surfaceContainer` | `#2B2B2F` | `#3A464E` |
| `surfaceContainerHigh` | `#3B3B41` | `#4F5B64` |
| `onSurface`, `primary` | `#EDEDF0` | `#DCD2C1` |
| `onSurfaceVariant` | `#B4B4BD` | `#BDB6AA` |
| `outline` | `#8C8C96` | `#8A949B` |
| `onPrimary` | `#1B1B1E` | `#1E2029` |
| `sessionHeader` / `onSessionHeader` | `#2B2B2F` / `#F4F4F6` | `#1E2029` / `#DCD2C1` |
| `sessionTrack` | `#7E7E88` | `#76828B` |
| `warningContainer` / `onWarningContainer` | `#43300C` / `#FBDFA6` | `#3F3420` / `#FBDFA6` |
| `ink`, `paper`, `shade` | `#EDEDF0`, `#1F1F22`, `#46464D` | `#DCD2C1`, `#2A343B`, `#4F5B64` |

## S-02 Hôm nay

- Nút "Thêm từ" (+) chuyển từ đầu trang thành nút nổi ở góc dưới bên phải: 60, cách lề phải 20, cách thanh điều hướng 16. Nội dung cuộn chừa 92 ở cuối.
- Còn từ chờ ôn: mèo ngồi ngắm trăng. Đã ôn xong: mèo ngủ trên chồng sách. (0.2 thì ngược lại.)
- Bỏ nút "Ôn bằng Gõ chữ", chỉ còn "Ôn ngay".
- Số từ chờ ôn đứng riêng, cỡ 72, dòng 88, đậm 700. "từ chờ ôn" và chú thích nằm bên cạnh.
- Thẻ "từ đã ôn hôm nay" và Pomodoro dùng icon nét 28 (danh sách có dấu tích, đồng hồ bấm giờ) thay cho hình nét mực.

## Màu trong minh họa

| Chi tiết | Sáng | Tối |
|---|---|---|
| Trăng | `#FFD34D` | `#F6CB4B` |
| Lá đậm / nhạt | `#2E7D4B` / `#86CC9B` | `#6FCB8C` / `#2E7D4B` |
| Mèo | Đen, như 0.2 | Mèo cam vằn sữa: lông `#F0954A`, vằn `#FFF1DE`, nét `#4A220C`, mũi `#C9563C` |

Tranh mèo ở hai giao diện khác nhau về nét vẽ, không chỉ khác màu, nên cần hai drawable (`drawable` và `drawable-night`).

## B-03 Từ đã ôn hôm nay

- Dòng tổng kết dưới tiêu đề, ví dụ "3 quên, 5 mơ hồ, 11 nhớ".
- Mỗi mức nhớ là một khối nền trung tính (`#F1F1F4` / `#3A464E`), bo 20, có số từ ở bên phải tiêu đề.
- Màu chỉ dùng cho icon và tên mức, không tô nền:

| Mức | Sáng | Tối |
|---|---|---|
| Quên | `#B8371F` | `#FFB3A3` |
| Mơ hồ | `#8A5F00` | `#F6CB4B` |
| Nhớ | `#24744A` | `#8FE3AA` |

- Hai cột: từ (rộng 104) và nghĩa, cùng căn trái.
- Từ chưa có nghĩa Việt thì hiện định nghĩa tiếng Anh, tối đa hai dòng.
- Nút "Đóng" dùng nền `primary`.

## S-03 Từ vựng

- Nút + thành nút nổi, giống S-02.
- Khi Pomodoro chạy: bỏ thanh nhỏ phía trên thanh điều hướng. Thay bằng nút tròn 48 ở góc trên bên phải, icon đồng hồ và vòng tiến độ theo thời gian đã qua. Chạm vào mở S-15. Không chạy thì ẩn.

## Chưa chốt

- **BR-08** yêu cầu ghi "Chưa có nghĩa tiếng Việt" ngay tại nghĩa bị thiếu. B-03 giờ hiện định nghĩa tiếng Anh, còn S-03 vẫn ghi theo BR-08.
- **Gõ chữ** không còn lối vào từ S-02. Tab Luyện tập chưa có thiết kế.
- **Nguyên tắc 3** của `wordnote-design.md` ("Màu chỉ dành cho cảnh báo và lỗi") không còn đúng với tranh minh họa và B-03.
