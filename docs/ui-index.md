# LearnClass UI — Bảng tra code

Nguồn: [ui-spec.md](ui-spec.md) §8 và [component-spec.md](frontend/component-spec.md). Mỗi component, hook, service, trang mới **phải có một dòng**. Tìm theo *chức năng*, mở theo *file + tên export*. Số dòng chỉ ghi kèm commit (`@abc1234`).

Mọi đường dẫn tính từ `frontend/src/`. Cột **Step** là step tạo hoặc sửa gần nhất.

## Tài khoản demo

Chỉ là dữ liệu mock của `/demo-states` ở chế độ DEV, **không đăng nhập được vào sản phẩm**. Tài khoản thật tạo ở `/register`.

| Vai trò | Username | Mật khẩu | Display Name | Ghi chú |
|---|---|---|---|---|
| Teacher | `teacher_demo` | `Teacher123@` | Dr. Alexander Smith | Sở hữu lớp CS101A và AI900B |
| Student | `student1_demo` | `Student123@` | Emma Watson | Đã làm quiz-1, quiz-2, bài nộp as-1 (đã chấm 9.50), as-2 |
| Student | `student2_demo` | `Student123@` | Liam Johnson | Đã làm quiz-1, đang làm quiz-2, bài nộp as-1 (chưa chấm) |
| Student | `student3_demo` | `Student123@` | Sophia Davis | Đã làm quiz-1, chưa nộp as-1 (Missing) |

## Component và hook dùng chung

| Chức năng | File | Export | Props / tham số | Step |
|---|---|---|---|---|
| Ô ảnh từ manifest hoặc khung nét đứt | `components/AssetImage.jsx` | `default` (AssetImage) | `{ slot, alt, width, height, className, style }` | FE-SET-01.03 |
| Ô video/minh họa tối giản hỗ trợ video thực tế (hover-scrub thanh cam + click Pause/Play badge kính mờ, không controls mặc định) và ảnh (`type: 'image'`) | `components/MediaSlot.jsx`, `index.css` | `default` (MediaSlot) | `{ slot, className, style, title, ariaLabel, placeholderText, objectFit, controls, autoPlay, isActive, preload, onUserInteract, threshold }` | Welcome v2.3, Phase B UI Port, FE-SET-01.03 |
| Trạng thái rỗng không dùng emoji | `components/EmptyState.jsx` | `default` (EmptyState) | `{ message, slot, action }` | FE-SET-01.04 |
| Thông báo lỗi dưới trường nhập | `components/FieldError.jsx` | `default` (FieldError) | `{ message, id }` (`id` để ô nhập trỏ `aria-describedby`) | FE-SET-01.04, KT-013 |
| Khung modal chung: đưa focus vào, giữ Tab bên trong, Escape/nền để đóng, trả focus; `busy` khóa mọi cách đóng | `components/Modal.jsx`, `components/modalBehavior.js` | `default` (Modal), `canDismissModal`, `getTabTarget`, `getFocusRecovery` | `{ labelledBy, className, busy, onClose, initialFocusRef, children }`; chỉ render khi mở | KT-013, KT-003 |
| Spinner quay thuần CSS | `components/Loading.jsx` | `default` (Loading) | `{ size, label }` | FE-SET-01.04 |
| Modal xác nhận chung trên `Modal` (tự focus nút `Cancel` khi mở; `loading` khóa mọi cách đóng) | `components/ConfirmModal.jsx` | `default` (ConfirmModal) | `{ open, title, message, confirmLabel, cancelLabel, danger, onConfirm, onCancel, loading }` | Phase B UI Port, FE-SET-01.04 |
| Toast ở góc dưới bên trái vùng nội dung, tự nhấc lên khi trùng nút hành động | `components/Toast.jsx`, `components/toastPlacement.js` | `default` (Toast), `getToastLift`, `measureToastLift` | `{ toast, onClose }` | FE-SET-01.04, PM-05 |
| Khung ứng dụng sau đăng nhập, 7 mục sidebar (`Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`) | `components/Layout.jsx` | `default` (Layout) | — | PB-01.01 Đạt (cập nhật từ STAB-07.01 theo PB-D-02) |
| Tiêu đề trang kèm nút quay lại và hành động | `components/PageHeader.jsx` | `default` (PageHeader) | `{ title, subtitle, onBack, backTo, actions, className }` | FE-VIS-01.04 |
| Điều hướng Breadcrumb phân cấp ngữ nghĩa (`UI-09`) | `components/Breadcrumb.jsx` | `default` (Breadcrumb) | `{ items, className }` | RMK-03.01 |
| Hàm thuần dựng breadcrumb trail cho lớp & màn con | `components/breadcrumbTrail.js` | `buildClassBreadcrumbTrail`, `getTabLabel` | — | RMK-03.01 |
| Dải tab ngang kèm gạch chân accent | `components/TabStrip.jsx` | `default` (TabStrip) | `{ tabs, activeTab, onChange, className }` | FE-VIS-01.04 |
| Chip hiển thị tệp đính kèm | `components/FileChip.jsx` | `default` (FileChip) | `{ filename, size, onRemove, onDownload, className }` | FE-VIS-01.04 |
| Huy hiệu trạng thái chữ kết hợp màu token | `components/StatusBadge.jsx` | `default` (StatusBadge) | `{ status, className }` | FE-VIS-01.04, QZ-04.05 |
| Theo dõi phần tử vào khung nhìn | `hooks/useInView.js` | `useInView` | `({ threshold, once, rootMargin })` | FE-SET-01.05 |
| Kiểm tra tùy chọn giảm chuyển động | `hooks/usePrefersReducedMotion.js` | `usePrefersReducedMotion` | — | FE-SET-01.05 |
| Đặt tiêu đề tab trình duyệt | `hooks/useDocumentTitle.js` | `useDocumentTitle` | `(title)` | FE-SET-01.05 |
| Biết người dùng còn ở màn hình đã bấm gửi hay không (rời trang, đổi lớp/bài) | `hooks/useScreenGuard.js` | `useScreenGuard` | `(key)` → `watchScreen()` → `isHere()` | KT-003 |
| Hỏi trước khi rời màn hình lúc còn thay đổi chưa lưu (link trong app, F5, đóng tab; không chặn nút Back của trình duyệt) | `hooks/useUnsavedChangesGuard.js` | `useUnsavedChangesGuard` | `(dirty)` → `{ asking, requestLeave, stay, discard }` | SUP-19 |
| Cuộn tới và bật hiệu ứng Fast Pop Spotlight (`~1.25s`) cho mục Document/Quiz mở từ Stream hoặc Notifications, refetch 1 lần nếu danh sách đã tải chưa chứa mục đó trước khi báo không còn tồn tại | `hooks/useItemSpotlight.js`, `hooks/itemSpotlightLogic.js` | `useItemSpotlight`, `SPOTLIGHT_TIMINGS`, `resolveSpotlightEvaluation` | `({ targetId, scopeKey, items, loading, loadError, onRefetch, onClearParam })` | FE-STR-01 |

## Trang Welcome

