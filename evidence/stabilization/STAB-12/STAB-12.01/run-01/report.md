# Báo cáo Step STAB-12.01 — Chạy lại trọn bộ 43 TC-STAB trên bản tích hợp cuối (`GATE-STAB-12-01`)

## 1. Thông tin định danh & phạm vi
- **Mã step / GATE:** `STAB-12.01` / `GATE-STAB-12-01` (`1/6 GATE` của `STAB-12`, toàn đợt `54/59 GATE`, giữ nguyên `19/20 AC`).
- **Thời điểm thực hiện:** `2026-12-26 22:57–23:20 +07:00`.
- **Nhánh & commit nền:** `codex/stab09-complete`, `HEAD = c1f07e1` (`git diff a060f32 -- backend/` rỗng, 0 thay đổi mã nghiệp vụ `backend/src/**` và `frontend/src/**`).
- **Ranh giới nghiệm thu:** Chỉ chốt `GATE-STAB-12-01` (`43/43 TC-STAB` trên bản tích hợp cuối). Chưa chạy `STAB-12.02` (`GATE-STAB-12-02`), chưa dọn container/fixture thử (`STAB-12.05`), chưa chốt `AC-NAV-01` toàn đợt (`20/20 AC`).
- **Cấu trúc môi trường cô lập:** Container PostgreSQL 16 riêng `learnclass-stab12-pg` (`127.0.0.1:15443`, UTF-8 `LOCALE 'C'`) với 3 DB tách biệt cho `12.01` (`learnclass_stab12_01_fresh`, `learnclass_stab12_01_legacy`, `learnclass_stab12_01_live`), backend JAR build sạch trên bản sao `logs/stab12-01/backend-build/` (`bd90599f...`, cổng `18102`), frontend production preview (`index-0g75rlNC.js`, cổng `15198`). Toàn bộ dịch vụ người dùng (`5432`, `5433`, `8080`, `5173`, `backend/target`) và container cũ (`learnclass-stab10-01..05-pg`, `learnclass-stab11-pg`) giữ nguyên 100%.

## 2. Hiện trạng trước kiểm chứng
- Trước khi chạy `STAB-12.01`, `STAB-01..11` đã đạt `53/59 GATE` (`19/20 AC`), nhưng chưa có lượt chạy đối chứng trọn bộ **43/43 `TC-STAB-*`** trên bản tích hợp cuối cùng (`c1f07e1`) gồm migration sản xuất 2 đường, API/DB thực, restart JVM+PostgreSQL và trình duyệt thật trên production bundle.
- Ảnh snapshot môi trường trước kiểm (ghi rõ log/cấu hình môi trường, **KHÔNG phải UI ứng dụng**): `before-environment.png` (`before-environment.json`, `test-plan.json`).

