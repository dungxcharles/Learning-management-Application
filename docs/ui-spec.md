# LearnClass — Đặc tả UI/UX

**Cập nhật:** `30/12/2026` (tài liệu sống từ prototype `14/11/2026`, đồng bộ qua `STAB v1.1`, `PART-B v1.0`, `RMK v1.0`, `KT-001..026`, `CR-DOC-ATTACH`, `CR-AS-SCORE-LABEL`, Welcome v2.3 & `FE-STR-01`).
Đọc cùng [AGENTS.md](../AGENTS.md). File này đặc tả các quyết định giao diện (`FE-D`) và hành vi màn hình; bộ tài liệu tổng hợp kiến trúc Frontend 6 bước SDD (biên soạn `30/12/2026` từ các mốc Spec hiện hành) nằm tại [docs/frontend/README.md](frontend/README.md) ([Wireframes](frontend/wireframes-spec.md) · [Design System](frontend/design-system-spec.md) · [Component Spec](frontend/component-spec.md) · [Technical Spec](frontend/technical-spec.md) · [Testing & Anti-Drift](frontend/testing-and-anti-drift-spec.md)). Kịch bản kiểm thử ở [docs/tests/ui/](tests/ui/README.md), danh sách ảnh/video ở [ui-assets.md](ui-assets.md), bảng tra code ở [ui-index.md](ui-index.md). Bộ plan giai đoạn prototype ở [plans/ui/](../plans/ui/README.md).

## 1. Mục tiêu và thứ tự ưu tiên nguồn

- Tài liệu bắt đầu từ prototype tháng 11/2026 (dữ liệu mock, không backend). Prototype đã được nối với Backend thật và phát triển thành sản phẩm; các phần chỉ đúng với prototype được ghi rõ là **lịch sử**.
- Khi nguồn mâu thuẫn, theo thứ tự: **[Spec.md](../Spec.md) và các đặc tả bổ sung đã duyệt** ([STAB](stabilization/spec.md), [Phần B](part-b/spec.md), [RMK](remark-desktop/spec.md)) > tài liệu này > ảnh mockup. Mâu thuẫn chưa được chốt thì **dừng và hỏi** theo AGENTS.md.

## 2. Quyết định chốt

Bảng dưới là **danh sách duy nhất và đầy đủ** của các mã `FE-D`; mỗi mã chỉ có một nghĩa. Tài liệu khác chỉ dẫn tới đây.

- *Hiệu lực*: đang áp dụng. *Bị thay thế*: đã có quyết định sau. *Không áp dụng*: chưa làm hoặc đã hết hạn.
- *Mô tả lại từ code 29/12/2026*: code dẫn mã này nhưng không tìm thấy bản chốt gốc trong các nhánh của repo. Nội dung được viết lại từ phần đang chạy và được duyệt làm yêu cầu chính thức ngày 29/12/2026 (quyết định D4), không suy đoán người chốt hay ngày chốt ban đầu.

