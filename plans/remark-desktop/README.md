# Plan triển khai Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

[Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [Báo cáo gốc Remark.md](../../docs/remark-desktop/Remark.md) · [Ảnh lỗi gốc](../../docs/remark-desktop/image/) · [Test & GATE](../../docs/tests/remark-desktop/README.md) · [Quy tắc thực hiện](execution-rules.md) · [Kết quả hiện hành](../../docs/tests/remark-desktop/results.md) · [CURRENT](../../CURRENT.md)

Chỉ triển khai **Phần I** của [Spec RMK v1.0](../../docs/remark-desktop/spec.md) (`RMK-D-01`..`RMK-D-04`). **Phần II** (`UI-08` bỏ; toàn bộ hạng mục Mobile/Tablet `UI-03`/`UI-06`/`UI-10` tạm hoãn; các mục `V003`) tuyệt đối không triển khai trong đợt này.

## 1. Cách đọc và thực hiện

1. Đọc [CURRENT.md](../../CURRENT.md), kiểm tra nhánh & diff (`git status --short --branch`), mở đúng file task bên dưới và đối chiếu [Spec RMK v1.0](../../docs/remark-desktop/spec.md) cùng ảnh lỗi tương ứng trong [docs/remark-desktop/image/](../../docs/remark-desktop/image/).
2. Mở song song [file GATE chi tiết](../../docs/tests/remark-desktop/gates.md) để nắm rõ code test tự động bắt buộc, tiêu chí đo DOM trên Desktop (`1366×768` & `1920×1080`) và ranh giới hồi quy.
3. Thực hiện tuần tự từng step theo thứ tự `RMK-01` → `RMK-02` → `RMK-03` → `RMK-04` → `RMK-05`; đạt **100% GATE** của step/task mới được chuyển tiếp và dừng bàn giao review theo mốc được giao.
4. Gặp test lỗi, thiếu điều kiện môi trường hoặc mâu thuẫn tài liệu thì dừng ngay, ghi hiện trạng và hỏi Supervisor theo [execution-rules.md](execution-rules.md). Không tự bỏ test, không sửa schema DB, không thêm dependency, không tự commit/push/merge.

## 2. Danh mục 5 task, thứ tự phụ thuộc và GATE bắt buộc

| Task / Plan | Cần trước | Mã Remark & AC | GATE bắt buộc | Ước tính cơ sở |
|---|---|---|---|---|
| [RMK-01 · Preview Tài Liệu & `/documents`](rmk-01-preview-and-documents.md) | Nền `main` (`283431f`) | `UI-01`, `UI-05`, `UI-13` (Docs) · `AC-RMK-01..02` | `GATE-RMK-01-01..03` (3 GATE) | 2–3 giờ |
| [RMK-02 · Tiện Ích `.visually-hidden` & Bảng Chấm Bài](rmk-02-tables-and-a11y.md) | `RMK-01` | `UI-04`, `UI-11`, `UI-02` · `AC-RMK-03..04` | `GATE-RMK-02-01..02` (2 GATE) | 1.5–2.5 giờ |
| [RMK-03 · Điều Hướng Breadcrumb & Lưới KPI Progress](rmk-03-breadcrumb-and-progress.md) | `RMK-02` | `UI-09` (Breadcrumb), `UI-12` · `AC-RMK-05..06` | `GATE-RMK-03-01..03` (3 GATE) | 2–3 giờ |
| [RMK-04 · Trau Chuốt Welcome, Stream, Results & Register](rmk-04-desktop-polish.md) | `RMK-03` | `UI-07`, `UI-13`, `UI-14` · `AC-RMK-07..09` | `GATE-RMK-04-01..03` (3 GATE) | 2–3 giờ |
| [RMK-05 · Sửa `FUNC-01` Backend & Hồi Quy Desktop Toàn Cục](rmk-05-hide-rejoin-and-qa.md) | `RMK-04` | `FUNC-01`, Hồi quy toàn đợt · `AC-RMK-10..11` | `GATE-RMK-05-01..03` (3 GATE) | 2–3 giờ |

**Tổng cộng:** **5 task · 14 steps · 14 GATE bắt buộc · 11 AC (`AC-RMK-01`..`AC-RMK-11`)**. Kết quả hiện hành theo dõi tại [docs/tests/remark-desktop/results.md](../../docs/tests/remark-desktop/results.md).
