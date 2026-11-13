# AS-04 — Thay file Assignment trước hạn

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-04, AC-AS-04, NFR-05. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-03](as-03-first-submission.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md)
- **Đầu ra:** Student thay file, dữ liệu hiện hành đổi khi lần thay thành công.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-04.01` | Dùng lại điểm ghi nhận nhận đủ file và kiểm tra quyền của AS-03 | Quy tắc xét hạn giống lần nộp đầu. |
| `AS-04.02` | Xác định file hiện hành của Student và đăng ký lượt thay đang xử lý | AS-07 biết có lượt đúng hạn cần đợi. |
| `AS-04.03` | Ghi file mới trước khi đổi metadata và thời điểm nộp | Sau commit chỉ file mới còn được phục vụ qua API. |
| `AS-04.04` | Xử lý thất bại và dọn file theo STO-01 | Metadata và file cũ vẫn tải được nếu lần thay lỗi. |
| `AS-04.05` | Nối cảnh báo ghi đè và cập nhật trạng thái | UI hiển thị file và thời gian mới chỉ sau thành công. |

## Điều kiện hoàn tất

File đến trễ, sai hoặc lỗi lưu giữ nguyên file và Submitted At cũ.
