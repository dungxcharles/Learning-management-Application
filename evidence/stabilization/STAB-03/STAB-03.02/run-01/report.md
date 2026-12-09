# STAB-03.02 — Khóa chấm và điểm 0→8

Codex, 08/12/2026 17:36 UTC+07:00. STAB-03.02, run-01; feat/stabilization-navigation, HEAD 1f1c4a9 và diff local. STAB-02 đã push, phần STAB-03 chưa push.

[Word](report.docx), **3/3 trang đã kiểm bằng render nền**. **GATE-STAB-03-02 Đạt; taskSTAB-03 2/4GATE.** [Kiểm trang/hash](document-validation.json), [log headless](headless-conversion.txt). Không mở Word/desktop.

## 1. Mục tiêu và phạm vi

GATE-STAB-03-02 / TC-STAB-UI-08 / AC-STAB-13 theo Spec STAB §2 và gate AS-07/08. Kiểm trước/sau hạn, tải file hiện hành, điểm0→8, Student/Progress, -1/10.01/7.125 và Teacher ngoài quyền. Giữ quy tắc chấm và source từ bước01; không đổi API/backend/Deadline đã lưu.

## 2. Hiện trạng trước xử lý

STAB-03.01 Đạt1/4GATE. Dùng cùng app15174/18080, DB thử UTF8 và lớp2. Tạo bài3/submission3 bằng API với deadline thực120giây; trước hạn Score/Feedback/Save bị khóa, API trả400GRADING_NOT_OPEN. Không backdate Deadline. Lần chuẩn bị đầu có lỗi harness làm mất tính không phân biệt hoa/thường của HTTP header; đã sửa harness và giữ bài2 chưa chấm riêng, không tính là lỗi sản phẩm hoặc bằng chứng nghiệm thu.

## 3. Các bước thực hiện

1. Đọc CURRENT/diff/test; tạo fixture mới, chụp khóa trước hạn và gọi API xác nhận GRADING_NOT_OPEN. Chờ đồng hồ server đi qua Deadline thực.

2. Sau hạn, xác nhận form vẫn khóa cho tới khi tải file hiện hành. Download đúng PDF1428byte rồi chấm0 với feedback STAB03 zero; đọc Teacher/Progress/Student đều0.00, không phải chưa chấm.

3. Trên form thử-1,10.01,7.125 có lỗi tiếng Anh; sau đó lưu8 và feedback STAB03 updated to8. Đối chiếu Teacher/Progress/Student cùng8.00 và cùng feedback. API độc lập thử ba điểm sai400 và TeacherB ngoài quyền403, không làm đổi điểm8.

4. Đối chiếu source/bundle không đổi so với bước01, dùng lại Progress6/6 và build đã Đạt đúng hash. Tạo Word, render nền và kiểm từng trang, không mở Word/desktop.

## 4. Đối chiếu trước–sau

Trước hạn, TeacherA, bài3/Submissions,1920×1000,08/12/2026 khoảng17:30 UTC+07:00.

![Trước hạn, TeacherA, bài3/Submissions,1920×1000,08/12/2026 khoảng17:30 UTC+07:00.](before-deadline-locked.jpg)

Score/Feedback/Save bị khóa theo Deadline thật; API cùng thời điểm trả400GRADING_NOT_OPEN. Đây là trước/sau kiểm nghiệp vụ, không sửa bug mới.

Sau hạn và sau tải file, cùng fixture/browser/viewport, khoảng17:34 UTC+07:00.

![Sau hạn và sau tải file, cùng fixture/browser/viewport, khoảng17:34 UTC+07:00.](after-grade-eight.jpg)

Đã chấm0 rồi sửa8; điểm8.00 và feedback mới hiển thị đúng, tên file không che form. Word chỉ crop vùng hiển thị; JPEG gốc vẫn được nhúng nguyên vẹn.

Ảnh/AX gốc: [trước hạn](before-deadline-locked.jpg), [sau hạn chưa tải](after-deadline-download-required.jpg), [Teacher0](teacher-grade-zero.jpg), [Progress0](progress-zero.jpg), [Student0](student-zero.jpg), [Teacher8](after-grade-eight.jpg), [Progress8](progress-eight.jpg), [Student8](student-eight.jpg); cùng tài khoản fixture và DB, đổi role bằng login/logout thật. File current-submission.pdf là browser nhận thật sau hạn. Ảnh invalid-minus-one/invalid-too-high/invalid-too-precise kèm AX chứng minh lỗi field trên UI.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Trước hạn | Form/API chặn chấm. | Score/Feedback/Save disabled; API400GRADING_NOT_OPEN; chờ hạn thực, không sửa Deadline. | Đạt |
| Tải trước chấm | Sau hạn vẫn phải tải file. | Chưa tải có Download the current file before saving a grade.; tải xong mới nhập/lưu được. | Đạt |
| Điểm0→8 | Điểm0 khácnull; sửa8 đúng. | Teacher/Progress/Student đều0.00 rồi8.00 với feedback tương ứng; số graded/completed đúng. | Đạt |
| Validation/quyền | Điểm sai400, ngoài quyền403. | -1/10.01/7.125 có lỗi UI và API400; TeacherB403; điểm8/feedback giữ nguyên. | 5/5 API |
| File hiện hành | Bytes/version đúng. | Browser PDF1428byte/hash khớp fixture, APIfileVersion không đổi; không chấm nhầm bản. | Đạt |
| Hồi quy nguồn | Không đổi nguồn đã kiểm. | Source/bundle trùng bước01; dùng lại Progress6/6 và build Đạt, không chạy lại khi không đổi code. | Đạt |

[Fixture/API trước hạn](fixture-and-before-api.json), [APIvalidation/quyền5/5](api-validation-rights.json), [browser actual](browser-results.json), [source/build/ảnh](source-manifest.json), [source diff](source.diff). Log Progress6/6 và build được dẫn từ [bước01](../../STAB-03.01/run-01/report.md) trên cùng source/bundle; không nhận là lượt test chạy mới. Toàn bộ ảnh có AX cùng tên.

Không sửa backend/service hoặc logic chấm; không chạy full backend suite. Source/bundle không đổi trong bước02 nên dùng lại log Progress/build bước01 theo hash. Pending/stale/thiếu file và hồi quy toàn bộ còn ởSTAB-03.03..04. Fixture đầu lỗi harness giữ riêng chưa chấm; không dùng để vượt kiểm trước hạn.

## 6. Kết luận và tiếp tục

GATE-STAB-03-02 Đạt sau kiểm Word và bàn giao; taskSTAB-03 hiện2/4GATE, AC-STAB-13 chưa chốt. Giữ app/DB/fixture; bài3 có điểm8 và feedback mới. Không commit/push phần STAB-03. Tiếp theo STAB-03.03: kiểm pending/stale/thiếu file và thông báo, giữ việc tải lại đúng phiên bản.

Đã kiểm từng trang Word bằng container LibreOffice headless đã pin, không mạng, mount report/font chỉ đọc; rasterize bằng renderer26.1205.12249 và Poppler đóng gói. DOCX giữ nguyên sau render, ảnh nhúng khớp JPEG gốc; source/build/ảnh khớp manifest. CURRENT/results/evidence/UI index đồng bộ; bàn giao Word/report.md và ảnh chính trong chat.
