# Báo cáo Step STAB-12.05 — Dọn đúng tài nguyên thử & bảo toàn tài nguyên người dùng (`GATE-STAB-12-05`)

## 1. Thông tin định danh & phạm vi
- **Mã step / GATE:** `STAB-12.05` / `GATE-STAB-12-05` (`5/6 GATE` của `STAB-12`, toàn đợt `58/59 GATE`, `20/20 AC Phần A`; chưa chốt toàn đợt vì còn `STAB-12.06`).
- **Thời điểm thực hiện:** `2026-12-27 13:57–13:59 +07:00`.
- **Nhánh & commit:** `codex/stab09-complete`, `HEAD = c1f07e1` (`0` thay đổi mã nghiệp vụ; chưa commit/push/merge).

## 2. Hiện trạng trước dọn
- Kiểm kê trước dọn (`cleanup-inventory-before.json`, `before-cleanup.png` — ảnh log/cấu hình, **KHÔNG phải UI ứng dụng**): có 8 container Docker (7 container thử STAB + `learnclass-postgres`), 8 volume (7 anonymous volume gắn 7 container thử + `learning_management_app_pgdata`), 14 thư mục tạm trong `logs/` (`logs/` đã nằm trong `.gitignore`), cổng `15443` đang mở (`learnclass-stab12-pg`), Windows PostgreSQL `5433` đang chạy, `backend/target` tồn tại; tham chiếu `STAB-01/run-02-cleanup.json` (`StoppedDiagnosticPid: 4888`).

## 3. Các bước dọn tường minh đã thực hiện
1. Gỡ tường minh từng container thử bằng `docker rm -fv <tên>` (KHÔNG dùng `docker volume prune`): `learnclass-stab10-01-pg`, `learnclass-stab10-02-pg`, `learnclass-stab10-03-pg`, `learnclass-stab10-04-pg`, `learnclass-stab10-05-pg`, `learnclass-stab11-pg`, `learnclass-stab12-pg` (7/7 container + 7 anonymous volume đi kèm đã gỡ sạch).
2. Xóa tường minh 14 thư mục tạm cũ trong `logs/`: `demo-stab09-20261218`, `stab10-01..05`, `stab11-01..04`, `stab12-01..04` (tuyệt đối không chạm `evidence/**` hay bất kỳ tệp repo nào).
3. Đối chiếu kiểm kê sau dọn (`cleanup-inventory-after.json`, `after-cleanup.png`).

## 4. Bảng đối chiếu trước–sau (`GATE-STAB-12-05`)
| Hạng mục | Trước dọn | Sau dọn | Kết quả |
|---|---|---|---|
| Container thử STAB (7) | 7 container (`stab10-01..05`, `stab11`, `stab12`) | **0 container** (đã xóa bằng `docker rm -fv`) | **Đạt** |
| Container & Volume người dùng | `learnclass-postgres`, `learning_management_app_pgdata` | **Giữ nguyên 100%** (`learnclass-postgres`, `learning_management_app_pgdata`) | **Đạt** |
| Cổng thử (16 cổng `18096..18102`, `15197..15198`, `15437..15443`) | `15443` mở, 15 cổng đóng | **16/16 CLOSED** | **Đạt** |
| Thư mục tạm `logs/` (14 mục cũ) | 14 thư mục (`demo-stab09..`, `stab10..12-04`) | **0 thư mục cũ** (chỉ giữ `logs/stab12-05/` cho ảnh render kiểm Word) | **Đạt** |
| Tài nguyên người dùng (`5433`, `backend/target`, `evidence/**`) | `5433` LISTEN, `backend/target` tồn tại, 13 thư mục evidence | **Giữ nguyên 100%**, `businessCodeDiff` rỗng | **Đạt** |

## 5. Ảnh đối chiếu & tài liệu đính kèm
- `before-cleanup.png` & `after-cleanup.png` (**ảnh log/đối chiếu kiểm kê, KHÔNG phải UI ứng dụng**).
- Tệp gốc: `cleanup-inventory-before.json`, `cleanup-inventory-after.json`, `test-plan.json`, `document-validation.json`.

## 6. Kết luận nghiệm thu
- **Kết luận `GATE-STAB-12-05`:** **Đạt** (dọn sạch 7/7 container thử & 14/14 thư mục tạm `logs/`, 16/16 cổng thử `CLOSED`, bảo toàn 100% tài nguyên người dùng, `secretScan=PASS`).
- **Tiến độ sau `STAB-12.05`:** `STAB-12` đạt **5/6 GATE**, toàn đợt **58/59 GATE**, **20/20 AC Phần A**. Chuyển sang bước cuối cùng **`STAB-12.06`** (`GATE-STAB-12-06`).
