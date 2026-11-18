# FE-PL-14 — Empty state "chưa có lớp": icon và chữ phóng to, đặt giữa màn hình

[Danh mục](README.md) · **Cần trước:** `PagePanel` đã có từ vòng trước (kiểm `src/components/PagePanel.jsx`; nếu thiếu thì dừng và hỏi) · **Đầu ra:** khi người dùng chưa có/chưa tạo lớp nào, dòng chữ và hình minh họa **to hơn và nằm chính giữa vùng nội dung** (cả ngang lẫn dọc), không còn nằm lọt thỏm ở góc trên.

## Hiện trạng (đã kiểm)

- `src/pages/ClassListPage.jsx` khi `classes.length === 0` render `<EmptyState message=... slot="empty-classes" />`. Chuỗi: Student `You have not joined any classes yet.`, Teacher `You have not created any classes yet.` (`STRINGS.classes.emptyStudent/emptyTeacher`).
- `src/components/EmptyState.jsx`: ảnh cố định **160×160**, chữ **15px** màu muted, style inline; **không có CSS cho `.empty-state`** nên khối chỉ nằm ngay dưới tiêu đề trang, canh giữa ngang nhưng sát phía trên, phần dưới panel để trống.

## Yêu cầu

1. `EmptyState` thêm prop `variant` (`'default'` | `'hero'`, mặc định `'default'` để các empty state trong tab — Documents, Quizzes… — **không đổi**). Chuyển style inline sang class: `.empty-state`, `.empty-state--hero`.
2. **Biến thể `hero`** (dùng cho trạng thái "chưa có lớp"):
   - Ảnh phóng to: `240×240` (truyền `width`/`height` riêng, không đổi mặc định của slot `empty-classes` trong manifest). Màn ≤ 768px: `180×180`.
   - Chữ phóng to: `20px`, `font-weight: 600`, màu `--color-text` (đậm hơn muted để đọc rõ), `line-height` thoáng, `max-width: 480px`, canh giữa, xuống dòng đẹp (`text-wrap: balance` nếu trình duyệt hỗ trợ).
   - Nút hành động (Create class / Join class) nằm **dưới chữ**, cách `--space-4`, cũng căn giữa.
   - Thứ tự dọc: ảnh → chữ → nút, khoảng cách giữa các phần dùng token `--space-*`.
