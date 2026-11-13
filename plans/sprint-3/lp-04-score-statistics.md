# LP-04 — Thống kê điểm trung bình, cao nhất, thấp nhất

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) LP-04, AC-LP-04, NFR-08. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [LP-03](lp-03-completion-counts.md)
- **Đầu ra:** Teacher xem thống kê điểm thực tế của bài đang chọn.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `LP-04.01` | Lấy điểm từ Attempt đã chốt và Submission đã chấm | Loại bản ghi chưa có điểm khỏi phép tính. |
| `LP-04.02` | Tính trung bình, cao nhất và thấp nhất | Trung bình làm tròn HALF_UP hai chữ số. |
| `LP-04.03` | Trả null cho tập điểm rỗng và định dạng hiển thị | Điểm 0 vẫn hiển thị 0, null hiển thị dấu gạch ngang. |
| `LP-04.04` | Đối chiếu số liệu sau chấm và sau sửa điểm | Bảng chi tiết và thẻ thống kê cập nhật cùng nguồn. |

## Điều kiện hoàn tất

Chỉ tính trên bài có điểm, gồm điểm 0, và hiển thị dấu gạch ngang khi không có dữ liệu.
