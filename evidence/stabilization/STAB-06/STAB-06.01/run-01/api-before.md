# LearnClass — REST API Contract (Spec.md §10.2, Baseline v2.0) — FROZEN for all members

Base path: `/api/v1` (backend context-path). Content type `application/json`, except uploads (`multipart/form-data`) and downloads (`application/octet-stream`).

## Conventions (binding, Spec §10.2)

- Success: `200 OK` / `201 Created`.
- `400` validation / bad file / `DEADLINE_EXCEEDED` · `401` missing/expired/revoked JWT · `403` wrong role or not class owner/member · `404` not found · `409` business lock (CL-04/CL-05, QZ-11, AS-09/AS-10, §11 races) · `413` file > 10 MB.
- Quiz and Assignment `deadline` inputs are normalized to PostgreSQL microsecond precision (sub-microsecond digits truncated) before comparison or persistence. Create/update responses return that normalized deadline, so reusing an unchanged API value after the first attempt/submission does not produce a false deadline conflict.
- Unified error body:

```json
{
  "timestamp": "2026-11-09T11:45:00Z",
  "status": 400,
  "errorCode": "VALIDATION_ERROR",
  "message": "Dữ liệu đầu vào không hợp lệ",
  "fieldErrors": { "title": "Tiêu đề không được để trống" }
}
```

- All timestamps UTC ISO-8601 (`2026-11-15T16:59:59Z`); server time is the only clock (Spec §5.2, NFR-07).
- Every endpoint except `/auth/**` requires `Authorization: Bearer <jwt>`; backend checks `tokenVersion` (AU-03/AU-06, NFR-02), including file downloads.

## Endpoints by module

### AU — auth & user
| Method | Path | Summary |
| :--- | :--- | :--- |
| POST | `/auth/register` | AU-01 register (username/password/confirm/displayName/role) |
| POST | `/auth/login` | AU-02 login → JWT {userId, username, role, tokenVersion} |
| POST | `/auth/logout` | AU-03 bump token_version |
| GET | `/users/me` | AU-05 profile |
| PUT | `/users/me` | AU-05 update display_name only (username/role ignored) |
| PUT | `/users/me/password` | AU-06 change password → bump token_version + new JWT |

### CL — classes
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes` | CL-02 list (teacher: owned / student: joined); CL-01 create (teacher only) → join_code |
| GET/PUT/DELETE | `/classes/{id}` | CL-02 detail+edit; CL-05 delete (empty-only, else 409) |
| POST | `/classes/join` | CL-03 join by code (student; uppercase-normalized; idempotent via UNIQUE) |
| POST | `/classes/{id}/leave` | CL-04 student leaves (409 if has attempt/submission) |
| GET | `/classes/{id}/members` | CL-02 teacher only — students get 403 (U-14) |
| DELETE | `/classes/{id}/members/{studentId}` | CL-04 remove member (same 409 rule) |

### DOC — documents (teacher-owner write; member read; JWT-gated download §5.3)
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes/{id}/documents` | DOC-02 list; DOC-01 upload (multipart, pdf/docx/txt ≤10MB) |
| PUT/DELETE | `/documents/{id}` | DOC-04 edit/replace file (atomic, old file kept on failure); DOC-05 delete + purge file |
| GET | `/documents/{id}/download` | DOC-03 stream with original name; 403 outside class |

`POST /classes/{id}/documents` accepts multipart fields `title` (required, 3–200 characters after trim), `description` (optional, up to 5,000 characters), and `file` (required; `.pdf`, `.docx`, `.txt`, matching MIME, 1–10,485,760 bytes). Only the class owner may upload. On `201 Created`, the response includes `id`, `classId`, `title`, `description`, `originalFileName`, `fileType`, `contentType`, `fileSize`, `createdAt`, and `updatedAt`; it never exposes `storedFilePath`. Validation errors use the standard §10.2 body, with file size excess returning `413 PAYLOAD_TOO_LARGE`.

`GET /classes/{id}/documents` returns the same metadata fields as a JSON array, ordered by `createdAt` descending (then `id` descending). The class owner and current Student members may list documents; unauthenticated requests return `401`, and non-members/non-owner Teachers receive `403`.

`GET /documents/{id}/download` streams the current stored bytes as `application/octet-stream` after checking class-owner or Student-member access. It returns `Content-Disposition: attachment` with the original filename encoded using `filename*=UTF-8''...`; unauthorized requests return `401`/`403`, and missing documents/files return `404`.

