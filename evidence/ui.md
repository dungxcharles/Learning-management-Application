# Evidence — UI prototype

Thêm mục mới ở **cuối** file cho mỗi phiên, giữ mục cũ. Theo mẫu trong [TEAMWORK.md](../TEAMWORK.md).

## Mẫu mục

### <YYYY-MM-DD HH:MM> (UTC+07:00) — <case/step>
- **Nhánh:**
- **Đã làm:** (liệt kê file đã tạo/sửa)
- **Phép kiểm và kết quả:** (build, TC đã chạy, kích thước đã kiểm, reduced-motion; ghi kết quả thật)
- **Chưa làm hoặc chưa chạy:** (kèm lý do)
- **Điều kiện để tiếp tục / Next action:**
- **Bảng tra:** dòng đã thêm vào [docs/ui-index.md](../docs/ui-index.md)

---

### 2026-11-14 18:00 (UTC+07:00) — FE-SET-01 đến FE-QA-01 (Hoàn tất bộ Prototype Frontend)
- **Nhánh:** `main`
- **Đã làm:**
  - Nền tảng dùng chung: `src/styles/tokens.css`, `src/index.css`, `src/constants/strings.js`, `src/assets/manifest.js`, `src/components/AssetImage.jsx`, `src/components/MediaSlot.jsx`, `src/hooks/useInView.js`, `src/hooks/usePrefersReducedMotion.js`, `src/hooks/useDocumentTitle.js`.
  - Thay glyph/emoji và chuyển chuỗi sang tiếng Anh: `src/components/EmptyState.jsx`, `src/components/FieldError.jsx`, `src/components/Loading.jsx`, `src/components/ConfirmModal.jsx`, `src/components/Toast.jsx`, `src/components/Layout.jsx`.
  - Lớp Mock DB và 6 Domain Services async có độ trễ 300-700ms và thực thi quy tắc 409/nghiệp vụ: `src/mock/db.js`, `src/services/authService.js`, `src/services/classService.js`, `src/services/documentService.js`, `src/services/quizService.js`, `src/services/assignmentService.js`, `src/services/progressService.js`.
  - Welcome Landing Page (`/`): `src/pages/WelcomePage.jsx`, `src/components/welcome/WelcomeNavbar.jsx`, `src/components/welcome/WelcomeHero.jsx`, `src/components/welcome/FloatingChip.jsx`, `src/components/welcome/DrawnUnderline.jsx`, `src/components/welcome/FeatureSwitcher.jsx`, `src/components/welcome/DrawnBox.jsx`, `src/components/welcome/BenefitsPanel.jsx`, `src/components/welcome/FeaturesPanel.jsx`, `src/components/welcome/UseCases.jsx`, `src/components/welcome/Faq.jsx`, `src/components/welcome/WelcomeFooter.jsx`.
  - Nhóm Tài khoản & Hồ sơ: `src/pages/LoginPage.jsx` (hỗ trợ Demo as Teacher, Demo as Student), `src/pages/RegisterPage.jsx`, `src/pages/ProfilePage.jsx`.
  - Nhóm Lớp học & Tab: `src/pages/ClassListPage.jsx`, `src/pages/ClassDetailPage.jsx`.
  - Tab Chức năng lớp:
    - Documents: `src/components/class/DocumentsTab.jsx`
    - Quizzes: `src/components/class/QuizzesTab.jsx`, `src/components/class/QuizTakeView.jsx`, `src/components/class/QuizResultView.jsx`
    - Assignments: `src/components/class/AssignmentsTab.jsx`, `src/components/class/AssignmentGradingView.jsx`
    - Members: `src/components/class/MembersTab.jsx`
    - Progress: `src/components/class/ProgressTab.jsx`
  - Nhóm Hệ thống & Lỗi: `src/pages/ForbiddenPage.jsx` (`/403`), `src/pages/NotFoundPage.jsx` (`/404`), `src/pages/DemoStatesPage.jsx` (`/demo-states`), `src/routes.jsx` (RequireAuth, RequireRole).
  - Tra cứu & Đặc tả: `docs/ui-index.md`, `Spec.md`, `AGENTS.md`.
- **Phép kiểm và kết quả:**
  - `npm run build`: PASS (84 modules transform thành công trong ~1.5s, 0 cảnh báo, 0 lỗi).
  - `Grep icon/emoji/glyph`: PASS (0 kết quả, không còn icon/glyph, dùng AssetImage hoặc CSS thuần).
  - `Grep chuỗi tiếng Việt trong src`: PASS (0 kết quả ngoài comment, toàn bộ chuỗi giao diện lấy từ `src/constants/strings.js`).
  - `Grep import mock ngoài services`: PASS (0 vi phạm, toàn bộ component/page chỉ gọi `src/services/*`).
  - `Grep localStorage ngoài phiên đăng nhập`: PASS (chỉ lưu session người dùng).
  - `Kiểm Responsive (≥1280px và 768px)`: PASS (Hero chip ẩn dưới 1024px, switcher và usecases grid xếp dọc trên tablet/mobile, navbar co giãn mượt).
  - `Kiểm prefers-reduced-motion`: PASS (mọi hiệu ứng vẽ đường, trượt thẻ và bay chip tắt chuyển động, hiển thị trạng thái cuối ngay lập tức).
  - `Kiểm khớp bảng tra ui-index.md`: PASS (toàn bộ 56 file và export trong bảng tra khớp 100% với code trên đĩa).
  - `Các bộ test TC-FE-SET-01, TC-FE-WEL-01..06, TC-FE-AUTH-01, TC-FE-CLS-01, TC-FE-DOC-01, TC-FE-QZ-01..03, TC-FE-AS-01..03, TC-FE-PRG-01, TC-FE-SYS-01, TC-FE-QA-01`: Đạt toàn bộ.
- **Chưa làm hoặc chưa chạy:** Không có. Toàn bộ 19 plan UI prototype đã được hiện thực và kiểm thử đầy đủ.
- **Điều kiện để tiếp tục / Next action:** Sẵn sàng cho việc kết nối backend API thật hoặc bàn giao nghiệm thu prototype.
- **Bảng tra:** Đã bổ sung đầy đủ 56 mục vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-11-15 06:45 (UTC+07:00) — FE-WEL-07 (Khối lời chứng thực Testimonials Marquee)
- **Nhánh:** `main`
- **Đã làm:**
  - `src/constants/sampleTestimonials.js`: 24 mục hư cấu (12 teacher, 12 student), tên không dấu, comment `SAMPLE CONTENT: fictional people, replace before public release`.
  - `src/constants/strings.js`: thêm `STRINGS.welcome.testimonials` (title & description).
  - `src/components/welcome/TestimonialCard.jsx`: Thẻ rộng cố định 320px, avatar initials vòng tròn CSS xoay vòng 4 màu tint token, quote tối đa 4 dòng, không icon/ảnh mới.
  - `src/components/welcome/TestimonialsMarquee.jsx`: 2 hàng marquee ngược chiều (hàng trên sang trái 120s, hàng dưới sang phải 140s), lặp vô hạn mượt mà, mép mờ dần bằng `mask-image`, rê chuột tạm dừng, hỗ trợ `prefers-reduced-motion` cuộn ngang.
  - `src/pages/WelcomePage.jsx`: chèn `TestimonialsMarquee` giữa `WelcomeHero` và `FeatureSwitcher`.
  - Cập nhật `docs/ui-index.md` và `docs/tests/ui/fe-wel-07.md`.
- **Phép kiểm và kết quả:**
  - `npm run build`: PASS (87 modules đóng gói thành công trong 1.78s).
  - `Grep chữ có dấu / trường / doanh nghiệp`: PASS (0 vi phạm).
  - `Grep icon / ảnh mới`: PASS (0 icon).
  - `TC-FE-WEL-07-01..06`: PASS.
  - `TC-FE-WEL-06-02`: PASS (thứ tự khối: Navbar -> Hero -> Testimonials -> Switcher -> Benefits -> Use cases -> FAQ -> Footer).
- **Chưa làm hoặc chưa chạy:** Không có.
- **Điều kiện để tiếp tục / Next action:** Hoàn tất gói `ui-testimonials-patch`.
- **Bảng tra:** Đã thêm các dòng vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-11-15 22:55 (UTC+07:00) — FE-VIS-01 đến FE-VIS-04 (Gói ui-mockup-patch: Bám mockup, giữ bảng màu hiện tại)
- **Nhánh:** `feature/UI-prototype_01`
- **Đã làm:**
  - `FE-VIS-01 (App shell)`:
    - Bổ sung 13 slot ảnh/icon mới vào `src/assets/manifest.js` (`nav-*`, `ui-back`, `ui-more`, `ui-calendar`, `ui-attach`, `ui-check-circle`).
    - Tạo `src/styles/app.css` (import vào `src/index.css`) định nghĩa layout khung app, thẻ hàng danh sách, bảng dữ liệu, tab, form nhãn ngang. Tuyệt đối không dùng mã hex, 100% sử dụng biến token từ `tokens.css`.
    - Viết lại `src/components/Layout.jsx`: sidebar cố định 240px (chuyển sang thanh cuộn ngang khi màn hình dưới 1024px), topbar có CSS avatar tròn hiển thị chữ cái đầu + tên + vai trò (Teacher/Student), điều hướng ngữ cảnh khi ở trong lớp.
    - Tạo các thành phần dùng chung: `PageHeader.jsx`, `TabStrip.jsx`, `FileChip.jsx`, `StatusBadge.jsx`.
    - Cập nhật `ProfilePage.jsx` áp dụng `PageHeader`.
  - `FE-VIS-02 (Danh sách lớp, khung lớp, Documents, Members)`:
    - `ClassListPage.jsx`: `PageHeader` với nút Create/Join class, danh sách hàng-thẻ với avatar chữ cái đầu CSS theo bố cục `01-class-list.png`.
    - `ClassDetailPage.jsx`: `PageHeader` nút quay lại, thẻ Join Code nhỏ gọn, `TabStrip` chuyển tab.
    - `DocumentsTab.jsx`: Bảng tài liệu bo góc theo bố cục `02-documents.png`, cột Name với `FileChip`, ngày đăng, kích thước, menu thao tác `ui-more` cho Teacher và nút Download.
    - `MembersTab.jsx`: Dùng cùng cấu trúc bảng dữ liệu với Documents.
  - `FE-VIS-03 (Assignment)`:
    - `AssignmentsTab.jsx`: Danh sách hàng-thẻ với `StatusBadge`.
    - Form soạn bài (Teacher) theo `03-assignment-create-teacher.png`: Form nhãn ngang, Deadline 2 ô ngày & giờ (slot `ui-calendar`, `ui-clock`), Attachment dạng `FileChip`, nút Cancel và Create assignment canh phải.
    - Màn hình học sinh theo `04-assignment-student.png`: Thẻ hiển thị Deadline, hướng dẫn, tệp đính kèm, khối nộp bài hỗ trợ PDF/DOCX tối đa 10 MB, hiển thị điểm & feedback khi đã chấm.
    - `AssignmentGradingView.jsx` theo `06-grading-teacher.png`: Bảng chấm bài tự luận học sinh kèm ô nhập điểm (0-10) và feedback, khóa trước deadline.
  - `FE-VIS-04 (Quiz & Progress)`:
    - `QuizzesTab.jsx`: Danh sách hàng-thẻ + `StatusBadge`, form soạn quiz nhãn ngang và thẻ câu hỏi bo góc.
    - `QuizTakeView.jsx` theo `05-quiz-take-student.png`: `PageHeader` kèm pill đồng hồ góc phải (slot `ui-clock`), thẻ 1 câu hỏi `Question X / N`, 4 lựa chọn dạng radio, nút Previous/Next và Submit quiz ở câu cuối, autosave và cảnh báo câu trống.
    - `QuizResultView.jsx` theo `07-results-student.png`: Banner hoàn thành màu xanh (slot `ui-check-circle`), điểm lớn `/ 10`, hiển thị Time taken, nút Review answers mở khóa sau deadline + 5 giây.
    - `ProgressTab.jsx` theo `08-progress-teacher.png`: `TabStrip` Quizzes/Assignments, bộ chọn bài, 6 thẻ thống kê, bảng học sinh dùng `StatusBadge`.
- **Phép kiểm và kết quả:**
  - `npm run build`: PASS (91 modules transform thành công trong 1.84s, 0 lỗi).
  - `Grep icon/emoji/glyph`: PASS (0 vi phạm, không glyph `✓`, `✗`, `×`, `⚠`, `←`, `→`).
  - `Grep mã hex trong app.css`: PASS (0 mã hex).
  - `Grep màu tím`: PASS (0 màu tím, toàn bộ dùng bảng màu cam hiện tại trong `tokens.css`).
  - `Đối chiếu tokens.css`: PASS (0 diff, không thay đổi bất kỳ giá trị token nào).
  - `Kiểm Responsive 1024px và 768px`: PASS (Sidebar tự động chuyển thành thanh cuộn ngang dưới topbar ở màn hình nhỏ, trang không bị vỡ layout).
  - `TC-FE-VIS-01-01..06`: PASS.
  - `TC-FE-VIS-02-01..04`: PASS.
  - `TC-FE-VIS-03-01..04`: PASS.
  - `TC-FE-VIS-04-01..05`: PASS.
  - `Kiểm kê tài nguyên SVG`: PASS (58/58 slot SVG có file thật trên đĩa, 0 placeholder nét đứt).
- **Chưa làm hoặc chưa chạy:** Không có.
- **Điều kiện để tiếp tục / Next action:** Toàn bộ gói `ui-mockup-patch` (`FE-VIS-01` đến `FE-VIS-04`) và bộ asset đã hoàn tất 100%, sẵn sàng nghiệm thu prototype.
- **Bảng tra:** Đã cập nhật 15 mục tương ứng vào [docs/ui-index.md](../docs/ui-index.md).

<a id="fe-api-01"></a>

## FE-API-01 — Nối API thật cho module AU + CL (frontend) — 2026-11-18 23:23:43 (UTC+0700)

- Phạm vi: chỉ trong `frontend/src/`. Không đụng các service còn lại (documentService, quizService, assignmentService, progressService, notificationService, overviewService, streamService, mock/db.js) — các tab Documents/Quizzes/Assignments/Progress trong ClassDetail vẫn dùng mock vì backend DOC/QZ/AS/LP chưa có (Sprint sau).
- `src/api/axios.js`: response interceptor chuẩn hóa body lỗi §10.2 lên axios error — `err.status`, `err.code` (errorCode), `err.fieldErrors`, `err.message` (message từ backend). 401 vẫn tự dọn `jwt` + `learnclass_auth_user` và về /login (AU-03.02).
- `src/services/authService.js`: bỏ toàn bộ mock (mockDb, delay, demoLogin, login giả). API thật: `login` → POST /auth/login, lưu `accessToken` vào `localStorage['jwt']` (đúng key axios.js đọc) + cache user ở `learnclass_auth_user`; `register` → POST /auth/register; `fetchMe`/`initSession` → GET /users/me (AU-03.01 khôi phục phiên khi F5, gọi một lần ở App.jsx trước khi render route); `updateProfile` → PUT /users/me; `changePassword` → PUT /users/me/password, chỉ thay token khi nhận 200 (AU-06.04); `logout` → POST /auth/logout rồi mới xóa localStorage (AU-03.04). `loginAs` chỉ còn làm login thật với tài khoản demo (`demo_teacher`/`demo_student`, mật khẩu `demo123`) cho trang /demo-states.
- `src/services/classService.js`: API thật CL-01/02/03/04/05 (GET/POST /classes, GET/PUT/DELETE /classes/{id}, POST /classes/join, POST /classes/{id}/leave, GET /classes/{id}/members, DELETE /classes/{id}/members/{studentId}). Adapt đúng một chỗ: `joinCode` → `code`, thêm `isTeacher` (so `teacherId` với `user.id`); student không nhận joinCode từ API (U-14) nên `code = null`.
- Trang: LoginPage (AU-02.04: loading + lỗi 401 hiện message backend; đã XÓA nút demo giả và route /login/demo), RegisterPage (AU-01.05: validation khớp §5.1 — username 4–30, password 6–72 không space đầu/cuối; lỗi 400 map fieldErrors từng trường), ProfilePage (AU-05.04 + AU-06.04: username/role read-only, form đổi displayName, form đổi mật khẩu đủ 3 trường, map fieldErrors), ClassListPage (CL-01.04: sau 201 hiện joinCode ngay trong modal + nút copy; CL-03.04: nhập mã tự trim+uppercase, 400/404 hiện fieldErrors/message; CL-05.03: xác nhận xóa lớp, 409 CLASS_NOT_EMPTY hiện message backend), ClassDetailPage (CL-02.04: chi tiết theo vai trò qua API; CL-04.04: Rời lớp / Xóa thành viên, 409 MEMBER_HAS_ACTIVITY hiện toast), MembersTab (xóa thành viên theo `id` thay vì username), Layout (logout async gọi API trước), ToastContext (showToast nhận đúng cả dạng object {type, message} — trước đây toast bị hiện sai label).
- Demo accounts thật trong DB: `demo_teacher` / `demo123`, `demo_student` / `demo123`.
- Build: `npm run build` PASS 2 lần (170 modules, dist/index.html + assets, không lỗi, không thêm dependency).
- Server: KHÔNG start/restart gì (8080 và 5173 đang chạy của người dùng).
- Browser acceptance (đăng ký → F5 giữ phiên → tạo lớp → join → rời lớp): **Chưa chạy — chờ người duyệt trên trình duyệt** (TC-AU-03-01/02 bản đầy đủ cũng chờ duyệt trình duyệt).

## DOC-01 — Upload tài liệu lớp — 2026-11-21 08:57 (UTC+07:00)

- `documentService.uploadDocument` gửi multipart qua shared Axios client, để interceptor gắn JWT và chuẩn hóa lỗi §10.2. Response API được adapt sang shape mà Documents UI sử dụng.
- `DocumentsTab` gửi form với trạng thái submitting/loading, giữ danh sách hiện tại nếu upload lỗi, thêm tài liệu mới sau 201; hiển thị lỗi validation tiếng Anh từ `constants/strings.js`.
- Không thêm dependency, không thay service quiz/assignment/progress, không thêm icon ngoài `AssetImage` hiện có.
- `npm run build`: PASS (Vite 5.4.21, 170 modules).
- Browser acceptance `TC-FE-DOC-01-01..04` và `TC-FE-VIS-02-03..04`: **Chưa chạy — chờ người duyệt trình duyệt**.

## DOC-02 — Danh sách tài liệu từ API — 2026-11-21 09:05 (UTC+07:00)

