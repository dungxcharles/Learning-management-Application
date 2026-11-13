# QZ-08 — Nộp thủ công theo đáp án trên màn hình

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-08, AC-QZ-08, §5.2, §11.7. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-06](qz-06-autosave-recovery.md), [QZ-09](qz-09-score-quiz.md)
- **Đầu ra:** Nút Nộp gửi toàn bộ bộ đáp án hiện hành và chốt bài.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-08.01` | Chốt payload nộp gồm toàn bộ lựa chọn và cách biểu diễn câu bỏ trống | Backend hiểu payload là ảnh chụp toàn lượt tại lúc xác nhận. |
| `QZ-08.02` | Xác minh chủ Attempt, thời điểm nhận và quan hệ giữa câu hỏi với lựa chọn | Request sai hoặc đến ngoài ân hạn không đổi dữ liệu đã lưu. |
| `QZ-08.03` | Chốt giao dịch thay bộ đáp án, chấm và chuyển SUBMITTED | Submit Time lấy thời điểm backend nhận yêu cầu hợp lệ. |
| `QZ-08.04` | Dùng trạng thái đã chốt để xử lý nộp lặp và autosave đến muộn | Điểm và đáp án giữ nguyên sau lần nộp thành công đầu tiên. |
| `QZ-08.05` | Nối hộp thoại xác nhận, đếm câu trống và gửi ngay bộ đáp án đang hiện | UI gửi được cả lựa chọn chưa được autosave xác nhận. |
| `QZ-08.06` | Xử lý phản hồi bị mất sau khi nộp bằng cách đọc trạng thái Attempt | Hiện kết quả nếu đã nộp, hoặc tiếp tục theo thời gian còn lại. |

## Điều kiện hoàn tất

Nếu autosave còn A và màn hình đang là B khi xác nhận, kết quả chấm theo B.
