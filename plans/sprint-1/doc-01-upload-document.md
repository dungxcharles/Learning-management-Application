# DOC-01 — Đăng tài liệu lớp

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-01, AC-DOC-01, §5.3. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-01](cl-01-create-class.md), [AU-04](au-04-access-control.md), [STO-01](sto-01-shared-file-storage.md), [UI-01](ui-01-shared-ui.md)
- **Đầu ra:** Form đăng tài liệu và lưu file kèm bản ghi Document.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `DOC-01.01` | Chốt trường multipart, metadata và lỗi validation | Frontend biết cách gửi form và hiện lỗi file. |
| `DOC-01.02` | Kiểm chủ lớp, tiêu đề và định dạng DOC | Chỉ file PDF, DOCX hoặc TXT hợp lệ trong giới hạn được ghi. |
| `DOC-01.03` | Lưu file và bản ghi theo STO-01 | Thất bại ở một bước không tạo tài liệu khả dụng sai. |
| `DOC-01.04` | Nối form đăng, trạng thái đang tải và phản hồi thành công | Tài liệu xuất hiện trong lớp sau khi lưu. |

## Điều kiện hoàn tất

Teacher chủ lớp đăng được tài liệu hợp lệ và chỉ nhận thành công sau khi lưu đủ.
