# Báo cáo Step STAB-12.06 — Bổ sung hướng dẫn DB, review diff cuối & bàn giao toàn đợt STAB v1.1 (`GATE-STAB-12-06`)

## 1. Thông tin định danh & phạm vi
- **Mã step / GATE:** `STAB-12.06` / `GATE-STAB-12-06` (**6/6 GATE** của `STAB-12`, chốt toàn đợt **59/59 GATE** và **20/20 AC Phần A Đạt**).
- **Thời điểm thực hiện:** `2026-12-27 13:59–14:02 +07:00`.
- **Nhánh & commit nền:** `codex/stab09-complete`, `HEAD = c1f07e1` (`0` thay đổi mã nghiệp vụ; chưa commit/push/merge).

## 2. Hiện trạng trước bàn giao
- `before-environment.json` & `before-handover.png` (**ảnh audit/diff, KHÔNG phải UI ứng dụng**): `STAB-12.01..05` đã đạt `5/6 GATE` (`58/59 GATE`, `20/20 AC Phần A`); `README.md` và `AGENTS.md` chưa có hướng dẫn nâng cấp `V001` cho DB dev 11 bảng và lệnh bật 1 lần `notification_state.activated_at`.

## 3. Các công việc đã thực hiện
1. **Cập nhật `README.md` (mục Getting Started, Bước 1 & Bước 2):** bổ sung phân biệt rõ 2 trường hợp (DB mới dùng `schema.sql` 14 bảng vs DB dev cũ 11 bảng nâng cấp 1 transaction qua `V001__stabilization_publish_notifications.sql`), hướng dẫn bật `notification_state.activated_at` đúng 1 lần (write-once cutoff, không backfill dữ liệu cũ), và nhắc khởi động lại Backend (`mvn spring-boot:run`) sau khi pull code mới.
2. **Cập nhật `AGENTS.md` (`## Triển khai và bàn giao`):** thêm 1 gạch đầu dòng ngắn gọn ngay dưới mục `Khởi chạy trước khi kiểm ứng dụng` để AI của các thành viên khác nắm rõ quy tắc `schema.sql` / `V001`, `notification_state.activated_at` và khởi động lại Backend.
3. **Kiểm toán diff cuối, bất biến & quét secret (`final-diff-audit.json`, `final-handover-checklist.json`):** `git diff --name-only HEAD -- backend/ frontend/` rỗng, `git diff a060f32 -- backend/` rỗng, 4 file bất biến (`schema.sql`, `V001`, `pom.xml`, `frontend/package.json`) khớp 100% SHA-256, `git diff --check` exit `0`, `docs/api.md`/`docs/erd.md`/`docs/ui-index.md` đồng bộ, `secretScan = PASS` (`0` hits trên toàn bộ `STAB-12.05` & `STAB-12.06`).

## 4. Bảng tổng hợp nghiệm thu toàn đợt STAB v1.1 (`59/59 GATE`, `20/20 AC Phần A`)
| Task | Số GATE | Trạng thái | Ghi chú |
|---|---|---|---|
| `STAB-00` | `5/5` | **Đạt** | Chuẩn bị tài liệu & kế hoạch (không phải test sản phẩm) |
| `STAB-01..09` | `36/36` | **Đạt** | Môi trường, Auth, Chấm bài, Form, Menu/Tên lớp, Migration, Sidebar/Profile, Global, Stream |
| `STAB-10` | `6/6` | **Đạt** | Notifications Backend (đã duyệt & commit `a060f32`) |
| `STAB-11` | `6/6` | **Đạt** | Notifications Frontend & gỡ mock (đã duyệt & commit `c1f07e1`) |
| `STAB-12` | `6/6` | **Đạt** | `12.01` (43/43 TC), `12.02` (348 BE+103 FE), `12.03` (Browser 3 viewport), `12.04` (20/20 AC & Phần B), `12.05` (dọn tài nguyên thử), `12.06` (bàn giao cuối) |
| **Tổng** | **`59/59`** | **Đạt** | **20/20 AC Phần A Đạt**, **4/4 NFR Đạt**; Phần B (`B07/B09/B10`) chỉ rút khỏi đợt; không tuyên bố `LP`/QA tải/`REL`/backlog `G` |

## 5. Ảnh đối chiếu & tài liệu bàn giao
- `before-handover.png` & `after-handover.png` (**ảnh tổng hợp audit/bàn giao, KHÔNG phải UI ứng dụng**).
- Tệp gốc: `final-diff-audit.json`, `final-handover-checklist.json`, `before-environment.json`, `test-plan.json`, `document-validation.json`.

## 6. Kết luận bàn giao & điểm dừng chờ review cuối
- **Kết luận `GATE-STAB-12-06`:** **Đạt** — hoàn tất trọn vẹn **STAB-12 (`6/6 GATE`)** và toàn đợt **STAB v1.1 (`59/59 GATE`, `20/20 AC Phần A Đạt`, `4/4 NFR Đạt`)**.
- **Next action:** **DỪNG CHỜ REVIEW CUỐI** của người phụ trách cho `STAB-12.05`, `STAB-12.06` và quyết định commit/merge nhánh `codex/stab09-complete` theo quy trình nhóm.
