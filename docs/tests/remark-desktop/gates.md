# Chi tiết 14 GATE bắt buộc — Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

[Mục lục test RMK](README.md) · [Spec RMK v1.0](../../remark-desktop/spec.md) · [Plan RMK v1.0](../../../plans/remark-desktop/README.md) · [Kết quả hiện hành](results.md)

---

<a id="rmk-01"></a>
## Task RMK-01 — Preview Tài Liệu & `/documents` (3 GATE)

### GATE-RMK-01-01 — Modal Preview PDF/TXT rộng không cuộn kép & có nút `×` (`UI-01`)
- **Đối chứng:** `AC-RMK-01`; ảnh lỗi gốc [UI-01-pdf-preview-desktop-500px.png](../../remark-desktop/image/UI-01-pdf-preview-desktop-500px.png).
- **Code test bắt buộc:** `npm run test:documents`.
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Mở Preview cho `.pdf`, `.txt` (gồm thẻ `<script>alert(1)</script>`) và `.docx` tại `/classes/:id/documents`; đo `getBoundingClientRect()`, `scrollHeight`, `clientHeight` của `.modal.doc-preview-modal`; kiểm đóng bằng nút `×`, nút `Close` và phím `Escape`; kiểm modal khác (`Create Class` / `ConfirmModal`) không bị phình kích thước.
- **Mong đợi để Đạt:** Modal PDF/TXT đạt chiều rộng `>= 840px` trên `1366×768`, `scrollHeight <= clientHeight + 2` (`0` cuộn kép), metadata nằm gọn 1 dòng, nút `×` + `Close` + `Download` thấy ngay không phải cuộn; `.txt` escape an toàn XSS; `.pdf` thu hồi `Blob URL`; `.docx` hiện thông báo trung thực; các modal khác giữ `max-width: 500px`; `0` console/pageerror.

### GATE-RMK-01-02 — Bổ sung Preview trên `/documents` toàn cục (`UI-05`)
- **Đối chứng:** `AC-RMK-02` (phần `/documents`); ảnh lỗi gốc [UI-05-global-documents-no-preview.png](../../remark-desktop/image/UI-05-global-documents-no-preview.png).
- **Code test bắt buộc:** `npm run test:overview`.
- **Cách kiểm trình duyệt thật (`1366×768`):** Đăng nhập cả Student & Teacher, mở `/documents`, bấm nút **Preview** (và bấm tên file) trên `.pdf`, `.txt`, `.docx`; kiểm nút **Download** trong bảng và trong modal đều tải file đúng bytes; kiểm lọc theo lớp vẫn hoạt động bình thường.
- **Mong đợi để Đạt:** Cả Student & Teacher xem trước được tài liệu ngay tại `/documents`, không lộ tài liệu ngoài quyền, `0` console/pageerror.

### GATE-RMK-01-03 — Click tên file trong lớp mở Preview & Hồi quy `RMK-01` (`UI-13` Docs)
- **Đối chứng:** `AC-RMK-02` (phần `/classes/:id/documents`).
- **Code test bắt buộc:** `npm run test:all` + `npm run build`.
- **Cách kiểm trình duyệt thật (`1366×768`):** Tại `/classes/:id/documents`, bấm vào tên file `.pdf` / `.txt` / `.docx` → mở `DocumentPreviewModal` (không tải file thẳng xuống trình duyệt); bấm `Download` trong menu 3 chấm `⋮` và trong modal → tải đúng file; kiểm Teacher vẫn mở được `Edit` / `Delete` trong menu 3 chấm; chụp ảnh sau sửa lưu `evidence/test-logs/remark-desktop/rmk-01/`.
- **Mong đợi để Đạt:** Click tên file mở Preview, Download/Edit/Delete giữ nguyên 100%, `npm run test:all` & `npm run build` PASS.

---

<a id="rmk-02"></a>
## Task RMK-02 — Tiện Ích `.visually-hidden` & Bảng Chấm Bài Desktop (2 GATE)

