# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-12-05 14:24 (UTC+07:00)
- **Nhánh làm việc:** `feat/sprint3-as08-update-grade` (tách từ `main` sạch tại `d2b6856`)
- **Trạng thái:** Sprint 1 + Sprint 2 HOÀN TẤT. Sprint 3 đang mở — `AS-07` và `AS-08` đã PASS; chưa bắt đầu `AS-09`.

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

**Đã hoàn thành:** `AS-07` (chấm bài lần đầu) và `AS-08` (sửa điểm/nhận xét) — PASS. [Evidence Sprint 3](evidence/sprint-3.md#as-08--sửa-điểm-và-nhận-xét-2026-12-05-1410-utc0700) · [Browser/UI](evidence/ui.md#as-08--browser-sửa-điểm-và-hồi-quy-2026-12-05-1410-utc0700).

**Gate AS-08:** Backend `mvn clean test` **259/259 PASS**; targeted integration **6/6 PASS** sau sửa fixture test; FE `test:progress` **2/2**, `test:documents` **4/4**, `test:quiz` **43/43**, build và `git diff --check` **PASS**. Browser `TC-FE-AS-02-01/02/03`, `TC-AS-08-01/02`, `AC-AS-08`/`NFR-08` **PASS** với đối chiếu Student/Tiến độ tại điểm `0` và `8`. [Log](evidence/test-logs/sprint-3-as-08/) ghi cả lần integration lỗi fixture ban đầu và lần chạy lại đạt. Ba fixture đã dọn, `learnclass_test` sạch (users/classes/assignment/submission = 0/0/0/0); server thử 18080/15174 đã dừng.

**Git AS-08:** các thay đổi đã được commit trên nhánh `feat/sprint3-as08-update-grade`: backend `com.learnclass.assignment` và integration test; frontend bảng chấm, Tab Tiến độ, adapter/service/test tiến độ, cấu hình proxy thử; `docs/api.md`, `docs/ui-index.md`, evidence/log và `CURRENT.md`. `main` giữ nguyên tại `d2b6856`.

**Lưu ý ngoài gate:** checker cấu trúc context báo ba link `Skills/...` trong `AGENTS.md:22` không có file đích từ trước; [log](evidence/test-logs/sprint-3-as-08/context-check.txt). Quy tắc chung này đang chờ nhóm duyệt.

**Lộ trình còn lại:** `AS-09` (khóa sửa Assignment) → `AS-10` (xóa Assignment) → `LP-01`..`LP-04` (thống kê tiến độ) → `QZ-11` (sửa/gia hạn Quiz đã khóa) → `QA-01`/`QA-02` (nghiệm thu tổng thể) → `REL-01` (bàn giao cuối).

**Lưu ý bàn giao từ Sprint 2** (chi tiết trong evidence tổng kết): LP dùng `EligibilityPolicy` với Deadline hiện hành và loại Student vào muộn khỏi mẫu số "Cần hoàn thành"; `LP-01` gọi `QuizAutoSubmitService` trên đường đọc Teacher; `QZ-11` cho phép sửa Quiz 0 attempt kể cả sau hạn.

## Next action

Bắt đầu **`AS-09.01`**: đọc [plan AS-09](plans/sprint-3/as-09-assignment-edit-locks.md), Spec `AS-09`/`AC-AS-09` và [test case](docs/tests/sprint-3/as-09.md), đối chiếu commit AS-08 trước khi sửa code.
