# LearnClass Frontend — Tổng quan Đặc tả theo Spec-Driven Development (SDD)

**Trạng thái:** Bản tổng hợp đặc tả Frontend chính thức (`FE-SDD v2.2`) — hệ thống hóa theo 6 bước SDD từ các đặc tả đã chốt trước từng mốc triển khai
**Biên soạn tổng hợp:** `30/12/2026` (tổng hợp có cấu trúc từ các mốc đặc tả nguồn `09/11/2026` → `30/12/2026`; phụ trách: M2 — Frontend/UI Lead)
**Nguồn căn cứ cấp trên:** [Spec.md](../../Spec.md) (Baseline v2.0, 09/11/2026) · [STAB v1.1](../stabilization/spec.md) (07/12/2026) · [PART-B v1.0](../part-b/spec.md) (27/12/2026) · [RMK v1.0](../remark-desktop/spec.md) (29/12/2026) · [docs/ui-spec.md](../ui-spec.md) (gồm §4.6 `FE-STR-01`)

---

## Các mốc Đặc tả nguồn được tổng hợp vào Bộ hồ sơ này (Source Spec Milestones)

Bộ 6 tài liệu trong `docs/frontend/` được biên soạn tổng hợp ngày `30/12/2026` nhằm chuẩn hóa góc nhìn Frontend theo 6 bước SDD từ các đặc tả đã ban hành trước từng Sprint/Wave:

| Mốc | Ngày đặc tả nguồn | Mốc triển khai áp dụng | Nội dung đặc tả gốc đã khóa trước khi code |
|---|---|---|---|
| **`v1.0`** | `14/11/2026` | UI Prototype & Sprint 1 (`FE-SET-01`, `UI-01`, `FE-VIS-01..04`) | Đặc tả [ui-spec.md](../ui-spec.md) khởi đầu: bảng màu cam đóng băng `FE-D-01..09`, bố cục Core UI từ 8 ảnh mockup, quy ước `AssetImage` không icon và tách tầng `src/services/*`. |
| **`v1.1`** | `18/11/2026` | Sprint 1–3 (`AU`, `CL`, `DOC`, `QZ`, `AS`, `LP`) | Hợp đồng REST API `/api/v1` ([api.md](../api.md)), vòng đời phiên JWT + `tokenVersion`, đồng hồ/autosave Quiz và luồng nộp file Assignment ≤ 10 MB. |
| **`v1.2`** | `07/12/2026` | Đợt ổn định `STAB v1.1` (`STAB-00..12`) | Phân biệt `401 AUTH_INVALID` vs `401` hết phiên, `DocumentRowMenu` portal fixed, `AccountMenu` trên header, trang Quizzes/Assignments toàn cục, tab `Stream` chỉ đọc và trang `Notifications` thật. |
| **`v2.0`** | `27/12/2026` | CR `1c5194f` & Đợt `PART-B v1.0` (`LP-02..04`, `PB-01..06`) | Chấm điểm trực tiếp từng dòng, khôi phục Sidebar 7 mục (`/home`, `/documents`, `/results`), ẩn/hiện lớp cá nhân (`G08`), thông báo Teacher + `Mark all as read`, lọc trạng thái theo `serverTime`, xem trước `.txt`/`.pdf` + upload nhiều file tuần tự và Mobile Drawer `390×844`. |
| **`v2.1`** | `29/12/2026` | `RMK v1.0`, Port Welcome v2 & Kiểm định `SUP/KD/KT` | `Breadcrumb` (`UI-09`), modal Preview rộng `>= 840px`, `@container` 6 thẻ KPI Progress (`KT-017`), kiến trúc Welcome v2 (WebGL shader, 5 figure HTML/CSS, Mascot mèo cam `KT-018`, `PointerFx`), bỏ 24 ảnh chân dung dùng vòng tròn chữ cái đầu tên (`KT-006`/`D5`), xử lý mất phản hồi mạng (`KT-003`, `PM-02/04`) và bộ luật chống Drift tự động. |
| **`v2.2`** | `30/12/2026` | Welcome v2.3, `FE-STR-01`, `CR-DOC-ATTACH` & `CR-AS-SCORE-LABEL` | Trình phát tối giản `MediaSlot` cho 6 video thực tế, mốc kích hoạt Mascot tại `#testimonials`, hiệu ứng Jump & Fast Pop Spotlight (`~1.25s`, refetch 1 lần khi thiếu mục), cộng dồn file qua nhiều lần bấm `Attach` (`CR-DOC-ATTACH`) và nhãn `Score: X / 10` ở Assignment Student (`CR-AS-SCORE-LABEL`). |