`PUT /documents/{id}` accepts multipart `title`, `description`, and optional `file`. Metadata-only updates keep the current file. A replacement is validated and written first; the DB pointer/metadata change is transactional, the new file is removed on rollback, and the previous file is deleted only after commit.

`DELETE /documents/{id}` is owner-only. It deletes the row transactionally and removes the physical file only after commit; subsequent list omits the row and download by the old ID returns `404`.

### QZ — quiz
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes/{id}/quizzes` | list (teacher sees DRAFT, student only PUBLISHED); QZ-01 create DRAFT |
| GET/PUT/DELETE | `/quizzes/{id}` | QZ-11 edit locks once ≥1 attempt (only title/description + deadline extension); delete 409 |
| PUT | `/quizzes/{id}/questions` | QZ-02 bulk edit questions (4 options, exactly 1 correct); locked after first attempt |
| POST | `/quizzes/{id}/publish` | QZ-03 publish validation → 400 with fieldErrors |
| POST | `/quizzes/{id}/attempts` | QZ-04 start/resume → exactly 1 attempt (UNIQUE + tx lock); returns effective_end_time + presentation_order |
| PUT | `/attempts/{id}/answers/{questionId}` | QZ-06 autosave (optionId; 5s grace §5.2/§11 case 6) |
| POST | `/attempts/{id}/submit` | QZ-08 manual submit → score immediately; idempotent |
| GET | `/attempts/{id}` | QZ-10 result: student sees full detail only after deadline; teacher always |
| GET | `/quizzes/{id}/attempts` | teacher: all attempts (QZ-10) |

`POST /classes/{id}/quizzes` is owner-only (acquires `PESSIMISTIC_WRITE` lock on `classes` per `CL-05.02`). It accepts JSON `{ title, description?, deadline?, timeLimit?, shuffleQuestions?, shuffleOptions? }`: only `title` (3–200 chars after trim) is required for `DRAFT`; `description` (≤ 5,000 chars) and `timeLimit` (integer, 1–180 minutes when provided) are validated, and `shuffleQuestions`/`shuffleOptions` default to `false`. On `201 Created`, it returns `{ id, classId, title, description, status: "DRAFT", deadline, timeLimit, shuffleQuestions, shuffleOptions, questionCount, createdAt }`.

JSON integer fields reject decimal number tokens rather than truncating them. For example, `timeLimit: 30.9` on Quiz create/update returns `400 BAD_REQUEST` without persisting changes, including when a Quiz already has attempts. This is a JSON decoding error, so it does not return validation `fieldErrors`. Out-of-range integer values still use the existing validation errors.

`GET /classes/{id}/quizzes` returns the class's quizzes ordered by `createdAt DESC, id DESC`. The class owner sees both `DRAFT` and `PUBLISHED` quizzes enriched with `attemptCount`, `isLocked` (`attemptCount > 0`), and `serverTime` (single grouped query); enrolled Student members see only `PUBLISHED` quizzes enriched with their own attempt summary (`studentStatus`: `NOT_STARTED` | `IN_PROGRESS` | `SUBMITTED` | `EXPIRED`, `attemptId`, `score`, `effectiveEndTime`, `serverTime` via a single batch query). Unauthenticated requests return `401`, non-members/other Teachers receive `403`, and missing classes return `404`. Per `CL-06` (§5.5, U-08), a Student's list also hides `PUBLISHED` quizzes whose `deadline` is before that Student's `joined_at` (`joined_at <= deadline` stays eligible, so a Student who joined before the deadline keeps seeing the closed quiz).

`GET /quizzes/{id}` returns the same role-enriched `QuizResponse` for the class owner (`DRAFT` and `PUBLISHED`) or an enrolled Student member (`PUBLISHED` only; opening a `DRAFT` quiz as a Student returns `404`). Non-members/other Teachers receive `403`, unauthenticated requests return `401`, and missing quizzes return `404`. Per `CL-06` (§5.5), a Student member whose `joined_at` is after the quiz `deadline` receives `403 QUIZ_NOT_ELIGIBLE` with the same errorCode/message as `POST /quizzes/{id}/attempts`, so direct links cannot bypass the list filter.

`PUT /quizzes/{id}` is Teacher class-owner only and acquires the same Quiz row lock as start, question edits, and delete (`QZ-11`). With 0 attempts, all metadata (`title`, `description`, `deadline`, `timeLimit`, `shuffleQuestions`, `shuffleOptions`) and questions remain editable, including after the deadline. `DRAFT` requires only `title` (3–200 chars); `PUBLISHED` must retain a non-null deadline and time limit (1–180), but its deadline may be in the past. Publish still requires a future deadline.

With ≥1 attempt, title/description remain editable; changing time limit or shuffle flags returns `409 QUIZ_LOCKED`. Omitted/null deadline, time limit and shuffle flags preserve existing values in this locked state. An unchanged deadline is allowed even after closing. A changed deadline must be later than the old deadline (`409 QUIZ_DEADLINE_NOT_EXTENDED` otherwise), and server time must be ≤ the old deadline (`409 QUIZ_DEADLINE_CLOSED` after closing). The server checks time after acquiring the Quiz and open-attempt locks. Extension atomically updates only `IN_PROGRESS` attempts to `min(newDeadline, startTime + timeLimit)`; `SUBMITTED` attempts retain status, timestamps, score and presentation and cannot restart. Failure rolls back both Quiz and attempt times. Returns `200 OK` with role-enriched `QuizResponse`, including `questionCount`, actual `attemptCount`, `isLocked`, and `serverTime`.

`DELETE /quizzes/{id}` returns `204 No Content` for the class owner only when 0 attempts exist, on either Draft or Published quizzes, including after closing. Question/option children are removed by DB cascade. Any attempt prevents deletion with `409 QUIZ_HAS_ATTEMPTS`; attempts are never cascaded. Unauthenticated requests return `401`, non-owners/Students `403`, and missing quizzes `404`. The shared Quiz lock serializes delete with first start: if start commits first, delete returns 409; if delete commits first, start returns 404 without an orphan attempt.

After a deadline change, Student list/direct access/start eligibility uses `joined_at <= currentDeadline`; a valid reopening of an unattempted expired quiz can include students who joined after the old deadline. Student result details use the current deadline too: only `serverNow > currentDeadline + 5 seconds` and no timely in-flight request unlock answers. Submitted scores remain visible throughout; the class owner may always review details.

`GET /quizzes/{id}/questions` and `PUT /quizzes/{id}/questions` are Teacher class-owner only (Students and non-owners receive `403`). `PUT` acquires a `PESSIMISTIC_WRITE` lock on `quiz` and rejects with `409 QUIZ_LOCKED` if ≥ 1 `quiz_attempt` exists (leaving existing questions intact; `QZ-04` must acquire the same `quiz` lock before inserting an attempt per §11 case 3). When unlocked (0 attempts), `PUT` atomically replaces all questions using `{ questions: [{ content, options: [{ content, isCorrect }] }] }` where each question has `content` (1–2,000 chars trimmed), exactly 4 options (`content` 1–500 chars trimmed), and exactly 1 `isCorrect: true` option; `questions: []` clears all questions on a `DRAFT` quiz, while on a `PUBLISHED` quiz it returns `400 VALIDATION_ERROR` (must keep ≥ 1 question per `QZ-03`). Both return `[{ id, content, orderIndex, options: [{ id, content, isCorrect }] }]` ordered by `orderIndex ASC, id ASC`. Validation errors return `400 VALIDATION_ERROR` with indexed `fieldErrors` without modifying existing questions.

`POST /quizzes/{id}/publish` is Teacher class-owner only (`401` unauthenticated, `403` Student/non-owner, `404` missing quiz). It locks the `quiz` row (`PESSIMISTIC_WRITE`), rejects non-`DRAFT` quizzes with `409 QUIZ_ALREADY_PUBLISHED`, and validates both publish configuration (`title` 3–200 chars, `deadline` strictly in the future against server UTC time, `timeLimit` 1–180 minutes, ≥ 1 question) and every persisted question (`questions[i].content` 1–2,000 chars, exact 4 non-empty `questions[i].options[j].content` 1–500 chars, exact 1 `isCorrect` option `questions[i].correctOption`), returning `400 VALIDATION_ERROR` with all failing keys in a single `fieldErrors` map while keeping the quiz `DRAFT`. When valid, it transitions the quiz to `PUBLISHED` transactionally and returns `200 OK` with the updated `QuizResponse` (including `questionCount`).

`POST /quizzes/{id}/attempts` is Student-only (`401` unauthenticated, `403` Teacher or non-member Student, `404` missing or `DRAFT` quiz). Inside one transaction it locks `quiz` (`PESSIMISTIC_WRITE`, synchronizing with `QuizService` per §11 case 3) and then `class_member` (`PESSIMISTIC_WRITE`, synchronizing with `ClassService` per `CL-04.03` / §11 case 5), re-verifying `PUBLISHED` and `CL-06` (`joined_at <= deadline`; late joiners receive `403 QUIZ_NOT_ELIGIBLE`). For a new attempt, it checks `startTime <= deadline` using server UTC time (`400 DEADLINE_EXCEEDED` strictly after deadline), computes `effectiveEndTime = min(deadline, startTime + timeLimit)`, persists `presentation_order` JSONB, and returns `QuizAttemptResponse` (`id`, `quizId`, `studentId`, `quizTitle`, `status`, `startTime`, `effectiveEndTime`, `submitTime`, `serverTime`, `score`, `questions` without `isCorrect`, and `savedAnswers`: `{ [questionId]: optionId }` restored from `quiz_answer` for this attempt). If an `IN_PROGRESS` attempt already exists it resumes that same attempt with its persisted `savedAnswers`; if `SUBMITTED` it returns `409 ATTEMPT_ALREADY_SUBMITTED`.

`PUT /attempts/{id}/answers/{questionId}` is attempt-owner Student only (`401` unauthenticated, `403` Teacher or another Student, `404` missing attempt). Inside a transaction it acquires a `PESSIMISTIC_WRITE` lock on `quiz_attempt` (serializing concurrent tabs, manual submit `QZ-08`, and auto-submit `QZ-07`), rejects `SUBMITTED` attempts with `409 ATTEMPT_ALREADY_SUBMITTED` without overwriting answers, and enforces the grace window `serverNow <= effectiveEndTime + 5s` per `Spec.md` §5.2/§11 case 6 (`409 ATTEMPT_TIME_EXPIRED` strictly after grace). It accepts JSON `{ optionId }` (`400 VALIDATION_ERROR` when `optionId` is missing), verifies `questionId` belongs to the attempt's quiz and `optionId` belongs to that `questionId` (`400 INVALID_ANSWER` for cross-question/cross-quiz/unknown IDs), upserts `quiz_answer` (`UNIQUE(attempt_id, question_id)`), and returns `200 OK` with `{ attemptId, questionId, optionId, savedAt }`.

`POST /attempts/{id}/submit` is attempt-owner Student only (`401` unauthenticated, `403` Teacher or another Student, `404` missing attempt). Inside a transaction it acquires a `PESSIMISTIC_WRITE` lock on `quiz_attempt`. If the attempt is already `SUBMITTED` (checked before the grace window), it returns the original `SubmitAttemptResponse` idempotently without modifying answers, score, or `submitTime` (even on duplicate requests arriving after grace or with altered payloads). Otherwise it enforces the grace window `serverNow <= effectiveEndTime + 5s` (`409 ATTEMPT_TIME_EXPIRED` strictly after grace without mutating the DB; expired open attempts are auto-submitted from server autosaved answers with `submitTime = effectiveEndTime` by `QZ-07` via the `@Scheduled` job or lazy-read APIs), accepts full-attempt snapshot JSON `{ answers: [{ questionId, optionId }] }` (`answers` required, send `[]` for all-blank; missing `answers`, null `questionId`, or duplicate `questionId` return `400 VALIDATION_ERROR`), and validates every `questionId` (including items with `optionId: null`) belongs to the attempt's quiz and every non-null `optionId` belongs to that `questionId` (`400 INVALID_ANSWER`). Any validation or grace failure leaves `quiz_answer` and `quiz_attempt` untouched. When valid, it atomically replaces `quiz_answer` with the submitted snapshot, scores via `QuizScoringService.scoreAnswers` (`HALF_UP` to 2 decimals), transitions `status` to `SUBMITTED` with `submitTime = serverNow`, and returns `SubmitAttemptResponse` (`{ attemptId, quizId, status, submitTime, correctCount, totalQuestions, score }`).

`GET /attempts/{id}` is restricted to the attempt-owner Student (who is a member of the class) or the Teacher class owner (`401` unauthenticated, `403` another Student or non-owner Teacher with zero payload leakage, `404` missing attempt). Both Student and Teacher reads trigger lazy-read auto-submit (`QZ-07`) if the attempt is still `IN_PROGRESS` past `Effective End Time + 5s` with no in-flight timely requests. If the attempt is still `IN_PROGRESS`, it returns `409 ATTEMPT_NOT_SUBMITTED`. Once `SUBMITTED`, it returns `AttemptResultResponse` (`{ attemptId, quizId, quizTitle, studentId, status, startTime, submitTime, deadline, unlockTime, serverTime, score, correctCount, totalQuestions, detailsUnlocked, questions? }`). For Students, `detailsUnlocked` becomes `true` and `questions` (`[{ id, content, selectedOptionId, correctOptionId, correct, options: [{ id, content, isCorrect }] }]`, ordered by the attempt's `presentation_order`) is included strictly when `serverNow > deadline + 5s` AND no timely save/submit requests for the Quiz are still in flight (checking both quiz-level and open-attempt in-flight tracking); before unlock, `questions` is omitted completely from JSON. For Teacher class owners, `detailsUnlocked` is immediately `true` with full `questions` breakdown as soon as the attempt is `SUBMITTED`.

`GET /quizzes/{id}/attempts` is Teacher class-owner only (`401` unauthenticated, `403` Student or non-owner Teacher, `404` missing quiz). It triggers lazy-read auto-submit on any eligible open attempts and returns `[{ id, quizId, studentId, username, displayName, status, startTime, effectiveEndTime, submitTime, score }]` ordered by `startTime DESC, id DESC`.

### AS — assignment
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes/{id}/assignments` | list; AS-01 create DRAFT |
| GET/PUT/DELETE | `/assignments/{id}` | AS-09 edit locks with ≥1 submission; AS-10 delete only with 0 submissions (409) |
| POST | `/assignments/{id}/publish` | AS-01/02 publish (title+instructions+deadline required; attachment optional pdf/docx) |
| GET | `/assignments/{id}/attachment/download` | student/teacher of class |
| POST | `/assignments/{id}/submission` | AS-03/04 upload/replace (multipart pdf/docx ≤10MB, received at or before deadline; atomic replace) |
| GET | `/assignments/{id}/submissions` | AS-06 teacher list (eligible students + statuses) |
| GET | `/submissions/{id}/download` | AS-06: Teacher chủ lớp hoặc Student tải bài của chính mình; còn lại 403 |
| PUT | `/submissions/{id}/grade` | AS-07/08 grade (score 0–10 2dp + feedback); only after deadline & only if submitted |

