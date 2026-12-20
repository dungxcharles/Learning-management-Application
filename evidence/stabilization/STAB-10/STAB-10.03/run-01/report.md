# Báo cáo bước STAB-10.03 (run-01) — Giao dịch nguyên tử, thứ tự khóa, nguồn giờ PostgreSQL và Idempotent Replay/Dedup

- **Task / Step / Lượt:** `STAB-10` / `STAB-10.03` / `run-01`
- **Cổng nghiệm thu đối chứng:** `GATE-STAB-10-03` (`TC-STAB-NOTI-05`, `TC-STAB-DATA-02`, `AC-NOTI-05` — chỉ chốt `GATE-STAB-10-03`, 3/6 GATE của `STAB-10`)
- **Thời điểm thực hiện:** Bắt đầu `2026-12-20T18:14:30+07:00` · Hoàn tất kiểm `2026-12-20T18:37:01+07:00`
- **Nhánh / HEAD / Build:** `codex/stab09-complete`, nền HEAD `0846db0` (`feat: update stab10.1 and 10.2`, sau mốc `1e06b60`, không tạo nhánh mới, không commit/push/merge) · JAR build sạch SHA-256 `978d92e66cc0c190c0a5aab593b01c606ac52eae5a801206d484d145738f984a` (khớp 201/201 file nguồn)
- **Môi trường thử độc lập:** Docker PostgreSQL 16 `learnclass-stab10-03-pg` (`127.0.0.1:15439`, UTF-8 `LOCALE 'C'`, 2 DB `learnclass_stab10_03` 14 bảng & `learnclass_stab10_03_suite`), backend thử `127.0.0.1:18098`, build sao chép trong `logs/stab10-03/after-build/` (JDK 17, Maven 3.10.1 offline). Toàn bộ dịch vụ/DB người dùng (`learnclass-postgres:5432`, Windows PostgreSQL `5433`/PID `7208`, backend `8080`/PID `24224`, frontend `5173`/PID `24276`, `backend/target`) và 2 container thử trước (`learnclass-stab10-01-pg`, `learnclass-stab10-02-pg`) giữ nguyên.
- **Tệp báo cáo Word cùng thư mục:** [report.docx](report.docx) · [document-validation.json](document-validation.json) · [image-manifest.json](image-manifest.json)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Mục tiêu STAB-10.03:**
  1. Chuẩn hóa thứ tự khóa `class → resource → submission/membership` trên toàn bộ nhánh liên quan (`DocumentService.upload`, `QuizService.publish`, `AssignmentService.publish`, `SubmissionGradeCoordinator`, `ClassService.joinClass`, `ClassService.leaveClass`, `ClassService.removeMember`, `ClassService.deleteClass`): đọc `classId` không nạp entity vào Hibernate L1 cache (scalar projection `findClassIdById`), khóa dòng `classes` trước (`lockById`), sau đó khóa resource/membership/submission và kiểm lại đầy đủ tồn tại, quyền, trạng thái, guard (`fileVersion`, `pending`, `stale`, `deadline`, `CL-04`, `CL-05`, `AS-07/08`, `QZ-11`).
  2. Thống nhất một nguồn đồng hồ server PostgreSQL `clock_timestamp()` UTC microsecond (`DbClock` + `NotificationEventStore.lockStateAndFetchClock()`) cho `ClassService.joinClass` (sau khóa `classes`), `Quiz.publish()`, `Assignment.publish()` và `NotificationProducer` tại điểm tuyến tính hóa sau khóa/validation.
  3. Hoàn thiện transaction nguyên tử + idempotent replay/concurrent dedup trên `NotificationProducer` (`NotificationEventStore` dùng `INSERT INTO notification_event ... ON CONFLICT (source_type, source_id, event_family, source_version) DO NOTHING RETURNING id` và `INSERT INTO notification ... ON CONFLICT (event_id, recipient_id) DO NOTHING`): lỗi ghi `notification_event`/`notification` hoặc lỗi trước commit làm rollback sạch toàn bộ thao tác nghiệp vụ (gồm xóa file vật lý mới nếu là upload Document); replay/concurrent cùng business identity trả về event đã có, giữ nguyên `occurred_at`/`payload`/`read_at` và **không quét lại thành viên để bổ sung người nhận mới (`Snew`)**; hai sự kiện độc lập cùng filename/title hoặc lặp điểm (`null → 8 → 5 → 8`) không bị gộp nhầm.
