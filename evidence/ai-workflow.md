# Bằng chứng — Thiết lập cách làm việc với AI

## 2026-11-09 — Kế hoạch và khung dự án trước khi chuyển đổi

- Nguồn lịch sử là `CURRENT.md` và `PLAN.md` tại commit `de88a1ca7b438efac99ce9ede5d9e2d53255f732`. Có thể đọc bản cũ bằng `git show de88a1c:CURRENT.md` và `git show de88a1c:PLAN.md`.
- Nhật ký cũ ghi đã tạo khung Java/React, cấu hình PostgreSQL bằng Compose, schema SQL, [ERD](../docs/erd.md), [API](../docs/api.md) và [mockup](../docs/mockups/README.md). Các quyết định lúc dựng khung gồm backend monolith chia module, API `/api/v1`, SQL quản lý schema, file lưu bằng UUID và JWT có `token_version`.
- Nhật ký cũ chỉ xác nhận đã kiểm kê file. Kết quả build/khởi chạy chưa được ghi nhận. Cách áp dụng schema lúc khởi chạy còn mở theo nhật ký đó.

## 2026-11-13 — Thiết lập tài liệu điều phối trên nhánh plan-and-setup

- Yêu cầu của người dùng là để AI triển khai chính, giữ README và giới hạn phiên này ở tài liệu điều phối. [AGENTS.md](../AGENTS.md) ghi cách nhận việc, xác minh và bàn giao. [PLAN.md](../PLAN.md) dẫn đến các mốc. [CURRENT.md](../CURRENT.md) ghi trạng thái chờ hiện tại.
- Phát hiện [API](../docs/api.md) còn mô tả cũ ở thời điểm mở đáp án Quiz, mốc nộp Assignment và điều kiện chấm khi có lượt thay file. Các điểm đối chiếu đã đưa vào kế hoạch Sprint 2 và Sprint 3.
- Đã chạy checker của project-context-harness cho mốc điều phối và cả ba sprint. Cấu trúc và đích của các liên kết được chọn đều hợp lệ. Diff xác nhận README, Java, frontend, Docker và tài liệu API/ERD hiện có được giữ nguyên trong lần chuyển đổi. Không chạy build hoặc khởi động dịch vụ.

## 2026-11-13 — Đồng bộ bàn giao theo phiên

- **Nhánh và phạm vi:** `plan-and-setup`. Đồng bộ cách lưu mốc trong [AGENTS.md](../AGENTS.md), [TEAMWORK.md](../TEAMWORK.md), [quy trình giao việc](../plans/ai-workflow.md), [roadmap](../PLAN.md) và [danh mục test](../docs/tests/README.md).
- **Đầu ra:** [CURRENT.md](../CURRENT.md) lưu mốc trong khi làm và trạng thái cuối phiên. Cuối mỗi phiên, ghi kết quả kiểm chứng, phần còn thiếu và điều kiện tiếp tục trong evidence rồi dẫn lại từ CURRENT.
- **Đã kiểm:** Đối chiếu thứ tự bàn giao và điều kiện tiếp tục giữa các tài liệu, chạy `git diff --check` và kiểm liên kết cục bộ của phần hướng dẫn.
- **Còn thiếu:** Phép kiểm môi trường, build và schema chưa chạy vì phiên này cập nhật tài liệu. Khi được giao thiết lập kỹ thuật, tiếp tục từ [SET-01.01](../plans/sprint-1/set-01-local-environment.md).
