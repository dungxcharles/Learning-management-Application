# PB-02 — Gói UI/UX Polish không đổi Schema (`G01, G03, G04, G05, G11-nhẹ, G12-nhẹ, G13`)

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-02-ui-polish.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §3 (`AC-PB-POL-01`..`AC-PB-POL-07`).
- **Cần trước:** [PB-01](pb-01-nav-and-globals.md).
- **Đầu ra:** Toàn bộ 7 nhóm cải thiện UX không đổi schema trên Welcome, Auth, Documents, Assignments và Quizzes được triển khai, kiểm unit test + trình duyệt thật, bảo toàn 100% quy tắc `STAB-02..05`, `AS-09`, `QZ-11`.
- **Ước tính cơ sở:** 4–6 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Welcome: `frontend/src/components/welcome/WelcomeNavbar.jsx`, `WelcomeHero.jsx`, `WelcomeFooter.jsx` (`G01`, `G03`)
- Auth: `frontend/src/components/AuthSplitLayout.jsx`, `frontend/src/pages/LoginPage.jsx`, `frontend/src/pages/RegisterPage.jsx`, assets/chuỗi tiếng Anh (`G04`, `G05`)
- Documents: `frontend/src/components/class/DocumentsTab.jsx`, `frontend/src/components/DocumentPreviewModal.jsx`, `frontend/src/components/documentFileSelection.js` (`G11-nhẹ`)
- Assignments & Quizzes: `frontend/src/components/class/AssignmentsTab.jsx`, `frontend/src/components/class/QuizzesTab.jsx`, `frontend/src/constants/strings.js` (`G12-nhẹ`, `G13`)
- Bộ unit test mới: `frontend/test/documentAutofill.test.js`, `frontend/test/assignmentSavePublish.test.js`, `frontend/test/quizPresets.test.js`

Không sửa backend, không sửa schema DB, không thêm dependency/icon library, không làm preview TXT/PDF thật hay batch multi-upload (thuộc `PB-06`), không làm nhiều file Assignment (`V003`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-02.01` | Triển khai `G01` (bấm logo Welcome/cùng route cuộn về đầu trang, tôn trọng `prefers-reduced-motion`) và `G03` (CTA **Get started** điều hướng `/register`, giữ **Sign in** tới `/login`). | Cuộn mượt/tức thì đúng preference, chuột & bàn phím hoạt động, không phá auth redirect. | `GATE-PB-02-01` |
| `PB-02.02` | Triển khai `G04` (đồng bộ `AuthSplitLayout` giữa `/login` & `/register`, rà loại bỏ 100% chữ tiếng Việt trên UI/artwork) và `G05` (nút Show/Hide độc lập có `aria-label`/`aria-pressed` cho `Password` và `Confirm password` trên `/register`). | 100% tiếng Anh; nút Show/Hide không mất dữ liệu đang gõ; hồi quy toàn bộ `STAB-02` (`401 AUTH_INVALID`, trùng username) Đạt. | `GATE-PB-02-02` |
| `PB-02.03` | Triển khai `G11-nhẹ`: hàm thuần autofill `Title` khi chọn file nếu chưa sửa tay; gỡ toàn bộ `Sample Content` giả trong `DocumentPreviewModal.jsx`; viết `documentAutofill.test.js`. | Chọn file tự điền đúng khi trống/chưa sửa tay, không ghi đè khi đã sửa tay; Preview modal trung thực. | `GATE-PB-02-03` |
| `PB-02.04` | Triển khai `G12-nhẹ` (hành động **Save & Publish** ở form tạo Assignment chống tạo trùng khi Publish lỗi + UX nhập ngày/giờ rõ `GMT+7` giữ độ chính xác microsecond) và `G13` (preset `Time Limit` `15/30/45/60/90` tôn trọng khóa `QZ-11` + nhãn `GMT+7` trên card Quiz/Assignment); viết `assignmentSavePublish.test.js`, `quizPresets.test.js`. | Không tạo Assignment trùng khi Publish lỗi; không phá khóa `AS-09`/`QZ-11`; full FE tests + build + browser `TC-PB-06..10` Đạt. | `GATE-PB-02-04` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** (`GATE-PB-02-01`..`04`) trong [file test của task](../../docs/tests/part-b/gates/pb-02-ui-polish.md), đủ 3 file unit test mới trong `frontend/test/`, toàn bộ suite frontend + `npm run build` sạch, kiểm trình duyệt thật `TC-PB-06..10` và hồi quy `STAB-02`/`STAB-04`/`AS-09`/`QZ-11`.

## 4. Khi có vấn đề và bàn giao

Dừng ngay tại step nếu phát hiện lỗi ảnh hưởng `STAB-02` hoặc khóa `AS-09`/`QZ-11`; báo Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
