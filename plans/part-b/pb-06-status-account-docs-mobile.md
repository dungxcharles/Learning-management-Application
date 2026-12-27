# PB-06 — G07 (Trạng thái nâng cao), G06 (Account), G11 (Preview TXT/PDF & Multi-Doc), G02 (Mobile 390px)

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-06-ext-mobile.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §7 (`AC-PB-G07`, `AC-PB-G06`, `AC-PB-G11`, `AC-PB-G02`).
- **Cần trước:** [PB-04](pb-04-hide-classes.md), [PB-05](pb-05-notifications-ext.md).
- **Đầu ra:** Hoàn tất toàn bộ tính năng mở rộng trung bình và responsive mobile `390×844` trên toàn bộ 12 nhóm màn hình, khép lại Wave 3 và sẵn sàng chuyển sang `QA-01`, `QA-02`, `REL-01`.
- **Ước tính cơ sở:** 7–12 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- `G07`: `frontend/src/components/GlobalResourcesPage.jsx`, `frontend/src/pages/OverviewQuizzesPage.jsx`, `frontend/src/pages/OverviewAssignmentsPage.jsx`, `frontend/src/services/overviewData.js` (pure status filter) + `frontend/test/globalStatusFilter.test.js`
- `G06`: `frontend/src/components/AccountMenu.jsx`, `frontend/src/pages/ProfilePage.jsx`, `frontend/src/services/authService.js`, `frontend/src/services/sessionStorage.js`
- `G11`: `frontend/src/components/DocumentPreviewModal.jsx`, `frontend/src/components/class/DocumentsTab.jsx`, `frontend/src/services/documentService.js` + `frontend/test/documentPreviewAndBatch.test.js`
- `G02`: `frontend/src/components/Layout.jsx`, `frontend/src/styles/app.css`, `frontend/src/styles/auth.css`, `frontend/src/styles/globalResources.css`, `frontend/src/styles/notifications.css`, `frontend/src/styles/classStream.css`, `frontend/src/styles/classNames.css`

Không thêm thư viện chuyển đổi DOCX hay thư viện UI/icon mới; chỉ dùng token CSS `var(--*)` hiện có; bảo toàn bố cục `768`/`1105`/`1920` đã nghiệm thu ở `STAB-12`.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-06.01` | Triển khai `G07`: bộ lọc nhóm trạng thái nâng cao trên `/quizzes` & `/assignments` tính hoàn toàn từ dữ liệu & `serverTime` (Student: `All/Upcoming/Past due/Submitted & Returned`; Teacher: `All/Upcoming/Ready to grade/Draft/Past due`), kết hợp lọc lớp; viết `globalStatusFilter.test.js`. | Lọc đúng theo giờ server (chỉnh đồng hồ client không làm sai), giữ sau F5, kết hợp lọc lớp chính xác. | `GATE-PB-06-01` |
| `PB-06.02` | Triển khai `G06`: thêm **Switch account** trên `AccountMenu.jsx` (gọi logout API tăng `tokenVersion`, xóa sạch storage/cache phiên rồi về `/login`) và hoàn thiện UX `/profile` tiếng Anh (giữ nguyên `AU-05/06`). | JWT cũ trả `401`, đăng nhập tài khoản khác không rò dữ liệu phiên cũ; chuột & bàn phím hoạt động. | `GATE-PB-06-02` |
| `PB-06.03` | Triển khai `G11` (trung bình): `DocumentPreviewModal.jsx` tải blob có JWT từ `GET /documents/{id}/download` để render text thật cho `.txt` (escape chống XSS), PDF viewer thật từ `Blob URL` cho `.pdf` (kèm `URL.revokeObjectURL` khi đóng), metadata + Download cho `.docx`; nâng cấp Upload Document chọn nhiều file tải lên tuần tự và báo kết quả từng file; viết `documentPreviewAndBatch.test.js`. | Preview `.txt`/`.pdf` thật hoạt động, 0 XSS, 0 leak ObjectURL, `.docx` trung thực; batch upload xử lý lỗi từng file độc lập. | `GATE-PB-06-03` |
| `PB-06.04` | Triển khai `G02`: responsive mobile **`390×844`** cho `Layout.jsx` (Sidebar drawer đóng/mở bằng chuột & bàn phím + `Escape`), header/footer, bảng cuộn ngang trong `.table-card` trên toàn bộ 12 nhóm màn hình; chạy full BE/FE tests + `npm run build` và đo tự động `scrollWidth <= innerWidth` ở `390`, `768`, `1105`, `1920`. | 0 tràn ngang, 0 đè chữ, 0 console/pageerror trên đủ 4 viewport; toàn bộ suite BE/FE xanh. | `GATE-PB-06-04` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** (`GATE-PB-06-01`..`04`) trong [file test của task](../../docs/tests/part-b/gates/pb-06-ext-mobile.md), đủ 2 file unit test mới trong `frontend/test/`, toàn bộ suite BE/FE + `npm run build` sạch, và bảng đo viewport thực tế ở `390`/`768`/`1105`/`1920` cho toàn bộ 12 màn hình chính.

## 4. Khi có vấn đề và bàn giao

Dừng ngay tại step nếu phát hiện lỗi XSS, rò dữ liệu phiên khi `Switch account`, hoặc sửa CSS mobile làm vỡ bố cục `768`/`1105`/`1920` của `STAB-03`/`05`/`08`/`12`; báo Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
