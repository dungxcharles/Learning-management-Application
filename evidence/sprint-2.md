# Sprint 2 — Bằng chứng và kết quả

Thêm mục mới ở **cuối** file cho mỗi phiên, giữ mục cũ. Theo mẫu trong [TEAMWORK.md](../TEAMWORK.md).

---

## QZ-01.01 — Ánh xạ Quiz theo lớp và trạng thái DRAFT

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 17:46 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-01` / `QZ-01.01` (Ánh xạ entity `Quiz` theo bảng `quiz` trong `schema.sql`, quan hệ lớp `class_id` và trạng thái khởi tạo `DRAFT`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizStatus.java` (`DRAFT`, `PUBLISHED`)
  - `backend/src/main/java/com/learnclass/quiz/Quiz.java` (entity 1:1 với bảng `quiz`, `status` mặc định `DRAFT`, `shuffleQuestions`/`shuffleOptions` mặc định `false`, các trường tùy chọn nullable)
  - `backend/src/main/java/com/learnclass/quiz/QuizRepository.java` (`findByClassIdOrderByCreatedAtDescIdDesc`, `findByClassIdAndStatusOrderByCreatedAtDescIdDesc`, `findByIdAndClassId`, `countByClassId`, `lockById`)
  - `backend/src/test/java/com/learnclass/quiz/QuizEntityMappingTest.java` (3 integration tests)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-01`, `AC-QZ-01`, `§8.1`, `§8.2` và `backend/src/main/resources/schema.sql`.
  - Lệnh: `mvn -f backend/pom.xml test` trên PostgreSQL 16 (`learnclass-postgres`, `localhost:5432`, `ddl-auto: validate`).
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hibernate `ddl-auto: validate` khớp bảng `quiz`; lưu Quiz nháp mặc định `DRAFT` với quan hệ `class_id`; FK từ chối `class_id` không tồn tại; query theo lớp trả đúng thứ tự `createdAt DESC, id DESC` và lọc đúng `status`; không hồi quy 108 test Sprint 1.
  - Thực tế: `mvn -f backend/pom.xml test` **111/111 PASS** (108 cũ + 3 mới trong `QuizEntityMappingTest`, 0 failures, 0 errors, 0 skipped — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-01.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `TC-QZ-01-01` (nghiệm thu đầy đủ qua REST API cho Teacher/Student): **Chưa chạy** — cần các endpoint ở `QZ-01.02` (`POST /classes/{id}/quizzes`) và `QZ-01.03` (tách truy vấn Teacher/Student).
  - Điều kiện tiếp tục: Người phụ trách duyệt `QZ-01.01` và cho phép triển khai `QZ-01.02`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizEntityMappingTest.txt`.

---

