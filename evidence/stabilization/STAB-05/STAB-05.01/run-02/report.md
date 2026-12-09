# STAB-05.01 — Menu Document đạt nghiệm thu

Codex, 08/12/2026 23:58 UTC+07:00. STAB-05.01, run-02. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

TC-STAB-UI-04, phần vị trí/container của AC-STAB-05. Người dùng trả lời “tôi đồng ý” cho mở lượt kiểm mới. Không miễn test, không đổi source/build/fixture; giữrun-01 chưa nghiệm thu và các bước sau chưa chạy.

## 2. Hiện trạng trước xử lý

Readiness23:40 GMT+7 xác nhận frontend200, backend/proxy401 khi chưa login, Docker5433 healthy, DBUTF8;5User/8Class/11Assignment/5Submission. Source và bundle index-D5aUYBGM.js trùngrun-01; lớp6/7/8 và Document8–18 còn nguyên. Phiênlocalhost TeacherA riêng với phiên127.0.0.1 của người dùng.

## 3. Các bước thực hiện

1. Lưu quyết định mởrun-02; xác minh source/build, dịch vụ và metadata fixture bằng kiểm chỉ đọc. Helper so thời gian create-response được sửa theo độ chính xác microsecond của PostgreSQL, không sửa ứng dụng.

2. Dùng download waiter đồng thời với click AX từ snapshot hiện tại. Bốn Download ởmany-top/many-bottom/768/1920 hoàn tất qua browser, lưu PDF thật và đối chiếu bytes/SHA-256 đúng bản gốc.

3. Kiểm Preview/Edit/Delete-Confirm tại bốn cấu hình còn thiếu:12/12 Đạt. Preview chỉ metadata mẫu; Edit và Confirm đều Cancel. Tổng16 mới cộng8 hợp lệ từrun-01 thành24/24.

4. Cuộn thật trên bảng1/2/nhiều dòng, gồm lên/xuống, tại1105×360:4/4 có scroll offset đổi, menu đóng và aria-expanded=false. Viewport thấp chủ ý tạo điều kiện cuộn cho bảng ít dòng.

5. Đối chiếu metadata sau kiểm bằng trước, giữ dịch vụ và dữ liệu. Không thay mã hoặc chạy lại bộ tự động khi hash không đổi; dẫn đúng log Documents9/9,frontend69/69 và build từrun-01.

## 4. Đối chiếu trước và sau

Trước — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:46:25 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:46:25 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-one-1105.jpg)

Sau — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:51:52 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh sau run-01; source/build bản sau không đổi.

![Sau — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:51:52 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh sau run-01; source/build bản sau không đổi.](../run-01/after-one-1105.jpg)

Trước — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:47:38 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:47:38 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-two-1105.jpg)

Sau — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:51:54 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh sau run-01; source/build bản sau không đổi.

![Sau — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:51:54 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh sau run-01; source/build bản sau không đổi.](../run-01/after-two-1105.jpg)

Trước — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:48:53 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:48:53 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-many-top-1105.jpg)

Sau — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; ảnh mới08/12/2026 23:43:11 GMT+7, cùng fixture/viewport.

![Sau — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; ảnh mới08/12/2026 23:43:11 GMT+7, cùng fixture/viewport.](after-many-top-1105.jpg)

Trước — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:48:06 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:48:06 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-many-bottom-1105.jpg)

Sau — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; ảnh mới08/12/2026 23:46:48 GMT+7, cùng fixture/viewport.

![Sau — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; ảnh mới08/12/2026 23:46:48 GMT+7, cùng fixture/viewport.](after-many-bottom-1105.jpg)

Trước — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:48:08 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:48:08 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-one-768.jpg)

Sau — TeacherA, Lớp6, Doc8, 1 dòng, 768×720;08/12/2026 23:55:16 GMT+7, scrollY56 và vị trí nút khớp ảnh trước.

