# Test PB-05 — Notifications mở rộng (Sự kiện Teacher in-app & `Mark all as read`)

[Plan PB-05](../../../../plans/part-b/pb-05-notifications-ext.md) · [Spec Phần B](../../../part-b/spec.md) · [18 TC](../cases.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 4 phép kiểm (`GATE-PB-05-01`..`04`) bên dưới. Phải đạt cả 4 GATE cùng 2 class integration test mới, cập nhật có kiểm soát test cũ, mở rộng `notificationData.test.js` và kiểm trình duyệt thật mới qua `PB-05`.

**Ranh giới:** Không làm realtime, email, push, xóa thông báo hay backfill. Giữ nguyên 100% write-once cutoff `activated_at`, `DbClock`, `FOR SHARE`, lock order `class → resource → submission/membership` và toàn bộ 5 sự kiện Student của `STAB-10/11`.

## GATE-PB-05-01 — Producer sự kiện Teacher, Cutoff, Rollback & Lock Order

- **Đối chứng:** `TC-PB-13` (producer); `AC-PB-NOTI-01`.
- **Code test bắt buộc:** `backend/src/test/java/com/learnclass/notification/TeacherNotificationIntegrationTest.java`.
- **Cách kiểm:** Qua API nghiệp vụ thật trên DB UTF-8 (có kiểm cả trước và sau bật `activated_at` 1 lần): S1 join Lớp A (lần 1 & join lặp lần 2), S2 nộp Assignment lần đầu (và thay file lần 2), S3 join Lớp A (kiểm 2 học sinh tạo 2 event riêng); fault-injection rollback ở bước nộp bài & join lớp; concurrent join/submit kiểm không deadlock lock order.
- **Mong đợi để Đạt:** Trước cutoff: 0 event & 0 backfill khi bật. Sau cutoff: Teacher A nhận đúng 1 `CLASS_MEMBER_JOINED` cho S1, 1 cho S3 và 1 `ASSIGNMENT_SUBMITTED` cho S2; join lặp, thay file, rollback và thao tác của chính Teacher tạo **0** event; 0 deadlock.

## GATE-PB-05-02 — Target Guard Teacher, Masking & Cập nhật có kiểm soát Test cũ

- **Đối chứng:** `TC-PB-13` (target & guard); `AC-PB-NOTI-01`; Ma trận Test Cũ Bị Ảnh Hưởng.
- **Code test bắt buộc:** cập nhật có kiểm soát `backend/src/test/java/com/learnclass/notification/NotificationTargetGuardAndTeacherEmptyIntegrationTest.java`.
- **Cách kiểm:** Teacher A gọi `GET /notifications`, `PATCH /{id}/read`, `GET /{id}/target` khi Assignment/Lớp còn tồn tại và sau khi xóa; Teacher B ngoài lớp thử đọc/mark-read/resolve ID của Teacher A; Teacher A tự upload/Publish/chấm bài.
- **Mong đợi để Đạt:** Target còn quyền trả `200` (`ASSIGNMENT` / `CLASS`), sau xóa trả `404` generic + masking `"Content unavailable"` và giữ `Read`; Teacher B nhận `403`; Teacher A không tự nhận thông báo thao tác của chính mình; toàn bộ 5 event Student cũ vẫn Đạt 100%.

## GATE-PB-05-03 — API `PATCH /api/v1/notifications/read-all`, Isolation & Race

- **Đối chứng:** `TC-PB-14` (API); `AC-PB-NOTI-02`.
- **Code test bắt buộc:** `backend/src/test/java/com/learnclass/notification/NotificationMarkAllReadIntegrationTest.java`.
- **Cách kiểm:** S1 có 1 mục đã đọc (`read_at = T0`) + 3 unread, S2 có 2 unread; gọi `PATCH /notifications/read-all` chưa login (`401`), gọi bằng S1 (kèm thử gửi `recipientId`/`readAt` giả trong body); kiểm DB & gọi lại bằng Teacher A; phát sinh 1 thông báo mới cho S1 sau `read-all`.
- **Mong đợi để Đạt:** S1 cập nhật đúng 3 mục (`updatedCount=3, unreadCount=0`), mục cũ giữ nguyên `read_at = T0` tới microsecond, 2 mục của S2 giữ `read_at IS NULL`, body giả bị bỏ qua, thông báo mới sau `read-all` vẫn là `unread`.

## GATE-PB-05-04 — Giao diện `/notifications`, Kiểm trình duyệt thật & Hồi quy

- **Đối chứng:** `TC-PB-13`, `TC-PB-14` (UI & E2E); `AC-PB-NOTI-01`, `AC-PB-NOTI-02`.
- **Code test bắt buộc:** mở rộng `frontend/test/notificationData.test.js` + `npm run test:all` + `npm run build` + `mvn clean verify` toàn backend.
- **Cách kiểm:** Kiểm trình duyệt thật trên production build: Teacher A thấy 2 thông báo tiếng Anh mới, click chuột/bàn phím mở đúng `/classes/{id}/members` và Submissions, kiểm masking `404` khi xóa tài nguyên; S1 & Teacher A bấm **Mark all as read** khi API lỗi `500` (giữ unread + lỗi tiếng Anh) rồi khi thành công (`unreadCount = 0`, bền sau F5/relogin, không ảnh hưởng S2).
- **Mong đợi để Đạt:** 100% BE/FE tests + build PASS, trình duyệt thật đạt trọn `TC-PB-13` & `TC-PB-14`, 0 console/pageerror, 100% tiếng Anh.

## Ghi kết quả và xử lý lỗi

Ghi kết quả từng GATE, lệnh test, readback DB và ảnh đối chiếu vào `evidence/part-b.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Gặp lỗi hoặc phát hiện phá test bảo mật cũ → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
