---
name: finish-step
description: Kết thúc một bước trong roadmap Wordnote, gồm kiểm tra tổng, báo cáo tổng hợp và chờ nghiệm thu. Dùng khi mọi việc của bước đã xong.
argument-hint: [số bước]
---

Kết thúc bước $ARGUMENTS.

1. Mọi việc trong `docs/plans/step-<n>.md` đã xong và có báo cáo. Thiếu thì làm nốt bằng `/run-task`.
2. Chạy `./gradlew assembleDebug testDebugUnitTest lintDebug`, và test trên máy ảo nếu bước có màn hình.
3. Đối chiếu cột "Hoàn thành khi" của bước ở mục 12 đặc tả. Ghi rõ điều nào đạt, điều nào chưa.
4. Viết `docs/reports/step-<n>.md`:
   - App làm được gì mới, kèm ảnh chụp từ máy ảo nếu có màn hình.
   - Bản đồ mã sau bước này: phần nào mới, nối với phần cũ ra sao.
   - Ba điều đáng học nhất của bước, liên kết tới báo cáo từng việc.
   - Nợ còn lại và rủi ro.
   - Các bước để chủ dự án tự dùng thử.
5. Soát `docs/architecture.md` và `docs/reports/cong-cu.md` xem còn đúng với mã không.
6. Đổi trạng thái trong roadmap thành "Chờ nghiệm thu", commit, rồi dừng chờ chủ dự án.

Chỉ đổi thành "Xong" sau khi chủ dự án nghiệm thu.
