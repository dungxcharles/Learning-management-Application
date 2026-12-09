# STAB-05.02 — Keyboard đạt một phần, chưa nghiệm thu

Codex, 09/12/2026 00:07 UTC+07:00. STAB-05.02, run-01. Nhánh feat/stabilization-navigation, HEAD 1f1c4a9 và diff local.

[Word](report.docx). Báo cáo xử lý nền, không mở Word/desktop. Trạng thái kiểm tài liệu tại [document-validation.json](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-05-02, TC-STAB-UI-05 và phần keyboard/quyền của AC-STAB-05. Teacher1/Student4 dùng QA localhost riêng, lớp6 cóDocument8 và lớp5 trống. Chỉ thêm membership Student4 vào hai lớp QA nếu thiếu; không sửa mã, service, quyền hoặc dependency.

## 2. Hiện trạng trước xử lý

STAB-05.01/run-02 đã Đạt24/24 thao tác vàscroll4/4,Word8/8trang. Readiness09/12/2026 00:01 GMT+7:frontend200,backend/proxy401 khi chưa login;source/bundle index-D5aUYBGM.js khớp mốc đó. Fixture trước GET lớp5=0Document,lớp6=1Document,Teacher1/Student4 đúng. Giữ phiên127.0.0.1 và dữ liệu người dùng.

## 3. Các bước thực hiện

1. Teacher Tab23 lần tới Document options;Enter mở4 mục.ArrowDown/Up di chuyển và vòng đúng;Escape đóng,trả focus về trigger với expanded=false.Enter Preview mở đúng metadata Document8.

2. Từ menu đang mở, chuyển SPA qua Classes vào lớp5/Documents trống. Ảnh/AX trước reload hiện Empty; sau reload lấy AX quá sớm còn Loading,menu0/options0 nên assertion ghi false. Ảnh chụp ngay sau đã hiện Empty;giữ nguyên cả hai bằng chứng và kết quả raw.

3. Đăng nhập Student4 chỉ trong localhost QA. Tab18 lần tới trigger,Enter mở đúng Download/Preview,không Edit/Delete/Upload.Arrow vòng2 mục đúng;Escape trả focus về trigger.

4. Rà tổng kết quả thấy9/10;dừng kiểm sản phẩm,không chạy Student Enter Preview/Download và Student empty. Lưu hiện trạng,reset viewport/giữ tab QA,soạn đề xuất chờ Empty thật rồi mởrun-02 theo quyết định người dùng.

## 4. Đối chiếu trước và sau

Trước thao tác keyboard/reload — Teacher1, lớp6/Document8,1105×720;09/12/2026 00:02:03 GMT+7. Mã không đổi.

![Trước thao tác keyboard/reload — Teacher1, lớp6/Document8,1105×720;09/12/2026 00:02:03 GMT+7. Mã không đổi.](before-teacher-1105.jpg)

Sau thao tác keyboard/reload — Teacher1, lớp6/Document8,1105×720;09/12/2026 00:03:06 GMT+7. Mã không đổi.

![Sau thao tác keyboard/reload — Teacher1, lớp6/Document8,1105×720;09/12/2026 00:03:06 GMT+7. Mã không đổi.](after-teacher-1105.jpg)

Trước thao tác keyboard/reload — Student4, lớp6/Document8,1105×720;09/12/2026 00:04:41 GMT+7. Mã không đổi.

![Trước thao tác keyboard/reload — Student4, lớp6/Document8,1105×720;09/12/2026 00:04:41 GMT+7. Mã không đổi.](before-student-1105.jpg)

Sau thao tác keyboard/reload — Student4, lớp6/Document8,1105×720;09/12/2026 00:04:42 GMT+7. Mã không đổi.

![Sau thao tác keyboard/reload — Student4, lớp6/Document8,1105×720;09/12/2026 00:04:42 GMT+7. Mã không đổi.](after-student-1105.jpg)

Trước thao tác keyboard/reload — Teacher1, lớp5 trống,1105×720;09/12/2026 00:03:29 GMT+7. Mã không đổi.

![Trước thao tác keyboard/reload — Teacher1, lớp5 trống,1105×720;09/12/2026 00:03:29 GMT+7. Mã không đổi.](before-teacher-empty-1105.jpg)

Sau thao tác keyboard/reload; ảnh đã hiện Empty, AX lấy ngay trước ảnh vẫn Loading — Teacher1, lớp5 trống,1105×720;09/12/2026 00:03:51 GMT+7. Mã không đổi.

![Sau thao tác keyboard/reload; ảnh đã hiện Empty, AX lấy ngay trước ảnh vẫn Loading — Teacher1, lớp5 trống,1105×720;09/12/2026 00:03:51 GMT+7. Mã không đổi.](after-teacher-empty-1105.jpg)

Đây là ảnh trước–sau thao tác kiểm trên cùng mã,không phải ảnh trước–sau sửa lỗi mới. Hai vai trò có cặp riêng,cùng fixture/1105×720. Cặp Teacher lớp trống đều đã hiện Empty ở thời điểm chụp;AX sau reload được lấy trước ảnh và cònLoading,giải thích assertion false. Không gọi ảnh đó là ảnh lỗi Empty và không sửa log cũ để chuyển thànhPASS.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Teacher keyboard | Tab/Enter/Arrow/Escape/focus đúng | 5/5 quan sát Đạt.Tab23;4 mục;Arrow vòng;Escape trả trigger;Enter Preview đúng metadata. | Đạt |
| Teacher empty | Empty sau reload ổn định;menu/options0 | AX lấy lúcLoading,counts0/0,assertionfalse.Ảnh ngay sau đã hiệnEmpty;cần chạy lại có wait. | Phép kiểm chưa Đạt |
| Student keyboard/quyền | Chỉ2 mục;Arrow/Escape/focus đúng | 4/4 Đạt.Tab18;Download/Preview;Upload0;Arrow vòng vàEscape trả trigger. | Đạt |
| Student Enter/empty | Kích hoạt và lớp trống đúng | Enter Preview,Enter Download/file/hash và empty/no-orphan chưa chạy. | Chưa chạy |
| Source/build | Giữ mã đúng mốc05.01 | Hash toàn bộ nguồn/bundle trùng;không chạy mới test/build hoặc sửa ứng dụng. | Đã xác minh |
| GATE05-02 | Đủ mọi biến thể UI-05 và hồ sơ | 9/10 đã chạy,1 phép kiểm cần chạy lại,3 biến thể Student thiếu. | Chưa đủ |

[Kết quả gốc9/10](browser-results.json), [AX sau reload cònLoading](after-teacher-empty-1105.ax.txt), [Nguyên nhân và phần còn thiếu](interruption-reason.json), [Phương án chạy lại cụ thể](resume-proposal.json), [Fixture/readiness/source](fixture-before.json), [Mốc05.01 đã Đạt](../../STAB-05.01/run-02/report.md)

Không kết luận lỗi sản phẩm từ assertion lấy trạng thái chưa ổn định. Ảnh và AX lấy nối tiếp có trạng thái khác nhau đã ghi rõ. Preview chỉ prototype metadata;không chạy Student Enter download/empty,không chốt AC05,không chạy backend fullsuite. Không thay source/build để hợp thức hóa,không dùng kết quả05.01 thay UI-05.

## 6. Kết luận và tiếp tục

STAB-05.02 chưa nghiệm thu;STAB-05 giữ1/4GATE,tổng22/59kiểm gồm tài liệu/setup và6/20AC. Chờ người dùng đồng ý mởrun-02 với wait Empty rõ ràng rồi kiểm lại Teacher empty và3 biến thể Student thiếu;giữrun-01 nguyên trạng. Không qua05.03,không stage/commit/push. Giữ dịch vụ,fixture/QA Student4 và dữ liệu/phiên127.0.0.1;viewport đã reset.
