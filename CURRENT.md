# Trạng thái hiện tại

Lịch sử các mốc trước nằm nguyên văn ở [evidence/current-archive.md](evidence/current-archive.md). Kế hoạch: [PLAN.md](PLAN.md). Yêu cầu: [Spec.md](Spec.md).

## Hiện hành — Lượt bổ sung sau Đợt 4: PM-08, PM-09, PM-10 (29/12/2026 23:45 GMT+7)

- **Nhánh:** `fix/kt-remediation`, commit nền `cbc47ee`. Bốn đợt `KT-001..026` đã commit; lượt bổ sung nằm trong cây làm việc, chưa commit.
- **Đã làm:** nền chuyển động của Welcome hiện lại (`PM-08`); nhãn `Assigned!` chỉ hiện khi giao bài thành công (`PM-09`); Welcome hết cuộn ngang (`PM-10`); gỡ CSS BubbleRail không dùng.
- **Kết quả:** Frontend 229/229 ở 3 múi giờ, build đạt. FE-MO-03 12/12, FE-WEL v2 9/9. Backend không đổi, 437/437 là số của Đợt 4.
- **Bằng chứng:** [evidence/kt-remediation.md](evidence/kt-remediation.md), log và ảnh ở [bo-sung](evidence/test-logs/kt-remediation/bo-sung/).
- **Môi trường:** database, Backend và trình duyệt thử của lượt này đã dọn. Không đụng container hay server có sẵn.

## Việc còn mở

- `PM-11`: **Để mở, cần quyết định thiết kế** (`D12`: không đổi bảng màu ở nhánh này). Ở Welcome, chữ cam đạt 2.80:1 trên nền trắng và 2.05:1 trên vệt nền đậm nhất; nhãn cam đậm 3.26:1; chữ trắng trên nút cam 2.80:1. Ngưỡng là 3:1 với chữ lớn, 4.5:1 với chữ thường.
- `FE-D-08`: thay hoặc gỡ lời chứng thực mẫu trước khi công khai.
- Microsoft Edge và Mozilla Firefox: Chưa chạy.
- `UI-03`, `UI-06`, `UI-10` và phần Mobile tạm hoãn theo `RMK-D-04`, gồm trang Documents của Teacher tràn ngang ở 390 px.

## Next action

Commit và mở merge request vào `main`.
