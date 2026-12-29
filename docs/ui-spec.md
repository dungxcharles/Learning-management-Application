# LearnClass — Đặc tả UI/UX (prototype frontend)

Đọc cùng [AGENTS.md](../AGENTS.md). File này là nguồn cho toàn bộ phần giao diện của prototype. Bộ plan nằm ở [plans/ui/](../plans/ui/README.md), kịch bản kiểm thử ở [docs/tests/ui/](tests/ui/README.md), danh sách ảnh/video cần chuẩn bị ở [ui-assets.md](ui-assets.md), bảng tra code ở [ui-index.md](ui-index.md).

## 1. Mục tiêu và thứ tự ưu tiên nguồn

- Dựng **prototype UI/UX bấm đi được toàn bộ**: từ trang Welcome đến đăng nhập, lớp học, tài liệu, quiz, assignment, chấm điểm, tiến độ.
- **Không có backend.** Mọi dữ liệu đi qua lớp mock (§4.1). Không gọi HTTP thật.
- Hành vi nghiệp vụ (quy tắc, trạng thái, khóa sửa, 409...) vẫn theo [Spec.md](../Spec.md). File này chỉ thêm hoặc ghi đè phần giao diện nêu ở §2.
- Khi nguồn mâu thuẫn: `docs/ui-spec.md` §2 > `Spec.md` > ảnh mockup. Mâu thuẫn chưa được chốt thì **dừng và hỏi** theo AGENTS.md.

## 2. Quyết định chốt

Các quyết định dưới đây do người phụ trách UI/UX chốt và **đã được đưa vào Spec.md** ngày 14/11/2026 (§3.3, §9.1 nhóm 0, §9.6, §14), nên có hiệu lực ngang Spec.

| Mã | Quyết định | Ảnh hưởng |
|---|---|---|
| `FE-D-01` | Prototype dùng **mock data**, không backend. | Mọi trang gọi `src/services/*`, các service này đọc `src/mock/db.js`. |
| `FE-D-02` | **Giao diện chỉ có tiếng Anh.** Không có công tắc ngôn ngữ. Tài liệu `.md` vẫn viết tiếng Việt. | Ghi đè các câu cố định tiếng Việt ở Spec §9.3, §9.4 (bản dịch ở §6.4). |
| `FE-D-03` | Thêm trang **Welcome tại `/`** (public) làm nhóm màn hình 0. | Đã thêm nhóm 0 vào Spec §9.1 (trước đó nhóm Public chỉ có Đăng nhập/Đăng ký). |
| `FE-D-04` | Welcome chỉ nói về tính năng LearnClass **có thật**. Không nhắc AI, email, thanh toán, app mobile, tích hợp LMS ngoài, GDPR, mã hóa. **Không có** logo khách hàng, quyền riêng tư, bảng giá, liên hệ. Lời chứng thực chỉ là nội dung mẫu theo `FE-D-08`. | Theo Spec §3.3 (Out of Scope). |
| `FE-D-05` | **Không dùng icon.** Không thư viện icon, không emoji, không glyph (như dấu tick, cảnh báo, mũi tên, dấu nhân). Mọi chỗ cần icon dùng ô ảnh (`AssetImage`) để người dùng thả file vào sau. | Phải thay các glyph đang có trong component UI-01 (xem plan `FE-SET-01`). |
| `FE-D-06` | **Không thêm dependency mới** vào `frontend/package.json`. Animation dùng CSS và `IntersectionObserver`. | Stack hiện có: React 18, react-router-dom 6, axios, Vite. |
| `FE-D-07` | Trang Login có hai nút **Demo as Teacher** và **Demo as Student** để vào thẳng từng vai trò. | Phục vụ review prototype. |
| `FE-D-08` | Welcome có khối **lời chứng thực** (`Trusted by teachers and students`) gồm 24 nhân vật **hư cấu**, nội dung mẫu ở [ui-sample-content.md](ui-sample-content.md). Tên viết không dấu, không nêu trường học hay doanh nghiệp có thật. Thay bằng nội dung thật hoặc gỡ khối trước khi công khai. | Thêm case `FE-WEL-07`; lời trích chỉ nói về tính năng có thật. |
| `FE-D-09` | **Bám bố cục mockup** (`docs/mockups/*.png`) cho các màn hình có ảnh, nhưng **giữ nguyên bảng màu hiện tại** trong `src/styles/tokens.css` (cam). Không dùng màu tím của ảnh, không đổi giá trị token màu. Ảnh chỉ là tham chiếu bố cục; chỗ nào mâu thuẫn Spec hoặc các quyết định khác thì theo Spec (bảng ở §6.7). | Thêm 4 case `FE-VIS-01..04`; Layout đổi từ header sang sidebar + topbar. |

