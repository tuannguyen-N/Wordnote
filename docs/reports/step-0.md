# Bước 0: thiết lập quy trình làm việc

| | |
|---|---|
| Ngày | 24/12/2026 |
| Kết luận | Xong. Chưa viết mã app |
| Mã app | Vẫn là khung Android Studio tạo sẵn, hiện "Hello Android!" |

## Kết quả

Dự án có quy trình để một quản lý, hai dev và một tester cùng làm, có roadmap, và có chỗ để bạn đọc hiểu mã sau mỗi việc.

## Đọc theo thứ tự này

1. [roadmap.md](../roadmap.md): dự án đang ở đâu, còn chờ bạn quyết định gì.
2. [plans/step-1.md](../plans/step-1.md): các việc sắp làm.
3. [architecture.md](../architecture.md): mã sẽ chia thành ba lớp thế nào.
4. [CLAUDE.md](../../CLAUDE.md): chỉ dẫn mà mọi agent đều đọc.

## Một việc đi qua những ai

```mermaid
flowchart TD
    A["Quản lý giao việc T1-02"] --> B["Dev viết mã và test"]
    B --> C["Quản lý đọc thay đổi"]
    C --> D["Tester đối chiếu với đặc tả"]
    D -->|Chưa đạt| B
    D -->|Đạt| E["Quản lý viết báo cáo tiếng Việt"]
    E --> F["Commit trên máy"]
```

Bạn duyệt ở hai điểm: kế hoạch đầu mỗi bước, và nghiệm thu cuối mỗi bước.

## Các phần trong `.claude`

Claude Code có nhiều cách đưa chỉ dẫn cho agent. Mỗi cách tốn bộ nhớ làm việc khác nhau, nên mỗi loại nội dung được đặt vào đúng chỗ:

| Phần | Nạp khi nào | Chứa gì |
|---|---|---|
| `CLAUDE.md` | Mọi phiên | Điều luôn cần biết. Anthropic khuyên dưới 200 dòng |
| `rules/` | Khi đụng tới file khớp đường dẫn | Quy tắc cho Kotlin, giao diện, test |
| `skills/` | Khi gọi lệnh | Quy trình `/plan-step`, `/run-task`, `/finish-step` |
| `agents/` | Khi giao việc | Vai trò, công cụ và model của từng subagent |
| `hooks/` | Tự chạy trước hoặc sau mỗi lần dùng công cụ | Rào chắn và nhật ký |

## Đoạn đáng hiểu nhất: rào chắn

Chỉ dẫn bằng chữ thì agent có thể quên. Hook là chương trình, nên luôn chạy. Đoạn này trong [guard.py](../../.claude/hooks/guard.py) không cho tester sửa mã app:

```python
if agent == "tester":
    if not re.search(r"/app/src/(test|androidTest)/", path):
        deny("tester may only edit files in app/src/test and app/src/androidTest. ...")
```

Vì sao cần: tester mà sửa được mã app thì dễ "sửa cho test qua", và không còn ai kiểm tra độc lập. `deny` thoát với mã 2, là tín hiệu để Claude Code hủy thao tác và gửi lý do lại cho agent.

Giới hạn: hook chặn công cụ sửa file và lệnh Git, nhưng một lệnh shell vẫn có thể ghi file. Nó chống nhầm lẫn, không phải hàng rào bảo mật.

## Vì sao chọn cách này

| Quyết định | Lý do | Phương án đã bỏ |
|---|---|---|
| Chia hai dev theo lớp: `dev-data` và `dev-ui` | Hai người ít khi sửa chung file, làm song song được | Hai dev giống hệt nhau, dễ giẫm chân nhau |
| Chỉ quản lý được commit | Mã nào vào lịch sử cũng đã qua duyệt và test | Dev tự commit |
| Làm song song thì mỗi dev một worktree, tức một bản sao riêng của dự án | Mã đang dở của người này không làm hỏng bản dựng của người kia | Làm chung một thư mục |
| Nhật ký công cụ do hook ghi | Đầy đủ và không phụ thuộc trí nhớ của agent | Để agent tự kể đã dùng gì |

## Đã kiểm tra

| Nội dung | Kết quả |
|---|---|
| Build, unit test, lint trên khung app gốc | Qua |
| Bộ thử rào chắn | 13/13 đạt |
| Giao việc thật cho cả ba subagent trong một phiên mới | Cả ba trả lời đúng vai trò, model là `claude-sonnet-5-6` |
| `dev-data` chạy `git stash`, sửa roadmap; `tester` tạo file mã app | Bị chặn cả ba |
| `dev-ui` làm trong worktree | Có `local.properties`, file cho Gradle biết Android SDK ở đâu |
| Bản tiếng Anh của đặc tả so với bản tiếng Việt | Đủ mọi mã, bảng và đề mục |

Nhật ký của lần thử, lấy từ `tool_report.py`:

| Agent | Công cụ | Số lần | Lỗi |
|---|---|---|---|
| dev-data | Read | 1 | 0 |
| dev-ui | Bash | 2 | 0 |
| dev-ui | Read | 1 | 0 |

Thao tác bị rào chắn hủy không có trong bảng, vì nhật ký chỉ ghi thao tác đã chạy.

**Chưa kiểm tra:** app trên máy ảo, dev build trong worktree, và một vòng `/run-task` trọn vẹn. T1-01 sẽ là lần chạy đầu tiên.

## Cần biết

- Ba subagent chỉ xuất hiện trong phiên Claude Code mở sau khi tạo chúng.
- Skill `design-taste-frontend` (133 MB) không đưa vào Git, chỉ giữ tên và nguồn trong `skills-lock.json`.
- Tài liệu trong `docs/design` vẫn là tiếng Việt vì đang được sửa ở nơi khác trong lúc thiết lập.

## Tự thử

Kiểm tra rào chắn:

```bash
python3 .claude/hooks/test_guard.py
```

Xem các commit:

```bash
git log --stat
```