### GATE-RMK-02-01 — Khai báo `.visually-hidden` & dứt điểm lỗi `"Actio"` / `"Filter by / class"` (`UI-04`, `UI-11`)
- **Đối chứng:** `AC-RMK-03`; ảnh lỗi gốc [UI-04-documents-actions-header-clip-desktop.png](../../remark-desktop/image/UI-04-documents-actions-header-clip-desktop.png), [UI-11-results-filter-label-wrap.png](../../remark-desktop/image/UI-11-results-filter-label-wrap.png).
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Mở `/classes/:id/documents`, `/documents`, `/results`, `/quizzes`, `/assignments`; đo computed style của `.visually-hidden` và kiểm DOM/trực quan tiêu đề cột cuối của `DocumentList` + vùng bộ lọc lớp trên cả 4 trang toàn cục.
- **Mong đợi để Đạt:** Không còn chữ `"Actio"` bị cắt trên bảng Documents; không còn nhãn `"Filter by / class"` rớt 2 dòng xấu trên `/documents` & `/results`; screen-reader text/aria-label giữ nguyên; `0` console/pageerror.

### GATE-RMK-02-02 — Bảng chấm bài trực tiếp vừa khít Desktop `1366×768` (`UI-02`)
- **Đối chứng:** `AC-RMK-04`; hồi quy CR chấm bài trực tiếp `1c5194f`; ảnh lỗi gốc [UI-02-grading-table-overflow-desktop.png](../../remark-desktop/image/UI-02-grading-table-overflow-desktop.png).
- **Code test bắt buộc:** `node --test frontend/test/assignmentGrading.test.js` + `npm run test:all` + `npm run build`.
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Đăng nhập Teacher, mở **View Submissions** của Assignment đã qua hạn có bài nộp; đo `tableCard.scrollWidth <= tableCard.clientWidth` và bounding box nút `Save Grade` (`right <= tableCard.right`); kiểm tên file `bob_hw1_v2.pdf` không bị ngắt rời giữa đuôi `.pdf`; thử sửa điểm & lưu trực tiếp không cần tải file (`200 OK`, bền qua `F5`); chụp ảnh sau sửa lưu `evidence/test-logs/remark-desktop/rmk-02/`.
- **Mong đợi để Đạt:** `0` cuộn ngang trên `1366×768` & `1920×1080`, nút `Save Grade` nằm trọn trong màn hình, tên file không cắt giữa phần mở rộng, chấm bài trực tiếp PASS 100%.

---

<a id="rmk-03"></a>
## Task RMK-03 — Điều Hướng Breadcrumb & Lưới KPI Progress (3 GATE)

### GATE-RMK-03-01 — Component `Breadcrumb` & Unit Test (`UI-09`)
- **Đối chứng:** `AC-RMK-05` (`RMK-D-03`).
- **Code test bắt buộc:** `frontend/test/breadcrumbTrail.test.js` (dựng trail cho màn lớp + các tab + màn con Quizzes/Assignments/Submissions/Results; xử lý tiêu đề dài / null an toàn) + đăng ký trong `npm run test:all`.
- **Mong đợi để Đạt:** Unit test PASS 100%, không dùng icon library ngoài, có đủ ngữ nghĩa `<nav aria-label="Breadcrumb">`, `<ol>/<li>`, `aria-current="page"`.

### GATE-RMK-03-02 — Loại bỏ hoàn toàn 2 nút `←` chồng dọc bằng Breadcrumb (`UI-09`)
- **Đối chứng:** `AC-RMK-05`; ảnh lỗi gốc [UI-09-double-back-arrows-and-fold.png](../../remark-desktop/image/UI-09-double-back-arrows-and-fold.png).
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Kiểm lần lượt Student & Teacher trên: `/classes/:id/stream`, `/classes/:id/quizzes` (làm bài, kết quả, tạo/sửa quiz), `/classes/:id/assignments` (chi tiết nộp bài, View Submissions, tạo/sửa assignment); đếm nút quay lại hình tròn `←` hiển thị đồng thời; bấm từng mắt xích Breadcrumb bằng chuột & bàn phím; kiểm deep-link từ `/notifications` và `/results` (`?type=&id=`).
- **Mong đợi để Đạt:** **`0`** màn hình còn 2 nút `←` xếp chồng dọc; Breadcrumb điều hướng đúng cấp, không phá `Edit Class`/`Delete Class`/`Leave Class`/`Join Code` hay deep-link; `0` console/pageerror.

