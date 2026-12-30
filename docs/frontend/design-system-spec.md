# LearnClass Frontend — Đặc tả Hệ thống Thiết kế (Design Specification)

**Mã tài liệu:** `FE-SDD-02` · **Phiên bản:** `v2.2` · **Bước SDD:** Bước 2B (*UI/UX Specification — Design System, Tokens, CSS Primitives, Motion & Responsive*)  
**Lịch sử chốt đặc tả trước triển khai:** `v1.0` (14/11/2026 — chốt bảng màu cam đóng băng `FE-D-09` & quy tắc không icon `FE-D-05`) → `v1.2` (07/12/2026 — `STAB` layout/portal) → `v2.0` (27/12/2026 — `PART-B` global controls & mobile drawer) → `v2.1` (29/12/2026 — `RMK` `.visually-hidden`, `@container` KPI, WOFF2 tự phục vụ `KT-024` & token Welcome v2/Mascot) → `v2.2` (30/12/2026 — token & nhịp `FE-STR-01` Spotlight)  
**Tệp thực thi chuẩn:** [tokens.css](../../frontend/src/styles/tokens.css) · [fonts.css](../../frontend/src/styles/fonts.css) · [index.css](../../frontend/src/index.css) · [app.css](../../frontend/src/styles/app.css) · [auth.css](../../frontend/src/styles/auth.css) · [welcome-v2.css](../../frontend/src/styles/welcome-v2.css) · [docs/ui-assets.md](../ui-assets.md)

---

## 1. Nguyên tắc Hệ thống Thiết kế & Quy tắc Đóng băng

1. **Nguồn màu duy nhất (`FE-D-09`, `KT-024`):** Toàn bộ màu sắc của ứng dụng bắt buộc khai báo tập trung tại `frontend/src/styles/tokens.css`. Nghiêm cấm viết trực tiếp mã `#hex`, `rgb()`, `rgba()`, `hsl()`, `hsla()` trong bất kỳ file `.css` hoặc `.jsx` nào khác *(ngoại lệ kỹ thuật duy nhất: `HeroShaderBackground.jsx` đọc biến CSS để chuyển sang uniform số cho WebGL, không định nghĩa màu riêng)*. Quy tắc này được kiểm tự động bởi [sourceRules.test.js](../../frontend/test/sourceRules.test.js).
2. **Đóng băng bảng màu cam cho khu vực sau đăng nhập (`FE-D-09`):** Ảnh mockup gốc dùng màu tím, nhưng sản phẩm LearnClass cố định bảng màu cam chủ đạo (`#F97316` / `#EA580C`). Các màu phụ (`--color-violet*`, `--color-pink*`, `--color-chip-*-text`) chỉ giới hạn phạm vi sử dụng trong trang công khai **Welcome (`/`)** (`FE-WEL-08`).
3. **Không thư viện icon, không emoji, không glyph (`FE-D-05`):** Mọi biểu tượng (sidebar, tệp, đồng hồ, cảnh báo, đóng modal, chevron...) đều phải render qua component `AssetImage` nạp từ `src/assets/manifest.js` (`public/assets/`). Ngoại lệ SVG duy nhất được duyệt là linh vật mèo cam (`FE-D-25`) và nét gạch chân/khung vẽ trang trí của Welcome (`ui-spec §4.3`).
4. **Tự chủ tài nguyên tĩnh & Không thêm thư viện ngoài (`KT-024`, `FE-D-06`):** Font chữ tự phục vụ dạng `.woff2` kèm giấy phép OFL 1.1; không gọi Google Fonts/CDN; không cài thư viện UI/CSS ngoài vào `frontend/package.json`.

---

## 2. Color Palette & Semantic Tokens (`src/styles/tokens.css`)

### 2.1. Bảng màu đầy đủ

