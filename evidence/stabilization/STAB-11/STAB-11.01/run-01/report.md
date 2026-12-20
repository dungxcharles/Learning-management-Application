# Báo cáo step `STAB-11.01` — Nối `notificationService` API thật và triển khai trang `/notifications` (`run-01`)

> **Thông tin phiên:** Thực hiện ngày `2026-12-20` (`22:36:00+07:00` → `22:47:36+07:00`) · Nhánh `codex/stab09-complete`, nền HEAD `a060f32` (working tree sạch trước sửa; chưa commit/push/merge) · Backend JAR `BD90599F...` (0 file `backend/**` thay đổi) · Frontend production bundle `index-ChqYrS3v.js` (`48388bc3...`) / `index-DxpmNQ5w.css` (`77429ce1...`) · Môi trường thử độc lập: Docker PostgreSQL 16 `learnclass-stab11-pg` (`127.0.0.1:15442`, `learnclass_stab11` 14 bảng bật `activated_at` đúng 1 lần), backend `127.0.0.1:18101` & frontend preview `127.0.0.1:15197` (đã dừng sau kiểm).
> **Bản Word cùng thư mục:** [report.docx](report.docx) · [Xác thực Word & ảnh](document-validation.json) · [Mục lục STAB-11](../../README.md)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Step & GATE bắt buộc:** `STAB-11.01` — chốt duy nhất `GATE-STAB-11-01` (*Sự kiện thật lên giao diện*) theo [plan STAB-11](../../../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) và [checklist test STAB-11](../../../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md).
- **Đối chứng yêu cầu:** `TC-STAB-NOTI-01`, `TC-STAB-NOTI-02`, `TC-STAB-NOTI-03`, `TC-STAB-NOTI-04`, `TC-STAB-NOTI-08`, [Spec STAB v1.1 §3, §6, §7.1 `NFR-STAB-01..04`](../../../../../docs/stabilization/spec.md), [docs/api.md §STAB-06.02 #3](../../../../../docs/api.md).
- **Đầu ra kỹ thuật:**
  1. Thay thế `frontend/src/services/notificationService.js` (bỏ hoàn toàn `../mock/db.js` và `readStatusByUser` in-memory) bằng 3 API thật qua `frontend/src/api/axios.js`: `listNotifications`, `markAsRead`, `resolveTarget`.
  2. Tách logic thuần vào `frontend/src/services/notificationData.js`: nhãn/mô tả tiếng Anh cho cả 5 loại (`DOCUMENT_UPLOADED`, `QUIZ_PUBLISHED`, `ASSIGNMENT_PUBLISHED`, `ASSIGNMENT_GRADED`, `ASSIGNMENT_GRADE_UPDATED`), phân biệt chính xác điểm `0` với `null` (`0/10`, `0/10 → 8/10`, `8/10 → 0/10`), masking `UNAVAILABLE` (`"Content unavailable"`), và dựng route đích an toàn chỉ từ `{kind, classId, resourceId}`.
  3. Tạo `frontend/src/pages/NotificationsPage.jsx` + `frontend/src/styles/notifications.css` (100% tiếng Anh, dùng `var(--color-*)` không mã màu hex, `AssetImage` không thư viện icon, thời gian `GMT+7` qua `formatDateTimeGmt7`, session scope + `AbortController`, `Load more` theo `nextCursor`, trạng thái Loading/Empty/Error+Retry) và gắn route `/notifications` trong `frontend/src/routes.jsx`.
  4. Viết unit test `frontend/test/notificationData.test.js` (`npm run test:notifications`), chạy trọn bộ 7 script test frontend + `npm run build`, và kiểm chứng trình duyệt thật trên bản production build ở desktop (`1280px`) & tablet (`768px`).
- **Ranh giới nghiêm ngặt:** KHÔNG sửa `backend/**`, KHÔNG thêm dependency mới vào `frontend/package.json`, giữ nguyên `NotificationBell.jsx` (chưa xóa cho tới `STAB-11.03`), không đụng dịch vụ/DB người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`), **KHÔNG chốt `GATE-STAB-11-02..06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng**.

---

## 2. Hiện trạng ban đầu trước khi sửa

Tại HEAD `a060f32` trên môi trường thử độc lập (`learnclass-stab11-pg` `127.0.0.1:15442`, backend `127.0.0.1:18101`, baseline frontend production `logs/stab11-01/before-dist` tại `http://127.0.0.1:15197`):

- Route `/notifications` trong `frontend/src/routes.jsx` đang gắn `PendingFeaturePage` và chưa kết nối API `/api/v1/notifications`.
- `frontend/src/services/notificationService.js` vẫn import `../mock/db.js` và lưu trạng thái đọc giả trong bộ nhớ trình duyệt (`readStatusByUser`).
- Đăng nhập tài khoản Student thử `s1_stab11` (`Student One`) trên trình duyệt thật và bấm `Notifications` trên thanh điều hướng: giao diện hiển thị `"This page is not available yet."` kèm nút `"Go to Classes"`, log proxy ghi nhận `0` request tới `/api/v1/notifications` (`0` console error, `0` pageerror). Chi tiết môi trường tại [before-environment.json](before-environment.json) và [test-plan.json](test-plan.json).

![Hiện trạng trước sửa tại /notifications — PendingFeaturePage](before-notifications-pending.png)
*Hình 1 [TRƯỚC] — Ảnh chụp trình duyệt thật tại `http://127.0.0.1:15197/notifications` (HEAD `a060f32`, tài khoản `s1_stab11`): hiển thị `PendingFeaturePage` ("This page is not available yet."), 0 request `/api/v1/notifications`.*

---

## 3. Các bước đã triển khai

1. **Tạo `frontend/src/services/notificationData.js`:** định nghĩa hằng enum khớp 1-1 backend, ánh xạ 5 loại sự kiện (`Document`, `Quiz`, `Assignment`, `Graded`, `Grade Updated`) gắn slot `AssetImage` sẵn có (`nav-documents`, `nav-quizzes`, `nav-assignments`, `ui-check-circle`, `ui-edit`), `formatScoreValue` phân biệt chặt `0`/`"0.00"` với `null`/`undefined`, `buildNotificationTargetPath` chỉ chấp nhận enum + ID nguyên dương, `normalizeNotificationItem` masking sạch khi `UNAVAILABLE`, `mergeNotificationPages` giữ nguyên thứ tự keyset backend & không gộp ID độc lập, và `applyMarkReadResult`.
2. **Thay thế `frontend/src/services/notificationService.js`:** xóa hoàn toàn `../mock/db.js` và `readStatusByUser`; gọi `api.get('/notifications')`, `api.patch('/notifications/{id}/read')` (không gửi `recipientId`/`readAt`), `api.get('/notifications/{id}/target')` qua `frontend/src/api/axios.js`.
3. **Tạo `frontend/src/pages/NotificationsPage.jsx` & `frontend/src/styles/notifications.css`:** sử dụng `PagePanel`, `PageHeader`, `EmptyState`, `Loading`, `AssetImage`, `formatDateTimeGmt7`; khóa phạm vi theo `user.id:user.role:jwt` + `AbortController` + generation guard; hiển thị pill `N unread` / `All caught up`, danh sách thẻ với chấm `Unread` CSS thuần, badge loại/trạng thái đọc, tiêu đề, tên lớp, chip điểm (`Score: 0/10`, `Score updated: 0/10 → 8/10`, `Score updated: 8/10 → 0/10`), thời gian `GMT+7`, nút `Load more` theo `nextCursor`, và tách bạch Loading / Error+Retry / Empty. Toàn bộ CSS dùng biến `var(--color-*)` từ `tokens.css` (0 mã màu hex).
4. **Cập nhật `frontend/src/routes.jsx`, `frontend/test/notificationData.test.js` & `frontend/package.json`:** nối `/notifications` tới `NotificationsPage`; thêm 7 unit test (`npm run test:notifications`), giữ nguyên `dependencies`/`devDependencies` và giữ `NotificationBell.jsx` chưa xóa (không ảnh hưởng `npm run build`).

| File đã tạo / cập nhật trong `STAB-11.01` | Loại | Vai trò & kiểm toàn vẹn |
|---|---|---|
| `frontend/src/services/notificationData.js` | Mới | Chuẩn hóa 5 loại sự kiện, điểm `0` vs `null`, masking `UNAVAILABLE`, route đích an toàn |
| `frontend/src/services/notificationService.js` | Sửa | Bỏ hoàn toàn `mock/db.js`, nối 3 API thật `/notifications`, `/{id}/read`, `/{id}/target` |
| `frontend/src/pages/NotificationsPage.jsx` | Mới | Trang `/notifications` đầy đủ trạng thái, `unreadCount`, GMT+7, `Load more`, session scope |
| `frontend/src/styles/notifications.css` | Mới | Kiểu hiển thị responsive `1280px` & `768px`, 100% `var(--color-*)` (0 hex) |
| `frontend/src/routes.jsx` | Sửa | Thay `PendingFeaturePage` tại `/notifications` bằng `NotificationsPage` |
| `frontend/test/notificationData.test.js` & `frontend/package.json` | Mới / Sửa | 7 unit test `test:notifications`; không thêm dependency mới |
| `backend/**` & `NotificationBell.jsx` | Không sửa | Xác minh `git diff HEAD -- backend/` rỗng; `NotificationBell.jsx` giữ cho `STAB-11.03` |

---

## 4. Kết quả sau xử lý và đối chiếu trước–sau

- **Kiểm tự động & production build ([frontend-tests-build.txt](frontend-tests-build.txt), [frontend-tests-summary.json](frontend-tests-summary.json)):** **95/95 test frontend Đạt** (`0 fail`, `0 skip`: `test:notifications` 7/7, `test:auth` 9/9, `test:overview` 7/7, `test:stream` 12/12, `test:documents` 9/9, `test:quiz` 45/45, `test:progress` 6/6) và `npm run build` thành công (`1.30s`, `index-ChqYrS3v.js`, `index-DxpmNQ5w.css`).
- **Kiểm trình duyệt thật trên bản production build (`http://127.0.0.1:15197` → API `18101` / DB `15442`, [browser-verification.json](browser-verification.json), [api-db-readback.json](api-db-readback.json)):**
  - **`NOTI-01`:** Teacher upload `"Week 1 Lecture Notes"` ở Lớp A (`Software Engineering 101`) → `s1_stab11` thấy đúng **1 dòng `Unread`** (`Document`), giữ nguyên sau `F5` (0 tự sinh trùng); sửa metadata Document (`200`) không tạo thêm dòng mới.
  - **`NOTI-02`:** Tạo Draft Quiz (`Midterm Quiz 1`), Draft Assignment (`Lab Assignment 1`) và thử Publish Quiz lỗi (`400`) → `0` dòng mới; Publish hợp lệ cả 2 → `s1_stab11` & `s2_stab11` nhận đủ `QUIZ_PUBLISHED` và `ASSIGNMENT_PUBLISHED`.
  - **`NOTI-03` & `NOTI-04`:** `s1_stab11` nộp bài Assignment; sau hạn thực, Teacher tải file và chấm `null → 0 → 8 → 0`, sau đó lưu cùng điểm `0.00`, sửa feedback-only và thử điểm sai `11` (`400`) → `s1_stab11` trên trình duyệt thấy đúng **6 dòng tách biệt** (gồm **3 dòng điểm riêng**: `Score: 0/10`, `Score updated: 0/10 → 8/10`, `Score updated: 8/10 → 0/10`, `6 unread`), giữ nguyên tuyệt đối sau `F5` lần 2; `0` dòng phát sinh từ lưu cùng điểm/feedback-only/lỗi (`grade_revision = 3`, `dbEvents = 6`).
  - **`NOTI-08`:** `s2_stab11` (cùng Lớp A) chỉ thấy **3 dòng lớp** (`3 unread`: Assignment, Quiz, Document) và **0 dòng điểm của `s1_stab11`**; `s3_stab11` (ở Lớp B `Operating Systems 202`) thấy **0 dòng Lớp A** (`All caught up`, `No notifications yet.`).
  - **Responsive & chất lượng (`NFR-STAB-01..04`):** kiểm tại desktop `1280px` (`width = 1280px`) và tablet `768px` (`rightEdge = 752.67px <= 768px`) đều 0 tràn ngang, tiếng Anh 100%, `0` console error, `0` pageerror, `6/6` request `GET /api/v1/notifications?limit=20` trả `200`, `0` mock request, `secretScan=PASS`.

![Sau sửa — S1 NOTI-01 Document upload sau F5](after-s1-noti01-doc.png)
*Hình 2 [SAU — `NOTI-01`] — `s1_stab11` tại `1280×800` sau `F5`: hiển thị đúng `1 unread` (`Document`, `Unread`, `Week 1 Lecture Notes`, `Software Engineering 101`, `20/12/2026 22:41 GMT+7`).*

![Sau sửa — S1 Desktop 1280 đủ 6 dòng gồm null->0->8->0](after-s1-desktop-1280.png)
*Hình 3 [SAU — `NOTI-01..04` Desktop `1280×1020`] — `s1_stab11` sau `F5` lần 2: đủ `6 unread` tách biệt gồm 3 dòng điểm (`8/10 → 0/10`, `0/10 → 8/10`, `0/10`) + Assignment + Quiz + Document; 0 dòng thừa từ edit/Draft/fail/0.00/feedback-only/11.*

![Sau sửa — S1 Tablet 768px responsive](after-s1-tablet-768.png)
*Hình 4 [SAU — Tablet `768×1050`] — `s1_stab11` tại `768px`: bố cục co gọn không tràn ngang (`rightEdge = 752.67px <= 768px`), mọi nhãn loại/trạng thái/điểm/GMT+7 rõ nét.*

![Sau sửa — S2 cùng lớp A không thấy điểm S1](after-s2-same-class-1280.png)
*Hình 5 [SAU — `NOTI-08` `S2` cùng Lớp A] — `s2_stab11` tại `1280×800`: đúng `3 unread` (Assignment, Quiz, Document), **0 thông báo điểm của `s1_stab11`**.*

![Sau sửa — S3 Lớp B rỗng cô lập lớp](after-s3-other-class-1280.png)
*Hình 6 [SAU — `NOTI-08` `S3` Lớp B] — `s3_stab11` tại `1280×800`: `All caught up` / `No notifications yet.`, **0 thông báo từ Lớp A**.*

---

## 5. Bảng kết quả kiểm `GATE-STAB-11-01`

| Mã kiểm / TC | Thao tác thực tế | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|---|
| Unit test & build (`U01`) | Chạy đủ 7 script test frontend (`test:notifications` + 6 suite nền) và `npm run build` | 0 fail, 0 skip, build production thành công, không thêm dependency | **95/95 test Đạt** (+7 mới `notificationData.test.js`), `npm run build` Đạt (`1.30s`), `dependencies` giữ nguyên | **Đạt** |
| `TC-STAB-NOTI-01` | Upload Document ở Lớp A → kiểm `S1`/`S2`/`S3` trên trình duyệt, nhấn `F5`; sửa metadata Document (`200`) → `F5` | `S1`/`S2` có 1 dòng `Unread`, `S3` không có; `F5` và sửa metadata không sinh thêm dòng | `S1` thấy đúng 1 dòng (`1 unread`, GMT+7), giữ nguyên sau `F5` & sau `PUT /documents/{id}` (`dbEvents=1`) | **Đạt** |
| `TC-STAB-NOTI-02` | Tạo Draft Quiz & Assignment, thử Publish Quiz lỗi (`400`), sau đó Publish hợp lệ cả 2 → kiểm trên trình duyệt | Draft & Publish lỗi = `0` dòng; Publish hợp lệ hiện đúng `Quiz` & `Assignment` cho `S1`/`S2` | Draft & Publish `400` giữ `dbEvents=1`; sau Publish `200`, `S1` & `S2` hiện đủ `Midterm Quiz 1` & `Lab Assignment 1` | **Đạt** |
| `TC-STAB-NOTI-03` | `S1` nộp bài; sau hạn thực Teacher tải file & chấm `null → 0 → 8 → 0` → kiểm trên trình duyệt & `F5` | 3 dòng riêng biệt (`0/10`, `0/10 → 8/10`, `8/10 → 0/10`), không gộp khi quay về `0`, giữ sau `F5` | `S1` thấy đúng 3 dòng điểm tách biệt + 3 dòng lớp = `6 unread`, giữ nguyên sau `F5` lần 2 (`grade_revision=3`) | **Đạt** |
| `TC-STAB-NOTI-04` | Lưu cùng điểm `0.00`, chỉ sửa feedback (`200`), thử điểm sai `11` (`400`) → `F5` và đối chiếu DB/API | `0` thông báo mới phát sinh | Vẫn giữ đúng `6 unread` trên UI sau `F5`, `dbEvents=6`, `grade_revision=3` | **Đạt** |
| `TC-STAB-NOTI-08` | Đăng xuất & đăng nhập `S2` (cùng Lớp A) và `S3` (Lớp B) trên trình duyệt thật | `S2` có `0` dòng điểm của `S1`; `S3` có `0` dòng của Lớp A | `S2` thấy đúng `3 unread` (0 dòng điểm); `S3` thấy `All caught up` / `No notifications yet.` (0 dòng Lớp A) | **Đạt** |
| Layout & chất lượng (`NFR-STAB-01..04`) | Kiểm `1280px` & `768px`, console/pageerror, log proxy & quét secret | Tiếng Anh 100%, 0 tràn ngang, 0 console/pageerror, 0 mock request, `secretScan=PASS` | `1280px` & `768px` (`rightEdge 752.67px`) 0 tràn, 0 console/pageerror, 6/6 `GET /api/v1/notifications` `200`, 0 mock, `secretScan=PASS` | **Đạt** |

- **Bằng chứng gốc cùng thư mục:** [before-environment.json](before-environment.json), [test-plan.json](test-plan.json), [before-notifications-pending.png](before-notifications-pending.png), [after-s1-noti01-doc.png](after-s1-noti01-doc.png), [after-s1-desktop-1280.png](after-s1-desktop-1280.png), [after-s1-tablet-768.png](after-s1-tablet-768.png), [after-s2-same-class-1280.png](after-s2-same-class-1280.png), [after-s3-other-class-1280.png](after-s3-other-class-1280.png), [frontend-tests-build.txt](frontend-tests-build.txt), [frontend-tests-summary.json](frontend-tests-summary.json), [api-db-readback.json](api-db-readback.json), [browser-verification.json](browser-verification.json), [source-diff.patch](source-diff.patch), [source-manifest.json](source-manifest.json), [image-manifest.json](image-manifest.json), [document-validation.json](document-validation.json), [report.docx](report.docx).

---

## 6. Kết luận và bước tiếp theo

- **Kết luận `STAB-11.01` (`GATE-STAB-11-01`):** **ĐẠT** — trang `/notifications` đã nối 100% API thật `STAB-10` qua `notificationService.js` + `notificationData.js`, đạt 95/95 test frontend, `npm run build` và trọn bộ kiểm chứng trình duyệt thật `TC-STAB-NOTI-01, 02, 03, 04, 08` ở desktop `1280px` & tablet `768px` (6 ảnh UI thật host-verified, 0 console/pageerror, 0 mock request, `secretScan=PASS`).
- **Tiến độ tổng thể:**
  - Task `STAB-11`: **1/6 GATE Đạt** (`GATE-STAB-11-01` Đạt — dừng chờ review).
  - Toàn đợt `STAB`: **48/59 GATE**, giữ nguyên **13/20 AC** (**chưa chốt `GATE-STAB-11-02..06`, `AC-NOTI-01..06` hay `AC-NAV-01` toàn luồng**).
- **Trạng thái tài nguyên & ranh giới:**
  - Backend thử `127.0.0.1:18101` và frontend preview `127.0.0.1:15197` đã dừng sạch; giữ container DB thử `learnclass-stab11-pg` (`127.0.0.1:15442`) để hỗ trợ review và `STAB-11.02`.
  - Toàn bộ dịch vụ/DB/file người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`), `backend/**` và container `learnclass-stab10-01..05-pg` giữ nguyên 100%. Chưa commit/push/merge.
  - Nhật ký & theo dõi đã cập nhật: [STAB-11 README](../../README.md), [evidence/stabilization.md](../../../../stabilization.md#stab11-step01-20261220), [results.md](../../../../../docs/tests/stabilization/results.md), [CURRENT.md](../../../../../CURRENT.md).
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-11.01` trước khi chuyển sang `STAB-11.02` (`GATE-STAB-11-02` & `GATE-STAB-11-03` — click mark-read, navigation tới đích, target guard mất quyền/xóa và account isolation).
