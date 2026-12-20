# Báo cáo step `STAB-10.05` — Hồi quy backend trọn luồng, kiểm migration/ORM 2 đường, quét secret & bàn giao hợp đồng API cho `STAB-11` (`run-01`)

> **Thông tin phiên:** Thực hiện ngày `2026-12-20` (`21:20:00+07:00` → `21:36:30+07:00`) · Nhánh `codex/stab09-complete` (nền HEAD `0846db0` + mã `STAB-10.03` & `STAB-10.04` đã duyệt; chưa commit/push/merge) · JAR sạch SHA-256 `bd90599f3d34cc21233e60d24476531b8ef47ed01a14589f051e7540fc0cae0f` (khớp 204/204 file `backend/src` + `pom.xml`) · Môi trường thử độc lập: Docker PostgreSQL 16 `learnclass-stab10-05-pg` (`127.0.0.1:15441`, 4 DB UTF-8 `LOCALE 'C'`) & backend thử `127.0.0.1:18100` (đã dừng sau kiểm).
> **Bản Word cùng thư mục:** [report.docx](report.docx) · [Xác thực Word & ảnh](document-validation.json) · [Mục lục STAB-10](../../README.md)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Step & GATE bắt buộc:** `STAB-10.05` — chốt duy nhất `GATE-STAB-10-06` (*Hồi quy backend và bàn giao API*) theo [plan STAB-10](../../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md) và [checklist test STAB-10](../../../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md).
- **Đối chứng yêu cầu:** `TC-STAB-DATA-02`, `NOTI-01..08/12` (mức API), `AS-07/08`, `QZ/AS Publish`, [Spec STAB v1.1 §6 & §7.3](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02](../../../../../docs/api.md) và [docs/erd.md §STAB-06.02](../../../../../docs/erd.md).
- **Bốn trụ cột kiểm chứng bắt buộc:**
  1. **Migration 2 đường & Hibernate `ddl-auto=validate` (`TC-STAB-DATA-02`):** so sánh cấu trúc 14 bảng giữa DB sạch (`schema.sql`) và DB legacy 11 bảng từ commit `de88a1c` nâng cấp qua `V001__stabilization_publish_notifications.sql` (chuẩn hóa CRLF→LF thân hàm `protect_notification_state`), bảo toàn 100% dữ liệu/file legacy (`published_at=NULL`, `grade_revision=0`, `notification_state=(1,NULL)`), xác nhận JAR STAB-10 khởi động `ddl-auto=validate` trên cả 2 DB và kiểm regrade bài cũ `7.50 → 8.50` sau khi bật cutoff một lần trên DB legacy thử riêng.
  2. **Bộ test hồi quy sạch toàn backend:** `cmd /c "mvn -B -o clean verify"` trên bản sao source khớp 100% SHA-256 nối DB UTF-8 riêng `learnclass_stab10_05_suite`, 0 fail/0 error/0 skip, biên dịch sạch từ đầu (không có `"Nothing to compile"`), `HHH90003004=false`, tổng hợp đủ 6 nhóm hồi quy.
  3. **Live end-to-end API bàn giao cho `STAB-11` & quét secret toàn diện:** kiểm trực tiếp trên JAR STAB-10 cổng `127.0.0.1:18100` (`learnclass_stab10_05_live`) trọn luồng `NOTI-01..08/12`, `AS-07/08`, `QZ/AS Publish`, phân trang keyset/cursor, `PATCH /read`, `GET /target`, Teacher empty; quét secret trên toàn bộ log Maven, log boot/runtime và tệp bằng chứng.
  4. **Đối chiếu hợp đồng 1-1 & cập nhật mục bàn giao:** lập [contract-crosscheck.json](contract-crosscheck.json) và bổ sung tiểu mục trạng thái triển khai/bàn giao `STAB-10` ở cuối `§STAB-06.02` trong `docs/api.md` & `docs/erd.md` (giữ nguyên toàn bộ thiết kế STAB-06 lịch sử).
