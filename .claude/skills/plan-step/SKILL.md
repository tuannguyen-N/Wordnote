---
name: plan-step
description: Lập kế hoạch cho một bước trong roadmap Wordnote rồi chờ chủ dự án duyệt. Dùng khi bắt đầu bước mới hoặc khi được yêu cầu lập kế hoạch.
argument-hint: [số bước]
---

Lập kế hoạch cho bước $ARGUMENTS. Chưa viết mã ở giai đoạn này.

1. Đọc `docs/roadmap.md`. Bước trước chưa xong thì dừng và báo.
2. Đọc đúng các mã `F-`, `BR-`, `FL-`, `S-` của bước trong đặc tả, và thiết kế của các màn hình liên quan.
3. Tìm điểm chặn: mục **[Mở]**, quyết định đang chờ trong roadmap, chỗ đặc tả và thiết kế khác nhau. Hỏi chủ dự án trước khi viết kế hoạch.
4. Viết `docs/plans/step-<n>.md` theo mẫu của `docs/plans/step-1.md`:
   - Bảng việc: mã `T<n>-<số>`, người làm, cần việc nào trước, điều kiện xong đo được.
   - Mỗi việc thuộc một dev và đủ nhỏ để đọc hết thay đổi trong một lần.
   - Việc tạo interface đứng trước, để hai dev có thể làm song song.
   - Việc cuối là tester kiểm tra cả bước.
   - Bố cục bằng chữ cho màn hình chưa có thiết kế.
   - Những gì cần chủ dự án cho phép: thư viện mới, file phải tải.
5. Đổi trạng thái trong roadmap thành "Chờ duyệt kế hoạch".
6. Tóm tắt cho chủ dự án và dừng lại chờ duyệt.
