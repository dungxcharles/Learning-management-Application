# HANDOFF — nhật ký bàn giao giữa các agent (UI Polish)

Mới nhất ở TRÊN CÙNG. Agent vừa xong việc thêm một mục lên đầu theo mẫu. Agent mới đọc mục trên cùng trước, rồi mở mục Bàn giao của case liên quan.

File này kiêm vai trò `CURRENT.md` của vòng UI Polish (không ghi `CURRENT.md` ở gốc repo, xem FE-D-17). Khi **bắt đầu** một case, thêm ngay một mục trạng thái "Đang làm" kèm danh sách file đang sửa; khi xong thì sửa chính mục đó thành kết quả cuối.

## Mẫu một mục

```text
### [YYYY-MM-DD HH:mm] FE-PL-xx — <tên case> — <PASS | FAIL | Chưa chạy | Dừng giữa chừng>
Nhánh / người giao:
Đang sửa file: (chỉ khi Đang làm / Dừng giữa chừng — để agent khác tránh đạp lên)
Next action: (một việc cụ thể kế tiếp, hoặc điều kiện đang chờ)
Đã làm: (5–10 dòng, nói bằng hành vi nhìn thấy được)
File chính đụng tới: (path + export)
Quyết định tự chọn (nếu có):
Slot ảnh mới cần người làm: (id, kích thước)
Còn nợ / chặn: 
Agent kế tiếp cần biết: (bẫy, phụ thuộc, thứ không được đụng)
Phép kiểm + kết quả: link tới mục tương ứng trong EVIDENCE.md
Chi tiết: link tới mục Bàn giao trong file case
git status ngoài frontend/: (phải là "không có")
```

---

### [2026-11-18 14:45] FE-PL-12 — Chạy thử xuyên suốt, nghiệm thu, chốt vòng — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Hoàn thành 100% vòng UI Polish. Sẵn sàng bàn giao cho người dùng / người phụ trách.
Đã làm:
- Nghiệm thu toàn diện 13/13 case (FE-PL-00 đến FE-PL-12). Toàn bộ 15 yêu cầu người dùng nêu đã được đáp ứng đầy đủ và chuẩn xác.
- Cập nhật và đối chiếu `TESTS.md`: 100% test cases (TC-FE-PL-01-01 đến TC-FE-PL-11-08) đều PASS.
- Kiểm tra tĩnh toàn diện:
  - `npm run build`: pass với 0 lỗi (108 modules).
  - Hex colors ngoài `tokens.css`: 0 vi phạm (đã chuyển sang token).
  - Màu tím: 0 vi phạm (zero purple).
  - Emoji / icon thô: 0 vi phạm (100% qua `AssetImage` + manifest).
  - Tiếng Việt trong mã nguồn: 0 vi phạm ngoài comment tài liệu (chuỗi hiển thị 100% tiếng Anh trong `strings.js`).
  - `git diff tokens.css`: không thay đổi bất kỳ giá trị màu nào (chỉ thêm `--control-height: 40px`).
  - `git status --short`: 100% thay đổi nằm trong `frontend/`, không sửa bất kỳ tệp nào ngoài `frontend/`.
- Đồng bộ toàn bộ tài liệu: `README.md`, `INDEX.md`, `ASSETS.md`, `TESTS.md`, `EVIDENCE.md`, `ROOT-SYNC.md`.
File chính đụng tới: `README.md`, `TESTS.md`, `EVIDENCE.md`, `HANDOFF.md`, `fe-pl-12-qa.md`, `src/index.css`, `src/context/ToastContext.jsx`
Quyết định tự chọn: Giữ nguyên toàn bộ các quyết định đã chốt trong `fe-pl-00-decisions.md`.
Slot ảnh mới cần người làm: 8 slot SVG trong bảng tổng hợp tại `fe-pl-12-qa.md` (hiện tại `AssetImage` hiển thị placeholder đúng quy chuẩn).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Toàn bộ vòng UI Polish đã được chốt và hoàn tất 100%.
Phép kiểm + kết quả: 100% TC PASS, `npm run build` PASS, kiểm tra tĩnh PASS.
Chi tiết: [fe-pl-12-qa.md](fe-pl-12-qa.md)
git status ngoài frontend/: không có

