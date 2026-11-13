# CL-05 — Xóa lớp rỗng

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-05, AC-CL-05, §8.4. [API](../../docs/api.md) · [ERD](../../docs/erd.md).
- **Cần trước:** [CL-01](cl-01-create-class.md), [CL-02](cl-02-class-views.md), [CL-04](cl-04-leave-remove-member.md)
- **Đầu ra:** Teacher xóa lớp đủ điều kiện từ trang quản lý.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-05.01` | Đối chiếu bốn nhóm dữ liệu và ràng buộc FK | Có phép kiểm cho từng lý do chặn. |
| `CL-05.02` | Kiểm chủ lớp và đánh giá điều kiện trong giao dịch xóa | Lớp rỗng được xóa, lớp có dữ liệu trả 409. |
| `CL-05.03` | Dùng hộp thoại xác nhận và làm mới danh sách | Teacher thấy lớp đã mất hoặc biết lý do bị chặn. |
| `CL-05.04` | Kiểm phản hồi và bảo toàn dữ liệu phụ thuộc | Không xóa dây chuyền dữ liệu của lớp. |

## Điều kiện hoàn tất

Bất kỳ thành viên, tài liệu, Quiz hay Assignment kể cả nháp đều chặn xóa.
