# Test STAB-08 — Nối Quizzes và Assignments toàn cục

[Plan và các step](../../../../plans/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-08-01 — Quizzes theo hai vai trò

- **Đối chứng:** TC-STAB-GLOBAL-01; TC-STAB-GLOBAL-02.
- **Cách kiểm:** Teacher A/B và Student: nhiều lớp, Draft/Published, bài loại theo joinedAt; filter, chọn bài và F5.
- **Mong đợi để Đạt:** Tên/lớp/Deadline/status đúng server; Teacher chỉ lớp sở hữu, Student đúng quy tắc lớp; không lộ Draft/đáp án kín, mở đúng Quiz.

## GATE-STAB-08-02 — Assignments theo hai vai trò

- **Đối chứng:** TC-STAB-GLOBAL-03; TC-STAB-GLOBAL-04.
- **Cách kiểm:** Teacher và Student với Not Submitted/Processing/Submitted/Graded/Missing hợp lệ; grade 0→8, filter và F5.
- **Mong đợi để Đạt:** Quyền như trong lớp; trạng thái/điểm cá nhân đúng, 0 khác null; Teacher Draft/Published đúng lớp; link đúng bài.

## GATE-STAB-08-03 — Lỗi tải, dữ liệu cũ và số request

- **Đối chứng:** TC-STAB-GLOBAL-05.
- **Cách kiểm:** Tài khoản 0/nhiều lớp; lỗi mạng rồi Retry; giữ response A rồi đổi filter B/account C; ghi request với số lớp/điều kiện cụ thể.
- **Mong đợi để Đạt:** Loading/Error khác Empty, Retry gọi thật, không mock; response A không đè B/C hoặc lộ dữ liệu cũ. Có số request để đánh giá, không suy đạt QA-02.

## GATE-STAB-08-04 — Tích hợp route và hồi quy

- **Đối chứng:** GLOBAL-01..05; TC-STAB-NAV-01 — trang global; CL-06; QZ-10.
- **Cách kiểm:** Mở trực tiếp/qua sidebar/qua item; npm run test:quiz, npm run test:progress, npm run build; chạy API test mới nếu có aggregate backend.
- **Mong đợi để Đạt:** Danh sách và nội dung thật khớp sau F5; quyền, khóa chi tiết đáp án và Deadline giữ nguyên; tất cả phép kiểm được ghi trước sửa đều đạt.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
