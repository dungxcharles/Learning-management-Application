# LearnClass Frontend — Đặc tả Kỹ thuật & Hợp đồng Tích hợp Dữ liệu (Technical Specification)

**Mã tài liệu:** `FE-SDD-04` · **Phiên bản:** `v2.2` · **Bước SDD:** Bước 4 (*Frontend Technical Specification*)  
**Lịch sử chốt đặc tả trước triển khai:** `v1.0` (14/11/2026 — kiến trúc tách tầng `UI → services/*` & hợp đồng lỗi) → `v1.1` (18/11/2026 — nối `/api/v1` thật, JWT Interceptor, Quiz autosave/timer, upload ≤ 10 MB) → `v1.2` (07/12/2026 — `STAB` phân biệt `401`, fan-out `overviewService`, `streamData`, `notificationData`) → `v2.0` (27/12/2026 — `PART-B` `LP-02..04` `stats`, `classVisibility`, `globalStatusFilter` `serverTime`, Blob preview) → `v2.1` (29/12/2026 — `SUP/KD/KT` `isCurrentToken`, `503` giữ phiên, `isResponseLost`, `progressPolling`, `passwordRules` 72-byte) → `v2.2` (30/12/2026 — đồng bộ deep-link `FE-STR-01`)  
**Tệp thực thi chuẩn:** [axios.js](../../frontend/src/api/axios.js) · `frontend/src/services/*.js` · `frontend/src/utils/*.js` · [docs/api.md](../api.md) · [Spec.md](../../Spec.md) (§5, §9.2, §10.2, §11)

---

## 1. Kiến trúc Phân tầng Dữ liệu & Cô lập Môi trường

```mermaid
flowchart LR
    UI["Pages & Components (src/pages, src/components)"] -->|"Gọi hàm miền"| SVC["Domain Services (src/services/*Service.js)"]
    UI -->|"Biến đổi thuần"| ADAPT["Pure Data Adapters & Policies (*Data.js, *Policy.js, src/utils/*)"]
    SVC -->|"Gọi HTTP"| AX["Axios Client (src/api/axios.js · baseURL: /api/v1)"]
    AX -->|"REST + JWT"| BE["Spring Boot Backend (PostgreSQL 15 bảng)"]
    DEV["DemoStatesPage (chỉ import.meta.env.DEV)"] -.->|"Nạp lười lazy()"| MOCK["src/mock/db.js"]
```

- **Quy tắc cấm nhảy tầng:** Không file nào trong `src/pages/` hay `src/components/` được phép import trực tiếp `src/api/axios.js`; mọi lời gọi mạng bắt buộc đi qua `src/services/*`.
- **Cô lập tuyệt đối Mock Data (`FE-D-01`, `AUD-07`):** Chỉ duy nhất `src/pages/DemoStatesPage.jsx` được phép dùng `src/mock/db.js`, và route `/demo-states` trong `src/routes.jsx` được bọc sau điều kiện `import.meta.env.DEV`. Bản đóng gói production (`vite build`) có **0 chunk `DemoStatesPage`** và **0 tham chiếu mock**.

---

## 2. Cơ chế Xác thực, Vòng đời Phiên & HTTP Interceptor (`axios.js` & `authService.js`)

### 2.1. Khởi tạo & Đồng bộ Phiên
1. Khi ứng dụng khởi chạy, `App.jsx` gọi `authService.initSession()` (`GET /api/v1/users/me`) trước khi mở khóa `AppRoutes`, đảm bảo F5 giữ phiên hợp lệ (`AU-03`) mà không đá người dùng về `/login` oan.
2. Thông tin phiên lưu ở `localStorage` (`jwt`, `user`). Các thành phần giao diện (`AccountMenu`, `WelcomeNavbar`, `HomePage`, `NotificationsPage`, `ResultsPage`, `ProfilePage`, `GlobalResourcesPage`) đăng ký `authService.subscribe(listener)` để nhận biết ngay khi đổi tên, đổi tài khoản hoặc hết phiên (`KD-05`).

