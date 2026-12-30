# LearnClass — Báo cáo tổng kết & Bàn giao dự án (Tuần 16 — `REL-01`)

[README gốc](../../README.md) · [Đặc tả MVP](../../Spec.md) · [Hướng dẫn dữ liệu mẫu Demo](demo-seed.md) · [Evidence Sprint 3](../../evidence/sprint-3.md)

---

## 1. Thông tin phiên bản bàn giao & Đội dự án

- **Sản phẩm:** LearnClass — Hệ thống Quản lý Học tập Web (Learning Management System)
- **Môn học:** Nhập môn Công nghệ Phần mềm — Trường Công nghệ Thông tin và Truyền thông (SoICT), Đại học Bách khoa Hà Nội (HUST)
- **Đội dự án (Global ICT Program IT-E7, lớp ICT-K69):** Lưu Thành Trung, Nguyễn Tiến Dũng, Nguyễn Khắc Khiêm, Vũ Sinh Hùng, Đinh Huy Nam Khánh, Trần Quang Thắng (phân công vai trò M1–M6 theo [Spec.md §13.1](../../Spec.md))
- **Bản được kiểm:** nhánh `fix/kt-remediation`, commit nền **`cbc47ee`** cùng thay đổi của lượt bổ sung (`PM-08..10`). Gồm MVP Sprint 1–3, `STAB v1.1`, CR `1c5194f`, `PART-B v1.0`, `QA-01`, `QA-02`, `REL-01`, `AUD-01..09`, `FIND-01..03`, `GK-01..06`, `MIN-01..02`, `RMK v1.0` (`f812fd9`), cải tiến tham gia lại lớp (`25f555f`), `SUP-01..23` (`f6e72e6`, `9472e1c`, `69b4afa`), `KD-01..13` (`d1b3eb5`), port giao diện (`c180cd0`) và `KT-001..025`
- **Ngày kiểm chứng:** `REL-01` & Zero-Trust Audit lần 1 `28/12/2026`; `RMK v1.0`, `SUP-01..23`, `KD-01..13` và hồi quy cuối `KT-001..025` `29/12/2026`
- **Bí danh:** `KD-01..13` là đợt kiểm định độc lập 29/12/2026, evidence cũ ghi `QA-01..13` ([bảng đối chiếu](../../PLAN.md#bí-danh-kd-0113)). `QA-01`, `QA-02` là hai case của Sprint 3
- **Công nghệ cốt lõi:** Java 17/21 · Spring Boot 3.x · Spring Security (JWT + `tokenVersion`) · Spring Data JPA / Hibernate (`ddl-auto=validate`) · PostgreSQL 16/18 (15 bảng) · React 18 · Vite 5 · React Router 6 · Axios (0 thư viện icon ngoài, 0 dependency test ngoài)

---

## 2. Đối chiếu 6 hạng mục bàn giao bắt buộc (`Spec.md §13.3`)

| # | Hạng mục theo `Spec.md §13.3` | Thành phần & Đường dẫn thực tế | Trạng thái |
|---:|---|---|---|
| 1 | Ứng dụng Web **LearnClass** hoàn chỉnh phục vụ Demo §12.7 | Backend Spring Boot ([backend/](../../backend/)) + Frontend React/Vite ([frontend/](../../frontend/)) — đã chạy thông suốt 8/8 bước Demo §12.7 trên trình duyệt thật | **Đạt** |
| 2 | Toàn bộ mã nguồn Backend, Frontend và `docker-compose.yml` | [backend/pom.xml](../../backend/pom.xml), [backend/src/](../../backend/src/), [frontend/package.json](../../frontend/package.json), [frontend/src/](../../frontend/src/), [docker-compose.yml](../../docker-compose.yml) | **Đạt** |
| 3 | Bản Đặc tả yêu cầu sản phẩm | [Spec.md](../../Spec.md) (Baseline v2.0 MVP) · [docs/stabilization/spec.md](../stabilization/spec.md) (`STAB v1.1`) · [docs/part-b/spec.md](../part-b/spec.md) (`PART-B v1.0`) · [docs/remark-desktop/spec.md](../remark-desktop/spec.md) (`RMK v1.0`) | **Đạt** |
| 4 | Tài liệu Thiết kế hệ thống (ERD, REST API, UI/UX & Frontend SDD Specs, Mockups) | [docs/erd.md](../erd.md) (15 bảng) · [docs/api.md](../api.md) (51 endpoints `/api/v1`) · [docs/ui-spec.md](../ui-spec.md) · [docs/frontend/README.md](../frontend/README.md) (`FE-SDD v1.0..v2.2`: 26 Wireframes, Design System, Component, Technical, Testing/Anti-Drift) · [docs/ui-index.md](../ui-index.md) · [docs/mockups/README.md](../mockups/README.md) | **Đạt** |
| 5 | Bộ kịch bản kiểm thử, dữ liệu mẫu & báo cáo kết quả kiểm thử | [docs/tests/README.md](../tests/README.md) · [docs/tests/e2e-demo.md](../tests/e2e-demo.md) · [docs/handover/demo-seed.md](demo-seed.md) · [evidence/sprint-1.md](../../evidence/sprint-1.md) · [evidence/sprint-2.md](../../evidence/sprint-2.md) · [evidence/sprint-3.md](../../evidence/sprint-3.md) · [evidence/stabilization.md](../../evidence/stabilization.md) · [evidence/part-b.md](../../evidence/part-b.md) · [evidence/remark-desktop.md](../../evidence/remark-desktop.md) · [evidence/supervisor-audit-remediation.md](../../evidence/supervisor-audit-remediation.md) | **Đạt** |
| 6 | Tài liệu hướng dẫn cài đặt, khởi chạy, sử dụng & Báo cáo tổng kết | [README.md](../../README.md) · [frontend/README.md](../../frontend/README.md) · [docs/handover/final-report.md](final-report.md) (tài liệu này) | **Đạt** |

---

## 3. Tổng hợp kết quả nghiệm thu toàn dự án

### 3.1. Bộ kiểm thử tự động & Đóng gói bản cuối

**Hồi quy cuối `KT-001..025` (29/12/2026, nhánh `fix/kt-remediation`, commit nền `cbc47ee`; frontend chạy lại sau lượt bổ sung `PM-08..10`):**

| Tầng kiểm thử | Lệnh chuẩn | Kết quả thực tế | Bằng chứng |
|---|---|---|---|
| **Backend Unit & Integration** | `mvn -B clean verify`, JDK 17, PostgreSQL 16 UTF-8; 71 lớp test chia ba phần, mỗi phần một database riêng | **437/437 PASS** (`0` fail, `0` error, `0` skip); số của Đợt 4, sau đó Backend không đổi | [Đợt 4](../../evidence/kt-remediation.md) |
| **Hiệu năng `NFR-10`** | `QuizDeadlineStressIntegrationTest` với `-Dlearnclass.perf=true`, chạy một mình | **Đạt**: 50 học sinh cùng lúc, `p95` cao nhất 179 ms, chậm nhất 184 ms, ngưỡng 1.500 ms | [log](../../evidence/test-logs/kt-remediation/dot-4/hieu-nang.log) |
| **Frontend Unit Tests** | `npm ci` rồi `npm run test:all` ở `UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles` | **229/229 PASS ở cả 3 múi giờ** (mốc `PM-10`; nâng lên **236/236 PASS** sau khi đồng bộ `specCompliance.test.js` của `FE-SDD v2.2`) | [log](../../evidence/test-logs/kt-remediation/bo-sung/pm10-frontend-test-build.log) · [FE-SDD-05](../frontend/testing-and-anti-drift-spec.md) |
| **Frontend Production Build & Bundle Audit** | `npm run build` | **PASS** (`index-BoLUMF5y.js` 616.07 kB, `index-C8IDZift.css` 120.98 kB; `0` tham chiếu `demo123`, `loginAs`, `mockDb`, `cls-a`, `demo_teacher`, Google Fonts). Chuỗi `/demo-states` còn một chỗ, là nhãn vùng của linh vật; bản production không có trang này | [log](../../evidence/test-logs/kt-remediation/bo-sung/pm10-frontend-test-build.log) |
| **Trình duyệt, hai vai trò (Đợt 4)** | JAR và bản build thật, DB mới từ `schema.sql`, `ddl-auto=validate`, Chromium | **578/579**; Demo §12.7 đạt 8/8 bước. Mục Không đạt khi đó là `PM-08`, nay đã sửa | [log](../../evidence/test-logs/kt-remediation/dot-4/hoi-quy-trinh-duyet.log) |
| **Trình duyệt, lượt bổ sung** | Welcome, linh vật và các trang sau đăng nhập trên bản build mới, Chromium | `PM-08`, `PM-09`, `PM-10` đạt; FE-MO-03 **12/12**, FE-WEL v2 **9/9** trên bản build cuối. `PM-11` để mở (mục 4.2) | [PM-10](../../evidence/test-logs/kt-remediation/bo-sung/pm10-sau.log), [Welcome](../../evidence/test-logs/kt-remediation/bo-sung/pm10-hoi-quy-welcome.log), [kiểm sau sửa](../../evidence/test-logs/kt-remediation/bo-sung/kiem-sau-sua.log), [hai bộ TC](../../evidence/test-logs/kt-remediation/bo-sung/hai-bo-tc.log) |

*Mốc `KD-01..13` (commit `d1b3eb5`), giữ để truy vết: Backend 422/422, Frontend 185/185 ([evidence](../../evidence/supervisor-audit-remediation.md)).*

Cấu hình vận hành của bản cuối: `DB_POOL_MAX_SIZE` (mặc định **30** kết nối cho mỗi Backend) và `server.tomcat.max-swallow-size: 100MB` (để upload quá cỡ nhận được `413`). Hướng dẫn ở [README.md](../../README.md).

**Mốc `REL-01` (28/12/2026), giữ để truy vết.** Migration `V002`, dry-run `REL-01.02`, `QA-01` và `QA-02` không chạy lại sau mốc này; `schema.sql`, `V001`, `V002` không đổi từ đó.

| Tầng kiểm thử | Lệnh chuẩn | Kết quả thực tế | Bằng chứng |
|---|---|---|---|
| **Backend Unit & Integration** | `mvn -B -o clean verify` trên thứ tự Surefire `alphabetical` & `reversealphabetical` (trước đó kiểm đủ 3 thứ tự gồm `random`; DB PostgreSQL UTF-8 15 bảng, `ddl-auto=validate`) | **378/378 PASS cả 2 lượt cuối** (`0` fail, `0` error, `0` skip, 15/15 JPA repo, `HHH90003004=0`, gồm `JwtServiceTest` & test `405 METHOD_NOT_ALLOWED`; JAR SHA-256 `03192906...`) | [backend-verify-alphabetical.log](../../evidence/test-logs/sprint-3-audit-fixes/backend-verify-alphabetical.log) · [reverse](../../evidence/test-logs/sprint-3-audit-fixes/backend-verify-reversealphabetical.log) · [random (377/377)](../../evidence/test-logs/sprint-3-audit-fixes/backend-verify-random.log) |
| **Frontend Unit Tests** | `npm run test:all` (Node built-in runner) | **158/158 PASS** (`0` fail, `0` skip; bổ sung kiểm tra `AUD-03`/`AUD-04`/`AUD-05`/`GK-06`) | [frontend-gk-fixes.log](../../evidence/test-logs/sprint-3-audit-fixes/frontend-gk-fixes.log) |
| **Frontend Production Build & Bundle Audit** | `npm run build` + kiểm `/demo-states`, `mockDb`/`cls-a`/`demo_teacher`, `media/features/` trong `frontend/dist/assets/*.js` | **PASS** (`dist/assets/index-BrLSEY4W.js` `542.73 kB`, **`0`** chunk `DemoStatesPage-*.js`, **`0`** tham chiếu `/demo-states` & mock/demo & `media/features/`) | [frontend-gk-fixes.log](../../evidence/test-logs/sprint-3-audit-fixes/frontend-gk-fixes.log) · [bundle-audit.txt](../../evidence/test-logs/sprint-3-audit-fixes/bundle-audit.txt) |
| **SQL Migration Harness (`V002`)** | `verify_v002_migration.py` & `verify_v002_constraints.py` | **27/27** + **37/37 PASS** (`clean` vs `V001 → V002` khớp 100%, `0` backfill) | [evidence/test-logs/part-b-pb-03/](../../evidence/test-logs/part-b-pb-03/) |
| **Reproducibility Dry-Run (`REL-01.02`)** | Áp `schema.sql` 15 bảng → bật `activated_at` → khởi chạy JAR (`ddl-auto=validate`) & FE build | **Đạt** (kiểm sống `register`/`login`/`classes`/`notifications` + serve `index.html` `200 OK`) | [reproducibility-dry-run.json](../../evidence/test-logs/sprint-3-rel-01/reproducibility-dry-run.json) |

### 3.2. Kết quả nghiệm thu theo đợt

| Giai đoạn / Phạm vi | Chỉ tiêu nghiệm thu | Kết quả | Bằng chứng chính |
|---|---|---|---|
| **MVP Sprint 1–3 (`QA-01`)** | 42 AC (`Spec.md §12.1–§12.6`), 14 tình huống đồng thời (`§11.1–§11.14`), 9 NFR (`NFR-01..09`), Demo E2E 8 bước (`§12.7`) | **42/42 AC**, **14/14 §11**, **9/9 NFR**, **8/8 bước Demo Đạt** (`U-17` xóa PDF A vật lý, BCrypt `$2a$`, `0` defect mở sau khi đóng `DEF-QA01-01`) | [ac-coverage-matrix.json](../../evidence/test-logs/sprint-3-qa-01/ac-coverage-matrix.json) · [concurrency-nfr-matrix.json](../../evidence/test-logs/sprint-3-qa-01/concurrency-nfr-matrix.json) · [e2e-demo-results.json](../../evidence/test-logs/sprint-3-qa-01/e2e-demo-results.json) |
| **Hiệu năng 50 người dùng (`QA-02` / `NFR-10`)** | 50 tài khoản đồng thời (`>= 500` API req, `p95 < 1.5 s`), truyền file `10,400,000` bytes đơn & 10 đồng thời (`p95 < 5.0 s`), đo trình duyệt đa lớp | **Đạt:** Pha 1 `626/626` (`0` lỗi, **`p95 = 50.90 ms`**, `max = 106.64 ms`, `1,607.61 RPS`); Pha 2 Download 10× **`p95 = 80.35 ms`**, Upload 10× **`p95 = 89.58 ms`** (`15/15` tệp 10.4 MB trên đĩa); Pha 3 UI `52/52` `200 OK` (API `max = 60.33 ms`, tải 10 MB `22.66 ms`); `0` lỗi backend | [phase1-50users-api.json](../../evidence/test-logs/sprint-3-qa-02/phase1-50users-api.json) · [phase2-10mb-transfer.json](../../evidence/test-logs/sprint-3-qa-02/phase2-10mb-transfer.json) · [phase3-browser-timing.json](../../evidence/test-logs/sprint-3-qa-02/phase3-browser-timing.json) |
| **Đợt ổn định `STAB v1.1`** | 59 GATE bắt buộc, 20 AC Phần A (`STAB-00` → `STAB-12`) | **59/59 GATE**, **20/20 AC Phần A Đạt** | [docs/tests/stabilization/results.md](../tests/stabilization/results.md) · [evidence/stabilization.md](../../evidence/stabilization.md) |
| **Đợt Phần B `PART-B v1.0`** | 27 GATE bắt buộc (Wave 1–3: `LP-02..04` + `PB-01..06`), 23 AC, Responsive 4 khung hình | **26/27 GATE Đạt + 1 Đạt có ngoại lệ**, **22/23 AC Đạt + `AC-PB-G02` Đạt có ngoại lệ**: còn lỗi Mobile/Tablet `UI-03`, `UI-06`, `UI-10` ([Remark.md mục C](../remark-desktop/Remark.md)), tạm hoãn theo `RMK-D-04`. Phép đo **68/68** ô (`scrollWidth - innerWidth`) bị `overflow-x: clip` che nên không phát hiện được nội dung bị cắt | [docs/tests/part-b/results.md](../tests/part-b/results.md) · [evidence/part-b.md](../../evidence/part-b.md) · [viewport-12x4-measurements.json](../../evidence/test-logs/part-b-pb-06/viewport-12x4-measurements.json) |
| **Hoàn thiện Desktop `RMK v1.0`** | 14 GATE (`RMK-01..05`), 11 AC, Desktop `1366×768` & `1920×1080` | **14/14 GATE**, **11/11 AC Đạt** (`f812fd9`); gồm sửa `FUNC-01` (tham gia lại lớp vẫn bị ẩn) | [docs/tests/remark-desktop/results.md](../tests/remark-desktop/results.md) · [evidence/remark-desktop.md](../../evidence/remark-desktop.md) |
| **Tham gia lại lớp (`25f555f` + `SUP-09`)** | Nhập lại mã của lớp đã tham gia: báo rõ, mở đúng lớp, giữ trạng thái ẩn | **Đạt**; server trả `alreadyJoined` | [TC-CL-03-03..05](../tests/sprint-1/cl-03.md) · [evidence](../../evidence/supervisor-audit-remediation.md) |
| **Khắc phục audit `SUP-01..23` & `KD-01..13`** | 23 phát hiện `SUP` + 13 phát hiện kiểm định độc lập `KD-01..13` | `SUP-01..23` đã hoàn tất 3 đợt (`f6e72e6`, `9472e1c`, `69b4afa`); `KD-01..13` đóng trọn **1 P1 + 7 P2 + 5 P3** (riêng `KD-09` sanitize `originalFileName` và giữ nguyên 10 file test cũ theo quyết định người dùng). `SUP-05` ghi nhận ngoại lệ Mobile/Tablet | [mục 3.4](#34-khắc-phục-audit-sup-0123-29122026) · [evidence](../../evidence/supervisor-audit-remediation.md) |
| **Khắc phục kiểm thử độc lập `KT-001..025`, `PM-01..11`** | 26 phát hiện và 11 mục phát sinh (`PM-11` để mở), bốn đợt và một lượt bổ sung trên nhánh `fix/kt-remediation` | Bảng trạng thái từng mã | [evidence](../../evidence/kt-remediation.md) |

**Chấm bài:** `FE-PL-08` của prototype (một nút **Save all** cho cả bảng) đã được thay bằng chấm trực tiếp từng dòng theo CR `1c5194f` ([báo cáo](../../evidence/cr-grading-direct/report.md)) trong `AssignmentSubmissionsView.jsx`. `SUP-19` bổ sung hộp thoại hỏi trước khi rời màn hình lúc còn phần chưa lưu.

### 3.3. Khắc phục kiểm toán độc lập (Zero-Trust Audit trên nền `7421ef1`)

- **Đã khắc phục & kiểm chứng trọn gói 8 mục (`AUD-01`, `AUD-02`, `AUD-03`, `AUD-04`, `AUD-05`, `AUD-07`, `AUD-08`, `AUD-09`)** mà không thay đổi `schema.sql`, `V001`, `V002`, `backend/pom.xml` hay `frontend/package.json` (`0` dependency mới):
  - `AUD-01`: Chuẩn hóa `TestDbCleaner` xóa đủ 14 bảng dữ liệu theo đúng thứ tự FK con→cha và bổ sung `@AfterEach` cho toàn bộ lớp integration chưa dọn sau test, đồng thời loại bỏ 1% flake trùng chuỗi con trong `timestamp` của `NotificationTargetGuardAndTeacherEmptyIntegrationTest` — đạt **377/377 PASS** trên cả 3 thứ tự Surefire (`alphabetical`, `reversealphabetical`, `random`).
  - `AUD-02`: Xóa bỏ hoàn toàn `JWT_SECRET` mặc định cứng khỏi `application.yml`; `JwtService` kiểm tra tối thiểu `>= 32` byte UTF-8 hoặc tự sinh khóa ngẫu nhiên 256-bit bằng `SecureRandom` trong bộ nhớ kèm log `WARN` (không bao giờ in khóa); kiểm chứng `JwtServiceTest` (3/3) và probe sống không đặt `JWT_SECRET` từ chối token giả ký bằng khóa cũ với **`401 Unauthorized`** ([live-verification.json](../../evidence/test-logs/sprint-3-audit-fixes/live-verification.json)); bổ sung hướng dẫn biến môi trường `JWT_SECRET` vào [README.md](../../README.md).
  - `AUD-03`: Mở rộng `mapClassActionError` (100% tiếng Anh cho `JOIN_CLASS`, `CREATE_CLASS`, `LOAD_CLASSES`, `HIDE_CLASS`, `UNHIDE_CLASS`) áp dụng vào `ClassListPage.jsx`, `QuizResultView.jsx`, `AssignmentGradingView.jsx`; kiểm chứng unit test (`0` ký tự tiếng Việt) và trình duyệt thật trên `ZZZZ99` (`404`) & `ABC` (`400`) ([ảnh kiểm chứng](../../evidence/test-logs/sprint-3-audit-fixes/aud03-join-class-english-error-1280.png)).
  - `AUD-04`: Cập nhật đường dẫn đích từ `/results` của Teacher thành `/classes/{classId}/progress?type=quiz|assignment&id={itemId}` và đồng bộ `useSearchParams()` trong `ProgressTab.jsx` (chọn đúng tab/bài khi mở từ link và bền qua `F5`); kiểm chứng unit test và trình duyệt thật bấm trực tiếp Assignment điểm `0.00` ([ảnh kiểm chứng](../../evidence/test-logs/sprint-3-audit-fixes/aud04-results-to-assignment-progress-1280.png)).
  - `AUD-05`: Chỉnh điều kiện biên `isPastDueByServerTime` từ `deadlineUs <= serverUs` sang **`deadlineUs < serverUs`** khớp `Spec.md §5.2` & backend `now.isAfter(deadline)` (`serverTime === deadline` là `Upcoming`, `deadline + 1µs` là `Past due`).
  - `AUD-07` & `FIND-03`: Gỡ sạch `mockDb` và phương thức dead mock khỏi `assignmentService.js` & `quizService.js`, chỉ bật `DemoStatesPage` ở chế độ DEV (`import.meta.env.DEV`) — xác minh `frontend/dist/assets/` chỉ sinh `index-BrLSEY4W.js`, **`0`** chunk `DemoStatesPage-*.js` và **`0`** tham chiếu `mockDb`/`cls-a`/`demo_teacher` ([bundle-audit.txt](../../evidence/test-logs/sprint-3-audit-fixes/bundle-audit.txt)).
  - `AUD-09`: Che toàn bộ 28 dòng `Using generated security password: <uuid>` còn sót trong `evidence/` (xác minh `0` dòng chưa che trên toàn bộ cây `evidence/`).
  - `AUD-08`: Đồng bộ số liệu tổng kết & bằng chứng mới nhất trong tài liệu này và [evidence/sprint-3.md](../../evidence/sprint-3.md).
  - `GK-01..06` & `MIN-01..02`: Sửa toàn bộ khóa `STRINGS.*` bị thiếu trên `ClassDetailPage`/`DocumentsTab` (`0` `undefined`), chuẩn hóa XML & dịch tiếng Anh `69/69` SVG, ẩn `/demo-states` trên 3 trang lỗi ở production (`0` tham chiếu), thay 5 slot `media-*` sang SVG vector `16:10` (`0` HTTP `404` trên `/`), giữ `from.search` khi redirect sau Login (`158/158` FE tests), bổ sung `@ExceptionHandler(HttpRequestMethodNotSupportedException.class)` trả `405 METHOD_NOT_ALLOWED` (`378/378` BE tests trên `alphabetical` & `reversealphabetical`) và đồng bộ tên bundle `index-BrLSEY4W.js` cùng tổng số test trên toàn tài liệu ([gk-verification.json](../../evidence/test-logs/sprint-3-audit-fixes/gk-verification.json)).
- **Quyết định giữ nguyên hợp đồng (`AUD-06` & `AUD-10`):** Giữ nguyên có chủ đích các điểm hợp đồng đã chốt theo `Spec.md` & `docs/api.md` (không đổi cấu trúc/hành vi `AUD-06` & `AUD-10` nhằm bảo toàn 100% tương thích ngược với đặc tả nghiệm thu và bộ test tích hợp hiện hữu).

### 3.4. Khắc phục audit `SUP-01..23` (29/12/2026)

Không đổi `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`.

| Nhóm | Mã | Kết quả |
|---|---|---|
| Tải cao và tương tranh | `SUP-01`, `SUP-02`, `SUP-13`, `SUP-14` | 50 Attempt hết hạn cùng lúc: 0 lỗi, chậm nhất 137 ms. Token đã thu hồi không dùng lại được khi có request đồng thời. Khóa lớp theo một thứ tự; trùng mã lớp tự thử lại |
| Mã lỗi API | `SUP-03`, `SUP-11`, `SUP-12`, `SUP-23` | `400`, `406`, `413`, `415`, `500 STORAGE_ERROR`, `503 SERVICE_UNAVAILABLE` đúng nguyên nhân; DB ngừng không còn làm mất phiên hoặc bản nháp quiz |
| Phiên và dữ liệu đang nhập | `SUP-10`, `SUP-16`, `SUP-19`, `SUP-20` | Phản hồi `401` đến muộn không xóa phiên mới; đăng nhập lại về đúng trang; lưu câu hỏi lỗi không mất nội dung; hỏi trước khi bỏ điểm chưa lưu; đổi lớp nhanh không hiện nhầm lớp |
| Lớp học và mật khẩu | `SUP-09`, `SUP-15`, `SUP-21` | `alreadyJoined` do server trả; mật khẩu không quá 72 byte UTF-8 |
| Giao diện và mã chết | `SUP-04`, `SUP-06`, `SUP-17`, `SUP-18` | Trang lớp có màn lỗi và Retry; đề bài giữ xuống dòng; không còn tài khoản demo trong bundle; nút đóng dùng `AssetImage` |
| Tài liệu và bằng chứng | `SUP-05`, `SUP-07`, `SUP-08`, `SUP-22` | `AC-PB-G02` ghi lại đúng là Đạt có ngoại lệ; 51 file `.log` được đưa vào Git; tài liệu và liên kết nội bộ được đồng bộ |

---

## 4. Minh bạch phạm vi: Hạng mục `Chưa chạy` & Ngoài phạm vi / Dời `V003`

### 4.1. Hạng mục `Chưa chạy` do giới hạn môi trường kiểm thử
- **Trình duyệt theo `Spec.md §9.5`:**
  - **Chromium / Built-in Webview:** **Đạt** (đã kiểm xuyên suốt `STAB`, `PB-01..06`, `QA-01`, `QA-02`).
  - **Microsoft Edge:** **`Chưa chạy`** — môi trường kiểm thử Linux không có gói nhị phân `msedge`/`microsoft-edge`.
  - **Mozilla Firefox:** **`Chưa chạy`** — máy chủ Linux có `/usr/bin/firefox` nhưng công cụ trình duyệt tự động trong quy trình kiểm thử chỉ chạy trên động cơ Chromium webview, chưa chạy lượt kiểm hồi quy tự động trên Firefox.
- **Lưu ý điều kiện mạng `QA-02` (`NFR-10`):** Các phép đo thực hiện trên loopback `127.0.0.1` (~0 ms độ trễ mạng); trên mạng LAN/WAN thực tế (ví dụ `100 Mbps`, truyền thuần `10.4 MB` mất tối thiểu `~0.83 s`), độ trễ ứng dụng `<= 90 ms` vẫn còn biên độ an toàn rất lớn dưới ngưỡng `5.0 s`.

### 4.2. Lỗi và giới hạn đã biết của bản cuối
- **Mobile/Tablet:** `UI-03` (card Assignment ở `390×844`), `UI-06` (thanh nav và tab ở `768×1024`), `UI-10` (bảng `/results` ở `390×844`) cùng phần Mobile của `UI-01`, `UI-04`, `UI-14`, tạm hoãn theo `RMK-D-04`.
- Trang Documents của Teacher tràn ngang ở `390px`; thuộc phần Mobile đang tạm hoãn.
- **`PM-11`, tương phản màu cam ở Welcome — Để mở, cần quyết định thiết kế** (`D12`: không đổi bảng màu ở nhánh này). Dưới ngưỡng WCAG AA từ trước: chữ cam `#F97316` đạt 2.80:1 trên nền trắng, 2.05:1 trên vệt nền đậm nhất (cần 3:1 với chữ lớn, 4.5:1 với số thứ tự cỡ nhỏ); nhãn cam đậm 3.26:1 và chữ trắng trên nút cam 2.80:1 (cần 4.5:1). Chữ thường màu tối đạt từ 6.90:1. Số đo: [log](../../evidence/test-logs/kt-remediation/bo-sung/tuong-phan.log).
- **Chỉ chạy một Backend cho mỗi database** (`KT-013`): trạng thái request nộp bài đang xử lý nằm trong bộ nhớ một JVM. Xem [README.md](../../README.md).
- **`FE-D-08` vẫn mở:** lời chứng thực ở Welcome là nội dung mẫu, phải thay hoặc gỡ trước khi công khai.
- Upload trên 100 MB bị ngắt kết nối thay vì nhận `413`.
- Hộp thoại “chưa lưu điểm” nay chặn cả `Sign out` / `Switch account` và `replace` (`KD-11`), nhưng vẫn không chặn được nút Back của trình duyệt.
- Mã `503 SERVICE_UNAVAILABLE` nay thu hẹp chỉ cho lỗi hạ tầng/tạm thời của DB (gồm kết nối/timeout/lock/deadlock tạm thời); lỗi lập trình SQL không tạm thời trả `500 INTERNAL_ERROR` (`KD-06`).
- Kiểm tra magic bytes nội dung tệp tải lên (`.pdf`/`%PDF-`, `.docx`/`PK\x03\x04`) chưa bật ở bản này (giữ nguyên kiểm đuôi + MIME theo `Spec.md §5.3` và đã sanitize `originalFileName` tại `KD-09`); dời sang `V003`.

### 4.3. Các tính năng nằm ngoài phạm vi bàn giao (hoặc dời `V003`)
- **Đã loại bỏ có chủ đích:** `G10` (cho phép Student upload Document & xem danh sách Members — loại bỏ theo quyết định `PB-D-03` tại [docs/part-b/spec.md](../part-b/spec.md) để bảo toàn 100% ma trận phân quyền `Spec.md §4.2` & `U-14` cùng toàn bộ test `403`).
- **Dời sang phiên bản sau (`V003` — không thuộc phạm vi MVP / `PART-B v1.0`):**
  - `G09` (đăng Note, `@tag`, đính kèm file bài đăng trên Stream và thông báo từ bài đăng/tag — cần thiết kế bảng & phân quyền riêng ở `V003`).
  - `G12` đính kèm **nhiều file** trên một Assignment (hiện hỗ trợ 1 file đề + 1 bài nộp hiện hành thay thế nguyên tử).
  - Archive toàn lớp cho mọi thành viên (hiện hỗ trợ **Hide/Unhide cá nhân `G08`** qua bảng `user_hidden_class`).
  - Xem trước `.docx` trực tiếp trong trình duyệt (hiện `.txt` & `.pdf` xem trước trực tiếp qua JWT; `.docx` hiển thị metadata trung thực + nút tải xuống).
  - Thông báo Realtime (WebSocket/SSE), Email, Push Notification, xóa thông báo, hoặc backfill thông báo trước mốc `notification_state.activated_at`.
  - Xóa tài khoản người dùng (`Spec.md §8.4`).

---

## 5. Hướng dẫn nhanh chạy Demo 8 bước & Tra cứu bằng chứng

1. **Khởi chạy hệ thống:** làm theo 3 bước trong [README.md](../../README.md) (`docker compose up -d postgres` → áp `schema.sql` 15 bảng & bật `activated_at` 1 lần → chạy Backend `mvn spring-boot:run` & Frontend `npm run dev`).
2. **Chuẩn bị dữ liệu & Demo 8 bước:** làm theo [docs/handover/demo-seed.md](demo-seed.md) và [docs/tests/e2e-demo.md](../tests/e2e-demo.md).
3. **Thư mục bằng chứng gốc:**
   - Tổng hợp Sprint 1–3, `QA-01`, `QA-02`, `REL-01`: [evidence/sprint-1.md](../../evidence/sprint-1.md), [evidence/sprint-2.md](../../evidence/sprint-2.md), [evidence/sprint-3.md](../../evidence/sprint-3.md)
   - Đợt STAB & CR chấm bài trực tiếp: [evidence/stabilization.md](../../evidence/stabilization.md), [evidence/cr-grading-direct/report.md](../../evidence/cr-grading-direct/report.md)
   - Đợt Phần B (`PB-01..06`): [evidence/part-b.md](../../evidence/part-b.md)
   - Đợt `RMK v1.0` và tham gia lại lớp: [evidence/remark-desktop.md](../../evidence/remark-desktop.md)
   - Khắc phục `KT-001..025`, `PM-01..11`: [evidence/kt-remediation.md](../../evidence/kt-remediation.md)
   - Khắc phục audit `SUP-01..23` và `KD-01..13`: [evidence/supervisor-audit-remediation.md](../../evidence/supervisor-audit-remediation.md)
   - Nhật ký kiểm chứng giao diện: [evidence/ui.md](../../evidence/ui.md)
   - Log & JSON kiểm chứng chi tiết từng đợt: `evidence/test-logs/sprint-3-lp-02/`, `sprint-3-lp-03-04/`, `part-b-pb-01..06/`, `sprint-3-qa-01/`, `sprint-3-qa-02/`, `sprint-3-rel-01/`, `sprint-3-audit-fixes/`, `remark-desktop/`, `sup-remediation/`
