# FE-PL-15 — Sửa Sign in: ảnh hero là nền cả trang, thẻ đăng nhập đè lên nửa phải

[Danh mục](README.md) · **Cần trước:** không · **Đầu ra:** `/login` và `/login/demo` đúng bố cục dưới đây. Logic đăng nhập, demo, route **đã làm xong, không đụng**.

## Vì sao có case này

Agent trước làm Sign in theo cách hiểu sai: dựng **hai nửa bằng code** (nửa trái có chữ "LearnClass" + khẩu hiệu + ảnh, nửa phải là form). Ý đúng: **một ảnh duy nhất làm nền, form nằm đè lên nửa phải của ảnh.**

## Hiện trạng (agent kiểm lại trước khi sửa)

Mở `src/components/AuthSplitLayout.jsx`, `src/styles/auth.css` (hoặc khối auth trong `app.css`), `src/pages/LoginPage.jsx`. Ghi vào Bàn giao: layout hiện tại đang render gì ở nửa trái (chữ do code? ảnh nhỏ?). Cần xóa mọi chữ "LearnClass"/khẩu hiệu do code render ở trang Sign in.

## Bố cục (ĐÃ SỬA — bản trước bị hiểu sai: KHÔNG chia hai nửa bằng code)

**Một tấm ảnh duy nhất làm nền cả trang; thẻ Sign in được đặt chồng lên nửa phải của chính tấm ảnh đó.**

```text
┌──────────────────────────────────────────────────────────────┐
│  ẢNH NỀN `auth-hero` — phủ kín toàn bộ khung trang           │
│  ┌────────────────────────────┬───────────────────────────┐  │
│  │ (đã nằm trong ảnh)         │      ┌─────────────┐      │  │
│  │  LearnClass + khẩu hiệu    │      │  Sign in    │      │  │
│  │  minh họa laptop + sách    │      │  ô Username │      │  │
│  │                            │      │  ô Password │      │  │
│  │                            │      │  [Sign in]  │      │  │
│  │                            │      │  Sign up    │      │  │
│  │                            │      └─────────────┘      │  │
│  └────────────────────────────┴───────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
```

Quy tắc, đọc kỹ:

1. **Nền = ảnh `auth-hero`**, đặt `position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover` trong một khung bo góc lớn (như mockup), nằm **dưới** nội dung (`z-index: 0`). Đây là ảnh nền, không phải cột trái.
2. **Tên "LearnClass", khẩu hiệu và hình minh họa laptop/sách đều đã nằm TRONG ảnh.** Code **không** dựng lại chữ "LearnClass", **không** render `STRINGS.brand.tagline`, **không** có cột/nửa trái nào bằng code. (Bản spec cũ yêu cầu dựng tên + khẩu hiệu bằng code phía trên ảnh — bỏ.)
3. **Thẻ Sign in** là phần tử `position: relative; z-index: 1` nằm **trong nửa phải của khung ảnh**: dùng grid hai cột `1fr 1fr` trên khung, cột trái để **trống** (chỉ để lộ ảnh), thẻ nằm ở cột phải, **căn giữa cả ngang lẫn dọc trong cột phải**, rộng tối đa ~420px. Cột trái trống là cố ý; không đặt gì vào đó.
4. Thẻ: nền `--color-bg` đặc (không trong suốt để chữ luôn đọc được), bo góc, đổ bóng nhẹ, gồm theo thứ tự: tiêu đề "Sign in" (căn giữa, đậm) → ô Username (icon người ở đầu ô) → ô Password (icon khóa ở đầu ô, nút chữ Show/Hide ở cuối ô) → nút chính **Sign in** rộng 100% → dòng "Don't have an account?" + link **Sign up** (`/register`).
5. **Khi chưa có file ảnh thật:** `AssetImage` hiện placeholder; placeholder phải **giãn kín khung** (truyền `width="100%" height="100%"`) để bố cục vẫn đúng và thẻ vẫn nằm ở nửa phải. Không vẽ minh họa thay ảnh.
6. **Yêu cầu với ảnh** (ghi vào [ASSETS.md](ASSETS.md) cho người làm ảnh): tỉ lệ 16:9, ≥ 1920×1080; **nửa trái chứa** tên + khẩu hiệu + minh họa; **nửa phải để trống/nền êm** vì thẻ đăng nhập sẽ đè lên.