### [2026-11-18 14:30] FE-PL-11 — Màn hình không có lớp và lớp trống + dữ liệu test — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-12 (QA toàn vòng và nghiệm thu tổng thể).
Đã làm:
- Thêm 2 tài khoản mới vào `src/mock/db.js`: `teacher_empty` (Professor Blank, Teacher không có lớp nào) và `student_empty` (Oliver Empty, Student chưa vào lớp nào).
- Thêm lớp mới `cls-c` ("Empty Sandbox Class", mã code `EMPTY1`, giáo viên `teacher_demo`, 1 thành viên `student1_demo`, 0 tài liệu, 0 quiz, 0 assignment) vào `src/mock/db.js`.
- Thêm hàm `authService.loginAs(username)` vào `src/services/authService.js`.
- Bổ sung khối "Test Accounts" trong `src/pages/DemoStatesPage.jsx` liệt kê cả 6 tài khoản test với nút đăng nhập 1 chạm và link tới `/login` và `/login/demo`.
- Cập nhật các trạng thái rỗng thân thiện có nút điều hướng tới `/classes` ("Go to Classes") tại `HomePage.jsx`, `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx`.
- Kiểm tra toàn bộ màn hình ở tình huống (a) 0 lớp và (b) lớp `cls-c`: không lỗi console, Progress không bị trắng, các trang tổng hợp không phát sinh hàng rác từ `cls-c`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/mock/db.js`, `src/services/authService.js`, `src/pages/DemoStatesPage.jsx`, `src/pages/HomePage.jsx`, `src/pages/OverviewDocumentsPage.jsx`, `src/pages/OverviewQuizzesPage.jsx`, `src/pages/ResultsPage.jsx`, `INDEX.md`
Quyết định tự chọn: Bổ sung action "Go to Classes" vào EmptyState của các trang tổng hợp.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-12 (QA toàn vòng).
Phép kiểm + kết quả: TC-FE-PL-11-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-11-empty-states.md](fe-pl-11-empty-states.md)
git status ngoài frontend/: không có

### [2026-11-18 14:15] FE-PL-10 — Chuông thông báo cạnh user — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-11 (Trạng thái rỗng và tài khoản thử nghiệm).
Đã làm:
- Tạo `src/services/notificationService.js` suy ra danh sách thông báo theo thời gian giảm dần (tối đa 30 mới nhất) từ dữ liệu mock cho cả Teacher và Student. Quản lý trạng thái đã đọc theo `username` trong bộ nhớ với id ổn định (`<loại>:<id gốc>`). Lọc sự kiện của Student chỉ từ sau thời điểm `joinedAt` của lớp.
- Tạo `src/components/NotificationBell.jsx`:
  - Nút chuông cạnh khối profile ở topbar (cao 40px, canh giữa, slot `ui-bell`).
  - Badge unread đỏ/accent (tối đa "9+"), tự động ẩn khi 0, có `aria-label` thông báo số chưa đọc.
  - Dropdown panel 360px rộng, max 420px cuộn dọc, neo mép phải, `role="dialog"`, `aria-label="Notifications"`, đóng khi bấm ra ngoài / Esc / đổi route, trả focus về chuông.
  - Nút chữ "Mark all as read" ở đầu panel.
  - Danh sách sắp theo thời gian giảm dần; mỗi dòng có mô tả + thời gian tương đối ("2h ago", "Yesterday", ngày tháng nếu > 7 ngày); chưa đọc có chữ đậm và chấm tròn CSS; bấm dòng chuyển đúng tab và đánh dấu đã đọc.
  - Trạng thái rỗng "You're all caught up."
- Tích hợp `NotificationBell` vào `.app-topbar` trong `src/components/Layout.jsx`.
- Bổ sung chuỗi `STRINGS.notifications.*` vào `src/constants/strings.js`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/services/notificationService.js`, `src/components/NotificationBell.jsx`, `src/components/Layout.jsx`, `src/styles/app.css`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Đóng panel tự động khi đổi route để không che khuất màn hình mới; dùng CSS thuần tạo chấm tròn unread không dùng icon/emoji.
Slot ảnh mới cần người làm: `ui-bell` (20×20, icon chuông thông báo, đang dùng placeholder).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-11 (Trạng thái rỗng và tài khoản thử nghiệm).
Phép kiểm + kết quả: TC-FE-PL-10-01..10 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-10-notifications.md](fe-pl-10-notifications.md)
git status ngoài frontend/: không có

### [2026-11-18 14:00] FE-PL-09 — Sidebar Home/Classes/Documents/Quizzes/Results + 4 trang tổng hợp — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-10 (Chuông thông báo NotificationBell ở topbar).
Đã làm:
- Cập nhật Sidebar: 5 mục toàn cục gồm Home (`/home`, `nav-home`), Classes (`/classes`, `nav-classes`), Documents (`/documents`, `nav-documents`), Quizzes (`/quizzes`, `nav-quizzes`), Results (`/results`, `nav-results`), Profile (`/profile`), Sign out. Xóa bỏ hoàn toàn "Current Class" và các sublinks. Logo sidebar chuyển hướng tới `/home`.
- Tạo `src/services/overviewService.js` tổng hợp dữ liệu từ mọi lớp của người dùng (Teacher: các lớp dạy; Student: các lớp tham gia), không cache, có độ trễ mock: `getUserClasses`, `getHome`, `getAllDocuments`, `getAllQuizzes`, `getResults`.
- Tạo 4 trang tổng hợp:
  - `src/pages/HomePage.jsx` (`/home`): Recent activity (tối đa 15 sự kiện gộp từ các lớp) + Upcoming deadlines (tối đa 6 bài sắp hết hạn; với Student loại trừ bài đã nộp), click điều hướng đúng tab của lớp, không biểu đồ/thẻ thống kê.
  - `src/pages/OverviewDocumentsPage.jsx` (`/documents`): Tái dùng `DocumentList` chỉ đọc `canManage={false}`, có cột Class (`showClass={true}`), bộ lọc "All classes", không nút Upload.
  - `src/pages/OverviewQuizzesPage.jsx` (`/quizzes`): Bảng danh sách quiz từ mọi lớp, kèm trạng thái và điểm (Student: màu điểm theo `getScoreTone`), bộ lọc "All classes", click hàng vào tab Quizzes của lớp.
  - `src/pages/ResultsPage.jsx` (`/results`): Student: bảng bài nộp quiz + assignment với tone điểm, "Awaiting grade" cho bài chưa chấm; Teacher: bảng tổng hợp tiến độ hoàn thành (completed x/y) và điểm trung bình (average) từng bài, click chuyển tới `/classes/:id/progress`.
- Thêm 4 routes vào `src/routes.jsx` và chuỗi `STRINGS.overview.*` vào `src/constants/strings.js`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/Layout.jsx`, `src/services/overviewService.js`, `src/pages/HomePage.jsx`, `src/pages/OverviewDocumentsPage.jsx`, `src/pages/OverviewQuizzesPage.jsx`, `src/pages/ResultsPage.jsx`, `src/routes.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Student chỉ thấy bài chưa nộp ở mục Upcoming deadlines trên Home.
Slot ảnh mới cần người làm: `nav-home` (20×20), `nav-results` (20×20) (đang dùng placeholder).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-10 (Notification Bell).
Phép kiểm + kết quả: TC-FE-PL-09-01..11 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-09-sidebar-aggregate.md](fe-pl-09-sidebar-aggregate.md)
git status ngoài frontend/: không có

