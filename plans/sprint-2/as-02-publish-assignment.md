# AS-02 — Giao Assignment và mở đề cho Student

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-02, AC-AS-02, AS-01, §4. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-01](as-01-draft-assignment.md)
- **Đầu ra:** Student đọc đề và tải file đính kèm sau khi Teacher giao.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-02.01` | Kiểm Teacher, trạng thái, tiêu đề, Instructions và Deadline | Bài chưa đủ điều kiện không đổi trạng thái. |
| `AS-02.02` | Chuyển sang PUBLISHED trong giao dịch | Danh sách của Student chỉ nhận bài đã giao. |
| `AS-02.03` | Trả nội dung đề, hạn và trạng thái của Student hiện tại | Payload không chứa bài nộp của học sinh khác. |
| `AS-02.04` | Bảo vệ tải file đề theo quyền lớp và trạng thái | Student nhận đúng file đề nếu có. |
| `AS-02.05` | Nối nút giao, danh sách và trang chi tiết | Teacher và Student thấy trạng thái phù hợp với vai trò. |

## Điều kiện hoàn tất

Chỉ thành viên thấy bài đã giao và trạng thái cá nhân của mình.
