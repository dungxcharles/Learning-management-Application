# CL-01 — Tạo lớp và sinh mã tham gia

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-01, AC-CL-01, §5.1. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md)
- **Đầu ra:** Teacher tạo lớp từ giao diện và nhận mã tham gia duy nhất.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-01.01` | Chốt payload tạo lớp và metadata trả về | Form biết trường bắt buộc và nơi hiển thị mã. |
| `CL-01.02` | Ánh xạ lớp với Teacher hiện tại | Chủ lớp lấy từ phiên đã xác minh. |
| `CL-01.03` | Sinh mã 6 ký tự và xử lý trùng dựa trên ràng buộc DB | Tạo được mã duy nhất kể cả khi có lần sinh trùng. |
| `CL-01.04` | Nối form tạo lớp, làm mới danh sách và hiển thị mã | Teacher thấy lớp vừa tạo và lấy được mã. |

## Điều kiện hoàn tất

Lớp thuộc đúng Teacher, mã hợp lệ và Student không thể tạo lớp.