| Nhóm | Token CSS | Giá trị khóa | Vai trò sử dụng | Phạm vi |
|---|---|---|---|---|
| **Accent** | `--color-accent` | `#F97316` | Màu nhấn chính (nút Primary, viền focus, gạch chân tab, thanh spotlight) | Toàn app |
| | `--color-accent-hover` | `#EA580C` | Trạng thái hover/active của nút Primary và chữ nhấn đậm | Toàn app |
| | `--color-accent-tint` | `#FFF3E8` | Nền nhạt của mục đang chọn, hàng spotlight, badge nhẹ | Toàn app |
| | `--color-accent-faint` | `#FFFAF5` | Nền phụ ấm rất nhạt | Toàn app |
| **Text** | `--color-text` | `#1C1917` | Chữ chính cấp 1 (tương phản ≥ 15:1 trên nền trắng) | Toàn app |
| | `--color-text-muted` | `#44403C` | Chữ phụ cấp 2 (nhãn, mô tả, metadata; tương phản ≥ 9:1) | Toàn app |
| | `--color-text-faint` | `#57534E` | Chữ cấp 3 (tiêu đề nhóm nhỏ, ghi chú; tương phản ≥ 6.9:1) | Toàn app |
| | `--color-text-inverse` | `#FFFFFF` | Chữ trên nền tối hoặc nền màu nhấn | Toàn app |
| **Surface & Border** | `--color-bg` | `#FFFFFF` | Nền thẻ `PagePanel`, Sidebar, Modal, Input | Toàn app |
| | `--color-surface` | `#F5F5F4` | Nền trang tổng thể sau đăng nhập | Toàn app |
| | `--color-surface-subtle` | `#FAFAF9` | Nền hover hàng bảng, thanh tab phụ | Toàn app |
| | `--color-surface-elevated` | `#FFFFFF` | Bề mặt thẻ nâng nổi | Toàn app |
| | `--color-border` | `#E7E5E4` | Viền mặc định cho thẻ, bảng, input, đường phân cách | Toàn app |
| | `--color-border-hover` | `#D6D3D1` | Viền khi rê chuột lên nút phụ hoặc thẻ tương tác | Toàn app |
| **State: Success** | `--color-success` / `-bg` / `-border` | `#16A34A` / `#F0FDF4` / `#BBF7D0` | Điểm ≥ 8, trạng thái `Published`/`Graded`/`Completed`/`Correct`, lưu thành công | Toàn app |
| **State: Warning** | `--color-warning` / `-bg` / `-border` | `#D97706` / `#FFFBEB` / `#FDE68A` | Điểm 5–7.99, `Not Started`/`Not Submitted`, cảnh báo thay file | Toàn app |
| **State: Danger** | `--color-danger` / `-bg` / `-border` | `#DC2626` / `#FEF2F2` / `#FECACA` | Điểm < 5, `Missing`/`Expired`, lỗi validation (`FieldError`), nút xóa | Toàn app |
| **State: Info** | `--color-info` / `-bg` / `-border` | `#2563EB` / `#EFF6FF` / `#BFDBFE` | Trạng thái `Submitted`/`In Progress`, nhãn loại tài nguyên | Toàn app |
| **Translucent & Glass** | `--color-overlay` | `rgba(0, 0, 0, 0.45)` | Lớp phủ nền sau Modal và Mobile Sidebar Drawer | Toàn app |
| | `--color-on-dark-hover` / `-badge` | `rgba(255, 255, 255, 0.1)` / `0.2` | Trạng thái hover & badge trên thanh tối | Toàn app |
| | `--color-glass-veil` / `--color-glass` | `rgba(255, 255, 255, 0.35)` / `0.55` | Lớp mờ trên ảnh `auth-hero` và thẻ kính `/login`, `/register` | Auth |
| | `--color-glass-border` / `-field` | `rgba(255, 255, 255, 0.72)` / `0.92` | Viền thẻ kính và nền ô nhập liệu trên trang Auth | Auth |
| **Welcome Secondary** | `--color-violet` / `-bg` / `-border` | `#7C3AED` / `#F5F3FF` / `#DDD6FE` | Nền/viền ô ảnh thẻ tính năng & chip Welcome | **Chỉ `/`** |
| | `--color-pink` / `-bg` / `-border` | `#DB2777` / `#FDF2F8` / `#FBCFE8` | Nền/viền ô ảnh thẻ tính năng & chip Welcome | **Chỉ `/`** |
| | `--color-chip-{classes,documents,quizzes,assignments,grading,progress}-text` | `#9A3412`, `#1D4ED8`, `#6D28D9`, `#15803D`, `#BE185D`, `#B45309` | Chữ trên 6 chip nổi Hero (đạt tương phản ≥ 4.5:1 trên nền trắng) | **Chỉ `/`** |
| **Mascot** | `--mascot-stripe` / `--mascot-tongue` | `#C2410C` / `#F472B6` | Vằn lông cam đậm và lưỡi mèo SVG (`FE-D-25`) | Mascot |

