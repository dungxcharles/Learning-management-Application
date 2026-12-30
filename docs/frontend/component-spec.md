# LearnClass Frontend — Đặc tả Kiến trúc & Hợp đồng Component (Component Specification)

**Mã tài liệu:** `FE-SDD-03` · **Phiên bản:** `v2.2` · **Bước SDD:** Bước 3 (*Component Specification*)  
**Lịch sử chốt đặc tả trước triển khai:** `v1.0` (14/11/2026 — Primitives, Layout, Core Class Tabs & Hooks nền) → `v1.2` (07/12/2026 — `STAB` `AccountMenu`, `DocumentRowMenu`, `GlobalResourcesPage`, `StreamTab`, `NotificationsPage`) → `v2.0` (27/12/2026 — `PART-B` `HomePage`, `OverviewDocumentsPage`, `ResultsPage`, `DocumentPreviewModal`, `AssignmentSubmissionsView` direct grading) → `v2.1` (29/12/2026 — `RMK` `Breadcrumb`, `Modal` focus guard, Welcome v2/Motion/Mascot, `useScreenGuard`, `useUnsavedChangesGuard`) → `v2.2` (30/12/2026 — `MediaSlot` v2.3 & `useItemSpotlight`)  
**Tệp thực thi chuẩn:** `frontend/src/components/**` · `frontend/src/pages/**` · `frontend/src/hooks/**` · `frontend/src/context/**` · [docs/ui-index.md](../ui-index.md)

---

## 1. Cây Kiến trúc Thư mục Frontend (`frontend/src/`) & Quy ước Tách tầng

