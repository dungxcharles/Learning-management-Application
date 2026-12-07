# Test STAB-04 — Sửa nhãn Create Class, Document và Deadline

[Plan và các step](../../../../plans/stabilization/02-sua-loi-co-ban/stab-04-nhan-form.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-04-01 — Create Class

- **Đối chứng:** TC-STAB-UI-01.
- **Cách kiểm:** Teacher mở form, đọc DOM/accessibility, tab qua trường/nút, tạo lớp hợp lệ.
- **Mong đợi để Đạt:** Đủ heading/nhãn Class Name/Description/nút tiếng Anh; label đúng input, tạo thành công một lớp.

## GATE-STAB-04-02 — Upload/Edit Document

- **Đối chứng:** TC-STAB-UI-02.
- **Cách kiểm:** Mở cả hai modal; upload file thử, sửa title/description không thay file; so file trước-sau.
- **Mong đợi để Đạt:** Nhãn/heading/nút/accessibility đúng ở cả hai; metadata cập nhật, bytes file cũ được giữ.

## GATE-STAB-04-03 — Ngày giờ Deadline

- **Đối chứng:** TC-STAB-UI-03.
- **Cách kiểm:** New/Edit Assignment có Deadline sẵn; keyboard tới hai ô, sửa trường khác rồi lưu, so thời điểm API/DB trước-sau.
- **Mong đợi để Đạt:** Tên truy cập ngày và giờ riêng, ngữ cảnh GMT+7, focus hợp lý; Deadline không bị đổi qua round-trip.

## GATE-STAB-04-04 — Hồi quy và build

- **Đối chứng:** TC-FE-CLS-01-01; TC-FE-DOC-01-01..04; UI-01..03.
- **Cách kiểm:** npm run test:documents, npm run build; kiểm browser validation/tạo lớp/upload/sửa và deadline trên fixture.
- **Mong đợi để Đạt:** Tất cả kiểm bắt buộc đạt, không chỉ kiểm tồn tại string key; validation/quyền/file vẫn đúng.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
