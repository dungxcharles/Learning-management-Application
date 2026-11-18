# FE-PL-01 — Xóa chữ đen LearnClass, phóng to logo sidebar

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) · **Đầu ra:** sidebar chỉ còn một logo, to hơn.

## Hiện trạng (đã kiểm trên code)

- `src/components/Layout.jsx`, khối `.sidebar-brand`: `AssetImage slot="brand-logo" width={120} height={28}` **và** `<span>{STRINGS.brand.name}</span>` ngay sau đó. Span này là **chữ đen "LearnClass" thừa**.
- `public/assets/brand/logo.svg` đã **có sẵn chữ "LearnClass"** (viewBox `0 0 210 28`, "Learn" xám đậm + "Class" cam). Vì vậy chữ đen là bản lặp.
- Đang hiển thị nhỏ: viewBox rộng 210 mà ép `width=120` nên logo thật sự chỉ cao ~16px.
- Sidebar rộng 240px, `.sidebar-brand` cao 64px (bằng topbar, giữ nguyên để hai đường kẻ ngang thẳng hàng), padding ngang `--space-5`.
- `brand-logo` còn dùng ở `components/welcome/WelcomeNavbar.jsx` và `WelcomeFooter.jsx` (cũng 120×28). **Không đụng hai chỗ này.**

## Yêu cầu

1. Xóa `<span>{STRINGS.brand.name}</span>` khỏi sidebar. Chữ thương hiệu chỉ còn trong ảnh logo.
2. Phóng to logo trong sidebar: truyền riêng `width={208} height={28}` (tỉ lệ gốc 210:28, vừa khung sidebar sau khi giảm padding ngang `.sidebar-brand` xuống `--space-4`). **Không đổi mặc định của slot `brand-logo` trong manifest** để Welcome không bị ảnh hưởng.
3. Giữ `alt={STRINGS.brand.name}` trên ảnh (đây là tên truy cập được cho người dùng đọc màn hình).
4. Logo vẫn là link; đích tạm là `/classes`. Sau khi [FE-PL-09](fe-pl-09-sidebar-aggregate.md) xong thì đổi thành `/home` (ghi việc này vào Bàn giao nếu 09 chưa làm).
5. ≤ 768px `.sidebar-brand` đang `display: none`: giữ nguyên.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-01.01` | Bỏ span chữ, chỉnh kích thước logo + padding `.sidebar-brand` trong `app.css` | Sidebar có đúng 1 chữ "LearnClass" (trong ảnh), logo to rõ. |
| `FE-PL-01.02` | Kiểm 1280px và 768px, kiểm Welcome không đổi | Không tràn ngang, Welcome navbar/footer y nguyên. |

## Không làm

Không vẽ lại logo, không sửa file svg, không đổi màu thương hiệu.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-01-01 | Đăng nhập, nhìn góc trái trên | Một logo, không có chữ đen nào cạnh logo |
| TC-FE-PL-01-02 | So chiều cao logo trước/sau (DevTools) | Cao ≈ 28px (trước ≈ 16px), rộng ≈ 208px, không bị cắt |
| TC-FE-PL-01-03 | Mở `/` (Welcome) | Navbar và footer không đổi |
| TC-FE-PL-01-04 | Đường kẻ dưới logo và dưới topbar | Cùng một độ cao (64px) |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:05, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Bỏ `<span>{STRINGS.brand.name}</span>` trong `.sidebar-brand` của `Layout.jsx`, loại bỏ hoàn toàn chữ đen LearnClass thừa cạnh logo.
  - Phóng to logo trong sidebar với `width={208} height={28}`, điều chỉnh padding ngang `.sidebar-brand` thành `--space-4`.
  - Giữ nguyên `alt={STRINGS.brand.name}`.
  - Giữ nguyên logo Welcome navbar và footer (120x28).
  - Giữ nguyên `display: none` cho `.sidebar-brand` tại breakpoint <= 768px.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/Layout.jsx` — bỏ text thừa, chỉnh kích thước logo 208x28.
  - `src/styles/app.css` — `.sidebar-brand` padding `0 var(--space-4)`.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Link logo trỏ `/classes`, sẽ đổi sang `/home` khi làm FE-PL-09.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Đổi link logo thành `/home` sau khi hoàn thành FE-PL-09.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Không đổi slot `brand-logo` trong manifest.js vì Welcome page đang dùng chung.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-01-01..04 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra giao diện trên dev server `http://localhost:5173/classes`.
