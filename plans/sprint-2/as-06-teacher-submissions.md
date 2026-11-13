# AS-06 — Teacher xem danh sách và tải bài nộp

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-06, AC-AS-06, §11.11. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-05](as-05-submission-deadline.md), [CL-06](cl-06-late-join-access.md), [AU-04](../sprint-1/au-04-access-control.md)
- **Đầu ra:** Danh sách bài nộp theo Assignment cho Teacher chủ lớp.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-06.01` | Lấy thành viên thuộc diện nộp theo Deadline hiện hành | Danh sách có cả học sinh chưa nộp thuộc diện phải làm. |
| `AS-06.02` | Ánh xạ trạng thái, Submitted At và thông tin tải | Chỉ người đã nộp có file hiện hành. |
| `AS-06.03` | Áp dụng kiểm quyền cho danh sách và tải file trực tiếp | Teacher ngoài lớp và Student tải bài người khác không nhận dữ liệu. |
| `AS-06.04` | Nối màn hình danh sách và thao tác tải | Giáo viên xem đúng trạng thái của từng học sinh. |

## Điều kiện hoàn tất

Có trạng thái và giờ nộp, tải được đúng file hiện hành và chặn truy cập chéo.