### 2.2. Hợp đồng Axios Interceptor (`src/api/axios.js`)
- **Request Interceptor:** Tự động đính header `Authorization: Bearer <jwt>` cho mọi request khi `localStorage.getItem('jwt')` tồn tại.
- **Chuẩn hóa Lỗi (`Spec §10.2`):** Chuyển đổi body lỗi chuẩn từ Backend `{ timestamp, status, errorCode, message, fieldErrors }` lên đối tượng lỗi (`error.status`, `error.code`, `error.fieldErrors`, `error.message`).
- **4 Quy tắc Bảo vệ Phiên sống còn:**
  1. **Đăng nhập sai (`401 AUTH_INVALID`):** Request đăng nhập gắn cờ `handleLoginErrorLocally: true` → interceptor không xóa trang, không reload; `LoginPage` giữ nguyên dữ liệu form và hiện lỗi inline (`STAB-02.01`).
  2. **Hết phiên / Token bị thu hồi (`401` ở API riêng tư):** Chỉ xóa phiên khi `isCurrentToken(error.config) === true` (token bị từ chối khớp token đang lưu trong `localStorage`) để **phản hồi `401` đến muộn từ phiên cũ không bao giờ giết phiên mới đăng nhập** (`SUP-10`). Khi khớp, gọi `clearSessionStorage()` (`services/sessionStorage.js` — xóa `jwt`, `user` và toàn bộ khóa bản nháp Quiz `quiz-draft:*`, giữ nguyên preference ngoài phiên) rồi chuyển về `/login?from=<url hiện tại>` thông qua `buildLoginUrl` (`services/loginRedirect.js`).
  3. **Sự cố hạ tầng (`503 SERVICE_UNAVAILABLE` & mất kết nối mạng):** Không khẳng định gì về tính hợp lệ của phiên → **tuyệt đối giữ nguyên JWT, phiên đăng nhập và bản nháp Quiz** (`SUP-23`).
  4. **Đăng xuất & Chuyển tài khoản (`Switch account` / `Sign out`):** Trước khi gọi `POST /api/v1/auth/logout` (thu hồi `tokenVersion` trên server), `AccountMenu` gọi `confirmUnsavedLeave()` (`hooks/unsavedChangesRegistry.js`) để cảnh báo nếu giáo viên còn điểm chưa lưu (`KD-11`).

---

## 3. Ma trận Trạng thái Giao diện theo Miền Chức năng (State Behavior Matrix)

