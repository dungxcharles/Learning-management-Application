# Trạng thái hiện tại

Lịch sử các mốc trước nằm nguyên văn ở [evidence/current-archive.md](evidence/current-archive.md). Kế hoạch: [PLAN.md](PLAN.md). Yêu cầu: [Spec.md](Spec.md).

## Hiện hành — `CR-DOC-ATTACH` & `CR-AS-SCORE-LABEL` (30/12/2026 13:15 GMT+7)

- **Nhánh:** `fix/doc-multi-attach-and-score-label`, commit nền `312b0fe` (`main`), đang chờ review trước khi commit.
- **Đã làm:** cộng dồn tệp hợp lệ qua nhiều lần bấm **Attach** trong modal Upload Document (tệp lỗi giữ nguyên danh sách cũ + hiện lỗi ngay bên dưới, bỏ qua trùng `name + size + lastModified`, giữ nguyên `Edit Document`/`Assignment` 1 tệp); rút gọn hộp điểm đã chấm của Student ở Assignment từ `Score (0–10): X / 10` thành `Score: X / 10` (giữ `Score (0–10)` ở cột nhập điểm Teacher); cập nhật trực tiếp [docs/ui-spec.md](docs/ui-spec.md), [docs/part-b/spec.md](docs/part-b/spec.md) và [docs/ui-index.md](docs/ui-index.md).
- **Kết quả:** Frontend **234/234** (229 cũ + 5 mới) ở 3 múi giờ (`UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`), `npm run build` đạt, `git diff --check` đạt; kiểm trình duyệt thật trên cụm cô lập **15/15 bước Đạt** (0 console/page error). Backend không đổi mã nguồn, `437/437` là số của `312b0fe`.
- **Bằng chứng:** [evidence/ui.md](evidence/ui.md) (mục `2026-12-30 13:15`).
- **Môi trường:** container DB thử, Backend `18110` và Vite `5179` đã dọn sạch. Không đụng container hay server có sẵn (`learnclass-postgres:5432`).

## Việc còn mở

- `PM-11`: **Để mở, cần quyết định thiết kế** (`D12`: không đổi bảng màu ở nhánh này). Ở Welcome, chữ cam đạt 2.80:1 trên nền trắng và 2.05:1 trên vệt nền đậm nhất; nhãn cam đậm 3.26:1; chữ trắng trên nút cam 2.80:1. Ngưỡng là 3:1 với chữ lớn, 4.5:1 với chữ thường.
- `FE-D-08`: thay hoặc gỡ lời chứng thực mẫu trước khi công khai.
- Microsoft Edge và Mozilla Firefox: Chưa chạy.
- `UI-03`, `UI-06`, `UI-10` và phần Mobile tạm hoãn theo `RMK-D-04`, gồm trang Documents của Teacher tràn ngang ở 390 px.

## Next action

Review diff trên nhánh `fix/doc-multi-attach-and-score-label`, sau đó commit và merge vào `main` nếu đạt.
