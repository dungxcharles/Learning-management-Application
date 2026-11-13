# QZ-07 — Hết giờ, ân hạn và tự thu

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-07, AC-QZ-07, §5.2, §8.2, §11.6, §11.8. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-06](qz-06-autosave-recovery.md), [QZ-08](qz-08-manual-submit.md), [QZ-09](qz-09-score-quiz.md)
- **Đầu ra:** Server tự chốt bài theo autosave và giao diện chuyển sang chờ kết quả.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-07.01` | Trả Effective End Time để giao diện đếm và khóa ở 00:00 | UI khóa chọn đáp án và xác nhận nộp ở đúng mốc. |
| `QZ-07.02` | Ghi nhận thời điểm nhận và theo dõi yêu cầu lưu/nộp đúng hạn | Request đến hết mốc cộng 5 giây được giải quyết trước tự thu. |
| `QZ-07.03` | Tách điều kiện tự thu thành logic chung cho job và API đọc | Không tự chốt trong ân hạn hoặc khi request hợp lệ còn đang xử lý. |
| `QZ-07.04` | Khóa Attempt đang mở rồi chấm bộ đáp án đã autosave | Chỉ chốt một lần, Submit Time bằng Effective End Time. |
| `QZ-07.05` | Nối màn hình chờ và lấy kết quả sau khi server chốt | Đóng trình duyệt hay mất kết nối không làm mất đường tự thu. |

## Điều kiện hoàn tất

Cả job và API đọc chỉ tự thu sau ân hạn và xử lý xong yêu cầu đúng hạn.
