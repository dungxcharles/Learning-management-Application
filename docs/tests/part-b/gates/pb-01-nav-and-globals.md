# Test PB-01 — Sidebar 7 mục & Khôi phục B07 (Documents), B09 (Home), B10 (Results)

[Plan PB-01](../../../../plans/part-b/pb-01-nav-and-globals.md) · [Spec Phần B](../../../part-b/spec.md) · [18 TC](../cases.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 4 phép kiểm (`GATE-PB-01-01`..`04`) bên dưới. Phải đạt cả 4 GATE cùng đủ 3 file unit test mới và kiểm trình duyệt thật ở `768`/`1280` mới qua `PB-01`.

**Ranh giới:** `PB-01` không sửa backend, không làm lọc trạng thái nâng cao `G07` (`PB-06`) hay responsive `390px` (`PB-06`). Cập nhật kỳ vọng Sidebar 7 mục theo `PB-D-02`, giữ nguyên toàn bộ auth guard & quyền trong lớp.

## GATE-PB-01-01 — Sidebar 7 mục và Route Guard

- **Đối chứng:** `TC-PB-01`; `AC-PB-NAV-01`, `AC-PB-NAV-02`.
- **Cách kiểm:** Mở `/home`, `/documents`, `/results` khi chưa login; đăng nhập Teacher A và Student S1; duyệt 7 mục Sidebar bằng chuột & `Tab`/`Enter`; vào trong 1 lớp (`/classes/:id/*`) kiểm trạng thái active.
- **Mong đợi để Đạt:** Khách bị chuyển `/login`. Đích mặc định sau login vẫn là `/classes`. Sidebar đủ đúng 7 mục theo thứ tự `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`, `aria-current="page"` chính xác (active `Classes` khi ở trong lớp), không redirect 3 route trên về `/classes`.

## GATE-PB-01-02 — `B07` Documents toàn cục đọc API thật

- **Đối chứng:** `TC-PB-02`; `AC-PB-B07`; `NFR-PB-01`, `NFR-PB-04`.
- **Code test bắt buộc:** `frontend/test/overviewDocumentsData.test.js` (fan-out `<= 4`, lọc lớp, partial error/retry, `AbortController` chống stale response).
- **Cách kiểm:** Chạy unit test + kiểm trình duyệt thật với Teacher A (2 lớp), S1 (1 lớp), Teacher B (lớp ngoài quyền); tải file qua API JWT; giả lập lỗi 1 lớp rồi bấm `Retry`; chuyển filter khi response chậm.
- **Mong đợi để Đạt:** S1 chỉ thấy tài liệu lớp mình (0 lộ lớp khác), tải file nhận `200` đúng bytes, lỗi tải hiện thông báo tiếng Anh + `Retry` (không giả Empty/mock), response cũ không đè filter/tài khoản mới.

## GATE-PB-01-03 — `B09` Home tổng hợp (Recent Activity & Upcoming Deadlines)

- **Đối chứng:** `TC-PB-03`; `AC-PB-B09`; `NFR-PB-01`, `NFR-PB-04`.
- **Code test bắt buộc:** `frontend/test/overviewHomeData.test.js` (top 15 theo `publishedAt ?? createdAt` & tie-break `STAB-09`, legacy nhãn `Created`, top 6 deadlines theo `serverTime`, Student loại bài đã nộp, `GMT+7` ở 3 múi giờ `TZ`).
- **Cách kiểm:** Chạy unit test + kiểm trình duyệt thật với Teacher A và S1 sau khi đăng Doc, Publish Quiz/Assignment, có bài Draft và bài S1 đã nộp; nhấn F5 và bấm điều hướng từng mục.
- **Mong đợi để Đạt:** Recent Activity tối đa 15 mục đúng thứ tự & không lộ Draft cho Student, không dùng Deadline làm giờ đăng; Upcoming Deadlines tối đa 6 mục còn hạn theo server, S1 loại bài `SUBMITTED`/`GRADED`; bấm mở đúng đích trong lớp.

## GATE-PB-01-04 — `B10` Results toàn cục, xóa sạch Mock và Hồi quy

- **Đối chứng:** `TC-PB-04`, `TC-PB-05`; `AC-PB-B10`.
- **Code test bắt buộc:** `frontend/test/overviewResultsData.test.js` (Student `0.00` khác `Awaiting grade`; Teacher đọc `stats` từ `LP-01..04`, `null → "—"`) + `npm run test:all` + `npm run build` + kiểm grep 0 import `legacyOverviewService`/`legacyStreamService`/`mock/db.js` trong các trang sản phẩm.
- **Cách kiểm:** Đối chiếu trình duyệt thật `/results` của S1 (Quiz `0.00`, Assignment `Submitted`, Assignment `Graded 8.50`) và Teacher A (đối chiếu 1-1 từng con số `completed / eligible` và `average` với `ProgressTab`); ghi lại số request khi tổng hợp nhiều lớp.
- **Mong đợi để Đạt:** Khớp 100% nguồn `LP-01..04`, giờ `GMT+7`, 0 import mock trong route sản phẩm, full frontend tests + `npm run build` PASS, 0 console/pageerror ở `768`/`1280`.

## Ghi kết quả và xử lý lỗi

Ghi kết quả từng GATE, lệnh test, số request quan sát và ảnh đối chiếu vào `evidence/part-b.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Gặp lỗi hoặc mâu thuẫn → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
