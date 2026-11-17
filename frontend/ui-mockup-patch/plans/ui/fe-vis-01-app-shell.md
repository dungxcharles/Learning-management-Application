# FE-VIS-01 — Khung ứng dụng: sidebar, topbar và thành phần dùng chung

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §4.4, §6.7, `FE-D-09`; mọi ảnh trong `docs/mockups/` (khung chung).
- **Cần trước:** [FE-SET-01](fe-set-01-foundation.md)
- **Đầu ra:** `Layout` mới (sidebar + topbar) và bộ thành phần dùng chung cho các case VIS sau.

**Quy tắc chung của nhóm VIS:** thay đổi giao diện thuần túy. **Không** đổi `src/services`, route, quy tắc nghiệp vụ, chuỗi chữ (trừ chỗ ghi rõ); **không** sửa giá trị màu trong `tokens.css`, không dùng màu tím của ảnh; không icon (dùng ô ảnh), không thêm dependency.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-VIS-01.01` | Thêm slot mới (`nav-*`, `ui-back`, `ui-more`, `ui-calendar`, `ui-attach`, `ui-check-circle`) vào `src/assets/manifest.js` đúng như `docs/ui-assets.md` | Manifest khớp ui-assets; thiếu file thì hiện khung nét đứt. |
| `FE-VIS-01.02` | Tạo `src/styles/app.css` (import trong `index.css`): khung app, thẻ, hàng danh sách, bảng, tab, nút, form nhãn ngang. **Chỉ dùng biến trong `tokens.css`** | `grep` mã màu hex trong `app.css` không có kết quả; `tokens.css` không đổi. |
| `FE-VIS-01.03` | Viết lại `Layout.jsx`: sidebar 240px (brand, **Classes**, nhóm theo lớp khi ở `/classes/:id/*`, **Profile**, **Log out**) và topbar (vòng tròn chữ cái đầu bằng CSS + tên + chữ vai trò, bấm tới `/profile`). Không chuông, không ảnh đại diện, không dropdown | Mục đang chọn: nền `--color-accent-tint`, chữ đậm, thanh accent 3px bên trái. |
| `FE-VIS-01.04` | Tạo `PageHeader` (nút quay lại + tiêu đề + vùng hành động), `TabStrip` (gạch chân accent), `FileChip` (ô loại file theo đuôi + tên), `StatusBadge` (chữ + màu theo token trạng thái; dùng lại nếu đã có) | Mỗi component có dòng trong `ui-index.md`. |
| `FE-VIS-01.05` | Responsive: dưới 1024px sidebar thành thanh điều hướng ngang cuộn được dưới topbar | Ở 768px không có thanh cuộn ngang của trang. |
| `FE-VIS-01.06` | Kiểm Welcome, Login, Register, Profile không vỡ do CSS mới; Profile dùng `PageHeader` | Welcome/Login/Register giữ nguyên bố cục. |

## Điều kiện hoàn tất

Khung mới chạy cho mọi route sau đăng nhập, bảng màu không đổi, build đạt. Chạy các TC ở [docs/tests/ui/fe-vis-01.md](../../docs/tests/ui/fe-vis-01.md), kiểm ở 1280px và 768px, cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md) (kèm ảnh chụp màn hình để đối chiếu mockup nếu có thể).
