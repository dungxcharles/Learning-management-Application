# STO-01 — Dịch vụ lưu file dùng chung

[Danh mục kiểm thử](../README.md) · [Plan STO-01](../../../plans/sprint-1/sto-01-shared-file-storage.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) §5.3, §8.4, NFR-03, NFR-05.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-STO-01-01` | Có file thật đúng định dạng ở 0, 10.485.760 và 10.485.761 byte, cùng file sai MIME | Tải lên qua DOC và AS với quyền hợp lệ | File 0 byte và sai MIME bị từ chối. File đúng định dạng ở giới hạn được nhận, vượt giới hạn trả 413. DOC chấp nhận TXT, AS không chấp nhận TXT. |
| `TC-STO-01-02` | Có file A hiện hành và hai lượt thay bằng B tách biệt | Lần đầu tạo lỗi upload/lưu, lần sau thay thành công | Lần lỗi giữ file và metadata A. Lần thành công tải được B bằng tên gốc, A mất quyền truy cập và được xóa khỏi kho. Tên lưu vật lý dùng UUID. |