---

## 1. Kiến trúc Hồ sơ SDD Frontend & Liên kết 4 Core Artifacts

Để tránh tình trạng nhồi một tài liệu nguyên khối (Monolithic Context) làm loãng ngữ cảnh của coding agent, đặc tả Frontend được phân rã thành **6 tài liệu chuyên biệt tương ứng 6 bước SDD**, điều hướng trực tiếp từ [AGENTS.md](../../AGENTS.md) và [docs/ui-spec.md](../ui-spec.md):

| Bước SDD | Tài liệu trong `docs/frontend/` | Mã Spec | Nội dung đặc tả bắt buộc trước khi triển khai | Tài liệu chung đối chiếu |
|---|---|---|---|---|
| **Bước 1 & 5** | [README.md](README.md) *(tài liệu này)* | `FE-SDD-00` | Product Spec góc nhìn FE, User Flows, Route & Guard Matrix, Lộ trình 5 Phase triển khai & Truy vết | [Spec.md](../../Spec.md), [PLAN.md](../../PLAN.md), [ui-index.md](../ui-index.md) |
| **Bước 2A** | [wireframes-spec.md](wireframes-spec.md) | `FE-SDD-01` | **26 khung ASCII Wireframe (`WF-01` → `WF-26`)** phủ 100% màn hình, tab, modal & trang lỗi | [docs/mockups/README.md](../mockups/README.md), [ui-spec.md](../ui-spec.md) |
| **Bước 2B** | [design-system-spec.md](design-system-spec.md) | `FE-SDD-02` | Design Tokens (`tokens.css`), Typography WOFF2, CSS Component Primitives, Motion & 4 ngưỡng Responsive | [tokens.css](../../frontend/src/styles/tokens.css), [ui-assets.md](../ui-assets.md) |
| **Bước 3** | [component-spec.md](component-spec.md) | `FE-SDD-03` | Cây kiến trúc `frontend/src/` và hợp đồng chi tiết (`Props`, `States`, `A11y/Keyboard`, `Invariants`) cho toàn bộ Component, Hook & 18 Page | [ui-index.md](../ui-index.md), `frontend/src/components/**` |
| **Bước 4** | [technical-spec.md](technical-spec.md) | `FE-SDD-04` | Kiến trúc `UI → Service → Axios`, vòng đời phiên JWT, JSON Error/Payload Contract, Sequence Diagrams, **State Matrix 8 miền** & bảng API `/api/v1` | [docs/api.md](../api.md), `frontend/src/services/*.js` |
| **Bước 6** | [testing-and-anti-drift-spec.md](testing-and-anti-drift-spec.md) | `FE-SDD-05` | Kiến trúc test 3 tầng `0-dependency` (`FE-D-06`), **Mô hình 4 lớp khóa chống AI Drift**, RTM (**40 file test / 246 TC** + **27 bộ TC UI**) | [sourceRules.test.js](../../frontend/test/sourceRules.test.js), [specCompliance.test.js](../../frontend/test/specCompliance.test.js), [docs/tests/ui/README.md](../tests/ui/README.md) |

---

## 2. Product Specification dưới góc nhìn Frontend (Bước 1 SDD)

### 2.1. Đối tượng sử dụng & Nhu cầu giao diện

