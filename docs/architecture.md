# Wordnote: kiến trúc mã nguồn

Tài liệu này trả lời câu hỏi "đoạn mã này nên đặt ở đâu và vì sao". Hành vi của app nằm ở [wordnote-spec.md](wordnote-spec.md). Giải thích từng thư viện nằm ở [reports/cong-cu.md](reports/cong-cu.md).

## 1. Ba lớp

```mermaid
flowchart TD
    UI["ui: màn hình Compose và ViewModel"] --> D["domain: mô hình, quy tắc, interface kho dữ liệu"]
    DATA["data: Room, Retrofit, DataStore"] --> D
    DI["di: Hilt nối interface với bản cài đặt"] --> DATA
    DI --> D
```

- `domain` là Kotlin thuần, không import Android, Room, Retrofit hay Compose. Vì vậy các quy tắc ôn tập kiểm thử được trong vài giây, không cần máy ảo.
- `ui` và `data` không biết nhau. Cả hai chỉ biết `domain`.
- Muốn đổi nguồn từ điển (OD-01) thì chỉ sửa `data`.

App giữ **một module** `:app`. Dự án còn nhỏ, chia nhiều module lúc này chỉ thêm việc cấu hình.

## 2. Thư mục

Gốc: `app/src/main/java/com/example/wordnote/`

| Thư mục | Nội dung | Người phụ trách |
|---|---|---|
| `domain/model` | `Word`, `Meaning`, `Deck`, `Rating`... theo tên ở mục 3 đặc tả | dev-data |
| `domain/repository` | Interface kho dữ liệu, là hợp đồng giữa hai dev | dev-data |
| `domain/study` | Lịch ôn, trọng số ngày, chọn từ (BR-10 đến BR-33) | dev-data |
| `domain/time` | Ngày học bắt đầu lúc 04:00, nguồn giờ thay được khi kiểm thử | dev-data |
| `data/local` | Entity, DAO, cơ sở dữ liệu Room | dev-data |
| `data/remote` | Gọi FreeDictionaryAPI.com | dev-data |
| `data/repository` | Bản cài đặt các interface | dev-data |
| `di` | Module Hilt | dev-data |
| `ui/theme`, `ui/component` | Màu, chữ, thành phần dùng chung theo tài liệu thiết kế | dev-ui |
| `ui/navigation` | Tab, đường đi giữa các màn hình | dev-ui |
| `ui/<tính năng>` | `today`, `vocabulary`, `word`, `deck`, `practice`, `reading`, `pomodoro`, `settings`, `onboarding` | dev-ui |

`app/src/main/res` thuộc dev-ui. File Gradle và `AndroidManifest.xml` thuộc dev-data. Test do dev viết kèm mã của mình, tester bổ sung.

Phân công theo lớp để hai dev ít khi sửa chung một file.

## 3. Dữ liệu đi như thế nào

Ví dụ người dùng lưu một từ:

```mermaid
sequenceDiagram
    participant S as WordEditScreen
    participant V as WordEditViewModel
    participant R as WordRepository
    participant DB as Room
    S->>V: Bấm Lưu
    V->>R: saveWord(...)
    R->>DB: Ghi từ, nghĩa, bộ, tiến độ trong một transaction
    DB-->>R: Flow phát danh sách mới
    R-->>V: Flow của domain model
    V-->>S: StateFlow của UiState
```

- Màn hình chỉ vẽ `UiState` và gửi sự kiện lên ViewModel.
- Dữ liệu đọc về là `Flow`, nên khi cơ sở dữ liệu đổi thì mọi màn hình tự cập nhật.
- Entity của Room không đi ra ngoài `data`. Nó được đổi sang domain model trước.

## 4. Quyết định kỹ thuật

| Mã | Quyết định | Lý do |
|---|---|---|
| AD-01 | Room, Hilt, Navigation Compose, Retrofit **[Chốt]** | Chủ dự án chọn ngày 24/12/2026 |
| AD-02 | kotlinx.serialization cho JSON và tham số điều hướng | Dùng chung một công cụ cho hai việc |
| AD-03 | DataStore cho cài đặt | Vài giá trị đơn lẻ, không cần bảng dữ liệu |
| AD-04 | `java.time` cho ngày giờ | Có sẵn từ minSdk 26, không cần thư viện |
| AD-05 | Không tự nâng AGP, Kotlin, Compose BOM, minSdk, targetSdk | Chủ dự án cấu hình (OD-04). Thư viện mới phải chọn bản tương thích, nếu không có thì dừng và báo |
| AD-06 | Các con số của lịch ôn nằm trong một file duy nhất ở `domain/study` | Đặc tả yêu cầu, để dễ chỉnh sau khi dùng thử |

Thêm thư viện ngoài danh sách này phải được quản lý ghi vào bảng trước.

## 5. Kiểm thử

| Loại | Nằm ở | Dùng cho |
|---|---|---|
| Unit test | `app/src/test` | `domain`, ViewModel, repository với bản giả |
| Test trên máy ảo | `app/src/androidTest` | Room thật, luồng màn hình, trợ năng |

Tên test chứa mã quy tắc để tra ngược được, ví dụ `br12_remembered_thirdTime_multipliesByEase`.
