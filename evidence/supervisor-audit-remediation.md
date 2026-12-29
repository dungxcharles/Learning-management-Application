# Khắc phục phát hiện kiểm toán SUP-01..SUP-23

## Đợt 1 — SUP-01, SUP-02, SUP-03, SUP-04, SUP-06 — 2026-12-29 16:37 (UTC+07:00)

- **Nhánh:** `fix/supervisor-audit-remediation`, tách từ `main` `25f555f`. Chưa commit/push/merge.
- **Môi trường thử:** PostgreSQL 16.16 riêng (UTF-8, locale `C`), JDK 17, `ddl-auto=validate`, trình duyệt trong ứng dụng ở 1366×768 trên bản build production.
- **Không đổi:** `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`.

### Kết quả trước và sau

| Mã | Trước sửa | Sau sửa |
|---|---|---|
| SUP-01 | 50 Attempt hết hạn cùng lúc, pool 10: chờ tới khoảng 30 giây, phần lớn request trả `401` hoặc `500`, chỉ 1–9/50 Attempt được nộp | Cùng kịch bản, cùng pool 10: 0 lỗi, chậm nhất 137 ms, 50/50 Attempt nộp đúng một lần |
| SUP-02 | 6/6 test tương tranh đỏ: token đã logout dùng lại được, tên hiển thị bị ghi đè | 6/6 xanh |
| SUP-03 | Content-Type sai, thiếu tham số hoặc part, multipart hỏng trả `500`; Accept lạ trả `401` | `415`, `400`, `400`, `406`; file quá 10 MB vẫn `413` |
| SUP-04 | Vùng nội dung trắng khi tải lớp gặp `500` | Màn hình lỗi có Retry; bấm lại khi backend hồi phục thì tải được. `/403` và `/404` vẫn như cũ |
| SUP-06 | Đề bài và nhận xét dồn thành một dòng | Giữ xuống dòng, thụt đầu dòng và ngắt từ dài |

### Phép kiểm

- Backend `mvn -B -o clean verify`: **403/403**, 0 fail/error/skip, `HHH90003004` = 0 (22 test mới).
- Frontend `npm run test:all`: **165/165**; `npm run build` đạt. Không có test tự động mới cho SUP-04 và SUP-06; hai mục này kiểm bằng trình duyệt.
- Console trình duyệt chỉ có 2 dòng `500` do chính phép thử SUP-04 tạo ra.
- Lỗi phát hiện khi kiểm trên JAR: đăng nhập sai với `Accept: application/xml` không ghi được body lỗi và để lại stack trace. Đã sửa bằng cách đặt JSON cho mọi handler, thêm test, rồi chạy lại full verify.
- Ảnh trình duyệt chụp trước khi sửa lỗi trên; phần sửa đó chỉ đổi `GlobalExceptionHandler` và một file test, không đổi frontend.

### Bằng chứng

- [SUP-01 trước và sau](test-logs/sup-remediation/dot-1/sup01-before-after.txt)
- [SUP-02 và SUP-03 trước và sau](test-logs/sup-remediation/dot-1/sup02-sup03-before-after.txt), [SUP-03 trên JAR](test-logs/sup-remediation/dot-1/sup03-live-jar.txt)
- [Backend verify](test-logs/sup-remediation/dot-1/backend-verify-summary.txt), [frontend test và build](test-logs/sup-remediation/dot-1/frontend-test-build.txt)
- SUP-04: [trước](test-logs/sup-remediation/dot-1/before-SUP-04-class-500-1366.jpg), [sau](test-logs/sup-remediation/dot-1/after-SUP-04-class-500-1366.jpg)
- SUP-06: [trước](test-logs/sup-remediation/dot-1/before-SUP-06-assignment-1366.jpg), [sau, cũng là kết quả Retry của SUP-04](test-logs/sup-remediation/dot-1/after-SUP-04-retry-SUP-06-assignment-1366.jpg)

### Còn mở

- **Phát hiện mới, chưa sửa (ngoài phạm vi Đợt 1):** khi backend không lấy được kết nối DB trong `JwtAuthFilter`, client nhận `401` thay vì `5xx`. Frontend coi `401` là hết phiên nên xóa JWT và bản nháp quiz. SUP-01 đã bỏ nguyên nhân cạn pool, nhưng DB ngừng hoạt động vẫn gây lỗi này.
- Đợt 2 và Đợt 3: chưa chạy.

### Dọn dẹp