## QZ-01.02 — Chốt payload nháp và kiểm tiêu đề (`POST /api/v1/classes/{id}/quizzes`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 17:51 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-01` / `QZ-01.02` (Chốt payload tạo Quiz nháp, validation `title` 3–200 sau trim, cho phép lưu không có hạn/thời lượng/câu hỏi, lock dòng `classes` theo bàn giao `CL-05.02`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/dto/CreateQuizRequest.java`
  - `backend/src/main/java/com/learnclass/quiz/dto/QuizResponse.java`
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (`createDraft` với `classRepository.lockById` `PESSIMISTIC_WRITE`, kiểm chủ lớp `403/404`, validate `title`/`description`/`timeLimit`, luôn lưu trạng thái `DRAFT`)
  - `backend/src/main/java/com/learnclass/quiz/QuizController.java` (`POST /classes/{classId}/quizzes` → `201 Created`)
  - `backend/src/test/java/com/learnclass/quiz/QuizCreateDraftIntegrationTest.java` (6 integration tests trên server thật `RANDOM_PORT`, gồm empty/null body và các biên hợp lệ title 3/200, description 5000, timeLimit 1/180)
  - `docs/api.md` (bổ sung mô tả hợp đồng payload/response cho `POST /classes/{id}/quizzes`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `§5.1`, `QZ-01`, `AC-QZ-01`, `§10.2`, `CL-05.02` và `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên PostgreSQL 16 (`learnclass-postgres`, `localhost:5432`).
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Teacher chủ lớp lưu được Quiz nháp chỉ với `title` (không có `deadline`, `timeLimit`, `description`, câu hỏi), với đầy đủ trường tùy chọn và tại các biên hợp lệ (title 3/200, description 5000, timeLimit 1/180) → `201 Created`, `status = DRAFT`; body rỗng/null hoặc lỗi nhập liệu trả `400 VALIDATION_ERROR` kèm `fieldErrors` và không ghi DB; không token `401`, Student/Teacher khác `403`, lớp không tồn tại `404`; Quiz nháp chặn `DELETE /classes/{id}` với `409 CLASS_NOT_EMPTY`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **117/117 PASS** (111 cũ + 6 mới `QuizCreateDraftIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-01.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `TC-QZ-01-01` (Teacher xem/mở sửa và Student không thấy hoặc mở được bản nháp): **Chưa chạy đủ** — cần tách truy vấn `GET` theo vai trò ở `QZ-01.03`.
  - Điều kiện tiếp tục: Người phụ trách duyệt `QZ-01.02` và cho phép triển khai `QZ-01.03`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizCreateDraftIntegrationTest.txt`.

---

## QZ-01.03 — Tách truy vấn Teacher và Student (`GET /classes/{id}/quizzes`, `GET /quizzes/{id}`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 18:01 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-01` / `QZ-01.03` (Tách truy vấn danh sách và chi tiết Quiz theo vai trò; mọi route phía Student lọc bỏ `DRAFT` trước khi trả dữ liệu).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (thêm `listByClass`, `getDetail`, inject `ClassMemberRepository`; Teacher chủ lớp thấy cả `DRAFT`/`PUBLISHED`; Student thành viên chỉ thấy `PUBLISHED` ở tầng query và nhận `404` khi mở trực tiếp `DRAFT`; ngoài lớp/vai trò sai nhận `403`)
  - `backend/src/main/java/com/learnclass/quiz/QuizController.java` (thêm `GET /classes/{classId}/quizzes` và `GET /quizzes/{quizId}`)
  - `backend/src/test/java/com/learnclass/quiz/QuizReadVisibilityIntegrationTest.java` (4 integration tests trên server thật `RANDOM_PORT`: list theo role + thứ tự giảm dần + không lẫn lớp, detail Teacher/Student + chặn Student mở `DRAFT`, kiểm quyền `401`/`403`/`404` không lộ dữ liệu)
  - `docs/api.md` (bổ sung mô tả hợp đồng `GET /classes/{id}/quizzes` và `GET /quizzes/{id}`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-01`, `AC-QZ-01`, `AC-AU-04`, `§4.2`, `§10.2` và `TC-QZ-01-01`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên PostgreSQL 16 (`learnclass-postgres`, `localhost:5432`).
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Teacher chủ lớp thấy cả `DRAFT` và `PUBLISHED` theo thứ tự `createdAt DESC, id DESC` và mở được chi tiết cả hai; Student thành viên chỉ thấy `PUBLISHED` trong danh sách, mở `PUBLISHED` trả `200`, mở trực tiếp `DRAFT` trả `404` không lộ dữ liệu; chưa đăng nhập `401`, Teacher khác / Student ngoài lớp `403`, lớp/Quiz không tồn tại `404`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **121/121 PASS** (117 cũ + 4 mới `QuizReadVisibilityIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-01.03`: **PASS · Đạt** (phần backend `QZ-01` và `TC-QZ-01-01` về tạo/xem/chặn `DRAFT` đã kiểm chứng).
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-01.04` (nối form tạo và danh sách Quiz của Teacher trên frontend với API thật): chưa triển khai — chờ duyệt bước tiếp theo.
  - Lưu ý: Lọc Quiz đã quá hạn với học sinh vào lớp muộn (`joined_at <= deadline`) thuộc `CL-06` sau khi có `QZ-04`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizReadVisibilityIntegrationTest.txt`.

---

## QZ-01.04 — Nối form tạo và danh sách Quiz của Teacher (Frontend)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 18:09 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-01` / `QZ-01.04` (Nối `quizService.getQuizzes`, `getQuizById`, `createQuiz` và `QuizzesTab` với API thật `GET/POST /api/v1/classes/{id}/quizzes`, `GET /api/v1/quizzes/{id}`).
- **Đầu ra / file liên quan:**
  - `frontend/src/services/quizService.js` (nối `getQuizzes`, `getQuizById`, `createQuiz` qua shared Axios client; adapter `adaptQuiz` cấp giá trị mặc định an toàn `questions: []`, `attemptCount: 0`, `isLocked: false`, `studentStatus`, `deadline: null`, `timeLimit: null` cho tới khi `QZ-02..QZ-04` bổ sung; giữ nguyên các hàm mock còn lại)
  - `frontend/src/components/class/QuizzesTab.jsx` (cho phép lưu `DRAFT` chỉ với `title` 3–200 ký tự mà không bắt buộc `deadline`, `timeLimit` hay câu hỏi; chỉ bắt buộc đầy đủ khi bấm `Save & Publish`; hiển thị an toàn `No deadline` / `No time limit` khi `null`; ánh xạ lỗi backend sang thông báo tiếng Anh `STRINGS.quizzes.errors`)
  - `frontend/src/constants/strings.js` (bổ sung chuỗi tiếng Anh `noDeadline`, `noTimeLimit`, `createSuccess`, `publishSuccess`, `errors.titleInvalid`, `descriptionTooLong`, `loadFailed`, `saveFailed`, `forbidden`)
  - `docs/ui-index.md` (cập nhật cột Step cho `QuizzesTab.jsx`, `services/quizService.js`, `STRINGS.quizzes` sang `QZ-01.04`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Lệnh: `npm --prefix frontend run build`
  - Lệnh: `npm --prefix frontend run test:documents`
  - Lệnh: `git diff --check`
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Build frontend xanh không lỗi, không thêm dependency, không thêm icon, chữ hiển thị tiếng Anh; unit test sẵn có không hồi quy.
  - Thực tế: `npm --prefix frontend run build` **PASS** (Vite 5.4.21, 171 modules, 1.37s); `test:documents` **4/4 PASS**; `git diff --check` **PASS**.
  - Trạng thái step `QZ-01.04`: **PASS · Đạt (automated build)**.
  - Trạng thái cả case `QZ-01`: **Chưa chốt PASS — đang chờ nghiệm thu trình duyệt `TC-QZ-01-01`**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Browser acceptance trên UI thật cho `TC-QZ-01-01` (Teacher tạo Quiz nháp chỉ với tiêu đề, thấy trong danh sách lớp; Student cùng lớp không thấy và không mở trực tiếp được): **Chưa chạy — đang chờ người phụ trách xác nhận kết quả trên trình duyệt**.
  - Lưu ý: `updateQuiz` / `publishQuiz` / `deleteQuiz` trong `quizService.js` vẫn giữ mock và sẽ được nối API thật ở `QZ-02`, `QZ-03`, `QZ-11`.
  - **Các điểm tồn đọng từ prototype ghi nhận chuyển bước sau (Deferred issues):**
    1. `QuizzesTab.jsx` (`openEditEditor`): `new Date(quiz.deadline).toISOString().slice(0, 16)` đưa timestamp UTC vào `<input type="datetime-local">` (vốn đọc theo giờ local GMT+7) — không ảnh hưởng tạo draft không deadline ở `QZ-01`, cần sửa khi chỉnh deadline ở **`QZ-02` / `QZ-03` / `QZ-11`**.
    2. `QuizzesTab.jsx` (`removeQuestion`): điều kiện `if (questions.length <= 1)` chặn xóa về 0 câu hỏi nếu Teacher lỡ bấm thêm câu khi đang soạn nháp — cần nới lỏng khi làm trình soạn câu hỏi ở **`QZ-02.04`**.
  - Điều kiện tiếp tục: Người phụ trách chạy kiểm tra trình duyệt `TC-QZ-01-01` và xác nhận kết quả trước khi chốt `QZ-01` PASS và chuyển sang **`QZ-02.01`**.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** Output `vite build` (171 modules, `dist/assets/index-BF9XOjyp.js`) và `mvn clean test` (121/121 ở `QZ-01.03`).