- **Nguồn đối chiếu:** [Spec STAB v1.1 §6, §7.3, AC-NOTI-05](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02 (§1–§2)](../../../../../docs/api.md), [docs/erd.md §STAB-06.02](../../../../../docs/erd.md), [stab-10-notifications-backend.md (plan)](../../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md), [stab-10-notifications-backend.md (test)](../../../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md), [cases.md](../../../../../docs/tests/stabilization/cases.md).
- **Ranh giới nghiệm thu:** Chỉ chốt `GATE-STAB-10-03` (`3/6 GATE` của `STAB-10`). Không triển khai `GET /notifications/{id}/target` hay suite cutoff/restart/Teacher-empty trọn gói của `STAB-10.04` (`GATE-STAB-10-04..05`), không làm `STAB-10.05` hay UI `STAB-11`, không chốt `AC-NOTI-01..06`, không sửa `schema.sql`, `V001__stabilization_publish_notifications.sql`, `pom.xml` và không sửa ngược hồ sơ `STAB-10.01/run-01`, `STAB-10.02/run-01`.

---

## 2. Hiện trạng ban đầu trước khi sửa

Trước khi sửa mã STAB-10.03, đã dựng DB UTF-8 độc lập `learnclass_stab10_03` (`127.0.0.1:15439`, 14 bảng), bật `notification_state.activated_at = 2026-12-20T11:18:42.218477Z` đúng 1 lần trên DB thử này, chạy JAR nền `0846db0` trên cổng `18098` và thu [before-environment.json](before-environment.json), [test-plan.json](test-plan.json), [before-api.json](before-api.json):

- **Kiểm mã nguồn & khóa tại `0846db0` (9/9 khoảng trống xác nhận):** `ClassService.joinClass` chưa khóa `classes` và ghi `joined_at` bằng JVM `Instant.now()`; `ClassService.leaveClass`/`removeMember`, `QuizService.publish`, `AssignmentService.publish` và `SubmissionGradeCoordinator` chưa khóa `classes` trước; `Quiz.publish()`/`Assignment.publish()` vẫn dùng JVM `Instant.now()`; `NotificationProducer.persistEventAndRecipients` dùng `saveAndFlush` thuần (chưa có `ON CONFLICT DO NOTHING` cho replay/concurrent).
- **Tái hiện lỗi mất notification thực tế do lệch đồng hồ JVM vs PostgreSQL tại `0846db0`:**
  - `S1` tham gia lớp qua `POST /api/v1/classes/join` khi `dbClockBeforeJoin = 11:18:42.963235Z`, `dbClockAfterJoin = 11:18:43.121889Z`, nhưng vì dùng JVM `Instant.now()`, DB lưu `class_member.joined_at = 11:18:43.570519Z` (lệch `+607.28 ms`).
  - Ngay sau đó Teacher Publish Quiz (`quiz.published_at = 11:18:43.908615Z`, `event.occurred_at = 11:18:43.349537Z`, lệch `-559.08 ms`) và Publish Assignment (`assignment.published_at = 11:18:44.029558Z`, `event.occurred_at = 11:18:43.458678Z`, lệch `-570.88 ms`).
  - Do `S1.joined_at > event.occurred_at`, PostgreSQL đánh giá `eligible_at_event = false` và **`S1` nhận `0` notification (`noti_count = 0`) cho cả Quiz lẫn Assignment** dù `S1` đã vào lớp trước khi Publish.

![Hiện trạng trước sửa STAB-10.03](before-api.png)
*Hình 1 [TRƯỚC] — Hiện trạng tại commit `0846db0` (render từ [before-api.json](before-api.json) và truy vấn PostgreSQL thực, KHÔNG phải UI ứng dụng): xác nhận 9/9 khoảng trống và lỗi mất 2 notification của `S1` do lệch đồng hồ JVM vs PostgreSQL.*

---

## 3. Các bước đã xử lý và quyết định kỹ thuật theo `execution-rules.md §3`

