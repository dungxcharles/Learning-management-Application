# Báo cáo bước STAB-10.01 — Tầng lưu trữ, ánh xạ JPA và API Notifications list/mark-read

- **Task/step và lượt:** `STAB-10` / `STAB-10.01` / `run-01`
- **Người thực hiện và thời gian (UTC+07:00):** Antigravity (AI); bắt đầu `2026-12-19T16:37:00+07:00`, kết thúc kiểm kỹ thuật `2026-12-19T16:52:34+07:00`, hoàn thiện tài liệu `2026-12-19T16:55:00+07:00`
- **Branch/HEAD:** `codex/stab09-complete`, nền HEAD `1e06b60` (làm việc trực tiếp trên nhánh, chưa commit/push/merge)
- **Nguồn/diff/build trước và sau:**
  - Trước sửa: HEAD `1e06b60`, JAR baseline `d5a31a11fb1a87b3...` ([before-api.json](before-api.json))
  - Sau sửa: HEAD `1e06b60` + sửa 1 file `backend/src/main/java/com/learnclass/assignment/Submission.java`, thêm 18 file main trong `com.learnclass.notification` và 2 lớp test mới (`NotificationCursorTest`, `NotificationStorageAndApiIntegrationTest`); JAR sau sửa SHA-256 `ed1f480ce81f07258dcb7996f0ca92677da6ee2fa63fe61d14c511b90b9a5843` ([source-manifest.json](source-manifest.json), [source-diff.patch](source-diff.patch)). Ba file bất biến `schema.sql`, `V001__stabilization_publish_notifications.sql`, `pom.xml` giữ nguyên SHA-256.
- **Môi trường thử riêng:** Docker PostgreSQL 16 (`learnclass-stab10-01-pg`, `postgres:16-alpine`) tại `127.0.0.1:15437` với 2 DB UTF-8 sạch `LOCALE 'C'` (`learnclass_stab10_01` 14 bảng cho runtime/restart và `learnclass_stab10_suite` cho Maven verify); backend thử độc lập tại `127.0.0.1:18096`; build trên bản sao đã đối chiếu SHA-256 `193/193` file tại `logs/stab10-01/` (JDK 17, Maven 3.10.1 offline). Không đụng `backend/target` hay dịch vụ người dùng (`learnclass-postgres`:5432, Windows Postgres:5433, backend:8080/PID27168, frontend:5173/PID12484).
- **Vai trò/tài khoản thử và fixture:** `stab10_teacher` (`id=1`, `TEACHER`), `stab10_s1` (`id=2`, `STUDENT`), `stab10_s2` (`id=3`, `STUDENT`) trên lớp thử `id=1` (`STAB-10.01 Notification Fixture Class`), Document `id=1`, Assignment Published `id=1`, Submission `id=1` (thuộc `S1`, `grade_revision=2`). Fixture 4 `notification_event` + 5 `notification` (`4` cho `S1`, `1` cho `S2`) được chèn trực tiếp vào DB thử riêng để kiểm lưu trữ/API của `STAB-10.01` (**chưa chứng nhận producer STAB-10.02 / NOTI-01..08**).
- **Mốc server/cutoff:** `notification_state` trên DB thử giữ nguyên `(id=1, activated_at=NULL)` (không bật cutoff trên DB người dùng hay trong bước 10.01). Giờ server lấy bằng PostgreSQL `clock_timestamp()` UTC độ chính xác microsecond.
- **Phạm vi file và thay đổi giữ nguyên:** chỉ xử lý `com.learnclass.notification`, `Submission.gradeRevision`, và hồ sơ STAB-10.01; không sửa producer Document/Quiz/Assignment/Grading/Join-Leave, không làm `GET /target` hay UI STAB-11.
- **Bản Word của đúng step/lượt:** [report.docx](report.docx)
- **Kiểm Word:** xem [document-validation.json](document-validation.json) — chuyển đổi PDF bằng container LibreOffice headless đã ghim (`gotenberg/gotenberg@sha256:b0f364e7dbb06901a48d3663dbd332d0f87d7cdfb45c024a01bba5bb771fdb62`, `--network none`, mount chỉ đọc báo cáo/font), rasterize từng trang bằng Ghostscript headless và đã xem đủ mọi trang bản cuối (`desktopAutomationUsed: false`, `secretScan: PASS`).