### [2026-11-18 13:48] FE-PL-08 — Chấm bài: box file bằng nhau, Save all — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-09 (Sidebar toàn cục & 4 trang tổng hợp Home, Documents, Quizzes, Results).
Đã làm:
- Đồng đều hóa bảng chấm bài: box file rộng 220px cao 40px (box rỗng "No file" cùng cỡ khi không có file), score 110px cao 40px, feedback tự co giãn cao 40px; hàng MISSING disabled.
- Xóa hoàn toàn cột Action và nút Save từng dòng.
- Thêm `assignmentService.gradeSubmissions(asId, entries)` (lưu điểm hàng loạt nguyên tử).
- Tạo sticky bottom bar với đếm unsaved changes và một nút chính "Save all" (kiểm lỗi toàn bảng trước khi lưu; có lỗi thì không lưu dòng nào, focus vào ô sai; lưu thành công không xóa dữ liệu đang gõ).
- Thêm `ConfirmModal` hỏi Discard khi còn thay đổi chưa lưu mà bấm Back.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/services/assignmentService.js`, `src/components/class/AssignmentGradingView.jsx`, `INDEX.md`
Quyết định tự chọn: Cuộn và focus vào ô lỗi đầu tiên khi Save all gặp lỗi hợp lệ.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-09.
Phép kiểm + kết quả: TC-FE-PL-08-01..10 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-08-grading-save-all.md](fe-pl-08-grading-save-all.md)
git status ngoài frontend/: không có

### [2026-11-18 13:42] FE-PL-06 — Nút Attach dùng chung + căn lề toàn app — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-08 (Chấm bài lưu cả bảng "Save all", hộp cùng chiều cao).
Đã làm:
- Tạo `src/components/AttachButton.jsx` dùng chung toàn app, hiển thị nút "icon + Attach", input ẩn, FileChip và thông báo lỗi hợp lệ.
- Thêm token `--control-height: 40px` và style `.attach-block` kéo dài 100% cột control.
- Thay thế toàn bộ 3 vị trí dùng input file thô bằng `AttachButton` (`DocumentsTab` modal, `AssignmentsTab` form, `AssignmentsTab` student submission). Xác nhận `git grep 'type="file"'` chỉ còn 1 dòng duy nhất.
- Chỉnh `.form-horizontal-row` cột nhãn 160px; căn lề hàng Deadline (calendar date + clock time) cùng baseline cao 40px.
- Rà soát căn lề toàn bộ các màn hình (1)-(9) chuẩn chỉnh.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/AttachButton.jsx`, `src/styles/tokens.css`, `src/styles/app.css`, `src/components/class/AssignmentsTab.jsx`, `src/components/class/DocumentsTab.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Input ẩn reset value để hỗ trợ chọn lại tệp cùng tên.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-08 tiếp theo.
Phép kiểm + kết quả: TC-FE-PL-06-01..09 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-06-attach-alignment.md](fe-pl-06-attach-alignment.md)
git status ngoài frontend/: không có

### [2026-11-18 13:36] FE-PL-05 — Danh sách tài liệu đơn giản, menu "...", preview — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-06 (AttachButton dùng chung).
Đã làm:
- Sửa lỗi hợp đồng: đọc `originalFilename`, `fileSizeBytes`, `uploadedAt`, truyền cả `doc` vào `openDocument`/`downloadDocument`.
- Tách `DocumentList.jsx` thành component phẳng dùng chung: icon đuôi file + tên file (hover underline, click mở), bỏ dòng mô tả dưới tên file, bỏ cột chữ Actions, bỏ nút Download riêng.
- Tạo `DocumentRowMenu.jsx` popover 3 chấm (Open, Preview; Teacher có thêm Edit, Delete; phím Esc, click outside, phím mũi tên).
- Tạo `DocumentPreviewModal.jsx` xem trước tài liệu mẫu với `documentService.getPreview(doc)`.
- Thêm `openDocument` và `getPreview` vào `documentService.js`.
- Bỏ `<h2>Documents</h2>` trong `DocumentsTab.jsx`, nút Upload của Teacher căn phải.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/DocumentList.jsx`, `src/components/DocumentRowMenu.jsx`, `src/components/DocumentPreviewModal.jsx`, `src/components/class/DocumentsTab.jsx`, `src/services/documentService.js`, `src/components/FileChip.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: DocumentList nhận `showClass` để tái dùng tại FE-PL-09.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-06.
Phép kiểm + kết quả: TC-FE-PL-05-01..09 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-05-documents-list.md](fe-pl-05-documents-list.md)
git status ngoài frontend/: không có

### [2026-11-18 13:30] FE-PL-04 — Khối nền toàn app, bỏ mô tả lớp, tab Stream — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-05 (Đơn giản hóa danh sách Documents, menu "...", preview modal) và FE-PL-06 (AttachButton dùng chung).
Đã làm:
- Tạo `PagePanel.jsx` và class `.page-panel` trong `app.css`, bọc `ClassListPage`, `ClassDetailPage`, `ProfilePage`. Tránh lặp viền/bóng ở `.table-card`.
- Bỏ hoàn toàn thẻ info mô tả lớp trong `ClassDetailPage`. Chuyển Join Code (Teacher) lên hàng actions của `PageHeader`.
- Bỏ fallback `c.description || 'Enrolled'` trong `ClassListPage`.
- Bổ sung `publishedAt` vào mock data `quizzes` và `assignments`; cập nhật `publishQuiz`/`publishAssignment` ghi `publishedAt`.
- Tạo `streamService.js` (`getClassStream`, `buildClassEvents`).
- Tạo `StreamTab.jsx` gom theo ngày (Today, Yesterday, Date), hiển thị người đăng, deadline, file name, điều hướng tới tab tương ứng.
- Đặt tab Stream lên đầu trong `ClassDetailPage`, route mặc định trỏ về `stream`.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/PagePanel.jsx`, `src/styles/app.css`, `src/services/streamService.js`, `src/components/class/StreamTab.jsx`, `src/pages/ClassDetailPage.jsx`, `src/pages/ClassListPage.jsx`, `src/pages/ProfilePage.jsx`, `src/mock/db.js`, `src/services/quizService.js`, `src/services/assignmentService.js`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Join Code hiển thị dạng chip trong PageHeader actions cạnh nút Edit/Delete.
Slot ảnh mới cần người làm: `nav-stream` (20x20), `empty-stream` (160x160) — placeholder.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-05 tiếp theo.
Phép kiểm + kết quả: TC-FE-PL-04-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-04-workspace-panel.md](fe-pl-04-workspace-panel.md)
git status ngoài frontend/: không có

