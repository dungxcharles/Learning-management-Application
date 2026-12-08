# Kết quả nghiệm thu hiện hành — STAB

[Test theo task](README.md) · [Quy tắc thực hiện](../../../plans/stabilization/execution-rules.md) · [Evidence lịch sử](../../../evidence/stabilization.md)

Đây là nơi giữ kết quả hiện hành của bộ test. File test định nghĩa expected; evidence giữ actual và log từng lần. Chỉ cập nhật Đạt khi đủ mọi kiểm/biến thể bắt buộc và có bằng chứng đúng source/build. Không đạt/Chưa chạy/skipped đều không cho qua. Mỗi GATE phải có kết quả riêng trong evidence; cột tổng task không thay log đó.

Các lượt thực hiện từ mốc duyệt 07/12/2026 còn phải đủ [ảnh trước–sau, báo cáo từng bước và CURRENT](../../../plans/stabilization/evidence-rules.md). Dẫn tới report.md của đúng step/run ở cột bằng chứng. Test đã chạy đạt phải giữ kết quả thực; nếu thiếu ảnh/log hoặc bàn giao, ghi rõ phần thiếu và chưa chốt step/task Đạt. Cột Đã đạt chỉ đếm GATE đủ cả kiểm và bằng chứng. Dòng STAB-00 bên dưới là kết quả tài liệu trước mốc áp dụng quy chuẩn ảnh, không phải lượt ứng dụng mới có ảnh trước–sau.

Lượt cập nhật quy chuẩn được [kiểm ở mức tài liệu](../../../evidence/stabilization.md#stab-evidence-standard-20261207); không tạo kết quả ứng dụng hoặc báo cáo step hồi tố.

## 1. Kết quả theo task

| Task | Số kiểm bắt buộc | Đã đạt | Trạng thái | Actual / bằng chứng hoặc điều kiện còn thiếu |
|---|---:|---:|---|---|
| [STAB-00](stab-00-chuan-bi-tai-lieu.md) | 5 | 5 | Đạt | Kiểm tài liệu 07/12/2026: cấu trúc, truy vết, ranh giới nghiệm thu và quy tắc dừng hỏi. [Actual từng GATE](../../../evidence/stabilization.md#stab-plan-20261207); không phải test ứng dụng. |
| [STAB-01](01-chuan-bi/stab-01-moi-truong.md) | 4 | 4 | Đạt | Run-02: đúng nguồn/tài nguyên, fixture, build/runtime/proxy/login và baseline có bằng chứng. [4 báo cáo từng step](../../../evidence/stabilization/STAB-01/README.md); run-01 giữ lịch sử, chưa sửa bug. |
| [STAB-02](02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) | 4 | 4 | Đạt | GATE-STAB-02-01..04 và AUTH-01..05 Đạt, đủ hồ sơ: [step01](../../../evidence/stabilization/STAB-02/STAB-02.01/run-01/report.md), [step02](../../../evidence/stabilization/STAB-02/STAB-02.02/run-01/report.md), [step03](../../../evidence/stabilization/STAB-02/STAB-02.03/run-01/report.md), [step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md). Hồi quy step04: browser 14/14, API 12/12 (24 request),frontend 64/64 gồm 9 auth, build Đạt; Teacher/Student login/logout/login, Profile và 401/403/cache đúng; [Word 4/4 trang headless](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/document-validation.json), [bàn giao](../../../evidence/stabilization.md#stab02-step04-20261208). Source không đổi; User 4→4 sau thêm 1 Student fixture, account ngoài fixture giữ nguyên. Backend không đổi/full suite BE không chạy lại. |
| [STAB-03](02-sua-loi-co-ban/stab-03-man-cham-bai.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-04](02-sua-loi-co-ban/stab-04-nhan-form.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-05](02-sua-loi-co-ban/stab-05-menu-ten-lop.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-06](03-du-lieu-api/stab-06-hop-dong-va-migration.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-07](04-dieu-huong/stab-07-sidebar-tai-khoan.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-08](05-toan-cuc-stream/stab-08-quizzes-assignments.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-09](05-toan-cuc-stream/stab-09-stream.md) | 4 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-10](06-notifications/stab-10-notifications-backend.md) | 6 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-11](06-notifications/stab-11-notifications-giao-dien.md) | 6 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-12](07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) | 6 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |

## 2. Nghiệm thu 20 AC ứng dụng

Các kết quả tài liệu STAB-00 không phải PASS sản phẩm. TC-STAB-BASE-01 Đạt setup/khảo sát tại run-02; AUTH-01..05 đã hồi quy Đạt trên cùng source/build ở STAB-02.04, đủ 4/4 GATE và báo cáo từng step. **AC-STAB-01 và AC-STAB-02 Đạt (2/20 AC); còn 18 AC ứng dụng chưa nghiệm thu.** Các TC tính năng khác chưa có kết quả nghiệm thu. Tổng 13/59 kiểm đã chốt gồm tài liệu/setup, không phải tỷ lệ sản phẩm.

| AC | Trạng thái | Bằng chứng / điều kiện |
|---|---|---|
| AC-STAB-01 | Đạt | AUTH-01..04 và toàn task STAB-02 đủ 4/4 GATE; [hồi quy step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md): hai lỗi Login, thử lại,401/403/cache, Teacher/Student login/logout/login và Profile đều Đạt; browser/API/test/build và Word đã kiểm đủ. |
| AC-STAB-02 | Đạt | AUTH-05 và toàn task STAB-02 đủ 4/4 GATE; [hồi quy step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md): duplicate thường/hoa-thường tiếng Anh đúng Username, giữ form, không thêm User; trống/mismatch đúng. |
| AC-STAB-03 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-04 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-05 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-06 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-12 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-13 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NAV-01 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NAV-02 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NAV-03 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-08 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-AS-GLOBAL-01 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-STAB-11 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-01 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-02 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-03 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-04 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-05 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-06 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |

## 3. Mẫu kết quả chi tiết trong evidence

```text
Thời điểm / người thực hiện:
Task/step và GATE/TC/biến thể:
Branch/commit + diff/build:
Môi trường và fixture/mốc thời gian:
Lệnh hoặc thao tác:
Expected:
Actual:
Trạng thái: Đạt / Không đạt / Chưa chạy
Log/ảnh:
Report.md và thư mục task/step/run:
Ảnh trước / ảnh sau và điều kiện đối chiếu:
Đủ điều kiện qua step chưa / phần thiếu:
CURRENT/results/evidence đã cập nhật:
Quyết định đang chờ hoặc kết quả kiểm lại sau quyết định:
```

Không ghi N/A để vượt kiểm bắt buộc. Nếu phạm vi cần đổi, hỏi và chờ yêu cầu được chốt rồi cập nhật spec/plan/test liên quan; không tự nới điều kiện. B07/B09/B10 chỉ ghi rút khỏi đợt ở spec, không tính là lỗi đã sửa.
