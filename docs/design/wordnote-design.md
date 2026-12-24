# Wordnote: tài liệu thiết kế

| | |
|---|---|
| Phiên bản | 0.2 |
| Cập nhật | 24/12/2026 |
| Trạng thái | **Bản chính**, chủ dự án chọn ngày 24/12/2026. Bản không chọn, giữ để đối chiếu: [mockups-taste](mockups-taste/GHI-CHU.md) |
| Phạm vi | Hình ảnh và thành phần giao diện. Hành vi do [wordnote-spec.md](../wordnote-spec.md) quy định |
| Mockup | Mở [mockups/index.html](mockups/index.html) trong trình duyệt. Ảnh chụp ở `screens/` |

Giá trị trong mockup ghi bằng px, tương đương dp. Cỡ chữ dùng sp.

## 1. Nguyên tắc

1. **Mỗi màn hình có một khối đậm.** Khối đó là hành động chính hoặc mục đang chọn. S-09 dùng đầu trang làm khối đậm, nên nút "Lật thẻ" và ba nút chấm để màu nhạt.
2. **Không gợi ý mức nhớ.** Quên, Mơ hồ, Nhớ có cùng kích thước và màu, để người dùng tự chấm trung thực.
3. **Màu chỉ dành cho cảnh báo và lỗi.** Mọi trạng thái khác dùng nhãn, hình dạng icon và sắc xám.
4. **Nét vẽ tay nằm trong minh họa.** Chữ, icon và nút giữ hình gọn gàng để dễ đọc.
5. **Phân nhóm bằng bề mặt và khoảng trắng.** Không kẻ đường giữa các dòng danh sách.

## 2. Màu

Tên theo vai trò của Material 3. Không dùng màu động (dynamic color), vì nó phá bảng đơn sắc.

| Vai trò | Sáng | Tối | Dùng cho |
|---|---|---|---|
| `surface` | `#F1F1F4` | `#131315` | Nền màn hình |
| `surfaceContainerLowest` | `#FFFFFF` | `#1F1F22` | Thẻ, ô nhập, bảng dưới, thanh điều hướng |
| `surfaceContainer` | `#E8E8ED` | `#2B2B2F` | Nút phụ, chip chưa chọn |
| `surfaceContainerHigh` | `#DCDCE3` | `#3B3B41` | Từ được đánh dấu, chip phụ đang chọn, rãnh tiến trình |
| `onSurface` | `#232327` | `#EDEDF0` | Chữ chính, icon |
| `onSurfaceVariant` | `#5C5C64` | `#B4B4BD` | Chữ phụ |
| `outline` | `#7C7C86` | `#8C8C96` | Viền ô nhập, nút chọn |
| `primary` / `onPrimary` | `#29292D` / `#FFFFFF` | `#EDEDF0` / `#1B1B1E` | Hành động chính, mục đang chọn |

Vai trò riêng, không có sẵn trong Material 3:

| Vai trò | Sáng | Tối | Dùng cho |
|---|---|---|---|
| `sessionHeader` / `onSessionHeader` | `#29292D` / `#FFFFFF` | `#2B2B2F` / `#F4F4F6` | Đầu trang phiên học |
| `sessionTrack` | `#787882` | `#7E7E88` | Vạch chưa làm trong tiến trình phiên |
| `warningContainer` / `onWarningContainer` | `#FBEBCB` / `#5F3D00` | `#43300C` / `#FBDFA6` | Cảnh báo BR-08 |
| `ink`, `paper`, `shade` | `#232327`, `#FFFFFF`, `#D9D9E0` | `#EDEDF0`, `#1F1F22`, `#46464D` | Ba màu của minh họa |

Chưa có màu lỗi vì sáu màn hình này không có lỗi nào. **[Đề xuất]** `error` là `#B3261E` ở giao diện sáng và `#F2B8B5` ở giao diện tối.

Đầu trang phiên học không đảo thành màu trắng ở giao diện tối, để tránh mảng sáng lớn gây chói.

## 3. Chữ

- **Be Vietnam Pro** (OFL) cho toàn bộ giao diện, độ đậm 400, 500, 600, 700.
- **Noto Sans** 400 (OFL) cho phiên âm. Luôn dùng font này cho cả chuỗi IPA, để không lẫn hai font trong một phiên âm.
- Khi viết mã, đóng gói font vào ứng dụng vì app phải chạy ngoại tuyến. Mockup đang tải font từ Google Fonts nên cần mạng.

