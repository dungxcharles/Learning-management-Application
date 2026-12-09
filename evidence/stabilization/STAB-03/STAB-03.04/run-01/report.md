# STAB-03.04 — Hồi quy và chốt màn chấm

Codex, 08/12/2026 18:08 UTC+07:00. STAB-03.04, run-01; feat/stabilization-navigation, HEAD 1f1c4a9 và diff local. STAB-02 đã push, phần STAB-03 chưa push.

[Word](report.docx), **3/3 trang đã kiểm bằng render nền**. **GATE-STAB-03-04 Đạt; taskSTAB-03 4/4GATE.** [Kiểm trang/hash](document-validation.json), [log headless](headless-conversion.txt). Không mở Word/desktop.

## 1. Mục tiêu và phạm vi

GATE-STAB-03-04 / TC-FE-AS-02-01..03 / AS-07/08 / TC-STAB-UI-07..09 / AC-STAB-13. Chốt toàn task STAB-03 sau sửa B13. Chỉ có sửa trình bày nút tải ở bước01; service/API/backend/quyền/Deadline/gate chấm giữ nguyên. STAB-02 đã push1f1c4a9 trước khi làmSTAB-03.

## 2. Hiện trạng trước xử lý

TaskSTAB-03 có3/4GATE đủ hồ sơ. Source/bundle ở các bước01..03 khớp hash hiện hành. Dùng bài5/submission4 vừaSubmitted với fileV2 sau phép kiểm pending; trước hồi quy chưa có điểm và phải tải file. Bộ test gốc được chọn đúng giá trị10.5/7.555→8.5 rồi sửa0; tiếp tục0→8, đọc Teacher/Student/Progress và ba viewport.

## 3. Các bước thực hiện

