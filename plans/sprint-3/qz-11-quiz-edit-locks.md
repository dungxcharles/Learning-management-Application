# QZ-11 — Sửa, xóa và gia hạn Quiz

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-11, AC-QZ-11, §11.3, §11.14. [API](../../docs/api.md).
- **Cần trước:** [QZ-04](../sprint-2/qz-04-start-resume-attempt.md), [QZ-07](../sprint-2/qz-07-auto-submit.md), [QZ-10](../sprint-2/qz-10-quiz-results.md), [CL-06](../sprint-2/cl-06-late-join-access.md)
- **Đầu ra:** Teacher sửa hoặc xóa theo trạng thái, gia hạn không mở lại lượt đã chốt.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-11.01` | Đối chiếu các trường được sửa trước và sau Attempt đầu tiên | Có cùng quy tắc cho editor, thao tác xóa và backend. |
| `QZ-11.02` | Áp dụng lại khóa giao dịch đã dùng ở QZ-04 | Sửa/xóa không vượt qua Attempt vừa được tạo. |
| `QZ-11.03` | Xử lý gia hạn chỉ khi thỏa điều kiện của QZ-11 | Hạn mới lớn hơn hạn cũ với Quiz còn mở đã có Attempt. |
| `QZ-11.04` | Tính lại Effective End Time cho Attempt đang mở | Không vượt Start Time cộng Time Limit, giữ lượt SUBMITTED đã chốt. |
| `QZ-11.05` | Cập nhật giao diện sửa, xóa và gia hạn | Các trường khóa rõ ràng, 409 kích hoạt làm mới dữ liệu. |
| `QZ-11.06` | Đối chiếu danh sách Student và điều kiện mở chi tiết sau khi đổi hạn | Truy cập và công bố đáp án cùng dùng Deadline hiện hành. |

## Điều kiện hoàn tất

Có Attempt thì khóa thay đổi cấu trúc và xóa, chỉ gia hạn khi còn mở.
