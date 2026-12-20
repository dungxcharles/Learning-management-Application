# Báo cáo bước STAB-10.02 — Gắn producer Notifications vào luồng nghiệp vụ

- **Task/step và lượt:** `STAB-10` / `STAB-10.02` / `run-01`
- **Người thực hiện và thời gian (UTC+07:00):** Antigravity (AI); bắt đầu `2026-12-20T17:40:00+07:00`, kết thúc kiểm kỹ thuật `2026-12-20T17:56:48+07:00`, hoàn thiện tài liệu `2026-12-20T18:00:00+07:00`
- **Branch/HEAD:** `codex/stab09-complete`, nền HEAD `1e06b60` + mã `STAB-10.01` đã được duyệt (làm việc trực tiếp trên nhánh, chưa commit/push/merge)
- **Nguồn/diff/build trước và sau:**
  - Trước sửa: HEAD `1e06b60` + code `STAB-10.01`, JAR baseline SHA-256 `ed1f480ce81f0725...` ([before-api.json](before-api.json))
  - Sau sửa: thêm `NotificationProducer.java` + 4 lớp test mới (`NotificationProducerIntegrationTest`, `NotificationProducerPolicyTest`, `NotificationServiceMarkReadTest`, `SubmissionGradingPendingNotificationIntegrationTest`), sửa 8 file main hiện có (`NotificationRepository`, `NotificationService`, `DocumentService`, `QuizService`, `AssignmentService`, `Submission`, `SubmissionGradeCoordinator`, `SubmissionGradingService`); bản sao build khớp `198/198` file nguồn, JAR sau sửa SHA-256 `33a96bd73380273811157f1589f6520237a885b9b78d147f8d5b19a412bf93bd` ([source-manifest.json](source-manifest.json), [source-diff.patch](source-diff.patch)). Ba file bất biến `schema.sql`, `V001__stabilization_publish_notifications.sql`, `pom.xml` giữ nguyên SHA-256.
- **Môi trường thử riêng:** Docker PostgreSQL 16 (`learnclass-stab10-02-pg`, `postgres:16-alpine`) tại `127.0.0.1:15438` với 2 DB UTF-8 sạch `LOCALE 'C'` (`learnclass_stab10_02` 14 bảng cho runtime live và `learnclass_stab10_02_suite` cho `mvn -B -o clean verify`); backend thử độc lập tại `127.0.0.1:18097`; build trong `logs/stab10-02/` (JDK 17, Maven 3.10.1 offline). Không đụng `backend/target`, container `learnclass-stab10-01-pg` hay bất kỳ dịch vụ/DB người dùng nào (`learnclass-postgres`:5432, Windows Postgres:5433, backend:8080/PID24224, frontend:5173/PID24276).
- **Vai trò/tài khoản thử và fixture:** `stab1002_teacher` (`id=1`, `TEACHER`), `stab1002_s1` (`id=2`, `STUDENT` lớp A), `stab1002_s2` (`id=3`, `STUDENT` lớp A), `stab1002_s3` (`id=4`, `STUDENT` lớp B — ngoài lớp A); lớp A (`id=1`, `STAB-10.02 Class A`) và lớp B (`id=2`, `STAB-10.02 Class B`).
- **Mốc server/cutoff:** bật `notification_state.activated_at = clock_timestamp()` đúng 1 lần trên DB thử riêng `learnclass_stab10_02` (`2026-12-20T10:40:39.325599Z`) — **không bật cutoff trên DB người dùng** và giữ nguyên mặc định `activated_at = NULL` trên schema `public` của DB suite để không ảnh hưởng 327 test nền. Giờ sự kiện lấy bằng PostgreSQL `clock_timestamp()` UTC microsecond dưới khóa `FOR SHARE` trên `notification_state(id=1)`.
- **Phạm vi file và thay đổi giữ nguyên:** chỉ triển khai producer `STAB-10.02` và 3 điểm cải thiện từ review `STAB-10.01`; không làm fault-injection rollback/replay/concurrency chuyên sâu (`STAB-10.03`), không làm `GET /target` hay kiểm cutoff/join restart toàn diện (`STAB-10.04`), không làm `STAB-10.05` hay UI `STAB-11`; giữ nguyên báo cáo `STAB-10.01/run-01` đã chốt.
- **Bản Word của đúng step/lượt:** [report.docx](report.docx)
- **Kiểm Word:** xem [document-validation.json](document-validation.json) — chuyển đổi PDF bằng container LibreOffice headless đã ghim (`gotenberg/gotenberg@sha256:b0f364e7dbb06901a48d3663dbd332d0f87d7cdfb45c024a01bba5bb771fdb62`, `--network none`, mount chỉ đọc báo cáo/font), rasterize bằng WSL Ghostscript 150 DPI và đã xem đủ mọi trang bản cuối (`desktopAutomationUsed: false`, `secretScan: PASS`).