1. Đọc CURRENT/diff/plan/test và chốt tập hồi quy. Chạy mới npm run test:progress, node --test test/*.test.js và npm run build; không cộng Progress6 vào64 vì là tập con.

2. Browser thật tảiV2;10.5/7.555 bị chặn,8.5 lưu từSubmitted thànhGraded; sửa0 rồi8. Teacher/Progress/Student cùng0.00 rồi8.00 và feedback tương ứng. Kiểm geometry768/1105/1920 và Enter tải đúngV2/hash/focus.

3. API cuối kiểm12tình huống: file/version, đồng nhất kết quả, ba điểm sai400, Student/Teacher ngoài quyền403, V1stale409, file tham chiếu đã restore và dữ liệu/khóa test. Dùng lại UI-08/09 bước02/03 chỉ sau khi chứng minh cùng source/bundle không đổi.

4. Phát hiện fingerprint ngoài fixture đổi; chỉ đọc chẩn đoán và hỏi người dùng. Người dùng xác nhận đang tự thử app; giữ User/lớp/bài mới và phiênUser3 tăngversion2→3, identity/password/dữ liệu cũ còn khớp. Hoàn tất Word bằng render nền, kiểm từng trang; không mở Word/desktop.

## 4. Đối chiếu trước–sau

Trước hồi quy, TeacherA, bài5/Submissions,fileV2,1920×1000,08/12/2026 khoảng17:51 UTC+07:00.

![Trước hồi quy, TeacherA, bài5/Submissions,fileV2,1920×1000,08/12/2026 khoảng17:51 UTC+07:00.](before-regression-submitted.jpg)

Bài đangSubmitted, chưa có điểm, chưa tải trong lần mở này nên form khóa. Tên140ký tự vẫn nằm trong cột sau sửa bước01; đây là trước kiểm, không phải bug mới. Word phóng vùng Submitted at/Score/Feedback/Save để đọc kết quả rõ hơn; ảnh gốc vẫn đủ tên file.

Sau tải và hồi quy8.5→0→8,cùng role/fixture/viewport,khoảng17:53 UTC+07:00.

![Sau tải và hồi quy8.5→0→8,cùng role/fixture/viewport,khoảng17:53 UTC+07:00.](after-regression-eight.jpg)

Điểm8.00 và feedbackSTAB03 final eight đúng; fileV2 không đè Submitted at/Score/Feedback/Save. Ảnh nhúng gốc, chỉ crop vùng hiển thị trong Word. Word phóng vùng Submitted at/Score/Feedback/Save để đọc kết quả rõ hơn; ảnh gốc vẫn đủ tên file.

[Trước hồi quy](before-regression-submitted.jpg), [10.5 lỗi](legacy-invalid-10_5.jpg), [7.555 lỗi](legacy-invalid-7_555.jpg), [8.50](legacy-grade-8_5.jpg), [Teacher0](final-grade-zero.jpg)/[Progress0](final-progress-zero.jpg)/[Student0](final-student-zero.jpg), [Teacher8](after-regression-eight.jpg)/[Progress8](final-progress-eight.jpg)/[Student8](final-student-eight.jpg). Layout cuối: [768](layout-768.jpg), [1105](layout-1105.jpg), [1920đã xác nhận](layout-1920-confirmed.jpg), đều có geometryJSON thực. Hai capture1920ban đầu còn1105 do chuyển viewport nhanh được giữ raw và loại khỏi nghiệm thu; đã áp dụng lại1920 và kiểm đúnginnerWidth. [Browser actual/giới hạn](browser-results.json).

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Frontend | Không fail/skipped. | Toàn frontend64/64, gồm6Progress và9auth; Progress riêng6/6. Không cộng thành70. | 64/64 |
| Build | Build thành công. | Bundleindex-BLhDGlCD.js/hash trùng bước01; chỉ advisory chunk lớn. | Đạt |
| FE-AS-02-01..03 | Giữ khóa/validation/chấm sửa. | Trước hạn khóa;10.5/7.555 lỗi;8.5 thànhGraded, sửa0.00 được; tiếp0→8 đúng. | Đạt |
| Student/Progress | Đồng nhất kết quả mới. | Hai màn cùng0.00 rồi8.00 và feedback tương ứng, không nhầm0 vớinull. | Đạt |
| UI-07 | Ba cỡ, tải đúngfile. | Layout3/3 cuối không tràn; EnterV2 bytes/hash/focus đúng; giữ6/6mouse/Enter bước01 cùngsource. | Đạt |
| UI-08/09 | Quyền,phiên bản,pending đúng. | API12/12:invalid400,Student/Teacher403,stale409,restore200; pending/thông báo bước03 cùngsource Đạt. | 12/12API |
| Dữ liệu/tài nguyên | Giữ dữ liệu người dùng. | User xác nhận test song song; giữ dữ liệu mới/phiên đổi. Dữ liệu cũ khác còn khớp;0kết nối locktest. | Đạt |

[Kế hoạch hồi quy](regression-plan.json), [Progress6/6](progress-tests.txt), [frontend64/64](frontend-regression.txt), [build](frontend-build.txt), [API12/12](api-final-regression.json), [EnterV2](final-keyboard-download.json), [actual browser](browser-results.json), [source/build/ảnh](source-manifest.json), [người dùng xác nhận](user-confirmation.json), [chẩn đoán phiên chỉ đọc](session-version-diagnostic.json). UI-08 trước hạn/invalid/quyền và UI-09 đầy đủ dẫn từ [bước02](../../STAB-03.02/run-01/report.md)/[bước03](../../STAB-03.03/run-01/report.md), cùng source/bundle theo manifest.

Không sửa backend/service, không chạy lại full backend suite. Reuse kết quả bước02/03 dựa hash, không nhận là lượt chạy mới. Fingerprint toàn bộ nonfixture ban đầu không khớp do dữ liệu mới và phiên ngoài fixture; đã giữ chặn đến khi người dùng xác nhận, không rollback hoặc sửa dữ liệu đó. Các capture sai kích thước được lưu và không dùng chứng nhận1920. Báo cáo không đồng nghĩa hoàn tất toàn đợt STAB.

## 6. Kết luận và tiếp tục

GATE-STAB-03-04 Đạt sau kiểm Word và bàn giao; STAB-03 hoàn tất4/4GATE, AC-STAB-13 Đạt. Toàn đợt hiện17/59phép kiểm đã chốt (gồm tài liệu/setup, không phải tỷ lệ sản phẩm),3/20AC Đạt. STAB-02 đã push1f1c4a9; phầnSTAB-03 giữ local chưa commit/push. Giữ app/DB/fixture và dữ liệu người dùng, viewport đã reset, browser ở Submissions củaTeacherA. Tiếp theoSTAB-04.01; chưa bắt đầu trong lượt này.

Đã kiểm từng trang Word bằng container LibreOffice headless đã pin, không mạng, mount report/font chỉ đọc; rasterize bằng renderer26.1205.12249 và Poppler đóng gói. DOCX giữ nguyên sau render, ảnh nhúng khớp JPEG gốc; source/build/ảnh khớp manifest. CURRENT/results/evidence/UI index đồng bộ; bàn giao Word/report.md và ảnh chính trong chat.