| Kiểu | Cỡ / dòng (sp) | Đậm | Dùng cho |
|---|---|---|---|
| `displayMedium` | 52 / 57 | 700 | Đồng hồ Pomodoro, chữ số đều nhau |
| `displaySmall` | 40 / 46 | 700 | Từ trên mặt trước thẻ |
| `headlineLarge` | 32 / 38 | 700 | "13 từ chờ ôn" |
| `headlineMedium` | 28 / 35 | 700 | Tiêu đề tab, nghĩa trên mặt sau thẻ |
| `titleLarge` | 20 / 27 | 600 | Tiêu đề phần |
| `titleMedium` | 17 / 24 | 600 | Từ trong danh sách, tên thẻ |
| `bodyLarge` | 16 / 24 | 400 | Nội dung. Nhãn nút dùng cỡ này, đậm 600 |
| `bodyReading` (riêng) | 18 / 33 | 400 | Bài đọc, người dùng đổi được cỡ |
| `bodyMedium` | 14 / 20 | 400 | Chú thích |
| `labelMedium` | 13 / 16 | 500 | Nhãn thanh điều hướng, loại từ |

Hai chỗ có giới hạn cỡ chữ:

- Từ trên thẻ không vượt 13,5% chiều rộng màn hình. Từ dài hơn khoảng 12 ký tự phải tự thu nhỏ cho vừa, không ngắt giữa từ.
- Nhãn thanh điều hướng không vượt 17dp. Nhãn dài được xuống hai dòng.

## 4. Khoảng cách, hình khối, độ nổi

- **Khoảng cách:** 4, 8, 12, 16, 24, 32. Lề màn hình 20, lề trong bảng dưới 24.
- **Bo góc:** thẻ lớn và nút 28; bảng dưới 32; thẻ bộ từ 24; ô nhập và khối cảnh báo 20; từ được đánh dấu 5.
- **Độ nổi:** bóng rất nhẹ ở giao diện sáng. Giao diện tối không dùng bóng, chỉ phân tầng bằng màu.
- **Vùng chạm:** tối thiểu 48. Nút chính cao 56, nút chấm cao 80.

## 5. Thành phần dùng chung

| Thành phần | Mô tả | Trạng thái |
|---|---|---|
| Nút chính | Nền `primary`, tối đa một nút mỗi màn hình | Thường, nhấn, khóa kèm lý do (FL-04) |
| Nút phụ | Nền `surfaceContainer` | Thường, nhấn, khóa |
| Nút chữ | Không nền, cao 48 | Thường, nhấn |
| Nút tròn | 48, nền trắng ở đầu tab | Thường, nhấn |
| Chip lọc | Đang chọn có nền `primary` | Chọn, chưa chọn |
| Chip bộ từ | Đang chọn có nền đậm hơn và dấu tích, không dùng `primary` | Chọn, chưa chọn |
| Dòng từ | Từ, trạng thái, nghĩa Việt | Thường, chưa có nghĩa Việt, thiếu nghĩa |
| Trạng thái từ | Vòng rỗng "Mới", nửa vòng "Đang học", vòng đặc có tích "Đã thuộc" | Luôn đi kèm nhãn |
| Khối cảnh báo | Icon, tiêu đề, giải thích, ô nhập | Có hoặc không có ô nhập |
| Tiến trình phiên | Mỗi vạch là một từ, vạch viền là từ hiện tại, kèm số "4/13" | Trên 20 từ thì đổi thành thanh liền |
| Từ trong bài | Nền xám và gạch chân | Chưa lưu, đã lưu, đang tra |
| Thẻ dòng | Hình nét mực 52, tên, chú thích, nút tròn. Cả thẻ là một vùng chạm | Từ đã ôn hôm nay, Pomodoro |
| Thanh Pomodoro nhỏ | Vòng tiến độ, trạng thái, giờ, nút | Đang chạy, tạm dừng, hết chặng |
| Thanh điều hướng | 4 tab, icon và nhãn. Tab hiện tại đậm hơn và có gạch dưới | Chọn, chưa chọn |

Mockup chỉ vẽ trạng thái thường và đang chọn. Nhấn dùng hiệu ứng gợn sóng của Compose. **[Đề xuất]** Nút khóa: nền `surfaceContainer`, chữ `onSurfaceVariant`.

## 6. Minh họa và icon

- Minh họa tự vẽ cho Wordnote, không lấy từ ảnh mẫu. Mã nguồn ở `mockups-v0.2/src/art.mjs`.
- Mỗi hình chỉ gồm các đường tô đặc bằng ba màu `ink`, `paper`, `shade`, nên chuyển được sang VectorDrawable và tự đổi theo giao diện.
- Bìa bộ từ được app gán tự động từ một tập hình cố định, dựa trên `id` của bộ. Không cần thêm thuộc tính vào `Deck`. Hình là đồ vật trung tính vì app không biết chủ đề của bộ.
- Minh họa chỉ để trang trí, nên trình đọc màn hình bỏ qua chúng.
- Icon giao diện theo phong cách Lucide: khung 24, nét 1,75, đầu tròn.

## 7. Ghi chú từng màn hình