## 3. Các bước thực hiện & kiểm chứng tích hợp
1. **Kiểm migration 2 đường & ORM `ddl-auto=validate` (`TC-STAB-DATA-01..02`):** Dựng `learnclass_stab12_01_fresh` (từ `schema.sql`) và `learnclass_stab12_01_legacy` (11 bảng gốc `de88a1c` + dữ liệu/PDF thật → nâng cấp `V001__stabilization_publish_notifications.sql` trong 1 transaction). Xác nhận 14 bảng/cột/constraint/index/trigger/function khớp 100%, `ddl-auto=validate` 14/14 JPA repo đạt trên cả 2 DB, PDF SHA-256 bảo toàn, `published_at=NULL`, `grade_revision=0`, trigger `23514` chặn reset/xóa, và regrade bài legacy `7.50 -> 8.50` sau cutoff tạo `ASSIGNMENT_GRADE_UPDATED` `rev=1` (`migration-validation.json`).
2. **Kiểm live API/DB & Restart JVM + PostgreSQL (`learnclass_stab12_01_live`):** Chạy `run_live_43tc_api.py` kiểm `AUTH-01..05`, `UI-02/03/06/07/08/09`, `STREAM-04`, `NOTI-01..08/11/12` (gồm 2 Document cùng tên file -> 2 event, 2 Publish cạnh tranh -> `[200, 409]` & 1 event, `null->0->8->0`, `0.00`/feedback-only/`11`, trigger `23514`). Sau đó dừng backend `18102`, `docker restart learnclass-stab12-pg`, khởi động lại backend `18102` → xác nhận `activated_at` khớp từng microsecond (`2026-12-26T16:07:20.406865Z`) và `0` backfill (`restart-persistence.json`).
3. **Kiểm trình duyệt thật trên production build (`http://127.0.0.1:15198` -> `18102`):** Thực thi đủ 5 lượt kiểm tuần tự trong phiên trình duyệt thật (`1280x900` và `768x900`), xác minh qua `BROWSER_HOST_FACTS` và kiểm mắt 6 ảnh chụp thực tế (`0` console error, `0` pageerror, `0` lỗi tiếng Việt trên UI): Auth & redirect 3 URL cũ, Teacher UI/Create Class/Upload-Edit Doc/New Assignment GMT+7/3-dot menu/150-char class names, màn chấm bài tên file 112 ký tự, Global Views & Stream, S1 Notifications click chuột & bàn phím (`quiz_attempt=0`, `F5` bền vững), target guard `404` xóa Doc & `403` mất lớp (`phase3-guards.json`), `Snew` `2 unread`, Teacher empty (`0` DB rows), lỗi `500` + `Retry` bàn phím, và race `2500ms` đổi tài khoản (`net::ERR_ABORTED`, `0` rò dữ liệu).
4. **Dừng dịch vụ thử `18102` & `15198` sau kiểm:** Xác nhận cả `18102` và `15198` không còn lắng nghe; giữ `learnclass-stab12-pg` (`15443`) cho `STAB-12.02` và review.

