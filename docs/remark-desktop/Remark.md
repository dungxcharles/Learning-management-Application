# LearnClass — Báo cáo Live Test Toàn Diện & Đánh Giá UI/UX (`Remark.md`)

- **Ngày kiểm thử:** `28–29/12/2026`
- **Phiên bản mã nguồn:** Nhánh `main`, commit `283431f` (sau merge MR !4 `feat/remaining`)
- **Môi trường kiểm thử:** Cụm độc lập hoàn toàn (PostgreSQL 16 — 15 bảng từ `schema.sql` + bật `notification_state.activated_at`, Backend Spring Boot `18110`, Frontend Vite `5175`; không tác động DB/server cá nhân của người dùng).
- **Trọng tâm hoàn thiện (đã chốt với chủ dự án):**
  - **Ưu tiên hoàn thiện Web trên Desktop (`1366×768` trở lên)** — UI/UX là tiêu chí hàng đầu.
  - **UI-08 (`Join Class` modal):** Đã có sẵn nút `Cancel` → **không cần xử lý** (bỏ khỏi phạm vi sửa).
  - **UI-09 (nút quay lại lặp):** Chốt phương án **sử dụng Breadcrumb**.
  - **Các hạng mục Mobile / Tablet (`UI-03`, `UI-06`, `UI-10`, phần Mobile của `UI-01`/`UI-04`/`UI-14`):** **Tạm hoãn** (để lại ở Mục C để tham khảo sau, chưa xử lý trong đợt này).
- **Tổng quan sức khỏe hệ thống:**
  - **Lỗi Console / Network bất thường:** `0` lỗi JS console, `0` HTTP 5xx, `0` lỗi API không chủ đích trong suốt lượt test.
  - **Chức năng cốt lõi & Bảo mật:** Vận hành tốt (`34/35` kịch bản API Đạt; còn **1 lỗi biên nghiệp vụ** `FUNC-01` ở tính năng Ẩn lớp + Rời lớp + Vào lại).
  - **Phạm vi cần xử lý ngay (Desktop Web + Backend):** **10 mục UI/UX Desktop** (4 Cao, 4 Trung bình, 2 Thấp) + **1 lỗi Backend (`FUNC-01`)**.

---

## A. Các vấn đề UI/UX trên Desktop Web (Cần xử lý)

### Mức CAO — Ưu tiên xử lý trước khi demo / bàn giao

#### UI-01. Khung Preview tài liệu (PDF/TXT) bị ép nhỏ xuống `500px`, cuộn kép & vỡ thanh công cụ PDF
- **Ảnh chụp minh chứng (`image/`):** [UI-01-pdf-preview-desktop-500px.png](image/UI-01-pdf-preview-desktop-500px.png)
- **Màn hình / Vai trò:** `/classes/:id/documents` → `Preview` (Student & Teacher; Desktop `1366×768`).
- **Hiện trạng & số đo thực tế:**
  - Dù modal đã gắn class `.modal.doc-preview-modal.doc-preview-modal--wide`, chiều rộng thực tế trên Desktop bị khóa cứng ở **`500px`** (thay vì `780px` như dự kiến).
  - Khung PDF `<iframe>` bị bóp còn **`434 × 440px`**, làm thanh công cụ PDF bị cắt gọn thành các nút `...`, xuất hiện **2 thanh cuộn lồng nhau** (thanh cuộn ngoài của `.modal` + thanh cuộn trong của PDF viewer).
  - Khối metadata (`File / Type / Size / Posted (GMT+7)`) dạng bảng 2 cột chiếm tới **`135px`** chiều cao trên Desktop, đẩy nội dung xem trước xuống chật chội.
  - Thiếu nút đóng `×` ở góc trên bên phải modal (chỉ có nút `Close` ở đáy modal).
- **Nguyên nhân gốc:**
  1. **Lỗi thứ tự CSS Cascade:** `frontend/src/index.css:2` dùng `@import './styles/app.css';` ở đầu file, nên toàn bộ rule trong `index.css` được áp **sau** `app.css`. Rule `.modal { max-width: 500px; }` (`frontend/src/index.css:302–306`) cùng độ ưu tiên `(0, 1, 0)` đã **đè chết** cả `.doc-preview-modal { max-width: 560px; }` (`app.css:852`) lẫn `.doc-preview-modal--wide { max-width: 780px; }` (`app.css:857`).
  2. Cấu trúc layout của `frontend/src/components/DocumentPreviewModal.jsx` dùng chiều cao `iframe` cố định `height: 440px` (`app.css:930`) đặt trong `.modal { overflow-y: auto }` thay vì flex column khóa header/footer và cho vùng xem trước co giãn theo viewport.
