# Evidence — Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

Ghi nhận bằng chứng kiểm thử thực tế cho từng lượt triển khai `RMK v1.0`. Đối chiếu bảng tiến độ tại [docs/tests/remark-desktop/results.md](../docs/tests/remark-desktop/results.md).

---

## Lượt 1 — `RMK-01` (`GATE-RMK-01-01..03`) & `RMK-02` (`GATE-RMK-02-01..02`) — 2026-12-29 11:37 (UTC+07:00)

- **Nhánh:** `feature/update-ui` (nền HEAD `7598858`, chưa commit/push/merge).
- **Phạm vi:** Thuần Frontend (`6` tệp sửa trong `frontend/src/**`; `0` sửa `backend/**`, `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`).
- **Tệp đã sửa:**
  - `frontend/src/index.css`: thêm tiện ích chuẩn `.visually-hidden` (`RMK-02.01`).
  - `frontend/src/styles/app.css`: sửa CSS cascade bằng selector `.modal.doc-preview-modal` và `.modal.doc-preview-modal.doc-preview-modal--wide` (`min(960px, 92vw)`, `max-height: 88vh`, `flex-direction: column; overflow: hidden`), bổ sung bố cục `.doc-preview-header`, `.doc-preview-close`, `.doc-preview-meta-bar`, `.doc-preview-footer`, `.global-doc-title-btn`, `.global-doc-actions`, `.grading-table` & `.grading-file-btn`/`.grading-file-name`/`.grading-submitted-meta`/`.grading-save-btn` (100% token `var(--*)`, `0` mã hex, `0` thư viện icon).
  - `frontend/src/components/DocumentPreviewModal.jsx`: thêm header với nút đóng `×` (`aria-label="Close preview"`), gom metadata thành thanh ngang 1 dòng (`filename · TYPE · size · Posted ... GMT+7`), ghim footer `Close` + `Download`, bảo toàn thoát XSS `.txt`, Blob URL + `URL.revokeObjectURL` cho `.pdf`, thông báo trung thực cho `.docx`, `Escape`, và `403` không tự đăng xuất (`RMK-01.01`).
  - `frontend/src/pages/OverviewDocumentsPage.jsx`: tích hợp `DocumentPreviewModal`, thêm nút `Preview` cạnh `Download` và cho phép click tên tài liệu mở Preview cho cả Student & Teacher qua API JWT thật (`RMK-01.02`).
  - `frontend/src/components/DocumentList.jsx`: đổi hành vi click tên tài liệu & tên file trong `/classes/:id/documents` sang mở `DocumentPreviewModal` thay vì tải trực tiếp; giữ `Download`/`Preview`/`Edit`/`Delete` trong menu `⋮` (`RMK-01.03`).
  - `frontend/src/components/class/AssignmentSubmissionsView.jsx`: thay bảng `minWidth: 1080px` bằng bảng 6 cột `.grading-table` vừa khít `<main>` trên Desktop (`1366×768` & `1920×1080`), gộp `Submitted at` gọn dưới tên file, thêm `title` tooltip + 1 dòng không gãy đuôi file, giữ nguyên 100% chấm/sửa điểm trực tiếp CR `1c5194f` (`RMK-02.02`).

### Kết quả kiểm tự động & build Frontend
- `npm run test:documents`: **15/15 PASS** (`0` fail, `0` skip).
- `npm run test:overview`: **26/26 PASS** (`0` fail, `0` skip).
- `node --test frontend/test/assignmentGrading.test.js`: **4/4 PASS** (`0` fail, `0` skip).
- `npm run test:all`: **158/158 PASS** (`0` fail, `0` skip).
- `npm run build`: **PASS** (`2.65s`, `dist/assets/index-DDwURtgF.css` `51.80 kB`, `dist/assets/index-x4hyXVY7.js` `543.95 kB`).
- `git diff --name-only HEAD -- backend/`: rỗng (`0` tệp backend bị chạm).
- `git diff --check`: exit `0`.

