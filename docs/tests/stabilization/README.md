# Test nghiệm thu theo task — đợt ổn định LearnClass

[Spec nguồn](../../stabilization/spec.md) · [Plan 7 chặng](../../../plans/stabilization/README.md) · [43 TC gốc](cases.md) · [Quy tắc dừng hỏi](../../../plans/stabilization/execution-rules.md) · [Kết quả hiện hành](results.md)

## 1. Cách sử dụng

Mỗi task STAB-00..12 có một file test trong thư mục chặng tương ứng, trừ STAB-00 ở gốc. File đó liệt kê các phép kiểm `GATE-STAB-xx-yy` bắt buộc, cách chạy và expected. **Phải đạt tất cả phép kiểm và mọi biến thể đã ghi mới được qua task.** Không đạt/Chưa chạy/skipped đều chặn.

43 TC trong `cases.md` vẫn là nguồn kịch bản sản phẩm duy nhất; checklist GATE phân việc kiểm theo task, không tạo thêm AC hoặc đổi expected. Gate thành phần 06/07/10 không thay test tích hợp. Khi làm code sẽ bổ sung/chạy test tự động thích hợp và kiểm browser; các file này là thiết kế kiểm thử và không ghi kết quả. Cả đợt đã chạy và chốt 59/59 GATE, 20/20 AC: xem [results.md](results.md).

**Bằng chứng bắt buộc của mỗi step:** [quy chuẩn báo cáo/ảnh/CURRENT](../../../plans/stabilization/evidence-rules.md) và [mẫu báo cáo sáu phần](../../../evidence/stabilization/templates/step-report.md). Thu cặp ảnh trước–sau đúng điều kiện/biến thể và log thực; lưu từng task/step/run. Test đã đạt nhưng thiếu ảnh/báo cáo/cập nhật bàn giao thì chưa chốt step/task. Thiếu điều kiện phải dừng hỏi và chờ trả lời, không bỏ bằng chứng để qua.

### Dữ liệu và môi trường

Dùng DB thử UTF-8/cổng/fixture riêng được xác minh ở STAB-01. Teacher A chủ lớp A, Teacher B chủ lớp B; S1/S2 trong lớp A, S3 ngoài lớp, Snew có joinedAt kiểm soát. Có lớp rỗng/nhiều lớp, Draft/Published/legacy thiếu giờ Publish; trước/sau hạn; điểm null/0/8; tên lớp 150 ký tự và filename ≥111 ký tự hợp lệ. Browser ở 768/1105/1920, mouse/keyboard.

Ghi mốc server/cutoff/joinedAt và event identity để test biên/rollback/replay/cạnh tranh. Không dùng đồng hồ client suy quyền/Deadline, không reset DB người dùng, không ghi mật khẩu/JWT. API/migration mới dùng hợp đồng đã chốt ở STAB-06.

## 2. Danh mục test theo task

