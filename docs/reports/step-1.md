# Báo cáo bước 1: từ vựng và bộ từ

| | |
|---|---|
| Kết luận | Đạt điều kiện hoàn thành, chờ bạn nghiệm thu |
| Điều kiện trong tài liệu | Lưu, tìm, sửa và xóa được từ và bộ từ khi không có mạng |
| Kiểm tra cuối bước | 72 unit test và 32 test trên máy ảo đều qua. Lint 0 lỗi, 15 cảnh báo. Bản release mở được, lưu được từ và giữ được sau khi tắt hẳn |
| Thiết kế | Các màn hình đã làm lại theo thiết kế 0.4 (T1-10 đến T1-14) |

## App làm được gì

| Chi tiết bộ | Chọn từ cho bộ | Chi tiết từ, giao diện tối | Sửa từ |
|---|---|---|---|
| ![Chi tiết bộ](images/T1-12/chi-tiet-bo.png) | ![Chọn từ](images/T1-12/chon-tu.png) | ![Chi tiết từ](images/T1-13/chi-tiet-tu-toi.png) | ![Sửa từ](images/T1-13/sua-tu.png) |

- Thêm, sửa, xem, xóa từ, có Hoàn tác. Từ trùng được phát hiện.
- Tạo, đổi tên, xóa bộ từ. Một từ nằm được trong nhiều bộ. Thêm và bỏ từ của bộ trên một màn hình.
- Tìm theo từ hoặc nghĩa, lọc theo trạng thái và theo từ thiếu nghĩa.
- Giao diện sáng và tối.

Các tab Hôm nay, Luyện tập và Đọc còn trống, thuộc các bước sau. Trạng thái "Đã thuộc" trong ảnh là dữ liệu mẫu: chưa có phần ôn tập nên từ bạn thêm luôn là "Mới".

## Bản đồ mã sau bước này

```mermaid
flowchart TD
    subgraph UI["ui"]
        N["navigation: WordnoteApp, wordnoteGraph"]
        R["XxxRoute"] --> S["XxxScreen"]
        VM["ViewModel"]
        N --> R
        R --> VM
        S --> C["component, theme"]
    end
    subgraph DOMAIN["domain"]
        I["WordRepository, DeckRepository"]
        MO["Word, Meaning, Deck"]
    end
    subgraph DATA["data"]
        RR["RoomWordRepository, RoomDeckRepository"] --> DB[("Room")]
    end
    VM --> I
    RR -. "thực hiện" .-> I
    DI["di: Hilt"] -. "nối" .-> RR
```

Muốn sửa gì thì tìm ở đâu:

| Muốn sửa | Mở |
|---|---|
| Màu, cỡ chữ | [ui/theme](../../app/src/main/java/com/example/wordnote/ui/theme) |
| Chữ hiển thị | [strings.xml](../../app/src/main/res/values/strings.xml) |
| Bố cục một màn hình | `XxxScreen.kt` trong thư mục của tính năng |
| Cách màn hình phản ứng | `XxxViewModel.kt` cùng thư mục |
| Quy tắc của từ | [domain/model](../../app/src/main/java/com/example/wordnote/domain/model) |
| Cách lưu | [data/repository](../../app/src/main/java/com/example/wordnote/data/repository) |

## Ba điều đáng học nhất

1. **Tách Route và Screen**: [T1-06](T1-06.md). Vì sao màn hình không biết ViewModel thì xem Preview được.
2. **Transaction**: [T1-03](T1-03.md). Vì sao kiểm tra từ trùng phải nằm chung một nhóm với việc lưu.
3. **Chặn bấm Lưu hai lần**: [T1-07](T1-07.md). Vì sao thứ tự hai dòng mã quyết định có lỗi hay không.

## Còn nợ và rủi ro

| Việc | Khi nào xử lý |
|---|---|
| `packageScope` trong cấu hình R8 từng làm bản release văng. Đã có quy tắc chặn, nhưng nên xem lại việc dùng nó | Trước khi phát hành, bước 6 |
| Database cần lên phiên bản 2 để có cột cho lịch ôn | Bước 2 |
| Chỉ hoàn tác được từ xóa sau cùng | Khi bạn thấy cần |
| Từ trùng khi thêm từ một bộ không tự vào bộ đó | Khi bạn thấy cần |
| "Luyện bộ này" ở Chi tiết bộ chưa có | Bước 2 |
| Khi chưa có từ và chưa có bộ, chỉ tạo được bộ từ màn hình Thêm từ | Khi bạn thấy cần |
| Font phiên âm nặng 2 MB, có thể cắt bớt | Bước 6 |
| Chưa nghe thử bằng TalkBack thật | Bước 6 |

## Bạn tự thử

1. Tắt mạng rồi mở app.
2. Ở tab Từ vựng, thêm một từ. Ngay trong màn hình đó, bấm "Bộ mới" và tạo bộ "Du lịch".
3. Mở bộ, bấm + và thêm `itinerary`, nghĩa "lịch trình chuyến đi". Sau đó thử "Thêm, bỏ từ".
4. Thêm lại `Itinerary` để thấy app báo trùng.
5. Tìm bằng nghĩa: gõ "lịch".
6. Xóa từ, bấm Hoàn tác.
7. Tắt hẳn app rồi mở lại. Mọi thứ phải còn nguyên.

Từng việc: [T1-01](T1-01.md), [T1-02](T1-02.md), [T1-03](T1-03.md), [T1-04](T1-04.md), [T1-05](T1-05.md), [T1-06](T1-06.md), [T1-07](T1-07.md), [T1-08](T1-08.md), [T1-09](T1-09.md), [T1-10](T1-10.md), [T1-11](T1-11.md), [T1-12](T1-12.md), [T1-13](T1-13.md), [T1-14](T1-14.md).
