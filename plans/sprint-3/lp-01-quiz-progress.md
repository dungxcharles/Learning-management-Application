# LP-01 — Tiến độ theo từng Quiz

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) LP-01, AC-LP-01, §5.5, §8.2. [API](../../docs/api.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [QZ-10](../sprint-2/qz-10-quiz-results.md), [QZ-11](qz-11-quiz-edit-locks.md), [CL-06](../sprint-2/cl-06-late-join-access.md)
- **Đầu ra:** Teacher thấy từng học sinh thuộc diện phải làm, trạng thái và điểm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `LP-01.01` | Kiểm quyền Teacher trên lớp và Quiz đã chọn | Chỉ chủ lớp có dữ liệu toàn lớp. |
| `LP-01.02` | Lọc thành viên theo Joined At và hạn hiện hành | Học sinh vào sau hạn không có dòng trong bảng. |
| `LP-01.03` | Ánh xạ Attempt và thời gian sang trạng thái §8.2 | Submitted có điểm, Expired chỉ áp dụng khi chưa từng bắt đầu và đã quá hạn. |
| `LP-01.04` | Dựng bảng tiến độ Quiz | Có nhãn trạng thái và phân biệt điểm 0 với chưa có điểm. |

## Điều kiện hoàn tất

Hiển thị đúng các trạng thái trước và sau hạn, lượt chờ tự thu vẫn là In Progress.
