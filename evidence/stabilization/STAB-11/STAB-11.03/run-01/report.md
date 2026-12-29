# Báo cáo step `STAB-11.03` — Teacher empty, gỡ panel mock, trạng thái mạng chậm/lỗi/Retry (`run-01`)

> **Thông tin phiên:** Thực hiện ngày `2026-12-23` (`16:31:00+07:00` → `16:44:26+07:00`, sau khi xử lý chặn môi trường Docker tại [blocker-docker.txt](blocker-docker.txt)) · Nhánh `codex/stab09-complete`, nền HEAD `c8d9a89` (`STAB-11.01` & `STAB-11.02` đã duyệt & commit; chưa commit/push/merge) · Backend JAR `bd90599f...` (`git diff a060f32 -- backend/` rỗng) · Frontend production bundle `index-0g75rlNC.js` (`45d54bc5...`) / `index-Ct70UvH4.css` (`1ae190e3...`) · Môi trường thử độc lập: Docker PostgreSQL 16 `learnclass-stab11-pg` (`127.0.0.1:15442`, DB UTF-8 sạch riêng `learnclass_stab11_03` 14 bảng bật `activated_at = 2026-12-23 09:31:35.280783+00` 1 lần, giữ nguyên `learnclass_stab11` & `learnclass_stab11_02`), backend `127.0.0.1:18101` & frontend preview proxy `127.0.0.1:15197` (đã dừng sạch sau kiểm).
> **Bản Word cùng thư mục:** [report.docx](report.docx) · [Xác thực Word & ảnh](document-validation.json) · [Mục lục STAB-11](../../README.md)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Step & GATE bắt buộc:** `STAB-11.03` — chốt đúng 2 gate **`GATE-STAB-11-04`** (*Teacher và menu thật*) và **`GATE-STAB-11-05`** (*Mạng chậm, lỗi và Retry*) theo [plan STAB-11](../../../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) và [checklist test STAB-11](../../../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md).
- **Đối chứng yêu cầu:** `TC-STAB-NOTI-11`, `TC-STAB-NOTI-13`, `TC-STAB-NAV-01` (phần Notifications), [Spec STAB v1.1 §3, §6, §7.1 `NFR-STAB-01/04`](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02 #3](../../../../../docs/api.md).
- **Đầu ra kỹ thuật:**
  1. Xóa hoàn toàn panel mock cũ `frontend/src/components/NotificationBell.jsx` và dọn chuỗi thừa `markAllRead` trong `frontend/src/constants/strings.js` (`0` tham chiếu còn lại tới `NotificationBell`, `markAllRead`, `markAllAsRead` hoặc `mock/db.js` trong luồng Notifications).
  2. Xác minh shell `Layout.jsx` & `AccountMenu.jsx`: sidebar đúng 4 mục `Notifications → Classes → Quizzes → Assignments` (chuột & bàn phím, active rõ ràng); header chỉ có `AccountMenu` đúng 2 mục `View profile` & `Sign out`, không còn chuông mock.
  3. Hoàn thiện phân tách tuyệt đối `Loading` (`role="status"`) ≠ `Error` (`role="alert"`, nút `Retry` dùng được bằng chuột & bàn phím, không giả Empty, không fallback mock) ≠ `Empty` (chỉ khi API trả `200` với `items: []`, Teacher không hiện pill unread, `0` sự kiện Teacher); bổ sung nút `Retry` trực tiếp cho lỗi `Load more` và chuẩn hóa HTML5 `<button className="notification-card-button">` (đổi toàn bộ `<div>`/`<h2>` bên trong sang `<span>`).
  4. Mở rộng unit test `frontend/test/notificationData.test.js` (+3 test → `15/15`), chạy trọn bộ 7 script test frontend + `npm run build` và kiểm trình duyệt thật trên production build ở desktop `1280px` & tablet `768px`.
- **Ranh giới nghiêm ngặt:** KHÔNG sửa `backend/**`, KHÔNG thêm dependency mới, KHÔNG sửa ngược `STAB-11.01/run-01` & `STAB-11.02/run-01`, **KHÔNG chốt sớm `GATE-STAB-11-06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng**.

---

## 2. Hiện trạng ban đầu trước khi sửa

Tại HEAD `c8d9a89` trước khi triển khai `STAB-11.03` (chi tiết tại [before-environment.json](before-environment.json), [before-audit.json](before-audit.json), [test-plan.json](test-plan.json)):

- File panel mock cũ `frontend/src/components/NotificationBell.jsx` (SHA-256 `51cbc29d...`) vẫn tồn tại trong codebase và `frontend/src/constants/strings.js` vẫn giữ chuỗi thừa `markAllRead`.
- Khi chụp baseline trình duyệt thật trên bản build `c8d9a89` (`http://127.0.0.1:15197/notifications`, `s1_stab11_03`, `4 unread`): DOM xác nhận trong 4 thẻ `<button class="notification-card-button">` còn chứa **20 thẻ `<div>` và 4 thẻ `<h2>`** (vi phạm chuẩn nội dung phrasing trong `<button>` theo nhận xét review `STAB-11.02`), đồng thời hộp lỗi `Load more` chưa gắn nút `Retry` riêng.

![Hiện trạng trước sửa tại c8d9a89](before-c8d9a89-notifications.png)
*Hình 1 [TRƯỚC] — Bản `c8d9a89` (`s1_stab11_03`, `1280×900`): `NotificationBell.jsx` & `markAllRead` chưa gỡ, 4 thẻ `<button>` còn chứa 20 `<div>` và 4 `<h2>`.*

---

## 3. Các bước đã triển khai

1. **Gỡ bỏ hoàn toàn panel mock cũ:** xóa `frontend/src/components/NotificationBell.jsx` và xóa khóa thừa `markAllRead` khỏi `frontend/src/constants/strings.js`; rà toàn bộ `frontend/src` xác nhận **0 tham chiếu** còn lại tới `NotificationBell`, `markAllRead`, `markAllAsRead`.
2. **Chuẩn hóa HTML5 `<button>` & hoàn thiện `Retry` trong `NotificationsPage.jsx` + `notifications.css`:**
   - Thay toàn bộ 5 `<div>` và 1 `<h2>` bên trong `<button className="notification-card-button">` bằng `<span>` kèm `display: block` cho `.notification-title` trong `notifications.css` (**0 mã màu hex**, giữ nguyên bố cục hiển thị).
   - Khi `loadMoreError` xảy ra, hiển thị trực tiếp nút `Retry` trong `[role="alert"]` giữ nguyên toàn bộ các trang đã tải phía trên.
3. **Bổ sung 3 unit test mới trong `frontend/test/notificationData.test.js` (`15/15`):** kiểm lỗi mạng/`500`/`503`/payload lỗi trả về lỗi tiếng Anh retryable (không biến thành Empty), phản hồi Teacher `200` rỗng chuẩn hóa hợp lệ, và bỏ qua lỗi/phản hồi cũ bị abort khi đổi tài khoản (`isAbortError` + `isStale`).

| File đã cập nhật / xóa trong `STAB-11.03` | Loại | Vai trò & kiểm toàn vẹn |
|---|---|---|
| `frontend/src/components/NotificationBell.jsx` | **Xóa** | Gỡ bỏ hoàn toàn panel chuông mock cũ |
| `frontend/src/constants/strings.js` | Sửa | Xóa khóa thừa `markAllRead` không còn sử dụng |
| `frontend/src/pages/NotificationsPage.jsx` | Sửa | Đổi `<div>`/`<h2>` trong `<button>` sang `<span>` (`0` block element trong button), bổ sung `Retry` cho `Load more` |
| `frontend/src/styles/notifications.css` | Sửa | Bổ sung `display: block` cho `.notification-title`, giữ **0 mã màu hex** |
| `frontend/test/notificationData.test.js` | Sửa | +3 unit test mới (`15/15` `test:notifications`, tổng `103/103` frontend) |
| `backend/**`, `frontend/package.json` deps, `STAB-11.01..02/run-01` | Không sửa | Xác minh tự động trong [source-manifest.json](source-manifest.json) |

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

- **Kiểm tự động & production build ([frontend-tests-build.txt](frontend-tests-build.txt), [frontend-tests-summary.json](frontend-tests-summary.json)):** **103/103 test frontend Đạt** (`0 fail`, `0 skip`: `notifications` 15/15, `auth` 9/9, `overview` 7/7, `stream` 12/12, `documents` 9/9, `quiz` 45/45, `progress` 6/6) và `npm run build` sạch (`index-0g75rlNC.js`, `index-Ct70UvH4.css`).
- **Kiểm trình duyệt thật trên production build (`http://127.0.0.1:15197` → `18101` / `learnclass_stab11_03`, [browser-verification.json](browser-verification.json), `after-preview-requests.log` (log không được lưu vào repo), [api-db-readback.json](api-db-readback.json)):**
  - **Turn 1 (`GATE-STAB-11-04` — Teacher empty & shell thật):** sau khi chạy đầy đủ hoạt động thật (`S1`/`S2` join lớp, `S1` nộp bài v1 & thay file v2, Teacher upload Document/Publish Quiz & Assignment/chấm điểm `8.5/10`), đăng nhập `teacher11_03`: header có **0 chuông mock**, chỉ có `Account menu` đúng 2 mục (`View profile`, `Sign out`, đóng bằng `Escape`); sidebar đúng 4 mục `Notifications → Classes → Quizzes → Assignments` kiểm bằng cả chuột lẫn bàn phím (`Tab`/`Shift+Tab`+`Enter`, active `aria-current="page"`); `/notifications` trả `200` rỗng (`No notifications yet.`, không có unread pill) cả trước và sau `F5`; DB bảng `notification` cho Teacher có **`0` hàng**.
  - **Turn 2 (`GATE-STAB-11-05` — Loading chậm):** làm chậm `GET /notifications` `6000ms` qua proxy → hiển thị rõ `Loading notifications...` (`role="status"`), `0` `No notifications yet.`, `0` `[role="alert"]`, sau đó tự hoàn tất ra 4 thẻ thật của `S1` với **`0` `<div>` và `0` `<h2>`** bên trong `button.notification-card-button`.
  - **Turn 3 (`GATE-STAB-11-05` — Lỗi `500` danh sách, không giả Empty):** mô phỏng HTTP `500` kèm thông báo tiếng Việt trên `GET /notifications` → UI hiển thị `[role="alert"]` thuần tiếng Anh **`Unable to load notifications. Please try again.`** + nút `Retry`, **`0` `No notifications yet.`**, **`0` thẻ mock**.
  - **Turn 4 & Turn 5 (`GATE-STAB-11-05` — Bàn phím `Retry` + lỗi `500` `PATCH /read` & `Retry` + `768px`):** dùng bàn phím `Tab`+`Enter` trên `Retry` phục hồi đủ 4 thẻ thật (`4 unread`); tiếp tục mô phỏng HTTP `500` trên `PATCH /read` khi click `Architecture Slides` → đứng yên tại `/notifications`, giữ nguyên `Unread` (`4 unread`), hiện banner thuần tiếng Anh **`Could not mark this notification as read. Please try again.`** + `Retry`/`Dismiss`; tắt lỗi và bấm `Retry` → `PATCH /read 200` + `GET /target 200` mở `/classes/1/documents?documentId=1` (`Classes` active), quay lại còn `3 unread` (`Architecture Slides` = `Read`); kiểm tablet `768×950` đạt `rightEdge = 720.00px <= 768px` (0 tràn ngang).
  - **Turn 6 (`GATE-STAB-11-05` — Đổi tài khoản khi đang tải chậm `3000ms`):** `S1` tải chậm `3000ms` → bấm `Sign out` tức thì sau `1212ms` (`api_aborted` / `net::ERR_ABORTED`) → đăng nhập `Teacher Three` và chờ `3500ms` → chỉ hiển thị trạng thái rỗng sạch `No notifications yet.`, **0 rò rỉ/0 flash dữ liệu hay lỗi của `S1`**.
  - Toàn bộ 6 lượt trình duyệt đạt `0` console error, `0` pageerror, 100% tiếng Anh, DB khớp 100% (`Teacher=0`, `S1=1R/3U`), `secretScan=PASS` (14 file).

![Turn 1 — Teacher empty và shell sidebar/header thật](after-teacher-empty-1280.png)
*Hình 2 [SAU — Turn 1, GATE-STAB-11-04] — `teacher11_03` (`1280×900`): header không còn chuông mock (chỉ `AccountMenu` 2 mục), sidebar 4 mục chuột & bàn phím, `/notifications` rỗng sạch trước & sau `F5` (`0` hàng DB).*

![Turn 2 — Trạng thái Loading notifications...](after-s1-loading-state.png)
*Hình 3 [SAU — Turn 2, GATE-STAB-11-05] — `GET /notifications` bị làm chậm: hiển thị rõ `Loading notifications...` (`role="status"`), không hiện Empty hay Error.*

![Turn 3 — Trạng thái Error 500 trên GET /notifications](after-s1-list-error-500.png)
*Hình 4 [SAU — Turn 3, GATE-STAB-11-05] — HTTP `500` trên `GET /notifications`: hiển thị `[role="alert"]` tiếng Anh `"Unable to load notifications. Please try again."` + nút `Retry`, không giả Empty, không fallback mock.*

![Turn 4 — Lỗi 500 trên PATCH /read sau khi Retry danh sách](after-s1-patch-read-error.png)
*Hình 5 [SAU — Turn 4, GATE-STAB-11-05] — Sau bàn phím `Tab`+`Enter` `Retry` phục hồi 4 thẻ thật (`0` `<div>`/`<h2>` trong `<button>`), click `Architecture Slides` gặp `PATCH /read 500`: giữ nguyên `Unread` (`4 unread`), banner lỗi tiếng Anh + `Retry`.*

![Turn 5 — Sau Retry PATCH /read và kiểm Tablet 768px](after-s1-tablet-768.png)
*Hình 6 [SAU — Turn 5, Tablet 768×950] — Bấm `Retry` mở đúng `/classes/1/documents?documentId=1`, quay lại còn `3 unread` (`Architecture Slides` = `Read`), bố cục `768px` gọn (`rightEdge=720.00px <= 768px`).*

![Turn 6 — Đổi tài khoản S1 chậm 3000ms sang Teacher](after-teacher-race-empty.png)
*Hình 7 [SAU — Turn 6, GATE-STAB-11-05 Race] — Request `3000ms` của `S1` bị hủy khi `Sign out` (`api_aborted`); `Teacher Three` sau chờ `3500ms` giữ trạng thái rỗng sạch, `0` rò rỉ dữ liệu `S1`.*

---

## 5. Bảng kết quả kiểm `GATE-STAB-11-04` & `GATE-STAB-11-05`

| Mã kiểm / TC | GATE | Thao tác thực tế | Thực tế & đối chứng | Kết quả |
|---|---|---|---|---|
| U01: FE Unit, Build & Clean Audit | 11-04, 11-05 | Chạy 7 script test + `npm run build` + kiểm xóa `NotificationBell.jsx` & HTML5 button | `103/103` Đạt (`+3` mới → `15/15` notifications), build sạch, `0` ref `NotificationBell`/`markAllRead`, `0` `<div>`/`<h2>` trong `<button>`, `0` hex | **Đạt** |
| `TC-STAB-NOTI-11` (Teacher Empty) | `GATE-STAB-11-04` | Student join/submit/replace + Teacher upload/Publish/grade → mở `/notifications` bằng Teacher & `F5` | `200` rỗng (`No notifications yet.`), 0 unread pill trước & sau `F5`, DB `notification` cho Teacher = `0` hàng | **Đạt** |
| `TC-STAB-NAV-01` (Sidebar & Header) | `GATE-STAB-11-04` | Kiểm 4 mục sidebar chuột & `Tab`+`Enter`; kiểm header `AccountMenu` 2 mục, `Escape`, 0 chuông mock | Đúng thứ tự `Notifications → Classes → Quizzes → Assignments`, active rõ ràng, header chỉ có `AccountMenu` (`View profile`, `Sign out`) | **Đạt** |
| `TC-STAB-NOTI-13` (Loading & List 500 + KB Retry) | `GATE-STAB-11-05` | Làm chậm `GET /notifications` → mô phỏng `500` → bấm `Retry` bằng bàn phím `Tab`+`Enter` | Phân tách rõ `Loading notifications...` ≠ Error tiếng Anh (`0` fake Empty, `0` mock) → bàn phím `Retry` phục hồi đủ 4 thẻ thật | **Đạt** |
| `TC-STAB-NOTI-13` (PATCH 500 + Retry) | `GATE-STAB-11-05` | Mô phỏng `500` trên `PATCH /read` → tắt lỗi và bấm `Retry` | Giữ `Unread` (`4 unread`), không điều hướng, hiện banner tiếng Anh + `Retry` → bấm `Retry` gọi `PATCH 200` + `GET /target 200` mở đích, còn `3 unread` | **Đạt** |
| `TC-STAB-NOTI-13` & `NFR-01/04` (Race, 768px, Secret) | `GATE-STAB-11-05` | Làm chậm `S1` `3000ms` → `Sign out` → đăng nhập `Teacher` chờ `3500ms`; kiểm `768px` & secret scan | `api_aborted`, Teacher Empty sạch 0 rò rỉ; `768px` `rightEdge=720px`, `0` console/pageerror, 100% tiếng Anh, `secretScan=PASS` (14 file) | **Đạt** |

---

## 6. Kết luận và bước tiếp theo

- **Kết quả step `STAB-11.03`:** **ĐẠT** đủ cả 2 gate bắt buộc **`GATE-STAB-11-04`** và **`GATE-STAB-11-05`** (`103/103` unit test frontend, `npm run build` sạch, `NotificationBell.jsx` đã gỡ bỏ hoàn toàn, `0` `<div>`/`<h2>` trong `<button>`, `6/6` lượt trình duyệt thật với `7` ảnh host-verified, DB khớp 100%, `0` console/pageerror, 100% tiếng Anh, `secretScan=PASS`).
- **Tiến độ sau `STAB-11.03`:** `STAB-11` đạt **5/6 GATE Đạt** (`GATE-STAB-11-01..03` đã duyệt; `GATE-STAB-11-04` & `GATE-STAB-11-05` Đạt); toàn đợt đạt **52/59 GATE**, vẫn giữ nguyên **13/20 AC** (chưa chốt `GATE-STAB-11-06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng).
- **Trạng thái tài nguyên:** backend thử `18101` và preview `15197` đã dừng sạch; giữ mở `learnclass-stab11-pg` (`15442`) chuẩn bị cho `STAB-11.04`; toàn bộ dịch vụ/DB/file người dùng và `backend/**` giữ nguyên.
- **Việc tiếp theo (`Next action`):** chuyển sang thực hiện bước cuối **`STAB-11.04` (`GATE-STAB-11-06`)** trên bản production build cuối cùng này theo đúng yêu cầu giao việc liền mạch.