- Đã xóa container `learnclass-sup-pg`, dừng backend, proxy và hai preview của phép thử, xóa file tạm. `learnclass-postgres`, `postgres-spring-boot` và `backend/uploads/` (146 mục) giữ nguyên.
- **Next action:** Dừng chờ duyệt Đợt 1 trước khi mở Đợt 2.

## Đợt 2 — SUP-09 → SUP-21, SUP-23 và mã chết — 2026-12-29 17:00 (UTC+07:00)

- **Nhánh:** `fix/supervisor-audit-remediation`, nền `f6e72e6` (Đợt 1). Chưa commit/push/merge.
- **Trạng thái: đạt (cập nhật 17:07).** Backend 415/415 sau khi đổi 9 kỳ vọng được duyệt, xem "Quyết định về 4 test cũ". Chờ người dùng commit.
- **Môi trường thử:** PostgreSQL 16.16 riêng (UTF-8, locale `C`), JDK 17, `ddl-auto=validate`, trình duyệt trong ứng dụng ở 1366×768 trên bản build production.
- **Không đổi:** `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`.

### Kết quả trước và sau

| Mã | Trước sửa | Sau sửa |
|---|---|---|
| SUP-09, 15 | Frontend đoán "đã tham gia" theo danh sách đang hiển thị | Server trả `alreadyJoined`; danh sách cũ vẫn báo đúng và mở đúng lớp |
| SUP-10 | `401` đến muộn của token cũ xóa phiên mới; hết phiên thì mất trang đang mở | Chỉ xóa phiên khi token bị từ chối là token hiện tại; đăng nhập lại về đúng trang và query; F5 dùng cache ngay và kiểm phiên ở nền |
| SUP-11 | Upload 40 MB bị ngắt kết nối | `413 PAYLOAD_TOO_LARGE` (test 40 MB; trên JAR 13 MB và 60 MB) |
| SUP-12 | Lỗi lưu file trả `VALIDATION_ERROR`, mất nguyên nhân | `500 STORAGE_ERROR`, giữ `cause`, có `log.error` |
| SUP-13 | Dòng ẩn cũ còn lại sau khi tham gia lớp; ẩn lớp không chờ khóa lớp | Dòng ẩn bị xóa khi tham gia mới; khóa theo thứ tự `classes → class_member` |
| SUP-14 | Trùng mã lúc ghi làm hỏng cả giao dịch ngoài | Mỗi lần thử một giao dịch riêng, lần hai thành công |
| SUP-16 | Lưu câu hỏi lỗi không cho biết quiz đã lưu; câu mới chọn sẵn đáp án 1 | Báo rõ phần nào đã lưu, giữ câu hỏi đã nhập, lưu lại không tạo quiz thứ hai; câu mới chưa chọn đáp án |
| SUP-17 | `demo123`, `loginAs` nằm trong bundle | 0 kết quả |
| SUP-18 | Nút đóng dùng ký tự `×`; lỗi nhận diện qua chuỗi tiếng Việt | `AssetImage`; dựa vào `fieldErrors` |
| SUP-19 | Rời màn chấm điểm mất điểm đang nhập | Hỏi lại khi đổi tab, dùng sidebar hoặc nút quay lại; không hỏi khi chưa nhập gì |
| SUP-20 | Đổi lớp nhanh: `/classes/2` hiện lớp 1 | Giữ đúng lớp 2 |
| SUP-21 | Mật khẩu trên 72 byte UTF-8 được nhận | Bị từ chối ở đăng ký và đổi mật khẩu |
| SUP-23 | JWT hợp lệ khi DB hỏng nhận `401`, frontend xóa phiên | `503 SERVICE_UNAVAILABLE`; token giả hoặc hỏng vẫn `401`; phiên và bản nháp quiz còn nguyên |

Mã chết: đã xóa `AssignmentGradingView.jsx`, `PendingFeaturePage.jsx`, `legacyOverviewService.js`, `legacyStreamService.js` và 57 khóa `STRINGS` không còn nơi dùng.

### Phép kiểm

