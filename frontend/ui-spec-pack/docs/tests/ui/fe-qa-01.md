# FE-QA-01 — Chạy thử xuyên suốt và hoàn thiện bảng tra

[Danh mục kiểm thử UI](README.md) · [Plan FE-QA-01](../../../plans/ui/fe-qa-01-walkthrough.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §7, §8; [Spec](../../../Spec.md) §12.7 (kịch bản demo).

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-QA-01-01` | Dữ liệu seed mới | Chạy kịch bản Teacher đầy đủ | Hoàn tất không gặp lỗi chặn. |
| `TC-FE-QA-01-02` | Dữ liệu seed mới | Chạy kịch bản Student đầy đủ | Hoàn tất không gặp lỗi chặn. |
| `TC-FE-QA-01-03` | Mở `ui-index.md` | Chọn ngẫu nhiên 5 dòng và tìm export bằng grep | Cả 5 export tồn tại đúng file. |
