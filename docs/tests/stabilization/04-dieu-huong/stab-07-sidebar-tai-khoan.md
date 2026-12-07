# Test STAB-07 — Đổi sidebar, header và menu tài khoản

[Plan và các step](../../../../plans/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 4 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

**Ranh giới:** Tất cả GATE-STAB-07 phải đạt ở phạm vi shell đã ghi. Không coi NAV-01/NAV-04 hoàn tất trước kiểm tích hợp toàn cục và Notifications ở STAB-12.

## GATE-STAB-07-01 — Bốn mục và route ở mức shell

- **Đối chứng:** TC-STAB-NAV-01 — shell.
- **Cách kiểm:** Teacher/Student login, keyboard/click bốn mục, mở class detail và route global; đọc App routes/active state.
- **Mong đợi để Đạt:** Đúng thứ tự Notifications→Classes→Quizzes→Assignments, Classes mặc định/active trong lớp; Profile/Sign out không ở footer. Mỗi mục tới đúng route/component, không 404. Nếu trang chưa nối dữ liệu, chỉ hiển thị trạng thái chờ rõ ràng, không mock; nội dung thật kiểm ở 08/11/12.

## GATE-STAB-07-02 — Redirect và route nội bộ

- **Đối chứng:** TC-STAB-NAV-02.
- **Cách kiểm:** Đã/chưa login mở /home,/documents,/results; mở trực tiếp tài liệu/Quiz/Assignment/kết quả trong lớp với account đúng/sai quyền.
- **Mong đợi để Đạt:** Đã login về Classes, chưa login qua auth guard; route trong lớp/403/404 đúng; không xóa dữ liệu hoặc đổi API download chỉ để bỏ menu.

## GATE-STAB-07-03 — Menu tài khoản và logout

- **Đối chứng:** TC-STAB-NAV-03; TC-STAB-NAV-04 — phiên hiện có.
- **Cách kiểm:** Chuột/keyboard mở header account, cập nhật displayName/đổi mật khẩu account thử, logout, dùng JWT cũ gọi API và login account khác.
- **Mong đợi để Đạt:** Menu có View profile/Sign out, Profile/password hiện có hoạt động, JWT cũ bị từ chối, xóa session/cache hiện có và về Login; không thêm Change account/dialog.

## GATE-STAB-07-04 — Hồi quy shell

- **Đối chứng:** TC-STAB-NAV-01/04 — shell; NFR-STAB-03/04.
- **Cách kiểm:** npm run build; đọc/render shell ở 768/1105/1920, kiểm tab lớp, active và response/cached account cũ. Kiểm NotificationBell không hồi sinh mock.
- **Mong đợi để Đạt:** Shell/build đạt, không lẫn dữ liệu phiên hiện có, tab/quyền lớp giữ nguyên. Dữ liệu global/read-state mới được kiểm riêng ở 08/11/12, không gắn PASS cho toàn NAV-01/04 ở task này.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