- **Đề xuất sửa:**
  - Tăng độ ưu tiên selector thành `.modal.doc-preview-modal` (`max-width: 600px`) và `.modal.doc-preview-modal--wide` (`max-width: min(960px, 92vw); width: 92vw; height: 88vh; display: flex; flex-direction: column; overflow: hidden;`).
  - Thêm nút `×` ở góc phải tiêu đề modal; gom metadata thành **1 dòng ngang gọn nhẹ** (ví dụ: `lecture1.pdf · PDF · 1.2 MB · Posted 20/12/2026 23:14 GMT+7`) với phần `Description` (nếu có) gọn gàng, để vùng preview PDF/TXT chiếm `flex: 1; min-height: 0` (~75% chiều cao modal) và thanh nút `Close` + `Download` luôn ghim cố định ở đáy modal (hết cuộn kép).

---

#### UI-02. Bảng chấm bài trực tiếp của Teacher tràn ngang, cắt mất nút `Save Grade` trên Desktop
- **Ảnh chụp minh chứng (`image/`):** [UI-02-grading-table-overflow-desktop.png](image/UI-02-grading-table-overflow-desktop.png)
- **Màn hình / Vai trò:** `/classes/:id/assignments` → `View Submissions` (Teacher; Desktop `1366×768`).
- **Hiện trạng & số đo thực tế:**
  - Bảng chấm bài có chiều rộng **`1080px`** trong khi vùng nội dung `<main>` rộng **`1040px`** → xuất hiện thanh cuộn ngang và **cắt đôi / đẩy cột nút `Save Grade` ra ngoài tầm nhìn bên phải** ngay trên màn hình laptop phổ thông `1366×768`.
  - Tên file bài nộp bị ngắt dòng giữa phần đuôi file (`bob_hw1_v2.p` / `df`).
  - *(Ghi nhận điểm tốt: ô nhập điểm `Score` và `Feedback` đã sửa trực tiếp ngay được mà không bắt tải file — CR chấm bài trực tiếp hoạt động đúng logic).*
- **Nguyên nhân gốc:** `frontend/src/components/class/AssignmentSubmissionsView.jsx:124` ép cứng `minWidth: '1080px'` và tổng chiều rộng cố định các cột vượt quá vùng nội dung ở `1366px`.
- **Đề xuất sửa:** Giảm/bỏ `minWidth: 1080px` với bố cục cột linh hoạt (hoặc gộp thời gian nộp `Submitted at` xuống dòng phụ dưới tên file), tránh ngắt giữa phần đuôi file, đảm bảo nút **`Save Grade` luôn nằm trọn trong màn hình Desktop `1366px` không cần cuộn ngang**.

---

#### UI-04. Cột `Actions` ở bảng Documents bị cắt chữ thành `"Actio"` trên Desktop
- **Ảnh chụp minh chứng (`image/`):** [UI-04-documents-actions-header-clip-desktop.png](image/UI-04-documents-actions-header-clip-desktop.png)
- **Màn hình / Vai trò:** `/classes/:id/documents` (Student & Teacher; Desktop `1366×768`).
- **Hiện trạng:** Tiêu đề cột cuối cùng bị cắt cụt thành **`Actio`**.
- **Nguyên nhân gốc:** `frontend/src/components/DocumentList.jsx:74–75` đặt `<th style={{ width: '48px' }}><span className="visually-hidden">Actions</span></th>`, nhưng **class `.visually-hidden` hoàn toàn chưa được khai báo trong CSS** (`index.css` lẫn `app.css` đều không có), nên chữ `Actions` hiển thị trực tiếp vào ô rộng `48px` và bị xén mất 2 ký tự cuối.
- **Đề xuất sửa:** Khai báo chuẩn `.visually-hidden` (`position: absolute; width: 1px; height: 1px; padding: 0; margin: -1px; overflow: hidden; clip: rect(0,0,0,0); white-space: nowrap; border: 0;`) trong `frontend/src/index.css` — xử lý dứt điểm **cùng lúc cả UI-04 và UI-11**.

