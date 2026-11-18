# FE-PL-09 — Sidebar Home/Classes/Documents/Quizzes/Results + 4 trang tổng hợp

[Danh mục](README.md) · **Cần trước:** [FE-PL-04](fe-pl-04-workspace-panel.md) (PagePanel, streamService), [FE-PL-05](fe-pl-05-documents-list.md) (DocumentList) · **Đầu ra:** sidebar toàn cục như mockup; mỗi mục tổng hợp dữ liệu từ **tất cả lớp** của người dùng.

## Hiện trạng

`components/Layout.jsx`: sidebar có `Classes`, và khi đang ở trong một lớp thì thêm nhóm **"Current Class"** (Documents, Quizzes, Assignments, Members, Progress theo lớp đó), rồi Profile + Sign out. Routes (`routes.jsx`) chỉ có `/profile`, `/classes`, `/classes/:id/*` trong Layout. Điều hướng trong lớp đã có `TabStrip` ở `ClassDetailPage`.

## Yêu cầu

### A. Sidebar (FE-D-12)

1. Thứ tự: **Home, Classes, Documents, Quizzes, Results**, rồi (cách đường kẻ) **Profile**, **Sign out**. Đường dẫn: `/home`, `/classes`, `/documents`, `/quizzes`, `/results`.
2. **Xóa nhóm "Current Class"** và các biến `is*Active` liên quan trong lớp. Khi đang ở `/classes/:id/*` thì mục **Classes** sáng.
3. Active theo `location.pathname` (Home: `/home`; Documents: `/documents`...).
4. Slot mới `nav-home`, `nav-results` (20×20, placeholder). `nav-documents`, `nav-quizzes`, `nav-classes`, `nav-profile`, `nav-logout` đã có.
5. Logo sidebar trỏ `/home` (xem [FE-PL-01](fe-pl-01-brand-logo.md)). Đăng nhập xong vẫn về `/classes` (M5).
6. Mỗi mục sidebar giống nhau cho Teacher và Student (nội dung trang khác theo vai trò, bên dưới). Mục không còn `Assignments`, `Members`, `Progress` ở sidebar (M4).
7. ≤ 768px: sidebar hiện hành chuyển thành thanh cuộn ngang; năm mục mới phải còn dùng được.

### B. Service tổng hợp

Tạo `src/services/overviewService.js` (đọc `mockDb`, có độ trễ mock như service khác). Phạm vi lớp: Teacher → lớp có `teacherId = user`; Student → lớp có mình trong `members`. Mỗi hàm nhận `{ classId }` tùy chọn để lọc, và trả thêm `classId`, `className` cho mỗi dòng.

| Hàm | Trả về |
|---|---|
| `getHome()` | `{ activity: [...tối đa 15 sự kiện mới nhất (tái dùng buildClassEvents của streamService)], deadlines: [...quiz/assignment Published có deadline > now, tăng dần, tối đa 6] }` |
| `getAllDocuments(opts)` | Tài liệu của mọi lớp, mới nhất trên đầu |
| `getAllQuizzes(opts)` | Teacher: quiz của các lớp mình dạy (cả Draft/Published). Student: quiz Published của các lớp mình học + trạng thái của mình (`Not Started`, `In Progress`, `Submitted`, `Expired`) và điểm nếu có |
| `getResults(opts)` | **Student:** mọi quiz đã nộp + assignment đã chấm/đã nộp của mình (`type`, `title`, `className`, `submittedAt`, `score` hoặc `null` nếu chờ chấm). **Teacher:** mỗi quiz/assignment Published của lớp mình: `type`, `title`, `className`, `completed`, `toComplete`, `average` (dùng chung logic tính của `progressService`, đừng chép lại nếu tái dùng được) |

Không cache: mỗi lần mở trang đọc lại `mockDb`, nên publish/nộp/chấm xong thì trang tổng hợp đổi theo.

### C. Bốn trang (trong `PagePanel`, có `PageHeader`, bộ lọc "All classes ▾" là `<select>` canh phải)

