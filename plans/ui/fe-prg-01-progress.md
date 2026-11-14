# FE-PRG-01 — Tiến độ học tập (Teacher)

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) LP-01..04, §5.5, §9.1 nhóm 10, mockup `08-progress-teacher.png`.
- **Cần trước:** [FE-QZ-02](fe-qz-02-quiz-student.md), [FE-AS-02](fe-as-02-assignment-grading.md)
- **Đầu ra:** Tab Members / Progress có bộ chọn bài và 6 thẻ thống kê.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-PRG-01.01` | Bộ chọn Quiz/Assignment trong lớp (dropdown hoặc danh sách) | Đổi bài thì dữ liệu đổi theo. |
| `FE-PRG-01.02` | 6 thẻ: `To complete`, `Completed`, `Not completed`, `Average`, `Highest`, `Lowest`; Assignment thêm `Graded: X / Submitted: Y` | Tính đúng theo LP-03. |
| `FE-PRG-01.03` | Bảng chi tiết từng học sinh diện phải làm (`Joined At <= Deadline`) với badge trạng thái chữ + màu | Học sinh vào sau Deadline không có trong bảng. |
| `FE-PRG-01.04` | Bài chưa có điểm: ba chỉ số điểm hiển thị `—` (không phải `0`); điểm `0` đã chấm vẫn tính | Đúng LP-04. |

## Điều kiện hoàn tất

LP-01..04 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-prg-01.md](../../docs/tests/ui/fe-prg-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