| Chức năng | File | Export | Props / tham số | Step |
|---|---|---|---|---|
| Navbar dính đầu trang | `components/welcome/WelcomeNavbar.jsx` | `default` (WelcomeNavbar) | — | FE-WEL-01.02 |
| Hero tiêu đề và 6 chip nổi | `components/welcome/WelcomeHero.jsx` | `default` (WelcomeHero) | — | FE-WEL-01.03 |
| Thẻ lời chứng thực đơn lẻ | `components/welcome/TestimonialCard.jsx` | `default` (TestimonialCard) | `{ item, index }` | FE-WEL-07.02 |
| Băng chuyền 2 hàng lời chứng thực | `components/welcome/TestimonialsMarquee.jsx` | `default` (TestimonialsMarquee) | — | FE-WEL-07.03 |
| Chip trang trí bay chậm | `components/welcome/FloatingChip.jsx` | `default` (FloatingChip) | `{ slot, label, rotate, dim, duration, delay, style }` | FE-WEL-01.04 |
| Nét gạch chân cam vẽ ra khi cuộn | `components/welcome/DrawnUnderline.jsx` | `default` (DrawnUnderline) | `{ children, className }` | FE-WEL-02.01 |
| Panel 3 lợi ích chính | `components/welcome/BenefitsPanel.jsx` | `default` (BenefitsPanel) | — | FE-WEL-03.02 |
| Panel lưới 6 thẻ tính năng | `components/welcome/FeaturesPanel.jsx` | `default` (FeaturesPanel) | — | FE-WEL-03.03 |
| Accordion 8 câu hỏi thường gặp | `components/welcome/Faq.jsx` | `default` (Faq) | — | FE-WEL-05.01 |
| Chân trang công khai | `components/welcome/WelcomeFooter.jsx` | `default` (WelcomeFooter) | — | FE-WEL-06.01 |
| Trang Welcome tổng thể | `pages/WelcomePage.jsx` | `default` (WelcomePage) | — | FE-WEL-06.02 |

## Trang app

