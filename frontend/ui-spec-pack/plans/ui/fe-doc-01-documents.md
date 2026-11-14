# FE-DOC-01 — Tài liệu lớp học

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-01..05, §5.3, §9.1 nhóm 5, mockup `02-documents.png`.
- **Cần trước:** [FE-CLS-01](fe-cls-01-classes.md)
- **Đầu ra:** Tab Documents cho cả hai vai trò, upload/sửa/xóa/tải bằng mock.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-DOC-01.01` | Danh sách tài liệu mới nhất lên đầu: Title, Description, loại file (slot icon `ui-file-*`), tên file gốc, dung lượng, ngày đăng; Empty State | Đủ cột theo DOC-02. |
| `FE-DOC-01.02` | Nút Tải xuống (cả hai vai trò) trả blob giả đúng tên file | Tải được file. |
| `FE-DOC-01.03` | Teacher: form Đăng tài liệu (Title bắt buộc, file `.pdf/.docx/.txt` ≤ 10 MB) với lỗi loại file và quá dung lượng, Loading chống bấm đúp | File sai/quá lớn báo lỗi, không tạo bản ghi. |
| `FE-DOC-01.04` | Teacher: Sửa/Thay file (không chọn file mới thì giữ file cũ; thay thất bại thì giữ nguyên) và Xóa qua `ConfirmModal` | Xóa xong tài liệu biến khỏi danh sách. |

## Điều kiện hoàn tất

DOC-01..05 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-doc-01.md](../../docs/tests/ui/fe-doc-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
