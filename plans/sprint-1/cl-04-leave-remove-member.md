# CL-04 — Rời lớp và xóa thành viên

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-04, AC-CL-04, §11.5. [API](../../docs/api.md) · [ERD](../../docs/erd.md).
- **Cần trước:** [CL-02](cl-02-class-views.md)
- **Đầu ra:** Hai luồng xóa thành viên áp dụng cùng điều kiện nghiệp vụ.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-04.01` | Đối chiếu quyền tự rời và quyền xóa của Teacher | Từng route kiểm quyền trên cùng lớp. |
| `CL-04.02` | Kiểm Attempt và Submission trong phạm vi thành viên của lớp | Hoạt động ở lớp khác không ảnh hưởng kết quả. |
| `CL-04.03` | Chốt khóa hoặc thứ tự giao dịch dùng chung với QZ-04 và AS-03 | Ghi cơ chế cho luồng xóa trước. Hai case Sprint 2 sẽ nối vào cùng cơ chế khi thêm luồng ghi. |
| `CL-04.04` | Nối thao tác trên trang lớp và làm mới khi thành công hoặc 409 | Danh sách thành viên và lớp tham gia phản ánh kết quả. |
| `CL-04.05` | Kiểm luồng rời/xóa với dữ liệu đại diện, bàn giao điểm nối Sprint 2 | Ca cạnh tranh được xác nhận lại khi các luồng ghi Attempt và Submission có thật. |

## Điều kiện hoàn tất

Xóa được khi chưa có hoạt động. Có Attempt hoặc Submission của lớp thì trả 409.
