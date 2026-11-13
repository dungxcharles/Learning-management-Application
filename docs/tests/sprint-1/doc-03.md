# DOC-03 — Tải tài liệu qua API riêng tư

[Danh mục kiểm thử](../README.md) · [Plan DOC-03](../../../plans/sprint-1/doc-03-download-document.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) DOC-03, AC-DOC-03, NFR-02.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-DOC-03-01` | Có file hiện hành với tên có dấu và nội dung đã biết | Tải bằng tài khoản thành viên và gọi API cùng file bằng tài khoản ngoài lớp | Thành viên nhận đúng tên gốc và nội dung. Người ngoài lớp nhận 403 và không nhận file. |
