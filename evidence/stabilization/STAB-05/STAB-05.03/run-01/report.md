# STAB-05.03 — Tên lớp dài hiển thị đầy đủ

Codex, 09/12/2026 10:16 UTC+07:00. STAB-05.03, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

TC-STAB-UI-06,AC-STAB-06. Chỉ đổi ClassListPage,ClassDetailPage vàCSS riêng classNames.css. Tên hiển thị đầy đủ bằng xuống dòng,không cần mở công cụ xem tên rút gọn. Service,backend,validation vàCSS chung không đổi.

## 2. Hiện trạng trước xử lý

Lớp9 có khoảng trắng,lớp10 là chuỗi liền,mỗi tên đúng150ký tự;Teacher1/Student4. Ảnh trước thực tế cho thấy desktop bịellipsis,768 tràn khỏi thẻ;tiêu đề chuỗi liền tràn ngang. Sau gián đoạn đã khởi động đúngDB/volume/file-store cũ,cổng15174/18080/5433;không tạoDB/schema mới.

## 3. Các bước thực hiện

1. Thu ảnh/geometry trước trên hai vai trò và ba kích thước;giữ snapshot mã và dữ liệu đầu vào. Thêm hai lớpQA riêng vàmembershipStudent4,các lớp người dùng được giữ nguyên.

2. Cho tên trong thẻ xuống dòng với overflow-wrap:anywhere,giữ khoảng cách vớiEnter/mã lớp. Thêm class riêng cho tiêu đề trang lớp để tên liền cũng xuống dòng;không sửa component PageHeader dùng chung.

3. Kiểm hai loại tên,hai vai trò,ba cỡ:12 danh sách và12 Enter/tiêu đề Đạt. Sau khởi động lại,xác nhận lại18 nhóm vàchụp mới qua screenshotAPI sauDOM/network ổn định;giữ nhưng loại các frame sau bị chậm khỏi đối chiếu.

4. Đối chiếu tên lưu vẫn150ký tự;hai độ dài không hợp lệ2/151 trả400 cùngfieldErrors như trước. Chạy lạiDocuments9/9,frontend69/69 gồm9Documents vàbuild;không thêm dependency.

## 4. Đối chiếu trước và sau

Trước — Teacher, danh sách lớp9/10, 768×720; 09/12 00:24:54 GMT+7.

![Trước — Teacher, danh sách lớp9/10, 768×720; 09/12 00:24:54 GMT+7.](before-teacher-list-768.jpg)

Sau — Teacher, danh sách lớp9/10, 768×720; 09/12 10:09:03 GMT+7.

![Sau — Teacher, danh sách lớp9/10, 768×720; 09/12 10:09:03 GMT+7.](after-confirmed-resume-teacher-list-768.jpg)

Trước — Teacher, tiêu đề lớp10, 768×720; 09/12 00:24:56 GMT+7.

![Trước — Teacher, tiêu đề lớp10, 768×720; 09/12 00:24:56 GMT+7.](before-teacher-detail-768.jpg)

Sau — Teacher, tiêu đề lớp10, 768×720; 09/12 10:09:07 GMT+7.

![Sau — Teacher, tiêu đề lớp10, 768×720; 09/12 10:09:07 GMT+7.](after-confirmed-resume-teacher-detail-unbroken-768.jpg)

Trước — Teacher, danh sách lớp9/10, 1105×720; 09/12 00:26:25 GMT+7.

![Trước — Teacher, danh sách lớp9/10, 1105×720; 09/12 00:26:25 GMT+7.](before-teacher-list-1105.jpg)

Sau — Teacher, danh sách lớp9/10, 1105×720; 09/12 10:09:09 GMT+7.

![Sau — Teacher, danh sách lớp9/10, 1105×720; 09/12 10:09:09 GMT+7.](after-confirmed-resume-teacher-list-1105.jpg)

Trước — Teacher, tiêu đề lớp10, 1105×720; 09/12 00:26:27 GMT+7.

![Trước — Teacher, tiêu đề lớp10, 1105×720; 09/12 00:26:27 GMT+7.](before-teacher-detail-1105.jpg)

Sau — Teacher, tiêu đề lớp10, 1105×720; 09/12 10:09:14 GMT+7.

![Sau — Teacher, tiêu đề lớp10, 1105×720; 09/12 10:09:14 GMT+7.](after-confirmed-resume-teacher-detail-unbroken-1105.jpg)

Trước — Teacher, danh sách lớp9/10, 1920×720; 09/12 00:26:28 GMT+7.

![Trước — Teacher, danh sách lớp9/10, 1920×720; 09/12 00:26:28 GMT+7.](before-teacher-list-1920.jpg)

Sau — Teacher, danh sách lớp9/10, 1920×720; 09/12 10:09:15 GMT+7.

![Sau — Teacher, danh sách lớp9/10, 1920×720; 09/12 10:09:15 GMT+7.](after-confirmed-resume-teacher-list-1920.jpg)

Trước — Teacher, tiêu đề lớp10, 1920×720; 09/12 00:26:30 GMT+7.

![Trước — Teacher, tiêu đề lớp10, 1920×720; 09/12 00:26:30 GMT+7.](before-teacher-detail-1920.jpg)

Sau — Teacher, tiêu đề lớp10, 1920×720; 09/12 10:09:19 GMT+7.

![Sau — Teacher, tiêu đề lớp10, 1920×720; 09/12 10:09:19 GMT+7.](after-confirmed-resume-teacher-detail-unbroken-1920.jpg)

Trước — Student, danh sách lớp9/10, 768×720; 09/12 00:26:41 GMT+7.

![Trước — Student, danh sách lớp9/10, 768×720; 09/12 00:26:41 GMT+7.](before-student-list-768.jpg)

