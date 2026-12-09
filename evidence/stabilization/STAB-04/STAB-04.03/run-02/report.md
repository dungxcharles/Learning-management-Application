# STAB-04.03 — Nhãn Deadline và giữ nguyên thời điểm

Codex, 08/12/2026 22:16 UTC+07:00. STAB-04.03, run-02. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-04-03, TC-STAB-UI-03, AC-STAB-12. Thay đổi sản phẩm giữ ở markup nhóm/label/id/aria-describedby và ba chuỗi tiếng Anh; không đổi chuyển đổi giờ, luồng lưu, service hoặc backend. TeacherA/id1, lớp4, QA localhost15174, backend18080, Docker5433, DBUTF8 learnclass_stab02_20261207. Tiếp tục theo yêu cầu người dùng lúc22:07 ngày08/12/2026.

## 2. Hiện trạng trước xử lý

Run-01 dừng vì ô date/time hiện giá trị nhưng New Save Draft lưuNULL; Edit chưa được kiểm. Word của lượt cũ được xem đủ3trang khi tiếp tục. Runtime và fixture7/8 được xác minh chỉ đọc; bài7 còn Deadline2026-12-11T10:11:27.123456Z. Ảnh trước sửa nhãn được dẫn lại từ run-01, không tạo ảnh hồi tố.

## 3. Các bước thực hiện

1. Lưu run-01 và yêu cầu tiếp tục sang run-02. Thêm log tạm, chỉ localhost/lớp4, ghi state và trường deadline trong FormData ngay trước API; không ghi token, password hoặc nội dung file.

2. So sánh cùng mã: fill-only hiện giá trị nhưng Reactstate còn rỗng và FormData deadlineNULL; phím thật cập nhật state/FormData đúng2026-12-12T11:25:00.000Z. Hai draft chẩn đoán9/10 khớp kết quả; nguyên nhân là phương pháp nhập của công cụ.

3. Gỡ toàn bộ log tạm, xác minh service không có diff và build trùng hash bản chỉ sửa nhãn. Chạy nghiệm thu mới: New tạo draft11 đúng18:25GMT+7; New/Edit Tab phân biệt hai ô; Edit bài7 đổi Instructions rồi F5.

4. Đối chiếu API/DB: bài7 giữ nguyên cả27.123456giây, bài11 đúngUTC11:25;19/19 đối chiếu Đạt. Tạo Word sáu phần, giữ ảnh gốc, render container nền không mạng và xem từng trang.

## 4. Đối chiếu trước và sau

B12 / UI-03 — New trước sửa nhãn,21:38, ảnh gốc run-01; TeacherA/lớp4, CSS1280×720. Hai ô chưa có nhãn riêng.

![B12 / UI-03 — New trước sửa nhãn,21:38, ảnh gốc run-01; TeacherA/lớp4, CSS1280×720. Hai ô chưa có nhãn riêng.](before-new-original.jpg)

UI-03 — New sau,22:12, cùng form trống/vai trò/viewport. Deadline date/time và GMT+7 đọc được.

![UI-03 — New sau,22:12, cùng form trống/vai trò/viewport. Deadline date/time và GMT+7 đọc được.](after-new-final.jpg)

UI-03 — Edit trước sửa nhãn,21:39, ảnh gốc run-01; bài7/date17:11, CSS1280×720.

![UI-03 — Edit trước sửa nhãn,21:39, ảnh gốc run-01; bài7/date17:11, CSS1280×720.](before-edit-original.jpg)

UI-03 — Edit sau,22:13, cùng bài7, Instructions gốc và ngày/giờ chưa sửa khi chụp. Hai nhãn và GMT+7 rõ.

![UI-03 — Edit sau,22:13, cùng bài7, Instructions gốc và ngày/giờ chưa sửa khi chụp. Hai nhãn và GMT+7 rõ.](after-edit-final.jpg)

Ảnh trước là JPEG gốc từ run-01, hash bảo toàn; ảnh sau chụp lại trên mã cuối đã gỡ log. Cặp cùng CSS1280×720 và JPEG1265×712. New form trống, Edit bài7 còn nguyên metadata tại lúc chụp; các draft chẩn đoán mới không xuất hiện trong form so sánh. Word chỉ crop phần Deadline, giữ ảnh gốc. [New lưu đúng](new-final-saved.jpg), [Edit/F5](edit-persisted.ax.txt). Không ghi đè kết quả run-01.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| New/Edit nhãn | Ngày/giờ có tên riêng | Deadline date/time, htmlFor/id đúng và helper GMT+7 qua aria-describedby. | Đạt |
| Keyboard | Tab phân biệt date/time | Cả New và Edit đi từ Instructions qua native date tới time. | Đạt |
| New / lưu | 18:25GMT+7 lưu đúng | Draft11/API và DB giữUTC11:25 ngày12/12/2026. | Đạt |
| Edit / F5 | Đổi trường khác, giữ thời điểm | Bài7 Instructions đổi, Deadline vẫn2026-12-11T10:11:27.123456Z; F5 đúng. | Đạt |
| Đối chiếu | Đủ API/DOM/DB | 19/19 gồm state/FormData chẩn đoán, nhãn, Tab, giờ đã lưu và source cuối. | Đạt |
| Mã cuối/build | Không còn log tạm | Service không diff; source/build trùng bản chỉ sửa nhãn, build exit0. | Đạt |

[API/DOM/DB19/19](api-browser-validation.json), [Browser nghiệm thu cuối](browser-final-results.json), [State và FormData thực](diagnostic-keyboard-console.json), [Diff chẩn đoán tạm đã gỡ](diagnostic-source.diff), [Runtime đầu run-02](runtime-before.json), [Build cuối](frontend-build.txt), [Báo cáo run-01 giữ nguyên](../run-01/report.md)

Kết quả run-01 không được sửa thành PASS; run-02 là kiểm lại thực tế sau khi sửa phương pháp nhập. Hai draftNULL do phép chẩn đoán được giữ có nhận diện, không biến thành dữ liệu người dùng. Không chạy lại full backend suite hoặc ghi số lịch sử là mới. Giữ dịch vụ và fixture để hồi quy04.04; chưa chốt cả task ở bước này.

## 6. Kết luận và tiếp tục

GATE-STAB-04-03, TC-STAB-UI-03 và AC-STAB-12 Đạt sau khi đủ Word và bàn giao; STAB-04 đạt3/4GATE. Tiếp theo STAB-04.04: hồi quy UI-01..03, validation/quyền/file và Deadline, test:documents cùng build. Giữ dữ liệu người dùng, báo cáo xử lý nền, không tự commit/push.
