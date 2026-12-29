# RMK-03 — Điều Hướng Breadcrumb & Lưới 6 Thẻ KPI Progress (`UI-09`, `UI-12`)

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [GATE bắt buộc](../../docs/tests/remark-desktop/gates.md#rmk-03) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec RMK v1.0](../../docs/remark-desktop/spec.md) §3 (`AC-RMK-05`, `AC-RMK-06`, quyết định `RMK-D-03`); ảnh lỗi gốc: [UI-09-double-back-arrows-and-fold.png](../../docs/remark-desktop/image/UI-09-double-back-arrows-and-fold.png), [UI-12-progress-kpi-5plus1-orphan.png](../../docs/remark-desktop/image/UI-12-progress-kpi-5plus1-orphan.png).
- **Cần trước:** [RMK-02](rmk-02-tables-and-a11y.md).
- **Đầu ra:** Có component `Breadcrumb` dùng chung thay thế nút mũi tên tròn `←` cấp lớp (loại bỏ hoàn toàn 2 nút `←` xếp chồng dọc trên mọi màn con trong lớp); lưới 6 thẻ KPI ở `ProgressTab.jsx` xếp cân đối trên Desktop `1366×768` & `1920×1080`, không còn hàng `5 + 1` lẻ loi.
- **Ước tính cơ sở:** 2–3 giờ.

## 1. Phạm vi

- Component Breadcrumb mới + helper thuần (nếu tách logic dựng trail): `frontend/src/components/Breadcrumb.jsx`, `frontend/src/components/breadcrumbTrail.js` (tùy chọn nhưng khuyến nghị có unit test), `frontend/src/styles/app.css`
- Màn chi tiết lớp & các màn hình con: `frontend/src/pages/ClassDetailPage.jsx`, `frontend/src/components/PageHeader.jsx`, `frontend/src/components/class/AssignmentsTab.jsx`, `frontend/src/components/class/AssignmentSubmissionsView.jsx`, `frontend/src/components/class/QuizzesTab.jsx`, `frontend/src/components/class/QuizTakeView.jsx`, `frontend/src/components/class/QuizResultView.jsx`
- Lưới KPI Progress: `frontend/src/components/class/ProgressTab.jsx`
- Unit test mới: `frontend/test/breadcrumbTrail.test.js` (hoặc tương đương) + giữ xanh `assignmentProgress.test.js`, `quizProgress.test.js`

Không sửa backend, không dùng thư viện icon ngoài, không phá cảnh báo rời bài khi đang làm Quiz hay deep-link query params (`?quizId=`, `?assignmentId=`, `?type=&id=`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `RMK-03.01` | Tạo component `Breadcrumb.jsx` (`<nav aria-label="Breadcrumb">`, `<ol>/<li>`, `aria-current="page"`, tách link bằng dấu `/` hoặc CSS thuần với token `var(--*)`, xử lý tên lớp/bài dài có `title` tooltip chống tràn) + hàm thuần dựng breadcrumb trail và unit test `frontend/test/breadcrumbTrail.test.js`. | Component gọn đẹp, hỗ trợ chuột + bàn phím (`Tab`/`Enter`), unit test PASS 100%, không thêm dependency/icon ngoài. | `GATE-RMK-03-01` |
| `RMK-03.02` | Thay nút `←` ở tầng tiêu đề lớp trong `ClassDetailPage.jsx` bằng `Breadcrumb` (`Classes / <Class Name>` khi ở tab lớp, và mạch đầy đủ hoặc Breadcrumb cấp lớp + đúng 1 nút quay lại có nhãn rõ khi vào màn con Quizzes/Assignments/Submissions/Results); kiểm rà toàn bộ màn con của Student & Teacher đảm bảo **`0` màn hình còn 2 nút `←` tròn xếp chồng dọc**, bảo toàn deep-link từ Notifications/Home/Results và hành vi bảo vệ khi đang làm Quiz. | Điều hướng rõ phân cấp, không thể bấm nhầm thoát lớp; chiều cao header gọn hơn giúp nội dung và nút hành động chính dễ thấy hơn ở `1366×768`. | `GATE-RMK-03-02` |
| `RMK-03.03` | Cập nhật lưới 6 thẻ KPI trong `ProgressTab.jsx:253` từ `repeat(auto-fit, minmax(160px, 1fr))` sang lưới cân đối trên Desktop (`repeat(6, minmax(0, 1fr))` hoặc `repeat(3, minmax(0, 1fr))`, responsive hợp lý khi thu nhỏ) cho cả 2 tab con `Quizzes` và `Assignments`; kiểm trình duyệt thật + `npm run test:all` + `npm run build`. | 6 thẻ KPI (`TO COMPLETE` .. `LOWEST`) xếp đều không còn thẻ `LOWEST` lẻ ở hàng 2; số liệu từ server `LP-02..04` không đổi (`0.00` vs `—`). | `GATE-RMK-03-03` |

## 3. Điều kiện hoàn tất task

Đạt **3/3 GATE** (`GATE-RMK-03-01..03`) trong [gates.md](../../docs/tests/remark-desktop/gates.md#rmk-03), có unit test cho Breadcrumb, toàn bộ suite FE + `npm run build` PASS, cập nhật `docs/ui-index.md` ghi nhận component `Breadcrumb.jsx`, ảnh đối chiếu sau sửa cho `UI-09` & `UI-12`.

## 4. Khi có vấn đề và bàn giao

Dừng ngay nếu thay đổi header `ClassDetailPage.jsx` làm gãy deep-link từ `/notifications`, `/results` (`AUD-04`) hoặc làm mất nút `Edit Class` / `Delete Class` / `Leave Class` / `Join Code`. Cập nhật [results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md`, `evidence/ui.md`, `docs/ui-index.md`, [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