- Documents tab tải danh sách qua `documentService.getDocuments(classId)` và shared Axios; không đọc DB mock cho danh sách.
- Bảng hiển thị Title, Description, file type, original filename, size và date posted; empty/loading states hiện có được giữ.
- `npm run build`: PASS (170 modules). Browser checks `TC-FE-DOC-01-02`, `TC-FE-DOC-01-04`, `TC-FE-VIS-02-03..04`: **Chưa chạy — chờ người duyệt trình duyệt**.

## DOC-03 — Download tài liệu riêng tư — 2026-11-21 09:10 (UTC+07:00)

- Nút file name và menu Download gọi `documentService.downloadDocument`, tải blob qua API có JWT; lỗi auth/quyền dùng shared Axios interceptor và toast.
- Tên tải lấy từ `originalFileName` metadata gốc; không mở đường dẫn public hay nội dung giả. Backend trả UTF-8 `filename*`.
- `npm run build`: PASS (170 modules). Browser `TC-FE-DOC-01-02`, `TC-FE-VIS-02-03`: **Chưa chạy — chờ người duyệt trình duyệt**.

## DOC-04 — Sửa metadata/thay file — 2026-11-21 09:14 (UTC+07:00)

- Form Edit gửi `PUT` multipart qua `documentService.updateDocument`; chọn file là tùy chọn. Lỗi backend map thành thông báo tiếng Anh, danh sách refresh chỉ sau phản hồi thành công.
- `npm run build`: PASS (170 modules). Browser `TC-FE-DOC-01-03`: **Chưa chạy — chờ người duyệt trình duyệt**.

## DOC-05 — Xóa và thu hồi tài liệu — 2026-11-21 09:18 (UTC+07:00)

- ConfirmModal hiện có được giữ; xác nhận gọi `documentService.deleteDocument`, chỉ refresh danh sách khi DELETE thành công; hủy modal không gửi request.
- `npm run build`: PASS (170 modules). Browser `TC-FE-DOC-01-02/04`, `TC-FE-VIS-02-03/04`: **Chưa chạy — chờ người duyệt trình duyệt**.

## DOC follow-up — 2026-11-21 10:02 (UTC+07:00)

- `AttachButton` xóa file cũ khỏi lựa chọn khi file mới sai định dạng hoặc vượt giới hạn; form Documents nhận lỗi tiếng Anh và chặn gửi cho tới khi người dùng chọn file hợp lệ. Hủy hộp thoại chọn file không xóa lỗi đang chờ xử lý.
- Lỗi tải danh sách và xóa tài liệu hiển thị chuỗi tiếng Anh từ `constants/strings.js`; không lộ thông báo backend.
- Test tiện ích lựa chọn file: PASS 3/3. `npm run build`: PASS.
- Browser acceptance `TC-FE-DOC-01-01..04`, `TC-FE-VIS-02-03..04`: **Chưa chạy — dừng sau backend test fail; không khởi động/restart server**.

<a id="doc-bug-upload-mime-2026-11-21"></a>

## DOC bug upload MIME — 2026-11-21 23:15 (UTC+07:00)

Tìm thấy trong browser acceptance TC-FE-DOC-01-01, do người duyệt chạy trên UI thật (nhánh `feature/docs`, backend 8080 + Vite 5173 đang chạy).

- **Triệu chứng:** Teacher chủ lớp (phucnguyen, lớp "Toán" id 446) upload lần lượt file PDF, TXT, DOCX qua UI — cả ba đều fail, modal hiện đỏ "Only PDF, DOCX, and TXT files are supported." (khớp nhánh catch map `fieldErrors.file` + status 400 → `fileTypeInvalid`).
- **Vết tích:** DB không có document nào trong lớp 446, thư mục `backend/uploads/` không có file mới từ các lần upload — request chết ở `FileValidator` (trước khi ghi file).
- **Chẩn đoán:** backend + proxy đều đúng — reviewer upload bằng curl cả 3 loại (PDF id 73, TXT id 74, DOCX id 75 vào lớp test 447, qua cả 8080 trực tiếp lẫn proxy 5173) đều 201/200 thành công. Curl gửi MIME `application/octet-stream` cho file .pdf → backend trả đúng 400 "Kiểu MIME 'application/octet-stream' không khớp với phần mở rộng .pdf". Kết luận: browser trên Windows máy người duyệt gửi MIME sai (`application/octet-stream`/rỗng) cho cả .pdf/.docx/.txt — do app chiếm file association trong registry mà không có mục "Content Type".
- **Sửa (frontend, `src/services/documentService.js`):** thêm `DOC_MIME_BY_EXT` + hàm `withDocMime(file)` — chuẩn hóa MIME theo extension (.pdf→application/pdf, .docx→vnd.openxmlformats..., .txt→text/plain) trước khi append vào FormData, áp cho cả `uploadDocument` và `updateDocument`. Extension đã được lọc client-side sẵn (AttachButton accept .pdf,.docx,.txt), backend giữ nguyên kiểm tra extension+MIME §5.3 — không giảm an toàn.
- **Verify sau sửa:** `npm run build` PASS, `npm run test:documents` 3/3 pass. **Retest trên browser: Chưa chạy — chờ người duyệt upload lại sau fix (Vite HMR tự nạp).**
- **Trạng thái:** fix CHƯA COMMIT — chờ retest của người duyệt xong rồi commit cùng.

### Kết luận bug upload MIME — 2026-11-21 23:40 (UTC+07:00)

- **Retest bởi người duyệt sau fix `withDocMime`: ĐẠT** — file PDF/TXT/DOCX ở các vị trí bình thường upload thành công qua UI. Fix MIME có hiệu lực.
- **Phát hiện thêm:** các file trên Desktop của người duyệt vẫn fail "y hệt" — hóa ra là **file 0 byte** (người duyệt tạo file mới nhưng chưa ghi nội dung). Backend từ chối **đúng luật Spec §5.3** ("Không cho phép tải lên file rỗng (0 byte)") — không phải bug backend.
- **Lỗ hổng UX đã sửa:** mọi lỗi `fieldErrors.file` 400 đều hiện chung một dòng "Only PDF, DOCX, and TXT files are supported." khiến file rỗng bị hiểu nhầm là sai định dạng. Fix: thêm check `candidate.size === 0` trong `resolveFileSelection` (`documentFileSelection.js`) → lỗi `fileEmpty` hiện **ngay lúc chọn file** với thông điệp riêng "File is empty. Please select a file with content." (`strings.js`). Unit test mới "empty selection is rejected": 4/4 pass. `npm run build` PASS.
- Trạng thái: cả 2 fix (MIME + empty file) CHƯA COMMIT — chờ người duyệt chạy nốt kịch bản acceptance còn lại.

### Bug menu 3 chấm bị cắt ở dòng cuối (e1.png, e2.png) — 2026-11-21 23:55 (UTC+07:00)

- **Triệu chứng (người duyệt, kèm ảnh e1.png/e2.png):** bấm menu 3 chấm ở các document cuối danh sách → menu bị cắt ngang, mất nút Delete (và các action cuối); Ctrl+'+' zoom to vẫn không hiện/bấm được.
- **Nguyên nhân:** menu `DocumentRowMenu` luôn mở xuống dưới (`top: calc(100% + 4px)`), trong khi container `.table-card` có `overflow: hidden` (app.css — dùng để bo góc bảng). Dòng cuối → menu tràn qua mép dưới table-card → bị cắt đúng phần cuối (Delete). Zoom chỉ làm menu dài hơn → cắt nặng hơn.
- **Sửa (`src/components/DocumentRowMenu.jsx`):** thêm `useLayoutEffect` đo không gian khi mở menu — so sánh đáy nút với đáy tổ tiên có khả năng cắt (`.table-card`/`.content-card`/`.page-panel`, fallback viewport) và chiều cao menu thật; không đủ chỗ dưới (spaceBelow < menuH + 8px) mà đủ chỗ trên → lật menu lên (`bottom: calc(100% + 4px)`). Dòng giữa vẫn mở xuống như cũ.
- **Verify:** `npm run build` PASS, `npm run test:documents` 4/4 pass. **Retest browser: Chưa chạy — chờ người duyệt** (F5 → bấm 3 chấm ở dòng cuối).
- Trạng thái: CHƯA COMMIT — gộp chung vào commit fix của phiên browser acceptance.

### Sprint 1 browser acceptance — khép lại 2026-11-22 (UTC+07:00)

- Người duyệt xác nhận (tự chạy trên UI thật, backend 8080 + Vite 5173): student join lớp bằng mã, tải tài liệu về, teacher thay file, xóa tài liệu, xóa lớp rỗng, F5 giữ phiên, menu 3 chấm dòng cuối sau fix — **toàn bộ đạt, không lỗi**.
- `TC-FE-DOC-01-01..04`, `TC-FE-VIS-02-03..04`: **PASS** (theo xác nhận người duyệt). `TC-AU-03-01/02` (F5 giữ phiên / hết hạn về login): **PASS** qua acceptance này.
- Kết luận: **SPRINT 1 HOÀN TẤT** — 19/19 case (SET, UI-01, STO-01, AU-01..06, CL-01..05, DOC-01..05) đạt cả automated lẫn browser acceptance. Việc còn lại của nhóm (con người): duyệt Spec.md FE-D-01..09 + AGENTS.md.
# AS-01 — phiên 2026-11-30

- Chưa sửa frontend: dừng tại `AS-01.02` do test integration không kết nối được PostgreSQL vì quyền socket bị từ chối.
- Teacher tạo và mở lại nháp trên browser: **Chưa chạy — chờ người duyệt trình duyệt**, sau khi các step backend đạt và AS-01.04 được triển khai.

## AS-01.04 — tạo và xem lại nháp — 2026-11-30 18:42 (UTC+07:00)

- Form Teacher gọi API thật qua `assignmentService`, chỉ bắt buộc title; file đề tùy chọn PDF/DOCX, lỗi và phản hồi bằng tiếng Anh. Nháp mở lại ở chế độ xem; sửa/giao thuộc phần tiếp theo.
- `npm run build`: **PASS**. Trình duyệt ứng dụng test riêng: **PASS** tạo/mở lại nháp chỉ có title và nháp có instructions/deadline; đã quan sát thông báo thành công và đúng dữ liệu sau khi mở lại. Chưa kiểm file đính kèm qua browser.
- Phần giao bài của `TC-AS-01-01`: **Chưa chạy — chờ AS-02**. Không đánh dấu toàn bộ test case PASS.

## AS-02 — phiên 2026-11-30, nghiệm thu đang mở

- Form Teacher cho phép sửa nháp và giao; Student thấy danh sách/chi tiết theo API, deadline GMT+7 và trạng thái của mình. Nộp bài thật để lại cho AS-03.
- `npm run build` PASS (cảnh báo bundle >500 kB). `TC-FE-AS-01-01` PASS trên browser: thiếu instructions báo lỗi, đủ thông tin giao thành Published. Student mở được bài không file, thấy title/instructions/deadline/status; phần này PASS.
- `TC-FE-VIS-03-01` phần chip file và `TC-FE-VIS-03-02` phần hiển thị/tải file đề: **Chưa chạy — chờ người duyệt trình duyệt**; thao tác chọn file bị gián đoạn. Phần nộp/thay file thuộc AS-03/04. Giữ AS-02 mở cho đến khi kiểm đủ.

## AS-02 — thử lại file đề, 2026-11-30 21:32 (UTC+07:00)

- Teacher thấy file chip đúng tên trên nháp và giao bài có file thành công; Student thấy tên file và nút tải trên chi tiết bài. Đã bấm tải nhưng chưa xác minh được file thực nhận; công cụ trình duyệt bị gián đoạn, và kiểm Chrome bị dừng do không xác định chắc chắn URL.
- Browser kiểm chứng file tải xuống: **Chưa chạy — chờ người duyệt trình duyệt**. Kết quả integration về bytes và quyền đã PASS ở phiên trước; AS-02 giữ mở.

## AS-02 — chuẩn bị người duyệt kiểm file, 2026-11-30 21:38 (UTC+07:00)

- Đã chuẩn bị bài `AS02 Download Verification` có PDF thử đọc được và mở trang Student của bài. Chờ người duyệt tải, mở file và xác nhận nội dung `AS-02 attachment check`. Browser test chưa PASS; AS-02 giữ mở.

## AS-02 — xác nhận file đề — 2026-11-30 22:06 (UTC+07:00)

- Người dùng xác nhận đã tải file bằng giao diện Student. File trong Downloads khớp SHA-256 và kích thước 597 byte với PDF thử gốc; kiểm tải file đề **PASS**. Form Teacher có file chip và giao thành công, Student xem đề: PASS trong phạm vi AS-02. Phần nộp/thay của `TC-FE-VIS-03-02` tiếp tục ở AS-03/04.
## AS-03.05 — Chờ nghiệm thu nộp file (2026-11-30 22:28 UTC+07:00)

- Nhánh `feature/docs`: `AssignmentsTab.jsx`, `assignmentService.js`, `constants/strings.js`, `docs/ui-index.md` nối chọn PDF/DOCX và nộp lần đầu qua API; hiển thị tên file, Submitted At GMT+7, điểm `—`, lỗi tiếng Anh.
- `npm run build` PASS; browser đã thấy bài thử, thông tin deadline/instructions, Not Submitted, Attach, giới hạn 10 MB và Submit Assignment. `TC-FE-AS-03-01` và phần nộp của `TC-FE-VIS-03-02`: **Chưa chạy — chờ người duyệt trình duyệt** vì chưa quan sát nộp PDF thành công và báo lỗi PNG. Phần thay file chờ AS-04, Missing chờ AS-05. Không đánh dấu PASS khi chưa kiểm đủ.

## AS-03.05 — Đã quan sát nộp PDF (2026-11-30 22:43 UTC+07:00)

- Trên browser đã quan sát PDF `as02-attachment-check.pdf`, trạng thái SUBMITTED và giờ nộp 22:42 GMT+7, vẫn còn sau tải lại. Chọn PNG chưa kiểm; `TC-FE-AS-03-01` chưa PASS. Phần thay file `TC-FE-VIS-03-02` chờ AS-04. Dừng tại AS-03.05 vì `git diff --check` phát hiện dòng trống cuối hai file evidence, chờ quyết định xử lý.

## AS-03.05 — Chờ chọn PNG (2026-11-30 22:48 UTC+07:00)

- Browser hiển thị PDF, SUBMITTED và giờ nộp sau tải lại. PNG của TC-FE-AS-03-01: Chưa chạy — chờ người duyệt trình duyệt. Đã sửa khoảng trắng evidence, diff check PASS trước khi ghi mục này.

## AS-03 — Browser nộp PDF và từ chối PNG (2026-11-30 23:08 UTC+07:00)

- `TC-FE-AS-03-01` PASS: nộp PDF thấy Submitted và giờ nộp; chọn PNG thấy lỗi `Supported formats: PDF, DOCX.` và PDF đã nộp vẫn còn. `TC-FE-VIS-03-02` phần nộp đạt; phần thay file chờ AS-04.

## AS-04.05 — Chờ nghiệm thu thay file (2026-11-30 23:19 UTC+07:00)

- Nhánh `feature/docs`; form đã nối hộp xác nhận và API, chỉ cập nhật file/giờ sau thành công; frontend build PASS. Browser thấy `as04-original.pdf`, giờ nộp 23:19 GMT+7 và nút Replace File. `TC-FE-AS-03-02` và phần thay của `TC-FE-VIS-03-02`: **Chưa chạy — chờ người duyệt trình duyệt**; cần chọn B, xác nhận và kiểm file/giờ mới.

## AS-04.05 — Browser thay thành công, chờ cảnh báo (2026-11-30 23:30 UTC+07:00)

- Đã trực tiếp thấy file `as04-replacement.pdf`, Submitted At 23:29 GMT+7 và ảnh người duyệt cho thấy thông báo thành công. Chưa thấy hộp cảnh báo trước khi xác nhận; `TC-FE-AS-03-02` và phần thay của `TC-FE-VIS-03-02` chưa chốt.

## AS-04 — Cảnh báo và thay file PASS (2026-11-30 23:35 UTC+07:00)

- Người duyệt cung cấp ảnh cảnh báo ghi đè trước xác nhận và ảnh thành công sau xác nhận; browser hiển thị file mới và Submitted At 23:34 GMT+7. `TC-FE-AS-03-02` PASS và phần thay của `TC-FE-VIS-03-02` PASS.

## AS-05 — Browser Missing, Processing và giờ client (2026-11-30 23:54 UTC+07:00)

- `TC-FE-AS-03-03` PASS: bài chưa nộp sau hạn hiện Missing, điểm — và không nút nộp. Browser quan sát lượt đúng hạn chờ lưu sau deadline hiện Processing, sau lưu tự đổi Submitted cùng file và Submitted At.
- `TC-AS-05-03`: giờ JavaScript của frontend thử riêng giả lập lùi về 2020; trang Assignment vẫn Missing, không nút nộp. Trang thử gọi service Assignment từ browser nhận `400 DEADLINE_EXCEEDED`; DB không tạo bài. Không thay đổi đồng hồ hệ điều hành; đây là kiểm thử giả lập giờ client. Frontend build PASS, UI index cập nhật.

## AS-06 — Chưa bắt đầu frontend (2026-12-01 09:15 UTC+07:00)

- Nhánh `feature/docs`; dừng ở AS-06.01 vì integration test lỗi giải mã phản hồi. AS-06.04 chưa thực hiện; `TC-FE-VIS-03-03` phần bảng và tải file **Chưa chạy — chờ AS-06.01 đạt và hoàn tất frontend**. Chưa có thay đổi UI trong phiên này.

## AS-06 — Browser danh sách và tải file (2026-12-01 09:42 UTC+07:00)

- Nhánh `feature/docs`; `AS-06.04`, `TC-FE-VIS-03-03` phần danh sách **PASS**: Teacher mở bảng trên browser, thấy Student A Submitted, `as06-current.pdf`, thời điểm `01/12/2026, 09:34 GMT+7`; Student B Not Submitted, No file và `—`. Đã đối chiếu bố cục bảng và file chip với mockup trong phạm vi xem bài.
- Bấm tải file A sau khi thay; file thực nhận 597 byte, SHA-256 `C41273B2075A2D792500AF5CC31D0A8E564BB1C6E300619DDEDC876B59A10887` khớp file mẫu. Hàng B không có nút tải. `npm run build` PASS.
- Toàn bộ `TC-FE-VIS-03-03` chưa PASS: nhập/lưu điểm và Feedback **Chưa chạy — chờ AS-07/08**, nằm ngoài AS-06. Browser dùng fixture riêng `learnclass_test` và server thử 18080/15173; đã dọn fixture và dừng server thử sau kiểm tra.

