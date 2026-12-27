# Test STAB-03 — Sửa bố cục màn chấm bài và tên file dài

[Plan và các step](../../../../plans/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-03-01 — Tên dài và tải file

- **Đối chứng:** TC-STAB-UI-07.
- **Cách kiểm:** Fixture filename ≥111 ký tự hợp lệ; browser 768/1105/1920, chuột và Enter tại nút tải; so bytes/phiên bản file.
- **Mong đợi để Đạt:** Không đè Submitted at/Score/Feedback/Save; xem được tên đầy đủ; nút tải đúng file, không focus nhầm ô chấm.

## GATE-STAB-03-02 — Giữ gate chấm và quyền

- **Đối chứng:** TC-STAB-UI-08.
- **Cách kiểm:** Trước/sau hạn, tải file hiện hành, chấm 0→8; đọc Student/Progress; gửi -1/10.01/7.125 và account ngoài quyền.
- **Mong đợi để Đạt:** Khóa trước hạn; điểm hợp lệ lưu đúng, 0 khác null; điểm sai 400, sai quyền 403; không bỏ điều kiện tải trước chấm.
- **Ghi chú CR sau STAB v1.1 (2026-12-27):** Theo CR đã duyệt, `GET /api/v1/assignments/{id}/submissions` trả thêm `fileVersion` (64-hex SHA-256 nội bộ), bỏ điều kiện ép tải lại file trước khi chấm lần đầu và sửa điểm sau F5/rời trang; vẫn giữ chặt khóa trước hạn (`400 GRADING_NOT_OPEN`), `fileVersion` chống ghi đè (`409 SUBMISSION_CHANGED` / `SUBMISSION_PROCESSING`), validation điểm (`400`) và quyền (`401`/`403`).

## GATE-STAB-03-03 — Pending, stale và thông báo

- **Đối chứng:** TC-STAB-UI-09.
- **Cách kiểm:** Dựng file đang xử lý, thay file sau lần tải, lỗi validation và thiếu file; đọc trạng thái và thử chấm/tải lại.
- **Mong đợi để Đạt:** Thông báo đọc được, không che thao tác; pending/stale chặn chấm, tải lại đúng phiên bản theo AS-07/08; không đổi dữ liệu điểm ngoài yêu cầu.

## GATE-STAB-03-04 — Hồi quy màn chấm

- **Đối chứng:** TC-FE-AS-02-01..03; AS-07/08; UI-07..09.
- **Cách kiểm:** npm run test:progress, npm run build; browser tải/chấm/sửa điểm và đọc Student; nếu sửa service/BE chạy test tương ứng trước khi chốt.
- **Mong đợi để Đạt:** Các phép kiểm bắt buộc và toàn bộ biến thể UI-07..09 đạt; có log/ảnh và diff chỉ thuộc phạm vi.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
