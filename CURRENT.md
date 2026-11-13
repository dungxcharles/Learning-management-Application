# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-13 (UTC+07:00)
- **Nhánh làm việc:** `plan-and-setup`
- **Trạng thái:** Đã bàn giao roadmap, plan, bộ test tham chiếu và quy tắc cập nhật theo phiên. Chưa chạy các kịch bản trên ứng dụng.

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Bằng chứng rà soát và bàn giao bộ kiểm thử](evidence/test-design.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)

## Bàn giao

- [Spec.md](Spec.md) là nguồn kết quả mong đợi. [API hiện có](docs/api.md) còn điểm cần đối chiếu ở Quiz và Assignment khi triển khai.
- Bộ kiểm thử có 89 kịch bản cho 50 case. Tra theo mã case, dùng [demo tổng thể](docs/tests/e2e-demo.md) và [ma trận ngoại lệ/NFR](docs/tests/coverage.md) khi tích hợp.
- [TEAMWORK.md](TEAMWORK.md) có mẫu lưu mốc trong phiên và bàn giao cuối phiên. Kết quả rà soát lần cập nhật này ở [evidence điều phối](evidence/ai-workflow.md).
- Môi trường, build và cách áp dụng schema chưa được xác minh.

## Next action

Khi được giao phần thiết lập kỹ thuật, bắt đầu [SET-01.01](plans/sprint-1/set-01-local-environment.md) và đối chiếu [kịch bản SET-01](docs/tests/sprint-1/set-01.md).
