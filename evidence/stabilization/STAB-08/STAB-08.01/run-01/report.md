# Báo cáo STAB-08.01 — Quizzes toàn cục dùng dữ liệu thật

Lượt run-01 · 2026-12-10T06:50:57.923525+07:00 · nhánh codex/stab08-global · nền 523d42f + diff và SHA trong source-files.json. Môi trường thử riêng: frontend 15191, backend 18091, DB learnclass_stab08_20261210 trên Docker 5434.

[Word](report.docx), [kiểm trang/hash](document-validation.json).

## 1. Mục tiêu và phạm vi

Quizzes toàn cục đã hiển thị dữ liệu thật, lọc theo lớp và mở đúng Quiz sau F5. Đối chứng GATE-STAB-08-01, TC-STAB-GLOBAL-01/02; chưa nhận AC toàn task STAB-08.

Phạm vi chỉ gồm luồng Quiz và bộ đọc danh sách dùng chung. Giữ nguyên backend, quyền, cách làm/nộp Quiz và khóa đáp án; chưa triển khai Assignments hay Notifications.

## 2. Hiện trạng trước

Trước sửa, Teacher và Student chỉ thấy trang chờ “This page is not available yet”. Ảnh before-teacher.jpg và before-student.jpg được chụp trước khi sửa mã ứng dụng.

Tạo fixture mới qua API: Teacher A có Algebra/Biology, Teacher B có lớp riêng; Student thường và Student vào muộn. Chỉ điều chỉnh joined_at/deadline trong DB thử để kiểm CL-06; không dùng dữ liệu test tay.

## 3. Các bước đã xử lý

Đọc lớp được phép rồi gọi API Quiz từng lớp, tối đa bốn yêu cầu đồng thời; dùng trạng thái/điểm từ server và sắp theo hợp đồng STAB-06.

Bổ sung bộ lọc lưu trên URL và liên kết quizId tới trang xem metadata. Việc mở trang không bắt đầu attempt; Teacher chọn Edit/Results, Student chọn Start/Continue/View Results bằng thao tác riêng.

Tạo unit test, kiểm API và kiểm trình duyệt Teacher A/B, Student, Student vào muộn, bộ lọc, F5, đường dẫn sai lớp và đáp án còn khóa.

Lần setup harness nhận HTTP200 nhưng đặt expected201 đã dừng hỏi và được duyệt sửa. Giữ api-setup-failed.txt. Các quan sát lúc Loading và AX dạng diff giữ riêng; kiểm nghiệm thu sau khi phần tử đã tải và với toàn bộ AX.

## 4. Kết quả sau và ảnh

![Trước — Teacher: trang chờ, chưa có danh sách thật.](before-teacher.jpg)

Trước — Teacher: trang chờ, chưa có danh sách thật.

![Sau — Teacher A: bốn Quiz Draft/Published trong hai lớp sở hữu.](after-teacher.jpg)

Sau — Teacher A: bốn Quiz Draft/Published trong hai lớp sở hữu.

![Trước — Student: cùng trang chờ, chưa có danh sách cá nhân.](before.jpg)

Trước — Student: cùng trang chờ, chưa có danh sách cá nhân.

![Sau — Student: Submitted/0 khác chưa có điểm; không có Draft hoặc lớp ngoài quyền.](after.jpg)

Sau — Student: Submitted/0 khác chưa có điểm; không có Draft hoặc lớp ngoài quyền.

![Sau — Teacher B: chỉ Quiz của lớp do mình sở hữu.](teacher-b-list.jpg)

Sau — Teacher B: chỉ Quiz của lớp do mình sở hữu.

![Sau — Student vào muộn: Quiz đóng trước lúc tham gia bị loại.](late-student-list.jpg)

Sau — Student vào muộn: Quiz đóng trước lúc tham gia bị loại.

![Sau — chọn Biology live quiz mở đúng quizId=4; vẫn Not Started, không tự tạo attempt.](student-exact-quiz.jpg)

Sau — chọn Biology live quiz mở đúng quizId=4; vẫn Not Started, không tự tạo attempt.

![Sau — Quiz đã nộp điểm 0; Review answers vẫn khóa trước Deadline + 5 giây.](student-locked-result.jpg)

Sau — Quiz đã nộp điểm 0; Review answers vẫn khóa trước Deadline + 5 giây.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|GLOBAL-01 / Teacher|Teacher A/B chỉ thấy lớp sở hữu; lọc, Draft/Published, mở đúng ID và F5. Actual khớp ảnh/AX và API.|Đạt|
|GLOBAL-02 / Student|Đúng Published/CL-06, không Draft/ngoài lớp; Submitted điểm0 và khóa đáp án đúng server.|Đạt|
|Browser|18/18 kiểm với đủ vai trò, filter, F5 và target; log riêng từng thao tác trong browser-checks.json + *.ax.txt.|Đạt|
|API / dữ liệu|17/17 kiểm, 20 request ghi nguyên response đã loại credential; API không có trường đáp án kín.|Đạt|
|Unit / build|4/4 unit mới; npm run build thành công; git diff --check không lỗi whitespace.|Đạt|
|GATE-STAB-08-01|Tất cả biến thể bắt buộc của bước đã kiểm. Chốt sau khi Word được render và kiểm từng trang.|Đạt|

Ảnh gốc giữ nguyên. Ảnh trước theo kích thước mặc định 937×720; sau cố định viewport 1105×800 theo NFR-STAB-03. Một số ảnh phụ dùng kích thước mặc định tại thời điểm chụp (xem kích thước file). Đối chiếu cùng tài khoản/lớp/đường dẫn; khác kích thước không dùng để kết luận hồi quy bố cục. Bộ kiểm responsive đầy đủ ở 08.04.

Quiz live được nộp bằng API với đáp án trống để tạo điểm0 hợp lệ sau khi chụp trang chờ; đây là thay đổi fixture có ghi request, không phải tác động khi bấm item global. Không chạy backend suite vì không đổi backend. Kiểm race/mạng/số request thuộc 08.03, hồi quy cuối thuộc 08.04.



[API](api-checks.json) · [Browser](browser-checks.json) · [Lỗi setup gốc](api-setup-failed.txt) · [Duyệt sửa harness](approval.json) · [Unit](unit-tests.txt) · [Build](build.txt) · [Source SHA](source-files.json) · 

## 6. Kết luận và tiếp tục

STAB-08.01 Đạt sau khi kiểm chất lượng Word. Tổng GATE toàn đợt tăng từ33 lên34/59, AC vẫn10/20; không suy STAB-08 hoàn tất từ bước01.

Tiếp theo: STAB-08.02 — Assignments toàn cục, đầy đủ trạng thái và grade0→8. Giữ môi trường test tay 15190/18090 và DB gốc; không commit/push.
