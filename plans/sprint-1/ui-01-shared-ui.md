# UI-01 — Layout, định tuyến và trạng thái dùng chung

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §9.1–9.5, NFR-09. [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [SET-03](set-03-app-startup.md)
- **Đầu ra:** Khung giao diện dùng chung cho các trang Teacher và Student.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `UI-01.01` | Lập bản đồ route công khai, route theo vai trò và route trong lớp | Chốt tên route và nơi gắn trang module. |
| `UI-01.02` | Dựng layout, điều hướng và vùng nội dung theo mockup | Khung điều hướng theo ngữ cảnh lớp dùng lại được. |
| `UI-01.03` | Định nghĩa cách hiển thị loading, dữ liệu rỗng và lỗi từng trường | Form có nhãn và giữ được dữ liệu hợp lệ khi gửi lỗi. |
| `UI-01.04` | Dựng hành vi hộp thoại xác nhận và thông báo kết quả | Các màn hình xóa và nộp bài có thành phần chung để gọi. |
| `UI-01.05` | Thống nhất cách trình bày 401, 403 và 409 với AU-03/AU-04 | Xác định nơi chuyển trang, nơi báo thiếu quyền và nơi làm mới dữ liệu. |
| `UI-01.06` | Rà layout ở hai ngưỡng hiển thị của Spec | Các thành phần chung đọc được và dùng cả nhãn chữ lẫn màu cho trạng thái. |

## Điều kiện hoàn tất

Các module có layout, router, form và cách báo trạng thái thống nhất theo §9.
