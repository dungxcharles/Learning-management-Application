# LearnClass Frontend — Đặc tả Bố cục & Wireframe Toàn bộ Màn hình (UI Wireframes)

**Mã tài liệu:** `FE-SDD-01` · **Phiên bản:** `v2.2` · **Bước SDD:** Bước 2A (*UI/UX Specification — Wireframes*)  
**Lịch sử chốt đặc tả trước triển khai:** `v1.0` (14/11/2026 — Core UI & Auth/Profile/Quiz Editor) → `v1.2` (07/12/2026 — `STAB v1.1` Shell/Global/Stream/Notifications) → `v2.0` (27/12/2026 — `PART-B v1.0` Sidebar 7 mục, Home/Docs/Results, Hide lớp, Preview/Batch, Direct Grading, Drawer) → `v2.1` (29/12/2026 — `RMK v1.0` Breadcrumb/KPI & Welcome v2/Mascot) → `v2.2` (30/12/2026 — Welcome v2.3 & `FE-STR-01` Spotlight)  
**Tài liệu liên quan:** [README.md](README.md) · [design-system-spec.md](design-system-spec.md) · [docs/ui-spec.md](../ui-spec.md) · [docs/mockups/README.md](../mockups/README.md) · [FE-STR-01](../ui-spec-stream-spotlight.md)

---

## 1. Quy ước Wireframe & Đối chiếu 8 Ảnh Mockup Gốc (`docs/mockups/`)

Bộ 8 ảnh tham chiếu bố cục ban đầu tại [docs/mockups/README.md](../mockups/README.md) (`01..08.png`, trích ngày `09/11/2026`) chỉ bao phủ một phần Core UI. Để đảm bảo mọi màn hình đều được thiết kế bố cục rõ ràng trước khi lập trình theo chuẩn SDD Bước 2, tài liệu này quy định đủ **26 khung ASCII Wireframe (`WF-01` → `WF-26`)** cho toàn bộ khu vực Public (`Welcome v2`, `Auth`), `Profile`, `App Shell` 3 kích thước, 6 trang toàn cục trên Sidebar, 6 tab và màn con trong lớp, hệ thống `Modal` và 5 trang lỗi hệ thống.

| Mã WF | Màn hình / Khung nhìn | Ảnh Wireframe Low-Fi (`wireframes/`) | Ảnh mockup gốc | Khác biệt / Bổ sung theo Spec đã duyệt |
|---|---|---|---|---|
| `WF-01` | Welcome v2 (`/`) | [01-welcome-top.png](wireframes/01-welcome-top.png), [02-welcome-bottom.png](wireframes/02-welcome-bottom.png) | Không có | 13 khối thực tế (`FE-WEL-01..16`, WebGL shader, 5 HTML/CSS figures, 6 video, 24 avatar, Mascot) |
| `WF-02..03` | Login & Register (`/login`, `/register`) | [03-login.png](wireframes/03-login.png), [04-register.png](wireframes/04-register.png) | Không có (`00-demo` chỉ bìa) | `AuthSplitLayout` thẻ kính mờ, 100% tiếng Anh, Show/Hide mật khẩu độc lập (`FE-D-18`, `PB-02.02`) |
| `WF-04..05` | App Shell (Desktop / Tablet / Mobile) | [05-app-shell-responsive.png](wireframes/05-app-shell-responsive.png) | Tương ứng viền ngoài `01..08` | Bỏ màu tím (`FE-D-09`), Sidebar 7 mục (`PB-01`), bỏ chuông mock (`STAB-11`), Drawer Mobile (`PB-06.04`) |
| `WF-06` | Profile (`/profile`) | [06-profile.png](wireframes/06-profile.png) | Không có | Đổi Display Name inline giữ bền (`KD-04`), đổi mật khẩu ≤ 72 byte UTF-8 (`SUP-21`) |
| `WF-07..08` | Home (`/home`) & Notifications (`/notifications`) | [07-home.png](wireframes/07-home.png), [08-notifications.png](wireframes/08-notifications.png) | Không có | Tổng hợp xuyên lớp (`PB-01.03`), 7 loại thông báo + `Mark all as read` (`STAB-11`, `PB-05`) |
| `WF-09` | Class List (`/classes`) | [09-class-list.png](wireframes/09-class-list.png) | `01-class-list.png` | Thêm bộ lọc `Active classes` / `Hidden classes`, nút `Hide` / `Unhide` (`PB-04`), Empty state `240×240` |
| `WF-10..12` | Global Documents, Quizzes, Assignments, Results | [10-global-documents.png](wireframes/10-global-documents.png), [11-global-quizzes-assignments.png](wireframes/11-global-quizzes-assignments.png), [12-global-results.png](wireframes/12-global-results.png) | Không có | Bộ lọc lớp + nhóm trạng thái `serverTime`, cột `Grading`, 2 biến thể Results Teacher/Student (`STAB-08`, `PB-01`, `PB-06.01`) |
| `WF-13..14` | Class Detail Shell & Stream Tab | [13-class-detail-stream.png](wireframes/13-class-detail-stream.png) | Không có | Breadcrumb ngữ nghĩa (`UI-09`), Stream chỉ đọc (`FE-D-11`, `STAB-09`), nhảy kèm Fast Pop Spotlight (`FE-STR-01`) |
| `WF-15` | Class Documents Tab | [14-class-documents.png](wireframes/14-class-documents.png) | `02-documents.png` | Batch upload tuần tự, autofill tiêu đề, `DocumentRowMenu` portal fixed, Preview `.txt/.pdf` (`PB-06.03`) |
| `WF-16..17` | Class Quizzes List & Teacher Quiz Editor | [15-quiz-teacher-editor.png](wireframes/15-quiz-teacher-editor.png) | Không có | 5 preset Time Limit (`15..90`), khóa sửa/chỉ gia hạn sau Attempt đầu (`QZ-11`), chống lưu trùng (`SUP-16`) |
| `WF-18` | Quiz Take View (Student) | [16-quiz-take-student.png](wireframes/16-quiz-take-student.png) | `05-quiz-take-student.png` | 1 câu/màn + **lưới điều hướng câu hỏi đánh số**, chỉ báo autosave, ẩn Mascot (`FE-D-36`) |
| `WF-19` | Quiz Result View (Student & Teacher) | [17-quiz-result.png](wireframes/17-quiz-result.png) | `07-results-student.png` *(chỉ Student)* | Khóa đáp án đúng trước Deadline (`QZ-10`), `Time taken`; bổ sung bảng Attempt có nút `View` cho Teacher (`KT-004`) |
| `WF-20` | Assignment List & Teacher Editor | [18-assignment-student-and-editor.png](wireframes/18-assignment-student-and-editor.png) | `03-assignment-create-teacher.png` | Nút `Save Draft` + `Save & Publish` chống trùng (`PB-02.04`), tách ô Ngày/Giờ `GMT+7`, khóa theo `AS-09` |
| `WF-21` | Assignment Detail & Submit (Student) | [18-assignment-student-and-editor.png](wireframes/18-assignment-student-and-editor.png) | `04-assignment-student.png` | Giới hạn **10 MB** (không phải 20 MB như ảnh), cảnh báo thay thế file hoàn toàn, Mascot `Turned in!` |
| `WF-22` | Assignment Submissions & Direct Grading | [19-assignment-grading-teacher.png](wireframes/19-assignment-grading-teacher.png) | `06-grading-teacher.png` | Chấm và lưu **trực tiếp từng dòng** kèm `Feedback` (`CR 1c5194f`), khóa trước Deadline, `unsavedChangesGuard` |
| `WF-23` | Class Members Tab (Teacher) | [20-class-members.png](wireframes/20-class-members.png) | Không có | Danh sách học sinh, ngày tham gia `GMT+7`, nút `Remove` theo điều kiện `CL-04` |
| `WF-24` | Class Progress Tab (Teacher) | [21-class-progress.png](wireframes/21-class-progress.png) | `08-progress-teacher.png` | Bỏ cột ĐTB/thanh % cá nhân của ảnh; giữ bộ chọn bài + 6 thẻ KPI `@container` đọc từ server + polling 5s (`LP-01..04`) |
| `WF-25..26` | Modals (`Form`, `Preview`, `Confirm`) & Error Pages | [22-modals-and-error-pages.png](wireframes/22-modals-and-error-pages.png) | Không có | Focus trap/return, khóa đóng khi `busy` (`KT-012`), 5 trang lỗi `/401..409`, `/network-error`, `/demo-states` (DEV) |