### Kết quả kiểm trình duyệt thật Desktop (`1366×768` & `1920×1080`)
- **Môi trường thử cô lập:** PostgreSQL 16 riêng `learnclass-rmk-pg` (`127.0.0.1:15445`, DB `learnclass_rmk_live` 15 bảng + bật `activated_at` 1 lần), Backend JAR build sạch tại `logs/rmk-01-02/backend-build/` (`127.0.0.1:18104`), Frontend production preview (`http://127.0.0.1:15200`). Host-verified qua `BROWSER_HOST_FACTS` (`visited_origins: http://127.0.0.1:15200`, `blocked_origins: none`).
- **Lỗi runtime:** `0` console error, `0` pageerror, `0` HTTP 5xx.
- **Số liệu DOM đo thực tế:**
  1. `GATE-RMK-01-01` (`UI-01`):
     - `1366×768`: `.doc-preview-modal` = **`960px × 661.75px`** (`>= 840px`), `modal_vertical_scroll_probe_delta_y = 0` (`0` cuộn kép), nút `×` (`32×32`) & footer `Close`/`Download` hiển thị trọn vẹn không cần cuộn, thanh metadata 1 dòng cao `36.83px`, PDF `<iframe src="blob:...">` hoạt động.
     - `1920×1080`: `.doc-preview-modal` = **`960px × 760px`**, `delta_y = 0`.
     - `.txt`: hiển thị nguyên văn `<script>alert(1)</script>` trong `<pre>`, `dialog_fired = false`, phím `Escape` đóng modal.
     - `.docx`: thông báo trung thực + tải về `lab01.docx` (`544 B`).
     - Modal thường (`Join Class`): giữ đúng **`500px × 201.33px`**.
  2. `GATE-RMK-01-02` (`UI-05`) & `GATE-RMK-01-03` (`UI-13` Docs):
     - `/documents` (cả Student & Teacher): đủ 4/4 dòng có nút `Preview` + `Download`, click `Preview` hoặc tên tài liệu mở modal `960px × 661.75px`, tải `lecture1.pdf` (`600 B`) thành công.
     - `/classes/1/documents`: click tên `Lecture 1 Slides PDF` mở trực tiếp modal preview (không tải thẳng xuống máy); menu `⋮` giữ đủ `Download` và `Preview`.
  3. `GATE-RMK-02-01` (`UI-04`, `UI-11`):
     - `/classes/1/documents`: cột Actions `th` rộng `48px` dùng `.visually-hidden`, `0` chữ `"Actio"` bị cắt.
     - `/documents` & `/results`: dropdown `All classes` (`180×40`), `0` nhãn `"Filter by / class"` rớt 2 dòng.
  4. `GATE-RMK-02-02` (`UI-02`):
     - `1366×768`: `.table-card` = `942.67px`, `table` = `942.67px`, `horizontal_scroll_probe_delta_x = 0`, `Save Grade` mép phải `1220.01 <= 1231.33` (hiển thị nguyên vẹn), tên file `bob_hw1_v2.pdf` 1 dòng cao `18.67px` có `title="bob_hw1_v2.pdf"`.
     - `1920×1080`: `.table-card` = `1102.67px`, `table` = `1102.67px`, `delta_x = 0`, `Save Grade` mép phải `1597.61 <= 1631.33`.
     - Chấm & sửa điểm trực tiếp không cần tải file (CR `1c5194f`): lưu `8.5` (`HTTP 200`) → `F5` giữ `8.50` → sửa trực tiếp `9.25` (`HTTP 200`) không tải lại file.

