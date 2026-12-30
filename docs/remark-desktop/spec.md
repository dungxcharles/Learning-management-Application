# LearnClass — Đặc tả Đợt Hoàn Thiện UI/UX Desktop & Xử Lý Remark (`RMK v1.0`)

Ngày lập: 29/12/2026. Phiên bản: `RMK v1.0`. Nền áp dụng: nhánh `main` (commit `283431f` — đã hoàn tất MVP Sprint 1–3, `STAB v1.1`, `PART-B v1.0`, CR chấm bài trực tiếp `1c5194f`, `QA-01/02`, `REL-01`).

**Phần I (Mục 0–6) là toàn bộ yêu cầu cần triển khai trong đợt này. Phần II (Mục 7) là các mục đã bỏ hoặc tạm hoãn, tuyệt đối không triển khai trong đợt này.** Toàn bộ nguồn phát hiện, số đo thực tế và ảnh minh chứng gốc nằm tại [Remark.md](Remark.md) và thư mục [image/](image/).

Nguồn yêu cầu của đợt là `docs/remark-desktop/spec.md`, bổ sung cho [Spec gốc](../../Spec.md), [Spec STAB v1.1](../stabilization/spec.md) và [Spec Phần B v1.0](../part-b/spec.md). Mọi quy tắc phân quyền `§4.2`, bảo mật file `U-05`/`U-14`, Deadline server UTC, chấm bài trực tiếp (`fileVersion` 64-hex), Notifications write-once và cấu trúc DB 15 bảng (`schema.sql` + `V002`) tiếp tục áp dụng nguyên vẹn. [Đặc tả SDD Frontend v2.1](../frontend/README.md) (`29/12/2026`), [Plan triển khai](../../plans/remark-desktop/README.md) và [Bộ test & GATE](../tests/remark-desktop/README.md) đối chiếu trực tiếp các mã `AC-RMK-*` trong tài liệu này.

---

## PHẦN I. CẦN TRIỂN KHAI TRONG ĐỢT NÀY

### 0. Bảng quyết định phạm vi đã chốt (`RMK-D-01`..`RMK-D-04`)

| Mã | Quyết định đã chốt (29/12/2026) | Phạm vi / Tác động |
|---|---|---|
| **RMK-D-01** | Trọng tâm hoàn thiện **Web trên Desktop (`1366×768` và `1920×1080`)**, đặt chất lượng UI/UX lên hàng đầu; bổ sung sửa đúng **1 lỗi biên nghiệp vụ Backend (`FUNC-01`)**. | **Không** sửa schema DB (`15` bảng giữ nguyên), **không** thêm migration `V003`, **không** thêm dependency mới vào `backend/pom.xml` hay `frontend/package.json`, **không** dùng thư viện icon ngoài (giữ chuẩn `AssetImage` / CSS token `var(--*)`), **100% tiếng Anh** trên giao diện. |
| **RMK-D-02** | **Bỏ `UI-08`** (modal `Join Class` đã có sẵn nút `Cancel`). | Không chỉnh sửa hành vi đóng/mở của modal `Join Class` trong đợt này. |
| **RMK-D-03** | **`UI-09` chốt hướng sử dụng Breadcrumb** để thay thế 2 nút mũi tên `←` tròn xếp chồng dọc trong màn chi tiết lớp và các màn hình con. | Tạo component `Breadcrumb` dùng chung theo design token hiện hành, phân cấp rõ `Classes / <Class Name>` và loại bỏ tình trạng 2 nút `←` chồng nhau. |
| **RMK-D-04** | **Tạm hoãn toàn bộ nhóm Mobile / Tablet** (`UI-03`, `UI-06`, `UI-10`, phần Mobile của `UI-01`/`UI-04`/`UI-14`). | Chưa xử lý trong `RMK v1.0`; tuy nhiên mọi thay đổi CSS cho Desktop không được làm phát sinh tràn ngang ở gốc `documentElement` hoặc hỏng luồng đã nghiệm thu ở `STAB`/`PART-B`. |

---

### 1. Nhóm 1 — Preview Tài Liệu & Trải Nghiệm `/documents` (`RMK-01`: `UI-01`, `UI-05`, click-preview `UI-13`)

