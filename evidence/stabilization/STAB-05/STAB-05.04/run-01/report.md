# STAB-05.04 — Hồi quy Document, chờ phép xóa cuối

Codex, 09/12/2026 10:46 UTC+07:00. STAB-05.04, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

UI-04..06, TC-FE-DOC-01-01..04 và GATE-STAB-05-04. Lượt này không sửa mã ứng dụng. Dùng Teacher1, Student4 và Teacher2 ngoài lớp; chỉ tạo một PDF QA trong lớp 9. Giữ dữ liệu người dùng, lớp5/6/7/8/10 và mọi tài liệu có trước. Không commit/push.

## 2. Hiện trạng trước xử lý

Runtime15174/18080/5433 và DB learnclass_stab02_20261207 đã sẵn sàng. Lớp5 trống; lớp 6/7/8 có1/2/8 tài liệu. Source và toàn bộ asset build khớp05.03: JS index-DL83YDnY và CSS index-MHvOyhEy. FileDoc8 cũ tải200, hash khớp trước khi kiểm.

## 3. Các bước thực hiện

1. Chụp trạng thái trước upload và Empty của Student. Chọn .exe/11 MB để quan sát validation; tải PDF riêng 1516 byte qua UI, sau đó lặp .exe/11 MB đúng thứ tự testcase. API xác nhận chỉ có một bản ghi mới, Doc 20.

2. Teacher chỉ sửa Title, không thay file. Tải lại trang rồi tải PDF bằng Teacher và Student; cả hai file khớp từng byte với file đã upload. Student không có Upload/Edit/Delete.

3. Kiểm mới đủ6 bố cục menu tại 768/1105/1920, bảng 1/2/8 tài liệu, hai mép viewport; 24/24 lựa chọn mở đúng và 4/4 trường hợp cuộn đóng menu. Edit/Delete trên tài liệu cũ chỉ mở rồi Cancel.

4. Kiểm Tab/Enter/Arrow/Escape cho cả hai vai trò. Focus quay về đúng nút; Teacher có 4 mục, Student có2. Teacher/Student thấy Empty đúng, không có menu mồ côi. Dùng lại UI06 và test/build mới sáng09/12 sau khi chứng minh tất cả source/asset không đổi.

5. Kiểm API đúng multipart: Student PUT/DELETE 403, Teacher ngoài lớp list/download403; metadata6 lớp và11 file cũ giữ nguyên. Request QA ban đầu gửi sai Content-Type nhận 500; đã giữ chẩn đoán và ghi phát hiện riêng, không tính 500 là PASS quyền.

6. Mở Confirm cho đúngDoc 20 và dừng trước nút Delete. Đây là tài liệu QA mới duy nhất, không có khôi phục qua sản phẩm; cần người dùng xác nhận tại thao tác. Không xóa bằng API để thay thế.

## 4. Đối chiếu trước và sau

Trước hồi quy — Teacher, lớp QA9 trống; chưa có tài liệu mới.

![Trước hồi quy — Teacher, lớp QA9 trống; chưa có tài liệu mới.](teacher-before-upload.jpg)

Sau upload — chỉ PDF hợp lệ xuất hiện trong lớp QA9.

![Sau upload — chỉ PDF hợp lệ xuất hiện trong lớp QA9.](teacher-valid-upload.jpg)

Sau sửa Title và tải lại — tên mới được lưu, tên file vẫn giữ nguyên.

![Sau sửa Title và tải lại — tên mới được lưu, tên file vẫn giữ nguyên.](teacher-edited-after-reload.jpg)

Student — chỉ có Download và Preview, không có Upload/Edit/Delete.

![Student — chỉ có Download và Preview, không có Upload/Edit/Delete.](student-new-document-menu.jpg)

Sau PDF hợp lệ, chọn .exe — báo lỗi định dạng, không tạo thêm bản ghi.

![Sau PDF hợp lệ, chọn .exe — báo lỗi định dạng, không tạo thêm bản ghi.](teacher-invalid-extension-after-valid.jpg)

Chọn file11 MB — báo vượt10 MB, không tạo thêm bản ghi.

![Chọn file11 MB — báo vượt10 MB, không tạo thêm bản ghi.](teacher-invalid-size-after-valid.jpg)

1105×720, bảng một tài liệu — đủ bốn mục và không bị bảng cắt.

![1105×720, bảng một tài liệu — đủ bốn mục và không bị bảng cắt.](one-1105-menu.jpg)

