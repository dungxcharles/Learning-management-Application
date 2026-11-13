# DOC-05 — Xóa tài liệu và thu hồi file

[Danh mục kiểm thử](../README.md) · [Plan DOC-05](../../../plans/sprint-1/doc-05-delete-document.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) DOC-05, AC-DOC-05, §8.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-DOC-05-01` | Có tài liệu và file vật lý hiện hành | Hủy hộp thoại xóa một lần, sau đó xác nhận và gọi API tải lại | Hủy giữ nguyên. Xác nhận loại tài liệu khỏi danh sách, tải lại trả 404 và file vật lý được xóa. |
