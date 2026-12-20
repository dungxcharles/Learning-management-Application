# Báo cáo bước STAB-10.04 (run-01) — Cutoff bền vững qua restart, biên thành viên, Teacher empty và Target Guard (`GET /api/v1/notifications/{id}/target`)

- **Task / Step / Lượt:** `STAB-10` / `STAB-10.04` / `run-01`
- **Cổng nghiệm thu đối chứng:** `GATE-STAB-10-04` (`TC-STAB-NOTI-06`, `TC-STAB-NOTI-07`, `TC-STAB-DATA-02`) và `GATE-STAB-10-05` (`TC-STAB-NOTI-10` API, `TC-STAB-NOTI-11` API) — chốt 2 gate này (`5/6 GATE` của `STAB-10`)
- **Thời điểm thực hiện:** Bắt đầu `2026-12-20T19:08:30+07:00` · Hoàn tất kiểm `2026-12-20T19:24:08+07:00`
- **Nhánh / HEAD / Build:** `codex/stab09-complete`, nền HEAD `0846db0` + mã `STAB-10.03` đã duyệt (không tạo nhánh mới, không commit/push/merge) · JAR build sạch SHA-256 `bd90599f3d34cc21233e60d24476531b8ef47ed01a14589f051e7540fc0cae0f` (khớp 203/203 file nguồn)
- **Môi trường thử độc lập:** Docker PostgreSQL 16 `learnclass-stab10-04-pg` (`127.0.0.1:15440`, UTF-8 `LOCALE 'C'`, 3 DB `learnclass_stab10_04` 14 bảng với `activated_at=NULL` ban đầu, `learnclass_stab10_04_before` cho baseline, `learnclass_stab10_04_suite` cho Maven), backend thử `127.0.0.1:18099`, build sao chép trong `logs/stab10-04/after-build/` (JDK 17, Maven 3.10.1 offline). Toàn bộ dịch vụ/DB người dùng (`learnclass-postgres:5432`, Windows PostgreSQL `5433`/PID `7208`, backend `8080`/PID `24224`, frontend `5173`/PID `24276`, `backend/target`) và 3 container thử trước (`10.01`/`10.02`/`10.03`) giữ nguyên.
- **Tệp báo cáo Word cùng thư mục:** [report.docx](report.docx) · [document-validation.json](document-validation.json) · [image-manifest.json](image-manifest.json)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Mục tiêu STAB-10.04:**
  1. Triển khai endpoint `GET /api/v1/notifications/{id}/target` theo hợp đồng `docs/api.md §STAB-06.02`:
     - Bắt buộc JWT hợp lệ (`401` khi chưa đăng nhập hoặc token đã logout).
     - Kiểm tra role `STUDENT` **trước khi truy vấn DB** (`Teacher` luôn nhận `403 FORBIDDEN` cho cả ID tồn tại lẫn không tồn tại).
     - ID `<= 0` hoặc không tồn tại → `404 NOT_FOUND` thông báo generic; ID thuộc người nhận khác (`S2` gọi ID của `S1`) → `403 FORBIDDEN` thông báo generic không lộ metadata.
     - Chia sẻ đúng một hàm `evaluateTargetAccess(...)` giữa `GET /api/v1/notifications` (`AVAILABLE`/`UNAVAILABLE`) và `GET /api/v1/notifications/{id}/target` (`200`/`403`/`404`): kiểm tồn tại lớp (`event.classId == null` hoặc lớp đã xóa → `404`), sau đó kiểm tư cách thành viên lớp (`class_member` không tồn tại → `403` **trước khi tra tài nguyên bên trong lớp** để không tạo resource-existence oracle), rồi kiểm tài nguyên đích (`DOCUMENT` bị xóa/lệch lớp → `404`; `QUIZ` bị xóa/không `PUBLISHED` → `404`, vi phạm `EligibilityPolicy` → `403`; `ASSIGNMENT` bị xóa/không `PUBLISHED` → `404`; `SUBMISSION` khác chủ → `403`, xóa/lệch → `404`). Không ảnh hưởng `PATCH /read` và không rollback `read_at` khi `/target` trả `403`/`404`.
  2. Kiểm chứng đầy đủ `GATE-STAB-10-04` (`TC-STAB-NOTI-06`, `TC-STAB-NOTI-07`, `TC-STAB-DATA-02`): dữ liệu trước cutoff (`0` event), bật cutoff một lần (`0` backfill), **restart cả backend JVM lẫn Docker PostgreSQL container** (giữ nguyên `activated_at` từng microsecond, trigger chặn `UPDATE`/`DELETE` bằng `ERRCODE 23514`), chấm lại bài cũ sau cutoff vẫn phát `ASSIGNMENT_GRADE_UPDATED`, `Draft` trước join / `Publish` sau join, `EligibilityPolicy` Quiz vs Assignment, và biên microsecond `joined_at == occurred_at` vs `joined_at > occurred_at`.
  3. Kiểm chứng đầy đủ `GATE-STAB-10-05` (`TC-STAB-NOTI-10` API, `TC-STAB-NOTI-11` API): Teacher luôn `200` rỗng (`0` hàng DB) và `403` trên `/target` & `/read`; Target guard đủ các ca còn quyền (`200` + download/detail `200`), bị xóa (`UNAVAILABLE` + `/target` `404` generic + download `404`), mất quyền lớp (`leave` và `removeMember` → `UNAVAILABLE` + `/target` `403` generic kể cả sau khi tài nguyên bị xóa + download/detail `403` không bypass), cross-account (`403`), và `read_at` bền vững.