### 2.2. Quản lý Độ tương phản & Quyết định Mở (`PM-11`)

- Toàn bộ văn bản nội dung (`--color-text`, `--color-text-muted`, `--color-text-faint`) đạt độ tương phản từ **6.90:1 đến > 15:1** trên nền sáng.
- **Quyết định mở `PM-11` (`D12` — không tự đổi bảng màu đóng băng `FE-D-09`):** Trên trang Welcome, chữ cam `--color-accent` (`#F97316`) đạt `2.80:1` trên nền trắng và `2.05:1` trên vệt nền đậm nhất; chữ trắng trên nút cam đạt `2.80:1` (ngưỡng WCAG AA là `3:1` chữ lớn, `4.5:1` chữ thường). Hạng mục này được ghi nhận công khai chờ quyết định thiết kế màu nhấn ở phiên bản tiếp theo.

---

## 3. Typography System & Bảo toàn Bố cục Văn bản

### 3.1. Font tự phục vụ (`src/styles/fonts.css`)

| Family | Biến CSS | File WOFF2 tại `public/assets/fonts/` | Weight | Fallback |
|---|---|---|---|---|
| **Plus Jakarta Sans** | `--font-sans` | `PlusJakartaSans-Variable.woff2` | `200..800` | `system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif` |
| **JetBrains Mono** | `--font-mono` | `JetBrainsMono-{Medium,SemiBold,Bold}.woff2` | `500, 600, 700` | `ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace` |

Mọi quy tắc `@font-face` bắt buộc khai báo `font-display: swap` và đi kèm giấy phép `PlusJakartaSans-OFL.txt`, `JetBrainsMono-OFL.txt` (`SIL Open Font License 1.1`).

### 3.2. Thang Typography chuẩn

| Vai trò chữ | Font | Size | Weight | Line-height | Phần tử áp dụng |
|---|---|---:|---:|---:|---|
| Auth / Page Title | `--font-sans` | `24px` | `700` | `1.25–1.35` | `.auth-form-title`, `PageHeader` title |
| Section Heading | `--font-sans` | `16px–18px` | `700` | `1.35–1.4` | `.sidebar-brand-link`, `.home-section-header h2`, `.modal-title` |
| Body / Table / Input | `--font-sans` | `14px` | `400–500` | `1.5` | Nội dung chính, ô bảng, ô nhập, `.sidebar-link` |
| Compact Action / Tab | `--font-sans` | `13px` | `600` | `1.4` | `.global-status-tab`, `.class-visibility-tab`, `.field-error` |
| Meta / Caption / Badge | `--font-sans` | `11px–12px` | `600–700` | `1.3` | `.sidebar-section-title`, `.global-doc-meta`, `.app-user-role-badge` |
| Code / Join Code / Timer / Score | `--font-mono` | `13px–16px` | `600–700` | `1.2–1.4` | Mã lớp 6 ký tự, đồng hồ đếm ngược Quiz, điểm số |

