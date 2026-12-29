# Báo cáo step `STAB-11.02` — Trạng thái đọc, cô lập tài khoản & kiểm quyền điều hướng đích (`run-01`)

> **Thông tin phiên:** Thực hiện ngày `2026-12-20` (`23:36:00+07:00` → `23:52:17+07:00`) · Nhánh `codex/stab09-complete`, nền HEAD `a060f32` + mã `STAB-11.01` đã duyệt (chưa commit/push/merge) · Backend JAR `BD90599F...` (0 file `backend/**` thay đổi) · Frontend production bundle `index-CMZSmBKU.js` (`2a323090...`) / `index-CEnD0bjt.css` (`5bf3bb7f...`) · Môi trường thử độc lập: Docker PostgreSQL 16 `learnclass-stab11-pg` (`127.0.0.1:15442`, DB UTF-8 sạch riêng `learnclass_stab11_02` 14 bảng bật `activated_at = 2026-12-20 16:36:06.537693+00` 1 lần, giữ nguyên `learnclass_stab11`), backend `127.0.0.1:18101` & frontend preview proxy `127.0.0.1:15197` (đã dừng sạch sau kiểm).
> **Bản Word cùng thư mục:** [report.docx](report.docx) · [Xác thực Word & ảnh](document-validation.json) · [Mục lục STAB-11](../../README.md)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Step & GATE bắt buộc:** `STAB-11.02` — chốt đúng 2 gate **`GATE-STAB-11-02`** (*Trạng thái đọc & cô lập tài khoản*) và **`GATE-STAB-11-03`** (*Điều hướng đích, target mất quyền/bị xóa & bảo vệ nội dung đích*) theo [plan STAB-11](../../../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) và [checklist test STAB-11](../../../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md).
- **Đối chứng yêu cầu:** `TC-STAB-NOTI-09`, `TC-STAB-NOTI-10`, `TC-STAB-NAV-04`, [Spec STAB v1.1 §3, §6 (`AC-NOTI-03/04/05`), §7.1 `NFR-STAB-01..04`](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02 #3](../../../../../docs/api.md).
- **Đầu ra kỹ thuật:**
  1. Nâng cấp từng thẻ thông báo trong `frontend/src/pages/NotificationsPage.jsx` thành phần tử tương tác `<button type="button">` hỗ trợ cả chuột và bàn phím (`Tab` + `Enter`/`Space`), chống double-click khi đang xử lý (`disabled={openingId !== null}`), có `aria-label` và focus ring rõ ràng.
  2. Triển khai đúng trình tự hợp đồng `PATCH /api/v1/notifications/{id}/read` (lỗi không giả đã đọc, không điều hướng; thành công chỉ cập nhật đúng mục đó & **không bao giờ rollback `read_at`**) → `GET /api/v1/notifications/{id}/target` (`200` điều hướng đường dẫn nội bộ an toàn tới đúng tài liệu/quiz/assignment trong lớp, sidebar active `Classes`, không tự start attempt/submit/download; `404`/`403` giữ `Read`, không logout khi `403`, chuyển dòng sang `Content unavailable` và hiện banner cảnh báo **100% tiếng Anh**, tuyệt đối không rò thông báo tiếng Việt từ backend).
  3. Củng cố cô lập tài khoản & dọn phiên: quản lý riêng 3 `AbortController` (`list`, `loadMore`, `action`) + kiểm `generationRef` & `scope` (`userId:role:jwt`) trước mọi `setState`/`navigate`, đảm bảo response chậm của tài khoản trước (`S1`) bị hủy và không bao giờ ghi đè hay flash sang tài khoản sau (`S2`).
  4. Tách hàm thuần xử lý luồng click, masking `UNAVAILABLE` và ánh xạ lỗi tiếng Anh vào `frontend/src/services/notificationData.js`, bổ sung 5 unit test trong `frontend/test/notificationData.test.js` (`12/12`), chạy trọn bộ 7 script test frontend + `npm run build`, và kiểm trình duyệt thật trên production build ở desktop `1280px` & tablet `768px`.
- **Ranh giới nghiêm ngặt:** KHÔNG sửa `backend/**`, KHÔNG thêm dependency mới vào `frontend/package.json`, KHÔNG xóa `NotificationBell.jsx` (giữ cho `STAB-11.03`), KHÔNG sửa ngược hồ sơ `STAB-11.01/run-01`, KHÔNG đụng dịch vụ/DB/file người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`), **KHÔNG chốt `GATE-STAB-11-04..06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng**.

---

## 2. Hiện trạng ban đầu trước khi sửa

Trên bản build production `STAB-11.01` (`logs/stab11-02/before-dist`, chạy tại `http://127.0.0.1:15197` nối backend `127.0.0.1:18101` và DB UTF-8 sạch `learnclass_stab11_02` với 5 thông báo `Unread` cho `s1_stab11_02`):

- Các thẻ trong `ul[aria-label="Notifications list"]` mới chỉ là phần tử `<li>` tĩnh (`0` `<button>` / `<a>` tương tác).
- Khi dùng trình duyệt thật đăng nhập `s1_stab11_02` (`1280×900`) và click trực tiếp vào thẻ thông báo đầu tiên (`System Design Lab` Graded `9/10`): trình duyệt đứng yên ở `/notifications`, `unreadCount` vẫn `5 unread`, không có tương tác bàn phím/chuột; log proxy `before-preview-requests.log` (log không được lưu vào repo) xác nhận `0` request `PATCH /read` và `0` request `GET /target`. Chi tiết môi trường & kế hoạch kiểm tại [before-environment.json](before-environment.json) và [test-plan.json](test-plan.json).

![Hiện trạng trước sửa — thẻ thông báo tĩnh ở bản STAB-11.01](before-static-cards.png)
*Hình 1 [TRƯỚC] — Ảnh chụp trình duyệt thật trên bản `STAB-11.01` (`http://127.0.0.1:15197/notifications`, `s1_stab11_02`, `1280×900`): `5 unread`, `0` nút tương tác trong danh sách; click thẻ giữ nguyên `/notifications`, `0` request `PATCH /read` và `0` `GET /target`.*

---

## 3. Các bước đã triển khai

1. **Mở rộng hàm thuần trong `frontend/src/services/notificationData.js`:**
   - Thêm `markNotificationUnavailable(state, id)`: chuyển đúng 1 item sang `targetState = 'UNAVAILABLE'`, `title = 'Content unavailable'`, xóa sạch `className`/`target`/`targetPath`/`scoreBefore`/`scoreAfter` trong khi **giữ nguyên `read`, `readAt` và `unreadCount`**.
   - Thêm `isAbortError(error)` (nhận diện `AbortError`, `CanceledError`, `ERR_CANCELED`), `mapNotificationActionError(error, phase)` (ánh xạ chặt sang thông báo tiếng Anh chuẩn: `404` → `"This content is no longer available."`, `403` → `"You no longer have permission to view this content."`, lỗi `PATCH /read` → `"Could not mark this notification as read. Please try again."`, lỗi mạng/5xx target → `"Unable to open this notification right now. Please try again."`; tuyệt đối không rò `error.message` tiếng Việt từ backend), `buildNotificationAriaLabel(item)` và `executeNotificationOpenFlow(...)` thực thi tuần tự `PATCH /read` → `onReadSaved` → `GET /target` → kiểm tra `isStale()` trước mọi cập nhật/điều hướng.
2. **Cập nhật `frontend/src/services/notificationService.js`:** bổ sung tùy chọn `{ signal } = {}` cho `markAsRead(id, { signal })` (không gửi body, không gửi `recipientId`/`readAt`; tiếp tục không dùng bất kỳ bộ nhớ đệm module hay `mock/db.js` nào).
3. **Nâng cấp `frontend/src/pages/NotificationsPage.jsx` & `frontend/src/styles/notifications.css`:**
   - Chuyển mỗi thẻ thành `<button type="button" className="notification-card notification-card-button">` phủ toàn thẻ, hiển thị chỉ báo trạng thái hành động (`Open` / `Opening...` / `Unavailable`), vô hiệu hóa khi đang mở (`openingId !== null`), hỗ trợ đầy đủ chuột và bàn phím (`Tab` + `Enter`/`Space`) với `:focus-visible` rõ ràng.
   - Bổ sung `actionAbortRef` song song `listAbortRef` và `loadMoreAbortRef`, hủy sạch mọi request khi đổi `scope` (`userId:role:jwt`) hoặc unmount; hiển thị banner `[role="alert"]` tiếng Anh (`notifications-feedback--warning`/`--error`) kèm nút `Retry` (khi lỗi tạm thời/PATCH lỗi) và `Dismiss`, tự dọn banner khi đổi phiên.
   - CSS dùng 100% token `var(--color-*)` từ `tokens.css` (**0 mã màu hex**), không dùng thư viện icon.
4. **Rà soát dọn phiên & bổ sung unit test (`frontend/test/notificationData.test.js`):** xác minh `authService.logout()` gọi `POST /api/v1/auth/logout` (tăng `token_version` phía server) và xóa sạch `jwt`, `learnclass_auth_user`, `learnclass:quiz-draft:*`; thêm 5 unit test mới (tổng `12/12` cho `test:notifications`) bao phủ lỗi `PATCH /read`, `404` target, `403` target (kiểm không chứa ký tự tiếng Việt), `200`/`500` target và `NAV-04` stale session guard.

| File đã cập nhật trong `STAB-11.02` | Vai trò & kiểm toàn vẹn |
|---|---|
| `frontend/src/services/notificationData.js` | Thêm `markNotificationUnavailable`, `isAbortError`, `mapNotificationActionError` (100% tiếng Anh), `buildNotificationAriaLabel`, `executeNotificationOpenFlow` |
| `frontend/src/services/notificationService.js` | Hỗ trợ `AbortSignal` cho `markAsRead(id, { signal })`, giữ nguyên 0 body / 0 cache / 0 mock |
| `frontend/src/pages/NotificationsPage.jsx` | Thẻ `<button type="button">` chuột + bàn phím, 3 `AbortController` + guard `scope`/`generation`, banner `[role="alert"]` tiếng Anh, `navigate(targetPath)` |
| `frontend/src/styles/notifications.css` | Kiểu hover/focus-visible/disabled, `.notification-action-cue`, `.notifications-feedback`, **0 mã màu hex** |
| `frontend/test/notificationData.test.js` | +5 unit test mới (`12/12` `test:notifications`, tổng `100/100` toàn bộ frontend) |
| `backend/**`, `frontend/package.json` deps, `NotificationBell.jsx`, `STAB-11.01/run-01` | **Không sửa đổi** — xác minh tự động trong [source-manifest.json](source-manifest.json) |

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

- **Kiểm tự động & production build ([frontend-tests-build.txt](frontend-tests-build.txt), [frontend-tests-summary.json](frontend-tests-summary.json)):** **100/100 test frontend Đạt** (`0 fail`, `0 skip`: `test:notifications` 12/12, `test:auth` 9/9, `test:overview` 7/7, `test:stream` 12/12, `test:documents` 9/9, `test:quiz` 45/45, `test:progress` 6/6) và `npm run build` sạch (`4.27s`, `index-CMZSmBKU.js`, `index-CEnD0bjt.css`, 0 dependency mới).
- **Kiểm trình duyệt thật trên production build (`http://127.0.0.1:15197` → API `18101` / `learnclass_stab11_02`, [browser-verification.json](browser-verification.json), `after-preview-requests.log` (log không được lưu vào repo), [api-db-readback.json](api-db-readback.json)):**
  - **Mouse click mở đích `DOCUMENT` & trạng thái đọc đơn lẻ (Turn 1):** `s1_stab11_02` click `"Architecture Overview"` → `PATCH /read` (`200`) + `GET /target` (`200`) → mở `/classes/1/documents?documentId=1`, sidebar active `Classes`, hiện chi tiết `arch-overview.pdf` không tự download; quay lại `/notifications` → `4 unread`, chỉ `"Architecture Overview"` chuyển `Read`, 4 mục còn lại vẫn `Unread`.
  - **Bàn phím `Tab` + `Enter` mở đích `QUIZ` không tự start attempt (Turn 2):** `s1_stab11_02` nhấn `Tab` focus vào `"Architecture Quiz 1"` và nhấn `Enter` → mở `/classes/1/quizzes?quizId=1`, sidebar active `Classes`, hiện `Not Started` + nút `Start Quiz`, đối chiếu PostgreSQL xác nhận `quiz_attempt = 0`.
  - **Mở đích `ASSIGNMENT_GRADED` + bền vững qua `F5`, `Sign out` & đăng nhập lại (Turn 3):** Click `"System Design Lab"` (`Graded`, `Score: 9/10`) → mở `/classes/1/assignments?assignmentId=1`, sidebar active `Classes`, hiện điểm `9.00 / 10` không tự nộp; quay lại `/notifications` (`2 unread`: 3 `Read`, 2 `Unread`); nhấn `F5` giữ nguyên `2 unread`; `Sign out` và đăng nhập lại `s1_stab11_02` vẫn khớp `2 unread` (3 `Read` / 2 `Unread`). Kiểm độc lập JWT `S1` cũ sau `POST /api/v1/auth/logout` gọi `/api/v1/notifications` và `/api/v1/classes` đều bị từ chối **`401`** (`TC-STAB-NAV-04`).
  - **Target `404` khi tài liệu bị xóa (Turn 4 & Turn 5):** Teacher xóa hợp lệ `"Temporary Handout"` (`DELETE /api/v1/documents/2` → `200`, direct `GET /api/v1/documents/2/download` của `S1` trả **`404`**). Trước khi reload, `S1` click thẻ `"Temporary Handout"` (`Unread`) → `PATCH /read` (`200`) + `GET /target` (`404`) → UI ở lại `/notifications`, `unreadCount` giảm `2 → 1`, thẻ chuyển trực tiếp sang `Read` + `Content unavailable` (xóa tên tài liệu/lớp cũ, cue `Unavailable`), hiện banner thuần tiếng Anh **`This content is no longer available.`** (0 tiếng Việt). Nhấn `F5` xác nhận vẫn `1 unread` và thẻ `Content unavailable` giữ nguyên `Read` (không rollback). Kiểm tablet `768×950` cho thấy mọi phần tử `rightEdge <= 752.67px` (toàn bộ 5 thẻ & banner `720.00px <= 768px`), 0 tràn ngang.
  - **Race đổi tài khoản khi request `S1` chậm `3000ms` (Turn 6):** Bật trễ `3000ms` qua proxy cho `GET /api/v1/notifications` của `S1`; khi đang hiện `Loading notifications...`, `S1` bấm `Sign out` sau `855ms` → log proxy ghi nhận `api_delayed_start` (`16:48:05.337Z`) và `api_aborted` (`16:48:06.203Z`, `net::ERR_ABORTED`) → đăng nhập ngay `s2_stab11_02` và chờ `3500ms` vượt quá cửa sổ trễ → `S2` hiển thị đúng `5 unread` của riêng `S2` (`Consensus Notes` ở Lớp B + 4 sự kiện Lớp A), **0 flash / 0 rò rỉ dữ liệu hay trạng thái `Read` của `S1`**.
  - **Target `403` khi mất tư cách thành viên lớp (Turn 7 & Turn 8):** Teacher xóa `S2` khỏi Lớp A (`DELETE /api/v1/classes/1/members/3` → `200`, direct `GET /api/v1/documents/1/download` và `GET /api/v1/quizzes/1` của `S2` đều trả **`403`**). Trước khi reload, `S2` click thẻ `"System Design Lab"` (`Unread`, Lớp A) → `PATCH /read` (`200`) + `GET /target` (`403`) → **`S2` không bị logout**, `unreadCount` giảm `5 → 4`, thẻ chuyển ngay sang `Read` + `Content unavailable`, hiện banner thuần tiếng Anh **`You no longer have permission to view this content.`** (0 tiếng Việt). Nhấn `F5` xác nhận `S2` vẫn đăng nhập, `4 unread`, thẻ đã click giữ nguyên `Read`, toàn bộ 4 thẻ Lớp A bị ẩn `Content unavailable` (0 lộ metadata Lớp A), trong khi `"Consensus Notes"` ở Lớp B (`Distributed Systems 401`) vẫn `Unread` & `Open`.
  - **Đối chiếu DB & an toàn:** PostgreSQL khớp 100% UI (`S1: 4 Read / 1 Unread`, `S2: 1 Read / 4 Unread`, `quiz_attempt = 0`), `0` console error, `0` pageerror xuyên suốt 8 lượt trình duyệt, quét secret `PASS` trên toàn bộ log và hồ sơ.

![Turn 1 — Mouse click Document và trạng thái Read đơn lẻ](after-s1-mouse-doc-read.png)
*Hình 2 [SAU — Turn 1] — `s1_stab11_02` sau khi click chuột mở `Architecture Overview` (`/classes/1/documents?documentId=1`, sidebar `Classes` active, không tự tải) và quay lại `/notifications`: `4 unread`, duy nhất `Architecture Overview` chuyển `Read`.*

![Turn 2 — Bàn phím Tab+Enter mở Quiz target chưa bắt đầu](after-s1-keyboard-quiz-target.png)
*Hình 3 [SAU — Turn 2] — `s1_stab11_02` dùng bàn phím `Tab` + `Enter` trên `Architecture Quiz 1` mở đúng `/classes/1/quizzes?quizId=1`: sidebar `Classes` active, trạng thái `Not Started` + nút `Start Quiz`, DB `quiz_attempt = 0`.*

![Turn 3 — Bền vững Read/Unread sau F5, Sign out và đăng nhập lại](after-s1-read-persisted.png)
*Hình 4 [SAU — Turn 3] — `s1_stab11_02` sau khi mở `System Design Lab` Graded (`9/10`), nhấn `F5`, `Sign out` và đăng nhập lại: giữ đúng `2 unread` (3 `Read`, 2 `Unread`) bền vững từ PostgreSQL.*

![Turn 4 — Target 404 khi Document bị xóa](after-s1-target-404-deleted.png)
*Hình 5 [SAU — Turn 4, GATE-STAB-11-03 404] — Teacher xóa `Temporary Handout` → `S1` click thẻ trước khi reload: `PATCH /read` (`200`) + `GET /target` (`404`), giữ `Read` (`1 unread`), chuyển ngay sang `Content unavailable`, hiện banner tiếng Anh `"This content is no longer available."`.*

![Turn 5 — Responsive Tablet 768px và bền vững Read sau 404](after-s1-tablet-768.png)
*Hình 6 [SAU — Turn 5, Tablet 768×950] — Sau khi `F5` xác nhận `Read` không bị rollback ở mục `404` (`1 unread`), màn hình `768×950` hiển thị đầy đủ banner và 5 thẻ (`rightEdge = 720.00px <= 768px`, 0 tràn ngang).*

![Turn 6 — Race đổi tài khoản khi request S1 chậm 3000ms](after-s2-race-isolated.png)
*Hình 7 [SAU — Turn 6, GATE-STAB-11-02 Race] — `GET /notifications` của `S1` trễ `3000ms` bị hủy ngay khi `Sign out` (`api_aborted`); `S2` đăng nhập và chờ `3500ms` chỉ thấy đúng `5 unread` của riêng `S2` (0 rò rỉ/0 flash từ `S1`).*

![Turn 7 — Target 403 khi S2 mất tư cách Lớp A](after-s2-target-403-lost-class.png)
*Hình 8 [SAU — Turn 7, GATE-STAB-11-03 403] — Teacher xóa `S2` khỏi Lớp A → `S2` click `System Design Lab` trước khi reload: không bị logout, giữ `Read` (`4 unread`), chuyển ngay sang `Content unavailable`, hiện banner tiếng Anh `"You no longer have permission to view this content."`.*

![Turn 8 — F5 sau 403 trên S2 xác nhận masking và bền vững Read](after-s2-403-reloaded-masked.png)
*Hình 9 [SAU — Turn 8, GATE-STAB-11-03 F5] — Sau `F5` trên `S2`: vẫn đăng nhập, `4 unread`, thẻ Assignment đã click giữ `Read`, toàn bộ 4 thẻ Lớp A bị ẩn `Content unavailable` (0 lộ metadata Lớp A), trong khi `Consensus Notes` (Lớp B) vẫn `Unread` & `Open`.*

---

## 5. Bảng kết quả kiểm `GATE-STAB-11-02` & `GATE-STAB-11-03`

| Mã kiểm / TC | GATE | Thao tác thực tế | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|---|---|
| U01: Frontend unit & build | 11-02, 11-03 | Chạy 7 script test frontend + `npm run build` | `0 fail`, `0 skip`, build sạch, 0 dependency mới | `100/100` Đạt (`+5` mới `notificationData.test.js` → `12/12`), build `4.27s`, 0 dependency mới | **Đạt** |
| `TC-STAB-NOTI-09` (Mouse & Keyboard Read) | `GATE-STAB-11-02` | Click chuột mở Document; dùng bàn phím `Tab`+`Enter` mở Quiz; click Graded Assignment | Đổi trạng thái `Read` chỉ mục được chọn, `unreadCount` giảm đúng 1, hỗ trợ chuột & bàn phím | `5→4→3→2 unread`, chỉ mục chọn thành `Read`, `PATCH /read` (`200`) + `GET /target` (`200`) | **Đạt** |
| `TC-STAB-NOTI-09` (Persistence & DB) | `GATE-STAB-11-02` | `F5`, `Sign out`, đăng nhập lại `S1` và đối chiếu PostgreSQL | Trạng thái `Read`/`Unread` khớp server & DB, không lệch sau reload/re-login | `S1` giữ `2 unread` (3R/2U) trước 404 và cuối phiên khớp DB `4R/1U`; `S2` khớp DB `1R/4U` | **Đạt** |
| `TC-STAB-NOTI-09` & `NAV-04` (Race & Revoked JWT) | `GATE-STAB-11-02` | Làm trễ `GET /notifications` của `S1` `3000ms` → `Sign out` tức thì → đăng nhập `S2` chờ `3500ms`; gọi API bằng JWT `S1` đã logout | Request `S1` bị hủy, `S2` 0 flash/0 rò dữ liệu `S1`; JWT đã logout trả `401` | Proxy log `api_delayed_start` + `api_aborted` sau `866ms`; `S2` đúng `5 unread` riêng; JWT cũ trả `401` (`/notifications`, `/classes`) | **Đạt** |
| `TC-STAB-NOTI-10` (Available Targets) | `GATE-STAB-11-03` | Mở đủ 3 loại đích còn quyền (`DOCUMENT`, `QUIZ`, `ASSIGNMENT_GRADED`) | Điều hướng đúng item/lớp, active `Classes`, không tự start attempt/submit/download | Mở đúng `/documents?documentId=1`, `/quizzes?quizId=1` (`quiz_attempt=0`), `/assignments?assignmentId=1` (`9/10`), active `Classes` | **Đạt** |
| `TC-STAB-NOTI-10` (`404` Deleted Resource) | `GATE-STAB-11-03` | Teacher xóa `Temporary Handout`; `S1` click trước reload → `F5`; gọi trực tiếp download | `PATCH /read` lưu `read_at`, `/target` `404`, giữ `Read` sau `F5`, mask `Content unavailable`, thông báo tiếng Anh, download `404` | `PATCH 200` + `/target 404`, `2→1 unread` bền sau `F5`, mask `Content unavailable`, banner `"This content is no longer available."`, direct download `404` | **Đạt** |
| `TC-STAB-NOTI-10` (`403` Lost Membership) | `GATE-STAB-11-03` | Teacher xóa `S2` khỏi Lớp A; `S2` click thẻ Lớp A trước reload → `F5`; gọi trực tiếp Doc/Quiz Lớp A | Không logout, giữ `Read` sau `F5`, mask `Content unavailable`, thông báo tiếng Anh, direct Doc/Quiz `403`, Lớp B giữ nguyên | `PATCH 200` + `/target 403`, không logout, `5→4 unread` bền sau `F5`, 4 thẻ Lớp A ẩn sạch, banner `"You no longer have permission to view this content."`, direct Doc & Quiz `403`, Lớp B `Unread` | **Đạt** |
| `NFR-STAB-01..04` & Secret Scan | 11-02, 11-03 | Kiểm tiếng Anh 100%, desktop `1280px` & tablet `768px`, console/pageerror, quét secret | 0 tiếng Việt rò lên UI, 0 tràn ngang, 0 lỗi console/page, `secretScan=PASS` | 0 tiếng Việt trên UI, `768px` `rightEdge=720.00px`, `0` console/pageerror, `secretScan=PASS` (13 file) | **Đạt** |

---

## 6. Kết luận và bước tiếp theo

- **Kết quả step `STAB-11.02`:** **ĐẠT** đủ cả 2 gate bắt buộc **`GATE-STAB-11-02`** và **`GATE-STAB-11-03`** (`100/100` unit test frontend, `npm run build` sạch, `8/8` kịch bản trình duyệt thật trên production build với `9` ảnh host-verified, đối chiếu DB PostgreSQL khớp 100%, `0` console/pageerror, 100% tiếng Anh, `secretScan=PASS`).
- **Tiến độ sau `STAB-11.02`:** `STAB-11` đạt **3/6 GATE Đạt** (`GATE-STAB-11-01` đã duyệt; `GATE-STAB-11-02` & `GATE-STAB-11-03` Đạt — dừng chờ review); toàn đợt ổn định đạt **50/59 GATE**, vẫn giữ nguyên **13/20 AC** (chưa chốt `GATE-STAB-11-04..06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng).
- **Trạng thái tài nguyên & toàn vẹn:** backend thử `18101` và frontend preview `15197` đã dừng sạch; giữ mở container DB thử `learnclass-stab11-pg` (`127.0.0.1:15442`, chứa cả `learnclass_stab11` & `learnclass_stab11_02`) hỗ trợ review và `STAB-11.03`; toàn bộ dịch vụ/DB/file người dùng (`learnclass-postgres:5432`, Windows Postgres `5433`, backend `8080`, frontend `5173`, `backend/target`), container `STAB-10.01..05`, `backend/**`, `NotificationBell.jsx` và hồ sơ `STAB-11.01/run-01` giữ nguyên hoàn toàn. Chưa commit/push/merge.
- **Việc tiếp theo (`Next action`):** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-11.02` (`GATE-STAB-11-02` & `GATE-STAB-11-03`) trước khi nhận chỉ thị sang `STAB-11.03`.
