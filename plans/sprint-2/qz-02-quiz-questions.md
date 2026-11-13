# QZ-02 — Soạn câu hỏi và lựa chọn

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-02, §5.1, §8.1, đối chiếu AC-QZ-02 ở bước giao Quiz. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-01](qz-01-draft-quiz.md)
- **Đầu ra:** Teacher thêm, sửa, xóa câu hỏi và chọn một đáp án đúng.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-02.01` | Ánh xạ câu hỏi, lựa chọn và thứ tự | Câu hỏi thuộc đúng Quiz, lựa chọn thuộc đúng câu. |
| `QZ-02.02` | Chốt thao tác ghi cho trình soạn đề | Mỗi câu có bốn lựa chọn, một đáp án đúng và nội dung theo §5.1. |
| `QZ-02.03` | Kiểm quyền và chuẩn bị kiểm trạng thái khóa tại điểm ghi | Bảo vệ câu hỏi khi đã có lượt làm. QZ-04 nối đồng bộ với luồng bắt đầu và QZ-11 hoàn thiện sửa/xóa/gia hạn. |
| `QZ-02.04` | Nối giao diện soạn đề với kiểm lỗi từng câu | Teacher thấy thứ tự, bốn lựa chọn và đáp án đã chọn. |

## Điều kiện hoàn tất

Dữ liệu câu hỏi dùng được ở bước publish và được bảo vệ khi Quiz đã khóa.