## 1. Mục tiêu, yêu cầu và phạm vi

- **Vấn đề / bước cần thực hiện:** `STAB-10.01` — triển khai tầng lưu trữ/ánh xạ JPA khớp DDL 14 bảng đã duyệt ở `STAB-06` và hai endpoint `/api/v1/notifications` (list phân trang keyset) cùng `PATCH /api/v1/notifications/{id}/read` (đánh dấu đã đọc idempotent bằng giờ DB server) với phân quyền chặt theo phiên JWT.
- **Nguồn Spec / AC / hợp đồng:**
  - [Spec STAB v1.1](../../../../../docs/stabilization/spec.md) (§6, §7.3; liên quan `AC-NOTI-03`, `AC-NOTI-05`, `AC-NOTI-06` ở phần API/lưu trữ — chưa chốt AC sản phẩm toàn luồng)
  - [API STAB-06.02](../../../../../docs/api.md) và [ERD STAB-06.02](../../../../../docs/erd.md)
  - [Plan STAB-10](../../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md) và [Test STAB-10](../../../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md)
  - DDL nguồn bất biến: `backend/src/main/resources/schema.sql`, `backend/src/main/resources/db/migration/V001__stabilization_publish_notifications.sql`
- **GATE / TC và các biến thể bắt buộc của step:** duy nhất **`GATE-STAB-10-01`** (1/6 GATE của STAB-10), đối chứng phần API/lưu trữ của `TC-STAB-NOTI-12` và `TC-STAB-NOTI-09`:
  1. Chưa login / token vô hiệu / token đã logout gọi `GET /notifications` và `PATCH /notifications/{id}/read` → `401`.
  2. Teacher gọi `GET /notifications` → `200` rỗng (`items=[]`, `unreadCount=0`, `nextCursor=null`, `serverTime`); gọi `PATCH /notifications/{id}/read` → `403`.
  3. Validate `limit` (`1..100`) và `cursor` opaque → `400 VALIDATION_ERROR` khi sai phạm vi/định dạng.
  4. Keyset pagination theo `occurred_at DESC, notification.id DESC` (kể cả hòa timestamp), đối chiếu cấu trúc item và target guard (`AVAILABLE` vs `UNAVAILABLE` / `"Content unavailable"`, giữ nguyên điểm `0.00` khác `null`).
  5. Cách ly chéo tài khoản: `S2` gọi `GET` (kể cả truyền `cursor` thật và `recipientId` giả của `S1`) chỉ nhận mục của `S2`; `S2` gọi `PATCH` với `id` của `S1` (kèm body chứa `recipientId`/`readAt` giả) → `403`, không đổi `read_at` của `S1`.
  6. `S1` gọi `PATCH` với `id` không tồn tại → `404`.
  7. `S1` có `>= 2` unread → `PATCH` đúng 1 mục (bỏ qua body giả) → `read_at != null` giờ server DB, `unreadCount` giảm đúng 1, mục khác và `S2` vẫn unread; gọi lại `PATCH` lần 2 giữ nguyên `read_at` lần đầu (`COALESCE(read_at, clock_timestamp())`).
  8. Restart backend và login lại `S1`/`S2`/Teacher → API và truy vấn DB trực tiếp xác nhận `read_at` bền vững, không đổi mục khác/account khác.
  9. ORM `ddl-auto=validate` 14 bảng, suite test backend, giữ nguyên `schema.sql`/`V001`/`pom.xml`, rà log không lộ mật khẩu/JWT.