1105×720, bảng hai tài liệu — menu vẫn đầy đủ.

![1105×720, bảng hai tài liệu — menu vẫn đầy đủ.](two-1105-menu.jpg)

1105×480, sau cuộn, nút gần mép trên — menu nằm trong viewport.

![1105×480, sau cuộn, nút gần mép trên — menu nằm trong viewport.](many-top-1105-menu.jpg)

1105×480, nút gần mép dưới — menu mở lên trên và không bị cắt.

![1105×480, nút gần mép dưới — menu mở lên trên và không bị cắt.](many-bottom-1105-menu.jpg)

768×720 — menu một tài liệu nằm trong viewport.

![768×720 — menu một tài liệu nằm trong viewport.](one-768-menu.jpg)

1920×720 — menu cuối bảng nhiều tài liệu vẫn đầy đủ.

![1920×720 — menu cuối bảng nhiều tài liệu vẫn đầy đủ.](many-1920-menu.jpg)

Chưa xóa — hộp Confirm đang mở cho tài liệu QA 20, “STAB05 Regression Edited Temporary Document”, lớp 9.

![Chưa xóa — hộp Confirm đang mở cho tài liệu QA 20, “STAB05 Regression Edited Temporary Document”, lớp 9.](teacher-delete-confirm-pending.jpg)

Lượt hồi quy không sửa mã. Ảnh trước/sau ghi thao tác trên PDF QA 20; giữ ảnh gốc, Word chỉ cắt hiển thị. Test/build và tên lớp từ05.03 có hash chứng minh trong reuse-proof.json.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| UI-04 | Không clip, đúng mục | 6/6 bố cục,24/24 lựa chọn,4/4 cuộn; Delete mở rồi Cancel | Đạt |
| UI-05 | Keyboard/quyền/Empty | 2/2 vai trò; Arrow vòng đúng, Escape trả focus; Empty không menu | Đạt |
| UI-06 | Tên150 ký tự,2 vai trò×3 cỡ | Dùng lại 12 list+12 Enter/detail trên source/build khớp; 18 nhóm ảnh mới | Đạt |
| FE-DOC01-01 | PDF được nhận; .exe/11 MB bị chặn | Doc 20 là bản ghi mới duy nhất; đúng lỗi tiếng Anh | Đạt |
| FE-DOC01-02/03/04 | Đúng quyền, giữ file, Empty | Title sau reload đúng;2 file tải xuống khớp 1516 byte; Empty đúng | Đạt |
| API/dữ liệu | Chặn trái quyền, giữ dữ liệu | 10/10 nhóm; Student PUT/DELETE 403, ngoài lớp 403;11 file cũ giữ hash | Đạt |
| Test/build | Documents và build thành công | Dùng lại Documents9/9, frontend69/69, build 09/12; source/assets khớp | Đạt |
| Xóa cuối | Teacher xóa đúngDoc 20 | Chưa bấm Delete; chờ xác nhận tại thao tác | Chưa chạy |
| Phát hiện thêm | Ghi đúng lỗi quan sát được | PUT sai Content-Type trả 500; request đúng multipart bị chặn 403. Chưa sửa backend | Ghi nhận |

[Kết quả browser gốc](browser-results.json), [API/dữ liệu gốc](api-regression.json), [Chẩn đoán request sai Content-Type](api-harness-diagnostic.json), [Bằng chứng dùng lại đúng nguồn/build](reuse-proof.json), [Test Documents9/9 cùng mã](../../STAB-05.03/run-01/resume-20261209-document-tests.txt), [Frontend69/69 cùng mã](../../STAB-05.03/run-01/resume-20261209-frontend-tests.txt), [Build cùng mã](../../STAB-05.03/run-01/resume-20261209-frontend-build.txt)

Teacher xóa thành công chưa được kiểm; GATE05-04 và AC05/06 chưa chốt. Preview chỉ kiểm modal metadata. Chưa chạy lại full suite backend. API sai Content-Type trả 500 được ghi riêng và chưa sửa; phép kiểm quyền đúng multipart đã đạt.

## 6. Kết luận và tiếp tục

STAB-05 vẫn đạt 3/4 GATE; tổng 24/59 phép kiểm đã chốt, 6/20 AC. Chờ xác nhận xóa vĩnh viễn đúng tài liệu QA 20 trong lớp 9. Sau xác nhận, kiểm lại đối tượng, xóa rồi xác minh dữ liệu/file và lập lượt bằng chứng tiếp theo. Chưa chuyển STAB-06.