| Màn hình / route | File | Export | Service dùng | Step |
|---|---|---|---|---|
| Đăng nhập (`/login`), giữ lỗi AUTH_INVALID và form | `pages/LoginPage.jsx` | `default` (LoginPage) | `authService`, `loginRedirect` | SUP-10 (về lại đúng trang và query sau khi đăng nhập), STAB-02.01 |
| Đăng ký (`/register`), đồng bộ `AuthSplitLayout` 100% tiếng Anh, 2 nút Show/Hide độc lập (`aria-label`/`aria-pressed`), lỗi username trùng bằng tiếng Anh | `pages/RegisterPage.jsx`, `styles/auth.css`, `public/assets/auth/hero.svg` | `default` (RegisterPage) | `authService`, `passwordRules`, `AuthSplitLayout` | SUP-21 (72 byte UTF-8), PB-02.02 Đạt (cập nhật từ STAB-02.03) |
| Hồ sơ và đổi mật khẩu (`/profile`) | `pages/ProfilePage.jsx` | `default` (ProfilePage) | `authService`, `passwordRules` | SUP-21, STAB-07.03/run-02 Đạt; hồi quy07.04 Đạt |
| Danh sách lớp học (`/classes`), bộ lọc `Active classes` / `Hidden classes`, nút `Hide`/`Unhide` cá nhân, `Description` gọn không tràn & tên 150 ký tự hiển thị đầy đủ | `pages/ClassListPage.jsx`, `styles/classNames.css` | `default` (ClassListPage) | `classService`, `classVisibility`, `authService` | SUP-09 (`alreadyJoined`: báo rõ và mở lớp đã tham gia), PB-04.02 Đạt (cập nhật từ STAB-05.03, STAB-04.01, FE-VIS-02.01) |
| Khung chi tiết lớp (`/classes/:id/*`), có màn lỗi kèm **Retry** khi tải lớp thất bại; bỏ phản hồi cũ khi đổi lớp nhanh | `pages/ClassDetailPage.jsx`, `styles/classNames.css` | `default` (ClassDetailPage) | `classService`, `authService` | SUP-04, SUP-20, STAB-05.03 Đạt, FE-VIS-02.02 |
| Tab Tài liệu lớp học, nhãn Upload/Edit Document | `components/class/DocumentsTab.jsx` | `default` (DocumentsTab) | `documentService` | STAB-04.02 Đạt, FE-VIS-02.03 |
| Danh sách/bảng tài liệu | `components/DocumentList.jsx` | `default` (DocumentList) | `documentService`, `useToast` | DOC-02.03, DOC-03.04 |
| Menu thao tác tài liệu: portal/body, fixed theo viewport, đóng khi cuộn ngoài menu; vị trí/container05.01 Đạt, keyboard/Escape/focus/quyền/Empty05.02 Đạt13/13 | `components/DocumentRowMenu.jsx`, `components/documentMenuPosition.js` | `default` (DocumentRowMenu), `getDocumentMenuPosition` | callback từ `DocumentList` | STAB-05.01/run-02 Đạt (24/24 chuột,4/4scroll), STAB-05.02/run-02 Đạt (13/13), DOC-03.04, DOC-04.04, DOC-05.03 |
| Tab quản lý Quiz: sửa/gia hạn theo khóa Attempt, DELETE thật, trường khóa kèm lý do và tải lại form/danh sách sau 409 | `components/class/QuizzesTab.jsx` | `default` (QuizzesTab) | `quizService`, `quizSave`, `quizResultAdapter`, `quizEditPolicy` | SUP-16, FE-VIS-04.01, QZ-01.04, QZ-02.04, QZ-03.05, QZ-04.05, QZ-10.05, QZ-11.05/.06, FE-QZ-01.04/.05, Quiz cleanup, Quiz UX |
| Lưu Quiz kèm câu hỏi: báo phần đã lưu khi câu hỏi lỗi, lưu lại không tạo Quiz thứ hai; câu hỏi mới chưa chọn sẵn đáp án | `components/class/quizSave.js` | `createBlankQuestion`, `saveQuizWithQuestions` | `quizService` (truyền vào qua `service`) | SUP-16 |
| Giờ nhập Deadline GMT+7, giữ giây/phần lẻ khi không đổi và khóa hạn theo giờ server | `components/class/quizEditPolicy.js` | `toQuizDeadlineInput`, `resolveQuizDeadline`, `readQuizDeadline` (phân biệt hạn không hợp lệ với không có hạn), `isQuizDeadlineLocked` | `utils/dateTime` | QZ-11.05, PM-01 |
| Giao diện làm Quiz có đồng hồ/autosave và lưới điều hướng câu | `components/class/QuizTakeView.jsx` | `default` (QuizTakeView) | `quizService`, `quizAutosaveQueue`, `quizDraftStorage`, `quizSubmitSnapshot`, `quizTimer` | FE-VIS-04.02, QZ-04.05, QZ-05.04, QZ-06.03..05, QZ-08.05..06, QZ-07.01, QZ-07.05, QZ-10.05, Quiz UX |
| Ảnh chụp nộp bài, đối chiếu mất phản hồi & mục điều hướng câu Quiz | `components/class/quizSubmitSnapshot.js` | `countUnansweredQuestions`, `buildQuestionNavItems`, `buildSubmitSnapshot`, `executeManualSubmit`, `isLostResponseError`, `reconcileAttemptStatusAfterSubmit` | `quizDraftStorage`, `quizTimer` | QZ-08.05, QZ-08.06, QZ-07.05, Quiz UX |
| Giao diện kết quả và rà soát bài Quiz; Teacher mở từng bài bằng nút `View` hoặc bấm hàng (KT-004) | `components/class/QuizResultView.jsx` | `default` (QuizResultView) | `quizService`, `quizResultAdapter` | FE-VIS-04.03, QZ-10.05, Quiz cleanup |
| Bộ chuyển đổi kết quả, định dạng điểm gọn & GMT+7 cho Quiz | `components/class/quizResultAdapter.js` | `adaptAttemptResult`, `adaptTeacherAttemptRow`, `formatCompactScore`, `formatDateTimeGmt7`, `createRequestGuard`, `formatAttemptScoreCell`, `getOptionReviewNote` | — | QZ-10.05, Quiz cleanup |
| Tab Assignment: nhãn ngày/giờ riêng và GMT+7, giữ Deadline khi lưu; Teacher soạn/giao/sửa theo khóa Submission/Graded, thay/bỏ file đề, xác nhận xóa qua API và làm mới sau409; loại phản hồi form cũ; Student xem/nộp/thay file theo giờ server và hiển thị điểm `Score: X / 10` (`CR-AS-SCORE-LABEL`) | `components/class/AssignmentsTab.jsx` | `default` (AssignmentsTab) | `assignmentService`, `ConfirmModal`, `createRequestGuard` | CR-AS-SCORE-LABEL, STAB-04.03/run-02 Đạt, AS-01.04, AS-02.05, AS-03.05, AS-04.05, AS-05.04, AS-06.04, AS-09.05, AS-10.04, FE-AS-01.04/05, FE-VIS-03.01/02 |
| Danh sách bài nộp, tải file hiện hành, chấm và sửa điểm trực tiếp từng dòng của Teacher (thay **Save all** cũ của `FE-PL-08`); hỏi trước khi rời lúc còn điểm chưa lưu; polling không chồng request khi mạng chậm, tải lại ngay sau chấm/409 | `components/class/AssignmentSubmissionsView.jsx` | `default` (AssignmentSubmissionsView) | `assignmentService`, `assignmentGrading`, `useUnsavedChangesGuard` | SUP-19, CR `1c5194f`, STAB-03.01 (tên file wrap trong cột), hồi quySTAB-03.04Đạt, AS-06.04, AS-07.06, AS-08.04, FE-AS-02.04, FE-VIS-03.03 |
| Tab Danh sách học sinh (Teacher) | `components/class/MembersTab.jsx` | `default` (MembersTab) | `classService` | FE-VIS-02.04 |
| Tab Báo cáo tiến độ (Teacher): Quiz (`LP-01`) và Assignment (`LP-02`) qua endpoint hợp nhất `/classes/{classId}/progress`, 6 thẻ thống kê đọc trực tiếp `stats` từ server (`LP-03`/`LP-04`, `Graded: X / Submitted: Y`, `0` khác `—`, cột theo bề rộng vùng nội dung), 4 trạng thái + thông báo `Processing`, EmptyState rõ ràng, Feedback wrap an toàn, refresh 5s, giờ GMT+7 | `components/class/ProgressTab.jsx` | `default` (ProgressTab) | `progressService`, `quizProgress`, `assignmentProgress`, `utils/dateTime` | AS-08.04, FE-VIS-04.04, LP-01..04 browser PASS |
| Chuyển đổi roster Quiz (`LP-01`), đọc trực tiếp `stats` server (`LP-03`/`LP-04`), bộ chọn bài Published và đường đọc progress hợp nhất theo `classId`/`id`/`type` (`quiz` & `assignment`) | `services/quizProgress.js` | `buildQuizProgress`, `createProgressReader` | `assignmentProgress` | LP-01..04 browser PASS |
| Định dạng giờ GMT+7 dùng chung cho Quiz và Tiến độ | `utils/dateTime.js` | `formatDateTimeGmt7`, `formatDateTimeGmt7Label` (thêm nhãn `GMT+7`; Quiz adapter re-export hàm đầu để giữ các import hiện có) | — | Spec §5.2, rà AS-08/09 |
| Sao chép mã lớp, trả `false` thay vì ném lỗi khi trình duyệt từ chối hoặc không có clipboard | `utils/clipboard.js` | `copyText` | `(text)` → `Promise<boolean>` | KT-010 |
| Định dạng điểm gọn, hàm duy nhất của toàn app (`formatCompactScore`, `formatStatScore`, `formatScoreValue`, `scoreInputValue` đều gọi lại) | `utils/formatScore.js` | `formatScore` | `(value)` → `'8'`, `'7.5'`, `'0'` hoặc `'—'` | KT-002, Spec §5.1 |
| Nhận biết request mất phản hồi HTTP (server có thể đã lưu) | `utils/networkError.js` | `isResponseLost` | `(err)` → `boolean` | KT-003, PM-04 |
| Chữ cái đầu tên (vòng tròn avatar lời chứng thực `D5`/`KT-006` & tài khoản) | `utils/initials.js` | `getInitials` | `(name)` → `string` | FE-WEL-07, KT-006 |
| Kiểm tên lớp trước khi gửi (3–150 ký tự sau khi bỏ khoảng trắng) | `services/classVisibility.js` | `validateClassName` | `(name)` → thông báo lỗi hoặc `''` | PM-03 |
| Chọn thông báo khi nộp Quiz xong sau lúc đã rời trang | `components/class/quizSubmitSnapshot.js` | `describeLeftSubmit` | `(outcome, reconciled)` → `{ type, message }` hoặc `null` | PM-02 |
| Giữ hay xóa số liệu Tiến độ khi polling lỗi | `services/progressPolling.js` | `resolveProgressFailure` | `({ status, hasData })` → `ignore`/`keep`/`clear` | KT-012 |
| Phân loại lỗi lưu tài liệu, gồm mất phản hồi mạng | `components/documentPreviewAndBatch.js` | `classifyDocumentSaveError` | `(err)` → khóa của `STRINGS.documents.errors`, `forbidden`, `notFound` | KT-003 |
| Định dạng số ít/số nhiều tiếng Anh (`1 question`, `1 attempt`) | `utils/formatCount.js` | `formatCount` | — | RMK-04.03 |
| Trang 403 Forbidden (`/403`) | `pages/ForbiddenPage.jsx` | `default` (ForbiddenPage) | — | FE-SYS-01.01 |
| Trang 404 Not Found (`/404`) | `pages/NotFoundPage.jsx` | `default` (NotFoundPage) | — | FE-SYS-01.01 |
| Bảng mô phỏng lỗi demo (`/demo-states`) | `pages/DemoStatesPage.jsx` | `default` (DemoStatesPage) | `authService`, `mockDb` | FE-SYS-01.03 |

## Service và mock