### GATE-RMK-03-03 — Lưới 6 thẻ KPI Progress cân đối (`UI-12`) + Hồi quy `RMK-03`
- **Đối chứng:** `AC-RMK-06`; hồi quy `LP-02..04`; ảnh lỗi gốc [UI-12-progress-kpi-5plus1-orphan.png](../../remark-desktop/image/UI-12-progress-kpi-5plus1-orphan.png).
- **Code test bắt buộc:** `npm run test:progress` + `npm run test:all` + `npm run build`.
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Đăng nhập Teacher, mở `/classes/:id/progress` trên cả 2 tab con `Quizzes` và `Assignments`; đo tọa độ `top` của 6 thẻ KPI (`TO COMPLETE`, `COMPLETED`, `NOT COMPLETED`, `AVERAGE`, `HIGHEST`, `LOWEST`); chụp ảnh sau sửa lưu `evidence/test-logs/remark-desktop/rmk-03/`.
- **Mong đợi để Đạt:** Các thẻ KPI phân bổ thành **1 hàng 6 thẻ** hoặc **2 hàng × 3 thẻ** (tuyệt đối không có hàng chứa đúng 1 thẻ lẻ); giá trị `stats` khớp server 100%; `npm run test:all` & `npm run build` PASS.

---

<a id="rmk-04"></a>
## Task RMK-04 — Trau Chuốt Welcome, Stream/Cards/Results, Register & Pluralization (3 GATE)

### GATE-RMK-04-01 — Trang Welcome sạch chồng pill, bỏ lặp logo & `0` `<img>` rỗng (`UI-07`)
- **Đối chứng:** `AC-RMK-07`; hồi quy `PB-02` (`G01`/`G03`); ảnh lỗi gốc [UI-07-welcome-hero-pill-overlap-and-dup-logo.png](../../remark-desktop/image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png).
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Mở `/`; đo DOM intersection giữa tất cả floating chips (đặc biệt `"Progress"`) và `<h1>`; kiểm navbar góc trên trái không lặp text `"LearnClass"` cạnh ảnh logo; chạy JS kiểm toàn bộ `document.querySelectorAll('img')` xác nhận **`0`** thẻ có `src === ''` hoặc `naturalWidth === 0`; bấm logo kiểm cuộn về đầu trang & bấm `Get started` → `/register`.
- **Mong đợi để Đạt:** `0` giao cắt với `<h1>`, `0` lặp tên thương hiệu, `0` ảnh rỗng, hành vi `G01`/`G03` giữ nguyên 100%.

### GATE-RMK-04-02 — Affordance & Phân màu badge trên Stream, Classes & Results (`UI-13`)
- **Đối chứng:** `AC-RMK-08`; hồi quy `STAB-05` & `PB-04`; ảnh lỗi gốc [UI-13-stream-same-badge-colors.png](../../remark-desktop/image/UI-13-stream-same-badge-colors.png).
- **Cách kiểm trình duyệt thật (`1366×768`):**
  - `/classes/:id/stream`: kiểm computed background/color của 3 badge `Document`, `Quiz`, `Assignment` khác nhau rõ rệt; kiểm style link của `View`; hover dòng Stream không gạch chân mô tả/ngày giờ.
  - `/classes`: hover thẻ lớp không gạch chân mô tả/ngày tạo; tên lớp dài 150 ký tự vẫn không tràn.
  - `/results`: tiêu đề bài thi/bài tập bấm được có màu/hover kiểu link rõ ràng; bấm vào điều hướng đúng đích.
- **Mong đợi để Đạt:** Dễ quét màu badge, dễ nhận biết mọi liên kết bấm được, không vỡ bố cục cũ.