### Đối chiếu ảnh trước – sau
- `UI-01`: [Trước](../docs/remark-desktop/image/UI-01-pdf-preview-desktop-500px.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-01/after-UI-01-pdf-preview-1366.png)
- `UI-05`: [Trước](../docs/remark-desktop/image/UI-05-global-documents-no-preview.png) → [Sau — Danh sách](test-logs/remark-desktop/rmk-01/after-UI-05-global-documents-list-1366.png) · [Sau — Modal Preview](test-logs/remark-desktop/rmk-01/after-UI-05-global-documents-preview-1366.png)
- `UI-04`: [Trước](../docs/remark-desktop/image/UI-04-documents-actions-header-clip-desktop.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-02/after-UI-04-documents-actions-clean-1366.png)
- `UI-11`: [Trước](../docs/remark-desktop/image/UI-11-results-filter-label-wrap.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-02/after-UI-11-results-filter-1366.png)
- `UI-02`: [Trước](../docs/remark-desktop/image/UI-02-grading-table-overflow-desktop.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-02/after-UI-02-grading-table-1366.png) · [Sau (`1920×1080`)](test-logs/remark-desktop/rmk-02/after-UI-02-grading-table-1920.png)

### Dọn dẹp môi trường thử
- Đã tắt sạch daemon `18104` & `15200`, xóa container `learnclass-rmk-pg` (`docker rm -fv`), xóa toàn bộ `logs/rmk-01-02/`.
- Xác minh sau dọn: `docker ps -a` chỉ còn `learnclass-postgres` nguyên vẹn, cổng `15445`/`18104`/`15200` đều `CLOSED`.
- **Chưa làm:** `RMK-03..05` (`GATE-RMK-03-01..05-03`, `AC-RMK-05..11`) giữ nguyên trạng thái `Chưa chạy`.
- **Next action:** Dừng chờ chủ dự án review Lượt 1 (`RMK-01` & `RMK-02`) trước khi mở Lượt 2 (`RMK-03` & `RMK-04`).

---

## Lượt 2 — Chỉnh Review Lượt 1, `RMK-03` (`GATE-RMK-03-01..03`) & `RMK-04` (`GATE-RMK-04-01..03`) — 2026-12-29 12:27 (UTC+07:00)

- **Nhánh:** `feature/update-ui` (nền HEAD `7598858` + Lượt 1 đã chốt, chưa commit/push/merge).
- **Phạm vi:** Thuần Frontend (`0` sửa `backend/**`, `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`).
- **Tệp tạo mới / chỉnh sửa:**
  - *Review Lượt 1:* `OverviewDocumentsPage.jsx` (bọc `{doc.className}` thành `<Link to={doc.targetPath}>` bảo toàn `AC-PB-B07`), `DocumentList.jsx` + `app.css` (thay inline `onMouseEnter`/`onFocus` bằng `.doc-list-title-btn` / `.doc-list-filename-btn` CSS `:hover`/`:focus-visible`).
  - *`RMK-03`:* `frontend/src/components/Breadcrumb.jsx` (mới), `frontend/src/components/breadcrumbTrail.js` (mới), `frontend/test/breadcrumbTrail.test.js` (mới, 4 tests), `ClassDetailPage.jsx` (thay `backTo="/classes"` bằng `Breadcrumb`), `ProgressTab.jsx` & `app.css` (`.progress-kpi-grid`: 6 cột Desktop / 3 cột Tablet / 2 cột Mobile).
  - *`RMK-04`:* `WelcomeNavbar.jsx` (bỏ chữ `LearnClass` lặp cạnh `brand-logo`), `WelcomeHero.jsx` (tách tọa độ 6 floating chip tránh `<h1>`), `AssetImage.jsx` (guard `!meta.src` + reset `failed` khi đổi `slot`), `StreamTab.jsx` & `classStream.css` (3 màu badge theo token `var(--color-info-*)` / `var(--color-accent-*)` / `var(--color-success-*)`, `.stream-event-action` màu cam, bỏ gạch chân mô tả khi hover), `classNames.css` (chỉ gạch chân tiêu đề khi hover thẻ lớp), `ResultsPage.jsx` & `globalResources.css` (`.global-results-title-link` màu cam nổi bật), `RegisterPage.jsx` & `auth.css` (`.auth-input-password` `padding-right: 72px`, tách màu footer muted/cam, nén khoảng cách lỗi vừa `1366×768`), `frontend/src/utils/formatCount.js` (mới), `frontend/test/formatCount.test.js` (mới, 2 tests), `QuizzesTab.jsx` (chuẩn hóa `question`/`attempt`).

