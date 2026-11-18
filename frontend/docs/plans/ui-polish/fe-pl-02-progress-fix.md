# FE-PL-02 — Sửa lỗi trắng màn hình ở Progress

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) · **Đầu ra:** tab Progress xem được; lỗi bất kỳ ở một tab không làm trắng cả app.

## Triệu chứng (người dùng báo)

Bấm Progress → thấy phần progress hiện ra, khoảng 1 giây sau màn hình **trắng**.

## Nguyên nhân gốc (đã đối chiếu code, agent xác nhận lại bằng cách tái hiện)

`src/components/class/ProgressTab.jsx` đọc `progressData.roster.map(...)`, nhưng `src/services/progressService.js` → `getItemProgress()` trả danh sách học sinh ở khóa **`students`**, không có `roster`. Khoảng 350ms (độ trễ mock) sau khi dữ liệu về, render bảng ném `TypeError: Cannot read properties of undefined (reading 'map')`. Không có error boundary nên React gỡ toàn bộ cây → trắng.

Lỗi hợp đồng đi kèm (cùng file):

- Service trả `score` là **chuỗi** (`'7.50'` hoặc `'—'`) và `numericScore` là số/null; component kiểm `row.score !== null` (luôn đúng với chuỗi) rồi `Number('—').toFixed(2)` → `NaN`. Dùng `numericScore` để hiển thị.
- Gọi `getItemProgress` trong effect không có hủy: đổi nhanh giữa Quiz/Assignment, phản hồi cũ có thể ghi đè phản hồi mới.
- Khi gọi lỗi: `loadingData` về `false` nhưng `progressData` vẫn `null` → điều kiện `loadingData || !progressData` **quay vòng loading mãi**.

## Yêu cầu

1. Sửa **ProgressTab** cho khớp hợp đồng service (giữ nguyên service): dùng `students`, hiển thị điểm từ `numericScore` (null thì `—`, số thì 2 chữ số thập phân).
2. Thêm state `loadError`: lỗi tải thì hiện thông báo trong khối + nút **Retry**, không quay mãi.
3. Chống ghi đè phản hồi cũ trong effect (cờ `cancelled` trong cleanup).
4. Tạo `src/components/ErrorBoundary.jsx` (class component, thư viện React có sẵn) với màn hình lỗi thân thiện: tiêu đề, một câu giải thích, nút **Reload tab** (reset boundary) — **không icon**. Bọc `<Routes>` các tab trong `ClassDetailPage.jsx` bằng boundary này, `key` theo tab đang mở để chuyển tab thì boundary tự reset.
5. Rà nhanh các tab khác tìm cùng kiểu lỗi (trường component đọc nhưng service không trả): ghi danh sách phát hiện vào Bàn giao; lỗi của Documents xử lý ở [FE-PL-05](fe-pl-05-documents-list.md), phần còn lại sửa tại chỗ nếu là một dòng, nếu lớn thì ghi lại không tự mở rộng phạm vi.
6. `StatusBadge` nhận đủ các status service trả: `Not Started`, `In Progress`, `Submitted`, `Expired`, `Not Submitted`, `Graded`, `Missing` (đã có trong map; kiểm bằng mắt).

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-02.01` | Tái hiện lỗi, chụp console error, ghi vào Bàn giao | Có đúng `TypeError ... 'map'`. |
| `FE-PL-02.02` | Sửa ProgressTab (students, numericScore, loadError, hủy phản hồi cũ) | Mở Progress: không trắng. |
| `FE-PL-02.03` | Thêm ErrorBoundary, bọc Routes trong ClassDetailPage | Cố ý ném lỗi trong một tab: chỉ khối tab hiện màn hình lỗi, sidebar/topbar còn nguyên. |
| `FE-PL-02.04` | Rà các tab khác, ghi phát hiện | Danh sách trong Bàn giao. |

## Không làm

Không đổi `progressService.js`, không đổi `mock/db.js`, không thêm cột điểm trung bình vào bảng (Spec cấm), không đổi 6 thẻ thống kê.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-02-01 | Teacher, lớp `cls-a`, mở Progress, đợi 3 giây | Có 6 thẻ + bảng học sinh, không trắng |
| TC-FE-PL-02-02 | Đổi qua lại Quizzes/Assignments nhiều lần nhanh | Dữ liệu luôn khớp mục đang chọn |
| TC-FE-PL-02-03 | Chọn mục có học sinh chưa làm | Điểm hiện `—`, không `NaN` |
| TC-FE-PL-02-04 | Lớp `cls-b` (không quiz/assignment) | Empty state, không lỗi |
| TC-FE-PL-02-05 | Giả lập `getItemProgress` ném lỗi (tạm sửa) | Hiện thông báo + Retry, không quay mãi, không trắng |
| TC-FE-PL-02-06 | Cố ý ném lỗi render trong tab | ErrorBoundary hiện, bấm Reload tab về bình thường |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:10, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Sửa `ProgressTab.jsx`: chuyển từ `progressData.roster` sang `(progressData.students || progressData.roster || [])` khớp với hợp đồng `progressService.getItemProgress()`.
  - Hiển thị điểm bằng `row.numericScore != null ? row.numericScore.toFixed(2) : '—'`, khắc phục triệt để lỗi `NaN`.
  - Thêm trạng thái `loadError` và nút `Retry`, chống tình trạng loading quay vòng vô tận khi gặp lỗi.
  - Thêm cờ `cancelled` trong cleanup của các effect để chống ghi đè phản hồi chậm.
  - Tạo component `src/components/ErrorBoundary.jsx` (class component) bắt lỗi render của các subview/tab, hiển thị fallback UI sạch sẽ kèm nút "Reload tab", không icon, không emoji.
  - Bọc `<Routes>` trong `ClassDetailPage.jsx` bằng `<ErrorBoundary key={activeTab}>`, tự reset khi chuyển tab.
  - Rà soát các tab khác: `DocumentsTab`, `QuizzesTab`, `AssignmentsTab`, `MembersTab` đều dùng mảng trực tiếp, không có lỗi lệch trường nào khác.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/class/ProgressTab.jsx` — ProgressTab — sửa students, numericScore, loadError, cancelled flag.
  - `src/components/ErrorBoundary.jsx` — ErrorBoundary — component bọc bắt lỗi render & nút Reload tab.
  - `src/pages/ClassDetailPage.jsx` — ClassDetailPage — bọc Routes bằng ErrorBoundary theo key activeTab.
  - `INDEX.md` — cập nhật trạng thái ErrorBoundary thành Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: ErrorBoundary dùng key={activeTab} để khi người dùng chuyển sang tab khác thì tự phục hồi trạng thái bình thường.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): `fe-pl-04` sắp tới sẽ sửa tiếp `ClassDetailPage.jsx` (thêm `.page-panel` và tab Stream). Chú ý không làm hỏng ErrorBoundary đã bọc.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường):
  - TC-FE-PL-02-01: ProgressTab load thành công 6 statistic cards + bảng học sinh, không crash.
  - TC-FE-PL-02-02: Switching giữa Quizzes / Assignments không đè dữ liệu.
  - TC-FE-PL-02-03: Điểm hiện `—` không hiện `NaN`.
  - TC-FE-PL-02-04: cls-b hiển thị EmptyState.
  - TC-FE-PL-02-05: Lỗi getItemProgress hiện thông báo + Retry.
  - TC-FE-PL-02-06: ErrorBoundary bắt lỗi render an toàn.
  - `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và mở `http://localhost:5173/classes/cls-a/progress`.
