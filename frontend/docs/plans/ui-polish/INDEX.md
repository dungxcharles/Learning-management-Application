# INDEX — component / service / hàm mới của vòng UI Polish

[Danh mục](README.md)

Thay cho `docs/ui-index.md` ở gốc repo (không ghi file đó ở vòng này). Cột "Dự kiến" là tên spec đã chốt hoặc gợi ý; **agent sửa cột "Thực tế" bằng đúng tên export trong code khi xong** và đổi "Trạng thái". Mọi path tính từ `frontend/`.

## Component

| Dự kiến (path — export) | Thực tế | Mô tả 1 dòng | Case | Trạng thái |
|---|---|---|---|---|
| `src/components/PagePanel.jsx` — `PagePanel` | `PagePanel` | Khối trắng bao nội dung mọi trang app (FE-D-13) | 04 | Xong |
| `src/components/ErrorBoundary.jsx` — `ErrorBoundary` | `ErrorBoundary` | Bắt lỗi render của tab, nút Reload tab | 02 | Xong |
| `src/components/AuthSplitLayout.jsx` — `AuthSplitLayout` | `AuthSplitLayout` | Layout chia đôi (ảnh trái, form phải) cho Sign in | 03 | Xong |
| `src/components/DocumentList.jsx` — `DocumentList` | `DocumentList` | Danh sách tài liệu phẳng, dùng ở tab lớp và trang tổng hợp | 05 | Xong |
| `src/components/DocumentRowMenu.jsx` — `DocumentRowMenu` (gợi ý tên file) | `DocumentRowMenu` | Menu "..." Open / Preview / Edit / Delete | 05 | Xong |
| `src/components/DocumentPreviewModal.jsx` — `DocumentPreviewModal` | `DocumentPreviewModal` | Modal xem trước nội dung mẫu | 05 | Xong |
| `src/components/AttachButton.jsx` — `AttachButton` | `AttachButton` | Nút "icon + Attach", chọn file dùng chung toàn app | 06 | Xong |
| Tab Stream (gợi ý: `src/components/class/StreamTab.jsx` — `StreamTab`) | `StreamTab` | Dòng thời gian chỉ đọc, gom theo ngày | 04 | Xong |
| Trang Home/Documents/Quizzes/Results (gợi ý: `src/pages/HomePage.jsx`, `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx`) | `HomePage`, `OverviewDocumentsPage`, `OverviewQuizzesPage`, `ResultsPage` | Bốn trang tổng hợp mọi lớp | 09 | Xong |
| Chuông (gợi ý: `src/components/NotificationBell.jsx` — `NotificationBell`) | `NotificationBell` | Nút chuông + badge + panel thông báo | 10 | Xong |

## Service / hàm / tiện ích

| Dự kiến (path — export) | Thực tế | Mô tả 1 dòng | Case | Trạng thái |
|---|---|---|---|---|
| `src/services/streamService.js` — `getClassStream(classId)`, `buildClassEvents(db, classId)` | `getClassStream`, `buildClassEvents` | Dòng sự kiện của lớp, mới nhất trên; hàm dựng tái dùng ở 09, 10 | 04 | Xong |
| `src/services/overviewService.js` — `getHome`, `getAllDocuments`, `getAllQuizzes`, `getResults` | `overviewService` | Dữ liệu tổng hợp mọi lớp theo vai trò | 09 | Xong |
| `src/services/notificationService.js` — `getNotifications`, `markAsRead`, `markAllAsRead`, `getUnreadCount` | `notificationService` | Thông báo suy ra từ sự kiện, đã-đọc giữ trong bộ nhớ | 10 | Xong |
| `src/services/assignmentService.js` — `gradeSubmissions(asId, entries)` | `gradeSubmissions` | Lưu điểm cả bảng, nguyên tử (thêm, giữ `gradeSubmission`) | 08 | Xong |
| `src/services/documentService.js` — `openDocument(doc)`, `getPreview(doc)` | `openDocument`, `getPreview` | Mở file mock, sinh nội dung preview mẫu | 05 | Xong |
| `src/services/authService.js` — `loginAs(username)` | `loginAs` | Đăng nhập nhanh tài khoản demo (trang dev) | 11 | Xong |
| `src/utils/scoreTone.js` — `getScoreTone`, `scoreToneVars` | `getScoreTone`, `scoreToneVars` | Màu điểm theo mức (FE-D-14) | 07 | Xong |

## Dữ liệu mock thêm (chỉ thêm, không sửa bản ghi cũ)

| Thêm gì | Case | Trạng thái |
|---|---|---|
| `publishedAt` cho quiz/assignment đã Published; `publishQuiz`/`publishAssignment` ghi `publishedAt` | 04 | Xong |
| Attempt điểm thấp / trung bình cho `student1_demo`, `student2_demo` | 07 | Xong |
| Users `teacher_empty`, `student_empty`; lớp `cls-c` ("Empty Sandbox Class", mã `EMPTY1`) | 11 | Xong |
