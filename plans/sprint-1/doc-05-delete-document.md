# DOC-05 — Xóa tài liệu và thu hồi file

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-05, AC-DOC-05, §8.4. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [DOC-03](doc-03-download-document.md), [DOC-02](doc-02-list-documents.md), [DOC-04](doc-04-edit-document.md)
- **Đầu ra:** Teacher xóa tài liệu qua thao tác xác nhận.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `DOC-05.01` | Xác minh chủ lớp và tải metadata file hiện hành | Xác định đúng tài liệu và file cần xóa. |
| `DOC-05.02` | Xóa bản ghi rồi dọn file theo STO-01 | API ngừng phục vụ tài liệu ngay sau khi xóa thành công. |
| `DOC-05.03` | Nối hộp thoại xác nhận và làm mới danh sách | Hủy xác nhận giữ tài liệu, xác nhận thành công loại khỏi danh sách. |
| `DOC-05.04` | Đối chiếu truy cập theo ID và file vật lý sau xóa | Xác nhận không còn tải được tài liệu đã xóa. |

## Điều kiện hoàn tất

Bản ghi biến mất, tải bằng ID cũ trả 404 và file vật lý được xử lý theo Spec.