### 3.3. Quy tắc chống tràn với dữ liệu biên

- Tên lớp (3–150 ký tự), tiêu đề tài liệu, tên file bài nộp và nhận xét của giáo viên phải đặt `overflow-wrap: anywhere` để chuỗi dài không khoảng trắng không bao giờ phá vỡ cột bảng hay sinh cuộn ngang cấp trang từ `768px` (`STAB-05`, `STAB-08.04`, `RMK-02`).
- Mô tả lớp trên `/classes` giới hạn tối đa 2 dòng gọn (`formatDescriptionPreview`); đề bài Assignment (`Instructions`) giữ nguyên ngắt dòng `white-space: pre-wrap` (`SUP-06`).

---

## 4. Spacing, Sizing, Border Radius & Shadows

| Nhóm | Token | Giá trị | Ứng dụng chuẩn |
|---|---|---|---|
| **Spacing** | `--space-1` / `-2` / `-3` / `-4` | `4px` / `8px` / `12px` / `16px` | Khoảng cách icon-chữ, padding nút, khoảng cách giữa các trường form |
| | `--space-5` / `-6` / `-8` | `20px` / `24px` / `32px` | Padding `PagePanel`, `Modal`, `.auth-form-card`, gap lưới `.home-grid` |
| | `--space-10` / `-12` / `-16` / `-20` | `40px` / `48px` / `64px` / `80px` | Khoảng cách giữa các section trên Welcome và vùng `EmptyState` |
| **Layout Sizing** | `--sidebar-width` / `--welcome-nav-h` / `--control-height` | `240px` / `68px` / `40px` | Bề rộng Sidebar cố định, chiều cao Navbar Welcome, chiều cao chuẩn Input/Button |
| **Border Radius** | `--radius-sm` / `-md` / `-lg` / `-xl` / `-full` | `8px` / `12px` / `16px` / `24px` / `9999px` | Control (`sm`), Card/Modal (`md`/`lg`), Pill/Badge/Avatar (`full`) |
| **Elevation** | `--shadow-sm` / `-md` / `-lg` / `-xl` / `-glass` | 5 mức tăng dần | Active tab (`sm`), Spotlight card (`md`), Menu (`lg`), Modal (`xl`), Auth card (`glass`) |

---

## 5. Hợp đồng CSS Component Primitives & Trạng thái Tương tác

Trong kiến trúc LearnClass, các phần tử giao diện phi trạng thái (`Button`, `Input`, `Form Group`, `Table Card`, `Visually Hidden`) được chuẩn hóa bằng **Hợp đồng Lớp CSS Toàn cục (`index.css`, `app.css`)** thay vì bọc wrapper JSX dư thừa; các phần tử có logic trạng thái/A11y phức tạp (`Modal`, `Toast`, `StatusBadge`, `AttachButton`...) được đóng gói thành React Component tại [component-spec.md](component-spec.md).

### 5.1. Hợp đồng Button Primitives (`.btn*`)

| Lớp CSS / Biến thể | Nền & Viền (`Default`) | Chữ & Kích thước | `Hover` / `Active` | `Focus-visible` | `Disabled` / `Loading` |
|---|---|---|---|---|---|
| `.btn.btn-primary` | Nền `--color-accent`, viền trong suốt | `--color-text-inverse`, `14px` bold, cao `~40px`, `--radius-sm` | Nền `--color-accent-hover` | `outline: 2px solid var(--color-accent); outline-offset: 2px` | `disabled` attribute, giảm `opacity`, `cursor: not-allowed`, kèm `<Loading>` |
| `.btn.btn-secondary` | Nền `--color-bg`, viền `1px solid var(--color-border)` | `--color-text`, `14px` semi-bold | Nền `--color-surface-subtle`, viền `--color-border-hover` | Như trên | Như trên |
| `.btn.btn-danger` | Nền `--color-danger` (hoặc `--color-danger-bg` + viền `--color-danger-border`) | `--color-text-inverse` / `--color-danger` | Đậm sắc độ danger | Như trên | Khóa cứng khi đang xóa (`ConfirmModal`) |
| `.global-status-tab` / `.class-visibility-tab` | Pill `--radius-full` / `--radius-sm`, nền `--color-bg` hoặc trong suốt | `--color-text-muted`, `13px` weight `600`, kèm badge đếm | Nền `--color-surface-subtle`, chữ `--color-text` | `2px solid var(--color-accent)` | `.is-active`: nền `--color-accent-tint`, viền/chữ `--color-accent` |

