# Bàn giao — Bộ test case tham chiếu

## 2026-11-13 · Nhánh plan-and-setup

- **Đầu ra:** [Danh mục kiểm thử](../docs/tests/README.md) có 50 file theo case và 89 kịch bản. [Demo §12.7](../docs/tests/e2e-demo.md) và [ma trận §11/NFR](../docs/tests/coverage.md) hỗ trợ kiểm toàn luồng.
- **Nguồn:** [Spec.md](../Spec.md) trong workspace tại thời điểm soạn và [roadmap](../PLAN.md). Các ca nền tảng dùng điều khoản Spec và đầu ra của plan tương ứng.
- **Đã xác minh:** Đối chiếu tên case với cả ba thư mục sprint, kiểm mã TC duy nhất và liên tục trong từng file, số dòng trong mục lục, tham chiếu đủ 42 mã AC và 250 liên kết cục bộ trong bộ test.
- **Cách diễn giải:** AC-LP-01/02 được kiểm theo các mốc trước/sau hạn. Demo chính cho A/B vào lớp trước hạn. Học sinh vào muộn dùng bộ dữ liệu độc lập theo CL-06.
- **Chưa chạy:** Toàn bộ kịch bản còn chờ môi trường và tính năng tương ứng. Chưa có kết quả đạt/không đạt, dữ liệu seed thực thi hoặc test tự động. Phép đo NFR-10 cần nhóm chốt môi trường, tập thao tác và cách đo.