- **Ranh giới nghiêm ngặt:** không sửa mã nghiệp vụ backend (vì không phát hiện lỗi hồi quy/sai lệch hợp đồng), giữ nguyên SHA-256 `schema.sql`, `V001`, `pom.xml` và hồ sơ `STAB-10.01..04/run-01`; không đụng DB/dịch vụ người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`); **chưa bắt đầu `STAB-11` và chưa chốt `AC-NOTI-01..06` hay biến thể trình duyệt `NOTI-09/10/11/13`**.

---

## 2. Hiện trạng ban đầu trước xử lý

Trước khi chạy kiểm chứng `STAB-10.05` và cập nhật tài liệu bàn giao, trạng thái repo và môi trường được ghi nhận tại [before-environment.json](before-environment.json), [test-plan.json](test-plan.json) và [before-handoff.json](before-handoff.json):

- `STAB-10.01..10.04` đã hoàn tất và được người phụ trách duyệt (**5/6 GATE** của STAB-10; toàn đợt **46/59 GATE, 13/20 AC**); `GATE-STAB-10-06` (`STAB-10.05`) vẫn ở trạng thái **`Chưa chạy`**.
- `docs/api.md` (265 dòng, SHA-256 `1ddde1cedd4fad4f...`, mục cuối `### 4. Điểm nối và kiểm chứng còn lại`) và `docs/erd.md` (242 dòng, SHA-256 `18b8101d0df310e8...`, mục cuối `### Nghiệm thu06.04 ngày09/12/2026 — chỉ dữ liệu/harness`) chưa có tiểu mục xác nhận hoàn tất và bàn giao backend `STAB-10` cho `STAB-11`.
- Chưa chạy kiểm chứng migration 2 đường (`schema.sql` sạch vs legacy 11 bảng `de88a1c` → `V001` + regrade `7.50 → 8.50`), chưa chạy bộ hồi quy tổng hợp 6 nhóm `mvn -B -o clean verify`, và chưa chạy live API handoff + quét secret tổng thể trên bản code hoàn chỉnh của `STAB-10`.

![Hiện trạng trước STAB-10.05](before-handoff.png)
*Hình 1 [TRƯỚC] — Hiện trạng rà soát trước `STAB-10.05` (render từ `before-handoff.json` — KHÔNG phải UI ứng dụng).*

---

## 3. Các bước đã thực hiện

1. **Dựng môi trường thử độc lập & bản sao build:** tạo container PostgreSQL 16.16 `learnclass-stab10-05-pg` tại `127.0.0.1:15441` với 4 DB UTF-8 `LOCALE 'C'` (`learnclass_stab10_05_fresh`, `learnclass_stab10_05_legacy`, `learnclass_stab10_05_suite`, `learnclass_stab10_05_live`); sao chép `backend/pom.xml` + `backend/src` sang `logs/stab10-05/after-build/` và xác minh 204/204 file khớp 100% SHA-256 (0 lệch).
2. **Chạy sạch trọn bộ hồi quy backend (`mvn -B -o clean verify`):** thực thi bằng `cmd /c` (JDK 17, offline) trên `learnclass_stab10_05_suite`, xuất log đã che dòng Spring generated password vào [backend-tests.txt](backend-tests.txt) và tổng hợp 6 nhóm hồi quy tại [backend-tests-summary.json](backend-tests-summary.json).
3. **Kiểm migration 2 đường & Hibernate `ddl-auto=validate` (`TC-STAB-DATA-02`):**
   - **Đường 1 (`learnclass_stab10_05_fresh`):** nạp `schema.sql` bằng `psql -X -v ON_ERROR_STOP=1`, kiểm 14 bảng / 54 constraint / 35 index / 2 trigger / `notification_state=(1, NULL)`, khởi động JAR STAB-10 mới build với `ddl-auto=validate` xác nhận 14/14 JPA repository hợp lệ và 0 lỗi schema.
   - **Đường 2 (`learnclass_stab10_05_legacy`):** nạp đúng schema legacy 11 bảng từ commit `de88a1c`, seed dữ liệu & file PDF thật (Teacher, Student, Class `LEG005`, `class_member`, Document, Published Quiz + Question/Options, Published Assignment đã quá hạn, Submission đã chấm `7.50`), chụp snapshot trước migrate, chạy `V001__stabilization_publish_notifications.sql` bằng `psql -X -v ON_ERROR_STOP=1 --single-transaction`, so sánh cấu trúc 6 hạng mục với Đường 1, khởi động JAR STAB-10 `ddl-auto=validate`, đọc API legacy `200`, bật cutoff một lần trên DB thử này rồi tải file kiểm SHA-256 và regrade `7.50 → 8.50`. Ghi kết quả vào [migration-validation.json](migration-validation.json).