| Vai trò | Định nghĩa & Bối cảnh | Nhu cầu tương tác bắt buộc trên Frontend |
|---|---|---|
| **Public Visitor** | Người dùng chưa đăng nhập | Khám phá đúng các tính năng có thật của LearnClass trên trang Welcome (`/`), tạo tài khoản mới chọn 1 vai trò cố định (`/register`) hoặc đăng nhập (`/login`). |
| **Teacher** | Giáo viên tạo và sở hữu lớp học | Tạo/sửa/xóa lớp rỗng, sao chép mã lớp 6 ký tự, ẩn/hiện lớp cá nhân, đăng/sửa/xem trước/xóa tài liệu (đơn hoặc nhiều file), soạn/giao/khóa/gia hạn Quiz, rà soát bài làm Quiz của học sinh, tạo `Save & Publish` Assignment, tải bài và chấm điểm trực tiếp từng dòng kèm nhận xét, theo dõi bảng Progress (6 thẻ KPI + polling 5s), xem `/home`, `/notifications`, `/results`. |
| **Student** | Học sinh tham gia nhiều lớp bằng mã | Tham gia lớp tức thì bằng mã 6 ký tự (hoặc mở lại lớp đã tham gia), ẩn/hiện lớp cá nhân, theo dõi hoạt động tại `/home`, `/notifications`, `Stream` (nhảy thẳng tới bài kèm hiệu ứng Fast Pop Spotlight), xem trước/tải tài liệu, làm Quiz 1 lượt có đồng hồ đếm ngược + autosave + lưới câu hỏi, xem điểm ngay và đáp án sau deadline (`QZ-10`), nộp/thay file Assignment trước hạn, xem điểm và nhận xét. |

### 2.2. Tổng hợp 9 nhóm chức năng Frontend cốt lõi

| # | Nhóm chức năng | Phạm vi màn hình / Route chính | Mã yêu cầu Spec ràng buộc |
|---:|---|---|---|
| 1 | **Welcome v2 (`/`)** | Trang giới thiệu 13 khối (WebGL Shader, Hero + 6 chip nổi, IntroVideo cuộn đối xứng, 24 Testimonials mẫu, 5 Figure HTML/CSS ghim cuộn, Benefits, Features, 5 Tutorial video 16:10, FAQ 8 câu, Footer, Linh vật mèo cam) | `FE-D-03`, `FE-D-04`, `FE-D-08`, `FE-D-25..36`, `FE-WEL-01..16`, `FE-MO-02..04` |
| 2 | **Auth & Profile** | `/login`, `/register` (`AuthSplitLayout` thẻ kính mờ, Show/Hide mật khẩu độc lập), `/profile` (sửa Display Name, đổi mật khẩu thu hồi JWT cũ) | `AU-01..06`, `FE-D-18`, `SUP-10`, `SUP-21`, `PB-02.02`, `PB-06.02` |
| 3 | **Global Workspace (7 mục Sidebar)** | `/home` (Recent activity ≤ 15 + Upcoming deadlines ≤ 6), `/notifications` (7 loại Student/Teacher + `Mark all as read`), `/classes`, `/documents`, `/quizzes`, `/assignments` (lọc lớp + lọc trạng thái theo `serverTime`), `/results` (Student cá nhân / Teacher thống kê lớp) | `STAB-07`, `STAB-08`, `STAB-11`, `PB-01`, `PB-05`, `PB-06.01`, `FE-D-19` |
| 4 | **Class Management & Visibility** | `/classes` (`Active classes` / `Hidden classes`, `Hide` / `Unhide` cá nhân, Create/Join/Rejoin), `/classes/:id/*` (Header, Breadcrumb `UI-09`, Join Code + Copy, Edit/Delete/Leave, TabStrip), `/classes/:id/members` | `CL-01..06`, `PB-04`, `RMK-03.01`, `SUP-09`, `KT-010`, `KT-011`, `PM-03`, `PM-04` |
| 5 | **Class Stream & Jump Spotlight** | `/classes/:id/stream` (chỉ đọc, sắp theo `publishedAt ?? createdAt`), nhảy tới Document/Quiz trong tab đích với hiệu ứng Fast Pop Spotlight (`~1.25s`) | `FE-D-11`, `STAB-09`, `FE-STR-01` |
| 6 | **Document Management** | `/classes/:id/documents`, `/documents`: upload đơn/nhiều file tuần tự (cộng dồn qua nhiều lần bấm `Attach`, `CR-DOC-ATTACH`) PDF/DOCX/TXT ≤ 10 MB, autofill tiêu đề, xem trước `.txt`/`.pdf` qua JWT Blob URL, sửa/thay file/xóa, menu thao tác portal `DocumentRowMenu` | `DOC-01..05`, `STAB-04/05`, `PB-02.03`, `PB-06.03`, `RMK-01`, `KT-003`, `CR-DOC-ATTACH` |
| 7 | **Quiz Management & Taking** | `/classes/:id/quizzes`: Teacher soạn thảo 4 đáp án/1 đáp án đúng, 5 preset Time Limit (`15/30/45/60/90`), lưu không trùng (`SUP-16`), khóa sửa/chỉ gia hạn sau Attempt đầu (`QZ-11`); Student làm 1 câu/màn + lưới câu hỏi + timer + autosave + đối chiếu mất mạng (`PM-02`) + rà soát đáp án sau deadline (`QZ-10`) | `QZ-01..11`, `PB-02.04`, `SUP-16`, `KT-004`, `PM-01`, `PM-02` |
| 8 | **Assignment & Direct Grading** | `/classes/:id/assignments`: Teacher tạo `Save Draft` / `Save & Publish` chống tạo trùng, đính/thay/bỏ file đề, khóa theo `AS-09`, chấm điểm trực tiếp từng dòng (`CR 1c5194f`) có `fileVersion` + cảnh báo rời trang (`SUP-19`); Student tải đề, nộp/thay file PDF/DOCX ≤ 10 MB trước hạn, xem `Score: X / 10` (`CR-AS-SCORE-LABEL`) | `AS-01..10`, `CR 1c5194f`, `PB-02.04`, `RMK-02`, `SUP-19`, `PM-09`, `CR-AS-SCORE-LABEL` |
| 9 | **Learning Progress** | `/classes/:id/progress` (Teacher): bộ chọn Quiz/Assignment đã phát hành, 6 thẻ KPI đọc trực tiếp `stats` từ server (co giãn `@container` `KT-017`), bảng trạng thái từng học sinh, polling 5s giữ số liệu khi lỗi mạng tạm thời (`KT-012`) | `LP-01..04`, `RMK-03`, `KT-012`, `KT-017` |

