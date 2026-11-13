# CL-02 — Danh sách, chi tiết và sửa lớp

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-02, AC-CL-02, §4. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-01](cl-01-create-class.md), [CL-03](cl-03-join-class.md)
- **Đầu ra:** Teacher quản lý lớp sở hữu, Student xem lớp tham gia.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-02.01` | Tách truy vấn danh sách theo chủ lớp và tư cách thành viên | Mỗi tài khoản chỉ nhận danh sách đúng phạm vi. |
| `CL-02.02` | Tạo payload chi tiết theo vai trò | Chỉ Teacher sở hữu thấy mã và danh sách thành viên. |
| `CL-02.03` | Cập nhật tên và mô tả lớp với kiểm quyền Teacher | Thông tin mới phản ánh ở cả danh sách và chi tiết. |
| `CL-02.04` | Dựng trang lớp và điều hướng theo vai trò | Student thấy tên Teacher và thông tin chung, Teacher có thao tác sửa và quản lý thành viên. |

## Điều kiện hoàn tất

Hai vai trò thấy đúng lớp và đúng trường dữ liệu theo quyền.
