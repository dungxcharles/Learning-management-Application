# QZ-05 — Trộn và giữ thứ tự đề

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-05, AC-QZ-05, §8.1. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-04](qz-04-start-resume-attempt.md)
- **Đầu ra:** Thứ tự câu và lựa chọn được cố định cho từng Attempt.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-05.01` | Đọc cấu hình trộn câu và trộn lựa chọn độc lập | Mỗi cờ chỉ thay đổi phần được bật. |
| `QZ-05.02` | Tạo danh sách ID câu và ID lựa chọn khi tạo Attempt | Đủ đúng các câu và lựa chọn của đề. |
| `QZ-05.03` | Lưu thứ tự vào presentation_order cùng lần tạo lượt | Yêu cầu tiếp tục không sinh lại thứ tự. |
| `QZ-05.04` | Dựng payload làm bài từ thứ tự đã lưu | Giao diện hiện nhãn A/B/C/D theo vị trí, vẫn gửi optionId thực tế. |
| `QZ-05.05` | Đối chiếu payload sau tải lại và khi trộn tắt | Thứ tự cố định và không trả khóa đáp án. |

## Điều kiện hoàn tất

Reload hoặc mở tab khác giữ thứ tự và không lộ đáp án đúng.
