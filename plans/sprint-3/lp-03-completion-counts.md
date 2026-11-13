# LP-03 — Thống kê số học sinh hoàn thành

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) LP-03, AC-LP-03, §5.5. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [LP-01](lp-01-quiz-progress.md), [LP-02](lp-02-assignment-progress.md)
- **Đầu ra:** Thẻ số liệu hoàn thành nhất quán với bảng tiến độ từng bài.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `LP-03.01` | Tính mẫu số theo cùng phạm vi với bảng | Danh sách và bộ đếm cùng lọc Joined At theo hạn hiện hành. |
| `LP-03.02` | Đếm Quiz hoàn thành theo Attempt SUBMITTED | Lượt đang làm hoặc chờ tự thu chưa được tính. |
| `LP-03.03` | Đếm Assignment hoàn thành theo Submission đã lưu | Lượt nộp đầu đang xử lý chưa được tính, kết quả đã chấm là tập con của đã nộp. |
| `LP-03.04` | Nối bộ chọn bài và thẻ tổng hợp | Mỗi lần đổi bài, số liệu và bảng cùng cập nhật theo bài đã chọn. |

## Điều kiện hoàn tất

Đã hoàn thành cộng chưa hoàn thành bằng số cần làm, hiển thị thêm số đã chấm trên số đã nộp với AS.
