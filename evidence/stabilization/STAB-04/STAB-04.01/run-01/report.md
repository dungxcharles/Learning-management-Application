# STAB-04.01 — Nhãn và nút Create Class

Codex, 08/12/2026 21:27 UTC+07:00. STAB-04.01, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-04-01, TC-STAB-UI-01, AC-STAB-03; kiểm thêm validation trống theo TC-FE-CLS-01-01. Chỉ đổi ba tham chiếu STRINGS trong ClassListPage.jsx. Môi trường UTF-8: frontend15174, backend18080, Docker5433, DB learnclass_stab02_20261207. TeacherA/id1, origin localhost riêng, không đổi phiên127.0.0.1 của người dùng.

## 2. Hiện trạng trước xử lý

Ảnh và DOM trước sửa lúc21:22 ngày08/12/2026 tại1280×720: heading có chữ, Class Name chỉ hiện dấu*, Description trống và nút submit không tên. Hai htmlFor đúng nhưng tham chiếu nameLabel/descLabel và common.create không tồn tại. Ban đầu3Class/5User/6Assignment/5Submission; dữ liệu người dùng đang thử được giữ.

## 3. Các bước thực hiện

1. Đọc quy tắc, plan/test, diff và hồ sơ STAB-03. Xác minh các dịch vụ hiện có; chụp ảnh và lưu DOM trước sửa trên browser trong chat.

2. Dùng các khóa có sẵn classNameLabel, descriptionLabel và createClassBtn; giữ htmlFor/id, service, validation, API và quyền.

3. Nạp lại form, kiểm DOM/accessibility và Tab qua tên, mô tả, Cancel, Create Class; Enter với tên trống hiện lỗi. Nhập dữ liệu và Enter tạo một lớp STAB04 Form Labels/id4, codeJ7231D; F5 còn lớp.

4. Đối chiếu API/DB8/8, frontend64/64, build và diff; tạo Word và render nền bằng container không mạng. Lệnh lưu snapshot đầu có một lỗi đường dẫn do cwd frontend; đã sửa trước đối chiếu, không phải lỗi ứng dụng hoặc lượt test thất bại.

## 4. Đối chiếu trước và sau

B03 / UI-01 — Trước sửa,21:22, TeacherA, form trống,1280×720, browser trong chat. Nhãn và nút thiếu chữ.

![B03 / UI-01 — Trước sửa,21:22, TeacherA, form trống,1280×720, browser trong chat. Nhãn và nút thiếu chữ.](before-create-class.jpg)

B03 / UI-01 — Sau sửa,21:23, cùng TeacherA, form trống và1280×720. Nhãn/nút đọc được; chỉ crop hiển thị trong Word, giữ JPEG gốc.

![B03 / UI-01 — Sau sửa,21:23, cùng TeacherA, form trống và1280×720. Nhãn/nút đọc được; chỉ crop hiển thị trong Word, giữ JPEG gốc.](after-create-class.jpg)

Cặp ảnh cùng browser/tab/origin, TeacherA và viewport1280×720; chụp trước khi tạo lớp nên cùng dữ liệu nền. Chỉ ba tham chiếu chữ thay đổi; JPEG gốc giữ nguyên. [DOM trước](before.dom.txt), [DOM sau](after.dom.txt), [thành công](created.jpg), [validation](empty-name.jpg), [F5](persisted.ax.txt).

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| UI-01 / nhãn | Heading, label, nút có tên | Create Class, Class Name*, Description; htmlFor trỏ đúng INPUT/TEXTAREA. | Đạt |
| UI-01 / Tab | Thứ tự và Enter đúng | Tên→mô tả→Cancel→Create Class, Enter submit thật. | Đạt |
| Validation | Tên trống không tạo lớp | Class name is required. hiện dưới ô tên. | Đạt |
| API/DB | Một lớp mới, dữ liệu đúng | Lớp4 Teacher1/code6ký tự, metadata đúng;3lớp cũ giữ nguyên.8/8đối chiếu. | Đạt |
| F5 | Lớp đã lưu còn tồn tại | STAB04 Form Labels vẫn hiện sau reload; API200. | Đạt |
| FE và build | Không fail/skipped | 64/64 test,0skipped; Vite build exit0. | Đạt |

[Đối chiếu API và browser8/8](api-browser-validation.json), [Thao tác và focus browser](browser-results.json), [Frontend64/64](frontend-tests.txt), [Build](frontend-build.txt), [Runtime trước](runtime-before.json), [Diff ba dòng](source.diff)

Không sửa backend, không chạy lại full backend suite. Build có cảnh báo chunk>500kB nhưng exit0. Chưa kiểm các bước Document/Deadline; STAB-04 chưa hoàn tất toàn task. Giữ lớp fixture4 và các dịch vụ để kiểm tiếp.

## 6. Kết luận và tiếp tục

GATE-STAB-04-01 và TC-STAB-UI-01 Đạt, AC-STAB-03 Đạt. Task STAB-04 đạt1/4GATE sau khi Word được kiểm đủ từng trang và bàn giao. Tiếp theo STAB-04.02: nhãn Upload/Edit Document, dùng fixture4. STAB-02 đã push; STAB-03 và04 còn local, không tự commit/push.