## 1. Mục tiêu, yêu cầu và phạm vi

- **Vấn đề / bước cần thực hiện:** `STAB-10.02` — gắn producer Notifications vào đúng 4 điểm nghiệp vụ thành công (`DocumentService.upload`, `QuizService.publish`, `AssignmentService.publish`, `SubmissionGradingService.grade`) cùng transaction PostgreSQL, kèm tăng `submission.grade_revision` chỉ khi điểm đổi thật theo `BigDecimal.compareTo` và gộp 3 điểm cải thiện nhỏ từ review `STAB-10.01`.
- **Nguồn Spec / AC / hợp đồng:**
  - [Spec STAB v1.1](../../../../../docs/stabilization/spec.md) (§6, §7.3; liên quan `AC-NOTI-01`, `AC-NOTI-02`, `AC-NOTI-06` ở mức producer — chưa chốt AC sản phẩm toàn luồng)
  - [API STAB-06.02](../../../../../docs/api.md) và [ERD STAB-06.02](../../../../../docs/erd.md)
  - [Plan STAB-10](../../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md) và [Test STAB-10](../../../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md)
  - [43 TC nguồn](../../../../../docs/tests/stabilization/cases.md) (`TC-STAB-NOTI-01`, `02`, `03`, `04`, `08`)
- **GATE và các biến thể bắt buộc của step:** duy nhất **`GATE-STAB-10-02`** (2/6 GATE của STAB-10):
  1. `TC-STAB-NOTI-01`: upload Document thành công tạo đúng 1 unread `DOCUMENT_UPLOADED` cho S1/S2 thành viên lớp; S3 ngoài lớp & Teacher không có; sửa/thay Document hoặc upload lỗi không tạo notification.
  2. `TC-STAB-NOTI-02`: Draft Quiz/Assignment và Publish lỗi (400) / Publish lặp (409) không tạo notification; Publish Quiz hợp lệ tạo `QUIZ_PUBLISHED` đúng target và lọc `EligibilityPolicy`; Publish Assignment hợp lệ tạo `ASSIGNMENT_PUBLISHED` cho thành viên lớp (không áp bộ lọc Quiz).
  3. `TC-STAB-NOTI-03`: sau hạn nộp thực (hạn ngắn hợp lệ, không sửa đồng hồ hệ thống), chấm bài S1 `null -> 0 -> 8 -> 0` sinh 3 event riêng biệt (`ASSIGNMENT_GRADED 0`, `ASSIGNMENT_GRADE_UPDATED 0->8`, `ASSIGNMENT_GRADE_UPDATED 8->0`) với `grade_revision` `1 -> 2 -> 3` chỉ cho chủ bài S1.
  4. `TC-STAB-NOTI-04`: lưu cùng điểm (`0.00` vs `0`), sửa feedback-only, điểm sai (400), chấm trước hạn (400 `GRADING_NOT_OPEN`), pending upload (409 `SUBMISSION_PROCESSING`), stale `fileVersion` (409 `SUBMISSION_CHANGED`), sai quyền (403) → `0` notification mới, không tăng `grade_revision`, giữ nguyên toàn bộ guard AS-07/08.
  5. `TC-STAB-NOTI-08`: tách biệt lớp A/B và chủ bài nộp (Document lớp B chỉ tới S3; điểm S1 chỉ tới S1, không tới S2/S3; Student join/submit/replace và thao tác Teacher không tạo event cho Teacher).
  6. Cải thiện review `STAB-10.01`: `NotificationService.markRead(id)` trả thẳng khi `readAt != null` (tránh UPDATE no-op); chạy `mvn -B -o clean verify` biên dịch sạch từ đầu; tạo `evidence/stabilization/STAB-10/README.md`.
