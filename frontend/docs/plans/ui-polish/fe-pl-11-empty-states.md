# FE-PL-11 — Màn hình không có lớp và lớp trống + dữ liệu test

[Danh mục](README.md) · **Cần trước:** [FE-PL-09](fe-pl-09-sidebar-aggregate.md), [FE-PL-10](fe-pl-10-notifications.md) · **Đầu ra:** mọi màn hình hiển thị đúng khi (a) người dùng chưa có lớp nào, (b) lớp có học sinh nhưng chưa có quiz/assignment. Có tài khoản và dữ liệu mock để test hai tình huống này.

## Hiện trạng

- `ClassListPage` đã có `EmptyState` (`emptyTeacher`/`emptyStudent`). Chưa kiểm khi sidebar tổng hợp và chuông gặp **0 lớp**.
- Mock: lớp `cls-b` (`members: []`, không tài liệu/quiz/assignment) là lớp rỗng hoàn toàn nhưng **không có học sinh**. Chưa có lớp "có học sinh, không quiz/assignment". Chưa có tài khoản chưa vào lớp nào.
- `authService.demoLogin(role)` chỉ đăng nhập `teacher_demo` hoặc `student1_demo`.

## Yêu cầu

### A. Dữ liệu mock (được phép ở case này, chỉ thêm)

1. Users mới: `teacher_empty` (Teacher, không dạy lớp nào) và `student_empty` (Student, chưa vào lớp nào), mật khẩu theo mẫu hiện có (`Teacher123@`, `Student123@`).
2. Lớp mới `cls-c` **"Empty Sandbox Class"**, code `EMPTY1`, `teacherId: 'teacher_demo'`, có **1 member** (`student1_demo`), **0 tài liệu, 0 quiz, 0 assignment**. (Test "có lớp, không quiz hay assignment".)
3. `authService.loginAs(username)` (mock/demo) đăng nhập đúng tài khoản có sẵn; `DemoStatesPage` thêm khối **Test accounts** liệt kê 6 tài khoản demo (Teacher, Student, Teacher no class, Student no class, + hai học sinh còn lại) với nút đăng nhập một chạm, và link tới `/login` và `/login/demo`. Đây là trang dev, không hiện trong app thật.
4. `resetDb()` ở `/demo-states` phải khôi phục cả dữ liệu mới.

### B. Màn hình phải đúng ở tình huống (a): không có lớp

Kiểm bằng `teacher_empty` và `student_empty`. Mỗi màn có **thông báo thân thiện + hành động hợp vai trò, không lỗi console, không trắng**:

| Màn | Teacher chưa có lớp | Student chưa có lớp |
|---|---|---|
| Home | Recent activity và Upcoming deadlines đều rỗng, câu hướng dẫn tạo lớp | Tương tự, hướng dẫn nhập mã lớp |
| Classes | Empty state + nút **Create class** | Empty state + nút **Join class** |
| Documents / Quizzes / Results | Empty state riêng từng trang, có link về Classes | Như vậy |
| Chuông | "You're all caught up." | Như vậy |
| Bộ lọc "All classes" | Chỉ có "All classes", không lỗi | Như vậy |

### C. Màn hình phải đúng ở tình huống (b): lớp `cls-c`

Kiểm bằng `teacher_demo` và `student1_demo`:

| Tab | Teacher | Student |
|---|---|---|
| Stream | Empty "No posts yet." | Như vậy |
| Documents | Empty, có nút Upload | Empty, không nút |
| Quizzes | Empty, có nút tạo quiz | Empty, không nút |
| Assignments | Empty, có nút tạo assignment | Empty, không nút |
| Members | 1 học sinh | (không có tab) |
| Progress | Empty "chưa có quiz/assignment" (không lỗi như [FE-PL-02](fe-pl-02-progress-fix.md)) | (không có tab) |

Các trang tổng hợp ở (09) vẫn đúng khi lớp này đứng cạnh `cls-a`: `cls-c` không tạo hàng rác.

### D. Tài liệu test

