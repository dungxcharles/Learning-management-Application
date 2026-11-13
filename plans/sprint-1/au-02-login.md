# AU-02 — Đăng nhập và cấp JWT

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) AU-02, AC-AU-02, §5.1, §10.2. [API](../../docs/api.md).
- **Cần trước:** [AU-01](au-01-register.md)
- **Đầu ra:** API đăng nhập, JWT và trang vào theo vai trò.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-02.01` | Chuẩn hóa username và truy vấn tài khoản | Dùng cùng quy tắc nhận dạng như đăng ký. |
| `AU-02.02` | Đối chiếu mật khẩu với hash BCrypt | Chỉ thông tin hợp lệ đi đến bước cấp JWT. |
| `AU-02.03` | Ký JWT với thời hạn và các claim của AU-02 | Token chứa userId, username, role, tokenVersion theo tài khoản hiện tại. |
| `AU-02.04` | Nối form đăng nhập với API và lưu thông tin phiên theo cơ chế chung | Xử lý được thành công, 401 và trạng thái đang gửi. |
| `AU-02.05` | Định tuyến theo role trong phiên | Teacher vào lớp sở hữu, Student vào danh sách lớp tham gia. |

## Điều kiện hoàn tất

Teacher và Student đến đúng trang, thông tin sai trả 401.