---

## 2. Nhóm Màn hình Công khai & Trang Giới thiệu (`Welcome v2` & `Auth`)

### `WF-01` — Trang Giới thiệu Welcome v2 (`/`)

![WF-01 Top — Welcome Page](wireframes/01-welcome-top.png)
![WF-01 Bottom — Welcome Page](wireframes/02-welcome-bottom.png)

```text
+======================================================================================+
| [0. HeroShaderBackground — WebGL ambient orange smoke, fixed inset:0, aria-hidden]   |
+--------------------------------------------------------------------------------------+
| [1. WelcomeNavbar — sticky top:0, ẩn mượt khi IntroVideo scale >= 0.88]              |
|  [Logo] LearnClass          Features   Tutorials   FAQ       [Sign in]  [Sign up]    |
|  (Nếu đã đăng nhập: thay Sign in / Sign up bằng [Open app -> /classes])              |
+--------------------------------------------------------------------------------------+
| [2. WelcomeHero — căn giữa, 6 FloatingChip xung quanh (ẩn < 1024px)]                 |
|    (Classes)                                               (Assignments)             |
|            Run your whole class in [one place] (cam)                                 |
|    (Documents)  LearnClass helps teachers share materials...   (Grading)             |
|                       [ Get started -> /register ]                                   |
|        (Quizzes)                                            (Progress)               |
+--------------------------------------------------------------------------------------+
| [3. IntroVideo (#intro) — scale 0.45 -> 1.00 -> 0.45 theo cuộn (>= 1024x720)]        |
|  +--------------------------------------------------------------------------------+  |
|  |  [MediaSlot: media-intro (1920x1080 MP4 + poster.jpg)]                         |  |
|  |  Hover: thanh tua cam ở đáy | Click giữa: badge kính Pause/Play | Góc phải: [F]|  |
|  +--------------------------------------------------------------------------------+  |
+--------------------------------------------------------------------------------------+
| [4. TestimonialsMarquee (#testimonials) — mốc kích hoạt Mascot bò vào từ mép phải]   |
|  Trusted by teachers and students                                                    |
|  <-- [Card T1][Card T2][Card T3]...(12 giáo viên, 120s)                              |
|  --> [Card S1][Card S2][Card S3]...(12 học sinh, 140s)     (mép trái/phải fade mờ)   |
+--------------------------------------------------------------------------------------+
| [5. FigureShowcase (#features) — ghim cuộn >= 1024x720; < 1024px xếp dọc]            |
|  One place for [Typewriter: Weekly classes...]                                       |
|  +---------------------------+  +-------------------------------------------------+  |
|  | 01 Weekly classes (active)|  | [HTML/CSS Animated Figure 1..5]                 |  |
|  | 02 Quick quizzes          |  | (Mô phỏng giao diện thật LearnClass, 100% token)|  |
|  | 03 Homework and projects  |  |                                                 |  |
|  | 04 Exam review            |  |                                                 |  |
|  | 05 Progress check-ins     |  |                                                 |  |
|  +---------------------------+  +-------------------------------------------------+  |
+--------------------------------------------------------------------------------------+
| [6. Statement 1]                    Less setup, more teaching.                       |
+--------------------------------------------------------------------------------------+
| [7. BenefitsPanel (#benefits)]      Key benefits for teachers and students           |
|  [ 01 Set up a class ]   [ 02 Learn and submit ]   [ 03 See progress at a glance ]   |
+--------------------------------------------------------------------------------------+
| [8. Statement 2]         Teachers stay organized. Students stay focused.             |
+--------------------------------------------------------------------------------------+
| [9. FeaturesPanel (#capabilities)]  Everything you can do with LearnClass            |
|  [Create & join]   [Share documents]   [Build MC quizzes]                            |
|  [Take quizzes]    [Collect & grade]   [Track learning progress]                     |
+--------------------------------------------------------------------------------------+
| [10. TutorialRows (#tutorials) — 5 hàng xen kẽ Trái/Phải, overflow-x: clip]          |
|  [Text: Classes]                |  [MediaSlot: media-classes (16:10 MP4 + poster)]   |
|  [MediaSlot: media-documents]   |  [Text: Documents]                                 |
|  ... (Quizzes, Assignments, Progress)                                                |
+--------------------------------------------------------------------------------------+
| [11. Faq (#faq) — Accordion 8 câu, mở 1 câu tự đóng các câu khác]                    |
|  > How do I create a class?                                                [v]       |
|  > How do students join a class?                                           [v]       |
|  ... (8 câu hỏi)                                                                     |
+--------------------------------------------------------------------------------------+
| [12. WelcomeFooter]                                                                  |
|  [Logo] LearnClass (mô tả)        Product: Features, Tutorials, FAQ                  |
|  © 2026 LearnClass                Account: Sign in, Register                         |
|  =============================  L E A R N C L A S S  ==============================  |
|                                                             [Mascot góc dưới phải]   |
+======================================================================================+
```