## AS-07 — Nghiệm thu chấm lần đầu (2026-12-01 14:52 UTC+07:00)

- Nhánh `feature/docs`; `AS-07.06` dùng API thật, chuỗi tiếng Anh, trạng thái server và `AssetImage`; `npm run build` **PASS** (cảnh báo chunk >500 kB). Đã đối chiếu bảng Teacher với mockup 06, giữ các cột trạng thái và Feedback theo đặc tả.
- `TC-FE-AS-02-01` **PASS:** bài chưa đến Deadline khóa ô điểm, Feedback và nút lưu, có lý do; học sinh chưa nộp cũng bị khóa kèm lý do.
- `TC-FE-AS-02-02` **PASS:** nhập 10.5 và 7.555 đều hiện lỗi tiếng Anh; sau tải file hiện hành, nhập 8.5 và Feedback `Clear explanation.` rồi lưu, bảng hiện `Graded`, 8.50 và đúng Feedback.
- Browser kiểm xung đột: Teacher đã tải file A, dữ liệu thử thay thành B cùng tên; thử chấm A hiện lý do file đã đổi, tải lại danh sách và khóa chấm đến khi tải lại file. Sau khi tải B, chấm thành công. `TC-FE-VIS-03-03` phần chấm lần đầu và khóa trước hạn **PASS**.
- `TC-FE-AS-03-04` **PASS:** đăng nhập Student, mở bài đã chấm thấy `Graded`, 8.50 và `Clear explanation.`. `TC-FE-AS-02-03` sửa điểm về 0 **Chưa chạy — chờ AS-08**. Dữ liệu thử riêng và server 18080/15174 đã dọn sau nghiệm thu.

## Rà AS-01 đến AS-07 — UI chưa chạy (2026-12-01 15:42 UTC+07:00)