- **Kết quả cuối, backend `mvn -B -o clean verify` trên repo: 415/415**, 0 fail/error/skip, `HHH90003004` = 0 (12 test mới).
- Lượt trước khi đổi kỳ vọng: 411/415, 4 fail, `HHH90003004` = 0.
- Lượt chạy thử trên bản sao tạm trước khi xin duyệt, chỉ đổi 9 kỳ vọng `500` thành `503` trong hai file test: **415/415**, `HHH90003004` = 0.
- Frontend `npm run test:all`: **178/178** (13 test mới); `npm run build` đạt; bundle có 0 `demo123`, `loginAs`, `mockDb`.
- SUP-23 kiểm trên JAR bằng cách dừng thật container DB thử. SUP-20 so sánh với bản build của `f6e72e6`.
- Kiểm trình duyệt phát hiện hai lỗi do chính phần sửa SUP-10 và SUP-16, đã sửa: phiên hết hạn làm trang `/register` nhảy sang `/login`; thông báo lưu một phần nói "still below" trong khi câu hỏi nằm phía trên. Ảnh SUP-16 chụp trước khi đổi câu chữ này; câu hiện tại là "Your questions are still in this form."
- Lần đầu kiểm SUP-23 trên trình duyệt không hợp lệ vì proxy giả lập còn một rule `401`. Đã gỡ rule và chạy lại; kết quả trên là của lần chạy lại.

### Quyết định về 4 test cũ

4 test cũ giả lập lỗi DB bằng `DataAccessResourceFailureException` và mong `500`. SUP-23 yêu cầu đúng loại lỗi này trả `503`, nên không thể giữ cả hai.

- `NotificationReliabilityAndConcurrencyIntegrationTest`: 3 test.
- `TeacherNotificationIntegrationTest`: 1 test.

Người dùng duyệt phương án A ngày 2026-12-29: đổi đúng 9 kỳ vọng status từ `500` sang `503` (7 trong file đầu, 2 trong file sau). Các assertion về rollback DB, 0 thông báo giả và xóa file vật lý giữ nguyên. Diff của hai file chỉ có 9 dòng này.

### Giới hạn

- Upload trên 100 MB vẫn bị ngắt kết nối thay vì nhận `413`.
- Cảnh báo SUP-19 không chặn được nút Back của trình duyệt.
- Mọi `DataAccessException` chưa có handler riêng nay trả `503`, gồm cả lỗi khóa hoặc deadlock.
- Chưa kiểm bằng tay trên Firefox và Edge.
- Đợt 3 chưa chạy, nên `docs/api.md` chưa có `alreadyJoined`, `503`, `STORAGE_ERROR`, và `docs/ui-index.md` chưa bỏ các file đã xóa.

### Chờ người dùng quyết định, chưa xóa

- `frontend/docs/patches/`: `Spec.md`, `ui-mockup-patch`, `ui-spec-pack`, `ui-testimonials-patch`.
- Nhánh local: `codex/stab08-global`, `feat/remaining`, `feature/quiz`.
- Nhánh trên `origin`: `SE-ver2`, `codex/stab08-global`, `codex/stab09-complete`, `feat/remaining`, `feat/stab07-complete`, `feat/stabilization-navigation`, `feature/AU-backend`, `feature/UI-prototype_01`, `feature/assignments`, `feature/class-management`, `feature/docs`, `feature/quiz`.

### Bằng chứng

- [Backend verify cuối](test-logs/sup-remediation/dot-2/backend-verify-final.txt), [lượt có 4 fail](test-logs/sup-remediation/dot-2/backend-verify-repo-4-failures.txt), [bản chạy thử 503](test-logs/sup-remediation/dot-2/backend-verify-trial-503.txt), [test backend trước và sau](test-logs/sup-remediation/dot-2/backend-red-green.txt)
- [Frontend test, build và bundle](test-logs/sup-remediation/dot-2/frontend-test-build-bundle.txt), [phép thử trên JAR](test-logs/sup-remediation/dot-2/live-jar.txt)
- SUP-20: [trước](test-logs/sup-remediation/dot-2/before-SUP-20-wrong-class-1366.jpg), [sau](test-logs/sup-remediation/dot-2/after-SUP-20-right-class-1366.jpg)
- [SUP-09](test-logs/sup-remediation/dot-2/after-SUP-09-already-joined-1366.jpg), [SUP-16](test-logs/sup-remediation/dot-2/after-SUP-16-partial-save-1366.jpg), [SUP-18](test-logs/sup-remediation/dot-2/after-SUP-18-preview-close-1366.jpg), [SUP-19](test-logs/sup-remediation/dot-2/after-SUP-19-discard-dialog-1366.jpg), [SUP-21](test-logs/sup-remediation/dot-2/after-SUP-21-register-72-bytes-1366.jpg), [SUP-23](test-logs/sup-remediation/dot-2/after-SUP-23-db-down-1366.jpg)

