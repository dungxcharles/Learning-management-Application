# FE-QZ-01 — Quiz (Teacher): danh sách, soạn, giao, khóa sửa

[Danh mục kiểm thử UI](README.md) · [Plan FE-QZ-01](../../../plans/ui/fe-qz-01-quiz-teacher.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) QZ-01..03, QZ-11, §8.2, §9.1 nhóm 6; [ui-spec](../../../docs/ui-spec.md) §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-QZ-01-01` | Quiz Draft | Giao với Deadline trong quá khứ; rồi 0 câu hỏi; rồi hợp lệ | Hai lần đầu báo lỗi đúng điều kiện. Hợp lệ thì thành `Published`. |
| `TC-FE-QZ-01-02` | Quiz đã có Attempt | Thử sửa câu hỏi, Time Limit và xóa | Các thao tác bị khóa với lý do; Title/Description sửa được; Gia hạn Deadline làm được khi còn hạn. |
| `TC-FE-QZ-01-03` | Quiz 0 Attempt, đã quá hạn | Sửa cấu hình và xóa | Sửa và xóa được. |