### 5.2. Hợp đồng Form Controls, Cards, Tables & Screen-Reader Utilities

| Phần tử / Lớp CSS | Quy cách Bố cục & Kích thước | Quy tắc Trạng thái (`Focus`, `Error`, `Locked`, `Spotlight`) |
|---|---|---|
| `.form-group` + `.form-label` + `.form-input` | Mỗi input bắt buộc gắn `<label htmlFor>` rõ ràng (`Spec §9.5`); cao chuẩn `--control-height: 40px`, padding ngang `12px`, `--radius-sm`, nền `--color-bg`, viền `--color-border`. Ô mật khẩu đặt `padding-right: 56px..72px` cho nút `Show/Hide` (`RMK-04`). | **Focus:** viền `--color-accent`. **Error:** viền `--color-danger` + `<FieldError id="..." />` nối qua `aria-describedby`. **Locked (`QZ-11`/`AS-09`):** `disabled`/`readOnly`, nền `--color-surface` kèm thông điệp giải thích lý do khóa. |
| `.list-row-card` | Thẻ hàng danh sách (Classes, Quizzes, Assignments, Stream) nền `--color-bg`, viền `1px solid var(--color-border)`, `--radius-md`, padding `--space-4`. | **Hover:** viền `--color-border-hover`. **Spotlight (`FE-STR-01`):** `scale(1.025) translateY(-2px)`, nền `--color-accent-tint`, viền `--color-accent`, bóng `--shadow-md`; mục anh em giảm `opacity: 0.62`. |
| `.table-card` + `.global-table-scroll` | Khung bảng có `overflow-x: auto; max-width: 100%`; trên Desktop `1366×768` bảng chấm bài co gọn không sinh cuộn ngang (`AC-RMK-04`). | Hàng có `onClick` bắt buộc chứa `<button>` thật (`KT-004`). **Spotlight hàng `<tr>` (`FE-STR-01`):** không dùng `scale`, dùng nền `--color-accent-tint` + `box-shadow: inset 2px 0 0 0 var(--color-accent)`. |
| `.sr-only` & `.visually-hidden` | `position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0,0,0,0); white-space: nowrap` (`index.css`, `AC-RMK-03`). | Ẩn thị giác tiêu đề cột thao tác / nhãn phụ mà không làm cắt chữ `"Actio"` hay rớt dòng bộ lọc, vẫn đọc đầy đủ trên Screen Reader. |

---

## 6. Motion, Animation & `prefers-reduced-motion`