**AS-01/02:** `POST /classes/{id}/assignments` và `PUT /assignments/{id}` nhận `multipart/form-data` với `title` (bắt buộc, 3–200 ký tự sau trim), `instructions` (tùy chọn khi lưu nháp, tối đa 5.000 ký tự sau trim), `deadline` (tùy chọn khi lưu nháp, timestamp ISO-8601 UTC), `file` (tùy chọn, PDF/DOCX đúng MIME, 1–10.485.760 byte). Chỉ Teacher chủ lớp tạo/sửa; tạo khóa lớp trước insert. PUT giữ file cũ nếu không gửi file hoặc `removeAttachment`; thay file theo STO-01. `POST /assignments/{id}/publish` khóa Assignment trong transaction, yêu cầu title hợp lệ, instructions không rỗng, deadline lớn hơn giờ server; file đề là tùy chọn. Thiếu điều kiện trả `400 VALIDATION_ERROR` với `fieldErrors`, không đổi trạng thái; giao lại trả `409 ASSIGNMENT_ALREADY_PUBLISHED`.

**AS-09:** `PUT /assignments/{id}` nhận thêm `removeAttachment=true` để bỏ file đề; không được gửi đồng thời `file` và `removeAttachment` (`400 VALIDATION_ERROR`). Với `DRAFT`, vẫn cho sửa các trường và để trống Deadline. Với `PUBLISHED` và 0 Submission, Teacher được sửa Title, Instructions, thay/bỏ file đề; Deadline nếu đổi phải ở tương lai. Khi có ≥1 Submission, chỉ Title được sửa; thay Instructions hoặc file đề trả `409 ASSIGNMENT_INSTRUCTIONS_LOCKED`/`ASSIGNMENT_ATTACHMENT_LOCKED`. Deadline không được rút ngắn (`409 ASSIGNMENT_DEADLINE_SHORTENED`), chỉ được gia hạn đến một thời điểm tương lai khi 0 Graded, kể cả hạn cũ đã qua; nếu đã có điểm (kể cả `0`), mọi thay đổi Deadline trả `409 ASSIGNMENT_DEADLINE_LOCKED`. Trường không đổi không bị coi là sửa; với bài đã giao, bỏ `instructions`/`deadline` khỏi request nghĩa là giữ giá trị hiện hành. Backend khóa hàng Assignment rồi mới xét số Submission/Graded trong cùng giao dịch; đường nộp bài và chấm điểm dùng cùng khóa. Khi gia hạn, danh sách phải làm tính lại theo `Joined At <= New Deadline`. Thay/bỏ file chỉ xóa file cũ sau khi DB commit; thao tác lỗi giữ file cũ.

