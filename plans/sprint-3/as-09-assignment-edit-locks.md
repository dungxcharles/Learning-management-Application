# AS-09 — Sửa Assignment và gia hạn theo trạng thái

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-09, AC-AS-09, §5.5. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-07](as-07-grade-submission.md), [AS-04](../sprint-2/as-04-replace-submission.md)
- **Đầu ra:** Teacher chỉ sửa trường và Deadline được phép theo tình trạng nộp/chấm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-09.01` | Lập bảng trường được sửa theo số Submission và Graded | Các giới hạn rõ cho backend và form. |
| `AS-09.02` | Áp dụng kiểm tra trong giao dịch sửa | Request stale không bỏ qua khóa khi bài vừa có Submission hoặc điểm. |
| `AS-09.03` | Xử lý thay hoặc bỏ file đề ở trạng thái cho phép | Dùng lại dịch vụ lưu file và giữ file cũ nếu thao tác thất bại. |
| `AS-09.04` | Áp dụng đổi hạn theo điều kiện của AS-09 và cập nhật diện phải làm | Không rút ngắn hạn khi đã có bài nộp. Nếu cần hỗ trợ mở lại bài đã đóng, đối chiếu quyết định với người phụ trách trước khi xác định hành vi. |
| `AS-09.05` | Nối form và phản hồi 409 | UI phản ánh trường đang khóa và làm mới khi dữ liệu thay đổi. |

## Điều kiện hoàn tất

Có bài nộp thì khóa hướng dẫn và file đề, có bài đã chấm thì khóa đổi hạn.