- **Ranh giới nghiệm thu:** chỉ chốt `GATE-STAB-10-02` (`2/6 GATE` của STAB-10). **Không** chốt `GATE-STAB-10-03..06`, `AC-NOTI-01..06` hay phần trình duyệt `STAB-11`.
- **Điều kiện vào đã kiểm:** `STAB-10.01` (`GATE-STAB-10-01`) đã được người phụ trách review và duyệt; môi trường độc lập xác minh trong [before-environment.json](before-environment.json) và kế hoạch kiểm lập trước sửa tại [test-plan.json](test-plan.json).

## 2. Hiện trạng trước sửa

- **Thao tác / cách tái hiện:** bật `notification_state.activated_at` đúng 1 lần trên DB thử riêng `learnclass_stab10_02` (`2026-12-20T10:40:39.325599Z`), khởi chạy JAR baseline (mã `STAB-10.01` chưa gắn producer) trên `127.0.0.1:18097`, đăng ký/đăng nhập `Teacher`, `S1`, `S2` (lớp A), `S3` (lớp B), rồi gọi qua API nghiệp vụ thật: upload Document (`201`), tạo & Publish Quiz (`200`), tạo & Publish Assignment hạn 8 giây (`200`), S1 nộp PDF (`201`), chờ qua hạn thực, Teacher tải bài nộp lấy `X-Submission-File-Version` và chấm `null -> 0` (`200`).
- **Kết quả mong đợi sau triển khai:** các thao tác thành công sau cutoff tạo đúng `notification_event` và `notification` theo loại/quyền người nhận và tăng `submission.grade_revision`.
- **Actual trước sửa:** dù cutoff đã bật trên DB thử riêng và cả 4 thao tác nghiệp vụ thật đều thành công (`201`/`200`), bảng `notification_event` có **0 hàng**, bảng `notification` có **0 hàng**, `submission.grade_revision` giữ **0**, và `GET /api/v1/notifications` của cả 4 tài khoản (`S1`, `S2`, `S3`, `Teacher`) đều trả `items = []`, `unreadCount = 0`.
- **Ảnh gốc và log trước sửa:** ảnh render trực tiếp từ log API/DB thực `before-api.json` (ghi rõ `NOT application UI`).

| TC / biến thể | Vai trò và fixture | Công cụ | Thời điểm chụp | Ảnh trước và log gốc |
|---|---|---|---|---|
| `GATE-STAB-10-02` baseline (4 thao tác nghiệp vụ thật + readback API/DB) | `Teacher`, `S1`/`S2` (lớp A), `S3` (lớp B) trên `learnclass_stab10_02` (cutoff đã bật) | Python HTTP probe + `psql` + Pillow log renderer | `2026-12-20T17:42:15+07:00` | [before-api.png](before-api.png) · [before-api.json](before-api.json) |

![Trước triển khai; GATE-STAB-10-02; 4 thao tác nghiệp vụ thật tại code STAB-10.01 trên learnclass_stab10_02 (cutoff đã bật) sinh 0 event/0 notification; nguồn before-api.json (NOT application UI); chụp 2026-12-20T17:42:15+07:00; 1280 × 500 px.](before-api.png)

## 3. Thay đổi đã thực hiện