- **Nguồn đối chiếu:** [Spec STAB v1.1 §6, §7.3, AC-NOTI-02/04/06](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02 (§2–§3)](../../../../../docs/api.md), [docs/erd.md §STAB-06.02](../../../../../docs/erd.md), [stab-10-notifications-backend.md (plan)](../../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md), [stab-10-notifications-backend.md (test)](../../../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md), [cases.md](../../../../../docs/tests/stabilization/cases.md).
- **Ranh giới nghiệm thu:** Chỉ chốt `GATE-STAB-10-04` và `GATE-STAB-10-05` (`5/6 GATE` của `STAB-10`). Không chốt `GATE-STAB-10-06` (`STAB-10.05`), không chốt `AC-NOTI-01..06` hay UI `STAB-11`; giữ nguyên SHA-256 `schema.sql`, `V001`, `pom.xml` và không sửa ngược hồ sơ `STAB-10.01..03`.

---

## 2. Hiện trạng ban đầu trước khi sửa

Trước khi sửa mã STAB-10.04, đã dựng container PostgreSQL 16 `learnclass-stab10-04-pg` (`127.0.0.1:15440`) với DB runtime `learnclass_stab10_04` giữ nguyên `activated_at = NULL` và DB baseline `learnclass_stab10_04_before`, chạy JAR STAB-10.03 trên cổng `18099` và ghi nhận [before-environment.json](before-environment.json), [test-plan.json](test-plan.json), [before-api.json](before-api.json):

- Kiểm tĩnh mã nguồn tại STAB-10.03 xác nhận `NotificationController` chưa có route `GET /{id}/target`, `NotificationService` chưa có `resolveTarget(id)` và chưa tách quyết định `403` vs `404`.
- Trên 1 notification thật (`id = 1`) thuộc `S1` (thành viên lớp hợp lệ, tài liệu tồn tại): chưa đăng nhập trả `401` (Security filter), nhưng cả **`S1` (kỳ vọng `200`), `S2` (kỳ vọng `403`) và `Teacher` (kỳ vọng `403`) đều nhận `404 NOT_FOUND`** do endpoint chưa tồn tại.

![Hiện trạng trước sửa STAB-10.04](before-api.png)
*Hình 1 [TRƯỚC] — Hiện trạng tại mã STAB-10.03 trên cổng `18099` / `learnclass_stab10_04_before` (render từ [before-api.json](before-api.json), KHÔNG phải UI ứng dụng): `GET /api/v1/notifications/1/target` trả `404` cho cả `S1`, `S2` và `Teacher`.*

---

## 3. Các bước đã xử lý