### [2026-11-18 13:24] FE-PL-07 — Bỏ "Autosave active", màu điểm theo mức — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-04 (Khối nội dung page-panel, dọn dẹp đầu trang lớp, tab Stream).
Đã làm:
- Xóa chữ "Autosave active" ở `QuizTakeView.jsx`, trạng thái idle không hiện gì, giữ `minHeight` chống giật layout.
- Tạo `src/utils/scoreTone.js` tính tone màu điểm theo ngưỡng FE-D-14 (>=8.0 xanh, 5.0-7.99 vàng, <5.0 đỏ).
- Banner kết quả quiz đổi sang nền trung tính (`--color-surface-subtle`, viền `--color-border`, tiêu đề `--color-text`), điểm số đổi màu theo tone.
- Điểm assignment của Student tô màu theo tone, khung feedback sang nền trung tính.
- Bổ sung 2 attempt (5.0 và 2.5) cho `qz-3` trong `mock/db.js` để có đủ ca xanh/vàng/đỏ.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/class/QuizTakeView.jsx`, `src/utils/scoreTone.js`, `src/components/class/QuizResultView.jsx`, `src/components/class/AssignmentsTab.jsx`, `src/mock/db.js`, `INDEX.md`
Quyết định tự chọn: Giữ nguyên màu xanh lá/đỏ của các lựa chọn đúng/sai trong Review answers.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-04.
Phép kiểm + kết quả: TC-FE-PL-07-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-07-quiz-results.md](fe-pl-07-quiz-results.md)
git status ngoài frontend/: không có

### [2026-11-18 13:17] FE-PL-03 — Trang Sign in theo mockup, có và không demo — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-07 (Quiz cleanup & score tone).
Đã làm:
- Tạo `AuthSplitLayout.jsx` và `auth.css` chia đôi 50/50 theo `mockup 00-demo.png`. Nửa trái gồm Brand name, Tagline và slot ảnh `auth-hero`. Nửa phải là thẻ form đăng nhập.
- Viết lại `LoginPage.jsx`: hỗ trợ prop `showDemo` (mặc định false). Thêm input icon slot (`auth-field-user`, `auth-field-lock`), nút Show/Hide dạng text button không icon (`aria-pressed`).
- Thêm route `/login/demo` vào `routes.jsx` và thêm link dẫn đến `/login/demo` trong `DemoStatesPage.jsx`.
- Đăng ký 3 slot ảnh vào `manifest.js`.
- Cập nhật chuỗi tiếng Anh vào `strings.js`, cập nhật `INDEX.md`.
File chính đụng tới: `src/components/AuthSplitLayout.jsx`, `src/styles/auth.css`, `src/index.css`, `src/pages/LoginPage.jsx`, `src/routes.jsx`, `src/pages/DemoStatesPage.jsx`, `src/assets/manifest.js`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Không sao chép màu tím hoặc tiếng Việt từ mockup 00-demo.png, tuân thủ bảng quyết định FE-PL-03.
Slot ảnh mới cần người làm: `auth-hero` (480x360), `auth-field-user` (20x20), `auth-field-lock` (20x20) — đang dùng placeholder.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-07 (Quiz cleanup & score tone) trước khi sang FE-PL-04.
Phép kiểm + kết quả: TC-FE-PL-03-01..07 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-03-signin.md](fe-pl-03-signin.md)
git status ngoài frontend/: không có

### [2026-11-18 13:12] FE-PL-02 — Sửa lỗi trắng màn hình ở Progress — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-03 (Sign in split view /login và /login/demo) hoặc FE-PL-07 (Quiz cleanup & score tone).
Đã làm:
- Đổi `progressData.roster` thành `(progressData.students || progressData.roster || [])` trong `ProgressTab.jsx`.
- Hiển thị điểm bằng `numericScore != null ? numericScore.toFixed(2) : '—'`, khắc phục lỗi NaN.
- Thêm `loadError` state + Retry button, tránh quay vòng loading vô hạn.
- Thêm cờ `cancelled` trong cleanup effect.
- Tạo `ErrorBoundary.jsx` (class component) bắt lỗi render an toàn với nút "Reload tab".
- Bọc `<Routes>` trong `ClassDetailPage.jsx` bằng `<ErrorBoundary key={activeTab}>`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/class/ProgressTab.jsx`, `src/components/ErrorBoundary.jsx`, `src/pages/ClassDetailPage.jsx`, `INDEX.md`
Quyết định tự chọn: ErrorBoundary bọc theo key activeTab để tự động reset khi chuyển tab.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: FE-PL-04 sẽ sửa tiếp `ClassDetailPage.jsx`, giữ nguyên ErrorBoundary.
Phép kiểm + kết quả: TC-FE-PL-02-01..06 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-02-progress-fix.md](fe-pl-02-progress-fix.md)
git status ngoài frontend/: không có

### [2026-11-18 13:06] FE-PL-01 — Xóa chữ đen LearnClass, phóng to logo sidebar — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-02 (Sửa màn hình trắng tab Tiến độ / ErrorBoundary).
Đã làm:
- Xóa `<span>{STRINGS.brand.name}</span>` trong `.sidebar-brand` của `Layout.jsx`.
- Phóng to logo trong sidebar thành `width={208} height={28}` và set padding ngang `.sidebar-brand` thành `--space-4`.
- Welcome navbar & footer vẫn dùng 120x28 không bị ảnh hưởng.
File chính đụng tới: `src/components/Layout.jsx`, `src/styles/app.css`
Quyết định tự chọn: Tạm giữ link logo tới `/classes`, đổi sang `/home` sau FE-PL-09.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Đổi link sang `/home` ở FE-PL-09.
Agent kế tiếp cần biết: Chạy FE-PL-02 tiếp tục.
Phép kiểm + kết quả: TC-FE-PL-01-01..04 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-01-brand-logo.md](fe-pl-01-brand-logo.md)
git status ngoài frontend/: không có

### [2026-11-18 13:00] FE-PL-00 — Quyết định của vòng UI Polish — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-01 (brand logo/text) & FE-PL-02 (progress fix).
Đã làm:
- Đã đọc và xác nhận các quyết định FE-D-10..17 và README.
- Kiểm tra `git status` đảm bảo chỉ có thay đổi trong `frontend/`.
- Kiểm tra các tài liệu tham chiếu read-only ngoài `frontend/` (`AGENTS.md`, `docs/ui-spec.md`, `docs/mockups/`).
- Kiểm tra và đồng bộ `ROOT-SYNC.md` khớp hoàn toàn bảng quyết định.
- Hoàn tất thủ tục bàn giao FE-PL-00.
File chính đụng tới: `fe-pl-00-decisions.md`, `HANDOFF.md`
Quyết định tự chọn: Tuân thủ nghiêm ngặt phạm vi chỉ ghi trong `frontend/`.
Slot ảnh mới cần người làm: 8 slot trong ASSETS.md (đang dùng placeholder).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Làm 02 trước 04 vì cùng sửa `ClassDetailPage.jsx`. 01, 02, 03, 07 là các case độc lập.
Phép kiểm + kết quả: Tham chiếu hợp lệ, git status sạch ngoài frontend/.
Chi tiết: [fe-pl-00-decisions.md](fe-pl-00-decisions.md)
git status ngoài frontend/: không có

