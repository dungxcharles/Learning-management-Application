# AS-08 — Sửa điểm và nhận xét

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-08, AC-AS-08, AS-07, NFR-08. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [AS-07](as-07-grade-submission.md)
- **Đầu ra:** Teacher cập nhật kết quả đã chấm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `AS-08.01` | Đọc kết quả hiện hành và xác minh quyền sửa | Chỉ Teacher có quyền trên bài nộp đã được chấm. |
| `AS-08.02` | Dùng lại validation điểm của AS-07 | Điểm 0 và hai chữ số được chấp nhận, điểm sai không đổi dữ liệu. |
| `AS-08.03` | Cập nhật kết quả hiện hành | Lần đọc tiếp theo phản ánh điểm và nhận xét mới. |
| `AS-08.04` | Nối form sửa và làm mới dữ liệu kết quả | Student thấy bản mới, bàn giao điểm nối để LP đọc cùng dữ liệu. |

## Điều kiện hoàn tất

Điểm và nhận xét mới thống nhất giữa trang Student và bảng tiến độ.