```text
frontend/src/
├── main.jsx, App.jsx, routes.jsx, index.css
├── api/
│   └── axios.js                              # HTTP client /api/v1 & session/error interceptors
├── assets/
│   └── manifest.js                           # Bảng ánh xạ slot -> đường dẫn file trong public/assets/
├── constants/
│   ├── strings.js                            # 100% chuỗi hiển thị tiếng Anh
│   ├── sampleTestimonials.js                 # 24 lời chứng thực mẫu (FE-D-08)
│   └── mascot.js                             # Cấu hình hành vi & thoại Mascot
├── context/
│   ├── ToastContext.jsx                      # Quản lý hàng đợi Toast toàn cục
│   └── MascotContext.jsx                     # Quản lý trạng thái & hiệu ứng Mascot
├── hooks/
│   ├── useDocumentTitle.js                   # Đặt tiêu đề tab trình duyệt
│   ├── useInView.js                          # IntersectionObserver dùng chung
│   ├── usePrefersReducedMotion.js            # Theo dõi prefers-reduced-motion
│   ├── useMediaQuery.js                      # Theo dõi media query (MASCOT_DOCK_QUERY)
│   ├── usePinnedSteps.js                     # Ghim bước theo cuộn cho FigureShowcase
│   ├── useItemSpotlight.js                   # Hiệu ứng Jump & Fast Pop Spotlight (FE-STR-01)
│   ├── useScreenGuard.js                     # Kiểm người dùng còn ở màn đã bấm gửi (KT-003)
│   ├── useUnsavedChangesGuard.js             # Hỏi trước khi rời màn khi còn dữ liệu chưa lưu
│   ├── unsavedChangesRegistry.js             # Registry toàn cục cho Switch account / Sign out
│   ├── useMascotBrain.js                     # Máy trạng thái hành vi nhàn rỗi/chuột của Mascot
│   └── useMascotSection.js                   # Ánh xạ route hiện tại sang vùng của Mascot
├── components/
│   ├── [Common Primitives & Feedback]
│   │   ├── AssetImage.jsx, MediaSlot.jsx, AttachButton.jsx, FileChip.jsx
│   │   ├── StatusBadge.jsx, Loading.jsx, EmptyState.jsx, FieldError.jsx
│   │   ├── Modal.jsx (+ modalBehavior.js), ConfirmModal.jsx
│   │   ├── Toast.jsx (+ toastPlacement.js), ErrorBoundary.jsx
│   │   └── PagePanel.jsx, PageHeader.jsx
│   ├── [Layout, Navigation & Auth Shell]
│   │   ├── Layout.jsx, AccountMenu.jsx, Breadcrumb.jsx (+ breadcrumbTrail.js)
│   │   ├── TabStrip.jsx, AuthSplitLayout.jsx, GlobalResourcesPage.jsx
│   ├── [Document Components]
│   │   ├── DocumentList.jsx, DocumentRowMenu.jsx (+ documentMenuPosition.js)
│   │   ├── DocumentPreviewModal.jsx (+ documentPreviewAndBatch.js, documentFileSelection.js)
│   ├── class/                                # Nghiệp vụ 6 tab trong lớp + Pure Coordinators
│   │   ├── StreamTab.jsx, DocumentsTab.jsx, DocumentLinkedView.jsx
│   │   ├── QuizzesTab.jsx (+ quizSave.js, quizEditPolicy.js, quizPresets.js)
│   │   ├── QuizLinkedView.jsx
│   │   ├── QuizTakeView.jsx (+ quizTimer.js, quizAutosaveQueue.js, quizDraftStorage.js, quizSubmitSnapshot.js)
│   │   ├── QuizResultView.jsx (+ quizResultAdapter.js)
│   │   ├── AssignmentsTab.jsx (+ assignmentSavePublish.js)
│   │   ├── AssignmentSubmissionsView.jsx, MembersTab.jsx, ProgressTab.jsx
│   ├── welcome/                              # Trang giới thiệu Welcome v2
│   │   ├── HeroShaderBackground.jsx, WelcomeNavbar.jsx, WelcomeHero.jsx
│   │   ├── FloatingChip.jsx, DrawnUnderline.jsx, IntroVideo.jsx
│   │   ├── TestimonialsMarquee.jsx, TestimonialCard.jsx, TestimonialAvatar.jsx
│   │   ├── FigureShowcase.jsx, StatementSection.jsx, BenefitsPanel.jsx
│   │   ├── FeaturesPanel.jsx, TutorialRows.jsx, Faq.jsx, WelcomeFooter.jsx, FooterWordmark.jsx
│   │   └── figures/                          # 5 figure động HTML/CSS
│   │       └── {WeeklyClasses,QuickQuizzes,HomeworkProjects,ExamReview,ProgressCheckins}Figure.jsx
│   ├── mascot/                               # Linh vật mèo cam SVG (FE-D-25)
│   │   └── Mascot.jsx, CatSvg.jsx, MascotEffects.jsx
│   └── motion/                               # Bộ chuyển động dùng chung
│       └── SplitText.jsx, StagedReveal.jsx, Typewriter.jsx, PointerFx.jsx
├── pages/                                    # 18 trang container gắn vào routes.jsx
│   ├── WelcomePage.jsx, LoginPage.jsx, RegisterPage.jsx, ProfilePage.jsx
│   ├── HomePage.jsx, NotificationsPage.jsx, ClassListPage.jsx, ClassDetailPage.jsx
│   ├── OverviewDocumentsPage.jsx, OverviewQuizzesPage.jsx, OverviewAssignmentsPage.jsx, ResultsPage.jsx
│   └── UnauthorizedPage.jsx, ForbiddenPage.jsx, NotFoundPage.jsx, ConflictPage.jsx, NetworkErrorPage.jsx, DemoStatesPage.jsx
├── services/                                 # Tầng gọi API & Pure Domain Logic (xem technical-spec.md)
├── styles/                                   # 13 file CSS thuần dùng 100% biến tokens.css
├── utils/                                    # Hàm tiện ích thuần (dateTime, formatScore, scoreTone, networkError...)
└── mock/db.js                                # Chỉ phục vụ DemoStatesPage ở chế độ DEV
```

**Nguyên tắc kiến trúc Component:**
1. **Tách Presentation (`.jsx`) và Pure State Logic (`.js`):** Các logic dễ sai (focus trap Modal, đo vị trí Toast/RowMenu, timer/autosave/submit Quiz, khóa sửa, Save & Publish) được tách thành hàm thuần `.js` để unit test bằng `node:test` đạt độ tin cậy tuyệt đối.
2. **Cấm gọi API hoặc mock trực tiếp từ JSX:** Component chỉ gọi `src/services/*` hoặc nhận callback từ container cha.
3. **Không chữ cứng, không màu cứng, không icon ngoài:** Chữ từ `STRINGS`, màu từ `tokens.css`, biểu tượng qua `AssetImage`.

---

## 2. Đặc tả Nhóm Component Dùng chung (`Common UI Primitives & Feedback`)

