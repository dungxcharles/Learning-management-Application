# FE-PL-04 — Khối nền toàn app, bỏ mô tả lớp, tab Stream

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) · **Đầu ra:** mọi trang app nằm trong một khối khác màu nền; trang lớp có tab Stream; không còn dòng mô tả khóa học.

## Hiện trạng

- `ClassDetailPage.jsx` render: `PageHeader` (tên lớp) → một `content-card` "info" chứa `cls.description || 'Welcome to the class workspace.'` và Join Code (Teacher) → `TabStrip` → `Routes`. Tab hiện có: Documents, Quizzes, Assignments, Members, Progress. Route rỗng và `*` chuyển về `documents`.
- Bảng tài liệu nằm trong `.table-card` (khối trắng trên nền xám). Người dùng thích hiệu ứng này và muốn **áp dụng cho cả khối từ tên khóa học đến hết nội dung**, và cho toàn app.
- `ClassListPage.jsx` dòng phụ của mỗi lớp có fallback `c.description || 'Enrolled'`.
- Chuỗi mô tả cần biến mất khỏi giao diện: `"Foundational concepts of algorithms, data structures, and computer architecture."` (seed của lớp `cls-a` trong `mock/db.js`).
- Mock **không có** `publishedAt` cho quiz/assignment (chỉ có `deadline`); document có `uploadedAt`; submission có `submittedAt`/`gradedAt`; member có `joinedAt`.

## Yêu cầu

### A. Khối `page-panel` (FE-D-13) — toàn app

1. Tạo `src/components/PagePanel.jsx` + class `.page-panel` trong `app.css`: nền `--color-bg`, viền 1px `--color-border`, bo `--radius-lg`, padding `--space-6`, nền trang phía sau là `--color-surface`. Kiểm `body`/`.app-content-wrapper` đang có nền gì và đặt nền xám ở đúng chỗ.
2. Bọc **từng trang trong Layout** bằng một `PagePanel`: `ClassListPage`, `ClassDetailPage` (từ `PageHeader` tên lớp xuống hết nội dung tab), `ProfilePage`, và các trang tổng hợp ở [FE-PL-09](fe-pl-09-sidebar-aggregate.md). Quiz làm bài/kết quả, assignment, chấm bài nằm trong tab nên đã nằm trong panel của `ClassDetailPage`.
3. Không bọc: Welcome, Login, Register, 403, 404, demo-states, modal.
4. **Tránh hộp trong hộp:** trong `.page-panel`, `.table-card` bỏ viền/bóng/nền (bảng phẳng, chỉ có đường kẻ hàng); `.content-card` giữ viền nhưng bỏ bóng. Thẻ lặp (hàng lớp, thẻ thống kê, thẻ câu hỏi) được giữ hộp riêng. Sửa trong CSS, không sửa từng trang.
5. ≤ 768px: panel giảm padding còn `--space-4`.

### B. Bỏ mô tả khóa học

1. `ClassDetailPage`: xóa hoàn toàn thẻ info. Join Code (Teacher) chuyển thành một chip nhỏ nằm ở hàng actions của `PageHeader` (cạnh Edit/Delete) hoặc ngay dưới tiêu đề; Student không có gì thay thế, không để hàng trống.
2. `ClassListPage`: bỏ fallback `c.description || 'Enrolled'`; dòng phụ chỉ còn thông tin có thật (Teacher: số học sinh nếu có sẵn; Student: `Teacher: <tên>`); nếu không có gì thì không render dòng phụ.
3. Trường `description` **vẫn lưu** và vẫn nhập được trong modal Create/Edit class (Spec CL-01). Chỉ không hiển thị ra danh sách/chi tiết.
4. Không xóa chuỗi mô tả khỏi `mock/db.js`.

### C. Tab Stream (FE-D-11)

