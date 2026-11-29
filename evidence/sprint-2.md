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

---

## QZ-01 — Nghiệm thu trình duyệt `TC-QZ-01-01` (ĐÓNG CASE)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 18:28 (UTC+07:00), nhánh `feature/quiz` (chưa commit), người duyệt tự kiểm trên trình duyệt.
- **Kết quả:** Người duyệt xác nhận `TC-QZ-01-01` **PASS** trên ứng dụng thật và duyệt đóng case `QZ-01`.
- **Trạng thái case `QZ-01` (`QZ-01.01`..`QZ-01.04`):** **PASS · Đạt**.

---

## QZ-02.01 — Ánh xạ `Question` & `QuestionOption` và tách Test DB (`learnclass_test`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 18:47 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-02` / `QZ-02.01` (Ánh xạ entity `Question`, `QuestionOption` và repository theo `question`, `question_option` trong `schema.sql`) + tách database test `learnclass_test` trong container `learnclass-postgres` để cô lập hoàn toàn khỏi dev DB `learnclass`.
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/Question.java`
  - `backend/src/main/java/com/learnclass/quiz/QuestionOption.java`
  - `backend/src/main/java/com/learnclass/quiz/QuestionRepository.java`
  - `backend/src/main/java/com/learnclass/quiz/QuestionOptionRepository.java`
  - `backend/src/test/java/com/learnclass/quiz/QuestionEntityMappingTest.java` (3 integration tests: `order_index ASC`, phạm vi quiz/option, FK, `ON DELETE CASCADE`)
  - `backend/src/test/resources/application.properties` (trỏ `spring.datasource.url` sang `${TEST_DB_NAME:learnclass_test}`, `spring.sql.init.mode=always`, và cô lập `app.storage.dir=./target/test-uploads` khỏi `backend/uploads/`, kế thừa toàn bộ cấu hình khác từ `application.yml`)
  - `README.md` (ghi hướng dẫn 1 lệnh tạo `learnclass_test` cho các thành viên)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Khởi tạo DB `learnclass_test` trong `learnclass-postgres`.
  - Lệnh: `mvn -f backend/pom.xml clean test` (lượt 1) và `mvn -f backend/pom.xml test` (lượt 2 liên tiếp) trên `learnclass_test`.
  - Đối chiếu `pg_stat_database` (`tup_inserted`, `tup_updated`, `tup_deleted`) giữa `learnclass` và `learnclass_test` trước/sau 2 lượt chạy.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Cả 2 lượt full suite xanh `124/124 PASS`; `learnclass` dev DB không bị thay đổi.
  - Thực tế:
    - Lượt 1 (`mvn clean test`): **124/124 PASS** (0 failures, 0 errors — `BUILD SUCCESS`, `ddl-auto: validate` PASS trên `learnclass_test`).
    - Lượt 2 (`mvn test`): **124/124 PASS** (0 failures, 0 errors — `BUILD SUCCESS`).
    - Cô lập DB (`pg_stat_database`): `learnclass` giữ nguyên tuyệt đối (`tup_inserted=4417`, `tup_updated=267`, `tup_deleted=3527` trước và sau — 0 ghi/sửa/xóa); toàn bộ hoạt động test chạy trên `learnclass_test` (`tup_inserted=1541`, `tup_updated=108`, `tup_deleted=646`).
    - `git diff --check`: **PASS**.
  - Trạng thái step `QZ-02.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `TC-QZ-02-01` / `TC-QZ-02-02` qua REST API và giao diện: **Chưa chạy** — cần các endpoint soạn đề ở `QZ-02.02`, kiểm khóa ở `QZ-02.03` và nối UI ở `QZ-02.04`.
  - Điều kiện tiếp tục: Người phụ trách review và duyệt `QZ-02.01` trước khi triển khai `QZ-02.02`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuestionEntityMappingTest.txt`.

---

## QZ-02.02 — Chốt thao tác ghi cho trình soạn đề (`GET/PUT /api/v1/quizzes/{id}/questions`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 19:20 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-02` / `QZ-02.02` (Chốt thao tác ghi bulk câu hỏi/lựa chọn cho trình soạn đề: 4 lựa chọn, 1 đáp án đúng, nội dung theo §5.1).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/dto/QuestionOptionRequest.java`
  - `backend/src/main/java/com/learnclass/quiz/dto/QuestionRequest.java`
  - `backend/src/main/java/com/learnclass/quiz/dto/UpdateQuestionsRequest.java`
  - `backend/src/main/java/com/learnclass/quiz/dto/QuestionOptionResponse.java`
  - `backend/src/main/java/com/learnclass/quiz/dto/QuestionResponse.java`
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (thêm `getQuestionsForTeacher` và `replaceQuestions`: lock `quiz` bằng `PESSIMISTIC_WRITE`, kiểm chủ lớp `403/404`, validate `questions` không null, mỗi câu 1–2000 ký tự sau trim, đúng 4 lựa chọn 1–500 ký tự, đúng 1 `isCorrect = true`; thay thế nguyên tử trong 1 transaction; cho phép `questions: []` trên `DRAFT`, từ chối `400 VALIDATION_ERROR` khi `PUBLISHED` để giữ bất biến ≥1 câu hỏi của `QZ-03`/`QZ-09`)
  - `backend/src/main/java/com/learnclass/quiz/QuizController.java` (thêm `GET /quizzes/{quizId}/questions` và `PUT /quizzes/{quizId}/questions`)
  - `backend/src/test/java/com/learnclass/quiz/QuizQuestionsIntegrationTest.java` (5 integration tests: thêm/sửa/xóa `TC-QZ-02-01`, lỗi validation `400` giữ nguyên dữ liệu cũ, biên hợp lệ 2000/500 ký tự, kiểm quyền `401`/`403`/`404`, và chặn `questions: []` trên Quiz `PUBLISHED`)
  - `docs/api.md` (bổ sung mô tả hợp đồng `GET/PUT /quizzes/{id}/questions`, gồm quy tắc `PUBLISHED` phải giữ ≥1 câu hỏi)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-02`, `§5.1`, `§10.2`, `TC-QZ-02-01` và `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Teacher chủ lớp thêm/sửa/xóa câu hỏi giữ đúng nội dung, `orderIndex` và 4 lựa chọn; `questions: []` hợp lệ trên `DRAFT` nhưng trả `400 VALIDATION_ERROR` trên `PUBLISHED` và giữ nguyên câu hỏi cũ; payload sai trả `400 VALIDATION_ERROR` kèm `fieldErrors` theo chỉ số câu và giữ nguyên câu hỏi cũ; Student/Teacher khác nhận `403`, không token `401`, Quiz không tồn tại `404`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **129/129 PASS** (124 cũ + 5 mới `QuizQuestionsIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-02.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-02.03` (kiểm trạng thái khóa trả `409` khi Quiz đã có ≥1 `quiz_attempt` tại điểm ghi): chưa triển khai — chờ duyệt bước tiếp theo.
  - `QZ-02.04` (nối giao diện soạn đề frontend): chưa triển khai.
  - Điều kiện tiếp tục: Người phụ trách review và duyệt `QZ-02.02` trước khi triển khai `QZ-02.03`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizQuestionsIntegrationTest.txt`.

---