### 2.1. `AssetImage` (`components/AssetImage.jsx`)
- **Props:**
  | Prop | Kiểu | Bắt buộc | Mặc định | Đặc tả |
  |---|---|:---:|---|---|
  | `slot` | `string` | Có | — | Khóa trong `ASSET_MANIFEST` (`src/assets/manifest.js`). |
  | `alt` | `string` | Không | `''` | Văn bản thay thế tiếng Anh (`alt=""` cho ảnh trang trí). |
  | `width` / `height` | `number \| string` | Không | Theo manifest | Kích thước hiển thị (px hoặc `%`). |
  | `className` / `style` | `string` / `object` | Không | `''` / `{}` | Lớp CSS và style bổ sung. |
- **States:** `Loaded` (render `<img>` `object-fit: contain`), `Missing / Error` (render khung nét đứt đúng kích thước để không vỡ bố cục; ở `DEV` hiện tên `slot`).
- **A11y & Invariant:** Khi thiếu ảnh đặt `role={alt ? 'img' : 'presentation'}`; `sourceRules.test.js` kiểm 100% slot có file thật trên đĩa.

### 2.2. `MediaSlot` (`components/MediaSlot.jsx`)
- **Props:** `slot` (bắt buộc), `className`, `style`, `title`, `ariaLabel`, `isActive` (`true`), `controls` (`true`), `autoPlay` (`true`), `preload`, `objectFit` (`'contain'`), `placeholderText`, `onUserInteract`, `threshold` (`0.3`).
- **States:** `Playing` (tự phát khi vào viewport qua `IntersectionObserver`), `User Paused` (click giữa để dừng/phát, hiện badge kính mờ), `Hover Scrub` (hiện thanh tua cam ở đáy, kéo/bấm để tua), `Error/Missing` (khung nét đứt giữ tỉ lệ).
- **A11y & Keyboard:** Không dùng native browser controls; hỗ trợ `Space`/`Enter` để Play/Pause, `ArrowLeft`/`ArrowRight` để tua ±2 giây; `IntroVideo` bổ sung phím `F` toàn màn hình.

### 2.3. `AttachButton` (`components/AttachButton.jsx`) & `FileChip` (`components/FileChip.jsx`)
- **`AttachButton` Props:** `file`, `existingFileName`, `onSelect`, `onSelectMany`, `onValidationChange`, `onRemove`, `accept` (`'.pdf,.docx,.txt'`), `maxSizeMB` (`10`), `multiple`, `disabled`, `label`, `helperText`.
- **`FileChip` Props:** `filename` (`''`), `size`, `onRemove`, `onDownload`, `className`. Export thêm helper `getFileSlot(filename)` ánh xạ `.pdf → ui-file-pdf`, `.docx/.doc → ui-file-docx`, còn lại `ui-file-txt`.
- **States:** `Empty` (nút chọn file toàn chiều rộng), `Selected` (hiện `FileChip` + nút gỡ/tải), `Invalid` (báo lỗi định dạng/dung lượng > 10 MB qua `documentFileSelection.js`), `Disabled` (khóa khi đang upload hoặc bài đã khóa).

### 2.4. `StatusBadge` (`components/StatusBadge.jsx`)
- **Props:** `status` (`string`, bắt buộc), `className` (`''`).
- **Ánh xạ biến thể màu + chữ (`Spec §9.5`):**
  - `success`: `Published`, `Graded`, `Completed`, `Correct`
  - `warning`: `Not Started`, `Not Submitted`, `To complete`, `Waiting for submission`
  - `danger`: `Expired`, `Missing`, `Not completed`, `Incorrect`
  - `info`: `Submitted`, `In Progress`
  - `neutral`: `Draft` (và mặc định)
- **Invariant:** Không trả về gì nếu `status` rỗng; luôn hiển thị chữ rõ ràng kết hợp màu nền/viền/chữ.

### 2.5. `Loading` (`components/Loading.jsx`), `EmptyState` (`components/EmptyState.jsx`), `FieldError` (`components/FieldError.jsx`)
- **`Loading`:** Props `{ size = 18, label = STRINGS.common.processing }`. Render vòng quay CSS thuần `.pure-spinner` trong `role="status" aria-live="polite"`.
- **`EmptyState`:** Props `{ message = STRINGS.common.noData, slot = 'empty-classes', action = null, variant = 'default' }`. `variant="hero"` dùng ảnh `240×240` cho `/classes` rỗng (`FE-D-20`); `variant="default"` dùng `160×160` cho tab/danh sách rỗng.
- **`FieldError`:** Props `{ message, id }`. Khi có `message` render `<p id={id} role="alert">` màu `--color-danger` kèm `AssetImage slot="ui-warning"` (không glyph). Ô nhập liên kết qua `aria-describedby={id}`.