---

#### UI-05. Trang tổng hợp `/documents` thiếu hoàn toàn nút `Preview`
- **Ảnh chụp minh chứng (`image/`):** [UI-05-global-documents-no-preview.png](image/UI-05-global-documents-no-preview.png)
- **Màn hình / Vai trò:** `/documents` (Student & Teacher; Desktop).
- **Hiện trạng:** Trong khi tab Documents bên trong lớp (`/classes/:id/documents`) cho phép xem trước PDF/TXT bằng `DocumentPreviewModal`, trang toàn cục `/documents` chỉ có duy nhất nút **`Download`** ở cột Actions (`frontend/src/pages/OverviewDocumentsPage.jsx:276`), không mở xem trước được.
- **Đề xuất sửa:** Tái sử dụng trực tiếp `DocumentPreviewModal` ngay tại `OverviewDocumentsPage.jsx` (thêm nút `Preview` cạnh `Download` hoặc click vào tên file để mở Preview).

---

### Mức TRUNG BÌNH — Nâng chất lượng tổng thể trên Desktop

#### UI-07. Trang Welcome (`/`): Pill `"Progress"` đè lên tiêu đề `<h1>`, lặp chữ `"LearnClass"` ở navbar & có 12 thẻ `<img>` rỗng
- **Ảnh chụp minh chứng (`image/`):** [UI-07-welcome-hero-pill-overlap-and-dup-logo.png](image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png)
- **Màn hình / Vai trò:** `/` (Public; Desktop `1366×768`).
- **Hiện trạng:**
  - Pill nổi `"Progress"` ở khu vực Hero đè trực tiếp lên chữ `"one"` trong câu `"Run your whole class in one place"`.
  - Góc trên trái navbar hiển thị `/assets/brand/logo.svg` (vốn đã chứa sẵn chữ `LearnClass`) đứng ngay cạnh chữ `LearnClass` thứ hai → bị lặp tên thương hiệu.
  - DOM có 12 thẻ `<img src="">` (`naturalWidth === 0`).
- **Đề xuất sửa:** Chỉnh tọa độ `top/right` của floating pill `"Progress"` để không đè lên `<h1>` ở màn `1366px`; bỏ text `LearnClass` lặp cạnh `brand-logo`; không render `<img src="">` khi slot rỗng.

---

#### UI-09. Hai nút mũi tên quay lại (`←`) xếp chồng dọc trên các màn hình con — Chốt hướng sửa: **dùng Breadcrumb**
- **Ảnh chụp minh chứng (`image/`):** [UI-09-double-back-arrows-and-fold.png](image/UI-09-double-back-arrows-and-fold.png) · [UI-02-grading-table-overflow-desktop.png](image/UI-02-grading-table-overflow-desktop.png)
- **Màn hình / Vai trò:** `/classes/:id/quizzes` (làm bài, tạo/sửa quiz), `/classes/:id/assignments` (chi tiết bài nộp, chấm bài) trên Desktop `1366×768`.
- **Hiện trạng:**
  - Trên các màn hình con bên trong lớp, xuất hiện **2 nút mũi tên tròn `←` giống hệt nhau xếp chồng theo chiều dọc** (nút trên quay về `/classes`, nút dưới quay về danh sách Quiz/Assignment trong lớp) — dễ bấm nhầm thoát hẳn khỏi lớp.
  - Header quá dày cũng góp phần đẩy nút hành động chính (`Submit quiz`, `Save`, `Submit Assignment`) xuống dưới nếp gấp `768px`.
- **Hướng sửa đã chốt:**
  - **Thay nút mũi tên quay lại cấp lớp bằng thanh Breadcrumb gọn nhẹ** (ví dụ: `Classes / Applied Algorithms` ở màn lớp, và `Classes / Applied Algorithms / Assignments / Homework 2` hoặc giữ Breadcrumb ở trên + chỉ còn 1 nút quay lại duy nhất nếu cần ở màn con). Giúp phân cấp điều hướng rõ ràng, không còn 2 nút `←` chồng nhau và tiết kiệm chiều cao đầu trang.

---