| Vùng | Component | Ràng buộc Spec chính |
|---|---|---|
| Nền & Navbar | `HeroShaderBackground`, `WelcomeNavbar` | Fallback nền tĩnh khi máy yếu/không WebGL (`PM-08`); bấm Logo ở `/` cuộn về đầu trang (`G01`). |
| Intro & Showcase | `IntroVideo`, `FigureShowcase`, `figures/*.jsx` | Reduced-motion tắt ghim cuộn và hiện ngay trạng thái cuối (`FE-D-26..28`). |
| Testimonials & Mascot | `TestimonialsMarquee`, `TestimonialAvatar`, `Mascot` | 24 nhân vật hư cấu (`FE-D-08`); mèo bò vào tại `#testimonials` (`stroll-in` 2.2s) và bò ra khi cuộn lên (`stroll-out` 1.7s). |

### `WF-02` — Trang Đăng nhập (`/login`)

![WF-02 — Login Page](wireframes/03-login.png)

```text
+======================================================================================+
| [AuthSplitLayout — ảnh nền toàn trang auth-hero (hero-a.jpg), thẻ kính mờ bên phải]  |
|                                         +------------------------------------------+ |
|   [Logo] LearnClass                     |              Sign in                     | |
|   (Vùng nền thoáng bên trái)            |  [Banner lỗi đỏ role="alert" nếu 401]    | |
|                                         |                                          | |
|                                         |  Username                                | |
|                                         |  [ (icon) | username_______________ ]    | |
|                                         |                                          | |
|                                         |  Password                                | |
|                                         |  [ (icon) | ••••••••        [Show] ]     | |
|                                         |                                          | |
|                                         |  [          Sign in (cam)          ]     | |
|                                         |                                          | |
|                                         |  Don't have an account? Register         | |
|                                         +------------------------------------------+ |
+======================================================================================+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Form & Nút | `LoginPage`, `AuthSplitLayout`, `Loading` | Giữ nguyên form khi `401 AUTH_INVALID` (`STAB-02.01`); không còn nút Demo (`SUP-17`); sau đăng nhập quay về `?from=` hợp lệ (`SUP-10`). |
| Mật khẩu | Input + `auth-password-toggle` | Đệm phải tránh chồng chữ; nút `Show`/`Hide` có `aria-label` và `aria-pressed`; Mascot ẩn hoàn toàn (`FE-D-36`). |

### `WF-03` — Trang Đăng ký (`/register`)

![WF-03 — Register Page](wireframes/04-register.png)

```text
+======================================================================================+
| [AuthSplitLayout — cùng bố cục nền hero-a.jpg & thẻ kính mờ như /login]              |
|                                         +------------------------------------------+ |
|                                         |           Create account                 | |
|                                         |  Username                                | |
|                                         |  [ (icon) | 4–30 chars (A-Z,0-9,_) ]     | |
|                                         |  [FieldError nếu trùng / sai định dạng]  | |
|                                         |  Display Name                            | |
|                                         |  [ (icon) | 2–100 chars            ]     | |
|                                         |  Password                                | |
|                                         |  [ (icon) | ••••••••        [Show] ]     | |
|                                         |  Confirm Password                        | |
|                                         |  [ (icon) | ••••••••        [Show] ]     | |
|                                         |  Role                                    | |
|                                         |  (o) Student     ( ) Teacher             | |
|                                         |  [         Register (cam)          ]     | |
|                                         |  Already have an account? Sign in        | |
|                                         +------------------------------------------+ |
+======================================================================================+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| 2 nút Show/Hide | `RegisterPage` | Hai trạng thái `showPassword` và `showConfirmPassword` hoàn toàn độc lập (`PB-02.02`). |
| Validation | `FieldError`, `passwordRules.js` | Mật khẩu 6–72 ký tự và `<= 72` byte UTF-8 (`SUP-21`); lỗi backend ánh xạ 100% tiếng Anh (`SUP-18`). |

---

## 3. Nhóm Khung Ứng dụng (`App Shell`) & Trang Hồ sơ (`/profile`)

### `WF-04` — App Shell ở Desktop (`>= 1024px`)

![WF-04 & WF-05 — App Shell Responsive](wireframes/05-app-shell-responsive.png)

```text
+======================+===============================================================+
| [Sidebar 240px cố định] | [Topbar sticky]                          [Avatar Initials] |
|  [Logo] LearnClass   |                                             Display Name      |
|  ------------------  |                                             (Teacher/Student) |
|  [ ] Home            |                                             +---------------+ |
|  [ ] Notifications   |                                             | View profile  | |
|  [>] Classes (active)|                                             | Switch account| |
|  [ ] Documents       |                                             | Sign out      | |
|  [ ] Quizzes         |                                             +---------------+ |
|  [ ] Assignments     +---------------------------------------------------------------+
|  [ ] Results         |  +---------------------------------------------------------+  |
|                      |  | [PagePanel — nền trắng --color-bg trên nền xám surface] |  |
|                      |  |  [PageHeader: Title, Subtitle, Actions]                 |  |
|                      |  |                                                         |  |
|  (Cuộn nội bộ khi    |  |  <Outlet /> (Nội dung trang con)                        |  |
|   cửa sổ thấp)       |  |                                                         |  |
|                      |  +---------------------------------------------------------+  |
|  +----------------+  |                                                               |
|  | [Mascot Dock]  |  |  +-------------------------------------+                      |
|  |  (>=1024x580)  |  |  | [Toast góc dưới trái vùng nội dung] |  (tự nhấc nếu đụng   |
|  |  [Hide]        |  |  +-------------------------------------+   nút hành động)     |
+======================+===============================================================+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Sidebar 7 mục | `Layout` | Thứ tự cố định `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results` (`PB-01.01`), dùng `AssetImage`, có `aria-current="page"`. |
| AccountMenu | `AccountMenu` | Vòng tròn chữ cái đầu + tên + vai trò; mở menu bằng chuột/bàn phím (`ArrowUp/Down/Home/End/Escape`); `Switch account` & `Sign out` kiểm `confirmUnsavedLeave` (`KD-11`). |
| Mascot Dock & Toast | `Mascot`, `Toast` | Mascot chỉ hiện khi `>= 1024×580` (`FE-D-36`, `PM-06`); Toast tự tính `measureToastLift` để không che nút hay Mascot (`PM-05`). |

### `WF-05` — App Shell ở Tablet (`768px..1023px`) & Mobile (`<= 767px`)

```text
--- TABLET (768px..1023px) ---
+======================================================================================+
| [Logo] LearnClass                                           [Initials | Name | Role] |
+--------------------------------------------------------------------------------------+
| Home | Notifications | [Classes] | Documents | Quizzes | Assignments | Results  -->  |
+--------------------------------------------------------------------------------------+
| [PagePanel — nội dung chính, Mascot ẩn hoàn toàn, 0 cuộn ngang cấp trang]            |
+======================================================================================+

