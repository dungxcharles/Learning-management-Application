# AS-03 — Nộp Assignment lần đầu

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-03, AC-AS-03, §5.2, §11.4–11.5. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-02](as-02-publish-assignment.md), [CL-04](../sprint-1/cl-04-leave-remove-member.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md)
- **Đầu ra:** Student nộp đúng một file, ghi thời điểm nhận đủ file.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-03.01` | Chốt multipart, thời điểm ghi nhận đủ file và phản hồi nộp | Submitted At dùng giờ server nhận đủ file. Áp dụng kiểm hạn ngay trong case này, còn AS-05 hoàn thiện trạng thái sau hạn. |
| `AS-03.02` | Kiểm thành viên, bài PUBLISHED, định dạng và dung lượng | File sai hoặc request ngoài quyền không tạo bản ghi. |
| `AS-03.03` | Thiết lập cách nhận diện lượt đúng hạn đang xử lý dùng chung với AS-04/05/07 | Các luồng đọc và chấm biết khi nào cần đợi hoàn tất. |
| `AS-03.04` | Ghi file và bản ghi trong ranh giới giao dịch đã chốt với CL-04/AS-10 | Không có bản ghi trùng hoặc bài nộp vào lớp/bài đã bị xóa. |
| `AS-03.05` | Nối form chọn file và trạng thái nộp | Sau thành công UI hiển thị thời điểm server nhận đủ file. |

## Điều kiện hoàn tất

File đến đúng hạn được ghi nhận kể cả lưu xong sau hạn, mỗi Student chỉ có một Submission cho bài.
