# PB-05 — Notifications mở rộng (Sự kiện Teacher in-app & `Mark all as read`)

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-05-notifications-ext.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §6 (`AC-PB-NOTI-01`, `AC-PB-NOTI-02`), [API Contract](../../docs/api.md) §PART-B.3.
- **Cần trước:** [PB-03](pb-03-v002-migration.md).
- **Đầu ra:** Teacher chủ lớp nhận thông báo in-app khi Student nộp Assignment lần đầu (`ASSIGNMENT_SUBMITTED`) hoặc tham gia lớp (`CLASS_MEMBER_JOINED`) sau cutoff; cả Student và Teacher dùng được `PATCH /api/v1/notifications/read-all` trên `/notifications`.
- **Ước tính cơ sở:** 5–8 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Backend: `com.learnclass.notification.*` (`NotificationType`, `NotificationEventStore`, `NotificationService`, `NotificationController`, target resolver), `SubmissionService.submit`, `ClassService.joinClass`
- Backend test mới: `TeacherNotificationIntegrationTest.java`, `NotificationMarkAllReadIntegrationTest.java`
- Backend test cũ cập nhật có kiểm soát: `NotificationTargetGuardAndTeacherEmptyIntegrationTest.java` (theo **Ma trận Test Cũ Bị Ảnh Hưởng** trong [docs/tests/part-b/README.md](../../docs/tests/part-b/README.md) — giữ nguyên mọi assertion chống actor tự nhận & cách ly giữa các lớp)
- Frontend: `frontend/src/services/notificationService.js`, `frontend/src/services/notificationData.js`, `frontend/src/pages/NotificationsPage.jsx`, `frontend/src/styles/notifications.css`, `frontend/src/constants/strings.js`
- Frontend test: mở rộng `frontend/test/notificationData.test.js`

Không làm realtime (WebSocket/SSE), email, push, xóa thông báo, hay backfill trước cutoff. Giữ nguyên 100% quy tắc `STAB-10/11` (write-once `activated_at`, `DbClock`, `FOR SHARE`, thứ tự khóa `class → resource → submission/membership`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-05.01` | Gắn producer trong cùng transaction & đúng lock order cho (1) `SubmissionService.submit` khi `created == true` (`ASSIGNMENT_SUBMITTED` → Teacher chủ lớp) và (2) `ClassService.joinClass` khi tạo `ClassMember` mới (`CLASS_MEMBER_JOINED` → Teacher chủ lớp); viết `TeacherNotificationIntegrationTest.java` kiểm cutoff, fault-injection rollback, join lặp, thay file không sinh trùng và lock order. | Không event giả khi rollback, không trùng khi join lặp/thay file, không backfill trước cutoff, 2 học sinh khác nhau tạo 2 event riêng. | `GATE-PB-05-01` |
| `PB-05.02` | Mở rộng `GET /notifications`, `PATCH /{id}/read`, `GET /{id}/target` cho cả Teacher chủ lớp (target `ASSIGNMENT` → Submissions, `CLASS` → Members, masking `UNAVAILABLE` khi lớp/bài bị xóa) và cập nhật có kiểm soát `NotificationTargetGuardAndTeacherEmptyIntegrationTest.java`. | Teacher đọc/mark-read/resolve target đúng quyền; mất quyền/bài bị xóa trả `404`/`403` generic; không lộ lớp Teacher khác; không gửi cho actor. | `GATE-PB-05-02` |
| `PB-05.03` | Triển khai `PATCH /api/v1/notifications/read-all` (`COALESCE(read_at, clock_timestamp())` chỉ cho `currentUser`, bỏ qua body client, trả `{ updatedCount, unreadCount, serverTime }`); viết `NotificationMarkAllReadIntegrationTest.java` kiểm isolation, bảo toàn `read_at` cũ và race với thông báo mới. | Chỉ đánh dấu mục chưa đọc của chính tài khoản gọi, giữ nguyên `read_at` cũ, không tác động tài khoản khác, bền sau restart. | `GATE-PB-05-03` |
| `PB-05.04` | Cập nhật Frontend (`notificationService.js`, `notificationData.js`, `NotificationsPage.jsx`) hiển thị 2 event Teacher tiếng Anh, mở đúng đích, thêm nút **Mark all as read** (disable khi `unreadCount === 0`, xử lý lỗi 500 không giả đã đọc); mở rộng `notificationData.test.js`, chạy full BE/FE suite và kiểm trình duyệt thật `TC-PB-13`, `TC-PB-14`. | Full BE/FE suite xanh + trình duyệt thật đạt trọn luồng Teacher & Student, F5/relogin, lỗi 500 & 404 masking. | `GATE-PB-05-04` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** (`GATE-PB-05-01`..`04`) trong [file test của task](../../docs/tests/part-b/gates/pb-05-notifications-ext.md), đủ 2 class integration test mới + mở rộng `notificationData.test.js`, full BE/FE suite xanh và bằng chứng trình duyệt thật `TC-PB-13`/`TC-PB-14`.

## 4. Khi có vấn đề và bàn giao

Dừng ngay nếu phát hiện deadlock lock-order, sự kiện backfill trước cutoff, hoặc vỡ test `STAB-10` ngoài danh mục được phép cập nhật; báo Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