## 3. Ngoài phạm vi

Backend và API thật, đa ngôn ngữ, dark mode, giao diện mobile dưới 768px, SEO/OG, analytics, blog, bảng giá, trang liên hệ, mọi tính năng thuộc Spec §3.3.

## 4. Quy ước chung

### 4.1. Lớp mock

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
- Mọi input có `<label>`. Badge trạng thái có **chữ + màu**.
- Accordion dùng `<button aria-expanded>`, nhóm radio dùng `role="radiogroup"` có phím mũi tên, tab dùng `role="tablist"`. Có `:focus-visible` rõ ràng.
- **Modal** (`components/Modal.jsx`, `KT-013`, `KT-003`), áp dụng cho hộp thoại xác nhận, xem trước tài liệu, đăng/sửa tài liệu, tạo/vào/sửa lớp:
  - Khi mở, focus vào `Cancel` (hộp thoại xác nhận), ô nhập đầu tiên (form) hoặc nút đóng (xem trước). Render lại hay polling không được kéo focus đi.
  - `Tab`/`Shift+Tab` đi vòng trong modal. Escape, bấm nền và Cancel đóng modal rồi trả focus về nút đã mở.
  - Đang gửi thì cả ba cách đóng đều bị khóa và focus ở lại trong modal. Lỗi hiện trong modal, giữ nguyên dữ liệu đã nhập. Hộp thoại xác nhận không có dữ liệu nhập nên vẫn báo lỗi bằng toast hoặc trên trang như trước.
  - Rời màn hình bằng nút Back khi đang gửi: kết quả báo bằng toast, không tự điều hướng người dùng.
- **Toast** (`components/Toast.jsx`, `PM-05`): góc dưới bên trái vùng nội dung, không che thanh trên, linh vật, nút đóng modal hay nút hành động. Nếu chỗ đó đang có nút (thông báo dài, màn hình hẹp), toast tự nằm ngay phía trên nút.
- **Nộp Quiz rồi rời trang** (`PM-02`): kết quả báo bằng toast. Server trả lỗi: báo chưa nộp, mở lại Quiz để nộp. Mất phản hồi: kiểm trạng thái một lần, nếu không xác định được thì báo có thể đã nộp. Không tự nộp lại; đăng xuất thì không hiện toast của phiên cũ.
- **Tạo lớp mất phản hồi mạng** (`PM-04`): báo lớp có thể đã được tạo, tải lại danh sách, giữ form, không tự gửi lại.
  - Giới hạn: phím bấm trong `<iframe>` PDF không tới trang, nên Escape chỉ đóng modal khi focus ở ngoài iframe. Nút đóng luôn tới được bằng `Tab`.
- **Upload mới không nhận được phản hồi HTTP:** giữ modal, tải lại danh sách và báo `The connection was lost, so this document may already have been saved. Check the document list before trying again.` Không tự gửi lại.
- **Trình soạn Quiz:** mỗi ô có tên truy cập riêng: `Question 2 text`, `Question 2, option 3`, `Mark option 3 as the correct answer for question 2`. Lỗi của câu hỏi liên kết với ô bằng `aria-describedby`.
- **Kết quả Quiz (Teacher):** hàng `SUBMITTED` có nút `View`, tên truy cập `View results of {tên học sinh}`; quay lại danh sách thì focus về nút đó.
- **Tiến độ:** polling lỗi tạm thời giữ số liệu và hiện `Progress could not be refreshed. These figures may be out of date.` trong vùng `role="status"`, chỉ đọc một lần. `403`/`404` xóa số liệu.

## 5. Route map

