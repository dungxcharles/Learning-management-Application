# QZ-09 — Tính điểm Quiz dùng chung

[Sprint 2](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-09, AC-QZ-09, §5.1. [API](../../docs/api.md) · [ERD](../../docs/erd.md).
- **Cần trước:** [QZ-05](qz-05-shuffle-presentation.md)
- **Đầu ra:** Hàm chấm dùng chung cho nộp thủ công và tự thu.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QZ-09.01` | Xác định tập câu và khóa đáp án ở backend | Trọng số bằng nhau và số câu lấy từ đề đã chốt. |
| `QZ-09.02` | So sánh optionId thực tế cho từng câu | Thứ tự trộn không làm sai điểm. |
| `QZ-09.03` | Tính số đúng, tổng số câu và điểm theo QZ-09 | Kết quả dùng được cho response và lưu điểm. |
| `QZ-09.04` | Đặt phép tính ở một điểm dùng lại cho hai luồng chốt | Hai luồng trả cùng kết quả với cùng bộ đáp án. |

## Điều kiện hoàn tất

Chấm theo optionId, câu trống bằng 0 và làm tròn HALF_UP hai chữ số.
