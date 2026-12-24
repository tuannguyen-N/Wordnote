# Việc chờ chủ dự án quyết

Nơi duy nhất ghi các câu hỏi đang chờ bạn. Ba lead (Dev, Design, Marketing) cùng ghi vào đây. Bạn chỉ cần trả lời theo mã, ví dụ "RM-03: chọn cách 1", trong bất kỳ phiên nào.

## Đang chờ

Việc cần sớm nhất ở trên.

| Mã | Từ | Cần bạn quyết | Đề xuất của lead | Cần trước |
|---|---|---|---|---|
| DV-01 | Dev | Duyệt kế hoạch bước 2 và ba quy tắc nhỏ trong đó (nghĩa giống nhau, che đáp án, giới hạn của nguồn "Chờ ôn"). Xem `docs/plans/step-2.md` | Duyệt như trong kế hoạch | Bước 2 |
| RM-01 | Marketing | Tên package chính thức, thay cho `com.example.wordnote`? Google Play không nhận tên bắt đầu bằng `com.example`, và không đổi được sau khi phát hành. Đến lúc đó chỉ cần đổi `applicationId` | Chưa có, Lead Marketing sẽ đề xuất cùng tên app | Bước 6 |
| OD-07 | Dev | FreeDictionaryAPI.com có cho dùng trong app đã phát hành không? Trang của họ không nói rõ về mục đích thương mại | Bạn gửi câu hỏi cho họ trước khi phát hành | Bước 6 |
| MK-03 | Marketing | Khi nào Dev được bắt đầu làm trò Đánh trùm? **Dev chưa lập kế hoạch và chưa viết code cho trò này khi bạn chưa ra chỉ thị**, kể cả khi thiết kế đã duyệt | Sau khi bạn duyệt thiết kế của Lead Design và phần Gõ chữ (F-08) đã xong | Trước khi phát hành |
| MK-02 | Marketing | Trò dễ thắng hoặc không kiểm tra nghĩa (Nghe và gõ, Ghép cặp) có được đổi lịch ôn không? Đánh trùm không cần câu trả lời này | Không. Chỉ lấy từ chưa đến hạn, để một lần thắng dễ không đẩy lịch ôn ra xa | Khi chọn làm một trong các trò đó |
| OD-05 | Dev | Có làm tài khoản và đồng bộ không? | Để sau bản đầu tiên, như spec đang ghi | Sau MVP |

## Đã quyết, chờ ghi vào tài liệu

| Mã | Quyết định | Ngày | Cần sửa ở đâu |
|---|---|---|---|
| MK-01 | Đưa trò Đánh trùm vào bản đầu tiên. Dev chờ chỉ thị ở MK-03. Đã ghi vào spec và roadmap | 24/12/2026 | Lead Design: thêm màn hình của trò chơi, theo `docs/marketing/research/review-games.md` |

## Cách dùng, dành cho các lead

- Mỗi dòng là một câu hỏi, luôn kèm đề xuất và lý do ngắn. Chỉ ghi việc thật sự cần chủ dự án quyết.
- Mã mới: `DV-` cho Dev, `DS-` cho Design, `MK-` cho Marketing, đánh số từ 01 và không dùng lại. Mã `RM-` và `OD-` cũ giữ nguyên.
- Khi có câu trả lời, chuyển dòng xuống bảng "Đã quyết". Manager ghi quyết định vào spec hoặc roadmap rồi xóa dòng. Nếu quyết định chỉ liên quan đến thư mục của lead thì lead đó tự ghi rồi xóa.
- Chỉ sửa bản ở thư mục chính của dự án, không sửa bản trong worktree. Đọc lại file ngay trước khi sửa, và chỉ sửa dòng của mình hoặc dòng vừa được trả lời.