## QZ-02.03 — Kiểm quyền và khóa ghi câu hỏi khi đã có Attempt (`409 QUIZ_LOCKED`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 19:36 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-02` / `QZ-02.03` (Bảo vệ điểm ghi câu hỏi `PUT /api/v1/quizzes/{id}/questions` dưới khóa `PESSIMISTIC_WRITE` trên dòng `quiz`, từ chối `409 QUIZ_LOCKED` khi đã có ≥1 bản ghi `quiz_attempt`, sẵn sàng đồng bộ với `QZ-04` và tái sử dụng cho `QZ-11`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (inject `JdbcTemplate`, thêm `requireUnlockedForStructureEdit(quizId)` gọi ngay sau `quizRepository.lockById` + `requireOwner` trong `replaceQuestions`; trả `409 QUIZ_LOCKED` nếu có ≥1 `quiz_attempt`, giữ nguyên câu hỏi hiện hành; ghi rõ bàn giao `QZ-04` phải khóa dòng `quiz` bằng `lockById` trước khi insert `quiz_attempt` theo §11 case 3)
  - `backend/src/test/java/com/learnclass/quiz/QuizQuestionsIntegrationTest.java` (thêm `replaceQuestions_whenQuizHasAttempt_returns409QuizLocked_andPreservesQuestions`: xác minh Quiz `PUBLISHED` có 0 attempt vẫn sửa được `200`, khi có 1 `quiz_attempt` thì `PUT` trả `409 QUIZ_LOCKED`, `GET` vẫn trả `200` và dữ liệu cũ giữ nguyên 100%)
  - `docs/api.md` (cập nhật mô tả khóa `PESSIMISTIC_WRITE` và mã lỗi `409 QUIZ_LOCKED` cho `PUT /quizzes/{id}/questions`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-02`, `QZ-11`, `§5.4`, `§11` case 3 và `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Quiz `PUBLISHED` với 0 attempt cho phép sửa câu hỏi (`200`); khi có ≥1 `quiz_attempt` thì `PUT /quizzes/{id}/questions` bị từ chối `409 QUIZ_LOCKED` và không làm thay đổi câu hỏi/lựa chọn hiện có; `GET /quizzes/{id}/questions` vẫn hoạt động cho Teacher chủ lớp.
  - Thực tế: `mvn -f backend/pom.xml clean test` **130/130 PASS** (129 cũ + 1 mới trong `QuizQuestionsIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-02.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Ca cạnh tranh thật (§11 case 3: Teacher bấm lưu câu hỏi đúng lúc Student bấm bắt đầu Quiz): **Chưa chạy** — cần luồng `POST /quizzes/{id}/attempts` ở `QZ-04` (phải cùng khóa `quizRepository.lockById`).
  - `QZ-02.04` (nối giao diện soạn đề frontend `QuizzesTab` + `quizService` với kiểm lỗi từng câu): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizQuestionsIntegrationTest.txt`.

---

## QZ-02.04 — Nối giao diện soạn đề với kiểm lỗi từng câu (Frontend)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 19:47 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-02` / `QZ-02.04` (Nối trình soạn câu hỏi `QuizzesTab` + `quizService` với API thật `GET/PUT /api/v1/quizzes/{id}/questions`, kiểm lỗi từng câu, xử lý `409 QUIZ_LOCKED` và giải quyết 2 deferred items từ `QZ-01.04`).
- **Đầu ra / file liên quan:**
  - `frontend/src/services/quizService.js` (thêm `adaptQuestion`, `getQuestions(quizId)` → `GET /quizzes/{id}/questions`, `saveQuestions(quizId, questions)` → `PUT /quizzes/{id}/questions`)
  - `frontend/src/components/class/QuizzesTab.jsx`:
    - `openEditEditor`: nạp câu hỏi thật từ `GET /quizzes/{id}/questions` (kèm trạng thái `questionsLoading`); sửa lỗi lệch UTC→`datetime-local` bằng `toDatetimeLocal(iso)` (đóng deferred item từ `QZ-01.04`).
    - `removeQuestion`: cho phép xóa về `0` câu hỏi khi soạn `DRAFT` / tạo mới (đóng deferred item từ `QZ-01.04`); chỉ giữ ≥1 câu khi chỉnh Quiz đã `PUBLISHED`.
    - Kiểm lỗi từng câu (`questionErrors[qIdx]` hiển thị `<FieldError>` ngay trong từng thẻ câu hỏi) ở cả client lẫn ánh xạ từ `fieldErrors` backend (`questions[i].*`).
    - Luồng lưu sạch: tạo mới gọi `POST /classes/{id}/quizzes` → `setEditingQuiz(created)` ngay lập tức (tránh tạo trùng bản nháp nếu `saveQuestions` gặp lỗi mạng tạm thời rồi bấm thử lại) → `PUT /quizzes/{id}/questions` (nếu có câu hỏi); sửa quiz hiện có gọi `PUT /quizzes/{id}/questions` (không gọi `PUT /quizzes/{id}` chưa tồn tại — dành cho `QZ-03`/`QZ-11`).
    - Xử lý `409 QUIZ_LOCKED`: hiện thông báo tiếng Anh `STRINGS.quizzes.errors.lockedEditing`, chuyển editor sang trạng thái khóa và tự refresh danh sách + câu hỏi từ server.
  - `frontend/src/constants/strings.js` (bổ sung chuỗi tiếng Anh `questionsSaved`, `errors.needQuestionsPublished`, `questionContentInvalid`, `optionContentInvalid`, `questionsLoadFailed`)
  - `docs/ui-index.md` (cập nhật cột Step cho `QuizzesTab.jsx`, `services/quizService.js`, `STRINGS.quizzes` sang `QZ-02.04`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Lệnh: `npm --prefix frontend run build`
  - Lệnh: `npm --prefix frontend run test:documents`
  - Lệnh: `git diff --check`
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Build frontend xanh, không thêm dependency/icon, toàn bộ chữ tiếng Anh, unit test sẵn có không hồi quy.
  - Thực tế: `npm --prefix frontend run build` **PASS** (Vite 5.4.21, 171 modules, 1.05s); `test:documents` **4/4 PASS**; `git diff --check` **PASS**.
  - Trạng thái step `QZ-02.04`: **PASS · Đạt (automated build)**.
  - Trạng thái cả case `QZ-02`: **Chưa chốt PASS — đang chờ nghiệm thu trình duyệt `TC-QZ-02-01`**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Browser acceptance `TC-QZ-02-01` (Teacher thêm, sửa, xóa câu hỏi 4 lựa chọn + 1 đáp án đúng, F5 kiểm tra giữ đúng thứ tự và nội dung): **Chưa chạy — chờ người phụ trách kiểm tra trên trình duyệt**.
  - Lưu ý: `PUT /quizzes/{id}` (sửa metadata) và `POST /quizzes/{id}/publish` (giao bài) thuộc `QZ-03` / `QZ-11`.
  - **Deferred issue ghi nhận cho `QZ-03`:** `QuizResponse` từ `GET /classes/{id}/quizzes` chưa có trường `questionCount`, nên sau khi reload, dòng danh sách tạm hiển thị `0 questions` cho tới khi mở editor (`GET /quizzes/{id}/questions`) — bổ sung `questionCount` vào `QuizResponse` và `QuizzesTab` ở **`QZ-03`**.
  - Bàn giao `QZ-04`: `POST /quizzes/{id}/attempts` phải khóa `quizRepository.lockById(quizId)` trong cùng transaction trước khi insert `quiz_attempt` và chuyển `requireUnlockedForStructureEdit` sang `QuizAttemptRepository`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** Output `vite build` (171 modules, `dist/assets/index-C_1iqXR6.js`) và `mvn clean test` (130/130 ở `QZ-02.03`).

---

## QZ-02 — Nghiệm thu trình duyệt `TC-QZ-02-01` (ĐÓNG CASE)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:02 (UTC+07:00), nhánh `feature/quiz`, người duyệt tự kiểm trên trình duyệt.
- **Kết quả:** Người duyệt xác nhận `TC-QZ-02-01` **PASS** trên ứng dụng thật (ghi nhận mục `questionCount` trên dòng danh sách chuyển sang `QZ-03`) và duyệt đóng case `QZ-02`.
- **Trạng thái case `QZ-02` (`QZ-02.01`..`QZ-02.04`):** **PASS · Đạt**.

---

## QZ-03.01 — Kiểm chủ lớp và trạng thái nháp (`POST /api/v1/quizzes/{id}/publish`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:03 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-03` / `QZ-03.01` (Dựng cổng kiểm chủ lớp và trạng thái `DRAFT` cho `POST /api/v1/quizzes/{id}/publish` dưới khóa `PESSIMISTIC_WRITE` trên dòng `quiz`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (thêm `publish(Long quizId)` và `loadDraftForPublish(Long quizId)`: `lockById` → `404` nếu thiếu, `requireOwner` → `403` nếu không phải Teacher chủ lớp, `status != DRAFT` → `409 QUIZ_ALREADY_PUBLISHED`; giữ trạng thái `DRAFT` chờ `QZ-03.02`..`QZ-03.04` bổ sung validation và chuyển sang `PUBLISHED`)
  - `backend/src/main/java/com/learnclass/quiz/QuizController.java` (thêm `POST /quizzes/{quizId}/publish`)
  - `backend/src/test/java/com/learnclass/quiz/QuizPublishIntegrationTest.java` (3 integration tests: `401`/`403`/`404` access control, `409 QUIZ_ALREADY_PUBLISHED` khi Quiz đã giao, `200` vượt cổng kiểm hợp lệ đối với Teacher chủ lớp trên Quiz `DRAFT`)
  - `docs/api.md` (bổ sung mô tả cổng kiểm quyền và `409 QUIZ_ALREADY_PUBLISHED` của `POST /quizzes/{id}/publish`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-03`, `§8.2`, `§10.2` và `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Chưa đăng nhập `401`, Student/Teacher khác `403`, Quiz không tồn tại `404`, Quiz đã `PUBLISHED` trả `409 QUIZ_ALREADY_PUBLISHED`; Teacher chủ lớp trên Quiz `DRAFT` đi qua cổng kiểm (`200`).
  - Thực tế: `mvn -f backend/pom.xml clean test` **133/133 PASS** (130 cũ + 3 mới `QuizPublishIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-03.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-03.02` (kiểm `title`, `deadline` tương lai, `timeLimit` 1–180 và số câu ≥1), `QZ-03.03` (kiểm 4 lựa chọn + 1 đáp án đúng từng câu), `QZ-03.04` (chuyển sang `PUBLISHED` + `questionCount`), `QZ-03.05` (nối UI): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizPublishIntegrationTest.txt`.

---

## QZ-03.02 — Kiểm hạn tương lai, thời lượng và số câu khi giao Quiz (`TC-QZ-03-02`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:10 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-03` / `QZ-03.02` (Gom toàn bộ lỗi cấu hình `title`, `deadline` tương lai theo giờ server UTC, `timeLimit` 1–180 phút, số câu ≥1 vào cùng map `fieldErrors` và trả `400 VALIDATION_ERROR`, giữ Quiz ở `DRAFT`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (thêm `validatePublishConfig(quiz, questionCount, Instant.now(), errors)` gọi trong `publish(quizId)` — đối chiếu `deadline` theo giờ server UTC `Instant.now()` per §5.2/NFR-07, gom tất cả lỗi vào một `LinkedHashMap` sẵn sàng cho `QZ-03.03` nối tiếp lỗi từng câu)
  - `backend/src/test/java/com/learnclass/quiz/QuizPublishIntegrationTest.java` (thêm 2 tests: `publish_invalidConfig_TC_QZ_03_02_returns400FieldErrorsAndKeepsDraft` kiểm đủ các biến thể deadline null/quá khứ, timeLimit null/0/181, 0 câu hỏi, gom nhiều lỗi cùng lúc; và `publish_validBoundaries_timeLimit1And180_passConfigValidation`)
  - `docs/api.md` (bổ sung mô tả validation cấu hình cho `POST /quizzes/{id}/publish`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-03`, `AC-QZ-02`, `§5.1`, `§5.2`, `NFR-07` và `TC-QZ-03-02`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Mỗi biến thể thiếu/sai `deadline` (null/quá khứ), `timeLimit` (null/0/181) hoặc 0 câu hỏi đều trả `400 VALIDATION_ERROR` với đúng khóa trong `fieldErrors` và giữ trạng thái `DRAFT`; nhiều lỗi đồng thời được gom đủ trong 1 response; biên hợp lệ `timeLimit` 1 và 180 vượt qua bước kiểm cấu hình.
  - Thực tế: `mvn -f backend/pom.xml clean test` **135/135 PASS** (133 cũ + 2 mới trong `QuizPublishIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-03.02` & `TC-QZ-03-02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-03.03` (kiểm 4 lựa chọn khác rỗng + đúng 1 đáp án đúng trên từng câu trong DB khi publish — `TC-QZ-02-02`), `QZ-03.04` (chuyển sang `PUBLISHED` + `questionCount`), `QZ-03.05` (nối UI + xem xét `PUT /quizzes/{id}` cập nhật metadata nháp): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizPublishIntegrationTest.txt`.

---

## QZ-03.03 — Kiểm bốn lựa chọn và một đáp án đúng trên từng câu khi giao Quiz (`TC-QZ-02-02`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:17 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-03` / `QZ-03.03` (Kiểm từng câu trong DB khi gọi `POST /quizzes/{id}/publish`: nội dung câu 1–2000 ký tự, đúng 4 lựa chọn 1–500 ký tự khác rỗng, đúng 1 đáp án đúng; gom cùng lỗi cấu hình vào 1 map `fieldErrors` và giữ `DRAFT`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (trong `publish(quizId)` nạp `questions` theo `orderIndex ASC, id ASC`, batch-load options qua `findByQuestionIdInOrderByIdAsc` và gọi `validatePublishQuestions(questions, optionsByQuestion, errors)` vào cùng `errors` map của `validatePublishConfig`)
  - `backend/src/test/java/com/learnclass/quiz/QuizPublishIntegrationTest.java` (thêm `publish_invalidQuestionsInDb_TC_QZ_02_02_returns400IndexedFieldErrorsAndKeepsDraft`: seed trực tiếp DB các biến thể 3 lựa chọn, lựa chọn rỗng, 0 đáp án đúng, 2 đáp án đúng, và kết hợp lỗi cấu hình + lỗi câu 1 trong 1 response duy nhất)
  - `docs/api.md` (cập nhật mô tả kiểm từng câu `questions[i].*` cho `POST /quizzes/{id}/publish`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-03`, `AC-QZ-02`, `§5.1` và `TC-QZ-02-02`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Mọi câu thiếu lựa chọn, có lựa chọn rỗng, có 0 hoặc ≥2 đáp án đúng đều làm `POST /quizzes/{id}/publish` trả `400 VALIDATION_ERROR` kèm khóa chỉ số `questions[i].*` (và gộp chung lỗi cấu hình nếu có), Quiz vẫn giữ trạng thái `DRAFT`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **136/136 PASS** (135 cũ + 1 mới trong `QuizPublishIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-03.03` & `TC-QZ-02-02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-03.04` (chuyển `DRAFT → PUBLISHED` trong giao dịch + bổ sung `questionCount` vào `QuizResponse` + xác minh Student thấy bài sau khi giao — `TC-QZ-03-01`), và `QZ-03.05` (nối nút giao + thông báo validation trên frontend): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizPublishIntegrationTest.txt`.

---

## QZ-03.04 — Chuyển trạng thái `DRAFT → PUBLISHED` trong giao dịch và bổ sung `questionCount`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:23 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-03` / `QZ-03.04` (Chuyển trạng thái `DRAFT → PUBLISHED` trong `@Transactional publish(quizId)`, bổ sung trường `questionCount` vào `QuizResponse` không N+1 bằng truy vấn `GROUP BY` duy nhất, và xác minh Student thành viên thấy bài ngay sau khi giao).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuestionRepository.java` (thêm `countGroupedByQuizIds` dùng `SELECT q.quizId, COUNT(q) FROM Question q WHERE q.quizId IN :quizIds GROUP BY q.quizId`)
  - `backend/src/main/java/com/learnclass/quiz/dto/QuizResponse.java` (bổ sung `questionCount` vào record và `QuizResponse.from(Quiz, long)`)
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (`listByClass` nạp `questionCount` trong 1 query gộp; `getDetail` trả `countByQuizId`; `publish` chuyển `quiz.setStatus(QuizStatus.PUBLISHED)` + `saveAndFlush` trong giao dịch và trả `QuizResponse` kèm `questionCount`)
  - `backend/src/test/java/com/learnclass/quiz/QuizPublishIntegrationTest.java` (cập nhật `publish_validDraft_transitionsToPublished_andVisibleToStudent_TC_QZ_03_01`: trước giao Student nhận `404`; sau giao Teacher và Student đều thấy `PUBLISHED` + `questionCount=1` ở danh sách và chi tiết; gọi giao lần 2 trả `409 QUIZ_ALREADY_PUBLISHED`)
  - `docs/api.md` (cập nhật `questionCount` trong `QuizResponse` và kết quả `200 OK` của `POST /quizzes/{id}/publish`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-03`, `AC-QZ-03`, `§8.2` và `TC-QZ-03-01` (phần backend; bắt đầu làm bài thuộc `QZ-04`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Quiz hợp lệ chuyển sang `PUBLISHED` bền vững trong DB; Teacher và Student trong lớp thấy bài kèm `questionCount` chính xác; gọi giao lại trả `409 QUIZ_ALREADY_PUBLISHED`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **136/136 PASS** (6/6 trong `QuizPublishIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-03.04`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-03.05` (nối nút giao bài `POST /quizzes/{id}/publish`, hiển thị `questionCount` trên dòng danh sách và ánh xạ thông báo validation trên frontend): chưa triển khai — chờ duyệt bước tiếp theo.
  - Lưu ý: Phần "Student bắt đầu làm bài" trong `TC-QZ-03-01` thuộc `QZ-04`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizPublishIntegrationTest.txt`.

---

## QZ-03.05 — Nối nút giao, cập nhật metadata nháp và hiển thị `questionCount` (Backend + Frontend)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:30 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-03` / `QZ-03.05` (Bổ sung `PUT /api/v1/quizzes/{id}` cập nhật metadata cho Quiz chưa khóa 0 attempt để khép trọn luồng nháp-chỉ-tiêu-đề → giao bài; nối `quizService.updateQuiz` & `publishQuiz` với API thật; hiển thị `questionCount` trên dòng danh sách; ánh xạ đầy đủ lỗi validation `400` và `409 QUIZ_ALREADY_PUBLISHED` / `QUIZ_LOCKED` sang tiếng Anh).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` & `QuizController.java` (thêm `PUT /quizzes/{quizId}` — kiểm chủ lớp `403`, kiểm khóa `409 QUIZ_LOCKED` khi có ≥1 attempt, validate metadata theo `DRAFT`/`PUBLISHED`, trả `QuizResponse` kèm `questionCount`)
  - `backend/src/test/java/com/learnclass/quiz/QuizPublishIntegrationTest.java` (thêm `titleOnlyDraft_updateMetadataAddQuestionAndPublish_endToEnd_andLocked409`: kiểm trọn luồng nháp chỉ tiêu đề → `PUT /quizzes/{id}` → thêm câu → `POST /quizzes/{id}/publish` → `403` ngoài chủ lớp → `409 QUIZ_LOCKED` khi có attempt)
  - `docs/api.md` (bổ sung mô tả hợp đồng `PUT /quizzes/{id}`)
  - `frontend/src/services/quizService.js` (`adaptQuiz` ánh xạ `questionCount`; nối thật `updateQuiz` → `PUT /quizzes/{id}` và `publishQuiz` → `POST /quizzes/{id}/publish`, xóa hai hàm mock trùng cũ)
  - `frontend/src/components/class/QuizzesTab.jsx` (hiển thị `quiz.questionCount` trên dòng danh sách — đóng deferred item `QZ-02.04`; hỗ trợ sửa metadata + câu hỏi + giao bài trên cả nháp tạo mới lẫn nháp mở lại; ẩn nút `Save & Publish` khi đã `PUBLISHED`; ánh xạ `400 fieldErrors` gồm `deadline`/`timeLimit`/`questions`/`questions[i].*` và `409 QUIZ_ALREADY_PUBLISHED`)
  - `frontend/src/constants/strings.js` (`saveChangesBtn`, `updateSuccess`, `errors.alreadyPublished`)
  - `docs/ui-index.md` (cập nhật cột Step cho `QuizzesTab.jsx`, `services/quizService.js`, `STRINGS.quizzes` sang `QZ-03.05`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `npm --prefix frontend run build` và `npm --prefix frontend run test:documents`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Toàn bộ backend test xanh, frontend build xanh không lỗi, unit test sẵn có không hồi quy.
  - Thực tế: `mvn -f backend/pom.xml clean test` **137/137 PASS** (7/7 trong `QuizPublishIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `npm --prefix frontend run build` **PASS** (Vite 5.4.21, 171 modules, 1.15s); `test:documents` **4/4 PASS**; `git diff --check` **PASS**.
  - Trạng thái step `QZ-03.05`: **PASS · Đạt (automated)**.
  - Trạng thái cả case `QZ-03`: **Chưa chốt PASS — đang chờ nghiệm thu trình duyệt `TC-QZ-03-01` & `TC-QZ-03-02`**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Browser acceptance `TC-QZ-03-01` (nháp chỉ tiêu đề → bổ sung hạn/thời lượng/câu hỏi → `Save & Publish` → Teacher thấy `Published` + đúng `questionCount`, Student thấy bài) & `TC-QZ-03-02` (hạn quá khứ / thời lượng sai / 0 câu bị chặn và giữ `Draft`): **Chưa chạy — chờ người phụ trách kiểm tra trên trình duyệt**.
  - Lưu ý: Phần "Student bắt đầu làm bài" và khóa sửa nâng cao sau khi có attempt thuộc `QZ-04` và `QZ-11`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizPublishIntegrationTest.txt` và output `vite build` (`dist/assets/index-D7ApEtHu.js`).

---

## QZ-03 — Duyệt và đóng case (`QZ-03.01`..`QZ-03.05`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:44 (UTC+07:00), nhánh `feature/quiz`, người duyệt xác nhận chốt `QZ-03`.
- **Trạng thái case `QZ-03` (`QZ-03.01`..`QZ-03.05`):** **PASS · Đạt**.
- **Deferred finding ghi nhận cho `QZ-11` (Sprint 3):** `QuizService.updateMetadata` hiện yêu cầu `body.deadline().isAfter(Instant.now())` khi `quiz.getStatus() == PUBLISHED`. Hợp lý cho `QZ-03`, nhưng `Spec.md` `QZ-11` trường hợp 1 cho phép sửa Quiz chưa có Attempt (0 Attempt) kể cả khi đã qua Deadline — cần xem lại khi triển khai đầy đủ quy tắc sửa/gia hạn ở **`QZ-11`**.

---

## QZ-04.01 — Ánh xạ `QuizAttempt` và cổng kiểm lớp, `Joined At <= Deadline`, `PUBLISHED`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:47 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-04` / `QZ-04.01` (Ánh xạ `QuizAttempt` + `QuizAttemptStatus` + `QuizAttemptRepository` khớp bảng `quiz_attempt` `JSONB`/`UNIQUE`; chuyển `QuizService.requireUnlockedForStructureEdit` sang `QuizAttemptRepository`; dựng cổng kiểm đầu vào cho `POST /api/v1/quizzes/{id}/attempts`: `STUDENT`, thành viên lớp, `PUBLISHED` và `joined_at <= deadline` theo `CL-06`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptStatus.java` (`IN_PROGRESS`, `SUBMITTED`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttempt.java` (entity 1:1 bảng `quiz_attempt`, `UNIQUE(quiz_id, student_id)`, `presentation_order` `JSONB`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptRepository.java` (`findByQuizIdAndStudentId`, `existsByQuizId`, `countByQuizId`, `findByQuizIdOrderByStartTimeDescIdDesc`, `lockById`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (`validateStartEligibility`: `403` Teacher/ngoài lớp, `404` thiếu Quiz/`DRAFT`, `403 QUIZ_NOT_ELIGIBLE` khi `joined_at > deadline` theo `CL-06`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java` (`POST /quizzes/{quizId}/attempts`)
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (chuyển `requireUnlockedForStructureEdit` từ `JdbcTemplate` sang `quizAttemptRepository.existsByQuizId`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAttemptStartIntegrationTest.java` (3 integration tests: `401`/`403`/`404` + chặn `DRAFT`, chặn học sinh vào muộn `joined_at > deadline` trả `403 QUIZ_NOT_ELIGIBLE`, học sinh hợp lệ và biên `joined_at == deadline` vượt cổng kiểm)
  - `docs/api.md` (bổ sung mô tả cổng kiểm `POST /quizzes/{id}/attempts`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-04`, `§4.2`, `§5.5` (`CL-06`), `§8.1`, `schema.sql` và `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test` (`ddl-auto: validate`).
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hibernate `ddl-auto: validate` khớp bảng `quiz_attempt`; Teacher/Student ngoài lớp `403`, chưa đăng nhập `401`, thiếu Quiz/`DRAFT` `404`, Student vào sau hạn `403 QUIZ_NOT_ELIGIBLE`, Student `joined_at <= deadline` qua cổng kiểm `200`; không hồi quy 137 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **140/140 PASS** (137 cũ + 3 mới `QuizAttemptStartIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-04.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-04.02` (chốt giao dịch khóa đồng thời `quiz` + `class_member` theo §11 case 3 & `CL-04.03`), `QZ-04.03` (tạo Attempt với `Start Time` & `Effective End Time = min(Deadline, Start + TimeLimit)`), `QZ-04.04` (ràng buộc duy nhất + idempotent 2 tab), `QZ-04.05` (định tuyến trạng thái/thời gian còn lại): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAttemptStartIntegrationTest.txt`.

---

## QZ-04.02 — Chốt giao dịch khóa chung `quiz` + `class_member` (`PESSIMISTIC_WRITE`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 20:54 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-04` / `QZ-04.02` (Chốt giao dịch `@Transactional` khóa đồng thời theo thứ tự cố định: `quizRepository.lockById` → `classMemberRepository.lockByClassIdAndStudentId` không deadlock với `QuizService` và `ClassService`, sau đó kiểm lại `PUBLISHED` và `joined_at <= deadline` dưới khóa).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (chuyển `startOrResume` sang `@Transactional`, thay bằng `lockStartContext(quizId, user)` giữ `PESSIMISTIC_WRITE` trên `quiz` trước rồi `class_member`, kiểm lại `PUBLISHED` và `CL-06` sau khi giữ cả hai khóa)
  - `backend/src/test/java/com/learnclass/quiz/QuizAttemptStartIntegrationTest.java` (thêm `startAttempt_afterStudentLeavesOrRemoved_rejected403_andHoldsSharedRowLocks_QZ0402`: kiểm tra Student vừa rời lớp bị chặn `403`, đồng thời xác minh bằng đa luồng rằng `lockStartContext` thực sự giữ khóa `PESSIMISTIC_WRITE` làm `POST /classes/{id}/leave` chờ tuần tự cho đến khi giao dịch kết thúc)
  - `docs/api.md` (cập nhật mô tả khóa `PESSIMISTIC_WRITE` trên `quiz` và `class_member` của `POST /quizzes/{id}/attempts`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-04`, `§11` case 3, `§11` case 5, bàn giao `CL-04.03` và `QZ-02.03`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Student sau khi rời lớp không vượt qua được cổng bắt đầu (`403`); khóa `PESSIMISTIC_WRITE` trên `quiz` và `class_member` tuần tự hóa an toàn với `ClassService`/`QuizService` không deadlock.
  - Thực tế: `mvn -f backend/pom.xml clean test` **141/141 PASS** (4/4 trong `QuizAttemptStartIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-04.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-04.03` (tạo bản ghi `QuizAttempt` với `startTime = Instant.now()`, `effectiveEndTime = min(deadline, startTime + timeLimit)` và chặn bắt đầu sau hạn `400 DEADLINE_EXCEEDED`), `QZ-04.04` (ràng buộc duy nhất + idempotent 2 tab + chặn làm lại lượt `SUBMITTED`), `QZ-04.05` (định tuyến trạng thái & frontend): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAttemptStartIntegrationTest.txt`.


---

## QZ-04.03 — Tạo `QuizAttempt` với `startTime` server UTC, `effectiveEndTime = min(deadline, startTime + timeLimit)` và biên hạn

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 21:02 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-04` / `QZ-04.03` (Tạo bản ghi `QuizAttempt` trong giao dịch khóa `quiz` → `class_member` với `startTime = Instant.now()` theo giờ server UTC `§5.2/NFR-07`, kiểm biên `startTime <= deadline` trả `400 DEADLINE_EXCEEDED` nếu vượt hạn và cho phép dấu bằng `startTime.equals(deadline)`, tính `effectiveEndTime = min(deadline, startTime + timeLimit)`, đóng băng thứ tự hiển thị ban đầu vào `presentation_order` JSONB, trả `QuizAttemptResponse` kèm `serverTime` và tuyệt đối không lộ `isCorrect`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/dto/AttemptOptionResponse.java` (`id`, `content` — không có trường `isCorrect`)
  - `backend/src/main/java/com/learnclass/quiz/dto/AttemptQuestionResponse.java` (`id`, `content`, `options`)
  - `backend/src/main/java/com/learnclass/quiz/dto/QuizAttemptResponse.java` (`id`, `quizId`, `studentId`, `quizTitle`, `status`, `startTime`, `effectiveEndTime`, `submitTime`, `serverTime`, `score`, `questions`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (`startOrResume` → `startOrResumeAt(quizId, user, Instant.now())`: xử lý lượt đã có (`409 ATTEMPT_ALREADY_SUBMITTED` nếu `SUBMITTED`, mở lại nếu `IN_PROGRESS`), kiểm `startTime <= deadline` (`400 DEADLINE_EXCEEDED`), tính `computeEffectiveEndTime`, lưu `QuizAttempt` kèm `presentation_order` JSONB, dựng `QuizAttemptResponse` không lộ `isCorrect`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java` (`POST /api/v1/quizzes/{quizId}/attempts` trả `QuizAttemptResponse`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAttemptStartIntegrationTest.java` (thêm `startAttempt_createsAttemptWithMinEffectiveEndTime_andNeverLeaksIsCorrect_QZ0403` kiểm cả 2 nhánh `min(deadline, startTime + timeLimit)`, không lộ `"isCorrect"`, xác minh `409 QUIZ_LOCKED` trên `PUT /quizzes/{id}/questions` và `409 MEMBER_HAS_ACTIVITY` trên `POST /classes/{id}/leave`; thêm `startAttempt_deadlineBoundary_TC_QZ_04_02_pastRejected400_exactEqualityAllowed` kiểm vượt hạn `400 DEADLINE_EXCEEDED` và dấu bằng `startTime == deadline`)
  - `docs/api.md` (cập nhật hợp đồng phản hồi `POST /quizzes/{id}/attempts` với `QuizAttemptResponse` và `serverTime`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-04`, `§5.2`, `NFR-07`, `TC-QZ-04-01`, `TC-QZ-04-02`, `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: `startTime` lấy theo giờ server UTC; `effectiveEndTime = min(deadline, startTime + timeLimit)` đúng cả 2 nhánh; bắt đầu sau hạn bị từ chối `400 DEADLINE_EXCEEDED` và không tạo Attempt; dấu bằng `startTime == deadline` được phép; response chứa `serverTime` và không chứa `isCorrect`; sau khi tạo Attempt, `PUT /quizzes/{id}/questions` trả `409 QUIZ_LOCKED` và `POST /classes/{id}/leave` trả `409 MEMBER_HAS_ACTIVITY`.
  - Thực tế: `mvn -f backend/pom.xml clean test` **142/142 PASS** (5/5 trong `QuizAttemptStartIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-04.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-04.04` (kiểm thử cạnh tranh 2 tab đồng thời + ràng buộc duy nhất `UNIQUE(quiz_id, student_id)` + idempotent mở lại lượt `IN_PROGRESS` + chặn làm lại lượt `SUBMITTED` `409 ATTEMPT_ALREADY_SUBMITTED` theo `TC-QZ-04-01`/`TC-QZ-04-02`), `QZ-04.05` (định tuyến trạng thái/thời gian còn lại & nối frontend): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAttemptStartIntegrationTest.txt`.


---

## QZ-04.04 — Ràng buộc duy nhất, idempotent 2 tab đồng thời, chặn `SUBMITTED` và kiểm cạnh tranh `CL-04.05`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 21:09 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-04` / `QZ-04.04` (Xác minh và chốt luồng idempotent 2 tab đồng thời nhấn bắt đầu + F5 mở lại cùng `Attempt` nhờ khóa `PESSIMISTIC_WRITE` + `UNIQUE(quiz_id, student_id)` theo `TC-QZ-04-01`, chặn làm lại lượt `SUBMITTED` với `409 ATTEMPT_ALREADY_SUBMITTED` theo `TC-QZ-04-02`, đồng thời chạy kiểm thử cạnh tranh liên module `CL-04.05` giữa `POST /quizzes/{id}/attempts` với `DELETE /classes/{id}/members/{studentId}` và `POST /classes/{id}/leave`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (làm tròn `Instant.now().truncatedTo(ChronoUnit.MICROS)` trong `startOrResume` để `startTime` trả về ở lượt tạo đầu khớp chính xác độ chính xác microsecond của PostgreSQL `TIMESTAMPTZ` khi tab thứ hai/F5 đọc lại từ DB; cập nhật Javadoc `QZ-04.01..QZ-04.04`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAttemptStartIntegrationTest.java`:
    - `startAttempt_concurrentTwoTabsAndReload_idempotentSameAttempt_TC_QZ_04_01`: 2 luồng qua `CyclicBarrier(2)` gọi song song `POST /quizzes/{id}/attempts` khi `deadline < start + timeLimit`, cả 2 nhận `200 OK` cùng `id`, cùng `startTime`, `effectiveEndTime == deadline`, `countByQuizId == 1`; gọi thêm lượt F5 vẫn trả đúng `id` cũ và `countByQuizId == 1`.
    - `startAttempt_whenAlreadySubmitted_rejected409AndUniqueConstraintEnforced_TC_QZ_04_02`: lượt đã `SUBMITTED` gọi lại `POST /quizzes/{id}/attempts` bị chặn `409 ATTEMPT_ALREADY_SUBMITTED`, `countByQuizId == 1`; chèn trùng trực tiếp qua repository bị `UNIQUE(quiz_id, student_id)` từ chối bằng `DataIntegrityViolationException`.
    - `startAttempt_concurrentWithTeacherRemoveAndStudentLeave_mutuallyExclusive_CL0405`: kiểm thử cạnh tranh `CyclicBarrier(2)` cho cả 2 cặp (`POST /quizzes/{id}/attempts` vs `DELETE /classes/{id}/members/{studentId}` và vs `POST /classes/{id}/leave`), xác minh loại trừ lẫn nhau tuyệt đối (không phát sinh Attempt mồ côi, không deadlock).
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-04`, `AC-QZ-04`, `§11.2`, `§11.5`, `TC-QZ-04-01`, `TC-QZ-04-02`, bàn giao `CL-04.05`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hai tab đồng thời + F5 nhận cùng một `Attempt ID` và `countByQuizId == 1`; `SUBMITTED` bị chặn `409 ATTEMPT_ALREADY_SUBMITTED`; `UNIQUE(quiz_id, student_id)` chặn chèn trùng ở tầng DB; cuộc đua `startAttempt` vs `removeMember`/`leaveClass` chỉ cho phép đúng 1 phía thắng (hoặc `200`/`409 MEMBER_HAS_ACTIVITY`, hoặc `403`/`200`).
  - Thực tế: `mvn -f backend/pom.xml clean test` **145/145 PASS** (8/8 trong `QuizAttemptStartIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-04.04`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-04.05` (định tuyến theo trạng thái & thời gian còn lại + nối frontend `QuizTakeView` / `QuizzesTab` cho `POST /quizzes/{id}/attempts`): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAttemptStartIntegrationTest.txt`.


---

## QZ-04.05 — Định tuyến theo trạng thái & thời gian còn lại + nối frontend `POST /quizzes/{id}/attempts`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 21:16 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-04` / `QZ-04.05` (Bổ sung tổng hợp trạng thái theo vai trò không N+1 cho `GET /classes/{id}/quizzes` & `GET /quizzes/{id}` — Student nhận `studentStatus` (`NOT_STARTED`/`IN_PROGRESS`/`SUBMITTED`/`EXPIRED`), `attemptId`, `score`, `effectiveEndTime`, `serverTime`; Teacher nhận `attemptCount`, `isLocked`, `serverTime`; nối `quizService.startAttempt` với `POST /quizzes/{id}/attempts`; cập nhật định tuyến `QuizzesTab` và `QuizTakeView` đồng bộ đồng hồ server, khóa giao diện ở trạng thái *Waiting for submission* khi `serverTime >= effectiveEndTime`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptRepository.java` (thêm `countGroupedByQuizIds` cho Teacher và `findByQuizIdInAndStudentId` cho Student — 1 batch query không N+1)
  - `backend/src/main/java/com/learnclass/quiz/dto/QuizResponse.java` (bổ sung `attemptCount`, `isLocked`, `studentStatus`, `attemptId`, `score`, `effectiveEndTime`, `serverTime` và factory `forTeacher` / `forStudent`)
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java` (dùng batch query trong `listByClass` và query đơn trong `getDetail`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAttemptStartIntegrationTest.java` (thêm `listAndDetailQuizzes_enrichStudentStatusAndTeacherLockSummary_QZ0405` kiểm đủ `NOT_STARTED`, `EXPIRED`, `IN_PROGRESS`, `SUBMITTED` + `score`, và `attemptCount`/`isLocked` của Teacher)
  - `frontend/src/services/quizService.js` (nối thật `startAttempt(quizId)` → `POST /quizzes/${quizId}/attempts`, giữ `effectiveEndTime` & `serverTime` trong `adaptQuiz`)
  - `frontend/src/components/class/QuizzesTab.jsx` (định tuyến nút & nhãn Student: `Start Quiz` / `Continue Quiz` / `Waiting for submission` / `View Results` / `Expired`)
  - `frontend/src/components/class/QuizTakeView.jsx` (khởi tạo/tiếp tục lượt qua API thật, đồng hồ đếm ngược theo độ lệch `serverTime`, khóa toàn bộ lựa chọn & nút khi `serverTime >= effectiveEndTime`, ánh xạ lỗi `409 ATTEMPT_ALREADY_SUBMITTED` → chuyển thẳng kết quả, `400 DEADLINE_EXCEEDED`/`403 QUIZ_NOT_ELIGIBLE` → thông báo tiếng Anh + quay lại danh sách)
  - `frontend/src/components/StatusBadge.jsx` (hỗ trợ biến thể `warning` cho `Waiting for submission`)
  - `frontend/src/constants/strings.js` (chuỗi tiếng Anh cho `Waiting for submission` và các mã lỗi bắt đầu lượt)
  - `docs/api.md`, `docs/ui-index.md` (đồng bộ hợp đồng API và bảng tra UI)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-04`, `AC-QZ-04`, `§8.2`, `§9.3`, `§9.6`, `TC-QZ-04-01`, `TC-QZ-04-02`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `npm --prefix frontend run build`.
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: `GET /classes/{id}/quizzes` & `GET /quizzes/{id}` trả đúng `studentStatus`/`attemptId`/`score`/`effectiveEndTime`/`serverTime` cho Student và `attemptCount`/`isLocked` cho Teacher không N+1; frontend build xanh, định tuyến chính xác từng trạng thái và khóa chỉnh sửa khi hết giờ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **146/146 PASS** (9/9 `QuizAttemptStartIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `npm --prefix frontend run build` **PASS** (1.16s); `git diff --check` **PASS**.
  - Trạng thái step `QZ-04.05`: **PASS · Đạt** (chờ duyệt để đóng case **`QZ-04`** và chuyển sang **`QZ-05`**).
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Chưa nối autosave (`QZ-06`), thu bài tự động (`QZ-07`), nộp bài thủ công (`QZ-08`), trộn đề (`QZ-05`), và xem kết quả thật (`QZ-10`) — đúng phạm vi từng case sau trong lộ trình Sprint 2.
  - Chờ người phụ trách review và duyệt **`QZ-04.05`** (và chốt đóng case **`QZ-04`**) trước khi sang **`QZ-05`**.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAttemptStartIntegrationTest.txt`.

---

## QZ-04 — Nghiệm thu trình duyệt `TC-QZ-04-01`, `TC-QZ-04-02` và đóng case (`QZ-04.01`..`QZ-04.05`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 00:47 (UTC+07:00), nhánh `feature/quiz` (commit `9049c2a`), Supervisor đã review & duyệt độc lập `QZ-04.05`, người phụ trách xác nhận browser acceptance **`TC-QZ-04-01`** và **`TC-QZ-04-02`** **PASS**.
- **Trạng thái case `QZ-04` (`QZ-04.01`..`QZ-04.05`):** **PASS · Đạt**.
- **Ghi chú kỹ thuật cho bước sau (`QZ-06`/`QZ-07`):** Khi `QZ-06`/`QZ-07` chỉnh `frontend/src/components/class/QuizTakeView.jsx`, tách `const timerReady = secondsRemaining !== null` để giữ `useEffect` dependency array sạch lint.


---

## QZ-05.01 — Đọc cấu hình `shuffleQuestions` và `shuffleOptions` độc lập

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 00:50 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-05` / `QZ-05.01` (Tách hàm `QuizAttemptService.buildPresentationOrder(...)` đọc độc lập hai cờ `quiz.isShuffleQuestions()` và `quiz.isShuffleOptions()` khi khởi tạo Attempt: mỗi cờ chỉ xáo trộn phần tương ứng bằng `Collections.shuffle(..., random)`, giữ nguyên thứ tự gốc DB cho phần cờ tắt; `startOrResumeAt` dùng `ThreadLocalRandom.current()`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (thêm `buildPresentationOrder(orderedQuestions, optionsByQuestion, shuffleQuestions, shuffleOptions, random)` và `serializePresentationOrder`, nối vào `startOrResumeAt` đọc độc lập `quiz.isShuffleQuestions()` và `quiz.isShuffleOptions()`)
  - `backend/src/test/java/com/learnclass/quiz/QuizShufflePresentationTest.java`:
    - `buildPresentationOrder_respectsShuffleFlagsIndependently_QZ0501`: kiểm đủ 4 tổ hợp `(false, false)`, `(true, false)`, `(false, true)`, `(true, true)` với `new Random(42L)` xác định.
    - `startAttempt_readsQuizShuffleFlagsIndependently_QZ0501`: kiểm tích hợp qua `POST /api/v1/quizzes/{id}/attempts` rằng `(true, false)` giữ nguyên thứ tự lựa chọn gốc của từng câu và `(false, true)` giữ nguyên thứ tự câu hỏi gốc theo `orderIndex`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-05`, `AC-QZ-05`, `§8.1`, `plans/sprint-2/qz-05-shuffle-presentation.md` (`QZ-05.01`), `docs/tests/sprint-2/qz-05.md` (`TC-QZ-05-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Mỗi cờ trộn chỉ thay đổi đúng phần được bật (`shuffleQuestions` chỉ đổi thứ tự câu hỏi, `shuffleOptions` chỉ đổi thứ tự lựa chọn trong từng câu); không hồi quy 146 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **148/148 PASS** (2/2 trong `QuizShufflePresentationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-05.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-05.02` (tạo và kiểm đủ toàn vẹn danh sách ID câu hỏi & ID lựa chọn khi tạo Attempt), `QZ-05.03` (xác minh lưu `presentation_order` cùng lần tạo và resume không sinh lại), `QZ-05.04` (dựng payload & nhãn A/B/C/D theo vị trí, gửi `optionId` thực tế), `QZ-05.05` (đối chiếu sau tải lại & khi trộn tắt, không lộ đáp án): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizShufflePresentationTest.txt`.


---

## QZ-05.02 — Tạo và kiểm toàn vẹn danh sách ID câu hỏi & ID lựa chọn khi tạo Attempt

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 01:02 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-05` / `QZ-05.02` (Giữ nguyên `QuizAttemptService.buildPresentationOrder(...)` thuần hàm, nhận `Random` để kiểm thử xác định; bổ sung kiểm toàn vẹn đầu vào/đầu ra: từ chối đề rỗng, trùng `questionId`, câu thiếu/sai số lượng 4 lựa chọn, trùng `optionId`, hoặc lựa chọn thuộc câu hỏi khác — đảm bảo danh sách sinh ra khớp song ánh 1-1 đủ toàn bộ câu hỏi và 4 lựa chọn của từng câu).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (siết kiểm toàn vẹn trong `buildPresentationOrder(...)`: non-null `random`, ≥1 câu hỏi, `questionId` không trùng, mỗi câu có đúng 4 `optionId` khác nhau thuộc đúng câu hỏi đó)
  - `backend/src/test/java/com/learnclass/quiz/QuizShufflePresentationTest.java`:
    - `buildPresentationOrder_enforcesExactCompletenessAndIntegrity_QZ0502`: kiểm song ánh đủ ID câu & 4 ID lựa chọn không trùng trên cả 4 tổ hợp cờ trộn với `new Random(123L)`, đồng thời kiểm đủ 5 nhánh lỗi toàn vẹn (rỗng, trùng câu, thiếu lựa chọn, trùng lựa chọn, lựa chọn lẫn từ câu khác).
    - `startAttempt_persistsCompleteQuestionAndOptionIdLists_QZ0502`: kiểm tích hợp `POST /api/v1/quizzes/{id}/attempts` (bật cả 2 cờ trộn) rằng `presentation_order` JSONB lưu trong DB và payload HTTP trả về đều khớp đủ toàn bộ ID câu hỏi và 4 ID lựa chọn của đề.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-02`, `QZ-03`, `QZ-05`, `AC-QZ-05`, `§8.1`, `plans/sprint-2/qz-05-shuffle-presentation.md` (`QZ-05.02`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Danh sách ID câu và ID 4 lựa chọn sinh ra luôn đủ đúng, không thiếu/thừa/trùng trên mọi tổ hợp trộn; dữ liệu hỏng bị chặn sớm bằng `IllegalStateException`; không hồi quy 148 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **150/150 PASS** (4/4 trong `QuizShufflePresentationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-05.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-05.03` (xác minh lưu `presentation_order` cùng lần tạo Attempt và yêu cầu tiếp tục không sinh lại thứ tự), `QZ-05.04` (dựng payload & nhãn A/B/C/D theo vị trí, gửi `optionId` thực tế), `QZ-05.05` (đối chiếu sau tải lại & khi trộn tắt, không lộ đáp án): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizShufflePresentationTest.txt`.


---

## QZ-05.03 — Lưu bất biến `presentation_order` cùng lần tạo lượt và không sinh lại khi tiếp tục

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 01:09 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-05` / `QZ-05.03` (Khóa bất biến cột `presentation_order` ở tầng ánh xạ JPA bằng `updatable = false` trên `QuizAttempt` (không có setter); xác minh `POST /api/v1/quizzes/{id}/attempts` chỉ tạo và lưu `presentation_order` duy nhất một lần trong giao dịch khởi tạo, mọi lần gọi tiếp tục/F5 lặp lại và yêu cầu đồng thời 2 tab đều nhận đúng thứ tự đã lưu và không làm thay đổi `presentation_order` trong DB).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttempt.java` (thêm `updatable = false` trên `@Column(name = "presentation_order", nullable = false, updatable = false, columnDefinition = "jsonb")`)
  - `backend/src/test/java/com/learnclass/quiz/QuizShufflePresentationTest.java`:
    - `resumeAttempt_repeatedCallsNeverRegeneratePresentationOrder_QZ0503`: bật cả 2 cờ trộn, gọi `POST /quizzes/{id}/attempts` tạo lượt đầu rồi gọi tiếp tục thêm 5 lần liên tiếp; xác minh cả `id`, payload `questions`/`optionIds` và chuỗi `presentation_order` JSONB trong DB giữ nguyên tuyệt đối, `countByQuizId == 1`.
    - `concurrentStartAndResume_shareExactSameImmutablePresentationOrder_QZ0503`: 2 luồng đồng thời qua `CyclicBarrier(2)` gọi `POST /quizzes/{id}/attempts` trên đề bật trộn cả 2 cờ rồi gọi tải lại sau đó; xác minh cả 2 tab và lượt tải lại nhận cùng `attemptId`, cùng thứ tự câu & lựa chọn, cùng `presentation_order` DB và `countByQuizId == 1`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-05`, `AC-QZ-05`, `§8.1`, `plans/sprint-2/qz-05-shuffle-presentation.md` (`QZ-05.03`), `docs/tests/sprint-2/qz-05.md` (`TC-QZ-05-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: `presentation_order` lưu cùng lần tạo Attempt và bất biến qua mọi lần tiếp tục/F5/2 tab đồng thời; không hồi quy 150 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **152/152 PASS** (6/6 trong `QuizShufflePresentationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-05.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-05.04` (dựng payload làm bài từ thứ tự đã lưu, giao diện hiện nhãn A/B/C/D theo vị trí và vẫn gửi `optionId` thực tế), `QZ-05.05` (đối chiếu payload sau tải lại và khi trộn tắt, không lộ khóa đáp án): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizShufflePresentationTest.txt`.


---

## QZ-05.04 — Dựng payload làm bài từ `presentation_order` đã lưu + nhãn vị trí A/B/C/D gắn `optionId` thực tế

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 01:22 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-05` / `QZ-05.04` (Siết kiểm `q.getId().equals(opt.getQuestionId())` khi dựng `QuizAttemptResponse` từ `presentation_order` đã lưu; xác minh bằng integration test với `presentation_order` đảo ngược lưu sẵn trong DB rằng payload làm bài dựng đúng tuyệt đối theo thứ tự đã lưu và mỗi option chỉ chứa `{id, content}`; cập nhật `QuizTakeView.jsx` hiển thị nhãn vị trí `A.`, `B.`, `C.`, `D.` theo chỉ số hiển thị trong khi vẫn gắn `value={opt.id}`, `answers[currentQ.id] === opt.id` và `handleSelectOption(currentQ.id, opt.id)` bằng `optionId` thực tế từ backend).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (thêm kiểm tra `q.getId().equals(opt.getQuestionId())` khi dựng danh sách `AttemptOptionResponse` từ `presentation_order`)
  - `backend/src/test/java/com/learnclass/quiz/QuizShufflePresentationTest.java`:
    - `resumeAttempt_buildsPayloadStrictlyFromSavedPresentationOrderWithRealOptionIds_QZ0504`: lưu sẵn `QuizAttempt` với `presentation_order` đảo ngược cả thứ tự câu lẫn thứ tự lựa chọn trên đề không bật trộn, gọi `POST /quizzes/{id}/attempts` và xác minh payload trả về khớp tuyệt đối thứ tự `presentation_order` đã lưu, khớp nội dung theo từng `optionId`, và mỗi option chỉ có 2 trường `id`, `content` (không có `isCorrect` hay chữ cái cứng).
  - `frontend/src/components/class/QuizTakeView.jsx` (thêm `OPTION_LABELS = ['A', 'B', 'C', 'D']`, hiển thị nhãn `{positionLabel}.` theo `optIdx` hiển thị; giữ nguyên ràng buộc chọn và lưu theo `opt.id` thực tế)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-05`, `AC-QZ-05`, `§8.1`, `plans/sprint-2/qz-05-shuffle-presentation.md` (`QZ-05.04`), `docs/tests/sprint-2/qz-05.md` (`TC-QZ-05-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `npm --prefix frontend run build`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Payload dựng đúng theo `presentation_order` đã lưu (không dùng thứ tự DB), mỗi lựa chọn chỉ trả `id` & `content`; giao diện hiển thị nhãn `A.`/`B.`/`C.`/`D.` theo vị trí hiển thị và vẫn lưu/gửi `optionId` thực tế; frontend build xanh và không hồi quy 152 test backend cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **153/153 PASS** (7/7 trong `QuizShufflePresentationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `npm --prefix frontend run build` **PASS** (1.10s).
  - Trạng thái step `QZ-05.04`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-05.05` (đối chiếu payload sau tải lại và khi trộn tắt, xác minh cố định thứ tự và không lộ khóa đáp án): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizShufflePresentationTest.txt`.


---

## QZ-05.05 — Đối chiếu payload sau tải lại & khi trộn tắt, xác minh không lộ khóa đáp án (`TC-QZ-05-01`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 01:31 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-05` / `QZ-05.05` (Đối chiếu toàn diện payload JSON thô và cấu trúc thứ tự giữa lần bắt đầu đầu tiên và nhiều lần tải lại cho cả hai chế độ trộn tắt `(false, false)` và trộn bật `(true, true)`, đồng thời kiểm tra không lộ khóa đáp án `isCorrect` / `is_correct` / `correctIndex` / `correctOption` trên toàn bộ endpoint Student khi đang làm bài `POST /quizzes/{id}/attempts`, `GET /classes/{id}/quizzes`, `GET /quizzes/{id}`; cập nhật `docs/ui-index.md` ghi nhận `QZ-05.04` trên `QuizTakeView.jsx`).
- **Đầu ra / file liên quan:**
  - `backend/src/test/java/com/learnclass/quiz/QuizShufflePresentationTest.java`:
    - `startAndReload_withShuffleOnAndOff_keepsFixedOrderAndNeverLeaksAnswerKey_TC_QZ_05_01`: kiểm chế độ trộn tắt giữ nguyên đúng thứ tự DB trên cả lần tạo đầu và lần tải lại; kiểm chế độ trộn bật giữ cố định tuyệt đối thứ tự qua 3 lần tải lại liên tiếp; kiểm chuỗi JSON thô của mọi phản hồi (`POST /quizzes/{id}/attempts`, `GET /classes/{id}/quizzes`, `GET /quizzes/{id}`) không bao giờ chứa `isCorrect`, `is_correct`, `correctIndex`, `correctOption`.
  - `docs/ui-index.md` (bổ sung `QZ-05.04` vào dòng `QuizTakeView.jsx`).
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-05`, `AC-QZ-05`, `§8.1`, `plans/sprint-2/qz-05-shuffle-presentation.md` (`QZ-05.05`), `docs/tests/sprint-2/qz-05.md` (`TC-QZ-05-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Trộn tắt giữ đúng thứ tự DB; trộn bật giữ nguyên thứ tự qua mọi lần tải lại; tuyệt đối không lộ khóa đáp án trên mọi payload Student; không hồi quy 153 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **154/154 PASS** (8/8 trong `QuizShufflePresentationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-05.05`: **PASS · Đạt** (chờ duyệt để đóng case **`QZ-05`** và sang **`QZ-06`**).
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Phần chấm điểm theo `optionId` cuối kịch bản `TC-QZ-05-01` ("nộp các optionId đúng ... điểm dựa trên optionId") thuộc phạm vi **`QZ-09`** (chấm điểm dùng chung) và **`QZ-08`** (nộp thủ công), sẽ được kiểm chứng nối tiếp sau khi triển khai hai case đó.
  - Chờ người phụ trách review và duyệt **`QZ-05.05`** (và chốt đóng case **`QZ-05`**) trước khi chuyển sang **`QZ-06`**.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizShufflePresentationTest.txt`.


---

## QZ-05 — Nghiệm thu trình duyệt `TC-QZ-05-01` (phạm vi hiển thị) & bàn giao (`QZ-05.01`..`QZ-05.05`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 01:59 (UTC+07:00), nhánh `feature/quiz`, Supervisor đã review & duyệt độc lập `QZ-05.05`, người phụ trách xác nhận browser acceptance **`TC-QZ-05-01` (phạm vi hiển thị / presentation scope)** **PASS**.
- **Trạng thái `QZ-05` (`QZ-05.01`..`QZ-05.05`):**
  - **Phạm vi hiển thị (presentation scope):** **PASS · Đạt** (`mvn -f backend/pom.xml clean test` **154/154 PASS**, `npm --prefix frontend run build` **PASS**, browser `TC-QZ-05-01` presentation scope **PASS**).
  - **Nghiệm thu đầy đủ cả case `QZ-05`:** **Chờ xác minh nốt phần chấm điểm theo `optionId`** khi triển khai **`QZ-08` / `QZ-09`** (cần chạy nốt vế "nộp các `optionId` đúng ... điểm dựa trên `optionId` dù nhãn hiển thị đổi" của `TC-QZ-05-01` trước khi đóng hoàn toàn case `QZ-05`).
- **Next action:** Triển khai **`QZ-06.01`** (Autosave và khôi phục lượt làm).


---

## QZ-06.01 — Chốt payload lưu theo câu (`PUT /api/v1/attempts/{id}/answers/{questionId}`) và kiểm `optionId` thuộc đề của Attempt

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 07:17 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-06` / `QZ-06.01` (Ánh xạ `QuizAnswer` + `QuizAnswerRepository` khớp bảng `quiz_answer` với ràng buộc `UNIQUE(attempt_id, question_id)`; chốt hợp đồng `PUT /api/v1/attempts/{attemptId}/answers/{questionId}` với `SaveAnswerRequest(optionId)` / `SaveAnswerResponse(attemptId, questionId, optionId, savedAt)`; kiểm quyền sở hữu Attempt của Student (`401`/`403`/`404`) và xác minh `questionId` thuộc đề của Attempt, `optionId` thuộc đúng `questionId` đó — từ chối lựa chọn của câu khác hoặc đề khác bằng `400 INVALID_ANSWER`, thiếu `optionId` bằng `400 VALIDATION_ERROR`).
- **Ghi nhận sự cố chặn phiên trước & khắc phục:** Ở lượt chạy lúc 07:06 sau khởi động lại hệ thống, 144/157 integration test bị chặn do PostgreSQL `learnclass_test` trả `FATAL: password authentication failed for user "learnclass"` (13/157 unit test PASS). Sau khi khởi động lại container `learnclass-postgres`, đã chạy lại toàn bộ bộ test và xác nhận kết nối `learnclass_test` (`ddl-auto: validate`) thành công.
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAnswer.java` (entity 1:1 bảng `quiz_answer`, `UNIQUE(attempt_id, question_id)`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAnswerRepository.java` (`findByAttemptIdAndQuestionId`, `findByAttemptId`)
  - `backend/src/main/java/com/learnclass/quiz/dto/SaveAnswerRequest.java` (`optionId`)
  - `backend/src/main/java/com/learnclass/quiz/dto/SaveAnswerResponse.java` (`attemptId`, `questionId`, `optionId`, `savedAt`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (`saveAnswer` + `validateAnswerBelongsToAttempt`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java` (`PUT /attempts/{attemptId}/answers/{questionId}`)
  - `docs/api.md` (cập nhật đặc tả `PUT /attempts/{id}/answers/{questionId}`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAutosaveIntegrationTest.java`:
    - `saveAnswer_accessControlAndMissingAttempt_401_403_404_QZ0601`: kiểm `401` chưa đăng nhập, `403` Teacher, `403` Student khác không sở hữu Attempt, `404` thiếu Attempt.
    - `saveAnswer_validatesPayloadAndOptionBelongsToAttemptQuestion_QZ0601`: kiểm thiếu `optionId` (`400 VALIDATION_ERROR`), `questionId` không tồn tại / thuộc đề khác, `optionId` thuộc câu khác cùng đề / thuộc đề khác / không tồn tại (`400 INVALID_ANSWER`), và cặp `(questionId, optionId)` hợp lệ trả `200 OK` kèm `savedAt`.
    - `quizAnswerEntity_enforcesUniqueAttemptAndQuestion_QZ0601`: xác minh ánh xạ `QuizAnswer` khớp schema và `UNIQUE(attempt_id, question_id)` chặn chèn trùng.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-06`, `AC-QZ-06`, `§8.1`, `schema.sql`, `docs/api.md`, `plans/sprint-2/qz-06-autosave-recovery.md` (`QZ-06.01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test` (`ddl-auto: validate`).
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hibernate `ddl-auto: validate` khớp bảng `quiz_answer`; chỉ Student chủ Attempt gọi được endpoint; câu hỏi không nhận lựa chọn của câu khác hoặc đề khác; không hồi quy 154 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **157/157 PASS** (3/3 trong `QuizAutosaveIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-06.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-06.02` (upsert `QuizAnswer` dưới khóa `PESSIMISTIC_WRITE` trong cửa sổ `Effective End Time + 5 giây` và không ghi đè sau khi Attempt `SUBMITTED`), `QZ-06.03` (tuần tự hóa theo câu trong cùng tab), `QZ-06.04` (trạng thái đang lưu/đã lưu/mất kết nối trên UI), `QZ-06.05` (bản tạm theo đúng Attempt & khôi phục từ server): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAutosaveIntegrationTest.txt`.


---

## QZ-06.02 — Ghi/cập nhật `QuizAnswer` trong cửa sổ `Effective End Time + 5 giây` và chặn ghi đè khi `SUBMITTED`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 07:24 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-06` / `QZ-06.02` (Chuyển `QuizAttemptService.saveAnswer` sang `@Transactional` khóa dòng `quiz_attempt` bằng `PESSIMISTIC_WRITE` (`lockById`), tách `saveAnswerAt(..., serverNow)` để kiểm biên xác định; chặn ghi đè khi Attempt `SUBMITTED` (`409 ATTEMPT_ALREADY_SUBMITTED`), áp dụng cửa sổ ân hạn `Effective End Time + 5 giây` (`Spec.md` §5.2, §11 case 6 — cho phép `serverNow <= effectiveEndTime + 5s`, từ chối sau mốc này bằng `409 ATTEMPT_TIME_EXPIRED`), và upsert bản ghi `quiz_answer` theo `UNIQUE(attempt_id, question_id)`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (tiêm `QuizAnswerRepository`, thêm `AUTOSAVE_GRACE_WINDOW = Duration.ofSeconds(5)`, triển khai `saveAnswer`/`saveAnswerAt` dưới khóa `PESSIMISTIC_WRITE` + kiểm `SUBMITTED` + kiểm 5 giây ân hạn + upsert `QuizAnswer`)
  - `docs/api.md` (cập nhật đặc tả `PUT /attempts/{id}/answers/{questionId}` gồm khóa `PESSIMISTIC_WRITE`, 5 giây ân hạn, `409 ATTEMPT_ALREADY_SUBMITTED`/`ATTEMPT_TIME_EXPIRED`, upsert `quiz_answer`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAutosaveIntegrationTest.java`:
    - `saveAnswer_insertsAndUpdatesQuizAnswerUpsert_QZ0602`: kiểm tạo mới, cập nhật cùng bản ghi không sinh trùng (upsert), và lưu câu thứ hai.
    - `saveAnswer_graceWindowBoundary_exact5sAllowed_after5sRejected409_QZ0602`: kiểm biên tại `effectiveEndTime`, `effectiveEndTime + 3s`, đúng mốc `effectiveEndTime + 5s` (đều thành công) và `effectiveEndTime + 5s + 1µs` + HTTP quá hạn (trả `409 ATTEMPT_TIME_EXPIRED`, không ghi đè đáp án cũ).
    - `saveAnswer_whenAttemptSubmitted_rejected409AndNeverOverwrites_QZ0602`: kiểm sau khi Attempt `SUBMITTED` (kể cả còn trong giờ) cả ghi đè câu cũ lẫn chèn câu mới đều trả `409 ATTEMPT_ALREADY_SUBMITTED` và không thay đổi DB.
    - `saveAnswer_concurrentTwoTabsOnSameQuestion_serializedLastWriteWins_TC_QZ_06_02`: 2 luồng qua `CyclicBarrier(2)` gọi song song `PUT /attempts/{id}/answers/{q1}` được tuần tự hóa an toàn không lỗi trùng khóa (`1` dòng `quiz_answer`), và lượt ghi kế tiếp cập nhật đúng giá trị mới nhất.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-06`, `AC-QZ-06`, `AC-QZ-07`, `§5.2`, `§11` case 6, `plans/sprint-2/qz-06-autosave-recovery.md` (`QZ-06.02`), `docs/tests/sprint-2/qz-06.md` (`TC-QZ-06-02`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Upsert `quiz_answer` hoạt động trong cửa sổ đến hết `Effective End Time + 5s`; sau 5s hoặc sau khi `SUBMITTED` bị từ chối `409` và không ghi đè; 2 tab đồng thời trên cùng câu được tuần tự hóa an toàn; không hồi quy 157 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **161/161 PASS** (7/7 trong `QuizAutosaveIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-06.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-06.03` (xếp tuần tự yêu cầu theo câu trong cùng tab trên frontend), `QZ-06.04` (trạng thái đang lưu / đã lưu / mất kết nối chỉ báo đã lưu sau khi server xác nhận), `QZ-06.05` (lưu bản tạm `localStorage` theo đúng Attempt & khôi phục đáp án từ server khi quay lại): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAutosaveIntegrationTest.txt`.


---

## QZ-06.03 — Xếp tuần tự yêu cầu autosave theo từng câu trong cùng tab (Frontend)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 07:30 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-06` / `QZ-06.03` (Nối `quizService.saveAnswer(attemptId, questionId, optionId)` với API thật `PUT /api/v1/attempts/{attemptId}/answers/{questionId}`; xây dựng hàng đợi thuần hàm `createPerQuestionAutosaveQueue` bảo đảm tối đa 1 request in-flight cho mỗi `questionId` trong cùng tab, gộp các thay đổi liên tiếp A → B → C về lựa chọn mới nhất, bỏ qua lỗi/gửi lại của lựa chọn cũ A nếu B đã được chọn nên A không bao giờ ghi đè B theo `TC-QZ-06-02`, đồng thời cho phép các câu khác nhau lưu độc lập; gắn hàng đợi vào `QuizTakeView.jsx` và tách `const timerReady = secondsRemaining !== null` đóng ghi chú lint từ `QZ-04.05`).
- **Đầu ra / file liên quan:**
  - `frontend/src/services/quizService.js` (nối thật `saveAnswer(attemptId, questionId, optionId)` → `PUT /attempts/${attemptId}/answers/${questionId}`)
  - `frontend/src/components/class/quizAutosaveQueue.js` (`createPerQuestionAutosaveQueue`: hàng đợi tuần tự theo `questionId`, coalescing lựa chọn mới nhất, drop lỗi/retry của lựa chọn đã bị thay thế, hỗ trợ `cancel()`)
  - `frontend/src/components/class/QuizTakeView.jsx` (gắn `createPerQuestionAutosaveQueue` theo `attempt.id`, gọi `enqueue(questionId, optionId)` trong `handleSelectOption`, dọn `queue.cancel()` khi unmount/đổi attempt, tách `const timerReady = secondsRemaining !== null`)
  - `frontend/test/quizAutosaveQueue.test.js` (5 unit tests Node: tuần tự A → B trên cùng câu, lỗi của A cũ không đè B mới theo `TC-QZ-06-02`, gộp nhanh A → B → C, hai câu khác nhau lưu độc lập, `cancel()` chặn gửi tiếp)
  - `frontend/package.json` (thêm script `test:quiz`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-06`, `AC-QZ-06`, `§11` case 6, `plans/sprint-2/qz-06-autosave-recovery.md` (`QZ-06.03`), `docs/tests/sprint-2/qz-06.md` (`TC-QZ-06-02`).
  - Lệnh: `npm --prefix frontend run test:quiz && npm --prefix frontend run test:documents && npm --prefix frontend run build`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Yêu cầu cùng câu trong 1 tab chạy tuần tự (max concurrency = 1), lựa chọn cũ lỗi không ghi đè lựa chọn mới; 5/5 `test:quiz`, 4/4 `test:documents` và `vite build` đều xanh.
  - Thực tế: `test:quiz` **5/5 PASS**, `test:documents` **4/4 PASS**, `npm --prefix frontend run build` **PASS** (1.11s).
  - Trạng thái step `QZ-06.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-06.04` (hiển thị đầy đủ trạng thái đang lưu / đã lưu / mất kết nối, chỉ báo đã lưu sau khi server xác nhận và xử lý lỗi mạng/409), `QZ-06.05` (lưu bản tạm `localStorage` theo đúng Attempt & trả/khôi phục đáp án đã lưu từ server khi quay lại): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `frontend/test/quizAutosaveQueue.test.js` (5/5 PASS), `frontend/dist/`.


---

## QZ-06.04 — Gắn trạng thái đang lưu, đã lưu và mất kết nối (Frontend, chỉ báo đã lưu khi server xác nhận)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 07:40 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-06` / `QZ-06.04` (Xử lý triệt để ghi chú từ `QZ-06.03` về theo dõi lỗi liên câu: bổ sung `failedCount`, `hasSavedAny`, `retryFailed()` và hàm thuần `deriveAutosaveStatus` trong `quizAutosaveQueue.js` để tuyệt đối không hiển thị *All changes saved* khi đang mất kết nối, khi còn bất kỳ câu nào đang lưu/chờ gửi, hoặc khi một câu khác còn lỗi chưa được server xác nhận; nối sự kiện `online`/`offline` của trình duyệt + tự gọi `retryFailed()` khi có mạng trở lại, xử lý `409 ATTEMPT_ALREADY_SUBMITTED` / `ATTEMPT_TIME_EXPIRED`, và hiển thị `STRINGS.quizzes.offlineIndicator` ngay trong khe `subtitle` sẵn có của `PageHeader` trong `QuizTakeView.jsx` giữ nguyên thiết kế giao diện).
- **Đầu ra / file liên quan:**
  - `frontend/src/components/class/quizAutosaveQueue.js` (thêm `deriveAutosaveStatus`, theo dõi `failed`/`failedOptionId`/`failedCount`/`hasSavedAny`, thêm `retryFailed()`, thêm `isCancelled()` và chặn `if (!cancelled)` trong khối `finally` của `drain()` để không bắn `onStateChange` sau khi `cancel()`)
  - `frontend/src/components/class/QuizTakeView.jsx` (nối `deriveAutosaveStatus`, lắng nghe `window` `online`/`offline` + `retryFailed()`, chặn `syncStatus`/`handleOnline`/`handleOffline` khi `queue.isCancelled()`, xử lý `409 ATTEMPT_ALREADY_SUBMITTED` & `ATTEMPT_TIME_EXPIRED`, hiển thị `offlineIndicator` trong khe `subtitle` sẵn có)
  - `frontend/src/constants/strings.js` (thêm `quizzes.offlineIndicator: 'Connection lost. Waiting to save...'`)
  - `frontend/test/quizAutosaveQueue.test.js` (+4 tests, tổng 9/9: kiểm câu 1 lỗi + câu 2 lưu thành công vẫn giữ trạng thái `offline` không báo `saved` cho đến khi `retryFailed()` cứu câu 1 thành công; kiểm thứ tự ưu tiên của `deriveAutosaveStatus`; hồi quy `cancel()` trong `onError` `ATTEMPT_TIME_EXPIRED` không để `finally` ghi đè `saveStatus` sang `offline`; hồi quy request đang bay hoàn tất sau `cancel()`/unmount không bắn callback)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-06`, `AC-QZ-06`, `§9.3`, `plans/sprint-2/qz-06-autosave-recovery.md` (`QZ-06.04`), `docs/tests/sprint-2/qz-06.md` (`TC-QZ-06-01`).
  - Lệnh: `npm --prefix frontend run test:quiz && npm --prefix frontend run test:documents && npm --prefix frontend run build`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Chỉ báo *All changes saved* chỉ hiện sau khi server xác nhận và không có câu nào đang lưu/lỗi/mất mạng; khi mất mạng hoặc có lỗi câu khác thì hiện *Connection lost. Waiting to save...*; tự thử lại câu lỗi khi có mạng lại; sau `cancel()` (do `ATTEMPT_TIME_EXPIRED`/`SUBMITTED`/unmount) không còn bắn callback ghi đè trạng thái; build & unit tests xanh.
  - Thực tế: `test:quiz` **9/9 PASS**, `test:documents` **4/4 PASS**, `npm --prefix frontend run build` **PASS** (1.16s).
  - Trạng thái step `QZ-06.04`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-06.05` (bổ sung `savedAnswers` vào phản hồi `POST /quizzes/{id}/attempts`, lưu bản tạm `localStorage` gắn đúng `studentId + quizId + attemptId`, khôi phục từ server khi quay lại và đồng bộ lại đáp án chưa kịp lưu): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `frontend/test/quizAutosaveQueue.test.js` (9/9 PASS), `frontend/dist/`.


---

## QZ-06.05 — Lưu bản tạm `localStorage` theo đúng Attempt và khôi phục đáp án từ server khi quay lại (`TC-QZ-06-01`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 07:50 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-06` / `QZ-06.05` (Bổ sung `savedAnswers` (`Map<Long, Long>`: `questionId -> selectedOptionId`) vào `QuizAttemptResponse` của `POST /api/v1/quizzes/{id}/attempts` đọc từ `quiz_answer` theo đúng `attemptId`; xây dựng `quizDraftStorage.js` lưu bản tạm `localStorage` cách ly tuyệt đối theo khóa `learnclass:quiz-draft:s{studentId}:q{quizId}:a{attemptId}` và `reconcileRecoveredAnswers` lấy đáp án trên server làm gốc, chỉ đồng bộ lại các lựa chọn chưa kịp lưu hợp lệ của đúng Attempt đó; nối vào `quizService.js` và `QuizTakeView.jsx` giữ nguyên thiết kế giao diện; cập nhật `docs/api.md` và `docs/ui-index.md`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/dto/QuizAttemptResponse.java` (bổ sung trường `Map<Long, Long> savedAnswers`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (đọc `quizAnswerRepository.findByAttemptId(attempt.getId())` điền `savedAnswers` trong `buildAttemptResponse`)
  - `backend/src/test/java/com/learnclass/quiz/QuizAutosaveIntegrationTest.java`:
    - `resumeAttempt_restoresSavedAnswersFromServerScopedPerStudentAndQuiz_TC_QZ_06_01`: kiểm tra Student 1 & Student 2 trên Quiz A & Quiz B cùng tồn tại; khi resume mỗi học sinh và mỗi Quiz chỉ khôi phục đúng `savedAnswers` của chính Attempt đó, không lẫn giữa học sinh hay Quiz.
  - `frontend/src/components/class/quizDraftStorage.js` (`buildAttemptDraftKey`, `readAttemptDraft`, `writePendingAnswer`, `clearPendingAnswer`, `clearAttemptDraft`, `reconcileRecoveredAnswers`)
  - `frontend/src/services/quizService.js` (truyền `savedAnswers` từ `POST /quizzes/{id}/attempts`)
  - `frontend/src/components/class/QuizTakeView.jsx` (khôi phục `mergedAnswers` khi mở/tải lại lượt, lưu bản tạm theo `studentId + quizId + attemptId` khi chọn, xóa bản tạm câu đã được server xác nhận trong `onSaved`, xóa toàn bộ bản tạm khi nộp/`ATTEMPT_ALREADY_SUBMITTED`, tự xếp lại hàng đợi đồng bộ các đáp án chưa kịp gửi)
  - `frontend/test/quizDraftStorage.test.js` (4 unit tests: cách ly khóa theo `studentId`/`quizId`/`attemptId`, `clearPendingAnswer` không xóa nhầm lựa chọn mới hơn, `reconcileRecoveredAnswers` lấy server làm gốc & lọc dữ liệu ngoại lai, chịu lỗi JSON hỏng)
  - `frontend/package.json` (gộp `test/quizDraftStorage.test.js` vào `test:quiz`)
  - `docs/api.md`, `docs/ui-index.md` (cập nhật `savedAnswers` và bảng tra `QuizTakeView.jsx`)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-06`, `AC-QZ-06`, `§9.3`, `§11` case 6–7, `plans/sprint-2/qz-06-autosave-recovery.md` (`QZ-06.05`), `docs/tests/sprint-2/qz-06.md` (`TC-QZ-06-01`, `TC-QZ-06-02`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
  - Lệnh: `npm --prefix frontend run test:quiz && npm --prefix frontend run test:documents && npm --prefix frontend run build`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Resume Attempt khôi phục đúng `savedAnswers` từ server cách ly theo học sinh/Quiz/Attempt; bản tạm `localStorage` cách ly theo `s{studentId}:q{quizId}:a{attemptId}` và tự đồng bộ lại khi quay lại; toàn bộ test backend, frontend và build đều xanh.
  - Thực tế: `mvn -f backend/pom.xml clean test` **162/162 PASS** (8/8 `QuizAutosaveIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`); `test:quiz` **13/13 PASS**, `test:documents` **4/4 PASS**, `npm --prefix frontend run build` **PASS** (1.06s).
  - Trạng thái step `QZ-06.05`: **PASS · Đạt** (chờ duyệt & browser acceptance `TC-QZ-06-01`, `TC-QZ-06-02` để đóng case **`QZ-06`** và sang **`QZ-09`**).
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - Chờ người phụ trách review, duyệt **`QZ-06.05`** và nghiệm thu trình duyệt **`TC-QZ-06-01`**, **`TC-QZ-06-02`** để đóng case **`QZ-06`** trước khi sang **`QZ-09`** (Tính điểm Quiz dùng chung).
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizAutosaveIntegrationTest.txt`, `frontend/test/quizDraftStorage.test.js` (4/4 PASS), `frontend/test/quizAutosaveQueue.test.js` (9/9 PASS).


---

## QZ-06 — Nghiệm thu trình duyệt `TC-QZ-06-01`, `TC-QZ-06-02` và đóng case (`QZ-06.01`..`QZ-06.05`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 08:04 (UTC+07:00), nhánh `feature/quiz`, người phụ trách xác nhận duyệt `QZ-06.05` và browser acceptance **`TC-QZ-06-01`**, **`TC-QZ-06-02`** **PASS**.
- **Trạng thái case `QZ-06` (`QZ-06.01`..`QZ-06.05`):** **PASS · Đạt** (`mvn -f backend/pom.xml clean test` **162/162 PASS**, `test:quiz` **13/13 PASS**, `test:documents` **4/4 PASS**, `npm --prefix frontend run build` **PASS**, browser `TC-QZ-06-01` & `TC-QZ-06-02` **PASS**).
- **Next action:** Triển khai **`QZ-09.01`** (Tính điểm Quiz dùng chung).


---

## QZ-09.01 — Xác định tập câu hỏi và khóa đáp án chuẩn ở backend

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 08:06 (UTC+07:00), nhánh `feature/quiz` (commit `fc2cfb2`), module QZ (M4).
- **Case / step đã làm:** `QZ-09` / `QZ-09.01` (Tạo `QuizScoringService` cùng bản ghi bất biến `AnswerKey(quizId, correctOptionIdByQuestionId)`; triển khai `loadAnswerKey(quizId)` tải tập câu hỏi đã chốt của đề và toàn bộ lựa chọn bằng 2 truy vấn batch không N+1, cùng hàm thuần `buildAnswerKey` kiểm tra chặt đề phải có ≥1 câu, không trùng `questionId` và mỗi câu có đúng 1 lựa chọn `isCorrect = true` — mọi câu có trọng số bằng nhau và `totalQuestions()` lấy trực tiếp từ đề đã chốt).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizScoringService.java` (`AnswerKey`, `loadAnswerKey(quizId)`, `buildAnswerKey(quizId, questions, options)`)
  - `backend/src/test/java/com/learnclass/quiz/QuizScoringServiceTest.java`:
    - `loadAnswerKey_resolvesLockedQuestionSetAndCorrectOptionIdsScopedToQuiz_QZ0901`: kiểm tải khóa đáp án 3 câu từ DB đúng `totalQuestions = 3`, đúng `correctOptionId` từng câu và không lẫn câu hỏi từ Quiz khác.
    - `buildAnswerKey_rejectsEmptyQuiz_zeroCorrect_andMultipleCorrect_QZ0901`: kiểm fail-fast `IllegalStateException` khi đề rỗng, câu có 0 đáp án đúng hoặc câu có ≥2 đáp án đúng.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-02`, `QZ-03`, `QZ-09`, `AC-QZ-09`, `§5.1`, `plans/sprint-2/qz-09-score-quiz.md` (`QZ-09.01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: `loadAnswerKey(quizId)` xác định đúng tập câu hỏi & đúng 1 `correctOptionId`/câu thuộc đề đã chốt, trọng số bằng nhau, không N+1; dữ liệu hỏng bị chặn sớm; không hồi quy 162 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **164/164 PASS** (2/2 `QuizScoringServiceTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-09.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-09.02` (so sánh `optionId` thực tế cho từng câu — thứ tự trộn không làm sai điểm), `QZ-09.03` (tính số đúng, tổng số câu và điểm thang 10 làm tròn `HALF_UP` 2 chữ số), `QZ-09.04` (điểm dùng lại thống nhất cho cả nộp thủ công `QZ-08` và tự thu `QZ-07`): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizScoringServiceTest.txt`.


---

## QZ-09.02 — So sánh `optionId` thực tế cho từng câu (không phụ thuộc thứ tự trộn / nhãn A/B/C/D)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 09:16 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-09` / `QZ-09.02` (Bổ sung `QuizScoringService.countCorrectAnswers(AnswerKey, Map<Long, Long>)` và overload nhận `List<QuizAnswer>`: duyệt trực tiếp tập câu hỏi chuẩn của đề trong `AnswerKey` và đối chiếu đúng `optionId` thực tế; thứ tự trộn câu/lựa chọn và nhãn hiển thị A/B/C/D hoàn toàn không ảnh hưởng kết quả; câu bỏ trống (`null`/thiếu), đáp án sai, `optionId` của câu khác và `questionId` ngoài đề đều tính 0 điểm).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizScoringService.java` (`countCorrectAnswers(AnswerKey, Map<Long, Long>)` và `countCorrectAnswers(AnswerKey, List<QuizAnswer>)`)
  - `backend/src/test/java/com/learnclass/quiz/QuizScoringServiceTest.java`:
    - `countCorrectAnswers_comparesActualOptionIdRegardlessOfShuffledPresentationOrder_QZ0902`: sinh thứ tự trộn cả câu lẫn lựa chọn (`new Random(42L)`) cho đề 3 câu, kiểm chọn 2 `optionId` đúng + 1 câu bỏ trống trả `2` và chọn đủ 3 `optionId` đúng qua danh sách `QuizAnswer` trả `3` bất kể thứ tự trộn.
    - `countCorrectAnswers_treatsBlankWrongAndForeignAnswersAsIncorrect_QZ0902`: kiểm `null`/rỗng trả `0`, câu bỏ trống (`null`) trả `0`, gửi `correctOptionId` của câu 1 cho câu 2 trả `0`, `questionId` ngoài đề bị bỏ qua.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-05`, `QZ-09`, `AC-QZ-05`, `AC-QZ-09`, `plans/sprint-2/qz-09-score-quiz.md` (`QZ-09.02`), `docs/tests/sprint-2/qz-09.md` (`TC-QZ-09-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Chấm strictly theo `optionId` thực tế bất kể thứ tự trộn; câu bỏ trống/sai/ngoại lai đều tính 0; không hồi quy 164 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **166/166 PASS** (4/4 `QuizScoringServiceTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-09.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-09.03` (tính số đúng, tổng số câu và điểm thang 10 làm tròn `HALF_UP` 2 chữ số theo `QZ-09`), `QZ-09.04` (đặt phép tính ở một điểm dùng lại thống nhất cho cả nộp thủ công `QZ-08` và tự thu `QZ-07`): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizScoringServiceTest.txt`.


---

## QZ-09.03 — Tính số đúng, tổng số câu và điểm thang 10 làm tròn `HALF_UP` 2 chữ số (`ScoreResult`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 09:38 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-09` / `QZ-09.03` (Bổ sung `ScoreResult(int correctCount, int totalQuestions, BigDecimal score)`, `calculateScore(correctCount, totalQuestions)` dùng `BigDecimal.valueOf(correctCount).multiply(BigDecimal.TEN).divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP)`, và hai overload `evaluate(AnswerKey, Map/List)` dùng được cho cả API response lẫn lưu `quiz_attempt.score`; đồng thời sửa thứ tự kiểm `answerKey == null` trước trong `countCorrectAnswers(AnswerKey, List<QuizAnswer>)` cho khớp với overload `Map`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizScoringService.java` (thêm `ScoreResult`, `calculateScore`, `evaluate(AnswerKey, Map)`, `evaluate(AnswerKey, List)`; sửa null-guard đầu hàm ở `countCorrectAnswers(AnswerKey, List)`)
  - `backend/src/test/java/com/learnclass/quiz/QuizScoringServiceTest.java`:
    - `calculateScore_roundsHalfUpToTwoDecimalsOnTenPointScale_QZ0903`: kiểm `2/3 -> 6.67` (`AC-QZ-09`/`TC-QZ-09-01`), `1/3 -> 3.33`, `0/3 -> 0.00`, `3/3 -> 10.00`, `1/8 -> 1.25`, biên `.xx5` `HALF_UP` (`1/16 -> 0.63`, `3/16 -> 1.88`) và kiểm đầu vào sai (`totalQuestions <= 0`, `correctCount < 0`, `correctCount > totalQuestions`).
    - `evaluate_returnsScoreResultAndAlignsNullAnswerKeyGuardOnListOverload_QZ0903`: kiểm `countCorrectAnswers(null, null)` & `(null, List.of())` ném `IllegalArgumentException`; kiểm `evaluate(key, map)` và `evaluate(key, list)` trả cùng `ScoreResult(2, 3, 6.67)`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-09`, `AC-QZ-09`, `§5.1`, `§11` case 13, `plans/sprint-2/qz-09-score-quiz.md` (`QZ-09.03`), `docs/tests/sprint-2/qz-09.md` (`TC-QZ-09-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Công thức `BigDecimal` làm tròn `HALF_UP` đúng mọi mốc biên kể cả `.xx5` và `0.00`; `List` overload kiểm `answerKey == null` nhất quán với `Map` overload; không hồi quy 166 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **168/168 PASS** (6/6 `QuizScoringServiceTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-09.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-09.04` (đặt phép tính ở một điểm dùng lại duy nhất `scoreAttempt` cho hai luồng chốt nộp thủ công `QZ-08` và tự thu `QZ-07`, xác minh hai luồng trả cùng kết quả với cùng bộ đáp án): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizScoringServiceTest.txt`.


---

## QZ-09.04 — Đặt phép tính ở một điểm dùng lại duy nhất cho hai luồng chốt (`scoreAnswers` & `scorePersistedAttempt`)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 10:09 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-09` / `QZ-09.04` (Tiêm `QuizAnswerRepository` vào `QuizScoringService`, mở điểm chấm dùng chung duy nhất `scoreAnswers(quizId, Map<Long, Long>)` cho luồng nộp thủ công `QZ-08` và `scorePersistedAttempt(quizId, attemptId)` cho luồng tự thu `QZ-07` — cả hai quy về đúng một đường `loadAnswerKey` → `countCorrectAnswers` → `calculateScore`; xác minh hai đường trả cùng `ScoreResult(2, 3, 6.67)` với cùng bộ đáp án 2 đúng + 1 trống và `0.00` khi 0 câu trả lời).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizScoringService.java` (tiêm `QuizAnswerRepository`, bổ sung `scoreAnswers(quizId, Map)` và `scorePersistedAttempt(quizId, attemptId)` dùng lại trực tiếp `scoreAnswers`)
  - `backend/src/test/java/com/learnclass/quiz/QuizScoringServiceTest.java`:
    - `sharedScoringEntryPoint_producesIdenticalResultForManualMapAndPersistedAttemptAnswers_QZ0904`: tạo đề 3 câu bật trộn, kiểm tra Attempt 0 đáp án trả `ScoreResult(0, 3, 0.00)`, sau đó lưu 2 đáp án đúng + 1 trống và xác minh `scoreAnswers(quizId, manualMap)` và `scorePersistedAttempt(quizId, attemptId)` trả cùng `ScoreResult(2, 3, 6.67)`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-09`, `AC-QZ-09`, `§5.1`, `§11` case 13, `plans/sprint-2/qz-09-score-quiz.md` (`QZ-09.04`), `docs/tests/sprint-2/qz-09.md` (`TC-QZ-09-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hai điểm vào cho luồng nộp thủ công và luồng tự thu dùng chung một phép tính duy nhất, trả kết quả giống hệt nhau (`2/3 -> 6.67`, `0/3 -> 0.00`); không hồi quy 168 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **169/169 PASS** (7/7 `QuizScoringServiceTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-09.04`: **PASS · Đạt** (phạm vi hàm chấm dùng chung `QZ-09.01`..`QZ-09.04` đã hoàn tất, chờ duyệt bàn giao để sang **`QZ-08`**).
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - **Phân tách rõ phạm vi `TC-QZ-09-01`:** `QZ-09` đã xác minh xong điểm chấm dùng chung ở tầng service (`scoreAnswers` & `scorePersistedAttempt` trả cùng `2/3` và `6.67`). Vế kiểm thử đầu-cuối qua hai luồng thật ("một nộp thủ công và một tự thu") trong `TC-QZ-09-01` phụ thuộc vào **`QZ-08`** (nộp thủ công) và **`QZ-07`** (tự thu) — sẽ được nghiệm thu đầy đủ sau khi hai case đó hoàn tất.
  - Chờ người phụ trách review và duyệt **`QZ-09.04`** (bàn giao `QZ-09` scoring-service scope) trước khi tiếp tục **`QZ-08.01`** (Nộp thủ công theo đáp án trên màn hình).
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizScoringServiceTest.txt`.


---

## QZ-08.01 — Chốt payload ảnh chụp toàn lượt nộp thủ công và biểu diễn câu bỏ trống

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 10:23 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-08` / `QZ-08.01` (Chốt hợp đồng `SubmitAttemptRequest(List<AnswerItem> answers)` & `SubmitAttemptResponse(attemptId, quizId, status, submitTime, correctCount, totalQuestions, score)` cho `POST /api/v1/attempts/{attemptId}/submit`; triển khai hàm thuần `QuizAttemptService.normalizeSubmitSnapshot(SubmitAttemptRequest)` hiểu payload là ảnh chụp toàn lượt tại lúc xác nhận: `answers` bắt buộc khác null (`[]` khi bỏ trống toàn bộ), câu bỏ trống biểu diễn thống nhất bằng bỏ qua hoặc `optionId = null`, từ chối phần tử/`questionId` rỗng hoặc trùng `questionId` bằng `400 VALIDATION_ERROR` kèm `fieldErrors` theo chỉ số; cập nhật `docs/api.md`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/dto/SubmitAttemptRequest.java` (`answers: [{ questionId, optionId }]`)
  - `backend/src/main/java/com/learnclass/quiz/dto/SubmitAttemptResponse.java` (`attemptId`, `quizId`, `status`, `submitTime`, `correctCount`, `totalQuestions`, `score`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (`normalizeSubmitSnapshot(SubmitAttemptRequest)`)
  - `docs/api.md` (bổ sung đặc tả payload ảnh chụp và biểu diễn câu bỏ trống cho `POST /attempts/{id}/submit`)
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitTest.java`:
    - `normalizeSubmitSnapshot_handlesSelectedExplicitNullBlankAndOmittedBlank_QZ0801`: kiểm chuẩn hóa câu có đáp án, câu `optionId = null`, câu bỏ qua, và mảng rỗng `[]` (bỏ trống toàn bộ).
    - `normalizeSubmitSnapshot_rejectsMissingAnswersNullQuestionIdAndDuplicates_QZ0801`: kiểm từ chối `body == null`, `answers == null`, phần tử/`questionId` null, trùng `questionId` bằng `400 VALIDATION_ERROR` kèm `fieldErrors`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-08`, `AC-QZ-08`, `§5.2`, `plans/sprint-2/qz-08-manual-submit.md` (`QZ-08.01`), `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Payload nộp được chuẩn hóa nhất quán thành ảnh chụp toàn lượt (câu bỏ trống qua `optionId = null` hay bỏ qua đều cho kết quả như nhau), payload lỗi trả `400 VALIDATION_ERROR`; không hồi quy 169 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **171/171 PASS** (2/2 `QuizManualSubmitTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-08.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-08.02` (xác minh chủ Attempt, thời điểm nhận ≤ `Effective End Time + 5s` và quan hệ `questionId`/`optionId` thuộc đề), `QZ-08.03` (giao dịch thay bộ đáp án, chấm qua `QuizScoringService` và chuyển `SUBMITTED`), `QZ-08.04` (idempotent nộp lặp & chặn autosave sau chốt), `QZ-08.05` (nối UI xác nhận + đếm câu trống + gửi toàn bộ đáp án trên màn hình), `QZ-08.06` (xử lý mất phản hồi sau nộp bằng cách đọc trạng thái Attempt): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizManualSubmitTest.txt`.


---

## QZ-08.02 — Xác minh chủ Attempt, cửa sổ nhận 5 giây và quan hệ câu hỏi–lựa chọn trên `POST /api/v1/attempts/{attemptId}/submit`

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 10:41 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-08` / `QZ-08.02` (Nối `POST /api/v1/attempts/{attemptId}/submit` trong `QuizAttemptController` và `QuizAttemptService.submitAttempt`/`submitAttemptAt` dưới khóa `PESSIMISTIC_WRITE` trên `quiz_attempt`; giữ cả `seenQuestionIds` trong `SubmitSnapshot` để kiểm mọi `questionId` kể cả khi `optionId == null` đều thuộc đề của Attempt (`400 INVALID_ANSWER`), kiểm mọi `optionId` khác null thuộc đúng `questionId` đó (`400 INVALID_ANSWER`), kiểm quyền chủ Attempt (`401`/`403`/`404`) và cửa sổ nhận `serverNow <= effectiveEndTime + 5s` (`409 ATTEMPT_TIME_EXPIRED`); bảo đảm mọi nhánh lỗi giữ nguyên `quiz_answer` và `quiz_attempt`; đồng thời sửa anchor link `QZ-09` trong `CURRENT.md`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (thêm `SubmitSnapshot(seenQuestionIds, selectedByQuestion)`, `submitAttempt`, `submitAttemptAt`, `validateSubmitSnapshotBelongsToQuiz`)
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java` (thêm `POST /attempts/{attemptId}/submit`)
  - `docs/api.md` (cập nhật đặc tả xác minh `POST /attempts/{id}/submit`)
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitTest.java` (cập nhật kiểm `seenQuestionIds` giữ cả câu có `optionId = null`)
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitIntegrationTest.java`:
    - `submitAttempt_accessControlAndMissingAttempt_401_403_404_QZ0802`: kiểm `401`/`403`/`404` không đổi DB.
    - `submitAttempt_graceWindowBoundary_exact5sAllowed_after5sRejected409WithoutMutatingDb_QZ0802`: kiểm đúng mốc `+5s` hợp lệ, `+5s + 1µs` và quá hạn HTTP trả `409 ATTEMPT_TIME_EXPIRED` và giữ nguyên `quiz_answer`/`quiz_attempt`.
    - `submitAttempt_rejectsForeignQuestionEvenWithNullOption_andInvalidOptionsWithoutMutatingDb_QZ0802`: kiểm thiếu `answers` (`400 VALIDATION_ERROR`), `questionId` không tồn tại hoặc thuộc đề khác ngay cả khi `optionId = null` (`400 INVALID_ANSWER`), `optionId` thuộc câu khác/đề khác/không tồn tại (`400 INVALID_ANSWER`) đều giữ nguyên DB; snapshot hợp lệ trả `200 OK`.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-08`, `AC-QZ-08`, `§5.2`, `plans/sprint-2/qz-08-manual-submit.md` (`QZ-08.02`), `docs/api.md`.
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Mọi request sai quyền, quá ân hạn `+5s`, thiếu `answers`, hoặc chứa `questionId`/`optionId` ngoài đề (kể cả khi `optionId = null`) đều bị từ chối đúng mã và không thay đổi `quiz_answer`/`quiz_attempt`; không hồi quy 171 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **174/174 PASS** (2/2 `QuizManualSubmitTest` + 3/3 `QuizManualSubmitIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-08.02`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-08.03` (giao dịch thay thế bộ `quiz_answer` bằng snapshot trên màn hình, chấm qua `QuizScoringService.scoreAnswers` và chuyển `SUBMITTED` với `submitTime = serverNow`), `QZ-08.04` (xử lý idempotent khi nộp lặp và chặn autosave đến sau khi đã chốt), `QZ-08.05` (nối UI xác nhận + đếm câu trống + gửi toàn bộ đáp án trên màn hình), `QZ-08.06` (xử lý mất phản hồi sau nộp bằng cách đọc trạng thái Attempt): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizManualSubmitIntegrationTest.txt`.


---

## QZ-08.03 — Chốt giao dịch thay bộ đáp án, chấm điểm và chuyển `SUBMITTED` (`Submit Time` server UTC)

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 10:49 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-08` / `QZ-08.03` (Tiêm `QuizScoringService` vào `QuizAttemptService`; trong cùng giao dịch khóa `PESSIMISTIC_WRITE` trên `quiz_attempt` của `submitAttemptAt`: thay thế nguyên tử tập bản ghi `quiz_answer` bằng `snapshot.selectedByQuestion()` qua `replaceAttemptAnswers` — cập nhật câu có lựa chọn mới, xóa câu bỏ trống/bỏ qua, chèn câu chưa autosave; chấm điểm qua `quizScoringService.scoreAnswers(attempt.getQuizId(), snapshot.selectedByQuestion())`; chuyển `attempt.status = SUBMITTED`, ghi `submitTime = serverNow` (server UTC) và `score = scoreResult.score()`, trả `SubmitAttemptResponse`; cập nhật `docs/api.md`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (tiêm `QuizScoringService`, triển khai `replaceAttemptAnswers` + chấm qua `quizScoringService.scoreAnswers` + chuyển `SUBMITTED` & lưu `submitTime`/`score` trong `submitAttemptAt`)
  - `docs/api.md` (cập nhật đặc tả thay bộ đáp án nguyên tử, chấm điểm và chuyển `SUBMITTED` trên `POST /attempts/{id}/submit`)
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitIntegrationTest.java`:
    - Cập nhật `submitAttempt_graceWindowBoundary_exact5sAllowed_after5sRejected409WithoutMutatingDb_QZ0802`: xác minh cả nhánh từ chối `+5s + 1µs` không đổi DB lẫn nhánh đúng mốc `+5s` chốt `SUBMITTED` với `submitTime == effectiveEnd + 5s` và điểm `5.00`.
    - Thêm `submitAttempt_overridesAutosavedWithScreenSnapshot_scoresAndTransitionsToSubmitted_QZ0803`: đề 3 câu bật trộn cả 2 cờ (`TC-QZ-05-01` scoring-by-`optionId` & `AC-QZ-08`/`AC-QZ-09`); server đã autosave A sai cho Q1 và Q3, màn hình nộp Q1=B đúng (đè A), Q2=B đúng (chưa autosave), Q3 bỏ trống (xóa A đã autosave) → `status = SUBMITTED`, `correctCount = 2`, `totalQuestions = 3`, `score = 6.67`, `submitTime` theo giờ server UTC, DB `quiz_answer` chỉ còn 2 dòng Q1=B & Q2=B; đồng thời kiểm nộp rỗng `[]` xóa sạch đáp án đã autosave và ghi `score = 0.00` (`Spec.md` §11 case 13).
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-08`, `AC-QZ-08`, `QZ-09`, `AC-QZ-09`, `QZ-05`, `§5.2`, `§11` case 13, `plans/sprint-2/qz-08-manual-submit.md` (`QZ-08.03`), `docs/tests/sprint-2/qz-08.md` (`TC-QZ-08-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Snapshot trên màn hình ghi đè đáp án autosave cũ, câu bỏ trống bị xóa khỏi `quiz_answer` và tính 0 điểm, chấm điểm qua `QuizScoringService` (`2/3 -> 6.67`, `0/2 -> 0.00`), `status = SUBMITTED` và `submitTime = serverNow`; không hồi quy 174 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **175/175 PASS** (2/2 `QuizManualSubmitTest` + 4/4 `QuizManualSubmitIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-08.03`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-08.04` (đặt kiểm `attempt.getStatus() == SUBMITTED` TRƯỚC kiểm `serverNow.isAfter(graceEnd)` để nộp lặp kể cả sau ân hạn vẫn trả kết quả đã chốt idempotent không đổi điểm/đáp án, và xác minh autosave đến muộn sau chốt bị chặn `409 ATTEMPT_ALREADY_SUBMITTED`), `QZ-08.05` (nối UI xác nhận + đếm câu trống + gửi toàn bộ đáp án trên màn hình), `QZ-08.06` (xử lý mất phản hồi sau nộp): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizManualSubmitIntegrationTest.txt`.


---

## QZ-08.04 — Xử lý nộp lặp idempotent, chặn autosave sau chốt và kiểm rollback / cạnh tranh

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-26 11:01 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-08` / `QZ-08.04` (Đặt nhánh kiểm `attempt.getStatus() == QuizAttemptStatus.SUBMITTED` ngay sau kiểm quyền chủ Attempt và TRƯỚC kiểm cửa sổ ân hạn `graceEnd` trong `QuizAttemptService.submitAttemptAt`, trả nguyên kết quả đã chốt qua `quizScoringService.scorePersistedAttempt` mà không đổi đáp án, điểm hay `submitTime` — kể cả khi yêu cầu nộp lặp đến sau ân hạn hoặc gửi payload khác; giữ nguyên kiến trúc chấm hiện có; bổ sung đầy đủ 4 integration tests: nộp lặp trong & ngoài ân hạn + autosave đến muộn, xóa đáp án autosave bằng `optionId: null` tường minh, rollback giao dịch sau khi `replaceAttemptAnswers` đã flush, và cạnh tranh đồng thời giữa autosave với nộp thủ công; cập nhật `docs/api.md`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java` (thêm nhánh trả kết quả idempotent cho `attempt.getStatus() == SUBMITTED` trước `serverNow.isAfter(graceEnd)` trong `submitAttemptAt`)
  - `docs/api.md` (cập nhật đặc tả nộp lặp idempotent kể cả sau ân hạn trên `POST /attempts/{id}/submit`)
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitIntegrationTest.java` (+4 tests, tổng 8/8):
    - `submitAttempt_idempotentRepeatWithinAndAfterGrace_andLateAutosaveRejected_TC_QZ_08_01`: nộp lần đầu `1/2 = 5.00`, nộp lặp trong ân hạn với payload khác và nộp lặp sau ân hạn (`+60s`) với payload rỗng đều trả đúng `submitTime` & `5.00` ban đầu; autosave đến muộn trả `409 ATTEMPT_ALREADY_SUBMITTED` không đổi DB.
    - `submitAttempt_clearsAutosavedAnswerUsingExplicitNullOptionId_QZ0804`: xóa câu Q1 đã autosave bằng `{ questionId: q1, optionId: null }` và nộp Q2 đúng → Q1 bị xóa khỏi `quiz_answer`, điểm `5.00`.
    - `submitAttempt_rollsBackFlushedAnswerReplacementWhenScoringFails_QZ0804`: làm hỏng khóa đáp án Q1 để `replaceAttemptAnswers` flush xong rồi `scoreAnswers` ném `IllegalStateException` → xác minh `@Transactional` rollback hoàn toàn, khôi phục nguyên đáp án autosave cũ & `IN_PROGRESS`.
    - `submitAttempt_concurrentWithAutosave_preservesImmutableSubmittedAnswers_QZ0804`: 2 luồng qua `CyclicBarrier(2)` chạy song song `POST /submit` (Q1=B, Q2=B → `10.00`) và `PUT /answers/{q1}` (Q1=A sai) → bất kể thứ tự luồng, sau chốt DB luôn bất biến `SUBMITTED`, `10.00`, Q1=B & Q2=B.
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-08`, `AC-QZ-08`, `§5.2`, `§11` case 6, `plans/sprint-2/qz-08-manual-submit.md` (`QZ-08.04`), `docs/tests/sprint-2/qz-08.md` (`TC-QZ-08-01`).
  - Lệnh: `mvn -f backend/pom.xml clean test` trên `learnclass_test`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Nộp lặp trong & sau ân hạn đều idempotent giữ nguyên điểm/đáp án/`submitTime`; autosave sau chốt bị từ chối `409`; xóa đáp án bằng `optionId: null`, rollback sau flush và cạnh tranh autosave vs submit đều đạt; không hồi quy 175 test cũ.
  - Thực tế: `mvn -f backend/pom.xml clean test` **179/179 PASS** (2/2 `QuizManualSubmitTest` + 8/8 `QuizManualSubmitIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
  - Trạng thái step `QZ-08.04`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `QZ-08.05` (nối hộp thoại xác nhận, đếm câu trống và gửi ngay bộ đáp án đang hiện trên `QuizTakeView.jsx` + `quizService.submitAttempt`), `QZ-08.06` (xử lý mất phản hồi sau nộp bằng cách đọc trạng thái Attempt): chưa triển khai — chờ duyệt bước tiếp theo.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizManualSubmitIntegrationTest.txt`.

---

## QZ-08.05 — Nối hộp thoại xác nhận, đếm câu trống và gửi ngay bộ đáp án đang hiện

- **Thời điểm:** 2026-11-26 11:13 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-08.05` (`plans/sprint-2/qz-08-manual-submit.md`, `Spec.md` QZ-08, AC-QZ-08, `TC-QZ-08-01`)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizSubmitSnapshot.js` (mới):
    - `countUnansweredQuestions(questions, answers)` đếm chính xác câu chưa chọn / `null` theo danh sách câu của Attempt.
    - `buildSubmitSnapshot(questions, answers)` dựng snapshot toàn lượt `[{ questionId, optionId }]` lấy ngay bộ đáp án đang hiện trên màn hình (gồm cả lựa chọn chưa được autosave xác nhận) và biểu diễn tường minh câu bỏ trống bằng `optionId: null`.
    - `executeManualSubmit(...)`: chỉ hủy `autosaveQueue` và xóa bản tạm `localStorage` khi nộp thành công; khi gặp `ATTEMPT_TIME_EXPIRED` thì hủy `autosaveQueue` nhưng không xóa bản tạm; khi lỗi mạng / lỗi tạm thời khác thì giữ nguyên `autosaveQueue` sống, giữ nguyên `answers` và `localStorage` draft để không mất đáp án chưa lưu và vẫn cho phép tiếp tục làm, thử nộp lại hoặc khôi phục khi tải lại.
  - `frontend/src/services/quizService.js`: nối thật `submitAttempt(attemptId, answersSnapshot)` tới `POST /api/v1/attempts/{attemptId}/submit` với payload `{ answers }`.
  - `frontend/src/components/class/QuizTakeView.jsx`: nối `countUnansweredQuestions` và `executeManualSubmit`, bảo vệ `submittingRef`/`submittedRef` tránh autosave đang chạy đồng thời trả `409 ATTEMPT_ALREADY_SUBMITTED` bắn toast lỗi trùng khi nộp thành công, tự đóng hộp thoại xác nhận nếu hết giờ; giữ nguyên thiết kế UI hiện có.
  - `frontend/src/constants/strings.js`: bổ sung `submitModalTitle`, `submitConfirmMessage`, `submitSuccess`, `errors.submitFailed`, `errors.timeExpired` (tiếng Anh).
  - `frontend/test/quizSubmitSnapshot.test.js` & `frontend/package.json`: bổ sung 5 unit test kiểm đếm câu trống, snapshot toàn màn hình, cleanup khi thành công, giữ nguyên draft + autosave queue + khôi phục khi nộp thất bại và xử lý `ATTEMPT_TIME_EXPIRED`.
  - `docs/ui-index.md`: cập nhật tham chiếu `QZ-08.05` cho `QuizTakeView.jsx`, `quizService.js`, `STRINGS.quizzes`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **18/18 PASS** (9 `quizAutosaveQueue` + 4 `quizDraftStorage` + 5 `quizSubmitSnapshot`).
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.19s).
- **Phần còn lại / Theo dõi cho bước tiếp theo:**
  - **`QZ-08.06`:** Xử lý phản hồi bị mất sau khi nộp bằng cách đọc trạng thái Attempt từ Server (`TC-QZ-08-02`, `TC-QZ-08-03`) **và bổ sung integration test cạnh tranh concurrent submit-vs-submit ở backend**.
  - Nghiệm thu trình duyệt `TC-QZ-08-01`..`TC-QZ-08-03` thực hiện sau khi hoàn tất `QZ-08.06`.
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-08.05`** trước khi triển khai **`QZ-08.06`**.

---

## QZ-08.06 — Xử lý phản hồi bị mất sau khi nộp, sửa các điểm review và kiểm concurrent submit-vs-submit

- **Thời điểm:** 2026-11-26 11:23 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-08.06` (`plans/sprint-2/qz-08-manual-submit.md`, `Spec.md` QZ-08, §11.7, `TC-QZ-08-02`, `TC-QZ-08-03`)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizSubmitSnapshot.js`:
    - `isLostResponseError(err)` phân loại lỗi mất phản hồi (`ERR_NETWORK`, `ECONNABORTED`, không có HTTP status, hoặc `5xx`) tách biệt với lỗi 4xx xác định.
    - `reconcileAttemptStatusAfterSubmit(...)` đọc trạng thái Authoritative từ `GET /api/v1/quizzes/{quizId}`:
      - `SUBMITTED`: hủy `autosaveQueue`, xóa bản tạm `localStorage` để mở kết quả mà không tạo Attempt mới (`TC-QZ-08-02`).
      - `IN_PROGRESS` còn giờ: giữ nguyên `autosaveQueue` & `localStorage` draft, trả về `remainingSeconds`/`serverNowMs`/`effectiveEndMs` để tiếp tục đúng lượt và nộp lại (`TC-QZ-08-03`).
      - `EXPIRED` hoặc `serverTime >= effectiveEndTime`: hủy `autosaveQueue`, chuyển sang trạng thái chờ thu bài (`TC-QZ-08-03`).
      - `UNREACHABLE`: giữ nguyên queue & draft để tự đối chiếu lại ngay khi `window` phát sự kiện `online`.
  - `frontend/src/components/class/QuizTakeView.jsx`:
    - Bổ sung `mountedRef` bảo vệ toàn bộ callback bất đồng bộ (submit, reconciliation, `handleOnline`, autosave `onError`) khi unmount.
    - Chặn điều hướng quay lại khi đang nộp bài qua `handleBack` mà không làm đổi bố cục `PageHeader`.
    - Tính lại `secondsRemaining` ngay lập tức (`recomputeRemainingTime`) sau khi nộp thất bại (hoặc từ `serverTime`/`effectiveEndTime` mới nhất khi đối chiếu thành công), chuyển `isTimesUp = true` ngay nếu đã chạm `0`.
    - Bỏ qua cả `ATTEMPT_ALREADY_SUBMITTED` và `ATTEMPT_TIME_EXPIRED` trong autosave `onError` khi `submittingRef.current === true` để không can thiệp vào lệnh nộp thủ công đang chạy.
    - Tự động đối chiếu trạng thái Attempt khi mất phản hồi submit và khi kết nối lại (`handleOnline` đối chiếu trạng thái trước khi `retryFailed()`).
    - Giữ nguyên hoàn toàn thiết kế UI hiện có.
  - `frontend/test/quizSubmitSnapshot.test.js`: bổ sung 5 unit test cho `QZ-08.06` (`isLostResponseError` + 4 nhánh `SUBMITTED`/`IN_PROGRESS`/`EXPIRED`/`UNREACHABLE`).
  - `backend/src/test/java/com/learnclass/quiz/QuizManualSubmitIntegrationTest.java`: bổ sung integration test cạnh tranh **concurrent submit-vs-submit** (`submitAttempt_concurrentSubmitVsSubmit_bothReturnIdenticalWinningResult_QZ0806` với `CyclicBarrier(2)`, 2 payload khác nhau `10.00` vs `0.00`, xác minh cả hai trả `200 OK` cùng `score`/`correctCount`/`totalQuestions`/`submitTime` và DB nhất quán hoàn toàn với bản thắng khóa `PESSIMISTIC_WRITE`).
  - `docs/ui-index.md`: cập nhật `QuizTakeView.jsx` → `QZ-08.05..06`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **23/23 PASS** (9 `quizAutosaveQueue` + 4 `quizDraftStorage` + 10 `quizSubmitSnapshot`).
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.21s).
  - `mvn -f backend/pom.xml clean test`: **180/180 PASS** (9/9 `QuizManualSubmitIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Phần còn lại / Trạng thái đóng case:**
  - **Giữ mở case `QZ-08` và vế chấm điểm bị trì hoãn của case `QZ-05` (`TC-QZ-05-01` scoring-by-`optionId`)** chờ người phụ trách thực hiện nghiệm thu trình duyệt thủ công (`TC-QZ-08-01`, `TC-QZ-08-02`, `TC-QZ-08-03`, `TC-QZ-05-01`).
  - Lưu ý: vế tự thu khi request nộp đầu đến sau ân hạn (`TC-QZ-08-02` nửa đầu) và hiển thị kết quả thật trên `QuizResultView` sẽ hoàn tất đầy đủ cùng `QZ-07` và `QZ-10`.
- **Điều kiện để tiếp tục:** Chờ người phụ trách review **`QZ-08.06`** và thực hiện nghiệm thu trình duyệt thủ công (hoặc duyệt chuyển tiếp sang **`QZ-07.01`**).

---

## QZ-08.06 (bổ sung) — Khóa UI trong lúc đối chiếu mất phản hồi & phân tách lỗi 403/404

- **Thời điểm:** 2026-11-26 11:29 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-08.06` (xử lý 2 non-blocking findings trước nghiệm thu trình duyệt; chưa bắt đầu `QZ-07`/`QZ-10`)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizSubmitSnapshot.js`: trong `reconcileAttemptStatusAfterSubmit`, phân tách lỗi xác định HTTP `403`/`404` trả `{ state: 'ERROR', status, error }` và hủy `autosaveQueue` (thay vì gom vào `UNREACHABLE`).
  - `frontend/src/components/class/QuizTakeView.jsx`: giữ `submitting` / `submittingRef` khóa UI cho đến khi lời gọi đối chiếu trạng thái ngay sau lỗi mất phản hồi (`reconcileAfterLostSubmit`) hoàn tất (và giữ khóa khi kết quả là `SUBMITTED` trong lúc chuyển màn hình); xử lý nhánh `ERROR` tắt `pendingSubmitReconcileRef` và hiển thị toast lỗi tương ứng mà không lặp vô hạn khi `online`. Giữ nguyên thiết kế UI hiện có.
  - `frontend/test/quizSubmitSnapshot.test.js`: bổ sung 2 regression test kiểm phân tách `403`/`404` so với `UNREACHABLE` và kiểm giữ khóa UI suốt thời gian đối chiếu ngay sau mất phản hồi.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **25/25 PASS**.
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.37s).
  - Backend không đổi mã nguồn (kết quả gần nhất `mvn -f backend/pom.xml clean test`: **180/180 PASS**).
- **Theo dõi cho bước sau:**
  - Ghi nhận theo dõi vấn đề **premature countdown expiry** (đồng hồ đếm ngược làm tròn xuống `Math.floor` chạm `0` sớm hơn mốc `Effective End Time` / cần đồng bộ với luồng tự thu) cho **`QZ-07`**.
  - Giữ mở nghiệm thu đầy đủ case **`QZ-08`** và vế chấm điểm **`QZ-05`** cho đến khi hoàn tất kiểm tra thủ công trên trình duyệt.
- **Điều kiện để tiếp tục:** Chờ người phụ trách thực hiện nghiệm thu trình duyệt thủ công cho **`QZ-08`** / **`QZ-05`** và xác nhận bước tiếp theo.

---

## QZ-05 & QZ-08 — Nghiệm thu trình duyệt `TC-QZ-05-01` (chấm điểm theo `optionId`) & `QZ-08` (nộp thủ công)

- **Thời điểm:** 2026-11-26 12:24 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** Đóng hoàn toàn case **`QZ-05`** (`QZ-05.01`..`QZ-05.05`, `TC-QZ-05-01` full PASS) và chốt phạm vi nộp thủ công **`QZ-08`** (`QZ-08.01`..`QZ-08.06`, manual-submit scope PASS).
- **Kết quả nghiệm thu trình duyệt (người phụ trách xác nhận):**
  - **`TC-QZ-05-01` (vế chấm điểm theo `optionId` thực tế):** **PASS** → **`QZ-05` FULL PASS & CLOSED**.
  - **`QZ-08` (phạm vi nộp thủ công):** **PASS** (`POST /api/v1/attempts/{id}/submit` trả `200 OK`, `SUBMITTED` và đúng điểm).
  - Các lỗi `"Quiz not found"` khi xóa quiz và khi chuyển sang `QuizResultView` đã xác minh là do `quizService.deleteQuiz` (`QZ-11`) và `quizService.getQuizResults` (`QZ-10`) vẫn còn dùng `mockDb`, không phải lỗi của `QZ-08`.
- **Trạng thái giữ mở & ghi nhận theo dõi:**
  - Giữ mở nghiệm thu đầy đủ case **`QZ-08`** (vế tự thu khi request nộp đầu đến sau ân hạn ở `TC-QZ-08-02`) và **`QZ-09`** (`TC-QZ-09-01` đối chiếu hai luồng nộp thủ công & tự thu) cho đến khi hoàn tất **`QZ-07`**.
  - Theo dõi cho **`QZ-07`:** (1) giữ khóa `submitting` trong suốt quá trình đối chiếu mất phản hồi (đã áp dụng ở `QZ-08.06` bổ sung, rà lại với luồng tự thu), (2) phân tách lỗi xác định `403`/`404` khỏi lỗi mất kết nối tạm thời khi đối chiếu/đọc trạng thái, (3) khắc phục hết giờ sớm do làm tròn xuống `Math.floor` trên đồng hồ đếm ngược.
  - Theo dõi cho **`QZ-10`:** kiểm chứng lại luồng chuyển từ `QuizTakeView` sang `QuizResultView` với dữ liệu kết quả thật đã chốt từ backend.

---

## QZ-07.01 — Trả `Effective End Time` để giao diện đếm ngược chính xác và khóa tại `00:00`

- **Thời điểm:** 2026-11-26 12:27 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.01` (`plans/sprint-2/qz-07-auto-submit.md`, `Spec.md` QZ-07, AC-QZ-07, §5.2, `TC-QZ-07-01`)
- **Phạm vi file xử lý:**
  - Backend (xác nhận sẵn có, không sửa): `QuizAttemptResponse` (`POST /api/v1/quizzes/{id}/attempts`) và `QuizResponse` (`GET /api/v1/quizzes/{id}`, `GET /api/v1/classes/{id}/quizzes`) đã trả `effectiveEndTime` (`min(deadline, startTime + timeLimit)`) và `serverTime` (UTC).
  - `frontend/src/components/class/quizTimer.js` (mới):
    - `computeRemainingSeconds(effectiveEndMs, nowMs)`: dùng `Math.ceil(diffMs / 1000)` cho mọi khoảng dương (`> 0ms`) để ngăn hết giờ sớm khi còn `1ms..999ms` (vẫn hiển thị `00:01` thay vì khóa sớm ở `00:00`), và trả `0` tại đúng mốc `Effective End Time` (`diffMs <= 0`).
    - `isCountdownExpired(effectiveEndMs, nowMs)` và `formatCountdown(secs)`.
  - `frontend/src/components/class/QuizTakeView.jsx`:
    - Thay toàn bộ phép tính `Math.floor` (`init`, `recomputeRemainingTime`, đồng hồ đếm ngược) bằng `computeRemainingSeconds` và `formatCountdown`.
    - Kết hợp `setInterval(tick, 500)` với `setTimeout(tick, msUntilExpiry)` để khóa chọn đáp án, nút điều hướng/nộp và đóng hộp thoại xác nhận **đúng mốc `00:00`** (`Effective End Time`) mà không hết giờ sớm cũng không trễ tới 1 giây; đồng thời giữ nguyên request autosave đang bay trong cửa sổ ân hạn 5 giây. Giữ nguyên hoàn toàn thiết kế UI hiện có.
  - `frontend/src/components/class/quizSubmitSnapshot.js`: chuyển `reconcileAttemptStatusAfterSubmit` sang dùng `computeRemainingSeconds` để không đánh dấu `EXPIRED` sớm khi còn `< 1s` trước `Effective End Time`.
  - `frontend/test/quizTimer.test.js` & `frontend/package.json`: bổ sung 3 unit/regression test cho `computeRemainingSeconds`, `formatCountdown`, biên `999ms`/`1ms`/`0ms` và nhánh đối chiếu mất phản hồi còn `< 1s`.
  - `docs/ui-index.md`: cập nhật `QuizTakeView.jsx` bổ sung `quizTimer` và `QZ-07.01`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **28/28 PASS** (9 `quizAutosaveQueue` + 4 `quizDraftStorage` + 12 `quizSubmitSnapshot` + 3 `quizTimer`).
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 998ms).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-07.01`** trước khi triển khai **`QZ-07.02`** (ghi nhận thời điểm nhận và theo dõi yêu cầu lưu/nộp đúng hạn ở backend trong cửa sổ `Effective End Time + 5 giây`).

---

## QZ-07.02 — Ghi nhận thời điểm nhận và theo dõi yêu cầu lưu/nộp đến đúng hạn

- **Thời điểm:** 2026-11-26 13:12 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.02` (`plans/sprint-2/qz-07-auto-submit.md`, `Spec.md` QZ-07, AC-QZ-07, §5.2, QZ-10, `TC-QZ-07-01`, `TC-QZ-07-02`)
- **Ghi nhận 3 non-blocking findings từ `QZ-07.01` (theo dõi cho `QZ-07.05` / browser acceptance):**
  1. `formatCountdown` (`frontend/src/components/class/quizTimer.js`) chỉ kiểm `null`/`undefined`, chưa chặn `!Number.isFinite(secs)` (`NaN`/`Infinity`) — hiện không chạm tới vì caller dùng `computeRemainingSeconds`, sẽ cân nhắc thêm guard nếu tái sử dụng ở `QZ-07.05`.
  2. `serverOffsetMsRef` (`QuizTakeView.jsx`) neo theo `Date.now()` thay vì monotonic clock (`performance.now()`), nên nhảy giờ OS giữa lượt có thể lệch hiển thị client cho tới lần đồng bộ server kế tiếp (backend vẫn authoritative theo UTC `Instant.now()` per NFR-07).
  3. Hành vi khóa UI tại `00:00` (`setInterval(500)` + `setTimeout(msUntilExpiry)` + tự đóng `ConfirmModal`) hiện được xác minh qua đọc code và sẽ nghiệm thu trực tiếp trên trình duyệt ở `QZ-07.05` (`TC-QZ-07-01`); cân nhắc thêm `visibilitychange` listener ở `QZ-07.05`.
- **Phạm vi file xử lý (`QZ-07.02`):**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptInFlightTracker.java` (mới):
    - Chuẩn hóa hằng số `GRACE_WINDOW = Duration.ofSeconds(5)` và hàm tĩnh `isWithinGraceWindow(receivedAt, effectiveEndTime)` (`receivedAt <= effectiveEndTime + 5s`).
    - Theo dõi đa luồng theo `attemptId` và `quizId` (qua `ConcurrentHashMap.compute` / `computeIfPresent`, mỗi request mang danh tính riêng, `Handle.close()` idempotent).
    - `hasInFlightTimelyRequestForAttempt(attemptId, effectiveEndTime)` và `hasInFlightTimelyRequestForQuiz(quizId, quizDeadline)` chỉ tính các request có `receivedAt` nằm trong ân hạn 5s, ngăn request đến trễ sau ân hạn làm đói/chặn tự thu.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java`: ghi nhận `receivedAt = Instant.now().truncatedTo(ChronoUnit.MICROS)` ngay đầu `PUT /attempts/{id}/answers/{qId}` và `POST /attempts/{id}/submit`, mở `try (Handle handle = inFlightTracker.track(attemptId, receivedAt))` **bên ngoài ranh giới `@Transactional`** để handle sống từ trước khi chờ khóa DB cho đến **sau khi giao dịch commit/rollback**.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java`: dùng chung `QuizAttemptInFlightTracker.GRACE_WINDOW` & `isWithinGraceWindow`, bổ sung overload nhận `(receivedAt, inFlightHandle)` và gọi `inFlightHandle.bindQuizId(attempt.getQuizId())` ngay khi khóa `QuizAttempt`.
  - `backend/src/test/java/com/learnclass/quiz/QuizInFlightTrackingTest.java` (mới): 2 test kiểm biên `+5s` / `+5s + 1µs`, độc lập 2 request trùng timestamp, bỏ qua request trễ, và integration test giữ khóa `PESSIMISTIC_WRITE` chứng minh HTTP autosave hiện diện trong `inFlightTracker` trước khi nhận khóa DB và dọn sạch sau commit/error (`400` & `200`).
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **182/182 PASS** (2/2 `QuizInFlightTrackingTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-07.02`** trước khi triển khai **`QZ-07.03`** (tách điều kiện tự thu thành logic chung cho `@Scheduled` job và API đọc: chỉ tự thu sau `Effective End Time + 5s` và khi không còn request đúng hạn đang xử lý).

---

## QZ-07.03 — Tách điều kiện tự thu thành logic chung cho job và API đọc

- **Thời điểm:** 2026-11-26 15:25 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.03` (`plans/sprint-2/qz-07-auto-submit.md`, `Spec.md` QZ-07, AC-QZ-07, §5.2, §11.8, `TC-QZ-07-02`)
- **Ghi nhận 2 findings từ `QZ-07.02` (theo dõi cho `QZ-07.04` & `QZ-10`):**
  1. **Khoảng trống hiển thị `byQuiz` trước khi `lockById` trả về (`QuizAttemptService.java`):** `byAttempt` được đăng ký ngay tại controller (nên `QZ-07` theo từng Attempt không bị ảnh hưởng), nhưng `bindQuizId` chỉ chạy sau khi `lockById` trả về; ghi nhận cho **`QZ-10`** (mở chi tiết sau `Deadline + 5s`) kiểm thêm `hasInFlightTimelyRequestForAttempt` trên các Attempt mở của Quiz hoặc giải `quizId` trước khi khóa.
  2. **Độ phủ test cho trường hợp request nhận trong `<= Effective End Time + 5s` nhưng nhận khóa DB sau `+5s` (`QuizInFlightTrackingTest.java`):** Ghi nhận bổ sung integration test trực tiếp ở **`QZ-07.04`** (`TC-QZ-07-02`: autosave đúng hạn còn đang bay sau `+5s` trong lúc cả job và API đọc kiểm tra, sau khi commit mới tự thu và chấm đáp án vừa lưu).
- **Phạm vi file xử lý (`QZ-07.03`):**
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptRepository.java`: bổ sung truy vấn `findExpiredOpenAttempts(QuizAttemptStatus status, Instant graceCutoff)` lọc `a.status = :status AND a.effectiveEndTime < :graceCutoff` (so sánh `<` chặt để không bao giờ chọn Attempt tại đúng mốc `serverNow == effectiveEndTime + 5s`).
  - `backend/src/main/java/com/learnclass/quiz/QuizAutoSubmitService.java` (mới):
    - Tập trung logic kiểm điều kiện tự thu vào một điểm duy nhất `evaluateEligibility(QuizAttempt, Instant)` trả `EligibilityStatus` (`ELIGIBLE`, `ALREADY_SUBMITTED`, `STILL_WITHIN_GRACE_WINDOW`, `TIMELY_REQUEST_IN_FLIGHT`).
    - Dùng chung cho cả hai đường: `findEligibleAttemptsForJob(Instant)` (`@Scheduled` job) và `isEligibleForReadTriggeredAutoSubmit(QuizAttempt, Instant)` (API đọc).
    - Không tự thu trong ân hạn `<= Effective End Time + 5s`, không tự thu khi còn request đến đúng hạn đang xử lý, và không bị chặn bởi request đến trễ sau `+5s`.
  - `backend/src/test/java/com/learnclass/quiz/QuizAutoSubmitEligibilityTest.java` (mới): 2 test kiểm đầy đủ các trạng thái (`SUBMITTED`, trong hạn, đúng biên `+5s`, qua `+5s` nhưng có request đúng hạn đang xử lý, request trễ sau `+5s`, và đồng nhất giữa `findEligibleAttemptsForJob` với `isEligibleForReadTriggeredAutoSubmit` trên DB thật `learnclass_test`).
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **184/184 PASS** (2/2 `QuizAutoSubmitEligibilityTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-07.03`** trước khi triển khai **`QZ-07.04`** (khóa Attempt đang mở bằng `PESSIMISTIC_WRITE`, chấm bộ đáp án đã autosave qua `QuizScoringService.scorePersistedAttempt`, ghi `Submit Time = Effective End Time`, nối `@Scheduled` job + API đọc + nhánh tự thu khi request nộp thủ công đầu tiên đến sau ân hạn theo `TC-QZ-08-02`, kèm integration test `TC-QZ-07-02` và `TC-QZ-09-01`).

---

## QZ-07.04 — Khóa Attempt đang mở, chấm bộ đáp án autosave, chốt đúng một lần (`Submit Time = Effective End Time`)

- **Thời điểm:** 2026-11-26 15:36 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.04` (`plans/sprint-2/qz-07-auto-submit.md`, `Spec.md` QZ-07, AC-QZ-07, AC-QZ-08, AC-QZ-09, §5.2, §11.8, `TC-QZ-07-02`, `TC-QZ-08-02`, `TC-QZ-09-01`)
- **Phạm vi file xử lý:**
  - `backend/src/main/java/com/learnclass/quiz/QuizAutoSubmitService.java`:
    - Bổ sung guard phòng thủ `attempt.getEffectiveEndTime() == null` trong `evaluateEligibility(...)` (xử lý finding từ `QZ-07.03`).
    - Tiêm `QuizScoringService` và `PlatformTransactionManager` (`TransactionTemplate` với `PROPAGATION_REQUIRES_NEW` để an toàn khi gọi từ API `readOnly = true` hoặc trước khi outer tx rollback trên `409`).
    - Triển khai `tryAutoSubmitAttempt(attemptId, serverNow)`: khóa `quiz_attempt` bằng `PESSIMISTIC_WRITE` (`lockById`), **kiểm lại `evaluateEligibility(locked, serverNow)` dưới khóa**, chấm bộ đáp án đã autosave qua `quizScoringService.scorePersistedAttempt(quizId, attemptId)`, chuyển `SUBMITTED` với `submitTime = effectiveEndTime` và `score = scoreResult.score()`.
    - Triển khai `autoSubmitAllEligible(serverNow)` và `@Scheduled(fixedDelayString = "${learnclass.quiz.auto-submit-interval-ms:60000}") runScheduledAutoSubmit()` (Spec §11.8).
  - `backend/src/main/java/com/learnclass/quiz/QuizService.java`: nối lazy-read auto-submit vào `listByClass` (`GET /classes/{id}/quizzes`) và `getDetail` (`GET /quizzes/{id}`) phía Student khi Attempt đủ điều kiện tự thu.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java`: nối lazy-read auto-submit vào `startOrResumeAt` (`POST /quizzes/{id}/attempts`) để Attempt hết hạn qua ân hạn được tự chốt (commit trong `REQUIRES_NEW`) trước khi trả `409 ATTEMPT_ALREADY_SUBMITTED`.
  - `backend/src/test/java/com/learnclass/quiz/QuizAutoSubmitIntegrationTest.java` (mới, 4/4 PASS):
    - `evaluateEligibility_nullEffectiveEndTimeReturnsWithinGraceNotEligible_QZ0704`: xác minh guard `effectiveEndTime == null`.
    - `autoSubmit_defersDuringInFlightTimelyAutosavePastGrace_thenFinalizesOnceForJobAndRead_TC_QZ_07_02`: autosave đúng hạn (`receivedAt = effectiveEnd + 5s`) còn đang bay sau `+5s` → cả job và `GET /quizzes/{id}` đều hoãn tự thu; sau khi autosave commit, đua song song job vs `GET /quizzes/{id}` qua `CyclicBarrier(2)` → chốt đúng 1 lần, `submitTime == effectiveEndTime`, `score == 6.67` theo đáp án mới lưu, `POST /attempts` tiếp theo trả `409 ATTEMPT_ALREADY_SUBMITTED`.
    - `lateFirstManualSubmit_rejected409WithoutMutatingAnswers_thenAutoSubmittedFromAutosaved_TC_QZ_08_02`: nộp thủ công đầu tiên đến sau ân hạn bị từ chối `409 ATTEMPT_TIME_EXPIRED` không đổi DB, sau đó `GET /quizzes/{id}` tự thu và chấm `3.33` theo đáp án autosave trên Server với `submitTime == effectiveEndTime`.
    - `twoFlowScoringEquivalence_manualSubmitAndAutoSubmitProduceIdenticalScore_TC_QZ_09_01`: hai Student làm cùng đề 3 câu bật trộn với cùng bộ đáp án (2 đúng + 1 trống), một nộp thủ công (`QZ-08`) và một tự thu (`QZ-07`), xác minh hai luồng trả cùng `score = 6.67`.
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **188/188 PASS** (4/4 `QuizAutoSubmitIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-07.04`** trước khi triển khai **`QZ-07.05`** (nối màn hình chờ thu bài & polling trạng thái Server sau khi hết giờ trên `QuizTakeView.jsx`, đồng thời kiểm lại các ghi nhận `QZ-07.05`: giữ khóa `submitting`, phân tách `403`/`404`, `visibilitychange` + guard `!Number.isFinite` cho `formatCountdown`).

---

## QZ-07.05 — Nối màn hình chờ thu bài & polling trạng thái Server sau khi hết giờ

- **Thời điểm:** 2026-11-26 15:48 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.05` (`plans/sprint-2/qz-07-auto-submit.md`, `Spec.md` QZ-07, AC-QZ-07, §11.8, `TC-QZ-07-01`, `TC-QZ-07-02`)
- **Ghi nhận 3 findings từ `QZ-07.04` & theo dõi cho bước sau:**
  1. *(Đã xử lý ngay ở `QZ-07.05`)* **Cô lập ngoại lệ từng ứng viên trong `autoSubmitAllEligible` (`QuizAutoSubmitService.java`):** Bọc từng lệnh `tryAutoSubmitAttempt(candidate.getId(), serverNow)` bằng `try/catch (RuntimeException ex)` + `log.error(...)` để lỗi ở 1 Attempt không làm gián đoạn phần còn lại của chu kỳ quét 60s.
  2. **Sử dụng 2 kết nối HikariCP lồng nhau tạm thời trong `startOrResumeAt` (`QuizAttemptService.java`):** An toàn không deadlock và cần thiết để tự thu commit trước khi `409 ATTEMPT_ALREADY_SUBMITTED` rollback outer tx; ghi nhận lưu ý nếu sau này giảm kích thước pool dưới 10.
  3. **Kiểm thử `TC-QZ-07-02` (`QuizAutoSubmitIntegrationTest.java`):** Dùng clock-injection có kiểm soát (`inFlightTracker.track` + `saveAnswerAt`) rồi đua HTTP `GET /quizzes/{id}` vs `autoSubmitAllEligible` qua `CyclicBarrier(2)` (đường HTTP controller tracking đã kiểm riêng trong `QuizInFlightTrackingTest`).
  4. **Theo dõi cho `QZ-10` và `LP-01`:** Gọi `QuizAutoSubmitService` trên các Attempt mở đủ điều kiện cả ở các đường đọc phía Teacher (hiện `QuizService` mới kích hoạt lazy-read auto-submit ở đường đọc phía Student).
- **Phạm vi file xử lý (`QZ-07.05`):**
  - `frontend/src/components/class/quizTimer.js`:
    - Bổ sung guard `!Number.isFinite(secs)` cho `formatCountdown(secs)` (trả `'--:--'` với `NaN`/`±Infinity`).
    - Thêm `createAutoSubmitPoller({ pollFn, intervalMs, onSubmitted, onResumed, onDeterministicError })`: polling theo chu kỳ 2s khi ở trạng thái `EXPIRED` (còn trong ân hạn 5s / autosave đang bay) hoặc `UNREACHABLE` (rớt mạng tạm thời), dừng ngay khi server trả `SUBMITTED`, `IN_PROGRESS` (gia hạn / lệch giờ) hoặc lỗi xác định `ERROR` (`403`/`404`), và hủy hoàn toàn khi `stop()` lúc unmount.
  - `frontend/src/components/class/QuizTakeView.jsx`:
    - Thêm `visibilitychange` listener vào countdown `useEffect` để khi quay lại từ tab nền lập tức gọi `tick()`.
    - Nối `createAutoSubmitPoller` khi `isTimesUp === true` (không chồng lấn với `submitting`), gọi `reconcileAttemptStatusAfterSubmit` đọc `GET /quizzes/{id}` + kích hoạt `poller.triggerNow()` khi `window` phát sự kiện `online`; khi server chốt `SUBMITTED` thì hủy `autosaveQueue`, xóa draft và chuyển sang kết quả (`onFinished(quizId)`). Bảo toàn hoàn toàn thiết kế UI hiện có.
  - `backend/src/main/java/com/learnclass/quiz/QuizAutoSubmitService.java`: bọc `try/catch (RuntimeException)` + `log.error` cho từng ứng viên trong `autoSubmitAllEligible`.
  - `frontend/test/quizTimer.test.js`: bổ sung 3 test cho `formatCountdown(NaN/±Infinity)`, `createAutoSubmitPoller` qua chuỗi `EXPIRED -> UNREACHABLE -> SUBMITTED`, và dừng ngay khi gặp `ERROR` (`403`) hoặc `stop()` lúc unmount.
  - `docs/ui-index.md`: cập nhật `QuizTakeView.jsx` → `QZ-07.05`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **31/31 PASS** (9 `quizAutosaveQueue` + 4 `quizDraftStorage` + 12 `quizSubmitSnapshot` + 6 `quizTimer`).
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.02s).
  - `mvn -f backend/pom.xml clean test`: **188/188 PASS** (0 failures, 0 errors — `BUILD SUCCESS`).
- **Phần còn lại / Trạng thái đóng case:**
  - Hoàn tất toàn bộ 5 step `QZ-07.01`..`QZ-07.05`. Giữ mở nghiệm thu đầy đủ **`QZ-07`** (browser `TC-QZ-07-01`: khóa UI tại `00:00`, tự đóng `ConfirmModal`, đóng trình duyệt rồi tự thu), cùng với việc chốt hoàn toàn **`QZ-08`** và **`QZ-09`** sau khi người phụ trách review và xác nhận nghiệm thu trình duyệt.
- **Điều kiện để tiếp tục:** Chờ người phụ trách review **`QZ-07.05`** và thực hiện nghiệm thu trình duyệt `TC-QZ-07-01` (hoặc duyệt chuyển sang **`QZ-10.01`**).

---

## QZ-07.05 (bổ sung) — Không hủy sớm `autosaveQueue` khi polling chờ thu bài trong cửa sổ ân hạn

- **Thời điểm:** 2026-11-26 16:10 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-07.05` (sửa lỗi trước nghiệm thu trình duyệt; chưa đóng `QZ-07` và chưa bắt đầu task mới)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizSubmitSnapshot.js`: tách nhánh `studentStatus === 'EXPIRED'` (kết thúc thật sự → hủy `autosaveQueue`) khỏi nhánh `studentStatus === 'IN_PROGRESS'` với `remainingSeconds <= 0` (vẫn đang trong ân hạn 5s hoặc chờ thu/gia hạn → **không** hủy `autosaveQueue`, giữ hàng đợi tiếp tục xả các autosave đang chờ và vẫn dùng lại được nếu lượt tiếp tục `IN_PROGRESS`). Hàng đợi chỉ bị hủy khi gặp kết thúc thật sự (`SUBMITTED`, `studentStatus === 'EXPIRED'`, lỗi xác định `403`/`404`, backend trả `409 ATTEMPT_TIME_EXPIRED`, hoặc unmount).
  - `frontend/src/components/class/QuizTakeView.jsx`: bỏ lời gọi `autosaveQueueRef.current?.cancel()` sớm khi `recomputeRemainingTime() <= 0` sau lỗi nộp xác định. Giữ nguyên hoàn toàn thiết kế UI.
  - `frontend/test/quizSubmitSnapshot.test.js` & `frontend/test/quizTimer.test.js`: bổ sung 3 regression test xác minh (1) autosave đang chờ (`A -> B`) xả trọn vẹn trong cửa sổ ân hạn khi polling chờ thu bài và chỉ hủy khi nhận `SUBMITTED`, (2) hàng đợi autosave vẫn hoạt động bình thường nếu lượt tiếp tục `IN_PROGRESS` sau khi hết giờ, và (3) `studentStatus: 'EXPIRED'` (terminal) hủy hàng đợi đúng cách.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **34/34 PASS**.
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.08s).
  - Backend không đổi mã nguồn (kết quả gần nhất `mvn -f backend/pom.xml clean test`: **188/188 PASS**).
- **Điều kiện để tiếp tục:** Sẵn sàng cho nghiệm thu trình duyệt `TC-QZ-07-01` (chưa đóng `QZ-07`/`QZ-08`/`QZ-09` và chưa bắt đầu `QZ-10`).

---

## QZ-07, QZ-08 & QZ-09 — Nghiệm thu trình duyệt `TC-QZ-07-01` & Đóng hoàn toàn 3 case

- **Thời điểm:** 2026-11-26 16:32 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** Đóng hoàn toàn **`QZ-07`** (`QZ-07.01`..`QZ-07.05`), **`QZ-08`** (`QZ-08.01`..`QZ-08.06`) và **`QZ-09`** (`QZ-09.01`..`QZ-09.04`) sau khi người phụ trách xác nhận nghiệm thu trình duyệt **`TC-QZ-07-01` PASS**.
- **Đối chiếu đủ toàn bộ tiêu chí nghiệm thu bắt buộc:**
  - **`QZ-07` (`AC-QZ-07`, `TC-QZ-07-01`, `TC-QZ-07-02`):** Browser `TC-QZ-07-01` **PASS** (UI khóa đúng `00:00`, tự đóng `ConfirmModal`, đóng trình duyệt vẫn tự thu) + backend `QuizInFlightTrackingTest`, `QuizAutoSubmitEligibilityTest`, `QuizAutoSubmitIntegrationTest` **PASS** (`+5s` hợp lệ, sau `+5s` trả `409`, hoãn tự thu khi còn autosave đúng hạn đang xử lý, job + read API chỉ chốt đúng 1 lần với `Submit Time = Effective End Time`) → **`QZ-07` FULL PASS & CLOSED**.
  - **`QZ-08` (`AC-QZ-08`, `TC-QZ-08-01`..`TC-QZ-08-03`):** Manual-submit browser acceptance **PASS** + `QuizManualSubmitIntegrationTest` (9/9 PASS) + `QuizAutoSubmitIntegrationTest.lateFirstManualSubmit_rejected409WithoutMutatingAnswers_thenAutoSubmittedFromAutosaved_TC_QZ_08_02` **PASS** → **`QZ-08` FULL PASS & CLOSED**.
  - **`QZ-09` (`AC-QZ-09`, `TC-QZ-09-01`):** `QuizScoringServiceTest` (7/7 PASS) + `QuizAutoSubmitIntegrationTest.twoFlowScoringEquivalence_manualSubmitAndAutoSubmitProduceIdenticalScore_TC_QZ_09_01` **PASS** (nộp thủ công & tự thu cùng trả `6.67` cho bộ 2 đúng + 1 trống trên đề 3 câu trộn) → **`QZ-09` FULL PASS & CLOSED**.
- **Dọn tài liệu kèm theo:** Cập nhật JSDoc của `reconcileAttemptStatusAfterSubmit` trong `frontend/src/components/class/quizSubmitSnapshot.js` cho khớp với hành vi chỉ hủy `autosaveQueue` ở kết thúc thật sự.
- **Giữ lại các deferred findings cho các case tiếp theo:** `QZ-10` (mở chi tiết `byQuiz` trước `lockById`, lazy-read auto-submit cho đường đọc phía Teacher, kiểm chứng chuyển `QuizTakeView` → `QuizResultView` với kết quả thật), `LP-01` (Teacher-side lazy-read auto-submit), `QZ-11` (`QuizService.updateMetadata` cho phép sửa Quiz 0 attempt sau hạn).

---

## QZ-10.01 — Xác định phạm vi chủ lượt và chủ lớp trước khi truy vấn kết quả Quiz

- **Thời điểm:** 2026-11-26 16:35 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.01` (`plans/sprint-2/qz-10-quiz-results.md`, `Spec.md` QZ-10, AC-QZ-10, AU-04, `TC-QZ-10-01`)
- **Phạm vi file xử lý:**
  - `backend/src/main/java/com/learnclass/quiz/QuizResultService.java` (mới):
    - `resolveAttemptResultAccess(attemptId, user)`: kiểm tra tồn tại `QuizAttempt`/`Quiz`/`Clazz` (`404 NOT_FOUND`); Teacher phải là chủ sở hữu lớp (`clazz.teacherId == user.id`), Student phải là chủ Attempt (`attempt.studentId == user.id`) và là thành viên lớp (`403 FORBIDDEN` cho mọi học sinh/giáo viên khác).
    - `resolveTeacherQuizAccess(quizId, user)`: chỉ cho phép Teacher chủ lớp (`403 FORBIDDEN` cho Student hoặc Teacher lớp khác, `404 NOT_FOUND` nếu Quiz không tồn tại).
    - `resolveLatestAttemptState(attempt, serverNow)`: kích hoạt lazy-read auto-submit qua `QuizAutoSubmitService` dùng chung cho cả đường đọc Student và Teacher (theo ghi nhận từ `QZ-07.04`).
  - `backend/src/test/java/com/learnclass/quiz/QuizResultAccessTest.java` (mới, 2/2 PASS): xác minh chủ Attempt (Student), chủ lớp (Teacher), học sinh khác cùng lớp (`403`), học sinh ngoài lớp (`403`), giáo viên lớp khác (`403`), và ID không tồn tại (`404`) trên cả hai điểm kiểm quyền.
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **190/190 PASS** (2/2 `QuizResultAccessTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-10.01`** trước khi triển khai **`QZ-10.02`** (tạo payload tổng quan cho Attempt đã `SUBMITTED` trên `GET /api/v1/attempts/{attemptId}`: Student thấy điểm, số câu đúng/tổng số câu, thời gian làm bài và cờ mở chi tiết).

---

## QZ-10.02 — Tạo payload tổng quan cho Attempt đã chốt (`GET /api/v1/attempts/{attemptId}`)

- **Thời điểm:** 2026-11-26 16:45 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.02` (`plans/sprint-2/qz-10-quiz-results.md`, `Spec.md` QZ-10, AC-QZ-10, §9.3, `TC-QZ-10-01`)
- **Phạm vi file xử lý:**
  - `backend/src/main/java/com/learnclass/quiz/dto/AttemptResultResponse.java` (mới): payload tổng quan `{ attemptId, quizId, quizTitle, studentId, status, startTime, submitTime, deadline, unlockTime, serverTime, score, correctCount, totalQuestions, detailsUnlocked }` (không chứa câu hỏi/lựa chọn/đáp án đúng khi chưa mở chi tiết).
  - `backend/src/main/java/com/learnclass/quiz/QuizResultService.java`: bổ sung `getAttemptResult(attemptId)` / `getAttemptResultAt(attemptId, user, serverNow)` kiểm quyền `resolveAttemptResultAccess`, kích hoạt lazy-read auto-submit `resolveLatestAttemptState` cho cả Student và Teacher, từ chối Attempt `IN_PROGRESS` bằng `409 ATTEMPT_NOT_SUBMITTED`, và trả `AttemptResultResponse` kèm `unlockTime = deadline + 5s` và `serverTime`.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java`: nối `GET /api/v1/attempts/{attemptId}`.
  - `docs/api.md`: bổ sung đặc tả `GET /attempts/{id}`.
  - `backend/src/test/java/com/learnclass/quiz/QuizResultIntegrationTest.java` (mới, 2/2 PASS):
    - `getAttemptResult_accessControl_401_403WithoutLeakage_404_QZ1002`: kiểm `401` chưa đăng nhập, `403` học sinh khác cùng lớp và giáo viên lớp khác không lộ dữ liệu, `404` không tồn tại.
    - `getAttemptResult_summaryPayload_inProgress409_andLazyReadAutoSubmitForTeacherAndStudent_QZ1002`: kiểm `409 ATTEMPT_NOT_SUBMITTED` khi `IN_PROGRESS`, kiểm tổng quan `2/3 = 6.67` không lộ `questions`/`isCorrect`, và kiểm cả đường đọc Teacher lẫn Student đều tự thu ngay các Attempt hết hạn qua ân hạn (`3.33` và `0.00` với `submitTime == effectiveEndTime`).
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **192/192 PASS** (2/2 `QuizResultIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-10.02`** trước khi triển khai **`QZ-10.03`** (dùng đồng hồ server `serverNow > deadline + 5s` và trạng thái request đúng hạn của Quiz — xử lý cả khoảng trống `byQuiz` trước `lockById` — để mở chi tiết câu hỏi/lựa chọn/đáp án đúng cho Student sau mốc và ẩn hoàn toàn trước mốc).

---

## QZ-10.03 — Dùng đồng hồ server và trạng thái request của Quiz để mở chi tiết câu hỏi/đáp án cho Student

- **Thời điểm:** 2026-11-26 16:53 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.03` (`plans/sprint-2/qz-10-quiz-results.md`, `Spec.md` QZ-10, AC-QZ-10, §9.3, `TC-QZ-10-01`)
- **Phạm vi file xử lý:**
  - `backend/src/main/java/com/learnclass/quiz/dto/ResultOptionResponse.java` & `ResultQuestionResponse.java` (mới): DTO chi tiết câu hỏi/lựa chọn (`id`, `content`, `selectedOptionId`, `correctOptionId`, `correct`, `options: [{ id, content, isCorrect }]`).
  - `backend/src/main/java/com/learnclass/quiz/dto/AttemptResultResponse.java`: bổ sung `@JsonInclude(JsonInclude.Include.NON_NULL) List<ResultQuestionResponse> questions` để loại bỏ hoàn toàn khóa `"questions"` khỏi JSON khi `detailsUnlocked == false`.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptRepository.java`: bổ sung `findByQuizIdAndStatus(Long quizId, QuizAttemptStatus status)`.
  - `backend/src/main/java/com/learnclass/quiz/QuizResultService.java`:
    - `canStudentViewDetails(quiz, serverNow)`: chỉ mở chi tiết khi `serverNow > deadline + 5s` (so sánh `isAfter` chặt — đúng mốc `deadline + 5s` vẫn khóa) **VÀ** `!hasAnyInFlightTimelyRequestForQuiz(quiz)`.
    - `hasAnyInFlightTimelyRequestForQuiz(quiz)`: kiểm cả `inFlightTracker.hasInFlightTimelyRequestForQuiz(quizId, deadline)` **lẫn** `inFlightTracker.hasInFlightTimelyRequestForAttempt(openAttempt.id, openAttempt.effectiveEndTime)` trên toàn bộ Attempt đang `IN_PROGRESS` của Quiz (đóng triệt để khoảng trống `byQuiz` trước `lockById` ghi nhận từ `QZ-07.02`).
    - `buildQuestionBreakdown(attempt)`: tải batch không N+1 (3 truy vấn) và dựng danh sách câu hỏi/lựa chọn theo đúng `presentation_order` đã lưu của Attempt.
  - `docs/api.md`: cập nhật đặc tả `GET /attempts/{id}` với điều kiện mở chi tiết Student và cấu trúc `questions`.
  - `backend/src/test/java/com/learnclass/quiz/QuizResultIntegrationTest.java` (3/3 PASS): bổ sung `getAttemptResult_studentDetailUnlockBoundaryAndPreLockInFlightGating_TC_QZ_10_01` xác minh tại đúng mốc `Deadline + 5s` vẫn khóa, sau mốc khi còn request đúng hạn ở trạng thái pre-lock (`byAttempt` chưa `bindQuizId`) lẫn sau `bindQuizId` đều khóa (`questions == null`), sau khi request kết thúc mới mở đủ 3 câu với đáp án chọn & đáp án đúng, và xác minh qua HTTP thật sau khi `deadline` lùi về quá khứ.
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **193/193 PASS** (3/3 `QuizResultIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-10.03`** trước khi triển khai **`QZ-10.04`** (mở chi tiết ngay cho Teacher chủ lớp khi Attempt đã `SUBMITTED` trên `GET /api/v1/attempts/{attemptId}` và bổ sung `GET /api/v1/quizzes/{quizId}/attempts` kèm lazy-read auto-submit cho danh sách lượt làm bài của Teacher).

---

## QZ-10.04 — Ánh xạ kết quả Teacher cho lượt đã `SUBMITTED` (`GET /attempts/{id}` & `GET /quizzes/{id}/attempts`)

- **Thời điểm:** 2026-11-26 17:02 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.04` (`plans/sprint-2/qz-10-quiz-results.md`, `Spec.md` QZ-10, AC-QZ-10, `TC-QZ-10-01`)
- **Phạm vi file xử lý:**
  - `backend/src/main/java/com/learnclass/quiz/dto/TeacherQuizAttemptResponse.java` (mới): DTO từng dòng lượt làm bài của Teacher (`id`, `quizId`, `studentId`, `username`, `displayName`, `status`, `startTime`, `effectiveEndTime`, `submitTime`, `score`).
  - `backend/src/main/java/com/learnclass/quiz/QuizResultService.java`:
    - Mở ngay `detailsUnlocked = access.teacherOwner() || canStudentViewDetails(access.quiz(), serverNow)` trên `GET /api/v1/attempts/{attemptId}` để Teacher chủ lớp xem toàn bộ chi tiết ngay khi Attempt `SUBMITTED` (kể cả trước `Deadline + 5s`).
    - Bổ sung `getQuizAttemptsForTeacher(quizId)` / `getQuizAttemptsForTeacherAt(quizId, user, serverNow)` kiểm quyền `resolveTeacherQuizAccess`, kích hoạt lazy-read auto-submit `resolveLatestAttemptState` cho các Attempt mở quá hạn + qua ân hạn, và tải batch `User` trong 1 truy vấn không N+1.
  - `backend/src/main/java/com/learnclass/quiz/QuizAttemptController.java`: nối `GET /api/v1/quizzes/{quizId}/attempts`.
  - `docs/api.md`: cập nhật đặc tả Teacher detail unlock trên `GET /attempts/{id}` và bổ sung đặc tả `GET /quizzes/{id}/attempts`.
  - `backend/src/test/java/com/learnclass/quiz/QuizResultIntegrationTest.java` (4/4 PASS): bổ sung `getAttemptResultAndList_teacherImmediateDetail_shuffledOrder_andLazyAutoSubmit_QZ1004` xác minh:
    - Teacher chủ lớp xem ngay `detailsUnlocked = true` + đủ câu hỏi/đáp án trước `Deadline + 5s` (`TC-QZ-10-01`).
    - Cả Teacher và Student (sau khi mở khóa) đều nhận đúng thứ tự câu hỏi và lựa chọn theo `presentation_order` đã trộn (`[Q3, Q2, Q1]` với 4 lựa chọn Q3 đảo ngược — đóng finding từ `QZ-10.03`).
    - `GET /quizzes/{id}/attempts` kiểm soát quyền `401`/`403`/`404`, kích hoạt lazy-read auto-submit cho Attempt quá hạn của Student 2 (`3.33`, `submitTime == effectiveEndTime`), và trả đủ `username`/`displayName`.
- **Phép kiểm & kết quả:**
  - `mvn -f backend/pom.xml clean test`: **194/194 PASS** (4/4 `QuizResultIntegrationTest`, 0 failures, 0 errors — `BUILD SUCCESS`).
- **Điều kiện để tiếp tục:** Chờ người phụ trách review và duyệt **`QZ-10.04`** trước khi triển khai **`QZ-10.05`** (nối thật `quizService.getQuizResults` & `getTeacherAttempts` và `QuizResultView.jsx` với `GET /attempts/{id}` & `GET /quizzes/{id}/attempts`, dùng hoàn toàn `detailsUnlocked` từ server thay vì suy luận từ đồng hồ máy người dùng, và kiểm chứng chuyển `QuizTakeView` → `QuizResultView` với kết quả thật).

---

## QZ-10.05 — Nối màn hình kết quả (`QuizResultView`) với API thật và kiểm soát mở chi tiết theo Server

- **Thời điểm:** 2026-11-26 17:10 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.05` (`plans/sprint-2/qz-10-quiz-results.md`, `Spec.md` QZ-10, AC-QZ-10, §9.3, NFR-08, `TC-QZ-10-01`)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizResultAdapter.js` (mới):
    - `adaptAttemptResult(data)`: chỉ mở `isDetailedAnswersUnlocked = Boolean(data?.detailsUnlocked) && Array.isArray(data?.questions)` (hoàn toàn phụ thuộc vào Server, tuyệt đối không suy luận từ đồng hồ máy người dùng), giữ nguyên điểm `0` thật (`0.00`) và thứ tự `presentation_order` từ backend.
    - `adaptTeacherAttemptRow(att)` và `formatAttemptScoreCell(attempt)`: hiển thị `'—'` cho lượt `IN_PROGRESS` (không bao giờ hiện `0` giả theo NFR-08 / §11.12) và `'0.00'` cho lượt `SUBMITTED` đạt 0 điểm.
  - `frontend/src/services/quizService.js`: bỏ hoàn toàn `mockDb` khỏi `getQuizResults` & `getTeacherAttempts`; bổ sung `getAttemptResult(attemptId)` (`GET /api/v1/attempts/{attemptId}`), nối `getQuizResults(quizId, attemptId)` trực tiếp bằng `attemptId` (hoặc tra `GET /quizzes/{id}` để lấy `attemptId` thật rồi gọi `GET /attempts/{attemptId}`), và nối `getTeacherAttempts(quizId)` tới `GET /api/v1/quizzes/{quizId}/attempts`.
  - `frontend/src/components/class/QuizTakeView.jsx` & `frontend/src/components/class/QuizzesTab.jsx`: truyền `attemptId` thật qua `onFinished(quizId, attemptId)` ngay sau nộp thủ công, tự thu và đối chiếu mất phản hồi, cũng như khi bấm "View Results" trên danh sách, để `QuizTakeView` → `QuizResultView` chuyển thẳng sang kết quả thật không qua mock.
  - `frontend/src/components/class/QuizResultView.jsx`: nối dữ liệu thật cho cả Student và Teacher (bảo toàn thiết kế UI hiện có); Student đối chiếu đáp án theo `opt.id === q.selectedOptionId` & `opt.isCorrect` với nhãn vị trí `A.`/`B.`/`C.`/`D.`; Teacher click bất kỳ dòng `SUBMITTED` nào trong bảng để xem ngay chi tiết câu hỏi/đáp án của học sinh đó qua `GET /attempts/{id}` và quay lại danh sách bằng nút Back trên `PageHeader`.
  - `frontend/test/quizResultAdapter.test.js` & `frontend/package.json`: bổ sung 3 unit test kiểm không mở khóa từ đồng hồ client, ánh xạ đúng `presentation_order` + điểm `0.00`, và `formatAttemptScoreCell` (`—` cho `IN_PROGRESS`, `0.00` cho `SUBMITTED` 0 điểm).
  - `docs/ui-index.md`: cập nhật `QuizzesTab.jsx`, `QuizTakeView.jsx`, `QuizResultView.jsx`, `quizService.js` → `QZ-10.05`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **37/37 PASS** (9 `quizAutosaveQueue` + 4 `quizDraftStorage` + 12 `quizSubmitSnapshot` + 9 `quizTimer` + 3 `quizResultAdapter`).
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.23s).
  - Backend không đổi mã nguồn (kết quả gần nhất `mvn -f backend/pom.xml clean test`: **194/194 PASS**).
- **Phần còn lại / Điều kiện để tiếp tục:** Chờ người phụ trách review **`QZ-10.05`** và thực hiện nghiệm thu trình duyệt **`TC-QZ-10-01`** + kiểm chứng chuyển `QuizTakeView` → `QuizResultView` với kết quả thật để đóng hoàn toàn case **`QZ-10`** (hoàn tất toàn bộ phần Quiz của Sprint 2 `QZ-01`..`QZ-10`).

---

## QZ-10.05 (bổ sung) — Nhãn vai trò Teacher, chống stale response khi chuyển dòng và giữ nút Back khi lỗi tải kết quả

- **Thời điểm:** 2026-11-26 17:40 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** `QZ-10.05` (xử lý 3 findings trước nghiệm thu trình duyệt; chưa đóng `QZ-10` và chưa bắt đầu task mới)
- **Phạm vi file xử lý:**
  - `frontend/src/components/class/quizResultAdapter.js`: bổ sung helper thuần `getOptionReviewNote({ isUserAnswer, isCorrectAnswer, isCorrect, isTeacher })` phân tách nhãn `(Student answer - Correct/Incorrect)` khi Teacher xem chi tiết so với `(Your answer - Correct/Incorrect)` khi Student tự xem.
  - `frontend/src/components/class/QuizResultView.jsx`:
    - Truyền `isTeacher` vào `QuestionBreakdownList` để hiển thị đúng nhãn theo vai trò.
    - Thêm `mountedRef` và `detailRequestIdRef` bảo vệ `handleInspectTeacherAttempt` và nút Back khỏi stale response khi Teacher chuyển nhanh giữa các dòng Attempt hoặc unmount.
    - Khi Student tải `getQuizResults` lỗi (`!isTeacher && !studentResult`), giữ nguyên `PageHeader` kèm nút `onBack` và thẻ thông báo `'Results could not be loaded.'` thay vì trả `null` gây màn hình trắng không có nút quay lại. Bảo toàn thiết kế UI hiện có.
  - `frontend/test/quizResultAdapter.test.js`: bổ sung regression test kiểm `getOptionReviewNote` cho cả vai trò Teacher và Student.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **38/38 PASS**.
  - `npm --prefix frontend run test:documents`: **4/4 PASS**.
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 1.04s).
  - Backend không đổi mã nguồn (kết quả gần nhất `mvn -f backend/pom.xml clean test`: **194/194 PASS**).
- **Điều kiện để tiếp tục:** Sẵn sàng cho nghiệm thu trình duyệt **`TC-QZ-10-01`** và kiểm chứng chuyển `QuizTakeView` → `QuizResultView` với kết quả thật (chưa đóng `QZ-10` và chưa bắt đầu task tiếp theo).

---

## QZ-10 & Sprint 2 Quiz Track (`QZ-01`..`QZ-10`) — Nghiệm thu trình duyệt `TC-QZ-10-01` & Hoàn tất luồng Quiz Sprint 2

- **Thời điểm:** 2026-11-26 19:31 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Case / Step:** Đóng hoàn toàn **`QZ-10`** (`QZ-10.01`..`QZ-10.05`) và đánh dấu **hoàn tất toàn bộ luồng Quiz của Sprint 2 (`QZ-01`..`QZ-10` — 10/10 case FULL PASS & CLOSED)**. Không đóng toàn bộ Sprint 2 (còn `AS-01`..`AS-06` và `CL-06`).
- **Kết quả nghiệm thu trình duyệt (người phụ trách xác nhận):**
  - **`QZ-10.05` & `TC-QZ-10-01`:** **PASS** — Student chỉ xem được điểm & số câu đúng trước `Deadline + 5 giây` (không lộ câu hỏi/đáp án), mở chi tiết sau `Deadline + 5 giây` khi hết request đúng hạn đang xử lý; Teacher chủ lớp xem được bảng lượt (`—` cho `IN_PROGRESS`, `0.00` cho điểm 0 thật) và click xem chi tiết ngay khi Attempt `SUBMITTED` với nhãn `(Student answer - ...)`.
  - **Chuyển màn hình thực tế `QuizTakeView` → `QuizResultView`:** **PASS** cho cả hai luồng nộp thủ công (`QZ-08`) và tự thu (`QZ-07`) bằng `attemptId` thật từ backend (không còn phụ thuộc `mockDb`).
- **Tổng hợp chỉ số kiểm chứng luồng Quiz Sprint 2 (`QZ-01`..`QZ-10`):**
  - Backend: `mvn -f backend/pom.xml clean test` **194/194 PASS** (0 failures, 0 errors — `BUILD SUCCESS`).
  - Frontend: `npm --prefix frontend run test:quiz` **38/38 PASS**, `test:documents` **4/4 PASS**, `npm --prefix frontend run build` **PASS**.
  - Nghiệm thu trình duyệt: **`QZ-01`..`QZ-10` FULL PASS & CLOSED**.
- **Deferred findings giữ lại cho các case sau:**
  - **`LP-01` (Sprint 3):** Gọi `QuizAutoSubmitService` trên các Attempt mở đủ điều kiện ở đường đọc tiến độ phía Teacher.
  - **`QZ-11` (Sprint 3):** Rà lại `QuizService.updateMetadata` theo `Spec.md` `QZ-11` trường hợp 1 (cho phép sửa Quiz 0 attempt kể cả sau hạn).
- **Điều kiện để tiếp tục:** Chờ người phụ trách điều phối phần việc tiếp theo của Sprint 2 (`AS-01`..`AS-06` / `CL-06`) hoặc merge nhánh `feature/quiz`.


## Quiz Audit Cleanup — Dọn dẹp hậu kiểm module Quiz

- **Thời điểm:** 2026-11-26 19:55 (UTC+07:00)
- **Nhánh:** `feature/quiz` (chưa commit; chờ review độc lập và phê duyệt)
- **Phạm vi thực hiện:**
  1. **Định dạng điểm gọn theo `Spec.md` §5.1:** Bổ sung `formatCompactScore(score)` trong `frontend/src/components/class/quizResultAdapter.js` (`8.00 → "8"`, `7.50 → "7.5"`, `6.67 → "6.67"`, `0.00 → "0"`, `-0 → "0"`, `null/NaN → "—"`), cập nhật `formatAttemptScoreCell` và áp dụng cho banner điểm Student, banner chi tiết Teacher và bảng Attempt Teacher trong `frontend/src/components/class/QuizResultView.jsx`.
  2. **Định dạng thời gian GMT+7 `DD/MM/YYYY HH:mm` theo `Spec.md` §5.2:** Bổ sung `formatDateTimeGmt7(iso)` (tính từ UTC + 7h bằng getter UTC để không lệ thuộc múi giờ trình duyệt/máy chủ) và áp dụng cho hạn nộp trong `frontend/src/components/class/QuizzesTab.jsx` và toàn bộ mốc `Submitted at` (Student, Teacher detail, Teacher table) trong `frontend/src/components/class/QuizResultView.jsx`.
  3. **Khắc phục stale-response race trong `QuizzesTab.jsx` `openEditEditor`:** Bổ sung `createRequestGuard()` + `mountedRef` + `closeEditor()` trong `QuizzesTab.jsx`, vô hiệu hóa request `getQuestions` cũ khi chuyển sang Quiz khác, mở Create Editor, đóng/quay lại từ editor, đổi `classId`, unmount, hoặc khi làm mới sau `409 QUIZ_LOCKED`.
  4. **Dọn dẹp Backend nhỏ (`backend/src/main/java/com/learnclass/quiz/QuizAttemptService.java`):** Xóa hằng không dùng `AUTOSAVE_GRACE_WINDOW` và đổi `validateSubmitSnapshotBelongsToQuiz` từ `int` sang `void`.
  5. **Đồng bộ tài liệu:** Cập nhật `docs/api.md` mô tả chính xác hành vi nộp trễ (`POST /attempts/{id}/submit` trả `409 ATTEMPT_TIME_EXPIRED` không ghi DB; tự thu `QZ-07` qua `@Scheduled` hoặc lazy-read APIs với `submitTime = effectiveEndTime`) và cập nhật `docs/ui-index.md` cho `QuizzesTab.jsx`, `QuizResultView.jsx`, `quizResultAdapter.js`, `STRINGS.quizzes`.
  6. **Regression tests:** Mở rộng `frontend/test/quizResultAdapter.test.js` kiểm `formatCompactScore`, `formatAttemptScoreCell`, `formatDateTimeGmt7` (gồm đổi ngày & đổi năm GMT+7) và `createRequestGuard`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **41/41 PASS** (0 fail)
  - `npm --prefix frontend run test:documents`: **4/4 PASS** (0 fail)
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 176 modules, 1.07s)
  - `mvn -f backend/pom.xml clean test`: **194/194 PASS** (`Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`, 59.96s)
- **Phần còn thiếu / Điều kiện tiếp tục:** Không có thay đổi API contract, DB schema, hay thiết kế UI prototype. Giữ nguyên các deferred issues đã ghi nhận (`LP-01`, `QZ-11`). Chờ người phụ trách review độc lập và phê duyệt.


## Final Sign-Off — Sprint 2 Quiz Track (QZ-01..QZ-10 & Audit Cleanup)

- **Thời điểm:** 2026-11-26 20:20 (UTC+07:00)
- **Nhánh:** `feature/quiz`
- **Quyết định:** Người phụ trách xác nhận **APPROVED** cho đợt dọn dẹp hậu kiểm module Quiz và kết quả kiểm toán độc lập → **FINAL SIGN-OFF PASS** cho toàn bộ luồng Quiz Sprint 2 (**`QZ-01`..`QZ-10`**, 10/10 case FULL PASS & CLOSED).
- **Kết quả kiểm chứng chốt:**
  - Backend: `mvn -f backend/pom.xml clean test` — **194/194 PASS** (`Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`)
  - Frontend unit tests: `npm --prefix frontend run test:quiz` — **41/41 PASS**; `npm --prefix frontend run test:documents` — **4/4 PASS**
  - Frontend production build: `npm --prefix frontend run build` — **PASS** (`vite build`, 176 modules)
  - Nghiệm thu trình duyệt & kiểm toán độc lập: **PASS** (đầy đủ `TC-QZ-01-01`..`TC-QZ-10-01`, chuyển kết quả thật sau nộp thủ công & tự thu, định dạng điểm gọn §5.1, GMT+7 §5.2 và guard stale-response).
- **Deferred findings giữ nguyên cho các case tương ứng:**
  - **`CL-06` (Sprint 2):** Lọc hiển thị danh sách bài theo điều kiện `joined_at <= deadline` trên toàn bộ lớp (cổng bắt đầu làm bài `POST /quizzes/{id}/attempts` đã chặn `403 QUIZ_NOT_ELIGIBLE`).
  - **`LP-01` (Sprint 3):** Gọi `QuizAutoSubmitService` trên các Attempt mở đủ điều kiện trong luồng đọc thống kê tiến độ phía Teacher.
  - **`QZ-11` (Sprint 3):** Rà lại điều kiện `deadline > now` của `QuizService.updateMetadata` trên Quiz `PUBLISHED` 0 attempt theo `Spec.md` `QZ-11` trường hợp 1 và bổ sung quy tắc sửa/gia hạn Quiz đã khóa.
- **Trạng thái tiếp theo:** Sprint 2 **chưa đóng toàn cục** (còn `AS-01`..`AS-06`, `CL-06`). Không merge, không bắt đầu task mới và không chỉnh sửa phần việc của thành viên khác khi chưa có chỉ đạo tường minh từ người phụ trách.


## Post-Baseline Quiz UX Enhancements — Điều chỉnh UX hậu baseline cho module Quiz

*(Ghi nhận tách riêng khỏi baseline Sprint 2 Quiz `QZ-01`..`QZ-10` đã chốt FINAL SIGN-OFF PASS ở mục trên.)*

- **Thời điểm:** 2026-11-26 20:35 (UTC+07:00)
- **Nhánh:** `feature/quiz` (chưa commit; chờ review độc lập và phê duyệt)
- **Phạm vi thực hiện (thuần Frontend, không đổi Backend/API/DB schema, không thêm dependency):**
  1. **Request 1 — Teacher Quiz Editor (`frontend/src/components/class/QuizzesTab.jsx`):**
     - Dời nút `+ Add Question` duy nhất xuống dưới danh sách câu hỏi (bên trong nhánh `!questionsLoading`, bảo vệ bởi `!isLocked`).
     - Khi chưa có câu hỏi (`questions.length === 0`), nút nằm ngay dưới tiêu đề `Questions (0)`. Khi có câu hỏi, nút nằm ngay dưới thẻ câu hỏi cuối cùng. Không nhân đôi nút, giữ nguyên style `btn btn-secondary` và hành vi `addQuestion`.
  2. **Request 2 — Student Question Navigation (`frontend/src/components/class/quizSubmitSnapshot.js`, `frontend/src/components/class/QuizTakeView.jsx`):**
     - Bổ sung hàm thuần `buildQuestionNavItems(questions, answers, currentIndex)` trong `quizSubmitSnapshot.js` sinh danh sách điều hướng đánh số theo đúng thứ tự `presentation_order` đã lưu (gồm cả đề trộn), đồng bộ logic câu đã trả lời với `countUnansweredQuestions` và không đọc/lộ bất kỳ thông tin đúng/sai nào.
     - Thêm thẻ `Question Navigation` ngay phía dưới thẻ câu hỏi đơn trong `QuizTakeView.jsx` gồm tổng số câu đã trả lời (`X / N answered`), chú thích chữ + màu dùng token có sẵn trong `tokens.css` (`Current`, `Answered`, `Unanswered` — không dùng màu xanh/đỏ gợi ý đúng/sai, không dùng icon), và lưới nút đánh số `1..N` (`aria-current="step"`, `aria-label` trạng thái, khóa `disabled={isTimesUp || submitting}`).
     - Giữ nguyên nút `Previous`, `Next`, `Submit quiz`, autosave, khôi phục bản nháp `localStorage`, đồng hồ server và khóa hết giờ.
  3. **Cập nhật tài liệu UI & kiểm thử:**
     - Cập nhật `docs/ui-spec.md` (§6.7), `docs/tests/ui/fe-vis-04.md` (`TC-FE-VIS-04-01`), và `docs/ui-index.md`.
     - Bổ sung 2 regression tests trong `frontend/test/quizSubmitSnapshot.test.js` kiểm tra thứ tự trộn, trạng thái `Current`/`Answered`/`Unanswered`, không lộ đúng/sai, và đồng bộ với khôi phục draft + server `savedAnswers`.
- **Phép kiểm & kết quả:**
  - `npm --prefix frontend run test:quiz`: **43/43 PASS** (0 fail)
  - `npm --prefix frontend run test:documents`: **4/4 PASS** (0 fail)
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 176 modules, 1.03s)
- **Điều kiện tiếp tục:** Chờ review độc lập và phê duyệt của người phụ trách trước khi commit.


## Post-Baseline Quiz UX Acceptance — Nghiệm thu & Hoàn tất điều chỉnh UX hậu baseline

*(Ghi nhận tách riêng khỏi baseline Sprint 2 Quiz `QZ-01`..`QZ-10` đã chốt FINAL SIGN-OFF PASS.)*

- **Thời điểm:** 2026-11-26 20:45 (UTC+07:00)
- **Nhánh:** `feature/quiz` (không dùng lệnh `git`; người phụ trách tự commit)
- **Quyết định:** Nghiệm thu trình duyệt thủ công và review độc lập cho cả **Request 1 (Teacher Quiz Editor)** và **Request 2 (Student Question Navigation)** đều **APPROVED & PASS**.
- **Hoàn thiện trước khi commit:**
  - Đổi thẻ bọc lưới điều hướng câu hỏi trong `frontend/src/components/class/QuizTakeView.jsx` sang phần tử ngữ nghĩa `<nav className="content-card" aria-label="Question navigation">`.
  - Bổ sung dòng chỉ mục cho `components/class/quizSubmitSnapshot.js` trong `docs/ui-index.md`.
- **Phép kiểm & kết quả sau hoàn thiện:**
  - `npm --prefix frontend run test:quiz`: **43/43 PASS** (0 fail)
  - `npm --prefix frontend run test:documents`: **4/4 PASS** (0 fail)
  - `npm --prefix frontend run build`: **PASS** (`vite build`, 176 modules, 1.15s)
- **Điều kiện tiếp tục:** Sẵn sàng để người phụ trách tự commit. Dừng tại đây, không bắt đầu task mới.

## CL-06 — Lọc Quiz theo thời điểm tham gia lớp (backend)

- **Thời điểm:** 2026-11-29 23:33 (UTC+07:00)
- **Nhánh:** `feature/class-management` (không chạy lệnh `git`; người giao việc tự commit)
- **Case / step đã làm:** `CL-06` / `CL-06.01`, `CL-06.02`, `CL-06.03` (backend phía Quiz). Không làm `CL-06.04` (cần AS-02/AS-03) và `CL-06.05` (LP Sprint 3 — chỉ bàn giao giấy).
- **Đầu ra:**
  - `backend/src/main/java/com/learnclass/common/EligibilityPolicy.java` (mới): `isEligible(joinedAt, deadline)` — tiêu chí dùng chung duy nhất `joined_at <= deadline` (§5.5, U-08) cho danh sách, chi tiết, start attempt và LP-01..LP-03 sau này.
  - `QuizService.listByClass` (CL-06.02): Student chỉ thấy `PUBLISHED` và ẩn Quiz có `deadline < joined_at`; Teacher giữ nguyên (thấy cả DRAFT + Quiz đã đóng).
  - `QuizService.getDetail` (CL-06.03): Student vào muộn mở trực tiếp Quiz đã đóng → `403 QUIZ_NOT_ELIGIBLE`, message "Bạn tham gia lớp sau hạn nộp của Quiz này" — cùng nguồn `QuizService.quizNotEligible()` với QZ-04.
  - `QuizAttemptService.lockStartContext` (QZ-04): thay điều kiện inline bằng `EligibilityPolicy` + `QuizService.quizNotEligible()` — hành vi không đổi.
  - `docs/api.md`: bổ sung 1 câu cho `GET /classes/{id}/quizzes` và `GET /quizzes/{id}` mô tả lọc/403 theo CL-06 (response shape không đổi).
- **Bàn giao giấy CL-06.01 → LP-01..LP-03 (Sprint 3):** thống kê tiến độ phải gọi `EligibilityPolicy.isEligible(joinedAt, currentDeadline)` với deadline HIỆN HÀNH (tự tính lại khi QZ-11/AS-09 đổi hạn hợp lệ) và loại Student vào muộn khỏi mẫu số "Cần hoàn thành".
- **Test đã chạy:** `QuizLateJoinAccessIntegrationTest` (8 test mới, RANDOM_PORT + TestRestTemplate): late student list ẩn Quiz đã đóng + vẫn thấy Quiz còn hạn; early student vẫn thấy Quiz đã đóng; biên `joined_at == deadline` vẫn eligible; chi tiết Quiz đã đóng → 403 cùng errorCode/message với start attempt; chi tiết Quiz còn hạn → 200; Teacher list (3 Quiz gồm DRAFT) và chi tiết giữ nguyên.
- **Kết quả:**
  - `mvn -q -Dtest=QuizLateJoinAccessIntegrationTest test`: **8/8 PASS**.
  - `mvn clean test` lượt 1: **202/202 PASS** (0 failures, 0 errors, `BUILD SUCCESS`).
  - `mvn test` lượt 2 liên tiếp: **202/202 PASS** (0 failures, 0 errors, `BUILD SUCCESS`).
- **Môi trường:** Docker Desktop tắt đầu phiên → đã bật lại (chỉ DB test); `learnclass_test` chưa tồn tại → tạo bằng đúng lệnh trong `README.md` (`CREATE DATABASE learnclass_test;`). Không start/restart backend 8080/5173.
- **Chưa chạy:**
  - `TC-CL-06-01` / `TC-CL-06-02`: cần Assignment (AS-02/AS-03) và thống kê LP → case `CL-06` **còn mở**.
  - `CL-06.04` (quyền nộp Assignment + tài liệu): chờ AS-02/AS-03; DOC-03 đã đúng quyền tải tài liệu, không đổi.
  - `CL-06.05`: LP-01..LP-03 (Sprint 3) — đã ghi bàn giao giấy ở trên.
  - Frontend: không đụng file FE (backend lọc đủ) → không chạy `npm run test:quiz`; hiển thị 403 khi mở link trực tiếp chưa nghiệm thu trình duyệt (chờ người duyệt).