### 2.3. Ranh giới Ngoài phạm vi & Quyết định mở trên Giao diện (`FE-D-04`, `Spec §3.3`)

- **Ngôn ngữ & Chủ đề:** Giao diện sản phẩm cố định 100% tiếng Anh (`FE-D-02`), không có công tắc đổi ngôn ngữ, không có Dark Mode.
- **Tính năng ngoài phạm vi:** Không tạo UI và không quảng bá tính năng AI, xác thực email/quên mật khẩu, OAuth, thanh toán, ứng dụng di động gốc, đăng bài/bình luận tự do trên tab `Stream` (`FE-D-11`), ngân hàng câu hỏi, nộp nhiều file cho Assignment, xuất Excel hay dashboard xếp hạng từng học sinh.
- **Quyết định mở & Ngoại lệ phạm vi đã chốt:**
  - `PM-11`: Độ tương phản màu cam `#F97316` trên nền sáng ở trang Welcome dưới ngưỡng WCAG AA — để mở chờ quyết định thiết kế theo `D12` nhằm bảo toàn bảng màu đóng băng `FE-D-09`.
  - `FE-D-08`: 24 lời chứng thực trên Welcome là nhân vật hư cấu mẫu, bắt buộc thay bằng dữ liệu thật hoặc gỡ khối trước khi phát hành công khai.
  - `RMK-D-04`: Tối ưu chuẩn mực cho Desktop `>= 1280px` và không tràn ngang từ `768px`; nhóm lỗi hiển thị Mobile/Tablet đã biết (`UI-03`, `UI-06`, `UI-10`, bảng Documents của Teacher ở `390px`) được tạm hoãn theo quyết định phạm vi `RMK v1.0`.

---

