# AU-04 — Phân quyền tài nguyên ở backend

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §4, AU-04, AC-AU-04, NFR-02. [API](../../docs/api.md).
- **Cần trước:** [AU-02](au-02-login.md)
- **Đầu ra:** Cơ chế xác thực và kiểm quyền dùng chung cho từng module.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AU-04.01` | Xác định danh sách route công khai và route yêu cầu phiên | Đăng ký/đăng nhập hoạt động cùng cơ chế bảo vệ mặc định. |
| `AU-04.02` | Xác thực chữ ký, hạn và tokenVersion của JWT | Backend dựng danh tính từ tài khoản đã xác minh. |
| `AU-04.03` | Chuẩn hóa xử lý 401 và 403 theo hợp đồng | Các module nhận đúng mã và cấu trúc phản hồi. |
| `AU-04.04` | Xác định điểm kiểm vai trò, chủ lớp, tư cách thành viên và chủ bài nộp | Có cơ chế dùng lại và vị trí gắn kiểm quyền ở từng tài nguyên. |
| `AU-04.05` | Gắn cơ chế vào route đã có, sau đó áp dụng tại từng case khi thêm route | Tầng API và tải file có cùng yêu cầu kiểm quyền. |

## Điều kiện hoàn tất

Người thiếu phiên nhận 401, người có phiên sai quyền nhận 403 và không nhận dữ liệu.
