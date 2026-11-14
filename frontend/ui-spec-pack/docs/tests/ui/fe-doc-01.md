# FE-DOC-01 — Tài liệu lớp học

[Danh mục kiểm thử UI](README.md) · [Plan FE-DOC-01](../../../plans/ui/fe-doc-01-documents.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) DOC-01..05, §5.3, §9.1 nhóm 5, mockup `02-documents.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-DOC-01-01` | Teacher trong lớp A | Đăng file `.pdf` hợp lệ; rồi file `.exe`; rồi file giả lập 11 MB | PDF lên danh sách. `.exe` và 11 MB báo lỗi, không có bản ghi mới. |
| `TC-FE-DOC-01-02` | Student trong lớp A | Mở Documents | Chỉ thấy Tải xuống, không có nút Đăng/Sửa/Xóa. |
| `TC-FE-DOC-01-03` | Teacher sửa tài liệu | Chỉ đổi Title, không chọn file | Title đổi, file cũ giữ nguyên. |
| `TC-FE-DOC-01-04` | Lớp B trống | Mở Documents | Hiện Empty State. |