### Dọn dẹp

- Đã xóa container `learnclass-sup-pg` cùng các DB thử, dừng backend, proxy và hai preview của phép thử, xóa file tạm. `learnclass-postgres`, `postgres-spring-boot` và `backend/uploads/` (146 mục) giữ nguyên.
- Lượt verify cuối dùng một container `learnclass-sup-pg` mới, cũng đã xóa cùng file tạm.
- **Next action:** Dừng chờ người dùng commit Đợt 2. Chưa mở Đợt 3.

## Đợt 3 — SUP-05, SUP-07, SUP-08, SUP-22 — 2026-12-29 17:18 (UTC+07:00)

- **Nhánh:** `fix/supervisor-audit-remediation`, nền `9472e1c` (Đợt 2). Chưa commit/push/merge.
- **Phạm vi:** chỉ tài liệu, `.gitignore` và bằng chứng. Không sửa `backend/src`, `frontend/src`, `pom.xml`, `package.json`. Không chạy lại test vì mã nguồn không đổi; số **415/415** và **178/178** là của Đợt 2.

### Kết quả trước và sau

| Mã | Trước | Sau |
|---|---|---|
| SUP-05 | `AC-PB-G02` ghi Đạt dựa trên phép đo bị `overflow-x: clip` che | **Đạt có ngoại lệ**, dẫn `UI-03`, `UI-06`, `UI-10` và `RMK-D-04`; `GATE-PB-06-04` ghi giống vậy. `FE-PL-08` (Save all) ghi rõ đã được CR `1c5194f` thay thế |
| SUP-07 | 51 file `.log` được báo cáo dẫn tới nhưng bị `.gitignore` chặn | Có ngoại lệ `!evidence/**/*.log`; cả 51 file (5,1 MB) sẵn sàng đưa vào Git |
| SUP-08 | `api.md`, `erd.md`, `Spec.md`, README, báo cáo và kết quả test ghi trạng thái cũ | Khớp mã nguồn hiện tại. Sơ đồ ERD đủ 15 bảng, tên cột khớp `schema.sql` |
| SUP-22 | 199 liên kết hỏng trên 6.813 | **0** trên 6.327 (đã xóa 79 file của `frontend/docs/patches/`) |

Sửa thêm trong cùng phạm vi: 21 neo tới mục không tồn tại trong `evidence/sprint-1.md`; bổ sung `TC-CL-03-03..05` cho luồng tham gia lại lớp.

### Cách xử lý liên kết hỏng

- 157 liên kết mất theo `frontend/docs/patches/`. Thư mục này đã được Git theo dõi nên lấy lại được từ `9472e1c`.
- 23 liên kết sai đường dẫn tương đối: sửa đường dẫn.
- 19 liên kết tới file không còn hoặc không có trong repo: 3 ở `AGENTS.md` thay bằng tài liệu đang có, 16 đổi thành chữ thường. Trong đó có 5 chỗ dẫn log `before-preview-requests.log` và `after-preview-requests.log` của `STAB-11.02`, `STAB-11.03`. Các log này không có trong repo và cũng không có trong lịch sử Git, nên **không khôi phục được**.

### Quét secret

- 1.241 file `.log` và `.txt`: 0 JWT, 0 Bearer, 0 hash BCrypt, 0 khóa hoặc token. Cả 380 dòng in mật khẩu tạm của Spring đã được che từ trước, không phải che thêm.
- `evidence/test-logs/sprint-3-qa-02/load_test_qa02.py` (đã có trong Git từ `QA-02`) chứa một mật khẩu cố định cho tài khoản do script tự tạo trong DB thử. Không phải mật khẩu thật.

### Giới hạn

- Log Maven gốc có khoảng trắng cuối dòng. Sau khi `git add`, `git diff --cached --check` sẽ báo các dòng này; giữ nguyên để không sửa bằng chứng gốc.
- Sơ đồ Mermaid mới được đối chiếu tên bảng và cột với `schema.sql`, chưa xem hình vẽ trên GitLab.
- Microsoft Edge và Mozilla Firefox vẫn **Chưa chạy**. Lỗi Mobile/Tablet `UI-03`, `UI-06`, `UI-10` vẫn còn. Các mục dời `V003` không đổi.
- Các nhánh Git cũ (local và `origin`) giữ nguyên theo yêu cầu.

### Bằng chứng

