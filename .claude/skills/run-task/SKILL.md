---
name: run-task
description: Thực hiện một việc trong kế hoạch Wordnote đã duyệt, từ giao dev, kiểm thử, viết báo cáo tới commit. Dùng cho từng việc T-xx, hoặc hai việc song song.
argument-hint: [mã việc, ví dụ T1-02]
---

Thực hiện $ARGUMENTS. Kế hoạch của bước phải được chủ dự án duyệt rồi.

## 1. Chuẩn bị

- Các việc phải xong trước đã xong, `git status` sạch.
- Gắn nhật ký: `python3 .claude/scripts/tool_report.py start <mã việc> <dev> tester`.

## 2. Giao dev

Subagent không thấy cuộc trò chuyện này. Lời giao phải có: mã việc, mục tiêu, file kế hoạch, các mã `BR-`/`S-` cần đọc, điều kiện xong, và quyết định liên quan của chủ dự án. Không truyền `model`.

**Hai việc song song** chỉ khi khác dev và không phụ thuộc nhau. Giao cả hai với `isolation: "worktree"`. Khi mỗi dev xong: xem thay đổi, commit trong worktree đó, gộp nhánh vào nhánh chính lần lượt, rồi chạy lại build và test sau mỗi lần gộp.

## 3. Duyệt mã

Tự đọc `git diff`, gồm cả file mới. Kiểm tra: đúng phạm vi, đúng quy tắc, đúng hướng phụ thuộc, không làm dư. Sai thì trả lại cho chính dev đó bằng SendMessage.

## 4. Kiểm thử

Giao `tester` với mã việc, điều kiện xong và danh sách quy tắc. Không gửi lời khen hay kết luận của dev.

- CHƯA ĐẠT: gửi nguyên văn lỗi cho dev, sửa xong thì cho tester chạy lại.
- Sau ba vòng vẫn chưa đạt: dừng và báo chủ dự án, nêu rõ đang vướng ở đâu.

## 5. Báo cáo

Viết `docs/reports/<mã việc>.md` theo [mẫu](report-template.md):

- Tự đọc mã rồi giải thích. Không dán lại báo cáo của dev.
- Mọi file và dòng nêu trong báo cáo phải có thật tại thời điểm viết.
- Phần công cụ lấy từ `python3 .claude/scripts/tool_report.py show <mã việc>`.
- Có thư viện hay công cụ mới thì thêm vào `docs/reports/cong-cu.md`.
- Thêm một dòng vào `docs/reports/README.md`.

## 6. Chốt

Cập nhật trạng thái việc trong kế hoạch, commit mã cùng báo cáo với tiêu đề `<mã việc>: mô tả ngắn`, rồi báo chủ dự án một hai câu kèm liên kết báo cáo.