1. **Tạo `DbClock` (`com.learnclass.common.DbClock`):** Đọc một nguồn giờ duy nhất `SELECT clock_timestamp()` từ PostgreSQL (UTC microsecond).
2. **Tạo `NotificationEventStore` và nâng cấp `NotificationProducer` (`com.learnclass.notification`):**
   - `lockStateAndFetchClock()` giữ khóa `FOR SHARE` trên `notification_state(id=1)` và lấy `clock_timestamp()` UTC microsecond tại điểm tuyến tính hóa (chia sẻ trực tiếp với `QuizService.publish` và `AssignmentService.publish` để `published_at == occurred_at`).
   - `insertEventIfAbsent(...)` dùng `INSERT INTO notification_event (...) VALUES (...) ON CONFLICT (source_type, source_id, event_family, source_version) DO NOTHING RETURNING id`. Khi identity đã tồn tại (replay hoặc gọi đồng thời), `persistIdempotent` trả về `eventId` sẵn có **mà không gọi lại `recipientIdsSupplier`** (không quét lại `class_member`, không bổ sung `Snew`, không đổi `occurred_at`/`payload`/`read_at`).
   - `insertRecipientsIfAbsent(...)` dùng `INSERT INTO notification (...) VALUES (..., NULL, ?) ON CONFLICT (event_id, recipient_id) DO NOTHING` trong cùng transaction PostgreSQL; bất kỳ lỗi ghi nào đều lan truyền để rollback nguyên tử toàn bộ thao tác nghiệp vụ.
3. **Chuẩn hóa thứ tự khóa `class → resource → submission/membership` và nguồn giờ `clock_timestamp()`:**
   - `ClassService.joinClass`: đọc `findByJoinCode` không khóa → trong `txTemplate` khóa `classes` (`lockById`) → kiểm lại tồn tại & membership idempotent → lấy `dbClock.now()` sau khóa lớp → lưu `ClassMember` (giữ fallback `DataIntegrityViolationException`).
   - `ClassService.leaveClass` & `removeMember`: khóa `classes` (`lockById`) → kiểm vai trò/chủ lớp → khóa `class_member` (`lockByClassIdAndStudentId`) → kiểm `checkNoActivity` → xóa và `flush()`.
   - `Quiz`/`QuizRepository`/`QuizService.publish` & `Assignment`/`AssignmentRepository`/`AssignmentService.publish`: đọc scalar `classId` qua `findClassIdById` (không nạp entity vào Hibernate L1 cache để tránh đọc nhầm trạng thái `DRAFT` cũ khi 2 request Publish chạy song song!) → khóa `classes` → khóa `quiz`/`assignment` → kiểm lại quyền/trạng thái/validation theo `dbClock.now()` → lấy `LinearizationState` (`FOR SHARE` + `clock_timestamp()`) → ghi `publish(publishNow)` và gọi `NotificationProducer` dùng đúng cùng `state`.
   - `SubmissionGradeCoordinator`: sau `withGradingGate` và trong `transactions.execute`, khóa `classes.lockById` trước `assignments.lockById`, kiểm lại `classId`/`assignmentId`/chủ lớp/điều kiện chấm/`hasOnTime`/`fileVersion`.
4. **Dừng hỏi và áp dụng Phương án 1 đã được người phụ trách duyệt (`execution-rules.md §3`):**
   - Khi kiểm sớm bộ test nền sau khi chuyển `Quiz.publish`/`Assignment.publish` sang PostgreSQL `clock_timestamp()`, **336/337** test nền Đạt; chỉ duy nhất dòng 120 của `PublicationMetadataIntegrationTest.java` không đạt (`quizPublishUsesServerTimeAndSurvivesRepeat` và `assignmentPublishUsesServerTimeAndSurvivesRepeat`) vì test cũ từ STAB-09.01 đo mốc `before`/`after` bằng Windows JVM `Instant.now()` bị lệch ~570 ms so với Docker WSL2 PostgreSQL `clock_timestamp()`.
   - Đã dừng đúng quy trình, lưu nguyên bằng chứng lỗi tại [blocker-publication-test.txt](blocker-publication-test.txt), ghi `CURRENT.md` và hỏi người phụ trách. Người phụ trách đã **duyệt Phương án 1**: cập nhật đúng 2 dòng lấy mốc `before`/`after` (dòng 115, 117) trong `PublicationMetadataIntegrationTest.java` sang `SELECT clock_timestamp()` qua `jdbc`, giữ nguyên 100% assertion (`before <= actual <= after`, microsecond, `dbTime`, `409`, rollback, concurrent, legacy `NULL`).
5. **Viết bộ kiểm thử production `GATE-STAB-10-03` và chạy sạch `mvn -B -o clean verify` + live JAR:**
   - Thêm 7 integration test đường production trong `NotificationReliabilityAndConcurrencyIntegrationTest` (schema PostgreSQL tạm riêng, không dùng mock producer) + 1 unit test replay không backfill trong `NotificationProducerPolicyTest`.
   - Danh mục 14 file tạo/sửa và SHA-256 đầy đủ lưu tại [source-manifest.json](source-manifest.json) và [source-diff.patch](source-diff.patch); `schema.sql`, `V001`, `pom.xml` bất biến (`git diff` rỗng, SHA-256 không đổi).

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