Khoảng trống hiện tại ([UI-01-pdf-preview-desktop-500px.png](image/UI-01-pdf-preview-desktop-500px.png), [UI-05-global-documents-no-preview.png](image/UI-05-global-documents-no-preview.png)):
1. `frontend/src/index.css:2` dùng `@import './styles/app.css';` trước rule `.modal { max-width: 500px; }` (`index.css:302`), nên `.modal` đè chết `.doc-preview-modal` (`560px`) và `.doc-preview-modal--wide` (`780px`), bóp khung xem PDF còn `500px`, gây cuộn kép và vỡ thanh công cụ PDF.
2. Khối metadata `<dl className="doc-preview-meta">` xếp dọc chiếm `~135px` chiều cao, modal thiếu nút đóng `×` ở góc phải trên cùng, chiều cao `iframe` cố định `440px` gây 2 thanh cuộn lồng nhau.
3. Trang toàn cục `/documents` (`OverviewDocumentsPage.jsx`) chỉ có nút `Download`, thiếu nút `Preview`; trong tab Documents của lớp (`DocumentList.jsx`), click vào dòng tên file lại tải xuống thay vì mở Preview.

| Mã AC | Truy vết Remark | Điều kiện nghiệm thu |
|---|---|---|
| **AC-RMK-01** | `UI-01` | Trên Desktop (`1366×768` và `1920×1080`), mở Preview cho file `.pdf` hoặc `.txt` hiển thị modal rộng **`>= 840px`** (mục tiêu `min(960px, 92vw)`), cao tối đa `88vh`, bố cục **flex column không cuộn kép** (`modal.scrollHeight <= modal.clientHeight + 2`): (1) Header có tiêu đề + nút đóng `×` (chuột & bàn phím, `aria-label="Close preview"`); (2) Metadata gom gọn thành **thanh ngang compact** (`filename · TYPE · size · Posted ... GMT+7`, giữ phần `Description` gọn khi có); (3) Vùng xem trước PDF (`<iframe>`) / TXT (`<pre>`) chiếm phần lớn chiều cao (`flex: 1; min-height: 0`); (4) Footer (`Close` + `Download`) luôn ghim cố định thấy ngay không phải cuộn. Bảo toàn 100% XSS escape cho `.txt`, `Blob URL` + `URL.revokeObjectURL` cho `.pdf`, thông báo trung thực cho `.docx`, `Escape` đóng modal và `403` không tự đăng xuất. |
| **AC-RMK-02** | `UI-05`, `UI-13` (Docs) | (1) Trang toàn cục `/documents` (`OverviewDocumentsPage.jsx`) có nút **Preview** (và click tên tài liệu mở Preview) dùng chung `DocumentPreviewModal` bên cạnh nút **Download** cho cả Student và Teacher, hoạt động chuẩn với `.pdf`, `.txt`, `.docx` qua API JWT thật. (2) Trong `/classes/:id/documents` (`DocumentList.jsx`), click vào tên tài liệu mở trực tiếp `DocumentPreviewModal` (thay vì tải thẳng về máy); thao tác tải file vẫn sẵn sàng rõ ràng trong menu 3 chấm và nút `Download` trong modal. |

Quy tắc kỹ thuật:
- Khắc phục lỗi CSS cascade bằng selector đủ độ ưu tiên (`.modal.doc-preview-modal`, `.modal.doc-preview-modal--wide`) mà không làm thay đổi kích thước mặc định `500px` của các modal xác nhận/tạo lớp khác.
- Không thêm thư viện xem PDF/DOCX ngoài; không phá unit test `documentPreviewAndBatch.test.js` và `overviewDocumentsData.test.js`.

---

### 2. Nhóm 2 — Bảng Dữ Liệu Desktop & Tiện Ích CSS `.visually-hidden` (`RMK-02`: `UI-04`, `UI-11`, `UI-02`)

Khoảng trống hiện tại ([UI-04-documents-actions-header-clip-desktop.png](image/UI-04-documents-actions-header-clip-desktop.png), [UI-11-results-filter-label-wrap.png](image/UI-11-results-filter-label-wrap.png), [UI-02-grading-table-overflow-desktop.png](image/UI-02-grading-table-overflow-desktop.png)):
1. Class `.visually-hidden` được dùng tại `DocumentList.jsx:75`, `OverviewDocumentsPage.jsx:144` và `ResultsPage.jsx:123` nhưng **chưa từng được định nghĩa trong CSS**, gây cắt chữ `"Actio"` trên cột cuối bảng Documents và rớt dòng xấu `"Filter by / class"` trên `/documents` và `/results`.
2. Bảng chấm bài trực tiếp (`AssignmentSubmissionsView.jsx:124`) ép cứng `minWidth: '1080px'` trong vùng `<main>` rộng `1040px` ở `1366×768`, đẩy cột nút **`Save Grade`** bị cắt đôi ra ngoài màn hình và bẻ gãy giữa phần đuôi file (`bob_hw1_v2.p / df`).

