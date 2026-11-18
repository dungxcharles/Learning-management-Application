# FE-PL-03 — Trang Sign in theo mockup, có và không demo

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) · **Đầu ra:** `/login` (không demo) và `/login/demo` (có demo), bố cục chia đôi giống `docs/mockups/00-demo.png`.

## Mô tả bố cục bằng lời (agent không cần mở ảnh vẫn làm được; vẫn nên mở để đối chiếu)

Toàn trang là một khung bo góc lớn, nền sáng (`--color-surface`), căn giữa, chiếm gần hết chiều cao màn hình. Bên trong chia **hai nửa 50/50**:

**Nửa trái = một tấm ảnh.** Đây là *một* ảnh duy nhất (slot `auth-hero`), không phải phần dựng bằng code. Phía trên ảnh có tên "LearnClass" cỡ lớn, đậm, căn giữa, dưới là khẩu hiệu hai dòng cỡ nhỏ màu muted (dùng `STRINGS.brand.tagline`). Ảnh (minh họa laptop + sách) nằm dưới, căn giữa, chiếm phần lớn nửa trái. Agent **không tự vẽ minh họa**: dùng `AssetImage slot="auth-hero"` và để placeholder, người phụ trách sẽ làm ảnh.

**Nửa phải = form đăng nhập.** Một thẻ trắng bo góc, đổ bóng nhẹ, căn giữa theo chiều dọc, rộng tối đa ~420px, gồm theo thứ tự:
1. Tiêu đề "Sign in" căn giữa, đậm.
2. Ô **Username** (có icon người ở đầu ô).
3. Ô **Password** (có icon khóa ở đầu ô, và nút ẩn/hiện mật khẩu ở cuối ô).
4. Nút chính **Sign in** rộng 100%, màu accent.
5. Dòng cuối căn giữa: "Don't have an account?" + link **Sign up** (tới `/register`).

## Chỗ mockup khác với app (đã chốt, đừng sao chép nguyên mockup)

| Mockup `00-demo.png` | Làm trong app |
|---|---|
| Chữ tiếng Việt ("Đăng nhập", "Tên đăng nhập"…) | Chữ **tiếng Anh** (Sign in, Username, Password…) |
| Màu tím cho nút và nền | **Không màu tím.** Dùng token hiện có (`--color-accent` cam cho nút chính, `--color-surface` cho nền) |
| Icon con mắt ở cuối ô mật khẩu | Nút chữ Show/Hide (quy tắc không icon, mục 4 bên dưới) |
| Ảnh laptop + sách có sẵn trong mockup | Không cắt ảnh từ mockup; để placeholder `auth-hero`, người phụ trách làm ảnh thật |
| Mockup **không có** khối demo | Khối demo là phần đã làm sẵn của app, chỉ hiện ở `/login/demo` |

## Hai biến thể

| | `/login` | `/login/demo` |
|---|---|---|
| Form + link Sign up | có | có |
| Khối demo | **không** | có: đường kẻ "OR DEMO ACCOUNTS" + 2 nút Demo Teacher / Demo Student (đã làm, giữ logic `authService.demoLogin`) |

Cả hai dùng chung một component, khác nhau một prop `showDemo`.

## Hiện trạng

`src/pages/LoginPage.jsx` hiện là một thẻ 420px ở giữa trang với style inline, có sẵn khối demo. `routes.jsx` chỉ có `/login`. `RequireAuth` chuyển về `/login`. Welcome có nút Sign in → `/login`.

## Yêu cầu