- **Chạy kiểm sạch `cmd /c "mvn -B -o clean verify"` trên bản sao `logs/stab10-03/after-build/` nối `learnclass_stab10_03_suite`:**
  - **344/344 test Đạt** (`0 fail, 0 error, 0 skip`, 56 suite, gồm +8 test mới STAB-10.03: 7 integration test production `NotificationReliabilityAndConcurrencyIntegrationTest` + 1 unit test replay `NotificationProducerPolicyTest`, và 9/9 `PublicationMetadataIntegrationTest` sau khi áp Phương án 1).
  - Biên dịch sạch từ đầu (`cleanCompileVerified = true`, không có `"Nothing to compile"`), Hibernate `ddl-auto=validate` 14 bảng / 14 JPA repository Đạt, `HHH90003004 = false`, `secretScan = PASS` ([backend-tests.txt](backend-tests.txt), [backend-tests-summary.json](backend-tests-summary.json)).
- **Kiểm chứng live production trên JAR STAB-10.03 (`127.0.0.1:18098` / `learnclass_stab10_03`) — 9/9 Đạt ([after-api.json](after-api.json)):**
  - **L01–L03 (Khắc phục hoàn toàn lỗi trước sửa):** Cutoff `2026-12-20 11:18:42.218477+00` giữ nguyên; `S1`/`S2` join có `joined_at` nằm đúng khoảng PostgreSQL `[dbBeforeJoin, dbAfterJoin]`; ngay sau join, Publish Quiz & Assignment ghi **`quiz.published_at == event.occurred_at == 2026-12-20 11:35:45.296645+00`** và **`assignment.published_at == event.occurred_at == 2026-12-20 11:35:45.372858+00`** (sai lệch `0.00 ms`), `S1` & `S2` nhận đủ `2/2` notification (khắc phục hoàn toàn lỗi mất 2/2 notification ở Hình 1).
  - **L04–L05 (Sự kiện độc lập không gộp nhầm):** 2 Document độc lập cùng filename `same-file.txt` và cùng title `Identical Live Title` tạo đủ 2 `docId` và 2 `DOCUMENT_UPLOADED` event; chấm bài sau hạn thực (+7s) theo chuỗi `null → 8 → 5 → 8` tạo đủ `grade_revision = 3` và 3 event riêng (`NULL->8.00`, `8.00->5.00`, `5.00->8.00`) chỉ cho `S1`, `S2` và `Teacher` không nhận event điểm.
  - **L06–L08 (Cạnh tranh thực tế qua `Barrier(2)`):** 2 request Publish cạnh tranh trả đúng `[200, 409]` với đúng 1 event cho cả Quiz & Assignment; 3 lượt `join` cạnh tranh `Document`/`Quiz`/`Assignment` và 2 lượt `leave` cạnh tranh `Document`/`Assignment` đạt **0 deadlock, 0 HTTP 500**, snapshot người nhận khớp tuyệt đối `joined_at <= occurred_at`, thành viên rời lớp được ẩn metadata (`UNAVAILABLE` / `"Content unavailable"`).
  - **L09:** Kiểm tĩnh nguồn xác nhận **9/9 hạng mục khóa/đồng hồ/dedup đã đạt `true`** (so với `0/9` trước sửa).

![Kết quả live production sau sửa STAB-10.03](after-api.png)
*Hình 2 [SAU] — Đối chiếu 9/9 kiểm live production bằng JAR STAB-10.03 trên cùng DB `learnclass_stab10_03` của Hình 1 (render từ [after-api.json](after-api.json), KHÔNG phải UI ứng dụng).*

![Kết quả Maven clean verify STAB-10.03](backend-tests.png)
*Hình 3 [SAU — TỰ ĐỘNG] — Kết quả `mvn -B -o clean verify` 344/344 Đạt (+8 test mới STAB-10.03), Hibernate 14 bảng và Phương án 1 trên `learnclass_stab10_03_suite` (render từ [backend-tests.txt](backend-tests.txt), KHÔNG phải UI ứng dụng).*

---

## 5. Bảng kết quả kiểm GATE-STAB-10-03