---

### [2026-11-18 14:45] FE-PL-12 — Chạy thử xuyên suốt, nghiệm thu, chốt vòng — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Hoàn thành 100% vòng UI Polish. Sẵn sàng bàn giao cho người dùng / người phụ trách.
Đã làm:
- Nghiệm thu toàn diện 13/13 case (FE-PL-00 đến FE-PL-12). Toàn bộ 15 yêu cầu người dùng nêu đã được đáp ứng đầy đủ và chuẩn xác.
- Cập nhật và đối chiếu `TESTS.md`: 100% test cases (TC-FE-PL-01-01 đến TC-FE-PL-11-08) đều PASS.
- Kiểm tra tĩnh toàn diện:
  - `npm run build`: pass với 0 lỗi (108 modules).
  - Hex colors ngoài `tokens.css`: 0 vi phạm (đã chuyển sang token).
  - Màu tím: 0 vi phạm (zero purple).
  - Emoji / icon thô: 0 vi phạm (100% qua `AssetImage` + manifest).
  - Tiếng Việt trong mã nguồn: 0 vi phạm ngoài comment tài liệu (chuỗi hiển thị 100% tiếng Anh trong `strings.js`).
  - `git diff tokens.css`: không thay đổi bất kỳ giá trị màu nào (chỉ thêm `--control-height: 40px`).
  - `git status --short`: 100% thay đổi nằm trong `frontend/`, không sửa bất kỳ tệp nào ngoài `frontend/`.
- Đồng bộ toàn bộ tài liệu: `README.md`, `INDEX.md`, `ASSETS.md`, `TESTS.md`, `EVIDENCE.md`, `ROOT-SYNC.md`.
File chính đụng tới: `README.md`, `TESTS.md`, `EVIDENCE.md`, `HANDOFF.md`, `fe-pl-12-qa.md`, `src/index.css`, `src/context/ToastContext.jsx`
Quyết định tự chọn: Giữ nguyên toàn bộ các quyết định đã chốt trong `fe-pl-00-decisions.md`.
Slot ảnh mới cần người làm: 8 slot SVG trong bảng tổng hợp tại `fe-pl-12-qa.md` (hiện tại `AssetImage` hiển thị placeholder đúng quy chuẩn).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Toàn bộ vòng UI Polish đã được chốt và hoàn tất 100%.
Phép kiểm + kết quả: 100% TC PASS, `npm run build` PASS, kiểm tra tĩnh PASS.
Chi tiết: [fe-pl-12-qa.md](fe-pl-12-qa.md)
git status ngoài frontend/: không có

### [2026-11-18 14:30] FE-PL-11 — Màn hình không có lớp và lớp trống + dữ liệu test — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-12 (QA toàn vòng và nghiệm thu tổng thể).
Đã làm:
- Thêm 2 tài khoản mới vào `src/mock/db.js`: `teacher_empty` (Professor Blank, Teacher không có lớp nào) và `student_empty` (Oliver Empty, Student chưa vào lớp nào).
- Thêm lớp mới `cls-c` ("Empty Sandbox Class", mã code `EMPTY1`, giáo viên `teacher_demo`, 1 thành viên `student1_demo`, 0 tài liệu, 0 quiz, 0 assignment) vào `src/mock/db.js`.
- Thêm hàm `authService.loginAs(username)` vào `src/services/authService.js`.
- Bổ sung khối "Test Accounts" trong `src/pages/DemoStatesPage.jsx` liệt kê cả 6 tài khoản test với nút đăng nhập 1 chạm và link tới `/login` và `/login/demo`.
- Cập nhật các trạng thái rỗng thân thiện có nút điều hướng tới `/classes` ("Go to Classes") tại `HomePage.jsx`, `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx`.
- Kiểm tra toàn bộ màn hình ở tình huống (a) 0 lớp và (b) lớp `cls-c`: không lỗi console, Progress không bị trắng, các trang tổng hợp không phát sinh hàng rác từ `cls-c`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/mock/db.js`, `src/services/authService.js`, `src/pages/DemoStatesPage.jsx`, `src/pages/HomePage.jsx`, `src/pages/OverviewDocumentsPage.jsx`, `src/pages/OverviewQuizzesPage.jsx`, `src/pages/ResultsPage.jsx`, `INDEX.md`
Quyết định tự chọn: Bổ sung action "Go to Classes" vào EmptyState của các trang tổng hợp.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-12 (QA toàn vòng).
Phép kiểm + kết quả: TC-FE-PL-11-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-11-empty-states.md](fe-pl-11-empty-states.md)
git status ngoài frontend/: không có

### [2026-11-18 14:15] FE-PL-10 — Chuông thông báo cạnh user — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-11 (Trạng thái rỗng và tài khoản thử nghiệm).
Đã làm:
- Tạo `src/services/notificationService.js` suy ra danh sách thông báo theo thời gian giảm dần (tối đa 30 mới nhất) từ dữ liệu mock cho cả Teacher và Student. Quản lý trạng thái đã đọc theo `username` trong bộ nhớ với id ổn định (`<loại>:<id gốc>`). Lọc sự kiện của Student chỉ từ sau thời điểm `joinedAt` của lớp.
- Tạo `src/components/NotificationBell.jsx`:
  - Nút chuông cạnh khối profile ở topbar (cao 40px, canh giữa, slot `ui-bell`).
  - Badge unread đỏ/accent (tối đa "9+"), tự động ẩn khi 0, có `aria-label` thông báo số chưa đọc.
  - Dropdown panel 360px rộng, max 420px cuộn dọc, neo mép phải, `role="dialog"`, `aria-label="Notifications"`, đóng khi bấm ra ngoài / Esc / đổi route, trả focus về chuông.
  - Nút chữ "Mark all as read" ở đầu panel.
  - Danh sách sắp theo thời gian giảm dần; mỗi dòng có mô tả + thời gian tương đối ("2h ago", "Yesterday", ngày tháng nếu > 7 ngày); chưa đọc có chữ đậm và chấm tròn CSS; bấm dòng chuyển đúng tab và đánh dấu đã đọc.
  - Trạng thái rỗng "You're all caught up."
- Tích hợp `NotificationBell` vào `.app-topbar` trong `src/components/Layout.jsx`.
- Bổ sung chuỗi `STRINGS.notifications.*` vào `src/constants/strings.js`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/services/notificationService.js`, `src/components/NotificationBell.jsx`, `src/components/Layout.jsx`, `src/styles/app.css`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Đóng panel tự động khi đổi route để không che khuất màn hình mới; dùng CSS thuần tạo chấm tròn unread không dùng icon/emoji.
Slot ảnh mới cần người làm: `ui-bell` (20×20, icon chuông thông báo, đang dùng placeholder).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-11 (Trạng thái rỗng và tài khoản thử nghiệm).
Phép kiểm + kết quả: TC-FE-PL-10-01..10 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-10-notifications.md](fe-pl-10-notifications.md)
git status ngoài frontend/: không có

