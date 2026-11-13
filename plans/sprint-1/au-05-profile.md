# AU-05 — Xem và cập nhật hồ sơ

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) AU-05, AC-AU-05, §5.1. [API](../../docs/api.md).
- **Cần trước:** [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md)
- **Đầu ra:** Trang hồ sơ đọc username, vai trò và cập nhật tên hiển thị.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-05.01` | Đọc hồ sơ theo danh tính phiên | Response chứa đúng các trường hồ sơ được phép. |
| `AU-05.02` | Giới hạn payload cập nhật và kiểm Display Name | Username và role không đổi kể cả khi có trường ngoài phạm vi. |
| `AU-05.03` | Cập nhật tên hiển thị cho người dùng hiện tại | Dữ liệu hồ sơ sau lưu phản ánh tên mới. |
| `AU-05.04` | Nối màn hình hồ sơ, trường chỉ đọc và form sửa tên | Người dùng thấy kết quả lưu và lỗi trường khi cần. |

## Điều kiện hoàn tất

Chỉ Display Name có thể thay đổi.
