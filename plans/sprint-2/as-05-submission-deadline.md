# AS-05 — Xử lý hết hạn và trạng thái Missing

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-05, AC-AS-05, §5.2, §8.3, §11.9. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-04](as-04-replace-submission.md)
- **Đầu ra:** Quy tắc chung chặn file đến trễ và phân biệt đang xử lý với Missing.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-05.01` | Áp dụng cùng phép so sánh thời điểm nhận đủ file với Deadline cho nộp và thay | Trả DEADLINE_EXCEEDED nếu đến sau hạn. |
| `AS-05.02` | Phân biệt request đúng hạn chưa hoàn tất với request đến trễ | Qua hạn không hủy lượt đã đến đúng hạn. |
| `AS-05.03` | Tính trạng thái theo diện phải làm, Submission và lượt đang xử lý | Chưa có điểm hiển thị dấu gạch ngang. |
| `AS-05.04` | Gắn trạng thái và lỗi ở trang bài tập | Học sinh thấy đang xử lý hoặc Missing đúng lúc. |

## Điều kiện hoàn tất

Nhận đủ file sau hạn trả 400, chỉ hiện Missing khi không có Submission và không còn lượt đúng hạn đang xử lý.