### [2026-11-18 14:00] FE-PL-09 — Sidebar Home/Classes/Documents/Quizzes/Results + 4 trang tổng hợp — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-10 (Chuông thông báo NotificationBell ở topbar).
Đã làm:
- Cập nhật Sidebar: 5 mục toàn cục gồm Home (`/home`, `nav-home`), Classes (`/classes`, `nav-classes`), Documents (`/documents`, `nav-documents`), Quizzes (`/quizzes`, `nav-quizzes`), Results (`/results`, `nav-results`), Profile (`/profile`), Sign out. Xóa bỏ hoàn toàn "Current Class" và các sublinks. Logo sidebar chuyển hướng tới `/home`.
- Tạo `src/services/overviewService.js` tổng hợp dữ liệu từ mọi lớp của người dùng (Teacher: các lớp dạy; Student: các lớp tham gia), không cache, có độ trễ mock: `getUserClasses`, `getHome`, `getAllDocuments`, `getAllQuizzes`, `getResults`.
- Tạo 4 trang tổng hợp:
  - `src/pages/HomePage.jsx` (`/home`): Recent activity (tối đa 15 sự kiện gộp từ các lớp) + Upcoming deadlines (tối đa 6 bài sắp hết hạn; với Student loại trừ bài đã nộp), click điều hướng đúng tab của lớp, không biểu đồ/thẻ thống kê.
  - `src/pages/OverviewDocumentsPage.jsx` (`/documents`): Tái dùng `DocumentList` chỉ đọc `canManage={false}`, có cột Class (`showClass={true}`), bộ lọc "All classes", không nút Upload.
  - `src/pages/OverviewQuizzesPage.jsx` (`/quizzes`): Bảng danh sách quiz từ mọi lớp, kèm trạng thái và điểm (Student: màu điểm theo `getScoreTone`), bộ lọc "All classes", click hàng vào tab Quizzes của lớp.
  - `src/pages/ResultsPage.jsx` (`/results`): Student: bảng bài nộp quiz + assignment với tone điểm, "Awaiting grade" cho bài chưa chấm; Teacher: bảng tổng hợp tiến độ hoàn thành (completed x/y) và điểm trung bình (average) từng bài, click chuyển tới `/classes/:id/progress`.
- Thêm 4 routes vào `src/routes.jsx` và chuỗi `STRINGS.overview.*` vào `src/constants/strings.js`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/Layout.jsx`, `src/services/overviewService.js`, `src/pages/HomePage.jsx`, `src/pages/OverviewDocumentsPage.jsx`, `src/pages/OverviewQuizzesPage.jsx`, `src/pages/ResultsPage.jsx`, `src/routes.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Student chỉ thấy bài chưa nộp ở mục Upcoming deadlines trên Home.
Slot ảnh mới cần người làm: `nav-home` (20×20), `nav-results` (20×20) (đang dùng placeholder).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-10 (Notification Bell).
Phép kiểm + kết quả: TC-FE-PL-09-01..11 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-09-sidebar-aggregate.md](fe-pl-09-sidebar-aggregate.md)
git status ngoài frontend/: không có