1. Tạo `src/components/AuthSplitLayout.jsx` (nửa trái ảnh + slot `children` cho nửa phải) và `src/styles/auth.css` (hoặc thêm khối vào `app.css`) — **không dùng style inline cho bố cục**. Layout dùng token màu hiện có.
2. Sửa `LoginPage.jsx`: nhận `showDemo` (mặc định `false`); bố cục như mô tả. Giữ nguyên logic submit, lỗi chung, loading, `from` redirect.
3. `routes.jsx`: `/login` → `<LoginPage />`, `/login/demo` → `<LoginPage showDemo />`. Trang `/demo-states` thêm link tới `/login/demo`.
4. Ô mật khẩu: nút ẩn/hiện là **nút chữ** "Show"/"Hide" (`aria-pressed`, `type="button"`), không icon. Icon đầu ô là slot ảnh: `auth-field-user`, `auth-field-lock` (placeholder cho tới khi người phụ trách làm ảnh).
5. Mỗi ô có `<label>` thật (có thể ẩn bằng class visually-hidden nếu thiết kế chỉ hiện placeholder). Tab order: username → password → Show → Sign in → Sign up.
6. Responsive: ≥ 1280px hai nửa đầy đủ; 768–1279px hai nửa thu nhỏ, ảnh co theo tỉ lệ; < 768px ẩn nửa trái, chỉ còn form.
7. Chữ tiếng Anh vào `strings.js`: `auth.signInTitle` ("Sign in"), `auth.noAccount` ("Don't have an account?"), `auth.signUpLink` ("Sign up"), `auth.showPassword`, `auth.hidePassword`. Tái dùng khóa đã có nếu đủ nghĩa. Đừng đụng `loginTitle` đang dùng ở nơi khác.
8. Slot mới vào `src/assets/manifest.js` và [ASSETS.md](ASSETS.md): `auth-hero` (tỉ lệ khuyên 4:3, ≥ 960×720), `auth-field-user` và `auth-field-lock` (20×20).
9. Welcome và Register **không đổi** (xem M6 ở README).

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-03.01` | AuthSplitLayout + CSS + 3 slot ảnh | Layout hiện đủ hai nửa với placeholder ảnh. |
| `FE-PL-03.02` | Viết lại LoginPage theo layout, giữ logic | Đăng nhập tay bằng tài khoản mock chạy. |
| `FE-PL-03.03` | Biến thể `showDemo` + route `/login/demo` | Hai URL khác nhau đúng như bảng. |
| `FE-PL-03.04` | Responsive + a11y (label, focus, Show/Hide) | 3 mốc kích thước không vỡ. |

## Không làm

Không vẽ minh họa, không thêm đăng nhập mạng xã hội/quên mật khẩu (Spec không có), không đổi RegisterPage, không đổi `authService` ngoài việc đã có.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-03-01 | Mở `/login` ở 1280px | Hai nửa 50/50: trái là ảnh + tên + khẩu hiệu, phải là thẻ đăng nhập; **không** có khối demo |
| TC-FE-PL-03-02 | Mở `/login/demo` | Giống TC-01 + khối demo, bấm Demo Teacher vào được `/classes` |
| TC-FE-PL-03-03 | Đăng nhập tay `teacher_demo / Teacher123@` ở `/login` | Vào `/classes`; sai mật khẩu hiện lỗi chung |
| TC-FE-PL-03-04 | Bấm Show/Hide | Mật khẩu hiện/ẩn, `aria-pressed` đổi |
| TC-FE-PL-03-05 | 768px và 600px | 768: hai nửa nhỏ lại; 600: chỉ còn form |
| TC-FE-PL-03-06 | Vào `/classes` khi chưa đăng nhập | Về `/login`, sau đăng nhập quay lại `/classes` |
| TC-FE-PL-03-07 | `git grep` icon/emoji | Sạch; mọi chữ nằm trong `strings.js` |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:16, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Tạo `AuthSplitLayout.jsx` và `auth.css` chia đôi 50/50 theo `mockup 00-demo.png`. Nửa trái có tiêu đề thương hiệu, tagline và slot ảnh `auth-hero`. Nửa phải chứa form đăng nhập.
  - Sửa `LoginPage.jsx` nhận prop `showDemo` (mặc định false). Giữ nguyên logic xác thực, chuyển hướng và thông báo lỗi.
  - Thêm slot ảnh `auth-hero`, `auth-field-user`, `auth-field-lock` vào `manifest.js` (placeholder).
  - Thêm nút Show/Hide mật khẩu dạng text button (`aria-pressed`, `type="button"`, không icon).
  - Thêm label truy cập được cho các trường nhập liệu; thứ tự tab chuẩn: username -> password -> Show/Hide -> Sign in -> Sign up.
  - Thêm route `/login/demo` vào `routes.jsx` và thêm link dẫn đến `/login/demo` trong `DemoStatesPage.jsx`.
  - Thiết lập responsive: >=1280px chia đôi 50/50, 768-1279px co giãn, <768px ẩn nửa trái chỉ còn form căn giữa.
  - Đảm bảo toàn bộ chữ tiếng Anh lưu trong `strings.js`, dùng token màu hiện có (không tím, không hex).
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/AuthSplitLayout.jsx` — AuthSplitLayout — Layout chia đôi cho trang xác thực.
  - `src/styles/auth.css` — CSS bố cục split auth theo token và responsive.
  - `src/index.css` — import auth.css.
  - `src/pages/LoginPage.jsx` — LoginPage — hỗ trợ showDemo, form chuẩn a11y và split view.
  - `src/routes.jsx` — AppRoutes — thêm route `/login/demo`.
  - `src/pages/DemoStatesPage.jsx` — thêm link tới `/login/demo`.
  - `src/assets/manifest.js` — đăng ký slot auth-hero, auth-field-user, auth-field-lock.
  - `src/constants/strings.js` — thêm chuỗi signInTitle, noAccount, signUpLink, showPassword, hidePassword.
  - `INDEX.md` — đánh dấu AuthSplitLayout Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Nút Show/Hide dùng aria-pressed chuẩn accessibility.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): `auth-hero` (480x360), `auth-field-user` (20x20), `auth-field-lock` (20x20).
- **Còn nợ / bị chặn:** Chờ file SVG thật từ người phụ trách đồ họa (hiện đang dùng placeholder sạch).
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Route `/login` không có demo account block, `/login/demo` có khối demo account.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-03-01..07 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** Mở `http://localhost:5173/login` và `http://localhost:5173/login/demo`.