## 4. Bảng đối chiếu trọn bộ 43 TC-STAB (`GATE-STAB-12-01`)
| # | Mã TC | Nhóm | Bề mặt | Kết quả thực tế tóm tắt | Bằng chứng | Kết quả |
|---|---|---|---|---|---|---|
| 1 | `TC-STAB-BASE-01` | Nền & cô lập | Host + Docker | learnclass-stab12-pg:15443, 18102/15198 riêng; 5432/5433/8080/5173 nguyên vẹn; fixture *_stab12 | `before-environment.json, api-db-readback.json` | **Đạt** |
| 2 | `TC-STAB-DATA-01` | Dữ liệu & ORM | JAR + PG 16 | Khởi động JAR bd90599f... với ddl-auto=validate đạt trên cả fresh & legacy (14 bảng, 0 lỗi) | `migration-validation.json` | **Đạt** |
| 3 | `TC-STAB-DATA-02` | Migration 2 đường | PG 16 + JAR | 14 bảng/cột/constraint/index/trigger/function khớp 100%; PDF SHA-256 giữ nguyên; published_at=NULL; grade_revision=0; regrade 7.50->8.50 tạo rev=1 | `migration-validation.json, restart-persistence.json` | **Đạt** |
| 4 | `TC-STAB-AUTH-01` | Auth | Browser + API | POST /auth/login -> 401; UI giữ 'teacher_a_stab12' và hiển thị 'Invalid username or password.' | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 5 | `TC-STAB-AUTH-02` | Auth | Browser + API | no_such_user_stab12 -> 401; UI hiển thị đúng cùng thông báo 'Invalid username or password.' | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 6 | `TC-STAB-AUTH-03` | Auth | Browser + API | teacher_a_stab12 đăng nhập -> /classes hiển thị 3 lớp thật, 0 lỗi console | `after-auth-nav02-classes-1280.png` | **Đạt** |
| 7 | `TC-STAB-AUTH-04` | Auth | Browser + API | /home chưa đăng nhập chuyển /login; GET /notifications & JWT revoked trả 401 | `phase3-guards.json, browser-verification.json` | **Đạt** |
| 8 | `TC-STAB-AUTH-05` | Auth | Browser + API | teacher_a_stab12 & TEACHER_A_STAB12 -> 400; UI hiển thị 'Username is already taken.' | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 9 | `TC-STAB-UI-01` | UI & Form | Browser | Modal Create Class hiển thị 'Class Name *', 'Description', 'Cancel', 'Create Class' | `browser-verification.json` | **Đạt** |
| 10 | `TC-STAB-UI-02` | UI & Form | Browser + API | Modal Upload/Edit tiếng Anh; PUT metadata giữ nguyên SHA-256 file PDF gốc | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 11 | `TC-STAB-UI-03` | UI & Form | Browser + API | Form hiển thị 'Enter the deadline in GMT+7.'; sửa giữ nguyên deadline microsecond | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 12 | `TC-STAB-UI-04` | UI & Form | Browser | Mở 3-dot menu tài liệu thấy đủ 4 mục Download, Preview, Edit, Delete, không vỡ bố cục | `browser-verification.json` | **Đạt** |
| 13 | `TC-STAB-UI-05` | UI & Form | Browser + API | DELETE /documents/2 -> 204; tải lại trực tiếp trả 404 | `phase3-guards.json` | **Đạt** |
| 14 | `TC-STAB-UI-06` | UI & Form | Browser | Cả 'AAA...(150)' và tên 150 ký tự có dấu cách wrap gọn trên desktop 1280px và tablet 768px | `after-auth-nav02-classes-1280.png, after-tablet-768-classes.png` | **Đạt** |
| 15 | `TC-STAB-UI-07` | Chấm bài | Browser + API | File 112 ký tự wrap trong nút Download 168px, 0 chồng lấn Score (9.00)/Feedback/Save Grade | `after-grading-long-filename-1280.png` | **Đạt** |
| 16 | `TC-STAB-UI-08` | Chấm bài | API + Browser | Pre-deadline -> 400 GRADING_NOT_OPEN; bad scores -> 400; S1/Teacher B -> 403; UI hiện 'Download the current file before saving a grade.' | `api-db-readback.json, after-grading-long-filename-1280.png` | **Đạt** |
| 17 | `TC-STAB-UI-09` | Chấm bài | API | PUT /submissions/{id}/grade với fileVersion sai (64 hex) -> 409 | `api-db-readback.json` | **Đạt** |
| 18 | `TC-STAB-NAV-01` | Điều hướng | Browser | Đủ 4 mục đúng thứ tự, active rõ ràng, Tab+Enter chuyển đúng trang, 0 chuông mock | `after-auth-nav02-classes-1280.png, after-teacher-empty-noti11-1280.png` | **Đạt** |
| 19 | `TC-STAB-NAV-02` | Điều hướng | Browser | Chưa login -> /login; đã login cả 3 URL chuyển sạch về /classes | `after-auth-nav02-classes-1280.png` | **Đạt** |
| 20 | `TC-STAB-NAV-03` | Điều hướng | Browser + API | AccountMenu 2 mục; /profile tiếng Anh; PUT password -> 200 & JWT cũ bị từ chối 401 | `phase3-guards.json, browser-verification.json` | **Đạt** |
| 21 | `TC-STAB-NAV-04` | Cô lập phiên | Browser + Proxy | S1 reload delay 2500ms -> Sign out ngay -> net::ERR_ABORTED; Teacher A chờ 3000ms vẫn 0 rò dữ liệu S1 | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 22 | `TC-STAB-GLOBAL-01` | Global Views | Browser | /quizzes & /assignments hiện đủ bài Teacher A; filter classId cập nhật URL và lọc chính xác | `browser-verification.json` | **Đạt** |
| 23 | `TC-STAB-GLOBAL-02` | Global Views | Browser | S1 thấy Final Quiz 12/Legacy Stream Quiz (ẩn Hidden Draft Quiz); Final Lab 12 hiện 0/10, Legacy Lab 9/10 | `browser-verification.json` | **Đạt** |
| 24 | `TC-STAB-GLOBAL-03` | Global Views | Browser | Lọc classId=3 trên /assignments hiển thị 'No assignments found for this selection.' | `browser-verification.json` | **Đạt** |
| 25 | `TC-STAB-GLOBAL-04` | Global Views | Browser | F5 trên /assignments của S1 giữ nguyên điểm 0/10 & 9/10, 0 lỗi console | `browser-verification.json` | **Đạt** |
| 26 | `TC-STAB-GLOBAL-05` | Global Views | Browser | S1 không thấy lớp B hay Draft Quiz; 0 lỗi console/pageerror | `browser-verification.json` | **Đạt** |
| 27 | `TC-STAB-STREAM-01` | Stream | Browser | Integrated Systems 501 Stream hiển thị 7 mục thật, ẩn Hidden Draft Quiz | `browser-verification.json` | **Đạt** |
| 28 | `TC-STAB-STREAM-02` | Stream | Browser | Thứ tự giảm dần chuẩn xác với nhãn Published/Posted/Created | `browser-verification.json` | **Đạt** |
| 29 | `TC-STAB-STREAM-03` | Stream | Browser | S1 click Final Lab 12 trong Stream -> /classes/1/assignments?assignmentId=2 (0.00/10) | `browser-verification.json` | **Đạt** |
| 30 | `TC-STAB-STREAM-04` | Stream | Browser + API | Legacy Stream Quiz (published_at=NULL) hiện nhãn Created trên Stream, 0 lỗi | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 31 | `TC-STAB-NOTI-01` | Notifications | API + Browser | S1/S2 nhận DOCUMENT_UPLOADED; PUT metadata sinh 0 event mới; S3/Teacher A = 0 | `api-db-readback.json, after-s1-noti-flow-1280.png` | **Đạt** |
| 32 | `TC-STAB-NOTI-02` | Notifications | API + Browser | Draft Quiz/Asg & Publish lỗi 400 -> 0 event; Publish hợp lệ -> QUIZ_PUBLISHED & ASSIGNMENT_PUBLISHED | `api-db-readback.json, after-s1-noti-flow-1280.png` | **Đạt** |
| 33 | `TC-STAB-NOTI-03` | Notifications | API + Browser | S1 thấy đủ 3 thẻ riêng: Score: 0/10, 0/10 -> 8/10, 8/10 -> 0/10 (không gộp) | `after-s1-noti-flow-1280.png` | **Đạt** |
| 34 | `TC-STAB-NOTI-04` | Notifications | API + Browser | PUT 0.00, feedback-only, và score=11 (400) đều không tạo thêm notification | `api-db-readback.json, after-s1-noti-flow-1280.png` | **Đạt** |
| 35 | `TC-STAB-NOTI-05` | Notifications | API + DB | 2 Doc cùng 'same-name.pdf' -> 2 event; 2 Publish song song -> [200, 409] & 1 event | `api-db-readback.json` | **Đạt** |
| 36 | `TC-STAB-NOTI-06` | Notifications | API + Restart | activated_at khớp microsecond sau restart JVM+PG; trigger chặn UPDATE/DELETE; regrade 5->9 tạo ASSIGNMENT_GRADE_UPDATED | `restart-persistence.json, api-db-readback.json` | **Đạt** |
| 37 | `TC-STAB-NOTI-07` | Notifications | API + Browser | snew_stab12 trên trình duyệt thấy đúng 2 unread (Final Lab 12 & Final Quiz 12), 0 backfill | `api-db-readback.json, browser-verification.json` | **Đạt** |
| 38 | `TC-STAB-NOTI-08` | Notifications | API + Browser | S2 có 0 mục điểm S1 (4 unread); S3 có 0 mục Lớp A | `api-db-readback.json` | **Đạt** |
| 39 | `TC-STAB-NOTI-09` | Notifications | Browser + DB | Kept Reference (chuột) -> /documents, Classes active; Final Quiz 12 (Tab+Enter) -> Not Started (quiz_attempt=0); F5 giữ 6 unread | `after-s1-noti-flow-1280.png, phase3-guards.json` | **Đạt** |
| 40 | `TC-STAB-NOTI-10` | Notifications | Browser + API | S1 click Doc đã xóa -> 404 + 'This content is no longer available.'; S2 bị xóa lớp -> 403 + 'You no longer have permission to view this content.' + không logout; direct download/quiz bị chặn 404/403 | `phase3-guards.json, browser-verification.json` | **Đạt** |
| 41 | `TC-STAB-NOTI-11` | Notifications | Browser + DB | teacher_a_stab12 trên /notifications hiện 'No notifications yet.' (0 unread, DB=0 hàng) | `after-teacher-empty-noti11-1280.png, api-db-readback.json` | **Đạt** |
| 42 | `TC-STAB-NOTI-12` | Notifications | API | Unauth -> 401; S2 PATCH/GET target ID của S1 -> 403 | `api-db-readback.json` | **Đạt** |
| 43 | `TC-STAB-NOTI-13` | Notifications | Browser + Proxy | Proxy 500 -> 'Unable to load notifications. Please try again.' + Retry (không hiện No notifications yet.); Enter Retry -> phục hồi 5 unread | `after-noti13-recovered-1280.png, api-db-readback.json` | **Đạt** |

