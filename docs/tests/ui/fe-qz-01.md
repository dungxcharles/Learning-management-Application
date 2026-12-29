# FE-QZ-01 — Quiz (Teacher): danh sách, soạn, giao, khóa sửa

[Danh mục kiểm thử UI](README.md) · [Plan FE-QZ-01](../../../plans/ui/fe-qz-01-quiz-teacher.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) QZ-01..03, QZ-11, §8.2, §9.1 nhóm 6; [ui-spec](../../../docs/ui-spec.md) §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-QZ-01-01` | Quiz Draft | Giao với Deadline trong quá khứ; rồi 0 câu hỏi; rồi hợp lệ | Hai lần đầu báo lỗi đúng điều kiện. Hợp lệ thì thành `Published`. |
| `TC-FE-QZ-01-02` | Quiz đã có Attempt | Thử sửa câu hỏi, Time Limit và xóa | Các thao tác bị khóa với lý do; Title/Description sửa được; Gia hạn Deadline làm được khi còn hạn. |
| `TC-FE-QZ-01-03` | Quiz 0 Attempt, đã quá hạn | Sửa cấu hình và xóa | Sửa và xóa được. |
| `TC-FE-QZ-01-04` | Trình soạn có 2 câu hỏi | Đọc tên truy cập của từng ô; lưu khi câu 2 trống | Mỗi ô có tên riêng theo ui-spec §4.6. Lỗi câu 2 liên kết với ô câu 2. |
| `TC-FE-QZ-01-05` | Quiz Draft và Quiz đã giao, đều có hạn | Nhập hạn có năm 5 chữ số; rồi để ngày gõ dở; bấm `Save as Draft`, `Save & Publish`, `Save Changes` | Báo hạn không hợp lệ, không gửi request, giữ nội dung form, hạn trong DB không đổi. Xóa hẳn hạn của Draft vẫn lưu được. |
