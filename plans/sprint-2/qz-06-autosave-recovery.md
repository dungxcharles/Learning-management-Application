# QZ-06 — Autosave và khôi phục lượt làm

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-06, AC-QZ-06, §5.2, §9.3, §11.6. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-05](qz-05-shuffle-presentation.md)
- **Đầu ra:** Lưu đáp án dự phòng và phục hồi đúng Attempt.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-06.01` | Chốt payload lưu theo câu và kiểm optionId thuộc đề của Attempt | Một câu không nhận lựa chọn của câu hoặc đề khác. |
| `QZ-06.02` | Ghi hoặc cập nhật QuizAnswer khi còn cửa sổ lưu | Áp dụng Effective End Time cộng 5 giây ngay trong autosave. Sau khi Attempt chốt, autosave không ghi đè kết quả. |
| `QZ-06.03` | Xếp tuần tự yêu cầu theo câu trong cùng tab | Lần gửi lại đáp án cũ không đè lựa chọn mới trong tab đó. |
| `QZ-06.04` | Gắn trạng thái đang lưu, đã lưu và mất kết nối | Chỉ hiển thị đã lưu khi có xác nhận của server. |
| `QZ-06.05` | Lưu bản tạm theo đúng Attempt và khôi phục từ server khi quay lại | Không lẫn dữ liệu giữa học sinh, Quiz hoặc lượt làm. |

## Điều kiện hoàn tất

Server xác nhận thì UI báo đã lưu, reload lúc còn giờ phục hồi đáp án đã lưu.