### GATE-RMK-04-03 — Form Register sắc nét & Số ít/Số nhiều Quizzes (`UI-14`) + Hồi quy `RMK-04`
- **Đối chứng:** `AC-RMK-09`; hồi quy `STAB-02` & `PB-02` (`G05`); ảnh lỗi gốc [UI-14-register-form-validation-and-password-clip.png](../../remark-desktop/image/UI-14-register-form-validation-and-password-clip.png), [UI-14-quizzes-pluralization-1-questions.png](../../remark-desktop/image/UI-14-quizzes-pluralization-1-questions.png).
- **Code test bắt buộc:** Unit test hàm số ít/số nhiều (`0/1/2` cho `question`/`attempt`) + `npm run test:auth` + `npm run test:all` + `npm run build`.
- **Cách kiểm trình duyệt thật (`1366×768`):** Mở `/register`, kiểm placeholder ô Password/Confirm Password không đè vào nút `Show`/`Hide`, dòng cuối tách màu nhất quán với `/login`, bấm submit trống kiểm độ gọn form & hồi quy đăng ký/đăng nhập; mở `/classes/:id/quizzes` có bài 1 câu hỏi / 1 lượt làm kiểm hiển thị `"1 question"` và `"1 attempt"`; chụp ảnh sau sửa lưu `evidence/test-logs/remark-desktop/rmk-04/`.
- **Mong đợi để Đạt:** Sạch lỗi hiển thị trên `/register` & `/quizzes`, toàn bộ unit test + `npm run test:all` + `npm run build` PASS.

---

<a id="rmk-05"></a>
## Task RMK-05 — Sửa `FUNC-01` Backend & Hồi Quy Desktop Toàn Cục (3 GATE)

### GATE-RMK-05-01 — Sửa `ClassService.leaveClass()` & `removeMember()` dọn `user_hidden_class` (`FUNC-01`)
- **Đối chứng:** `AC-RMK-10`.
- **Cách kiểm:** Kiểm diff `ClassService.java` xác nhận xóa `(studentId, classId)` trong `user_hidden_class` nằm sau `checkNoActivity(...)` và `memberRepository.delete(...)` trong cùng `@Transactional`, giữ nguyên thứ tự khóa `classes → class_member`, không sửa `schema.sql`/`V001`/`V002`/`pom.xml`.
- **Mong đợi để Đạt:** Diff gọn đúng phạm vi, không phát sinh truy vấn hay khóa ngoài chuẩn `STAB-10.03`.

### GATE-RMK-05-02 — Integration Test `FUNC-01` & Full Backend `mvn -B -o clean verify`
- **Đối chứng:** `AC-RMK-10`, `AC-RMK-11`.
- **Code test bắt buộc:** Mở rộng `ClassVisibilityIntegrationTest.java` đủ 3 kịch bản (`hidden + leave + rejoin -> visible`, `hidden + removeMember + rejoin -> visible`, `hidden + leave/remove 409 rollback -> hidden preserved & other users untouched`) → chạy targeted test → chạy full `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập.
- **Mong đợi để Đạt:** Targeted test PASS 100%; full suite đạt `>= 380` tests (`0` fail/error/skip), Hibernate `ddl-auto=validate` 15 bảng Đạt, `HHH90003004=0`.

### GATE-RMK-05-03 — Live Browser E2E Desktop & Đối Chiếu Toàn Bộ Ảnh Sau Sửa (`AC-RMK-11`)
- **Đối chứng:** Toàn bộ `AC-RMK-01..11` và ảnh gốc trong `docs/remark-desktop/image/`.
- **Code test bắt buộc:** `npm run test:all` + `npm run build`.
- **Cách kiểm trình duyệt thật (`1366×768` & `1920×1080`):** Trên bản build Backend JAR + Frontend mới (DB 15 bảng cô lập):
  1. Tái hiện trực tiếp kịch bản `FUNC-01` trên UI: Student ẩn lớp → vào lớp rời lớp → dùng mã tham gia lại → xác nhận lớp hiện ngay ở `Active classes` (không còn kẹt ở `Hidden classes`, chụp ảnh đối chiếu [FUNC-01-rejoin-hidden-class-stays-hidden.png](../../remark-desktop/image/FUNC-01-rejoin-hidden-class-stays-hidden.png)).
  2. Đi qua 1 lượt các màn hình đã sửa (`UI-01`, `UI-02`, `UI-04`, `UI-05`, `UI-07`, `UI-09`, `UI-11`, `UI-12`, `UI-13`, `UI-14`) trên `1366×768` & `1920×1080`.
  3. Kiểm `0` JS console error, `0` pageerror, `0` HTTP 5xx, dọn sạch container/DB/process thử.
- **Mong đợi để Đạt:** 11/11 AC Đạt, 14/14 GATE Đạt, đủ ảnh đối chiếu sau sửa trong `evidence/test-logs/remark-desktop/`, `git diff --check` exit `0`, sạch tài nguyên thử.
