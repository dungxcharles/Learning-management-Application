# FE-VIS-03 — Assignment: soạn, Student, chấm bài (mockup 03, 04, 06)

[Danh mục kiểm thử UI](README.md) · [Plan FE-VIS-03](../../../plans/ui/fe-vis-03-assignments.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.7; `03-assignment-create-teacher.png`, `04-assignment-student.png`, `06-grading-teacher.png`; [Spec](../../../Spec.md) AS-01..10, §9.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-VIS-03-01` | Teacher, Assignment Draft | Mở form soạn, đặt cạnh `03-assignment-create-teacher.png` | Bố cục khớp: nhãn trái, ô phải, Deadline hai ô, Attachment dạng chip, hai nút canh phải; màu cam. |
| `TC-FE-VIS-03-02` | Student, Assignment chưa nộp | Mở chi tiết, đặt cạnh `04-assignment-student.png` | Bố cục khớp; ghi chú file là 10 MB; nộp và thay file vẫn chạy. |
| `TC-FE-VIS-03-03` | Teacher, Assignment quá hạn có bài nộp | Mở danh sách bài nộp, đặt cạnh `06-grading-teacher.png` | Bố cục bảng khớp; nhập điểm, Feedback và lưu vẫn chạy; trước Deadline vẫn bị khóa. |
| `TC-FE-VIS-03-04` | Mọi vai trò | Chạy lại TC-FE-AS-01-01..03, TC-FE-AS-02-01..03, TC-FE-AS-03-01..04 | Tất cả vẫn đạt. |