| Đường dẫn | Màn hình | Quyền |
|---|---|---|
| `/` | Welcome | Công khai (đã đăng nhập thì navbar hiện **Open app** thay cho Sign in) |
| `/login`, `/register` | Đăng nhập, Đăng ký | Công khai |
| `/profile` | Hồ sơ, đổi mật khẩu | Đã đăng nhập |
| `/classes` | Danh sách lớp (trang chủ sau đăng nhập) | Đã đăng nhập |
| `/classes/:id/documents` | Tab Documents | Thành viên/chủ lớp |
| `/classes/:id/quizzes` | Danh sách Quiz | Thành viên/chủ lớp |
| `/classes/:id/quizzes/:quizId` | Soạn/sửa Quiz | Teacher |
| `/classes/:id/quizzes/:quizId/take` | Làm bài | Student |
| `/classes/:id/quizzes/:quizId/result` | Kết quả | Student (của mình), Teacher |
| `/classes/:id/assignments` | Danh sách Assignment | Thành viên/chủ lớp |
| `/classes/:id/assignments/:asId` | Chi tiết (Student: nộp bài; Teacher: sửa/giao) | Theo vai trò |
| `/classes/:id/assignments/:asId/submissions` | Danh sách bài nộp + chấm | Teacher |
| `/classes/:id/members`, `/classes/:id/progress` | Tab Members / Progress | Teacher |
| `/403`, `/404` | Trang lỗi | Công khai |
| `/demo-states` | Bảng mô phỏng lỗi và nút Reset demo data | Công khai (chỉ khi `import.meta.env.DEV`) |

Tab trong lớp: Teacher thấy **Documents | Quizzes | Assignments | Members / Progress**; Student thấy **Documents | Quizzes | Assignments** (Spec CL-02 không cho Student xem danh sách học sinh khác). Chưa đăng nhập vào trang cần quyền thì chuyển về `/login`; sai vai trò thì tới `/403`; đường dẫn lạ tới `/404`.

## 6. Yêu cầu theo màn hình

### 6.1. Welcome (`/`) — nhóm `FE-WEL`

Thứ tự khối: Navbar, Hero, Testimonials, Feature switcher, Benefits panel, Features panel, Use cases, FAQ, Footer. Phần chữ dưới đây là **bản chốt**, model không tự viết lại hay thêm ý.

**FE-WEL-01 — Navbar và Hero**
- Navbar dính đầu trang: logo (slot `brand-logo`) + chữ **LearnClass**; liên kết **Features**, **Use cases**, **FAQ** cuộn mượt tới `#features`, `#use-cases`, `#faq`; nút **Sign in** (nền cam) tới `/login`. Không có ô chọn ngôn ngữ, Pricing, Contact.
- Hero: tiêu đề `Run your whole class in` + từ **one place** tô cam. Mô tả: `LearnClass helps teachers share materials, run quizzes and collect assignments, while students learn and submit work in the same place.` Nút chính **Get started** tới `/register`.
- 6 chip nổi quanh tiêu đề, mỗi chip có slot icon + chữ: `Classes`, `Documents`, `Quizzes`, `Assignments`, `Grading`, `Progress`. Hai chip làm mờ (như ảnh tham chiếu). Chip nghiêng, nổi lên xuống chậm. Ẩn chip dưới 1024px.

**FE-WEL-07 — Testimonials** (`id="testimonials"`, đặt giữa Hero và Feature switcher)
- Nội dung mẫu, nhân vật **hư cấu** (`FE-D-08`): 24 lời chứng thực ở [ui-sample-content.md](ui-sample-content.md), lưu trong `src/constants/sampleTestimonials.js`, đầu file có comment `SAMPLE CONTENT: fictional people, replace before public release`. Tên viết không dấu, không nêu trường học hay doanh nghiệp có thật.
- Tiêu đề `Trusted by teachers and students`; mô tả `Teachers and students use LearnClass for lessons, quizzes and assignments.`
- Hai hàng thẻ: hàng trên (12 thẻ giáo viên) trôi sang **trái**, hàng dưới (12 thẻ học sinh) trôi sang **phải**. **Rất chậm**: một vòng 120 giây (hàng trên) và 140 giây (hàng dưới), `linear`, lặp vô hạn, liền mạch (nhân đôi danh sách rồi dịch `translateX` từ 0 đến -50%). Chạy bằng CSS animation, không dùng JavaScript để dịch chuyển. Hai mép trái/phải mờ dần (`mask-image`). Rê chuột vào hàng thì hàng đó tạm dừng.
- Thẻ rộng cố định 272px, cao bằng nhau, viền nhạt, bo góc: vòng tròn CSS chứa chữ cái đầu (không icon, **không ảnh chân dung**, `KT-006`) + tên in đậm + `role, place` chữ nhạt + lời trích tối đa 5 dòng. Màu nền vòng tròn xoay vòng giữa 6 màu tint của token, chữ đậm cùng tông, tương phản ít nhất 4.5:1.
- Bản nhân đôi để lặp phải có `aria-hidden="true"`; khối có `aria-labelledby` trỏ tới tiêu đề. Reduced-motion: không chuyển động, mỗi hàng cuộn ngang được (`overflow-x: auto`).
- Không thêm slot ảnh nào vào [ui-assets.md](ui-assets.md).

