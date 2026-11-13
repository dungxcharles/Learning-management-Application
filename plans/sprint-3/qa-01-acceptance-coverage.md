# QA-01 — Rà nghiệm thu và giao diện MVP

[Sprint 3](README.md)

- **Nguồn:** [Spec](../../Spec.md) §9, §11–12, NFR-01–09. [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [CL-05](../sprint-1/cl-05-delete-class.md), [DOC-05](../sprint-1/doc-05-delete-document.md), [AU-06](../sprint-1/au-06-change-password.md), [AS-10](as-10-delete-assignment.md), [QZ-11](qz-11-quiz-edit-locks.md), [LP-04](lp-04-score-statistics.md)
- **Đầu ra:** Báo cáo nghiệm thu theo phạm vi MVP khi đến bước QA.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `QA-01.01` | Đối chiếu coverage với toàn bộ AC §12 | Xác định ca và dữ liệu cần chuẩn bị ở đợt kiểm thử. |
| `QA-01.02` | Rà các luồng phân quyền, dữ liệu và thao tác đồng thời trong §11 | Kết quả gắn đúng yêu cầu và môi trường. |
| `QA-01.03` | Đối chiếu nhóm màn hình, trạng thái và khả năng đọc theo §9 | Ghi thiết bị, trình duyệt và khác biệt cần sửa. |
| `QA-01.04` | Chạy demo Teacher và Student theo §12.7 khi môi trường sẵn sàng | Ghi đầu ra của từng đoạn demo. |
| `QA-01.05` | Tổng hợp kết quả và hạng mục cần sửa | Có danh sách lỗi và điều kiện chạy lại sau khi sửa. |

## Điều kiện hoàn tất

Có kết quả thực tế theo mã AC/NFR, các điểm chưa chạy được ghi riêng.
