# DOC-01 — Đăng tài liệu lớp

[Danh mục kiểm thử](../README.md) · [Plan DOC-01](../../../plans/sprint-1/doc-01-upload-document.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) DOC-01, AC-DOC-01, §5.3.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-DOC-01-01` | Có Teacher chủ lớp, file PDF/DOCX/TXT hợp lệ và tiêu đề | Đăng từng file, sau đó thử file sai định dạng và file vượt giới hạn | Thành công khi cả file và bản ghi đã lưu. File sai/vượt giới hạn bị từ chối theo §10.2 và không tạo tài liệu. |