### 2.6. `Modal` (`components/Modal.jsx` + `modalBehavior.js`) & `ConfirmModal` (`components/ConfirmModal.jsx`)
- **`Modal` Props:**
  | Prop | Kiểu | Bắt buộc | Mặc định | Đặc tả |
  |---|---|:---:|---|---|
  | `labelledBy` | `string` | Có | — | `id` của tiêu đề hộp thoại (`aria-labelledby`). |
  | `className` | `string` | Không | `''` | Lớp tùy biến kích thước modal (ví dụ preview modal rộng). |
  | `busy` | `boolean` | Không | `false` | Khi `true`, **khóa tuyệt đối** đóng bằng `Escape`, bấm nền hoặc Cancel. |
  | `onClose` | `() => void` | Có | — | Callback đóng modal khi `canDismissModal` cho phép. |
  | `initialFocusRef` | `RefObject` | Không | `undefined` | Phần tử ưu tiên focus khi mở; mặc định chọn ô nhập đầu tiên hoặc nút đầu tiên. |
  | `children` | `ReactNode` | Có | — | Nội dung modal. |
- **`ConfirmModal` Props:** `{ open, title, message, confirmLabel, cancelLabel, danger = false, onConfirm, onCancel, loading = false }`.
- **States & A11y (`KT-012`, `KT-003`):** Mở chỉ khi `open === true`; `ConfirmModal` luôn đưa focus vào nút `Cancel` để tránh nhấn nhầm `Enter`; `Tab`/`Shift+Tab` xoay vòng trong modal (`getTabTarget`); khi nút đang focus bị `disabled` lúc gửi thì `getFocusRecovery` giữ focus ở lại dialog; đóng modal trả focus về `openerRef`.

### 2.7. `Toast` (`components/Toast.jsx`, `context/ToastContext.jsx`, `toastPlacement.js`)
- **Props / Context:** `ToastProvider` cung cấp `useToast() => { showToast({ type: 'success'|'error'|'info', message, duration = 4000 }) }`.
- **States:** `Hidden`, `Visible` (tự đóng sau `duration`), `Lifted` (`measureToastLift` kiểm tra mỗi 200ms và đẩy `marginBottom` lên nếu trùng nút hành động phía dưới, `PM-05`).
- **A11y:** `role="alert"`, kèm badge chữ tiếng Anh (`Success`/`Error`/`Info`) và nút đóng dùng `AssetImage slot="ui-close"`.

### 2.8. `ErrorBoundary` (`components/ErrorBoundary.jsx`), `PagePanel` (`components/PagePanel.jsx`), `PageHeader` (`components/PageHeader.jsx`)
- **`ErrorBoundary`:** Class component bọc nội dung từng tab lớp học; bắt lỗi render và hiện màn khôi phục với nút `Reload tab`.
- **`PagePanel`:** Khung thẻ trắng nền `--color-bg` trên nền trang `--color-surface` (`FE-D-13`), nhận `{ children, className }`.
- **`PageHeader`:** Props `{ title, subtitle, onBack, backTo, actions, className }`. Hiển thị nút quay lại tùy chọn, tiêu đề/phụ đề và vùng nút hành động bên phải.

---

## 3. Đặc tả Nhóm Khung Ứng dụng & Điều hướng (`Layout, Navigation & Auth Shell`)

