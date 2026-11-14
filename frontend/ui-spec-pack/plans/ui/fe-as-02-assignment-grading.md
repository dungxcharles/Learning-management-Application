# FE-AS-02 — Assignment (Teacher): danh sách bài nộp và chấm điểm

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) AS-06..08, §9.4, mockup `06-grading-teacher.png`.
- **Cần trước:** [FE-AS-01](fe-as-01-assignment-teacher.md)
- **Đầu ra:** Teacher xem bài nộp, tải bài, chấm và sửa điểm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-AS-02.01` | Danh sách học sinh thuộc diện phải nộp: trạng thái (`Not Submitted`, `Submitted`, `Graded`, `Missing`), `Submitted At`, nút Tải bài | Đủ trạng thái. |
| `FE-AS-02.02` | Ô điểm 0–10 (tối đa 2 chữ số thập phân) và Feedback; **khóa trước Deadline** kèm lý do | Điểm ngoài khoảng/quá 2 chữ số thập phân báo lỗi. |
| `FE-AS-02.03` | `409` khi file hiện hành đã đổi: hiện lý do và tải lại bài nộp | Có nút mô phỏng ở `/demo-states`. |
| `FE-AS-02.04` | Sửa điểm/nhận xét đã chấm (kể cả điểm 0) | Cập nhật ngay trong danh sách. |

## Điều kiện hoàn tất

AS-06..08 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-as-02.md](../../docs/tests/ui/fe-as-02.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
