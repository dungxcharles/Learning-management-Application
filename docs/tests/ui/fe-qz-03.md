# FE-QZ-03 — Kết quả Quiz

[Danh mục kiểm thử UI](README.md) · [Plan FE-QZ-03](../../../plans/ui/fe-qz-03-quiz-results.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) QZ-09, QZ-10, §9.1 nhóm 7, mockup `07-results-student.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-QZ-03-01` | Student vừa nộp, Quiz chưa quá hạn | Mở kết quả | Thấy điểm và số câu đúng. Chi tiết câu hỏi chưa mở, có thông báo chờ. |
| `TC-FE-QZ-03-02` | Quiz đã quá hạn | Mở kết quả | Thấy chi tiết lựa chọn và đáp án đúng. |
| `TC-FE-QZ-03-03` | Teacher | Mở kết quả một Attempt `Submitted` | Thấy điểm và chi tiết ngay. |
| `TC-FE-QZ-03-04` | Teacher, có hàng đã nộp và hàng chưa nộp | `Tab` tới `View`, bấm Enter; quay lại; Space; bấm chuột vào hàng và vào nút | Chỉ hàng đã nộp có nút. Mỗi lần mở gọi API chi tiết đúng một lần. Quay lại thì focus ở nút vừa dùng. Bảng không tràn ở 1366×768. |
