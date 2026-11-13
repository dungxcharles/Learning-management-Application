# QA-02 — Xác nhận hiệu năng MVP

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) NFR-10, §10.1.
- **Cần trước:** [QA-01](qa-01-acceptance-coverage.md)
- **Đầu ra:** Báo cáo đo có điều kiện tái lập và tiêu chí so sánh.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QA-02.01` | Chốt môi trường đo, dữ liệu và nhóm thao tác của 50 người dùng với nhóm | Định nghĩa rõ tải cần chạy và cách xác định vượt ngưỡng. |
| `QA-02.02` | Xác định phép đo API thường và tải file 10 MB | Có mốc so sánh 1,5 giây và 5 giây theo NFR-10. |
| `QA-02.03` | Chạy tải trên môi trường đã chốt khi được giao | Ghi kết quả, lỗi và điều kiện của mỗi lần đo. |
| `QA-02.04` | Đối chiếu kết quả với tiêu chí đã thống nhất | Ghi hạng mục cần sửa hoặc phép đo còn thiếu trước bàn giao. |

## Điều kiện hoàn tất

Có số đo và kết luận theo NFR-10 cho 50 người dùng đồng thời.