### Kết quả kiểm tự động & build Frontend
- `npm run test:progress`: **8/8 PASS**
- `npm run test:auth`: **11/11 PASS**
- `npm run test:overview`: **26/26 PASS**
- `node --test test/breadcrumbTrail.test.js test/formatCount.test.js`: **6/6 PASS** (`4` + `2`)
- `npm run test:all`: **164/164 PASS** (`0` fail, `0` skip)
- `npm run build`: **PASS** (`1.43s`, `dist/assets/index-DVshmEZF.css` `55.57 kB`, `dist/assets/index-Bs4htiqU.js` `544.76 kB`)
- `git diff --name-only HEAD -- backend/`: rỗng; `git diff --check`: exit `0`.

### Kết quả kiểm trình duyệt thật Desktop (`1366×768` & `1920×1080`)
- **Môi trường thử cô lập:** PostgreSQL 16 riêng `learnclass-rmk2-pg` (`127.0.0.1:15446`, DB `learnclass_rmk2_live` 15 bảng + bật `activated_at` 1 lần), Backend JAR build sạch tại `logs/rmk-03-04/backend-build/` (`127.0.0.1:18105`), Frontend production preview (`http://127.0.0.1:15201`). Host-verified qua `BROWSER_HOST_FACTS` (`visited_origins: http://127.0.0.1:15201`, `blocked_origins: none`).
- **Lỗi runtime:** `0` console error, `0` pageerror, `0` HTTP 5xx.
- **Số liệu DOM đo thực tế:**
  1. *Review Lượt 1 (`AC-PB-B07`):* click tên lớp `Applied Algorithms` trên `/documents` điều hướng đúng tới `/classes/1/documents?documentId=1`.
  2. `GATE-RMK-03-01..02` (`UI-09`):
     - `/classes/1/stream`: `<nav aria-label="Breadcrumb">` hiển thị `Classes / Applied Algorithms`, `back_btn_count = 0`.
     - Student `/classes/1/assignments` (Homework 1), Student `/classes/1/quizzes` (Results), Teacher `/classes/1/quizzes` (Results), Teacher `/classes/1/assignments` (View Submissions): **`back_btn_count = 1`** trên mọi màn con (**`0`** màn hình còn 2 nút `←` chồng dọc); Teacher giữ nguyên `Join Code`, `Edit Class`, `Delete Class`; bấm `Classes` trên Breadcrumb quay về `/classes`.
  3. `GATE-RMK-03-03` (`UI-12`):
     - `1366×768` tab `Quizzes`: 6 thẻ KPI cùng `y = 512.53` (`width = 144.55px`), `all_single_row = true`.
     - `1366×768` tab `Assignments`: 6 thẻ KPI cùng `y = 512.53` (`width = 144.55px`), `all_single_row = true`.
     - `1920×1080` tab `Quizzes`: 6 thẻ KPI cùng `y = 512.53` (`width = 173.77px`), `all_single_row = true`.
  4. `GATE-RMK-04-01` (`UI-07`):
     - Welcome `/` ở `1366×768` & `1920×1080`: `0` giao cắt giữa 6 floating chip (gồm `"Progress"`) và `<h1>`; `.welcome-brand` `innerText === ""` (chỉ có `img[src="/assets/brand/logo.svg"]`, `0` lặp chữ); `total_img_tags_in_dom = 23`, **`empty_src_img_count = 0`**; bấm logo cuộn `h1.y` từ `-308` về `192` (`G01`); bấm `Get started` → `/register` (`G03`).
  5. `GATE-RMK-04-02` (`UI-13`):
     - `/classes/1/stream`: 3 màu badge tách biệt (`Document` xanh dương, `Quiz` cam, `Assignment` xanh lá), `View` màu cam (`4` mục), hover không gạch chân mô tả.
     - `/results`: tiêu đề `.global-results-title-link` màu cam nổi bật, click `Practice Quiz 1` điều hướng đúng `/classes/1/progress?type=quiz&id=1` (`AUD-04`).
  6. `GATE-RMK-04-03` (`UI-14`):
     - `/register`: `#reg-password` & `#reg-confirmPassword` mang class `.auth-input-password` (`padding-right: 72px`, hết đè nút `Show`); footer tách `<span>Already have an account? </span>` (muted) + `<a href="/login">Sign In</a>` (cam); submit trống hiển thị 3 lỗi vừa gọn trong `1366×768` (`formHeight = 507.63px`).
     - `/classes/1/quizzes`: hiển thị đúng `"1 question"` & `"1 attempt"` cho `Practice Quiz 1`, `"2 questions"` & `"0 attempts"` cho `Midterm Quiz 2`.

