# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-26 01:22 (UTC+07:00)
- **Nhánh làm việc:** `feature/quiz` (tách từ `main` `2bf1312`)
- **Trạng thái:** Sprint 1 hoàn tất. Sprint 2: **`QZ-01` PASS**, **`QZ-02` PASS**, **`QZ-03` PASS**, **`QZ-04` PASS** (commit `9049c2a`, Supervisor APPROVED + browser `TC-QZ-04-01`/`TC-QZ-04-02` PASS). **`QZ-05.01` PASS** (`2fe7190`), **`QZ-05.02` PASS** (`68f903c`), **`QZ-05.03` PASS** (`4856adb`), **`QZ-05.04` PASS** (153/153 backend + `npm run build` PASS, chưa commit, chờ duyệt).

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)
- [Tổng kết Sprint 1 (đầy đủ chi tiết)](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22)

## Sprint 1 — Tổng quan (HOÀN TẤT)

**19/19 case PASS** — SET-01..03 (môi trường, DB, chạy app), UI-01 + STO-01 (khung UI, kho file), AU-01..06 (xác thực JWT + profile), CL-01..05 (lớp học), DOC-01..05 (tài liệu) — backend + frontend đều nối API thật.

- **Chỉ số:** `mvn test` 108/108 (2 lượt xanh) · `npm run build` PASS · unit test 4/4 · live curl 18 bước · browser acceptance đạt (người duyệt xác nhận).
- **3 bug browser acceptance** (MIME upload, file 0 byte UX, menu cắt dòng cuối) — đã fix, commit `d4ee2f5`, chi tiết trong evidence.
- Chi tiết từng case, lịch sử nhánh, bàn giao kỹ thuật: [evidence/sprint-1.md — Tổng kết](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22) và [evidence/ui.md](evidence/ui.md).

## Sprint 2 — Mục tiêu & việc tiếp theo

**Đầu ra sprint** (theo `plans/sprint-2/README.md`): Teacher giao được Quiz và Assignment; Student làm được Quiz chấm tự động và nộp file Assignment.

**Lộ trình case:** QZ-01 (tạo Quiz DRAFT) → QZ-02 (câu hỏi) → QZ-03 (publish) → QZ-04..QZ-10 (làm bài, autosave, tự thu, điểm, kết quả) → AS-01..AS-06 (Assignment) → CL-06 (lọc bài theo thời điểm tham gia).

**Bàn giao kỹ thuật bắt buộc từ Sprint 1** (chi tiết trong evidence tổng kết):
- QZ-04/AS-03: PESSIMISTIC_WRITE lock dòng `class_member` trước khi ghi attempt/submission (CL-04.03).
- QZ-01/AS-01: lock dòng `classes` trước khi insert (CL-05.02 — DOC-01 đã làm mẫu).
- Chạy lại kiểm tra cạnh tranh CL-04.05/CL-05.02 khi có luồng QZ/AS.

**Việc con người còn treo:** nhóm duyệt các sửa đổi `Spec.md` (FE-D-01..09) và `AGENTS.md` — không giao agent.

## Tiến độ Sprint 2 (đang triển khai)

