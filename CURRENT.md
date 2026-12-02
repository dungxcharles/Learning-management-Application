# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-12-02 (UTC+07:00)
- **Nhánh làm việc:** `main`
- **Trạng thái:** Sprint 1 + Sprint 2 HOÀN TẤT. Sprint 3 đang mở — đã hoàn thành sớm `AS-07`; tiếp theo `AS-08`.

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)
- [Tổng kết Sprint 1](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22) · [Tổng kết Sprint 2](evidence/sprint-2.md#sprint-2--tổng-kết-chuyển-từ-currentmd-2026-12-02)

## Sprint 1 — HOÀN TẤT

19/19 case (SET-01..03, UI-01, STO-01, AU-01..06, CL-01..05, DOC-01..05) — backend + frontend nối API thật, browser acceptance đạt. Chi tiết: [evidence/sprint-1.md — Tổng kết](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22).

## Sprint 2 — HOÀN TẤT (2026-12-02)

- **Quiz (`QZ-01`..`QZ-10`)** + 2 điều chỉnh UX hậu baseline — FINAL SIGN-OFF PASS.
- **Assignment (`AS-01`..`AS-06`)** — nộp/thay file đúng hạn, trạng thái Processing/Missing, danh sách và tải bài nộp của Teacher.
- **`CL-06`** — lọc bài theo thời điểm tham gia lớp: tiêu chí dùng chung `EligibilityPolicy` (`joined_at <= deadline`) cho cả Quiz và Assignment; Student vào muộn không bị tính thiếu bài đã đóng trước lúc vào, tài liệu vẫn tải được theo quyền.
- **Chỉ số:** backend **258/258 PASS** (verify độc lập trên `main` sau merge) · FE `test:documents` 4/4, `test:quiz` 43/43, `build` PASS · nghiệm thu trình duyệt và demo chốt sprint do người phụ trách xác nhận PASS.
- Chi tiết từng case, môi trường chạy test và bàn giao kỹ thuật cho Sprint 3: [evidence/sprint-2.md — Tổng kết Sprint 2](evidence/sprint-2.md#sprint-2--tổng-kết-chuyển-từ-currentmd-2026-12-02).

## Sprint 3 — Mục tiêu & việc tiếp theo

**Đầu ra sprint** (theo `plans/sprint-3/README.md`): chấm/sửa điểm Assignment, khóa sửa và xóa Assignment, thống kê tiến độ, sửa/gia hạn Quiz đã khóa, nghiệm thu tổng thể và bàn giao cuối.

**Đã hoàn thành:** `AS-07` (chấm bài nộp hiện hành — lần đầu) — PASS, làm cùng nhánh Assignment Sprint 2; evidence: [evidence/sprint-3.md](evidence/sprint-3.md).

**Lộ trình còn lại:** `AS-08` (sửa điểm — `TC-FE-AS-02-03` đang chờ) → `AS-09` (khóa sửa Assignment) → `AS-10` (xóa Assignment) → `LP-01`..`LP-04` (thống kê tiến độ) → `QZ-11` (sửa/gia hạn Quiz đã khóa) → `QA-01`/`QA-02` (nghiệm thu tổng thể) → `REL-01` (bàn giao cuối).

**Lưu ý bàn giao từ Sprint 2** (chi tiết trong evidence tổng kết): LP dùng `EligibilityPolicy` với Deadline hiện hành và loại Student vào muộn khỏi mẫu số "Cần hoàn thành"; `LP-01` gọi `QuizAutoSubmitService` trên đường đọc Teacher; `QZ-11` cho phép sửa Quiz 0 attempt kể cả sau hạn.

## Next action

Bắt đầu Sprint 3 với **`AS-08` (sửa điểm)** theo `plans/sprint-3/as-08-update-grade.md`, `docs/tests/sprint-3/` và Spec `AS-08`/`AC-AS-08` — tách nhánh từ `main` (đã có `AS-07` làm nền), chạy đủ phép kiểm rồi mới đánh dấu step đạt. Việc con người còn treo: nhóm duyệt `Spec.md` (FE-D-01..09) và `AGENTS.md`.
