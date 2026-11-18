# FE-VIS-02 — Danh sách lớp, khung lớp, Documents, Members (mockup 01, 02)

[Danh mục kiểm thử UI](README.md) · [Plan FE-VIS-02](../../../plans/ui/fe-vis-02-classes-documents.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.7; `docs/mockups/01-class-list.png`, `02-documents.png`; [Spec](../../../Spec.md) CL-01..06, DOC-01..05.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-VIS-02-01` | Teacher có lớp A | Mở `/classes` rồi đặt cạnh `01-class-list.png` | Bố cục khớp (tiêu đề, nút góc phải, danh sách hàng-thẻ); màu là cam, không có tím. |
| `TC-FE-VIS-02-02` | Student | Mở `/classes` | Nút **Join class**; mỗi hàng có tên lớp và dòng phụ. |
| `TC-FE-VIS-02-03` | Teacher trong lớp A, tab Documents | Đặt cạnh `02-documents.png`; bấm Upload, mở menu hàng, bấm Download | Bố cục bảng và nút khớp ảnh; Upload/Sửa/Xóa/Tải vẫn chạy như trước. |
| `TC-FE-VIS-02-04` | Lớp B trống | Mở Documents và Members | Hiện Empty State trong khung mới. |