4. **Kiểm live end-to-end STAB-11 API handoff & quét secret toàn diện:** nạp `schema.sql` vào `learnclass_stab10_05_live`, bật cutoff một lần, chạy JAR STAB-10 trên `127.0.0.1:18100`, kiểm đầy đủ 8 kịch bản `H01..H08` ([after-api.json](after-api.json)), dừng sạch backend `18100`, và quét secret trên 13 file (Maven log, 6 file boot stdout/stderr của 3 lượt chạy JAR, và toàn bộ JSON/bằng chứng trong `run-01`).
5. **Đối chiếu hợp đồng 1-1 & cập nhật tài liệu bàn giao:** chạy kiểm tự động 10 hạng mục hợp đồng ([contract-crosscheck.json](contract-crosscheck.json)) khớp 10/10 giữa mã backend thực tế với `docs/api.md §STAB-06.02` & `docs/erd.md §STAB-06.02`; bổ sung tiểu mục trạng thái triển khai & bàn giao STAB-10 ở cuối `§STAB-06.02` trong `docs/api.md` và `docs/erd.md` (giữ nguyên toàn bộ phần lịch sử phía trên; xuất [source-diff.patch](source-diff.patch) và [source-manifest.json](source-manifest.json)).

| Hạng mục thay đổi / giữ nguyên trong `STAB-10.05` | Số file | Chi tiết kiểm toàn vẹn |
|---|---:|---|
| Mã nguồn Java backend (`backend/src/**`) | 0 (không sửa) | Không phát hiện lỗi hồi quy hay sai lệch hợp đồng; giữ nguyên 100% mã `STAB-10.01..10.04` đã duyệt. |
| `docs/api.md` và `docs/erd.md` | 2 (bổ sung cuối `§STAB-06.02`) | Chỉ thêm mục trạng thái triển khai & bàn giao STAB-10 cho STAB-11; giữ nguyên 100% lịch sử STAB-06/09. |
| `schema.sql`, `V001__*.sql`, `pom.xml` | 0 (bất biến) | Xác minh `git diff` rỗng và SHA-256 khớp tuyệt đối với STAB-06 & STAB-10.01..04. |
| Hồ sơ `STAB-10.01..04/run-01` & dịch vụ người dùng | 0 (bất biến) | Không sửa ngược báo cáo cũ; không chạm DB/server/file người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`). |

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

Toàn bộ 4 khoảng trống (`GAP-01..GAP-04`) ở hiện trạng trước xử lý đều đã được đóng trọn vẹn với tỷ lệ đạt 100%, không có bài test nào bị bỏ qua hoặc lỗi:

- **Migration 2 đường & ORM validate (`TC-STAB-DATA-02`, 8/8 Đạt — [migration-validation.json](migration-validation.json)):** Đường 1 (`learnclass_stab10_05_fresh`) và Đường 2 (`learnclass_stab10_05_legacy` từ 11 bảng `de88a1c` → `V001`) khớp **100%** trên cả 6 hạng mục (14 bảng, 104 cột, 54 constraint, 35 index, 2 trigger `guard_notification_state_row`/`guard_notification_state_truncate`, hàm `protect_notification_state` chuẩn hóa LF — 0 sai khác); dữ liệu 11 bảng và SHA-256 cả 2 file PDF bảo toàn 100%, `published_at=NULL`, `grade_revision=0`, `notification_state=(1, NULL)`, `0` event/notification; JAR STAB-10 `ddl-auto=validate` 14/14 JPA repo đạt trên cả 2 DB; sau khi bật cutoff một lần (`2026-12-20 14:32:56.241318+00`) và sửa điểm submission legacy `7.50 → 8.50`, tạo đúng `ASSIGNMENT_GRADE_UPDATED` (`source_version=1`, `grade_revision=1`, `scoreBefore=7.50`, `scoreAfter=8.50`, không tạo giả `ASSIGNMENT_GRADED`) và `GET /target` trả `200`.
- **Bộ test hồi quy toàn backend (`mvn -B -o clean verify`, 348/348 Đạt — [backend-tests.txt](backend-tests.txt), [backend-tests-summary.json](backend-tests-summary.json)):** 58 suite / 6 nhóm hồi quy đạt 100% (`NOTI-01..08/12`: 8 suite / 39 test; `AS-07/08 & Submission`: 6 suite / 27 test; `QZ/AS Publish & Core`: 29 suite / 174 test gồm `PublicationMetadataIntegrationTest` 9/9; `Document & Storage`: 3 suite / 27 test; `Class & Eligibility`: 5 suite / 39 test; `Auth/User/Security`: 7 suite / 42 test); biên dịch sạch (`cleanCompileVerified=true`, không có `"Nothing to compile"`), Hibernate `ddl-auto=validate` 14 bảng/14 repo Đạt, `HHH90003004=false`, `secretScan=PASS` trên 13 file log/evidence.
- **Live end-to-end API bàn giao STAB-11 (8/8 Đạt — [after-api.json](after-api.json)) & đối chiếu hợp đồng 1-1 (10/10 khớp — [contract-crosscheck.json](contract-crosscheck.json)):** đầy đủ `NOTI-01..08/12`, `AS-07/08` (pre-deadline `400`, stale `fileVersion` `409`, bad score `400`, `null→0→8→0` tạo 3 revision, `0.00`/feedback-only = 0 event), `QZ/AS Publish` (`published_at == occurred_at` UTC microsecond, repeat `409`), `GET /notifications` keyset cursor + `limit=0/101` & bad cursor `400` + cô lập cursor `S3`, `PATCH /read` idempotent & bỏ qua body, `GET /target` `200`/`401` (gồm token đã logout)/`403` (mất lớp kể cả sau khi xóa tài nguyên → 0 oracle)/`404` generic, Teacher `200` rỗng + 0 hàng DB + `403`, và 16 error body sạch secret/metadata.

![Kết quả sau STAB-10.05 — Migration, Live API & Hợp đồng](after-handoff.png)
*Hình 2 [SAU] — Đối chiếu 26/26 kiểm migration 2 đường (8/8), live STAB-11 API handoff (8/8) và đối chiếu hợp đồng 1-1 (10/10) (render từ log JSON gốc — KHÔNG phải UI ứng dụng).*

![Kết quả hồi quy Maven clean verify 348/348](backend-tests.png)
*Hình 3 [SAU — HỒI QUY MAVEN] — Kết quả `mvn -B -o clean verify` 348/348 Đạt (58 suite / 6 nhóm hồi quy, ORM 14 bảng, `secretScan=PASS`) (render từ `backend-tests.txt` — KHÔNG phải UI ứng dụng).*

---

## 5. Bảng kết quả kiểm `GATE-STAB-10-06`

| Hạng mục kiểm (`GATE-STAB-10-06`) | Cách kiểm thực tế | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|---|
| `TC-STAB-DATA-02`: Migration 2 đường & ORM validate | Nạp `schema.sql` (`fresh`) vs 11 bảng `de88a1c` + dữ liệu/file thật → `V001` (`legacy`); so cấu trúc; boot JAR `ddl-auto=validate` 2 DB; bật cutoff 1 lần & regrade `7.50→8.50` | 100% tương đồng cấu trúc 14 bảng (LF), dữ liệu/file nguyên vẹn, `published_at=NULL`, `grade_revision=0`, ORM 14/14 Đạt, regrade sinh `ASSIGNMENT_GRADE_UPDATED` `rev=1` | **8/8 Đạt (`M01..M08`)**; 14 bảng, 104 cột, 54 constraint, 35 index, 2 trigger khớp tuyệt đối; regrade `7.50→8.50` tạo đúng `grade_revision=1`, `0` backfill | **Đạt** |
| Hồi quy sạch toàn backend (`NOTI-01..08/12`, `AS-07/08`, `QZ/AS Publish`, `Document`, `Class`, `Auth`) | `cmd /c "mvn -B -o clean verify"` (JDK 17 offline) trên bản sao khớp 204/204 SHA-256 nối `learnclass_stab10_05_suite` | Biên dịch sạch, 0 fail/0 error/0 skip, ORM validate 14 bảng Đạt, `HHH90003004=false` | **348/348 Đạt** (58 suite / 6 nhóm hồi quy), `cleanCompile=true`, ORM 14/14 Đạt, `HHH90003004=false` | **Đạt** |
| Live end-to-end API bàn giao `STAB-11` | Khởi động JAR STAB-10 trên `127.0.0.1:18100` (`learnclass_stab10_05_live`), chạy trọn ma trận `H01..H08`, dừng sạch backend | Đủ luồng `NOTI-01..08/12`, guard `AS-07/08`, Publish `409`, keyset cursor, `PATCH /read`, `GET /target` không oracle, Teacher `200` rỗng | **8/8 Đạt (`H01..H08`)**; 16/16 error response sạch metadata & secret; cổng `18100` đã dừng sạch | **Đạt** |
| Quét secret toàn diện & tính bất biến | Quét log Maven, 6 log boot runtime & toàn bộ tệp bằng chứng; kiểm SHA-256 `schema.sql`, `V001`, `pom.xml` | 0 JWT/password/secret rò rỉ; 3 file bất biến giữ nguyên SHA-256 | `secretScan=PASS` (13 file log/evidence, 0 hit); 3/3 file bất biến khớp SHA-256 tuyệt đối | **Đạt** |
| Đối chiếu hợp đồng 1-1 & tài liệu bàn giao | Đối chiếu mã backend với `docs/api.md` & `docs/erd.md` `§STAB-06.02`; bổ sung tiểu mục bàn giao `STAB-10` | 100% khớp hợp đồng, tài liệu ghi rõ sẵn sàng `STAB-11`, giữ lịch sử STAB-06 và ranh giới DB người dùng / `AC-NOTI` | **10/10 khớp (`C01..C10`)**; đã cập nhật cuối `§STAB-06.02` trong `docs/api.md` & `docs/erd.md` | **Đạt** |

- **Bằng chứng gốc cùng thư mục:** [before-environment.json](before-environment.json), [test-plan.json](test-plan.json), [before-handoff.json](before-handoff.json), [before-handoff.png](before-handoff.png), [migration-validation.json](migration-validation.json), [after-api.json](after-api.json), [after-handoff.png](after-handoff.png), [backend-tests.txt](backend-tests.txt), [backend-tests-summary.json](backend-tests-summary.json), [backend-tests.png](backend-tests.png), [contract-crosscheck.json](contract-crosscheck.json), [source-diff.patch](source-diff.patch), [source-manifest.json](source-manifest.json), [image-manifest.json](image-manifest.json), [document-validation.json](document-validation.json), [report.docx](report.docx).

---

## 6. Kết luận và bước tiếp theo

- **Kết luận `STAB-10.05` (`GATE-STAB-10-06`):** **ĐẠT** — toàn bộ điều kiện kỹ thuật, hồi quy 348/348, migration 2 đường 8/8, live API handoff 8/8, đối chiếu hợp đồng 10/10, quét secret `PASS`, cập nhật tài liệu bàn giao `docs/api.md`/`docs/erd.md` và kiểm Word headless đều đã hoàn tất.
- **Tiến độ tổng thể:**
  - Task `STAB-10`: **6/6 GATE Đạt** (`GATE-STAB-10-01..05` đã được duyệt; `GATE-STAB-10-06` Đạt — dừng chờ review chốt hoàn tất task backend).
  - Toàn đợt `STAB`: **47/59 GATE**, giữ nguyên **13/20 AC** (**chưa chốt `AC-NOTI-01..06`** hay các biến thể trình duyệt `NOTI-09/10/11/13` thuộc `STAB-11`/`STAB-12`).
- **Trạng thái tài nguyên & ranh giới bàn giao:**
  - Backend thử `127.0.0.1:18100` đã dừng sạch; container `learnclass-stab10-05-pg` (`127.0.0.1:15441`) giữ mở để hỗ trợ đối chứng review nếu cần.
  - Toàn bộ dịch vụ/DB/file người dùng (`learnclass-postgres`:5432, Windows PostgreSQL:5433, backend:8080, frontend:5173, `backend/target`) và các container `learnclass-stab10-01..04-pg` giữ nguyên 100%; DB người dùng chưa tự migrate và chưa bật cutoff.
  - Nhật ký & theo dõi đã cập nhật: [STAB-10 README](../../README.md), [evidence/stabilization.md](../../../../stabilization.md#stab10-step05-20261220), [results.md](../../../../../docs/tests/stabilization/results.md), [CURRENT.md](../../../../../CURRENT.md). Chưa commit/push/merge.
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-10.05` và chốt hoàn tất task `STAB-10` trước khi nhận chỉ thị chuyển sang `STAB-11` (frontend Notifications).