| Component & File | Props / Exports | States & Hành vi cốt lõi | A11y & Keyboard |
|---|---|---|---|
| **`Layout`** (`components/Layout.jsx`) | Không nhận prop (render `<Outlet />`) | Desktop `>= 1024px`: Sidebar cố định `240px` gồm 7 mục cố định (`Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`). Tablet `768..1023px`: thanh nav ngang. Mobile `<= 767px`: Drawer mở bằng nút `Menu`, tự đóng khi đổi route hoặc mở rộng màn hình `>= 768px`. Bấm Logo ở `/classes` cuộn về đầu trang (`G01`). | `aria-label="Sidebar navigation"`, `aria-current="page"`, nút `Menu` có `aria-expanded`/`aria-controls`, `Escape` đóng Drawer và trả focus về nút `Menu`. |
| **`AccountMenu`** (`components/AccountMenu.jsx`) | Không nhận prop (đăng ký `authService.subscribe`) | Hiện vòng tròn chữ cái đầu + Display Name + Role. 3 mục: `View profile`, `Switch account`, `Sign out`. `Switch account`/`Sign out` gọi `confirmUnsavedLeave()` trước khi gọi `authService.logout()` (`KD-11`). Khóa thao tác khi đang `signingOut`. | Hỗ trợ đầy đủ `ArrowUp`, `ArrowDown`, `Home`, `End`, `Escape`, bấm ngoài để đóng. |
| **`Breadcrumb`** (`components/Breadcrumb.jsx` + `breadcrumbTrail.js`) | `{ items = [], className = '' }`; helper `buildClassBreadcrumbTrail`, `getTabLabel` | Dựng chuỗi điều hướng phân cấp cho lớp và màn con (`Classes / <Class> / <Tab> / [Sub-view]`, `UI-09`). Mục cuối hiển thị dạng văn bản hiện hành. | `<nav aria-label="Breadcrumb">`, mục cuối có `aria-current="page"`. |
| **`TabStrip`** (`components/TabStrip.jsx`) | `{ tabs, activeTab, onChange, className }` | Dải tab ngang có gạch chân màu `--color-accent`, cho phép cuộn ngang nội bộ khi hẹp (`ui-spec §4.6`). | `role="tablist"`, mỗi tab `role="tab"` + `aria-selected`. |
| **`AuthSplitLayout`** (`components/AuthSplitLayout.jsx`) | `{ children }` | Ảnh `auth-hero` phủ kín nền (`z-index: 0`), lưới 2 cột đặt thẻ kính mờ `.auth-form-card` bên phải (`FE-D-18`). | Lớp ảnh nền gắn `aria-hidden="true"`. |
| **`GlobalResourcesPage`** (`components/GlobalResourcesPage.jsx`) | `{ kind: 'quizzes' \| 'assignments', title }` | Dùng chung cho `/quizzes` và `/assignments`. Đồng bộ URL `?classId=&status=`; fan-out API thật; trạng thái `Loading / Full Error / Partial Error + Retry / Empty / Success`; xử lý `403` tự tải lại danh sách lớp. | `role="status"` khi tải, `role="alert"` khi lỗi, nút lọc trạng thái có `aria-pressed` / focus ring rõ. |

---

## 4. Đặc tả Nhóm Component Nghiệp vụ Lớp học & Tài liệu