#### UI-11. Nhãn `"Filter by class"` bị rớt 2 dòng xấu ở `/documents` & `/results`
- **Ảnh chụp minh chứng (`image/`):** [UI-11-results-filter-label-wrap.png](image/UI-11-results-filter-label-wrap.png) · [UI-05-global-documents-no-preview.png](image/UI-05-global-documents-no-preview.png)
- **Màn hình / Vai trò:** `/documents`, `/results` (Desktop).
- **Hiện trạng:** Chữ `Filter by class` bị rớt 2 dòng (`Filter by` / `class`) ngay sát ô dropdown (trong khi `/quizzes` và `/assignments` hiển thị gọn 1 dòng). *(Ghi nhận kiểm chứng lại trên `/assignments` ở `1366×768`: pill `Ready to grade 0` hiển thị đầy đủ, không bị cắt dấu `…`).*
- **Nguyên nhân gốc:** Cùng nguyên nhân thiếu CSS `.visually-hidden` như **UI-04** (`OverviewDocumentsPage.jsx:144`, `ResultsPage.jsx:123` gắn `className="visually-hidden"` để ẩn label nhưng label lại hiện ra mà không có `white-space: nowrap`).
- **Đề xuất sửa:** Khai báo `.visually-hidden` trong `index.css` (hoặc đồng bộ thanh lọc dùng chung kiểu `GlobalResourcesPage.jsx` với `white-space: nowrap`).

---

#### UI-12. Màn hình Progress có 6 thẻ KPI nhưng xếp `5 + 1` thừa 1 thẻ lẻ loi ở hàng 2
- **Ảnh chụp minh chứng (`image/`):** [UI-12-progress-kpi-5plus1-orphan.png](image/UI-12-progress-kpi-5plus1-orphan.png)
- **Màn hình / Vai trò:** `/classes/:id/progress` (Teacher; Desktop `1366×768`).
- **Hiện trạng:** 6 thẻ chỉ số (`TO COMPLETE`, `COMPLETED`, `NOT COMPLETED`, `AVERAGE`, `HIGHEST`, `LOWEST`) rơi thành 5 thẻ hàng trên + đúng 1 thẻ `LOWEST` đứng lẻ loi hàng dưới.
- **Nguyên nhân gốc:** `frontend/src/components/class/ProgressTab.jsx:253` dùng `gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))'`. Ở vùng rộng `~976px`, tối đa chứa được 5 cột (`5×160 + gap < 976 < 6×160 + gap`).
- **Đề xuất sửa:** Đổi thành lưới cố định **`repeat(6, minmax(0, 1fr))`** (1 hàng 6 thẻ đều nhau) hoặc **`repeat(3, minmax(0, 1fr))`** (2 hàng × 3 thẻ cân đối) trên Desktop.

---

### Mức THẤP — Trau chuốt trải nghiệm & tính trực quan (Desktop Polish)

#### UI-13. Tính nhận diện phần tử bấm được (Affordance) & màu sắc badge chưa nhất quán
- **Ảnh chụp minh chứng (`image/`):** [UI-13-stream-same-badge-colors.png](image/UI-13-stream-same-badge-colors.png) · [UI-11-results-filter-label-wrap.png](image/UI-11-results-filter-label-wrap.png)
- **Stream (`/classes/:id/stream`):** Cả 3 loại `Document`, `Assignment`, `Quiz` đều dùng chung một màu xanh dương (khó quét nhanh bằng mắt); nút `"View"` có màu chữ đen giống văn bản thường; khi hover vào dòng Assignment thì gạch chân toàn bộ khối chữ gồm cả mô tả và ngày giờ.
- **Classes (`/classes`):** Khi hover vào thẻ lớp bị gạch chân toàn bộ tiêu đề + mô tả + ngày tạo; Teacher không thấy nút `Edit Class` nhanh ở thẻ lớp (chỉ có bên trong trang chi tiết lớp).
- **Results (`/results`):** Tiêu đề bài thi/bài tập bấm vào được nhưng hiển thị như chữ đen tĩnh (không có màu link hoặc hover rõ ràng).
- **Documents (`/classes/:id/documents`):** Bấm vào dòng tên file (`lecture1.pdf · PDF`) lại tải thẳng file về thay vì mở **Preview** — khiến tính năng Preview bị giấu trong menu 3 chấm (`⋮`). *Gợi ý UX:* Click vào tên tài liệu PDF/TXT nên mở Preview modal trực tiếp, nút Download đặt ở menu/modal.