## 3. Luồng tương tác Người dùng Chuẩn (Frontend User Flows)

### 3.1. Flow A — Công khai, Xác thực & Khôi phục Đích đến

```mermaid
flowchart TD
    W["WelcomePage (/)"] -->|"Get started / Sign up"| R["RegisterPage (/register)"]
    W -->|"Sign in"| L["LoginPage (/login)"]
    W -->|"Open app (đã đăng nhập)"| C["ClassListPage (/classes)"]

    R -->|"Đăng ký thành công (Teacher/Student)"| L
    L -->|"Đăng nhập thành công"| CheckFrom{"Có ?from=... nội bộ hợp lệ?"}
    CheckFrom -->|"Có (loginRedirect.js)"| Target["Quay lại đúng URL + query trước đó"]
    CheckFrom -->|"Không"| C

    L -->|"401 AUTH_INVALID"| LForm["Giữ form & hiện lỗi inline (không reload)"]
    App["Bất kỳ màn hình riêng tư nào"] -->|"401 hết phiên (token khớp hiện tại)"| Clear["clearSessionStorage() → /login?from=..."]
    App -->|"AccountMenu → Switch account / Sign out"| Guard{"Còn điểm chưa lưu?"}
    Guard -->|"Hủy"| App
    Guard -->|"Xác nhận"| Logout["POST /auth/logout → /login"]
```

### 3.2. Flow B — Hành trình Giáo viên (Teacher)

```mermaid
flowchart TD
    Start["ClassListPage (/classes)"] -->|"Create Class (Modal)"| Created["Nhận Join Code 6 ký tự → Copy"]
    Start -->|"Hide / Unhide"| Vis["Chuyển Active / Hidden classes"]
    Start -->|"Mở lớp"| Detail["ClassDetailPage (/classes/:id/stream)"]

    Detail -->|"Tab Documents"| Doc["Upload đơn / Batch PDF-DOCX-TXT → Preview / Edit / Delete"]
    Detail -->|"Tab Quizzes"| QzList["Tạo Draft → Soạn câu hỏi + Preset Time Limit"]
    QzList -->|"Publish"| QzPub["Đã giao (Chưa có Attempt: sửa/xóa; Đã có Attempt: chỉ gia hạn QZ-11)"]
    QzPub -->|"View Attempts → View"| QzRev["QuizResultView (xem từng bài làm học sinh)"]

    Detail -->|"Tab Assignments"| AsForm["Save Draft hoặc Save & Publish (chống tạo trùng)"]
    AsForm -->|"Publish thành công"| MascotAssign["Mascot chạy Assigned! (1 lần)"]
    AsForm -->|"View Submissions (sau Deadline)"| Grade["AssignmentSubmissionsView: Chấm trực tiếp từng dòng + Feedback"]
    Grade -->|"Rời trang khi chưa lưu"| Unsaved["ConfirmModal giữ chân (useUnsavedChangesGuard)"]

    Detail -->|"Tab Members"| Mem["Xem danh sách & Remove học sinh chưa có hoạt động (CL-04)"]
    Detail -->|"Tab Progress"| Prog["Chọn Quiz/Assignment → 6 thẻ KPI server + Polling 5s"]

    Sidebar["Global Sidebar"] --> GHome["/home (Activity + Deadlines)"]
    Sidebar --> GNotif["/notifications (Submission & New Member + Mark all)"]
    Sidebar --> GRes["/results (Thống kê stats lớp → nhảy sang Progress)"]
```

### 3.3. Flow C — Hành trình Học sinh (Student)

