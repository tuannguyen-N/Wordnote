# Sổ tay công cụ và thư viện

Mỗi khi dự án dùng thêm thứ gì mới, nó được ghi vào đây. Phiên bản không chép lại vì sẽ lỗi thời: xem [libs.versions.toml](../../gradle/libs.versions.toml).

## Đang dùng

| Tên | Là gì | Vì sao cần | Xem ở |
|---|---|---|---|
| Gradle | Chương trình dựng app: tải thư viện, biên dịch, đóng gói | Công cụ dựng chuẩn của Android | `./gradlew`, [settings.gradle.kts](../../settings.gradle.kts) |
| Android Gradle Plugin (AGP) | Phần mở rộng dạy Gradle cách dựng app Android | Tạo ra file APK | [app/build.gradle.kts](../../app/build.gradle.kts) |
| Version catalog | Một file ghi phiên bản của mọi thư viện | Đổi phiên bản ở một chỗ | [libs.versions.toml](../../gradle/libs.versions.toml) |
| Compose compiler | Plugin Kotlin biến hàm `@Composable` thành mã vẽ giao diện | Compose cần nó mới chạy | [build.gradle.kts](../../build.gradle.kts) |
| Jetpack Compose | Viết giao diện bằng hàm Kotlin thay cho XML | Có sẵn trong dự án bạn tạo | [MainActivity.kt](../../app/src/main/java/com/example/wordnote/MainActivity.kt) |
| Compose BOM | Danh sách phiên bản Compose đã thử chạy cùng nhau | Không phải chọn phiên bản từng phần | [app/build.gradle.kts](../../app/build.gradle.kts) |
| Material 3 | Bộ nút, thẻ, thanh điều hướng của Google cho Compose | Nền cho thiết kế Wordnote | [Theme.kt](../../app/src/main/java/com/example/wordnote/ui/theme/Theme.kt) |
| JUnit 4 | Chạy unit test | Kiểm tra quy tắc tự động | `app/src/test` |
| Espresso, Compose UI Test | Bấm và đọc màn hình bằng mã | Kiểm tra luồng trên máy ảo | `app/src/androidTest` |
| Android Lint | Dò lỗi thường gặp mà trình biên dịch bỏ qua | Bắt lỗi dùng sai API, thiếu nhãn | `./gradlew lintDebug` |
| R8 (`optimization`) | Bỏ mã thừa và làm nhỏ app khi phát hành | Đã bật sẵn cho bản release | [app/build.gradle.kts](../../app/build.gradle.kts) |
| KSP | Sinh mã từ annotation khi biên dịch | Room và Hilt cần nó | Các dòng `ksp(...)` trong [app/build.gradle.kts](../../app/build.gradle.kts) |
| Hilt | Tự tạo đối tượng và đưa tới nơi cần | ViewModel nhận kho dữ liệu mà không phải tự tạo | [WordnoteApplication.kt](../../app/src/main/java/com/example/wordnote/WordnoteApplication.kt) |
| Room | Lớp Kotlin nằm trên SQLite, kiểm tra câu SQL lúc biên dịch | Lưu từ, bộ, tiến độ | [data/local](../../app/src/main/java/com/example/wordnote/data/local) |
| Navigation Compose | Quản lý chuyển màn hình và nút Back | 4 tab và 16 màn hình | [ui/navigation](../../app/src/main/java/com/example/wordnote/ui/navigation) |
| kotlinx.serialization | Đổi qua lại giữa JSON và lớp Kotlin | Tham số điều hướng, dữ liệu từ điển | [ui/navigation](../../app/src/main/java/com/example/wordnote/ui/navigation) |
| DataStore | Lưu vài giá trị đơn lẻ | Cài đặt | Đã thêm, chưa dùng |
| Lifecycle cho Compose | Nối ViewModel và Flow với màn hình | Màn hình tự cập nhật và ngừng nghe khi bị ẩn | [VocabularyScreen.kt](../../app/src/main/java/com/example/wordnote/ui/vocabulary/VocabularyScreen.kt) |

## Đã chọn, chưa thêm vào dự án

| Tên | Là gì | Sẽ dùng cho | Bước |
|---|---|---|---|
| Retrofit | Biến lời gọi mạng thành hàm Kotlin | Gọi FreeDictionaryAPI.com | 3 |

## Công cụ của Claude Code

| Tên | Là gì | Xem ở |
|---|---|---|
| `CLAUDE.md` | Chỉ dẫn ngắn được nạp vào mọi phiên | [CLAUDE.md](../../CLAUDE.md) |
| Subagent | Một Claude khác có vai trò, công cụ và ngữ cảnh riêng | [.claude/agents](../../.claude/agents) |
| Rule | Quy tắc chỉ nạp khi đụng tới loại file tương ứng | [.claude/rules](../../.claude/rules) |
| Skill | Quy trình gọi bằng lệnh, chỉ nạp khi dùng | [.claude/skills](../../.claude/skills) |
| Hook | Lệnh chạy tự động trước hoặc sau khi agent dùng công cụ | [.claude/hooks](../../.claude/hooks) |