1. **Bổ sung truy vấn fetch-join trong `NotificationRepository.java`:** Thêm `findByIdWithEvent(Long id)` (`SELECT n FROM Notification n JOIN FETCH n.event WHERE n.id = :id`) nạp thông báo kèm event trong 1 câu truy vấn.
2. **Thống nhất logic kiểm quyền sống trong `NotificationService.java`:**
   - Thêm hằng số thông báo generic `GENERIC_FORBIDDEN_MESSAGE = "Bạn không có quyền truy cập nội dung này"` và `GENERIC_NOT_FOUND_MESSAGE = "Nội dung không tồn tại"`, cùng kiểu kết quả dùng chung `TargetAccessDecision(AVAILABLE | FORBIDDEN | NOT_FOUND, Clazz)`.
   - Hợp nhất `evaluateTargetAccess(...)` cho cả `list(...)` và `resolveTarget(Long id)` (bổ sung nạp `event.getClassId()` trong `projectItems` và kiểm tồn tại lớp → tư cách thành viên lớp → tồn tại/trạng thái/chủ sở hữu/`EligibilityPolicy` tài nguyên đích để loại bỏ hoàn toàn resource-existence oracle khi mất quyền lớp).
   - Triển khai `resolveTarget(Long id)` (`@Transactional(readOnly = true)`): kiểm `Role.STUDENT` trước DB (`Teacher` → `403`), kiểm `id <= 0` / không tồn tại (`404` generic), kiểm chủ sở hữu recipient (`403` generic), rồi ánh xạ kết quả `evaluateTargetAccess` sang `200 NotificationTargetResponse {kind, classId, resourceId}`, `403` generic hoặc `404` generic.
3. **Mở route `GET /api/v1/notifications/{id}/target` trong `NotificationController.java`:** Gắn `@GetMapping("/{id}/target")` gọi `notificationService.resolveTarget(id)`.
4. **Viết 2 bộ integration test đường production trên schema PostgreSQL tạm riêng:**
   - `NotificationCutoffAndMembershipIntegrationTest` (`GATE-STAB-10-04`: `TC-STAB-NOTI-06`, `TC-STAB-NOTI-07`, `TC-STAB-DATA-02`, gồm cả biên chính xác từng microsecond `joined_at == occurred_at` vs `+1µs` và trigger `ERRCODE 23514`).
   - `NotificationTargetGuardAndTeacherEmptyIntegrationTest` (`GATE-STAB-10-05`: `TC-STAB-NOTI-11` API & `TC-STAB-NOTI-10` API, gồm cả kiểm không oracle khi tài nguyên bị xóa sau lúc mất quyền lớp, `EligibilityPolicy` `403`, xóa lớp `ON DELETE SET NULL` → `404`, và bảo toàn `read_at`).
5. **Chạy kiểm sạch `mvn -B -o clean verify` và kiểm live production có restart thực cả JVM & Docker PostgreSQL:** Danh mục 5 file sửa/thêm và SHA-256 lưu tại [source-manifest.json](source-manifest.json) và [source-diff.patch](source-diff.patch); `schema.sql`, `V001`, `pom.xml` giữ nguyên SHA-256.

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

- **Chạy kiểm sạch `cmd /c "mvn -B -o clean verify"` trên bản sao `logs/stab10-04/after-build/` nối `learnclass_stab10_04_suite`:**
  - **348/348 test Đạt** (`0 fail, 0 error, 0 skip`, 58 suite, gồm +4 IT sản phẩm mới bao phủ toàn bộ `GATE-STAB-10-04` và `GATE-STAB-10-05`).
  - Biên dịch sạch từ đầu (`cleanCompileVerified = true`, không có `"Nothing to compile"`), Hibernate `ddl-auto=validate` 14 bảng / 14 JPA repository Đạt, `HHH90003004 = false`, `secretScan = PASS` ([backend-tests.txt](backend-tests.txt), [backend-tests-summary.json](backend-tests-summary.json)).
