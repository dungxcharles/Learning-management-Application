# FE-AS-03 — Assignment (Student): xem, nộp, thay file, xem điểm

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-02..05, §9.4, mockup `04-assignment-student.png`; [ui-spec](../../docs/ui-spec.md) §6.4.
- **Cần trước:** [FE-AS-01](fe-as-01-assignment-teacher.md)
- **Đầu ra:** Student xem đề, nộp, thay file trước hạn, xem điểm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-AS-03.01` | Danh sách và chi tiết: Title, Instructions, Deadline, nút tải file đề, trạng thái của mình | Không lộ bài của người khác. |
| `FE-AS-03.02` | Khu nộp bài: chọn file, ghi chú `Supported formats: PDF, DOCX. Maximum size 10 MB.`, lỗi sai loại/quá dung lượng | Lỗi đúng chỗ. |
| `FE-AS-03.03` | Thay file khi còn hạn: hiện cảnh báo thay thế (§6.4) trước khi ghi đè | Có xác nhận. |
| `FE-AS-03.04` | Quá hạn: chặn nộp với `DEADLINE_EXCEEDED`; không có bài nộp thì hiện `Missing` và điểm `—` | Đúng trạng thái. |
| `FE-AS-03.05` | Khung xem Điểm và Feedback khi `Graded` | Hiển thị đủ. |

## Điều kiện hoàn tất

AS-02..05 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-as-03.md](../../docs/tests/ui/fe-as-03.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
