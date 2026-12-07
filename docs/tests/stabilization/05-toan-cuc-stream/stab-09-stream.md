# Test STAB-09 — Nối Stream và thời điểm Publish thật

[Plan và các step](../../../../plans/stabilization/05-toan-cuc-stream/stab-09-stream.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-09-01 — Publish mới đúng giờ thực

- **Đối chứng:** TC-STAB-STREAM-02 — metadata API/DB.
- **Cách kiểm:** Tạo Draft cũ, upload Document mới, Publish Quiz rồi Assignment; đọc lại metadata từ API/DB sau request và restart với mốc server ghi rõ. Chưa yêu cầu UI Stream ở bước này.
- **Mong đợi để Đạt:** Giờ upload/Publish thực được lưu và đọc lại đúng, không lấy ngày tạo Draft hay Deadline; nguồn đủ để bước sau sắp xếp Stream. Thứ tự hiển thị và STREAM-02 trọn luồng được kiểm sau khi nối UI ở gate 09-04.

## GATE-STAB-09-02 — Nội dung thật và quyền

- **Đối chứng:** TC-STAB-STREAM-01; TC-STAB-STREAM-03.
- **Cách kiểm:** Teacher/Student đúng/ngoài lớp; Documents và Quiz/Assignment Draft/Published, bài ngoài điều kiện của Student; click target.
- **Mong đợi để Đạt:** Có item hợp lệ thì không empty giả; Student không Draft/nội dung ngoài quyền; mở đúng tài liệu/bài, không thêm quyền.

## GATE-STAB-09-03 — Legacy và response cũ

- **Đối chứng:** TC-STAB-STREAM-04; TC-STAB-STREAM-03.
- **Cách kiểm:** Fixture Published thiếu publishedAt, createdAt khác Deadline, hai timestamp bằng nhau; đổi lớp trong lúc request chậm.
- **Mong đợi để Đạt:** Legacy dùng Created rõ ràng, không giả Publish; thứ tự ổn định theo contract; response lớp trước không ghi đè lớp mới; không composer/@tag.

## GATE-STAB-09-04 — Hồi quy Publish và Stream

- **Đối chứng:** STREAM-01..04; QZ-03/QZ-10; AS-02; CL-06.
- **Cách kiểm:** Chạy test backend Publish/metadata và frontend service phù hợp, npm run test:quiz, npm run test:progress, npm run build; browser Teacher/Student.
- **Mong đợi để Đạt:** Tất cả biến thể Stream và test hồi quy đạt, không đổi quyền giao bài/khóa đáp án hoặc Deadline. Có log giờ server để STAB-10 dùng.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