| Miền / Màn hình | `Loading` | `Success` | `Empty` | `Validation (400)` | `403 / 404` | `Conflict (409)` | `Lost HTTP Response / Network` | `Refresh / Polling` |
|---|---|---|---|---|---|---|---|---|
| **Auth & Profile** (`Login`, `Register`, `Profile`) | Khóa nút, hiện `<Loading>` | Đăng nhập chuyển về `?from=` hoặc `/classes`; Profile hiện thông báo xanh giữ bền inline (`KD-04`) | — | Kiểm trước client (`passwordRules.js` ≤ 72 byte UTF-8) + map `fieldErrors` 100% tiếng Anh vào `FieldError` | — | Username trùng map thành `STRINGS.auth.errors.usernameTaken` | Báo lỗi tiếng Anh, giữ nguyên form, không mất dữ liệu đang nhập | F5 gọi `initSession()` giữ phiên |
| **Classes** (`ClassListPage`, `ClassDetailPage`) | Spinner căn giữa; khóa thao tác modal (`busy`) | Phân tách `Active` / `Hidden` (`classVisibility.js`); `alreadyJoined` mở thẳng lớp giữ trạng thái ẩn (`SUP-09`) | `/classes` dùng `EmptyState variant="hero"` (`240×240`, `FE-D-20`) | `validateClassName` (3–150 ký tự sau trim) chặn gửi request (`PM-03`) | `ClassDetailPage`: `403 → /403`, `404 → /404` | Xóa lớp còn dữ liệu (`CL-05`) hoặc rời/xóa TV đã có hoạt động (`CL-04`): hiện lý do | Tạo lớp mất phản hồi (`PM-04`): giữ modal, tải lại danh sách, báo có thể đã tạo, không tự gửi lặp | Đổi lớp nhanh hủy request cũ qua `createRequestGuard` + `AbortController` (`SUP-20`) |
| **Documents** (`DocumentsTab`, `DocumentPreviewModal`) | Spinner tải bảng / tải blob; khóa modal khi upload | Upload đơn/nhiều file tuần tự báo kết quả từng file; Preview `.txt` (`<pre>`) / `.pdf` (`<iframe>` Blob URL) / `.docx` (metadata) | `EmptyState` (phân biệt rõ với lỗi tải `KD-07`) | Kiểm đuôi PDF/DOCX/TXT và ≤ 10 MB trước khi gửi (`documentFileSelection.js`) | `403` khi preview không logout; báo không có quyền | Tải lại danh sách mới nhất | Upload mới mất phản hồi (`KT-003`): giữ modal, tải lại danh sách, báo *"The connection was lost..."* | Thu hồi `URL.revokeObjectURL` khi đóng modal/unmount |
| **Quizzes — Teacher** (`QuizzesTab`) | Khóa nút Save/Publish | Lưu câu hỏi + cài đặt; hiện preset `15/30/45/60/90` phút | `EmptyState` danh sách Quiz | Liên kết lỗi từng câu qua `aria-describedby`; không chọn sẵn đáp án đúng ở câu mới | Chuyển trang lỗi hoặc toast `403` | Đã có học sinh bắt đầu (`QZ-11`): khóa câu hỏi/cấu hình, chỉ mở gia hạn Deadline, tải lại form & danh sách | `saveQuizWithQuestions` giữ `quizId` đã tạo khi lưu câu hỏi lỗi để bấm lưu lại không tạo Quiz thứ hai (`SUP-16`) | Tải lại sau `409` / Publish / Delete |
| **Quizzes — Student** (`QuizTakeView`, `QuizResultView`) | Spinner tải đề / nút `Submitting...` | 1 câu/màn + lưới câu hỏi + `Saving... / All changes saved`; điểm hiện ngay sau nộp; đáp án chỉ hiện sau Deadline (`QZ-10`) | Chưa có bài nào | Câu bỏ trống hiện `ConfirmModal` cảnh báo trước khi nộp | `403/404` báo lỗi và không tạo Attempt | Quá hạn / đã nộp: tự đồng bộ sang kết quả hoặc báo khóa | Mất phản hồi khi nộp (`isResponseLost`): gọi `reconcileAttemptStatusAfterSubmit()` kiểm 1 lần; rời trang xong vẫn báo Toast (`describeLeftSubmit`, `PM-02`) | Khôi phục nháp từ `quizDraftStorage` + đồng hồ `serverTime` |
| **Assignments & Grading** (`AssignmentsTab`, `AssignmentSubmissionsView`) | Khóa nút trong lúc gửi file/điểm | `Save & Publish` chống trùng (`PB-02.04`); chấm trực tiếp từng dòng (`CR 1c5194f`); Mascot `Assigned!` / `Turned in!` | `EmptyState` danh sách bài tập / bài nộp | Kiểm file PDF/DOCX ≤ 10 MB; kiểm điểm `0..10` | Báo `403` bằng toast tiếng Anh | Khóa nội dung/xóa sau bài nộp (`AS-09/10`); chấm bài lệch `fileVersion` (`409`): báo lỗi và tải lại ngay | Upload thay file lỗi: server & UI giữ nguyên file cũ; rời trang lúc còn điểm chưa lưu bật `ConfirmModal` (`SUP-19`) | Polling bảng bài nộp không chồng request khi mạng chậm |
| **Progress** (`ProgressTab`) | Spinner tải lần đầu | 6 thẻ KPI đọc trực tiếp `stats` từ server (`LP-03/04`); `0` khác `—` | `EmptyState` khi chưa có bài đã giao hoặc chưa có học sinh | — | `403 / 404`: `resolveProgressFailure` trả `clear` → xóa số liệu (`KT-011`) | — | Lỗi mạng tạm khi polling: `resolveProgressFailure` trả `keep` → giữ số liệu cũ + hiện `role="status"` 1 lần (`KT-011`) | Polling mỗi 5 giây theo `classId/type/id` |
| **Global Overview & Notifications** (`/home`, `/documents`, `/quizzes`, `/assignments`, `/results`, `/notifications`) | Spinner tải fan-out / khóa `Mark all as read` | Tổng hợp xuyên lớp (fan-out `<= 4`), đồng bộ URL `?classId=&status=`; Notifications `PATCH /read → GET /target` | `EmptyState` chỉ hiện khi 0 item **và** 0 lỗi (`PB-01`) | — | `403` ở 1 lớp trong fan-out: bỏ lớp đó, báo *"Your class access has changed."* và tải lại danh sách lớp | — | **Partial Error:** giữ nguyên dữ liệu các lớp thành công, liệt kê lớp lỗi kèm nút `Retry` chỉ gọi lại đúng phần lỗi | Hủy request cũ bằng `AbortController` + guard `scope` phiên |

---

## 4. Các Bất biến Dữ liệu & Mẫu Kỹ thuật Phía Client (`src/services/*` & `src/utils/*`)