```mermaid
flowchart TD
    Start["ClassListPage (/classes)"] -->|"Join Class (mã 6 ký tự)"| Join{"Mã hợp lệ?"}
    Join -->|"Mới tham gia / alreadyJoined"| Detail["ClassDetailPage (/classes/:id/stream)"]
    Join -->|"Sai mã / lỗi"| JoinErr["Hiển thị lỗi tiếng Anh trong Modal"]

    Sidebar["Global Sidebar"] --> GHome["/home (Activity + Deadlines chưa nộp)"]
    Sidebar --> GNotif["/notifications (5 loại Student + Mark all)"]
    GNotif -->|"PATCH /read → GET /target"| Jump["Điều hướng tới lớp / tab đích"]
    Detail -->|"Bấm mục Stream"| Jump

    Jump -->|"Document / Quiz"| Spot["Fast Pop Spotlight ~1.25s (FE-STR-01)"]
    Spot --> Doc["Tab Documents: Preview .txt/.pdf (JWT Blob) / Download"]
    Spot --> Qz["Tab Quizzes: Start / Continue Quiz"]

    Qz --> Take["QuizTakeView: 1 câu/màn + Lưới câu hỏi + Timer + Autosave"]
    Take -->|"Nộp thủ công / Hết giờ"| Submit{"Phản hồi mạng?"}
    Submit -->|"OK"| Result["QuizResultView: Xem điểm ngay; xem đáp án sau Deadline (QZ-10)"]
    Submit -->|"Mất phản hồi (isResponseLost)"| Reconcile["reconcileAttemptStatusAfterSubmit() + Toast (PM-02)"]

    Detail -->|"Tab Assignments"| AsView["Tải file đề → Nộp / Thay file PDF-DOCX ≤ 10 MB trước hạn"]
    AsView -->|"Nộp/thay thành công"| MascotSub["Mascot chạy Turned in!"]
    AsView -->|"Sau khi Teacher chấm"| AsGrade["Xem điểm & Nhận xét (và tại /results)"]
```

---

## 4. Bản đồ Tuyến đường & Phân quyền Giao diện (Route & Guard Matrix)

Hợp đồng định tuyến thực thi tại [frontend/src/routes.jsx](../../frontend/src/routes.jsx) và [frontend/src/pages/ClassDetailPage.jsx](../../frontend/src/pages/ClassDetailPage.jsx):

| Đường dẫn (`Route`) | Trang / Component | Quyền truy cập | Query Params hợp đồng | Hành vi bảo vệ & Điều hướng |
|---|---|---|---|---|
| `/` | `WelcomePage` | Công khai | Neo `#intro`, `#testimonials`, `#features`, `#benefits`, `#capabilities`, `#tutorials`, `#faq` | Đã đăng nhập thì Navbar đổi thành nút `Open app` → `/classes`. |
| `/login` | `LoginPage` | Công khai | `?from=<encodedPath>` | Chặn chuyển hướng ra miền lạ (`KD-05`); giữ lỗi `AUTH_INVALID` tại chỗ. |
| `/register` | `RegisterPage` | Công khai | — | Chọn vai trò cố định `TEACHER` hoặc `STUDENT`; thành công chuyển sang `/login`. |
| `/home` | `HomePage` | `RequireAuth` | — | Fan-out API thật `<= 4` qua các lớp được phép; tự động tải lại khi `403`. |
| `/notifications` | `NotificationsPage` | `RequireAuth` | — | Cả Student (5 loại) & Teacher (2 loại); `Mark all as read`. |
| `/classes` | `ClassListPage` | `RequireAuth` | — | **Trang đích mặc định sau đăng nhập**; hỗ trợ `Active` / `Hidden classes`. |
| `/classes/:id/stream` | `ClassDetailPage` → `StreamTab` | Thành viên / Chủ lớp | — | Tab mặc định khi mở `/classes/:id`; lỗi `403 → /403`, `404 → /404`. |
| `/classes/:id/documents` | `ClassDetailPage` → `DocumentsTab` | Thành viên / Chủ lớp | `?documentId=<id>` | Kích hoạt `useItemSpotlight` (`FE-STR-01`) rồi dọn query sau hiệu ứng. |
| `/classes/:id/quizzes` | `ClassDetailPage` → `QuizzesTab` | Thành viên / Chủ lớp | `?quizId=<id>` | Kích hoạt `useItemSpotlight` (`FE-STR-01`); rẽ nhánh `QuizTakeView` / `QuizResultView`. |
| `/classes/:id/assignments` | `ClassDetailPage` → `AssignmentsTab` | Thành viên / Chủ lớp | `?assignmentId=<id>` | Mở thẳng màn chi tiết/nộp bài (Student) hoặc Editor/Submissions (Teacher). |
| `/classes/:id/members` | `ClassDetailPage` → `MembersTab` | **Chỉ Teacher chủ lớp** | — | Ẩn khỏi `TabStrip` của Student; truy cập URL trực tiếp bị chặn (`U-14`). |
| `/classes/:id/progress` | `ClassDetailPage` → `ProgressTab` | **Chỉ Teacher chủ lớp** | `?type=quiz\|assignment&id=<itemId>` | Đồng bộ chọn đúng bài khi mở từ `/results` và bền sau `F5` (`AUD-04`). |
| `/documents` | `OverviewDocumentsPage` | `RequireAuth` | `?classId=<id>` | Kho tài liệu xuyên lớp, xem trước & tải file qua JWT, deep-link về lớp. |
| `/quizzes` | `OverviewQuizzesPage` | `RequireAuth` | `?classId=<id>&status=<group>` | Lọc lớp & nhóm trạng thái theo `serverTime`, bền sau `F5`. |
| `/assignments` | `OverviewAssignmentsPage` | `RequireAuth` | `?classId=<id>&status=<group>` | Như trên + nhóm `Ready to grade` & cột `Grading` cho Teacher. |
| `/results` | `ResultsPage` | `RequireAuth` | `?classId=<id>` | Student xem điểm cá nhân; Teacher xem `stats` tổng hợp từ server. |
| `/profile` | `ProfilePage` | `RequireAuth` | — | Sửa `Display Name` (`AU-05`) & đổi mật khẩu (`AU-06`). |
| `/401`, `/403`, `/404`, `/409`, `/network-error` | `UnauthorizedPage`, `ForbiddenPage`, `NotFoundPage`, `ConflictPage`, `NetworkErrorPage` | Công khai | — | Mọi route không khớp (`*`) chuyển hướng về `/404`. |
| `/demo-states` | `DemoStatesPage` *(lazy)* | **Chỉ `import.meta.env.DEV`** | — | Không tồn tại route và không đóng gói chunk vào `dist/` bản production. |

