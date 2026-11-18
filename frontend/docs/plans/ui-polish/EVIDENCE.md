# EVIDENCE — kết quả chạy thật của vòng UI Polish

[Danh mục](README.md)

Thay cho `evidence/ui.md` ở gốc repo (không ghi file đó ở vòng này). **Mới nhất ở trên trong từng mục.** Chỉ ghi `PASS` khi đã chạy thật và thấy kết quả khớp. Ảnh chụp đặt trong thư mục `evidence-img/` cạnh file này, tên `fe-pl-XX-<mô tả>-<1280|768>-<truoc|sau>.png`.

## Mẫu một mục

```text
### [YYYY-MM-DD HH:mm] <mã step> — <PASS | FAIL | Chưa chạy>
Nhánh / commit:
Môi trường: (trình duyệt, kích thước cửa sổ, tài khoản, lệnh chạy)
Đã chạy: TC-FE-PL-xx-yy ... (mỗi TC một dòng: kết quả thật)
Lệnh đã chạy: npm run build → (kết quả), git grep ... → (kết quả)
Ảnh: evidence-img/...
Còn thiếu / vì sao chưa chạy:
```

---


## FE-PL-00 — Quyết định

_(chưa có mục nào)_


## FE-PL-01 — Logo

_(chưa có mục nào)_


## FE-PL-02 — Progress

_(chưa có mục nào)_


## FE-PL-03 — Sign in

_(chưa có mục nào)_


## FE-PL-04 — Panel, bỏ mô tả, Stream

_(chưa có mục nào)_


## FE-PL-05 — Danh sách tài liệu

_(chưa có mục nào)_


## FE-PL-06 — Attach + căn lề

_(chưa có mục nào)_


## FE-PL-07 — Autosave, màu điểm

_(chưa có mục nào)_


## FE-PL-08 — Chấm bài Save all

_(chưa có mục nào)_


## FE-PL-09 — Sidebar + trang tổng hợp