- **Ranh giới nghiệm thu:** chỉ chốt `GATE-STAB-10-01` (1/6 GATE). **Không** triển khai producer (`STAB-10.02`), không sửa luồng nghiệp vụ Document/Quiz/Assignment/Grading/Join-Leave, không làm `GET /target` (`STAB-10.04`), không chốt `AC-NOTI-01..06` hay phần trình duyệt `NOTI-09/12` (`STAB-11`).
- **Điều kiện vào đã kiểm:** `STAB-06` (4/4 GATE) và `STAB-09` (4/4 GATE) đã chốt; nhánh `codex/stab09-complete` sạch tại `1e06b60`; môi trường thử riêng đã xác minh trong [before-environment.json](before-environment.json) và kế hoạch kiểm lập trước khi sửa tại [test-plan.json](test-plan.json).

## 2. Hiện trạng trước sửa

- **Thao tác / cách tái hiện:** đóng gói JAR sạch từ HEAD `1e06b60` trong `logs/stab10-01/baseline-build`, khởi chạy trên `127.0.0.1:18096` nối DB UTF-8 14 bảng `learnclass_stab10_01`, đăng ký/đăng nhập `stab10_teacher`, `stab10_s1`, `stab10_s2`, tạo lớp/Document/Assignment Published/Submission và chèn 5 row fixture `notification` chưa đọc (`read_at = NULL`), sau đó gọi các request `GET /api/v1/notifications` và `PATCH /api/v1/notifications/{id}/read`.
- **Kết quả mong đợi sau triển khai:** endpoint trả đúng `200`/`400`/`401`/`403`/`404` và lưu bền `read_at` theo hợp đồng `STAB-06.02`.
- **Actual trước sửa:** package `com.learnclass.notification` chưa tồn tại và `Submission` chưa ánh xạ cột `grade_revision`. Request chưa đăng nhập bị `SecurityConfig` chặn `401 UNAUTHORIZED`; toàn bộ 6 request đã đăng nhập (`Teacher`, `S1`, `S2`) tới `GET /api/v1/notifications` và `PATCH /api/v1/notifications/4/read` đều trả `404 NOT_FOUND`. Cả 5 hàng fixture trong bảng `notification` giữ `read_at = NULL`, `notification_state = (1, NULL)`.
- **Ảnh gốc và log trước sửa:** ảnh dưới được render trực tiếp từ log API/DB thực `before-api.json` (ghi rõ `NOT application UI`, không dựng giao diện).

| TC / biến thể | Vai trò và fixture | Công cụ | Thời điểm chụp | Ảnh trước và log gốc |
|---|---|---|---|---|
| `GATE-STAB-10-01` baseline (8 probe HTTP + readback DB) | `anonymous`, `stab10_teacher`, `stab10_s1` (4 unread), `stab10_s2` (1 unread) trên `learnclass_stab10_01` | Python HTTP probe + `psql` + Pillow log renderer | `2026-12-19T16:39:25+07:00` | [before-api.png](before-api.png) · [before-api.json](before-api.json) |

![Trước triển khai; GATE-STAB-10-01; API/DB thực tại HEAD 1e06b60 trên 127.0.0.1:18096 và learnclass_stab10_01; nguồn before-api.json (NOT application UI); chụp 2026-12-19T16:39:25+07:00; 1240 × 690 px.](before-api.png)

## 3. Thay đổi đã thực hiện