Tham số có kiểu nhưng sai định dạng (ví dụ `deadline=not-a-date`, `removeAttachment=not-a-boolean`) trả `400 VALIDATION_ERROR` với tên trường trong `fieldErrors`, không đổi Assignment. Quy tắc chuyển đổi tham số này được xử lý chung theo Spec §10.2.

**AS-10:** `DELETE /assignments/{id}` chỉ dành cho Teacher chủ lớp. Backend khóa hàng Assignment trong giao dịch (cùng khóa với nộp bài), kiểm tra lại có bất kỳ Submission nào kể cả chưa chấm hoặc điểm `0` thì trả `409 ASSIGNMENT_HAS_SUBMISSIONS`, giữ dữ liệu/file. Với 0 Submission, xóa cứng và trả `204 No Content`; chỉ xóa file đề sau commit. Giao dịch lỗi giữ Assignment và file đề cũ. Nộp bài commit trước thì xóa bị chặn 409; xóa commit trước thì nộp bài bị 404, không tạo Submission/file mồ côi. Không token 401, sai vai trò/chủ lớp 403, bài không tồn tại hoặc đã xóa 404; API đọc/tải đề sau xóa trả 404. UI phải xác nhận trước khi gửi DELETE và tải lại danh sách sau thành công hoặc xung đột 409.