1. **Cải thiện review STAB-10.01 (`NotificationService.markRead`):** ngay sau bước kiểm quyền sở hữu, nếu `notification.getReadAt() != null` thì trả thẳng `NotificationReadResponse(id, readAt, true)` (tránh chạy `UPDATE` no-op thừa trên PostgreSQL); chỉ gọi `notificationRepository.markReadIfUnread` (`COALESCE(read_at, clock_timestamp())`) khi `readAt == null`.
2. **Triển khai `NotificationProducer` (`com.learnclass.notification`):** chạy với `@Transactional(propagation = Propagation.MANDATORY)` trong đúng transaction PostgreSQL của thao tác nghiệp vụ; thực thi `SELECT activated_at, clock_timestamp() FROM notification_state WHERE id = 1 FOR SHARE` để lấy khóa shared và giờ server UTC microsecond tại điểm tuyến tính hóa; nếu `activated_at == null` thì thoát sạch không ghi event/recipient; khi đã kích hoạt thì kiểm `occurredAt >= activatedAt` và ghi `notification_event` + `notification` cho đúng tập Student đủ quyền:
   - `onDocumentUploaded`: identity `(DOCUMENT, doc.id, CREATED, 1)`, gửi toàn bộ Student thành viên lớp có `joined_at <= occurred_at`.
   - `onQuizPublished`: identity `(QUIZ, quiz.id, PUBLISHED, 1)`, gửi Student thành viên lớp có `joined_at <= occurred_at` và thỏa `EligibilityPolicy.isEligible(joinedAt, quiz.deadline)`.
   - `onAssignmentPublished`: identity `(ASSIGNMENT, assignment.id, PUBLISHED, 1)`, gửi toàn bộ Student thành viên lớp có `joined_at <= occurred_at` (không áp bộ lọc Quiz).
   - `onSubmissionGraded`: kiểm phòng thủ `newScore != null && (oldScore == null || oldScore.compareTo(newScore) != 0)` và `gradeRevision >= 1`; identity `(SUBMISSION, submission.id, GRADE_CHANGED, gradeRevision)`, target `(ASSIGNMENT, assignment.id)`, loại `ASSIGNMENT_GRADED` (`oldScore == null`) hoặc `ASSIGNMENT_GRADE_UPDATED` (`oldScore != null`), chuẩn hóa scale 2 (`NUMERIC(4,2)`), chỉ gửi duy nhất chủ Submission nếu vẫn là Student thành viên lớp của Assignment Published.
3. **Truy vấn thành viên theo vai trò (`NotificationRepository`):** bổ sung `findStudentMembersEligibleAt` và `existsEligibleStudentMemberAt` có `JOIN User` kiểm `u.role = Role.STUDENT` và `m.joinedAt <= :occurredAt` để bảo đảm Teacher không bao giờ trở thành recipient.
4. **Gắn producer vào 4 điểm nghiệp vụ thành công:**
   - `DocumentService.upload`: gọi `notificationProducer.onDocumentUploaded` sau `saveAndFlush` (giữ nguyên `update`/`delete` không gọi producer).
   - `QuizService.publish`: gọi `notificationProducer.onQuizPublished` sau `saveAndFlush` (giữ nguyên Draft/edit/repeat 409 không gọi producer).
   - `AssignmentService.publish`: gọi `notificationProducer.onAssignmentPublished` sau `saveAndFlush` (giữ nguyên Draft/edit/repeat 409 không gọi producer).
   - `Submission`, `SubmissionGradeCoordinator`, `SubmissionGradingService`: thêm `Submission.incrementGradeRevision()`, thêm overload `BiFunction<Submission, Assignment, T>` trên `SubmissionGradeCoordinator` (giữ nguyên overload `Function<Submission, T>` cho các test hiện có), so sánh điểm bằng `BigDecimal.compareTo` trong `SubmissionGradingService.grade`, chỉ tăng `grade_revision` và gọi `onSubmissionGraded` khi giá trị điểm thay đổi thật sự.
5. **Test tự động mới (4 file, 9 test):** `NotificationProducerIntegrationTest` (4 integration test HTTP thật cho `TC-STAB-NOTI-01, 02, 03, 04, 08` trên schema PostgreSQL tách riêng kích hoạt cutoff 1 lần, không ảnh hưởng schema `public`), `SubmissionGradingPendingNotificationIntegrationTest` (1 integration test HTTP thật kiểm `409 SUBMISSION_PROCESSING` không sinh event/không tăng revision), `NotificationProducerPolicyTest` (2 unit test kiểm nhánh `EligibilityPolicy` Quiz vs Assignment và `activated_at == null`), `NotificationServiceMarkReadTest` (2 unit test kiểm short-circuit không gọi `markReadIfUnread` khi đã đọc).

