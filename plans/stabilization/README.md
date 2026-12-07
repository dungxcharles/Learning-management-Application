# Plan triển khai đợt ổn định LearnClass

[Spec STAB v1.1](../../docs/stabilization/spec.md) · [Test theo task](../../docs/tests/stabilization/README.md) · [Quy tắc thực hiện và dừng hỏi](execution-rules.md) · [CURRENT](../../CURRENT.md)

Chỉ triển khai Phần A của spec, theo 7 chặng bên dưới. Phần B giữ để sau. Mã STAB-00..12 được giữ để đối chiếu; bản Word plan cũ là lịch sử trước thay đổi sidebar, không dùng thay phạm vi hiện tại.

## 1. Cách đọc và thực hiện

1. Mở chặng, chọn task, đọc AC/spec và file test tương ứng.
2. Thực hiện từng step theo thứ tự, chạy đủ test của step rồi ghi actual/evidence.
3. Chỉ qua task khi đủ toàn bộ phép kiểm bắt buộc Đạt; chỉ qua chặng khi mọi task đạt.
4. Có khó khăn ảnh hưởng nghiệm thu, test lỗi/thiếu điều kiện hoặc cần quyết định mới thì dừng, hỏi và chờ trả lời. Không tự bỏ test hoặc nhảy task.

Đây là plan và thiết kế kiểm thử, không phải bằng chứng đã sửa ứng dụng. Quy tắc đầy đủ ở [execution-rules.md](execution-rules.md); kết quả hiện hành ở [bảng kết quả](../../docs/tests/stabilization/results.md).

**Bàn giao mỗi step:** làm theo [quy chuẩn ảnh trước–sau, báo cáo và CURRENT](evidence-rules.md), dùng [mẫu report.md](../../evidence/stabilization/templates/step-report.md). Đủ test Đạt, ảnh/log, báo cáo, nhật ký evidence, results và CURRENT mới được qua bước. Mọi task/test đã dẫn tới cùng quy chuẩn; thiếu bằng chứng phải dừng hỏi và chờ quyết định.

## 2. Bảy chặng

| Chặng | Task | Đầu ra | Giờ cơ sở |
|---|---|---|---|
| [1. Chuẩn bị và xác nhận lỗi](01-chuan-bi/README.md) | STAB-01 | Bản chạy xác định được nguồn, DB thử UTF-8 và dữ liệu thử tách biệt; có bảng lỗi nền thực tế. | 2–4 |
| [2. Sửa lỗi cơ bản](02-sua-loi-co-ban/README.md) | STAB-02, STAB-03, STAB-04, STAB-05 | Login/Register, màn chấm bài, nhãn form, menu và tên lớp đã được kiểm độc lập; giữ quy tắc hiện hành. | 8–15 |
| [3. Dữ liệu, API và migration](03-du-lieu-api/README.md) | STAB-06 | Hợp đồng dữ liệu/API khớp AC, migration thử được trên DB sạch và legacy; sẵn đầu vào cho các phần phụ thuộc. | 4–7 |
| [4. Sidebar, header và tài khoản](04-dieu-huong/README.md) | STAB-07 | Hoàn tất khung điều hướng và tài khoản. Nội dung trang toàn cục/Notifications được nghiệm thu ở task sau. | 2–4 |
| [5. Quizzes/Assignments toàn cục và Stream](05-toan-cuc-stream/README.md) | STAB-08, STAB-09 | Danh sách toàn cục và Stream đọc dữ liệu thật, đúng quyền, thời điểm và nội dung đích. | 7–12 |
| [6. Notifications](06-notifications/README.md) | STAB-10, STAB-11 | Backend và trang Notifications chạy tích hợp; thông báo đúng người, đúng sự kiện, lưu trạng thái đọc. | 11–19 |
| [7. Nghiệm thu và bàn giao](07-nghiem-thu/README.md) | STAB-12 | Kiểm lại toàn bộ 43 TC, đủ 20 AC và hồi quy liên quan; có evidence thực tế và môi trường thử được dọn đúng phạm vi. | 6–10 |

## 3. Danh mục task, phụ thuộc và test

