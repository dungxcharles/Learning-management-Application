# Test PB-03 — Thiết kế & Kiểm chứng Migration `V002` gọn (15 bảng)

[Plan PB-03](../../../../plans/part-b/pb-03-v002-migration.md) · [Spec Phần B](../../../part-b/spec.md) · [ERD & V002](../../../erd.md) · [Harness V002](../harness/v002/README.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 3 phép kiểm (`GATE-PB-03-01`..`03`) bên dưới. Phải đạt cả 3 GATE mới được mở `PB-04` và `PB-05`.

**Ranh giới:** `PB-03` chỉ nghiệm thu schema 15 bảng, migration `V002` và harness dữ liệu (`AC-PB-DB-01`). Không đánh dấu `AC-PB-G08` hay `AC-PB-NOTI-01/02` Đạt từ task này. Tuyệt đối không chạy migration lên DB dev người dùng (`learnclass-postgres`).

## GATE-PB-03-01 — Đối chiếu SQL `V002` & `schema.sql` 15 bảng

- **Đối chứng:** `TC-PB-11` (tài liệu/SQL); `AC-PB-DB-01`, `PB-D-04`.
- **Cách kiểm:** Đối chiếu `backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql` và `backend/src/main/resources/schema.sql` với [docs/erd.md §PART-B](../../../erd.md); kiểm không có bảng `G09`/`G12`, kiểm có guard baseline 14 bảng và `ON DELETE CASCADE` ở `user_hidden_class.class_id`.
- **Mong đợi để Đạt:** Khớp 100% thiết kế ERD `V002`, không đổi cột/kiểu/dữ liệu của 14 bảng cũ, chạy được bằng `psql -X -v ON_ERROR_STOP=1 --single-transaction`.

## GATE-PB-03-02 — Harness Migration 2 đường (`clean` vs `V001 → V002`) & Rollback

- **Đối chứng:** `TC-PB-11` (migration); `AC-PB-DB-01`.
- **Code test bắt buộc:** `docs/tests/part-b/harness/v002/{db_tools.py, verify_v002_migration.py}` chạy trên 3 DB UTF-8 disposable `learnclass_pb03_(clean|legacy|guard)_*`.
- **Cách kiểm:** Seed dữ liệu thật + bật `activated_at` 1 lần trên `legacy` (14 bảng `V001`), áp `schema.sql` lên `clean` và `V002` lên `legacy`; đối chiếu 100% `shape()` (columns, constraints, indexes, triggers, functions), snapshot & hash 14 bảng cũ, kiểm replay rejection và late DDL failure rollback trên `guard`.
- **Mong đợi để Đạt:** 100% kiểm tra trong `verify_v002_migration.py` PASS: cấu trúc 15 bảng tương đương tuyệt đối, dữ liệu cũ & `activated_at` microsecond nguyên vẹn, `0` backfill, replay và lỗi DDL muộn đều bị từ chối và rollback nguyên tử.

## GATE-PB-03-03 — Ràng buộc SQL, Hibernate `ddl-auto=validate` & Full Backend Suite

- **Đối chứng:** `TC-PB-11` (constraint & ORM); `AC-PB-DB-01`.
- **Code test bắt buộc:** `docs/tests/part-b/harness/v002/verify_v002_constraints.py` + khởi động app `ddl-auto=validate` trên cả 2 DB 15 bảng + `mvn clean verify` toàn backend.
- **Cách kiểm:** Chạy kiểm PK/unique & `ON DELETE CASCADE` của `user_hidden_class`, 2 nhánh `CHECK` hợp lệ và các ca sai của `notification_event` (`ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED`), bảo toàn 5 nhánh Student cũ và trigger write-once `notification_state`; chạy `mvn clean verify` trên DB thử 15 bảng riêng.
- **Mong đợi để Đạt:** 100% check SQL PASS, Hibernate `ddl-auto=validate` khởi động sạch 0 lỗi, full backend suite PASS (`0` fail/error/skip, `HHH90003004=false`), DB người dùng nguyên vẹn 100%.

## Ghi kết quả và xử lý lỗi

Lưu raw catalog JSON, hash trước–sau, log `psql`/`mvn` và kết luận vào `evidence/part-b.md`, [results.md](../results.md), cập nhật ghi chú `docs/erd.md` và `CURRENT.md`. Gặp lệch `shape()` hoặc lỗi `ddl-auto=validate` → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