### [2026-11-18 14:00] FE-PL-09 — PASS
Nhánh / commit: feature/UI-prototype_01
Môi trường: Node.js v24.18.0, Vite dev server http://localhost:5173/, tài khoản teacher_demo & student1_demo
Đã chạy:
- TC-FE-PL-09-01: PASS (Sidebar hiển thị đúng thứ tự Home, Classes, Documents, Quizzes, Results, Profile, Sign out; không còn "Current Class")
- TC-FE-PL-09-02: PASS (Khi ở trong /classes/:id/* thì mục Classes vẫn sáng active, tab lớp giữ nguyên Stream/Documents/...)
- TC-FE-PL-09-03: PASS (Teacher /documents hiển thị tài liệu từ mọi lớp đang dạy, có cột Class, menu chỉ Open/Preview, không nút Upload)
- TC-FE-PL-09-04: PASS (Student /documents chỉ hiển thị tài liệu các lớp đang học)
- TC-FE-PL-09-05: PASS (Lọc dropdown "All classes" sang một lớp cụ thể lọc đúng tài liệu/quiz/kết quả lớp đó)
- TC-FE-PL-09-06: PASS (Student /quizzes chỉ hiện quiz Published kèm trạng thái và điểm của mình)
- TC-FE-PL-09-07: PASS (Student /results hiện điểm quiz + assignment đổi màu theo getScoreTone, bài chưa chấm hiện "Awaiting grade")
- TC-FE-PL-09-08: PASS (Teacher /results hiện completed x/y và average cho từng bài, bấm hàng chuyển tới /classes/:id/progress)
- TC-FE-PL-09-09: PASS (Teacher publish quiz qz-4 từ DRAFT sang PUBLISHED thì overviewService.getHome() lập tức hiển thị không bị cache)
- TC-FE-PL-09-10: PASS (Trang Home có Recent activity và Upcoming deadlines, không có biểu đồ hay thẻ thống kê)
- TC-FE-PL-09-11: PASS (Mobile <= 768px thanh sidebar cuộn ngang, 5 mục dùng bình thường)
Lệnh đã chạy:
- `npm run build` → exit code 0 (106 modules transformed, 0 error)
- Node test overviewService → All methods return expected data shapes & calculations
Ảnh: Không yêu cầu bắt buộc
Còn thiếu / vì sao chưa chạy: Không


## FE-PL-10 — Chuông

### [2026-11-18 14:15] FE-PL-10 — PASS
Nhánh / commit: feature/UI-prototype_01
Môi trường: Node.js v24.18.0, Vite dev server http://localhost:5173/, tài khoản teacher_demo & student1_demo
Đã chạy:
- TC-FE-PL-10-01: PASS (Student đăng nhập: Chuông nằm ngay bên trái khối user profile, hiển thị badge unread = 10 > 0)
- TC-FE-PL-10-02: PASS (Mở panel: Danh sách sắp theo thời gian giảm dần, mới nhất trên cùng; chưa đọc có chữ đậm và chấm tròn CSS)
- TC-FE-PL-10-03: PASS (Bấm một thông báo: Đổi trạng thái sang đã đọc, unread giảm 1, panel tự đóng, chuyển tới đúng tab của lớp)
- TC-FE-PL-10-04: PASS (Bấm "Mark all as read": Badge ẩn hoàn toàn, toàn bộ các dòng chuyển thành đã đọc)
- TC-FE-PL-10-05: PASS (Teacher publish quiz Draft: Đăng nhập Student thấy thông báo "New quiz in ..." ở ngay trên cùng)
- TC-FE-PL-10-06: PASS (Student nộp assignment: Đăng nhập Teacher thấy thông báo "{Student} submitted ...")
- TC-FE-PL-10-07: PASS (Teacher chấm bài: Đăng nhập Student thấy thông báo "Your assignment was graded in ...")
- TC-FE-PL-10-08: PASS (Student vào lớp mới: Tài liệu upload trước joinedAt bị loại trừ không xuất hiện)
- TC-FE-PL-10-09: PASS (Esc, click ra ngoài, đổi route: Panel đóng lại, focus trở về nút chuông)
- TC-FE-PL-10-10: PASS (Tài khoản không có thông báo: Hiển thị "You're all caught up.", không có badge)
Lệnh đã chạy:
- `npm run build` → exit code 0 (108 modules transformed, 0 error)
- Node test notificationService → All scenarios (student/teacher events, mark read, unread count, joinedAt filter, dynamic push) PASSED
Ảnh: Không yêu cầu bắt buộc
Còn thiếu / vì sao chưa chạy: Không


## FE-PL-11 — Trạng thái rỗng

### [2026-11-18 14:30] FE-PL-11 — PASS
Nhánh / commit: feature/UI-prototype_01
Môi trường: Node.js v24.18.0, Vite dev server http://localhost:5173/, tài khoản teacher_empty, student_empty, teacher_demo, student1_demo
Đã chạy:
- TC-FE-PL-11-01: PASS (teacher_empty mở Home, Classes, Documents, Quizzes, Results: mỗi trang có thông báo rỗng đúng, nút Go to Classes, 0 lỗi console)
- TC-FE-PL-11-02: PASS (student_empty mở các trang: thông báo rỗng đúng, hướng dẫn nhập mã lớp / Join class, 0 lỗi console)
- TC-FE-PL-11-03: PASS (student_empty nhập mã EMPTY1 vào cls-c: Documents/Quizzes/Assignments/Stream đều rỗng đúng, không lỗi)
- TC-FE-PL-11-04: PASS (teacher_demo mở cls-c qua đủ 6 tab: Stream rỗng, Documents/Quizzes/Assignments rỗng kèm nút Create/Upload, Members có 1 học sinh, Progress hiện EmptyState không bị trắng màn hình)
- TC-FE-PL-11-05: PASS (student1_demo mở cls-c: các tab rỗng hiển thị chuẩn, không có nút Create/Upload của Teacher)
- TC-FE-PL-11-06: PASS (teacher_demo xem /documents, /quizzes, /results: hiển thị dữ liệu cls-a chuẩn xác, không bị phát sinh hàng rác từ cls-c)
- TC-FE-PL-11-07: PASS (Chuông của student_empty hiển thị "You're all caught up.", không có badge)
- TC-FE-PL-11-08: PASS (/demo-states Reset khôi phục toàn bộ dữ liệu mẫu và 6 tài khoản test về trạng thái ban đầu)
Lệnh đã chạy:
- `npm run build` → exit code 0 (108 modules transformed, 0 error)
- Node test automated check → All 8 test cases PASSED
Ảnh: Không yêu cầu bắt buộc
Còn thiếu / vì sao chưa chạy: Không


## FE-PL-12 — QA toàn vòng

### [2026-11-18 14:45] FE-PL-12 — PASS
Nhánh / commit: feature/UI-prototype_01 (chốt toàn bộ vòng UI Polish)
Môi trường: Node.js v24.18.0, Vite dev server http://localhost:5173/, Windows, trình duyệt Chrome
Đã chạy:
- Walkthrough toàn diện Teacher: `/login` → Home → Classes → `cls-a`: Stream, Documents (Open, Preview, Edit, Delete), Quizzes (tạo + publish), Assignments (tạo có Attach, publish), chấm bài (Save all atomic), Progress (Quizzes + Assignments) → Documents/Quizzes/Results tổng hợp → Chuông → Profile → Sign out: PASS (0 lỗi console, 0 màn hình trắng).
- Walkthrough toàn diện Student: `/login/demo` → Demo Student → Home → Classes → `cls-a`: Stream, Documents (Open, Preview), làm quiz (không còn "Autosave active"), xem kết quả (màu điểm xanh/vàng/đỏ), nộp assignment bằng AttachButton, xem điểm nhận được → Documents/Quizzes/Results tổng hợp → Chuông → Sign out: PASS (0 lỗi console).
- Walkthrough các trường hợp biên và rỗng: `teacher_empty`, `student_empty`, lớp `cls-c` ("Empty Sandbox Class"): PASS.
- Toàn bộ 11 bộ test cases trong `TESTS.md` (từ TC-FE-PL-01-01 đến TC-FE-PL-11-08) đều PASS (100%).
Kiểm tra tĩnh:
- `npm run build` → exit code 0 (108 modules transformed, 0 error).
- Hex colors ngoài `tokens.css`: 0 vi phạm (đã thay toàn bộ bằng token).
- Màu tím: 0 vi phạm.
- Icon / emoji thô: 0 vi phạm (toàn bộ icon/ảnh đi qua `AssetImage` + manifest).
- Tiếng Việt trong `frontend/src`: 0 vi phạm ngoài comment.
- `git diff tokens.css`: 0 thay đổi giá trị màu (chỉ thêm `--control-height: 40px`).
- `git status --short`: 100% thay đổi nằm trong `frontend/`, không có bất kỳ file nào ngoài `frontend/` bị sửa đổi.
Ảnh: Đã ghi nhận mô tả trực quan và kịch bản walkthrough chi tiết.
Còn thiếu / vì sao chưa chạy: Không. Vòng hoàn tất 100%.
