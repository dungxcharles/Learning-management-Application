# Bộ kiểm thử nghiệm thu — Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

[Spec RMK v1.0](../../remark-desktop/spec.md) · [Plan RMK v1.0](../../../plans/remark-desktop/README.md) · [Chi tiết 14 GATE](gates.md) · [Quy tắc thực hiện](../../../plans/remark-desktop/execution-rules.md) · [Kết quả hiện hành](results.md) · [Báo cáo gốc Remark.md](../../remark-desktop/Remark.md)

## 1. Cách sử dụng

Mỗi task trong đợt `RMK-01..RMK-05` có danh sách phép kiểm `GATE-RMK-*` bắt buộc trong [gates.md](gates.md), quy định rõ code test tự động, tiêu chí đo DOM trên Desktop (`1366×768` & `1920×1080`) và ảnh lỗi gốc trong [image/](../../remark-desktop/image/) dùng để đối chiếu trước–sau. **Phải đạt 100% GATE của step/task mới được chuyển tiếp.** Không đạt, Chưa chạy hoặc skipped đều chặn.

### Môi trường & dữ liệu thử chuẩn
- DB PostgreSQL 16 UTF-8 cô lập (15 bảng từ `schema.sql` + bật `notification_state.activated_at = clock_timestamp()`), cổng Backend/Frontend riêng và thư mục upload tạm riêng; giữ nguyên 100% `learnclass-postgres`, dữ liệu dev và server cá nhân của người dùng.
- Tài khoản mẫu: 1 Teacher (`qateacher`), 2 Student (`qastudent`, `qastudent2`) với lớp có đủ `.pdf`, `.txt` (gồm chuỗi XSS `<script>alert(1)</script>`), `.docx`, Quiz đã làm + Quiz mở (1 câu hỏi để kiểm pluralization `1 question` / `1 attempt`), Assignment đã chấm (hết hạn) + Assignment mở, và lớp thứ 2 chưa có hoạt động để test `FUNC-01` (ẩn → rời → vào lại).
- Viewport kiểm chứng bắt buộc: **Desktop `1366×768`** (mốc phát hiện lỗi chính trong `Remark.md`) và **Desktop `1920×1080`**; kiểm bằng chuột + bàn phím (`Tab`, `Enter`, `Escape`), `0` JS console error, `0` pageerror, `0` HTTP 5xx.

## 2. Danh mục 5 task & 14 GATE bắt buộc

| Task | Số GATE bắt buộc | Mã GATE | Plan |
|---|---:|---|---|
| `RMK-01` · Preview Tài Liệu & `/documents` | 3 | `GATE-RMK-01-01..03` | [RMK-01](../../../plans/remark-desktop/rmk-01-preview-and-documents.md) |
| `RMK-02` · Tiện Ích `.visually-hidden` & Bảng Chấm Bài | 2 | `GATE-RMK-02-01..02` | [RMK-02](../../../plans/remark-desktop/rmk-02-tables-and-a11y.md) |
| `RMK-03` · Điều Hướng Breadcrumb & Lưới KPI Progress | 3 | `GATE-RMK-03-01..03` | [RMK-03](../../../plans/remark-desktop/rmk-03-breadcrumb-and-progress.md) |
| `RMK-04` · Trau Chuốt Welcome, Stream, Results & Register | 3 | `GATE-RMK-04-01..03` | [RMK-04](../../../plans/remark-desktop/rmk-04-desktop-polish.md) |
| `RMK-05` · Sửa `FUNC-01` Backend & Hồi Quy Desktop Toàn Cục | 3 | `GATE-RMK-05-01..03` | [RMK-05](../../../plans/remark-desktop/rmk-05-hide-rejoin-and-qa.md) |
| **Tổng** | **14** | `GATE-RMK-01-01`..`GATE-RMK-05-03` | [Plan RMK v1.0](../../../plans/remark-desktop/README.md) |

## 3. Ma trận AC → Remark → Ảnh gốc → Task nghiệm thu

