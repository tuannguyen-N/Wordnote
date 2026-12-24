# Wordnote: đặc tả sản phẩm

| | |
|---|---|
| Phiên bản | 0.4 |
| Cập nhật | 24/12/2026 |
| Trạng thái | Chờ chủ dự án duyệt. Chưa có mã nguồn. |
| Phạm vi | Chức năng, luồng nghiệp vụ, dữ liệu, màn hình, điều hướng |
| Ngoài phạm vi | Thiết kế hình ảnh, kiến trúc mã nguồn, lựa chọn thư viện |

## 1. Cách dùng tài liệu này

Đây là nguồn chính thức về **hành vi** của Wordnote. Mỗi điều được gắn một trong ba nhãn:

- **[Chốt]**: chủ dự án đã quyết định. Không đổi nếu chưa hỏi lại.
- **[Đề xuất]**: giá trị mặc định do người viết tài liệu chọn. Có thể làm theo ngay, nhưng chủ dự án có quyền đổi.
- **[Mở]**: chưa có quyết định, xem [mục 11](#11-các-việc-od). Phải hỏi trước khi làm phần phụ thuộc vào nó.

Nội dung không có nhãn được hiểu là [Đề xuất].

Quy ước cho agent:

- Dùng tên tiếng Anh ở [mục 3](#3-thuật-ngữ) khi đặt tên trong mã nguồn.
- Trích dẫn mã khi làm việc: `F-xx` (chức năng), `BR-xx` (quy tắc), `FL-xx` (luồng), `S-xx` (màn hình), `OD-xx` (việc cần quyết định).
- Khi yêu cầu mới mâu thuẫn với tài liệu, hỏi chủ dự án rồi cập nhật tài liệu trước khi viết mã.

## 2. Tổng quan

Wordnote là ứng dụng Android giúp người Việt lưu từ vựng tiếng Anh và ghi nhớ lâu dài. Vòng lặp cốt lõi:

> Gặp từ mới → lưu lại kèm nghĩa → ôn đúng lúc sắp quên → gặp lại từ trong bài đọc.

### Các quyết định đã chốt

| Chủ đề | Quyết định |
|---|---|
| Ngôn ngữ học | Anh → Việt |
| Định nghĩa từ | Tự động tra qua FreeDictionaryAPI.com và điền sẵn, người dùng sửa được hoặc nhập tay. App cảnh báo khi không có nghĩa tiếng Việt |
| Hướng tương lai | Có thể phát hành cho người học Anh – Anh, nên định nghĩa tiếng Anh luôn được lưu cùng nghĩa Việt |
| Lưu trữ | Trên máy, không cần tài khoản. Dữ liệu thiết kế sẵn để thêm đồng bộ sau |
| Nguồn đoạn văn | Người dùng dán vào, và thư viện có sẵn trong app |
| Cách ôn | Lặp lại ngắt quãng |
| Trò chơi bản đầu | Chỉ Flashcard và Gõ chữ |
| Pomodoro | Công cụ độc lập, không biết người dùng đang học gì |
| Nhóm từ | Một từ thuộc được nhiều bộ, chỉ có một tiến độ học |
| Từ chưa có nghĩa Việt | Vẫn được ôn nếu có định nghĩa Anh |
| Từ nhiều nghĩa | Một thẻ cho mỗi từ, người dùng chọn nghĩa chính |
| Kết quả luyện tập | Từ đến hạn thì cập nhật lịch ôn. Từ chưa đến hạn chỉ đổi tần suất xuất hiện trong ngày |
| Điều hướng | 4 tab: Hôm nay, Từ vựng, Luyện tập, Đọc |
| Phát hành | Google Play, cho người dùng phổ thông |

## 3. Thuật ngữ

| Tiếng Việt | Tên trong mã | Ý nghĩa |
|---|---|---|
| Từ | `Word` | Một từ hoặc cụm từ tiếng Anh người dùng đã lưu |
| Nghĩa | `Meaning` | Một nghĩa của từ, gồm loại từ, nghĩa Việt, định nghĩa Anh, ví dụ |
| Nghĩa chính | `primaryMeaning` | Nghĩa hiện trên thẻ khi ôn. Mỗi từ có đúng một |
| Bộ từ | `Deck` | Nhóm từ do người dùng đặt tên |
| Tiến độ | `WordProgress` | Trạng thái ghi nhớ và lịch ôn của một từ |
| Lịch ôn | `dueDate` | Ngày từ cần được ôn lại |
| Đến hạn | `isDue` | Từ mới chưa học, hoặc có `dueDate` ≤ hôm nay |
| Ôn chính thức | `ScheduledReview` | Lượt trả lời làm thay đổi lịch ôn |
| Luyện thêm | `ExtraPractice` | Lượt trả lời **không** thay đổi lịch ôn |
| Trọng số ngày | `dailyWeight` | Độ ưu tiên xuất hiện của một từ, chỉ có hiệu lực trong ngày |
| Mức nhớ | `Rating` | `FORGOT` (Quên), `VAGUE` (Mơ hồ), `REMEMBERED` (Nhớ) |
| Ngày học | `studyDate` | Tính từ 04:00 đến 03:59 hôm sau theo giờ máy, để học khuya vẫn tính vào ngày cũ |
| Đoạn văn | `Passage` | Bài đọc, từ thư viện hoặc do người dùng dán vào |
| Phiên học | `StudySession` | Một lượt Flashcard hoặc Gõ chữ, từ lúc bắt đầu đến màn hình kết quả |
| Phiên tập trung | `FocusSession` | Một chặng tập trung của Pomodoro |

"Phiên học" và "phiên tập trung" là hai khái niệm tách biệt, không tham chiếu lẫn nhau.

## 4. Chức năng

### 4.1. Bản đầu tiên (MVP)

| Mã | Chức năng | Mô tả |
|---|---|---|
| F-01 | Lưu từ | Thêm, sửa, xóa từ. Chống trùng. Lưu được cả khi chưa có nghĩa |
| F-02 | Tra định nghĩa | Tự điền định nghĩa Anh, nghĩa Việt nếu có, phiên âm, loại từ, ví dụ khi thêm từ hoặc chạm vào từ trong bài đọc |
| F-03 | Phát âm | Dùng giọng đọc tiếng Anh của máy, vì API từ điển không có âm thanh |
| F-04 | Bộ từ | Tạo, đổi tên, xóa bộ. Thêm hoặc gỡ từ khỏi bộ |
| F-05 | Tìm và lọc | Tìm theo từ hoặc nghĩa. Lọc theo bộ, trạng thái, thiếu nghĩa, chưa có nghĩa Việt |
| F-06 | Ôn hôm nay | Danh sách từ đến hạn và từ mới trong hạn mức ngày. Xem lại các từ đã ôn trong ngày |
| F-07 | Flashcard | Xem từ, lật thẻ, tự chấm mức nhớ |
| F-08 | Gõ chữ | Xem nghĩa, gõ từ tiếng Anh, app chấm |
| F-09 | Luyện thêm | Chọn nguồn từ để luyện bất cứ lúc nào, kể cả từ chưa đến hạn |
| F-10 | Đọc đoạn văn | Đọc bài, từ đã lưu được đánh dấu, chạm từ để tra và lưu |
| F-11 | Quản lý đoạn văn | Xem thư viện có sẵn. Dán, sửa, xóa bài của mình |
| F-12 | Pomodoro | Đồng hồ tập trung và nghỉ, chạy cả khi rời app |
| F-13 | Khởi đầu | Giới thiệu ngắn, chọn số từ mới mỗi ngày, thêm bộ từ mẫu |
| F-14 | Cài đặt | Hạn mức từ mới, thời lượng Pomodoro, giao diện sáng/tối, ghi nguồn dữ liệu, chính sách riêng tư |

### 4.2. Sau bản đầu tiên

Không xây trong MVP, nhưng thiết kế không được chặn các hướng này:

- Trò chơi mới: trắc nghiệm, nối từ, nghe và chọn.
- Lưu từ bằng cách bôi đen văn bản trong ứng dụng khác.
- Nhắc ôn hằng ngày bằng thông báo.
- Màn hình thống kê: chuỗi ngày học, số từ đã thuộc, thời gian tập trung.
- Xuất và nhập dữ liệu ra file.
- Chế độ học Anh – Anh, chỉ hiện định nghĩa tiếng Anh.
- Phân bài đọc theo trình độ và chủ đề.
- Tài khoản và đồng bộ nhiều thiết bị, có thể dùng Firebase (OD-05).

## 5. Mối quan hệ giữa các chức năng

```mermaid
flowchart LR
    Dict["Tra định nghĩa F-02"]
    Read["Đọc đoạn văn F-10"]
    Vocab["Từ vựng và bộ từ F-01, F-04"]
    Prog["Tiến độ và lịch ôn"]
    Today["Ôn hôm nay F-06"]
    Extra["Luyện thêm F-09"]
    Modes["Flashcard F-07, Gõ chữ F-08"]
    Pomo["Pomodoro F-12"]

    Dict -->|điền nghĩa| Vocab
    Read -->|tra từ được chạm| Dict
    Read -->|lưu từ kèm câu gốc| Vocab
    Vocab -->|đánh dấu từ đã lưu| Read
    Vocab -->|từ mới| Prog
    Prog -->|từ đến hạn| Today
    Prog -->|trọng số ngày| Extra
    Today --> Modes
    Extra --> Modes
    Modes -->|mức nhớ| Prog
    Pomo
```

Bốn điểm chi phối toàn bộ thiết kế:

1. **Từ vựng là trung tâm.** Bài đọc và từ điển đưa từ vào. Luyện tập lấy từ ra.
2. **Tiến độ chỉ thay đổi qua luyện tập.** Đọc bài, xem chi tiết từ hay sửa nghĩa không đổi lịch ôn.
3. **Flashcard và Gõ chữ là hai giao diện của cùng một cơ chế.** Cả hai chỉ trả về một `Rating`. Trò chơi mới sau này cũng tuân theo điều này.
4. **Pomodoro đứng riêng.** Nó không đọc hay ghi dữ liệu từ vựng.

### Quyền đọc và ghi dữ liệu

| Chức năng | Từ, nghĩa | Bộ từ | Tiến độ | Đoạn văn | Phiên tập trung |
|---|---|---|---|---|---|
| Lưu từ | Ghi | Ghi | Tạo mới | – | – |
| Bộ từ | Đọc | Ghi | Đọc | – | – |
| Ôn hôm nay, Luyện thêm | Đọc | Đọc | Ghi | Đọc | – |
| Đọc đoạn văn | Đọc, ghi qua Lưu từ | Đọc | – | Ghi trạng thái đã đọc | – |
| Pomodoro | – | – | – | – | Ghi |

## 6. Mô hình dữ liệu

Đây là mô hình khái niệm, chưa phải lược đồ cơ sở dữ liệu.

```mermaid
erDiagram
    WORD ||--o{ MEANING : "có"
    WORD }o--o{ DECK : "thuộc"
    WORD ||--|| WORD_PROGRESS : "có"
    WORD ||--o{ REVIEW_LOG : "ghi lại"
    WORD ||--o{ DAILY_PRACTICE : "theo ngày"
    WORD ||--o{ WORD_CONTEXT : "gặp trong"
    PASSAGE |o--o{ WORD_CONTEXT : "chứa"
    FOCUS_SESSION
```

| Thực thể | Thuộc tính chính |
|---|---|
| `Word` | `text`, `normalizedText` (duy nhất), `ipa`, `forms`, `note`, `sourceUrl` |
| `Meaning` | `partOfSpeech`, `meaningVi`, `definitionEn`, `examples`, `isPrimary`, `order` |
| `Deck` | `name`, `description` |
| `WordProgress` | `status`, `dueDate`, `intervalDays`, `ease`, `streak`, `lapses` |
| `ReviewLog` | `mode`, `rating`, `isScheduled`, `answeredAt`, `studyDate` |
| `DailyPractice` | `studyDate`, `dailyWeight`, `lastRating`, `answerCount` |
| `Passage` | `title`, `content`, `origin` (`LIBRARY`/`USER`), `readAt` |
| `WordContext` | `sentence`, tham chiếu tới từ và đoạn văn |
| `FocusSession` | `startedAt`, `endedAt`, `plannedMinutes`, `completed` |

Để thêm đồng bộ sau này mà không phải làm lại dữ liệu, mọi thực thể do người dùng tạo có: `id` dạng UUID sinh trên máy, `createdAt`, `updatedAt`, và `deletedAt` (đánh dấu xóa thay vì xóa hẳn). **[Đề xuất]**

## 7. Quy tắc nghiệp vụ

### 7.1. Từ và bộ từ

- **BR-01. Chống trùng.** `normalizedText` là văn bản đã bỏ khoảng trắng thừa và chuyển về chữ thường. Thêm từ đã có thì mở từ cũ và cho phép bổ sung bộ hoặc nghĩa, không tạo bản thứ hai.
- **BR-02. Điều kiện để học.** **[Chốt]** Một từ học được khi nghĩa chính có nghĩa Việt **hoặc** định nghĩa Anh. Từ chưa có cả hai vẫn lưu được nhưng không vào danh sách ôn. Từ vựng có hai bộ lọc: "Thiếu nghĩa" (chưa có cả hai) và "Chưa có nghĩa Việt".
- **BR-03. Nghĩa chính.** Nghĩa đầu tiên là nghĩa chính. Xóa nghĩa chính thì nghĩa kế tiếp thay thế.
- **BR-04. Tôn trọng dữ liệu người dùng.** Kết quả tra từ không bao giờ tự ghi đè nội dung người dùng đã nhập.
- **BR-05. Bộ từ.** Một từ thuộc không, một hoặc nhiều bộ. Xóa bộ không xóa từ bên trong.
- **BR-06. Xóa từ.** Xóa từ thì từ biến mất khỏi mọi bộ và danh sách ôn. Có nút Hoàn tác ngay sau khi xóa.
- **BR-07. Sửa từ.** Sửa nghĩa, ghi chú hay bộ không đặt lại tiến độ.

### 7.2. Tra từ

Nguồn: `GET https://freedictionaryapi.com/api/v1/entries/en/{từ}?translations=true`. **[Chốt, tạm thời]**

- **BR-08. Cảnh báo thiếu nghĩa Việt. [Chốt]** Nghĩa Việt gắn với từng nghĩa, không gắn với cả từ. Nghĩa nào không có thì ghi "Chưa có nghĩa tiếng Việt" ngay tại nghĩa đó. Nếu nghĩa chính đang thiếu, hiện cảnh báo kèm ô để người dùng tự nhập, nhưng không chặn việc lưu.
- **BR-09. Chọn nghĩa.** Giữ thứ tự của từ điển, hiện 5 nghĩa đầu của mỗi loại từ và nút xem thêm (*run* có 70 nghĩa). Không tự đẩy nghĩa có tiếng Việt lên đầu, vì đó có thể là nghĩa phụ: *run* chỉ có "chảy", ứng với nghĩa "to flow".

Hành vi của API cần xử lý, kiểm tra ngày 24/12/2026:

| Hành vi | Cách xử lý |
|---|---|
| Từ không tồn tại vẫn trả mã 200, với `entries` rỗng | Coi `entries` rỗng là không tìm thấy |
| Phân biệt hoa thường: *Happy* ra tên người | Tra dạng chữ thường trước, không có mới tra dạng người dùng gõ |
| Dạng biến đổi có mục riêng, ghi "present participle and gerund of run" | Nhận ra dạng gốc từ mẫu câu này và đề xuất lưu dạng gốc |
| `forms` liệt kê các dạng của từ (*runs*, *running*) | Lưu lại để đánh dấu từ trong bài đọc |
| Không có âm thanh | Dùng giọng đọc của máy |
| Giới hạn 1.000 lượt mỗi giờ cho một IP, vượt thì trả mã 429 | Chỉ tra khi người dùng xác nhận từ, không tra theo từng phím gõ. Gặp 429 thì báo thử lại sau |

Bộ phận tra từ phải nằm sau một giao diện chung để đổi nguồn mà không ảnh hưởng phần còn lại.

### 7.3. Lịch ôn

Nguyên tắc **[Chốt]**. Các con số được duyệt làm giá trị khởi đầu và có thể chỉnh sau, nên đặt chúng ở một chỗ duy nhất trong mã nguồn.

- **BR-10. Khi nào là ôn chính thức.** Lượt trả lời là ôn chính thức nếu từ đang đến hạn ngay trước khi trả lời, dù chơi Flashcard hay Gõ chữ, từ tab nào. Mọi lượt khác là luyện thêm.
- **BR-11. Tối đa một lần mỗi ngày.** Sau lượt chính thức, `dueDate` luôn từ ngày mai trở đi. Từ đó xuất hiện lại trong ngày là luyện thêm.
- **BR-12. Tính lịch mới.** `dueDate` = hôm nay + `intervalDays`. Giá trị ban đầu: `ease` 2,5; `streak` 0; `intervalDays` 0.

| Mức nhớ | `streak` | `intervalDays` mới | `ease` mới |
|---|---|---|---|
| Quên | về 0 | 1 | giảm 0,2 (tối thiểu 1,3) |
| Mơ hồ | giữ nguyên | lớn hơn giữa 1 và `intervalDays` × 1,2 | giảm 0,15 (tối thiểu 1,3) |
| Nhớ | tăng 1 | `streak` mới = 1: 1 ngày; = 2: 3 ngày; từ 3: lớn hơn giữa `intervalDays` + 1 và `intervalDays` × `ease` cũ | tăng 0,05 (tối đa 2,5) |

Làm tròn đến số nguyên gần nhất, 0,5 làm tròn lên. Khoảng cách tối đa 365 ngày. `lapses` tăng 1 khi quên một từ không còn ở trạng thái Mới.

Ví dụ một từ luôn được nhớ: ôn lại sau 1, 3, 8, 20, 50, 125, 313 ngày.

- **BR-13. Trạng thái.** Suy ra từ tiến độ, người dùng không tự đặt:

```mermaid
stateDiagram-v2
    [*] --> NEW: Lưu từ
    NEW --> LEARNING: Lượt ôn chính thức đầu tiên
    LEARNING --> MASTERED: Khoảng cách từ 21 ngày
    MASTERED --> LEARNING: Khoảng cách dưới 21 ngày
```

- **BR-14. Hạn mức từ mới.** Danh sách Ôn hôm nay chỉ thêm tối đa 10 từ mới mỗi ngày (đổi được trong Cài đặt). Từ mới học qua Luyện thêm cũng tính vào hạn mức nhưng không bị chặn, vì người dùng chủ động chọn.
- **BR-15. Thứ tự ôn hôm nay.** Từ quá hạn lâu nhất trước, rồi tới từ mới theo thứ tự lưu. Mỗi phiên tối đa 20 từ, hết phiên thì mời học tiếp.

- **BR-16. Xem lại từ đã ôn hôm nay. [Chốt]** Thẻ "từ đã ôn hôm nay" mở hộp thoại B-03. **[Đề xuất]** các chi tiết sau:
  - Một từ được tính khi có ít nhất một lượt trả lời trong ngày học hiện tại, kể cả luyện thêm. Mỗi từ tính một lần.
  - Mức nhớ hiển thị là `DailyPractice.lastRating`. Thứ tự: Quên, Mơ hồ, Nhớ.
  - Hộp thoại chỉ để xem, không đổi lịch ôn hay trọng số ngày. Chạm một từ thì mở Chi tiết từ.
  - Chưa ôn từ nào trong ngày thì ẩn thẻ.

### 7.4. Tần suất xuất hiện trong ngày

Nguyên tắc **[Chốt]**: từ chưa đến hạn không bị lệch lịch khi luyện, nhưng kết quả nhớ hay quên quyết định từ đó xuất hiện nhiều hay ít hơn trong các lần ôn còn lại của ngày. Các con số cũng là giá trị khởi đầu, có thể chỉnh sau.

- **BR-20. Trọng số.** Mỗi từ bắt đầu ngày học với `dailyWeight` = 1. Sau **mọi** lượt trả lời, kể cả lượt chính thức:

| Mức nhớ | Trọng số | Kết quả |
|---|---|---|
| Quên | × 2 | Xuất hiện nhiều hơn |
| Mơ hồ | × 1,5 | Xuất hiện nhiều hơn một chút |
| Nhớ | × 0,5 | Xuất hiện ít hơn |

  Giới hạn từ 0,25 đến 4, nên không từ nào biến mất hẳn hoặc chiếm hết phiên.

- **BR-21. Chọn từ để luyện thêm.** Rút ngẫu nhiên, xác suất tỉ lệ với `dailyWeight`. Một từ không được chọn hai lần khi lập danh sách ban đầu.
- **BR-22. Lặp lại trong phiên.** Từ bị Quên hoặc Mơ hồ quay lại sau ít nhất 3 thẻ khác, tối đa 3 lần mỗi phiên, dừng khi trả lời Nhớ. Nếu không đủ 3 thẻ thì đặt cuối phiên.
- **BR-23. Hết ngày.** Sang ngày học mới, trọng số trở về 1. Việc luyện thêm hôm nay không để lại ảnh hưởng nào cho ngày mai.

**Ví dụ.** Từ *reluctant* có hạn ôn vào thứ Sáu. Hôm nay là thứ Ba, người dùng luyện thêm và chọn Quên. Hạn ôn vẫn là thứ Sáu. Trọng số tăng từ 1 lên 2, nên từ này dễ xuất hiện gấp đôi trong lần luyện tiếp theo của thứ Ba. Lần đó người dùng chọn Nhớ, trọng số về 1. Sáng thứ Tư mọi thứ bắt đầu lại.

### 7.5. Chấm điểm

- **BR-30. Flashcard.** Mặt trước: từ, phiên âm, nút phát âm. Mặt sau: nghĩa Việt của nghĩa chính, định nghĩa Anh, ví dụ, các nghĩa khác thu gọn. Không có nghĩa Việt thì định nghĩa Anh thế chỗ. Ba nút Quên, Mơ hồ, Nhớ chỉ hiện sau khi lật thẻ.
- **BR-31. Gõ chữ.** Hiện nghĩa Việt của nghĩa chính, không có thì hiện định nghĩa Anh, cùng loại từ và số chữ cái. Nếu định nghĩa hay ví dụ chứa chính từ đó hoặc dạng biến đổi của nó thì thay bằng "____" để không lộ đáp án. So khớp không phân biệt hoa thường và khoảng trắng thừa.

| Kết quả gõ | Mức nhớ |
|---|---|
| Đúng ngay lần đầu, không dùng gợi ý | Nhớ |
| Đúng ở lần thứ hai, hoặc có dùng gợi ý | Mơ hồ |
| Sai hai lần, hoặc bấm "Không nhớ" | Quên |

- **BR-32. Từ đồng nghĩa.** Nếu người dùng gõ một từ khác họ đã lưu có cùng nghĩa chính, app báo "Đúng nghĩa, nhưng đang cần một từ khác" và không tính là sai.
- **BR-33. Lưu ngay.** Mỗi câu trả lời được lưu tức thì. Thoát giữa chừng không mất phần đã làm.

### 7.6. Đọc

- **BR-40.** Chạm vào từ thì tra đúng dạng đang có trong bài, không thấy thì tra dạng gốc (*running* → *run*). Khi lưu, đề xuất dạng gốc và người dùng đổi được.
- **BR-41.** Lưu từ khi đọc thì lưu kèm câu chứa từ đó. Câu này hiện trong Chi tiết từ.
- **BR-42.** Từ đã lưu, gồm các dạng biến đổi nhận ra được, được đánh dấu trong bài bằng cả màu và gạch chân.
- **BR-43.** Đọc bài không đổi lịch ôn hay trọng số ngày.
- **BR-44.** **[Chốt]** Bản đầu có 1–2 bài thư viện để thử luồng, chưa phân trình độ hay chủ đề.
- **BR-45.** Bài thư viện chỉ đọc. Bài người dùng dán vào thì sửa và xóa được, tối đa 20.000 ký tự. Xóa bài không xóa từ và câu gốc đã lưu.

### 7.7. Pomodoro

- **BR-50.** Mặc định tập trung 25 phút, nghỉ ngắn 5 phút, nghỉ dài 15 phút sau 4 chặng. Đổi được trong Cài đặt, áp dụng từ chặng kế tiếp.
- **BR-51.** Hết chặng thì báo và chờ người dùng bấm bắt đầu chặng sau.
- **BR-52.** Chỉ có một đồng hồ. Đồng hồ vẫn đúng khi rời app, tắt màn hình hoặc app bị hệ thống đóng. Thời gian còn lại phải tính từ mốc kết thúc, không đếm lùi trong bộ nhớ.
- **BR-53.** Khi đồng hồ chạy hoặc tạm dừng, thanh nhỏ hiện phía trên thanh điều hướng ở cả 4 tab. Trong phiên học và khi đọc bài thì ẩn thanh này, hết chặng chỉ có thông báo, không ngắt việc đang làm.
- **BR-54.** Chỉ chặng tập trung chạy hết mới tính là hoàn thành.

## 8. Luồng nghiệp vụ

### FL-01. Lần đầu mở app

1. Giới thiệu ngắn về Wordnote.
2. Chọn số từ mới mỗi ngày: 5, 10, 15 hoặc 20. Mặc định 10.
3. Thêm bộ từ mẫu, hoặc bỏ qua.
4. Vào tab Hôm nay. Có từ mẫu thì ôn được ngay; nếu không, màn hình hướng dẫn thêm từ đầu tiên.

Không yêu cầu tài khoản, không xin quyền nào ở bước này.

### FL-02. Thêm từ

```mermaid
flowchart TD
    A["Bấm nút thêm, gõ từ"] --> B{"Từ đã có?"}
    B -->|Có| C["Mở từ cũ, cho bổ sung bộ hoặc nghĩa"]
    B -->|Chưa| D["Tra định nghĩa"]
    D --> E{"Kết quả?"}
    E -->|Nghĩa chính có tiếng Việt| F["Điền sẵn, người dùng chọn nghĩa"]
    E -->|Nghĩa chính chỉ có tiếng Anh| G["Điền định nghĩa Anh, cảnh báo thiếu nghĩa Việt"]
    E -->|Không thấy hoặc lỗi mạng| H["Nhập tay hoặc thử lại"]
    F --> I["Chọn bộ, lưu"]
    G --> I
    H --> I
    I --> J{"Có nghĩa Việt hoặc định nghĩa Anh?"}
    J -->|Có| K["Trạng thái Mới, chờ học"]
    J -->|Chưa| L["Nằm trong bộ lọc Thiếu nghĩa"]
```

Tra từ không được chặn việc lưu: nút Lưu luôn dùng được khi đã có văn bản của từ.

### FL-03. Ôn hôm nay

1. Tab Hôm nay hiện số từ đến hạn và số từ mới.
2. Bấm **Ôn ngay** để dùng Flashcard, hoặc chọn **Gõ chữ**.
3. App lập danh sách theo BR-14 và BR-15.
4. Mỗi câu trả lời được xử lý như sau:

```mermaid
flowchart TD
    A["Người dùng trả lời"] --> B["Quy ra mức nhớ"]
    B --> C{"Từ đang đến hạn?"}
    C -->|Có| D["Cập nhật lịch ôn, BR-12"]
    C -->|Không| E["Giữ nguyên lịch ôn"]
    D --> F["Cập nhật trọng số ngày, BR-20"]
    E --> F
    F --> G["Lưu nhật ký ôn"]
    G --> H{"Quên hoặc Mơ hồ?"}
    H -->|Có| I["Xếp lại vào phiên, BR-22"]
    H -->|Không| J["Từ tiếp theo hoặc kết quả"]
    I --> J
```

5. Kết quả hiện số từ theo từng mức nhớ và danh sách từ đã quên. Còn từ thì mời học tiếp, hết thì mời luyện thêm.

### FL-04. Luyện thêm

1. Vào từ tab Luyện tập, từ một bộ, từ một bài đọc hoặc từ màn hình kết quả.
2. Chọn kiểu chơi, nguồn từ (tất cả, một bộ, từ của một bài đọc) và số lượng.
3. App rút từ theo BR-21. Danh sách có thể lẫn từ đến hạn và chưa đến hạn.
4. Mỗi câu trả lời dùng đúng sơ đồ ở FL-03.

Nguồn không có từ nào học được thì nút Bắt đầu bị khóa kèm lý do, ví dụ "3 từ trong bộ này chưa có nghĩa".

### FL-05. Học từ qua đoạn văn

1. Mở bài từ thư viện, hoặc dán bài mới.
2. Từ đã lưu được đánh dấu sẵn.
3. Chạm một từ, bảng tra hiện từ dưới lên mà không rời bài.
4. Từ mới thì chọn nghĩa, chọn bộ và lưu. Từ đã có thì hiện nghĩa đã lưu và trạng thái.
5. Bấm **Đã đọc xong**. Nếu bài có từ đã lưu, app mời **Luyện các từ trong bài**, dẫn sang FL-04.

### FL-06. Pomodoro

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Focus: Bắt đầu
    Focus --> FocusPaused: Tạm dừng
    FocusPaused --> Focus: Tiếp tục
    Focus --> FocusDone: Hết giờ
    FocusDone --> Break: Bắt đầu nghỉ
    FocusDone --> Focus: Bỏ qua nghỉ
    Break --> BreakDone: Hết giờ
    Break --> Focus: Bỏ qua nghỉ
    BreakDone --> Focus: Chặng tiếp theo
    Focus --> Idle: Dừng
    FocusPaused --> Idle: Dừng
    FocusDone --> Idle: Kết thúc
    Break --> Idle: Dừng
    BreakDone --> Idle: Kết thúc
```

Lần đầu bấm Bắt đầu, app giải thích rồi mới xin quyền thông báo. Bị từ chối thì đồng hồ vẫn chạy, chỉ không báo được khi app ở nền, và màn hình nói rõ điều đó.

### FL-07. Quản lý bộ từ

1. Tạo bộ với tên, hoặc cài thêm bộ từ mẫu.
2. Thêm từ: tạo từ mới trong bộ, hoặc chọn từ đã có.
3. Xóa bộ: hộp thoại nói rõ "Từ trong bộ vẫn được giữ lại".

Cài bộ mẫu sẽ chép từ vào kho của người dùng ở trạng thái Mới. Từ đã có thì chỉ gắn thêm bộ, giữ nguyên nghĩa và tiến độ.

## 9. Màn hình và điều hướng

### 9.1. Sơ đồ điều hướng

```mermaid
flowchart TD
    ON["S-01 Khởi đầu"] --> T1
    subgraph Tabs["4 tab chính"]
        T1["S-02 Hôm nay"]
        T2["S-03 Từ vựng"]
        T3["S-08 Luyện tập"]
        T4["S-12 Đọc"]
    end
    T1 --> POMO["S-15 Pomodoro"]
    T1 --> SET["S-16 Cài đặt"]
    T1 --> FC["S-09 Flashcard"]
    T1 --> TY["S-10 Gõ chữ"]
    T1 --> ADD["S-06 Thêm, sửa từ"]
    T1 --> RV["B-03 Từ đã ôn hôm nay"]
    RV --> WD
    T2 --> ADD
    T2 --> WD["S-05 Chi tiết từ"]
    T2 --> DK["S-04 Chi tiết bộ"]
    T2 --> SMP["S-07 Bộ từ mẫu"]
    DK --> WD
    DK --> ADD
    WD --> ADD
    DK --> PS["B-01 Thiết lập luyện tập"]
    T3 --> PS
    PS --> FC
    PS --> TY
    FC --> RES["S-11 Kết quả"]
    TY --> RES
    T4 --> RD["S-13 Trình đọc"]
    T4 --> PE["S-14 Thêm, sửa bài"]
    RD --> LK["B-02 Bảng tra từ"]
    LK --> WD
    RD --> PS
```

### 9.2. Danh sách màn hình

| Mã | Màn hình | Nội dung chính | Hành động chính |
|---|---|---|---|
| S-01 | Khởi đầu | Giới thiệu, hạn mức từ mới, bộ mẫu | Bắt đầu học |
| S-02 | Hôm nay | Thẻ ôn tập, thẻ từ đã ôn hôm nay, thẻ Pomodoro | Ôn ngay |
| S-03 | Từ vựng | Hai phần Từ và Bộ từ, tìm kiếm, bộ lọc | Thêm từ |
| S-04 | Chi tiết bộ | Danh sách từ, số từ theo trạng thái | Luyện bộ này |
| S-05 | Chi tiết từ | Các nghĩa, phát âm, câu đã gặp, bộ, lịch ôn kế tiếp | Sửa |
| S-06 | Thêm, sửa từ | Ô nhập từ, kết quả tra, các nghĩa, bộ, ghi chú | Lưu |
| S-07 | Bộ từ mẫu | Bộ mẫu, số từ, xem trước | Thêm vào kho |
| S-08 | Luyện tập | Hai kiểu chơi, bộ luyện gần đây | Chọn kiểu chơi |
| S-09 | Flashcard | Thẻ, tiến trình phiên | Lật, chấm mức nhớ |
| S-10 | Gõ chữ | Nghĩa, ô nhập, gợi ý, tiến trình phiên | Kiểm tra |
| S-11 | Kết quả | Số từ theo mức nhớ, từ đã quên | Học tiếp hoặc xong |
| S-12 | Đọc | Hai phần Thư viện và Của tôi | Mở bài |
| S-13 | Trình đọc | Bài đọc, từ được đánh dấu, cỡ chữ | Chạm từ để tra |
| S-14 | Thêm, sửa bài | Tiêu đề, nội dung | Lưu |
| S-15 | Pomodoro | Đồng hồ, chặng hiện tại, số chặng hôm nay | Bắt đầu, tạm dừng |
| S-16 | Cài đặt | Học tập, Pomodoro, giao diện, thông tin và ghi nguồn | – |
| B-01 | Thiết lập luyện tập (bảng dưới) | Kiểu chơi, nguồn từ, số lượng | Bắt đầu |
| B-02 | Bảng tra từ (bảng dưới) | Phiên âm, nghĩa, cảnh báo thiếu nghĩa Việt, trạng thái, chọn bộ | Lưu từ |
| B-03 | Từ đã ôn hôm nay (hộp thoại) | Các từ đã ôn trong ngày, nghĩa, mức nhớ (BR-16) | Đóng |

### 9.3. Quy tắc điều hướng

- **Tab khởi đầu** là Hôm nay. Mỗi tab giữ ngăn xếp và vị trí cuộn riêng. Chạm lại tab đang mở thì về gốc của tab.
- **Nút Back** ở gốc của tab khác thì về Hôm nay, ở Hôm nay thì thoát app.
- **Thanh điều hướng** hiện ở 4 tab, Chi tiết bộ, Chi tiết từ và Bộ từ mẫu. Ẩn ở các màn hình còn lại vì chúng cần tập trung hoặc toàn màn hình.
- **Nút thêm từ (+)** có ở Hôm nay, Từ vựng và Chi tiết bộ. Mở từ Chi tiết bộ thì bộ đó được chọn sẵn. Ở tab Đọc, nút này là thêm bài.
- **Cài đặt** mở từ biểu tượng trên thanh đầu của Hôm nay.
- **Phiên học**: màn hình Kết quả thay thế phiên học, nên Back từ Kết quả về nơi đã bắt đầu chứ không quay lại câu hỏi. Thoát giữa phiên không cần xác nhận vì mọi câu trả lời đã được lưu.
- **Thêm, sửa từ và bài**: Back khi có thay đổi chưa lưu thì hỏi xác nhận.
- **Thông báo Pomodoro** mở S-15, Back từ đó về Hôm nay.

### 9.4. Trạng thái đặc biệt

| Màn hình | Tình huống | Hiển thị |
|---|---|---|
| Hôm nay | Chưa có từ nào | Mời thêm từ đầu tiên hoặc chọn bộ mẫu |
| Hôm nay | Đã ôn xong | Báo hoàn thành, mời luyện thêm, cho biết ngày ôn kế tiếp |
| Từ vựng | Không có kết quả tìm | Mời thêm chính từ vừa gõ |
| Thêm từ, Bảng tra từ | Đang tra | Báo đang tra, vẫn nhập tay và lưu được |
| Thêm từ, Bảng tra từ | Mất mạng | Báo rõ, cho nhập tay và thử lại |
| Thêm từ, Bảng tra từ | Nghĩa chính không có tiếng Việt | Cảnh báo, hiện định nghĩa Anh, ô nhập nghĩa Việt không bắt buộc |
| Đọc, phần Của tôi | Chưa có bài | Mời dán bài đầu tiên |

## 10. Yêu cầu chung

- **Ngoại tuyến.** Mọi chức năng chạy được khi không có mạng, trừ tra từ. Từ đã lưu thì xem và ôn được không cần mạng.
- **Riêng tư.** Khi tra từ online, app chỉ gửi đúng từ cần tra. Đoạn văn, ghi chú và tiến độ không rời khỏi máy. Màn hình Cài đặt có chính sách riêng tư.
- **Ghi nguồn.** Chi tiết từ và Bảng tra từ có liên kết tới trang Wiktionary gốc (`sourceUrl`). Cài đặt và trang Google Play ghi nguồn FreeDictionaryAPI.com và giấy phép CC BY-SA 4.0.
- **Quyền.** Chỉ xin quyền thông báo, vào lúc bắt đầu Pomodoro lần đầu.
- **Đổi máy.** Bật sao lưu tự động của Android để giảm nguy cơ mất dữ liệu khi chưa có đồng bộ.
- **Trợ năng.** Vùng chạm tối thiểu 48dp, hỗ trợ TalkBack và cỡ chữ lớn, không truyền đạt thông tin chỉ bằng màu.
- **Ngôn ngữ giao diện.** Tiếng Việt. Mọi chuỗi đặt trong tài nguyên để dịch được sau này.

## 11. Các việc OD

| Mã | Nội dung | Trạng thái |
|---|---|---|
| OD-01 | Nguồn định nghĩa | **[Chốt, tạm thời]** FreeDictionaryAPI.com, có cảnh báo khi thiếu nghĩa Việt |
| OD-02 | Nội dung thư viện | **[Chốt]** 1–2 bài mẫu, chưa phân trình độ. **[Đề xuất]** Tương tự, 1 bộ từ mẫu khoảng 20 từ có sẵn nghĩa Việt. Tất cả tự viết |
| OD-03 | Các con số của lịch ôn và trọng số | **[Chốt]** Dùng giá trị hiện tại, chỉnh sau khi dùng thử |
| OD-04 | Công nghệ | **[Chốt]** Chủ dự án tự cấu hình trong Android Studio. Agent làm theo cấu hình Gradle có sẵn, không tự đổi phiên bản. Thư viện thêm vào: Room, Hilt, Navigation Compose, Retrofit. Chi tiết ở [architecture.md](architecture.md) |
| OD-05 | Tài khoản và đồng bộ | **[Mở]** Tính sau khi hoàn thành app, có thể dùng Firebase. Không thêm Firebase vào MVP |
| OD-06 | Từ chỉ có định nghĩa Anh có được đưa vào ôn không? | **[Chốt]** Có, xem BR-02. Thẻ hiện định nghĩa Anh thay cho nghĩa Việt |
| OD-07 | FreeDictionaryAPI.com có cho phép dùng trong app phát hành công khai không? | **[Mở]** Trang của họ không nói rõ về dùng thương mại. Cần hỏi họ trước khi phát hành |

### Lưu ý về OD-01

Thử với 20 từ thông dụng ngày 24/12/2026, chỉ 11 từ có ít nhất một nghĩa Việt, và nghĩa đó không phải lúc nào cũng là nghĩa phổ biến nhất. Vì vậy cảnh báo sẽ xuất hiện thường xuyên, không phải trường hợp hiếm.

Nếu sau này cần thêm nghĩa Việt, phương án đã khảo sát là đóng gói dữ liệu từ [bản trích vi.wiktionary của Kaikki](https://kaikki.org/viwiktionary/rawdata.html). vi.wiktionary có mục từ cho cả 20 từ thử. Phải kiểm tra giấy phép dữ liệu trước khi dùng.

## 12. Thứ tự xây dựng

Mỗi bước cho ra một phần dùng được và chỉ phụ thuộc các bước trước. Tiến độ và danh sách việc nằm ở [roadmap.md](roadmap.md).

| Bước | Nội dung | Hoàn thành khi |
|---|---|---|
| 1 | Khung 4 tab trên dự án Android Studio có sẵn (OD-04), F-01, F-04, F-05, nhập nghĩa bằng tay | Lưu, tìm, sửa, xóa từ và bộ khi không có mạng |
| 2 | Lịch ôn, F-06, F-07, F-08, F-09 | Mọi quy tắc BR-10 đến BR-33 có kiểm thử tự động |
| 3 | F-02, F-03 | Thêm một từ thông dụng không cần gõ định nghĩa, và có cảnh báo khi thiếu nghĩa Việt |
| 4 | F-10, F-11 | Đi trọn FL-05 với bài dán vào và 1–2 bài mẫu |
| 5 | F-12 | Đồng hồ đúng giờ khi tắt màn hình và khi app bị đóng |
| 6 | F-13, F-14, chuẩn bị phát hành | Đủ trạng thái ở mục 9.4, ghi nguồn và chính sách riêng tư. Cần OD-07 |

Bước 5 độc lập, có thể làm song song với bất kỳ bước nào sau bước 1.

### Trường hợp kiểm thử bắt buộc cho lịch ôn

1. Từ đến hạn, Gõ chữ đúng ngay: `dueDate` lùi về sau và `dailyWeight` = 0,5.
2. Từ chưa đến hạn, chọn Quên: `dueDate`, `intervalDays`, `ease` không đổi và `dailyWeight` = 2.
3. Từ đến hạn được trả lời hai lần trong ngày: chỉ lần đầu đổi lịch.
4. Từ thuộc hai bộ, ôn ở bộ này: bộ kia thấy cùng tiến độ.
5. Trả lời lúc 01:00: tính vào ngày học hôm trước.
6. Sang ngày học mới: mọi `dailyWeight` về 1, `dueDate` giữ nguyên.
7. Từ không có cả nghĩa Việt lẫn định nghĩa Anh: không xuất hiện trong bất kỳ phiên nào.
8. Từ chỉ có định nghĩa Anh: ôn được, và Gõ chữ không để lộ đáp án trong định nghĩa.

### Trường hợp kiểm thử bắt buộc cho tra từ

1. API trả `entries` rỗng: báo không tìm thấy, vẫn lưu được từ.
2. Gõ *Happy*: ra tính từ *happy*, không ra tên người.
3. Từ không có nghĩa Việt: hiện cảnh báo và vẫn lưu được.
4. Mất mạng hoặc mã 429: nội dung người dùng đã nhập còn nguyên.