`GET /classes/{id}/assignments` trả nháp và bài đã giao cho Teacher chủ lớp, chỉ bài đã giao cho Student thành viên; `GET /assignments/{id}` áp dụng cùng quyền và ẩn nháp khỏi Student. Response gồm `id`, `classId`, `title`, `instructions`, `status`, `deadline`, `attachmentOriginalName`, `attachmentSize`, `createdAt`, `serverTime`; với Student thêm `studentStatus` và `ownSubmission` của chính người gọi. Không trả đường dẫn lưu hoặc bài nộp người khác. `GET /assignments/{id}/attachment/download` kiểm JWT, chủ lớp/thành viên và trạng thái, trả file có `filename*` UTF-8; không có file trả 404. Quy tắc Missing, đang xử lý và cập nhật bài nộp hoàn thiện tại AS-03..05.

**AS-05:** với Student, `studentStatus` là `NOT_SUBMITTED`, `PROCESSING`, `MISSING`, `SUBMITTED` hoặc `GRADED`. `PROCESSING` áp dụng khi chưa có Submission nhưng còn request đúng hạn đang xử lý; `MISSING` chỉ khi quá hạn theo giờ server, thành viên gia nhập trước hoặc đúng hạn, chưa có bài nộp và không còn request đúng hạn đang xử lý. Khi thành viên gia nhập sau hạn và chưa có Submission, trạng thái là `null`; lọc danh sách toàn cục theo thời điểm gia nhập thuộc CL-06. `serverTime` dùng cùng mốc server với tính trạng thái, không dùng đồng hồ trình duyệt.