| Miền | File service | Hàm | Lỗi có thể ném | Step |
|---|---|---|---|---|
| Tài khoản & Phiên | `services/authService.js` | `login`, `register`, `fetchMe`, `initSession`, `updateProfile`, `changePassword`, `logout`, `switchAccount`, `getCurrentUser`, `subscribe`; `resolvePostLoginRedirect` | 400, 401, 403, 409, 503 (giữ phiên) | SUP-10, SUP-17 (gỡ `loginAs`), STAB-02.01/.02; hồi quy STAB-02.04 |
| Giữ đường dẫn đang mở khi hết phiên và đọc lại sau đăng nhập | `services/loginRedirect.js` | `buildLoginUrl`, `readLoginReturn` | — | SUP-10 |
| Quy tắc mật khẩu mới: 6–72 ký tự và không quá 72 byte UTF-8 | `services/passwordRules.js` | `getNewPasswordProblem` | Trả khóa câu lỗi trong `STRINGS.auth.errors`, `null` khi hợp lệ | SUP-21 |
| Dọn storage thuộc phiên, giữ preference ngoài phiên | `services/sessionStorage.js` | `clearSessionStorage` | Dọn JWT, user và prefix quiz-draft khi 401/logout | STAB-02.02; hồi quy STAB-02.04 |
| Client API, phân biệt AUTH_INVALID Login với 401 phiên/403 | `api/axios.js` | `default` (api) | Chuẩn hóa status/code/fieldErrors; chỉ dọn phiên khi token bị từ chối là token hiện tại; `503` giữ phiên | STAB-02.02; hồi quy STAB-02.04 |
| Lớp học | `services/classService.js`, `services/classVisibility.js` | `getClasses({ includeHidden, signal })`, `hideClass`, `unhideClass`, `getClassById`, `createClass`, `updateClass`, `joinClass`, `deleteClass`, `getMembers`, `removeMember`, `leaveClass` + pure visibility helpers | 400, 401, 403, 404, 409 | PB-04.02 Đạt (cập nhật từ FE-SET-01.06) |
| Tài liệu | `services/documentService.js` | `getDocuments`, `uploadDocument`, `updateDocument`, `deleteDocument`, `downloadDocument`, `openDocument` | 400, 401, 403, 404, 413 | DOC-01..DOC-05 |
| Quiz | `services/quizService.js` | `getQuizzes`, `getQuizById`, `createQuiz`, `getQuestions`, `saveQuestions`, `updateQuiz`, `publishQuiz`, `deleteQuiz` (DELETE thật), `startAttempt`, `getAttempt`, `saveAnswer`, `submitAttempt`, `getAttemptResult`, `getQuizResults`, `getTeacherAttempts` | 400, 401, 403, 404, 409 | QZ-01.04, QZ-02.04, QZ-03.05, QZ-04.05, QZ-06.03, QZ-08.05, QZ-10.05, QZ-11.05/.06 |
| Bài tập | `services/assignmentService.js` | `listAssignments`, `readAssignment`, `createDraft`, `saveDraft` (kèm bỏ file đề), `publishDraft`, `deleteAssignment` (DELETE thật), `downloadAssignmentAttachment`, `submitAssignmentFile`, `downloadOwnSubmission`, `listTeacherSubmissions`, `downloadTeacherSubmission`, `gradeCurrentSubmission` | 400, 401, 403, 404, 409, 413 | AS-01.04, AS-02.05, AS-03.05, AS-04.05, AS-06.04, AS-07.06, AS-08.04, AS-09.05, AS-10.04 |
| Tiến độ | `services/progressService.js`, `services/assignmentProgress.js`, `services/quizProgress.js` | `getProgressItems`, `getItemProgress`, `buildAssignmentProgress`, `buildQuizProgress`, `formatStatScore` (endpoint hợp nhất `/classes/{classId}/progress?type=quiz|assignment&id=...` + đọc trực tiếp `stats` từ server) | 400, 401, 403, 404 | AS-08.04, LP-01..04 browser PASS (hoàn tất Wave 1) |
| In-memory DB | `mock/db.js` | `mockDb.get`, `mockDb.reset` | — | FE-SET-01.06 |

## Chuỗi hiển thị

| Nhóm chuỗi | File | Khóa | Step |
|---|---|---|---|
| Thương hiệu | `constants/strings.js` | `STRINGS.brand` | FE-SET-01.02 |
| Trang Welcome | `constants/strings.js` | `STRINGS.welcome` | FE-SET-01.02 |
| Lời chứng thực mẫu | `constants/sampleTestimonials.js` | `SAMPLE_TESTIMONIALS` | FE-WEL-07.01 |
| Dùng chung | `constants/strings.js` | `STRINGS.common` | FE-SET-01.02 |
| Xác thực & Hồ sơ | `constants/strings.js` | `STRINGS.auth` | FE-SET-01.02 |
| Lớp học | `constants/strings.js` | `STRINGS.classes` | FE-SET-01.02 |
| Tài liệu | `constants/strings.js` | `STRINGS.documents` | FE-SET-01.02, DOC-01..DOC-05 |
| Quiz | `constants/strings.js` | `STRINGS.quizzes` | FE-SET-01.02, QZ-01.04, QZ-02.04, QZ-03.05, QZ-04.05, QZ-06.04, QZ-08.05, QZ-10.05 |
| Bài tập | `constants/strings.js` | `STRINGS.assignments` | FE-SET-01.02 |
| Tiến độ | `constants/strings.js` | `STRINGS.progress` | FE-SET-01.02 |
| Hệ thống | `constants/strings.js` | `STRINGS.system` | FE-SET-01.02 |

STAB-05.04/run-01 ngày09/12/2026: hồi quy menu24/24,6bố cục,4scroll,2vai tròkeyboard; upload/sửaTitle/file/Empty và quyền API đạt phần đã chạy. Còn xóa vĩnh viễn Doc20 chờxácnhận, chưa chốtGATE04. [Report](../evidence/stabilization/STAB-05/STAB-05.04/run-01/report.md). Không sửa mã thêm trong05.04.

STAB-05.04/run-02 hoàn tất09/12/2026:đã xóa đúngQA20quaUI sau xác nhận,Empty saureload,DB/file6/6đạt;hồi quy menu/keyboard/Document/tên lớp đủ cùngsource/build. **STAB-05 đạt4/4GATE,AC05/06Đạt.** [Report](../evidence/stabilization/STAB-05/STAB-05.04/run-02/report.md). Không sửa mã thêm;QA tabđãđóng,giữtab/dữliệu/serverngườidùng.


## Shell STAB-07 đã hoàn thành

| Chức năng | File | Export | Props / tham số | Step |
|---|---|---|---|---|
| Menu tài khoản header | `components/AccountMenu.jsx` | `default` (AccountMenu) | — | STAB-07.03/run-02 Đạt; hồi quy07.04 Đạt |
| Theo dõi user cache cho header | `services/authService.js` | `authService.subscribe` | `listener`, trả unsubscribe | STAB-07.03/run-02 Đạt; hồi quy07.04 Đạt |

STAB-07 hoàn thành4/4 GATE ngày10/12/2026: [hồ sơ và Word](../evidence/stabilization/STAB-07/README.md). Hồi quy120/120 browser,37/37 API/dữ liệu,69/69 frontend/build Đạt; names100 ký tự ở768/1105/1920, F5/tab/quyền/đổi account đúng. Header không mount NotificationBell mock.

## STAB-08 — Quizzes và Assignments toàn cục

Đã triển khai, hồi quy và bàn giao các bước08.01..04, đủ4/4 GATE; AC-STAB-08 và AC-AS-GLOBAL-01 Đạt. [Hồ sơ từng bước/Word](../evidence/stabilization/STAB-08/README.md).

| Chức năng | Nguồn | Dữ liệu / hành vi |
|---|---|---|
| Quizzes toàn cục | `pages/OverviewQuizzesPage.jsx` | API thật theo lớp, filter/Deadline GMT+7/status/score cá nhân |
| Assignments toàn cục | `pages/OverviewAssignmentsPage.jsx` | ownSubmission/status/grade0 khác null; không có Results toàn cục của Teacher |
| Danh sách, lỗi/Retry và hủy phản hồi cũ | `components/GlobalResourcesPage.jsx` | Phân biệt Loading/Empty/Error, Retry chỉ lớp lỗi,403 tải lại class list, scope theo phiên/filter |
| Tổng hợp qua service | `services/overviewService.js`, `services/overviewData.js` | GET classes rồi fan-out đúng loại tài nguyên, tối đa4; không fallback mock |
| Mở đúng Quiz | `QuizzesTab.jsx`, `hooks/useItemSpotlight.js` *(thay `QuizLinkedView.jsx` đã gỡ ở `FE-STR-01`)* | query `quizId`, cuộn & bật Fast Pop Spotlight tới thẻ Quiz mục tiêu, không tự mở lượt làm bài |
| Mở đúng Assignment | `components/class/AssignmentsTab.jsx` | query assignmentId, Student chi tiết/Teacher Draft editor/Published Submissions, F5 đúng mục |

