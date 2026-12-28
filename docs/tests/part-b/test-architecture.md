# Kiến trúc tổ chức Code Test — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục test Phần B](README.md) · [Spec Phần B](../../part-b/spec.md) · [Plan Phần B](../../../plans/part-b/README.md) · [Kết quả](results.md)

Tài liệu này quy định **chính xác cách tổ chức mã kiểm thử tự động** theo 4 tầng để Agent Dev không viết test sơ sài, không bỏ sót biên bảo mật/cạnh tranh/múi giờ, và luôn đảm bảo mỗi script test mới được chạy trong quy trình hồi quy.

---

## 1. Bốn tầng kiểm thử bắt buộc

| Tầng | Công cụ / Thư mục | Mục tiêu bảo vệ | Quy tắc bắt buộc |
|---|---|---|---|
| **Tầng 1 — Backend Unit & Integration** | JUnit 5 + Spring Boot Test (`backend/src/test/java/com/learnclass/...`) | Quyền (`401`/`403`/`404`), validation (`400`), công thức `BigDecimal HALF_UP`, transaction rollback, lock-order concurrency, idempotency, cutoff. | Chạy trên DB UTF-8 riêng (`template0`, `UTF8`, `LOCALE 'C'`). Mỗi case có ít nhất 1 class Integration Test gọi HTTP thật (`MockMvc`/`TestRestTemplate`) + đối chiếu DB thật. Kết thúc mỗi case chạy `mvn clean verify` với `ddl-auto=validate` và `HHH90003004=false`. |
| **Tầng 2 — SQL / Migration Harness** | Python stdlib + `psql` (`docs/tests/part-b/harness/v002/`) | Tính tương đương 100% giữa `schema.sql` 15 bảng và đường nâng cấp `V001 → V002`, toàn vẹn dữ liệu cũ, ràng buộc SQL/cascade, bất biến `activated_at`. | Bắt buộc guard tên DB disposable (`learnclass_pb03_*`), không chấp nhận DB dev; xuất raw catalog JSON & hash trước–sau giống `harness/stab06/`. |
| **Tầng 3 — Frontend Pure-Logic Unit** | Node built-in `node --test` (`frontend/test/*.test.js`, **0 dependency mới**) | Transform API → UI, `0` vs `null`, múi giờ `GMT+7` trên 3 múi giờ `process.env.TZ`, `AbortController`/stale response, escape XSS `.txt`, `revokeObjectURL`, lọc trạng thái `G07`, chống trùng `Save & Publish`. | Mọi logic nghiệp vụ phức tạp ở UI phải tách thành hàm thuần trong `frontend/src/services/` hoặc `frontend/src/components/*.js` để test không cần DOM giả. Mọi file test mới phải khai báo script trong `frontend/package.json` và gộp vào `npm run test:all`. |
| **Tầng 4 — Trình duyệt thật (Browser Acceptance)** | Trình duyệt thật trên production build (`npm run build` + preview) | Tương tác chuột & bàn phím, focus/Escape, `F5`/relogin/đổi tài khoản, 0 console/pageerror, đo `scrollWidth <= innerWidth` ở `390`/`768`/`1105`/`1920`, ảnh trước–sau. | **Không** lấy test Tầng 1–3 thay cho kiểm trình duyệt thật. |

---

## 2. Quy ước `frontend/package.json`

Để tránh sót suite khi chạy hồi quy, ngay tại **Wave 1 (`LP-02`)** hoặc **Wave 2 (`PB-01`)**, bổ sung script tổng `test:all` vào `frontend/package.json` (chỉ thêm dòng trong `"scripts"`, **không** thêm bất kỳ dependency nào) và liên tục cập nhật khi thêm suite Phần B:

- Giữ nguyên toàn bộ 8 script hiện có (`test:auth`, `test:overview`, `test:stream`, `test:notifications`, `test:documents`, `test:quiz`, `test:progress`, `test:grading`).
- Bổ sung theo từng case:
  - `PB-01`: mở rộng `test:overview` chạy thêm `test/overviewHomeData.test.js`, `test/overviewDocumentsData.test.js`, `test/overviewResultsData.test.js`.
  - `PB-02`: thêm `test:polish` chạy `test/documentAutofill.test.js`, `test/assignmentSavePublish.test.js`, `test/quizPresets.test.js`.
  - `PB-04`: thêm `test:classes` chạy `test/classVisibility.test.js`.
  - `PB-05`: mở rộng `test:notifications` (`test/notificationData.test.js`).
  - `PB-06`: mở rộng `test:overview` (`test/globalStatusFilter.test.js`) và `test:documents` (`test/documentPreviewAndBatch.test.js`).
  - `test:all`: gọi `node --test test/*.test.js` để đảm bảo **100% file `*.test.js`** trong `frontend/test/` luôn được thực thi trong mỗi lượt chốt case.