| Chặng | Task / test | Số phép kiểm bắt buộc | Plan |
|---|---|---:|---|
| Chuẩn bị tài liệu | [STAB-00 — Chuẩn bị spec, plan và test](stab-00-chuan-bi-tai-lieu.md) | 5 | [Các step](../../../plans/stabilization/stab-00-chuan-bi-tai-lieu.md) |
| 01-chuan-bi | [STAB-01 — Xác minh bản chạy và tái hiện lỗi](01-chuan-bi/stab-01-moi-truong.md) | 4 | [Các step](../../../plans/stabilization/01-chuan-bi/stab-01-moi-truong.md) |
| 02-sua-loi-co-ban | [STAB-02 — Sửa Login/Register và xử lý phiên](02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) | 4 | [Các step](../../../plans/stabilization/02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) |
| 02-sua-loi-co-ban | [STAB-03 — Sửa bố cục màn chấm bài và tên file dài](02-sua-loi-co-ban/stab-03-man-cham-bai.md) | 4 | [Các step](../../../plans/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md) |
| 02-sua-loi-co-ban | [STAB-04 — Sửa nhãn Create Class, Document và Deadline](02-sua-loi-co-ban/stab-04-nhan-form.md) | 4 | [Các step](../../../plans/stabilization/02-sua-loi-co-ban/stab-04-nhan-form.md) |
| 02-sua-loi-co-ban | [STAB-05 — Sửa menu Document và tên lớp dài](02-sua-loi-co-ban/stab-05-menu-ten-lop.md) | 4 | [Các step](../../../plans/stabilization/02-sua-loi-co-ban/stab-05-menu-ten-lop.md) |
| 03-du-lieu-api | [STAB-06 — Thiết kế hợp đồng và thử migration](03-du-lieu-api/stab-06-hop-dong-va-migration.md) | 4 | [Các step](../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md) |
| 04-dieu-huong | [STAB-07 — Đổi sidebar, header và menu tài khoản](04-dieu-huong/stab-07-sidebar-tai-khoan.md) | 4 | [Các step](../../../plans/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md) |
| 05-toan-cuc-stream | [STAB-08 — Nối Quizzes và Assignments toàn cục](05-toan-cuc-stream/stab-08-quizzes-assignments.md) | 4 | [Các step](../../../plans/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md) |
| 05-toan-cuc-stream | [STAB-09 — Nối Stream và thời điểm Publish thật](05-toan-cuc-stream/stab-09-stream.md) | 4 | [Các step](../../../plans/stabilization/05-toan-cuc-stream/stab-09-stream.md) |
| 06-notifications | [STAB-10 — Triển khai backend Notifications](06-notifications/stab-10-notifications-backend.md) | 6 | [Các step](../../../plans/stabilization/06-notifications/stab-10-notifications-backend.md) |
| 06-notifications | [STAB-11 — Triển khai trang Notifications và tích hợp](06-notifications/stab-11-notifications-giao-dien.md) | 6 | [Các step](../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) |
| 07-nghiem-thu | [STAB-12 — Nghiệm thu toàn đợt và bàn giao](07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) | 6 | [Các step](../../../plans/stabilization/07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) |

[Ma trận TC → task kiểm đầy đủ](coverage.md) xác định chỗ nghiệm thu trọn kịch bản; không cho TC bị bỏ sót hoặc chỉ có gate sơ bộ.

## 3. Ma trận AC → TC

Các mã AC dưới đây nằm ngay trong từng nhóm chức năng ở Phần A của đặc tả; toàn bộ việc để sau nằm ở Phần B cuối tài liệu. Không định nghĩa lại hành vi trong plan.

