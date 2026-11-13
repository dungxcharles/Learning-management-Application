# DOC-04 — Sửa tài liệu và thay file

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-04, AC-DOC-04, NFR-05. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [DOC-01](doc-01-upload-document.md), [DOC-02](doc-02-list-documents.md), [DOC-03](doc-03-download-document.md)
- **Đầu ra:** Teacher sửa metadata và tùy chọn thay file.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `DOC-04.01` | Tách cập nhật metadata và nhánh có file mới | Khi không chọn file, bản tham chiếu hiện hành giữ nguyên. |
| `DOC-04.02` | Kiểm quyền và tính hợp lệ trước khi đổi metadata | File sai không làm thay đổi tiêu đề hoặc mô tả. |
| `DOC-04.03` | Thay file theo giao dịch và quy tắc dọn dẹp của STO-01 | Thành công tải được file mới, lỗi tải được file cũ. |
| `DOC-04.04` | Nối form sửa và cập nhật danh sách | Giao diện báo kết quả và phản ánh đúng metadata. |

## Điều kiện hoàn tất

Thay hợp lệ cập nhật file. Thay lỗi giữ cả metadata và file cũ.
