# Bằng chứng CR — Chấm bài & sửa điểm trực tiếp không bắt buộc tải lại file

- **Thời điểm:** `2026-12-27 15:33–15:54 +07:00`
- **Nhánh:** `codex/stab09-complete` (nền HEAD `c1f07e1` + hồ sơ `STAB-12`; chưa commit/push/merge; giữ nguyên 100% hồ sơ `STAB-01..12` và SHA-256 của `schema.sql` & `V001`).

## 1. Tóm tắt thay đổi
- **Backend:**
  - `backend/src/main/java/com/learnclass/assignment/TeacherSubmissionResponse.java`: bổ sung trường cuối `String fileVersion` (SHA-256 64 ký tự hex nội bộ khi có `Submission`, ngược lại `null`; không lộ `storedFilePath`).
  - `backend/src/main/java/com/learnclass/assignment/SubmissionService.java`: truyền `submission == null ? null : SubmissionFileVersion.of(submission)` trong `eligibleMembers(assignmentId)`; giữ nguyên header `X-Submission-File-Version` tại `GET /submissions/{id}/download` và toàn bộ guard `AS-07/08` (`400`, `403`, `409 SUBMISSION_CHANGED`, `409 SUBMISSION_PROCESSING`, khóa `class -> assignment`, Notifications).
  - Bổ sung 2 integration test mới: `TeacherSubmissionIntegrationTest.listExposesFileVersionForDirectGradingAndPreserves409Conflict` và `SubmissionGradingPendingNotificationIntegrationTest.directGradingAndRegradingFromListedFileVersionEmitsGradedAndGradeUpdatedNotifications`.
- **Frontend:**
  - `frontend/src/services/assignmentGrading.js`: tách hàm thuần `getGradingLockReason` (mở khóa ngay khi đã qua hạn + có `submissionId` & `fileVersion` + `!onTimeProcessing`), `updateGradingFormField` (ghim `fileVersion` khi Teacher bắt đầu sửa để polling 5 giây không ghi đè ngầm), `resolveSubmissionFileVersion`, `clearRowState`.
  - `frontend/src/components/class/AssignmentSubmissionsView.jsx`: bỏ khóa ép tải file, sử dụng ghim `fileVersion` và xử lý sạch xung đột `409` (xóa form/version cũ, hiển thị lỗi tiếng Anh và gọi `load(true)`).
  - `frontend/src/constants/strings.js`: gỡ `gradingDownloadFirst`, cập nhật `gradingConflictChanged` & `gradingConflictProcessing` (100% tiếng Anh, 0 tham chiếu chết).
  - `frontend/test/assignmentGrading.test.js` & `frontend/package.json`: thêm 4 unit test (`npm run test:grading`).
- **Tài liệu hợp đồng:** cập nhật `docs/api.md` (§AS-06 & §AS-07/08) và ghi chú CR tại `docs/tests/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md` (`GATE-STAB-03-02`).

## 2. Kết quả kiểm chứng
- **Backend (`cmd /c "mvn -B -o clean verify"`, JDK 17 offline, DB riêng `learnclass_cr_suite`):** **350/350 Đạt** (`0` fail, `0` error, `0` skip, biên dịch sạch không có `"Nothing to compile"`, `ddl-auto=validate` 14 JPA repo, `HHH90003004=false`).
- **Frontend (8 bộ test + `npm run build`):** **107/107 Đạt** (`103` test cũ + `4` test mới `test:grading`; `0` fail/skip; `npm run build` exit `0`).
- **Trình duyệt thật (host-verified trên production build `15199` → `18103` / `learnclass_cr_live` bật `activated_at` 1 lần):**
  - Mở `Past Deadline Direct Lab` submissions: ô `Score`/`Feedback`/`Save Grade` mở sẵn ngay (không còn `"Download the current file before saving a grade."`), chấm trực tiếp `8` → `200` (`8.00`) không cần tải file.
  - Nhấn `F5` tải lại trang → sửa trực tiếp `8 → 9` → `200` (`9.00`) không cần tải lại file (`after-direct-grading-1280.png`); nút tải tên file 112 ký tự vẫn tải `200` và 0 chồng lấn.
  - Đổi `stored_file_path` trên DB khi Teacher đang gõ `9.5`, chờ `6000ms` (qua 1 chu kỳ polling 5s) rồi bấm `Save Grade` → backend trả **`409 SUBMISSION_CHANGED`**, UI hiện `"The submission file has changed. Review the latest file and save the grade again."` và nạp lại bản mới (`9.00`).
  - Bảo toàn guard: `Future Deadline Locked Lab` vẫn khóa (`"Grading opens after the assignment deadline has passed."`), học sinh chưa nộp vẫn khóa (`"No submission to grade."`), `768×900` không tràn ngang (`right = 752.67 <= 768`).
  - Student `student1_cr`: `/assignments` hiện `9/10`, `/notifications` nhận đủ 2 thông báo `Score: 8/10` & `Score updated: 8/10 → 9/10` (`after-student-notifications-1280.png`), `0` console/pageerror, `0` lỗi tiếng Việt.

## 3. Dọn sạch & bảo toàn tài nguyên
- Đã dừng backend `18103`, preview `15199`, xóa `learnclass-cr-grade-pg` (`docker rm -fv`) và thư mục tạm `logs/cr-grading-direct/`.
- Xác nhận `docker ps -a` chỉ còn `learnclass-postgres`, `docker volume ls` chỉ còn `learning_management_app_pgdata`, `schema.sql` & `V001` giữ nguyên SHA-256, `git diff --check` exit `0`, `secretScan = PASS` (`summary.json`).
