# CL-03 — Tham gia lớp bằng mã

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-03, AC-CL-03, §11.1. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-01](cl-01-create-class.md), [AU-04](au-04-access-control.md)
- **Đầu ra:** Student tham gia lớp ngay bằng mã.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-03.01` | Đối chiếu lỗi mã sai, mã không tồn tại và yêu cầu tham gia lặp | Chốt phản hồi frontend dựa trên Spec và API. |
| `CL-03.02` | Chuẩn hóa mã và kiểm tra vai trò | Chỉ Student có mã hợp lệ đi đến bước ghi. |
| `CL-03.03` | Ghi thành viên và Joined At theo giờ server | Ràng buộc DB chặn tạo bản ghi trùng khi gửi đồng thời. |
| `CL-03.04` | Nối form nhập mã và cập nhật danh sách lớp | Student truy cập được lớp sau khi vào. |

## Điều kiện hoàn tất

Mã chuẩn hóa được, chỉ tạo một tư cách thành viên và lưu đúng Joined At.
