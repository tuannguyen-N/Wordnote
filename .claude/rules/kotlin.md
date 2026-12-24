---
paths:
  - "app/src/main/java/**/*.kt"
---

# Mã Kotlin

- Hướng phụ thuộc: `ui` → `domain` ← `data`. `ui` không import `data`, và ngược lại.
- `domain` không import `android.*`, `androidx.*`, Room, Retrofit.
- Entity Room và lớp JSON không ra khỏi `data`. Đổi sang domain model bằng hàm mở rộng.
- Đọc dữ liệu trả `Flow`, ghi dữ liệu là hàm `suspend`.
- Lấy giờ qua nguồn giờ trong `domain/time`, không gọi thẳng `LocalDate.now()` hay `System.currentTimeMillis()`.
- Các con số của lịch ôn nằm trong một file ở `domain/study`.
- Lỗi dự đoán được (trùng từ, mất mạng, không tìm thấy) là kiểu trả về, không phải exception.
- Chú thích chỉ để nói lý do hoặc mã quy tắc, ví dụ `// BR-12`. Không diễn giải lại dòng mã.
