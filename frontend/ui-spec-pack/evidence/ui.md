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