- **Kiểm chứng live production trên JAR STAB-10.04 (`127.0.0.1:18099` / `learnclass_stab10_04`) — 9/9 Đạt ([after-api.json](after-api.json)):**
  - **GATE-STAB-10-04 (L01–L05):**
    - `L01`: Khi `notification_state = 1|NULL`, upload Document, Publish Quiz/Assignment (`published_at` vẫn ghi) và nộp/chấm điểm `null → 5` sinh `0` event và `0` notification.
    - `L02`: Bật `activated_at = 2026-12-20 12:22:55.689912+00` đúng 1 lần trên `learnclass_stab10_04` → `0` backfill trên API đọc của `S1`/`S2`/`Teacher`.
    - `L03`: Dừng hẳn backend JVM Boot #1 (`PID 24500`), chạy **`docker restart learnclass-stab10-04-pg`**, khởi động lại backend JVM Boot #2 (`PID 17048`) và đăng nhập lại → `activated_at` giữ nguyên tuyệt đối `2026-12-20 12:22:55.689912+00`, vẫn `0` backfill, và trigger PostgreSQL chặn cả `UPDATE NULL`, `UPDATE` đổi mốc lẫn `DELETE` (`ERRCODE 23514`).
    - `L04`: Chấm sửa điểm `5 → 9` cho bài Assignment cũ tạo trước cutoff → `S1` nhận `ASSIGNMENT_GRADE_UPDATED` và `/target` trả `200 {kind: "ASSIGNMENT", classId: 1, resourceId: 1}`; `S2 = 0`.
    - `L05`: `Snew` vào lớp sau Document cũ & sau khi tạo Draft Quiz/Assignment → `0` backfill trước join; sau khi Teacher Publish cả hai → `Snew` nhận đủ 2 thông báo (`QUIZ_PUBLISHED` & `ASSIGNMENT_PUBLISHED`).
  - **GATE-STAB-10-05 (L06–L09):**
    - `L06`: Sau Student join/submit/replace và Teacher upload/Publish/chấm → Teacher `GET /notifications` luôn `200` rỗng (`items=[]`, `unreadCount=0`, `nextCursor=null`, DB `0` hàng); Teacher gọi `/target` và `/read` (cả ID tồn tại & không tồn tại) đều trả `403`.
    - `L07`: `/target` trả `401` khi chưa login hoặc dùng token đã logout, `404` generic cho ID `0`/không tồn tại, `403` generic khi `S2` gọi ID của `S1`; các mục còn quyền (Document/Quiz/Assignment) trả `200` đúng `{kind, classId, resourceId}` và endpoint chi tiết/download đích trả `200`.
    - `L08`: Xóa Document & Quiz → list trả `UNAVAILABLE` / `"Content unavailable"` / `null`, `/target` trả `404` generic không lộ metadata, download trực tiếp `404`, `PATCH /read` vẫn `200` và `read_at` giữ nguyên sau khi gọi `/target` `404`.
    - `L09`: `S2` tự rời lớp (`leave`) và `Snew` bị Teacher xóa (`removeMember`) → list ẩn toàn bộ metadata (`UNAVAILABLE`), `/target` và download trực tiếp trả `403` generic; sau khi Teacher tiếp tục xóa `Guard Secret Doc Beta`, cả `S2` và `Snew` **vẫn nhận `403`** (không lộ oracle `404`), `read_at` của `S2` giữ nguyên và `Snew` vẫn mark-read được (`200`).

![Kết quả live production STAB-10.04 sau sửa](after-api.png)
*Hình 2 [SAU] — Đối chiếu 9/9 kiểm live production trên JAR STAB-10.04 gồm restart JVM + Docker PostgreSQL và ma trận Target Guard (render từ [after-api.json](after-api.json), KHÔNG phải UI ứng dụng).*

![Kết quả Maven clean verify STAB-10.04](backend-tests.png)
*Hình 3 [SAU — TỰ ĐỘNG] — Kết quả `mvn -B -o clean verify` 348/348 Đạt (+4 IT production mới STAB-10.04, Hibernate 14 bảng) trên `learnclass_stab10_04_suite` (render từ [backend-tests.txt](backend-tests.txt), KHÔNG phải UI ứng dụng).*

---

## 5. Bảng kết quả kiểm GATE-STAB-10-04 và GATE-STAB-10-05