- [Kết quả kiểm liên kết, log, secret, ERD và file không được sửa](test-logs/sup-remediation/dot-3/docs-checks.txt)

**Next action:** DỪNG CHỜ REVIEW CHỐT CUỐI TOÀN BỘ 3 ĐỢT TRƯỚC KHI COMMIT / MERGE VÀO `main`.

## Đợt 4 — Khắc phục Kiểm định Độc lập (`QA-01` → `QA-13`) — 2026-12-29 19:00 (UTC+07:00)

- **Nhánh:** `fix/supervisor-audit-remediation`, nền **`69b4afa`**. Chưa commit/push/merge.
- **Ràng buộc giữ nguyên:** `0` sửa `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`; `0` thư viện icon/emoji ngoài (`AssetImage`), `0` mã hex ngoài `tokens.css`, 100% UI tiếng Anh.
- **Quyết định `QA-09` do người dùng chốt:** do 10 file test backend cũ dùng mảng byte dummy (như `new byte[]{1, 2}`, mảng `0x00` cho `.pdf`/`.txt`, `"Hello PDF Content"`), chỉ bật **sanitize `originalFileName`** (basename, bỏ `../`, `\`, ký tự điều khiển `\r\n`) và **giữ nguyên 10 file test cũ không sửa**; kiểm magic bytes dời sang `V003`.

### Kết quả theo mã phát hiện

| Mã | Mức | Phần xử lý | Kiểm chứng |
|---|---|---|---|
| `QA-01` | P1 | Kiểm `user.getTokenVersion().equals(principal.getTokenVersion())` sau `lockById` tại `UserController.updateMe()` và `AuthService.logout()`; cập nhật `UserConcurrentUpdateIntegrationTest` (cả nhánh `PUT /users/me` sau `logout`/`changePassword` → `401` giữ nguyên `display_name`, và `logout` cũ sau `changePassword` → `401` không bump `2 → 3`, JWT v2 vẫn `200`) | Backend **422/422 PASS** (2 thứ tự Surefire) |
| `QA-02` | P2 | `FileValidator.normalizeMime()` tách tham số RFC-2045 (như `text/plain; charset=utf-8` → `text/plain`, MIME lỗi cú pháp → `400`); `FileStorageService.store()` lưu MIME đã chuẩn hóa | Unit + `DocumentUploadIntegrationTest` + Live HTTP (`201`) |
| `QA-03` | P2 | `MembersTab.jsx` bọc `createRequestGuard()`, reset sạch khi đổi `classId`, đổi `joinedAt` sang `formatDateTimeGmt7` (`DD/MM/YYYY HH:mm GMT+7`) | FE unit test (`TZ=UTC`, `America/Los_Angeles`, `Asia/Ho_Chi_Minh`) + Live browser `1366×768` |
| `QA-04` | P2 | `ProfilePage.jsx` tách `useEffect` reset thông báo theo `[currentUser?.id]`, giữ bền `<p role="status">` `"Profile updated successfully."` sau khi đổi tên | Live browser `1366×768` (`1200 ms` vẫn hiển thị bền) |
| `QA-05` | P2 | `WelcomeNavbar.jsx` đăng ký `authService.subscribe(...)`; `resolvePostLoginRedirect` chặn thêm `/\` và `\` | FE `authErrorHandling.test.js` (19/19) + Live browser thu hồi `token_version` từ xa (`Open app` → `Sign in` trên `/`, `/classes` đá về `/login`) |
| `QA-06` | P2 | Tạo `DatabaseExceptions.isDatabaseUnavailable()`, thu hẹp `GlobalExceptionHandler` & `JwtAuthFilter` chỉ trả `503` cho lỗi hạ tầng/tạm thời; lỗi lập trình SQL (`BadSqlGrammarException`, `InvalidDataAccessApiUsageException`, `IncorrectResultSizeDataAccessException`, `TransactionSystemException` không do kết nối) trả `500 INTERNAL_ERROR` | `DatabaseUnavailableIntegrationTest` (5/5 PASS) |
| `QA-07` | P2 | Thêm `loadError` + `.class-error-banner` (`AssetImage` `ui-warning` + nút `Retry`) cho `DocumentsTab`, `QuizzesTab`, `AssignmentsTab`, `MembersTab`, `QuizResultView` — không hiển thị nhầm `EmptyState` khi gặp `503` | Live browser `1366×768` cả 5/5 màn gặp `503` + bấm `Retry` hồi phục dữ liệu thật |
| `QA-08` | P2 | `quizSave.js` (`haveQuestionsChanged` + kiểm `quiz.isLocked` mới từ server) & `QuizzesTab.jsx`: sửa metadata không bắn `PUT /questions` thừa; có sửa câu hỏi khi Quiz vừa khóa báo rõ bằng tiếng Anh | `quizSave.test.js` (5/5 PASS) |
| `QA-09` | P3 | `FileValidator.sanitizeOriginalFilename()` + `FileStorageService.store()` làm sạch basename/traversal/ký tự điều khiển; không bật magic bytes theo quyết định người dùng | `FileValidatorTest`, `FileStorageServiceTest`, `DocumentUploadIntegrationTest` + Live HTTP |
| `QA-10` | P3 | Thêm `boolean hidden` vào `JoinClassResponse`, điền từ `user_hidden_class` trong `ClassService.joinClass`, `resolveJoinClassOutcome` ưu tiên `joinedClass.hidden` | `ClassJoinIntegrationTest`, `ClassVisibilityIntegrationTest`, `classVisibility.test.js` (10/10) + Live HTTP |
| `QA-11` | P3 | `ClassDetailPage.jsx` bỏ qua `navigate` khi `tabId === activeTab`; `unsavedChangesRegistry.js` + `useUnsavedChangesGuard.js` (`push` + `replace`) + `AccountMenu.jsx` hỏi xác nhận trước khi `Sign out` / `Switch account` | `unsavedChangesRegistry.test.js` (3/3) + Live browser `1366×768` |
| `QA-12` | P3 | `StatusBadge.jsx` thêm `Correct`/`Incorrect`, `QuizResultView.jsx:64` dùng `Correct`/`Incorrect`, `OverviewDocumentsPage.jsx` dùng `STRINGS.documents.menu.preview` | Live browser `1366×768` (Question 1 `Correct`, Question 2 `Incorrect`, `Preview` modal mở `.txt` sạch) |
| `QA-13` | P3 | Đồng bộ `docs/api.md`, `docs/ui-index.md`, `docs/handover/demo-seed.md`, `README.md`, `frontend/README.md`, `docs/handover/final-report.md`, `CURRENT.md` và báo cáo này | Quét liên kết (`0` hỏng), quét secret (`0` rò rỉ), `git diff --check` exit `0` |

### Kiểm chứng tổng hợp đợt `QA-01..13`

- **Backend (PostgreSQL 16 UTF-8 cô lập + JDK 17, `ddl-auto=validate`):**
  - `mvn -B -o clean verify` (thứ tự mặc định): **422/422 PASS** (`0` fail/error/skip, `HHH90003004 = 0`, `BUILD SUCCESS`).
  - `mvn -B -o test -Dsurefire.runOrder=reversealphabetical`: **422/422 PASS** (`0` fail/error/skip, `HHH90003004 = 0`, `BUILD SUCCESS`).
- **Frontend (`npm run test:all` + `npm run build` + bundle audit):**
  - **185/185 PASS** ở cả 3 múi giờ (`Asia/Ho_Chi_Minh`, `TZ=UTC`, `TZ=America/Los_Angeles`).
  - Production build sạch: `index-CZ8_WXaz.js` (551.33 kB), `index-IZELLnWR.css` (55.69 kB); `0` hit `demo123`, `loginAs`, `mockDb`, `cls-a`, `demo_teacher`, `/demo-states`, `0` chunk `DemoStatesPage-*.js`, `0` mã hex ngoài `tokens.css`.
- **Trình duyệt Desktop thật (`1366×768`, production `dist` + JAR mới):** **5/5 kịch bản PASS** (`QA-03`, `QA-04`, `QA-05`, `QA-07`, `QA-11`, `QA-12`), `0` pageerror, `0` JS console error ngoài các mã `401`/`503` chủ đích, `0` lỗi log phía backend.
- **Dọn dẹp:** Đã dừng toàn bộ daemon thử, xóa container `learnclass-qa-fix-pg` và `/tmp/learnclass-qa-fix`; cổng `15498`/`18198`/`15298` `CLOSED`; `learnclass-postgres`, `postgres-spring-boot` và `backend/uploads/` (`147` mục) nguyên vẹn.

**Next action:** DỪNG CHỜ REVIEW CHỐT CUỐI `QA-01..13` TRƯỚC KHI COMMIT / MERGE VÀO `main`.