| Token / Hiệu ứng | Giá trị / Nhịp thời gian | Quy tắc kích hoạt & Dừng |
|---|---|---|
| `--ease-out` / `--ease-out-expo` | `cubic-bezier(0.16, 1, 0.3, 1)` | Chuyển động chuẩn toàn ứng dụng và Welcome v2 (`FE-D-21`, `FE-WEL-09`). |
| `--ease-spring` | `cubic-bezier(0.34, 1.56, 0.64, 1)` | Độ nảy của Mascot và hiệu ứng pop. |
| `--dur-fast` / `-base` / `-slow` / `-intro` | `200ms` / `500ms` / `700ms` / `800ms` | Hover/Focus (`fast`), Reveal thẻ (`base`), Gạch chân vẽ ra (`slow`), Intro Welcome (`intro`). |
| `TestimonialsMarquee` | Hàng trên `120s` (trái), hàng dưới `140s` (phải) | CSS keyframes `linear` lặp vô hạn, tạm dừng khi rê chuột (`FE-WEL-07`). |
| `Mascot` (`FE-MO-03`) | `stroll-in` `2.2s` (4 nhịp), `stroll-out` `1.7s` (3 nhịp); nhãn tắt sau `3.5s` / `Escape` | Welcome kích hoạt tại `#testimonials` (`rect.top <= 88% vh`); App chỉ hiện khi dock vào sidebar (`>= 1024×580`). |
| `Fast Pop Spotlight` (`FE-STR-01`) | `100ms` idle → `240ms` pop-in → `650ms` hold → `260ms` pop-out (`~1.25s`) | Ngắt sớm sang pop-out ngay khi người dùng tương tác; xóa query URL khi kết thúc. |
| `PointerFx` (`FE-MO-04`) | Vệt sáng nút, hút nhẹ `Get started` (`<= 18×14px`), nghiêng thẻ | Chỉ chạy với `(hover: hover) and (pointer: fine)` trong `.welcome-page` và `[data-fx]`. |
| **`prefers-reduced-motion: reduce`** | `animation-duration: 0.001ms !important; transition-duration: 0.001ms !important; scroll-behavior: auto` | Nền WebGL vẽ 1 khung tĩnh; `IntroVideo` & `FigureShowcase` tắt ghim cuộn; Marquee đứng yên cuộn ngang được; Spotlight chỉ tô viền tĩnh `800ms`; Mascot ẩn/hiện tức thì. |

---

## 7. Responsive Breakpoints & Container Queries

| Ngưỡng Viewport | Tên chế độ | Quy cách bố cục bắt buộc | Trạng thái nghiệm thu |
|---|---|---|---|
| **`>= 1280px`** | **Desktop chuẩn** | Sidebar cố định `240px`, nội dung rộng tối ưu, Mascot neo đáy sidebar (khi `height >= 580px`), 6 chip Hero hiển thị, `IntroVideo` & `FigureShowcase` ghim cuộn, Modal Preview rộng `>= 840px`. | **Đạt 100%** (`RMK v1.0`, `KT`) |
| **`1024px .. 1279px`** | **Desktop hẹp** | Giữ Sidebar cố định `240px` (`FE-D-19`), chỉ danh sách mục trong sidebar cuộn dọc khi cửa sổ thấp; Mascot hiện khi `height >= 580px`. | **Đạt 100%** |
| **`768px .. 1023px`** | **Tablet** | Sidebar chuyển thành thanh điều hướng ngang sticky (`overflow-x: auto` nội bộ); ẩn Mascot và 6 chip Hero; 0 cuộn ngang cấp trang (`ui-spec §4.6`). | **Đạt có ngoại lệ `RMK-D-04`** (`UI-06` ở `768×1024` tạm hoãn) |
| **`<= 767px`** | **Mobile** | Sidebar chuyển thành Off-canvas Drawer mở bằng nút `Menu` (đóng bằng Close / Backdrop / `Escape` / đổi route, `PB-06.04`); bảng cuộn ngang cục bộ trong `.table-card`. | **Tạm hoãn theo `RMK-D-04`** (lỗi đã biết `UI-03`, `UI-10`, bảng Documents Teacher ở `390px`) |
| **Container Query (`KT-016`)** | `.progress-content` (`container-type: inline-size`) | Lưới 6 thẻ KPI `.progress-kpi-grid` chia cột theo bề rộng thực của vùng nội dung: `@container (min-width: 540px)` → **3 cột**; `@container (min-width: 780px)` → **6 cột** (0 thẻ lẻ hàng `AC-RMK-06`). | **Đạt 100%** (khóa tự động trong `sourceRules.test.js`) |