- Nhánh `feature/docs`, một worker. Phiên rà chưa sửa frontend vì dừng ở mục 2 sau phép kiểm backend không đạt; các thay đổi UI từ các phiên trước được giữ nguyên.
- Kiểm trên browser thao tác gửi lại sau lỗi tạm thời và tải phiên bản file mới: **Chưa chạy — dừng tại mục 2 do phép kiểm không đạt**. `npm run build` cho phiên rà: **Chưa chạy**. Chi tiết lỗi và Next action: [Sprint 2](sprint-2.md#rà-assignment--dừng-tại-mục-2-2026-12-01-1542-utc0700).

## AS-08 — Browser sửa điểm và hồi quy (2026-12-05 14:10 UTC+07:00)

- Nhánh `feat/sprint3-as08-update-grade`. Browser dùng server thử backend 18080/frontend 15174 và ba fixture riêng trong `learnclass_test`; [nhật ký thao tác](test-logs/sprint-3-as-08/browser-acceptance.txt). Hai server và fixture đã dọn sau kiểm; không dùng server 8080/5173 của người dùng.
- `TC-FE-AS-02-03` **PASS:** Teacher thấy bài `Graded` điểm `8.00`/Feedback cũ, tải file hiện hành để mở form, sửa thành `0`/nhận xét mới và thấy `0.00`/Feedback mới ngay trên bảng; Student mở lại và tải lại trang vẫn thấy `Graded`, `0.00`/nhận xét mới.
- `TC-FE-AS-02-01/02` **PASS hồi quy sau sửa form:** trước Deadline score, Feedback và Save Grade bị khóa kèm lý do; qua Deadline form mở. `10.5` và `7.555` báo validation; `8.5` + Feedback được lưu thành `Graded`, `8.50` và nhận xét đúng. Bố cục bảng được rà sau chỉnh min-width: ô Feedback đọc và sửa được, bảng cuộn ngang ở khung hẹp.
- `AC-AS-08`/`NFR-08` **PASS:** Tiến độ Assignment sau sửa về 0 hiển thị `Graded`, `0.00`, Feedback mới, Average/Highest/Lowest `0.00`; Student cùng kết quả. Fixture điểm 8 độc lập cho Tiến độ và Student cùng `8.00`/`Eight points`, chỉ số đều `8.00`. Điểm `0` được tính vào thống kê, không hiển thị `—`.
- `npm run test:progress` **2/2 PASS**, `npm run build` **PASS** sau sửa bố cục; log ở [thư mục AS-08](test-logs/sprint-3-as-08/). Phần Quiz của tab Tiến độ tiếp tục theo `LP-01`.

## AS-09 — Browser sửa Assignment theo trạng thái (2026-12-05 17:07 UTC+07:00)

- Nhánh `feat/sprint3-as09-assignment-edit-locks`, browser ở backend 18080/frontend 15174 và DB `learnclass_test` riêng; [nhật ký thao tác](test-logs/sprint-3-as-09/browser-acceptance.txt), [fixture](test-logs/sprint-3-as-09/browser-fixture.txt).
- `TC-FE-AS-01-02` **PASS trong phạm vi AS-09:** với bài đã nộp chưa chấm, Instructions/file đề bị khóa kèm lý do; rút ngắn Deadline bị chặn, gia hạn sang 07/12/2026 được lưu và thấy trên danh sách.
- `TC-FE-AS-01-03` **PASS phần Deadline:** điểm `0` vẫn tính là đã chấm; Deadline bị khóa, Title vẫn sửa được. Phần xóa của case này thuộc `AS-10`, chưa kiểm.
- Bài 0 Submission sửa Title/Instructions và bỏ file đề thành công; DB xác nhận metadata file null, file vật lý cũ đã xóa. Form cũ mở trước khi Student nộp bị 409 khi sửa Instructions; sau đó form tải lại giá trị hiện hành, khóa trường và hiện lý do. Ảnh chụp form đã được rà trực quan, không thấy chữ bị cắt.
- Browser chọn file mới bị công cụ điều khiển gián đoạn trước khi chọn; không tính là PASS qua browser. Test tích hợp backend kiểm thay file và rollback 15/15 PASS. FE `test:progress` 2/2, `test:documents` 4/4, `test:quiz` 43/43 và `build` PASS; log trong [thư mục AS-09](test-logs/sprint-3-as-09/).
- Chốt 17:20: backend bản cuối **263/263 PASS** sau bổ sung kiểm 409 cho Instructions rỗng; fixture và file browser đã dọn, server thử và DB test đã dừng, DB sạch **0/0/0/0**. [Kết quả cuối](sprint-3.md#as-09--chốt-nghiệm-thu-2026-12-05-1720-utc0700).

## Rà AS-08/AS-09 — Giờ nộp Tiến độ (2026-12-05 17:37 UTC+07:00)

- Nhánh `review/as08-as09-edge-cases`: phát hiện `ProgressTab` hiển thị Submitted At theo múi giờ thiết bị và định dạng en-US, trái Spec §5.2. Đã dùng formatter GMT+7 chung với Quiz, cột ghi `Submitted At (GMT+7)`; giữ re-export của Quiz, không đổi dữ liệu API hay bố cục bảng.
- [Probe trước sửa](test-logs/sprint-3-as08-as09-review/timezone-probe.txt) tái hiện ba giờ khác nhau từ cùng timestamp; [probe sau sửa](test-logs/sprint-3-as08-as09-review/timezone-after.txt) và test mới cho UTC/Việt Nam/Los Angeles cùng **05/12/2026 17:00**, qua năm mới đúng. Progress **3/3**, documents **4/4**, quiz **43/43**, build **PASS**; [log](test-logs/sprint-3-as08-as09-review/). Không chạy lại browser ở lượt rà này; đây là bằng chứng Node/test/build, không phải browser acceptance mới.
- Backend sau sửa tham số AS-09 sai định dạng và các test cạnh tranh bổ sung **268/268 PASS**. [Chi tiết rà soát và hai lỗi đã sửa](sprint-3.md#rà-sâu-as-08-và-as-09--sửa-hai-lỗi-bổ-sung-2026-12-05-1737-utc0700).

## AS-10 — Xác nhận xóa và tải lại sau 409 (2026-12-05 20:12 UTC+07:00)

- Nhánh `feat/sprint3-as10-delete-assignment`, `AS-10.04`/`FE-AS-01.05`: thay mock bằng DELETE API thật, thêm nút Delete trên danh sách Teacher; ConfirmModal ghi đúng tên Assignment, Cancel giữ bài, nút đang xử lý bị khóa. Thành công, 409 hoặc 404 tải lại danh sách; lỗi hiển thị tiếng Anh. Không thêm dependency/icon; cập nhật ui-index.
- **Browser PASS:** Cancel bài Published rồi xác nhận xóa thành công; xóa Draft thành công. Với Submission chưa chấm và điểm `0`, xác nhận xóa bị chặn, modal đóng, danh sách giữ bài và có lý do `This assignment cannot be deleted because a student has submitted work.` Phần xóa của `TC-FE-AS-01-03` đã đạt, phần Deadline có bằng chứng AS-09.
- **Modal cũ PASS:** mở xác nhận trước Submission, tạo bài nộp qua API Student thật, rồi bấm Delete trong modal cũ; bị chặn, quan sát Loading rồi danh sách cập nhật và lý do. Ảnh modal/danh sách đã rà trực quan, chữ/nút không bị cắt. [Log thao tác](test-logs/sprint-3-as-10/browser-acceptance.txt), [đối chiếu DB/API/file](test-logs/sprint-3-as-10/browser-readback.txt).
- FE progress **3/3**, documents **4/4**, quiz **43/43**, build PASS sau sửa test poller chờ 80 ms ([log trước/sau](test-logs/sprint-3-as-10/)); backend **274/274 PASS**. Tab, fixture/file và server thử đã dọn; DB sạch **0/0/0/0**, PostgreSQL thử dừng. [Chốt case](sprint-3.md#as-10--chốt-nghiệm-thu-2026-12-05-2012-utc0700).

## QZ-11 — Editor, xóa và Student sau gia hạn (2026-12-06 00:31 UTC+07:00)

- Nhánh `feat/sprint3-qz11-quiz-edit-locks`, `QZ-11.05/.06` và `FE-QZ-01.04/.05`: editor tải metadata/câu hỏi hiện hành; khóa cấu trúc/xóa khi có Attempt và khóa Deadline đã qua hạn kèm lý do. Save Title/Description của bản khóa không gọi sửa câu hỏi. Nhập giờ GMT+7, giữ nguyên giây/phần lẻ nếu không đổi. DELETE thật, modal đúng tên Quiz, Cancel/Confirm và tải lại sau 409/404. Không thêm dependency/icon; [ui-index](../docs/ui-index.md) đã cập nhật.
- **Browser teacher PASS** `TC-FE-QZ-01-02/03`, `TC-QZ-11-01/02/03`: Title/Description lưu trên bản khóa; hạn rút ngắn bị 409 và form phục hồi hạn hiện hành; gia hạn hợp lệ lưu; bản đóng khóa hạn nhưng sửa Title được. Bản 0 Attempt sau hạn sửa Time Limit/câu hỏi, hủy xóa rồi xác nhận xóa được. Editor/modal mở trước Student Start đều nhận 409 khi lưu/xóa, giữ câu hỏi/Quiz và tải lại trạng thái khóa. Ảnh form lỗi/modal/danh sách đã rà, thông báo đọc được.
- **Browser student PASS** `QZ-11.06`: Student vào muộn chỉ thấy Quiz hết hạn 0 Attempt sau khi Teacher mở lại; Start nhận câu hỏi mới và đồng hồ theo hạn mới. Student A Continue cùng lượt với thời gian tăng theo hạn gia hạn; Student B giữ Submitted, điểm 10/10 và Review answers khóa tới hạn mới +5 giây. Ảnh take/result đã rà trực quan. [Nhật ký thao tác](test-logs/sprint-3-qz-11/browser-acceptance.txt) · [đối chiếu API](test-logs/sprint-3-qz-11/browser-readback.txt).
- FE `npm run test:progress` **3/3**, `test:documents` **4/4**, `test:quiz` **45/45**, `npm run build` PASS (còn cảnh báo kích thước chunk có sẵn). [Log](test-logs/sprint-3-qz-11/). Backend targeted .06 **23/23 PASS**, gate toàn backend đang chạy tại mốc này; kết quả cuối ghi ở [evidence Sprint 3](sprint-3.md). Tab, fixture, hai server thử và token state đã dọn; DB riêng sạch 7 bảng, cụm PostgreSQL và dữ liệu có sẵn được giữ nguyên.
- **Chốt 00:41:** full backend cuối **285/285 PASS**, 0 failures/errors/skipped; đã sửa fixture Result để các lượt test kế tiếp không lỗi FK. Case QZ-11 PASS; DB riêng sạch rồi đã xóa, DB/cụm có sẵn giữ nguyên. [Chốt nghiệm thu](sprint-3.md#qz-11--chốt-nghiệm-thu-2026-12-06-0041-utc0700).

## Rà phần đã làm Sprint 3 — Kiểm tra frontend (2026-12-06)

- Phạm vi AS-07/08/09/10 và QZ-11, nhánh `review/sprint3-completed-features`: đọc lại form sửa/chấm/xóa, service thật, formatter và adapter tiến độ. Xác nhận điểm 0 không bị coi là thiếu điểm, trường khóa có lý do, 409 tải lại dữ liệu và dùng GMT+7. Lỗi mới được tái hiện ở xử lý Deadline backend; không sửa frontend hay thêm component/dependency.
- Kiểm lại trong `frontend/` sau nạp env: `npm run test:progress` **3/3**, `npm run test:documents` **4/4**, `npm run test:quiz` **45/45**, `npm run build` **PASS** (cảnh báo chunk >500 kB có sẵn). [Log mới](test-logs/sprint-3-completed-review/). Đây là kiểm code/Node/build; không chạy lại browser ở lượt rà này, bằng chứng browser các case phía trên được giữ đúng là lịch sử.
- Phát hiện và test HTTP mới, các gate backend và trạng thái cuối được ghi ở [evidence Sprint 3](sprint-3.md#rà-toàn-bộ-phần-đã-làm-sprint-3--đang-thực-hiện-2026-12-06-0056-utc0700).
- **Chốt 01:16:** backend full bản cuối **292/292 PASS**, 0 failures/errors/skipped; lỗi 409 giả do Deadline đã sửa và toàn bộ test bổ sung đạt. Không thay đổi FE sau gate trên. [Kết luận cuối](sprint-3.md#rà-sprint-3--chốt-sau-sửa-2026-12-06-0116-utc0700).

## Khôi phục đăng ký/đăng nhập local (2026-12-06 09:28 UTC+07:00)

- Tiếp tục yêu cầu tạo tài khoản mới rồi đăng nhập sau gián đoạn usage. Nguyên nhân 500 là backend đi vào PostgreSQL native IPv4 port5433 không có DB `learnclass`, trong khi DB và tài khoản hiện có nằm ở Docker cùng cổng. Xác minh DB trước, khởi động lại đúng backend với `jdbc:postgresql://[::1]:5433/learnclass`; giữ cả hai PostgreSQL, không sửa/xóa schema hay dữ liệu cũ.
- Browser tab cũ bị treo; mở tab mới trong cùng trình duyệt. **PASS toàn luồng kiểm lại:** đăng ký mới → Sign in; đăng nhập → My Classes; Profile đúng username/Student; Reload giữ phiên; Sign out → Sign in; đăng nhập lại cùng thông tin → My Classes. Đã xem ảnh màn cuối, không có lỗi hệ thống. Giữ tab đăng nhập thành công cho người dùng.
- Đối chiếu DB: `lc_trial_mxaqxfq4` / LearnClass Trial / STUDENT, 0 lớp; đúng 1 tài khoản thử, tài khoản cũ còn nguyên. [Nhật ký, endpoint, PID, lệnh và kết quả](test-logs/local-auth-recovery-2026-12-06/checks.txt). Mật khẩu mới chỉ bàn giao trong chat, không ghi vào Git/evidence. Không sửa code nên không lặp full 292 backend/52 frontend; bằng chứng mới ở đây là browser và DB của đúng luồng local.

## LP-01.04 — Đã nối API, chờ nghiệm thu browser (2026-12-06 10:43 UTC+07:00)

- `ProgressTab`/`progressService` chuyển Quiz từ mock sang API progress theo class/id; Assignment giữ API hiện hành. Selector chỉ Published, trạng thái server, điểm 0 khác null; polling5s không chồng request, đổi bài/lớp hủy kết quả cũ, thông báo lỗi tiếng Anh/Retry và Empty State. Adapter/test mới ở `services/quizProgress.js`/`test/quizProgress.test.js`, không thêm dependency/icon; ui-index đã cập nhật.
- Node progress **6/6**, documents **4/4**, quiz **45/45**, build cuối **PASS** (cảnh báo chunk >500kB có sẵn). [Log](test-logs/sprint-3-lp-01/). Backend .01/.02/.03 PASS **1/1 → 2/2 → 13/13**. Đây là bằng chứng tự động, không phải nghiệm thu trình duyệt.
- Browser **CHƯA CHẠY**: công cụ in-app không khả dụng; native Chrome fallback bị Computer Use dừng vì không xác minh URL đủ chắc chắn. Không có ảnh/trạng thái UI để đánh dấu PASS; dừng tại LP-01.04 theo AGENTS. [Lý do](test-logs/sprint-3-lp-01/browser-unavailable.txt). Môi trường riêng15176/18112 và fixture được giữ theo CURRENT để nghiệm thu khi công cụ được khôi phục; chưa chạy full bản LP-01 hay sang LP-02.

## LP-01.04 — Thử lại công cụ Chrome (2026-12-06 10:52 UTC+07:00)

- Thử mở Chrome từ công cụ, mở panel chat, kiểm inventory và reset phiên công cụ: vẫn báo browser unavailable, không có browser handle. Chưa quan sát được UI và không đánh dấu TC-LP-01-01/TC-FE-PRG-01-03 PASS. Frontend15176 HTTP200/backend18112 đúng endpoint không token HTTP401; đây chỉ là kiểm server còn đáp ứng.
- Cần kết nối Browser/@Chrome trong chat trước nghiệm thu. Giữ môi trường riêng và fixture; kiểm lại Deadline/Attempt trước quan sát vì thời gian đã trôi qua. [Nhật ký lần thử lại](test-logs/sprint-3-lp-01/browser-retry-2026-12-06.txt); trạng thái và đúng một việc tiếp theo ở CURRENT.

## LP-01.04 — Nghiệm thu Chrome PASS (2026-12-06 15:27 UTC+07:00)

- Quan sát trực tiếp lúc10:58–11:02 bằng native Chrome qua cua_repl, đăng nhập Teacher → lớp → Progress. TC-LP-01-01 PASS với ba mốc trước hạn/chờ tự thu/Submitted, điểm0 giữ nguyên và điểm10 từ autosave. Selector Published/đổi Quiz, loại học sinh vào muộn, hồi quy Assignment0/feedback, lớp trống/không có bài, thông báo lỗi và Retry đều PASS. Screenshot bảng đã kiểm chữ/cột đọc được qua cuộn, thời gian GMT+7. [Nhật ký chi tiết](test-logs/sprint-3-lp-01/browser-acceptance.txt).
- Đã đăng xuất và đóng tab thử riêng. Browser Use trong chat vẫn unavailable, native Chrome đọc/điều khiển được sau retry. Chờ full backend để chốt case LP-01.

- **Chốt LP-01 15:40:** full backend **297/297 PASS**, FE progress6/documents4/quiz45 và build PASS, package cuối PASS. Môi trường fixture đã dọn, app5173 đã nạp backend mới và kiểm Teacher login/route LP-01 qua proxy thành công. [Kết quả cuối và log](sprint-3.md#lp-01--chốt-nghiệm-thu-2026-12-06-1540-utc0700).

## Khôi phục Browser Use trong chat — PASS (2026-12-06 15:57 UTC+07:00)

- Sau khi người dùng thoát/mở lại ứng dụng, `cua.getTab` đọc được tab5173/login ngay trong in-app browser. Bấm Sign up và quan sát form Register, Back về Sign in thành công. Giữ trang đăng nhập cho người dùng. [Lệnh kiểm, kết quả và chẩn đoán trước/sau](test-logs/browser-connection-recovery-2026-12-06.txt).
- Browser trong chat đã hoạt động. Nguyên nhân nội bộ của lỗi kết nối trước đó chưa được xác minh. Nghiệm thu LP-01 bằng native Chrome đã PASS ở các mục phía trên, code không đổi trong lượt khôi phục này.

## Rà AS-08 đến LP-01 — Hai lỗi frontend (2026-12-06 16:40 UTC+07:00)

- Nhánh `review/as08-lp01-fullstack-audit`, backend/frontend/database thử riêng18114/15177/`learnclass_auditui_20261206`, proxy18113 trì hoãn GET Submissions6000ms. Browser Use trong chat hoạt động, dùng tab2, giữ nguyên tab local5173 của người dùng.
- **AS-08:** trước sửa bảng luôn Loading qua nhiều HTTP200 vì poll5s loại mọi response6s. Sau sửa poll chờ request hiện tại, bảng hiện dữ liệu; tải fixture PDF thật124byte rồi grade0→8→0 và feedback mới PASS. Student View Details và Teacher Progress cùng hiện0.00/10, đúng feedback, thẻ thống kê dùng điểm hiện hành; Late Student bị loại khỏi diện cần hoàn thành của bài đã đóng. Đã xem ảnh bảng/thẻ, chữ/cột đọc được.
- **AS-09:** trước sửa chọn A chậm rồi B nhanh: form B bị response A thay thành A/khóa Instructions. Sau request guard: B giữ title mới gõ sau response A; Create giữ nội dung chưa lưu khi A trả về. Bài đã chấm0 cho sửa/lưu Title, khóa Instructions/Deadline/Attachment đúng. Student nộp vào B khi Teacher đang mở form: sửa Instructions trả409, form phục hồi nội dung gốc, khóa trường và hiện lý do tiếng Anh; đã quan sát ảnh/DOM, đối chiếu DB đúng. Cancel/Back vô hiệu hóa response cũ. Không thêm dependency/icon.
- FE cuối sau cả hai sửa: progress6/documents4/quiz45 (**55/55**) và build PASS; [log `frontend-*-final.txt`](test-logs/as08-lp01-fullstack-audit/). Full backend299/299/package PASS. [Nhật ký thao tác trước/sau](test-logs/as08-lp01-fullstack-audit/verification-notes.txt) · [DB readback](test-logs/as08-lp01-fullstack-audit/browser-readback.txt) · [chốt full stack](sprint-3.md#rà-as-08-đến-lp-01--backend-database-và-frontend-2026-12-06-1640-utc0700).
- Đây là browser kiểm hai lỗi mới cùng hồi quy điểm/khóa/409; không chạy lại toàn bộ browser AS-10/QZ-11/LP-01 ở lượt này. Một navigation timeout lúc Vite làm nóng và một wait toast đã hết thời gian hiển thị được xử lý bằng quan sát DOM/ảnh/readback, không coi là bằng chứng PASS trước khi thấy trạng thái thật. Đã Sign out và đóng tab thử, dọn fixture/file/server/DB riêng. Local5173 đã nạp bản sửa và smoke API PASS; `main` giữ nguyên.

## STAB-02.03 — Register trùng username (2026-12-08)

- RegisterPage ánh xạ lỗi trùng username sang chuỗi tiếng Anh có sẵn, gắn tại Username. Browser thật trong chat kiểm username thường/hoa-thường, giữ form và validation trống/password mismatch; không thêm User. [Báo cáo/ảnh trước–sau](stabilization/STAB-02/STAB-02.03/run-01/report.md), [Word đã kiểm 4/4 trang bằng render nền](stabilization/STAB-02/STAB-02.03/run-01/report.docx), [actual/hash/giới hạn](stabilization/STAB-02/STAB-02.03/run-01/document-validation.json).
- GATE-STAB-02-03 Đạt; task3/4GATE, còn hồi quy02.04. Auth9/9,API4/4 trước/sau và build Đạt; backend không đổi/full suiteBE chưa chạy lại. Không mở Word hoặc điều khiển desktop để xử lý báo cáo, theo yêu cầu người dùng.

## STAB-02.04 — Hồi quy xác thực và chốt task (2026-12-08)

- Browser trong chat 14/14 biến thể Đạt: AUTH-01..05, Teacher/Student login/logout/login/Profile, Teacher F5, 401/403 và cache/Sign out. Không sửa thêm UI; source/bundle trùng step03. [Actual và ảnh trước–sau](stabilization/STAB-02/STAB-02.04/run-01/report.md), [Word 4 trang đã kiểm bằng nền](stabilization/STAB-02/STAB-02.04/run-01/report.docx), [kiểm hash/trang](stabilization/STAB-02/STAB-02.04/run-01/document-validation.json).
- STAB-02 hoàn tất 4/4 GATE; AC-STAB-01/02 Đạt. API 12/12, frontend 64/64 gồm 9 auth, build Đạt; backend không đổi/full suite BE không chạy lại. Profile chỉ xem/reload, không đổi password/dữ liệu. Không mở Word/desktop; giữ tab Login và DB 4 User/1 Class/0 Attempt. Tiếp theo STAB-03.01; shell điều hướng còn ở STAB-07.

## STAB-03.01 — Tên file và nút tải (2026-12-08)

- Đã sửa B13: tên file dài xuống dòng trong cột File, không đè các cột chấm bài. Ba kích thước và sáu lượt tải chuột/Enter đều đạt; Progress6/6 và build Đạt. [Actual và ảnh trước–sau](stabilization/STAB-03/STAB-03.01/run-01/report.md), [Word đã kiểm3trang bằng nền](stabilization/STAB-03/STAB-03.01/run-01/report.docx).
- GATE-STAB-03-01 Đạt; task1/4GATE. Không chạy full backend suite vì không sửa backend/service; điểm/quyền/pending/stale và hồi quy đầy đủ còn kiểm ởSTAB-03.02..04. Không thêm test chỉ so inline CSS; dùng geometry thật, browser/bytes và test hiện có. Không nhận kết quả STAB-02 thành test mới cho bước này. Không mở Word/desktop; giữ dữ liệu/server.

## STAB-03.02 — Khóa chấm và điểm 0→8 (2026-12-08)

- Khóa trước hạn, yêu cầu tải file trước chấm và điểm0→8 đều Đạt. Teacher/Student/Progress hiển thị cùng điểm/feedback; ba điểm sai400, Teacher ngoài quyền403. Không sửa thêm source ở bước này. [Actual và ảnh trước–sau](stabilization/STAB-03/STAB-03.02/run-01/report.md), [Word đã kiểm3trang bằng nền](stabilization/STAB-03/STAB-03.02/run-01/report.docx).
- GATE-STAB-03-02 Đạt; task2/4GATE. Không sửa backend/service hoặc logic chấm; không chạy full backend suite. Source/bundle không đổi trong bước02 nên dùng lại log Progress/build bước01 theo hash. Pending/stale/thiếu file và hồi quy toàn bộ còn ởSTAB-03.03..04. Fixture đầu lỗi harness giữ riêng chưa chấm; không dùng để vượt kiểm trước hạn. Không mở Word/desktop; giữ dữ liệu/server.

## STAB-03.03 — Pending, stale và thiếu file (2026-12-08)

- Pending/stale chặn chấm đúng; form và thông báo đọc được. Tải lại đúngV2; validation, thiếu bài và thiếu file tham chiếu đều Đạt. File/row fixture đã khôi phục, khóa test tạm đã đóng; không sửa thêm source. [Actual và ảnh trước–sau](stabilization/STAB-03/STAB-03.03/run-01/report.md), [Word đã kiểm4trang bằng nền](stabilization/STAB-03/STAB-03.03/run-01/report.docx).
- GATE-STAB-03-03 Đạt; task3/4GATE. Không sửa backend/service/source ở bước03; Progress6/6 và build bước01 vẫn khớp hash, chưa chạy lại trong bước này. Probe sau hạn ban đầu được gọi khi đồng hồ chưa qua hạn nên guard chưa chạy nghiệm thu; đã chờ hạn thật và lưu pending-api-after.json Đạt. Thiếu file được dựng bằng pointer test tạm, không xóa file vật lý. Hồi quy toàn task còn ởSTAB-03.04. Không mở Word/desktop; giữ dữ liệu/server.

## STAB-03.04 — Hồi quy và chốt màn chấm (2026-12-08)

- Hồi quy Đạt: frontend64/64, Progress6/6, build và API12/12; browser chấm8.5→0→8, Student/Progress và layout3cỡ đúng. Source/bundle giữ nguyên sau bước01, đủ UI-07..09; dữ liệu thử riêng của người dùng đã được xác nhận và giữ nguyên. [Actual và ảnh trước–sau](stabilization/STAB-03/STAB-03.04/run-01/report.md), [Word đã kiểm3trang bằng nền](stabilization/STAB-03/STAB-03.04/run-01/report.docx).
- GATE-STAB-03-04 Đạt; task4/4GATE. Không sửa backend/service, không chạy lại full backend suite. Reuse kết quả bước02/03 dựa hash, không nhận là lượt chạy mới. Fingerprint toàn bộ nonfixture ban đầu không khớp do dữ liệu mới và phiên ngoài fixture; đã giữ chặn đến khi người dùng xác nhận, không rollback hoặc sửa dữ liệu đó. Các capture sai kích thước được lưu và không dùng chứng nhận1920. Báo cáo không đồng nghĩa hoàn tất toàn đợt STAB. Không mở Word/desktop; giữ dữ liệu/server.

## STAB-04.01 — Create Class, 08/12/2026

- Đủ Class Name/Description/Create Class và accessible name; Tab đúng thứ tự, validation trống, Enter tạo một lớp thật và F5 Đạt. Chỉ đổi ba tham chiếu chuỗi tại ClassListPage. [Report và ảnh trước–sau](stabilization/STAB-04/STAB-04.01/run-01/report.md), [Word3/3trang đã kiểm nền](stabilization/STAB-04/STAB-04.01/run-01/report.docx).
- GATE-STAB-04-01 Đạt; task1/4GATE, AC-STAB-03 Đạt. API/DB8/8,FE64/64 và build Đạt. Không sửa backend/service hoặc dùng desktop. QA localhost riêng, giữ phiên127.0.0.1 và dữ liệu người dùng.

## STAB-04.02 — Upload/Edit Document, 08/12/2026

- Hai modal đủ heading, Title/Description và accessible name; keyboard đúng. Upload PDF qua form thật, sửa metadata không thay file, F5 và bytes1428 giữ nguyên. API/browser17/17,Documents4/4,build Đạt. [Report/ảnh](stabilization/STAB-04/STAB-04.02/run-01/report.md), [Word4trang đã kiểm nền](stabilization/STAB-04/STAB-04.02/run-01/report.docx).
- GATE-STAB-04-02/AC-STAB-04 Đạt, task2/4GATE. Không sửa service/backend/AttachButton; chưa nghiệm thu Actions (STAB-05). QA localhost riêng và dữ liệu người dùng giữ nguyên.

## STAB-04.03/run-01 — Nhãn Deadline, chưa nghiệm thu

- New có nhãn ngày/giờ và helperGMT+7, keyboard và build Đạt; Save Draft bài8 ngoài dự kiến lưuNULL. Chưa xác định nguyên nhân, chưa chạy Edit/round-trip hoặc04.04. [Report](stabilization/STAB-04/STAB-04.03/run-01/report.md), [Word3trang đã kiểm bằng nền](stabilization/STAB-04/STAB-04.03/run-01/report.docx). Không chốt AC-STAB-12; giữ task2/4. Người dùng yêu cầu tiếp tục: mở run-02 để xác minh, không ghi đè run-01.

## STAB-04.03/run-02 — Nhãn ngày/giờ và GMT+7 Đạt, 08/12/2026

- New/Edit có nhãn và aria-describedby rõ; keyboard đúng. New lưuUTC đúng, Edit trường khác/F5 giữ microsecond của Deadline. Đối chiếu19/19 và build Đạt; log tạm đã gỡ, service/backend không đổi. [Report/ảnh](stabilization/STAB-04/STAB-04.03/run-02/report.md), [Word3/3trang kiểm nền](stabilization/STAB-04/STAB-04.03/run-02/report.docx).
- GATE-STAB-04-03/AC-STAB-12 Đạt, task3/4. Run-01 giữ chưa đạt, nguyên nhân fill-only của công cụ đã chứng minh bằng state/FormData. Chưa chốt toàn task trước hồi quy04.04.

## STAB-04.04 — Hồi quy và chốt nhãn form, 08/12/2026

- GATE-STAB-04-04 và toàn STAB-04 Đạt4/4GATE; AC-STAB-03/04/12 Đạt. Browser15/15,API/dữ liệu27/27,frontend64/64(gồm4Documents),build Đạt. Create/validation, Upload/Edit/empty/Student/file/quyền và Deadline đều đúng. [Hồ sơ4bước](stabilization/STAB-04/README.md), [report/ảnh cuối](stabilization/STAB-04/STAB-04.04/run-01/report.md), [Word4trang đã kiểm nền](stabilization/STAB-04/STAB-04.04/run-01/report.docx).
- Source/bundle giữ nguyên trong hồi quy, backend/service không đổi. Run-01 bước03 giữ chưa đạt; run-02 sau sửa cách nhập công cụ Đạt. Năm Word17/17trang được xem bằng nền, không điều khiển desktop. QAlocalhost logout/đóng tab/reset viewport; giữ dịch vụ và dữ liệu/phiên người dùng. Tiếp theo STAB-05.01, chưa triển khai.

## STAB-05.01/run-01 — Menu Document, 08/12/2026, chưa nghiệm thu

- Sửa menu bị bảng cắt bằng portal/body và fixed theo viewport; hiển thị6/6 cấu hình tại768/1105/1920 Đạt, cùng TeacherA/fixture/vị trí nút trước–sau. Documents9/9,frontend69/69 gồm9Documents,build Đạt. [Report/12ảnh](stabilization/STAB-05/STAB-05.01/run-01/report.md), [Word xử lý nền](stabilization/STAB-05/STAB-05.01/run-01/report.docx).
- Chuột8/24 Đạt ở bảng1/2 dòng; Preview metadata/Edit/Confirm rồi Cancel,hai Download đúng hash.16 thao tác còn thiếu và scroll chưa chạy do công cụ Download ngắt3 lần trênmany-top. Giữ GATE05-01 chưa Đạt/task0/4, chưa qua05.02; không kết luận lỗi sản phẩm. Chờ quyết định theo quy tắc, không tự đổi tập kiểm hoặc dùng API thay browser. Giữ QA localhost và phiên/dữ liệu127.0.0.1 người dùng; không mở Word/desktop.

## STAB-05.01/run-02 — Vị trí/container menu Đạt, 09/12/2026

- [Report](stabilization/STAB-05/STAB-05.01/run-02/report.md),[Word8/8trang](stabilization/STAB-05/STAB-05.01/run-02/report.docx):24/24 thao tác,scroll4/4,layout6/6 ở768/1105/1920.16 thao tác bổ sung bằng browser và4 Download thật/hash đúng;8 thao tác/log test dùng lại có chứng minh source/build. Metadata giữ nguyên,không thêm quyền hay dependency.
- Task1/4GATE,AC05 chưa chốt trước05.02;run-01 giữ chưa nghiệm thu. Word nền không mạng/không desktop. Giữ dữ liệu/phiên người dùng;QA localhost/viewport reset,không stage/commit/push.

## STAB-05.02/run-01 — Keyboard/quyền đạt một phần, 09/12/2026

- Teacher/Student Tab/Enter mởmenu,Arrowvòng4/2mục vàEscape trảfocus Đạt;StudentkhôngEdit/Delete/Upload.TeacherEnterPreviewđúngmetadata.[Report](stabilization/STAB-05/STAB-05.02/run-01/report.md),[Word5/5trang](stabilization/STAB-05/STAB-05.02/run-01/report.docx).
- Raw9/10:Teacherempty assertionfalse vìAX saureloadcònLoading dùảnhngaysauđãEmpty,chưakếtluậnlỗiapp.StudentEnterPreview/Download/empty chưa chạy.GiữGATE05-02 chưaĐạt,task1/4,AC05chưachốt;chờquyếtđịnhchạylại cówait,không qua05.03.Khôngsửamã/source/build,khôngmởWord/desktop,khôngcommit/push.

## STAB-05.02/run-02 — Bàn phím/quyền/lớp trống Đạt, 09/12/2026

- UI-05/GATE05-02 Đạt13/13 gồm4 mới+9 đượcchứngminhcùngsource/build:StudentEnterPreview/Downloadđúngfilehash;Emptyhai vai trò sauwait/reload khôngmenu/options/loading. Teacher/StudentArrow/Escape/focus vàquyềnmenu đúng.[Report](stabilization/STAB-05/STAB-05.02/run-02/report.md),[Word5/5trang](stabilization/STAB-05/STAB-05.02/run-02/report.docx).
- Khôngsửa ứngdụng/source/build;run-01giữnguyên.Task2/4,AC05chờhồiquy05.04.Tiếp05.03tênlớpdài;giữdịchvụ vàphiên/dữliệu người dùng,khôngmởWord/desktop,khôngcommit/push.

## STAB-05.03 — Tên150ký tự hiểnthị đủ, 09/12/2026

- UI-06/GATE05-03 Đạt:12list+12Enter/detail,têncó/khôngkhoảngtrắng,Teacher/Student tại768/1105/1920. ClassListPage vàClassDetailPage dùngCSSriêng đểwrap tên,giữEnter/Code/action rõ;khôngsửaPageHeader/app.css/service chung.[Report](stabilization/STAB-05/STAB-05.03/run-01/report.md),[Word12/12trang/24ảnh](stabilization/STAB-05/STAB-05.03/run-01/report.docx).
- FE69/69(gồm9Documents),build,validation/names giữnguyên. Framechậm đượcgiữ riêng,ảnhsau xácnhận mới đủ18nhóm cùngbrowser. Task3/4,AC05/06chờ05.04;runtimecũphục hồi khôngresetdata,QAStudent4/viewportreset,khôngmởWord/desktop/commit/push.

<a id="stab05-step04-pending-20261209"></a>
## STAB-05.04 — Menu, keyboard và Document trên mã cuối, 09/12/2026 10:48 UTC+07:00

- Không sửa code. UI04 kiểm mới6/6layout ở768/1105/1920,bảng1/2/8doc,24/24lựa chọn vàscroll4/4. UI05 cảTeacher/Student Tab/Enter/Arrow/Escape/focus đúng,Student chỉDownload/Preview,Empty khôngmenu. UI06 dùng lại12list+12Enter/detail của05.03 trênsource/toànasset cùnghash. Documents9/9,FE69/69/build09/12 dùng lại cùng mã;không cộng tậpcon9thành78.
- UploadPDFQA1516byte tạo đúngDoc20/lớp9; .exe/11MB bị chặn,khôngthêmrecord. SửaTitle-only giữfile;Teacher/Studentdownload byte/hashkhớp. API/dữliệu10/10nhóm:multipartStudentPUT/DELETE403,Teacherngoàilớp403,6lớp/11filecũgiữnguyên. RequestQAđầu gửi saiContent-TypeJSON vàoendpointmultipart trả500INTERNAL_ERROR:đãgiữchẩnđoán,khôngtính500làPASSquyền/chưa sửabackend;requestđúngmultipartkiểm riêngđạt403.
- [Report](stabilization/STAB-05/STAB-05.04/run-01/report.md),[Word8trang/13ảnh](stabilization/STAB-05/STAB-05.04/run-01/report.docx),[kiểm8/8trang](stabilization/STAB-05/STAB-05.04/run-01/document-validation.json),[actual](stabilization/STAB-05/STAB-05.04/run-01/regression-summary.json),[bàn giao](stabilization/STAB-05/STAB-05.04/run-01/handoff-validation.json). Renderheadless containerkhôngmạng,khôngmởWord/desktop;cacheđổiversionnênđãcậpnhậtđúngrendererđónggói,mọitrangcuốiđãxem.
- **Chưa chốtGATE05-04/task:**TeacherDeletevĩnhviễnDoc20chưachạy,Confirmđangmởvàchờngườidùngxácnhận tại thao tác theo chính sáchbrowser. KhôngxóaDoccótrước/khôngnébằngAPI. Task3/4,tổng24/59,6/20AC,AC05/06chờ. Sauđồngý phải kiểm lại đúngDoc20/source/build,lậplượtbằngchứngtiếpvàxácminhrecord/file/dữliệu trướcchốt. Khôngsang06 đểnéđiềukiệnchờ.
- Runtimecuối15174/18080 trả200/401/proxy401,Docker5433healthy/DBUTF8;giữserver/file-store vàdữliệungườidùng. QA localhosttab2Teacher1/viewportreset/markHandoff;tab127.0.0.1ngườidùngkhôngthao tác. Khôngstage/commit/push.

<a id="stab05-complete-20261209"></a>
## STAB-05 hoàn tất4/4GATE, 09/12/2026 10:58 UTC+07:00

- Người dùng xác nhận “tôi cho phép” cho duy nhấtDoc20/lớp9. Run-02 giữ nguyênrun-01,kiểm đúngDTO/file/hash/source/assets rồi xóa quaUI;success/Empty vàreloadđúng. API Teacher/Studentdownload404;DBrecord20 vàđúngfileđích đượcxóa.6/6nhóm kiểm sauxóa đạt;fingerprintmọi bản ghi khác trong11bảng vàbyte/hash24file còn lại giữ nguyên.
- Hồi quy dùng lại trênsource/build khớp:menu24/24lựa chọn,6layout,4scroll,keyboard2vai trò;UI06có12list+12Enter/detail;upload/validation/sửaTitle/file/Empty/quyền/API10/10nhóm. Documents9/9,FE69/69(gồm9Documents),build09/12 làkết quả dùng lại,không nói đãchạy mới. Bổ sungđối chiếuhashDocumentsTab/strings/service từSTAB04 đểxác minh mãform/dữliệu giữ nguyên.
- [Report](stabilization/STAB-05/STAB-05.04/run-02/report.md),[Word4trang/3ảnh](stabilization/STAB-05/STAB-05.04/run-02/report.docx),[kiểm4/4trang](stabilization/STAB-05/STAB-05.04/run-02/document-validation.json),[DB/file6/6](stabilization/STAB-05/STAB-05.04/run-02/after.json),[bàn giao](stabilization/STAB-05/STAB-05.04/run-02/handoff-validation.json). Word xử lý containerheadlesskhôngmạng,mọitrang cuối đãxem,khôngmởWord/desktop.
- ChốtGATE05-04/task4/4 vàAC05/06; tổng25/59kiểm gồm tài liệu/setup,8/20AC sản phẩm. LỗiAPI500 khi request saiContent-Type làphát hiện thêm ởrun-01,chưa sửa backend;khôngtính500làPASSquyền. Preview chỉmodalmetadata,không chạyfullsuiteBE.
- Runtime15174/18080/5433 vàDBUTF8 giữ chạy,khôngrestart/reset/schema. QA localhosttab2đãđóng sauảnhreload,viewportđãreset;tab127.0.0.1củangườidùngkhôngđụng. Khôngstage/commit/push. NextactionSTAB-06.01đốichiếuAPI/metadataPublish/DTO/danh sáchtoàncục;hợpđồngchungcầnchốt trướccode phụthuộc.


## 2026-12-10T01:52:56.504362+07:00 — STAB-07.01

Bàn giao shell theo specSTAB§3; [report](stabilization/STAB-07/STAB-07.01/run-01/report.md) và Word đã kiểm12trang. Kết quả UI/log cùng reportstabilization; chưa nghiệm thu nội dung toàncục/Notifications.


## 2026-12-10T02:06:26.032158+07:00 — STAB-07.02

Bàn giao shell theo specSTAB§3; [report](stabilization/STAB-07/STAB-07.02/run-01/report.md) và Word đã kiểm12trang. Kết quả UI/log cùng reportstabilization; chưa nghiệm thu nội dung toàncục/Notifications.


## 2026-12-10T02:16:29.519507+07:00 — STAB-07.03 chưađạt

[ReportlỗiProfile](stabilization/STAB-07/STAB-07.03/run-01/report.md):AccountMenuđãviết,Studentmenu/keyboardĐạt;SaveProfilegiữtêncũnênchưachốt03. Wordđãxem6/6trang; chờquyếtđịnhsửaProfile.


## 2026-12-10T02:29:37.065146+07:00 — Profile07.03 đãsửa, GATEchờpassword

[Run-02](stabilization/STAB-07/STAB-07.03/run-02/report.md):42/42browserchoTeacher/Student,header/tênlưu/F5vàmenu/logoutĐạt;Word10trangđãxem. Passwordrotationcònchờuser,07.04chưachạy;khôngghiđèlượt01Khôngđạt.


## 2026-12-10T03:21:13.048895+07:00 — STAB-07 hoàn thành4/4 GATE

[07.03 cuối](stabilization/STAB-07/STAB-07.03/run-02/report.md) đã xác minh đổi mật khẩu và kiểm49/49 browser,17/17 API,9/9 Auth/build; Word13/13 trang đã gửi trước04. [07.04](stabilization/STAB-07/STAB-07.04/run-01/report.md) đạt120/120 browser,37/37 API/dữ liệu,69/69 frontend/build; [Word 14/14 trang](stabilization/STAB-07/STAB-07.04/run-01/report.docx) đã kiểm headless. Shell bốn mục, menu header, Profile/tên/F5, switch account, quyền/tab/lớp và cache hiện có Đạt. Không source change trong04; tên thử khôi phục, lớp5 giữ, QA logout/tab đóng/viewport reset; giữ tab/server/dữ liệu người dùng. Nội dung global/Notifications/Stream thuộc task sau, không chốt toàn NAV-01/04. Chưa08/commit/push.


## 2026-12-10T17:05:13.308442+07:00 — Kiểm lại UI STAB-08.03

[Run-02](stabilization/STAB-08/STAB-08.03/run-02/report.md):41 quan sát UI và22 phép đo request Đạt;16 unit/build, Word16/16 trang đã kiểm. Hai trang thật,0/2/7lớp, Retry đúng phần lỗi, filter/account race và403 thật Đạt; ảnh/AX mới, giữrun-01 và không đổi code. Chưa08.04/09.


## 2026-12-10T18:20:00.391551+07:00 — Hồi quy UI STAB-08.04

[Hồ sơ04](stabilization/STAB-08/STAB-08.04/run-01/report.md):301/301 browser,12layout/F5 và12error/Retry ở768/1105/1920 Teacher/Student;API61+29,frontend76/build Đạt. Sửa đúng một dòngCSS cho tên lớp dài trong thông báo lỗi theo user duyệt; giữảnh/lỗi trước. Word35/35trang đã kiểm và gửi. Quizanswerlock/Deadline,quyền,actualProcessing,grade0→8/Student/Progress/F5 Đạt. STAB08đủ4/4; chưa09/NAV01toànluồng/Notifications.


## 2026-12-11T20:01:15.043126+07:00 — Readiness STAB-09.01

[Hồ sơmetadata01](stabilization/STAB-09/STAB-09.01/run-01/report.md):đăng nhậpTeacher vàF5 sau restart09 giữ phiên/lớp;76/76frontend/build Đạt. Word7trang/ảnhlog trước–sau đã kiểm và gửi. Chưa sửa/nhậnnghiệmthu UIStream; việc đó thuộc09.02..04.

## STAB-09.02 — 2026-12-11T23:56:15.810659+07:00

Stream API thật và Document deep-link đúng quyền;73/73browser,36/36readback,88/88frontend/build. Word9/9trang đã kiểm/gửi; hồ sơ `evidence/stabilization/STAB-09/STAB-09.02/run-01/`. Giữ backend/schema08/09 và5file cũ;0Attempt/2Submission,điểmNULL/8. STAB09 2/4;03/04 chưa chạy; không commit/push.

### STAB-09.02 production audit — 2026-12-12T00:03:40.508098+07:00

run-02 Word4/4trang đã kiểm/gửi;5/5 kiểm,Teacher cold4/warm3 vàStudent cold4 đúng hợp đồng. Không đổi source/DB; giữ run-01 và đính chính diễn giải probe5GETdev. Hồ sơ `evidence/stabilization/STAB-09/STAB-09.02/run-02/`.09.03 tạm dừng trước fixture/code, nay tiếp tục.

## STAB-09.03 — 2026-12-12T00:15:32.364946+07:00

42/42browser,33/33readback,12/12Stream;Word9/9trang đã kiểm/gửi. LegacyCreated/tie/race/mấtquyền Đạt,source/build02không đổi. Hồ sơ `evidence/stabilization/STAB-09/STAB-09.03/run-01/`.Giữ dữ liệu người dùng/Database4 vàfixturecũ;03đạt,04chưa chạy,09chưa chốtAC.

## STAB-09 hoàn tất — 2026-12-12T11:33:42.331823+07:00

Bước09.04 Đạt73/73browser,36/36API/DB/file/source,9/9Publish targeted và88/88frontend/build;12viewlayout/24assertion nằm trong73. Word11/11trang đã kiểm/gửi,đủ5Word cho09.01..04 gồm02bổsungproduction. Hồ sơ `evidence/stabilization/STAB-09/README.md`;09đạt4/4,AC-STAB-11 Đạt,toànđợt41/59GATE và13/20AC.

Source03/04 giữ;currentbranchcodex/stab08-global/HEAD348f35d cùngdiff08/09. FixtureQA có1AttemptQuiz6 mới doStart/Submit chủđộng,2Submission giữNULL/8;titleDoc6đãkhôi phục,8file vàDatabase4/Doc5củauser giữ. Ghi nhận riêngprobeAX-spacing,giữraw;không đổiexpected sảnphẩm. QA logout,tabQA đóng,viewportreset,proxynormal;giữruntimeQA08/09 vàdữliệu. Testtay tại http://localhost:15196/;chưa10/commit/push vàkhông ghiuserđãduyệt tay.

---

### 2026-12-27 20:16 (UTC+07:00) — LP-02.04 (ProgressTab nối endpoint Assignment hợp nhất `GET /classes/{classId}/progress?type=assignment&id=...`)
- **Nhánh:** `feat/remaining` (nền `main` `1c5194f` + Wave 0; chưa commit/push/merge).
- **Đã làm:**
  - `frontend/src/services/progressService.js`: thay `readAssignment` + `listTeacherSubmissions` bằng `readAssignmentProgress` gọi `GET /classes/{classId}/progress?type=assignment&id={assignmentId}`.
  - `frontend/src/services/quizProgress.js`: định tuyến `itemType === 'assignment'` sang `readAssignmentProgress`, kiểm phạm vi `classId`/`id`/`type`, giữ nguyên luồng Quiz `LP-01`.
  - `frontend/src/services/assignmentProgress.js`: ánh xạ payload hợp nhất `{ item, serverTime, students }` với đủ 4 trạng thái + `PROCESSING`/`onTimeProcessing`, giữ điểm `0` khác `null`, bảo toàn `feedback`, `gradedAt`, `submittedAt`.
  - `frontend/src/components/class/ProgressTab.jsx`: hiển thị badge `Processing` kèm thông báo tiếng Anh `STRINGS.assignments.gradingProcessing` khi `onTimeProcessing`/`PROCESSING`, wrap cột Feedback (`overflowWrap: 'anywhere'`), giữ `GMT+7` và `0.00` khác `—`, không dùng icon library, 100% tiếng Anh.
  - `frontend/package.json`: bổ sung `"test:all": "node --test test/*.test.js"` (0 dependency mới).
  - `frontend/test/assignmentProgress.test.js` & `frontend/test/quizProgress.test.js`: kiểm mapping endpoint mới, `PROCESSING`, `0` vs `null`, sửa điểm `8 → 0`, giữ kiểm `GMT+7` ở 3 múi giờ `TZ` và hồi quy `LP-01`.
- **Phép kiểm và kết quả:**
  - `npm run test:progress`: **7/7 PASS** ([frontend-progress.txt](test-logs/sprint-3-lp-02/frontend-progress.txt)).
  - `npm run test:all`: **108/108 PASS** ([frontend-test-all.txt](test-logs/sprint-3-lp-02/frontend-test-all.txt)).
  - `npm run build`: **PASS** (`index-DyHBOTVX.js`, [frontend-build.txt](test-logs/sprint-3-lp-02/frontend-build.txt)).
  - Trình duyệt thật (`TC-LP-02-01` trên production build `http://127.0.0.1:15199`, `0` console error / `0` pageerror): Đạt đủ hồi quy Quiz `LP-01`, trước hạn (`Not Submitted` / `Submitted` GMT+7 / `Processing` thật + thông báo), chuyển `Processing → Submitted` sau commit, sau hạn (`Missing` / `Submitted` / `Graded`, loại học sinh vào sau hạn `+1µs`), sửa điểm `8.00 → 0.00` + Feedback phản ánh ngay và bền sau `F5`; kiểm bố cục `1280×900` (`1265.25px <= 1280px`) & `768×900` (`753px <= 768px`, bảng cuộn trong `.table-card`, 0 tràn ngang). Ảnh host-verified: [01-before-deadline-processing-1280.png](test-logs/sprint-3-lp-02/01-before-deadline-processing-1280.png), [02-after-deadline-regrade-zero-f5-1280.png](test-logs/sprint-3-lp-02/02-after-deadline-regrade-zero-f5-1280.png), [03-after-deadline-regrade-zero-768.png](test-logs/sprint-3-lp-02/03-after-deadline-regrade-zero-768.png). Log proxy: [proxy-requests.log](test-logs/sprint-3-lp-02/proxy-requests.log).
- **Chưa làm hoặc chưa chạy:** `LP-03` & `LP-04` (`stats` tính từ server), Wave 2/3 (`PB-01..06`) — ngoài phạm vi `LP-02`.
- **Điều kiện để tiếp tục / Next action:** Chờ Supervisor review `LP-02` (`GATE-LP-02-01`, `GATE-LP-02-02`, `AC-LP-02`) trước khi triển khai `LP-03`.
- **Bảng tra:** Đã cập nhật `ProgressTab.jsx`, `services/quizProgress.js`, `services/progressService.js`, `services/assignmentProgress.js` trong [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-27 20:37 (UTC+07:00) — LP-03 & LP-04 (ProgressTab đọc trực tiếp `stats` server — Hoàn tất Wave 1)
- **Nhánh:** `feat/remaining` (chưa commit/push/merge).
- **Đã làm:**
  - `frontend/src/services/assignmentProgress.js` & `frontend/src/services/quizProgress.js`: đọc trực tiếp `response.stats` (`eligible`, `completed`, `incomplete`, `submitted`, `graded`, `average`, `max`, `min`) từ backend làm nguồn sự thật duy nhất (loại bỏ hoàn toàn tính trung bình/max/min/completed bằng float JS ở client); bổ sung `formatStatScore` chuẩn `null → "—"` và số kể cả `0 → "0.00"`.
  - `frontend/src/components/class/ProgressTab.jsx`: dùng `EmptyState` (`slot="empty-progress"`) đồng nhất cho cả sub-tab rỗng (`No assignments/quizzes available in this class.`), giữ 6 thẻ thống kê + dòng `Graded: X / Submitted: Y` cho Assignment, 100% chữ tiếng Anh, không dùng icon library.
  - `frontend/test/assignmentProgress.test.js` & `frontend/test/quizProgress.test.js`: kiểm đọc trực tiếp `response.stats` (`3.34`, `4.00`, `0.00`, `"—"`, `TC-LP-03-02` trước/sau commit `PROCESSING`, ném lỗi nếu thiếu `response.stats`, giữ kiểm `GMT+7` ở 3 múi giờ `TZ`).
- **Phép kiểm và kết quả:**
  - `npm run test:progress`: **7/7 PASS** ([frontend-progress.txt](test-logs/sprint-3-lp-03-04/frontend-progress.txt)).
  - `npm run test:all`: **108/108 PASS** ([frontend-test-all.txt](test-logs/sprint-3-lp-03-04/frontend-test-all.txt)).
  - `npm run build`: **PASS** (`index-CNRYdY-E.js`, [frontend-build.txt](test-logs/sprint-3-lp-03-04/frontend-build.txt)).
  - Trình duyệt thật trên production build (`http://127.0.0.1:15200`, `0` console error / `0` pageerror, 100% tiếng Anh): Đạt `TC-LP-03-01` & `TC-LP-04-02` (Quiz `[0, 6.67]` → `3.34 / 6.67 / 0.00`, loại `In Progress` & vào muộn), `TC-LP-03-02` (`PROCESSING` chưa cộng `Completed 2`, sau commit tăng `Completed 3`), `TC-LP-04-01` & `TC-FE-PRG-01-02` (Assignment `[0, 8]` → `4.00 / 8.00 / 0.00`, sửa `8→10` cập nhật đồng thời bảng & 6 thẻ `5.00 / 10.00 / 0.00`, giữ sau `F5`), `TC-FE-PRG-01-01` (bài chưa có điểm hiện `—`), `TC-FE-PRG-01-03` (3 tình huống Empty State), bố cục `1280×900` & `768×900` (`753px <= 768px`, 0 tràn ngang). Ảnh host-verified: [01-asg-processing-not-counted-1280.png](test-logs/sprint-3-lp-03-04/01-asg-processing-not-counted-1280.png), [02-quiz-stats-334-1280.png](test-logs/sprint-3-lp-03-04/02-quiz-stats-334-1280.png), [03-asg-scored-regrade-500-1280.png](test-logs/sprint-3-lp-03-04/03-asg-scored-regrade-500-1280.png), [04-asg-scored-regrade-500-768.png](test-logs/sprint-3-lp-03-04/04-asg-scored-regrade-500-768.png).
- **Chưa làm hoặc chưa chạy:** Wave 2–3 (`PB-01..06`, gồm `ResultsPage.jsx`, `Layout.jsx`, `routes.jsx`) — ngoài phạm vi Wave 1.
- **Điều kiện để tiếp tục / Next action:** Chờ Supervisor review chốt Wave 1 (`5/5 GATE`, `AC-LP-02..04`) trước khi mở Wave 2 (`PB-01`).
- **Bảng tra:** Đã cập nhật `ProgressTab.jsx`, `services/quizProgress.js`, `services/progressService.js`, `services/assignmentProgress.js` trong [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-27 21:05 (UTC+07:00) — PB-01 (Sidebar 7 mục & Khôi phục B07 Documents, B09 Home, B10 Results)
- **Nhánh:** `feat/remaining` (nền HEAD `4e8e83d`; chưa commit/push/merge).
- **Đã làm:**
  - `PB-01.01`: cập nhật `frontend/src/components/Layout.jsx` (7 mục Sidebar theo đúng thứ tự `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`, dùng `AssetImage`, `aria-current="page"`, active `Classes` cho `/classes` & `/classes/:id/*`) và `frontend/src/routes.jsx` (mở lại `/home`, `/documents`, `/results` dưới `RequireAuth`, giữ `/classes` là trang mặc định sau đăng nhập).
  - `PB-01.02` (`B07`): thêm `frontend/src/services/overviewDocumentsData.js`, mở rộng `frontend/src/services/overviewService.js`, nối `frontend/src/pages/OverviewDocumentsPage.jsx` dùng 100% API thật (`GET /classes` → fan-out `<= 4` `/classes/{id}/documents`), lọc lớp `?classId=`, tải file JWT qua `documentService.downloadDocument`, deep-link `/classes/{id}/documents?documentId=...`, `GMT+7`, `AbortController` + guard phiên, phân biệt `Loading`/`Empty`/`Error + Retry`; viết `frontend/test/overviewDocumentsData.test.js`.
  - `PB-01.03` (`B09`): thêm `frontend/src/services/overviewHomeData.js` (tái dùng `projectStreamSource` & `sortStreamEvents` của `STAB-09`), mở rộng `overviewService.js`, nối `frontend/src/pages/HomePage.jsx` hiển thị Recent Activity (tối đa 15 theo `publishedAt ?? createdAt`, legacy `Created`, loại `DRAFT`) và Upcoming Deadlines (tối đa 6 `PUBLISHED` có `deadline > serverTime`, Student loại `SUBMITTED`/`GRADED`), giờ `GMT+7`, thẻ `<Link>` chuột & bàn phím; viết `frontend/test/overviewHomeData.test.js`.
  - `PB-01.04` (`B10`): thêm `frontend/src/services/overviewResultsData.js`, mở rộng `overviewService.js`, nối `frontend/src/pages/ResultsPage.jsx` (Student: Quiz `SUBMITTED` gồm `0.00` + `submitTime` từ `/attempts/{id}` & Assignment `ownSubmission` phân biệt `Awaiting grade` vs điểm gồm `0.00`; Teacher: gọi `GET /classes/{id}/progress?type=quiz|assignment&id=...` đọc trực tiếp `stats.completed`, `stats.eligible`, `stats.average` từ `LP-01..04`, cấm tính lại ở client); gỡ sạch mọi import `legacyOverviewService.js`/`legacyStreamService.js`/`mock/db.js` khỏi các trang sản phẩm; mở rộng `frontend/src/styles/globalResources.css` (0 mã hex, 100% token `var(--*)`); cập nhật `"test:overview"` trong `frontend/package.json` (0 dependency mới); viết `frontend/test/overviewResultsData.test.js`.
- **Phép kiểm và kết quả:**
  - `npm run test:overview`: **22/22 PASS** ([frontend-test-overview.log](test-logs/part-b-pb-01/frontend-test-overview.log)).
  - `npm run test:all`: **123/123 PASS** ([frontend-test-all.log](test-logs/part-b-pb-01/frontend-test-all.log)).
  - `npm run build`: **PASS** (`index-BUC_J_qP.js`, `index-DL7ZWyxE.css`, [frontend-build.log](test-logs/part-b-pb-01/frontend-build.log)).
  - Kiểm `grep` nguồn & bundle sản phẩm: `0` tham chiếu `legacyOverviewService`/`legacyStreamService`/`mock/db.js`.
  - Trình duyệt thật (`http://127.0.0.1:15201`, `TC-PB-01..05`, `0` console error / `0` pageerror, 100% tiếng Anh): Đạt trọn Guest guard `/home`/`/documents`/`/results` → `/login`, Sidebar 7 mục chuột & bàn phím, S1 & Teacher A `/documents` (tải file `200` `101 B`, lỗi 1 lớp `500` không giả Empty + `Retry` chỉ gọi lại 1 lớp lỗi, hủy race `AbortController` sau `286ms`), `/home` (Recent activity `Created`/`Published`/`Posted` + 0 Draft + Upcoming deadlines loại bài S1 đã nộp + `F5`), `/results` (S1 `0.00` khác `Awaiting grade` + `8.50` + `GMT+7`; Teacher khớp 1-1 `ProgressTab` `LP-01..04`), bố cục `1280×900` & `768×900` (`753px <= 768px`, 0 tràn ngang). Bằng chứng: [evidence/test-logs/part-b-pb-01/](test-logs/part-b-pb-01/).
- **Chưa làm hoặc chưa chạy:** `PB-02..06` (`G01..G13`, `V002`, `G08`, Notifications mở rộng, Mobile `390px`) — ngoài phạm vi `PB-01`.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt `PB-01` (`4/4 GATE`, 5 AC) trước khi mở `PB-02`.
- **Bảng tra:** Đã cập nhật `Layout.jsx` và bổ sung mục `PB-01` (8 dòng) vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-27 21:25 (UTC+07:00) — PB-02 (Gói UI/UX Polish không đổi Schema: G01, G03, G04, G05, G11-nhẹ, G12-nhẹ, G13)
- **Nhánh:** `feat/remaining` (nền HEAD `4993a97`; chưa commit/push/merge).
- **Đã làm:**
  - `PB-02.01` (`G01`, `G03`): `WelcomeNavbar.jsx`, `WelcomeFooter.jsx`, `Layout.jsx` — bấm logo trên Welcome (`/`) hoặc cùng route cuộn về `top: 0` tôn trọng `prefers-reduced-motion` (`auto`/`smooth`); giữ **Get started** → `/register` & **Sign in** → `/login`.
  - `PB-02.02` (`G04`, `G05`): thay chữ tiếng Việt trong `public/assets/auth/hero.svg` sang tiếng Anh; chuyển `RegisterPage.jsx` dùng chung `AuthSplitLayout` với `LoginPage.jsx`, bổ sung 2 nút Show/Hide độc lập (`aria-label`/`aria-pressed`, chuột & bàn phím, không mất giá trị nhập), ánh xạ 100% lỗi xác thực sang tiếng Anh, bảo toàn trọn `STAB-02`.
  - `PB-02.03` (`G11-nhẹ`): thêm `stripFileExtension` & `resolveDocumentTitleOnFileSelect` vào `documentFileSelection.js`, nối vào `DocumentsTab.jsx` (chỉ autofill khi trống/chưa sửa tay, không ghi đè tiêu đề đã sửa tay); thay `DocumentPreviewModal.jsx` thành metadata trung thực (`GMT+7`) + nút Download, gỡ hoàn toàn `getPreview`/`Sample Content` khỏi `documentService.js`/`strings.js`; viết `frontend/test/documentAutofill.test.js`.
  - `PB-02.04` (`G12-nhẹ`, `G13`): thêm `assignmentSavePublish.js` (`createSaveAndPublishCoordinator`, `resolveAssignmentDeadline` giữ UTC microsecond) & nút **Save & Publish** chống tạo trùng Draft / chặn double-submit vào `AssignmentsTab.jsx` (giữ khóa `AS-09`); thêm `quizPresets.js` (`15/30/45/60/90` phút, nhập tay `1..180`, khóa `QZ-11`, nhãn `GMT+7`) vào `QuizzesTab.jsx`; viết `frontend/test/assignmentSavePublish.test.js`, `frontend/test/quizPresets.test.js` và thêm script `"test:polish"` vào `frontend/package.json` (`0` dependency mới).
- **Phép kiểm và kết quả:**
  - `npm run test:polish`: **12/12 PASS** ([frontend-test-polish.log](test-logs/part-b-pb-02/frontend-test-polish.log)).
  - `npm run test:auth`: **9/9 PASS** ([frontend-test-auth.log](test-logs/part-b-pb-02/frontend-test-auth.log)).
  - `npm run test:all`: **135/135 PASS** ([frontend-test-all.log](test-logs/part-b-pb-02/frontend-test-all.log)).
  - `npm run build`: **PASS** (`index-BzWrwnh6.js`, `index-BFbk0Cpz.css`, [frontend-build.log](test-logs/part-b-pb-02/frontend-build.log)).
  - Trình duyệt thật (`http://127.0.0.1:15202`, `TC-PB-06..10` + `STAB-02`/`AS-09`/`QZ-11`, `0` console error / `0` pageerror, `1280×900` & `768×900` 0 tràn ngang) & DB readback ([db-readback.txt](test-logs/part-b-pb-02/db-readback.txt)) Đạt toàn bộ. Bằng chứng: [evidence/test-logs/part-b-pb-02/](test-logs/part-b-pb-02/).
- **Chưa làm hoặc chưa chạy:** Wave 3 (`PB-03..06`: migration `V002`, `G08` Hide lớp, Notifications mở rộng, `G07/G06/G11-thật/G02-390px`) — ngoài phạm vi `PB-02`.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt `PB-02` & khép Wave 2 (`8/8 GATE`) trước khi mở Wave 3 (`PB-03`).
- **Bảng tra:** Đã cập nhật `RegisterPage.jsx` và bổ sung mục `PB-02` (5 dòng) vào [docs/ui-index.md](../docs/ui-index.md).


---

### 2026-12-27 21:58 (UTC+07:00) — PB-04 (G08: Hide lớp cá nhân, danh sách lớp ẩn & bố cục Description)
- **Nhánh:** `feat/remaining` (nền HEAD `e472277` + 4 đính chính `CL-05` của Supervisor; chưa commit/push/merge).
- **Đã làm:**
  - `PB-04.02`: cập nhật `frontend/src/services/classService.js` (`getClasses({ includeHidden, signal })`, `hideClass`, `unhideClass`), tách pure-logic `frontend/src/services/classVisibility.js`, bổ sung chuỗi tiếng Anh `STRINGS.classes` trong `constants/strings.js`, cập nhật `ClassListPage.jsx` & `classNames.css` (bộ lọc **Active classes** / **Hidden classes**, nút **Hide** / **Unhide** thao tác chuột & bàn phím không lồng `<button>` trong `<a>`, hiển thị gọn `Description` 2 dòng kết hợp bảo toàn tên lớp 150 ký tự không khoảng trắng `STAB-05`, reset state + `AbortController` khi đổi tài khoản, phân biệt `Loading`/`Error+Retry`/`Empty`).
  - Viết `frontend/test/classVisibility.test.js` và thêm script `"test:classes": "node --test test/classVisibility.test.js"` vào `frontend/package.json` (`0` dependency mới).
- **Phép kiểm và kết quả:**
  - `npm run test:classes`: **4/4 PASS** ([frontend-test-classes.log](test-logs/part-b-pb-04/frontend-test-classes.log)).
  - `npm run test:all`: **139/139 PASS** ([frontend-test-all.log](test-logs/part-b-pb-04/frontend-test-all.log)).
  - `npm run build`: **PASS** (`index-BmrtVUcz.js`, `index-B416l9bg.css`, [frontend-build.log](test-logs/part-b-pb-04/frontend-build.log)).
  - Trình duyệt thật (`http://127.0.0.1:15204`, `TC-PB-12`, 100% tiếng Anh, `0` console error trong HUD): S1 Hide Lớp A bằng bàn phím (`Enter`), bền sau `F5` & đăng xuất/đăng nhập lại, truy cập trực tiếp `/classes/1/stream` vẫn `200`, S2 & Teacher A không bị ảnh hưởng (cách ly tài khoản sạch), Teacher A kiểm 150 ký tự + `Description` dài ở `1280×900` & `768×900` (0 tràn ngang, 0 chồng nút Code/Hide/Enter), Teacher A Hide lớp rỗng R rồi xóa lớp R (`CL-05` `DELETE /api/v1/classes/2 -> 200`), S1 Unhide Lớp A bền sau `F5`. Ảnh host-verified: [pb04-s1-1280-unhidden-host-verified.png](test-logs/part-b-pb-04/pb04-s1-1280-unhidden-host-verified.png), proxy log: [preview-proxy.log](test-logs/part-b-pb-04/preview-proxy.log).
- **Chưa làm hoặc chưa chạy:** `PB-05` (Notifications mở rộng) & `PB-06` (`G07/G06/G11/G02-390px`) — ngoài phạm vi `PB-04`.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt `PB-04` (`3/3 GATE`, `AC-PB-G08`) trước khi mở `PB-05`.
- **Bảng tra:** Đã cập nhật `ClassListPage.jsx`, `classService.js` và bổ sung mục `PB-04` vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-27 22:34 (UTC+07:00) — PB-05 (Notifications mở rộng: Sự kiện Teacher in-app & `Mark all as read`)
- **Nhánh:** `feat/remaining` (nền HEAD `d56b368` đã chốt `PB-04`; chưa commit/push/merge).
- **Đã làm:**
  - `PB-05.04`: cập nhật `frontend/src/services/notificationService.js` (thêm `markAllAsRead({ signal })` gọi `PATCH /notifications/read-all` không truyền body), `frontend/src/services/notificationData.js` (bổ sung `ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED`, `CLASS` target → `/classes/{id}/members`, `normalizeNotificationReadAllResponse`, `applyMarkAllReadResult` bảo toàn `readAt` cũ, `executeMarkAllReadFlow`, ánh xạ lỗi `markAll` 100% tiếng Anh), `frontend/src/pages/NotificationsPage.jsx` & `frontend/src/styles/notifications.css` (hiển thị unread pill + nút **Mark all as read** cho cả Student & Teacher, disable khi `unreadCount === 0` hoặc đang gọi API, chặn double-click, giữ nguyên trạng thái unread + alert lỗi tiếng Anh khi HTTP `500`, `AbortController` + guard phiên chống rò state khi đổi tài khoản, 0 mã hex, 0 icon library).
  - Xác nhận `frontend/src/components/class/AssignmentsTab.jsx` đã mở đúng `AssignmentSubmissionsView` khi Teacher truy cập `/classes/{id}/assignments?assignmentId={id}` cho Assignment `PUBLISHED` (không cần sửa thêm).
  - Mở rộng `frontend/test/notificationData.test.js` (+3 nhóm test kiểm 2 event Teacher mới, `CLASS → members`, masking `UNAVAILABLE`, `applyMarkAllReadResult`, `executeMarkAllReadFlow` khi `unreadCount=0` / `500` / stale / thành công, `0` chuỗi tiếng Việt).
- **Phép kiểm và kết quả:**
  - `npm run test:notifications`: **18/18 PASS** ([frontend-test-notifications.log](test-logs/part-b-pb-05/frontend-test-notifications.log)).
  - `npm run test:all`: **142/142 PASS** ([frontend-test-all.log](test-logs/part-b-pb-05/frontend-test-all.log)).
  - `npm run build`: **PASS** (`index-BJe1mZlF.js`, `index-lvqsOeM5.css`, [frontend-build.log](test-logs/part-b-pb-05/frontend-build.log)).
  - Trình duyệt thật (`http://127.0.0.1:15205`, `TC-PB-13` & `TC-PB-14`, 19/19 bước Đạt, `1280×900` & `768×900` 0 tràn ngang, 100% tiếng Anh, `0` console error / `0` pageerror JS): S1 bấm **Mark all as read** gặp `500` giả lập giữ nguyên `3 unread` + hiện alert tiếng Anh, bấm `Retry` thành công (`All caught up`, button `disabled`, bền sau `F5` & đăng xuất/đăng nhập lại); S2 vẫn giữ `2 unread` cách ly hoàn toàn; Teacher A thấy đủ 4 mục (`ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED` S2 & S1, và mục lớp đã xóa `Content unavailable`), bấm `Student Two` mở `/classes/1/members`, bấm `Lab 1 PB05` mở `/classes/1/assignments?assignmentId=1` (`Submissions: Lab 1 PB05` hiện `s2_v2.pdf`), bấm `Content unavailable` trả `404` hiện cảnh báo tiếng Anh & giữ `Read`, kích hoạt **Mark all as read** bằng bàn phím (`Enter`) chuyển `All caught up` + `disabled`, bền sau `F5`. Ảnh host-verified: [browser-pb05-teacher-final.png](test-logs/part-b-pb-05/browser-pb05-teacher-final.png), proxy log: [live-proxy.log](test-logs/part-b-pb-05/live-proxy.log).
- **Chưa làm hoặc chưa chạy:** `PB-06` (`G07/G06/G11/G02-390px`) — ngoài phạm vi `PB-05`.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt `PB-05` (`4/4 GATE`, `AC-PB-NOTI-01`, `AC-PB-NOTI-02`) trước khi mở `PB-06`.
- **Bảng tra:** Đã bổ sung mục `PB-05` (3 dòng) vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-28 01:56 (UTC+07:00) — PB-06 (G07 Trạng thái nâng cao, G06 Switch account & Profile, G11 Preview TXT/PDF & Multi-Upload, G02 Mobile 390×844)
- **Nhánh:** `feat/remaining` (nền HEAD `c33c75b` đã chốt `PB-05`; thuần Frontend, `0` sửa `backend/**`, `0` dependency/icon library mới, `ZERO_HEX_PASS`; chưa commit/push/merge).
- **Đã làm:**
  - `PB-06.01` (`G07`): tạo `frontend/src/services/globalStatusFilter.js` & `frontend/test/globalStatusFilter.test.js`, cập nhật `GlobalResourcesPage.jsx`, `overviewService.js`, `globalResources.css` và script `"test:overview"` — bộ lọc nhóm trạng thái theo `serverTime` UTC microsecond (0 `Date.now()`), Student (`All`/`Upcoming`/`Past due`/`Submitted / Returned`), Teacher (`All`/`Upcoming`/`Ready to grade` từ `LP-02..04` chỉ cho Assignment quá hạn concurrency `<= 4` + `AbortController`/`Draft`/`Past due`), kết hợp lọc lớp và đồng bộ URL `?classId=&status=` bền sau `F5`.
  - `PB-06.02` (`G06`): cập nhật `AccountMenu.jsx` (thêm **Switch account** chuột & bàn phím giữa 3 mục menu), `authService.js` (`switchAccount` gọi `AU-03` logout + `clearSessionStorage()`, 0 JWT song song), `ProfilePage.jsx` & `strings.js` (ánh xạ 100% lỗi xác thực/đổi mật khẩu sang tiếng Anh, giữ nguyên `AU-05`/`AU-06`), mở rộng `frontend/test/authErrorHandling.test.js`.
  - `PB-06.03` (`G11`): tạo `frontend/src/components/documentPreviewAndBatch.js` & `frontend/test/documentPreviewAndBatch.test.js`, cập nhật `documentService.js` (`fetchDocumentBlob`), `DocumentPreviewModal.jsx` (`.txt` render React `<pre>` escape chống XSS, `.pdf` render `<iframe>` Blob URL + `URL.revokeObjectURL` khi đóng/unmount, `.docx` metadata + Download không sample giả, `403` không logout), `AttachButton.jsx` (`multiple`) & `DocumentsTab.jsx` (batch upload tuần tự báo kết quả độc lập từng file, giữ nguyên autofill 1 file `PB-02`), cập nhật script `"test:documents"`.
  - `PB-06.04` (`G02`): cập nhật `Layout.jsx` (mobile off-canvas drawer `<= 767px` có nút `Menu` `aria-expanded`/`aria-controls`, đóng bằng Close/backdrop/`Escape` trả focus & tự đóng khi đổi route), `ClassDetailPage.jsx`, `app.css`, `globalResources.css`, `index.css` (`ZERO_HEX_PASS`, chỉ dùng `var(--*)`, `.table-card` cuộn ngang gọn trên mobile, bảo toàn 100% `768`/`1105`/`1920`).
- **Phép kiểm và kết quả:**
  - `npm run test:overview`: **26/26 PASS** ([frontend-test-overview.log](test-logs/part-b-pb-06/frontend-test-overview.log)).
  - `npm run test:auth`: **10/10 PASS** ([frontend-test-auth.log](test-logs/part-b-pb-06/frontend-test-auth.log)).
  - `npm run test:documents`: **15/15 PASS** ([frontend-test-documents.log](test-logs/part-b-pb-06/frontend-test-documents.log)).
  - `npm run test:all`: **153/153 PASS** ([frontend-test-all.log](test-logs/part-b-pb-06/frontend-test-all.log)).
  - `npm run build`: **PASS** (`index-YOgVs-3t.js`, `index-JuXRMxsL.css`, [frontend-build.log](test-logs/part-b-pb-06/frontend-build.log)).
  - Đo tự động DOM 12 nhóm màn hình (`17` route) × `4` viewport (`390×844`, `768×900`, `1105×900`, `1920×1080`): **68/68 PASS** (`overflowPx = 0`, `0` console error, `0` pageerror — [viewport-12x4-measurements.json](test-logs/part-b-pb-06/viewport-12x4-measurements.json)).
  - Trình duyệt thật tương tác (`http://127.0.0.1:15206`, `TC-PB-15..18`, **17/17 bước Đạt**, `0` JS console/pageerror): Đạt trọn lọc trạng thái Student/Teacher + `F5`, **Switch account** (`JWT1` nhận `401`), `/profile` tiếng Anh + `AU-05/06`, Preview `.txt` chống XSS / `.pdf` `blob:` / `.docx` metadata / `403` không logout / `404`, batch upload 3 file (`2` thành công + `1` `.png` báo lỗi riêng), và Sidebar drawer `390×844` (chuột/`Escape`/tự đóng khi đổi trang). Ảnh host-verified `390×844`: [browser-pb06-mobile-390.png](test-logs/part-b-pb-06/browser-pb06-mobile-390.png).
- **Chưa làm hoặc chưa chạy:** `QA-01`, `QA-02`, `REL-01` (giai đoạn sau Wave 3 — không tuyên bố đạt từ `PB-06`).
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt `PB-06` (`4/4 GATE`) & khép Wave 3 (`27/27 GATE`, `23/23 AC`).
- **Bảng tra:** Đã bổ sung mục `PB-06` (5 dòng) vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-29 11:37 (UTC+07:00) — RMK-01 (`RMK-01.01`..`03`) & RMK-02 (`RMK-02.01`..`02`) — Lượt 1 đợt `RMK v1.0`
- **Nhánh:** `feature/update-ui` (nền HEAD `7598858`, chưa commit/push/merge)
- **Đã làm:**
  - `frontend/src/index.css`: khai báo tiện ích `.visually-hidden` (`UI-04`, `UI-11`).
  - `frontend/src/styles/app.css`: sửa CSS cascade cho `.modal.doc-preview-modal` / `.modal.doc-preview-modal.doc-preview-modal--wide` (`min(960px, 92vw)`, `max-height: 88vh`, flex column không cuộn kép), thêm kiểu thanh metadata 1 dòng, nút `×`, footer ghim, hành động `/documents`, và bảng chấm bài `.grading-table` không tràn ngang (100% token `var(--*)`, `0` mã hex, `0` thư viện icon).
  - `frontend/src/components/DocumentPreviewModal.jsx`: thêm nút đóng `×`, gom metadata thành 1 dòng gọn, ghim footer `Close`/`Download`, giữ nguyên XSS escape `.txt`, Blob URL `.pdf`, thông báo `.docx`, `Escape` và `403` không logout.
  - `frontend/src/pages/OverviewDocumentsPage.jsx`: tích hợp `DocumentPreviewModal`, thêm nút `Preview` cạnh `Download` và click tên mở Preview cho cả Student & Teacher.
  - `frontend/src/components/DocumentList.jsx`: đổi click tên tài liệu/tên file sang mở `DocumentPreviewModal` thay vì tải trực tiếp, giữ `Download`/`Preview`/`Edit`/`Delete` trong menu `⋮`.
  - `frontend/src/components/class/AssignmentSubmissionsView.jsx`: bố cục lại 6 cột vừa khít `<main>` trên Desktop `1366×768` & `1920×1080` (`0` cuộn ngang, gộp `Submitted at` dưới tên file, tooltip tên file, bảo toàn 100% chấm/sửa điểm trực tiếp CR `1c5194f`).
- **Phép kiểm và kết quả:**
  - `npm run test:documents`: **15/15 PASS**; `npm run test:overview`: **26/26 PASS**; `node --test test/assignmentGrading.test.js`: **4/4 PASS**; `npm run test:all`: **158/158 PASS**; `npm run build`: **PASS** (`index-DDwURtgF.css`, `index-x4hyXVY7.js`).
  - Trình duyệt thật Desktop (`1366×768` & `1920×1080`, Student & Teacher, `0` console/page/5xx error): `GATE-RMK-01-01..03` & `GATE-RMK-02-01..02` Đạt (`5/14 GATE`, `AC-RMK-01..04`). Xem chi tiết và ảnh trước–sau tại [evidence/remark-desktop.md](remark-desktop.md) và [docs/tests/remark-desktop/results.md](../docs/tests/remark-desktop/results.md).
- **Chưa làm hoặc chưa chạy:** `RMK-03..05` (`GATE-RMK-03-01..05-03`, `AC-RMK-05..11`) chưa thuộc phạm vi Lượt 1.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ chủ dự án review Lượt 1 (`RMK-01` & `RMK-02`) trước khi triển khai `RMK-03` & `RMK-04`.

---

### 2026-12-29 12:27 (UTC+07:00) — Lượt 2 `RMK v1.0`: Review Lượt 1, `RMK-03` (`RMK-03.01`..`03`) & `RMK-04` (`RMK-04.01`..`03`)
- **Nhánh:** `feature/update-ui` (nền HEAD `7598858` + Lượt 1, chưa commit/push/merge)
- **Đã làm:**
  - Chỉnh review Lượt 1: `OverviewDocumentsPage.jsx` bọc tên lớp thành `<Link to={doc.targetPath}>` (`AC-PB-B07`); `DocumentList.jsx` + `app.css` thay inline hover/focus bằng class CSS.
  - `RMK-03`: tạo `Breadcrumb.jsx`, `breadcrumbTrail.js`, `frontend/test/breadcrumbTrail.test.js`; tích hợp Breadcrumb vào `ClassDetailPage.jsx` bỏ nút `←` cấp lớp (`0` màn hình còn 2 nút `←` chồng dọc); cập nhật `ProgressTab.jsx` + `app.css` thành lưới `.progress-kpi-grid` cân đối 6/3/2 cột.
  - `RMK-04`: `WelcomeNavbar.jsx` bỏ lặp chữ `LearnClass`; `WelcomeHero.jsx` chỉnh tọa độ 6 floating chips không chồng `<h1>`; `AssetImage.jsx` chặn `<img src="">`; `StreamTab.jsx` & `classStream.css` 3 màu badge `Document`/`Quiz`/`Assignment` + `View` cam + bỏ gạch chân mô tả; `classNames.css` chỉ gạch chân tiêu đề khi hover thẻ lớp; `ResultsPage.jsx` & `globalResources.css` thêm `.global-results-title-link` màu cam; `RegisterPage.jsx` & `auth.css` thêm `.auth-input-password` (`padding-right: 72px`), tách màu footer muted/cam, nén lỗi gọn trong `1366×768`; tạo `utils/formatCount.js`, `test/formatCount.test.js` và áp dụng cho `QuizzesTab.jsx`.
- **Phép kiểm và kết quả:**
  - `test:progress` **8/8**, `test:auth` **11/11**, `test:overview` **26/26**, `breadcrumbTrail.test.js` + `formatCount.test.js` **6/6**, `npm run test:all` **164/164 PASS**, `npm run build` **PASS** (`index-DVshmEZF.css`, `index-Bs4htiqU.js`).
  - Trình duyệt thật Desktop (`1366×768` & `1920×1080`, Public/Student/Teacher, `0` console/page/5xx error): `GATE-RMK-03-01..03` & `GATE-RMK-04-01..03` Đạt (**11/14 GATE**, `AC-RMK-01..09`). Xem chi tiết tại [evidence/remark-desktop.md](remark-desktop.md) và [docs/tests/remark-desktop/results.md](../docs/tests/remark-desktop/results.md).
- **Chưa làm hoặc chưa chạy:** `RMK-05` (`FUNC-01` Backend & hồi quy toàn cục) giữ `Chưa chạy`.
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chặt Lượt 2 trước khi mở `RMK-05`.
- **Bảng tra:** Đã bổ sung `Breadcrumb.jsx`, `breadcrumbTrail.js`, `formatCount.js` vào [docs/ui-index.md](../docs/ui-index.md).

---

### 2026-12-29 12:50 (UTC+07:00) — Lượt 3 (Cuối đợt `RMK v1.0`): Chỉnh token Lượt 2 & `RMK-05` (`FUNC-01` + Hồi quy Desktop toàn cục)
- **Nhánh:** `feature/update-ui` (nền HEAD `7598858` + Lượt 1–2, chưa commit/push/merge)
- **Đã làm:**
  - `frontend/src/styles/app.css`: đổi `.doc-preview-close:focus-visible` từ `var(--color-primary)` sang `var(--color-accent)` (`0` còn `--color-primary` trong `frontend/src/`).
  - `backend/src/main/java/com/learnclass/classes/ClassService.java`: bổ sung `userHiddenClassRepository.deleteByUserIdAndClassId(...)` trong `leaveClass()` & `removeMember()` (`FUNC-01`).
  - `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java`: thêm 3 integration test cho `FUNC-01` (leave+rejoin, removeMember+rejoin, 409 rollback & user isolation).
- **Phép kiểm và kết quả:**
  - Backend: targeted **16/16 PASS**; full clean `mvn -B -o clean verify` (JDK 17, DB 15 bảng cô lập) **381/381 PASS** (`HHH90003004=0`, `Nothing to compile=0`).
  - Frontend: `npm run test:all` **164/164 PASS**, `npm run build` **PASS** (`index-C3QFXsmA.css`, `index-hKaieB4Q.js`).
  - Trình duyệt thật Desktop (`1366×768` & `1920×1080`, `0` console/page/5xx error): tái hiện `FUNC-01` Đạt (`Active classes 2`, `Hidden classes 0`, toast `Joined class successfully.`) + smoke-test toàn cục Đạt. Chốt trọn **14/14 GATE** & **11/11 AC** tại [docs/tests/remark-desktop/results.md](../docs/tests/remark-desktop/results.md) và [evidence/remark-desktop.md](remark-desktop.md).
- **Chưa làm hoặc chưa chạy:** Không còn hạng mục nào trong phạm vi Desktop `RMK v1.0` (các mục Phần II Mobile/Tablet & `UI-08` giữ đúng quyết định hoãn/bỏ `RMK-D-01..04`).
- **Điều kiện để tiếp tục / Next action:** Dừng chờ Supervisor review chốt cuối toàn đợt `RMK v1.0` trước khi commit/push/merge.

---

### 2026-12-29 19:52 (UTC+07:00) — Giai đoạn B: Port chọn lọc cải tiến UI từ `origin/feature/UI-prototype_01` (`c89755a`)
- **Nhánh:** `feat/ui-port-prototype01` (tách từ `fix/supervisor-audit-remediation` @ `d1b3eb5`; thuần Frontend + Tài liệu — **`0` sửa `backend/**`, `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`**; chưa commit/push/merge)
- **Đã làm (6 nhóm chọn lọc):**
  - **Nhóm 1 (Typography, Tokens & Assets):** Nạp `Plus Jakarta Sans` + `JetBrains Mono` (fallback hệ thống) ở `frontend/index.html`; nâng tương phản 3 cấp chữ, thêm biến Welcome/Motion/Mascot & 6 biến `--color-chip-*-text` trong `frontend/src/styles/tokens.css` (`0` mã hex ngoài `tokens.css`); trích xuất 24 ảnh avatar `public/assets/avatars/testimonials/01.jpg..24.jpg`, `public/assets/auth/hero-a.jpg` và 6 SVG đa sắc `public/assets/cards/*.svg` (giữ nguyên `usecases/art-*.svg` tiếng Anh, không port bản tiếng Việt hay file mock/docs cũ của prototype); cập nhật `frontend/src/assets/manifest.js` (`99` slot, `0` ảnh thiếu).
  - **Nhóm 2 (Welcome v2 `/`):** Port trọn bộ `WelcomePage.jsx`, 17 component trong `components/welcome/`, 5 hình minh họa code trong `components/welcome/figures/`, bộ `components/motion/{Reveal,RiseText,SplitText,StagedReveal,Typewriter}.jsx`, `hooks/{usePinnedSteps,useScrollProgress}.js`, `utils/scrollScheduler.js`, `styles/{welcome-v2,figures,motion}.css` và khóa `STRINGS` cần thiết. Bảo toàn đầy đủ `G01`/`G03` (logo cuộn đầu trang tôn trọng reduced-motion), `QA-05` (`WelcomeNavbar` giữ `authService.subscribe`), `AC-RMK-07` (`0` lặp chữ `LearnClass`, `0` chip đè `<h1>`, `0` ảnh vỡ), và bọc `requestAnimationFrame` cho `ResizeObserver` ở `HeroShaderBackground.jsx` (`0` cảnh báo console).
  - **Nhóm 3 (Shared UI an toàn):** `ConfirmModal.jsx` tự focus nút `Cancel` khi mở và trả focus khi đóng; `AuthSplitLayout.jsx` + `styles/auth.css` bổ sung nền `hero-a.jpg` + hiệu ứng thẻ kính `mo-intro` đồng thời giữ nguyên 100% quy tắc `RMK-04`; giữ nguyên `styles/app.css` bảo toàn toàn bộ `RMK-01..04`, `SUP-04/06`, `QA-07/12`.
  - **Nhóm 4 (Linh vật Mèo cam `FE-MO-03`):** Port `constants/mascot.js`, `context/MascotContext.jsx`, `hooks/{useMascotBrain,useMascotSection}.js`, `components/mascot/{CatSvg,Mascot,MascotEffects}.jsx`, `styles/mascot.css`, mount trong `App.jsx`; gắn đúng 2 điểm nối an toàn (`AssignmentsTab.jsx`: `mascot.play('assign')` / `mascot.play('submit')` sau API thành công; `QuizTakeView.jsx`: `data-quiz-taking="true"` tự ẩn Mascot khi thi). Sau kiểm trình duyệt phát hiện Mascot ở góc phải `bottom: 96px` chạm mép cột `Save Grade` hàng 2 / nút `Delete` / hàng `/notifications`, đã bổ sung quy tắc neo Mascot gọn vào khoảng trống đáy sidebar trái `240px` trên Desktop (`>= 1024px`, `min-height: 580px`) và đo lại tâm trong `useMascotBrain` khi đổi route — đạt `0` chồng lấn trên toàn bộ app sau đăng nhập (giữ góc phải trên Welcome `/`).
  - **Nhóm 5 (`PointerFx` & `RouteTransitions`):** Port `PointerFx.jsx` + `pointer-fx.css` theo phạm vi an toàn (chỉ `.welcome-page` và `[data-fx]` opt-in, bỏ dịch chuyển `6px` trên `.btn` toàn cục); **chủ động bỏ qua `RouteTransitions.jsx`** vì chặn click ở capture-phase + `startViewTransition`/`flushSync` xung đột với `useUnsavedChangesGuard` (`QA-11`) và đòi hỏi sửa sâu vào các trang bảo vệ.
  - **Nhóm 6 (Test & Tài liệu):** Thêm `frontend/test/mascotAndWelcome.test.js` (3 tests); cập nhật [docs/ui-index.md](../docs/ui-index.md), [docs/ui-assets.md](../docs/ui-assets.md), `evidence/ui.md`, [CURRENT.md](../CURRENT.md).
- **Phép kiểm và kết quả:**
  - `git diff --name-only HEAD -- backend/ frontend/package.json`: rỗng (`0` tệp chạm Backend/schema/dependencies).
  - `npm run test:all`: **188/188 PASS** trên cả 3 múi giờ (`Asia/Ho_Chi_Minh`, `UTC`, `America/Los_Angeles`).
  - `npm run build`: **PASS** (`index-J16I4dTe.css` 122.27 kB, `index-BNmKOYZ9.js` 609.73 kB); bundle audit xác nhận `0` `demo123`/`loginAs`/`mockDb`/`cls-a`/`demo_teacher`/`/demo-states`, `0` chunk `DemoStatesPage-*.js`, `0` ký tự tiếng Việt trong bundle sản phẩm, `0` mã màu hex ngoài `tokens.css`, `0` khóa `STRINGS.*` thiếu, `0` biến CSS chưa định nghĩa, `99/99` slot asset hiện hữu.
  - Trình duyệt Desktop thật trên cụm cô lập (`PostgreSQL 16` + JAR hiện hành + `frontend/dist`, `http://127.0.0.1:15297`, `1366×768` & `1920×1080`, `0` console error/warning, `0` pageerror, `0` HTTP `>= 400` ngoài 1 lần `401 /users/me` chủ đích của `QA-05`):
    - Welcome v2 (`1366×768` & `1920×1080`): `0` tràn ngang, `0` ảnh vỡ (`43/43` asset `200`, đủ 24 avatar), `0` lặp `LearnClass`, `0` chip đè `<h1>`, `FigureShowcase` 5 cảnh mượt, logo cuộn `top: 0` (`G01`), `Get started` → `/register`, `WelcomeNavbar` tự đổi `"Open app"` → `"Sign in"` khi tăng `token_version` trong DB (`QA-05`), Mascot toggle bằng chuột/`Enter`/`Space`.
    - Auth (`/login`, `/register`): `hero-a.jpg` sắc nét, `2` nút `Show/Hide` hoạt động, lỗi validation tiếng Anh vừa `1366×768`, `RMK-04` không đè `Show`, Mascot ẩn (`0` phần tử).
    - Hồi quy Student & Teacher: `/home`, `/notifications` (`0` chồng lấn), `/classes` (Active + Hidden), `/classes/1/stream` (3 màu badge, `0` nút `←` lặp), `/documents` & `/classes/1/documents` (Preview PDF/TXT `960px >= 840px`, nút `ui-close`, `0` cuộn kép, `0` `"Actio"`, Mascot nằm dưới lớp backdrop `z-index: 200`), `/classes/1/quizzes` (Review hiển thị `Correct`/`Incorrect` `QA-12`; Start Quiz kích hoạt `data-quiz-taking="true"` ẩn hoàn toàn Mascot), `/classes/1/assignments` (Student nộp bài kích hoạt Mascot `"Turned in!"` + `paw-stamp`; Teacher tạo & publish kích hoạt `"Assigned!"` + `fish-catch`; bảng chấm bài `1029px/1029px` `0` cuộn ngang, `0` chồng lấn Mascot trên mọi nút `Save Grade`/`Delete`, `QA-11` unsaved guard Đạt), `/classes/1/members` (`GMT+7` + `ConfirmModal` tự focus `Cancel` và trả focus), `/classes/1/progress` (6 KPI trên 1 hàng ở cả `1366×768` & `1920×1080`), `/results`, `/profile` (`QA-04` giữ bền thông báo inline).
  - Ảnh minh chứng host-verified trong `evidence/test-logs/ui-port-prototype01/`:
    - [01-welcome-v2-1366.png](test-logs/ui-port-prototype01/01-welcome-v2-1366.png)
    - [02-login-hero-1366.png](test-logs/ui-port-prototype01/02-login-hero-1366.png)
    - [03-student-mascot-turned-in-1366.png](test-logs/ui-port-prototype01/03-student-mascot-turned-in-1366.png)
    - [04-teacher-grading-rmk-1366.png](test-logs/ui-port-prototype01/04-teacher-grading-rmk-1366.png)
    - [05-teacher-progress-6kpi-1366.png](test-logs/ui-port-prototype01/05-teacher-progress-6kpi-1366.png)
- **Chưa chạy / Ngoại lệ minh bạch:** Mô phỏng media query động `page.emulateMedia({ reducedMotion: 'reduce' })` không được sandbox `webview_browser` hỗ trợ (đã kiểm tĩnh đầy đủ các khối `@media (prefers-reduced-motion: reduce)` trong `index.css`, `motion.css`, `welcome-v2.css`, `mascot.css`, `auth.css`, `pointer-fx.css` và hook `usePrefersReducedMotion`).
- **Điều kiện để tiếp tục / Next action:** Dừng chờ review Giai đoạn B (`feat/ui-port-prototype01`) trước khi commit/push/merge.

### 2026-12-29 22:47 (UTC+07:00) — Đặc tả và kiểm chứng linh vật, con trỏ, Welcome v2 (`KT-018`, `PM-06`)
- **Nhánh:** `fix/kt-remediation`, commit nền `957cd10`.
- **Đã làm:** đặc tả ở `docs/ui-spec.md` §2, §4.7, §4.8, §6.1; thêm bộ TC [FE-MO-03](../docs/tests/ui/fe-mo-03.md), [FE-MO-04](../docs/tests/ui/fe-mo-04.md), [FE-WEL v2](../docs/tests/ui/fe-wel-v2.md); linh vật trong ứng dụng chỉ hiện khi nằm trong sidebar (`FE-D-36`).
- **Kết quả:** FE-MO-03 11/11, FE-MO-04 5/5, FE-WEL v2 8/9. `TC-FE-WEL-V2-05` **Không đạt**: nền WebGL không hiện (`PM-08`), có từ `c180cd0`, chưa sửa.
- **Chi tiết và log:** [kt-remediation.md, Đợt 4](kt-remediation.md).

### 2026-12-29 23:15 (UTC+07:00) — Nền Welcome, nhãn `Assigned!`, CSS BubbleRail (`PM-08`, `PM-09`)
- **Nhánh:** `fix/kt-remediation`, commit nền `cbc47ee`.
- **Đã làm:** thêm CSS nền cố định và canvas vào `welcome-v2.css`; `Assigned!` chỉ phát khi giao bài thành công; gỡ CSS BubbleRail không dùng.
- **Kết quả:** Frontend 228/228 ở 3 múi giờ, FE-MO-03 12/12, FE-WEL v2 8/9. `TC-FE-WEL-V2-07` **Không đạt**: Welcome cuộn ngang được 12 px ở 768 và 1024 px (`PM-10`), có từ `c180cd0`, chưa sửa.
- **Chi tiết và log:** [kt-remediation.md, lượt bổ sung](kt-remediation.md).

### 2026-12-29 23:45 (UTC+07:00) — Welcome hết cuộn ngang (`PM-10`)
- **Nhánh:** `fix/kt-remediation`, commit nền `cbc47ee`.
- **Đã làm:** `overflow-x: clip` cho `.tutorials-section`.
- **Kết quả:** `scrollX` luôn bằng 0 ở 10 bề rộng; Frontend 229/229 ở 3 múi giờ; FE-WEL v2 9/9. `PM-11` (tương phản màu cam) để mở, cần quyết định thiết kế.
- **Chi tiết và log:** [kt-remediation.md, mục PM-10](kt-remediation.md).

### 2026-12-30 13:15 (UTC+07:00) — Cộng dồn file khi bấm Attach nối tiếp (`CR-DOC-ATTACH`) & rút gọn nhãn `Score:` (`CR-AS-SCORE-LABEL`)
- **Nhánh:** `fix/doc-multi-attach-and-score-label`, commit nền `312b0fe` (`main`); thuần Frontend + Tài liệu sống (`0` sửa `backend/**`, `schema.sql`, `V001`/`V002`, `pom.xml`, `package.json`; chưa commit/push/merge).
- **Quy trình SDD đã thực hiện:**
  1. **Cập nhật tài liệu sống (không tạo thư mục spec mới):** bổ sung quy tắc `CR-DOC-ATTACH` và `CR-AS-SCORE-LABEL` tại [docs/ui-spec.md](../docs/ui-spec.md) (§4.6), đồng bộ ghi chú `AC-PB-G11` tại [docs/part-b/spec.md](../docs/part-b/spec.md) và cập nhật [docs/ui-index.md](../docs/ui-index.md).
  2. **Test-First (Red → Green):** thêm 4 unit test cho `mergeDocumentUploadSelection` + wiring `DocumentsTab` trong `frontend/test/documentPreviewAndBatch.test.js` và 1 unit test cho `STRINGS.assignments.scoreLabel` / `AssignmentsTab` trong `frontend/test/scoreAndDateFormat.test.js`; chạy xác nhận fail trước sửa (`doc=1`, `score=1`), sau triển khai đạt 100%.
  3. **Triển khai:** thêm hàm thuần `mergeDocumentUploadSelection` trong `frontend/src/components/documentPreviewAndBatch.js`, nối vào `frontend/src/components/class/DocumentsTab.jsx` (cộng dồn tệp hợp lệ qua nhiều lượt `Attach`; tệp không hợp lệ giữ nguyên danh sách cũ + báo lỗi ngay dưới `Attach` không chặn upload tệp hợp lệ; bỏ qua bản trùng theo `name + size + lastModified` kèm thông báo trạng thái; gỡ xuống còn 1 file giữ nguyên `Title` đã sửa tay; khóa `Attach` khi hiện `batchReport`; giữ nguyên `Edit Document` và `Assignment` chọn 1 tệp replace); thêm `STRINGS.assignments.scoreLabel = 'Score'` trong `frontend/src/constants/strings.js` và đổi hộp điểm đã chấm của Student ở `frontend/src/components/class/AssignmentsTab.jsx` sang `Score: {điểm} / 10` (giữ `Score (0–10)` ở bảng chấm điểm của Teacher).
- **Kết quả kiểm chứng:**
  - `npm run test:all`: **234/234 PASS** (229 cũ + 5 mới; 0 fail, 0 skip) trên cả 3 múi giờ `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles` (bao gồm `sourceRules.test.js` PASS).
  - `npm run build` (`vite build`): **PASS** (`index-C8IDZift.css`, `index-DEYk1nxN.js`); `git diff --check`: **PASS** (exit 0).
  - **Trình duyệt thật trên môi trường cô lập** (`PostgreSQL 16` tạm cổng `15450` + Backend JAR `18110` + Vite `5179`, `1280×800`, 0 console/page error): **15/15 bước Đạt** — tái hiện chọn `ScoreTable.pdf` với `Title = "sample test"` → từ chối `bad.png` mà giữ nguyên `ScoreTable.pdf` + hiện lỗi `bad.png: Only PDF, DOCX, and TXT files are supported.` → chọn trùng `ScoreTable.pdf` hiện `Skipped duplicate file already attached: ScoreTable.pdf.` → bấm `Attach` thêm `Bai_9_Hoc_may.pdf` và `Notes.txt` cộng dồn đủ 2 → 3 tệp (`Upload 2 Files` / `Upload 3 Files`) → `Remove` về 1 tệp giữ nguyên `Title = "sample test"` → upload nối tiếp thành công cả 2 tệp vào bảng Documents → `Edit Document` giữ `multiple=false` → bảng chấm điểm Teacher giữ `Score (0–10)` → hộp điểm Student hiển thị `Score: 8 / 10` (không còn `Score (0–10)`).
- **Dọn môi trường & ranh giới:** container PostgreSQL thử `learnclass-cr-verify-pg`, backend `18110`, Vite `5179` và thư mục upload tạm đã dọn sạch; không đụng DB người dùng (`learnclass-postgres:5432`). Backend không đổi mã nguồn nên giữ kết quả `437/437` của lần chạy trước.
- **Điều kiện tiếp tục / Next action:** Dừng chờ review diff và quyết định commit/merge nhánh `fix/doc-multi-attach-and-score-label` vào `main`.

### 2026-12-31 00:07 (UTC+07:00) — Rà soát, gộp `main` và làm sạch nhánh `feat/final-look-ui` (`Welcome v2.3`, `FE-STR-01`, `docs/frontend/*`)
- **Nhánh:** `feat/final-look-ui` (nền `ec3ee91`, gộp `main` @ `f2b02da` chứa `CR-DOC-ATTACH` & `CR-AS-SCORE-LABEL`; `0` thay đổi `backend/**`, `schema.sql`, `V001`/`V002`, `pom.xml`, `package.json`).
- **Đã làm:**
  1. **Giữ các hạng mục giá trị của `feat/final-look-ui`:** 6 video `.mp4` + poster `.jpg` thật trên Welcome v2.3 (`MediaSlot` tối giản, 5 figure HTML/CSS nâng cấp, mốc kích hoạt Mascot tại `#testimonials`), hiệu ứng Stream Spotlight (`FE-STR-01`), bộ khóa chống drift `specCompliance.test.js` (`DRIFT-07..13`), và bộ 6 tài liệu tổng hợp `docs/frontend/*`.
  2. **Hoàn nguyên sai phạm phạm vi & lịch sử:** khôi phục 100% `backend/**` về đúng `main` (`0` file diff), hoàn nguyên toàn bộ việc đánh số lại `KT-006..026 → KT-006..025` trên mã nguồn/test/tài liệu lịch sử, xóa 24 ảnh chân dung không nguồn gốc `frontend/public/assets/avatars/testimonials/01..24.jpg` để bảo toàn quyết định `D5`/`KT-006` (vòng tròn chữ cái đầu tên trong `TestimonialAvatar.jsx`).
  3. **Sửa lỗi kỹ thuật `FE-STR-01` & dọn tài liệu:** xóa 2 component chết `DocumentLinkedView.jsx` và `QuizLinkedView.jsx`, gộp đặc tả `docs/ui-spec-stream-spotlight.md` vào [docs/ui-spec.md](../docs/ui-spec.md) (§4.6), tách máy trạng thái thuần [itemSpotlightLogic.js](../frontend/src/hooks/itemSpotlightLogic.js) bổ sung cơ chế refetch đúng 1 lần theo `scopeKey:id` khi đổi query trên cùng tab trước khi báo thiếu mục, nối `scopeKey`/`onRefetch` ở `DocumentsTab.jsx` & `QuizzesTab.jsx`, bổ sung 5 unit test [itemSpotlight.test.js](../frontend/test/itemSpotlight.test.js), và đính chính ngày biên soạn tổng hợp `30/12/2026` trong `docs/frontend/*`, `PLAN.md`, `Spec.md`.
- **Phép kiểm và kết quả:**
  - `git diff --name-only main -- backend/`: rỗng (`0` file).
  - `npm run test:all`: **246/246 PASS** (40 file test, 0 fail, 0 skip; gồm `sourceRules.test.js` 10/10, `specCompliance.test.js` 7/7, `itemSpotlight.test.js` 5/5, `documentPreviewAndBatch.test.js` 10/10, `scoreAndDateFormat.test.js` 7/7, `mascotAndWelcome.test.js` 5/5) trên cả **3 múi giờ** (`UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`).
  - `npm run build` (`vite build`): **PASS** (`index-DTaHmlKg.css` 139.25 kB, `index-C50OwTGy.js` 628.47 kB; `0` chunk `DemoStatesPage`, `0` tham chiếu mock).
  - **Trình duyệt Chromium thật trên cụm cô lập (`http://127.0.0.1:5180/`, `1280×800`, PostgreSQL 16 tạm cổng `15451` + Backend JAR `18111`):**
    - **Welcome v2.3 (`/`): PASS** — đủ 6 `<video>` + 6 poster tải `200`/`206` (`0` HTTP 404), `#testimonials` có `0` `<img>` chân dung và `0` request tới `/assets/avatars/`, linh vật mèo cam xuất hiện ở góc dưới phải khi cuộn tới `#testimonials`, `0` console error.
    - **Các luồng sau đăng nhập (`FE-STR-01` & hồi quy `CR-DOC-ATTACH`/`CR-AS-SCORE-LABEL` trên bản gộp):** **Chưa chạy lại live trên trình duyệt** theo quyết định của người dùng (dừng tại `/login` do khung trình duyệt yêu cầu tự đăng nhập và người dùng chọn chốt commit dựa trên `246/246` unit/spec test 3 múi giờ, bản build sạch, Welcome v2.3 live PASS và kết quả live trước đó trên `main` @ `f2b02da`).
- **Dọn môi trường & ranh giới:** container `learnclass-flui-verify-pg`, Backend `18111`, Vite `5180` và thư mục upload tạm đã dọn sạch; không đụng `learnclass-postgres:5432`. Backend không đổi mã nguồn so với `main`, giữ kết quả `437/437`.
- **Điều kiện tiếp tục / Next action:** Đã sẵn sàng merge `feat/final-look-ui` vào `main`.
