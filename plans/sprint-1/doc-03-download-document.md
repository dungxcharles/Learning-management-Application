# DOC-03 — Tải tài liệu qua API riêng tư

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-03, AC-DOC-03, NFR-02. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [DOC-01](doc-01-upload-document.md), [AU-04](au-04-access-control.md), [STO-01](sto-01-shared-file-storage.md)
- **Đầu ra:** Luồng tải file hiện hành với tên gốc.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `DOC-03.01` | Tìm tài liệu và xác minh quyền trên lớp trước khi đọc file | Request thiếu quyền không nhận nội dung file. |
| `DOC-03.02` | Mở file từ metadata hiện hành | Luồng tải đọc đúng file được tham chiếu. |
| `DOC-03.03` | Gửi phản hồi tải xuống với tên file gốc | Trình duyệt lưu đúng tên kể cả tên có dấu. |
| `DOC-03.04` | Nối nút tải và xử lý lỗi phiên/quyền | Thành viên tải được từ danh sách tài liệu. |

## Điều kiện hoàn tất

Thành viên hợp lệ nhận đúng file, người ngoài lớp bị từ chối.
