# Test STAB-11 — Triển khai trang Notifications và tích hợp

[Plan và các step](../../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) · [Spec nguồn](../../../stabilization/spec.md) · [43 TC gốc](../cases.md) · [Kết quả thực tế](../results.md)

**Tập bắt buộc:** 6 phép kiểm bên dưới. Đây là checklist test cho task; expected không phải kết quả đã chạy. Mọi phép kiểm và biến thể đều phải Đạt để task được qua. Các mã GATE chia việc kiểm theo task, không thay hoặc cộng thành AC/TC sản phẩm mới.

**Chuẩn bị:** đọc các điều kiện vào/phạm vi trong plan và [dữ liệu thử chung](../README.md). Khi cần app/API/DB, dùng môi trường đã xác minh ở STAB-01; không dùng fixture hoặc token của người dùng.

## GATE-STAB-11-01 — Sự kiện thật lên giao diện

- **Đối chứng:** TC-STAB-NOTI-01; TC-STAB-NOTI-02; TC-STAB-NOTI-03; TC-STAB-NOTI-04; TC-STAB-NOTI-08.
- **Cách kiểm:** Tạo event qua nghiệp vụ thật từ account Teacher, mở Student và F5; chạy grade null→0→8→0, cùng điểm/feedback-only/thất bại và account khác.
- **Mong đợi để Đạt:** Danh sách đúng loại/người/target, không tự sinh khi mở trang; không gộp event sửa điểm và không hiện event bị loại.

## GATE-STAB-11-02 — Read state và account isolation

- **Đối chứng:** TC-STAB-NOTI-09; TC-STAB-NAV-04 — tích hợp.
- **Cách kiểm:** S1 có hai unread, chuột/keyboard click một, F5/logout/login; đổi S2 khi request S1 chậm.
- **Mong đợi để Đạt:** Chỉ mục được click thành read và giữ server, mục kia unread; session/cache dọn đúng; không flash/lộ response hoặc read state S1 trên S2.

## GATE-STAB-11-03 — Nội dung đích

- **Đối chứng:** TC-STAB-NOTI-10.
- **Cách kiểm:** Click từng loại target còn quyền; lặp khi tài liệu bị xóa hợp lệ hoặc Student mất quyền; thử download ngoài quyền.
- **Mong đợi để Đạt:** Mở đúng bài/file trong lớp và active Classes; target không còn dùng được có thông báo phù hợp, không crash hoặc lộ nội dung cấm.

## GATE-STAB-11-04 — Teacher và menu thật

- **Đối chứng:** TC-STAB-NOTI-11; TC-STAB-NAV-01 — Notifications.
- **Cách kiểm:** Teacher vào Notifications sau các event Student join/submit/replace và tự thao tác; click từ sidebar/header liên quan bằng mouse/keyboard.
- **Mong đợi để Đạt:** Notifications là trang sidebar riêng; Teacher empty, không event Teacher/mock bell; account menu vẫn đúng hai mục trên header.

## GATE-STAB-11-05 — Mạng chậm, lỗi và Retry

- **Đối chứng:** TC-STAB-NOTI-13; NFR-STAB-01/04.
- **Cách kiểm:** Làm chậm request, mất mạng/lỗi server rồi Retry; thử Teacher empty hợp lệ và đổi account trong khi chờ.
- **Mong đợi để Đạt:** Loading/Error/Empty phân biệt được, Retry gọi API thật; không fallback mock, không lộ response cũ; bàn phím dùng được.

## GATE-STAB-11-06 — Trọn bộ Notifications tích hợp

- **Đối chứng:** TC-STAB-NOTI-01..13; TC-STAB-NAV-01; TC-STAB-NAV-04.
- **Cách kiểm:** Chạy đủ 13 TC gồm API rollback/dedup/cutoff/join/quyền và browser; chỉ dùng lại log STAB-10 khi đúng source/build và không đổi phần liên quan. Chạy test frontend phù hợp và npm run build.
- **Mong đợi để Đạt:** Đủ mọi biến thể bắt buộc, không lấy API PASS thay UI; không skipped/Chưa chạy. Nếu code thay liên quan, chạy lại test bị ảnh hưởng trước chốt.

## Ghi kết quả và xử lý lỗi

Ghi từng mã GATE và từng TC/biến thể thực sự chạy: thời điểm, branch/commit + diff/build, môi trường/fixture, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Kết quả hiện hành ở [bảng kết quả](../results.md); bằng chứng chi tiết ở [evidence](../../../../evidence/stabilization.md).

Không đạt hoặc Chưa chạy ở bất kỳ kiểm bắt buộc nào thì task không qua. Dừng, hỏi đúng quyết định cần và chờ trả lời theo [quy tắc thực hiện](../../../../plans/stabilization/execution-rules.md). Không tự bỏ test, làm nhẹ expected, dùng log bản cũ hoặc đi tiếp task khác để né vấn đề.

## Điều kiện bằng chứng khi chốt step

Ngoài toàn bộ GATE/TC/biến thể Đạt, mỗi step phải đủ ảnh trước–sau, log gốc và report.md theo [quy chuẩn được duyệt](../../../../plans/stabilization/evidence-rules.md); dùng [mẫu sáu phần](../../../../evidence/stabilization/templates/step-report.md). Báo cáo lưu từng task/step/lượt, dẫn được tới source/build và điều kiện kiểm. Không thay ảnh thực bằng mô tả hoặc dùng test API để chứng nhận ảnh/UI chưa kiểm.

Chỉ chốt step khi nhật ký evidence, results và CURRENT đã cập nhật, link ảnh/log mở được. Thiếu một điều kiện thì chưa được qua; giữ đúng kết quả test đã chạy, báo phần thiếu và dừng hỏi/chờ quyết định. Bằng chứng lịch sử trước mốc duyệt không được tạo ảnh hồi tố để coi là lượt mới.