| Component & File | Helper thuần đi kèm | Trách nhiệm & Các trạng thái bắt buộc |
|---|---|---|
| **`DocumentList`** (`components/DocumentList.jsx`) | — | Bảng danh sách tài liệu của lớp; gắn `FileChip`, thời gian `GMT+7`, nút `Preview`/`Download` (Student) hoặc `DocumentRowMenu` (Teacher), hỗ trợ class highlight hàng spotlight (`FE-STR-01`). |
| **`DocumentRowMenu`** (`components/DocumentRowMenu.jsx`) | `documentMenuPosition.js` (`getDocumentMenuPosition`) | Menu thao tác `Preview / Edit / Download / Delete` render qua portal `document.body` với `position: fixed` theo viewport, tự lật lên khi sát đáy, tự đóng khi cuộn ngoài menu (`STAB-05`). |
| **`DocumentPreviewModal`** (`components/DocumentPreviewModal.jsx`) | `documentPreviewAndBatch.js`, `documentFileSelection.js` | Modal xem trước tài liệu qua JWT Blob: `.txt` render `<pre>` (0 `dangerouslySetInnerHTML`), `.pdf` render `<iframe>` Blob URL (tự `revokeObjectURL` khi đóng), `.docx` hiện metadata `GMT+7` + nút `Download`. |
| **`DocumentLinkedView`** (`components/class/DocumentLinkedView.jsx`) | — | Component hỗ trợ hiển thị/điều hướng liên kết sâu tài liệu trong lớp (giữ tương thích luồng điều hướng tài liệu). |
| **`StreamTab`** (`components/class/StreamTab.jsx`) | `services/streamData.js` | Luồng hoạt động chỉ đọc (`FE-D-11`), sắp theo `publishedAt ?? createdAt` (`STAB-09`); bấm mục Document/Quiz điều hướng kèm query kích hoạt Spotlight. |
| **`DocumentsTab`** (`components/class/DocumentsTab.jsx`) | `documentFileSelection.js`, `documentPreviewAndBatch.js`, `useItemSpotlight` | Quản lý tài liệu trong lớp: upload đơn hoặc nhiều file tuần tự báo kết quả từng file, autofill tiêu đề bỏ đuôi mở rộng cuối, sửa/thay file, xác nhận xóa, xử lý mất phản hồi upload (`KT-003`), chạy Fast Pop Spotlight khi mở `?documentId=`. |
| **`QuizzesTab`** (`components/class/QuizzesTab.jsx`) | `quizSave.js`, `quizEditPolicy.js`, `quizPresets.js`, `useItemSpotlight` | Danh sách Quiz + Trình soạn thảo Quiz của Teacher: 5 preset `Time Limit`, lưu Quiz+câu hỏi chống trùng (`SUP-16`), khóa sửa/chỉ gia hạn sau Attempt đầu (`QZ-11`), tải lại sau `409`, chạy Fast Pop Spotlight khi mở `?quizId=`. |
| **`QuizLinkedView`** (`components/class/QuizLinkedView.jsx`) | — | Xử lý liên kết sâu `?quizId=` kiểm tra `classId`/quyền và đọc metadata trước khi cho hành động. |
| **`QuizTakeView`** (`components/class/QuizTakeView.jsx`) | `quizTimer.js`, `quizAutosaveQueue.js`, `quizDraftStorage.js`, `quizSubmitSnapshot.js` | Giao diện làm Quiz 1 câu/màn + lưới câu hỏi đánh số; gắn `data-quiz-taking="true"` ẩn Mascot; đếm ngược theo `serverTime`; autosave tuần tự + khôi phục nháp; nộp thủ công hoặc tự thu khi hết giờ; đối chiếu trạng thái khi mất phản hồi mạng (`PM-02`). |
| **`QuizResultView`** (`components/class/QuizResultView.jsx`) | `quizResultAdapter.js` | Kết quả Quiz cho Student (ẩn đáp án chi tiết trước Deadline theo `QZ-10`) và bảng danh sách Attempt cho Teacher có nút `View` thật trên từng hàng và trả focus khi quay lại (`KT-004`). |
| **`AssignmentsTab`** (`components/class/AssignmentsTab.jsx`) | `assignmentSavePublish.js` | Danh sách & Form Assignment cho Teacher (`Save Draft` / `Save & Publish` chống tạo trùng `PB-02.04`, khóa sửa theo `AS-09`, phát `mascot.play('assign')` đúng 1 lần khi Publish thành công `PM-09`) + Chi tiết/Nộp/Thay file cho Student (phát `mascot.play('submit')`). |
| **`AssignmentSubmissionsView`** (`components/class/AssignmentSubmissionsView.jsx`) | `services/assignmentGrading.js`, `useUnsavedChangesGuard` | Bảng bài nộp & chấm điểm trực tiếp từng dòng của Teacher (`CR 1c5194f`), gửi `fileVersion`, khóa chấm trước Deadline, polling không chồng request, cảnh báo rời trang khi còn điểm chưa lưu (`SUP-19`). |
| **`MembersTab`** (`components/class/MembersTab.jsx`) | — | Danh sách học sinh của lớp (chỉ Teacher), ngày tham gia `GMT+7`, xóa thành viên qua `ConfirmModal` tuân thủ điều kiện `CL-04`. |
| **`ProgressTab`** (`components/class/ProgressTab.jsx`) | `services/progressService.js`, `quizProgress.js`, `assignmentProgress.js`, `progressPolling.js` | Bộ chọn Quiz/Assignment đồng bộ `?type=&id=` (`AUD-04`), 6 thẻ KPI đọc trực tiếp `stats` từ server co giãn `@container` (`KT-016`), polling 5s giữ số liệu khi lỗi mạng tạm thời (`KT-011`). |

---

## 5. Đặc tả Nhóm Welcome v2, Motion & Mascot

### 5.1. Welcome v2 (`components/welcome/**`)
- **Cấu trúc lắp ráp trong `WelcomePage.jsx`:** `HeroShaderBackground` (WebGL + fallback tĩnh `PM-08`), `WelcomeNavbar` (sticky 3 vùng, tự ẩn khi `IntroVideo` phóng to `scale >= 0.88`), `IntroVideo` (nhận prop `hero={<WelcomeHero />}` chứa 6 `FloatingChip` & `DrawnUnderline`, phóng to/thu nhỏ đối xứng `0.45 → 1.00 → 0.45`), `TestimonialsMarquee` (lắp 24 `TestimonialCard` + `TestimonialAvatar` fallback vòng tròn initials), `FigureShowcase` (ghim 5 bước bằng `usePinnedSteps` đi cùng 5 figure HTML/CSS thuần 100% token: `WeeklyClassesFigure`, `QuickQuizzesFigure`, `HomeworkProjectsFigure`, `ExamReviewFigure`, `ProgressCheckinsFigure`), `StatementSection` (`variant="setup" | "roles"`), `BenefitsPanel` (3 lợi ích), `FeaturesPanel` (lưới 3×2), `TutorialRows` (5 hàng video `MediaSlot`, `overflow-x: clip` `PM-10`), `Faq` (accordion 8 câu `<button aria-expanded>`), `WelcomeFooter` & `FooterWordmark`.

