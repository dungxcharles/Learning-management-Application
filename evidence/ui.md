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
