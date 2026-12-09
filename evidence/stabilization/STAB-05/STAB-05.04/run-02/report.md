# STAB-05.04 — Hoàn tất phép xóa cuối

Codex, 09/12/2026 10:55 UTC+07:00. STAB-05.04, run-02. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-05-04, UI-04..06 và TC-FE-DOC-01-01..04. Run-02 hoàn tất phép Teacher xóa tài liệu QA đã tạo trong run-01; các kiểm đã đạt được dùng lại sau đối chiếu hash. Không sửa mã ứng dụng, API, schema hoặc dependency. Không commit/push.

## 2. Hiện trạng trước xử lý

Người dùng trả lời “tôi cho phép” cho duy nhất Doc20, “STAB05 Regression Edited Temporary Document”, lớp9. Trước xóa, xác minh DTO, file1516 byte/hash và source/assets khớp run-01. Lưu fingerprint của11 bảng trừ đúngDoc20 và toàn25 file. Hộp Confirm đang chọn đúng tài liệu trên QA localhost.

## 3. Các bước thực hiện

1. Lập run-02, giữ nguyên run-01 và ghi xác nhận của người dùng. Đối chiếu source, build, tài liệu đích và file; lưu hiện trạng DB/file-store trước thao tác.

2. Trên UI lớp9, lưu ảnh trước, bấm Delete trong hộp Confirm cho đúng tài liệu. Trang hiện thông báo thành công và Empty. Tải lại trang vẫn Empty, không còn Document options hoặc dialog.

3. Chỉ đọc API/DB/file-store để kiểm sau: Doc20 không còn, Teacher/Student tải trả404, đúng một file đích bị xóa. Fingerprint mọi bản ghi khác trong11 bảng và byte/hash của24 file còn lại trùng trước. Cả6/6 nhóm kiểm đạt.

4. Dùng lại menu24/24,6 bố cục,scroll4/4,keyboard2 vai trò,upload/sửa/quyền/Empty và UI06 từ bằng chứng09/12 cùng source/assets. Documents9/9,frontend69/69 vàbuild là kết quả được dùng lại, không nói chạy mới ở run-02.

5. Đóng tab QA đã hoàn tất, giữ tab127.0.0.1 và dịch vụ của người dùng. Báo cáo xử lý bằng container headless, kiểm từng trang. Ghi riêng phản hồi500 khi gửi sai Content-Type từ run-01; chưa sửa backend.

## 4. Đối chiếu trước và sau

Trước — Confirm cho tài liệu QA20, tên và file hiển thị phía dưới; chưa bấm Delete.

![Trước — Confirm cho tài liệu QA20, tên và file hiển thị phía dưới; chưa bấm Delete.](before-delete.jpg)

Sau — tài liệu biến mất, hiện Empty và “Document deleted successfully.”

![Sau — tài liệu biến mất, hiện Empty và “Document deleted successfully.”](after-delete.jpg)

Sau tải lại — lớp9 vẫn Empty, không có menu hoặc tài liệu mồ côi.

![Sau tải lại — lớp9 vẫn Empty, không có menu hoặc tài liệu mồ côi.](after-delete-reload.jpg)

Ảnh trước/sau mới chụp cùng tab, lớp và viewport mặc định. Run-01 được giữ nguyên; các kết quả dùng lại có hash kiểm chứng trong reuse-proof.json.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Menu UI-04 | Không clip, đúng mục | Dùng lại24/24 thao tác,6/6 bố cục,4/4 cuộn, cùng mã | Đạt |
| Keyboard UI-05 | Đúng quyền và focus | Dùng lạiTeacher/Student,Arrow/Enter/Escape vàEmpty cùng mã | Đạt |
| Tên lớp UI-06 | 150 ký tự,2 vai trò×3 cỡ | Dùng lại12 list+12 Enter/detail,source/assets khớp | Đạt |
| FE-DOC01-01..04 | Upload/validation/sửa/file/Empty | Run-01 đạt;9Documents/69frontend/build cùng mã | Đạt |
| Quyền API | 403 đúng quyền | Run-01:10/10 nhóm, Student không sửa/xóa, ngoài lớp không truy cập | Đạt |
| Xóa qua UI | Chỉ xóa đúngQA20 | Đã bấm Delete sau xác nhận; Empty sau tải lại; không còn menu | Đạt |
| DB/file sau xóa | Giữ mọi dữ liệu khác | 6/6 nhóm;11 bảng ngoàiDoc20 giữ nguyên,24 file còn lại khớp; tảiDoc20 trả404 | Đạt |

[Xác nhận và phạm vi xóa](authorization.json), [Hiện trạng trước](before.json), [Thao tác browser](browser-delete.json), [Kiểm sau6/6](after.json), [Bằng chứng dùng lại](reuse-proof.json), [Run-01 và phát hiện500](../run-01/report.md)

Preview chỉ kiểm modal metadata hiện có. Không chạy lại full suite backend. Phản hồi500 với request sai Content-Type là phát hiện thêm đã lưu ở run-01 và chưa sửa; không làm thay đổi kết quả của request đúng multipart.

## 6. Kết luận và tiếp tục

STAB-05.04 đạt hồi quy trong phạm vi. Sau khi đủ bàn giao, STAB-05 đạt4/4 GATE và AC-STAB-05/06 được chốt; tổng25/59 phép kiểm gồm setup/tài liệu,8/20AC sản phẩm. Bước tiếp theo là STAB-06.01 đối chiếu API và thiết kế metadata Publish/danh sách toàn cục; chưa tự triển khai hợp đồng dùng chung chưa chốt.