| Biến thể / Gate / TC | Thao tác / Lệnh kiểm | Mong đợi | Thực tế | Bằng chứng | Kết quả |
|---|---|---|---|---|---|
| V01 (`GATE-STAB-10-04` / `NOTI-06`, `DATA-02`) | Pre-cutoff Doc/Quiz/Asg/Grade → bật cutoff 1 lần → dừng JVM & `docker restart learnclass-stab10-04-pg` → login lại → thử `UPDATE`/`DELETE` state → chấm lại bài cũ `5→9` (IT + Live L01..L04) | `0` event trước cutoff, `0` backfill sau bật & sau restart, `activated_at` bất biến, trigger `23514`, bài cũ sửa điểm mới vẫn notify `S1` | IT + Live L01..L04 Đạt; `activated_at` khớp từng microsecond qua JVM+PG restart, `23514` chặn 3/3 lệnh, regrade `5→9` notify `S1` | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) | **Đạt** |
| V02 (`GATE-STAB-10-04` / `NOTI-07`) | Pre-join Doc + Draft Quiz/Asg trước join → `Snew` join → Publish; kiểm `EligibilityPolicy` Quiz vs Assignment; kiểm biên microsecond `joined_at == occurred_at` vs `+1µs` (IT + Live L05) | `0` backfill trước join; `Snew` nhận cả Quiz & Asg Publish sau join; `joined_at > deadline` loại Quiz nhưng giữ Asg; `==` bao gồm, `>` loại | IT + Live L05 Đạt; `Snew=0` trước Publish, `2` sau Publish; `joined_at == occurred_at` nhận `1`, `+1µs` nhận `0`; Quiz loại / Asg giữ | [backend-tests.txt](backend-tests.txt), [after-api.json](after-api.json) | **Đạt** |
| V03 (`GATE-STAB-10-05` / `NOTI-11` API) | Student join/submit/replace + Teacher upload/Publish/grade/regrade → Teacher gọi list, `/target`, `/read` với cả ID thật & ID không tồn tại (IT + Live L06) | Teacher list `200` rỗng (`items=[]`, `unread=0`, DB `0` hàng); `/target` & `/read` đều `403` cho cả ID tồn tại lẫn không tồn tại | IT + Live L06 Đạt; Teacher `items=[]`, `unread=0`, DB `0` hàng; `[403, 403, 403, 403]` | [after-api.json](after-api.json), [backend-tests.txt](backend-tests.txt) | **Đạt** |
| V04 (`GATE-STAB-10-05` / `NOTI-10` API) | `/target` auth (`401` unauth & logged-out), `200` còn quyền + detail/download, `404` generic xóa resource/xóa lớp, `403` generic mất lớp (`leave`/`removeMember` không oracle sau xóa), `EligibilityPolicy` `403`, cross-account `403`, `read_at` giữ nguyên (IT + Live L07..L09) | Đủ ma trận `401`/`200`/`403`/`404` khớp `AVAILABLE`/`UNAVAILABLE`, thông báo generic không lộ metadata, không bypass download, `read_at` bền | IT + Live L07..L09 Đạt; `0` lộ metadata, `0` oracle sau xóa, `0` bypass download, `read_at` giữ nguyên | [after-api.png](after-api.png), [backend-tests.txt](backend-tests.txt) | **Đạt** |
| V05 (Hồi quy clean verify & bất biến) | `cmd /c "mvn -B -o clean verify"`, kiểm SHA-256 `schema.sql`/`V001`/`pom.xml`, rà secret toàn bộ log Maven + Boot #1/#2 | `0` fail/err/skip, biên dịch sạch, ORM 14 bảng Đạt, `HHH90003004=false`, bất biến schema, `secretScan=PASS` | **348/348 Đạt**, `cleanCompile=true`, `orm=PASS`, `HHH90003004=false`, bất biến Đạt, `secretScan=PASS` | [backend-tests-summary.json](backend-tests-summary.json), [source-manifest.json](source-manifest.json) | **Đạt** |

---

## 6. Kết luận và bước tiếp theo

- **Kết luận bước STAB-10.04 (`GATE-STAB-10-04` và `GATE-STAB-10-05`):** **ĐẠT CẢ 2/2 GATE** — đủ kiểm tự động đường production (`348/348` clean Maven verify gồm `+4` IT mới), live production JAR (`9/9` gồm dừng JVM + `docker restart learnclass-stab10-04-pg` + khởi động lại JVM), đối chiếu trước–sau cho `/target`, báo cáo Markdown/Word kiểm từng trang headless và `secretScan=PASS`.
- **Tiến độ STAB-10 và toàn đợt:** STAB-10 đạt **5/6 GATE** (`GATE-STAB-10-01`, `10-02`, `10-03` đã duyệt; `GATE-STAB-10-04`, `10-05` Đạt); toàn đợt **46/59 GATE**, vẫn giữ **13/20 AC** (chưa chốt `GATE-STAB-10-06` thuộc `STAB-10.05`, chưa chốt `AC-NOTI-01..06` hay UI `STAB-11`).
- **Tài nguyên thử & người dùng:** Backend thử `18099` đã dừng; container DB thử `learnclass-stab10-04-pg` (`127.0.0.1:15440`) giữ mở hỗ trợ review; toàn bộ dịch vụ/DB/file người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`) và các container/hồ sơ `STAB-10.01..03` giữ nguyên; chưa commit/push/merge.
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-10.04` trước khi triển khai `STAB-10.05` (`GATE-STAB-10-06`).
