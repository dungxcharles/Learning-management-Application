# AS-07 — Chấm bài nộp hiện hành

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-07, AC-AS-07, §5.1, §5.2, §9.4. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-06](../sprint-2/as-06-teacher-submissions.md), [AS-04](../sprint-2/as-04-replace-submission.md), [AS-05](../sprint-2/as-05-submission-deadline.md)
- **Đầu ra:** Teacher ghi điểm và nhận xét trên đúng phiên bản file đã xem.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-07.01` | Đối chiếu hợp đồng API chấm và cách nhận diện phiên bản file đang xem | Frontend gửi thông tin để backend phát hiện màn hình cũ. |
| `AS-07.02` | Xác minh Teacher chủ lớp, Submission và Deadline | Chỉ bài đã nộp của lớp do Teacher sở hữu được chấm sau hạn. |
| `AS-07.03` | Kiểm lượt nộp đúng hạn đang xử lý và phiên bản file trong lúc ghi | Trả 409 khi còn lượt xử lý hoặc file đã đổi. |
| `AS-07.04` | Kiểm điểm 0–10 và tối đa hai chữ số thập phân | 7.125 trả 400, điểm 0 được lưu, Feedback được phép bỏ trống. |
| `AS-07.05` | Lưu điểm và nhận xét rồi trả Graded | Student đọc được kết quả của mình. |
| `AS-07.06` | Nối form chấm và tải lại bài khi 409 | Teacher biết cần mở lại file nào trước khi chấm. |

## Điều kiện hoàn tất

Điểm hợp lệ chỉ lưu sau hạn khi file hiện hành đã ổn định, file đổi hoặc lượt thay còn xử lý trả 409.