| Mã | Quyết định |
|---|---|
| S-02 | Thẻ ôn tập là nội dung chính. Khi đã ôn xong, "Luyện thêm" dùng nút phụ vì không còn việc bắt buộc |
| S-02 | Thẻ "từ đã ôn hôm nay" nằm giữa thẻ ôn tập và Pomodoro, mở B-03. Chưa ôn từ nào thì ẩn (BR-16) |
| B-03 | Từ gom dưới ba tiêu đề Quên, Mơ hồ, Nhớ, nên không lặp mức nhớ ở từng dòng. Nhóm trống thì ẩn. Tiêu đề nhóm dính ở đầu khi cuộn, nút "Đóng" cố định. Hộp thoại cao tối đa 82% màn hình |
| S-03 | Bộ từ là hàng cuộn ngang, danh sách từ ở dưới. Phiên âm không hiện trong danh sách, để dành chỗ cho trạng thái |
| S-06 | Cảnh báo BR-08 đứng ngay dưới từ và có sẵn ô nhập. Nút "Lưu từ" luôn ở cuối màn hình và dùng được khi đang tra |
| S-09 | Chạm vùng thẻ hoặc nút "Lật thẻ" đều lật. Ba nút chấm chỉ hiện sau khi lật (BR-30) |
| S-13 | Đánh dấu bằng nền và gạch chân (BR-42). Từ đang tra đảo màu |
| B-02 | Ghi rõ đang lưu dạng gốc và cho đổi dạng (BR-40). Phần giữa cuộn, nút "Lưu từ" cố định |
| S-15 | Vòng tiến độ đầy dần theo thời gian đã qua, chữ số là thời gian còn lại. "Dừng" là nút chữ để tránh bấm nhầm |

**Nút + đặt ở đầu trang, không phải nút nổi.** Bản thử đầu dùng nút nổi, nhưng nó che nút "Ôn ngay" khi chữ lớn và che danh sách từ. Đổi lại, vị trí này khó với tới hơn bằng một tay.

## 8. Thích ứng

- **Chữ lớn:** ba nút chấm xếp dọc, icon nằm cạnh nhãn. Thẻ dòng ở Hôm nay ẩn hình.
- **Màn hình thấp:** vòng Pomodoro không vượt 40% chiều cao. Nội dung cuộn, nút chính cố định.
- **Từ 600dp trở lên:** chưa thiết kế. **[Đề xuất]** Giới hạn nội dung ở 560dp, căn giữa.
- **Chuyển động:** chưa thiết kế, chốt ở giai đoạn 2. Khi hệ thống tắt hiệu ứng thì đổi trạng thái ngay.

## 9. Đã kiểm tra

Kiểm tra 13 trang mockup bằng Chrome, chưa thử trên thiết bị Android.

| Nội dung | Điều kiện | Kết quả |
|---|---|---|
| Tương phản chữ từ 4,5:1 | Sáng và tối | Đạt |
| Tương phản viền ô nhập và vạch tiến trình từ 3:1 | Sáng và tối | Đạt |
| Vùng chạm từ 48 | 412×915, 360×640, chữ 200% | Đạt, trừ từ nằm trong đoạn văn |
| Không tràn ngang, không cắt chữ | 412×915, 360×640, chữ 200% ở 360×780 | Đạt |
| Phiên âm đúng một font | Các từ mẫu | Đạt, dùng Noto Sans |

Từ trong đoạn văn không thể cao 48 mà không phá giãn dòng. Dòng đang cao 33 để dễ chạm hơn. TalkBack cần một cách khác để tra từ, sẽ thiết kế khi làm F-10.

## 10. Dữ liệu mẫu

Phiên âm và định nghĩa của *reluctant*, *curious*, *wander*, *happy* lấy từ FreeDictionaryAPI.com ngày 24/12/2026, một số định nghĩa được rút gọn. *curious* thật sự không có nghĩa Việt cho ba nghĩa đầu. *narrow* và *gather* cũng thiếu ở các nghĩa đầu, nên nghĩa Việt của chúng trong mockup được xem là do người dùng tự nhập. Bài "The Last Bus" và các từ khác trong B-03 tự soạn.

## 11. Cần chủ dự án quyết định

| Mã | Câu hỏi | Mặc định đang dùng |
|---|---|---|
| DD-01 | Giữ đơn sắc hay thêm một màu thương hiệu? | Đơn sắc |
| DD-02 | Nút + ở đầu trang hay nút nổi? | Đầu trang |
| DD-03 | Giữ mèo làm hình xuyên suốt? | **[Chốt]** Giữ tranh nét mực, mèo ở S-02 |

Các màn hình còn lại và bảng B-01 đã có thiết kế được duyệt ngày 24/12/2026 ở [design-v0.4.md](design-v0.4.md), dùng lại các thành phần ở mục 5. Danh sách gốc: [missing-designs.md](missing-designs.md).