1. `ClassDetailPage`: thêm tab đầu **Stream** (id `stream`, slot `nav-stream` mới, placeholder). Thứ tự: Stream, Documents, Quizzes, Assignments, Members, Progress. Route rỗng và `*` → `stream` (M2).
2. Nội dung: dòng thời gian dọc, mới nhất trên cùng, **gom theo ngày** (tiêu đề ngày: "Today", "Yesterday", rồi ngày đầy đủ), như Microsoft Teams. Mỗi mục là một hàng phẳng (không hộp lớn): nhãn loại bằng **chữ** (`Document`, `Quiz`, `Assignment` — pill chữ, vì icon ba loại này đang giống nhau, xem BL-01), tiêu đề, người gửi (tên Teacher), giờ đăng; quiz/assignment thêm "Due <deadline>"; document thêm tên file. Bấm mục → điều hướng tới tab tương ứng của lớp (nếu tab con hỗ trợ mở thẳng mục thì mở mục).
3. Chỉ hiện mục đã gửi: Document, Quiz `PUBLISHED`, Assignment `PUBLISHED`. Draft không hiện (cả Teacher). Cả hai vai trò thấy cùng một dòng thời gian.
4. Empty state "No posts yet." + slot `empty-stream` (placeholder, 160×160).
5. Service mới `src/services/streamService.js` → `getClassStream(classId)` trả mảng `{ id, type: 'document'|'quiz'|'assignment', title, authorName, postedAt, dueAt?, fileName?, classId, targetPath }` sắp theo `postedAt` giảm dần. Giữ độ trễ mock 300–700ms như service khác. Service này sẽ được [FE-PL-09](fe-pl-09-sidebar-aggregate.md) và [FE-PL-10](fe-pl-10-notifications.md) tái dùng, nên viết phần dựng sự kiện thành hàm export riêng (`buildClassEvents(db, classId)`) thay vì nhét trong component.
6. **Thêm `publishedAt` vào mock** (được phép ở case này): seed `publishedAt` cho quiz/assignment `PUBLISHED` trong `mock/db.js` (mốc thật sự trước `deadline`, rải nhiều ngày để dòng thời gian có nhiều mục), và để `publishQuiz`/`publishAssignment` ghi `publishedAt = now`. Document dùng `uploadedAt`. Chỉ thêm trường, không đổi gì khác.
7. Chữ trong `strings.js`: `classes.tabs.stream` ("Stream"), `stream.empty`, `stream.today`, `stream.yesterday`, `stream.due`, `stream.postedBy`, nhãn loại.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-04.01` | `PagePanel` + CSS + bọc các trang hiện có | Mọi trang app có khối trắng trên nền xám, không hộp lồng hộp. |
| `FE-PL-04.02` | Bỏ thẻ info, chuyển Join Code, bỏ fallback mô tả ở danh sách lớp | Không còn chữ "Foundational concepts…" ở bất kỳ màn nào. |
| `FE-PL-04.03` | `publishedAt` ở mock + `streamService` | `getClassStream('cls-a')` trả ≥ 5 mục đúng thứ tự. |
| `FE-PL-04.04` | Tab Stream + gom ngày + điều hướng + empty state | Tab Stream đứng đầu, mở lớp vào Stream. |

## Không làm

Không đăng bài/bình luận (FE-D-11), không sửa giá trị tokens, không làm trang tổng hợp (case 09), không làm chuông (case 10).

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-04-01 | Duyệt Classes, một lớp, Profile | Mỗi trang là một khối trắng trên nền xám; bảng không có viền hộp thứ hai |
| TC-FE-PL-04-02 | `git grep -n "Foundational concepts" frontend/src` | Chỉ còn trong `mock/db.js` |
| TC-FE-PL-04-03 | Mở `cls-a` bằng Teacher và Student | Không có thẻ mô tả; Teacher thấy Join Code, Student không có khoảng trống thừa |
| TC-FE-PL-04-04 | Mở lớp từ danh sách | Vào tab Stream, tab đầu tiên |
| TC-FE-PL-04-05 | Stream `cls-a` | Gom theo ngày, mới nhất trên; chỉ Document, Quiz/Assignment Published; không có Draft |
| TC-FE-PL-04-06 | Teacher publish một quiz Draft rồi xem Stream | Mục mới nằm trên cùng, "Today" |
| TC-FE-PL-04-07 | Bấm một mục Stream | Sang đúng tab của lớp |
| TC-FE-PL-04-08 | 768px | Panel giảm padding, không cuộn ngang |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:28, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Tạo `src/components/PagePanel.jsx` và class `.page-panel` trong `app.css` (nền `--color-bg`, viền `--color-border`, bo `--radius-lg`, padding `--space-6`, loại bỏ bóng/viền lặp trong `.table-card`). Bọc `ClassListPage`, `ClassDetailPage`, `ProfilePage`.
  - Xóa hoàn toàn khối thẻ info mô tả trong `ClassDetailPage`. Chuyển Join Code (Teacher) thành chip gọn gàng trong hàng actions của `PageHeader`.
  - Bỏ fallback `c.description || 'Enrolled'` trong `ClassListPage`. Subtitle chỉ hiển thị số học sinh (Teacher) hoặc `Teacher: <tên>` (Student).
  - Thêm trường `publishedAt` vào mock data `quizzes` và `assignments`; cập nhật `quizService.publishQuiz` và `assignmentService.publishAssignment` ghi `publishedAt`.
  - Tạo `src/services/streamService.js` xuất `buildClassEvents` và `getClassStream(classId)` trả dòng thời gian giảm dần của tài liệu, quiz và assignment đã publish.
  - Tạo `src/components/class/StreamTab.jsx` gom bài đăng theo ngày (Today, Yesterday, Date), nhãn loại bằng pill chữ (Document/Quiz/Assignment), hiển thị người đăng, giờ đăng, deadline, tên file và link chuyển tab; hỗ trợ EmptyState.
  - Cập nhật thứ tự tab trong `ClassDetailPage`: Stream đứng đầu, route mặc định và fallback chuyển về `stream`.
  - Cập nhật chuỗi tiếng Anh vào `strings.js`, cập nhật `INDEX.md`.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/PagePanel.jsx` — PagePanel — khối nền trắng bao nội dung trang.
  - `src/styles/app.css` — CSS `.page-panel` và tránh hộp trong hộp.
  - `src/services/streamService.js` — streamService, buildClassEvents — dòng sự kiện lớp.
  - `src/components/class/StreamTab.jsx` — StreamTab — tab dòng thời gian chỉ đọc gom theo ngày.
  - `src/pages/ClassDetailPage.jsx` — ClassDetailPage — dùng PagePanel, xóa info card, đưa Join Code lên header, tab Stream đứng đầu.
  - `src/pages/ClassListPage.jsx` — ClassListPage — dùng PagePanel, bỏ fallback description, link tới Stream.
  - `src/pages/ProfilePage.jsx` — ProfilePage — dùng PagePanel.
  - `src/services/quizService.js` — ghi publishedAt khi publish.
  - `src/services/assignmentService.js` — ghi publishedAt khi publish.
  - `src/mock/db.js` — thêm publishedAt cho seed Published items.
  - `src/constants/strings.js` — thêm chuỗi cho Stream.
  - `INDEX.md` — đánh dấu PagePanel, StreamTab, streamService, publishedAt Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Join Code của Teacher đặt trong PageHeader.actions cạnh nút Edit/Delete để tiện thao tác và không chiếm thêm diện tích.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): `nav-stream` (20x20), `empty-stream` (160x160) — đang dùng placeholder.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): `fe-pl-05` (Documents) và `fe-pl-06` (Attachment) sẽ làm tiếp theo.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-04-01..08 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra trên trình duyệt `http://localhost:5173/classes/cls-a`.
