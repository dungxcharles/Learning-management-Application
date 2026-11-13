# QZ-10 — Công bố điểm và chi tiết Quiz

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-10, AC-QZ-10, §9.3. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-07](qz-07-auto-submit.md), [QZ-08](qz-08-manual-submit.md)
- **Đầu ra:** Student xem điểm riêng, Teacher xem chi tiết lượt đã nộp của lớp mình.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-10.01` | Xác định phạm vi chủ lượt và chủ lớp trước khi truy vấn kết quả | Không trả dữ liệu của học sinh hoặc lớp khác. |
| `QZ-10.02` | Tạo payload tổng quan cho Attempt đã chốt | Student thấy điểm và số câu đúng trên tổng số câu. |
| `QZ-10.03` | Dùng đồng hồ server và trạng thái request của Quiz để mở chi tiết | Trước mốc, response của Student không chứa câu hỏi, lựa chọn hay đáp án đúng. |
| `QZ-10.04` | Ánh xạ kết quả Teacher cho lượt đã SUBMITTED | Chủ lớp thấy chi tiết ngay sau khi lượt chốt. |
| `QZ-10.05` | Nối màn hình kết quả với từng dạng response | UI không phụ thuộc vào việc tự suy hạn từ đồng hồ máy người dùng. |

## Điều kiện hoàn tất

Chi tiết phía Student chỉ mở sau Deadline cộng 5 giây và khi hết request đúng hạn đang xử lý.
