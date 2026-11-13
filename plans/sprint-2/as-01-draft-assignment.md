# AS-01 — Tạo Assignment nháp và đính kèm đề

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-01, AC-AS-01, §5.3. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-02](../sprint-1/cl-02-class-views.md), [AU-04](../sprint-1/au-04-access-control.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md), [UI-01](../sprint-1/ui-01-shared-ui.md)
- **Đầu ra:** Teacher tạo bản nháp, nhập hướng dẫn/hạn và tùy chọn file đề.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-01.01` | Ánh xạ Assignment vào lớp của Teacher | Bản mới có trạng thái DRAFT. |
| `AS-01.02` | Tạo validation khác nhau cho lưu nháp và sẵn sàng giao | Lưu được nháp chỉ có tiêu đề. |
| `AS-01.03` | Lưu file đề tùy chọn qua kho dùng chung | Chỉ PDF và DOCX hợp lệ được tham chiếu. |
| `AS-01.04` | Nối form tạo nháp và phản hồi lỗi | Teacher mở lại nháp và thấy dữ liệu đã lưu. |

## Điều kiện hoàn tất

Nháp chỉ cần tiêu đề, file đề nếu có tuân theo giới hạn và định dạng của AS.