| AC đang áp dụng | TC đối chứng | Task nghiệm thu |
|---|---|---|
| AC-STAB-01 | TC-STAB-AUTH-01, TC-STAB-AUTH-02, TC-STAB-AUTH-03, TC-STAB-AUTH-04 | STAB-02 |
| AC-STAB-02 | TC-STAB-AUTH-05 | STAB-02 |
| AC-STAB-03 | TC-STAB-UI-01 | STAB-04 |
| AC-STAB-04 | TC-STAB-UI-02 | STAB-04 |
| AC-STAB-05 | TC-STAB-UI-04, TC-STAB-UI-05 | STAB-05 |
| AC-STAB-06 | TC-STAB-UI-06 | STAB-05 |
| AC-STAB-12 | TC-STAB-UI-03 | STAB-04 |
| AC-STAB-13 | TC-STAB-UI-07, TC-STAB-UI-08, TC-STAB-UI-09 | STAB-03 |
| AC-NAV-01 | TC-STAB-NAV-01, TC-STAB-GLOBAL-05, TC-STAB-NOTI-11 | STAB-07 shell; STAB-08/11 và STAB-12 tích hợp |
| AC-NAV-02 | TC-STAB-NAV-02 | STAB-07 |
| AC-NAV-03 | TC-STAB-NAV-03, TC-STAB-NAV-04 | STAB-07 phiên; STAB-11/12 tích hợp |
| AC-STAB-08 | TC-STAB-GLOBAL-01, TC-STAB-GLOBAL-02, TC-STAB-GLOBAL-05 | STAB-08 |
| AC-AS-GLOBAL-01 | TC-STAB-GLOBAL-03, TC-STAB-GLOBAL-04, TC-STAB-GLOBAL-05 | STAB-08 |
| AC-STAB-11 | TC-STAB-STREAM-01, TC-STAB-STREAM-02, TC-STAB-STREAM-03, TC-STAB-STREAM-04 | STAB-09 |
| AC-NOTI-01 | TC-STAB-NOTI-01, TC-STAB-NOTI-02, TC-STAB-NOTI-03, TC-STAB-NOTI-04, TC-STAB-NOTI-05 | STAB-10/11 |
| AC-NOTI-02 | TC-STAB-NOTI-06, TC-STAB-NOTI-07, TC-STAB-NOTI-08 | STAB-10/11 |
| AC-NOTI-03 | TC-STAB-NOTI-09 | STAB-10/11 |
| AC-NOTI-04 | TC-STAB-NOTI-10 | STAB-10/11 |
| AC-NOTI-05 | TC-STAB-NOTI-05, TC-STAB-NOTI-09, TC-STAB-NOTI-12 | STAB-10/11 |
| AC-NOTI-06 | TC-STAB-NOTI-11 | STAB-10/11 |

## 4. Điều kiện chung và hồi quy

| Căn cứ | TC / kiểm hồi quy |
|---|---|
| NFR-STAB-01 Loading/Empty/Error | TC-STAB-GLOBAL-05, TC-STAB-NOTI-13 |
| NFR-STAB-02 quyền/Deadline/file/0-null | TC-STAB-AUTH-04, TC-STAB-UI-08/09, TC-STAB-GLOBAL-02/04, TC-STAB-NOTI-08/12; AU-04, CL-06, QZ-10, AS-07/08 gốc |
| NFR-STAB-03 viewport/keyboard/label | TC-STAB-UI-01..09, TC-STAB-NAV-01/03, browser mới ở STAB-12 |
| NFR-STAB-04 request chậm/đổi account | TC-STAB-GLOBAL-05, TC-STAB-NAV-04, TC-STAB-NOTI-09/13; ghi số request ở STAB-08 |
| Migration/transaction/cutoff | TC-STAB-DATA-01/02, TC-STAB-NOTI-05/06 |

Dùng lại TC-FE-AUTH-01-01/03, TC-AU-02-01/02, TC-FE-CLS-01-01, TC-FE-DOC-01-01..04, TC-FE-AS-02-01..03 và TC-FE-VIS-02/03 ở [bộ test gốc](../README.md) theo phạm vi thay đổi. Không dùng yêu cầu Demo-as mock của prototype cũ để thay Login API thật.

## 5. Mã không nghiệm thu ở đợt này

AC-STAB-07/B07, AC-STAB-09/B09, AC-STAB-10/B10 **rút khỏi đợt**. TC-STAB-NAV-02 chứng minh redirect route cũ, không chứng minh ba lỗi tổng hợp đã được sửa. Các G ngoài phần đã duyệt và LP-02..04/QA-02/REL-01 chưa được nghiệm thu ở đây.

## 6. Kết quả và chặn

Trạng thái hiện hành ở [results.md](results.md), bằng chứng từng GATE/TC ở [evidence](../../../evidence/stabilization.md). Ghi source/build/fixture, expected/actual và log/ảnh. Khi test lỗi/thiếu điều kiện hoặc gặp khó khăn cần quyết định, dừng step, hỏi rồi chờ; không tự bỏ test, chuyển task hoặc đánh dấu Đạt từ lời đồng ý.