| Task / plan | Cần trước | AC / nguồn | Test bắt buộc | Giờ cơ sở |
|---|---|---|---|---|
| [STAB-00 — Chuẩn bị spec, plan và test](stab-00-chuan-bi-tai-lieu.md) | AC đã duyệt | Toàn bộ 20 AC ở mức tài liệu | [5 phép kiểm](../../docs/tests/stabilization/stab-00-chuan-bi-tai-lieu.md) | Tài liệu |
| [STAB-01 — Xác minh bản chạy và tái hiện lỗi](01-chuan-bi/stab-01-moi-truong.md) | STAB-00 | NFR-STAB-01, NFR-STAB-02, NFR-STAB-03, NFR-STAB-04 | [4 phép kiểm](../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md) | 2–4 |
| [STAB-02 — Sửa Login/Register và xử lý phiên](02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) | STAB-01 | AC-STAB-01, AC-STAB-02 | [4 phép kiểm](../../docs/tests/stabilization/02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) | 2–4 |
| [STAB-03 — Sửa bố cục màn chấm bài và tên file dài](02-sua-loi-co-ban/stab-03-man-cham-bai.md) | STAB-01 | AC-STAB-13 | [4 phép kiểm](../../docs/tests/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md) | 2–4 |
| [STAB-04 — Sửa nhãn Create Class, Document và Deadline](02-sua-loi-co-ban/stab-04-nhan-form.md) | STAB-01 | AC-STAB-03, AC-STAB-04, AC-STAB-12 | [4 phép kiểm](../../docs/tests/stabilization/02-sua-loi-co-ban/stab-04-nhan-form.md) | 1–2 |
| [STAB-05 — Sửa menu Document và tên lớp dài](02-sua-loi-co-ban/stab-05-menu-ten-lop.md) | STAB-04 | AC-STAB-05, AC-STAB-06 | [4 phép kiểm](../../docs/tests/stabilization/02-sua-loi-co-ban/stab-05-menu-ten-lop.md) | 3–5 |
| [STAB-06 — Thiết kế hợp đồng và thử migration](03-du-lieu-api/stab-06-hop-dong-va-migration.md) | STAB-01 | AC-STAB-08, AC-AS-GLOBAL-01, AC-STAB-11, AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06 | [4 phép kiểm](../../docs/tests/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md) | 4–7 |
| [STAB-07 — Đổi sidebar, header và menu tài khoản](04-dieu-huong/stab-07-sidebar-tai-khoan.md) | STAB-02, STAB-04 | AC-NAV-01, AC-NAV-02, AC-NAV-03 | [4 phép kiểm](../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md) | 2–4 |
| [STAB-08 — Nối Quizzes và Assignments toàn cục](05-toan-cuc-stream/stab-08-quizzes-assignments.md) | STAB-06, STAB-07 | AC-STAB-08, AC-AS-GLOBAL-01 | [4 phép kiểm](../../docs/tests/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md) | 4–7 |
| [STAB-09 — Nối Stream và thời điểm Publish thật](05-toan-cuc-stream/stab-09-stream.md) | STAB-06, STAB-08 | AC-STAB-11 | [4 phép kiểm](../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md) | 3–5 |
| [STAB-10 — Triển khai backend Notifications](06-notifications/stab-10-notifications-backend.md) | STAB-06, STAB-09 | AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06 | [6 phép kiểm](../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md) | 8–14 |
| [STAB-11 — Triển khai trang Notifications và tích hợp](06-notifications/stab-11-notifications-giao-dien.md) | STAB-07, STAB-10 | AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06, AC-NAV-01, AC-NAV-03 | [6 phép kiểm](../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md) | 3–5 |
| [STAB-12 — Nghiệm thu toàn đợt và bàn giao](07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) | STAB-02, STAB-03, STAB-04, STAB-05, STAB-06, STAB-07, STAB-08, STAB-09, STAB-10, STAB-11 | Toàn bộ 20 AC và NFR-STAB-01..04 | [6 phép kiểm](../../docs/tests/stabilization/07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) | 6–10 |

Thực hiện mặc định tuần tự STAB-01..12 sau gate tài liệu STAB-00. STAB-10 cần metadata/luồng Publish ở STAB-09 để kiểm producer thật; không chỉ kiểm bằng dữ liệu giả. Các gate thành phần 06/07/10 có phạm vi riêng; toàn bộ TC/AC tích hợp phải đạt ở STAB-12.

## 4. Thời gian và phạm vi

STAB-01..12: **40–71 giờ cơ sở**, thêm 25% dự phòng khoảng **50–89 giờ**, khoảng **9–15 ngày** với 6 giờ tập trung/ngày, một người có AI hỗ trợ. Chưa gồm chờ quyết định/review và việc ở Phần B. Đánh giá lại sau STAB-01 và STAB-06 theo điều kiện thực tế; không dùng estimate gói cũ 38–60 giờ.

Mọi thay đổi API/schema dùng chung phải có hợp đồng cập nhật và quyết định cần thiết trước code phụ thuộc. Nhánh hiện có `feat/stabilization-navigation`; giữ thay đổi local và dữ liệu/server người dùng. Việc viết plan không tự khởi động STAB-01, không tự commit/push/merge.