### 5.2. Bộ Motion (`components/motion/*.jsx`)
- **`SplitText`:** Tách chữ để vào từng ký tự/từ theo `--letter-stagger`; tắt hoàn toàn khi reduced-motion.
- **`StagedReveal`:** Hiện phần tử lần lượt theo `useInView` và `--stagger`; hiện ngay khi reduced-motion.
- **`Typewriter`:** Hiệu ứng gõ tiêu đề bước trong `FigureShowcase`; hiện toàn văn ngay khi reduced-motion.
- **`PointerFx`:** Vệt sáng theo con trỏ, hút nhẹ nút `Get started`, nghiêng thẻ Benefits/Features; chỉ hoạt động với `(hover: hover) and (pointer: fine)` trong `.welcome-page` và phần tử có `data-fx`, bỏ qua `[data-fx="off"]` (`FE-D-22`).

### 5.3. Hệ thống Linh vật Mèo cam (`context/MascotContext.jsx`, `components/mascot/*.jsx`)
- **`MascotProvider` & `useMascot()`:** Cung cấp trạng thái ẩn/hiện (`hidden`, `toggleHidden`) và hàm kích hoạt hiệu ứng `play('assign' | 'submit')` (không phát và không phát bù khi đang ẩn).
- **`Mascot`:** Tự ẩn hoàn toàn trên `/login`, `/register`, khi đang làm Quiz (`data-quiz-taking="true"`), các trang lỗi và trên màn app không thỏa `MASCOT_DOCK_QUERY` (`width >= 1024px && height >= 580px`, `FE-D-36`, `PM-06`). Trên Welcome (`/`), bò vào tại `#testimonials` (`stroll-in` 2.2s) và bò ra khi cuộn lên (`stroll-out` 1.7s).
- **`CatSvg` & `MascotEffects`:** Đồ họa SVG linh vật dùng biến `--mascot-*` (`FE-D-25`) và hiệu ứng nhãn `Assigned!` / `Turned in!` tự tắt sau `3.5s` hoặc khi nhấn `Escape`.

---

## 6. Đặc tả Hệ thống Custom Hooks (`src/hooks/*.js`)

| Hook / Module | Chữ ký hàm | Vòng đời & Nhiệm vụ |
|---|---|---|
| `useDocumentTitle` (`hooks/useDocumentTitle.js`) | `(title) => void` | Đặt `document.title` thành `<title> — LearnClass` hoặc `LearnClass` nếu rỗng. |
| `useInView` (`hooks/useInView.js`) | `({ threshold, once, rootMargin }) => [ref, inView]` | Bọc `IntersectionObserver` dùng chung, tự `disconnect()` khi unmount. |
| `usePrefersReducedMotion` (`hooks/usePrefersReducedMotion.js`) | `() => boolean` | Theo dõi media query `(prefers-reduced-motion: reduce)` động. |
| `useMediaQuery` (`hooks/useMediaQuery.js`) | `(query) => boolean` | Theo dõi bất kỳ media query nào và cập nhật khi resize (`PM-06`). |
| `usePinnedSteps` (`hooks/usePinnedSteps.js`) | `({ count, ... }) => { activeIndex, setStep, ... }` | Ghim và tính bước đang xem theo cuộn qua `scrollScheduler.js` cho `FigureShowcase`. |
| `useItemSpotlight` (`hooks/useItemSpotlight.js`) | `({ targetId, items, loading, loadError, onClearParam }) => spotlightState` | Quản lý toàn bộ vòng đời Fast Pop Spotlight (`100ms → 240ms → 650ms → 260ms`), cuộn giữa khung, ngắt sớm khi tương tác, dọn query URL (`FE-STR-01`). |
| `useScreenGuard` (`hooks/useScreenGuard.js`) | `(key) => () => { isHere() }` | Xác nhận sau khi request bất đồng bộ hoàn tất người dùng vẫn đang ở đúng màn hình/lớp đó (`KT-003`). |
| `useUnsavedChangesGuard` (`hooks/useUnsavedChangesGuard.js`) | `(dirty) => { asking, requestLeave, stay, discard }` | Chặn rời trang trong app + `beforeunload` khi còn điểm chưa lưu (`SUP-19`); kết nối với `unsavedChangesRegistry.js` (`registerUnsavedGuard`, `confirmUnsavedLeave`) cho `AccountMenu` (`KD-11`). |
| `useMascotBrain` (`hooks/useMascotBrain.js`) | `(options) => mascotBrainState` | Điều khiển hành vi nhìn theo chuột (400px), giơ vuốt (150px), liếm lông/ngủ sau 30s nhàn rỗi. |
| `useMascotSection` (`hooks/useMascotSection.js`) | `(pathname) => sectionName` | Export `getSectionFromPathname` ánh xạ route hiện tại sang ngữ cảnh của linh vật. |

