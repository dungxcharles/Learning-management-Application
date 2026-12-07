# STAB-01.03 — Build và đường chạy thật / run-01

- Người thực hiện: Codex; thao tác07/12/2026, hoàn thiện báo cáo 2026-12-07 20:41 (UTC+07:00). Mốc riêng từng ảnh: manifest thời gian sửa file; không có nhật ký click có đồng hồ độc lập.
- Branch/HEAD: `feat/stabilization-navigation` / `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Trước–sau không thay source ứng dụng/schema; diff lượt này chỉ CURRENT, results và evidence. Build nhận diện trong runtime.json của step01.
- Môi trường: frontend127.0.0.1:15174 → proxy backend127.0.0.1:18080 → PostgreSQL Docker5434/learnclass_stab_20261207; Windows PostgreSQL5432 được giữ.
- Fixture: TA/TB Teacher, S1/S2/S3/Snew Student; ID và mốc DB trong step02. SQL xuất UTC; UI theo GMT+7. Deadline mở09/12/2026 19:09:00.552372 GMT+7; bài đóng07/12/2026 19:09:04.272034 GMT+7.
- Người dùng yêu cầu tự bootstrap trước khi lấy bằng chứng browser, sau đó cho phép các lệnh Docker/Java/Maven/Node cần thiết; không bật Full Access hoặc dùng native desktop. Việc này không tự miễn điều kiện ảnh của từng step.

## 1. Mục tiêu, yêu cầu và phạm vi

Build và đường chạy thật; GATE-STAB-01-03, đối chứng TC-STAB-BASE-01. [Spec §7.1–7.2/NFR-STAB](../../../../../docs/stabilization/spec.md), [test task](../../../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md). Chỉ setup/khảo sát, chưa giao sửa code STAB-02 trở đi. STAB-00 đã kiểm tài liệu ở lịch sử; lượt này chưa được coi mọi step trước đã đủ điều kiện nghiệm thu ảnh.

## 2. Hiện trạng trước sửa

Cần build nguồn hiện tại và server riêng, không suy kết quả build lịch sử. Không có ảnh màn hình kết quả trước build; log package/build thật được giữ.

Ảnh hiện trạng có thật: [verified-live-app.jpg](verified-live-app.jpg). Đây là ảnh sau bootstrap, không phải ảnh kết quả trước tạo DB/build/khởi động. Không dùng nó để lấp thiếu ảnh setup trước thao tác.

## 3. Thay đổi đã thực hiện

Java25/Maven3.9.9 có sẵn: backend -B -o -DskipTests package thành công; frontend npm run build thành công (180 modules), có cảnh báo chunk>500kB. Chạy hidden Java/Node riêng, proxy15174→18080, DB5434/test. Không thêm dependency.

Đã thực hiện bootstrap và nhiều phép kiểm liên quan trong cùng lượt theo hướng dẫn khởi chạy trước; không diễn giải hồi tố là từng GATE đã được duyệt xong trước thao tác phụ thuộc. Chỉ ghi nhận actual. Không commit/push.

## 4. Kết quả sau và đối chiếu ảnh

Frontend200; /api/v1/users/me trực tiếp và qua proxy401 khi chưa login đúng mong đợi. Đã login TA/S1 qua browser, trang private hiện dữ liệu đúng vai trò. Không chạy backend unit/integration suite trong lệnh package skipTests.

[final-live-app.jpg](final-live-app.jpg) là ảnh trạng thái quan sát sau thao tác tương ứng. Với setup, hai ảnh khác màn hình/vai trò không phải cặp trước–sau cùng điều kiện; với baseline B01 đây là trước submit và sau redirect, chưa sửa lỗi.

![Trạng thái sau thao tác](final-live-app.jpg)

## 5. Bảng test

| Kiểm | Expected | Actual | Kết quả kỹ thuật / bằng chứng |
|---|---|---|---|
| GATE-STAB-01-03 / TC-STAB-BASE-01 (phần step này) | Đầu ra đúng checklist test task, dữ liệu/người dùng được giữ | Frontend200; /api/v1/users/me trực tiếp và qua proxy401 khi chưa login đúng mong đợi. Đã login TA/S1 qua browser, trang private hiện dữ liệu đúng vai trò. Không chạy backend unit/integration suite trong lệnh package skipTests. | Kiểm kỹ thuật Đạt trong phạm vi setup/khảo sát; hồ sơ step chưa chốt theo quy chuẩn ảnh. |
| Bằng chứng từng bước | Ảnh trước–sau đúng điều kiện + log + báo cáo, được lưu trước khi qua bước | Thiếu ảnh setup trước thao tác tại01/02/03; ảnh baseline chưa phải ảnh sửa | Chưa đủ điều kiện nghiệm thu STAB-01; không chuyển STAB-02. |

Log gốc đã loại secret: backend-package.txt, frontend-build.txt, backend-startup-sanitized.txt, frontend.out.txt, http-startup.json; kiểm runtime cuối tại step01. JAR SHA2567354B86B142881238B869C724D418B1141460B43A7CC914FBF25C76866DCAC44.

## 6. Kết luận, chặn và tiếp tục

- Giữ đúng kết quả kiểm kỹ thuật trên; **chưa chốt task/step Đạt** khi thiếu bằng chứng bắt buộc. Bảng task ghi0/4 GATE đã chốt,4/4 đầu ra kỹ thuật đã kiểm; không biến missing evidence thành test chưa từng chạy.
- Khó khăn: không còn có thể chụp lại trạng thái trước bootstrap trong run-01; không dựng ảnh/hạ DB để giả lập quá khứ. Cần người giao việc chốt dùng lượt này làm khảo sát và thực hiện lượt kiểm lại mới có ảnh trước–sau thật.
- DB và server thử được giữ để test tay. Khi dọn: kiểm DB đúng learnclass_stab_20261207, backendPID34340/frontendPID34000 và commandline trước dừng; chỉ dọn DB riêng và file UUID trong logs/stab-01-20261207/uploads sau đối chiếu DB, không wildcard tài nguyên dev. Fixture ID user1..6/class1..4/document1/quiz1..2/assignment1..3/submission1..3 chỉ có ý nghĩa trong DB riêng này. Không chạy dọn ở lượt này.
- Next action: chờ quyết định cách kiểm lại phần setup thiếu ảnh; giữ 20 AC và42 TC tính năng ngoài baseline Chưa chạy/chưa nghiệm thu. Không tự bắt đầu STAB-02.
