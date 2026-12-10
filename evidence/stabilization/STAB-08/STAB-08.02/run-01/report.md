# Báo cáo STAB-08.02 — Assignments toàn cục và trạng thái cá nhân

run-01 · 2026-12-10T07:09:44.572047+07:00 · codex/stab08-global · nền523d42f + source snapshot/SHA. Runtime riêng15191/18091, DB learnclass_stab08_20261210 trên Docker5434; giữ môi trường test tay.

[Word](report.docx), [kiểm trang/hash](document-validation.json).

## 1. Mục tiêu và phạm vi

Assignments toàn cục đã dùng API thật, lọc lớp và mở đúng bài theo vai trò. Trạng thái Not Submitted/Processing/Submitted/Graded/Missing và điểm0→8 khớp server. Đối chứng GATE-STAB-08-02, GLOBAL-03/04.

Chỉ đổi frontend/service trình bày và query assignmentId; không sửa backend, quyền/Deadline/fileVersion hoặc luật chấm điểm. Chưa chốt toàn task trước08.03/04.

## 2. Hiện trạng trước

Trước sửa, Teacher và Student chỉ thấy trang chờ. Ảnh trước lấy khi môi trường riêng đã chạy và trước khi nối route Assignments.

Lượt đầu chuẩn bị chấm khi còn hạn nhận400; thử rút ngắn hạn bài đã nộp nhận409 đúng luật. Đã dừng hỏi và được duyệt tạo bài mới có hạn ngắn ngay từ đầu, nộp trước hạn thực rồi chấm sau hạn. Giữ bài cũ và log gốc.

## 3. Các bước đã xử lý

Nối trang Assignments với bộ đọc lớp/API theo lớp; điểm chỉ lấy từ ownSubmission, giữ0 khác null.

Thêm deep-link có kiểm classId: Student mở chi tiết bài, Teacher Published mở Submissions, Draft mở form sửa; F5 và Back giữ đúng mục tiêu/quyền.

Tạo fixture hợp lệ qua API; kiểm đủ trạng thái. Giữ tạm đúng row Assignment3 trong DB thử để request upload thật đang xử lý, chụp Processing rồi giải phóng và kiểm Submitted.

Đổi điểm0→8 qua API chấm với phiên bản file tải thật; đối chiếu trên global và chi tiết sau F5, Teacher A/B, Student vào muộn và hồi quy Quiz.

## 4. Kết quả sau và ảnh

![Trước — Teacher: trang Assignments chỉ có thông báo chờ.](before-teacher.jpg)

Trước — Teacher: trang Assignments chỉ có thông báo chờ.

![Sau — Teacher A: Draft/Published trong các lớp sở hữu; không có Results/điểm toàn cục.](after-teacher.jpg)

Sau — Teacher A: Draft/Published trong các lớp sở hữu; không có Results/điểm toàn cục.

![Trước — Student: chưa có danh sách cá nhân.](before.jpg)

Trước — Student: chưa có danh sách cá nhân.

![Sau — Student: điểm0 khác Submitted chưa chấm và bài chưa có bài nộp.](student-score0-list.jpg)

Sau — Student: điểm0 khác Submitted chưa chấm và bài chưa có bài nộp.

![Sau — Processing từ request upload thật bị giữ tạm tại hàng Assignment trong DB thử.](student-processing.jpg)

Sau — Processing từ request upload thật bị giữ tạm tại hàng Assignment trong DB thử.

![Sau — F5 nhận điểm8 và lượt upload vừa hoàn tất chuyển Submitted.](after.jpg)

Sau — F5 nhận điểm8 và lượt upload vừa hoàn tất chuyển Submitted.

![Sau — đúng Assignment8, My Submission/điểm0; không mở lại thay file sau hạn.](student-grade0-detail.jpg)

Sau — đúng Assignment8, My Submission/điểm0; không mở lại thay file sau hạn.

![Sau — Teacher mở đúng bảng Submissions của Assignment4 và giữ sau F5.](teacher-published-target.jpg)

Sau — Teacher mở đúng bảng Submissions của Assignment4 và giữ sau F5.

![Sau — Teacher B chỉ thấy Assignment trong lớp do mình sở hữu.](teacher-b-list.jpg)

Sau — Teacher B chỉ thấy Assignment trong lớp do mình sở hữu.

![Sau — Student vào muộn vẫn đọc Assignment cũ, trạng thái Not required, không thấy bài nộp/điểm của Student khác.](late-student-list.jpg)

Sau — Student vào muộn vẫn đọc Assignment cũ, trạng thái Not required, không thấy bài nộp/điểm của Student khác.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|GLOBAL-03 / Teacher|A/B chỉ lớp sở hữu; Draft/Published, filter/F5 và target đúng vai trò.|Đạt|
|GLOBAL-04 / Student|Năm trạng thái bắt buộc; điểm0 khác null và F5 nhận8; ownSubmission không lẫn tài khoản.|Đạt|
|Browser|26/26 kiểm cuối có raw AX; gồm3 kiểm hồi quy Quizzes. Một probe nhãn form sai ban đầu giữ nguyên trong lịch sử.|Đạt|
|API / dữ liệu|16/16 ở điểm0 +16/16 ở điểm8; request thực lưu đủ status/response, không credential.|Đạt|
|Processing thật|Server báo PROCESSING khi upload đang chờ, browser chụp được; sau giải phóng upload201 và SUBMITTED.|Đạt|
|Unit / build|5/5 overview và build cuối thành công; diff check không lỗi whitespace. Không đổi backend nên không chạy suiteBE.|Đạt|
|GATE-STAB-08-02|Đủ các biến thể của bước; chỉ chốt khi Word cuối đã được kiểm toàn bộ trang.|Đạt|

Ảnh gốc giữ nguyên; viewport khai báo1105×800 nhưng một số bitmap trước có chiều rộng937px. Kích thước/SHA từng ảnh trong image-metadata.json. Khác kích thước không dùng để chứng nhận responsive; kiểm đủ768/1105/desktop ở08.04.

Raw browser-checks.json giữ một probe nhầm Save Draft ở form sửa (form đúng dùng Save Changes). browser-final.json lấy lần kiểm cuối cho từng mục; không đổi tiêu chí mở đúng Draft/ID/F5 và không sửa UI chỉ để khớp probe.

Source snapshot gồm code lúc kiểm và script setup để truy nguyên. Fixture chấm ngắn hạn có request nộp trước Deadline, không sửa submittedAt. SQL chỉ đổi Deadline của bài Missing chưa có bài nộp trong DB thử. Không nhận kiểm lỗi/race/request từ bước này; thuộc08.03.



[Browser cuối](browser-final.json) · [Browser lịch sử](browser-checks.json) · [API0](api-score0-requests.json) · [API8](api-score8-requests.json) · [Processing](processing-complete.json) · [Fixture hợp lệ](fixture-valid-requests.json) · [Duyệt fixture mới](approval.json) · [Source](source-files.json) · [Unit](unit-tests.txt) · [Build](build.txt) · 

## 6. Kết luận và tiếp tục

STAB-08.02 Đạt sau kiểm chất lượng Word. Tổng35/59 GATE,10/20 AC; STAB-08 đạt2/4 bước, còn08.03 và08.04.

Tiếp theo kiểm Loading/Empty/Error/Retry, phản hồi cũ khi đổi filter/account, quyền mất và đo request ở08.03. Giữ dữ liệu/server test tay, không commit/push.