---

## 3. Bản đồ File Code Test bắt buộc theo từng Case

### Wave 1 — Tiền quyết MVP (`LP-02`, `LP-03`, `LP-04`)

| Tầng | File code test bắt buộc | Kịch bản trọng tâm phải assert |
|---|---|---|
| BE Unit | `backend/src/test/java/com/learnclass/progress/ProgressStatsCalculatorTest.java` | `average` dùng `BigDecimal` `RoundingMode.HALF_UP` (kiểm `[0, 6.67] → 3.34`, `[0, 8] → 4.00`, biên `.005` như `[1.00, 1.01, 1.01]`, `[3.33, 3.34] → 3.34`); `max`/`min` có điểm `0`; tập rỗng trả `null` cả 3 chỉ số; loại `NOT_SUBMITTED`/`MISSING`/`SUBMITTED` chưa chấm khỏi mẫu số điểm. |
| BE Integration | `backend/src/test/java/com/learnclass/progress/AssignmentProgressIntegrationTest.java` | `401` không token, `403` Teacher ngoài lớp / Student, `400` sai/thiếu `type`/`id`, `404` lớp mất / bài Draft / bài khác lớp; lọc `joinedAt <= currentDeadline` (biên bằng & `+1µs`); 4 trạng thái `NOT_SUBMITTED`/`SUBMITTED`/`GRADED`/`MISSING` + `PROCESSING` (`onTimeProcessing=true` chưa tính vào `completed`/`submitted`, sau commit tăng `6→7`); sửa điểm `8→0` phản ánh ngay cả row lẫn `stats`; không lộ `storedFilePath`. |
| BE Integration (mở rộng) | `backend/src/test/java/com/learnclass/quiz/QuizProgressIntegrationTest.java` | Kiểm bổ sung object `stats` (`eligible`, `completed`, `incomplete`, `submitted=null`, `graded=null`, `average`/`max`/`min` với `0` và `6.67`, `IN_PROGRESS` chưa tính vào `completed`, rỗng trả `null`). |
| FE Unit (mở rộng) | `frontend/test/assignmentProgress.test.js`, `frontend/test/quizProgress.test.js` | Đọc `stats` trực tiếp từ server (không tính lại bằng float JS), format `null → "—"`, `0 → "0.00"`, xử lý `PROCESSING`, giữ kiểm `GMT+7` trên 3 múi giờ `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`. |

### Wave 2 — Toàn cục & Polish (`PB-01`, `PB-02`)

| Tầng | File code test bắt buộc | Kịch bản trọng tâm phải assert |
|---|---|---|
| FE Unit (`PB-01`) | `frontend/test/overviewDocumentsData.test.js` | Fan-out giới hạn đồng thời `<= 4`, lọc lớp, partial error 1 lớp không biến thành Empty, `Retry` chỉ gọi lớp lỗi, `AbortController` hủy request cũ khi đổi filter/account. |
| FE Unit (`PB-01`) | `frontend/test/overviewHomeData.test.js` | Recent Activity cắt đúng top 15 theo `publishedAt ?? createdAt` & tie-break `STAB-09` (ẩn Draft với Student, không lấy Deadline); Upcoming Deadlines cắt top 6 theo `deadline > serverTime` (Student loại bài `SUBMITTED`/`GRADED`); format `GMT+7` ở 3 múi giờ. |
| FE Unit (`PB-01`) | `frontend/test/overviewResultsData.test.js` | Student: `0.00` khác `Awaiting grade`, sắp xếp ổn định; Teacher: đọc nguyên `stats.completed`/`stats.eligible`/`stats.average` từ `LP-01..04`, `null → "—"`; 0 import `legacyOverviewService`/`mock/db.js`. |
| FE Unit (`PB-02`) | `frontend/test/documentAutofill.test.js` | Chọn file lần đầu điền `Title` bỏ đuôi mở rộng (`a.b.pdf → a.b`), chọn file khác khi chưa sửa tay tự cập nhật, sau khi người dùng gõ tay thì **không** ghi đè. |
| FE Unit (`PB-02`) | `frontend/test/assignmentSavePublish.test.js` | `Save & Publish` khi Publish lỗi trả về `draftId` để lần bấm lại gọi `saveDraft(draftId)` + `publishDraft(draftId)` thay vì `createDraft` lần 2 (chống tạo trùng); chặn double-submit. |
| FE Unit (`PB-02`) | `frontend/test/quizPresets.test.js` | Preset `15/30/45/60/90` cập nhật đúng ô nhập; nhập tay `1..180` hợp lệ; bị khóa khi `attemptCount > 0` (`QZ-11`). |

### Wave 3 — `V002` & Mở rộng (`PB-03`, `PB-04`, `PB-05`, `PB-06`)

