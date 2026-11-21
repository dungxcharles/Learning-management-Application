# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-21 22:27 (UTC+07:00)
- **Nhánh làm việc:** `feature/docs`
- **Phiên hiện tại (2026-11-21 23:40 UTC+07:00 — browser acceptance module DOC):** người duyệt chạy browser acceptance (phucnguyen TEACHER, lớp "Toán" id 446; tiendung STUDENT). **Bug TC-FE-DOC-01-01 (đã giải quyết xong 2 tầng):** (1) upload fail do browser Windows gửi MIME `application/octet-stream` → đã fix `withDocMime` chuẩn hóa MIME theo extension trong `documentService.js` — **retest ĐẠT** (file ở vị trí bình thường upload OK); (2) file 0 byte trên Desktop vẫn fail — backend từ chối **đúng §5.3**, lỗ hổng là UI báo nhầm "Only PDF, DOCX..." → đã thêm check `size === 0` trong `resolveFileSelection` + string `fileEmpty` ("File is empty...") hiện ngay lúc chọn file. Unit test 4/4 pass, `npm run build` PASS. **(3) Bug menu 3 chấm dòng cuối (ảnh e1.png/e2.png):** menu mở xuống bị `.table-card` (`overflow: hidden`) cắt mất Delete ở các dòng cuối → đã sửa `DocumentRowMenu.jsx` tự đo không gian và lật menu lên khi không đủ chỗ dưới. **Cả 3 fix CHƯA COMMIT.** Evidence: [evidence/ui.md#doc-bug-upload-mime-2026-11-21](evidence/ui.md#doc-bug-upload-mime-2026-11-21). Next action: người duyệt retest menu (F5 → 3 chấm dòng cuối) + chạy nốt kịch bản acceptance (student join + tải file → thay file → xóa tài liệu → xóa lớp) → commit cả 3 fix + docs → merge `feature/docs` → main (thủ công).
- **Trạng thái:** Đã bàn giao roadmap, plan, bộ test tham chiếu và quy tắc cập nhật theo phiên. Chưa chạy các kịch bản trên ứng dụng.

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Bằng chứng rà soát và bàn giao bộ kiểm thử](evidence/test-design.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)