1. **Home** (`/home`, M3): hai phần **Recent activity** (dòng thời gian phẳng giống Stream, có thêm tên lớp; bấm → lớp/tab tương ứng) và **Upcoming deadlines** (tiêu đề, loại bằng chữ, lớp, hạn; bấm → tab của lớp). Không biểu đồ, không thẻ thống kê.
2. **Documents** (`/documents`): dùng `DocumentList` với `showClass` (cột Class), chỉ đọc: menu "..." chỉ Open và Preview (kể cả Teacher; quản lý tài liệu làm trong lớp). Không nút Upload.
3. **Quizzes** (`/quizzes`): bảng Title, Class, Deadline, Status (`StatusBadge`), và (Student) Score nếu đã nộp. Bấm hàng → `/classes/:id/quizzes`. Nếu `QuizzesTab` hỗ trợ mở thẳng một quiz bằng URL thì mở thẳng; không thì chỉ vào tab, ghi rõ vào Bàn giao.
4. **Results** (`/results`): Student — bảng Title, Type (chữ `Quiz`/`Assignment`), Class, Submitted at, Score (màu theo `getScoreTone` ở [FE-PL-07](fe-pl-07-quiz-results.md); "Awaiting grade" cho assignment đã nộp chưa chấm). Teacher — bảng Title, Type, Class, Completed x/y, Average; bấm hàng → `/classes/:id/progress`. Bấm hàng của Student → màn kết quả/bài nộp của lớp đó.
5. Mọi trang: Loading, Empty state (mục [FE-PL-11](fe-pl-11-empty-states.md)), lỗi tải có Retry (dùng cùng kiểu như ProgressTab sau [FE-PL-02](fe-pl-02-progress-fix.md)). Loại của mục (Document/Quiz/Assignment) **chỉ bằng chữ**, không icon (BL-01).
6. Chuỗi vào `strings.js` dưới khóa `overview.*`.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-09.01` | Sidebar mới, bỏ Current Class, thêm 4 route + 2 slot | Năm mục dẫn đúng trang (có thể là trang trống tạm). |
| `FE-PL-09.02` | `overviewService` | Gọi tay từng hàm trả đúng theo vai trò. |
| `FE-PL-09.03` | Documents + Quizzes tổng hợp | Thấy tài liệu/quiz của cả `cls-a` và `cls-b`. |
| `FE-PL-09.04` | Results (hai vai trò) | Student thấy điểm đúng màu, Teacher thấy tiến độ. |
| `FE-PL-09.05` | Home | Activity + Deadlines, bấm đi đúng chỗ. |

## Không làm

Không biểu đồ/thống kê ở Home (Spec cấm dashboard riêng), không upload/sửa/xóa ở trang tổng hợp, không mục Assignments ở sidebar, không icon cho loại mục.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-09-01 | Đăng nhập, nhìn sidebar | Home, Classes, Documents, Quizzes, Results, Profile, Sign out; không có "Current Class" |
| TC-FE-PL-09-02 | Vào một lớp | Sidebar không đổi; mục Classes sáng; tab lớp vẫn có Stream/Documents/… |
| TC-FE-PL-09-03 | Teacher `/documents` | Tài liệu từ mọi lớp mình dạy, có cột Class, chỉ Open/Preview |
| TC-FE-PL-09-04 | Student `/documents` | Chỉ tài liệu của lớp mình tham gia |
| TC-FE-PL-09-05 | Lọc "All classes" → một lớp | Danh sách thu về lớp đó |
| TC-FE-PL-09-06 | Student `/quizzes` | Chỉ quiz Published, có trạng thái và điểm của chính mình |
| TC-FE-PL-09-07 | Student `/results` | Điểm quiz + assignment, đổi màu theo mức; assignment chưa chấm hiện "Awaiting grade" |
| TC-FE-PL-09-08 | Teacher `/results` | Completed x/y và Average cho từng quiz/assignment; bấm vào ra Progress của lớp |
| TC-FE-PL-09-09 | Teacher publish quiz mới rồi vào `/quizzes` và `/home` | Quiz mới xuất hiện (không cache) |
| TC-FE-PL-09-10 | Home | Có Recent activity và Upcoming deadlines, không biểu đồ |
| TC-FE-PL-09-11 | 768px | Sidebar thành thanh ngang, 5 mục dùng được |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18, nhánh làm việc hiện tại
- **Đã làm gì:**
  - Cập nhật Sidebar trong `src/components/Layout.jsx`: 5 mục toàn cục gồm Home (`/home`, `nav-home`), Classes (`/classes`, `nav-classes`, active khi ở `/classes` hoặc `/classes/*`), Documents (`/documents`, `nav-documents`), Quizzes (`/quizzes`, `nav-quizzes`), Results (`/results`, `nav-results`), đường kẻ, Profile (`/profile`, `nav-profile`), Sign out (`nav-logout`). Xóa bỏ hoàn toàn nhóm "Current Class". Logo trỏ về `/home`.
  - Tạo service tổng hợp `src/services/overviewService.js` (`getUserClasses`, `getHome`, `getAllDocuments`, `getAllQuizzes`, `getResults`) đọc dữ liệu trực tiếp từ `mockDb.get()` không cache, có độ trễ mock.
  - Thêm các chuỗi tiếng Anh vào `src/constants/strings.js` dưới khóa `STRINGS.overview.*`.
  - Tạo 4 trang tổng hợp trong `PagePanel`:
    - `src/pages/HomePage.jsx`: Recent activity (tối đa 15 sự kiện gộp từ các lớp của user) + Upcoming deadlines (tối đa 6 bài quiz/assignment Published có hạn nộp trong tương lai; đối với Student loại trừ các bài đã nộp), bấm điều hướng đến đúng tab của lớp tương ứng, không có biểu đồ/thẻ thống kê.
    - `src/pages/OverviewDocumentsPage.jsx`: Tái dùng `DocumentList` với `showClass={true}`, chế độ chỉ đọc `canManage={false}` (menu ... chỉ gồm Open và Preview), bộ lọc `<select>` "All classes" sang phải, không có nút Upload.
    - `src/pages/OverviewQuizzesPage.jsx`: Bảng Quizzes tổng hợp (Title, Class, Deadline, Status, Score cho Student với màu theo `getScoreTone`), bộ lọc `<select>` "All classes", bấm hàng chuyển tới tab Quizzes của lớp.
    - `src/pages/ResultsPage.jsx`: Đối với Student: Bảng kết quả bài nộp Quiz + Assignment (Title, Type chữ, Class, Submitted at, Score có màu theo `getScoreTone`; "Awaiting grade" cho assignment chưa chấm). Đối với Teacher: Bảng tổng hợp tiến độ hoàn thành các bài Published (Title, Type chữ, Class, Completed x/y, Average điểm trung bình; bấm hàng chuyển sang `/classes/:id/progress`).
  - Đăng ký 4 route mới `/home`, `/documents`, `/quizzes`, `/results` trong `src/routes.jsx` bên trong `<RequireAuth><Layout /></RequireAuth>`.
- **File đã sửa/tạo:**
  - `src/components/Layout.jsx` — cập nhật sidebar 5 mục toàn cục, xóa bỏ Current Class.
  - `src/constants/strings.js` — thêm chuỗi `STRINGS.overview.*`.
  - `src/services/overviewService.js` — export `overviewService` với các hàm tổng hợp không cache.
  - `src/pages/HomePage.jsx` — trang Home tổng hợp hoạt động gần đây và hạn nộp sắp tới.
  - `src/pages/OverviewDocumentsPage.jsx` — trang Documents tổng hợp với bộ lọc theo lớp.
  - `src/pages/OverviewQuizzesPage.jsx` — trang Quizzes tổng hợp với bộ lọc theo lớp và điểm học sinh.
  - `src/pages/ResultsPage.jsx` — trang Results tổng hợp cho Student (điểm cá nhân) và Teacher (tiến độ lớp).
  - `src/routes.jsx` — bổ sung 4 route được bảo vệ bởi RequireAuth.
- **Quyết định tự chọn:**
  - Mục Upcoming Deadlines trên Home: Đối với Student, chỉ hiển thị các bài chưa nộp (nếu đã nộp thì không còn là hạn nộp chờ làm của học sinh) để tránh gây hiểu nhầm.
  - Không có biểu đồ hay thẻ thống kê ở trang Home tuân thủ nguyên tắc Spec (M3).
- **Slot ảnh mới cần người làm:**
  - `nav-home` (20×20, navigation Home icon)
  - `nav-results` (20×20, navigation Results icon)
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:**
  - Tiếp tục thực hiện `FE-PL-10` (Notification Bell bên cạnh user avatar ở topbar).
- **Phép kiểm đã chạy và kết quả thật:**
  - `npm run build`: Exit code 0 (106 modules transformed, 0 lỗi).
  - Test `overviewService` cho cả Teacher và Student với dữ liệu mẫu thật: PASS (Teacher classes, Student classes, Home activity, Documents, Quizzes, Results tính đúng completed x/y và average).
  - Test bộ lọc `classId`: PASS (lọc đúng tài liệu, quiz, kết quả theo từng lớp).
  - Test cập nhật tức thì (no-cache): Teacher publish quiz `qz-4` từ DRAFT sang PUBLISHED lập tức xuất hiện trong `overviewService.getHome()`: PASS.
- **Cách chạy lại phép kiểm:**
  - `cd "learning-management-application\frontend"; npm run build`
  - Chạy script kiểm tra `overviewService`: `cd "learning-management-application\frontend"; node -e "<script>"`