Sau — Student, danh sách lớp9/10, 768×720; 09/12 10:09:45 GMT+7.

![Sau — Student, danh sách lớp9/10, 768×720; 09/12 10:09:45 GMT+7.](after-confirmed-resume-student-list-768.jpg)

Trước — Student, tiêu đề lớp10, 768×720; 09/12 00:26:43 GMT+7.

![Trước — Student, tiêu đề lớp10, 768×720; 09/12 00:26:43 GMT+7.](before-student-detail-768.jpg)

Sau — Student, tiêu đề lớp10, 768×720; 09/12 10:09:47 GMT+7.

![Sau — Student, tiêu đề lớp10, 768×720; 09/12 10:09:47 GMT+7.](after-confirmed-resume-student-detail-unbroken-768.jpg)

Trước — Student, danh sách lớp9/10, 1105×720; 09/12 00:26:44 GMT+7.

![Trước — Student, danh sách lớp9/10, 1105×720; 09/12 00:26:44 GMT+7.](before-student-list-1105.jpg)

Sau — Student, danh sách lớp9/10, 1105×720; 09/12 10:09:47 GMT+7.

![Sau — Student, danh sách lớp9/10, 1105×720; 09/12 10:09:47 GMT+7.](after-confirmed-resume-student-list-1105.jpg)

Trước — Student, tiêu đề lớp10, 1105×720; 09/12 00:26:46 GMT+7.

![Trước — Student, tiêu đề lớp10, 1105×720; 09/12 00:26:46 GMT+7.](before-student-detail-1105.jpg)

Sau — Student, tiêu đề lớp10, 1105×720; 09/12 10:09:49 GMT+7.

![Sau — Student, tiêu đề lớp10, 1105×720; 09/12 10:09:49 GMT+7.](after-confirmed-resume-student-detail-unbroken-1105.jpg)

Trước — Student, danh sách lớp9/10, 1920×720; 09/12 00:26:47 GMT+7.

![Trước — Student, danh sách lớp9/10, 1920×720; 09/12 00:26:47 GMT+7.](before-student-list-1920.jpg)

Sau — Student, danh sách lớp9/10, 1920×720; 09/12 10:09:50 GMT+7.

![Sau — Student, danh sách lớp9/10, 1920×720; 09/12 10:09:50 GMT+7.](after-confirmed-resume-student-list-1920.jpg)

Trước — Student, tiêu đề lớp10, 1920×720; 09/12 00:26:49 GMT+7.

![Trước — Student, tiêu đề lớp10, 1920×720; 09/12 00:26:49 GMT+7.](before-student-detail-1920.jpg)

Sau — Student, tiêu đề lớp10, 1920×720; 09/12 10:09:52 GMT+7.

![Sau — Student, tiêu đề lớp10, 1920×720; 09/12 10:09:52 GMT+7.](after-confirmed-resume-student-detail-unbroken-1920.jpg)

12 cặp ảnh cùngvai trò,fixture vàCSSviewport;ảnh trước giữ nguyên từ lúc chưa sửa,ảnh sau xác nhận mới sau phục hồi môi trường. Pixel vùng chụp có khác biệt nhỏ theo scrollbar/cơ chế chụp;không chỉnh sửa ảnh gốc. Phần header dùng lớp10 để thể hiện trường hợp chuỗi liền;log cócảhai tên.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Danh sách lớp | Tên150 ký tự đầy đủ,không che thao tác | 12/12 biến thể Đạt;Teacher thấyCode/Enter,Student thấyEnter;tên khôngellipsis hoặc tràn. | Đạt |
| Enter vàtiêu đề | Vào đúnglớp,không tràn header | 12/12 lần bànphím Enter đúngID9/10;heading đúngtên150ký tự vàkhông chồng action. | Đạt |
| Dữliệu/validation | Giữ tên vàquy tắc3–150 | Tên hai lớp giữnguyên;2/151 ký tự trả400 vàfieldErrors trùngtrước. | Đạt |
| Tự động/build | Không hồi quy hoặc thêm phụ thuộc | Documents9/9;frontend69/69 gồm9Documents;buildJS index-DL83YDnY.js Đạt,có cảnhbáo chunk>500kB. | Đạt |
| GATE05-03 | ĐủUI-06 vàảnh/log/bàn giao | 18/18 nhóm chứa24 biến thể;24 ảnh trong12 cặp đãxácnhận nguồn.05.04 hồi quy cònchờ. | Đạt |

[Kết quả browser vàảnh xác nhận](confirmed-resume-captures.json), [Dữliệu/validation sau kiểm](api-after.json), [Nguồn vàassetbuild](build-assets.json), [Diff riêng bước03](step-source.diff), [Log69kiểm frontend](resume-20261209-frontend-tests.txt), [Log9kiểm Documents](resume-20261209-document-tests.txt), [Logbuild](resume-20261209-frontend-build.txt), [Ràảnh vàphục hồi môi trường](capture-review.json)

Không sửa API/schema/backend hoặc validation,chưa chạy backend fullsuite. Các frame chậm/sai kích thước được giữ riêng,không dùng đểchốt ảnh. Mã/bundle vàảnh được hash;Word render nền khôngmạng,không mởWord/desktop. AC05/06 chờhồi quy05.04 trướcchốt;không commit/push.

## 6. Kết luận và tiếp tục

Sau kiểm Word/bàn giao,GATE-STAB-05-03 Đạt,STAB-05 đạt3/4GATE;tổng24/59kiểm gồm tài liệu/setup,6/20AC đãchốt. Tiếp theo05.04 hồi quy Document/menu/tên lớp trên mã cuối. Giữ lớp9/10,membershipStudent4,dịch vụ vàdữliệu người dùng;QA localhost đangStudent4,viewport đãreset.