**FE-WEL-02 — Feature switcher** (`id="features"`)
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

**FE-WEL-03 — Hai panel** (`id="benefits"`)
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

**FE-WEL-04 — Use cases** (`id="use-cases"`)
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
- Footer: logo + `LearnClass` + một câu mô tả; cột **Product** (Features, Use cases, FAQ), cột **Account** (Sign in, Register); dòng `© 2026 LearnClass`.
- Ráp `WelcomePage`: có `useDocumentTitle('LearnClass')`, các `id` neo, cuộn mượt có `scroll-margin-top` bù chiều cao navbar.

### 6.2. Màn hình prototype còn lại

Hành vi theo Spec; ảnh mockup chỉ tham chiếu bố cục ([docs/mockups/README.md](mockups/README.md)). Chữ hiển thị là tiếng Anh theo `FE-D-02`.

| Nhóm | Plan | Spec | Mockup |
|---|---|---|---|
| Đăng nhập, đăng ký, demo, hồ sơ, đổi mật khẩu | `FE-AUTH-01` | AU-01..06, §5.1, §9.1 nhóm 1-2 | không có |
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

### 6.5. Dữ liệu seed tối thiểu

Seed phải làm **mọi trạng thái bấm ra được**, không sao chép tên, điểm, ngày từ ảnh mockup (Spec §1.4):
- 1 Teacher, 3 Student (đặt tên `*_demo`; mật khẩu thỏa §5.1, ghi trong `ui-index.md`).
- Lớp A: có học sinh, tài liệu đủ 3 loại file, Quiz Draft / Published chưa ai làm (còn sửa được) / Published đã có attempt (đã khóa) / đã quá hạn; một Quiz **Quick Check** có Time Limit 1 phút để xem đồng hồ, autosave và tự thu bài nhanh. Assignment Draft / Published chưa nộp / quá hạn có đủ 4 trạng thái `Not Submitted`, `Submitted`, `Graded`, `Missing`.
- Lớp B: hoàn toàn trống (để thử Empty State và xóa lớp thành công).

### 6.7. Bám mockup (`FE-D-09`) — nhóm `FE-VIS`

Mục tiêu: các màn hình có ảnh trong [docs/mockups/](mockups/README.md) trông giống ảnh về **bố cục, tỉ lệ, khoảng cách, kiểu thành phần**, nhưng dùng **màu hiện tại**. Các case `FE-VIS-*` là **thay đổi giao diện thuần túy**: không đổi service, route, quy tắc nghiệp vụ hay chuỗi chữ, ngoại lệ duy nhất được ghi ở hàng "Quiz" của bảng dưới.

| Thành phần trong ảnh | Xử lý trong LearnClass |
|---|---|
| Màu tím (nút, mục đang chọn, tab, viền) | Thay bằng token hiện có: nền chọn `--color-accent-tint`, thanh nhấn `--color-accent`, chữ `--color-text`. Không dùng màu tím, không đổi giá trị token. |
| Sidebar trái: Trang chủ, Lớp học, Tài liệu, Quiz, Bài tập, Kết quả, Hồ sơ, Đăng xuất | Sidebar 240px: **Classes** (trang chủ, theo `U-18`); khi đang ở trong một lớp thì thêm nhóm theo lớp (Documents, Quizzes, Assignments; Teacher thêm Members, Progress); cuối sidebar **Profile** và **Log out**. Không có trang "Kết quả" hay "Trang chủ" riêng. |
| Biểu tượng chuông | Bỏ (Spec không có thông báo). |
| Ảnh đại diện + tên + mũi tên | Vòng tròn CSS chứa chữ cái đầu + tên hiển thị + chữ vai trò (`Teacher`/`Student`), bấm tới `/profile`. Không có ảnh, không có dropdown. |
| Tab "Bảng tin" | Bỏ. Tab theo Spec: Documents, Quizzes, Assignments, Members / Progress (chỉ Teacher). |
| Mọi icon (sidebar, tệp, lịch, đồng hồ, dấu tick, quay lại, ba chấm) | Ô ảnh theo [ui-assets.md](ui-assets.md) (`FE-D-05`). |
| Chữ tiếng Việt | Tiếng Anh (`FE-D-02`). |
| Tên, điểm, ngày, số học sinh trong ảnh | Chỉ minh họa, không chép cứng (Spec §1.4). |
| Giới hạn file "20 MB" (ảnh 04) | **10 MB** (Spec §5.3). |
| Chấm bài chỉ có cột Điểm (ảnh 06) | Giữ thêm Feedback và khóa trước Deadline (Spec AS-07, AS-08). |
| Progress có cột điểm trung bình và thanh "Hoàn thành" từng học sinh (ảnh 08) | **Không thêm.** Giữ bộ chọn bài + 6 thẻ + bảng theo Spec LP-01..04; lấy phần tab, bảng và khoảng cách của ảnh. |
| Quiz hiện một câu mỗi màn hình, nút Previous/Next (ảnh 05) | **Áp dụng** (ngoại lệ duy nhất về hành vi): `Question X / N`, câu cuối thay Next bằng **Submit quiz**; cảnh báo câu trống, autosave, timer giữ nguyên. Bổ sung **lưới điều hướng câu hỏi đánh số** phía dưới thẻ câu hỏi theo đúng thứ tự trình bày đã lưu (gồm cả đề trộn), phân biệt `Current` / `Answered` / `Unanswered` bằng token hiện có + chú thích chữ, không lộ đúng/sai, và khóa khi hết giờ hoặc đang nộp. |

