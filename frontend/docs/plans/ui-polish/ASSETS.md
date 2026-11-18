# ASSETS — slot ảnh mới của vòng UI Polish

[Danh mục](README.md)

Thay cho `docs/ui-assets.md` ở gốc repo (không ghi file đó ở vòng này). Agent thêm slot vào `src/assets/manifest.js`, **chưa có file ảnh thì để `AssetImage` hiện placeholder**, rồi thêm/cập nhật một dòng ở đây. Người phụ trách làm ảnh và đặt vào `frontend/public/assets/...`, sau đó đổi cột "Trạng thái".

Quy tắc: không emoji, không ký tự trang trí, không thư viện icon. Không màu tím. Ảnh nào cũng đi qua `AssetImage`.

| Slot id | Kích thước | Dùng ở đâu | Case | Đường dẫn ảnh dự kiến | Trạng thái |
|---|---|---|---|---|---|
| `auth-hero` | tỉ lệ 4:3, ≥ 960×720 | Nửa trái trang Sign in (`AuthSplitLayout`) | 03 | `/assets/auth/hero.svg` | Đã có file SVG |
| `auth-field-user` | 20×20 | Đầu ô Username ở Sign in | 03 | `/assets/auth/field-user.svg` | Đã có file SVG |
| `auth-field-lock` | 20×20 | Đầu ô Password ở Sign in | 03 | `/assets/auth/field-lock.svg` | Đã có file SVG |
| `nav-stream` | 20×20 | Tab Stream trong lớp (`TabStrip`) | 04 | `/assets/nav/stream.svg` | Đã có file SVG |
| `empty-stream` | 160×160 | Empty state "No posts yet." của tab Stream | 04 | `/assets/empty/stream.svg` | Đã có file SVG |
| `nav-home` | 20×20 | Mục Home ở sidebar | 09 | `/assets/nav/home.svg` | Đã có file SVG |
| `nav-results` | 20×20 | Mục Results ở sidebar | 09 | `/assets/nav/results.svg` | Đã có file SVG |
| `ui-bell` | 20×20 | Nút chuông thông báo ở topbar | 10 | `/assets/ui/bell.svg` | Đã có file SVG |

## Slot đã có, case này dùng lại và cập nhật tối ưu

- `brand-logo`: Đã cập nhật file `/assets/brand/logo.svg` với viewBox 208×28 chuẩn hiển thị sắc nét cho Sidebar.
- `nav-documents`, `nav-quizzes`, `nav-assignments`: Đã cập nhật bộ 3 icon phân biệt rõ ràng (Documents = file giấy gấp góc; Quizzes = đồng hồ stopwatch + tick; Assignments = khay bài nộp inbox + upload arrow).
- `ui-attach`, `ui-more`, `ui-file-pdf` / `ui-file-docx` / `ui-file-txt`, `nav-classes`, `nav-profile`, `nav-logout`, `empty-classes`, `empty-documents`, `empty-quizzes`, `empty-assignments`, `empty-members`, `empty-progress`.

## Backlog ảnh (không làm ở vòng này)

**BL-01:** icon Document, Quiz, Assignment đang quá giống nhau, cần vẽ lại. Trong lúc chờ, UI phân biệt loại bằng **nhãn chữ** (pill `Document` / `Quiz` / `Assignment`).

## Slot phát sinh trong lúc làm

Agent thêm dòng mới ở đây nếu tự thêm slot (ghi lý do ở Bàn giao case):

| Slot id | Kích thước | Dùng ở đâu | Case | Đường dẫn ảnh dự kiến | Trạng thái |
|---|---|---|---|---|---|
| _(chưa có)_ | | | | | |