| Mã | Nội dung | Trạng thái | Nguồn |
|---|---|---|---|
| `FE-D-01` | Prototype dùng **mock data**, không backend. Nay các service gọi API thật; `src/mock/db.js` chỉ còn phục vụ trang `/demo-states` ở bản DEV (§4.1). | **Bị thay thế** khi nối Backend thật (Sprint 1–3) | Spec §9.6, §14 (14/11/2026) |
| `FE-D-02` | **Giao diện chỉ có tiếng Anh.** Không có công tắc ngôn ngữ. Tài liệu `.md` vẫn viết tiếng Việt. Bản dịch các câu cố định ở §6.4. | Hiệu lực | Spec §9.6, §14 (14/11/2026) |
| `FE-D-03` | Thêm trang **Welcome tại `/`** (public) làm nhóm màn hình 0. | Hiệu lực | Spec §9.6, §14 (14/11/2026) |
| `FE-D-04` | Welcome chỉ nói về tính năng LearnClass **có thật**. Không nhắc AI, email, thanh toán, app mobile, tích hợp LMS ngoài, GDPR, mã hóa. **Không có** logo khách hàng, quyền riêng tư, bảng giá, liên hệ. Lời chứng thực chỉ là nội dung mẫu theo `FE-D-08`. | Hiệu lực | Spec §9.6, §14 (14/11/2026) |
| `FE-D-05` | **Không dùng icon.** Không thư viện icon, không emoji, không glyph (như dấu tick, cảnh báo, mũi tên, dấu nhân). Mọi chỗ cần icon dùng ô ảnh (`AssetImage`) để người dùng thả file vào sau. | Hiệu lực, trừ linh vật (`FE-D-25`) | Spec §9.6, §14 (14/11/2026) |
| `FE-D-06` | **Không thêm dependency mới** vào `frontend/package.json`. Animation dùng CSS và `IntersectionObserver`. Nền WebGL và cuộn theo nhịp của Welcome v2 cũng tự viết, không thêm thư viện. | Hiệu lực | Spec §9.6, §14 (14/11/2026) |
| `FE-D-07` | Trang Login có hai nút **Demo as Teacher** và **Demo as Student** để vào thẳng từng vai trò. | **Bị thay thế**: đã gỡ nút demo (`SUP-17`) | Spec §9.6, §14 (14/11/2026) |
| `FE-D-08` | Welcome có khối **lời chứng thực** (`Trusted by teachers and students`) gồm 24 nhân vật **hư cấu**, nội dung mẫu ở [ui-sample-content.md](ui-sample-content.md). Tên viết không dấu, không nêu trường học hay doanh nghiệp có thật. Thay bằng nội dung thật hoặc gỡ khối trước khi công khai. | Hiệu lực; **còn mở**: phải thay hoặc gỡ trước khi công khai | Spec §9.6, §14 (14/11/2026) |
| `FE-D-09` | **Bám bố cục mockup** (`docs/mockups/*.png`) cho các màn hình có ảnh, nhưng **giữ nguyên bảng màu hiện tại** trong `src/styles/tokens.css` (cam). Không dùng màu tím của ảnh, không đổi giá trị token màu. Ảnh chỉ là tham chiếu bố cục; chỗ nào mâu thuẫn Spec hoặc các quyết định khác thì theo Spec (bảng ở §6.7). Riêng Welcome có thêm màu phụ (tím, hồng…) cho chip và ô ảnh của thẻ, khai báo bằng token. | Hiệu lực với khu vực sau đăng nhập | Spec §9.6, §14 (14/11/2026) |
| `FE-D-10` | Chuông thông báo trong app, chỉ đọc. | **Bị thay thế** bằng trang Notifications thật: STAB §6, Phần B §6 | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-11` | **Tab Stream chỉ đọc** trong lớp, không bình luận hay đăng bài tự do. | Hiệu lực, chi tiết theo [STAB §5](stabilization/spec.md) | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-12` | Sidebar toàn cục, bỏ nhóm Current Class. | **Bị thay thế** bằng sidebar 7 mục và menu tài khoản: STAB §3, [`PB-D-02`](part-b/spec.md) | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-13` | Khối nội dung trắng (`PagePanel`) trên nền trang xám cho các trang trong ứng dụng. | Hiệu lực | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-14` | Màu điểm theo mức: ≥ 8 xanh, 5–7.99 vàng, < 5 đỏ, chưa có điểm trung tính (`utils/scoreTone.js`). | Hiệu lực | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-15` | Chấm bài lưu cả bảng một lần (`Save all`). | **Bị thay thế** bằng chấm và lưu từng dòng (CR `1c5194f`) | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-16` | Đăng nhập có hai biến thể `/login` và `/login/demo`. | **Bị thay thế**: chỉ còn `/login`; bố cục theo `FE-D-18` | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-17` | Vòng UI Polish chỉ ghi trong `frontend/`. | **Không áp dụng**: đã hết hiệu lực cùng vòng đó | [fe-pl-00](../frontend/docs/plans/ui-polish/fe-pl-00-decisions.md) |
| `FE-D-18` | Đăng nhập, đăng ký: ảnh `auth-hero` làm nền cả trang, thẻ form nằm trên nửa phải. | Hiệu lực | [ui-polish-r2](../frontend/docs/plans/ui-polish-r2/README.md) |
| `FE-D-19` | Sidebar cố định ở mép trái từ 1024px; khi cửa sổ thấp chỉ danh sách mục trong sidebar cuộn. | Hiệu lực | [ui-polish-r2](../frontend/docs/plans/ui-polish-r2/README.md) |
| `FE-D-20` | Trạng thái chưa có lớp dạng lớn: ảnh 240×240, chữ 20px đậm, giữa vùng nội dung. Trong tab của lớp dùng kiểu thường. | Hiệu lực | [ui-polish-r2](../frontend/docs/plans/ui-polish-r2/README.md) |
| `FE-D-21` | Ngôn ngữ chuyển động chung: các kiểu vào dùng chung token thời lượng và easing (`styles/motion.css`). | Hiệu lực với Welcome và thẻ đăng nhập; phần chuyển trang không áp dụng | nhánh `UI-prototype_01`, chốt lại 29/12/2026 |
| `FE-D-22` | **Hiệu ứng theo con trỏ** (`PointerFx`), xem §4.8. | Hiệu lực, thu hẹp: chỉ Welcome và phần tử có `data-fx`, không áp dụng cho mọi nút như bản nhánh | nhánh `UI-prototype_01`, chốt lại 29/12/2026 |
| `FE-D-23` | Chuyển trang bằng View Transitions. | **Không áp dụng**: chưa port | nhánh `UI-prototype_01` |
| `FE-D-24` | Méo ảnh khi rê chuột bằng WebGL. | **Không áp dụng**: chưa port | nhánh `UI-prototype_01` |
| `FE-D-25` | **Linh vật mèo cam** vẽ bằng SVG trong code, xem §4.7. Là ngoại lệ của `FE-D-05`. | Hiệu lực | nhánh `UI-prototype_01`, chốt lại 29/12/2026 |
| `FE-D-26` | Bộ chuyển động của Welcome v2: `SplitText`, `StagedReveal`, `Typewriter`, dùng chung một bộ theo dõi cuộn (`scrollScheduler`). | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-27` | Khối Intro nằm chồng với Hero và lớn dần khi cuộn. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-28` | Khối 5 bước ghim khi cuộn (`FigureShowcase`), hình minh họa dựng bằng HTML/CSS. Thay Feature switcher và Use cases. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-29` | Khối câu tuyên bố cỡ chữ lớn (`StatementSection`), đặt ở hai chỗ. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-30` | Không có nơi nào trong code hoặc tài liệu dùng riêng mã này. | **Không áp dụng**; không dùng lại số này | mô tả lại từ code 29/12/2026 |
| `FE-D-31` | Khối 5 hàng hướng dẫn (`TutorialRows`) và chữ LearnClass cỡ lớn ở chân trang (`FooterWordmark`). | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-32` | Navbar của Welcome chia ba vùng: logo, liên kết, nút tài khoản. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-33` | Nền chuyển động của Welcome vẽ bằng WebGL, có phương án thay thế. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-34` | Trình tự mở trang: nền, tiêu đề, nút và chip, cuối cùng là Navbar. Giữ hai khối Benefits và Features; không gắn khối `BubbleRail`. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-35` | Phong cách Welcome v2: chữ ba mức tương phản, nhãn và phần nhấn cam ở tiêu đề khối, ô ảnh nhiều màu, nền kính không viền. | Hiệu lực | mô tả lại từ code 29/12/2026 |
| `FE-D-36` | **Linh vật chỉ hiện trong ứng dụng khi nằm trong sidebar** (rộng từ 1024px và cao từ 580px). Ngoài điều kiện đó ẩn cả linh vật lẫn nút Hide/Show. | Hiệu lực | Quyết định D9, 29/12/2026 (`PM-06`) |

**Mã case giao diện dùng trong code:** `FE-MO-01` bộ chuyển động (`FE-D-21`); `FE-MO-02` và `FE-VIS-05` nền WebGL của Welcome (`FE-D-33`); `FE-MO-03` linh vật (§4.7); `FE-MO-04` hiệu ứng con trỏ và ghim theo cuộn (§4.8, §6.1); `FE-WEL-08` đến `FE-WEL-16` các khối của Welcome v2 (§6.1). `FE-VIS-05` không có định nghĩa ở nhánh nào nên cũng được mô tả lại từ code.

## 3. Ngoài phạm vi

Đa ngôn ngữ, dark mode, SEO/OG, analytics, blog, bảng giá, trang liên hệ, mọi tính năng thuộc Spec §3.3. Giao diện `390×844` đã có từ Phần B nhưng còn lỗi đã biết, đang tạm hoãn (`RMK-D-04`).

## 4. Quy ước chung

### 4.1. Dữ liệu và service

- Trang và component gọi `src/services/*`; service gọi Backend thật qua `src/api/axios.js` (`/api/v1`). Component không gọi API trực tiếp.
- `src/mock/db.js` chỉ được `pages/DemoStatesPage.jsx` dùng. Trang này chỉ có ở bản DEV, không nằm trong bản build production.

**Lịch sử (prototype, hết hiệu lực):** lớp mock trước khi nối Backend.

- `src/mock/db.js`: dữ liệu seed (§6.5), giữ trong bộ nhớ, **reset khi tải lại trang**. Phiên đăng nhập giữ trong `localStorage` để F5 không bị văng.
- `src/services/<miền>Service.js` (`auth`, `class`, `document`, `quiz`, `assignment`, `progress`): hàm async, trả `Promise` sau **300–700 ms** để thấy trạng thái Loading.
- Hàm lỗi ném object theo hợp đồng lỗi trong [docs/api.md](api.md) và Spec §10.2 (mã `400/401/403/404/409` và mã lỗi nghiệp vụ như `DEADLINE_EXCEEDED`).
- Trang và component **chỉ import từ `src/services`**, không import `src/mock` trực tiếp. Sau này thay service bằng axios gọi API thật mà không sửa trang.
- Mock phải **thực thi quy tắc nghiệp vụ** của Spec (ví dụ chặn xóa lớp còn dữ liệu bằng `409`), để các trạng thái lỗi bấm ra được.
- File upload: chỉ kiểm tra loại và dung lượng ở client, lưu metadata (tên, kích thước, loại) vào mock. Tải về trả một blob nhỏ giả với đúng tên file.

### 4.2. Ngôn ngữ và chuỗi

- Toàn bộ chữ hiển thị nằm trong `src/constants/strings.js`, nhóm theo màn hình. Không viết chữ cứng trong JSX, trừ nội dung mock seed.
- Thời gian hiển thị theo Spec §5.2: `DD/MM/YYYY HH:mm` giờ GMT+7 (ví dụ `20/11/2026 23:59`), không phụ thuộc múi giờ của máy, có nhãn `GMT+7` cạnh giá trị hoặc ở tiêu đề cột. Dùng `formatDateTimeGmt7` hoặc `formatDateTimeGmt7Label`, không tự định dạng.
- Điểm hiển thị gọn theo Spec §5.1: `8.00` → `8`, `7.50` → `7.5`, `6.67` → `6.67`, `0` → `0`; chưa có điểm → `—` (hoặc `Awaiting grade` ở trang Results). Dùng `formatScore`, áp dụng cho cả ô nhập điểm khi chấm. Giá trị gửi API không đổi.
- Tên sản phẩm cố định **LearnClass**.

### 4.3. Không icon và ô ảnh (asset slot)

- Component `AssetImage` (`src/components/AssetImage.jsx`) nhận `slot` (id trong `src/assets/manifest.js`), `alt`, kích thước. Render thẻ `<img>` trỏ tới đường dẫn trong manifest.
- Nếu file chưa có (`onError`), render **khung nét đứt đúng kích thước** (khi `import.meta.env.DEV` thì ghi tên slot trong khung). Layout không được vỡ khi thiếu ảnh.
- Ảnh trang trí: `alt=""`. Ảnh mang nghĩa (logo, minh họa): `alt` rõ ràng bằng tiếng Anh.
- Danh sách slot, kích thước, đường dẫn: [ui-assets.md](ui-assets.md). Model **không tự vẽ icon** và không tự thêm slot ngoài danh sách; cần thêm thì ghi vào ui-assets.md.
- **Được phép** (không tính là icon): hình trang trí của animation (nét gạch chân, khung cam vẽ bằng SVG path), spinner CSS thuần, ô tròn của radio/checkbox, chấm bullet bằng CSS.

### 4.4. Token phong cách

Khai báo trong `src/styles/tokens.css`, import vào `index.css`. Không viết màu trực tiếp ngoài file này.

| Token | Giá trị gợi ý |
|---|---|
| `--color-accent` / `-hover` / `-tint` | `#F97316` / `#EA580C` / `#FFF3E8` |
| `--color-text` / `--color-text-muted` / `--color-text-faint` | `#111111` / `#6B6B6B` / `#9A9A9A` |
| `--color-bg` / `--color-surface` / `--color-border` | `#FFFFFF` / `#F5F5F4` / `#E7E5E4` |
| Trạng thái | `--color-success`, `--color-warning`, `--color-danger`, `--color-info`, mỗi màu có bản nền nhạt |
| Lớp phủ trong suốt | `--color-overlay` (nền modal), `--color-on-dark-hover`, `--color-on-dark-badge`, `--color-glass*`, `--shadow-glass` (trang đăng nhập) |
| Spacing, radius, shadow | thang 4/8/12/16/24/32/48/64, radius 8/12/16/999, 2 mức shadow |
| Font | `Plus Jakarta Sans` (chữ) và `JetBrains Mono` (mã, số), đủ dấu tiếng Việt, fallback `system-ui` / `ui-monospace`. File đặt trong `public/assets/fonts/`, khai báo ở `styles/fonts.css` với `font-display: swap`; không tải font từ máy chủ ngoài (`KT-025`) |
| Motion | `--ease-out`, `--dur-fast: 200ms`, `--dur-base: 500ms` |

Màn hình app (sau đăng nhập) dùng cùng token. **Bảng màu đã đóng băng** (`FE-D-09`): không sửa giá trị biến màu trong `tokens.css`, không thêm mã màu ngoài file này, không có màu tím. Khi cần thêm sắc độ, dùng biến sẵn có.

### 4.5. Animation chung

Bảng này là bộ hiệu ứng gốc. Chuyển động của Welcome v2 ở §6.1.

| Hiệu ứng | Kích hoạt | Thời lượng | Ghi chú |
|---|---|---|---|
| Gạch chân vẽ ra | Lần đầu phần tử vào khung nhìn (≥ 40%) | 700 ms, `ease-out` | **Ẩn hoàn toàn trước khi kích hoạt**, chỉ chạy một lần |
| Khung cam vẽ ra | Như trên | 800 ms, trễ 150 ms | SVG path hơi lệch tay, viền 2px |
| Thẻ hiện lần lượt | Lưới vào khung nhìn (≥ 20%) | 500 ms mỗi thẻ, cách nhau 120 ms | Mờ → rõ và trượt lên 16px, một lần |
| Chip nổi ở Hero | Tải trang | 6–9 s lặp vô hạn | Lên xuống ±6px, mỗi chip nghiêng cố định (-6° đến 6°) |
| Marquee lời chứng thực | Luôn chạy khi tải trang | 120 s (hàng trên, sang trái) và 140 s (hàng dưới, sang phải) mỗi vòng, `linear` | Lặp vô hạn, liền mạch, tạm dừng khi rê chuột |
| Chuyển nội dung tab/radio | Bấm | 250 ms | Cross-fade |
| Mở/đóng FAQ | Bấm | 250 ms | Đổi chiều cao, chữ nhạt hơn |

- Tôn trọng `prefers-reduced-motion: reduce`: mọi hiệu ứng ở bảng trên hiện **trạng thái cuối ngay**, không chuyển động.
- Dùng `useInView` và `usePrefersReducedMotion` (plan `FE-SET-01`), không lặp logic observer trong từng component.

### 4.6. Truy cập và responsive

- Theo Spec §9.5: tối ưu ≥ 1280px, không vỡ khung từ 768px, Chrome/Edge/Firefox bản mới.
- **Cuộn ngang:** từ 768px bản thân trang không được tràn ngang. Riêng thanh tab trong trang lớp được phép cuộn ngang **trong chính nó** khi không đủ chỗ.
- Mọi input có `<label>`. Badge trạng thái có **chữ + màu**.
- Accordion dùng `<button aria-expanded>`, nhóm radio dùng `role="radiogroup"` có phím mũi tên, tab dùng `role="tablist"`. Có `:focus-visible` rõ ràng.
- **Modal** (`components/Modal.jsx`, `KT-013`, `KT-003`), áp dụng cho hộp thoại xác nhận, xem trước tài liệu, đăng/sửa tài liệu, tạo/vào/sửa lớp:
  - Khi mở, focus vào `Cancel` (hộp thoại xác nhận), ô nhập đầu tiên (form) hoặc nút đóng (xem trước). Render lại hay polling không được kéo focus đi.
  - `Tab`/`Shift+Tab` đi vòng trong modal. Escape, bấm nền và Cancel đóng modal rồi trả focus về nút đã mở.
  - Đang gửi thì cả ba cách đóng đều bị khóa và focus ở lại trong modal. Lỗi hiện trong modal, giữ nguyên dữ liệu đã nhập. Hộp thoại xác nhận không có dữ liệu nhập nên vẫn báo lỗi bằng toast hoặc trên trang như trước.
  - Rời màn hình bằng nút Back khi đang gửi: kết quả báo bằng toast, không tự điều hướng người dùng.
- **Toast** (`components/Toast.jsx`, `PM-05`): góc dưới bên trái vùng nội dung, không che thanh trên, linh vật, nút đóng modal hay nút hành động. Nếu chỗ đó đang có nút (thông báo dài, màn hình hẹp), toast tự nằm ngay phía trên nút.
- **Nộp Quiz rồi rời trang** (`PM-02`): kết quả báo bằng toast. Server trả lỗi: báo chưa nộp, mở lại Quiz để nộp. Mất phản hồi: kiểm trạng thái một lần, nếu không xác định được thì báo có thể đã nộp. Không tự nộp lại; đăng xuất thì không hiện toast của phiên cũ.
- **Tạo và sửa lớp:** tên lớp phải dài 3–150 ký tự sau khi bỏ khoảng trắng hai đầu; sai thì báo lỗi trong modal và không gửi request (`KT-011`, `PM-07`).
- **Tạo lớp mất phản hồi mạng** (`PM-04`): báo lớp có thể đã được tạo, tải lại danh sách, giữ form, không tự gửi lại.
- **Xem trước PDF:** phím bấm trong `<iframe>` PDF không tới trang, nên Escape chỉ đóng modal khi focus ở ngoài iframe. Nút đóng luôn tới được bằng `Tab`.
- **Upload mới không nhận được phản hồi HTTP:** giữ modal, tải lại danh sách và báo `The connection was lost, so this document may already have been saved. Check the document list before trying again.` Không tự gửi lại.
- **Chọn nhiều tệp nối tiếp khi Upload Document (`CR-DOC-ATTACH`):** trong modal **Upload Document** (tạo mới), mỗi lần bấm **Attach** cộng dồn tệp hợp lệ vào danh sách đang chọn thay vì ghi đè (từ `1` tệp thêm tệp hợp lệ chuyển sang chế độ batch $\ge 2$ tệp; đang batch thêm tệp hợp lệ thì nối tiếp vào danh sách). Tệp không hợp lệ (sai định dạng ngoài `.pdf`/`.docx`/`.txt`, `0` byte hoặc `> 10 MB`) không được thêm vào danh sách, giữ nguyên toàn bộ tệp hợp lệ đã chọn và hiện lỗi ngay phía dưới khu vực **Attach** mà không chặn gửi các tệp hợp lệ đã chọn. Tệp trùng (`name`, `size`, `lastModified`) bị bỏ qua kèm ghi chú trạng thái không chặn submit. Bấm `Remove` từ chế độ batch xuống còn `1` tệp sẽ quay về chế độ `1` tệp (giữ `Title` nếu đã sửa tay, tự điền lại từ tên tệp nếu chưa sửa tay). Khóa nút **Attach** khi đang hiện bảng kết quả `Upload results`. Modal **Edit Document** (`DOC-04`) và **Assignment** (`AS-01`, `AS-03`, `AS-04`) giữ nguyên cơ chế `1` tệp (thay thế).
- **Nhãn điểm đã chấm ở chi tiết Assignment của Student (`CR-AS-SCORE-LABEL`):** hộp điểm đã chấm hiển thị `Score: {điểm} / 10` (không lặp `(0–10)` khi đã có `/ 10`); bảng nhập điểm của Teacher ở trang `Submissions` giữ nguyên tiêu đề cột `Score (0–10)`.
- **Jump & Fast Pop Spotlight từ Stream / Notifications (`FE-STR-01`, `hooks/useItemSpotlight.js` + `hooks/itemSpotlightLogic.js`):** bấm vào Document (`?documentId=`) hoặc Quiz (`?quizId=`) từ Stream/Notifications sẽ mở thẳng tab `Documents` / `Quizzes` của lớp (không tự tải file blob, không tự bắt đầu làm Quiz; riêng Assignment giữ nguyên mở chi tiết). Cuộn mượt đưa đúng mục vào giữa màn hình rồi chạy hiệu ứng **`100ms` chờ → `240ms` Pop-in → `650ms` Hold → `260ms` Pop-out (`~1.25s`)**, làm dịu nhẹ các mục xung quanh và dọn query URL bằng `replace: true` khi kết thúc hoặc người dùng tương tác sớm. Với `prefers-reduced-motion: reduce`: cuộn tức thì và tô nổi tĩnh `800ms` không zoom. Nếu đang mở sẵn đúng tab lớp mà nhận ID hợp lệ chưa có trong danh sách hiện tại, tải lại danh sách tối đa 1 lần trước khi hiện banner `role="alert"` (`This document/quiz is no longer available in this class.`). Không phát sinh thanh cuộn ngang ở `>= 768px`, dùng 100% token `tokens.css` và chuỗi trong `STRINGS`.
- **Trình soạn Quiz:** mỗi ô có tên truy cập riêng: `Question 2 text`, `Question 2, option 3`, `Mark option 3 as the correct answer for question 2`. Lỗi của câu hỏi liên kết với ô bằng `aria-describedby`.
- **Kết quả Quiz (Teacher):** hàng `SUBMITTED` có nút `View`, tên truy cập `View results of {tên học sinh}`; quay lại danh sách thì focus về nút đó.
- **Tiến độ:** polling lỗi tạm thời giữ số liệu và hiện `Progress could not be refreshed. These figures may be out of date.` trong vùng `role="status"`, chỉ đọc một lần. `403`/`404` xóa số liệu.

### 4.7. Linh vật (`FE-D-25`, `FE-D-36`, `FE-MO-03`)

| Khía cạnh | Quy định |
|---|---|
| Nơi hiện | Trang Welcome (`/`): ẩn hoàn toàn ở Hero và `IntroVideo`; khi cuộn chạm `#testimonials` (`rect.top <= 88% vh`), mèo bò lững thững từ mép phải vào (`stroll-in`, 2,2 giây, 4 nhịp) rồi ngồi cố định ở góc dưới bên phải; cuộn ngược lên trên `#testimonials` (`rect.top > 95% vh`) thì quay mặt bò ra mép phải (`stroll-out`, 1,7 giây, 3 nhịp) rồi ẩn. Trong ứng dụng: chỉ hiện khi nằm trong sidebar, tức là cửa sổ rộng từ 1024px **và** cao từ 580px (`PM-06`) |
| Nơi ẩn | `/login`, `/register`; lúc đang làm Quiz; các trang lỗi không có sidebar; mọi trang ứng dụng khi không đủ điều kiện trên. Khi ẩn thì nút Hide/Show cũng ẩn, không còn phần tử nhận focus, hiệu ứng hay bộ đếm giờ |
| Hide/Show | Nút **Hide** thu linh vật lại, còn nút **Show mascot**. Lựa chọn giữ nguyên khi đổi trang và khi đổi kích thước cửa sổ; tải lại trang thì về mặc định là hiện |
| Hành vi | Xuất hiện sau 1,5 giây. Khi rảnh thì liếm lông, vươn người, ngủ sau 30 giây. Nhìn theo con trỏ trong 400px, giơ vuốt trong 150px |
| Nộp bài | Student nộp hoặc thay file Assignment thành công: chạy một trong 5 hiệu ứng, kèm nhãn `Turned in!`. Nộp Quiz không có hiệu ứng |
| Giao bài | Teacher giao Assignment (Publish) thành công: mèo bắt cá, kèm nhãn `Assigned!`, đúng một lần. Lưu nháp lần đầu, lưu nháp lại, sửa bài đã giao và giao bài bị lỗi thì không phát. Nhãn tắt sau 3,5 giây hoặc khi bấm Escape. Linh vật đang ẩn thì không phát hiệu ứng và không phát bù |
| Reduced-motion | Không chuyển động (tắt cả animation `stroll-in`/`stroll-out`, hiện/ẩn tức thì theo vị trí `#testimonials`); nhãn vẫn hiện |
| Không che nút | Trong ứng dụng, linh vật và nhãn không được đè lên bất kỳ phần tử bấm được nào, ở đầu trang và cuối trang |

### 4.8. Hiệu ứng con trỏ (`FE-D-22`, `FE-MO-04`)

- **Phạm vi:** nút trong trang Welcome và phần tử có thuộc tính `data-fx`. Không tác động tới các trang sau đăng nhập. `data-fx="off"` tắt hiệu ứng cho phần tử đó.
- **Hiệu ứng:** vệt sáng theo con trỏ trên nút; nút **Get started** của Hero bị hút nhẹ về phía con trỏ (tối đa 18×14px); thẻ ở Benefits và Features nghiêng nhẹ.
- **Điều kiện:** chỉ chạy với chuột (`hover: hover` và `pointer: fine`) và khi không bật reduced-motion. Không có con trỏ tùy chỉnh.

## 5. Route map

| Đường dẫn | Màn hình | Quyền |
|---|---|---|
| `/` | Welcome | Công khai (đã đăng nhập thì navbar hiện **Open app** thay cho Sign in và Sign up) |
| `/login`, `/register` | Đăng nhập, Đăng ký | Công khai |
| `/classes` | Danh sách lớp (trang chủ sau đăng nhập) và lớp đã ẩn | Đã đăng nhập |
| `/home`, `/notifications`, `/documents`, `/quizzes`, `/assignments`, `/results` | Các trang tổng hợp từ mọi lớp | Đã đăng nhập |
| `/profile` | Hồ sơ, đổi mật khẩu | Đã đăng nhập |
| `/classes/:id/stream` | Tab Stream (mặc định của lớp) | Thành viên/chủ lớp |
| `/classes/:id/documents` | Tab Documents | Thành viên/chủ lớp |
| `/classes/:id/quizzes` | Danh sách, soạn, làm bài và kết quả Quiz | Theo vai trò |
| `/classes/:id/assignments` | Danh sách, soạn, nộp bài và chấm bài | Theo vai trò |
| `/classes/:id/members`, `/classes/:id/progress` | Tab Members, Progress | Teacher chủ lớp |
| `/401`, `/403`, `/404`, `/409`, `/network-error` | Trang trạng thái lỗi | Công khai |
| `/demo-states` | Bảng mô phỏng lỗi | Chỉ có ở bản DEV (`import.meta.env.DEV`) |

Tab trong lớp: Teacher thấy **Stream | Documents | Quizzes | Assignments | Members | Progress**; Student thấy **Stream | Documents | Quizzes | Assignments** (Spec CL-02 không cho Student xem danh sách học sinh khác). Chưa đăng nhập vào trang cần quyền thì chuyển về `/login`; sai vai trò thì tới `/403`; đường dẫn lạ tới `/404`.

## 6. Yêu cầu theo màn hình

### 6.1. Welcome (`/`) — nhóm `FE-WEL`

**Bản đang chạy là Welcome v2.** Thứ tự khối thật trong `pages/WelcomePage.jsx`:

| # | Khối | Mã | Neo | Nội dung và hành vi |
|---:|---|---|---|---|
| 0 | Nền chuyển động | `FE-MO-02`, `FE-VIS-05` | — | Canvas WebGL màu cam phủ sau cả trang, `aria-hidden`, chuyển nhẹ theo chuột, dừng khi tab bị ẩn. Máy chậm thì tự giảm độ phân giải. **Phương án thay thế:** không có WebGL, mất context hoặc vẫn chậm ở mức thấp nhất thì bỏ canvas và dùng nền tĩnh; nội dung không đổi. Kích thước canvas do `.welcome-bg-fixed canvas` trong `welcome-v2.css` quy định; thiếu quy tắc này thì canvas tự co còn 1 px |
| 1 | Navbar | `FE-WEL-01`, `FE-WEL-10` | — | Cố định ở đầu trang, hiện sau cùng. Liên kết Features, Tutorials, FAQ; nút **Sign in**, **Sign up**, hoặc **Open app** khi đã đăng nhập |
| 2 | Hero | `FE-WEL-01`, `FE-WEL-08`, `FE-WEL-10` | — | Tiêu đề, mô tả, nút **Get started** và 6 chip nổi (ẩn dưới 1024px) |
| 3 | Intro | `FE-WEL-10` | `#intro` | Khung `LearnClass classroom overview` phát video thương hiệu `media-intro` (`media/intro/intro.mp4` 1920×1080 30fps + `poster.jpg`) qua `MediaSlot` (trình phát tối giản: ẩn controls mặc định, thanh tua cam ở đáy khi hover, nút phóng to toàn màn hình góc dưới phải + phím `F`, click giữa để Pause/Play kèm badge kính mờ). Từ 1024×720 khung lớn dần theo cuộn (`scale 0.45 → 1.00`), giữ toàn màn hình (thanh `WelcomeNavbar` tự ẩn mượt lên trên khi `scale >= 0.88`), rồi khi cuộn tiếp xuống dưới sẽ **thu nhỏ đối xứng lại về đúng kích thước ban đầu (`1.00 → 0.45`)** và hiện lại `WelcomeNavbar`; tự phát ngay khi bắt đầu lộ diện (`videoAlpha > 0.02`, `preload="auto"`, `threshold={0.05}`); nhỏ hơn thì là khung 16:9 bình thường |
| 4 | Testimonials | `FE-WEL-07`, `FE-WEL-08`, `FE-WEL-16` | `#testimonials` | Hai hàng ngược chiều, nội dung mẫu (`FE-D-08`) dùng vòng tròn chữ cái đầu tên (`KT-006` / `D5`, không ảnh chân dung). Cũng là mốc kích hoạt linh vật mèo cam bò từ mép phải vào |
| 5 | Figure showcase | `FE-WEL-11` | `#features` | 5 bước Weekly classes, Quick quizzes, Homework and projects, Exam review, Progress check-ins; tiêu đề gõ chữ `One place for …`. Cột phải là 5 figure động HTML/CSS thiết kế khớp giao diện web LearnClass thực tế (`figures/*.jsx` + `figures.css`, 100% token CSS, 0 hex/rgb). Từ 1024×720 khối được ghim và đổi bước theo cuộn, bằng nút bước hoặc phím mũi tên. Nhỏ hơn thì các bước xếp dọc |
| 6 | Statement 1 | `FE-WEL-12` | — | `Less setup, more teaching.` |
| 7 | Benefits | `FE-WEL-03`, `FE-WEL-16` | `#benefits` | Ba lợi ích đánh số |
| 8 | Statement 2 | `FE-WEL-12`, `FE-WEL-16` | — | `Teachers stay organized. Students stay focused.` |
| 9 | Features | `FE-WEL-03`, `FE-WEL-08`, `FE-WEL-16` | `#capabilities` | 6 thẻ tính năng, hiện lần lượt |
| 10 | Tutorials | `FE-WEL-14` | `#tutorials` | 5 hàng hướng dẫn xen kẽ chữ và video thực tế 1280×800 16:10 (`media-classes`, `media-documents`, `media-quizzes`, `media-assignments`, `media-progress` `.mp4` + `.jpg`), dùng trình phát tối giản `MediaSlot` (hover-scrub + click Pause/Play) |
| 11 | FAQ | `FE-WEL-05`, `FE-WEL-16` | `#faq` | 8 câu hỏi |
| 12 | Footer | `FE-WEL-06`, `FE-WEL-14` | — | Cột Product (Features, Tutorials, FAQ), Account (Sign in, Register), chữ LearnClass cỡ lớn |

- `FE-WEL-09` là bộ chuyển động và ghim theo cuộn dùng chung cho các khối trên. `FE-WEL-13` (`BubbleRail`) **không áp dụng**: không gắn vào trang và nhánh này không có component lẫn CSS của nó. `FE-WEL-15` không có nơi nào dùng.
- **Reduced-motion:** nền chỉ vẽ một khung tĩnh; chữ, thẻ, tiêu đề gõ chữ hiện ngay trạng thái cuối; Intro và Figure showcase không ghim theo cuộn; hai hàng lời chứng thực đứng yên và cuộn ngang được; liên kết neo nhảy ngay.
- Chữ của trang nằm trong `STRINGS.welcome` (`src/constants/strings.js`) và là bản chốt. Không thêm tính năng không có thật (`FE-D-04`).

Các mục dưới đây là đặc tả từng khối. Mục nào bị thay thế có ghi rõ ở đầu.

**FE-WEL-01 — Navbar và Hero** (*liên kết Use cases đã được thay bằng Tutorials; đã thêm nút **Sign up***)
- Navbar dính đầu trang: logo (slot `brand-logo`) + chữ **LearnClass**; liên kết **Features**, **Use cases**, **FAQ** cuộn mượt tới `#features`, `#use-cases`, `#faq`; nút **Sign in** (nền cam) tới `/login`. Không có ô chọn ngôn ngữ, Pricing, Contact.
- Hero: tiêu đề `Run your whole class in` + từ **one place** tô cam. Mô tả: `LearnClass helps teachers share materials, run quizzes and collect assignments, while students learn and submit work in the same place.` Nút chính **Get started** tới `/register`.
- 6 chip nổi quanh tiêu đề, mỗi chip có slot icon + chữ: `Classes`, `Documents`, `Quizzes`, `Assignments`, `Grading`, `Progress`. Hai chip làm mờ (như ảnh tham chiếu). Chip nghiêng, nổi lên xuống chậm. Ẩn chip dưới 1024px.

**FE-WEL-07 — Testimonials** (`id="testimonials"`, đặt ngay sau Intro)
- Nội dung mẫu, nhân vật **hư cấu** (`FE-D-08`): 24 lời chứng thực ở [ui-sample-content.md](ui-sample-content.md), lưu trong `src/constants/sampleTestimonials.js`, đầu file có comment `SAMPLE CONTENT: fictional people, replace before public release`. Tên viết không dấu, không nêu trường học hay doanh nghiệp có thật.
- Tiêu đề `Trusted by teachers and students`; mô tả `Teachers and students use LearnClass for lessons, quizzes and assignments.`
- Hai hàng thẻ: hàng trên (12 thẻ giáo viên) trôi sang **trái**, hàng dưới (12 thẻ học sinh) trôi sang **phải**. **Rất chậm**: một vòng 120 giây (hàng trên) và 140 giây (hàng dưới), `linear`, lặp vô hạn, liền mạch (nhân đôi danh sách rồi dịch `translateX` từ 0 đến -50%). Chạy bằng CSS animation, không dùng JavaScript để dịch chuyển. Hai mép trái/phải mờ dần (`mask-image`). Rê chuột vào hàng thì hàng đó tạm dừng.
- Thẻ rộng cố định 272px, cao bằng nhau, viền nhạt, bo góc: vòng tròn CSS chứa chữ cái đầu (không icon, **không ảnh chân dung**, `KT-006` / `D5`) + tên in đậm + `role, place` chữ nhạt + lời trích tối đa 5 dòng. Màu nền vòng tròn xoay vòng giữa 6 màu tint của token, chữ đậm cùng tông, tương phản ít nhất 4.5:1.
- Bản nhân đôi để lặp phải có `aria-hidden="true"`; khối có `aria-labelledby` trỏ tới tiêu đề. Reduced-motion: không chuyển động, mỗi hàng cuộn ngang được (`overflow-x: auto`).
- Không thêm slot ảnh chân dung vào [ui-assets.md](ui-assets.md).

**FE-WEL-02 — Feature switcher** (*Bị thay thế*)

> Khối này đã bỏ. `#features` nay là Figure showcase (`FE-WEL-11`); 5 tiêu đề và mô tả trong bảng dưới được dùng lại ở Tutorials (`FE-WEL-14`). Nội dung dưới giữ để truy vết.

- Tiêu đề `Run a class from start to finish`, gạch chân cam dưới cụm `start to finish` **vẽ ra khi cuộn tới** (không có từ đầu). Mô tả: `From the first class code to the final grade, everything happens in one place.`
- Khung gồm cột trái (nhãn `What can you do?` rồi nhóm 5 radio) và cột phải (tiêu đề, mô tả, **ô video**). Mặc định chọn mục đầu.

| Radio | Tiêu đề bên phải | Mô tả |
|---|---|---|
| Classes | Create classes and invite students with a code. | Teachers create a class and share a 6-character join code. Students join instantly and see everything shared in the class. |
| Documents | Share study materials in one place. | Upload PDF, DOCX or TXT files up to 10 MB. Everyone in the class can download the latest version. |
| Quizzes | Build timed multiple-choice quizzes. | Draft questions with four options, set a deadline and time limit, shuffle the order, then publish when ready. Students get autosave and instant scores. |
| Assignments and grading | Collect work and give feedback. | Students upload a PDF or DOCX before the deadline. After it passes, teachers grade from 0 to 10 and leave feedback. |
| Progress | See where every student stands. | Pick any quiz or assignment to see who has finished, who is behind, and the average, highest and lowest scores. |

- Ô video: `MediaSlot` (`<video muted loop playsInline>`), tự phát khi vào khung nhìn và dừng khi ra ngoài; có `poster`. Thiếu file thì hiện khung 16:10 nét đứt ghi `Video: <tên>`. Đổi mục thì cross-fade.

**FE-WEL-03 — Hai panel** (`id="benefits"` và `id="capabilities"`, giữa hai panel có Statement 2)
- *Panel trên:* tiêu đề `Key benefits for teachers and students`; **khung cam vẽ quanh cụm `Key benefits`** khi cuộn tới. Ba mục đánh số:
  1. `Set up a class in seconds` — `Create a class and share a 6-character code. Students join instantly, with no approval step.`
  2. `Learn and submit in one flow` — `Read materials, take timed quizzes and hand in assignments without leaving the class.`
  3. `See progress at a glance` — `Know who has finished, who is behind, and how scores look for every quiz and assignment.`
- *Panel dưới:* tiêu đề `Everything you can do with LearnClass`, **khung cam quanh `LearnClass`**; mô tả `Classes, documents, quizzes, assignments and progress tracking in one simple workspace.` Lưới 3 × 2 thẻ, mỗi thẻ gồm **ô ảnh** (slot icon, nền tint) + tiêu đề + mô tả; **các thẻ hiện lần lượt** khi cuộn tới.

| Thẻ | Mô tả |
|---|---|
| Create and join classes | Teachers create classes and share a 6-character join code. Students join in one step. |
| Share class documents | Upload PDF, DOCX or TXT files up to 10 MB for the whole class to download. |
| Build multiple-choice quizzes | Draft questions, set a time limit and deadline, shuffle questions and options, then publish. |
| Take quizzes with autosave | Students get a countdown timer, saved answers and an instant score. |
| Collect and grade assignments | Students upload a PDF or DOCX. Teachers grade from 0 to 10 with feedback after the deadline. |
| Track learning progress | Per-quiz and per-assignment status, completion counts, plus average, highest and lowest scores. |

**FE-WEL-04 — Use cases** (*Bị thay thế*)

> Khối này và neo `#use-cases` đã bỏ. 5 tình huống trong bảng dưới được dùng lại làm 5 bước của Figure showcase (`FE-WEL-11`). Nội dung dưới giữ để truy vết.

- Tiêu đề `Built for classrooms of every kind`; mô tả `Use LearnClass for weekly lessons, quick checks, homework and exam review.` Cột trái 5 tab (mỗi tab có slot icon + tên), cột phải khung nội dung: một câu, 3 gạch đầu dòng chấm cam, và **ô minh họa** 16:10. Chọn tab thì cross-fade. Cuối khối: `Not sure LearnClass fits your class?` + liên kết cam **Get started** tới `/register`.

| Tab | Câu mở đầu | 3 ý |
|---|---|---|
| Weekly classes | Keep every lesson's materials and tasks together. | Share slides and readings / Post weekly assignments / Students see only their own classes |
| Quick quizzes | Check understanding in minutes. | Four-option questions / Timer with autosave / Instant scores |
| Homework and projects | Collect files and return grades without chasing anyone. | One file per submission / Replace until the deadline / Grade and feedback in one place |
| Exam review | Prepare with materials and a timed quiz. | Upload review notes / Shuffle questions and options / Review answers after the deadline |
| Progress check-ins | Spot who needs help early. | Status for every student / Completion counts / Average, highest and lowest scores |

**FE-WEL-05 — FAQ** (`id="faq"`)
- Tiêu đề `What can you do with LearnClass?`, mô tả `Answers to common questions about classes, quizzes and assignments.` Danh sách câu hỏi cách nhau bằng đường kẻ, bấm một câu thì phía dưới xổ ra câu trả lời **chữ nhạt hơn, tối đa 2 dòng ở ≥ 1024px**. **Mở một câu thì các câu khác đóng.** Ban đầu tất cả đóng. Ô chevron dùng slot `ui-chevron-down`, xoay khi mở.

| Câu hỏi | Trả lời |
|---|---|
| How do I create a class? | Register as a Teacher, create a class, and share the 6-character join code with your students. |
| How do students join a class? | Students enter the join code and join instantly. There is no approval step. |
| Which files can I upload? | Documents can be PDF, DOCX or TXT. Assignment submissions can be PDF or DOCX. The limit is 10 MB per file. |
| How do quizzes work? | Each question has four options and one correct answer. Students get one attempt with a timer and autosave, and the quiz is collected automatically when time runs out. |
| Can I replace my assignment file? | Yes, until the deadline. The new file replaces the old one and previous files are not kept. |
| How are assignments graded? | After the deadline, teachers give a score from 0 to 10 and optional feedback. Students see both. |
| Can I leave or delete a class? | Students can leave if they have not started a quiz or submitted work. A class can be deleted only when it is empty. |
| Do I need an email to sign up? | No. You only need a username, password, display name and a role. |

**FE-WEL-06 — Footer và ráp trang**
- Footer: logo + `LearnClass` + một câu mô tả; cột **Product** (Features, Tutorials, FAQ), cột **Account** (Sign in, Register); dòng `© 2026 LearnClass`.
- Ráp `WelcomePage`: có `useDocumentTitle('LearnClass')`, các `id` neo, cuộn mượt có `scroll-margin-top` bù chiều cao navbar.

### 6.2. Các màn hình còn lại

Hành vi theo Spec; ảnh mockup chỉ tham chiếu bố cục ([docs/mockups/README.md](mockups/README.md)). Chữ hiển thị là tiếng Anh theo `FE-D-02`.

| Nhóm | Plan | Spec | Mockup |
|---|---|---|---|
| Đăng nhập, đăng ký, hồ sơ, đổi mật khẩu | `FE-AUTH-01` | AU-01..06, §5.1, §9.1 nhóm 1-2 | không có |
| Danh sách lớp, khung lớp, thành viên, rời/xóa lớp | `FE-CLS-01` | CL-01..06, §9.1 nhóm 3-4 | `01-class-list.png` |
| Tài liệu | `FE-DOC-01` | DOC-01..05, §9.1 nhóm 5 | `02-documents.png` |
| Quiz của Teacher | `FE-QZ-01` | QZ-01..03, QZ-11, §9.1 nhóm 6 | không có |
| Quiz của Student: danh sách, làm bài | `FE-QZ-02` | QZ-04..08, §9.3 | `05-quiz-take-student.png` |
| Kết quả Quiz | `FE-QZ-03` | QZ-09..10 | `07-results-student.png` |
| Assignment của Teacher: danh sách, soạn, giao, xóa | `FE-AS-01` | AS-01..02, AS-09..10 | `03-assignment-create-teacher.png` |
| Chấm bài | `FE-AS-02` | AS-06..08, §9.4 | `06-grading-teacher.png` |
| Assignment của Student | `FE-AS-03` | AS-02..05, §9.4 | `04-assignment-student.png` |
| Tiến độ | `FE-PRG-01` | LP-01..04 | `08-progress-teacher.png` |
| Trạng thái hệ thống, trang 403/404, demo-states | `FE-SYS-01` | §9.2 | không có |

### 6.3. Trạng thái giao diện bắt buộc

Áp dụng cho mọi màn hình theo Spec §9.2: Loading (nút `disabled` + spinner CSS), Empty (ô ảnh `empty-*` + câu thân thiện), lỗi dưới trường nhập (chữ đỏ, **không** dùng glyph cảnh báo, dùng slot `ui-warning`), `401` xóa phiên và về `/login`, `403` báo không có quyền, `409` giải thích lý do rồi tự làm mới dữ liệu.

### 6.4. Chuỗi cố định (bản tiếng Anh của Spec §9.3, §9.4)

| Ngữ cảnh | Chuỗi |
|---|---|
| Đang lưu đáp án | `Saving...` |
| Đã lưu | `All changes saved` |
| Nộp bài còn câu trống | `You have X unanswered questions. Blank answers score 0. Are you sure you want to submit?` |
| Hết giờ | `Time's up. Your quiz is being collected...` |
| Ghi chú chọn file bài nộp | `Supported formats: PDF, DOCX. Maximum size 10 MB.` |
| Cảnh báo thay file | `The new file will fully replace your previous submission. Previous files are not kept.` |
| 403 | `You don't have permission to access this.` |
| Badge Quiz | `Draft`, `Published`, `Not Started`, `In Progress`, `Submitted`, `Expired` |
| Badge Assignment | `Draft`, `Published`, `Not Submitted`, `Submitted`, `Graded`, `Missing` |
| Thẻ thống kê | `To complete`, `Completed`, `Not completed`, `Average`, `Highest`, `Lowest`; với Assignment thêm `Graded: X / Submitted: Y` |
| Chưa có điểm | `—` |

### 6.5. Dữ liệu seed tối thiểu (lịch sử, hết hiệu lực)

Mô tả dữ liệu mock của prototype. Dữ liệu demo hiện nay tạo theo [demo-seed.md](handover/demo-seed.md).

Seed phải làm **mọi trạng thái bấm ra được**, không sao chép tên, điểm, ngày từ ảnh mockup (Spec §1.4):
- 1 Teacher, 3 Student (đặt tên `*_demo`; mật khẩu thỏa §5.1, ghi trong `ui-index.md`).
- Lớp A: có học sinh, tài liệu đủ 3 loại file, Quiz Draft / Published chưa ai làm (còn sửa được) / Published đã có attempt (đã khóa) / đã quá hạn; một Quiz **Quick Check** có Time Limit 1 phút để xem đồng hồ, autosave và tự thu bài nhanh. Assignment Draft / Published chưa nộp / quá hạn có đủ 4 trạng thái `Not Submitted`, `Submitted`, `Graded`, `Missing`.
- Lớp B: hoàn toàn trống (để thử Empty State và xóa lớp thành công).

### 6.7. Bám mockup (`FE-D-09`) — nhóm `FE-VIS`

Mục tiêu: các màn hình có ảnh trong [docs/mockups/](mockups/README.md) trông giống ảnh về **bố cục, tỉ lệ, khoảng cách, kiểu thành phần**, nhưng dùng **màu hiện tại**. Các case `FE-VIS-*` là **thay đổi giao diện thuần túy**: không đổi service, route, quy tắc nghiệp vụ hay chuỗi chữ, ngoại lệ duy nhất được ghi ở hàng "Quiz" của bảng dưới.

| Thành phần trong ảnh | Xử lý trong LearnClass |
|---|---|
| Màu tím (nút, mục đang chọn, tab, viền) | Thay bằng token hiện có: nền chọn `--color-accent-tint`, thanh nhấn `--color-accent`, chữ `--color-text`. Không dùng màu tím, không đổi giá trị token. |
| Sidebar trái: Trang chủ, Lớp học, Tài liệu, Quiz, Bài tập, Kết quả, Hồ sơ, Đăng xuất | Sidebar 240px gồm 7 mục: **Home, Notifications, Classes, Documents, Quizzes, Assignments, Results**. Hồ sơ và đăng xuất nằm trong menu tài khoản ở topbar. Điều hướng trong lớp chỉ bằng thanh tab (STAB §3, `PB-D-02`). |
| Biểu tượng chuông | Mục **Notifications** ở sidebar, mở trang thông báo thật (STAB §6, Phần B §6). |
| Ảnh đại diện + tên + mũi tên | Vòng tròn CSS chứa chữ cái đầu + tên hiển thị + chữ vai trò (`Teacher`/`Student`), bấm mở menu tài khoản: View profile, Switch account, Sign out. Không có ảnh. |
| Tab "Bảng tin" | Tab **Stream** chỉ đọc (`FE-D-11`, STAB §5), sau đó là Documents, Quizzes, Assignments; Teacher thêm Members, Progress. |
| Mọi icon (sidebar, tệp, lịch, đồng hồ, dấu tick, quay lại, ba chấm) | Ô ảnh theo [ui-assets.md](ui-assets.md) (`FE-D-05`). |
| Chữ tiếng Việt | Tiếng Anh (`FE-D-02`). |
| Tên, điểm, ngày, số học sinh trong ảnh | Chỉ minh họa, không chép cứng (Spec §1.4). |
| Giới hạn file "20 MB" (ảnh 04) | **10 MB** (Spec §5.3). |
| Chấm bài chỉ có cột Điểm (ảnh 06) | Giữ thêm Feedback và khóa trước Deadline (Spec AS-07, AS-08). |
| Progress có cột điểm trung bình và thanh "Hoàn thành" từng học sinh (ảnh 08) | **Không thêm.** Giữ bộ chọn bài + 6 thẻ + bảng theo Spec LP-01..04; lấy phần tab, bảng và khoảng cách của ảnh. |
| Quiz hiện một câu mỗi màn hình, nút Previous/Next (ảnh 05) | **Áp dụng** (ngoại lệ duy nhất về hành vi): `Question X / N`, câu cuối thay Next bằng **Submit quiz**; cảnh báo câu trống, autosave, timer giữ nguyên. Bổ sung **lưới điều hướng câu hỏi đánh số** phía dưới thẻ câu hỏi theo đúng thứ tự trình bày đã lưu (gồm cả đề trộn), phân biệt `Current` / `Answered` / `Unanswered` bằng token hiện có + chú thích chữ, không lộ đúng/sai, và khóa khi hết giờ hoặc đang nộp. |

Thành phần dùng chung bắt buộc tạo ở `FE-VIS-01` và tái dùng ở các case sau: `Layout` (sidebar + topbar), `PageHeader` (nút quay lại + tiêu đề + vùng hành động), `TabStrip` (gạch chân accent), `FileChip` (ô loại file + tên), `StatusBadge` (chữ + màu theo token trạng thái), bộ lớp CSS thẻ, hàng danh sách, bảng, form nhãn ngang trong `src/styles/app.css`.

Responsive: từ 1024px có sidebar cố định; từ 768px đến 1023px sidebar thành thanh điều hướng ngang cuộn được trong chính nó; dưới 768px sidebar thành ngăn kéo mở bằng nút `Menu`. Từ 768px trang không có thanh cuộn ngang (§4.6).

| Case | Màn hình (ảnh tham chiếu) |
|---|---|
| `FE-VIS-01` | Khung chung: sidebar, topbar, thành phần dùng chung |
| `FE-VIS-02` | Danh sách lớp (`01-class-list`), khung lớp và Documents (`02-documents`), Members |
| `FE-VIS-03` | Assignment: soạn (`03`), Student (`04`), chấm bài (`06`) |
| `FE-VIS-04` | Quiz: làm bài (`05`), kết quả (`07`); Progress (`08`); danh sách Quiz |

## 7. Định nghĩa hoàn thành (DoD)

Một step chỉ được đánh dấu đạt khi có kết quả thực tế:
1. `npm run test:all` và `npm run build` trong `frontend/` thành công, không lỗi mới.
2. Chạy các `TC-FE-*` áp dụng trong [docs/tests/ui/](tests/ui/README.md) và ghi kết quả thật.
3. `grep` không thấy: icon/emoji/glyph, chuỗi tiếng Việt trong `src/` (ngoài comment), `localStorage` ngoài phiên đăng nhập, `import` từ `src/mock` ngoài trang DEV `DemoStatesPage`. Phần lớn quy tắc này được `test/sourceRules.test.js` kiểm tự động.
4. Kiểm ở **1280px và 768px**; animation tắt đúng khi bật `prefers-reduced-motion`.
5. Cập nhật [ui-index.md](ui-index.md) và ghi evidence (§8).
Case chỉ hoàn tất khi mọi step đạt và các TC của case đạt.

## 8. Bàn giao và truy vết

- Theo AGENTS.md: cập nhật `CURRENT.md` khi bắt đầu, sau tiến triển lớn và trước thao tác dài; cuối phiên thêm mục vào [evidence/ui.md](../evidence/ui.md) theo mẫu trong [TEAMWORK.md](../TEAMWORK.md).
- **Bảng tra code** [ui-index.md](ui-index.md): mỗi component, hook, service, trang mới phải có một dòng gồm *chức năng, file, tên export, props/tham số, step tạo ra*. Người sau muốn dùng chức năng nào thì tra ở đây.
- Ghi vị trí bằng **file + tên export**. Số dòng chỉ ghi kèm mã commit (`@abc1234`) vì sẽ lệch khi code đổi.
- Step chưa chạy hoặc chưa kiểm được thì ghi `Chưa chạy` kèm lý do, không ghi đạt theo suy đoán.
