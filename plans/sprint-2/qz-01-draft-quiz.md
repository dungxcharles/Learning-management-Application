# QZ-01 — Tạo Quiz nháp

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-01, AC-QZ-01, §8.2. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-02](../sprint-1/cl-02-class-views.md), [AU-04](../sprint-1/au-04-access-control.md), [UI-01](../sprint-1/ui-01-shared-ui.md)
- **Đầu ra:** Teacher lưu và mở lại Quiz nháp theo lớp.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-01.01` | Ánh xạ Quiz theo lớp và trạng thái DRAFT | Trạng thái ban đầu và quan hệ lớp được lưu nhất quán. |
| `QZ-01.02` | Chốt payload nháp và kiểm tiêu đề | Lưu được khi chưa có hạn, thời lượng hoặc câu hỏi. |
| `QZ-01.03` | Tách truy vấn Teacher và Student | Mọi route phía Student lọc bản nháp trước khi trả dữ liệu. |
| `QZ-01.04` | Nối form tạo và danh sách Quiz của Teacher | Bản nháp xuất hiện trong đúng lớp. |

## Điều kiện hoàn tất

Chỉ tiêu đề bắt buộc khi lưu nháp, Student không thấy hoặc mở được nháp.