1. **Chuẩn hóa Giờ `GMT+7` & Hạn nộp theo `serverTime` (`utils/dateTime.js`, `globalStatusFilter.js`, `quizEditPolicy.js`):**
   - Toàn bộ ngày giờ hiển thị đi qua `formatDateTimeGmt7` / `formatDateTimeGmt7Label` (`DD/MM/YYYY HH:mm`, kèm nhãn `GMT+7`), tuyệt đối không dùng `toLocaleDateString` hay `Intl.DateTimeFormat` trực tiếp (`KT-005`).
   - Điều kiện biên quá hạn dùng so sánh microsecond UTC từ `serverTime`: **`deadlineUs < serverUs`** (khớp `Spec §5.2` & Backend `now.isAfter(deadline)`, `AUD-05`). Khi giáo viên sửa bài mà không đổi ô Deadline, `resolveQuizDeadline` và `resolveAssignmentDeadline` bảo toàn nguyên phần giây/microsecond gốc (`PM-01`, `PB-02.04`).
2. **Định dạng Điểm số Duy nhất (`utils/formatScore.js`, `utils/scoreTone.js`):**
   - Hàm duy nhất `formatScore(value)` được tái dùng toàn app (`8.00 → '8'`, `7.50 → '7.5'`, `6.67 → '6.67'`, `0 → '0'`, `null/undefined → '—'`, `KT-002`). Tuyệt đối phân biệt điểm `0` với chưa có điểm (`—` / `Awaiting grade`).
3. **Chống Race-Condition & Giới hạn Fan-out Đồng thời:**
   - Mọi trang tổng hợp (`/home`, `/documents`, `/quizzes`, `/assignments`, `/results`) dùng chung mức đồng thời tối đa **`MAX_CONCURRENCY = 4`** (`overviewDocumentsData.js`, `overviewHomeData.js`, `overviewResultsData.js`, `globalStatusFilter.js`) kết hợp `AbortController` và khóa `scope = "${user.id}:${user.role}:${jwt}"` để đổi tài khoản không bao giờ rò dữ liệu chéo.
   - Các tab trong lớp kết hợp `createRequestGuard` (`quizResultAdapter.js`) và `useScreenGuard` (`hooks/useScreenGuard.js`).
4. **Độ tin cậy Mất phản hồi Mạng & Hàng đợi (`utils/networkError.js`, `quizAutosaveQueue.js`, `assignmentSavePublish.js`):**
   - `isResponseLost(err)` phân biệt request đã gửi đi nhưng mất phản hồi HTTP (server có thể đã lưu) với lỗi từ chối rõ ràng từ server (`KT-003`, `PM-02`, `PM-04`).
   - `quizAutosaveQueue.js` xếp hàng lưu tuần tự đáp án; `quizDraftStorage.js` lưu nháp tạm theo phiên; `createSaveAndPublishCoordinator` bảo vệ luồng `Save & Publish` chống double-submit và tạo bản nháp trùng.
5. **Tiện ích Dùng chung khác (`src/utils/*.js`):**
   - `clipboard.js` (`copyText`): sao chép mã lớp, trả `Promise<boolean>` thay vì ném lỗi khi trình duyệt chặn clipboard (`KT-009`).
   - `formatCount.js` (`formatCount`): số ít/số nhiều tiếng Anh (`1 question`, `2 questions`, `RMK-04.03`).
   - `initials.js` (`getInitials`): chữ cái đầu fallback cho `TestimonialAvatar` & avatar tài khoản.
   - `scrollScheduler.js` (`subscribeScroll`): gom toàn bộ listener cuộn của Welcome v2 vào 1 vòng `requestAnimationFrame` duy nhất (`FE-D-26`).

---

## 5. Bảng Hợp đồng Tích hợp API Toàn diện (Frontend Service ↔ Backend `/api/v1`)

Đối chiếu đầy đủ 9 service gọi API thật với [docs/api.md](../api.md):