## 5. Đối chiếu ảnh trước–sau & tài liệu đính kèm
- `before-environment.png`: Snapshot cấu hình & môi trường trước chạy `STAB-12.01` (**ghi chú: ảnh log/cấu hình, KHÔNG phải UI ứng dụng**).
- `after-auth-nav02-classes-1280.png`: UI thật `1280x900` sau đăng nhập Teacher Alpha & redirect `/home`, `/documents`, `/results` -> `/classes`, hiển thị 2 tên lớp 150 ký tự (liền & có dấu cách) wrap gọn.
- `after-grading-long-filename-1280.png`: UI thật `1280x900` màn chấm bài `Pre-Cutoff Legacy Lab` với tên file 112 ký tự không chồng lấn `9.00` / `Feedback` / `Save Grade`.
- `after-s1-noti-flow-1280.png`: UI thật `1280x900` trang `/notifications` của `s1_stab12` sau click chuột (`Kept Reference`), bàn phím (`Final Quiz 12`) và `F5` (`6 unread`, đủ 3 dòng điểm `8/10 -> 0/10`, `0/10 -> 8/10`, `0/10`).
- `after-teacher-empty-noti11-1280.png`: UI thật `1280x900` trang `/notifications` của `teacher_a_stab12` trống sạch (`No notifications yet.`, `0` hàng DB).
- `after-noti13-recovered-1280.png`: UI thật `1280x900` phục hồi `5 unread` sau lỗi `500` và kích hoạt `Retry` bằng bàn phím.
- `after-tablet-768-classes.png`: UI thật `768x900` responsive không tràn ngang (`scrollWidth <= innerWidth`).
- Tệp dữ liệu gốc: `tc-matrix-43.json`, `migration-validation.json`, `restart-persistence.json`, `phase3-guards.json`, `api-db-readback.json`, `browser-verification.json`, `source-manifest.json`, `document-validation.json`.

## 6. Kết luận nghiệm thu & ranh giới bước tiếp theo
- **Kết luận `GATE-STAB-12-01`:** **Đạt (43/43 TC-STAB Đạt, 0 Không đạt, 0 Chưa chạy)** trên bản tích hợp cuối `c1f07e1`; `secretScan = PASS`.
- **Tiến độ sau `STAB-12.01`:** `STAB-12` đạt `1/6 GATE`, toàn đợt `54/59 GATE`, giữ nguyên `19/20 AC`.
- **Bước tiếp theo:** Thực hiện `STAB-12.02` (`GATE-STAB-12-02` — chạy trọn bộ suite tự động Backend/Frontend, build cuối, `git diff --check` và quét secret) rồi dừng chờ review.
