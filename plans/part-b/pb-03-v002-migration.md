# PB-03 — Thiết kế & Kiểm chứng Migration `V002` gọn (15 bảng)

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-03-v002-migration.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §4 (`PB-D-04`, `AC-PB-DB-01`), [ERD & V002](../../docs/erd.md) §PART-B, [Harness V002](../../docs/tests/part-b/harness/v002/README.md).
- **Cần trước:** [PB-02](pb-02-ui-polish.md).
- **Đầu ra:** `V002__part_b_hide_and_notifications.sql` + `schema.sql` (15 bảng) + harness kiểm chứng 2 đường tự động đạt 100%, sẵn sàng cho `PB-04` và `PB-05`.
- **Ước tính cơ sở:** 3–5 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- `backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql`
- `backend/src/main/resources/schema.sql` (đồng bộ 15 bảng)
- Script harness trong `docs/tests/part-b/harness/v002/` (`db_tools.py`, `verify_v002_migration.py`, `verify_v002_constraints.py` theo khuôn mẫu `docs/tests/stabilization/harness/stab06/`)

**Ranh giới nghiêm ngặt:** `PB-03` chỉ làm schema, migration `V002` và harness dữ liệu. Chưa triển khai API `G08` (`PB-04`) hay producer/API Notifications mới (`PB-05`); không nhận `AC-PB-G08` hay `AC-PB-NOTI-01/02` Đạt từ task này. Không tự áp migration lên DB dev người dùng (`learnclass-postgres`). Không thêm bảng cho `G09`/`G12`.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-03.01` | Viết `V002__part_b_hide_and_notifications.sql` (kiểm baseline 14 bảng `V001`, tạo `user_hidden_class` + `idx_user_hidden_class_class_id`, cập nhật `CHECK` constraint `notification_event` thêm `ASSIGNMENT_SUBMITTED` & `CLASS_MEMBER_JOINED`, từ chối chạy lặp trong cùng transaction) và đồng bộ `schema.sql` 15 bảng. | SQL chạy sạch bằng `psql -X -v ON_ERROR_STOP=1 --single-transaction`; khớp 100% thiết kế `docs/erd.md` §PART-B. | `GATE-PB-03-01` |
| `PB-03.02` | Viết và chạy harness 2 đường (`verify_v002_migration.py`) trên 3 DB UTF-8 disposable (`learnclass_pb03_clean_*`, `learnclass_pb03_legacy_*`, `learnclass_pb03_guard_*`): đối chiếu 100% `shape()` (columns, constraints, indexes, triggers, functions), snapshot dữ liệu cũ, `activated_at` microsecond, replay rejection và rollback khi lỗi DDL muộn. | 2 đường DB khớp 100% cấu trúc 15 bảng; dữ liệu cũ & `activated_at` nguyên vẹn; 0 backfill; replay/fault đều rollback sạch. | `GATE-PB-03-02` |
| `PB-03.03` | Chạy harness ràng buộc SQL (`verify_v002_constraints.py`: PK `user_hidden_class`, `ON DELETE CASCADE` khi xóa lớp rỗng, 2 nhánh `CHECK` hợp lệ & từ chối sai của `notification_event`), khởi động Hibernate `ddl-auto=validate` và chạy full backend `mvn clean verify` trên DB thử 15 bảng. | Toàn bộ check SQL, `ddl-auto=validate` và full backend test suite PASS (`0` lỗi, `0` regression). | `GATE-PB-03-03` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **3/3 phép kiểm bắt buộc** (`GATE-PB-03-01`..`03`) trong [file test của task](../../docs/tests/part-b/gates/pb-03-v002-migration.md), lưu log harness/JSON kết quả và xác nhận DB dev người dùng không bị tác động.

## 4. Khi có vấn đề và bàn giao

Nếu Hibernate `ddl-auto=validate` phát hiện sai khác mapping hoặc `shape()` lệch giữa 2 đường DB → dừng ngay, không sửa comparator để né lỗi, báo Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/erd.md` (ghi chú kết quả kiểm `PB-03`), `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