- **`QZ-01.01` — PASS (commit `ab76d0e`):** Ánh xạ `Quiz` + `QuizStatus` (`DRAFT`/`PUBLISHED`) theo bảng `quiz` (`schema.sql`, Spec §8.1, QZ-01) và `QuizRepository`. Evidence: [evidence/sprint-2.md — QZ-01.01](evidence/sprint-2.md#qz-0101--ánh-xạ-quiz-theo-lớp-và-trạng-thái-draft).
- **`QZ-01.02` — PASS (commit `8f85e31`):** `POST /api/v1/classes/{id}/quizzes` tạo Quiz `DRAFT` (chỉ bắt buộc `title` 3–200 sau trim, tùy chọn `description`/`deadline`/`timeLimit`/`shuffle*`, `PESSIMISTIC_WRITE` lock dòng `classes` theo `CL-05.02`). Evidence: [evidence/sprint-2.md — QZ-01.02](evidence/sprint-2.md#qz-0102--chốt-payload-nháp-và-kiểm-tiêu-đề-post-apiv1classesidquizzes).
- **`QZ-01.03` — PASS (commit `8787889`):** `GET /api/v1/classes/{id}/quizzes` & `GET /api/v1/quizzes/{id}` tách truy vấn Teacher/Student (Teacher thấy `DRAFT`+`PUBLISHED`, Student chỉ thấy `PUBLISHED` và nhận `404` khi mở `DRAFT`, ngoài lớp `403`). Evidence: [evidence/sprint-2.md — QZ-01.03](evidence/sprint-2.md#qz-0103--tách-truy-vấn-teacher-và-student-get-classesidquizzes-get-quizzesid).
- **`QZ-01.04` & case `QZ-01` — PASS (commit `ee594c1`, browser `TC-QZ-01-01` PASS):** Nối `quizService` (`getQuizzes`, `getQuizById`, `createQuiz`), `QuizzesTab` với API thật và cập nhật `docs/ui-index.md`. Người duyệt xác nhận browser acceptance `TC-QZ-01-01` **PASS** → **case `QZ-01` PASS**. Evidence: [evidence/sprint-2.md — QZ-01](evidence/sprint-2.md#qz-01--nghiệm-thu-trình-duyệt-tc-qz-01-01-đóng-case).
- **`QZ-02.01` — PASS (2026-11-25 18:47 UTC+07:00, nhánh `feature/quiz`):** Ánh xạ `Question`, `QuestionOption`, `QuestionRepository`, `QuestionOptionRepository` và tách test DB `learnclass_test` + `target/test-uploads`. Evidence: [evidence/sprint-2.md — QZ-02.01](evidence/sprint-2.md#qz-0201--ánh-xạ-question--questionoption-và-tách-test-db-learnclass_test).
- **`QZ-02.02` — PASS (2026-11-25 19:29 UTC+07:00, nhánh `feature/quiz`):** `GET/PUT /api/v1/quizzes/{id}/questions` (bulk thay thế nguyên tử, 4 lựa chọn, 1 đáp án đúng, kiểm nội dung §5.1 1–2000 / 1–500, chặn `questions: []` khi Quiz đã `PUBLISHED`, chỉ Teacher chủ lớp). Evidence: [evidence/sprint-2.md — QZ-02.02](evidence/sprint-2.md#qz-0202--chốt-thao-tác-ghi-cho-trình-soạn-đề-getput-apiv1quizzesidquestions).
- **`QZ-02.03` — PASS (2026-11-25 19:36 UTC+07:00, nhánh `feature/quiz`):** Bảo vệ `PUT /quizzes/{id}/questions` dưới `PESSIMISTIC_WRITE` lock trên `quiz`, trả `409 QUIZ_LOCKED` khi có ≥1 `quiz_attempt` (130/130 PASS). Evidence: [evidence/sprint-2.md — QZ-02.03](evidence/sprint-2.md#qz-0203--kiểm-quyền-và-khóa-ghi-câu-hỏi-khi-đã-có-attempt-409-quiz_locked).
- **`QZ-02.04` & case `QZ-02` — PASS (browser `TC-QZ-02-01` PASS):** Nối `QuizzesTab` + `quizService` với `GET/PUT /quizzes/{id}/questions`, kiểm lỗi từng câu, xử lý `409 QUIZ_LOCKED` + refresh, đóng cả 2 deferred items từ `QZ-01.04`. Người duyệt xác nhận `TC-QZ-02-01` **PASS** → **case `QZ-02` PASS**. Evidence: [evidence/sprint-2.md — QZ-02](evidence/sprint-2.md#qz-02--nghiệm-thu-trình-duyệt-tc-qz-02-01-đóng-case).
- **`QZ-03.01` — PASS (2026-11-25 20:03 UTC+07:00, nhánh `feature/quiz`):** `POST /api/v1/quizzes/{id}/publish` cổng kiểm chủ lớp (`401`/`403`/`404`) và trạng thái `DRAFT` (`409 QUIZ_ALREADY_PUBLISHED`) dưới khóa `PESSIMISTIC_WRITE` trên `quiz`. Evidence: [evidence/sprint-2.md — QZ-03.01](evidence/sprint-2.md#qz-0301--kiểm-chủ-lớp-và-trạng-thái-nháp-post-apiv1quizzesidpublish).
- **`QZ-03.02` — PASS (2026-11-25 20:10 UTC+07:00, nhánh `feature/quiz`):** Kiểm cấu hình giao bài (`title`, `deadline` tương lai theo giờ server UTC `Instant.now()`, `timeLimit` 1–180, số câu ≥1), gom toàn bộ lỗi vào 1 map `fieldErrors` trả `400 VALIDATION_ERROR` và giữ `DRAFT` (`TC-QZ-03-02` PASS). Evidence: [evidence/sprint-2.md — QZ-03.02](evidence/sprint-2.md#qz-0302--kiểm-hạn-tương-lai-thời-lượng-và-số-câu-khi-giao-quiz-tc-qz-03-02).
- **`QZ-03.03` — PASS (2026-11-25 20:17 UTC+07:00, nhánh `feature/quiz`):** Kiểm 4 lựa chọn khác rỗng + đúng 1 đáp án đúng trên từng câu trong DB khi publish (`TC-QZ-02-02` PASS). Evidence: [evidence/sprint-2.md — QZ-03.03](evidence/sprint-2.md#qz-0303--kiểm-bốn-lựa-chọn-và-một-đáp-án-đúng-trên-từng-câu-khi-giao-quiz-tc-qz-02-02).
- **`QZ-03.04` — PASS (2026-11-25 20:23 UTC+07:00, nhánh `feature/quiz`):** Chuyển `DRAFT → PUBLISHED` trong giao dịch `POST /quizzes/{id}/publish`, bổ sung `questionCount` vào `QuizResponse` bằng 1 query `GROUP BY` không N+1. Evidence: [evidence/sprint-2.md — QZ-03.04](evidence/sprint-2.md#qz-0304--chuyển-trạng-thái-draft--published-trong-giao-dịch-và-bổ-sung-questioncount).
- **`QZ-03.05` & case `QZ-03` — PASS:** Bổ sung `PUT /api/v1/quizzes/{id}`, nối thật `quizService.updateQuiz` & `publishQuiz`, hiển thị `questionCount` trên danh sách. Người duyệt xác nhận chốt **case `QZ-03` PASS**. Evidence: [evidence/sprint-2.md — QZ-03](evidence/sprint-2.md#qz-03--duyệt-và-đóng-case-qz-0301qz-0305).
- **`QZ-04.01` — PASS (2026-11-25 20:47 UTC+07:00, nhánh `feature/quiz`):** Ánh xạ `QuizAttempt` (`JSONB` + `UNIQUE`) + `QuizAttemptRepository`, chuyển `QuizService.requireUnlockedForStructureEdit` sang `QuizAttemptRepository`, dựng cổng kiểm `POST /quizzes/{id}/attempts` (`STUDENT`, thành viên lớp, `PUBLISHED`, `joined_at <= deadline` per `CL-06`). Evidence: [evidence/sprint-2.md — QZ-04.01](evidence/sprint-2.md#qz-0401--ánh-xạ-quizattempt-và-cổng-kiểm-lớp-joined-at--deadline-published).
- **`QZ-04.02` — PASS (2026-11-25 20:54 UTC+07:00, nhánh `feature/quiz`):** Chốt giao dịch `@Transactional` khóa chung theo thứ tự cố định `quizRepository.lockById` → `classMemberRepository.lockByClassIdAndStudentId` (không deadlock với `QuizService`/`ClassService`), kiểm lại `PUBLISHED` và `CL-06` dưới khóa. Evidence: [evidence/sprint-2.md — QZ-04.02](evidence/sprint-2.md#qz-0402--chốt-giao-dịch-khóa-chung-quiz--class_member-pessimistic_write).
- **`QZ-04.03` — PASS (2026-11-25 21:02 UTC+07:00, nhánh `feature/quiz`):** Tạo `QuizAttempt` với `startTime = Instant.now()` (server UTC), biên `startTime <= deadline` (`400 DEADLINE_EXCEEDED` nếu vượt hạn, cho phép dấu bằng), `effectiveEndTime = min(deadline, startTime + timeLimit)`, trả `QuizAttemptResponse` kèm `serverTime` và không lộ `isCorrect`. Evidence: [evidence/sprint-2.md — QZ-04.03](evidence/sprint-2.md#qz-0403--tạo-quizattempt-với-starttime-server-utc-effectiveendtime--mindeadline-starttime--timelimit-và-biên-hạn).
- **`QZ-04.04` — PASS (2026-11-25 21:09 UTC+07:00, nhánh `feature/quiz`):** Làm tròn `Instant.now()` về `ChronoUnit.MICROS` khớp PostgreSQL `TIMESTAMPTZ`; xác minh idempotent 2 tab đồng thời + F5 (`TC-QZ-04-01`), chặn `SUBMITTED` `409 ATTEMPT_ALREADY_SUBMITTED` + `UNIQUE(quiz_id, student_id)` (`TC-QZ-04-02`), và kiểm cạnh tranh liên module `CL-04.05`. Evidence: [evidence/sprint-2.md — QZ-04.04](evidence/sprint-2.md#qz-0404--ràng-buộc-duy-nhất-idempotent-2-tab-đồng-thời-chặn-submitted-và-kiểm-cạnh-tranh-cl-0405).
- **`QZ-04.05` & case `QZ-04` — PASS (commit `9049c2a`, Supervisor APPROVED, browser `TC-QZ-04-01` & `TC-QZ-04-02` PASS):** Bổ sung `studentStatus`/`attemptId`/`score`/`effectiveEndTime`/`serverTime` (Student) và `attemptCount`/`isLocked` (Teacher) không N+1 vào `GET /classes/{id}/quizzes` & `GET /quizzes/{id}`; nối thật `quizService.startAttempt` với `POST /quizzes/{id}/attempts`, định tuyến `QuizzesTab` và khóa `QuizTakeView` khi `serverTime >= effectiveEndTime`. Kiểm chứng: `mvn -f backend/pom.xml clean test` **146/146 PASS**, `npm --prefix frontend run build` **PASS** → **case `QZ-04` PASS**. Evidence: [evidence/sprint-2.md — QZ-04](evidence/sprint-2.md#qz-04--nghiệm-thu-trình-duyệt-tc-qz-04-01-tc-qz-04-02-và-đóng-case-qz-0401qz-0405).
- **`QZ-05.01` — PASS (commit `2fe7190`):** Đọc độc lập `quiz.isShuffleQuestions()` và `quiz.isShuffleOptions()` qua `QuizAttemptService.buildPresentationOrder(...)`, mỗi cờ chỉ trộn phần tương ứng (`mvn -f backend/pom.xml clean test` **148/148 PASS**, 2/2 `QuizShufflePresentationTest`). Evidence: [evidence/sprint-2.md — QZ-05.01](evidence/sprint-2.md#qz-0501--đọc-cấu-hình-shufflequestions-và-shuffleoptions-độc-lập).
- **`QZ-05.02` — PASS (commit `68f903c`):** Giữ `buildPresentationOrder` thuần hàm (nhận `Random`), bổ sung kiểm toàn vẹn/song ánh (≥1 câu, không trùng `questionId`, mỗi câu đủ 4 `optionId` khác nhau thuộc đúng câu hỏi) và xác minh cả JSONB lưu DB lẫn HTTP payload (`mvn -f backend/pom.xml clean test` **150/150 PASS**, 4/4 `QuizShufflePresentationTest`). Evidence: [evidence/sprint-2.md — QZ-05.02](evidence/sprint-2.md#qz-0502--tạo-và-kiểm-toàn-vẹn-danh-sách-id-câu-hỏi--id-lựa-chọn-khi-tạo-attempt).
- **`QZ-05.03` — PASS (commit `4856adb`):** Thêm `updatable = false` trên cột `presentation_order` của `QuizAttempt`, xác minh bất biến DB JSONB và payload qua 5 lần tiếp tục/F5 liên tiếp và 2 tab gọi đồng thời (`mvn -f backend/pom.xml clean test` **152/152 PASS**, 6/6 `QuizShufflePresentationTest`). Evidence: [evidence/sprint-2.md — QZ-05.03](evidence/sprint-2.md#qz-0503--lưu-bất-biến-presentation_order-cùng-lần-tạo-lượt-và-không-sinh-lại-khi-tiếp-tục).
- **`QZ-05.04` — PASS (2026-11-26 01:22 UTC+07:00, nhánh `feature/quiz`, chưa commit):** Siết kiểm `q.getId().equals(opt.getQuestionId())` khi dựng `QuizAttemptResponse` từ `presentation_order` đã lưu (xác minh bằng test `presentation_order` đảo ngược chỉ trả `{id, content}`); cập nhật `QuizTakeView.jsx` hiển thị nhãn vị trí `A.`/`B.`/`C.`/`D.` theo chỉ số hiển thị trong khi vẫn gắn `value={opt.id}` và `answers[currentQ.id] = opt.id` bằng `optionId` thực tế (`mvn -f backend/pom.xml clean test` **153/153 PASS**, `npm --prefix frontend run build` **PASS**). Evidence: [evidence/sprint-2.md — QZ-05.04](evidence/sprint-2.md#qz-0504--dựng-payload-làm-bài-từ-presentation_order-đã-lưu--nhãn-vị-trí-abcd-gắn-optionid-thực-tế).
- **Deferred issues ghi nhận cho bước sau:**
  - `QuizService.updateMetadata` hiện yêu cầu `deadline > now` trên Quiz `PUBLISHED` chưa khóa (0 attempt); cần rà lại theo `Spec.md` `QZ-11` trường hợp 1 (cho phép sửa Quiz 0 attempt kể cả sau hạn) ở **`QZ-11` (Sprint 3)**.
  - Khi **`QZ-06`/`QZ-07`** chỉnh `frontend/src/components/class/QuizTakeView.jsx`, tách `const timerReady = secondsRemaining !== null` để giữ `useEffect` dependency array sạch lint.

## Next action

Chờ người phụ trách review và duyệt **`QZ-05.04`** trước khi triển khai **`QZ-05.05`** (đối chiếu payload sau tải lại và khi trộn tắt, xác minh thứ tự cố định và không lộ khóa đáp án).