Thành phần dùng chung bắt buộc tạo ở `FE-VIS-01` và tái dùng ở các case sau: `Layout` (sidebar + topbar), `PageHeader` (nút quay lại + tiêu đề + vùng hành động), `TabStrip` (gạch chân accent), `FileChip` (ô loại file + tên), `StatusBadge` (chữ + màu theo token trạng thái), bộ lớp CSS thẻ, hàng danh sách, bảng, form nhãn ngang trong `src/styles/app.css`.

Responsive: từ 1024px trở lên có sidebar; dưới 1024px sidebar thành thanh điều hướng ngang cuộn được ngay dưới topbar; ở 768px không có thanh cuộn ngang của trang.

| Case | Màn hình (ảnh tham chiếu) |
|---|---|
| `FE-VIS-01` | Khung chung: sidebar, topbar, thành phần dùng chung |
| `FE-VIS-02` | Danh sách lớp (`01-class-list`), khung lớp và Documents (`02-documents`), Members |
| `FE-VIS-03` | Assignment: soạn (`03`), Student (`04`), chấm bài (`06`) |
| `FE-VIS-04` | Quiz: làm bài (`05`), kết quả (`07`); Progress (`08`); danh sách Quiz |

## 7. Định nghĩa hoàn thành (DoD)

Một step chỉ được đánh dấu đạt khi có kết quả thực tế:
1. `npm run build` trong `frontend/` thành công, không lỗi mới.
2. Chạy các `TC-FE-*` áp dụng trong [docs/tests/ui/](tests/ui/README.md) và ghi kết quả thật.
3. `grep` không thấy: icon/emoji/glyph, chuỗi tiếng Việt trong `src/` (ngoài comment), `localStorage` ngoài phiên đăng nhập, `import` từ `src/mock` ngoài `src/services`.
4. Kiểm ở **1280px và 768px**; animation tắt đúng khi bật `prefers-reduced-motion`.
5. Cập nhật [ui-index.md](ui-index.md) và ghi evidence (§8).
Case chỉ hoàn tất khi mọi step đạt và các TC của case đạt.

## 8. Bàn giao và truy vết

- Theo AGENTS.md: cập nhật `CURRENT.md` khi bắt đầu, sau tiến triển lớn và trước thao tác dài; cuối phiên thêm mục vào [evidence/ui.md](../evidence/ui.md) theo mẫu trong [TEAMWORK.md](../TEAMWORK.md).
- **Bảng tra code** [ui-index.md](ui-index.md): mỗi component, hook, service, trang mới phải có một dòng gồm *chức năng, file, tên export, props/tham số, step tạo ra*. Người sau muốn dùng chức năng nào thì tra ở đây.
- Ghi vị trí bằng **file + tên export**. Số dòng chỉ ghi kèm mã commit (`@abc1234`) vì sẽ lệch khi code đổi.
- Step chưa chạy hoặc chưa kiểm được thì ghi `Chưa chạy` kèm lý do, không ghi đạt theo suy đoán.