## Bàn giao
- SET-01.01: PASS - 2026-11-13 22:25:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0101---phiên-bản-khai-báo](evidence/sprint-1.md#set-0101---phiên-bản-khai-báo)
- SET-01.02: PASS - 2026-11-13 22:28:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0102---đối-chiếu-java--maven](evidence/sprint-1.md#set-0102---đối-chiếu-java--maven)
- SET-01.03: PASS - 2026-11-13 22:32:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0103---đối-chiếu-node--trình-quản-lý-gói](evidence/sprint-1.md#set-0103---đối-chiếu-node--trình-quản-lý-gói)
- SET-01.04: PASS - 2026-11-13 22:35:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0104---kiểm-tra-docker--compose](evidence/sprint-1.md#set-0104---kiểm-tra-docker--compose)
- SET-01.05: PASS - 2026-11-13 22:35:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0105---kiểm-kê-biến-môi-trường--cấu-hình](evidence/sprint-1.md#set-0105---kiểm-kê-biến-môi-trường--cấu-hình)

**SET-01 HOÀN TẤT** — Đủ phiên bản công cụ + giá trị cấu hình (điều kiện hoàn tất case)

- SET-02.01: PASS - 2026-11-13 23:30:00 (UTC+07:00)
- SET-02.02: PASS - 2026-11-13 23:30:00 (UTC+07:00)
- SET-02.03: PASS - 2026-11-13 23:30:00 (UTC+07:00) (DB healthy, container: learnclass-postgres)
- SET-02.04: PASS - 2026-11-13 23:30:00 (UTC+07:00) (11 bảng đã tạo, 15 FK)
- SET-02.05: PASS - 2026-11-13 23:30:00 (UTC+07:00) (dữ liệu persistent sau restart)
  - Evidence: [evidence/sprint-1.md#set-02](evidence/sprint-1.md#set-02)

**SET-02 HOÀN TẤT**

- SET-03.01: PASS - 2026-11-13 23:40:00 (UTC+07:00)
- SET-03.02: PASS - 2026-11-13 23:40:00 (UTC+07:00) (backend port 8080, DB connected, HTTP 401)
- SET-03.03: PASS - 2026-11-13 23:40:00 (UTC+07:00) (npm install + build thành công)
- SET-03.04: PASS - 2026-11-13 23:40:00 (UTC+07:00) (frontend port 5173, proxy OK)
- SET-03.05: PASS - 2026-11-13 23:40:00 (UTC+07:00) (trình tự khởi động đã ghi)
  - Evidence: [evidence/sprint-1.md#set-03](evidence/sprint-1.md#set-03)

**SET-03 HOÀN TẤT**

- UI-01: PASS - 2026-11-14 00:05:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#ui-01](evidence/sprint-1.md#ui-01)
- STO-01: PASS - 2026-11-14 00:05:00 (UTC+07:00) (14 tests pass)
  - Evidence: [evidence/sprint-1.md#sto-01](evidence/sprint-1.md#sto-01)

**UI-01 + STO-01 HOÀN TẤT**

- FE-SET-01 đến FE-QA-01: PASS - 2026-11-14 18:00:00 (UTC+07:00)
  - Hoàn tất toàn bộ prototype UI frontend (Welcome landing page, Auth & Profile với Demo buttons, Classes & Members, Documents, Quizzes có đồng hồ đếm ngược/autosave/tự thu bài, Assignments có nộp bài/thay file/chấm điểm, Progress thống kê tiến độ, System states /403, /404, /demo-states).
  - Tuân thủ nghiêm ngặt DoD: Không icon/glyph (dùng AssetImage), không thêm dependency, toàn bộ hiển thị tiếng Anh qua constants/strings.js, dữ liệu qua mock in-memory DB và 6 domain services async (độ trễ 300-700ms, thực thi quy tắc 409).
  - Đã cập nhật đầy đủ bảng tra code docs/ui-index.md (56 mục) và ghi nhận kết quả kiểm thử trong evidence/ui.md.
  - Evidence: [evidence/ui.md](evidence/ui.md)

**FE-SET-01..FE-QA-01 (UI PROTOTYPE) HOÀN TẤT**

- FE-WEL-07: PASS - 2026-11-15 06:40:00 (UTC+07:00)
  - Hoàn tất gói `ui-testimonials-patch` (`FE-WEL-07` / `FE-D-08`).
  - Tích hợp thành công Testimonials Marquee vào `WelcomePage.jsx` nằm giữa Hero và FeatureSwitcher.
  - 24 testimonial giả định (12 giáo viên, 12 học sinh) không dấu, vòng tròn avatar chữ cái CSS với 4 màu luân phiên, không dùng icon/emoji.
  - 2 hàng cuộn ngược chiều vô tận (120s hàng trên chạy trái, 140s hàng dưới chạy phải), dừng khi hover, hỗ trợ `prefers-reduced-motion` chuyển sang thanh cuộn ngang tĩnh.
  - Cập nhật tài liệu tham chiếu: `Spec.md`, `ui-spec.md`, `ui-sample-content.md`, `plans/ui/fe-wel-07-testimonials.md`, `tests/ui/fe-wel-07.md`, `docs/ui-index.md`, và `evidence/ui.md`.

**FE-WEL-07 (UI TESTIMONIALS PATCH) HOÀN TẤT**

- FE-VIS-01 đến FE-VIS-04: PASS - 2026-11-15 22:56:00 (UTC+07:00)
  - Hoàn tất toàn bộ gói `ui-mockup-patch` (Việc B trong giao-viec-phien-2.md, quyết định `FE-D-09`).
  - Khung ứng dụng mới: Sidebar 240px cố định với điều hướng ngữ cảnh theo lớp, topbar avatar tròn CSS hiển thị chữ cái đầu, các component dùng chung (`PageHeader`, `TabStrip`, `FileChip`, `StatusBadge`), `app.css` không dùng mã hex (100% token CSS).
  - Bám sát bố cục 9 ảnh mockup trong `docs/mockups/` nhưng giữ nguyên bảng màu cam hiện tại trong `tokens.css` (không dùng màu tím).
  - Khớp bố cục các màn hình: Danh sách lớp (`01-class-list.png`), Documents (`02-documents.png`), Soạn assignment (`03-assignment-create-teacher.png`), Nộp assignment (`04-assignment-student.png`), Làm quiz 1 câu/màn hình (`05-quiz-take-student.png`), Chấm bài tự luận (`06-grading-teacher.png`), Kết quả quiz kèm Time taken (`07-results-student.png`), Báo cáo tiến độ (`08-progress-teacher.png`).
  - Đã cập nhật bảng tra `docs/ui-index.md` và bằng chứng `evidence/ui.md`.

**FE-VIS-01..FE-VIS-04 (UI MOCKUP PATCH) HOÀN TẤT**

- ASSETS SYNC: PASS - 2026-11-15 23:18:00 (UTC+07:00)
  - Đã tích hợp và giải nén đủ toàn bộ 13 file SVG mới từ `ui-mockup-patch-assets.zip` vào `public/assets/nav/` (8 icon) và `public/assets/ui/` (5 icon).
  - Kiểm tra hệ thống: 58/58 slot SVG đạt 100% (0 slot thiếu). Toàn bộ biểu tượng trên Sidebar, PageHeader, bảng tài liệu, bài tập, quiz đã hiển thị vector sắc nét, không còn bất kỳ khung nét đứt nào.

Next action: Prototype hoàn chỉnh, sẵn sàng nghiệm thu hoặc kết nối backend API thật.

---

- AU-01 (backend: AU-01.01→01.04 + 01.06, bỏ AU-01.05 frontend): PASS - 2026-11-18 01:13:09 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#au-01](evidence/sprint-1.md#au-01)
  - 25/25 tests pass (`mvn test` BUILD SUCCESS). Curl AC-AU-01 trên backend thật (port 8080): đăng ký hợp lệ → 201 không lộ hash; trùng username (khác hoa/thường) → 400; role sai → 400; confirmPassword sai → 400; thiếu trường → 400 đủ fieldErrors. DB: username lowercase, password_hash BCrypt (`$2a$10$`), token_version=1.

**AU-01 (backend) HOÀN TẤT**

Next action: AU-02 (đăng nhập / JWT)

---

- AU-02 (backend: AU-02.01→02.03, bỏ AU-02.04/02.05 frontend): PASS - 2026-11-18 01:34:58 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#au-02](evidence/sprint-1.md#au-02)
  - 31/31 tests pass (AuthServiceLoginTest 6 mới). Curl AC-AU-02: login hợp lệ → 200 + JWT HS256 claims {userId, username, role, tokenVersion} khớp DB, exp 24h; username hoa/space vẫn login được; sai password và user không tồn tại → 401 AUTH_INVALID cùng một message (không tiết lộ); thiếu trường → 400 fieldErrors. BCryptPasswordEncoder đã tách thành @Bean chung (register + login).

**AU-02 (backend) HOÀN TẤT**

Next action: AU-04 (JWT filter + phân quyền backend)

---

- AU-04 (backend: JWT filter + tokenVersion check + 401/403 JSON chuẩn §10.2): PASS - 2026-11-18 01:55:18 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#au-04](evidence/sprint-1.md#au-04)
  - 39/39 tests pass (7 mới JwtAuthFilterIntegrationTest trên server thật RANDOM_PORT): không token/token rác/sai secret/hết hạn/tokenVersion lệch → 401 UNAUTHORIZED; token hợp lệ → pass filter; register/login public không bị chặn. Curl trên port 8080: chưa chạy (backend đang chạy code cũ, cần restart). TC-AU-04-01 (403 thật): chưa chạy — cần route CL/AS.

**AU-04 (backend) HOÀN TẤT**

Next action: AU-03 (logout bump token_version) + AU-05 (profile) — chạy song song được

---

- AU-03 (backend: logout bump token_version, AU-03.03+03.05): PASS - 2026-11-18 09:33:55 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#au-03-backend](evidence/sprint-1.md#au-03-backend)
  - POST /auth/logout (có JWT) → 200 + token_version 1→2; JWT cũ → 401 ngay; login lại được token mới tokenVersion=2. 4/4 tests pass. AU-03.01/02/04 là frontend.
- AU-05 (backend: GET/PUT /users/me, AU-05.01→03): PASS - 2026-11-18 09:33:55 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#au-05-backend](evidence/sprint-1.md#au-05-backend)
  - GET /users/me trả đúng user hiện tại không hash; PUT chỉ đổi displayName (validate §5.1, trim), username/role trong payload bị bỏ qua. 5/5 tests pass. AU-05.04 là frontend.
  - Tổng mvn test: 48/48 pass. Curl port 8080: chưa chạy (backend code cũ, không restart theo yêu cầu).

**AU-03 + AU-05 (backend) HOÀN TẤT**

Next action: người duyệt browser acceptance (module DOC) → người dùng tự merge feature/docs → main (thủ công) → Sprint 2 QZ-01

## Việc còn lại — phân công cho các phiên sau (cập nhật 2026-11-18)

### Backend (nhánh `feature/AU-backend`)
- **Module AU backend HOÀN TẤT** — AU-01 ✅ AU-02 ✅ AU-03 ✅ AU-04 ✅ AU-05 ✅ AU-06 ✅ (55/55 tests)
- ~~Restart backend port 8080 rồi curl verify live toàn bộ AU~~ **DONE - 2026-11-18 21:35 (UTC+0700)**: backend đã restart với code mới nhất (sau merge UI), curl verify live toàn bộ AU + CL đều đạt — register/login → GET/PUT /users/me → đổi mật khẩu (JWT cũ 401, JWT mới 200) → logout (JWT 401 ngay) → login lại 200; vòng CL: tạo lớp (joinCode) → student join → xóa lớp còn thành viên 409 → rời lớp 200 → xóa lớp rỗng 200. Evidence: [evidence/sprint-1.md#live-curl-sau-merge](evidence/sprint-1.md#live-curl-sau-merge).
- **Module CL backend HOÀN TẤT** — CL-01 ✅ CL-03 ✅ CL-02 ✅ CL-04 ✅ CL-05 ✅ (tạo lớp + join code; tham gia lớp bằng mã; danh sách/chi tiết/sửa lớp; rời lớp/xóa thành viên rule 409; xóa lớp rỗng rule 409 — tổng 94/94 tests, [evidence/sprint-1.md#cl-01-backend](evidence/sprint-1.md#cl-01-backend), [evidence/sprint-1.md#cl-03-backend](evidence/sprint-1.md#cl-03-backend), [evidence/sprint-1.md#cl-02-backend](evidence/sprint-1.md#cl-02-backend), [evidence/sprint-1.md#cl-04-backend](evidence/sprint-1.md#cl-04-backend), [evidence/sprint-1.md#cl-05-backend](evidence/sprint-1.md#cl-05-backend)); **Module DOC backend+frontend HOÀN TẤT — DOC-01..05 ✅** (verify chốt 2026-11-21: mvn test 108/108 × 2 lượt xanh, npm run build PASS, test:documents 3/3 — xem log bàn giao bên dưới). Lưu ý bàn giao Sprint 2: QZ-04/AS-03 phải PESSIMISTIC_WRITE lock dòng class_member trước khi ghi attempt/submission (CL-04.03); DOC-01/QZ-01/AS-01 phải lock dòng classes trước khi insert (CL-05.02).

### Frontend (nay làm trên nhánh `feature/AU-backend` — UI đã merge vào AU ngày 2026-11-18, commit e58f17a; nối API thật, thay mock trong src/services)
- [x] **AU-01.05**: form đăng ký → `POST /api/v1/auth/register`
- [x] **AU-02.04**: form đăng nhập → `POST /api/v1/auth/login`, lưu JWT (`localStorage['jwt']`), trạng thái loading; **AU-02.05**: định tuyến theo role sau login
- [x] **AU-03.01**: khôi phục phiên khi F5 (đối chiếu `GET /users/me`); **AU-03.02**: JWT hết hạn/tokenVersion lệch → dọn phiên về /login (interceptor 401 đã có sẵn trong axios.js)
- [x] **AU-03.04**: nút logout → `POST /auth/logout` rồi xóa token trình duyệt; **AU-05.04**: màn hình hồ sơ → `GET/PUT /users/me` (username/role chỉ đọc)
- [x] **AU-06.04**: form đổi mật khẩu → `PUT /users/me/password` {currentPassword, newPassword, confirmPassword}; chỉ thay token trong localStorage khi nhận 200
- [x] **CL-01.04**: form tạo lớp (modal) → `POST /api/v1/classes` {name, description}; sau 201 làm mới danh sách và hiển thị join code
- [x] **CL-03.04**: form nhập mã tham gia → `POST /api/v1/classes/join` {joinCode}; mã tự trim+uppercase; 200 → làm mới danh sách lớp
- [x] **CL-02.04**: trang danh sách lớp + trang chi tiết theo vai trò → `GET /classes`, `GET /classes/{id}`, `GET /classes/{id}/members` (Teacher), `PUT /classes/{id}` (Teacher, form sửa)
- [x] **CL-04.04**: nút Rời lớp (Student) + nút Xóa thành viên (Teacher) → `POST /classes/{id}/leave`, `DELETE /classes/{id}/members/{studentId}`; 409 MEMBER_HAS_ACTIVITY → toast lý do, giữ nguyên dữ liệu
- [x] **CL-05.03**: hộp thoại xác nhận xóa lớp (Teacher) → `DELETE /classes/{id}`; 200 → làm mới danh sách; 409 CLASS_NOT_EMPTY → hiển thị message liệt kê nhóm còn dữ liệu
- Hợp đồng API đầy đủ: `docs/api.md`; error format §10.2 (interceptor đã khớp)

### Chờ nghiệm thu (đang ghi "Chưa chạy" trong evidence)
- `TC-AU-03-01/02` bản đầy đủ (F5 giữ phiên qua `GET /users/me`, JWT hết hạn/tokenVersion lệch về login qua interceptor 401): đã nối API thật qua FE-API-01 — chờ duyệt trình duyệt

### Chờ duyệt trình duyệt (browser acceptance — người duyệt tự chạy, agent không chạy)
- `TC-FE-DOC-01-01..04`, `TC-FE-VIS-02-03..04` (module DOC, nhánh `feature/docs`): Chưa chạy — chờ người duyệt. Kịch bản: đăng ký tài khoản mới qua UI (DB đang trống 0 dòng, không có tài khoản demo) → Teacher tạo lớp → upload PDF → Student join bằng mã → tải tài liệu → thay file → xóa tài liệu → xóa lớp.
- Sau khi browser acceptance đạt: người dùng tự merge `feature/docs` → main (thủ công — agent không merge), rồi Sprint 2 bắt đầu bằng QZ-01.

### Trước khi merge `feature/AU-backend` → main (cập nhật sau merge UI 2026-11-18)
- ~~Dọn thư mục staging rác~~ **DONE** — thành viên UI đã chuyển vào `frontend/docs/patches/` (Prototype 1.3), `favicon.svg` đã xóa, `frontend/README.md` đã thêm.
- ~~Xóa thư mục `Skills/`~~ **DONE** (commit 4af9d95).
- Còn: nhóm duyệt các sửa đổi đi kèm trong `Spec.md` (FE-D-01..09) và `AGENTS.md` — việc của con người, không giao agent.
- Sau browser acceptance module DOC đạt: người dùng **tự merge `feature/docs` → main (thủ công — agent không merge)**.


---

- AU-06 (backend: PUT /users/me/password — đổi mật khẩu + bump tokenVersion + JWT mới, AU-06.01→03+05): PASS - 2026-11-18 10:36:22 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#au-06-backend](evidence/sprint-1.md#au-06-backend)
  - 55/55 tests pass (7 mới). AC-AU-06/TC-AU-06-01/02: đổi hợp lệ → hash mới + token_version tăng + JWT mới; mật khẩu cũ 401, JWT cũ 401, JWT mới 200 ngay; request sai không đổi gì trong DB. AU-06.04 là frontend (đã ghi vào section "Việc còn lại" phía trên).

---

- CL-01 (backend: POST /classes — tạo lớp + sinh join code, CL-01.01→03+test): PASS - 2026-11-18 14:53:46 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#cl-01-backend](evidence/sprint-1.md#cl-01-backend)
  - 61/61 tests pass (6 mới). AC-CL-01/TC-CL-01-01: Teacher tạo 2 lớp → 2×201, joinCode ^[A-Z0-9]{6}$ khác nhau, teacherId từ phiên; Student → 403; validation §5.1 name/description; không token → 401. CL-01.04 là frontend (đã ghi trong "Việc còn lại").

---

- CL-03 (backend: POST /classes/join — student tham gia lớp bằng mã, CL-03.01→03+test): PASS - 2026-11-18 16:16:58 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#cl-03-backend](evidence/sprint-1.md#cl-03-backend)
  - 68/68 tests pass (7 mới ClassJoinIntegrationTest, chạy 2 lần liên tiếp đều xanh). AC-CL-03/TC-CL-03-01/02: join mã thường → 200, 1 membership, joined_at giờ server; join lặp → 200 idempotent, joinedAt gốc; 2 request đồng thời → đúng 1 membership (uq_class_member, §11 case 1); mã sai định dạng → 400 fieldErrors.joinCode; mã không tồn tại → 404 NOT_FOUND; Teacher → 403 FORBIDDEN; không token → 401. CL-03.04 là frontend (đã ghi trong "Việc còn lại").

**CL-03 (backend) HOÀN TẤT**

Next action: CL-02 (danh sách, chi tiết và sửa lớp — cần CL-01 + CL-03)

---

- CL-02 (backend: GET /classes, GET/PUT /classes/{id}, GET /classes/{id}/members — CL-02.01→03+test): PASS - 2026-11-18 16:53:23 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#cl-02-backend](evidence/sprint-1.md#cl-02-backend)
  - 77/77 tests pass (9 mới ClassViewsIntegrationTest, chạy 2 lần liên tiếp đều xanh). AC-CL-02/TC-CL-02-01: Teacher thấy lớp sở hữu kèm joinCode; Student thấy lớp đã join kèm joinedAt nhưng KHÔNG joinCode (U-14); members chỉ Teacher chủ lớp; PUT chỉ chủ lớp, validation như CL-01. **TC-AU-04-01 ĐẠT tại đây**: Teacher/Student ngoài lớp → 403 FORBIDDEN, không trả dữ liệu lớp (test outsiderGets403_andNoClassData_TC_AU_04_01) — đã xóa khỏi mục "Chờ nghiệm thu". CL-02.04 là frontend (đã ghi trong "Việc còn lại").

**CL-02 (backend) HOÀN TẤT**

Next action: CL-04 (rời lớp và xóa thành viên)

---

- CL-05 (backend: DELETE /classes/{id} — xóa lớp rỗng, 409 CLASS_NOT_EMPTY nếu còn dữ liệu, CL-05.01/02/04+test): PASS - 2026-11-18 21:19:28 (UTC+0700)
  - Evidence: [evidence/sprint-1.md#cl-05-backend](evidence/sprint-1.md#cl-05-backend)
  - 94/94 tests pass (9 mới ClassDeleteIntegrationTest, chạy 2 lần liên tiếp đều xanh). AC-CL-05/TC-CL-05-01: lớp rỗng → 200 + hard delete; còn member/document/quiz DRAFT/assignment DRAFT → 409 liệt kê đủ lý do, không cascade (dữ liệu phụ thuộc còn nguyên 100%); Teacher ngoài lớp/Student → 403; lớp không tồn tại → 404; không token → 401. Cơ chế khóa (PESSIMISTIC_WRITE trên dòng classes + đếm lại 4 nhóm trong transaction) đã ghi javadoc — bàn giao Sprint 2 cho DOC-01/QZ-01/AS-01. Ca cạnh tranh thật: chưa chạy — chờ DOC-01/QZ-01/AS-01. CL-05.03 là frontend (đã ghi trong "Việc còn lại").

**CL-05 (backend) HOÀN TẤT — MODULE CL BACKEND HOÀN TẤT**

Next action: người duyệt browser acceptance (module DOC) → người dùng tự merge feature/docs → main (thủ công) → Sprint 2 QZ-01

---

- FE-API-01 (frontend: nối API thật cho 10 task AU/CL trong "Việc còn lại"): PASS - 2026-11-18 23:23:43 (UTC+0700)
  - Evidence: [evidence/ui.md#fe-api-01](evidence/ui.md#fe-api-01)
  - Files đổi (chỉ trong frontend/src): api/axios.js (interceptor chuẩn hóa lỗi §10.2 lên err.status/err.code/err.fieldErrors; 401 dọn cả learnclass_auth_user), services/authService.js (login/register/fetchMe/initSession/updateProfile/changePassword/logout gọi API thật, key localStorage giữ nguyên jwt + learnclass_auth_user; loginAs chỉ còn là login thật với mật khẩu demo cho trang /demo-states), services/classService.js (đủ endpoint CL, adapt joinCode→code, student không nhận code theo U-14), context/ToastContext.jsx (fix chữ ký showToast nhận cả object lẫn (type,message)), App.jsx (gate sessionReady + initSession khôi phục phiên khi F5 — AU-03.01), routes.jsx (xóa route /login/demo), components/Layout.jsx (logout await POST /auth/logout rồi mới navigate — AU-03.04), components/class/MembersTab.jsx (removeMember truyền id số), pages Login/Register/Profile/ClassList/ClassDetail/DemoStates (xóa demo login buttons, map fieldErrors từ backend, modal tạo lớp hiển thị join code sau 201, 409 hiện message qua toast), constants/strings.js (placeholder + message mới khớp Spec §5.1).
  - npm run build: PASS 2 lần (170 modules). Không start/restart server nào (8080/5173 là của người dùng). Không commit/push.
  - KHÔNG đụng: documentService, quizService, assignmentService, progressService, notificationService, overviewService, streamService, mock/db.js — các tab Documents/Quizzes/Assignments/Progress trong ClassDetail vẫn mock (chờ DOC/QZ/AS backend).
  - Browser acceptance (đăng ký → F5 giữ phiên → tạo lớp → join → rời lớp): Chưa chạy — chờ người duyệt trên trình duyệt. TC-AU-03-01/02 chuyển sang "chờ duyệt trình duyệt".

**FE-API-01 HOÀN TẤT** — 10 task AU/CL frontend đã nối API thật

Next action: người duyệt browser acceptance (module DOC) → người dùng tự merge feature/docs → main (thủ công) → Sprint 2 QZ-01

---

- DOC-01 (backend+frontend: POST /classes/{id}/documents multipart — validate pdf/docx/txt ≤10MB, 201 + bản ghi DB + file vật lý, 413 khi quá 10MB, 400/401/403): PASS - 2026-11-21 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#doc-01-nghiệm-thu-tiếp-tục-2026-11-21-0857](evidence/sprint-1.md#doc-01-nghiệm-thu-tiếp-tục-2026-11-21-0857)
- DOC-02 (backend+frontend: GET danh sách tài liệu theo quyền — owner/member, newest-first (createdAt DESC), không lộ storedFilePath; 403 ngoài lớp, 404 lớp không tồn tại): PASS - 2026-11-21 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#doc-02-nghiệm-thu-2026-11-21-0905](evidence/sprint-1.md#doc-02-nghiệm-thu-2026-11-21-0905)
- DOC-03 (backend+frontend: GET /documents/{id}/download — stream octet-stream, Content-Disposition UTF-8 filename*, đúng bytes; 403 ngoài lớp, 401, 404): PASS - 2026-11-21 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#doc-03-nghiệm-thu-2026-11-21-0910](evidence/sprint-1.md#doc-03-nghiệm-thu-2026-11-21-0910)
- DOC-04 (backend+frontend: PUT /documents/{id} atomic replace — metadata-only giữ file cũ; thay file hợp lệ ghi file mới + xóa file cũ sau commit; file mới lỗi (.exe) → 400 và giữ nguyên file cũ): PASS - 2026-11-21 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#doc-04-nghiệm-thu-2026-11-21-0914](evidence/sprint-1.md#doc-04-nghiệm-thu-2026-11-21-0914)
- DOC-05 (backend+frontend: DELETE /documents/{id} — xóa bản ghi DB trong transaction rồi xóa file vật lý sau commit; download ID cũ 404; DELETE class khi còn document vẫn 409): PASS - 2026-11-21 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#doc-05-nghiệm-thu-2026-11-21-0918](evidence/sprint-1.md#doc-05-nghiệm-thu-2026-11-21-0918)
  - Verify chốt toàn module (sau commit DOC-01→05, đã xóa import trùng trong DocumentService.java): `mvn test` 2 lượt liên tiếp **108/108 PASS**, `npm run build` PASS, `npm run test:documents` 3/3. Evidence: [evidence/sprint-1.md#doc-verify-chốt-2026-11-21](evidence/sprint-1.md#doc-verify-chốt-2026-11-21)

**MODULE DOC (backend + frontend) HOÀN TẤT — automated acceptance ĐẠT; browser acceptance (TC-FE-DOC-01-01..04, TC-FE-VIS-02-03..04) còn chờ người duyệt chạy**

Next action: người duyệt browser acceptance (đăng ký → tạo lớp → upload PDF → student join + tải → thay file → xóa tài liệu → xóa lớp) → người dùng tự merge feature/docs → main (thủ công) → Sprint 2 QZ-01
