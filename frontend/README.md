# LearnClass Frontend — Development & Verification Guide

Giao diện người dùng (Frontend) của nền tảng quản lý học tập **LearnClass**, xây dựng bằng **React 18**, **Vite 5**, **React Router 6**, và **Axios** (0 thư viện icon ngoài, sử dụng `AssetImage` + Design Tokens `var(--*)`, 100% ngôn ngữ giao diện tiếng Anh). Giao diện hoàn thiện cho Desktop từ `1280px`; ở `390px` và `768px` dùng được nhưng còn lỗi hiển thị đã biết (`UI-03`, `UI-06`, `UI-10`), tạm hoãn theo `RMK-D-04` ([Remark.md mục C](../docs/remark-desktop/Remark.md)).

Frontend nối trực tiếp tới Backend REST API thật tại `http://localhost:8080/api/v1` (qua Vite dev proxy `/api`) — toàn bộ các trang sản phẩm không còn dùng mock data; `mock/db.js` chỉ phục vụ trang `/demo-states` khi chạy DEV và không có trong bản production.

---

## Khởi chạy & Kiểm thử

Yêu cầu Backend đã khởi động tại `http://localhost:8080/api/v1` cùng PostgreSQL 15 bảng (xem [README.md](../README.md)).

```bash
cd frontend
npm install

# Chạy máy chủ phát triển (mặc định http://localhost:5173/)
npm run dev

# Chạy toàn bộ 236 bài unit & spec-guard test (Node.js built-in test runner, 0 dependency test ngoài)
npm run test:all

# Đóng gói bản production build (đầu ra tại frontend/dist/)
npm run build
```

Các lệnh test tách theo nhóm chức năng hiện có trong `frontend/package.json`:
- `npm run test:auth` — kiểm xử lý lỗi xác thực, `401`/`403`, Switch account (`STAB-02`, `G06`)
- `npm run test:classes` — kiểm Hide/Unhide lớp cá nhân và ánh xạ lỗi lớp tiếng Anh (`G08`, `DEF-QA01-01`)
- `npm run test:documents` — kiểm chọn file, vị trí menu, preview `.txt`/`.pdf` và batch upload (`DOC`, `G11`)
- `npm run test:quiz` — kiểm bộ đếm giờ, autosave queue, bản nháp, snapshot nộp bài, kết quả & khóa sửa (`QZ`, `PM-01`, `PM-02`)
- `npm run test:grading` — kiểm chấm bài trực tiếp theo `fileVersion` (`AS-07/08`)
- `npm run test:progress` — kiểm hiển thị bảng tiến độ và thống kê từ server (`LP-01..04`)
- `npm run test:stream` — kiểm luồng hoạt động lớp học theo `publishedAt ?? createdAt` (`STAB-09`)
- `npm run test:overview` — kiểm các trang tổng hợp `/home`, `/documents`, `/quizzes`, `/assignments`, `/results` và bộ lọc trạng thái theo `serverTime` (`STAB-08`, `PB-01`, `G07`)
- `npm run test:notifications` — kiểm 7 loại thông báo Student/Teacher, deep-link và `Mark all as read` (`STAB-11`, `PB-05`)
- `npm run test:polish` — kiểm autofill tiêu đề tài liệu, `Save & Publish` và preset thời gian Quiz (`PB-02`, `G13`)

15 file sau không thuộc nhóm nào ở trên, chỉ chạy trong `npm run test:all`: `breadcrumbTrail`, `classFormErrors`, `clipboard`, `documentSaveError`, `formatCount`, `mascotAndWelcome`, `modalBehavior`, `passwordRules`, `progressPolling`, `quizSave`, `scoreAndDateFormat`, `sourceRules`, `specCompliance`, `toastPlacement`, `unsavedChangesRegistry` (đuôi `.test.js`).

Bản được kiểm (nhánh `fix/kt-remediation` / `FE-SDD v2.2` `30/12/2026`): `npm run test:all` đạt **236/236** ở UTC, Asia/Ho_Chi_Minh, America/Los_Angeles (`229/229` tại mốc `PM-10` ngày `29/12/2026` + `7` bài kiểm `specCompliance.test.js`). Trình duyệt đã kiểm: Chromium. Microsoft Edge và Mozilla Firefox **Chưa chạy**.

---

## Tài khoản sử dụng & Demo

Không sử dụng tài khoản mock cố định; toàn bộ tài khoản được xác thực bằng JWT + `tokenVersion` trên PostgreSQL:

1. Truy cập `/register` để tạo tài khoản mới với vai trò **Teacher** hoặc **Student**.
2. Đăng nhập tại `/login` (sau khi đăng nhập, trang mặc định là `/classes`; nếu bị chuyển tới từ một trang cần đăng nhập thì về lại đúng trang đó; hỗ trợ chuyển tài khoản an toàn qua **Account Menu → Switch account** gọi `POST /api/v1/auth/logout`).
3. Để chuẩn bị nhanh kịch bản Demo nghiệm thu 8 bước (`Spec.md §12.7`), làm theo [docs/handover/demo-seed.md](../docs/handover/demo-seed.md) và [docs/tests/e2e-demo.md](../docs/tests/e2e-demo.md).

