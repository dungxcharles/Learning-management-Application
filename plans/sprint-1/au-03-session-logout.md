# AU-03 — Khôi phục phiên và đăng xuất

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) AU-03, AC-AU-03. [API](../../docs/api.md).
- **Cần trước:** [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md)
- **Đầu ra:** Phiên qua reload và đăng xuất vô hiệu hóa token cũ.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-03.01` | Đọc lại phiên khi tải trang và đối chiếu với backend | Khôi phục người dùng và đúng route khi JWT còn hợp lệ. |
| `AU-03.02` | Xử lý JWT hết hạn hoặc tokenVersion lệch | Dọn trạng thái đăng nhập và chuyển về trang đăng nhập. |
| `AU-03.03` | Thực hiện logout tăng tokenVersion theo tài khoản | JWT đã phát hành trước logout không còn hợp lệ. |
| `AU-03.04` | Nối nút logout và xử lý phản hồi | Trạng thái trình duyệt đổi sau khi server xác nhận hoặc phản hồi phiên đã hết. |
| `AU-03.05` | Đối chiếu một JWT cũ sau logout với route riêng tư | Backend trả 401 ngay cho token cũ. |

## Điều kiện hoàn tất

Reload giữ phiên hợp lệ và token cũ bị từ chối sau logout.