#### UI-14. Chi tiết nhỏ ở form Register & đếm số nhiều ở Quizzes
- **Ảnh chụp minh chứng (`image/`):** [UI-14-register-form-validation-and-password-clip.png](image/UI-14-register-form-validation-and-password-clip.png) · [UI-14-quizzes-pluralization-1-questions.png](image/UI-14-quizzes-pluralization-1-questions.png)
- **Trang `/register`:** Placeholder ô Password bị chữ `Show` đè sát mép (`"...trailing spaces Show"`); dòng `"Already have an account? Sign In"` bị tô cam cả câu (lệch với `/login` có câu dẫn màu xám + link màu cam); khi bấm submit trống, các lỗi hiện ra làm card dài quá chiều cao màn hình `768px`.
- **Số ít/số nhiều ở `/classes/:id/quizzes`:** Hiển thị `"1 questions"` và `"1 attempts"` thay vì `"1 question"` / `"1 attempt"`.

---

## B. Lỗi chức năng / Logic nghiệp vụ Backend (Cần xử lý)

#### FUNC-01. [Trung bình] Student ẩn lớp → Rời lớp / Bị xóa → Tham gia lại bằng mã lớp thì lớp vẫn bị ẩn
- **Ảnh chụp minh chứng (`image/`):** [FUNC-01-rejoin-hidden-class-stays-hidden.png](image/FUNC-01-rejoin-hidden-class-stays-hidden.png) *(toast `"Joined class successfully."` nhưng `Active classes` vẫn là `1` và `Hidden classes` tăng lên `2`)*
- **Bước tái hiện (đã kiểm chứng live `100%` trên cả API & trình duyệt):**
  1. Student ẩn lớp C (`POST /api/v1/classes/{id}/hide` → `204`).
  2. Student rời lớp (`POST /api/v1/classes/{id}/leave`) hoặc Teacher xóa (`DELETE /api/v1/classes/{id}/members/{studentId}`).
  3. Student dùng mã lớp tham gia lại (`POST /api/v1/classes/join` → `200 OK`).
  4. Student về `/classes` (`GET /api/v1/classes` mặc định `includeHidden=false`) → **lớp C không xuất hiện** mà vẫn bị kẹt trong mục `Hidden classes`.
- **Nguyên nhân gốc:** `backend/src/main/java/com/learnclass/classes/ClassService.java` trong `leaveClass()` và `removeMember()` chỉ xóa bản ghi `class_member`, **không xóa bản ghi cũ `(studentId, classId)` trong bảng `user_hidden_class`**.
- **Đề xuất sửa:** Thêm `userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId());` ngay trong `leaveClass()` và `removeMember()` (cùng transaction xóa `class_member`).

---

## C. Hạng mục TẠM HOÃN / KHÔNG XỬ LÝ (Ghi nhận để tham khảo sau)

### 1. Không xử lý theo quyết định review
- ~~**UI-08**~~ ([UI-08-join-class-modal-no-close-escape.png](image/UI-08-join-class-modal-no-close-escape.png)): Modal `Join Class` đã có sẵn nút `Cancel` nên không cần bổ sung nút `×` hay thay đổi thêm.

### 2. Tạm hoãn — Nhóm Mobile / Tablet (ngoài trọng tâm hoàn thiện Web Desktop hiện tại)
- **UI-03 (Mobile `390×844` — Card Assignment bị tràn cắt badge `Published` & `Attachment`):** [UI-03-mobile-assignment-card-clip.png](image/UI-03-mobile-assignment-card-clip.png).
- **UI-06 (Tablet `768×1024` — Thanh nav cắt `Results`, thiếu logo, tab cắt `Pro`; Mobile — tab active nằm ngoài khung nhìn):** [UI-06-tablet-nav-and-tabs-overflow.png](image/UI-06-tablet-nav-and-tabs-overflow.png) · [UI-03-mobile-assignment-card-clip.png](image/UI-03-mobile-assignment-card-clip.png).
- **UI-10 (Mobile `390×844` — Bảng `/results` bẻ giữa từ tên lớp `Applied / Algorith / ms` & ẩn cột điểm):** [UI-10-mobile-results-wordbreak-and-hidden-scores.png](image/UI-10-mobile-results-wordbreak-and-hidden-scores.png).
- **Phần Mobile của `UI-01` / `UI-04` / `UI-14`:** Metadata modal preview trên Mobile ([UI-01-pdf-preview-mobile.png](image/UI-01-pdf-preview-mobile.png)), bảng Documents tràn ngang trên Mobile ([UI-04-documents-table-overflow-mobile.png](image/UI-04-documents-table-overflow-mobile.png)), header Mobile chưa hiển thị logo `LearnClass`.