1. **Ánh xạ `Submission.gradeRevision`:** thêm field `grade_revision` (`BIGINT NOT NULL`, mặc định `0L`) và getter vào `Submission.java` để Hibernate `ddl-auto: validate` ánh xạ đầy đủ bảng `submission` trong schema 14 bảng mà không đổi bất kỳ logic chấm điểm hay constructor hiện có nào.
2. **Tầng lưu trữ JPA `com.learnclass.notification`:** thêm 5 enum (`NotificationType`, `NotificationSourceType`, `NotificationEventFamily`, `NotificationTargetType`, `NotificationTargetState`), 3 entity (`NotificationState`, `NotificationEvent`, `Notification`) khớp đúng kiểu/ràng buộc DDL (`SMALLINT`, `UUID`, `NUMERIC(4,2)`, `TIMESTAMPTZ`, unique constraints) và 3 repository (`NotificationStateRepository`, `NotificationEventRepository`, `NotificationRepository`).
3. **Phân trang keyset & cursor opaque (`NotificationCursor`):** mã hóa URL-safe Base64 không chứa thông tin tài khoản (`v1:<epochSecond>:<nano>:<id>`), kiểm tra chặt chẽ định dạng/biên/canonical và ném `400 VALIDATION_ERROR` với `fieldErrors.cursor` nếu sai. Query JPQL dùng `JOIN FETCH n.event e` theo thứ tự `e.occurredAt DESC, n.id DESC` và luôn khóa `WHERE n.recipientId = :recipientId` từ phiên đăng nhập.
4. **Dịch vụ & Controller (`NotificationService`, `NotificationController`):**
   - `GET /api/v1/notifications?limit=20&cursor=...`: validate `limit` trong `1..100` và `cursor`, đọc `serverTime` từ PostgreSQL `SELECT clock_timestamp()`. Teacher nhận `200` rỗng (`items=[]`, `unreadCount=0`, `nextCursor=null`). Student đọc riêng mục của mình kèm kiểm tra quyền sống (`Document`/class membership, `Quiz` Published + `EligibilityPolicy`, `Assignment` Published, `Submission` owner cho mục điểm); mục mất quyền/nguồn bị xóa trả `targetState=UNAVAILABLE`, `title="Content unavailable"`, `className/target/scoreBefore/scoreAfter=null` và vẫn tính `unreadCount` + cho phép đánh dấu đã đọc.
   - `PATCH /api/v1/notifications/{id}/read`: không khai báo `@RequestBody` nên bỏ qua mọi `recipientId`/`readAt` từ body; kiểm vai trò `STUDENT` trước khi tra DB (`Teacher` luôn `403`), kiểm tồn tại (`404`) và kiểm chủ sở hữu (`403` nếu thuộc người nhận khác), sau đó cập nhật nguyên tử `UPDATE notification SET read_at = COALESCE(read_at, clock_timestamp()) WHERE id = :id AND recipient_id = :recipientId`.
5. **Test tự động:** thêm `NotificationCursorTest` (13 unit test) và `NotificationStorageAndApiIntegrationTest` (6 integration test trên PostgreSQL thật bao phủ ORM validate 14 bảng, 401/revoked token, Teacher empty/403, 400 validation, keyset pagination + hòa timestamp, redaction `UNAVAILABLE` + điểm `0.00`, cách ly S2/S1, 404, idempotency và concurrent PATCH).

| File / nhóm thay đổi | Nội dung sửa | Đáp ứng yêu cầu STAB-10.01 | Đối chiếu |
|---|---|---|---|
| `backend/src/main/java/com/learnclass/assignment/Submission.java` | Thêm ánh xạ cột `grade_revision` (`long`, mặc định `0L`) và getter | Khớp DDL 14 bảng cho ORM validate, giữ nguyên logic chấm bài | [source-diff.patch](source-diff.patch) |
| `backend/src/main/java/com/learnclass/notification/*` (18 file main) | 5 enum, 3 JPA entity, 3 repo, `NotificationCursor`, 4 DTO record, `NotificationService`, `NotificationController` | Đáp ứng đầy đủ hợp đồng `GET /notifications` và `PATCH /notifications/{id}/read` (STAB-06.02) | [source-manifest.json](source-manifest.json) |
| `backend/src/test/java/com/learnclass/notification/*` (2 file test) | `NotificationCursorTest` (13 test) + `NotificationStorageAndApiIntegrationTest` (6 test) | Bảo vệ cursor, ORM validate 14 bảng, phân quyền, redaction, idempotency & concurrency | [backend-tests.txt](backend-tests.txt) |

- **Quyết định chốt / phần giữ nguyên:** giữ nguyên hợp đồng `STAB-06.02` đã duyệt ngày 09/12/2026; không sửa `schema.sql`, `V001`, `pom.xml`, không thêm dependency, không sửa producer hay UI.

## 4. Kết quả sau và đối chiếu ảnh

