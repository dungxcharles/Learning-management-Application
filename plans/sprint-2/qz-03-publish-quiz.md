# QZ-03 — Giao Quiz

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-03, AC-QZ-03, AC-QZ-02, §8.2. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-02](qz-02-quiz-questions.md)
- **Đầu ra:** Teacher chuyển Quiz hợp lệ sang PUBLISHED.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-03.01` | Kiểm chủ lớp và trạng thái nháp | Chỉ Quiz phù hợp được xét để giao. |
| `QZ-03.02` | Kiểm hạn tương lai, thời lượng và số câu | Lỗi cấu hình trả về đúng trường. |
| `QZ-03.03` | Kiểm bốn lựa chọn và một đáp án đúng trên từng câu | Teacher biết câu nào còn thiếu. |
| `QZ-03.04` | Chuyển trạng thái trong giao dịch và làm mới danh sách | Teacher thấy đã giao, Student đủ điều kiện thấy bài. |
| `QZ-03.05` | Nối nút giao và thông báo validation | Giáo viên sửa được dữ liệu thiếu ngay trên màn hình. |

## Điều kiện hoàn tất

Quiz thiếu cấu hình bị chặn, Quiz hợp lệ hiển thị theo quyền và điều kiện vào lớp.
