# Trạng thái hiện tại

Lịch sử các mốc trước nằm nguyên văn ở [evidence/current-archive.md](evidence/current-archive.md). Kế hoạch: [PLAN.md](PLAN.md). Yêu cầu: [Spec.md](Spec.md).

## Hiện hành — Khắc phục KT-001..026, Đợt 4/4 (29/12/2026 22:47 GMT+7)

- **Nhánh:** `fix/kt-remediation`, commit nền `957cd10`. Đợt 1–3 đã commit (`5bce99e`, `f3465d4`, `957cd10`); Đợt 4 nằm trong cây làm việc, chưa commit.
- **Đã làm:** `KT-014`, `KT-018..024`, `KT-026`, `PM-06`, `PM-07`. Code sản phẩm chỉ đổi phần linh vật và kiểm tên lớp.
- **Kết quả:** Backend 437/437; Frontend 226/226 ở 3 múi giờ; hiệu năng chậm nhất 184 ms, ngưỡng 1.500 ms; trình duyệt 578/579. Mục đỏ duy nhất là `PM-08`.
- **Bằng chứng:** [evidence/kt-remediation.md](evidence/kt-remediation.md), log và ảnh ở [dot-4](evidence/test-logs/kt-remediation/dot-4/).
- **Môi trường:** database, Backend và trình duyệt thử của đợt này đã dọn. Không đụng container hay server có sẵn.

## Việc còn mở

- `PM-08`: nền chuyển động của Welcome không hiện vì thiếu CSS cho `.welcome-bg-fixed` và canvas. Chờ quyết định sửa.
- `FE-D-08`: thay hoặc gỡ lời chứng thực mẫu trước khi công khai.
- Microsoft Edge và Mozilla Firefox: Chưa chạy.
- `UI-03`, `UI-06`, `UI-10` và phần Mobile tạm hoãn theo `RMK-D-04`, gồm trang Documents của Teacher tràn ngang ở 390 px.

## Next action

Người phụ trách review Đợt 4, quyết định `PM-08`, rồi commit và mở merge request vào `main`.