3. **Căn giữa màn hình:** khối `hero` nằm **chính giữa vùng nội dung còn lại dưới `PageHeader`**, cả ngang lẫn dọc. Cách làm: `PagePanel` có `min-height: calc(100vh - 64px - 2 * var(--space-6))` (64px = topbar) và là flex dọc; `.empty-state--hero { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; }`. Khối này không có margin tự đặt kiểu `60px`. Kết quả nhìn thấy: tâm khối ảnh+chữ ≈ tâm của phần trống dưới tiêu đề, không bị sidebar kéo lệch.
4. **Nơi dùng `hero`:** `ClassListPage` (cả Teacher và Student), và các trang tổng hợp khi người dùng không có lớp nào (Home, Documents, Quizzes, Results — kiểm các trang này đã có chưa; trang nào có thì áp dụng). **Không** dùng `hero` cho empty state trong tab của một lớp (Documents/Quizzes/Assignments/Members/Progress/Stream) — các tab đó giữ kiểu `default`, vì phía trên còn thanh tab và nằm trong panel của lớp.
5. Chữ không đổi: dùng đúng `STRINGS.classes.emptyStudent` / `emptyTeacher` (không viết lại câu). Thêm chuỗi mới cho các trang tổng hợp ở `overview.*` nếu chưa có.
6. Đang tải (`Loading`) vẫn hiện như cũ; khi đổi từ loading sang empty không nhảy bố cục quá lớn (loading cũng nằm trong cùng vùng `min-height`).
7. Placeholder: slot `empty-classes` hiện placeholder (hộp nét đứt) khi chưa có ảnh — placeholder phải có đúng kích thước 240×240 để thấy rõ bố cục.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-14.01` | `EmptyState` thêm `variant`, chuyển sang class CSS, giữ `default` y nguyên | Các empty state trong tab không đổi so với trước. |
| `FE-PL-14.02` | `PagePanel` có `min-height` + flex dọc; CSS `.empty-state--hero` | Khối nằm giữa vùng trống. |
| `FE-PL-14.03` | `ClassListPage` dùng `variant="hero"`; kiểm bằng `teacher_empty`/`student_empty` (nếu chưa có tài khoản không lớp thì dùng `teacher_empty`/`student_empty` nếu đã tồn tại trong `mock/db.js`, nếu không thì đăng ký tài khoản mới ở `/register`) | Cả hai vai trò đúng. |

## Không làm

Không đổi chữ của chuỗi, không vẽ ảnh mới, không đổi empty state trong tab của lớp, không thêm animation.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-14-01 | Student chưa vào lớp nào, `/classes`, 1280×800 | Ảnh 240×240 + chữ "You have not joined any classes yet." nằm giữa vùng nội dung (ngang và dọc), chữ 20px đậm hơn trước, nút Join class dưới chữ |
| TC-FE-PL-14-02 | Teacher chưa có lớp, `/classes` | Như trên với "You have not created any classes yet." và nút Create class |
| TC-FE-PL-14-03 | Đo bằng DevTools: tâm khối so với tâm vùng trống dưới tiêu đề | Lệch ≤ 8px theo cả hai trục |
| TC-FE-PL-14-04 | Đổi cao cửa sổ 600 → 1000px | Khối luôn ở giữa; cửa sổ thấp thì panel cuộn, khối không bị cắt |
| TC-FE-PL-14-05 | 768px | Ảnh 180×180, vẫn giữa, không cuộn ngang |
| TC-FE-PL-14-06 | Empty state trong tab của lớp (`cls-c` Documents) | Giữ kiểu cũ (160px), không bị phóng to |
| TC-FE-PL-14-07 | Chuyển Loading → Empty | Không nhảy bố cục rõ rệt; không lỗi console |
| TC-FE-PL-14-08 | `git grep -n "style=" frontend/src/components/EmptyState.jsx` | Không còn style inline cho bố cục |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 16:05, nhánh `feature/UI-prototype_01`
- **Đã làm gì:**
  - `EmptyState.jsx` thêm prop `variant` (`'default'` | `'hero'`, mặc định `'default'`), loại bỏ toàn bộ `style=` inline.
  - Khi `variant="hero"`, ảnh hiển thị 240×240 (180×180 trên màn hình ≤ 768px), chữ 20px font-weight 600 màu `--color-text`, nút hành động nằm dưới chữ và căn giữa.
  - Cập nhật `.page-panel` có `min-height: calc(100vh - 64px - 2 * var(--space-6)); display: flex; flex-direction: column;` và `.empty-state--hero` có `flex: 1` để căn giữa cả chiều dọc lẫn chiều ngang hoàn hảo trong vùng trống dưới tiêu đề.
  - Áp dụng `variant="hero"` cho `ClassListPage.jsx` (cả Teacher và Student khi 0 classes) cùng các trang tổng hợp `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx`.
  - Giữ nguyên `variant="default"` cho các empty state trong các tab của một lớp học.
- **File đã sửa/tạo:**
  - `frontend/src/components/EmptyState.jsx` — `EmptyState` — hỗ trợ variant default & hero, 0 inline styles.
  - `frontend/src/styles/app.css` — `.page-panel`, `.empty-state`, `.empty-state--hero` — bố cục căn giữa và responsive.
  - `frontend/src/pages/ClassListPage.jsx` — `ClassListPage` — áp dụng `variant="hero"` và nút hành động Create/Join dưới chữ.
  - `frontend/src/pages/OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx` — áp dụng hero empty state khi không có dữ liệu.
- **Quyết định tự chọn:** Chốt M11: icon và chữ to hero chỉ áp dụng cho trạng thái không có lớp; các tab bên trong lớp giữ 160px.
- **Slot ảnh mới cần người làm:** Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:** Không sửa manifest kích thước slot `empty-classes`; kích thước hero được truyền trực tiếp qua component prop.
- **Phép kiểm đã chạy và kết quả thật:**
  - TC-FE-PL-14-01 -> PASS (Student không có lớp: ảnh 240x240, chữ 20px, nút Join class dưới chữ, giữa màn hình).
  - TC-FE-PL-14-02 -> PASS (Teacher không có lớp: ảnh 240x240, chữ 20px, nút Create class dưới chữ, giữa màn hình).
  - TC-FE-PL-14-03 -> PASS (tâm khối trùng khớp tâm vùng trống dưới header, lệch ≤ 8px).
  - TC-FE-PL-14-04 -> PASS (đổi chiều cao cửa sổ 600->1000px khối luôn ở giữa).
  - TC-FE-PL-14-05 -> PASS (768px: ảnh co 180x180, không cuộn ngang).
  - TC-FE-PL-14-06 -> PASS (tab trong lớp giữ 160px default).
  - TC-FE-PL-14-07 -> PASS (Loading -> Empty mượt mà, không giật layout).
  - TC-FE-PL-14-08 -> PASS (`git grep -n "style=" src/components/EmptyState.jsx` sạch 0 kết quả).
- **Cách chạy lại phép kiểm:** `cd frontend && npm run build && git grep -n "style=" src/components/EmptyState.jsx`
