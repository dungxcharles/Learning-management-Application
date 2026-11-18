# FE-QZ-01 — Quiz (Teacher): danh sách, soạn, giao, khóa sửa

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-01..03, QZ-11, §8.2, §9.1 nhóm 6; [ui-spec](../../docs/ui-spec.md) §6.4.
- **Cần trước:** [FE-CLS-01](fe-cls-01-classes.md)
- **Đầu ra:** Teacher tạo, soạn, giao, gia hạn, xóa Quiz với đúng quy tắc khóa.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-QZ-01.01` | Danh sách Quiz với badge `Draft`/`Published` (chữ + màu) và Empty State | Badge có chữ. |
| `FE-QZ-01.02` | Màn soạn: cấu hình (Title, Description, Deadline, Time Limit, Shuffle Questions/Options) và danh sách câu hỏi, mỗi câu đúng 4 lựa chọn, chọn 1 đáp án đúng | Lưu Draft chỉ cần Title. |
| `FE-QZ-01.03` | Nút Publish kiểm theo QZ-03 (Deadline tương lai, Time Limit 1–180, ≥ 1 câu, đủ 4 lựa chọn, đúng 1 đáp án) và báo lỗi từng điều kiện | Thiếu điều kiện thì không giao được. |
| `FE-QZ-01.04` | Quiz đã có Attempt: khóa xóa và khóa sửa câu hỏi/Time Limit/Shuffle; chỉ còn sửa Title/Description và Gia hạn Deadline (QZ-11) | Trường bị khóa `disabled` kèm lý do; `409` làm mới. |
| `FE-QZ-01.05` | Xóa Quiz qua `ConfirmModal` khi 0 Attempt | Xóa được; có Attempt thì bị chặn. |

## Điều kiện hoàn tất

QZ-01..03, QZ-11 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-qz-01.md](../../docs/tests/ui/fe-qz-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
