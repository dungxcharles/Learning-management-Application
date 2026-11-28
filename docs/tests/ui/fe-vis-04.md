# FE-VIS-04 — Quiz làm bài, kết quả, danh sách Quiz và Progress (mockup 05, 07, 08)

[Danh mục kiểm thử UI](README.md) · [Plan FE-VIS-04](../../../plans/ui/fe-vis-04-quiz-progress.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.7; `05-quiz-take-student.png`, `07-results-student.png`, `08-progress-teacher.png`; [Spec](../../../Spec.md) QZ-01..11, LP-01..04, §9.3.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-VIS-04-01` | Student, Quiz Quick Check | Bắt đầu làm, đặt cạnh `05-quiz-take-student.png` | Bố cục khớp: pill đồng hồ góc phải, `Question 1 / N`, lựa chọn dạng hàng radio, Previous mờ, Next; phía dưới thẻ là lưới điều hướng câu hỏi đánh số (`X / N answered`, phân biệt `Current`/`Answered`/`Unanswered`, nhảy trực tiếp câu theo đúng thứ tự đã lưu, không lộ đúng/sai, khóa khi hết giờ); màu cam/đỏ nhạt, không tím. |
| `TC-FE-VIS-04-02` | Đang làm, còn câu trống | Đi tới câu cuối rồi bấm **Submit quiz** | Hiện cảnh báo câu trống đúng số lượng; Hủy thì quay lại làm tiếp; autosave vẫn hiện `Saving...` rồi `All changes saved`. |
| `TC-FE-VIS-04-03` | Đã nộp Quiz | Mở kết quả, đặt cạnh `07-results-student.png` | Thẻ xanh nhạt, điểm lớn, Time taken, nút Review answers khớp ảnh; trước Deadline + 5 giây nút bị khóa kèm ghi chú. |
| `TC-FE-VIS-04-04` | Teacher, lớp A | Mở Progress, đặt cạnh `08-progress-teacher.png` | Tab Quizzes/Assignments, bảng, khoảng cách khớp ảnh; vẫn có bộ chọn bài và 6 thẻ; không có cột điểm trung bình hay thanh hoàn thành. |
| `TC-FE-VIS-04-05` | Mọi vai trò | Chạy lại TC-FE-QZ-01-01..03, TC-FE-QZ-02-01..04, TC-FE-QZ-03-01..03, TC-FE-PRG-01-01..03 | Tất cả đạt (TC-FE-QZ-02-02 nay thực hiện ở câu cuối). |