STAB-08 đã hoàn tất. Stream làm ở STAB-09, Notifications ở STAB-11, `AC-NAV-01` toàn luồng đạt ở STAB-12.

Hồi quy08.04:301/301 browser,61/61 API +29/29 đối chiếu cuối,76/76 frontend/build;12layout/F5 và12error/Retry sau một dòng `overflow-wrap:anywhere` ở `styles/globalResources.css`. [Word35/35trang đã kiểm](../evidence/stabilization/STAB-08/STAB-08.04/run-01/report.docx); nguồn/log lỗi trước sửa được giữ.


## STAB-09 — đang triển khai

[09.01 metadata Đạt](../evidence/stabilization/STAB-09/README.md):APIQuiz/Assignment đã trả publishedAt server/null. StreamTab/streamService chưa nối API thật trước09.02; chưa nhậnnghiệmthu Stream từ metadata.

## STAB-09.02 — 2026-12-11T23:56:15.811659+07:00

Stream API thật và Document deep-link đúng quyền;73/73browser,36/36readback,88/88frontend/build. Word9/9trang đã kiểm/gửi; hồ sơ `evidence/stabilization/STAB-09/STAB-09.02/run-01/`. Giữ backend/schema08/09 và5file cũ;0Attempt/2Submission,điểmNULL/8. STAB09 2/4;03/04 chưa chạy; không commit/push.

### STAB-09.02 production audit — 2026-12-12T00:03:40.503867+07:00

run-02 Word4/4trang đã kiểm/gửi;5/5 kiểm,Teacher cold4/warm3 vàStudent cold4 đúng hợp đồng. Không đổi source/DB; giữ run-01 và đính chính diễn giải probe5GETdev. Hồ sơ `evidence/stabilization/STAB-09/STAB-09.02/run-02/`.09.03 tạm dừng trước fixture/code, nay tiếp tục.

## STAB-09.03 — 2026-12-12T00:15:32.365946+07:00

42/42browser,33/33readback,12/12Stream;Word9/9trang đã kiểm/gửi. LegacyCreated/tie/race/mấtquyền Đạt,source/build02không đổi. Hồ sơ `evidence/stabilization/STAB-09/STAB-09.03/run-01/`.Giữ dữ liệu người dùng/Database4 vàfixturecũ;03đạt,04chưa chạy,09chưa chốtAC.

## STAB-09 hoàn tất — 2026-12-12T11:33:42.331823+07:00

Bước09.04 Đạt73/73browser,36/36API/DB/file/source,9/9Publish targeted và88/88frontend/build;12viewlayout/24assertion nằm trong73. Word11/11trang đã kiểm/gửi,đủ5Word cho09.01..04 gồm02bổsungproduction. Hồ sơ `evidence/stabilization/STAB-09/README.md`;09đạt4/4,AC-STAB-11 Đạt,toànđợt41/59GATE và13/20AC.

Source03/04 giữ;currentbranchcodex/stab08-global/HEAD348f35d cùngdiff08/09. FixtureQA có1AttemptQuiz6 mới doStart/Submit chủđộng,2Submission giữNULL/8;titleDoc6đãkhôi phục,8file vàDatabase4/Doc5củauser giữ. Ghi nhận riêngprobeAX-spacing,giữraw;không đổiexpected sảnphẩm. QA logout,tabQA đóng,viewportreset,proxynormal;giữruntimeQA08/09 vàdữliệu. Testtay tại http://localhost:15196/;chưa10/commit/push vàkhông ghiuserđãduyệt tay.


## STAB-11 — Trang Notifications & tích hợp

