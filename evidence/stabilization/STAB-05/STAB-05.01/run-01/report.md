# STAB-05.01 — Menu Document chưa nghiệm thu

Codex, 08/12/2026 23:32 UTC+07:00. STAB-05.01, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

TC-STAB-UI-04, AC-STAB-05. Chỉ sửa container/vị trí DocumentRowMenu và thêm helper/test; không đổi quyền, service, backend hoặc dependency. Các bước 05.02–05.04 và AC-STAB-06 chưa triển khai trong lượt này.

## 2. Hiện trạng trước xử lý

Runtime 22:43 GMT+7: frontend15174 HTTP200, backend18080/proxy401 khi chưa đăng nhập, PostgreSQL Docker5433 healthy, DB thử UTF-8. TeacherA dùng localhost riêng; giữ phiên127.0.0.1 và dữ liệu người dùng. Tạo lớp6/7/8 với 1/2/8 PDF riêng, Document8–18. Menu cũ nằm trong bảng overflow:hidden: bị cắt ở một dòng1105/768 và hai dòng1105.

## 3. Các bước thực hiện

1. Chụp trước sửa trên 6 cấu hình cố định và lưu AX/geometry. Ảnh nhiều dòng giữa bảng là capture phụ, không thay cặp mép trên bắt buộc.

2. Đưa menu ra document.body bằng portal, đặt fixed theo nút; lật và giới hạn theo viewport. Thêm đóng khi cuộn ngoài menu và cập nhật khi resize; hành vi cuộn chưa được nghiệm thu browser.

3. Chạy Documents9/9 (5 test vị trí mới), toàn frontend69/69 và build Đạt. Chụp sau trên cùng vai trò, dữ liệu và viewport: 6/6 menu đủ bốn mục và nằm trong viewport.

4. Kiểm Download/Preview/Edit/Delete ở bảng1/2 dòng: 8 thao tác Đạt. Preview chỉ modal metadata hiện có; Edit và Delete mở đúng rồi Cancel, không thực hiện xóa vĩnh viễn.

5. Download nhiều dòng mép trên bị công cụ ngắt ở ba lần phục hồi cùng tab/browser. Lưu hiện trạng, dừng kiểm sản phẩm, reset viewport và giữ tab QA. Chờ quyết định theo execution-rules §3; chưa qua 05.02.

## 4. Đối chiếu trước và sau

Trước — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:46:25 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:46:25 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-one-1105.jpg)

Sau — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:51:52 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp6, Doc8, 1 dòng, 1105×720; 08/12/2026 22:51:52 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-one-1105.jpg)

Trước — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:47:38 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:47:38 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-two-1105.jpg)

Sau — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:51:54 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp7, Doc10, 2 dòng, 1105×720; 08/12/2026 22:51:54 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-two-1105.jpg)

Trước — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:48:53 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:48:53 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-many-top-1105.jpg)

Sau — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:51:58 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp8, Doc14, nhiều dòng, nút gần mép trên, 1105×480; 08/12/2026 22:51:58 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-many-top-1105.jpg)

Trước — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:48:06 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:48:06 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-many-bottom-1105.jpg)

Sau — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:52:00 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp8, Doc11, nhiều dòng, nút gần mép dưới, 1105×480; 08/12/2026 22:52:00 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-many-bottom-1105.jpg)

Trước — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:48:08 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:48:08 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-one-768.jpg)

Sau — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:52:02 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp6, Doc8, 1 dòng, 768×720; 08/12/2026 22:52:02 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-one-768.jpg)

Trước — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:48:11 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Trước — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:48:11 GMT+7. Phóng vùng menu, giữ ảnh gốc.](before-many-1920.jpg)

Sau — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:52:05 GMT+7. Phóng vùng menu, giữ ảnh gốc.

![Sau — TeacherA, Lớp8, Doc11, nhiều dòng, 1920×720; 08/12/2026 22:52:05 GMT+7. Phóng vùng menu, giữ ảnh gốc.](after-many-1920.jpg)

Sáu cặp dùng cùng TeacherA, fixture, kích thước và vị trí nút. Ba cấu hình một/hai dòng tái hiện clipping trước sửa; các cấu hình nhiều dòng là đối chiếu hồi quy vốn hiển thị được. Sau sửa, menu parent=BODY và geometry đủ bốn mục trong viewport6/6. Đây là kết quả hiển thị, không chứng nhận 16 thao tác còn thiếu hoặc hành vi cuộn.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Hiển thị UI-04 | 6 cấu hình đủ mục, không clip | 1/2/nhiều dòng, mép trên/dưới; 768/1105/1920: 6/6. | Đạt |
| Chuột 1/2 dòng | Mỗi bảng đủ 4 lựa chọn | 8/8 đã kiểm. Hai Download đúng bytes/hash; Preview/Edit/Confirm đúng; Cancel. | Đạt |
| Chuột còn lại | 16 lựa chọn ở 4 cấu hình | many-top Download ngắt công cụ3 lần; chưa hoàn thành4 cấu hình. | Chưa chạy xong |
| Cuộn khi mở | Menu bám nút hoặc đóng | Chưa chạy phép kiểm browser sau sửa. | Chưa chạy |
| Documents | Test lệnh test:documents đạt | 9/9, gồm4 file-selection và5 vị trí mới. | Đạt |
| Frontend/build | Full frontend và build đạt | 69/69 gồm9 Documents; build index-D5aUYBGM.js. Cảnh báo chunk>500kB. | Đạt |
| GATE05-01 | Đủ toàn bộ UI-04 và bằng chứng | Thiếu16 thao tác và scroll; không kết luận lỗi sản phẩm từ lỗi công cụ. | Chưa đủ |

[Hiện trạng công cụ và ba lần phục hồi](browser-interruption.json), [Kết quả thao tác chuột đã xác nhận](pointer-actions.json), [Geometry trước sửa](before-geometry.json), [Geometry sau sửa](after-geometry.json), [Fixture và file hash](fixture-prepare.json), [Log Documents9/9](document-tests.txt), [Log frontend69/69](frontend-tests.txt), [Log build](frontend-build.txt), [Diff menu và lệnh test](source.diff), [Helper mới](../../../../../frontend/src/components/documentMenuPosition.js), [Test mới](../../../../../frontend/test/documentMenuPosition.test.js)

Không dùng API thay kiểm browser để qua gate. Không chạy backend fullsuite hoặc kiểm quyền/keyboard/empty của05.02. Không xác nhận xóa vĩnh viễn hay Preview nội dung thật. Chỉ hai file Download có bằng chứng hoàn tất; không suy ứng dụng lỗi từ continuation công cụ. Source/build và ảnh được hash tại source-manifest.json; Word xử lý nền và kiểm mọi trang trước bàn giao.

## 6. Kết luận và tiếp tục

Giữ STAB-05.01 chưa nghiệm thu, STAB-05 0/4GATE, tổng21/59 kiểm và6/20AC không đổi. Đã giữ mã, log, fixture và dịch vụ; STAB-03/04/05 còn local, không commit/push. Cần người dùng quyết định chờ rồi chạy lại công cụ Download hoặc chốt phương án kiểm thay thế. Chỉ tiếp tục phần được chốt, dùng run mới và kiểm đủ phần thiếu trước khi chốt Đạt.
