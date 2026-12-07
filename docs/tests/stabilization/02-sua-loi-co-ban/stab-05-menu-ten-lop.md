# Test STAB-05 — Sửa menu Document và tên lớp dài

[Plan và các step](../../../../plans/stabilization/02-sua-loi-co-ban/stab-05-menu-ten-lop.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-05-01 — Menu không clip

- **Đối chứng:** TC-STAB-UI-04.
- **Cách kiểm:** Teacher: bảng 1/2/nhiều Document, nút gần mép trên/dưới, cuộn rồi click từng lựa chọn được phép.
- **Mong đợi để Đạt:** Menu không bị bảng/viewport cắt, click đúng mục, khi cuộn bám nút hoặc đóng hợp lý; không nghiệm thu Preview thật của backlog.

## GATE-STAB-05-02 — Keyboard và quyền

- **Đối chứng:** TC-STAB-UI-05.
- **Cách kiểm:** Student dùng Arrow/Enter/Escape, kiểm focus trước-sau; Teacher lặp keyboard; lớp 0 Document.
- **Mong đợi để Đạt:** Chỉ hiện hành động đúng quyền, Escape đóng và trả focus hợp lý, Empty không có menu mồ côi.

## GATE-STAB-05-03 — Tên lớp dài

- **Đối chứng:** TC-STAB-UI-06.
- **Cách kiểm:** Tên đúng 150 ký tự và chuỗi không khoảng trắng; Teacher/Student ở 768/1105/1920; mở xem tên và Enter vào lớp.
- **Mong đợi để Đạt:** Không che Enter/mã lớp, xem được tên đầy đủ bằng thao tác truy cập được; tên/validation lưu không đổi và mở đúng lớp.

## GATE-STAB-05-04 — Hồi quy menu/lớp

- **Đối chứng:** UI-04..06; TC-FE-DOC-01-01..04.
- **Cách kiểm:** npm run test:documents, npm run build; kiểm lại tải/sửa/xóa đúng quyền trên fixture và tab Classes.
- **Mong đợi để Đạt:** Test/build/browser đạt, không thêm quyền hoặc dependency ngoài phạm vi.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