---

## Sơ đồ tuyến đường sản phẩm (Routes)

### 1. Công khai (Public)
- `/` — Trang giới thiệu **Welcome** (nút **Sign in** → `/login`, **Sign up** và **Get started** → `/register`; đã đăng nhập thì là **Open app** → `/classes`; bấm logo cuộn về đầu trang tôn trọng `prefers-reduced-motion`).
- `/login` — Đăng nhập (JWT, hỗ trợ Show/Hide mật khẩu).
- `/register` — Đăng ký tài khoản mới (`Teacher` hoặc `Student`, 2 nút Show/Hide độc lập). Mật khẩu 6–72 ký tự và không quá 72 byte UTF-8.

### 2. Khu vực sau đăng nhập (`RequireAuth`, Sidebar 7 mục)
Sidebar hiển thị thống nhất 7 mục theo thứ tự (tự động chuyển thành off-canvas drawer có nút `Menu` và phím `Escape` ở màn hình mobile `<= 767px`):
1. `/home` — **Home**: tổng hợp Recent Activity (tối đa 15 mục theo `publishedAt ?? createdAt`) và Upcoming Deadlines (tối đa 6 mục).
2. `/notifications` — **Notifications**: thông báo in-app cho cả Student (5 loại) và Teacher (2 loại), đánh dấu từng mục hoặc **Mark all as read**, bấm mở đúng đích.
3. `/classes` — **Classes** *(mặc định sau đăng nhập)*: danh sách lớp đang hoạt động và bộ lọc **Hidden classes** (Hide/Unhide cá nhân). Nhập lại mã của lớp đã tham gia thì báo rõ và mở lớp đó, không đổi trạng thái ẩn.
   - `/classes/:id/stream` — **Stream**: dòng hoạt động chỉ đọc từ dữ liệu thật đã phát hành (Documents, Published Quizzes & Assignments).
   - `/classes/:id/documents` — **Documents**: tải lên đơn/nhiều file (Teacher), xem trước `.txt`/`.pdf` qua JWT và tải xuống (Teacher & Student).
   - `/classes/:id/quizzes` — **Quizzes**: soạn/giao/gia hạn đề (Teacher), làm bài trộn đề + autosave + xem kết quả `QZ-10` (Student).
   - `/classes/:id/assignments` — **Assignments**: tạo `Save & Publish` + chấm điểm trực tiếp (Teacher), nộp/thay file trước hạn (Student).
   - `/classes/:id/members` — **Members** *(chỉ Teacher chủ lớp, `U-14`)*: danh sách thành viên và xóa thành viên chưa có hoạt động.
   - `/classes/:id/progress` — **Progress** *(chỉ Teacher chủ lớp, `LP-01..04`)*: 6 thẻ thống kê tính tại server và bảng tiến độ từng học sinh.
4. `/documents` — **Documents**: kho tài liệu tổng hợp xuyên lớp có lọc lớp và tải file qua JWT.
5. `/quizzes` — **Quizzes**: danh sách Quiz toàn cục có lọc lớp & nhóm trạng thái theo `serverTime` (đồng bộ query URL bền sau `F5`).
6. `/assignments` — **Assignments**: danh sách Assignment toàn cục có lọc lớp & nhóm trạng thái (`Ready to grade` cho Teacher từ `LP-02..04`).
7. `/results` — **Results**: kết quả cá nhân của Student hoặc bảng thống kê lớp của Teacher (đọc trực tiếp `stats` từ server).

### 3. Hồ sơ cá nhân & Trang trạng thái lỗi
- `/profile` — Xem thông tin tài khoản, đổi `Display Name` (`AU-05`) và đổi mật khẩu thu hồi JWT cũ (`AU-06`).
- `/401`, `/403`, `/404`, `/409`, `/network-error` — Các màn hình báo lỗi hệ thống chuẩn.

---

## Tài liệu UI tham chiếu

- Đặc tả giao diện: [docs/ui-spec.md](../docs/ui-spec.md)
- Bộ hồ sơ Đặc tả Frontend theo 6 bước SDD (Wireframes, Design System, Component, Technical, Testing & Anti-Drift): [docs/frontend/README.md](../docs/frontend/README.md)
- Danh mục thành phần & màn hình đã cài đặt: [docs/ui-index.md](../docs/ui-index.md)
- Danh mục tài sản hình ảnh (`AssetImage`): [docs/ui-assets.md](../docs/ui-assets.md)
- Danh mục mockup tham chiếu bố cục: [docs/mockups/README.md](../docs/mockups/README.md)