---

## 5. Lộ trình Triển khai theo Giai đoạn & Truy vết (Bước 5 SDD)

Toàn bộ quá trình triển khai từ đặc tả sang mã nguồn được chia thành **5 Phase tuần tự**, mỗi Phase gắn với mã step trong Plan và bằng chứng nghiệm thu thực tế:

| Phase | Thời điểm | Các mã Plan / Case triển khai | Đầu ra theo Đặc tả SDD | Bằng chứng nghiệm thu |
|---|---|---|---|---|
| **Phase 1 — Foundation & Design Tokens** | `13–14/11/2026` (`v1.0`) | `FE-SET-01`, `UI-01` | Khung Vite + React 18 + React Router 6 + Axios (`0` thư viện icon), `tokens.css`, `strings.js`, `AssetImage`, `MediaSlot`, `Loading`, `EmptyState`, `FieldError`, `ConfirmModal`, `Toast`, `ErrorBoundary`, hooks nền. | [evidence/ui.md](../../evidence/ui.md), [evidence/sprint-1.md](../../evidence/sprint-1.md) |
| **Phase 2 — Core UI & Mockup Alignment** | `14–17/11/2026` (`v1.0`) | `FE-WEL-01..07`, `FE-AUTH/CLS/DOC/QZ/AS/PRG/SYS-01`, `FE-VIS-01..04`, `FE-QA-01` | Các màn hình cốt lõi bám bố cục 8 ảnh `docs/mockups/01..08.png` trên bảng màu cam đóng băng (`FE-D-09`), `Layout`, `PageHeader`, `TabStrip`, `FileChip`, `StatusBadge`, `QuizTakeView` 1 câu/màn + lưới câu hỏi. | [evidence/ui.md](../../evidence/ui.md), [plans/ui/README.md](../../plans/ui/README.md) |
| **Phase 3 — Real API Integration & Stabilization** | `18/11 – 12/12/2026` (`v1.1`, `v1.2`) | Sprint 1–3 (`AU/CL/DOC/QZ/AS/LP`), `STAB-00..12` | Nối 100% `src/services/*` vào Spring Boot `/api/v1`, chuẩn hóa phiên JWT (`STAB-02`), menu portal tài liệu (`STAB-05`), `AccountMenu` (`STAB-07`), Global Quizzes/Assignments (`STAB-08`), Stream thật (`STAB-09`), Notifications thật (`STAB-11`). | [evidence/sprint-1.md](../../evidence/sprint-1.md)..[sprint-3.md](../../evidence/sprint-3.md), [evidence/stabilization.md](../../evidence/stabilization.md) |
| **Phase 4 — Global 7-Item Shell, Part B & Desktop Polish** | `27–29/12/2026` (`v2.0`, `v2.1`) | `CR 1c5194f`, `PB-01..06`, `RMK-01..05` | Chấm bài trực tiếp từng dòng, Sidebar 7 mục (`/home`, `/documents`, `/results`), Auth 100% tiếng Anh + Show/Hide, Autofill + `Save & Publish` + Quiz Presets, Hide/Unhide lớp, Notifications Teacher + `Mark all as read`, lọc `serverTime`, Switch account, Preview `.txt/.pdf` & Batch upload, Drawer mobile, `Breadcrumb` `UI-09`. | [evidence/part-b.md](../../evidence/part-b.md), [evidence/remark-desktop.md](../../evidence/remark-desktop.md) |
| **Phase 5 — Welcome v2, Spotlight & Audit Hardening** | `29–30/12/2026` (`v2.1`, `v2.2`) | Phase B UI Port (`c180cd0`), `AUD-01..09`, `SUP-01..23`, `KD-01..13`, `KT-001..026`, `PM-01..10`, `CR-DOC-ATTACH`, `CR-AS-SCORE-LABEL`, `FE-STR-01` | Welcome v2 (WebGL shader, 5 HTML/CSS Figures, 6 video thật, 24 lời chứng thực chữ cái đầu tên `KT-006`/`D5`), bộ Motion, `PointerFx` opt-in, `Mascot` mèo cam (`FE-MO-03`/`KT-018`), `useItemSpotlight` (`FE-STR-01`), cộng dồn file `Attach` (`CR-DOC-ATTACH`), nhãn `Score: X / 10` (`CR-AS-SCORE-LABEL`), font WOFF2 tự phục vụ (`KT-025`), bộ **40 file test (`246/246 PASS` ở 3 múi giờ)**. | [evidence/ui.md](../../evidence/ui.md), [evidence/supervisor-audit-remediation.md](../../evidence/supervisor-audit-remediation.md), [evidence/kt-remediation.md](../../evidence/kt-remediation.md) |