![Sau — TeacherA, Lớp6, Doc8, 1 dòng, 768×720;08/12/2026 23:55:16 GMT+7, scrollY56 và vị trí nút khớp ảnh trước.](after-one-768-aligned.jpg)

Trước — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:48:11 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.

![Trước — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:48:11 GMT+7. Phóng vùng menu, giữ ảnh gốc. Ảnh trước sửa gốc run-01.](../run-01/before-many-1920.jpg)

Sau — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; ảnh mới08/12/2026 23:49:22 GMT+7, cùng fixture/viewport.

![Sau — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; ảnh mới08/12/2026 23:49:22 GMT+7, cùng fixture/viewport.](after-many-1920.jpg)

Ảnh trước sửa lấy nguyên gốc từrun-01, có timestamp và source rõ. Bốn ảnh sau chụp mới trên cùng role/fixture/viewport; hai cấu hình one/two1105 dùng lại ảnh saurun-01 vì source/build/metadata không đổi. Không tạo ảnh hồi tố. Log cuộn bổ sung lưu riêng cùng ảnh mở/đóng menu.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Hiển thị UI-04 | 6 cấu hình đủ mục, không clip | 6/6: bảng1/2/nhiều dòng, mép trên/dưới tại768/1105/1920. | Đạt |
| Chuột | 24 lựa chọn trên6 cấu hình | 16/16 mới +8/8 cùng source/build từrun-01; mỗi cấu hình đủ4 mục. | Đạt |
| Download | Nhận đúng tệp từ UI | 4 PDF mới,1458/1459byte, SHA-256 khớp;2 PDF cũ hợp lệ giữ lại. | Đạt |
| Cuộn | Không còn menu sai vị trí | 4/4:1/2/nhiều dòng, lên/xuống; offset đổi, menu0, expanded0. | Đạt |
| Dữ liệu | Cancel không đổi metadata | GET sau của lớp6/7/8 trùng trước; không xóa vĩnh viễn. | Đạt |
| Test/build | Đúng source/build | Dùng lại Documents9/9,FE69/69 và build vì hash khớp;9 là tập con. | Đạt |
| GATE05-01 | Đủ kiểm UI-04 và hồ sơ | Tất cả kiểm Đạt; giữrun-01 chưa nghiệm thu,run-02 là kết quả mới. | Đạt |

[Quyết định và phạm vi](resume-decision.json), [Runtime đầu lượt](runtime-before.json), [Kết quả browser24/24 và scroll4/4](browser-results.json), [Metadata sau kiểm](fixture-after.json), [Chứng minh dùng lại kết quả](reused-evidence.json), [Điều kiện sáu cặp ảnh](comparison-conditions.json), [Chẩn đoán công cụ/helper](tool-diagnostics.json), [Log Documents9/9](../run-01/document-tests.txt), [Log frontend69/69](../run-01/frontend-tests.txt), [Log build](../run-01/frontend-build.txt)

Không nghiệm thu Preview nội dung thật, không xóa vĩnh viễn. Keyboard/Student/empty05.02 chưa chạy nên AC-STAB-05 chưa chốt. Run-01 giữ trạng thái cũ. Không sửa/chạy lại backend fullsuite; không commit/push hoặc tác động phiên/dữ liệu người dùng. Ảnh cuộn trước–sau trong thư mục là trạng thái trước–sau thao tác trên mã cuối, không gắn nhãn trước sửa.

## 6. Kết luận và tiếp tục

GATE-STAB-05-01 Đạt; sau kiểm Word/bàn giao, STAB-05 đạt1/4GATE, tổng22/59 kiểm gồm tài liệu/setup và6/20AC Đạt. Tiếp theo05.02 keyboard/Escape/focus, Student/Teacher và bảng trống. Giữ fixture6/7/8,Document8–18 và dịch vụ; QA viewport đã reset, phiên127.0.0.1 không đổi. STAB-03/04/05 còn local.