| Biến thể / TC | Thao tác / Lệnh kiểm | Mong đợi | Thực tế | Bằng chứng | Kết quả |
|---|---|---|---|---|---|
| V01: Fault-injection rollback (`NOTI-05`, `DATA-02`) | 3 test fault-injection đường production (`Document`, `Quiz`/`Assignment Publish`, `Grading`) lỗi tại `insertEventIfAbsent` & lỗi sau ghi trước commit | Rollback toàn bộ nghiệp vụ, `published_at=NULL`, `grade_revision` giữ nguyên, xóa file vật lý mới, `0` event/notification giả | 3/3 test Đạt; `0` row giả, `0` file mồ côi trên đĩa, DB & API sạch | [backend-tests.txt](backend-tests.txt), [backend-tests.png](backend-tests.png) | **Đạt** |
| V02: Replay & concurrent dedup (`NOTI-05`, `DATA-02`) | Replay tuần tự + 6 thread song song cùng identity sau khi `S1` mark-read và `Snew` join; 2 Publish cạnh tranh (IT + live L06) | Đúng 1 event, giữ nguyên `occurred_at`/`read_at`, `Snew=0` không backfill; Publish cạnh tranh `[200, 409]` + 1 event | 2 IT + 1 UT + Live L06 Đạt; `Snew=0`, `read_at`/`occurred_at` bất biến, `[200, 409]` | [backend-tests.txt](backend-tests.txt), [after-api.json](after-api.json) | **Đạt** |
| V03: Hai sự kiện độc lập không gộp nhầm (`NOTI-05`, `DATA-02`) | Upload 2 Document cùng filename & title; chấm `null → 8 → 5 → 8` lặp điểm 8 (IT + live L04/L05) | Đủ 2 event Document & 2 notification/Student; đủ 3 revision/event điểm riêng cho chủ bài | IT + Live L04/L05 Đạt; 2 event Document, `grade_revision=3` với 3 event riêng | [backend-tests.txt](backend-tests.txt), [after-api.json](after-api.json) | **Đạt** |
| V04: Cạnh tranh thứ tự khóa & nguồn giờ thống nhất (`NOTI-05`, `DATA-02`) | 6 vòng `join` vs `Upload`/`Publish` + 4 vòng `leave` vs `Upload`/`Publish` (IT) + Live L02/L03/L07/L08/L09 | 0 deadlock, 0 HTTP 500, `recipient ⇔ joined_at <= occurred_at`, `published_at == occurred_at`, 9/9 khóa/giờ đạt | IT + Live L02/L03/L07/L08/L09 Đạt; 0 deadlock/500, `delta=0.00 ms`, 0 mất notification | [backend-tests.txt](backend-tests.txt), [after-api.png](after-api.png) | **Đạt** |
| V05: Hồi quy clean verify, Phương án 1, bất biến & secret | `cmd /c "mvn -B -o clean verify"`, rà SHA-256 `schema.sql`/`V001`/`pom.xml`, rà secret log Maven + runtime | 0 fail/0 err/0 skip, biên dịch sạch, ORM 14 bảng Đạt, `HHH90003004=false`, bất biến schema, `secretScan=PASS` | **344/344 Đạt**, `cleanCompile=true`, `orm=PASS`, `HHH90003004=false`, bất biến Đạt, `secretScan=PASS` | [backend-tests-summary.json](backend-tests-summary.json), [source-manifest.json](source-manifest.json), [blocker-publication-test.txt](blocker-publication-test.txt) | **Đạt** |

---

## 6. Kết luận và bước tiếp theo

- **Kết luận bước STAB-10.03 (`GATE-STAB-10-03`):** **ĐẠT** — đủ toàn bộ kiểm đường production (`344/344` clean Maven verify gồm `+8` test mới STAB-10.03 và `9/9` `PublicationMetadataIntegrationTest` sau khi áp Phương án 1 đã duyệt; `9/9` live production JAR), đối chiếu trước–sau trên cùng DB thử, hồ sơ lịch sử blocker giữ nguyên, báo cáo Markdown/Word kiểm từng trang headless và `secretScan=PASS`.
- **Tiến độ STAB-10 và toàn đợt:** STAB-10 đạt **3/6 GATE** (`GATE-STAB-10-01` & `GATE-STAB-10-02` đã duyệt, `GATE-STAB-10-03` Đạt); toàn đợt **44/59 GATE**, vẫn giữ **13/20 AC** (chưa chốt `GATE-STAB-10-04..06`, `AC-NOTI-01..06` hay UI `STAB-11`).
- **Tài nguyên thử & người dùng:** Backend thử `18098` đã dừng; container DB thử `learnclass-stab10-03-pg` (`127.0.0.1:15439`) giữ mở hỗ trợ review; toàn bộ dịch vụ/DB/file người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`) giữ nguyên; chưa commit/push/merge.
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-10.03` trước khi triển khai `STAB-10.04`.
