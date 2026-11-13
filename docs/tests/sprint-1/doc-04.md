# DOC-04 — Sửa tài liệu và thay file

[Danh mục kiểm thử](../README.md) · [Plan DOC-04](../../../plans/sprint-1/doc-04-edit-document.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) DOC-04, AC-DOC-04, NFR-05.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-DOC-04-01` | Tài liệu trỏ tới A và có metadata ban đầu | Sửa metadata không chọn file. Sau đó thử thay B sai định dạng hoặc đứt upload rồi thử B hợp lệ | Sửa metadata giữ A. Mỗi lần thay lỗi giữ toàn bộ trạng thái ngay trước yêu cầu. Lần hợp lệ tải được B và file cũ bị thu hồi. |