- **Bản code/build và thời điểm kiểm sau:** bản sao đã đối chiếu khớp `193/193` file nguồn (`stagedCopyMismatches: []`), JAR SHA-256 `ed1f480ce81f07258dcb7996f0ca92677da6ee2fa63fe61d14c511b90b9a5843`, kiểm live API và restart lúc `2026-12-19T16:52:20+07:00`.
- **Thao tác lặp lại & tương đương điều kiện:** chạy trên **đúng cùng DB thử `learnclass_stab10_01` và đúng 5 hàng fixture** đã ghi trong `before-api.json` (chưa hề reset hay tạo DB mới giữa trước và sau), cùng cổng `127.0.0.1:18096` và cùng 3 tài khoản thử.
- **Actual sau sửa:**
  - **18/18 phép kiểm live API Đạt:** 401 cho anonymous & JWT sai; Teacher nhận `200` rỗng và `403` khi PATCH; validation `limit=0`, `limit=101`, `cursor` hỏng trả `400 VALIDATION_ERROR`; phân trang `limit=2` trả đúng thứ tự `[4, 3]` rồi `[2, 1]` (hòa timestamp `T2` ưu tiên `id=3 > id=2`), mục Quiz bị xóa `id=3` trả `targetState=UNAVAILABLE`, `title="Content unavailable"`, `className/target/score=null`, mục điểm `0.00` giữ nguyên `scoreAfter=0`; `S2` gửi `recipientId` giả và `cursor` thật của `S1` chỉ thấy mục `id=5` của chính mình và bị `403` khi PATCH `id=4` của `S1`; `S1` PATCH `99999999` trả `404`; `S1` PATCH `id=4` kèm body giả `{recipientId: 3, readAt: "2020-01-01T00:00:00Z"}` trả `200` với `readAt = 2026-12-19T09:52:07.814645Z` (giờ DB server), `unreadCount` giảm `4 -> 3`, gọi PATCH lại sau 120 ms giữ nguyên chính xác `2026-12-19T09:52:07.814645Z`, các mục `[3, 2, 1]` của `S1` và `[5]` của `S2` vẫn chưa đọc.
  - **6/6 phép kiểm sau restart backend Đạt:** dừng hẳn tiến trình JVM và khởi động lại trên `18096`, login mới `S1`/`S2`/Teacher xác nhận `S1` vẫn `unreadCount=3` và `id=4` giữ nguyên `2026-12-19T09:52:07.814645Z` khớp chính xác truy vấn PostgreSQL trực tiếp; logout `S2` vô hiệu hóa JWT trả `401`; `notification_state` giữ `(1, NULL)`; rà 2 file log runtime trả `0` kết quả lộ mật khẩu/JWT.

| TC / biến thể | Điều kiện đối chiếu | Ảnh trước | Ảnh sau | Log gốc và nhận xét thực tế |
|---|---|---|---|---|
| `GATE-STAB-10-01` Live API & restart persistence | Cùng DB `learnclass_stab10_01`, 5 fixture, 3 tài khoản, cổng `18096` | [before-api.png](before-api.png) | [after-api.png](after-api.png) | [before-api.json](before-api.json) → [after-api.json](after-api.json) & [after-restart-readback.json](after-restart-readback.json): từ `404` toàn bộ sang `18/18` API + `6/6` restart Đạt |
| `GATE-STAB-10-01` Maven suite & ORM validate 14 bảng | DB UTF-8 riêng `learnclass_stab10_suite`, JDK 17 offline | Trước sửa chưa có test `com.learnclass.notification` (308 test nền) | [backend-tests.png](backend-tests.png) | [backend-tests.txt](backend-tests.txt) & [backend-tests-summary.json](backend-tests-summary.json): `327/327` Đạt (`+19` test mới), `0` warning `HHH90003004`, `secretScan=PASS` |

![Sau triển khai và restart; GATE-STAB-10-01; 18/18 live API + 6/6 post-restart/DB trên learnclass_stab10_01; nguồn after-api.json và after-restart-readback.json (NOT application UI); chụp 2026-12-19T16:52:20+07:00; 1260 × 908 px.](after-api.png)