| Tầng | File code test bắt buộc | Kịch bản trọng tâm phải assert |
|---|---|---|
| SQL Harness (`PB-03`) | `docs/tests/part-b/harness/v002/{db_tools.py, verify_v002_migration.py, verify_v002_constraints.py}` | Xem chi tiết tại [harness/v002/README.md](harness/v002/README.md): so sánh 100% `shape()` 15 bảng giữa `fresh` và `V001 → V002`, bảo toàn hash dữ liệu cũ & `activated_at` microsecond, replay rejection, late DDL rollback, `ON DELETE CASCADE` khi xóa lớp rỗng, 2 nhánh `CHECK` của `notification_event`. |
| BE Integration (`PB-04`) | `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java` | `POST/DELETE /classes/{id}/hide` idempotent (`204`), `401` khách, `403` ngoài lớp, `404` lớp không tồn tại; `GET /classes` mặc định loại lớp ẩn của chính mình nhưng không ảnh hưởng user khác; `includeHidden=true` trả đủ kèm `hidden`; truy cập trực tiếp `/classes/{id}` vẫn `200`; `CL-05` xóa lớp rỗng đã ẩn giữ nguyên `200 OK` và tự dọn `user_hidden_class`. |
| FE Unit (`PB-04`) | `frontend/test/classVisibility.test.js` | Phân tách danh sách Active vs Hidden classes, toggle Hide/Unhide, dọn sạch state khi đổi tài khoản. |
| BE Integration (`PB-05`) | `backend/src/test/java/com/learnclass/notification/TeacherNotificationIntegrationTest.java` | Student nộp Assignment lần đầu tạo đúng 1 `ASSIGNMENT_SUBMITTED` cho Teacher chủ lớp; thay file lần 2 **không** tạo thêm; Student join lớp tạo đúng 1 `CLASS_MEMBER_JOINED`, join lặp **không** tạo trùng; 2 Student khác nhau tạo 2 event riêng; `activated_at IS NULL` không tạo event & không backfill khi bật; fault-injection rollback không tạo event giả; concurrent join/submit không deadlock lock order. |
| BE Integration (`PB-05`) | `backend/src/test/java/com/learnclass/notification/NotificationMarkAllReadIntegrationTest.java` | `PATCH /notifications/read-all` cập nhật đúng mục `read_at IS NULL` của `currentUser` (cả Student & Teacher), giữ nguyên `read_at` cũ của mục đã đọc, bỏ qua `recipientId`/`readAt` giả trong body, không ảnh hưởng tài khoản khác, `401` khi chưa login; thông báo mới phát sinh sau `read-all` vẫn ở trạng thái `unread`. |
| BE Integration (cập nhật có kiểm soát) | `backend/src/test/java/com/learnclass/notification/NotificationTargetGuardAndTeacherEmptyIntegrationTest.java` | Cập nhật theo **Ma trận Test Cũ Bị Ảnh Hưởng**: Teacher nhận đúng 2 event mới + resolve target `ASSIGNMENT`/`CLASS` + masking `404` khi bài/lớp xóa; **giữ nguyên** assertion Teacher không nhận sự kiện do chính mình làm và `403` cross-account. |
| FE Unit (`PB-05`) | Mở rộng `frontend/test/notificationData.test.js` | Format tiếng Anh cho `ASSIGNMENT_SUBMITTED` & `CLASS_MEMBER_JOINED`, build target route `/classes/{id}/assignments?assignmentId=...` & `/classes/{id}/members`, `markAllRead` không giả đã đọc khi lỗi `500`. |
| FE Unit (`PB-06`) | `frontend/test/globalStatusFilter.test.js` | Phân nhóm `G07` (`Upcoming`, `Past due`, `Submitted / Returned`, `Ready to grade`, `Draft`) theo `serverTime` (không dùng `Date.now()`), kết hợp lọc lớp. |
| FE Unit (`PB-06`) | `frontend/test/documentPreviewAndBatch.test.js` | Nhận diện loại preview (`.txt`/`.pdf`/`.docx`), không dùng sample giả, kiểm trình tự batch upload nhiều file (2 hợp lệ + 1 sai định dạng/quá 10 MB trả báo cáo lỗi riêng từng file không bỏ dở file hợp lệ). |

---

## 4. Quy tắc viết Test chống "Test Hình Thức"

- **Cấm** viết test chỉ kiểm tra xem chuỗi `STRINGS.*` có tồn tại mà không kiểm hành vi thật.
- **Cấm** dùng mock producer/mock DB cho các ca cần chứng minh transaction/rollback/lock order ở Backend (`LP-02..04`, `PB-04`, `PB-05`) — phải chạy trên PostgreSQL UTF-8 thật.
- **Cấm** bỏ qua kiểm chứng lỗi (`400`/`401`/`403`/`404`/`500`) hoặc bỏ qua dọn tài nguyên/DB thử sau khi test kết thúc.
