# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-25 18:16 (UTC+07:00)
- **Nhánh làm việc:** `feature/quiz` (tách từ `main` `2bf1312`)
- **Trạng thái:** Sprint 1 hoàn tất. Đang triển khai Sprint 2 — `QZ-01.01`..`QZ-01.04` đã xong phần automated (chưa commit); **case `QZ-01` CHƯA chốt PASS — đang chờ nghiệm thu trình duyệt `TC-QZ-01-01`**.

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

- **`QZ-01.01` — PASS (2026-11-25 17:46 UTC+07:00, nhánh `feature/quiz`, chưa commit):** Ánh xạ `Quiz` + `QuizStatus` (`DRAFT`/`PUBLISHED`) theo bảng `quiz` (`schema.sql`, Spec §8.1, QZ-01) và `QuizRepository`. Evidence: [evidence/sprint-2.md — QZ-01.01](evidence/sprint-2.md#qz-0101--ánh-xạ-quiz-theo-lớp-và-trạng-thái-draft).
- **`QZ-01.02` — PASS (2026-11-25 17:58 UTC+07:00, nhánh `feature/quiz`, chưa commit):** `POST /api/v1/classes/{id}/quizzes` tạo Quiz `DRAFT` (chỉ bắt buộc `title` 3–200 sau trim, tùy chọn `description`/`deadline`/`timeLimit`/`shuffle*`, `PESSIMISTIC_WRITE` lock dòng `classes` theo `CL-05.02`). Kiểm chứng `mvn -f backend/pom.xml clean test`: **117/117 PASS** (111 cũ + 6 mới `QuizCreateDraftIntegrationTest`, gồm empty body + biên hợp lệ 3/200, 5000, 1/180). Evidence: [evidence/sprint-2.md — QZ-01.02](evidence/sprint-2.md#qz-0102--chốt-payload-nháp-và-kiểm-tiêu-đề-post-apiv1classesidquizzes).
- **`QZ-01.03` — PASS (2026-11-25 18:01 UTC+07:00, nhánh `feature/quiz`, chưa commit):** `GET /api/v1/classes/{id}/quizzes` & `GET /api/v1/quizzes/{id}` tách truy vấn Teacher/Student (Teacher thấy `DRAFT`+`PUBLISHED`, Student chỉ thấy `PUBLISHED` và nhận `404` khi mở `DRAFT`, ngoài lớp `403`). Kiểm chứng `mvn -f backend/pom.xml clean test`: **121/121 PASS** (117 cũ + 4 mới `QuizReadVisibilityIntegrationTest`). Evidence: [evidence/sprint-2.md — QZ-01.03](evidence/sprint-2.md#qz-0103--tách-truy-vấn-teacher-và-student-get-classesidquizzes-get-quizzesid).
- **`QZ-01.04` — PASS automated (2026-11-25 18:16 UTC+07:00, nhánh `feature/quiz`, chưa commit):** Nối `quizService` (`getQuizzes`, `getQuizById`, `createQuiz`), `QuizzesTab` với API thật và cập nhật `docs/ui-index.md`. Kiểm chứng `npm --prefix frontend run build`: **PASS** (171 modules), `test:documents`: **4/4 PASS**. Browser acceptance `TC-QZ-01-01`: **Chưa chạy — chờ người duyệt xác nhận**. Evidence: [evidence/sprint-2.md — QZ-01.04](evidence/sprint-2.md#qz-0104--nối-form-tạo-và-danh-sách-quiz-của-teacher-frontend).
- **Deferred issues ghi nhận cho bước sau (từ review `QZ-01.04`):**
  - `QuizzesTab.jsx` UTC-to-`datetime-local` offset khi mở lại quiz có deadline → xử lý ở **`QZ-02` / `QZ-03` / `QZ-11`**.
  - `QuizzesTab.jsx` `removeQuestion` chặn xóa về 0 câu hỏi trong draft → nới lỏng ở **`QZ-02.04`**.

## Next action

Chờ người phụ trách chạy và xác nhận kết quả nghiệm thu trình duyệt **`TC-QZ-01-01`** để chốt case `QZ-01` PASS trước khi bắt đầu **`QZ-02.01`**.