Đã hoàn tất triển khai và hồi quy trọn bộ `STAB-11.01..04` (`6/6 GATE Đạt`, đã chốt; [mục lục STAB-11](../evidence/stabilization/STAB-11/README.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Trang thông báo thật (`/notifications`) | `pages/NotificationsPage.jsx`, `styles/notifications.css` | `default` (NotificationsPage) | 100% tiếng Anh, 0 mã hex (`var(--color-*)`), `<button>` chỉ chứa `<span>`, chuột + bàn phím (`Tab`+`Enter`/`Space`), `PATCH /read → GET /target`, 3 `AbortController` + guard scope, phân biệt `Loading`/`Error+Retry`/`Empty`, Teacher empty | STAB-11.01..04 |
| Chuẩn hóa dữ liệu & luồng mở thông báo | `services/notificationData.js` | `normalizeNotificationListResponse`, `normalizeNotificationItem`, `formatScoreValue`, `buildNotificationTargetPath`, `applyMarkReadResult`, `markNotificationUnavailable`, `mapNotificationActionError`, `executeNotificationOpenFlow` | Phân biệt `0` vs `null`, masking `UNAVAILABLE`, ánh xạ lỗi 100% tiếng Anh (không rò raw tiếng Việt từ backend) | STAB-11.01..03 |
| Dịch vụ API Notifications thật | `services/notificationService.js` | `notificationService` (`listNotifications`, `markAsRead`, `resolveTarget`) | Đã xóa bỏ hoàn toàn phụ thuộc `mock/db.js` và bộ nhớ đệm trạng thái đọc giả | STAB-11.01..02 |
| Gỡ bỏ panel chuông mock cũ | `components/NotificationBell.jsx` *(đã xóa)* | — | Đã xóa hoàn toàn ở `STAB-11.03` cùng khóa thừa `markAllRead` trong `constants/strings.js` | STAB-11.03 |

## PB-01 — Sidebar 7 mục & Khôi phục ba trang toàn cục (`B07`, `B09`, `B10`)

Đã hoàn tất triển khai và nghiệm thu `PB-01.01`..`PB-01.04` (`4/4 GATE` Đạt, đã chốt; [evidence/part-b.md](../evidence/part-b.md), [results.md](tests/part-b/results.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Sidebar 7 mục & điều hướng (`Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`) | `components/Layout.jsx`, `routes.jsx` | `default` (Layout), `default` (AppRoutes) | Dùng `AssetImage` (0 icon library), `aria-current="page"`, active `Classes` cho `/classes` & `/classes/:id/*`; mở `/home`, `/documents`, `/results` dưới `RequireAuth`, giữ `/classes` là đích mặc định sau login | PB-01.01 |
| Trang Documents toàn cục (`/documents`, `B07`) | `pages/OverviewDocumentsPage.jsx`, `styles/globalResources.css` | `default` (OverviewDocumentsPage) | 100% API thật (`GET /classes` → fan-out `<= 4` `/classes/{id}/documents`), lọc lớp `?classId=`, tải file qua `documentService.downloadDocument` (JWT), deep-link `/classes/{id}/documents?documentId=...`, `GMT+7`, `AbortController` + guard phiên, phân biệt `Loading`/`Empty`/`Error + Retry` (chỉ retry lớp lỗi) | PB-01.02 |
| Pure logic tổng hợp Documents toàn cục | `services/overviewDocumentsData.js` | `collectOverviewDocuments`, `compareOverviewDocuments`, `documentTarget`, `adaptOverviewDocument`, `mergeDocumentBatches`, `filterDocumentBatches`, `formatDocumentSize` | Giới hạn đồng thời `<= 4`, xác thực `classId`, kiểm tra lỗi độc lập không giả Empty, `AbortController` | PB-01.02 |
| Trang Home tổng hợp (`/home`, `B09`) | `pages/HomePage.jsx` | `default` (HomePage) | 100% API thật across lớp được phép: **Recent activity** (tối đa 15 theo `publishedAt ?? createdAt` & tie-break `STAB-09`, legacy `Created`, loại `DRAFT`) & **Upcoming deadlines** (tối đa 6 `PUBLISHED` có `deadline > serverTime`, Student loại `SUBMITTED`/`GRADED`), giờ `GMT+7`, thẻ `<Link>` chuột & bàn phím, `Loading`/`Empty`/`Error + Retry` | PB-01.03 |
| Pure logic tổng hợp Home toàn cục | `services/overviewHomeData.js` | `collectHomeSources`, `buildHomeOverview` | Tái dùng `projectStreamSource` & `sortStreamEvents` (`streamData.js`), fan-out pool chung `<= 4`, chỉ retry phần `(classId, source)` lỗi | PB-01.03 |
| Trang Results toàn cục (`/results`, `B10`) | `pages/ResultsPage.jsx` | `default` (ResultsPage) | 100% API thật, lọc lớp `?classId=`, `GMT+7`; **Student**: Quiz `SUBMITTED` (gồm `0` + `submitTime` từ `/attempts/{id}`) & Assignment có `ownSubmission` (`Awaiting grade` vs điểm kể cả `0`); **Teacher**: gọi `GET /classes/{id}/progress?type=quiz\|assignment&id=...` đọc trực tiếp `stats.completed`, `stats.eligible`, `stats.average` (`LP-01..04`, `null → "—"`, `0 → "0.00"`, cấm tự tính lại ở client) | PB-01.04 |
| Pure logic tổng hợp Results toàn cục | `services/overviewResultsData.js` | `collectStudentResults`, `buildStudentResults`, `collectTeacherResults`, `buildTeacherResults` | Giới hạn đồng thời `<= 4`, `AbortController`, chỉ retry phần lỗi, ném lỗi rõ khi thiếu `stats` | PB-01.04 |
| Dịch vụ tổng hợp toàn cục (API thật) | `services/overviewService.js` | `overviewService` (`getUserClasses`, `getResources`, `getDocuments`, `getHomeSources`, `getStudentResults`, `getTeacherResults`) | Không trang sản phẩm nào import dữ liệu mock (`mock/db.js` chỉ còn dùng cho `/demo-states` ở DEV) | PB-01.02..04 |

## PB-02 — Gói UI/UX Polish không đổi Schema (`G01, G03, G04, G05, G11-nhẹ, G12-nhẹ, G13`)

Đã hoàn tất triển khai và nghiệm thu `PB-02.01`..`PB-02.04` (`4/4 GATE` Đạt — khép Wave 2 `8/8 GATE`, đã chốt; [evidence/part-b.md](../evidence/part-b.md), [results.md](tests/part-b/results.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Logo cuộn về đầu trang & CTA Welcome (`G01`, `G03`) | `components/welcome/WelcomeNavbar.jsx`, `components/welcome/WelcomeFooter.jsx`, `components/Layout.jsx` | `default` (`WelcomeNavbar`, `WelcomeFooter`, `Layout`) | Bấm logo khi đang ở cùng route cuộn về `top: 0` (`smooth` mặc định, `auto` khi `prefers-reduced-motion: reduce`); **Get started** → `/register`, **Sign in** → `/login` | PB-02.01 |
| Đồng bộ Auth 100% tiếng Anh & Show/Hide mật khẩu (`G04`, `G05`) | `pages/RegisterPage.jsx`, `pages/LoginPage.jsx`, `styles/auth.css`, `public/assets/auth/hero.svg` | `default` (`RegisterPage`, `LoginPage`) | `RegisterPage` dùng chung `AuthSplitLayout` với `LoginPage`; `hero.svg` thay chữ tiếng Việt bằng tiếng Anh; 2 nút Show/Hide độc lập (`aria-label`/`aria-pressed`, chuột & bàn phím, không mất giá trị nhập); giữ nguyên `STAB-02` | PB-02.02 |
| Autofill Document Title & bỏ Sample Content giả (`G11-nhẹ`) | `components/documentFileSelection.js`, `components/class/DocumentsTab.jsx`, `components/DocumentPreviewModal.jsx`, `services/documentService.js` | `stripFileExtension`, `resolveDocumentTitleOnFileSelect`, `default` (`DocumentsTab`, `DocumentPreviewModal`) | Tự điền tiêu đề bỏ phần mở rộng cuối (`a.b.pdf → a.b`) chỉ khi trống hoặc chưa sửa tay; `DocumentPreviewModal` chỉ hiện metadata trung thực (`GMT+7`) + nút Download, gỡ hoàn toàn `getPreview`/`Sample Content` | PB-02.03 |
| Assignment `Save & Publish` chống tạo trùng & `GMT+7` (`G12-nhẹ`) | `components/class/assignmentSavePublish.js`, `components/class/AssignmentsTab.jsx` | `createSaveAndPublishCoordinator`, `gmt7DateTimeParts`, `resolveAssignmentDeadline`, `default` (`AssignmentsTab`) | Tạo Draft → lưu ngay `draftId` → Publish; lỗi Publish giữ form ở đúng Draft đó để lần bấm sau gọi `saveDraft` + `publishDraft` (0 bản ghi trùng), chặn double-submit, bảo toàn UTC microsecond & khóa `AS-09` | PB-02.04 |
| Quiz preset `Time Limit` & nhãn `GMT+7` trên card (`G13`) | `components/class/quizPresets.js`, `components/class/QuizzesTab.jsx`, `constants/strings.js` | `QUIZ_TIME_LIMIT_PRESETS`, `isQuizTimeLimitLocked`, `applyQuizTimeLimitPreset`, `isValidQuizTimeLimit`, `formatQuizDeadlineLabel`, `default` (`QuizzesTab`) | 5 nút preset `15/30/45/60/90` phút, nhập tay `1..180`, vô hiệu hóa theo khóa `QZ-11` (`isLocked`); card Quiz & Assignment hiển thị rõ nhãn `GMT+7` cạnh Deadline | PB-02.04 |


## PB-04 — G08: Hide lớp cá nhân, danh sách lớp ẩn & bố cục lớp

Đã hoàn tất triển khai và nghiệm thu `PB-04.01`..`PB-04.03` (`3/3 GATE` Đạt, đã chốt; [evidence/part-b.md](../evidence/part-b.md), [results.md](tests/part-b/results.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| API lớp học & ẩn/hiện cá nhân | `services/classService.js` | `classService` (`getClasses({ includeHidden, signal })`, `hideClass`, `unhideClass`, …) | Gọi `GET /classes?includeHidden=false\|true`, `POST /classes/{id}/hide` (`204`), `DELETE /classes/{id}/hide` (`204`); giữ nguyên `deleteClass` (`200` `CL-05`) | PB-04.02 |
| Pure logic phân tách Active/Hidden & cách ly phiên | `services/classVisibility.js` | `CLASS_VIEWS`, `getSessionScopeKey`, `createInitialVisibilityState`, `partitionClasses`, `getVisibleClasses`, `applyClassVisibilityChange`, `shouldAcceptVisibilityResponse`, `formatDescriptionPreview`, `resolveJoinClassOutcome`, `mapClassActionError` | `resolveJoinClassOutcome` ưu tiên `alreadyJoined` (`SUP-09`) và `hidden` (`KD-10`) của server. Tách Active vs Hidden, toggle Hide/Unhide bất biến, xóa sạch state & loại bỏ response cũ khi đổi tài khoản (`test/classVisibility.test.js` 10/10 PASS) | PB-04.02, SUP-09, QA-10 |
| Trang `/classes` với **Active classes** / **Hidden classes**, **Hide** / **Unhide** & Description gọn | `pages/ClassListPage.jsx`, `styles/classNames.css`, `constants/strings.js` | `default` (`ClassListPage`) | 100% tiếng Anh, 0 icon library, 0 mã hex ngoài token; thẻ lớp dùng `<div>` ngoài (tránh lồng `<button>` trong `<a>`), thao tác chuột & bàn phím (`Enter`), Description 2 dòng gọn + bảo toàn tên lớp 150 ký tự không khoảng trắng (`STAB-05`) ở `768`/`1280` | PB-04.02..03 |

## PB-05 — Notifications mở rộng (Sự kiện Teacher in-app & `Mark all as read`)

Đã hoàn tất triển khai và nghiệm thu `PB-05.01`..`PB-05.04` (`4/4 GATE` Đạt, đã chốt; [evidence/part-b.md](../evidence/part-b.md), [results.md](tests/part-b/results.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Trang thông báo thật cho cả Student & Teacher (`/notifications`) | `pages/NotificationsPage.jsx`, `styles/notifications.css` | `default` (`NotificationsPage`) | 100% tiếng Anh, 0 mã hex (`var(--color-*)`), 0 icon library (`AssetImage`: `nav-assignments`, `nav-members`); hiện unread pill + nút **Mark all as read** cho cả Student & Teacher (`disabled` khi `unreadCount === 0` hoặc đang xử lý, chặn double-click, giữ nguyên unread + báo lỗi tiếng Anh khi `500`), chuột & bàn phím, `AbortController` + guard scope phiên | PB-05.04 |
| Chuẩn hóa 7 loại thông báo, route `CLASS → /classes/{id}/members` & luồng `Mark all as read` | `services/notificationData.js` | `NOTIFICATION_TYPES` (7 loại), `NOTIFICATION_TARGET_KINDS` (`+CLASS`), `normalizeNotificationReadAllResponse`, `applyMarkAllReadResult`, `executeMarkAllReadFlow`, `buildNotificationTargetPath`, `mapNotificationActionError` | Hỗ trợ `ASSIGNMENT_SUBMITTED` (`Submission`) & `CLASS_MEMBER_JOINED` (`New Member`), bảo toàn `readAt` cũ tới microsecond, masking `UNAVAILABLE` cho Teacher & Student, ánh xạ lỗi `markAll` 100% tiếng Anh (`test/notificationData.test.js` 18/18 PASS) | PB-05.04 |
| Dịch vụ API Notifications mở rộng | `services/notificationService.js` | `notificationService` (`listNotifications`, `markAsRead`, `markAllAsRead`, `resolveTarget`) | Bổ sung `markAllAsRead({ signal })` gọi `PATCH /notifications/read-all` không truyền body, xác thực payload phản hồi `{ updatedCount, unreadCount, serverTime }` | PB-05.04 |

## PB-06 — Nhóm trạng thái nâng cao (`G07`), Tài khoản (`G06`), Preview/Batch Documents (`G11`) & Mobile `390×844` (`G02`)

Đã hoàn tất triển khai và nghiệm thu `PB-06.01`..`PB-06.04` (3 GATE Đạt, `GATE-PB-06-04` Đạt có ngoại lệ; đã chốt; [evidence/part-b.md](../evidence/part-b.md), [results.md](tests/part-b/results.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Pure logic lọc nhóm trạng thái nâng cao theo `serverTime` (`G07`) | `services/globalStatusFilter.js` | `getStatusFilterOptions`, `normalizeStatusFilter`, `buildGlobalFilterParams`, `parseServerTimestamp`, `isPastDueByServerTime`, `isAssignmentReadyToGrade`, `matchesStatusFilter`, `filterResourcesByStatus`, `countResourcesByStatus`, `collectReadyToGradeProgress` | Tính hoàn toàn từ `serverTime` UTC microsecond (0 `Date.now()`), Student (`All`/`Upcoming`/`Past due`/`Submitted / Returned`), Teacher (`All`/`Upcoming`/`Ready to grade` chỉ Assignment quá hạn có `submitted > graded` từ `LP-02..04` concurrency `<= 4` + `AbortController`/`Draft`/`Past due`), kết hợp lọc lớp & URL query (`test/globalStatusFilter.test.js` 4/4 PASS) | PB-06.01 |
| Thanh lọc lớp + trạng thái trên `/quizzes` & `/assignments` | `components/GlobalResourcesPage.jsx`, `services/overviewService.js`, `styles/globalResources.css` | `default` (`GlobalResourcesPage`), `overviewService.getReadyToGradeProgress`, `overviewService.getServerTime` | Đồng bộ `?classId=&status=` bền sau `F5`, hiển thị cột `Grading` cho Teacher Assignment, báo lỗi riêng + `Retry` nếu tải progress thất bại | PB-06.01 |
| **Switch account** & hoàn thiện `/profile` tiếng Anh (`G06`) | `components/AccountMenu.jsx`, `services/authService.js`, `pages/ProfilePage.jsx`, `constants/strings.js`, `hooks/unsavedChangesRegistry.js` | `default` (`AccountMenu`, `ProfilePage`), `authService.switchAccount`, `confirmUnsavedLeave` | Menu tài khoản 3 mục (`View profile`, `Switch account`, `Sign out`) hoạt động chuột & bàn phím (`ArrowUp/Down/Home/End/Escape`); **Switch account** / **Sign out** kiểm cảnh báo unsaved grading trước khi gọi `AU-03` logout (`KD-11`); `/profile` giữ bền thông báo đổi tên inline (`KD-04`) và ánh xạ 100% lỗi backend sang tiếng Anh (`test/authErrorHandling.test.js` 19/19 PASS) | PB-06.02, QA-04, QA-05, QA-11 |
| Preview `.txt`/`.pdf` thật & Upload nhiều Documents tuần tự (`G11`, `CR-DOC-ATTACH`) | `components/documentPreviewAndBatch.js`, `components/DocumentPreviewModal.jsx`, `components/class/DocumentsTab.jsx`, `components/AttachButton.jsx`, `services/documentService.js` | `getDocumentPreviewKind`, `mapDocumentPreviewError`, `createBlobUrlManager`, `mergeDocumentUploadSelection`, `validateBatchDocumentFiles`, `runSequentialDocumentBatchUpload`, `documentService.fetchDocumentBlob` | Preview blob qua JWT: `.txt` render React `<pre>` escape chống XSS (0 `dangerouslySetInnerHTML`), `.pdf` render `<iframe>` Blob URL + `URL.revokeObjectURL` khi đóng/unmount, `.docx` metadata + Download (0 sample giả), `403` không logout; Upload nhiều file cộng dồn qua nhiều lần bấm `Attach` (`CR-DOC-ATTACH`: từ chối file lỗi giữ nguyên danh sách cũ + báo lỗi ngay dưới `Attach`, bỏ qua bản trùng `name+size+lastModified`, khóa `Attach` khi hiện `batchReport`, `Edit Document` giữ nguyên 1 file replace) & tải lên tuần tự (`test/documentPreviewAndBatch.test.js` 10/10 PASS) | PB-06.03, CR-DOC-ATTACH |
| Responsive Mobile `390×844` & Sidebar Drawer (`G02`) | `components/Layout.jsx`, `pages/ClassDetailPage.jsx`, `styles/app.css`, `styles/globalResources.css`, `index.css` | `default` (`Layout`) | Riêng `<= 767px`: Sidebar chuyển thành off-canvas drawer có nút `Menu` (`aria-expanded`/`aria-controls`), đóng bằng nút Close/backdrop/`Escape` (trả focus về `Menu`) & tự đóng khi đổi route; bảng cuộn ngang gọn trong `.table-card`; bảo toàn 100% `768`/`1105`/`1920` (đo 68/68 ô không cuộn ngang ở cấp trang). **Đạt có ngoại lệ:** còn `UI-03`, `UI-06`, `UI-10`, tạm hoãn theo `RMK-D-04` | PB-06.04 |

## Giai đoạn B — Port chọn lọc UI từ `origin/feature/UI-prototype_01` (`c89755a`)

Port có chọn lọc sang nhánh `feat/ui-port-prototype01` (nền `d1b3eb5`, `0` sửa Backend/schema/dependencies; giữ nguyên toàn bộ logic API thật, phân quyền và sửa lỗi `STAB`/`PART-B`/`RMK`/`SUP`/`QA`; `npm run test:all` **188/188 PASS**; [evidence/ui.md](../evidence/ui.md)):

| Chức năng | File | Export | Ghi chú | Step |
|---|---|---|---|---|
| Typography & Token nâng tương phản + Welcome/Motion/Mascot | `styles/fonts.css`, `styles/tokens.css` | CSS vars (`--color-text*`, `--color-violet*`, `--color-pink*`, `--color-chip-*-text`, `--mascot-*`, `--ease-spring`, `--dur-intro`) | `Plus Jakarta Sans` + `JetBrains Mono` tự phục vụ từ `public/assets/fonts`, không gọi máy chủ ngoài (`KT-025`; fallback `system-ui`/`ui-monospace`); 0 mã hex ngoài `tokens.css`; màu phụ tím/hồng giới hạn trong Welcome `/` | Phase B UI Port, KT-025 |
| Trang Welcome v2 (`/`) & nền WebGL shader | `pages/WelcomePage.jsx`, `components/welcome/{HeroShaderBackground,IntroVideo,WelcomeHero,WelcomeNavbar,TestimonialsMarquee,TestimonialAvatar,TestimonialCard,FigureShowcase,StatementSection,BenefitsPanel,FeaturesPanel,TutorialRows,Faq,WelcomeFooter,FooterWordmark,DrawnUnderline,FloatingChip}.jsx`, `styles/{welcome-v2,figures}.css` | `default` mỗi component | Giữ `authService.subscribe` (`KD-05`), bỏ lặp chữ `LearnClass` (`AC-RMK-07`), logo cuộn đầu trang tôn trọng reduced-motion (`G01`/`G03`), 24 lời chứng thực dùng vòng tròn chữ cái đầu tên (`KT-006`/`D5`, 0 ảnh chân dung thật), 6 video thực tế (`media-intro` + 5 `TutorialRows`), `IntroVideo` phát sớm (`preload="auto"`, `threshold={0.05}`), `HeroShaderBackground` bọc `rAF` cho `ResizeObserver` (`0` console warning) | Welcome v2.3, Phase B UI Port, KT-006 |
| 5 figure động HTML/CSS khớp giao diện LearnClass thật cho `FigureShowcase` | `components/welcome/figures/{WeeklyClasses,QuickQuizzes,HomeworkProjects,ExamReview,ProgressCheckins}Figure.jsx`, `styles/figures.css` | `default` mỗi figure | Chuyển mượt 5 cảnh gắn cuộn trên Welcome v2, 100% token CSS (0 hex/rgb), không dùng ảnh bên ngoài hay chữ tiếng Việt | Welcome v2.3, Phase B UI Port |
| Bộ motion & lịch cuộn dùng chung | `components/motion/{SplitText,StagedReveal,Typewriter}.jsx`, `hooks/usePinnedSteps.js`, `utils/scrollScheduler.js`, `styles/motion.css` | `default` / `usePinnedSteps` / `subscribeScroll` | Tôn trọng đầy đủ `prefers-reduced-motion: reduce`; `RouteTransitions` chủ động **bỏ qua** do xung đột `useUnsavedChangesGuard` (`KD-11`) | Phase B UI Port |
| Hiệu ứng hover con trỏ `PointerFx` (giới hạn phạm vi an toàn; ui-spec §4.8) | `components/motion/PointerFx.jsx`, `styles/pointer-fx.css` | `default` (`PointerFx`) | Chỉ áp dụng ánh sáng hover cho nút trong `.welcome-page` và `[data-fx]` opt-in; gỡ dịch chuyển `6px` toàn cục trên `.btn` để không làm lệch nút trong app sau đăng nhập | Phase B UI Port |
| Linh vật Mèo cam tương tác (`FE-MO-03`) | `constants/mascot.js`, `context/MascotContext.jsx`, `hooks/{useMascotBrain,useMascotSection}.js`, `components/mascot/{CatSvg,Mascot,MascotEffects}.jsx`, `styles/mascot.css` | `MascotProvider`, `useMascot`, `default` (`Mascot`, `CatSvg`, `MascotStage`), `getSectionFromPathname` | Gắn trong `App.jsx`; ẩn hoàn toàn trên `/login`, `/register` và lúc làm Quiz (`QuizTakeView` `data-quiz-taking="true"`); trên Welcome (`/`), ẩn ở Hero & IntroVideo, bò lững thững vào tại `#testimonials` (`stroll-in` 2.2s) và bò ra khi cuộn ngược lên (`stroll-out` 1.7s); kích hoạt `mascot.play('assign')` / `mascot.play('submit')` sau API thành công ở `AssignmentsTab.jsx`; trong ứng dụng chỉ hiện khi neo được vào sidebar (`isMascotHidden`, `MASCOT_DOCK_QUERY`, `FE-D-36`, `PM-06`); đặc tả ở [ui-spec](ui-spec.md) §4.7, test `test/mascotAndWelcome.test.js` | Welcome v2.3, Phase B UI Port, `PM-06` |
| Theo dõi media query trong React | `hooks/useMediaQuery.js` | `useMediaQuery(query)` | Cập nhật khi đổi kích thước cửa sổ; dùng cho điều kiện neo linh vật | `PM-06` |
| Nâng cấp nền & hiệu ứng thẻ Auth (`RMK-04` nguyên vẹn) | `components/AuthSplitLayout.jsx`, `styles/auth.css`, `public/assets/auth/hero-a.jpg` | `default` (`AuthSplitLayout`) | Ảnh nền `hero-a.jpg` sắc nét + thẻ kính `mo-intro`; giữ nguyên `padding-right: 72px` mật khẩu, 2 nút `Show/Hide` ở `/register`, 100% tiếng Anh | Phase B UI Port |
