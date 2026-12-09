# STAB-04.02 — Nhãn Upload và Edit Document

Codex, 08/12/2026 21:35 UTC+07:00. STAB-04.02, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-04-02, TC-STAB-UI-02, AC-STAB-04. Chỉ đổi ba tham chiếu STRINGS tại DocumentsTab; giữ file, validation, service/API và quyền. Dùng môi trường15174/18080/Docker5433 đã xác minh ở04.01, DBUTF8 learnclass_stab02_20261207. TeacherA/id1, lớp4; QA localhost riêng.

## 2. Hiện trạng trước xử lý

Upload thiếu heading và cả hai form thiếu Title/Description. Chuẩn bị document4 qua API với PDF tổng hợp, titleSTAB04 Edit Fixture, descriptionOriginal metadata before label fix.; download1428byte/hash lưu trước sửa. Hai ảnh trước1280×720 lúc21:31 cùng TeacherA/lớp4/document4; chưa upload tài liệu người dùng.

## 3. Các bước thực hiện

1. Đọc plan/test và source; chuẩn bị một document fixture4 để chụp Edit trước sửa. Lưu API/bytes gốc và ảnh/DOM cả Upload và Edit.

2. Dùng uploadBtn/editDocBtn cho heading, docTitleLabel và descriptionLabel cho nhãn; giữ htmlFor/id, nút và xử lý lưu hiện hành.

3. Kiểm nhãn/accessible name và Tab. Upload thêm PDF qua file chooser thật; sửa title/description của document4 không chọn file mới, lưu thành công và F5 giữ cả hai tài liệu.

4. Download qua API thật, đối chiếu toàn bytes với bản trước. Chạy test:documents4/4 và build; tạo báo cáo, render Word nền không mạng rồi xem từng trang.

## 4. Đối chiếu trước và sau

B04 / UI-02 — Trước Upload,21:31, TeacherA/lớp4, form trống,1280×720. Thiếu heading và hai nhãn.

![B04 / UI-02 — Trước Upload,21:31, TeacherA/lớp4, form trống,1280×720. Thiếu heading và hai nhãn.](before-upload.jpg)

B04 / UI-02 — Sau Upload,21:33, cùng vai trò/dữ liệu/viewport. Heading và nhãn đã rõ.

![B04 / UI-02 — Sau Upload,21:33, cùng vai trò/dữ liệu/viewport. Heading và nhãn đã rõ.](after-upload.jpg)

B04 / UI-02 — Trước Edit,21:31, document4 còn metadata gốc,1280×720. Title/Description không có chữ.

![B04 / UI-02 — Trước Edit,21:31, document4 còn metadata gốc,1280×720. Title/Description không có chữ.](before-edit.jpg)

B04 / UI-02 — Sau Edit,21:33, cùng document4/metadata và viewport. Nhãn hiện đủ; chưa đổi dữ liệu khi chụp.

![B04 / UI-02 — Sau Edit,21:33, cùng document4/metadata và viewport. Nhãn hiện đủ; chưa đổi dữ liệu khi chụp.](after-edit.jpg)

Bốn JPEG gốc giữ nguyên; Word chỉ crop hiển thị. Ảnh Upload đầu tiên sau sửa có kích thước tự nhiên khác do cửa sổ thay đổi; giữ riêng after-upload-natural-size.jpg và không dùng cho cặp đối chiếu. Đã cố định1280×720 và chụp lại trước khi upload/sửa metadata. [Thành công upload](upload-success.jpg), [sửa](edit-success.jpg), [F5](persisted-final.ax.txt).

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| UI-02 / Upload | Heading, nhãn và nút rõ | Upload Document, Title*, Description, Attach, Cancel, Upload Document; đúng input. | Đạt |
| UI-02 / Edit | Đủ tên truy cập | Edit Document, Title*, Description, Replace file, Save; đúng control. | Đạt |
| Keyboard | Tab đúng control | Title→Description; Description→Attach. | Đạt |
| Upload và F5 | PDF lên danh sách thật | STAB04 Upload Check xuất hiện, F5 còn dữ liệu. | Đạt |
| Edit / bytes | Metadata đổi, file giữ nguyên | Document4 cập nhật đúng; download1428byte trùng hoàn toàn bản trước. API/browser17/17. | Đạt |
| Test và build | Không fail/skipped | test:documents4/4; build exit0. | Đạt |

[API/browser17/17 và bytes/hash](api-browser-validation.json), [Fixture và download trước](fixture-prepare.json), [DOM/focus và viewport](browser-results.json), [Documents4/4](document-tests.txt), [Build](frontend-build.txt), [Diff ba dòng](source.diff)

Không sửa backend/service/AttachButton và không chạy full backend suite. Không nghiệm thu menu Actions trong bước này; phần đó thuộc STAB-05. Cảnh báo chunk>500kB là advisory. Giữ document4 và tài liệu upload trong lớp fixture4 để hồi quy.

## 6. Kết luận và tiếp tục

GATE-STAB-04-02 / TC-STAB-UI-02 và AC-STAB-04 Đạt khi đủ kiểm Word và bàn giao. STAB-04 đạt2/4GATE. Tiếp theo STAB-04.03: nhãn ngày/giờ Deadline và giữ nguyên thời điểm qua round-trip. Dịch vụ và dữ liệu người dùng giữ nguyên; không mở Word/desktop hoặc tự commit/push.
