# Harness kiểm chứng Migration `V002` (`PB-03`)

Nguồn: [Spec Phần B](../../../../part-b/spec.md) §4 (`AC-PB-DB-01`, `PB-D-04`), [ERD & V002](../../../../erd.md) §PART-B, [Plan PB-03](../../../../../plans/part-b/pb-03-v002-migration.md), [GATE PB-03](../../gates/pb-03-v002-migration.md).

Harness này kế thừa nguyên mẫu kỹ thuật của [STAB-06 harness](../../../stabilization/harness/stab06/README.md) (Python stdlib thuần + `psql` qua Docker, **không** thêm package ngoài) để kiểm chứng migration `V002__part_b_hide_and_notifications.sql` trên 3 DB UTF-8 disposable trước khi triển khai `PB-04` và `PB-05`.

## 1. Các tệp harness cần triển khai ở `PB-03.02`–`PB-03.03`

| Tệp trong thư mục này | Vai trò |
|---|---|
| `db_tools.py` | Helper chạy `createdb`/`psql` qua container thử; **bắt buộc guard tên DB** bằng regex `^learnclass_pb03_(clean\|legacy\|guard)_[a-z0-9_]+$` — từ chối mọi tên khác (tuyệt đối không chạm `learnclass` hay `learnclass_test`). |
| `verify_v002_migration.py` | Chạy kiểm migration 2 đường (`clean` từ `schema.sql` 15 bảng vs `legacy` 14 bảng `V001` có dữ liệu thật + `activated_at` đã bật → `V002`), đối chiếu `shape()`, hash toàn bộ 14 bảng cũ, replay rejection và rollback khi lỗi DDL muộn trên `guard`. |
| `verify_v002_constraints.py` | Chạy kiểm ràng buộc SQL thật trong transaction trên DB đã nâng cấp: PK `user_hidden_class`, `ON DELETE CASCADE` khi xóa lớp rỗng (`CL-05`), 2 nhánh `CHECK` hợp lệ & từ chối sai của `notification_event` (`ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED`), và bảo vệ `notification_state.activated_at` write-once. |

## 2. Danh sách kiểm bắt buộc của `verify_v002_migration.py`

1. **UTF-8:** cả 3 DB `clean`, `legacy`, `guard` đều tạo từ `template0`, `ENCODING 'UTF8'`, `LOCALE 'C'`.
2. **Seed `legacy` 14 bảng:** áp `schema.sql` bản 14 bảng (từ `HEAD 1c5194f`), chèn dữ liệu thật đủ các bảng (User, Class, ClassMember, Document, Quiz, Assignment, Submission, NotificationState bật `activated_at` 1 lần, NotificationEvent & Notification cũ), lưu `before-snapshot.json` và MD5/SHA-256 từng bảng + giá trị `activated_at` tới microsecond.
3. **Áp `schema.sql` 15 bảng lên `clean`** và **`V002__part_b_hide_and_notifications.sql` (`--single-transaction -v ON_ERROR_STOP=1`) lên `legacy`**: cả hai trả exit `0`.
4. **Đếm bảng & So sánh `shape()` 100%:** cả hai DB đều có đúng **15 `BASE TABLE`**; đối chiếu 100% `information_schema.columns`, `pg_constraint` (`pg_get_constraintdef`), `pg_indexes`, `pg_trigger` (`NOT tgisinternal`), `pg_proc` (chỉ chuẩn hóa CRLF→LF trong `prosrc` như đã duyệt ở `STAB-06.03`, giữ raw catalog snapshot).
5. **Bảo toàn dữ liệu & 0 backfill:** mọi hàng/hash của 14 bảng cũ trong `legacy` khớp 100% trước–sau; `notification_state.activated_at` giữ nguyên từng microsecond; số dòng `notification_event` và `notification` **không tăng**; `user_hidden_class` khởi tạo `0` dòng.
6. **Replay rejection & Late DDL rollback:**
   - Chạy lại `V002` lần 2 trên `legacy` → **phải lỗi** (exit != 0) do đã có `user_hidden_class` / không còn baseline 14 bảng, và `shape()` không thay đổi.
   - Trên `guard` (14 bảng `V001`): tạo sẵn 1 xung đột DDL ở cuối (ví dụ tạo trước index `idx_user_hidden_class_class_id` trên bảng khác) rồi chạy `V002` → **phải lỗi & rollback 100%** (không để lại bảng `user_hidden_class` hay constraint bị đổi).

## 3. Danh sách kiểm bắt buộc của `verify_v002_constraints.py`

1. **`user_hidden_class`:**
   - Chèn `(user_id, class_id)` hợp lệ thành công; chèn trùng cặp PK trả lỗi `23505` (và `ON CONFLICT DO NOTHING` giữ đúng 1 dòng).
   - Xóa lớp rỗng (`DELETE FROM classes`) tự động xóa dòng `user_hidden_class` tương ứng nhờ `ON DELETE CASCADE` (không lỗi FK `23503`).
2. **`notification_event` — 2 nhánh Teacher mới:**
   - Chèn hợp lệ `ASSIGNMENT_SUBMITTED` (`SUBMISSION`, `SUBMITTED`, `source_version=1`, `target_type='ASSIGNMENT'`, `score_before=NULL`, `score_after=NULL`) → thành công.
   - Chèn hợp lệ `CLASS_MEMBER_JOINED` (`CLASS_MEMBER`, `JOINED`, `source_version=1`, `target_type='CLASS'`, `score_before=NULL`, `score_after=NULL`) → thành công.
   - Chèn sai `source_type`, sai `event_family`, sai `target_type`, `source_version=2`, hoặc có `score_after=8.00` cho 2 type mới → đều bị `CHECK` constraint từ chối (`23514`).
   - 5 nhánh Student cũ (`DOCUMENT_UPLOADED`, `QUIZ_PUBLISHED`, `ASSIGNMENT_PUBLISHED`, `ASSIGNMENT_GRADED`, `ASSIGNMENT_GRADE_UPDATED`) vẫn hoạt động 100%.
3. **Bảo vệ `notification_state`:** thử `UPDATE notification_state SET activated_at = NULL` hoặc `DELETE FROM notification_state` vẫn bị trigger từ chối (`23514`).

## 4. Ranh giới

Harness đạt `100%` chỉ chứng minh `GATE-PB-03-02` và phần SQL của `GATE-PB-03-03` (`AC-PB-DB-01`); không chứng minh API `G08` (`PB-04`) hay producer/API Notifications (`PB-05`).
