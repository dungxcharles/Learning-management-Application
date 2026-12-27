# PB-01 — Sidebar 7 mục & Khôi phục B07 (Documents), B09 (Home), B10 (Results)

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-01-nav-and-globals.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §2 (`PB-D-02`, `AC-PB-NAV-01`, `AC-PB-NAV-02`, `AC-PB-B07`, `AC-PB-B09`, `AC-PB-B10`), [API Contract](../../docs/api.md) §PART-B.1 & §LP.
- **Cần trước:** [LP-04](../sprint-3/lp-04-score-statistics.md) (đủ `LP-01..04` ở backend trả `stats` chuẩn).
- **Đầu ra:** Sidebar 7 mục hoạt động đầy đủ; `/home`, `/documents`, `/results` đọc 100% API thật, gỡ hoàn toàn `legacyOverviewService.js` và `mock/db.js` khỏi mọi trang sản phẩm.
- **Ước tính cơ sở:** 6–10 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- `frontend/src/components/Layout.jsx`, `frontend/src/routes.jsx`
- `frontend/src/services/overviewService.js`, `frontend/src/services/overviewData.js` (và các module pure-logic mới tách riêng cho Home/Documents/Results)
- `frontend/src/pages/HomePage.jsx`, `frontend/src/pages/OverviewDocumentsPage.jsx`, `frontend/src/pages/ResultsPage.jsx`
- Gỡ bỏ/ngừng import `frontend/src/services/legacyOverviewService.js` và `frontend/src/services/legacyStreamService.js` từ toàn bộ mã sản phẩm
- Bộ unit test mới: `frontend/test/overviewHomeData.test.js`, `frontend/test/overviewDocumentsData.test.js`, `frontend/test/overviewResultsData.test.js` + script trong `frontend/package.json`

Chỉ triển khai phần được giao trong Phần I của spec; không sửa backend, không thêm dependency/icon library, không làm nhóm trạng thái nâng cao `G07` (thuộc `PB-06`). Giữ nguyên toàn bộ route trong lớp (`/classes/:id/*`) và quyền `Spec.md §4.2`.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-01.01` | Cập nhật `Layout.jsx` (7 mục theo đúng thứ tự `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`) và `routes.jsx` (mở lại `/home`, `/documents`, `/results` dưới `RequireAuth`, giữ `/classes` là đích mặc định sau login). | Đủ 7 mục Sidebar, active state đúng, chuột & bàn phím hoạt động; khách bị redirect `/login`. | `GATE-PB-01-01` |
| `PB-01.02` | Mở rộng `overviewService.js` và viết pure module cho `B07` (`/documents`): fan-out giới hạn `<= 4`, `AbortController`, lọc lớp thật, tải file qua `documentService.downloadDocument` (JWT), deep-link vào lớp; viết `overviewDocumentsData.test.js`. | `OverviewDocumentsPage.jsx` dùng 100% API thật, phân biệt `Loading`/`Empty`/`Error + Retry`, 0 lộ tài liệu ngoài quyền. | `GATE-PB-01-02` |
| `PB-01.03` | Nối `B09` (`HomePage.jsx`): Recent Activity (top 15 theo `publishedAt ?? createdAt` của `STAB-09`, ẩn Draft với Student, không lấy Deadline làm giờ đăng) & Upcoming Deadlines (top 6 Published còn hạn theo `serverTime`, Student loại bài đã nộp); viết `overviewHomeData.test.js`. | Khớp dữ liệu trong lớp sau upload/publish & F5, bấm mở đúng đích, chống stale response khi đổi tài khoản. | `GATE-PB-01-03` |
| `PB-01.04` | Nối `B10` (`ResultsPage.jsx`): Student đọc Quiz `SUBMITTED` + Assignment đã nộp (`Awaiting grade` vs điểm gồm `0.00`); Teacher đọc trực tiếp `stats` từ `GET /classes/{id}/progress` (`LP-01..04`); chuẩn giờ `GMT+7`; gỡ import `legacyOverviewService`/`legacyStreamService`; viết `overviewResultsData.test.js` và chạy hồi quy. | Số liệu Teacher khớp 100% `ProgressTab`; Student phân biệt `0.00` và chưa chấm; 0 phụ thuộc mockDb; full FE/BE build & browser Đạt. | `GATE-PB-01-04` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** (`GATE-PB-01-01`..`04`) trong [file test của task](../../docs/tests/part-b/gates/pb-01-nav-and-globals.md), đủ 3 file unit test mới trong `frontend/test/`, toàn bộ frontend tests + `npm run build` sạch, và kiểm trình duyệt thật `TC-PB-01..05` cho cả Teacher & Student ở `768`/`1280` (`0` console/pageerror). Ghi lại số request thực tế khi tổng hợp nhiều lớp (không suy đạt `QA-02`).

## 4. Khi có vấn đề và bàn giao

Dừng ngay tại step nếu test không đạt, thiếu điều kiện hoặc phát hiện chênh lệch với `LP-01..04` / `STAB-08` / `STAB-09`; hỏi Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
