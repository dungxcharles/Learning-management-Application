# Test STAB-10 — Triển khai backend Notifications

[Plan và các step](../../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 6 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** Gate backend phải chạy hết. Các biến thể browser NOTI-09/10/11/13 được định nghĩa riêng ở STAB-11; không dùng kết quả API thay bằng chứng click/layout/UI.

## GATE-STAB-10-01 — API riêng tư và trạng thái đọc

- **Đối chứng:** TC-STAB-NOTI-12; TC-STAB-NOTI-09 — API.
- **Cách kiểm:** Gọi list/read chưa login; S2 đọc/mark id của S1 hoặc gửi recipientId khác; S1 có hai unread, mark một rồi đọc/restart/login lại.
- **Mong đợi để Đạt:** 401 chưa login, 403 ngoài quyền theo contract; recipient từ phiên; chỉ đúng mục thành read, lưu server và không đổi mục/account khác.

## GATE-STAB-10-02 — Loại sự kiện và người nhận

- **Đối chứng:** TC-STAB-NOTI-01; TC-STAB-NOTI-02; TC-STAB-NOTI-03; TC-STAB-NOTI-04; TC-STAB-NOTI-08.
- **Cách kiểm:** Qua API nghiệp vụ thật: upload, Draft/Publish thành công/thất bại, grade null→0→8→0, lưu cùng điểm/feedback-only và chấm pending/stale; so danh sách S1/S2/S3.
- **Mong đợi để Đạt:** Document/Publish gửi đúng Student; grade chỉ chủ bài. Null→0 có event, 0→8→0 giữ hai event sửa riêng; Draft/cùng điểm/feedback-only/thất bại không event.

## GATE-STAB-10-03 — Rollback, replay và cạnh tranh

- **Đối chứng:** TC-STAB-NOTI-05; TC-STAB-DATA-02 — production integration.
- **Cách kiểm:** Integration fault injection rollback tại điểm nghiệp vụ, replay/concurrent cùng event identity đã commit; tạo hai tài nguyên độc lập cùng filename/timestamp và lặp score.
- **Mong đợi để Đạt:** Rollback không row notification giả; một identity/người nhận không trùng; hai event độc lập vẫn đủ. Không chứng minh bằng mock producer hoặc chỉ insert SQL; dùng đường production và đọc DB/API thật.

## GATE-STAB-10-04 — Cutoff và thành viên

- **Đối chứng:** TC-STAB-NOTI-06; TC-STAB-NOTI-07; TC-STAB-DATA-02.
- **Cách kiểm:** Dữ liệu trước activation; bật tính năng, đọc/restart; sửa điểm mới cho bài cũ. Draft trước join nhưng Publish sau join, event trước join và biên bằng timestamp kiểm soát.
- **Mong đợi để Đạt:** Không backfill khi join/xem/restart; cutoff không reset; event mới cho bài cũ vẫn có; membership/quyền áp dụng tại sự kiện theo contract đã chốt.

## GATE-STAB-10-05 — Teacher empty và target guard

- **Đối chứng:** TC-STAB-NOTI-10 — API; TC-STAB-NOTI-11 — API.
- **Cách kiểm:** Teacher list sau Student join/submit/replace và tự upload/Publish/chấm; S1 mở target còn quyền, bị xóa hoặc bị loại khỏi lớp.
- **Mong đợi để Đạt:** Teacher list empty hợp lệ, không Teacher events; target còn quyền mở đúng, mất quyền/xóa có lỗi phù hợp, không bypass guard/download hoặc trả dữ liệu cấm.

## GATE-STAB-10-06 — Hồi quy backend và bàn giao API

- **Đối chứng:** TC-STAB-DATA-02; NOTI-01..08/12 ở mức API; AS-07/08; QZ/AS Publish.
- **Cách kiểm:** Chạy integration mới và backend suite trên DB UTF-8 riêng theo cấu hình đã xác minh; kiểm migration/ORM validate và log API không chứa secret; đối chiếu contract/API/ERD.
- **Mong đợi để Đạt:** Tất cả test bắt buộc backend đạt, không skipped/Chưa chạy; hợp đồng và schema khớp bản code. NOTI-09/10/11 phần UI và NOTI-13 chưa được chốt ở task này.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