| Mã AC | Truy vết Remark | Điều kiện nghiệm thu |
|---|---|---|
| **AC-RMK-03** | `UI-04`, `UI-11` | Khai báo chuẩn tiện ích `.visually-hidden` trong `frontend/src/index.css`: (1) Trên `/classes/:id/documents` ở Desktop `1366×768` & `1920×1080`, không còn chữ bị cắt `"Actio"` trên tiêu đề cột cuối (giữ đầy đủ văn bản cho screen reader `aria-label` / `.visually-hidden`); (2) Trên `/documents` và `/results`, thanh lọc lớp hiển thị gọn đẹp không còn nhãn `"Filter by / class"` rớt 2 dòng xấu (nếu hiển thị nhãn lọc công khai như `/quizzes` & `/assignments`, phải đặt `white-space: nowrap` 1 dòng thẳng hàng thống nhất giữa 4 trang toàn cục). |
| **AC-RMK-04** | `UI-02` | Trên Desktop `1366×768` và `1920×1080`, màn hình **View Submissions** (`AssignmentSubmissionsView.jsx`) hiển thị trọn vẹn toàn bộ bảng chấm bài **không phát sinh thanh cuộn ngang** (`tableWrapper.scrollWidth <= tableWrapper.clientWidth`): toàn bộ nút **`Save Grade`** (và trạng thái/thông báo đi kèm) nằm hoàn toàn trong khung nhìn, tên file bài nộp không bị cắt rời giữa phần đuôi `.pdf`/`.docx` (có tooltip `title` khi tên dài). Bảo toàn 100% tính năng chấm bài trực tiếp CR `1c5194f` (chấm & sửa điểm không cần tải file trước, gửi `fileVersion` 64-hex, xử lý `409` stale version). |

---

### 3. Nhóm 3 — Điều Hướng Breadcrumb & Bố Cục Progress (`RMK-03`: `UI-09`, `UI-12`)

Khoảng trống hiện tại ([UI-09-double-back-arrows-and-fold.png](image/UI-09-double-back-arrows-and-fold.png), [UI-12-progress-kpi-5plus1-orphan.png](image/UI-12-progress-kpi-5plus1-orphan.png)):
1. Ở mọi màn hình con trong lớp (chi tiết Assignment, nộp bài, View Submissions, làm Quiz, tạo/sửa Quiz, xem kết quả Quiz), hiện có **2 nút mũi tên tròn `←` giống hệt nhau xếp chồng theo chiều dọc** — dễ gây bấm nhầm thoát hẳn khỏi lớp và tốn chiều cao đầu trang.
2. `ProgressTab.jsx:253` dùng `repeat(auto-fit, minmax(160px, 1fr))` khiến 6 thẻ KPI rơi thành **`5 + 1`** thừa thẻ `LOWEST` đứng lẻ loi ở hàng 2 trên Desktop `1366×768`.

| Mã AC | Truy vết Remark | Điều kiện nghiệm thu |
|---|---|---|
| **AC-RMK-05** | `UI-09` (`RMK-D-03`) | Xây dựng component `Breadcrumb` dùng chung (`<nav aria-label="Breadcrumb">`, `<ol>/<li>`, `aria-current="page"` ở mục cuối, CSS dùng token `var(--*)`): (1) Thay nút mũi tên tròn `←` ở tầng tiêu đề lớp (`ClassDetailPage.jsx`) bằng thanh Breadcrumb gọn rõ phân cấp (ví dụ: `Classes / Applied Algorithms` ở màn lớp, và khi vào màn hình con trong tab Quizzes/Assignments/Submissions/Results hiển thị rõ mạch `Classes / Applied Algorithms / Assignments / <Title>` hoặc Breadcrumb cấp lớp ở trên + đúng 1 hành động quay lại có nhãn rõ ở màn con); (2) **Tuyệt đối không còn 2 nút `←` tròn xếp chồng dọc** trên bất kỳ màn hình nào; (3) Bấm từng mục trong Breadcrumb điều hướng chính xác (kể cả bàn phím `Tab`/`Enter`), bảo toàn cảnh báo thoát dở khi đang làm Quiz nếu có; giảm độ cao header giúp nội dung và nút hành động chính trên `1366×768` dễ tiếp cận hơn. |
| **AC-RMK-06** | `UI-12` | Tại `/classes/:id/progress` (cả 2 tab con `Quizzes` và `Assignments`) trên Desktop `1366×768` và `1920×1080`, 6 thẻ KPI (`TO COMPLETE`, `COMPLETED`, `NOT COMPLETED`, `AVERAGE`, `HIGHEST`, `LOWEST`) xếp lưới cân đối hoàn toàn (**1 hàng × 6 thẻ** hoặc **2 hàng × 3 thẻ** đều nhau, không có hàng lẻ 1 thẻ); giữ nguyên 100% số liệu `stats` từ server (`LP-02..04`), `—` khi `null`, `0.00` khi điểm `0`. |