### [2026-11-18 13:48] FE-PL-08 — Chấm bài: box file bằng nhau, Save all — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-09 (Sidebar toàn cục & 4 trang tổng hợp Home, Documents, Quizzes, Results).
Đã làm:
- Đồng đều hóa bảng chấm bài: box file rộng 220px cao 40px (box rỗng "No file" cùng cỡ khi không có file), score 110px cao 40px, feedback tự co giãn cao 40px; hàng MISSING disabled.
- Xóa hoàn toàn cột Action và nút Save từng dòng.
- Thêm `assignmentService.gradeSubmissions(asId, entries)` (lưu điểm hàng loạt nguyên tử).
- Tạo sticky bottom bar với đếm unsaved changes và một nút chính "Save all" (kiểm lỗi toàn bảng trước khi lưu; có lỗi thì không lưu dòng nào, focus vào ô sai; lưu thành công không xóa dữ liệu đang gõ).
- Thêm `ConfirmModal` hỏi Discard khi còn thay đổi chưa lưu mà bấm Back.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/services/assignmentService.js`, `src/components/class/AssignmentGradingView.jsx`, `INDEX.md`
Quyết định tự chọn: Cuộn và focus vào ô lỗi đầu tiên khi Save all gặp lỗi hợp lệ.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-09.
Phép kiểm + kết quả: TC-FE-PL-08-01..10 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-08-grading-save-all.md](fe-pl-08-grading-save-all.md)
git status ngoài frontend/: không có

### [2026-11-18 13:42] FE-PL-06 — Nút Attach dùng chung + căn lề toàn app — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-08 (Chấm bài lưu cả bảng "Save all", hộp cùng chiều cao).
Đã làm:
- Tạo `src/components/AttachButton.jsx` dùng chung toàn app, hiển thị nút "icon + Attach", input ẩn, FileChip và thông báo lỗi hợp lệ.
- Thêm token `--control-height: 40px` và style `.attach-block` kéo dài 100% cột control.
- Thay thế toàn bộ 3 vị trí dùng input file thô bằng `AttachButton` (`DocumentsTab` modal, `AssignmentsTab` form, `AssignmentsTab` student submission). Xác nhận `git grep 'type="file"'` chỉ còn 1 dòng duy nhất.
- Chỉnh `.form-horizontal-row` cột nhãn 160px; căn lề hàng Deadline (calendar date + clock time) cùng baseline cao 40px.
- Rà soát căn lề toàn bộ các màn hình (1)-(9) chuẩn chỉnh.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/AttachButton.jsx`, `src/styles/tokens.css`, `src/styles/app.css`, `src/components/class/AssignmentsTab.jsx`, `src/components/class/DocumentsTab.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Input ẩn reset value để hỗ trợ chọn lại tệp cùng tên.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-08 tiếp theo.
Phép kiểm + kết quả: TC-FE-PL-06-01..09 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-06-attach-alignment.md](fe-pl-06-attach-alignment.md)
git status ngoài frontend/: không có

### [2026-11-18 13:36] FE-PL-05 — Danh sách tài liệu đơn giản, menu "...", preview — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-06 (AttachButton dùng chung).
Đã làm:
- Sửa lỗi hợp đồng: đọc `originalFilename`, `fileSizeBytes`, `uploadedAt`, truyền cả `doc` vào `openDocument`/`downloadDocument`.
- Tách `DocumentList.jsx` thành component phẳng dùng chung: icon đuôi file + tên file (hover underline, click mở), bỏ dòng mô tả dưới tên file, bỏ cột chữ Actions, bỏ nút Download riêng.
- Tạo `DocumentRowMenu.jsx` popover 3 chấm (Open, Preview; Teacher có thêm Edit, Delete; phím Esc, click outside, phím mũi tên).
- Tạo `DocumentPreviewModal.jsx` xem trước tài liệu mẫu với `documentService.getPreview(doc)`.
- Thêm `openDocument` và `getPreview` vào `documentService.js`.
- Bỏ `<h2>Documents</h2>` trong `DocumentsTab.jsx`, nút Upload của Teacher căn phải.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/DocumentList.jsx`, `src/components/DocumentRowMenu.jsx`, `src/components/DocumentPreviewModal.jsx`, `src/components/class/DocumentsTab.jsx`, `src/services/documentService.js`, `src/components/FileChip.jsx`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: DocumentList nhận `showClass` để tái dùng tại FE-PL-09.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-06.
Phép kiểm + kết quả: TC-FE-PL-05-01..09 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-05-documents-list.md](fe-pl-05-documents-list.md)
git status ngoài frontend/: không có

### [2026-11-18 13:30] FE-PL-04 — Khối nền toàn app, bỏ mô tả lớp, tab Stream — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-05 (Đơn giản hóa danh sách Documents, menu "...", preview modal) và FE-PL-06 (AttachButton dùng chung).
Đã làm:
- Tạo `PagePanel.jsx` và class `.page-panel` trong `app.css`, bọc `ClassListPage`, `ClassDetailPage`, `ProfilePage`. Tránh lặp viền/bóng ở `.table-card`.
- Bỏ hoàn toàn thẻ info mô tả lớp trong `ClassDetailPage`. Chuyển Join Code (Teacher) lên hàng actions của `PageHeader`.
- Bỏ fallback `c.description || 'Enrolled'` trong `ClassListPage`.
- Bổ sung `publishedAt` vào mock data `quizzes` và `assignments`; cập nhật `publishQuiz`/`publishAssignment` ghi `publishedAt`.
- Tạo `streamService.js` (`getClassStream`, `buildClassEvents`).
- Tạo `StreamTab.jsx` gom theo ngày (Today, Yesterday, Date), hiển thị người đăng, deadline, file name, điều hướng tới tab tương ứng.
- Đặt tab Stream lên đầu trong `ClassDetailPage`, route mặc định trỏ về `stream`.
- Cập nhật `strings.js` và `INDEX.md`.
File chính đụng tới: `src/components/PagePanel.jsx`, `src/styles/app.css`, `src/services/streamService.js`, `src/components/class/StreamTab.jsx`, `src/pages/ClassDetailPage.jsx`, `src/pages/ClassListPage.jsx`, `src/pages/ProfilePage.jsx`, `src/mock/db.js`, `src/services/quizService.js`, `src/services/assignmentService.js`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Join Code hiển thị dạng chip trong PageHeader actions cạnh nút Edit/Delete.
Slot ảnh mới cần người làm: `nav-stream` (20x20), `empty-stream` (160x160) — placeholder.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-05 tiếp theo.
Phép kiểm + kết quả: TC-FE-PL-04-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-04-workspace-panel.md](fe-pl-04-workspace-panel.md)
git status ngoài frontend/: không có