| File / nhóm thay đổi | Nội dung sửa | Đáp ứng yêu cầu STAB-10.02 | Đối chiếu |
|---|---|---|---|
| `NotificationProducer.java` (mới) | Producer giao dịch `FOR SHARE` + `clock_timestamp()` cho 5 loại sự kiện | Đúng hợp đồng `STAB-06.02` và `GATE-STAB-10-02` | [source-manifest.json](source-manifest.json) |
| `NotificationRepository.java`, `NotificationService.java` | Query thành viên Student theo thời điểm + short-circuit `markRead` khi `readAt != null` | Chặn Teacher làm recipient + cải thiện review `STAB-10.01` | [source-manifest.json](source-manifest.json) |
| `DocumentService.java`, `QuizService.java`, `AssignmentService.java` | Gắn producer sau `saveAndFlush` tại `upload`/`publish` | `TC-STAB-NOTI-01`, `TC-STAB-NOTI-02`, `TC-STAB-NOTI-08` | [source-diff.patch](source-diff.patch) |
| `Submission.java`, `SubmissionGradeCoordinator.java`, `SubmissionGradingService.java` | Tăng `grade_revision` theo `BigDecimal.compareTo` + gọi `onSubmissionGraded` | `TC-STAB-NOTI-03`, `TC-STAB-NOTI-04`, giữ nguyên guard AS-07/08 | [source-diff.patch](source-diff.patch) |
| 4 file test mới (`NotificationProducer*`, `NotificationServiceMarkReadTest`, `SubmissionGradingPendingNotificationIntegrationTest`) | 9 test tự động mới + chạy `mvn -B -o clean verify` (`336/336`) | Bảo vệ hồi quy + biên dịch sạch từ đầu | [backend-tests.txt](backend-tests.txt) |

## 4. Kết quả sau và đối chiếu ảnh

- **Bản code/build và thời điểm kiểm sau:** bản sao đối chiếu khớp `198/198` file nguồn (`stagedCopyMismatches: []`), JAR SHA-256 `33a96bd73380273811157f1589f6520237a885b9b78d147f8d5b19a412bf93bd`, kiểm live API lúc `2026-12-20T17:56:47+07:00`.
- **Thao tác lặp lại & tương đương điều kiện:** chạy trên **đúng cùng DB thử `learnclass_stab10_02`** (giữ nguyên mốc `activated_at = 2026-12-20T10:40:39.325599Z` và 4 tài khoản/2 lớp từ `before-api.json`), cùng cổng `127.0.0.1:18097`. Với chấm bài, dùng bài Assignment mới có hạn thực `+12s` và chờ tự nhiên qua hạn server (không sửa đồng hồ hệ thống).
- **Actual sau sửa:**
  - **15/15 phép kiểm live `GATE-STAB-10-02` Đạt:**
    - Upload Document lỗi (`400`) và sửa/thay Document (`200`) → `0` event mới; upload Document hợp lệ lớp A (`201`) → S1/S2 mỗi người nhận `1` unread `DOCUMENT_UPLOADED`, S3 & Teacher nhận `0`.
    - Draft Quiz/Assignment, Publish lỗi (`400`) và Publish lặp (`409`) → `0` event mới; Publish Quiz (`200`) và Publish Assignment (`200`) → S1/S2 nhận đúng `QUIZ_PUBLISHED` và `ASSIGNMENT_PUBLISHED` kèm target chính xác, S3 & Teacher nhận `0`.
    - S1 nộp & thay file PDF (`201`/`200`) không tạo thông báo Teacher; chấm trước hạn trả `400 GRADING_NOT_OPEN`, `grade_revision=0`.
    - Sau hạn thực: chấm S1 `null -> 0 -> 8 -> 0` tạo đúng **3 event điểm riêng biệt** cho S1 (`ASSIGNMENT_GRADED 0`, `ASSIGNMENT_GRADE_UPDATED 0->8`, `ASSIGNMENT_GRADE_UPDATED 8->0`) với `grade_revision = 1 -> 2 -> 3`; lưu cùng điểm `0.00` + sửa feedback-only, điểm sai `-1` (`400`), stale `fileVersion` (`409 SUBMISSION_CHANGED`), S1 tự chấm (`403`) đều `0` event mới và giữ nguyên `grade_revision = 3`; S2 (cùng lớp), S3 (ngoài lớp) và Teacher nhận `0` event điểm.
    - Upload Document lớp B (`201`) → chỉ S3 nhận `1` `DOCUMENT_UPLOADED` của lớp B; S1/S2/Teacher không bị ảnh hưởng.
    - Đối chiếu DB trực tiếp: `notification_event = 7`, `notification = 10` (`S1=6`, `S2=3`, `S3=1`, `Teacher=0`), `PATCH /notifications/{id}/read` lặp lại giữ nguyên `readAt`, `notification_state` bất biến, rà log runtime `0` bí mật lộ.

