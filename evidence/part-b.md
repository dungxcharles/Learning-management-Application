# Đợt Phần B & Tiền quyết (`PART-B v1.0`) — Bằng chứng & Bàn giao

## Wave 0 — Chốt & Nâng cấp Spec, Hợp đồng API/ERD, Plan, Kiến trúc Code Test & 27 GATE đạt chuẩn STAB (2026-12-27 19:26 UTC+07:00)

- **Ngày giờ, nhánh và người phụ trách:** `2026-12-27 19:26 UTC+07:00`, nhánh `feat/remaining` (tách từ `main` tại `1c5194f`), Supervisor (AI) phối hợp người phụ trách chốt phạm vi và rà soát độ chi tiết chuẩn STAB.
- **Case / step đã làm:** **Wave 0 (bản nâng cấp chuẩn STAB)** — trọn bộ tài liệu Spec-Driven Development cho Đợt Phần B và tiền quyết `LP-02..04` (`0` thay đổi mã nguồn `backend/` hay `frontend/`).
- **Quyết định nghiệp vụ đã chốt (`PB-D-01..04`):**
  - `PB-D-01`: Lộ trình 3 Wave thực thi (`Wave 1`: `LP-02..04` → `Wave 2`: `PB-01` Sidebar 7 mục + `B07/B09/B10`, `PB-02` Polish `G01/G03/G04/G05/G11-nhẹ/G12-nhẹ/G13` → `Wave 3`: `PB-03` migration `V002` gọn, `PB-04` `G08` Hide cá nhân, `PB-05` Notifications mở rộng Teacher + `Mark all as read`, `PB-06` `G07/G06/G11/G02`).
  - `PB-D-02`: Mở lại Sidebar 7 mục (`Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`), cập nhật `AC-NAV-01/02`, giữ `/classes` là trang mặc định sau login.
  - `PB-D-03`: **Loại bỏ `G10`** (giữ nguyên ma trận quyền `Spec.md §4.2` & `U-14`, giữ toàn bộ test `403`).
  - `PB-D-04`: Migration `V002` gọn (chỉ `user_hidden_class` và mở rộng `CHECK` constraint `notification_event` cho `ASSIGNMENT_SUBMITTED` & `CLASS_MEMBER_JOINED`); dời `G09` & nhiều file `G12` sang `V003`.
- **Đầu ra / file liên quan:**
  - Đặc tả: [docs/part-b/spec.md](../docs/part-b/spec.md) (Phần I 8 mục đầy đủ AC + quy tắc nghiệp vụ + NFR; Phần II danh mục loại bỏ & để sau).
  - Hợp đồng: [docs/api.md](../docs/api.md) (§LP thống nhất & §PART-B), [docs/erd.md](../docs/erd.md) (§PART-B & `V002` 15 bảng).
  - Kế hoạch: [plans/part-b/README.md](../plans/part-b/README.md), [plans/part-b/execution-rules.md](../plans/part-b/execution-rules.md), `plans/part-b/pb-01..pb-06*.md` (đủ 4 mục & cột GATE bắt buộc chuẩn STAB).
  - Hệ thống kiểm thử chuẩn STAB: [docs/tests/part-b/README.md](../docs/tests/part-b/README.md) (gồm Ma trận Test Cũ Bị Ảnh Hưởng), [docs/tests/part-b/test-architecture.md](../docs/tests/part-b/test-architecture.md) (kiến trúc 4 tầng Code Test BE/SQL/FE/Browser), [docs/tests/part-b/cases.md](../docs/tests/part-b/cases.md) (18 TC), [docs/tests/part-b/results.md](../docs/tests/part-b/results.md) (27 GATE + 23 AC — `Chưa chạy`), 7 file GATE trong `docs/tests/part-b/gates/`, và [docs/tests/part-b/harness/v002/README.md](../docs/tests/part-b/harness/v002/README.md).
  - Điều phối: [PLAN.md](../PLAN.md), [CURRENT.md](../CURRENT.md), file bằng chứng này.
- **Phép kiểm đã chạy:** Kiểm tra tự động toàn bộ liên kết nội bộ, truy vết 100% AC (`spec.md` ↔ `README.md` ↔ `results.md`), truy vết 100% GATE (`plans/part-b/*.md` ↔ `docs/tests/part-b/gates/*.md`), `git status --short --branch` và `git diff --check`.
- **Kết quả thực tế & trạng thái:** **PASS ở mức tài liệu Wave 0**; toàn bộ **27 GATE** và **23 AC ứng dụng** (`AC-LP-02..04` + 20 AC Phần B) giữ nguyên trạng thái **Chưa chạy**.
- **Phần còn thiếu / điều kiện tiếp tục:** Chưa có thay đổi code hay test ứng dụng; điều kiện tiếp tục là giao agent dev triển khai **Wave 1 (`LP-02.01`..`LP-02.04`)**, không tự commit/push/merge.
