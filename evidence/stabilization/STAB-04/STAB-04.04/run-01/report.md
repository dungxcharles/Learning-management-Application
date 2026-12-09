# STAB-04.04 — Hồi quy và chốt nhãn form

Codex, 08/12/2026 22:32 UTC+07:00. STAB-04.04, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-04-04, TC-FE-CLS-01-01, TC-FE-DOC-01-01..04 và UI-01..03. Tập kiểm chọn trước, source/build giữ nguyên sau04.03/run-02. Môi trường UTF-8: frontend15174, backend18080, Docker5433, DB learnclass_stab02_20261207; TeacherA/id1 và Student fixture/id4, QA localhost riêng. Không sửa thêm mã ứng dụng.

## 2. Hiện trạng trước xử lý

STAB-04 đạt3/4GATE, các nhãn đã sửa và bước03 kiểm lại Đạt. Trước hồi quy lớp4 có2Document, bài7 Published có Deadline microsecond và bài11 Draft có Deadline tới phút. Lưu bytes document4, snapshot lớp/bài và hash nguồn; thêm đúng membership Student fixture vào lớp4 qua API để kiểm quyền.

## 3. Các bước thực hiện

1. Chọn TC/biến thể và lưu snapshot trước; chạy Documents4/4, toànfrontend64/64 và build trên mã cuối, không cộng tập con thành68.

2. Browser Teacher: tên lớp trống bị chặn, keyboard tạo một lớp5/codeXZYPK8; Documents lớp5 hiện empty. Lớp4 chặn thiếu file/exe/11MB, upload PDF thật thành document6, chỉ đổi Title document4 và F5 giữ dữ liệu.

3. Kiểm Deadline thiếu giờ bị chặn; sửa Instructions rồi lưu cả bài7/11. Student không có Upload/Edit/Delete, menu chỉ Download/Preview; tải thật1428byte/hash đúng. Đăng nhập lại hai vai trò kiểm trạng thái cuối; logout chỉ fixture tăng tokenVersion theo hợp đồng.

4. API xác nhận quyền403, validation400, file giữ nguyên, không tạo bản ghi sai và DeadlineAPI/DB đúng tới microsecond hoặc phút như trước. Kiểm27/27, browser15/15; runtime cuối200/Docker healthy. Tạo Word, render nền không mạng và xem từng trang.

## 4. Đối chiếu trước và sau

Trước hồi quy,22:21 ngày08/12: TeacherA/lớp4,1280×720,2Document. Đây là trạng thái trước kiểm, không phải bug chưa sửa.

![Trước hồi quy,22:21 ngày08/12: TeacherA/lớp4,1280×720,2Document. Đây là trạng thái trước kiểm, không phải bug chưa sửa.](before-regression.jpg)

Sau hồi quy,22:27: cùng TeacherA/lớp4 và1280×720,3Document; thêm một PDF và đổi Title đúng dự định. File cũ giữ bytes.

![Sau hồi quy,22:27: cùng TeacherA/lớp4 và1280×720,3Document; thêm một PDF và đổi Title đúng dự định. File cũ giữ bytes.](after-regression.jpg)

Trước kiểm menu/tải,22:24: Student4/lớp4,1280×720. Danh sách đọc được; không có nút quản lý.

![Trước kiểm menu/tải,22:24: Student4/lớp4,1280×720. Danh sách đọc được; không có nút quản lý.](student-documents.jpg)

Sau kiểm và đăng nhập lại,22:29: cùng Student4/lớp4/dữ liệu/viewport. Phiên mới sau đổi vai trò, quyền và nội dung giữ đúng.

![Sau kiểm và đăng nhập lại,22:29: cùng Student4/lớp4/dữ liệu/viewport. Phiên mới sau đổi vai trò, quyền và nội dung giữ đúng.](student-after-regression.jpg)

Hai cặp ảnh cùng vai trò/fixture/viewport; Teacher thay đổi2→3Document và Title theo các thao tác hồi quy, Student giữ cùng dữ liệu nhưng ảnh sau dùng phiên mới có ghi rõ. Không sửa nguồn giữa các ảnh; không gọi đây là cặp trước–sau sửa bug. Word chỉ crop hiển thị, giữ JPEG gốc. [Exe](invalid-exe.jpg), [11MB](invalid-11MB.jpg), [thiếu giờ](deadline-partial.jpg), [lớp trống](empty-documents.jpg), [lớp mới](class-created.jpg).

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| CLS-01 / UI-01 | Tạo được, tên trống bị chặn | Một lớp5 đúng metadata/code6ký tự;4lớp cũ giữ nguyên. | Đạt |
| DOC-01-01 | PDF được;exe/11MB bị chặn | Document6/PDF thật; hai lỗi tiếng Anh, không có bản ghi sai. Thiếu file cũng bị chặn. | Đạt |
| DOC-01-02 | Student chỉ có quyền đọc | KhôngUpload/Edit/Delete; menuDownload/Preview. Download1428byte/hash đúng. | Đạt |
| DOC-01-03/04 | ĐổiTitle giữ file; lớpB trống | Document4 giữDescription/bytes; lớp5 hiệnEmptyState. | Đạt |
| UI-03 / Deadline | Validation và round-trip đúng | Thiếu giờ bị chặn; Published7 giữ27.123456giây, Draft11 giữUTC11:25. | Đạt |
| API/dữ liệu | Quyền/validation/không tác động ngoài | 27/27đối chiếu;403/400 đúng, class rows cũ không đổi, file/giờ khớp. | Đạt |
| Test/build | Không fail/skipped | 64/64frontend gồm4Documents; build exit0, source/bundle giữ nguyên. | Đạt |

[API/dữ liệu27/27 và browser15/15](api-final-regression.json), [Thao tác browser thực](browser-results.json), [Tập kiểm chọn trước](test-selection-before.json), [Snapshot fixture trước](fixture-before.json), [Frontend64/64](frontend-tests.txt), [Documents4/4 là tập con](document-tests.txt), [Build](frontend-build.txt), [Runtime cuối](runtime-final.json)

Không sửa backend/service hoặc chạy lại full backend suite; không dùng số BE lịch sử làm kết quả mới. Preview hiện có được giữ; menu Actions/overflow thuộcSTAB-05, chưa nghiệm thu ở đây. Cảnh báo chunk>500kB là advisory. QA localhost đã logout/đóng tab và reset viewport; giữ app/DB để người dùng test, không đổi phiên127.0.0.1 hoặc dữ liệu người dùng.

## 6. Kết luận và tiếp tục

GATE-STAB-04-04 Đạt sau đủ Word và bàn giao; toàn STAB-04 đạt4/4GATE, AC-STAB-03/04/12 Đạt. Giữ lịch sử04.03/run-01 chưa đạt và run-02 kiểm lại Đạt. Đợt hiện21/59kiểm gồm setup/tài liệu,6/20AC, không phải tỷ lệ hoàn thành sản phẩm. Tiếp theo STAB-05.01: menu Actions Document và overflow. STAB-03/04 còn local, chưa commit/push; STAB-02 đã push1f1c4a9.