| AC | Mã Remark | Ảnh gốc đối chiếu (`image/`) | Task nghiệm thu |
|---|---|---|---|
| `AC-RMK-01` | `UI-01` | [UI-01-pdf-preview-desktop-500px.png](../../remark-desktop/image/UI-01-pdf-preview-desktop-500px.png) | `RMK-01` |
| `AC-RMK-02` | `UI-05`, `UI-13` (Docs) | [UI-05-global-documents-no-preview.png](../../remark-desktop/image/UI-05-global-documents-no-preview.png) | `RMK-01` |
| `AC-RMK-03` | `UI-04`, `UI-11` | [UI-04-documents-actions-header-clip-desktop.png](../../remark-desktop/image/UI-04-documents-actions-header-clip-desktop.png), [UI-11-results-filter-label-wrap.png](../../remark-desktop/image/UI-11-results-filter-label-wrap.png) | `RMK-02` |
| `AC-RMK-04` | `UI-02` | [UI-02-grading-table-overflow-desktop.png](../../remark-desktop/image/UI-02-grading-table-overflow-desktop.png) | `RMK-02` |
| `AC-RMK-05` | `UI-09` (Breadcrumb) | [UI-09-double-back-arrows-and-fold.png](../../remark-desktop/image/UI-09-double-back-arrows-and-fold.png) | `RMK-03` |
| `AC-RMK-06` | `UI-12` | [UI-12-progress-kpi-5plus1-orphan.png](../../remark-desktop/image/UI-12-progress-kpi-5plus1-orphan.png) | `RMK-03` |
| `AC-RMK-07` | `UI-07` | [UI-07-welcome-hero-pill-overlap-and-dup-logo.png](../../remark-desktop/image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png) | `RMK-04` |
| `AC-RMK-08` | `UI-13` | [UI-13-stream-same-badge-colors.png](../../remark-desktop/image/UI-13-stream-same-badge-colors.png), [UI-11-results-filter-label-wrap.png](../../remark-desktop/image/UI-11-results-filter-label-wrap.png) | `RMK-04` |
| `AC-RMK-09` | `UI-14` | [UI-14-register-form-validation-and-password-clip.png](../../remark-desktop/image/UI-14-register-form-validation-and-password-clip.png), [UI-14-quizzes-pluralization-1-questions.png](../../remark-desktop/image/UI-14-quizzes-pluralization-1-questions.png) | `RMK-04` |
| `AC-RMK-10` | `FUNC-01` | [FUNC-01-rejoin-hidden-class-stays-hidden.png](../../remark-desktop/image/FUNC-01-rejoin-hidden-class-stays-hidden.png) | `RMK-05` |
| `AC-RMK-11` | Toàn đợt | Toàn bộ ảnh Desktop trong `docs/remark-desktop/image/` | `RMK-05` |

## 4. Ma trận bảo toàn hồi quy (Cấm phá test cũ)

- **Backend (378 test nền `main`):** Cấm xóa hoặc làm yếu bất kỳ assertion nào của `STAB-01..12`, `PART-B`, CR chấm bài trực tiếp (`1c5194f`), phân quyền `401/403`, thứ tự khóa `classes → class_member`. `RMK-05` chỉ **bổ sung** test mới cho `FUNC-01` (tổng test Backend phải `>= 380`).
- **Frontend (158 test nền `main`):** Cấm xóa/tắt các suite `test:auth`, `test:documents`, `test:overview`, `test:polish`, `test:classes`, `test:notifications`, `test:progress`, `assignmentGrading.test.js`. Các task `RMK-03` (Breadcrumb) và `RMK-04` (Pluralization) bổ sung unit test mới và đăng ký vào `npm run test:all`.
- **Phần không nghiệm thu trong đợt này:** `UI-08` (bỏ), Mobile/Tablet (`UI-03`, `UI-06`, `UI-10`, phần Mobile của `UI-01`/`UI-04`/`UI-14`).