| Service (`src/services/`) | Phương thức FE | HTTP Method & Endpoint (`/api/v1/...`) | Adapter / Pure Helper liên quan | Mã lỗi chính xử lý |
|---|---|---|---|---|
| **`authService.js`** | `login`, `register`, `fetchMe`, `initSession`, `updateProfile`, `changePassword`, `logout`, `switchAccount` | `POST /auth/login`, `POST /auth/register`, `GET /users/me`, `PUT /users/me`, `PUT /users/me/password`, `POST /auth/logout` | `loginRedirect.js`, `passwordRules.js`, `sessionStorage.js` | `400`, `401`, `403`, `409`, `503` |
| **`classService.js`** | `getClasses({ includeHidden, signal })`, `hideClass`, `unhideClass`, `getClassById`, `createClass`, `updateClass`, `joinClass`, `deleteClass`, `getMembers`, `removeMember`, `leaveClass` | `GET /classes`, `POST/DELETE /classes/{id}/hide`, `GET/PUT/DELETE /classes/{id}`, `POST /classes`, `POST /classes/join`, `GET /classes/{id}/members`, `DELETE /classes/{id}/members/{studentId}`, `POST /classes/{id}/leave` | `classVisibility.js` (`mapClassActionError`, `resolveJoinClassOutcome`, `validateClassName`) | `400`, `401`, `403`, `404`, `409` |
| **`documentService.js`** | `getDocuments`, `uploadDocument`, `updateDocument`, `deleteDocument`, `downloadDocument`, `fetchDocumentBlob` | `GET/POST /classes/{id}/documents`, `PUT/DELETE /documents/{docId}`, `GET /documents/{docId}/download` (`responseType: 'blob'`) | `documentFileSelection.js`, `documentPreviewAndBatch.js` (`classifyDocumentSaveError`, `createBlobUrlManager`) | `400`, `401`, `403`, `404`, `413`, `415` |
| **`quizService.js`** | `getQuizzes`, `getQuizById`, `createQuiz`, `getQuestions`, `saveQuestions`, `updateQuiz`, `publishQuiz`, `deleteQuiz`, `startAttempt`, `saveAnswer`, `submitAttempt`, `getAttempt`, `getTeacherAttempts` | `GET/POST /classes/{id}/quizzes`, `GET/PUT/DELETE /quizzes/{id}`, `GET/PUT /quizzes/{id}/questions`, `POST /quizzes/{id}/publish`, `POST/GET /quizzes/{id}/attempts`, `PUT /attempts/{id}/answers/{qId}`, `POST /attempts/{id}/submit`, `GET /attempts/{id}` | `quizSave.js`, `quizEditPolicy.js`, `quizPresets.js`, `quizTimer.js`, `quizAutosaveQueue.js`, `quizDraftStorage.js`, `quizSubmitSnapshot.js`, `quizResultAdapter.js` | `400`, `401`, `403`, `404`, `409` |
| **`assignmentService.js`** | `listAssignments`, `readAssignment`, `createDraft`, `saveDraft`, `publishDraft`, `deleteAssignment`, `downloadAssignmentAttachment`, `submitAssignmentFile`, `downloadOwnSubmission`, `listTeacherSubmissions`, `downloadTeacherSubmission`, `gradeCurrentSubmission` | `GET/POST /classes/{id}/assignments`, `GET/PUT/DELETE /assignments/{id}`, `POST /assignments/{id}/publish`, `GET /assignments/{id}/attachment/download`, `POST /assignments/{id}/submission`, `GET /assignments/{id}/submissions`, `GET /submissions/{id}/download`, `PUT /submissions/{id}/grade` | `assignmentSavePublish.js`, `assignmentGrading.js` | `400`, `401`, `403`, `404`, `409`, `413`, `415` |
| **`progressService.js`** | `getProgressItems`, `getItemProgress` | `GET /classes/{classId}/progress?type=quiz\|assignment&id={itemId}` | `quizProgress.js`, `assignmentProgress.js`, `progressPolling.js` | `400`, `401`, `403`, `404`, `503` |
| **`streamService.js`** | Đọc 3 nguồn lớp (`documents`, `quizzes`, `assignments`) | `GET /classes/{classId}/{documents\|quizzes\|assignments}` | `streamData.js` (`collectClassStream`, `projectStreamSource`, `sortStreamEvents`) | `401`, `403`, `404`, `503` |
| **`notificationService.js`** | `listNotifications`, `markAsRead`, `markAllAsRead`, `resolveTarget` | `GET /notifications`, `PATCH /notifications/{id}/read`, `PATCH /notifications/read-all`, `GET /notifications/{id}/target` | `notificationData.js` (`executeNotificationOpenFlow`, `executeMarkAllReadFlow`, `mapNotificationActionError`) | `400`, `401`, `403`, `404`, `500` |
| **`overviewService.js`** | `getUserClasses`, `getServerTime`, `getResources`, `getReadyToGradeProgress`, `getDocuments`, `getHomeSources`, `getStudentResults`, `getTeacherResults` | Fan-out `<= 4` tới `/classes`, `/classes/{id}/{documents\|quizzes\|assignments}`, `/classes/{id}/progress`, `/attempts/{id}`, `/notifications?limit=1` | `overviewData.js`, `overviewDocumentsData.js`, `overviewHomeData.js`, `overviewResultsData.js`, `globalStatusFilter.js` | `401`, `403`, `404`, `503` (partial error + `Retry`) |
