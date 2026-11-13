# AS-10 — Xóa Assignment chưa có Submission

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-10, AC-AS-10, §8.4, §11.4. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-03](../sprint-2/as-03-first-submission.md), [AS-06](../sprint-2/as-06-teacher-submissions.md)
- **Đầu ra:** Teacher xóa bài không có bài nộp.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-10.01` | Xác minh Teacher chủ lớp và điều kiện xóa | Bài có bất kỳ Submission nào bị chặn. |
| `AS-10.02` | Áp dụng cùng quy tắc giao dịch đã chốt với AS-03 | Nếu nộp đã được ghi, xóa trả 409; nếu xóa trước, không tạo Submission mồ côi. |
| `AS-10.03` | Dọn file đề sau khi xóa thành công | API không còn tải file của bài đã xóa. |
| `AS-10.04` | Nối xác nhận xóa và cập nhật danh sách | Người dùng thấy lý do xóa thất bại nếu trạng thái vừa đổi. |

## Điều kiện hoàn tất

Xóa thành công khi không có Submission, xóa cạnh tranh với nộp không làm mất bài nộp hợp lệ.
