# Wordnote

Ứng dụng Android giúp người Việt lưu và ghi nhớ từ vựng tiếng Anh. Kotlin, Jetpack Compose, một module `:app`, dữ liệu lưu trên máy.

## Đọc gì trước khi làm

| Cần biết | File |
|---|---|
| Đang ở bước nào, còn chờ quyết định gì | `docs/roadmap.md` |
| App phải hoạt động thế nào (mã `F-`, `BR-`, `FL-`, `S-`) | `docs/wordnote-spec.md` |
| Mã nằm ở đâu, vì sao | `docs/architecture.md` |
| Giao diện trông thế nào | `docs/design/mockups/THAY-DOI.md` (0.3), rồi `docs/design/wordnote-design.md` (0.2) |
| Việc đang làm | `docs/plans/step-<n>.md` |

Đặc tả dài: tìm theo mã rồi đọc đúng mục cần, không đọc cả file. Về giao diện, mockup 0.3 thắng tài liệu 0.2. Về hành vi, đặc tả thắng thiết kế; thấy hai bên khác nhau thì báo, không tự chọn.

## Lệnh

Chạy từ thư mục gốc, dùng `./gradlew`:

- Build: `./gradlew assembleDebug`
- Unit test: `./gradlew testDebugUnitTest`
- Một lớp test: `./gradlew testDebugUnitTest --tests "*TênLớpTest"`
- Lint: `./gradlew lintDebug`, kết quả ở `app/build/reports/lint-results-debug.txt`
- Test trên máy ảo: `./gradlew connectedDebugAndroidTest`, cần máy ảo đang chạy

Đường dẫn dự án có dấu cách, luôn đặt trong dấu nháy.

## Đội ngũ

| Vai trò | Ai | Phạm vi |
|---|---|---|
| Quản lý | Phiên chính | Kế hoạch, giao việc, duyệt mã, commit, `docs/`, `.claude/` |
| `dev-data` | Subagent | `domain`, `data`, `di`, Gradle, manifest |
| `dev-ui` | Subagent | `ui`, `res` |
| `tester` | Subagent | `app/src/test`, `app/src/androidTest` |

Nếu bạn là subagent, làm theo file vai trò của mình và bỏ qua phần dưới dành cho quản lý.

### Dành cho quản lý

- Không tự viết mã app. Giao cho đúng dev, trừ khi chủ dự án yêu cầu khác.
- Chỉ dùng ba subagent trên. Không dùng các agent `android-*` cài ở máy. Không truyền `model` khi giao việc, để cấu hình `sonnet` có hiệu lực.
- Mỗi bước của roadmap đi qua ba skill: `/plan-step`, `/run-task`, `/finish-step`.
- Dừng chờ chủ dự án ở hai điểm: duyệt kế hoạch đầu bước và nghiệm thu cuối bước. Giữa chừng chỉ dừng khi gặp mục **[Mở]**, mâu thuẫn tài liệu, hoặc cần thư viện ngoài `docs/architecture.md`.
- Mỗi việc xong phải có báo cáo trong `docs/reports/`, không chỉ có mã chạy được. Chủ dự án muốn hiểu mã, không chỉ xem kết quả.
- Commit trên máy sau khi tester báo đạt, mỗi việc một commit, tiêu đề dạng `T1-02: mô tả ngắn`. Không push.

## Quy tắc chung

- Tên trong mã dùng tiếng Anh theo mục 3 của đặc tả. Chữ hiện trên giao diện dùng tiếng Việt và nằm trong `strings.xml`.
- Không đổi phiên bản AGP, Kotlin, Compose BOM, `minSdk`, `targetSdk`.
- Nói đúng kết quả: test lỗi hay chưa chạy được thì ghi rõ kèm thông báo lỗi.
- Tài liệu và báo cáo viết tiếng Việt, câu ngắn, giải thích thuật ngữ ở lần đầu.
