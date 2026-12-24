---
paths:
  - "app/src/main/java/**/ui/**/*.kt"
  - "app/src/main/res/**"
---

# Giao diện Compose

- Mỗi màn hình có hai phần: hàm nối với ViewModel, và hàm thuần nhận `UiState` cùng các callback để xem trước và kiểm thử.
- ViewModel phát một `StateFlow<UiState>`. Màn hình đọc bằng `collectAsStateWithLifecycle`.
- Màu và chữ lấy từ `WordnoteTheme`. Không ghi mã màu hay cỡ chữ trong màn hình. Không dùng màu động.
- Chuỗi nằm trong `strings.xml`. Câu có số lượng dùng `plurals`.
- Icon có nghĩa thì có nhãn cho TalkBack. Hình trang trí để `contentDescription = null`.
- Vùng chạm tối thiểu 48dp. Bố cục phải dùng được khi chữ 200%.
- Có `@Preview` cho giao diện sáng và tối.
- Tham số `modifier` đứng đầu trong các tham số không bắt buộc.
