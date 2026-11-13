# AU-01 — Đăng ký tài khoản

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §5.1, AU-01, AC-AU-01, NFR-01. [API](../../docs/api.md).
- **Cần trước:** [SET-03](set-03-app-startup.md), [UI-01](ui-01-shared-ui.md)
- **Đầu ra:** API và form tạo tài khoản Teacher hoặc Student.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-01.01` | Đối chiếu trường nhập, response và lỗi đăng ký trong hợp đồng API | Chốt mapping lỗi theo trường cho frontend. |
| `AU-01.02` | Ánh xạ User và ràng buộc username duy nhất | Xác định nơi chuẩn hóa username chữ thường và xử lý trùng kể cả request đồng thời. |
| `AU-01.03` | Kiểm trường bắt buộc, vai trò và hai mật khẩu khớp | Request sai trả lỗi theo §5.1. |
| `AU-01.04` | Băm mật khẩu bằng BCrypt, lưu tài khoản và dựng response an toàn | Có tài khoản hợp lệ với đúng vai trò. |
| `AU-01.05` | Dựng form đăng ký và nối API | Người dùng nhập đủ trường, thấy lỗi đúng chỗ và chuyển sang đăng nhập khi thành công. |
| `AU-01.06` | Đối chiếu dữ liệu lưu và phản hồi của API với AC-AU-01 | Có căn cứ cho tính duy nhất, xác nhận mật khẩu và an toàn dữ liệu. |

## Điều kiện hoàn tất

AC-AU-01 đạt và dữ liệu trả về không chứa mật khẩu hay hash.
