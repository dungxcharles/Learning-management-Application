# FE-QZ-03 — Kết quả Quiz

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) QZ-09, QZ-10, §9.1 nhóm 7, mockup `07-results-student.png`.
- **Cần trước:** [FE-QZ-02](fe-qz-02-quiz-student.md)
- **Đầu ra:** Màn kết quả cho Student (của mình) và Teacher (từng Attempt).

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-QZ-03.01` | Student: điểm thang 10 hai chữ số thập phân và số câu đúng/tổng ngay khi `Submitted` | Điểm theo công thức QZ-09. |
| `FE-QZ-03.02` | Chi tiết từng câu (lựa chọn của bạn, đáp án đúng) chỉ mở sau `Deadline + 5 giây`; trước đó hiện thông báo chờ | Seed có cả hai trường hợp. |
| `FE-QZ-03.03` | Teacher: danh sách Attempt với điểm, mở chi tiết từng Attempt ngay khi `Submitted` | Đúng quyền. |

## Điều kiện hoàn tất

QZ-09, QZ-10 đạt ở mức giao diện, build đạt. Chạy các TC ở [docs/tests/ui/fe-qz-03.md](../../docs/tests/ui/fe-qz-03.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