| TC / biến thể | Điều kiện đối chiếu | Ảnh trước | Ảnh sau | Log gốc và nhận xét thực tế |
|---|---|---|---|---|
| `GATE-STAB-10-02` Live API nghiệp vụ thật (`TC-STAB-NOTI-01, 02, 03, 04, 08`) | Cùng DB `learnclass_stab10_02` (cutoff đã bật), 4 tài khoản, 2 lớp A/B, cổng `18097` | [before-api.png](before-api.png) | [after-api.png](after-api.png) | [before-api.json](before-api.json) → [after-api.json](after-api.json): từ `0` event sang `15/15` kiểm live Đạt (`7` event, `10` notification đúng người nhận, `grade_revision=3`) |
| `GATE-STAB-10-02` `mvn -B -o clean verify` & ORM validate | DB UTF-8 suite riêng `learnclass_stab10_02_suite`, JDK 17 offline | Trước sửa `327` test (STAB-10.01) | [backend-tests.png](backend-tests.png) | [backend-tests.txt](backend-tests.txt) & [backend-tests-summary.json](backend-tests-summary.json): `336/336` Đạt (`+9` mới), `cleanCompileVerified=true`, `HHH90003004=false`, `secretScan=PASS` |

![Sau triển khai; GATE-STAB-10-02; 15/15 live API nghiệp vụ thật (NOTI-01/02/03/04/08) và đối chiếu DB trên learnclass_stab10_02; nguồn after-api.json (NOT application UI); chụp 2026-12-20T17:56:47+07:00; 1280 × 807 px.](after-api.png)

![Sau kiểm tự động; GATE-STAB-10-02; mvn -B -o clean verify 336/336 Đạt và Hibernate ddl-auto=validate 14 bảng trên learnclass_stab10_02_suite; nguồn backend-tests.txt (NOT application UI); chụp 2026-12-20T17:56:48+07:00; 1280 × 612 px.](backend-tests.png)

## 5. Bảng test và kết quả thực tế

| Biến thể / TC | Lệnh hoặc thao tác | Expected | Actual | Trạng thái | Log / ảnh |
|---|---|---|---|---|---|
| `G10-02-V01` (`TC-STAB-NOTI-01`) | Live `C01..C03` + `NotificationProducerIntegrationTest.tcNoti01*` | Upload hợp lệ tạo 1 unread `DOCUMENT_UPLOADED` cho S1/S2, S3/Teacher=0; lỗi 400 và sửa/thay `PUT` tạo 0 | Đúng hoàn toàn: `C01` 400 (0), `C02` 201 (S1=1, S2=1, S3=0, T=0), `C03` PUT 200 (vẫn 1) | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-02-V02` (`TC-STAB-NOTI-02`) | Live `C04..C07` + `tcNoti02*` + `NotificationProducerPolicyTest` | Draft/lỗi 400/lặp 409 tạo 0; Quiz Publish áp `EligibilityPolicy`; Assignment Publish gửi đủ thành viên | Đúng loại/target/phạm vi; Quiz lọc `EligibilityPolicy`, Assignment không loại thành viên muộn; lặp 409 không trùng | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-02-V03` (`TC-STAB-NOTI-03`) | Live `C09`, `C11`, `C12` (chờ hạn thực +12s) + `tcNoti03And04*` | `null->0->8->0` tạo 3 event riêng (`GRADED 0`, `UPDATED 0->8`, `UPDATED 8->0`), `grade_revision` 1→2→3, chỉ S1 nhận | Khớp tuyệt đối 3 event riêng, `rev=1->2->3`, S2/S3/Teacher nhận 0 event điểm | Đạt | [after-api.json](after-api.json), [after-api.png](after-api.png) |
| `G10-02-V04` (`TC-STAB-NOTI-04`) | Live `C08`, `C10`, `C13` + `tcNoti03And04*` + `SubmissionGradingPendingNotificationIntegrationTest` | Cùng điểm `0.00`, feedback-only, điểm sai 400, trước hạn 400, pending 409, stale 409, 403 đều 0 event và không tăng revision | Mọi nhánh lỗi/không đổi điểm đều tạo 0 event, giữ nguyên `grade_revision` và guard AS-07/08 | Đạt | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) |
| `G10-02-V05` (`TC-STAB-NOTI-08`) | Live `C08`, `C14`, `C15` + `tcNoti08*` | Lớp B chỉ tới S3; điểm S1 chỉ tới S1; join/submit/replace và thao tác Teacher không tạo event Teacher | S1=6 (lớp A + 3 điểm), S2=3 (lớp A, 0 điểm S1), S3=1 (lớp B), Teacher=0 (`teacherRows=0`) | Đạt | [after-api.json](after-api.json), [after-api.png](after-api.png) |
| `G10-02-V06` (Review polish & regression) | `mvn -B -o clean verify` + `NotificationServiceMarkReadTest` + `NotificationProducerPolicyTest` + scan secret | Biên dịch sạch, 0 fail/err/skip, `markRead` short-circuit, `activated_at=NULL` không vỡ test nền, bất biến schema/V001/pom | `336/336` Đạt (`+9` mới), `cleanCompileVerified=true`, ORM 14 bảng Đạt, `3/3` file bất biến nguyên SHA-256, `secretScan=PASS` | Đạt | [backend-tests.txt](backend-tests.txt), [backend-tests.png](backend-tests.png), [source-manifest.json](source-manifest.json) |

