# CL-06 — Lọc bài theo thời điểm tham gia lớp

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-06, AC-CL-06, §5.5. [API](../../docs/api.md) · [ERD](../../docs/erd.md).
- **Cần trước:** [CL-03](../sprint-1/cl-03-join-class.md), [DOC-03](../sprint-1/doc-03-download-document.md), [QZ-04](qz-04-start-resume-attempt.md), [AS-02](as-02-publish-assignment.md), [AS-03](as-03-first-submission.md)
- **Đầu ra:** Quy tắc học sinh vào muộn áp dụng cho truy cập và thống kê.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `CL-06.01` | Dùng Joined At và Deadline hiện hành để xác định diện phải làm | Có cùng tiêu chí cho danh sách, truy cập và thống kê. |
| `CL-06.02` | Lọc danh sách Quiz của Student theo PUBLISHED và thời điểm vào lớp | Quiz đóng trước khi học sinh vào không xuất hiện. |
| `CL-06.03` | Áp dụng cùng điều kiện vào route chi tiết và bắt đầu Quiz | Link trực tiếp không bỏ qua điều kiện. |
| `CL-06.04` | Đối chiếu quyền nộp Assignment và truy cập tài liệu | Bài đóng trước lúc tham gia không tính thiếu, tài liệu lớp vẫn tải được theo quyền. |
| `CL-06.05` | Bàn giao quy tắc lọc cho LP-01 đến LP-03 | Thống kê dùng Deadline hiện hành, kể cả sau thay đổi hạn hợp lệ. |

## Điều kiện hoàn tất

Quiz còn hạn truy cập được, Quiz đã đóng trước lúc vào lớp bị ẩn và không tính thiếu.