### Đối chiếu ảnh trước – sau (Lượt 2)
- `UI-09`: [Trước](../docs/remark-desktop/image/UI-09-double-back-arrows-and-fold.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-03/after-UI-09-assignment-breadcrumb-1366.png)
- `UI-12`: [Trước](../docs/remark-desktop/image/UI-12-progress-kpi-5plus1-orphan.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-03/after-UI-12-progress-kpi-1366.png) · [Sau (`1920×1080`)](test-logs/remark-desktop/rmk-03/after-UI-12-progress-kpi-1920.png)
- `UI-07`: [Trước](../docs/remark-desktop/image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-04/after-UI-07-welcome-hero-1366.png) · [Sau (`1920×1080`)](test-logs/remark-desktop/rmk-04/after-UI-07-welcome-hero-1920.png)
- `UI-13`: [Trước](../docs/remark-desktop/image/UI-13-stream-same-badge-colors.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-04/after-UI-13-stream-badges-1366.png)
- `UI-14` (Register): [Trước](../docs/remark-desktop/image/UI-14-register-form-validation-and-password-clip.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-04/after-UI-14-register-1366.png)
- `UI-14` (Quizzes): [Trước](../docs/remark-desktop/image/UI-14-quizzes-pluralization-1-questions.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-04/after-UI-14-quizzes-pluralization-1366.png)

### Dọn dẹp môi trường thử
- Đã tắt sạch daemon `18105` & `15201`, xóa container `learnclass-rmk2-pg` (`docker rm -fv`), xóa toàn bộ `logs/rmk-03-04/`.
- Xác minh sau dọn: `docker ps -a` chỉ còn `learnclass-postgres` nguyên vẹn, cổng `15446`/`18105`/`15201` đều `CLOSED`.
- **Chưa làm:** `RMK-05` (`FUNC-01` Backend & Hồi quy Desktop toàn cục, `GATE-RMK-05-01..03`, `AC-RMK-10..11`) giữ nguyên trạng thái `Chưa chạy`.
- **Next action:** Dừng chờ Supervisor review chặt Lượt 2 (`RMK-03` & `RMK-04`) trước khi mở Lượt 3 (`RMK-05`).

---

## Lượt 3 (Cuối đợt `RMK v1.0`) — Chỉnh token Lượt 2 & `RMK-05` (`GATE-RMK-05-01..03`, `AC-RMK-10..11`) — 2026-12-29 12:50 (UTC+07:00)