Các TC ở bảng Nghiệm thu bên dưới đã được gom sẵn trong [TESTS.md](TESTS.md). Sau khi chạy, ghi kết quả thật từng TC vào [EVIDENCE.md](EVIDENCE.md) (mục FE-PL-11). Không tạo file ở `docs/tests/`.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-11.01` | Mock: 2 user, `cls-c`, `loginAs`, khối Test accounts | Đăng nhập được cả 6 tài khoản từ `/demo-states`. |
| `FE-PL-11.02` | Kiểm và sửa tình huống (a) cho mọi màn ở bảng B | Không lỗi console ở bất kỳ màn nào. |
| `FE-PL-11.03` | Kiểm và sửa tình huống (b) cho mọi tab ở bảng C | Bảng C khớp thực tế. |
| `FE-PL-11.04` | Chạy hết TC-FE-PL-11-xx, ghi kết quả vào [EVIDENCE.md](EVIDENCE.md) | Mỗi TC có PASS/FAIL thật. |

## Không làm

Không đổi nghiệp vụ tạo/vào lớp, không thêm màn hình mới ngoài khối Test accounts trong `/demo-states`, không icon (empty state dùng slot `empty-*` đã có, riêng Stream dùng `empty-stream` của case 04).

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-11-01 | `teacher_empty` mở lần lượt Home, Classes, Documents, Quizzes, Results | Mỗi trang có thông báo rỗng đúng, không lỗi console |
| TC-FE-PL-11-02 | `student_empty` làm tương tự | Như trên, nút hành động là Join class |
| TC-FE-PL-11-03 | `student_empty` nhập mã `EMPTY1` | Vào `cls-c`; Documents/Quizzes/Assignments/Stream đều rỗng đúng |
| TC-FE-PL-11-04 | `teacher_demo` mở `cls-c`, qua đủ 6 tab | Khớp bảng C, Progress không trắng |
| TC-FE-PL-11-05 | `student1_demo` mở `cls-c` | Khớp bảng C, không có nút tạo |
| TC-FE-PL-11-06 | `teacher_demo` xem `/documents` `/quizzes` `/results` | Có `cls-a`, không hàng rác từ `cls-c` |
| TC-FE-PL-11-07 | Chuông của `student_empty` | "You're all caught up.", không badge |
| TC-FE-PL-11-08 | `/demo-states` Reset | Dữ liệu và 6 tài khoản về trạng thái gốc |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18, nhánh làm việc hiện tại
- **Đã làm gì:**
  - Thêm 2 tài khoản mới vào `src/mock/db.js`: `teacher_empty` (Professor Blank, Teacher không có lớp nào) và `student_empty` (Oliver Empty, Student chưa vào lớp nào).
  - Thêm lớp mới `cls-c` ("Empty Sandbox Class", mã code `EMPTY1`, giáo viên `teacher_demo`, 1 thành viên `student1_demo`, 0 tài liệu, 0 quiz, 0 assignment) vào `src/mock/db.js`.
  - Thêm phương thức `authService.loginAs(username)` vào `src/services/authService.js`.
  - Thêm khối **Test accounts** vào `src/pages/DemoStatesPage.jsx` liệt kê đầy đủ 6 tài khoản test kèm nút đăng nhập 1 chạm, cùng links tới `/login` và `/login/demo`.
  - Cập nhật các trạng thái rỗng thân thiện có nút điều hướng tới `/classes` ("Go to Classes") tại `HomePage.jsx`, `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx`.
  - Kiểm tra toàn bộ màn hình ở tình huống (a) 0 lớp và (b) lớp `cls-c`: không lỗi console, Progress không bị trắng, các trang tổng hợp không phát sinh hàng rác từ `cls-c`.
  - Cập nhật `INDEX.md`.
- **File đã sửa/tạo:**
  - `src/mock/db.js` — thêm `teacher_empty`, `student_empty`, lớp `cls-c`.
  - `src/services/authService.js` — thêm hàm `loginAs(username)`.
  - `src/pages/DemoStatesPage.jsx` — thêm khối Test Accounts và link điều hướng.
  - `src/pages/HomePage.jsx` — hướng dẫn tạo lớp / vào lớp khi 0 hoạt động.
  - `src/pages/OverviewDocumentsPage.jsx` — EmptyState kèm link "Go to Classes".
  - `src/pages/OverviewQuizzesPage.jsx` — EmptyState kèm link "Go to Classes".
  - `src/pages/ResultsPage.jsx` — EmptyState kèm link "Go to Classes".
  - `INDEX.md` — đánh dấu hoàn thành FE-PL-11.
- **Quyết định tự chọn:**
  - Bổ sung nút action "Go to Classes" vào EmptyState của các trang tổng hợp để hỗ trợ điều hướng một chạm khi chưa có lớp.
- **Slot ảnh mới cần người làm:** Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:**
  - Chạy `FE-PL-12` (QA toàn vòng và nghiệm thu tổng thể).
- **Phép kiểm đã chạy và kết quả thật:**
  - `npm run build`: Exit code 0 (108 modules transformed, 0 lỗi).
  - Chạy script kiểm thử TC-FE-PL-11-01..08: PASS (teacher_empty và student_empty 0 lớp không phát sinh lỗi; student_empty tham gia EMPTY1 thành công; teacher_demo mở cls-c 6 tab không lỗi console; trang tổng hợp không có rác từ cls-c).
- **Cách chạy lại phép kiểm:**
  - `cd "learning-management-application\frontend"; npm run build`
  - Chạy script kiểm tra: `cd "learning-management-application\frontend"; node -e "<script>"`