### Bản đồ Truy vết 4 Core Artifacts cho Frontend

| Artifact | Vai trò trong Harness | Tài liệu hiện hành của Frontend |
|---|---|---|
| **01 · SPEC** (*What?*) | Định nghĩa yêu cầu, wireframe, design system, hợp đồng component/API & luật bất biến | [Spec.md](../../Spec.md), [docs/ui-spec.md](../ui-spec.md), bộ 6 tài liệu trong `docs/frontend/` |
| **02 · PLAN** (*How?*) | Chia nhỏ đầu việc theo thứ tự phụ thuộc & cổng kiểm GATE | [PLAN.md](../../PLAN.md), [plans/ui/README.md](../../plans/ui/README.md), `plans/{sprint-1..3,stabilization,part-b,remark-desktop}/` |
| **03 · CURRENT** (*Where are we?*) | Lưu trạng thái phiên, bảng tra code & bước tiếp theo | [CURRENT.md](../../CURRENT.md), [docs/ui-index.md](../ui-index.md) |
| **04 · EVIDENCE** (*How do we know?*) | Lưu kết quả unit test 3 múi giờ, bundle audit & log/ảnh trình duyệt thật | `evidence/{ui,sprint-1..3,stabilization,part-b,remark-desktop,kt-remediation}.md`, `frontend/test/*.test.js` |