- **Nhánh:** `feature/update-ui` (nền HEAD `7598858` + Lượt 1 & Lượt 2 đã chốt, chưa commit/push/merge).
- **Tệp đã sửa:**
  - *Review Lượt 2:* `frontend/src/styles/app.css` (`.doc-preview-close:focus-visible`: `var(--color-primary)` → `var(--color-accent)`; xác minh `0` còn `--color-primary` toàn `frontend/src/`).
  - *`RMK-05.01` (`FUNC-01`):* `backend/src/main/java/com/learnclass/classes/ClassService.java` — bổ sung `userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId());` ngay sau `checkNoActivity(...)` và `memberRepository.delete(membership); memberRepository.flush();` trong cả `leaveClass()` và `removeMember()` (cùng `@Transactional`, giữ nguyên 100% lock order `classes → class_member`).
  - *`RMK-05.02`:* `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java` — thêm 3 integration test (`func01_studentHidesClass_leaves_andRejoins_isVisibleImmediatelyAndNoStaleHiddenRow`, `func01_studentHidesClass_removedByTeacher_andRejoins_isVisibleImmediatelyAndNoStaleHiddenRow`, `func01_leaveOrRemove409Rollback_preservesHiddenRow_andIsolatesOtherUsersHiddenState`).
- **Bất biến giữ nguyên 100%:** `0` sửa `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`.

### Kết quả kiểm tự động Backend & Frontend
- **Targeted Backend (`ClassVisibilityIntegrationTest` + `ClassLeaveRemoveIntegrationTest`):** **16/16 PASS** (`0` fail, `0` error, `0` skip).
- **Full clean Backend (`mvn -B -o clean verify`, JDK 17, DB UTF-8 15 bảng cô lập `learnclass_rmk05_suite`):** **381/381 PASS** (`0` fail, `0` error, `0` skip, `ddl-auto=validate` 15 JPA repo, `HHH90003004=0`, `Nothing to compile=0`).
- **Frontend (`npm run test:all` & `npm run build`):** **164/164 PASS** (`0` fail, `0` skip), `npm run build` **PASS** (`dist/assets/index-C3QFXsmA.css` `55.57 kB`, `dist/assets/index-hKaieB4Q.js` `544.76 kB`).
- **`git diff --check`:** exit `0`; **Secret scan:** `0` secret/JWT rò rỉ.

### Kết quả kiểm trình duyệt thật Desktop (`1366×768` & `1920×1080`)
- **Môi trường thử cô lập:** PostgreSQL 16 `learnclass-rmk05-pg` (`127.0.0.1:15447`, DB `learnclass_rmk05_live` 15 bảng + bật `activated_at` 1 lần), Backend JAR mới xây từ `RMK-05` (`127.0.0.1:18106`), Frontend production preview (`http://127.0.0.1:15202`). Host-verified qua `BROWSER_HOST_FACTS` (`visited_origins: http://127.0.0.1:15202`, `blocked_origins: none`).
- **Lỗi runtime:** `0` console error, `0` pageerror, `0` HTTP 5xx.
- **Kịch bản `FUNC-01` trên UI (`student_rmk05`):**
  1. Ban đầu: `Active classes 2` (`Software Engineering`, `Applied Algorithms`), `Hidden classes 0`.
  2. Bấm `Hide` trên `Software Engineering` → `Active classes 1`, `Hidden classes 1`.
  3. Mở từ `Hidden classes` → bấm `Leave Class` → xác nhận `Leave` → về `/classes`.
  4. Bấm `Join Class`, nhập mã lớp `6MKEZK` → hiện toast **`"Joined class successfully."`**, **`Active classes 2`** (`Software Engineering` & `Applied Algorithms` hiện ngay lập tức), **`Hidden classes 0`**.
- **Smoke-test Desktop (`1366×768` & `1920×1080`):** `/classes/2/stream` (`Breadcrumb: Classes / Software Engineering`, `back_btn_count = 0`), `/documents` (`200`), `/results` (`200`), `/` Welcome `1366` & `1920` (`200`), `/register` (`200`) — `0` console/page/5xx error.

### Đối chiếu ảnh trước – sau (`RMK-05`)
- `FUNC-01`: [Trước](../docs/remark-desktop/image/FUNC-01-rejoin-hidden-class-stays-hidden.png) → [Sau (`1366×768`)](test-logs/remark-desktop/rmk-05/after-FUNC-01-rejoin-visible-1366.png)

