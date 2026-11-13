# QZ-04 — Bắt đầu và tiếp tục lượt Quiz

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-04, AC-QZ-04, §11.2, §11.3, §11.5. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-03](qz-03-publish-quiz.md), [CL-04](../sprint-1/cl-04-leave-remove-member.md)
- **Đầu ra:** Một Attempt cho mỗi học sinh và Quiz, tiếp tục được khi tải lại.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-04.01` | Kiểm lớp, Joined At với hạn hiện hành và PUBLISHED trước khi tạo lượt | Route bắt đầu áp dụng điều kiện của CL-06 từ đầu. Việc lọc và kiểm đồng nhất trên các route còn lại nằm ở case CL-06. |
| `QZ-04.02` | Chốt giao dịch tạo lượt dùng chung với khóa sửa Quiz và xóa thành viên | Không tạo Attempt từ dữ liệu lớp hoặc đề đã mất hiệu lực. |
| `QZ-04.03` | Tạo Attempt với Start Time và Effective End Time từ server | Thời gian kết thúc lấy mốc sớm hơn giữa Deadline và Start Time cộng Time Limit. |
| `QZ-04.04` | Dùng ràng buộc duy nhất và trả Attempt đã có khi yêu cầu tạo lặp | Hai tab tiếp tục đúng cùng lượt. |
| `QZ-04.05` | Định tuyến theo trạng thái và thời gian còn lại | Lượt mở có thể tiếp tục, lượt hết giờ chờ thu hoặc xem kết quả. |

## Điều kiện hoàn tất

Hai yêu cầu đồng thời dùng cùng Attempt, lượt đã nộp không được làm lại.
