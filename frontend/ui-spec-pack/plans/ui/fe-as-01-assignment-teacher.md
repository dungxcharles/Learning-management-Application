# FE-AS-01 — Assignment (Teacher): danh sách, soạn, giao, khóa sửa, xóa

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-01, AS-02, AS-09, AS-10, §8.3, §9.1 nhóm 8, mockup `03-assignment-create-teacher.png`.
- **Cần trước:** [FE-CLS-01](fe-cls-01-classes.md)
- **Đầu ra:** Teacher tạo, giao, sửa, xóa Assignment đúng quy tắc khóa.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-AS-01.01` | Danh sách với badge `Draft`/`Published` và Empty State | Badge có chữ. |
| `FE-AS-01.02` | Form tạo/sửa: Title, Instructions, Deadline, file đề tùy chọn (`.pdf/.docx` ≤ 10 MB); lưu Draft chỉ cần Title | Lỗi loại file/dung lượng đúng trường. |
| `FE-AS-01.03` | Nút Publish kiểm Title, Instructions, Deadline tương lai | Thiếu thì báo lỗi. |
| `FE-AS-01.04` | Khóa sửa khi đã có bài nộp (AS-09): khóa Instructions và file đề; không rút ngắn Deadline; gia hạn chỉ khi chưa có bài chấm | Trường khóa kèm lý do. |
| `FE-AS-01.05` | Xóa qua `ConfirmModal` khi 0 bài nộp; có bài nộp thì `409` | Đúng theo AS-10. |

## Điều kiện hoàn tất

AS-01, AS-02, AS-09, AS-10 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-as-01.md](../../docs/tests/ui/fe-as-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
