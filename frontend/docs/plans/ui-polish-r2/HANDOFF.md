# HANDOFF — UI Polish đợt 2

Mới nhất ở TRÊN CÙNG. Kiêm vai trò `CURRENT.md` của đợt này (không ghi `CURRENT.md` ở gốc repo).

## Mẫu một mục

```text
### [YYYY-MM-DD HH:mm] FE-PL-xx — <tên case> — <PASS | FAIL | Chưa chạy | Dừng giữa chừng | Đang làm>
Đang sửa file: (khi Đang làm / Dừng giữa chừng)
Next action:
Đã làm: (5–10 dòng, nói bằng hành vi nhìn thấy được)
File chính đụng tới: (path + export)
Quyết định tự chọn:
Slot ảnh mới cần người làm: (id, kích thước)
Còn nợ / chặn:
Agent kế tiếp cần biết:
Phép kiểm + kết quả: link tới EVIDENCE.md
git status ngoài frontend/: (phải là "không có")
```

---

### [2026-11-18 16:05] FE-PL-13, FE-PL-14, FE-PL-15 — Hoàn thành UI Polish đợt 2 — PASS
Next action: Sẵn sàng bàn giao cho người dùng / QA nghiệm thu đợt 2.
Đã làm:
- FE-PL-13: Chuyển sidebar sang `position: fixed; left: 0; top: 0; bottom: 0; width: 240px;` (trên màn ≥ 1024px), `.app-content-wrapper` thêm `margin-left: 240px; overflow-x: clip;`. Bỏ `overflow-x: hidden` khỏi `.app-container`. Tách `.sidebar-footer` (Profile & Sign out) xuống đáy, cố định không bị cuộn mất khi cửa sổ thấp (500px). Màn < 1024px: sidebar thành thanh ngang sticky ở đầu trang.
- FE-PL-14: `EmptyState` hỗ trợ prop `variant="hero"` (ảnh 240×240, chữ 20px font-weight 600, nút hành động căn giữa dưới chữ). Bỏ sạch `style=` inline. `.page-panel` có `min-height: calc(100vh - 64px - 2 * var(--space-6))` và flex dọc; `.empty-state--hero` có `flex: 1` căn giữa tuyệt đối theo cả 2 trục. Áp dụng cho `ClassListPage` và các trang overview (0 classes). Giữ nguyên kiểu compact default cho các tab bên trong lớp.
- FE-PL-15: Đổi `AuthSplitLayout` sang ảnh nền `auth-hero` phủ kín khung (`position: absolute; inset: 0; object-fit: cover; z-index: 0`). Xóa chữ "LearnClass" và tagline dựng bằng code vì đã có sẵn trong ảnh. Thẻ đăng nhập đè lên nửa phải của khung (`z-index: 1`, cột trái trống). Thẻ có nền `--color-bg` đặc, max-width 420px. Responsive < 768px: ẩn ảnh nền, thẻ căn giữa trang.
File chính đụng tới:
- `src/styles/app.css` (FE-PL-13, FE-PL-14)
- `src/styles/auth.css` (FE-PL-15)
- `src/components/Layout.jsx` (FE-PL-13)
- `src/components/EmptyState.jsx` (FE-PL-14)
- `src/pages/ClassListPage.jsx`, `OverviewDocumentsPage.jsx`, `OverviewQuizzesPage.jsx`, `ResultsPage.jsx` (FE-PL-14)
- `src/components/AuthSplitLayout.jsx` (FE-PL-15)
- `src/assets/manifest.js` (FE-PL-15 slot auth-hero 16:9)
Quyết định tự chọn:
- M10: Màn hình < 1024px sidebar thành thanh ngang sticky ở đầu trang.
- M11: Hero empty state chỉ áp dụng cho trường hợp không có lớp; các tab trong lớp giữ kiểu compact.
- FE-D-18: Chữ và khẩu hiệu nằm trong ảnh `auth-hero`, không dựng code.
Slot ảnh mới cần người làm: `auth-hero` (16:9, ≥ 1920×1080, nửa trái tên+khẩu hiệu+minh họa, nửa phải để nền trống).
Còn nợ / chặn: Không.
Agent kế tiếp cần biết: Không đặt lại `overflow-x: hidden` lên `.app-container`.
Phép kiểm + kết quả: Xem [EVIDENCE.md](EVIDENCE.md) và [TESTS.md](TESTS.md). Build 111 modules OK, 0 lỗi.
git status ngoài frontend/: không có

---

### [2026-11-18] Khởi tạo đợt 2 — Chưa bắt đầu code
Next action: làm FE-PL-13, 14, 15 (độc lập).
Đã làm: viết spec 3 case. Đợt 1 đã xong, không làm lại.
Agent kế tiếp cần biết: agent đợt 1 hiểu sai Sign in thành "hai nửa bằng code". Đúng là ảnh `auth-hero` làm NỀN, thẻ đăng nhập đè lên nửa phải ảnh; tên và khẩu hiệu nằm trong ảnh. Sidebar không dùng `sticky` (nguyên nhân: `overflow-x: hidden` ở `.app-container`).
git status ngoài frontend/: không có