**AS-03/04:** `POST /assignments/{id}/submission` nhận multipart đúng một trường file PDF/DOCX, tối đa 10.485.760 byte, cho Student thành viên và bài PUBLISHED. Giờ server nhận đủ file phải **trước hoặc đúng deadline**; sau hạn trả `400 DEADLINE_EXCEEDED`. Thời điểm được lưu với độ chính xác microsecond của PostgreSQL (làm tròn lên để không nhận nhầm file trễ). Nộp lần đầu trả `201`, thay file hiện hành trả `200`, cả hai trả `id`, `originalFileName`, `submittedAt`, `score`, `feedback`. `submittedAt` là thời điểm nhận đủ, kể cả khi lưu xong sau hạn. Thành viên và Assignment được khóa trong giao dịch; file mới được thu hồi khi transaction rollback, file cũ được thu hồi sau commit thành công.

**AS-06:** `GET /assignments/{id}/submissions` chỉ dành cho Teacher chủ lớp; trả mảng `{id, username, displayName, joinedAt, status, submissionId, filename, submittedAt}` của thành viên hiện tại có `joinedAt <= deadline` hiện hành. `status` dùng quy tắc AS-05; ba trường file là `null` nếu chưa có bài, và không trả đường dẫn lưu trữ. Assignment chưa có deadline trả danh sách rỗng. `GET /submissions/{id}/download` trả file hiện hành cho Teacher chủ lớp hoặc Student thành viên tải bài của mình. Không có token trả 401; người khác trả 403. Lọc danh sách toàn cục thuộc CL-06, chấm điểm thuộc AS-07/08.

