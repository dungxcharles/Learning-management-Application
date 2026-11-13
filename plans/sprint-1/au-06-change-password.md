# AU-06 — Đổi mật khẩu và thay phiên

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) AU-06, AC-AU-06. [API](../../docs/api.md).
- **Cần trước:** [AU-03](au-03-session-logout.md), [AU-05](au-05-profile.md)
- **Đầu ra:** Luồng đổi mật khẩu và phát hành JWT mới cho phiên hiện tại.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-06.01` | Đối chiếu mật khẩu hiện tại và xác nhận mật khẩu mới | Request sai không thay đổi tài khoản. |
| `AU-06.02` | Băm mật khẩu mới và tăng tokenVersion trong cùng giao dịch | Hash và phiên đổi cùng nhau khi lưu thành công. |
| `AU-06.03` | Cấp JWT mới theo tokenVersion mới | Phiên hiện tại tiếp tục được dùng ngay sau đổi mật khẩu. |
| `AU-06.04` | Nối form đổi mật khẩu và thay token phía frontend | Dữ liệu phiên chỉ đổi khi nhận phản hồi thành công. |
| `AU-06.05` | Đối chiếu đăng nhập bằng mật khẩu cũ/mới và truy cập bằng JWT cũ/mới | Xác nhận cả tài khoản lẫn phiên phản ánh lần đổi. |

## Điều kiện hoàn tất

Mật khẩu cũ và token cũ hết hiệu lực, phiên hiện tại dùng được JWT mới.