---

## 7. Đặc tả Tầng Trang (`Page Containers` — đủ 18 file trong `src/pages/*.jsx`)

| Trang (`src/pages/*.jsx`) | Route | Quyền | Services tiêu thụ | Components chính lắp ráp |
|---|---|---|---|---|
| `WelcomePage.jsx` | `/` | Public | `authService` (qua Navbar) | `HeroShaderBackground`, `WelcomeNavbar`, `IntroVideo`, `WelcomeHero`, `TestimonialsMarquee`, `FigureShowcase`, `StatementSection`, `BenefitsPanel`, `FeaturesPanel`, `TutorialRows`, `Faq`, `WelcomeFooter` |
| `LoginPage.jsx` | `/login` | Public | `authService`, `loginRedirect` | `AuthSplitLayout`, `AssetImage`, `Loading` |
| `RegisterPage.jsx` | `/register` | Public | `authService`, `passwordRules` | `AuthSplitLayout`, `AssetImage`, `FieldError`, `Loading` |
| `ProfilePage.jsx` | `/profile` | Auth | `authService`, `passwordRules` | `PagePanel`, `PageHeader`, `FieldError`, `Loading` |
| `HomePage.jsx` | `/home` | Auth | `authService`, `overviewService`, `overviewHomeData` | `PagePanel`, `PageHeader`, `Loading`, `EmptyState` |
| `NotificationsPage.jsx` | `/notifications` | Auth | `authService`, `notificationService`, `notificationData` | `PagePanel`, `PageHeader`, `AssetImage`, `Loading`, `EmptyState` |
| `ClassListPage.jsx` | `/classes` | Auth | `authService`, `classService`, `classVisibility` | `PagePanel`, `PageHeader`, `Modal`, `FieldError`, `Loading`, `EmptyState` |
| `ClassDetailPage.jsx` | `/classes/:id/*` | Member / Owner | `classService`, `classVisibility` | `PagePanel`, `PageHeader`, `Breadcrumb`, `TabStrip`, `ErrorBoundary`, `Modal`, `ConfirmModal`, `StreamTab`, `DocumentsTab`, `QuizzesTab`, `AssignmentsTab`, `MembersTab`, `ProgressTab` |
| `OverviewDocumentsPage.jsx` | `/documents` | Auth | `authService`, `overviewService`, `documentService`, `overviewDocumentsData` | `PagePanel`, `PageHeader`, `Loading`, `EmptyState`, `AssetImage`, `DocumentPreviewModal` |
| `OverviewQuizzesPage.jsx` | `/quizzes` | Auth | Qua `GlobalResourcesPage` | `GlobalResourcesPage` (`kind="quizzes"`) |
| `OverviewAssignmentsPage.jsx` | `/assignments` | Auth | Qua `GlobalResourcesPage` | `GlobalResourcesPage` (`kind="assignments"`) |
| `ResultsPage.jsx` | `/results` | Auth | `authService`, `overviewService`, `overviewResultsData` | `PagePanel`, `PageHeader`, `Loading`, `EmptyState` |
| `UnauthorizedPage.jsx` | `/401` | Public | — | `AssetImage` + nút về `/login` |
| `ForbiddenPage.jsx` | `/403` | Public | — | `AssetImage` + nút về `/classes` |
| `NotFoundPage.jsx` | `/404` | Public | — | `AssetImage` + nút về `/classes` / `/` |
| `ConflictPage.jsx` | `/409` | Public | — | `AssetImage` + nút quay lại |
| `NetworkErrorPage.jsx` | `/network-error` | Public | — | `AssetImage` + nút thử lại |
| `DemoStatesPage.jsx` | `/demo-states` | **DEV only** | `authService`, `mock/db.js` | Bảng mô phỏng các trạng thái lỗi hệ thống (tách chunk lazy, 0 tồn tại ở production). |
