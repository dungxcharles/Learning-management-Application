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