### Dọn dẹp môi trường thử
- Đã tắt sạch daemon `18106` & `15202`, xóa container `learnclass-rmk05-pg` (`docker rm -fv`), xóa toàn bộ `logs/rmk-05/`.
- Xác minh sau dọn: `docker ps -a` chỉ còn `learnclass-postgres` nguyên vẹn, cổng `15447`/`18106`/`15202` đều `CLOSED`.
- **Tổng kết đợt `RMK v1.0`:** **14/14 GATE Đạt**, **11/11 AC Đạt**.
- **Next action:** Dừng chờ Supervisor review chốt cuối toàn đợt `RMK v1.0` trước khi commit/push/merge.

---

## Cải tiến UX nhỏ (Phương án 1 — Join lại mã lớp đã tham gia) — 2026-12-29 15:53 (UTC+07:00)

- **Nhánh:** `main` (nền HEAD `f812fd9`, chưa commit/push/merge; thuần Frontend — `0` sửa `backend/**`, `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`).
- **Tệp đã sửa:**
  - `frontend/src/services/classVisibility.js`: thêm hàm thuần `resolveJoinClassOutcome(existingClasses, joinedClass)` trả `{ alreadyJoined, wasHidden, navigateTo }`.
  - `frontend/src/constants/strings.js`: bổ sung `STRINGS.classes.alreadyJoined` và `STRINGS.classes.alreadyJoinedHidden`.
  - `frontend/src/pages/ClassListPage.jsx`: dùng `useNavigate()` + `resolveJoinClassOutcome(classes, joined)` trong `handleJoinSubmit` để điều hướng thẳng `/classes/${joined.id}/stream` và hiện toast tiếng Anh tương ứng khi lớp đã tham gia (không gọi `unhideClass` khi lớp đang ẩn).
  - `frontend/test/classVisibility.test.js`: thêm unit test phủ đủ 4 nhánh của `resolveJoinClassOutcome`.
- **Kiểm chứng:**
  - `npm run test:classes`: **8/8 PASS**; `npm run test:all`: **165/165 PASS** (`0` fail, `0` skip); `npm run build`: **PASS** (`index-CdMjwgWe.js`).
  - Trình duyệt thật trên cụm thử cô lập (`learnclass-joinux-pg:15448` / backend `18107` / preview `15203`, Desktop `1366×768`, Student `student_joinux`, host-verified `BROWSER_HOST_FACTS`, `0` console/page/5xx error):
    1. Join lớp mới (`OFDFYX`): giữ nguyên `/classes`, toast `"Joined class successfully."`, `Active classes 2` / `Hidden classes 0`.
    2. Join lại lớp đang Active (`YHFE8M`): đóng modal, toast `"You are already enrolled in this class."`, điều hướng thẳng `/classes/1/stream`, quay về `/classes` vẫn `Active classes 2`.
    3. Ẩn lớp (`Hidden classes 1`) → nhập lại mã lớp (`OFDFYX`): đóng modal, toast `"You are already enrolled in this class (hidden)."`, điều hướng thẳng `/classes/2/stream`, **`0` lời gọi `DELETE /classes/2/hide`**, quay về `/classes` lớp vẫn nằm ở `Hidden classes 1`.
    4. Hồi quy `FUNC-01`: `Leave Class` lớp đang ẩn → nhập mã `OFDFYX` join lại → tính là join mới, ở `/classes`, toast `"Joined class successfully."`, `Active classes 2` / `Hidden classes 0`.
- **Dọn dẹp:** Đã tắt daemon `18107` & `15203`, xóa `learnclass-joinux-pg` và `logs/join-ux/`; `docker ps -a` chỉ còn `learnclass-postgres`, cổng `15448`/`18107`/`15203` đều `CLOSED`, `git diff --check` exit `0`.
- **Next action:** Dừng chờ review trước khi commit/push/merge.