---

### 4. Nhóm 4 — Trau Chuốt Desktop: Welcome, Stream/Cards/Results, Register & Pluralization (`RMK-04`: `UI-07`, `UI-13`, `UI-14`)

Khoảng trống hiện tại ([UI-07-welcome-hero-pill-overlap-and-dup-logo.png](image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png), [UI-13-stream-same-badge-colors.png](image/UI-13-stream-same-badge-colors.png), [UI-14-register-form-validation-and-password-clip.png](image/UI-14-register-form-validation-and-password-clip.png), [UI-14-quizzes-pluralization-1-questions.png](image/UI-14-quizzes-pluralization-1-questions.png)):

| Mã AC | Truy vết Remark | Điều kiện nghiệm thu |
|---|---|---|
| **AC-RMK-07** | `UI-07` | Trên trang Welcome (`/`) ở Desktop `1366×768` & `1920×1080`: (1) Bounding box của pill nổi `"Progress"` (và mọi `FloatingChip`) **không giao cắt** với bounding box của `<h1>` (`"Run your whole class in one place"`); (2) Góc trên trái navbar không bị lặp chữ `LearnClass` cạnh ảnh `brand-logo` (giữ nguyên hành vi bấm logo cuộn `top: 0` của `PB-02`); (3) `0` phần tử `<img>` có `src=""` hoặc `naturalWidth === 0` trong toàn DOM trang Welcome. |
| **AC-RMK-08** | `UI-13` | Cải thiện nhận diện trực quan (affordance) trên Desktop bằng design token `var(--*)`: (1) `/classes/:id/stream`: 3 loại badge `Document`, `Quiz`, `Assignment` có **3 màu phân biệt rõ ràng**; nút `View` có phong cách liên kết/hành động rõ ràng; hover dòng Stream không gạch chân cả khối mô tả/ngày giờ (chỉ nhấn mạnh tiêu đề hoặc nút `View`); (2) `/classes`: hover thẻ lớp không gạch chân toàn bộ mô tả & ngày tạo; Teacher có hành động nhanh để sửa lớp hoặc điều hướng rõ ràng mà không lộ với Student; (3) `/results`: tiêu đề bài thi/bài tập bấm được có màu/hover kiểu link rõ ràng, dễ phân biệt với text tĩnh. |
| **AC-RMK-09** | `UI-14` | (1) Trên `/register`: ô `Password` và `Confirm Password` có `padding-right` đủ rộng để placeholder không chạm hay bị nút `Show`/`Hide` đè lên; dòng cuối tách màu nhất quán với `/login` (`"Already have an account?"` màu muted + `"Sign In"` màu thương hiệu cam); khi bấm submit trống hiển thị lỗi gọn gàng không gây cảm giác chật chội trên `1366×768` (bảo toàn 100% `STAB-02` và `G05`). (2) Trên `/classes/:id/quizzes` (và mọi bộ đếm câu hỏi/lượt làm liên quan): chuẩn hóa số ít/số nhiều (`1 question` / `2 questions`, `1 attempt` / `2 attempts`, `0 questions` / `0 attempts`), có hàm thuần + unit test kiểm chứng. |

---

### 5. Nhóm 5 — Lỗi Biên Nghiệp Vụ Backend Ẩn Lớp & Nghiệm Thu Hồi Quy (`RMK-05`: `FUNC-01` + Full Regression)