![Sau kiểm tự động; GATE-STAB-10-01; Maven Surefire 327/327 và Hibernate ddl-auto=validate 14 bảng trên learnclass_stab10_suite; nguồn backend-tests.txt (NOT application UI); chụp 2026-12-19T16:52:33+07:00; 1260 × 622 px.](backend-tests.png)

## 5. Bảng test và kết quả thực tế

| GATE / biến thể | Lệnh hoặc thao tác | Expected | Actual | Trạng thái | Log / ảnh |
|---|---|---|---|---|---|
| `G10-01-V01` Chưa login / JWT sai / JWT đã logout | Live API `V01a..c`, `R04` + `NotificationStorageAndApiIntegrationTest` | `401 UNAUTHORIZED` cho cả GET và PATCH; không đổi DB | Đúng `401` cho anonymous, token hỏng và token sau `POST /auth/logout` | Đạt | [after-api.json](after-api.json), [after-restart-readback.json](after-restart-readback.json) |
| `G10-01-V02` Teacher list rỗng & PATCH bị chặn | Live API `V02a..c`, `R03` + integration test | GET `200` (`items=[]`, `unreadCount=0`, `nextCursor=null`, `serverTime`); PATCH `403` | Khớp hoàn toàn (kể cả khi truyền cursor của S1 hoặc ID không tồn tại); DB không đổi | Đạt | [after-api.json](after-api.json), [after-api.png](after-api.png) |
| `G10-01-V03` Validate `limit` & `cursor` | Live API `V03a..c` + `NotificationCursorTest` (13 test) + integration | `400 VALIDATION_ERROR` khi `limit` ngoài `1..100`, sai kiểu hoặc `cursor` sai | Toàn bộ biến thể trả `400 VALIDATION_ERROR` đúng `fieldErrors` | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-01-V04` Keyset pagination, tie-break & target redaction | Live API `V04a..b` (`limit=2`) + integration test | Thứ tự `occurred_at DESC, id DESC`; `AVAILABLE` đủ `target`/điểm (`0.00` khác `null`); `UNAVAILABLE` trả `"Content unavailable"` và `null` metadata | Page 1 `[4, 3]` (`id=3` Quiz mất trả `UNAVAILABLE`), Page 2 `[2, 1]` (`id=2` điểm `0` giữ nguyên); không trùng/bỏ sót; `HHH90003004=false` | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-01-V05` Cách ly chéo S2 ↔ S1 | Live API `V05a..b` + integration test | S2 kèm cursor/query giả của S1 chỉ đọc mục S2; S2 PATCH ID S1 (kèm body giả) trả `403`, không đổi `read_at` S1 | S2 chỉ nhận `[5]` (`unreadCount=1`); PATCH `id=4` trả `403`, DB `id=4.read_at=NULL` | Đạt | [after-api.json](after-api.json), [after-api.png](after-api.png) |
| `G10-01-V06` ID không tồn tại | Live API `V06` + integration test | `404 NOT_FOUND` | `S1` PATCH `/notifications/99999999/read` trả `404 NOT_FOUND` | Đạt | [after-api.json](after-api.json) |
| `G10-01-V07` Mark-read 1 mục, bỏ qua body giả & idempotent | Live API `V07a..d` + integration test (gồm concurrent PATCH) | `read_at` từ `COALESCE(read_at, clock_timestamp())`; `unreadCount` giảm 1; gọi lại giữ nguyên timestamp; mục khác & S2 giữ nguyên | Lần 1 & lần 2 cùng trả `2026-12-19T09:52:07.814645Z` (bỏ qua body `2020`); `unreadCount` `4->3`; `[3,2,1]` & S2 `[5]` vẫn unread | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-01-V08` Restart backend + login lại + đối chiếu DB | Dừng & bật lại JAR `18096`, login mới + query `psql` (`R01..R05`) | `read_at` khớp API/DB sau restart; mục khác & S2 không đổi; cutoff vẫn `NULL` | `6/6` Đạt: API & DB cùng `2026-12-19T09:52:07.814645Z`, `0` hàng khác bị set `read_at`, `notification_state = 1\|NULL` | Đạt | [after-restart-readback.json](after-restart-readback.json), [after-api.png](after-api.png) |
| `G10-01-V09` Full Maven suite, ORM validate & secret scan | `mvn -B -o verify` trên DB `learnclass_stab10_suite` + scan log | Toàn bộ test Đạt (0 fail/err/skip), ORM validate 14 bảng Đạt, không sửa schema/V001/pom, không lộ secret | `327/327` Đạt (`+19` test mới), `14` repo/`14` bảng ORM validate Đạt, `3/3` file bất biến nguyên SHA-256, `secretScan=PASS` | Đạt | [backend-tests.txt](backend-tests.txt), [backend-tests.png](backend-tests.png), [source-manifest.json](source-manifest.json) |

- **Tổng kết phép kiểm thực thi:** Automated Maven suite **327/327 Đạt** (gồm **19/19** test mới STAB-10.01), live API **18/18 Đạt**, post-restart + DB readback **6/6 Đạt**, `0` fail, `0` error, `0` skipped.
- **Test ngoài phạm vi STAB-10.01 (chưa chạy ở bước này):** `GATE-STAB-10-02..06` (producer Document/Quiz/Assignment/Grading, rollback/replay/concurrency producer, cutoff/join, `GET /target`), `AC-NOTI-01..06`, và kiểm trình duyệt `TC-STAB-NOTI-09/12` thuộc `STAB-11`.

## 6. Kết luận, chặn và tiếp tục

- **Kết quả step STAB-10.01 (`GATE-STAB-10-01`):** **Đạt** (đủ 9/9 nhóm biến thể bắt buộc: 327/327 Maven, 18/18 live API, 6/6 post-restart/DB, ảnh trước–sau từ log thực, `report.md`, `report.docx` đã kiểm từng trang headless, `secretScan=PASS`).
- **Tiến độ task STAB-10:** **1/6 GATE Đạt** (`GATE-STAB-10-01` Đạt; còn `GATE-STAB-10-02..06` Chưa chạy). Toàn đợt STAB: **42/59 GATE**, vẫn **13/20 AC** (chưa chốt `AC-NOTI-01..06` hay phần browser `NOTI-09/12`).
- **Khó khăn / chặn:** Không có chặn kỹ thuật hay mâu thuẫn hợp đồng. (Lưu ý vận hành nhỏ: lần chạy Maven đầu bị PowerShell 5.1 `$ErrorActionPreference = "Stop"` dừng sớm do cảnh báo JVM stderr; đã chạy lại sạch bằng `cmd /c` kiểm `$LASTEXITCODE` và đạt 327/327).
- **Trạng thái tài nguyên thử & dịch vụ người dùng:** backend thử `18096` đã dừng sạch sau kiểm; container PostgreSQL thử riêng `learnclass-stab10-01-pg` (`127.0.0.1:15437`) giữ trạng thái cuối để người review có thể kiểm lại nếu cần (hoặc dọn sau review). Toàn bộ dịch vụ và dữ liệu người dùng (`learnclass-postgres`:5432, Windows Postgres:5433, backend:8080/PID27168, frontend:5173/PID12484, `backend/target`) không bị thay đổi. Không commit/push/merge.
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-10.01` (`GATE-STAB-10-01`, diff 1 file sửa + 20 file mới và `report.docx`/`report.md`) trước khi nhận chỉ thị chuyển sang `STAB-10.02`.

Checklist trước khi chốt:

- [x] Đủ mọi test/biến thể bắt buộc và hồi quy áp dụng Đạt, đúng source/build.
- [x] Đủ ảnh trước–sau, log gốc và điều kiện đối chiếu; link đều mở được.
- [x] Báo cáo đủ sáu phần, actual và ranh giới nghiệm thu rõ ràng.
- [x] `report.docx` đã tạo, đủ ảnh/nội dung, đã render/xem từng trang bằng công cụ chạy nền headless, không lộ secret và kết luận khớp `report.md`/`results.md`.
- [x] Đã cập nhật nhật ký `evidence/stabilization.md`, `docs/tests/stabilization/results.md`, `CURRENT.md` và gửi link Word thực tế, ảnh chính cùng kết quả ngay trong chat.
