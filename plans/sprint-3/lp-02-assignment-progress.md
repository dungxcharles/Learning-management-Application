# LP-02 — Tiến độ theo từng Assignment

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) LP-02, AC-LP-02, §5.5, §8.3. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-06](../sprint-2/as-06-teacher-submissions.md), [AS-08](as-08-update-grade.md), [AS-09](as-09-assignment-edit-locks.md), [CL-06](../sprint-2/cl-06-late-join-access.md)
- **Đầu ra:** Teacher thấy trạng thái, thời gian, điểm và nhận xét từng học sinh.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `LP-02.01` | Dùng lại danh sách thuộc diện phải làm và kiểm quyền | Không thêm Student ngoài phạm vi hoặc vào sau hạn. |
| `LP-02.02` | Ánh xạ Submission, điểm và lượt đang xử lý | Phân biệt chưa nộp, đã nộp, đã chấm, Missing và thông báo đang xử lý theo Spec. |
| `LP-02.03` | Lấy Submitted At, điểm và Feedback từ nguồn chấm hiện hành | Sửa điểm phản ánh ngay trong bảng khi tải dữ liệu. |
| `LP-02.04` | Dựng bảng tiến độ Assignment | Teacher thấy trạng thái và đúng thông tin cho từng dòng. |

## Điều kiện hoàn tất

Tiến độ dùng cùng dữ liệu bài nộp và trạng thái với màn hình chấm.