Khoảng trống hiện tại ([FUNC-01-rejoin-hidden-class-stays-hidden.png](image/FUNC-01-rejoin-hidden-class-stays-hidden.png)):
- Khi Student ẩn lớp `C` (`user_hidden_class`), rời lớp (`leaveClass`) hoặc bị Teacher xóa (`removeMember`), rồi tham gia lại lớp `C` bằng mã lớp (`joinClass`), lớp `C` vẫn bị ẩn khỏi `GET /api/v1/classes` mặc định do bản ghi cũ trong `user_hidden_class` không bị xóa.

| Mã AC | Truy vết Remark | Điều kiện nghiệm thu |
|---|---|---|
| **AC-RMK-10** | `FUNC-01` | Trong `ClassService.leaveClass(Long classId)` và `ClassService.removeMember(Long classId, Long studentId)`: ngay trong cùng `@Transactional` sau khi kiểm quyền & kiểm `checkNoActivity(...)` và xóa `class_member`, thực hiện `userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId())`. Kết quả bắt buộc: (1) Student ẩn lớp C → rời lớp (hoặc bị Teacher xóa) → tham gia lại lớp C bằng mã lớp → lớp C xuất hiện ngay ở `Active classes` (`GET /api/v1/classes` mặc định, `hidden = false`) và `user_hidden_class` có `0` dòng thừa của student đó với lớp C; (2) Nếu `leaveClass`/`removeMember` thất bại `409` (do có hoạt động) hoặc `403`/`404`, transaction rollback và trạng thái ẩn trong `user_hidden_class` được **giữ nguyên**; (3) Không ảnh hưởng bản ghi ẩn của Teacher hay Student khác; bảo toàn 100% thứ tự khóa `classes → class_member` (`STAB-10.03`). |
| **AC-RMK-11** | Toàn đợt `RMK v1.0` | Bộ test tự động sạch Backend (`mvn -B -o clean verify`, `>= 380` tests, `0` fail/error/skip, `ddl-auto=validate` 15 bảng, `HHH90003004=0`) + Frontend (`npm run test:all`, `npm run build` sạch `0` cảnh báo lỗi) + kiểm trình duyệt thật trước–sau đối chiếu toàn bộ ảnh lỗi trong `docs/remark-desktop/image/` trên Desktop `1366×768` & `1920×1080` đạt `0` console error, `0` pageerror, `0` HTTP 5xx. |

---

### 6. Điều kiện triển khai và nghiệm thu chung

- **Bất biến cứng:**
  - `backend/src/main/resources/schema.sql`, `V001__stabilization_publish_notifications.sql`, `V002__part_b_hide_and_notifications.sql`, `backend/pom.xml`, `frontend/package.json` (mục `dependencies`/`devDependencies`): **không thay đổi** (chỉ được phép thêm script test trong `scripts` của `frontend/package.json` nếu thêm bộ unit test mới).
  - Không thêm thư viện icon ngoài; toàn bộ giao diện 100% tiếng Anh (`Spec.md §9.6`); CSS dùng design token `var(--*)` sẵn có.
  - Luôn kiểm thử trên DB UTF-8 cô lập và cổng riêng; giữ nguyên `learnclass-postgres`, dữ liệu dev và server người dùng.
- **Đối chiếu ảnh trước–sau:** Mỗi task UI (`RMK-01..04`) và `RMK-05` phải chụp ảnh sau sửa ở đúng viewport Desktop `1366×768` để đối chiếu trực tiếp với ảnh lỗi tương ứng trong `docs/remark-desktop/image/`.

---

## PHẦN II. KHÔNG TRIỂN KHAI TRONG ĐỢT NÀY (TUYỆT ĐỐI BỎ QUA)

1. **Đã loại bỏ theo quyết định review (`RMK-D-02`):**
   - `UI-08` (Modal `Join Class` — đã có sẵn nút `Cancel`).
2. **Tạm hoãn — nhóm Mobile / Tablet (`RMK-D-04`):**
   - `UI-03` (Card Assignment tràn trên Mobile `390×844`).
   - `UI-06` (Thanh nav Tablet `768×1024` & thanh tab Mobile `390×844`).
   - `UI-10` (Bảng `/results` trên Mobile `390×844`).
   - Phần Mobile của `UI-01`, `UI-04`, `UI-14` (modal preview Mobile, bảng Documents Mobile, logo trên header Mobile).
3. **Các mục ngoài phạm vi / dời `V003` từ các đợt trước:**
   - `G10` (đã loại bỏ), `G09` (Stream Note/`@tag`), `G12` nhiều file Assignment, Archive toàn lớp, DOCX preview ngoài, Notifications Realtime/Email/Push, xóa tài khoản.