**AS-07/08:** `GET /submissions/{id}/download` kèm header `X-Submission-File-Version` là mã SHA-256 của định danh lưu trữ nội bộ của đúng file được trả, không phải đường dẫn và không phụ thuộc tên file. Mã đổi sau mỗi lần thay file. Teacher tải file và gửi lại đúng mã nhận từ response trong `PUT /submissions/{id}/grade` với JSON `{ "fileVersion": "<mã nhận khi tải>", "score": 7.12, "feedback": "..." }`; feedback tùy chọn, tối đa 5.000 ký tự. Chỉ chấm lần đầu sau Deadline; sau khi chấm có thể gọi lại cùng endpoint để ghi đè điểm/nhận xét hiện hành, kể cả điểm `0`. Response là `{submissionId, score, feedback, gradedAt}`; tại hoặc trước Deadline trả `400 GRADING_NOT_OPEN` khi không có lượt đúng hạn đang xử lý. Điểm 0–10, tối đa hai chữ số thập phân; yêu cầu sai điểm, mã file hoặc feedback trả `400 VALIDATION_ERROR` với `fieldErrors`, thiếu quyền trả 401/403, không có Submission trả 404. Nếu còn lượt nộp đúng hạn đang xử lý trả `409 SUBMISSION_PROCESSING`; file đã đổi trả `409 SUBMISSION_CHANGED`. Danh sách Teacher bổ sung `onTimeProcessing`, `score`, `feedback`, `gradedAt`; trạng thái của Student và `ownSubmission` phản ánh điểm, nhận xét, thời điểm chấm hiện hành của chính mình. Không lộ định danh hay đường dẫn lưu trữ trong API.

### LP — progress (teacher of class only)

`LP-01` implementation (browser acceptance PASS): `GET /classes/{classId}/progress?type=quiz&id={quizId}` returns `{ item: { id, classId, title, type: "quiz", deadline }, serverTime, students: [...] }`. Each row contains `studentId`, `username`, `displayName`, `joinedAt`, `status`, `attemptId`, `score`, `effectiveEndTime`, `submittedAt`; nullable fields remain null. Only the Teacher class owner can read it (`401` unauthenticated, `403` other Teachers/Students). Missing classes and missing/draft/quizzes outside the selected class return `404`; missing/invalid selection returns `400`. Authorization precedes roster/attempt access. No credentials or question/answer details are returned.

The roster includes current members with `joinedAt <= currentDeadline` (inclusive), ordered by joined time and Student ID. It uses the existing Quiz status policy: `NOT_STARTED`, `IN_PROGRESS`, `SUBMITTED`, `EXPIRED`; only Submitted has a score, including zero. Teacher reads invoke the existing locked auto-submit path after EET + 5 seconds and completion of timely in-flight requests. Until the attempt is actually finalized it remains In Progress. Reopening/extension uses the current deadline for eligibility. Empty eligible rosters return `students: []`.

The statistics and Assignment progress endpoint below remain planned for LP-02/03/04; their case acceptance is separate from LP-01. The current frontend retains the existing Assignment API path and populates existing cards from the returned Quiz roster.

| Method | Path | Summary |
| :--- | :--- | :--- |
| GET | `/classes/{id}/progress?type=quiz&id={quizId}` | LP-01 + LP-03/04 stats |
| GET | `/classes/{id}/progress?type=assignment&id={assignmentId}` | LP-02 + LP-03/04 stats |

Stats response: `{ eligible: N, completed: X, incomplete: Y, graded?: X, submitted?: Y, average, max, min }` — average/max/min are `null` when nothing scored (LP-04, §11 case 12 → UI shows "—").