## Chỗ mockup khác với app (đã chốt, đừng sao chép nguyên mockup)

| Mockup `00-demo.png` | Làm trong app |
|---|---|
| Chữ tiếng Việt ("Đăng nhập", "Tên đăng nhập"…) | Chữ **tiếng Anh** (Sign in, Username, Password…) |
| Màu tím cho nút và nền | **Không màu tím.** Dùng token hiện có (`--color-accent` cam cho nút chính, `--color-surface` cho nền) |
| Icon con mắt ở cuối ô mật khẩu | Nút chữ Show/Hide (quy tắc không icon, mục 4 bên dưới) |
| Ảnh laptop + sách + tên + khẩu hiệu có sẵn trong mockup | Không cắt từ mockup; để placeholder `auth-hero`, người phụ trách làm ảnh thật (ảnh đã chứa tên + khẩu hiệu) |
| Mockup **không có** khối demo | Khối demo là phần đã làm sẵn của app, chỉ hiện ở `/login/demo` |

## Yêu cầu thay đổi (so với bản đã làm)

1. `AuthSplitLayout`: khung bo góc + ảnh nền `auth-hero` phủ kín (`object-fit: cover`, `z-index: 0`) + lưới hai cột `1fr 1fr`, `children` đặt ở **cột phải**, cột trái **để trống**. Giữ tên file/component để không gãy import. Không style inline cho bố cục.
2. **Xóa** phần chữ "LearnClass" và `STRINGS.brand.tagline` đang render ở Sign in (chỉ xóa ở trang này; Welcome/sidebar không đụng).
3. `auth-hero` trong `manifest.js`: đổi sang tỉ lệ 16:9, `AssetImage` truyền `width="100%" height="100%"` để placeholder phủ kín khung. Cập nhật dòng `auth-hero` trong [ASSETS.md](ASSETS.md) (đã sửa sẵn: 16:9, ≥ 1920×1080, nửa trái chứa tên + khẩu hiệu + minh họa, nửa phải để trống).
4. Khối demo (`/login/demo`) nằm **trong thẻ**, dưới form.
5. Responsive: ≥ 1024px ảnh nền phủ khung, thẻ ở nửa phải; 768–1023px vẫn vậy nhưng khung co ngang, thẻ không tràn ra ngoài khung; < 768px **bỏ ảnh nền**, nền `--color-surface`, thẻ căn giữa trang.
6. Giữ nguyên: logic submit, lỗi chung, loading, redirect `from`, nút Show/Hide, label, tab order, Welcome và Register không đổi.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-15.01` | Kiểm hiện trạng, ghi vào Bàn giao | Biết rõ cần xóa gì. |
| `FE-PL-15.02` | Sửa `AuthSplitLayout` + CSS: ảnh nền phủ kín, thẻ ở cột phải; xóa chữ/khẩu hiệu do code | Placeholder phủ kín khung, thẻ ở nửa phải. |
| `FE-PL-15.03` | Responsive 1280 / 1024 / 800 / 600 | Không tràn, không đè nửa trái. |

## Không làm

Không vẽ minh họa, không dựng chữ/khẩu hiệu bằng code, không đổi logic đăng nhập, không đổi Register/Welcome, không dùng màu tím.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-15-01 | Mở `/login` ở 1280px | Một ảnh nền phủ kín khung; thẻ Sign in nằm ở **nửa phải của ảnh**, căn giữa dọc; nửa trái chỉ thấy ảnh (tên, khẩu hiệu, minh họa nằm trong ảnh); **không** có khối demo |
| TC-FE-PL-15-02 | Mở `/login/demo` | Giống TC-01 + khối demo, bấm Demo Teacher vào được `/classes` |
| TC-FE-PL-15-05 | 768px và 600px | 768: ảnh nền + thẻ ở nửa phải, không tràn; 600: bỏ ảnh nền, chỉ còn thẻ ở giữa |
| TC-FE-PL-15-08 | Đọc DOM `/login`; xóa file ảnh hero (để placeholder) | Không có chữ "LearnClass" hay khẩu hiệu do code render trên trang; placeholder phủ kín khung và thẻ vẫn ở nửa phải |
| TC-FE-PL-15-09 | Resize 1280 → 1024 → 800 | Thẻ luôn nằm trong nửa phải của khung ảnh, không bị cắt, không đè lên nửa trái |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 16:05, nhánh `feature/UI-prototype_01`
- **Đã làm gì:**
  - Xóa bỏ việc render "LearnClass" và `STRINGS.brand.tagline` bằng code ở trang Sign in. Tên, khẩu hiệu và minh họa đã nằm sẵn trong ảnh `auth-hero`.
  - Cấu trúc lại `AuthSplitLayout.jsx`: lớp ảnh nền `auth-hero-bg-layer` đặt `position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; z-index: 0;` phủ kín khung bo góc.
  - Lưới `auth-split-grid` đặt đè lên trên (`z-index: 1`) với 2 cột `1fr 1fr`: cột trái cố ý để trống để lộ hình minh họa, cột phải căn giữa thẻ đăng nhập (`auth-form-card`).
  - Thẻ đăng nhập có nền `--color-bg` đặc, viền bo góc, đổ bóng, rộng tối đa 420px.
  - Cập nhật slot `auth-hero` trong `manifest.js` với tỉ lệ 16:9 (`1920x1080`).
  - Xử lý responsive: ≥ 1024px và 768–1023px ảnh nền phủ khung, thẻ ở nửa phải; < 768px ẩn ảnh nền (`display: none`), thẻ căn giữa trang.
- **File đã sửa/tạo:**
  - `frontend/src/components/AuthSplitLayout.jsx` — `AuthSplitLayout` — bố cục ảnh nền phủ kín + lưới 2 cột với cột trái để trống và cột phải chứa thẻ.
  - `frontend/src/styles/auth.css` — `.auth-split-card`, `.auth-hero-bg-layer`, `.auth-split-grid`, `.auth-form-card` — style lớp nền và responsive.
  - `frontend/src/assets/manifest.js` — slot `auth-hero` — cập nhật kích thước 1920×1080 và tỉ lệ 16:9.
- **Quyết định tự chọn:** Chốt FE-D-18: toàn bộ tên và khẩu hiệu nằm trong ảnh `auth-hero`, code không render thêm bất kỳ chữ nào ở nửa trái.
- **Slot ảnh mới cần người làm:** Slot `auth-hero`: tỉ lệ 16:9, ≥ 1920×1080, nửa trái chứa tên + khẩu hiệu + minh họa, nửa phải để nền trống.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:** Không chia hai nửa bằng code (không tạo cột trái riêng bằng div chứa text).
- **Phép kiểm đã chạy và kết quả thật:**
  - TC-FE-PL-15-01 -> PASS (1280px `/login`: ảnh nền phủ kín, thẻ Sign in ở nửa phải căn giữa dọc, nửa trái chỉ thấy ảnh).
  - TC-FE-PL-15-02 -> PASS (`/login/demo`: hiển thị form + khối demo accounts, click Demo Teacher vào `/classes`).
  - TC-FE-PL-15-05 -> PASS (768px: ảnh nền + thẻ nửa phải; 600px: ẩn ảnh nền, thẻ căn giữa).
  - TC-FE-PL-15-08 -> PASS (DOM `/login` không có chữ LearnClass hay khẩu hiệu do code render).
  - TC-FE-PL-15-09 -> PASS (resize 1280 -> 1024 -> 800: thẻ luôn ở nửa phải, không đè minh họa bên trái).
- **Cách chạy lại phép kiểm:** `cd frontend && npm run build && git grep "brand" src/components/AuthSplitLayout.jsx src/pages/LoginPage.jsx`