--- MOBILE (<= 767px) ---
+=========================================+   +========================================+
| [Menu]  [Logo] LearnClass    [Account]  |   | [Sidebar Drawer mở]        [X Close]   |
+-----------------------------------------+   |  Home                                  |
| [PagePanel — nội dung chính]            |   |  Notifications                         |
|  (Bảng cuộn ngang gọn trong .table-card)|   |  [Classes]                             |
|                                         |   |  Documents / Quizzes / Assignments     |
|                                         |   |  Results             | [Backdrop mờ]   |
+=========================================+   +========================================+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Mobile Drawer | `Layout` | Nút `Menu` có `aria-expanded` / `aria-controls`; mở focus nút Close, bấm `Escape` / backdrop / đổi route tự đóng và trả focus về `Menu` (`PB-06.04`). Ghi nhận các lỗi Mobile tạm hoãn theo `RMK-D-04`. |

### `WF-06` — Trang Hồ sơ Cá nhân (`/profile`)

![WF-06 — Profile Page](wireframes/06-profile.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Profile                                                                 |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Account Information                                                              | |
| |  Username:      teacher_a   (chỉ đọc)         Role:  [TEACHER] (chỉ đọc)         | |
| |  Display Name:  [ Dr. Alexander Smith_________________ ]  [ Save changes ]       | |
| |  [Thông báo thành công màu xanh giữ bền inline / hoặc FieldError]                | |
| +----------------------------------------------------------------------------------+ |
| +----------------------------------------------------------------------------------+ |
| | Change Password                                                                  | |
| |  Current Password:     [ •••••••••••• ]  [FieldError]                            | |
| |  New Password:         [ •••••••••••• ]  (6–72 chars, <= 72 UTF-8 bytes)         | |
| |  Confirm New Password: [ •••••••••••• ]  [FieldError]                            | |
| |  [ Update password ]   [Thông báo thành công inline]                             | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Display Name & Password | `ProfilePage`, `FieldError` | Không cho sửa Username/Role (`AU-05`); giữ thông báo đổi tên inline (`KD-04`); đổi mật khẩu thay JWT mới và vô hiệu phiên cũ (`AU-06`). |

---

## 4. Nhóm 6 Trang Toàn cục trên Sidebar (`Global Workspace Pages`)

### `WF-07` — Trang Chủ Tổng hợp (`/home`)

![WF-07 — Global Home Page](wireframes/07-home.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Home — Overview of recent activity and upcoming deadlines               |
| [Banner lỗi cục bộ từng lớp/nguồn + nút Retry (nếu có partial failure)]              |
+--------------------------------------------------------------------------------------+
| +----------------------------------------+ +---------------------------------------+ |
| | Recent activity (tối đa 15 mục)        | | Upcoming deadlines (tối đa 6 mục)     | |
| | +------------------------------------+ | | +-----------------------------------+ | |
| | | [Quiz] Midterm Check               | | | | [Assignment] Lab 02 Report        | | |
| | | CS101A · Published 28/12 14:00 GMT+7 | | | CS101A · Due 31/12 23:59 GMT+7    | | |
| | +------------------------------------+ | | +-----------------------------------+ | |
| | | [Document] Week 4 Slides           | | | | [Quiz] Quick Quiz 2               | | |
| | | CS101A · Created 27/12 09:30 GMT+7 | | | | AI900B · Due 02/01 18:00 GMT+7    | | |
| | +------------------------------------+ | | +-----------------------------------+ | |
| +----------------------------------------+ +---------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| 2 khối tổng hợp | `HomePage`, `overviewHomeData.js` | Toàn bộ là thẻ `<Link>` bấm được bằng chuột/bàn phím; sắp xếp theo `publishedAt ?? createdAt` (`STAB-09`); loại `DRAFT`; Student loại bài đã `SUBMITTED`/`GRADED` khỏi Upcoming deadlines (`PB-01.03`). |

### `WF-08` — Trang Thông báo (`/notifications`)

![WF-08 — Notifications Page](wireframes/08-notifications.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Notifications   [ 3 unread ]                      [ Mark all as read ]  |
| [Feedback banner nếu mục đích không còn tồn tại / lỗi mạng]                          |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | (*) [AssetImage] [New Quiz]  Midterm Quiz in CS101A          29/12 10:15 GMT+7   | |
| |     Published — click to open quiz in class                                      | |
| +----------------------------------------------------------------------------------+ |
| | ( ) [AssetImage] [Submission] Emma submitted Lab 01          28/12 20:05 GMT+7   | |
| |     (Read)                                                                       | |
| +----------------------------------------------------------------------------------+ |
| | ( ) [AssetImage] [Unavailable] Item is no longer available   27/12 08:00 GMT+7   | |
| +----------------------------------------------------------------------------------+ |
|                                   [ Load more ]                                      |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Danh sách & Mark all | `NotificationsPage`, `notificationData.js` | Student: 5 loại thông báo; Teacher: 2 loại (`ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED`). Nút `Mark all as read` disable khi `unreadCount === 0` hoặc đang gửi (`PB-05.04`). Bấm mục gọi `PATCH /read → GET /target`. |

### `WF-09` — Danh sách Lớp học (`/classes`)

![WF-09 — Class List Page](wireframes/09-class-list.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Classes                               [ + Create Class / + Join Class ] |
| [ Active classes (3) ]  [ Hidden classes (1) ]                                       |
+--------------------------------------------------------------------------------------+
| +--------------------------------------+  +--------------------------------------+   |
| | [CS]  CS101A — Software Engineering  |  | [AI]  AI900B — Intro to AI           |   |
| |       (safe wrap up to 150 chars)    |  |                                      |   |
| |  Core principles of SDD and Agile... |  |  Foundations of search and agents... |   |
| |  Code: [AB12CD] [Copy]  (Teacher)    |  |  Joined: 20/12/2026 09:00 GMT+7      |   |
| |  [ Open class ]           [ Hide ]   |  |  [ Open class ]           [ Hide ]   |   |
| +--------------------------------------+  +--------------------------------------+   |
| (Nếu chưa có lớp nào: EmptyState lớn 240x240 căn giữa vùng nội dung — FE-D-20)       |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Khác biệt Teacher vs Student & Ràng buộc |
|---|---|---|
| Nút chính & Thẻ | `ClassListPage`, `classVisibility.js` | Teacher có `Create Class` + hiện Join Code/Copy; Student có `Join Class` + hiện ngày tham gia. Thẻ dùng `<div>` ngoài (không lồng `<button>` trong `<a>`), hỗ trợ `Hide`/`Unhide` cá nhân (`PB-04.02`). |

### `WF-10` — Kho Tài liệu Toàn cục (`/documents`)

![WF-10 — Global Documents Page](wireframes/10-global-documents.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Documents                               Class: [ All classes       v ]  |
| [Partial Error Banner + Retry các lớp lỗi (nếu có)]                                  |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Title              | Class   | Type | Uploaded (GMT+7)   | Actions               | |
| |--------------------+---------+------+--------------------+-----------------------| |
| | [PDF] Lecture 01   | CS101A  | PDF  | 26/12/2026 08:30   | [Download] [Open]     | |
| | [TXT] Syllabus     | AI900B  | TXT  | 25/12/2026 15:10   | [Download] [Open]     | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Bảng & Lọc | `OverviewDocumentsPage`, `overviewDocumentsData.js` | Đồng bộ `?classId=`; tải file bằng `documentService.downloadDocument` (JWT); `Open` nhảy sang `/classes/:id/documents?documentId=:id` (`PB-01.02`). |

### `WF-11` — Quizzes Toàn cục (`/quizzes`) & Assignments Toàn cục (`/assignments`)

![WF-11 — Global Quizzes & Assignments](wireframes/11-global-quizzes-assignments.png)

```text
+--------------------------------------------------------------------------------------+
| [PageHeader] Quizzes / Assignments                                                   |
| Class: [ All classes v ]  Status: [All] [Upcoming] [Past due] [Submitted/Ready...]   |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Title        | Class  | Deadline (GMT+7) | Status          | Score/Grading | Act | |
| |--------------+--------+------------------+-----------------+---------------+-----| |
| | Lab 01       | CS101A | 28/12/2026 23:59 | [Past due]      | 2/3 graded    | Open| |
| | Midterm Quiz | CS101A | 31/12/2026 18:00 | [Not Started]   | —             | Open| |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Khác biệt Teacher vs Student & Ràng buộc |
|---|---|---|
| Thanh lọc kép | `GlobalResourcesPage`, `globalStatusFilter.js` | Đồng bộ `?classId=&status=` bền sau `F5`. Student: `All / Upcoming / Past due / Submitted-Returned`; Teacher: `All / Upcoming / Ready to grade` (chỉ Assignment quá hạn còn bài chưa chấm) `/ Draft / Past due`, thêm cột `Grading` (`PB-06.01`). |

### `WF-12` — Trang Kết quả Toàn cục (`/results`)

![WF-12 — Global Results Page](wireframes/12-global-results.png)

```text
--- BIẾN THỂ STUDENT ---
+--------------------------------------------------------------------------------------+
| [PageHeader] Results                                 Class: [ All classes       v ]  |
| +----------------------------------------------------------------------------------+ |
| | Activity       | Type       | Class  | Submitted (GMT+7)  | Score / Status       | |
| |----------------+------------+--------+--------------------+----------------------| |
| | Quick Quiz 1   | Quiz       | CS101A | 27/12/2026 10:05   | [ 8.5 ] (xanh)       | |
| | Lab 01         | Assignment | CS101A | 28/12/2026 22:10   | [ 0 ] (đỏ — khác —)  | |
| | Lab 02         | Assignment | CS101A | 29/12/2026 14:00   | Awaiting grade       | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+

--- BIẾN THỂ TEACHER ---
+--------------------------------------------------------------------------------------+
| [PageHeader] Results                                 Class: [ All classes       v ]  |
| +----------------------------------------------------------------------------------+ |
| | Activity       | Type       | Class  | Completed / Elig.  | Average   | Action   | |
| |----------------+------------+--------+--------------------+-----------+----------| |
| | Quick Quiz 1   | Quiz       | CS101A | 12 / 15            | 7.83      | Progress | |
| | Lab 01         | Assignment | CS101A | 5 / 15             | —         | Progress | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Bảng kết quả | `ResultsPage`, `overviewResultsData.js` | Teacher đọc trực tiếp `stats.completed`, `stats.eligible`, `stats.average` từ server (cấm tự tính lại client); bấm hàng mở `/classes/:id/progress?type=...&id=...` (`PB-01.04`, `AUD-04`). |

---

## 5. Nhóm Không gian Chi tiết Lớp học (`/classes/:id/*`)

### `WF-13` — Khung Chi tiết Lớp học (`ClassDetailPage`)

![WF-13 & WF-14 — Class Detail Shell & Stream Tab](wireframes/13-class-detail-stream.png)

```text
+--------------------------------------------------------------------------------------+
| [Breadcrumb] Classes  /  CS101A — Software Engineering  /  Documents                 |
+--------------------------------------------------------------------------------------+
| CS101A — Software Engineering                     [Edit Class] [Delete / Leave]      |
| Core principles of SDD, sprints and testing       Join code: [AB12CD] [Copy]         |
+--------------------------------------------------------------------------------------+
| [TabStrip — cuộn ngang nội bộ nếu hẹp]                                               |
|  Stream  |  Documents  |  Quizzes  |  Assignments  |  Members*  |  Progress*         |
|  ======                                              (*Chỉ hiện với Teacher chủ lớp) |
+--------------------------------------------------------------------------------------+
| [ErrorBoundary -> Nội dung Tab hiện tại]                                             |
| (Nếu lỗi tải lớp: màn lỗi tiếng Anh + nút [Retry]; 403 -> /403; 404 -> /404)         |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Header & Tabs | `ClassDetailPage`, `Breadcrumb`, `TabStrip` | Đổi lớp nhanh tự đóng mọi modal lớp cũ và hủy request cũ qua `createRequestGuard` (`SUP-20`). |

### `WF-14` — Tab Stream (`/classes/:id/stream`)

```text
+--------------------------------------------------------------------------------------+
| Stream (chỉ đọc — không có ô đăng bài hay bình luận theo FE-D-11)                    |
| +----------------------------------------------------------------------------------+ |
| | [Document] Week 4 Lecture Notes                    Published 29/12 09:00 GMT+7 > | |
| +----------------------------------------------------------------------------------+ |
| | [Quiz]     Quick Check 02 · Due 31/12 23:59 GMT+7  Published 28/12 18:00 GMT+7 > | |
| +----------------------------------------------------------------------------------+ |
| | [Assign.]  Lab 02 · Due 02/01 23:59 GMT+7          Published 27/12 11:00 GMT+7 > | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Danh sách sự kiện | `StreamTab`, `streamData.js` | Chỉ hiện mục đã phát hành (loại `DRAFT`); bấm Document/Quiz nhảy sang tab tương ứng kích hoạt **Fast Pop Spotlight (`FE-STR-01`)**; bấm Assignment mở thẳng chi tiết bài tập. |

### `WF-15` — Tab Documents (`/classes/:id/documents`)

![WF-15 — Class Documents Tab](wireframes/14-class-documents.png)

```text
+--------------------------------------------------------------------------------------+
| Class Documents                                                [ + Upload Document ] |
| [Alert role="alert" nếu ?documentId không còn tồn tại trong lớp + nút đóng]          |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Document               | Type | Uploaded (GMT+7)   | Actions                     | |
| |------------------------+------+--------------------+-----------------------------| |
| ||[PDF] Lecture 01       | PDF  | 26/12/2026 08:30   | [Preview] [Download] [...]  | |
| |^(thanh nhấn cam 2px    |      |                    |   +---------------------+   | |
| |  khi Fast Pop Spotlight)|     |                    |   | Preview             |   | |
| | [TXT] Reading Notes    | TXT  | 25/12/2026 14:20   |   | Edit                |   | |
| |                        |      |                    |   | Download            |   | |
| |                        |      |                    |   | Delete              |   | |
| |                        |      |                    |   +---------------------+   | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Khác biệt Teacher vs Student & Ràng buộc |
|---|---|---|
| Bảng & Row Menu | `DocumentsTab`, `DocumentList`, `DocumentRowMenu` | Student không thấy nút `Upload Document`, `Edit`, `Delete`. `DocumentRowMenu` render qua portal `fixed` theo viewport, tự đóng khi cuộn ngoài menu (`STAB-05`). |

### `WF-16` — Tab Quizzes — Danh sách (`/classes/:id/quizzes`)

```text
+--------------------------------------------------------------------------------------+
| Quizzes                                                            [ + Create Quiz ] |
| [Alert role="alert" nếu ?quizId không còn tồn tại trong lớp]                         |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Midterm Quiz  [Published]                                                        | |
| | Time limit: 30 min · 10 questions · Due: 31/12/2026 23:59 GMT+7                  | |
| | Teacher: [Edit / Extend] [View Attempts] [Delete*]   (*khóa khi đã có Attempt)   | |
| | Student: [Not Started / In Progress / Submitted / Expired] [Start / View Result] | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Danh sách thẻ Quiz | `QuizzesTab`, `StatusBadge`, `useItemSpotlight` | Thẻ mục tiêu từ Stream/Notifications phóng nhẹ `scale(1.025)` + viền cam trong `~1.25s`, không tự bắt đầu làm bài (`FE-STR-01`). |

### `WF-17` — Tab Quizzes — Trình Soạn thảo Quiz & Câu hỏi của Teacher

![WF-16 & WF-17 — Teacher Quiz Editor](wireframes/15-quiz-teacher-editor.png)

```text
+--------------------------------------------------------------------------------------+
| [< Back to Quizzes]   Create / Edit Quiz                  [ Save Draft ] [ Publish ] |
| [Banner khóa QZ-11 nếu đã có Attempt: chỉ cho phép gia hạn Deadline]                 |
+--------------------------------------------------------------------------------------+
| Title:       [ Midterm Quiz_______________________________________________________ ] |
| Description: [ Instructions...                                                     ] |
| Time Limit:  [15m] [30m] [45m] [60m] [90m]   Custom: [ 30 ] min (1..180)             |
| Deadline:    Date [ 2026-12-31 ]  Time [ 23:59 ] (GMT+7)                             |
| Options:     [x] Shuffle questions     [x] Shuffle answer options                    |
+--------------------------------------------------------------------------------------+
| Questions (2)                                                      [ + Add question ]|
| +----------------------------------------------------------------------------------+ |
| | Question 1                                                            [ Remove ] | |
| | [ What is Spec-Driven Development?____________________________________________ ] | |
| |  (o) Option 1: [ Writing specs before code..._________________________________ ] | |
| |  ( ) Option 2: [ Skipping tests...____________________________________________ ] | |
| |  ( ) Option 3: [ ... ]                                                           | |
| |  ( ) Option 4: [ ... ]                                  [FieldError liên kết ID] | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Trình soạn thảo | `QuizzesTab`, `quizPresets.js`, `quizSave.js`, `quizEditPolicy.js` | Câu hỏi mới chưa chọn sẵn đáp án đúng; mỗi ô có `aria-label` riêng (`Question 2, option 3`); nếu lưu câu hỏi lỗi giữ `quizId` đã tạo để lưu lại không sinh trùng (`SUP-16`). |

### `WF-18` — Giao diện Học sinh Làm Quiz (`QuizTakeView`)

![WF-18 — Student Quiz Take View](wireframes/16-quiz-take-student.png)

```text
+--------------------------------------------------------------------------------------+
| Midterm Quiz                        [All changes saved / Saving...]   [ 24:15 left ] |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Question 3 / 10                                                                  | |
| | Which HTTP status code indicates a business conflict (e.g. locked quiz)?         | |
| |                                                                                  | |
| |  [ ( )  400 Bad Request                                                        ] | |
| |  [ ( )  403 Forbidden                                                          ] | |
| |  [ (o)  409 Conflict                                         (nền cam nhạt)    ] | |
| |  [ ( )  503 Service Unavailable                                                ] | |
| |                                                                                  | |
| |  [ <- Previous ]                                         [ Next -> / Submit ]    | |
| +----------------------------------------------------------------------------------+ |
| Question navigator    Legend: [Current]  [Answered]  [Unanswered]                    |
| [ 1* ] [ 2* ] [[ 3 ]] [ 4 ] [ 5* ] [ 6 ] [ 7 ] [ 8 ] [ 9 ] [ 10 ]                    |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Làm bài & Điều hướng | `QuizTakeView`, `quizTimer.js`, `quizAutosaveQueue.js`, `quizSubmitSnapshot.js` | Mascot ẩn hoàn toàn (`data-quiz-taking="true"`). Câu cuối đổi `Next` thành `Submit quiz`; còn câu trống hiện `ConfirmModal` cảnh báo. Hết giờ khóa lưới và tự thu bài (`QZ-07`). |

### `WF-19` — Giao diện Kết quả Quiz (`QuizResultView` — Student & Teacher)

![WF-19 — Quiz Result View](wireframes/17-quiz-result.png)

```text
--- BIẾN THỂ STUDENT ---
+--------------------------------------------------------------------------------------+
| [< Back to Quizzes]  Quiz Result — Midterm Quiz                                      |
| +----------------------------------------------------------------------------------+ |
| | Score:  [ 8.5 / 10 ]  Correct: 17 / 20  Time taken: 12m 30s  Submitted: 29/12 14:20| |
| +----------------------------------------------------------------------------------+ |
| (Trước Deadline QZ-10): [Thông báo: Detailed answers will be available after due...] |
| (Sau Deadline QZ-10):                                                                |
|  +--------------------------------------------------------------------------------+  |
|  | Q1: What is SDD?                                                   [Correct]   |  |
|  |  Your answer: Writing specs before code   |   Correct answer: Writing specs... |  |
|  +--------------------------------------------------------------------------------+  |
+--------------------------------------------------------------------------------------+

--- BIẾN THỂ TEACHER (Danh sách lượt làm) ---
+--------------------------------------------------------------------------------------+
| [< Back to Quizzes]  Attempts — Midterm Quiz                                         |
| +----------------------------------------------------------------------------------+ |
| | Student        | Status      | Time taken | Submitted (GMT+7) | Score | Action   | |
| |----------------+-------------+------------+-------------------+-------+----------| |
| | Emma Watson    | [Submitted] | 12m 30s    | 29/12/2026 14:20  | 8.5   | [ View ] | |
| | Liam Johnson   | [In Progr.] | —          | —                 | —     | —        | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Kết quả & Review | `QuizResultView`, `quizResultAdapter.js` | Hiển thị `Time taken` (`Xs` / `Xm Ys` / `—`, tính từ `startTime` đến `submitTime`) cho cả Student và Teacher (`QZ-10`, `FE-VIS-04.03`). Hàng `SUBMITTED` của Teacher có nút `View` thật (`aria-label="View results of <name>"`), quay lại trả focus đúng nút đó (`KT-004`). |

### `WF-20` — Tab Assignments — Danh sách & Form Soạn/Sửa của Teacher

```text
+--------------------------------------------------------------------------------------+
| Assignments                                                  [ + Create Assignment ] |
| +----------------------------------------------------------------------------------+ |
| | Lab 01 — Requirements Spec   [Published]   Due: 30/12/2026 23:59 GMT+7           | |
| | [ View Submissions ]  [ Edit / Extend ]  [ Delete* ]  (*khóa khi đã có bài nộp)  | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
| --- FORM TẠO / SỬA (Khi mở) ---                                                      |
| Title:        [ Lab 01 — Requirements Spec________________________________________ ] |
| Instructions: [ Write the SRS and acceptance criteria... (preserves line breaks)   ] |
| Attachment:   [FileChip: lab01.pdf (optional)] [Replace/Attach] [Remove] (<= 10 MB)  |
| Deadline:     Date [ 2026-12-30 ]   Time [ 23:59 ] (GMT+7)                           |
| [ Cancel ]                                     [ Save Draft ]   [ Save & Publish ]   |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Form Assignment | `AssignmentsTab`, `assignmentSavePublish.js` | `Save & Publish` lưu `draftId` ngay tránh tạo bản ghi trùng nếu bước Publish lỗi (`PB-02.04`). Publish thành công kích hoạt `mascot.play('assign')` đúng 1 lần (`PM-09`). |

### `WF-21` — Chi tiết & Nộp bài Assignment của Student

![WF-20 & WF-21 — Assignment Detail & Submission](wireframes/18-assignment-student-and-editor.png)

```text
+--------------------------------------------------------------------------------------+
| [< Back to Assignments]  Lab 01 — Requirements Spec                      [Submitted] |
| Due: 30/12/2026 23:59 GMT+7                                                          |
| Instructions:                                                                        |
|   Complete the SRS document and export as PDF or DOCX.                               |
| Attachment:  [FileChip: lab01-spec.pdf]  [ Download ]                                |
+--------------------------------------------------------------------------------------+
| Your Submission                                                                      |
|  Current file: [FileChip: emma-lab01.pdf] [Download] · Submitted 29/12 20:10 GMT+7   |
|  Note: Supported formats: PDF, DOCX. Maximum size 10 MB.                             |
|  Warning: The new file will fully replace your previous submission...                |
|  [ Choose file (PDF/DOCX) ]   [ Submit / Replace submission ] (ẩn/khóa sau Deadline) |
+--------------------------------------------------------------------------------------+
| Grade & Feedback (hiện khi Graded)                                                   |
|  Score: [ 9.5 / 10 ]   Feedback: Clear acceptance criteria and traceability matrix.  |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Nộp/Thay file | `AssignmentsTab`, `FileChip`, `AttachButton` | Giới hạn **10 MB** (Spec §5.3); nộp/thay thành công kích hoạt `mascot.play('submit')` (`Turned in!`); quá hạn chưa nộp hiện badge `Missing`, không chấm 0 giả. |

### `WF-22` — Bảng Bài nộp & Chấm điểm Trực tiếp của Teacher (`AssignmentSubmissionsView`)

![WF-22 — Teacher Inline Assignment Grading](wireframes/19-assignment-grading-teacher.png)

```text
+--------------------------------------------------------------------------------------+
| [< Back to Assignments]  Submissions — Lab 01              Due: 30/12/2026 23:59     |
| [Thông báo khóa chấm nếu chưa qua Deadline theo AS-07]                               |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Student      | Status     | File (wrap)      | Submitted     | Score | Feedback  | |
| |--------------+------------+------------------+---------------+-------+-----------| |
| | Emma Watson  | [Graded]   | emma-lab01.pdf   | 29/12 20:10   | [9.5] | [Good...] | |
| |              |            | [Download]       |               |       | [ Save ]  | |
| | Liam Johnson | [Submitted]| liam-lab01.docx  | 30/12 11:00   | [   ] | [       ] | |
| |              |            | [Download]       |               |       | [ Save ]  | |
| | Sophia Davis | [Missing]  | —                | —             | —     | —         | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Chấm từng dòng | `AssignmentSubmissionsView`, `assignmentGrading.js`, `useUnsavedChangesGuard` | Lưu trực tiếp từng dòng (`CR 1c5194f`) gửi kèm `fileVersion`; nếu còn ô sửa chưa lưu mà rời trang / chuyển tài khoản thì hiện `ConfirmModal` giữ chân (`SUP-19`, `KD-11`). |

### `WF-23` — Tab Members (`/classes/:id/members`, chỉ Teacher)

![WF-23 — Class Members Tab](wireframes/20-class-members.png)

```text
+--------------------------------------------------------------------------------------+
| Class Members (3 students)                                                           |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Display Name      | Username        | Joined (GMT+7)     | Action                | |
| |-------------------+-----------------+--------------------+-----------------------| |
| | Emma Watson       | student1        | 20/12/2026 09:05   | [ Remove ]            | |
| | Liam Johnson      | student2        | 21/12/2026 14:30   | [ Remove ]            | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Bảng thành viên | `MembersTab`, `ConfirmModal` | Ngày tham gia định dạng qua `formatDateTimeGmt7` (`KD-03`); xóa thành viên đã có Attempt/Submission bị từ chối với thông báo rõ (`CL-04`). |

### `WF-24` — Tab Progress (`/classes/:id/progress`, chỉ Teacher)

![WF-24 — Class Progress Tab](wireframes/21-class-progress.png)

```text
+--------------------------------------------------------------------------------------+
| Learning Progress      Type: [ Quizzes | Assignments ]   Item: [ Midterm Quiz    v ] |
| [role="status": Progress could not be refreshed. These figures may be out of date.]  |
+--------------------------------------------------------------------------------------+
| [.progress-content — @container: >=780px 6 cột; 540..779px 3 cột (KT-016)]           |
| +----------+ +----------+ +----------+ +----------+ +----------+ +----------+        |
| |To compl. | |Completed | |Not compl.| | Average  | | Highest  | | Lowest   |        |
| |    15    | |    12    | |     3    | |   7.83   | |    10    | |    0     |        |
| +----------+ +----------+ +----------+ +----------+ +----------+ +----------+        |
| (Với Assignment thêm dòng phụ: Graded: 8 / Submitted: 10)                            |
+--------------------------------------------------------------------------------------+
| +----------------------------------------------------------------------------------+ |
| | Student        | Status      | Score | Submitted (GMT+7)   | Feedback (wrap)     | |
| |----------------+-------------+-------+---------------------+---------------------| |
| | Emma Watson    | [Submitted] |  9.5  | 29/12/2026 14:20    | —                   | |
| | Sophia Davis   | [Expired]   |   —   | —                   | —                   | |
| +----------------------------------------------------------------------------------+ |
+--------------------------------------------------------------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| KPI & Polling | `ProgressTab`, `progressService.js`, `progressPolling.js` | 6 thẻ đọc trực tiếp `stats` từ server (`LP-03/04`); `0` khác `—`; polling mỗi 5 giây không chồng request; lỗi mạng tạm giữ số liệu, `403/404` xóa số liệu (`KT-011`). |

---

## 6. Nhóm Hộp thoại (`Modals`) & Trang Trạng thái Lỗi Hệ thống

### `WF-25` — Các biến thể Hộp thoại trên `Modal.jsx`

![WF-25 & WF-26 — Modals & Error Pages](wireframes/22-modals-and-error-pages.png)

```text
(a) FORM MODAL (Create/Edit Class, Join Class, Upload/Edit Document + Batch)
+--------------------------------------------------+
| Upload Document                              [X] |
| Title:       [ Week 4 Slides__________________ ] | (auto-fill bỏ đuôi mở rộng)
| Description: [ Optional notes_________________ ] |
| Files:       [ Choose file(s) ] (PDF/DOCX/TXT)   |
|  - lec1.pdf [Uploaded]  |  - lec2.pdf [Uploading]| (khi chọn nhiều file tuần tự)
| [FieldError / Lost-response warning banner]      |
|                           [ Cancel ]  [ Upload ] |
+--------------------------------------------------+

(b) DOCUMENT PREVIEW MODAL                         (c) CONFIRM MODAL
+----------------------------------------------+   +-----------------------------------+
| Lecture 01.pdf          [Download]  [X Close]|   | Delete document?              [X] |
+----------------------------------------------+   | This action cannot be undone...   |
| (.txt): <pre> nội dung escape chống XSS      |   |                                   |
| (.pdf): <iframe> Blob URL qua JWT            |   |                                   |
| (.docx): Thẻ metadata GMT+7 + nút Download   |   |  [ Cancel (focus) ]   [ Delete ]  |
+----------------------------------------------+   +-----------------------------------+
```

| Vùng | Component | Hành vi & Ràng buộc |
|---|---|---|
| Khung Modal chung | `Modal`, `modalBehavior.js`, `ConfirmModal`, `DocumentPreviewModal` | Focus trap `Tab`/`Shift+Tab`, đóng bằng `Escape`/backdrop trả focus về nút mở; khi `busy`/`loading` khóa tuyệt đối mọi cách đóng (`KT-012`, `KT-003`). |

### `WF-26` — 5 Trang Lỗi Hệ thống (`/401`, `/403`, `/404`, `/409`, `/network-error`) & `/demo-states`

```text
+--------------------------------------------------------------------------------------+
|                                                                                      |
|                            [AssetImage: state-403 / 404 ...]                         |
|                               403 — Access Denied                                    |
|                    You don't have permission to access this.                         |
|                                                                                      |
|                         [ Go to Classes ]   [ Go Home ]                              |
|                                                                                      |
+--------------------------------------------------------------------------------------+
```

| Trang | Route | Ghi chú |
|---|---|---|
| 5 trang lỗi | `/401`, `/403`, `/404`, `/409`, `/network-error` | Công khai; không có liên kết tới `/demo-states` ở bản production (`GK-03`). |
| Bảng mô phỏng DEV | `/demo-states` | Chỉ nạp lười khi `import.meta.env.DEV === true`; hoàn toàn vắng mặt trong `dist/`. |