---

## D. Tóm tắt các luồng cốt lõi đã Live Test ĐẠT

- **Auth & Security:** Đăng ký, đăng nhập, kiểm trùng username, đổi Display Name, đổi mật khẩu thu hồi JWT cũ (`401`), từ chối HTTP method sai bằng `405` (không rơi vào `500`), phân quyền `401`/`403` đầy đủ trên mọi endpoint.
- **Classes & Hide/Unhide (`PB-04`):** Tạo/sửa lớp, ẩn mã lớp với Student (`U-14`), ẩn/hiện lớp cá nhân & tab `Hidden classes`, kiểm quyền ngoài lớp `403`.
- **Documents (`DOC` + `PB-06`):** Upload PDF/TXT/DOCX, chặn `.exe` (`400`), chặn Student upload (`403`), tải file có JWT, xem trước PDF/TXT bằng Blob URL và hiển thị thông báo trung thực cho DOCX.
- **Quizzes (`QZ` + `LP`):** Nháp ẩn khỏi Student, Publish, làm bài thực tế trên trình duyệt, ẩn đáp án đúng khỏi Student (`U-14`), tự động chấm `10/10`, xem lại kết quả, thống kê `Progress` phía Teacher (`average/max/min`).
- **Assignments & Direct Grading CR (`AS` + `LP`):** Nộp bài + thay thế file trước hạn, chặn chấm trước hạn (`400 GRADING_NOT_OPEN`), **chấm trực tiếp & sửa điểm sau hạn không cần tải file lại** (`fileVersion` có sẵn), chặn stale version (`409`), thống kê `Progress` phía Teacher.
- **Notifications (`STAB` + `PB-05`):** Student nhận đủ 5 loại sự kiện; Teacher nhận đúng 2 loại (`CLASS_MEMBER_JOINED` và đúng 1 lần `ASSIGNMENT_SUBMITTED` dù thay file, `0` tự thông báo); `PATCH /read`, `PATCH /read-all` cô lập theo từng tài khoản, chặn chéo tài khoản `403` trên `/target`.

---

## E. Thứ tự ưu tiên triển khai sửa (Desktop Web + Backend)

1. **Sửa `DocumentPreviewModal` & CSS cascade (`UI-01`) + thêm Preview vào `/documents` (`UI-05`)** — mở rộng khung xem trước PDF/TXT lên `~920–960px`, gom metadata 1 dòng, thêm nút `×`, hết cuộn kép.
2. **Khai báo `.visually-hidden` trong `index.css` (`UI-04` + `UI-11`)** — sửa dứt điểm cùng lúc lỗi cắt chữ `"Actio"` ở bảng Documents và lỗi rớt dòng `"Filter by / class"` ở `/documents` & `/results`.
3. **Sửa tràn bảng chấm bài Teacher (`UI-02`)** — đảm bảo cột nút `Save Grade` luôn hiện đầy đủ trên Desktop `1366×768` không cần cuộn ngang và không cắt giữa đuôi file `.pdf`.
4. **Dùng Breadcrumb thay 2 nút `←` chồng dọc (`UI-09`) & cân lưới 6 KPI trang Progress (`UI-12`)** — làm rõ phân cấp điều hướng và bố cục cân đối trên Desktop.
5. **Trau chuốt Desktop (`UI-07`, `UI-13`, `UI-14`) & sửa Backend `FUNC-01`** — chỉnh Hero Welcome pill/logo, phân màu badge Stream & click tên file mở Preview, chỉnh Register/pluralization, và thêm 2 dòng dọn `user_hidden_class` trong `leaveClass`/`removeMember`.