### [2026-11-18 13:24] FE-PL-07 — Bỏ "Autosave active", màu điểm theo mức — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-04 (Khối nội dung page-panel, dọn dẹp đầu trang lớp, tab Stream).
Đã làm:
- Xóa chữ "Autosave active" ở `QuizTakeView.jsx`, trạng thái idle không hiện gì, giữ `minHeight` chống giật layout.
- Tạo `src/utils/scoreTone.js` tính tone màu điểm theo ngưỡng FE-D-14 (>=8.0 xanh, 5.0-7.99 vàng, <5.0 đỏ).
- Banner kết quả quiz đổi sang nền trung tính (`--color-surface-subtle`, viền `--color-border`, tiêu đề `--color-text`), điểm số đổi màu theo tone.
- Điểm assignment của Student tô màu theo tone, khung feedback sang nền trung tính.
- Bổ sung 2 attempt (5.0 và 2.5) cho `qz-3` trong `mock/db.js` để có đủ ca xanh/vàng/đỏ.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/class/QuizTakeView.jsx`, `src/utils/scoreTone.js`, `src/components/class/QuizResultView.jsx`, `src/components/class/AssignmentsTab.jsx`, `src/mock/db.js`, `INDEX.md`
Quyết định tự chọn: Giữ nguyên màu xanh lá/đỏ của các lựa chọn đúng/sai trong Review answers.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Bắt đầu FE-PL-04.
Phép kiểm + kết quả: TC-FE-PL-07-01..08 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-07-quiz-results.md](fe-pl-07-quiz-results.md)
git status ngoài frontend/: không có

### [2026-11-18 13:17] FE-PL-03 — Trang Sign in theo mockup, có và không demo — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-07 (Quiz cleanup & score tone).
Đã làm:
- Tạo `AuthSplitLayout.jsx` và `auth.css` chia đôi 50/50 theo `mockup 00-demo.png`. Nửa trái gồm Brand name, Tagline và slot ảnh `auth-hero`. Nửa phải là thẻ form đăng nhập.
- Viết lại `LoginPage.jsx`: hỗ trợ prop `showDemo` (mặc định false). Thêm input icon slot (`auth-field-user`, `auth-field-lock`), nút Show/Hide dạng text button không icon (`aria-pressed`).
- Thêm route `/login/demo` vào `routes.jsx` và thêm link dẫn đến `/login/demo` trong `DemoStatesPage.jsx`.
- Đăng ký 3 slot ảnh vào `manifest.js`.
- Cập nhật chuỗi tiếng Anh vào `strings.js`, cập nhật `INDEX.md`.
File chính đụng tới: `src/components/AuthSplitLayout.jsx`, `src/styles/auth.css`, `src/index.css`, `src/pages/LoginPage.jsx`, `src/routes.jsx`, `src/pages/DemoStatesPage.jsx`, `src/assets/manifest.js`, `src/constants/strings.js`, `INDEX.md`
Quyết định tự chọn: Không sao chép màu tím hoặc tiếng Việt từ mockup 00-demo.png, tuân thủ bảng quyết định FE-PL-03.
Slot ảnh mới cần người làm: `auth-hero` (480x360), `auth-field-user` (20x20), `auth-field-lock` (20x20) — đang dùng placeholder.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Chạy FE-PL-07 (Quiz cleanup & score tone) trước khi sang FE-PL-04.
Phép kiểm + kết quả: TC-FE-PL-03-01..07 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-03-signin.md](fe-pl-03-signin.md)
git status ngoài frontend/: không có

### [2026-11-18 13:12] FE-PL-02 — Sửa lỗi trắng màn hình ở Progress — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-03 (Sign in split view /login và /login/demo) hoặc FE-PL-07 (Quiz cleanup & score tone).
Đã làm:
- Đổi `progressData.roster` thành `(progressData.students || progressData.roster || [])` trong `ProgressTab.jsx`.
- Hiển thị điểm bằng `numericScore != null ? numericScore.toFixed(2) : '—'`, khắc phục lỗi NaN.
- Thêm `loadError` state + Retry button, tránh quay vòng loading vô hạn.
- Thêm cờ `cancelled` trong cleanup effect.
- Tạo `ErrorBoundary.jsx` (class component) bắt lỗi render an toàn với nút "Reload tab".
- Bọc `<Routes>` trong `ClassDetailPage.jsx` bằng `<ErrorBoundary key={activeTab}>`.
- Cập nhật `INDEX.md`.
File chính đụng tới: `src/components/class/ProgressTab.jsx`, `src/components/ErrorBoundary.jsx`, `src/pages/ClassDetailPage.jsx`, `INDEX.md`
Quyết định tự chọn: ErrorBoundary bọc theo key activeTab để tự động reset khi chuyển tab.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: FE-PL-04 sẽ sửa tiếp `ClassDetailPage.jsx`, giữ nguyên ErrorBoundary.
Phép kiểm + kết quả: TC-FE-PL-02-01..06 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-02-progress-fix.md](fe-pl-02-progress-fix.md)
git status ngoài frontend/: không có

### [2026-11-18 13:06] FE-PL-01 — Xóa chữ đen LearnClass, phóng to logo sidebar — PASS
Nhánh / người giao: feature/UI-prototype_01 / UI Polish Agent
Next action: Làm FE-PL-02 (Sửa màn hình trắng tab Tiến độ / ErrorBoundary).
Đã làm:
- Xóa `<span>{STRINGS.brand.name}</span>` trong `.sidebar-brand` của `Layout.jsx`.
- Phóng to logo trong sidebar thành `width={208} height={28}` và set padding ngang `.sidebar-brand` thành `--space-4`.
- Welcome navbar & footer vẫn dùng 120x28 không bị ảnh hưởng.
File chính đụng tới: `src/components/Layout.jsx`, `src/styles/app.css`
Quyết định tự chọn: Tạm giữ link logo tới `/classes`, đổi sang `/home` sau FE-PL-09.
Slot ảnh mới cần người làm: Không.
Còn nợ / chặn: Đổi link sang `/home` ở FE-PL-09.
Agent kế tiếp cần biết: Chạy FE-PL-02 tiếp tục.
Phép kiểm + kết quả: TC-FE-PL-01-01..04 PASS, `npm run build` PASS.
Chi tiết: [fe-pl-01-brand-logo.md](fe-pl-01-brand-logo.md)
git status ngoài frontend/: không có

### [2026-11-18] Khởi tạo bộ spec — Chưa bắt đầu code
Nhánh / người giao: người phụ trách UI/UX
Next action: làm FE-PL-00 (chỉ đọc + ghi HANDOFF), rồi 01 / 02 / 03 / 07 (xem bảng "file dùng chung" ở README trước khi chia việc).
Đã làm: viết xong spec 00–12 (đã đối chiếu hiện trạng với code: Progress đọc `roster` nhưng service trả `students`; 3 ô `type="file"` thô; "Autosave active" ở QuizTakeView; banner kết quả xanh cố định). Chuyển toàn bộ tài liệu bàn giao vào trong thư mục này để agent chỉ ghi trong `frontend/`.
File chính đụng tới: chưa có mã nguồn nào bị sửa.
Quyết định tự chọn: mặc định M1–M9 ở README; FE-D-17 (chỉ ghi trong `frontend/`).
Slot ảnh mới cần người làm: xem [ASSETS.md](ASSETS.md) (8 slot, đều placeholder).
Còn nợ / chặn: người phụ trách duyệt mặc định M1–M9; việc đồng bộ ra gốc repo nằm ở [ROOT-SYNC.md](ROOT-SYNC.md).
Agent kế tiếp cần biết: 02 và 04 cùng sửa `ClassDetailPage.jsx` — làm 02 trước, không song song. Mockup dùng màu tím và chữ Việt: không sao chép (xem FE-PL-03).
git status ngoài frontend/: không có