- **Tổng kết phép kiểm thực thi:** `mvn -B -o clean verify` **336/336 Đạt** (gồm **9/9** test mới STAB-10.02, `0` fail, `0` error, `0` skipped), live business API **15/15 Đạt**.
- **Test ngoài phạm vi STAB-10.02 (chưa chạy ở bước này):** `GATE-STAB-10-03` (fault-injection rollback/replay/concurrent dedup), `GATE-STAB-10-04..05` (cutoff/join restart đầy đủ, `GET /target`), `GATE-STAB-10-06`, `AC-NOTI-01..06` và UI `STAB-11`.

## 6. Kết luận, chặn và tiếp tục

- **Kết quả step STAB-10.02 (`GATE-STAB-10-02`):** **Đạt** (đủ 6/6 nhóm biến thể bắt buộc và cả 3 cải thiện từ review STAB-10.01: 336/336 clean Maven, 15/15 live API, ảnh trước–sau từ log thực, `report.md`, `report.docx` đã kiểm từng trang headless, `secretScan=PASS`).
- **Tiến độ task STAB-10:** **2/6 GATE Đạt** (`GATE-STAB-10-01` đã duyệt, `GATE-STAB-10-02` Đạt; còn `GATE-STAB-10-03..06` Chưa chạy). Toàn đợt STAB: **43/59 GATE**, vẫn **13/20 AC** (chưa chốt `AC-NOTI-01..06` hay phần UI/browser).
- **Khó khăn / chặn:** Không có chặn nghiệp vụ hay mâu thuẫn hợp đồng. (Hai lưu ý kỹ thuật đã xử lý sạch trong quá trình triển khai: giữ overload `Function<Submission, T>` trên `SubmissionGradeCoordinator` cho `SubmissionIntegrationTest`, và sửa deserialization `List.class` cho `PUT /quizzes/{id}/questions` trong test mới; cả suite chạy lại `mvn -B -o clean verify` đạt 336/336).
- **Trạng thái tài nguyên thử & dịch vụ người dùng:** backend thử `18097` đã dừng sạch; container PostgreSQL thử riêng `learnclass-stab10-02-pg` (`127.0.0.1:15438`) giữ nguyên để hỗ trợ review. Toàn bộ dịch vụ/DB người dùng (`learnclass-postgres`:5432, Windows Postgres:5433, backend:8080/PID24224, frontend:5173/PID24276, `backend/target`) không bị thay đổi. Không commit/push/merge.
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-10.02` (`GATE-STAB-10-02`, diff và `report.docx`/`report.md`) trước khi nhận chỉ thị chuyển sang `STAB-10.03`.

Checklist trước khi chốt:

- [x] Đủ mọi test/biến thể bắt buộc và hồi quy áp dụng Đạt (`336/336` clean verify, `15/15` live API), đúng source/build.
- [x] Đủ ảnh trước–sau, log gốc và điều kiện đối chiếu; link đều mở được.
- [x] Báo cáo đủ sáu phần, actual và ranh giới nghiệm thu rõ ràng.
- [x] `report.docx` đã tạo, đủ ảnh/nội dung, đã render/xem từng trang bằng công cụ chạy nền headless, không lộ secret và kết luận khớp `report.md`/`results.md`.
- [x] Đã tạo `evidence/stabilization/STAB-10/README.md`, cập nhật `evidence/stabilization.md`, `docs/tests/stabilization/results.md`, `CURRENT.md` và gửi link Word thực tế, ảnh chính cùng kết quả ngay trong chat.
