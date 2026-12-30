# LearnClass — REST API Contract (Spec.md §10.2, Baseline v2.0) — FROZEN for all members

Base path: `/api/v1` (backend context-path). Content type `application/json`, except uploads (`multipart/form-data`) and downloads (`application/octet-stream`). Đặc tả tiêu thụ API, bộ đón chặn JWT và máy trạng thái phía trình duyệt đối chiếu tại [docs/frontend/technical-spec.md](frontend/technical-spec.md).

Thiết kế bổ sung STAB-06 và Phần B (Wave 0) nằm ở nửa sau tài liệu để giữ nguyên lịch sử hợp đồng. **Mốc bàn giao tuần 16 (`REL-01.03`, 28/12/2026):** toàn bộ API MVP + STAB (`STAB-09`/`STAB-10`) + Wave 1 (`LP-02..04`) + Wave 3 (`G08` Hide lớp & Notifications mở rộng) đều đã được triển khai, kiểm chứng và đối chiếu với mã nguồn (xem mục đối chiếu cuối tài liệu). **Cập nhật 29/12/2026:** phần Conventions và các bảng endpoint bên dưới đã gồm thay đổi của `25f555f` và đợt khắc phục audit `SUP-01..23`. Các mục STAB-06 ở nửa sau ghi “chưa triển khai” hoặc “chưa là API đang chạy” là trạng thái tại ngày lập, không phải hiện trạng.

## Conventions (binding, Spec §10.2)

- Success: `200 OK` / `201 Created` / `204 No Content`. `DELETE` không dùng chung một mã: xem [bảng dưới](#mã-thành-công-của-delete).
- `400` validation / bad file / `DEADLINE_EXCEEDED` · `401` missing/expired/revoked JWT · `403` wrong role or not class owner/member · `404` not found · `409` business lock (CL-04/CL-05, QZ-11, AS-09/AS-10, §11 races) · `413` file > 10 MB. Mã lỗi đầy đủ ở [bảng dưới](#bảng-mã-lỗi-chuẩn).
- **Kiểu JSON** (`KT-015`): giá trị phải đúng kiểu; server không đổi số hoặc boolean thành chuỗi, chuỗi thành số hoặc boolean. `deadline` trong JSON là chuỗi ISO-8601 (`2030-01-01T10:00:00Z`), không nhận epoch; muốn bỏ trống thì gửi `null`, không gửi `""`. Sai kiểu trả `400 BAD_REQUEST`.
- **Chuỗi** (`KT-007`, `KT-008`): trim hai đầu trước khi kiểm và lưu; `description`, `instructions`, `feedback` chỉ có khoảng trắng được lưu `null`. Ký tự NUL (`\u0000`) trong JSON hoặc multipart trả `400 VALIDATION_ERROR` kèm tên trường (ví dụ `questions[0].options[1].content`); xuống dòng và tab được giữ.
- `deadline` ngoài năm 1–9999 (UTC) trả `400 VALIDATION_ERROR` ở trường `deadline` (`KT-007`).
- Quiz and Assignment `deadline` inputs are normalized to PostgreSQL microsecond precision (sub-microsecond digits truncated) before comparison or persistence. Create/update responses return that normalized deadline, so reusing an unchanged API value after the first attempt/submission does not produce a false deadline conflict.
- **Một Backend cho mỗi database** (`KT-013`, Spec §10.1): trạng thái request lưu/nộp Quiz và nộp file đang xử lý nằm trong bộ nhớ của một JVM (`QuizAttemptInFlightTracker`, `SubmissionProcessingRegistry`). Chạy từ hai Backend thì các cam kết về ân hạn, `PROCESSING`, `onTimeProcessing`, mở chi tiết kết quả và `409` khi chấm (`QZ-07`, `QZ-10`, `AS-07`) không còn đúng.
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

#### Bảng mã lỗi chuẩn

Mọi lỗi dùng body thống nhất ở trên và luôn là JSON, kể cả khi client gửi `Accept` khác. Nguồn: `GlobalExceptionHandler` và bộ lọc xác thực.

| HTTP | `errorCode` | Khi nào |
|---|---|---|
| `400` | `VALIDATION_ERROR` | Trường, tham số hoặc part multipart sai hay thiếu; file sai định dạng (`fieldErrors`) |
| `400` | `BAD_REQUEST` | JSON hoặc multipart không đọc được, hoặc JSON sai kiểu dữ liệu (`KT-015`) |
| `400` | `DEADLINE_EXCEEDED`, `GRADING_NOT_OPEN`, `INVALID_ANSWER` | Quy tắc thời hạn, chấm bài, đáp án |
| `401` | `UNAUTHORIZED` | Thiếu JWT, JWT hỏng, hết hạn hoặc đã thu hồi |
| `401` | `AUTH_INVALID` | Sai username hoặc mật khẩu ở `/auth/login` |
| `403` | `FORBIDDEN` | Sai vai trò, không phải chủ lớp hoặc thành viên |
| `404` | `NOT_FOUND` | Không có tài nguyên hoặc đường dẫn |
| `405` | `METHOD_NOT_ALLOWED` | Đường dẫn có thật nhưng không nhận method này |
| `406` | `NOT_ACCEPTABLE` | Không trả được định dạng trong `Accept` |
| `409` | `CONFLICT` hoặc mã nghiệp vụ (`CLASS_NOT_EMPTY`, `MEMBER_HAS_ACTIVITY`, `QUIZ_LOCKED`, `SUBMISSION_CHANGED`…) | Khóa nghiệp vụ hoặc xung đột đồng thời, gồm dòng vừa bị transaction khác sửa hoặc xóa (`KT-001`) |
| `413` | `PAYLOAD_TOO_LARGE` | File trên 10 MB hoặc request trên 12 MB. Server đọc bỏ tối đa 100 MB (`max-swallow-size`) để client nhận được `413`; body lớn hơn mức đó bị ngắt kết nối |
| `415` | `UNSUPPORTED_MEDIA_TYPE` | `Content-Type` không được hỗ trợ |
| `500` | `STORAGE_ERROR` | Ghi file lên đĩa thất bại (`SUP-12`) |
| `500` | `INTERNAL_ERROR` | Lỗi chưa lường trước |
| `503` | `SERVICE_UNAVAILABLE` | Database không phục vụ được, kể cả khi đang kiểm JWT (`SUP-23`, `KD-06`): chỉ áp dụng cho lỗi hạ tầng/tạm thời (`DataAccessResourceFailureException`, `TransientDataAccessException`, `CannotCreateTransactionException` hoặc `TransactionSystemException`/`JpaSystemException`/`PersistenceException` do lỗi kết nối/ngắt DB); lỗi lập trình SQL không tạm thời (`BadSqlGrammarException`, `InvalidDataAccessApiUsageException`, `IncorrectResultSizeDataAccessException`...) trả `500 INTERNAL_ERROR`; xung đột ghi (`OptimisticLockingFailureException`) trả `409 CONFLICT` (`KT-001`). Client **không** được coi là hết phiên: giữ JWT và cho thử lại |

#### Mã thành công của `DELETE`

| Endpoint | Mã | Body |
|---|---|---|
| `DELETE /documents/{id}` | `200 OK` | Rỗng |
| `DELETE /classes/{id}`, `DELETE /classes/{id}/members/{studentId}` | `200 OK` | `{ "message": "…" }` |
| `DELETE /quizzes/{id}`, `DELETE /assignments/{id}`, `DELETE /classes/{id}/hide` | `204 No Content` | Không có |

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

**Quy tắc mật khẩu mới** (`/auth/register`, `/users/me/password`): 6–72 ký tự, **không quá 72 byte UTF-8**, không có khoảng trắng ở đầu hoặc cuối. BCrypt chỉ dùng 72 byte đầu, nên mật khẩu có dấu hoặc emoji có thể vượt giới hạn dù chưa tới 72 ký tự. Vi phạm trả `400 VALIDATION_ERROR` (`SUP-21`). Đăng nhập không áp quy tắc này.

### CL — classes
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes` | CL-02 list (`?includeHidden=false\|true`, mặc định `false`, có `boolean hidden`); CL-01 create (teacher only) → `joinCode` (`hidden: false`) |
| POST/DELETE | `/classes/{id}/hide` | G08 ẩn / bỏ ẩn lớp cá nhân (idempotent, trả `204 No Content`; không thu hồi quyền `/classes/{id}`) |
| GET/PUT/DELETE | `/classes/{id}` | CL-02 detail+edit (`ClassResponse` có `hidden`, `ClassDetailResponse` giữ nguyên baseline); PUT khóa dòng `classes` trước khi kiểm quyền và sửa, nên đua với DELETE trả `404` (`KT-001`); CL-05 delete (empty-only → `200 OK`, còn dữ liệu → `409 CLASS_NOT_EMPTY`) |
| POST | `/classes/join` | CL-03 join by code (student; uppercase-normalized; idempotent via UNIQUE) → `200 OK`, xem [response](#response-post-classesjoin) |
| POST | `/classes/{id}/leave` | CL-04 student leaves (409 if has attempt/submission) |
| GET | `/classes/{id}/members` | CL-02 teacher only — students get 403 (U-14) |
| DELETE | `/classes/{id}/members/{studentId}` | CL-04 remove member (same 409 rule) |

#### Response `POST /classes/join`

Request `{ "joinCode": "ABC123" }`. Trả `200 OK` cho cả lần tham gia đầu và lần gửi lặp:

```json
{
  "id": 12,
  "name": "Algorithms",
  "description": "Week 1 to 15",
  "joinCode": "ABC123",
  "teacherId": 3,
  "createdAt": "2026-12-01T02:00:00Z",
  "joinedAt": "2026-12-29T09:15:30.123456Z",
  "alreadyJoined": false,
  "hidden": false
}
```

| Trường | Kiểu | Ý nghĩa |
|---|---|---|
| `id`, `name`, `description` | number, string, string hoặc `null` | Thông tin lớp |
| `joinCode` | string | Mã đã chuẩn hóa chữ in hoa |
| `teacherId` | number | Teacher chủ lớp |
| `createdAt` | timestamp UTC | Thời điểm tạo lớp |
| `joinedAt` | timestamp UTC | Giờ DB lúc tạo membership; gửi lặp trả đúng giá trị gốc |
| `alreadyJoined` | boolean | `false`: request này vừa tạo membership. `true`: đã là thành viên từ trước (`SUP-09`) |
| `hidden` | boolean | Trạng thái ẩn hiện tại của lớp đối với chính Student gọi API (`KD-10`); luôn `false` khi `alreadyJoined: false` |

- `alreadyJoined: false`: dòng ẩn cũ trong `user_hidden_class` (nếu còn) bị xóa cùng transaction, nên lớp hiện ở Active; Teacher nhận thông báo `CLASS_MEMBER_JOINED`.
- `alreadyJoined: true`: không ghi dữ liệu, không tạo thông báo, trạng thái Hidden giữ nguyên.
- Hai request đồng thời tạo đúng một membership và chỉ một response có `alreadyJoined: false`.
- Lỗi: `400 VALIDATION_ERROR` (mã sai định dạng), `403 FORBIDDEN` (Teacher), `404 NOT_FOUND` (không có mã).

### DOC — documents (teacher-owner write; member read; JWT-gated download §5.3)
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET/POST | `/classes/{id}/documents` | DOC-02 list; DOC-01 upload (multipart, pdf/docx/txt ≤10MB) |
| PUT/DELETE | `/documents/{id}` | DOC-04 edit/replace file (atomic, old file kept on failure); DOC-05 delete + purge file (`200 OK`, body rỗng) |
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
| GET/PUT | `/quizzes/{id}/questions` | QZ-02 owner reads/bulk-edits questions (4 options, exactly 1 correct); PUT locked after first attempt |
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

`PUT /quizzes/{id}` is Teacher class-owner only and acquires the same Quiz row lock as start, question edits, and delete (`QZ-11`). With 0 attempts, all metadata (`title`, `description`, `deadline`, `timeLimit`, `shuffleQuestions`, `shuffleOptions`) and questions remain editable, including after the deadline. `DRAFT` requires only `title` (3–200 chars); `PUBLISHED` must retain a non-null deadline and time limit (1–180). Its deadline may stay unchanged even when it has passed; a changed deadline must be in the future, otherwise `400 VALIDATION_ERROR` on `deadline` and nothing is saved (`KT-006`). The comparison uses microsecond precision. Publish still requires a future deadline.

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

**AS-06:** `GET /assignments/{id}/submissions` chỉ dành cho Teacher chủ lớp; trả mảng `{id, username, displayName, joinedAt, status, submissionId, filename, submittedAt, onTimeProcessing, score, feedback, gradedAt, fileVersion}` của thành viên hiện tại có `joinedAt <= deadline` hiện hành. `status` dùng quy tắc AS-05; các trường bài nộp (`submissionId`, `filename`, `submittedAt`, `fileVersion`) là `null` nếu chưa có bài, và không trả đường dẫn lưu trữ. `fileVersion` (`string | null`) là mã SHA-256 64 ký tự hex nội bộ khớp `X-Submission-File-Version` giúp Teacher chấm và sửa điểm trực tiếp sau khi mở/tải lại trang mà không bắt buộc tải lại file. Assignment chưa có deadline trả danh sách rỗng. `GET /submissions/{id}/download` trả file hiện hành cho Teacher chủ lớp hoặc Student thành viên tải bài của mình. Không có token trả 401; người khác trả 403. Lọc danh sách toàn cục thuộc CL-06, chấm điểm thuộc AS-07/08.

**AS-07/08:** `GET /submissions/{id}/download` vẫn giữ header `X-Submission-File-Version` (tương thích ngược) và `GET /assignments/{id}/submissions` trả trường `fileVersion` — đều là mã SHA-256 của định danh lưu trữ nội bộ của đúng file hiện hành, không phải đường dẫn và không phụ thuộc tên file. Mã đổi sau mỗi lần thay file. Teacher gửi `fileVersion` nhận được trong `PUT /submissions/{id}/grade` với JSON `{ "fileVersion": "<mã 64-hex>", "score": 7.12, "feedback": "..." }` để chấm lần đầu hoặc sửa điểm trực tiếp (không bắt buộc tải lại file sau mỗi lần mở trang); feedback tùy chọn, được trim rồi kiểm tối đa 5.000 ký tự, chỉ có khoảng trắng thì lưu `null` (`KT-008`). Chỉ chấm lần đầu sau Deadline; sau khi chấm có thể gọi lại cùng endpoint để ghi đè điểm/nhận xét hiện hành, kể cả điểm `0`. Response là `{submissionId, score, feedback, gradedAt}`; tại hoặc trước Deadline trả `400 GRADING_NOT_OPEN` khi không có lượt đúng hạn đang xử lý. Điểm 0–10, tối đa hai chữ số thập phân; yêu cầu sai điểm, mã file hoặc feedback trả `400 VALIDATION_ERROR` với `fieldErrors`, thiếu quyền trả 401/403, không có Submission trả 404. Nếu còn lượt nộp đúng hạn đang xử lý trả `409 SUBMISSION_PROCESSING`; file đã đổi trả `409 SUBMISSION_CHANGED`. Danh sách Teacher bổ sung `onTimeProcessing`, `score`, `feedback`, `gradedAt`, `fileVersion`; trạng thái của Student và `ownSubmission` phản ánh điểm, nhận xét, thời điểm chấm hiện hành của chính mình. Không lộ định danh hay đường dẫn lưu trữ trong API.

### LP — progress (teacher of class only)

**Trạng thái hiện hành (28/12/2026):** Toàn bộ `LP-01` (`type=quiz`), `LP-02` (`type=assignment`), `LP-03` & `LP-04` (`stats` tính tại server) đã triển khai hoàn chỉnh trong `com.learnclass.progress` (`ProgressController`, `ProgressStatsCalculator`) và đã chốt Đạt Wave 1 (`4e8e83d`) cùng `QA-01`/`QA-02`.

| Method | Path | Summary |
| :--- | :--- | :--- |
| GET | `/classes/{classId}/progress?type=quiz&id={quizId}` | `LP-01` roster + `LP-03/04` server stats |
| GET | `/classes/{classId}/progress?type=assignment&id={assignmentId}` | `LP-02` roster + `LP-03/04` server stats |

**Quyền & kiểm lỗi dùng chung (`type=quiz` và `type=assignment`):**
- Chỉ Teacher chủ lớp (`401` chưa đăng nhập, `403` Teacher khác hoặc Student). Kiểm quyền lớp trước khi truy vấn item/roster/attempt/submission.
- Thiếu hoặc sai `type` (khác `quiz`/`assignment`) hoặc thiếu `id` trả `400 VALIDATION_ERROR` kèm `fieldErrors`.
- Lớp không tồn tại, hoặc Quiz/Assignment không tồn tại, đang `DRAFT`, hoặc không thuộc `classId` trả `404 NOT_FOUND`. Không trả dữ liệu câu hỏi/đáp án, thông tin xác thực hay `storedFilePath`.
- Roster luôn chỉ gồm thành viên hiện tại của lớp có `joinedAt <= currentDeadline` (`EligibilityPolicy`), sắp xếp tăng dần theo `joinedAt`, tie-break `studentId` tăng dần. Danh sách đủ điều kiện rỗng trả `students: []` và `stats.eligible = 0`.

**Schema JSON hợp nhất (`LP-01..04`):**

```json
{
  "item": {
    "id": 10,
    "classId": 2,
    "title": "Midterm Essay",
    "type": "quiz | assignment",
    "deadline": "2026-12-30T12:00:00Z"
  },
  "serverTime": "2026-12-27T12:00:00Z",
  "stats": {
    "eligible": 10,
    "completed": 6,
    "incomplete": 4,
    "submitted": 6,
    "graded": 2,
    "average": 4.00,
    "max": 8.00,
    "min": 0.00
  },
  "students": []
}
```

- **`stats` (`LP-03` & `LP-04` — tính tại Backend làm nguồn sự thật duy nhất):**
  - `eligible`: số học sinh trong `students` (`joinedAt <= currentDeadline`).
  - `completed`:
    - `type=quiz`: số học sinh có `status == "SUBMITTED"` (không tính `IN_PROGRESS` hay đang chờ tự thu).
    - `type=assignment`: số học sinh đã có `Submission` đã lưu (`status == "SUBMITTED" || status == "GRADED"`); lượt nộp đầu đang xử lý (`onTimeProcessing == true` và chưa có `Submission`) **chưa** tính vào `completed`/`submitted`.
  - `incomplete`: `eligible - completed`.
  - `submitted` & `graded`: với `type=assignment`, `submitted == completed` (tổng số đã nộp đã lưu) và `graded` là số bài `status == "GRADED"` (`score != null`); với `type=quiz`, cả hai trường để `null`.
  - `average`, `max`, `min`: chỉ tính trên tập điểm đã chốt (`SUBMITTED` của Quiz; `GRADED` của Assignment — **bao gồm điểm `0`**). `average` dùng `BigDecimal` chia với `RoundingMode.HALF_UP` làm tròn 2 chữ số thập phân. Khi tập điểm rỗng, cả ba trả `null` (UI hiển thị `"—"`).
- **Phần tử `students[]` cho `type=quiz` (`LP-01` — giữ tương thích ngược 100%):**
  `{ studentId, username, displayName, joinedAt, status, attemptId, score, effectiveEndTime, submittedAt }`.
  - `status`: `NOT_STARTED` | `IN_PROGRESS` | `SUBMITTED` | `EXPIRED` (gọi đường khóa auto-submit hiện có sau `EET + 5s`).
- **Phần tử `students[]` cho `type=assignment` (`LP-02`):**
  `{ studentId, username, displayName, joinedAt, status, submissionId, submittedAt, onTimeProcessing, score, feedback, gradedAt }`.
  - `status`: `NOT_SUBMITTED` | `PROCESSING` | `SUBMITTED` | `GRADED` | `MISSING` theo `AssignmentStudentStatus` & `SubmissionProcessingRegistry` (dùng cùng nguồn dữ liệu với `AS-06`/`AS-07`/`AS-08`, không trả `storedFilePath` hay `fileVersion` nếu không cần).
  - Các trường bài nộp/điểm là `null` khi chưa nộp hoặc chưa chấm; điểm `0` giữ nguyên `0.00` (khác `null`).



## STAB-06.01 — Hợp đồng mục tiêu cho nguồn dữ liệu và Publish

Ngày09/12/2026; đối chiếu Spec STAB §4–5, §7.3, AC-STAB-08, AC-AS-GLOBAL-01, AC-STAB-11 và GATE-STAB-06-01. Đây là thiết kế cho các bước phụ thuộc, chưa đổi API đang chạy. Quyết định dùng chung và cách migration được trình ở STAB-06.02 trước khi viết schema phụ thuộc.

### 1. Nguồn hiện hành, quyền và phần cần bổ sung

| Nguồn REST hiện hành | DTO hiện có và dữ liệu cần dùng | Quyền được thực thi ở server | Bổ sung mục tiêu |
|---|---|---|---|
| GET /classes | id, name, teacherId; joinCode chỉ theo quyền hiện hành | Teacher: lớp sở hữu; Student: lớp đang tham gia | Dùng làm danh sách/filter lớp; không tải toàn bộ lớp hệ thống |
| GET /classes/{classId}/quizzes | QuizResponse: id/classId/title/status/deadline/createdAt/serverTime; questionCount, timeLimit; attemptCount/isLocked của Teacher; studentStatus/attemptId/score/effectiveEndTime của Student | Owner thấy Draft/Published; Student member chỉ Published và EligibilityPolicy(joinedAt, currentDeadline) | publishedAt: timestamp UTC hoặc null, chỉ đọc |
| GET /classes/{classId}/assignments | AssignmentResponse: id/classId/title/status/deadline/createdAt/serverTime/attachmentOriginalName/attachmentSize; studentStatus và ownSubmission | Owner thấy Draft/Published; Student member chỉ Published; bài không thuộc diện phải làm vẫn có thể đọc, studentStatus=null | publishedAt: timestamp UTC hoặc null, chỉ đọc |
| GET /classes/{classId}/documents | id/classId/title/description/originalFileName/fileType/contentType/fileSize/createdAt/updatedAt | Owner hoặc Student member; ngoài lớp403 | Không cần trường Publish; ngày đăng là createdAt |

Đối chứng nguồn: ClassService/ClassListItemResponse, QuizService.listByClass/QuizResponse, AssignmentService.listDrafts/studentResponse/AssignmentResponse, DocumentService/DocumentResponse và EligibilityPolicy. GET danh sách Quiz/Assignment có ngữ nghĩa khác nhau với Student vào muộn: không tự áp bộ lọc Quiz lên Assignment. Bằng chứng API thực trước thiết kế nằm ở evidence/STAB-06/step01: Student Snew không thấy Quiz đã đóng trước lúc join, vẫn thấy Assignment Published tương ứng với studentStatus=null; tài khoản ngoài lớp bị403.

Giữ nguyên401/403/404, thời gian server và các endpoint chi tiết/file/đáp án hiện hành. Client không tải dữ liệu ngoài quyền rồi mới lọc; việc bỏ Draft khỏi Stream của Teacher là lựa chọn nội dung trên dữ liệu owner được quyền đọc, không thay kiểm quyền backend. Không thêm roster hoặc đáp án Quiz vào DTO global/Stream.

### 2. publishedAt, legacy và đồng hồ

- QuizResponse và AssignmentResponse mục tiêu thêm đúng một trường chỉ đọc `publishedAt: string | null`, ánh xạ quiz.published_at/assignment.published_at TIMESTAMPTZ nullable. Những trường hiện có giữ tên, ý nghĩa, null và cấu trúc; ownSubmission.score=0 vẫn là0, không bị coi chưa chấm.
- Bản Draft có publishedAt=null. Lần DRAFT→PUBLISHED thành công đầu tiên lấy giờ server UTC sau kiểm điều kiện, cùng transaction/khóa bản ghi với chuyển trạng thái; chuẩn hóa tới microsecond trước save/response. Request không đặt/ghi đè publishedAt. Publish lỗi/rollback giữ nguyên; gửi lại Publish trả409 như hiện hành, không đổi thời điểm đã lưu.
- Sửa Title/Description/Deadline, gia hạn hoặc sửa điểm không đổi publishedAt. Không lấy Deadline/updatedAt/gradedAt làm giờ giao bài. Bổ sung writer/JPA/DTO phải đi cùng test Publish trước khi nghiệm thu Stream; schema/harness STAB-06 tự nó chưa chứng nhận writer đã chạy.
- Migration để toàn bộ dữ liệu cũ published_at=NULL, kể cả Published; không backfill từ createdAt hoặc Deadline, không đặt DEFAULT now(). Đây là thiếu lịch sử chính xác, không phải thời điểm Publish bằng ngày tạo.
- Stream dùng `occurredAt = publishedAt ?? createdAt` cho Quiz/Assignment Published, `timeLabel = Published` khi có publishedAt, ngược lại `Created`. Document dùng createdAt và nhãn `Posted`. DTO nguồn giữ publishedAt=null cho legacy; fallback chỉ ở projection hiển thị và không làm thay đổi DB.

### 3. Phương án đọc nhiều lớp và kiểm số request

Chọn tái sử dụng API theo lớp ở STAB-08 thay vì tạo thêm endpoint aggregate trong đợt này. Backend tiếp tục kiểm quyền ở từng request. Chỉ qua src/services; không import mock để nghiệm thu. Projection phía service của mỗi item gồm `{kind,id,classId,className,title,deadline,status,studentStatus,serverTime,target}`; Quiz giữ attemptId/score/effectiveEndTime và Teacher flags, Assignment giữ ownSubmission. className lấy từ GET /classes theo classId trả bởi server, không suy từ text route.

| Tình huống tải mới, C lớp được phép | Số GET danh sách nghiệp vụ | Giới hạn |
|---|---:|---|
| Quizzes toàn cục, All classes | 1+C | 1 GET /classes và C GET /classes/{id}/quizzes |
| Assignments toàn cục, All classes | 1+C | 1 GET /classes và C GET /classes/{id}/assignments |
| Một trang global, chọn một lớp | 2 cold; 1 khi class list của cùng account đã tải | Không gọi dữ liệu lớp khác khi chỉ cần lớp được chọn |
| Một trang global, C=0 | 1 | Không fan-out thêm request |
| Stream trong một lớp | 3, hoặc4 khi shell cần GET class detail | Documents+Quizzes+Assignments cùng classId; shell detail được đếm riêng |

Mỗi trang global chỉ lấy loại tài nguyên đang xem, không 1+2C. Fan-out tối đa4 request đồng thời; ghi C/requestCount/duration và endpoint khi nghiệm thu STAB-08/09. Nếu số lớp lớn hoặc tải không đáp ứng, trình số đo trước khi đổi hợp đồng aggregate/phân trang; không tự thêm endpoint khi chưa có bằng chứng. Retry chỉ gọi lại phần lỗi, không nhân đôi danh sách đã có.

Loading/Empty/Error phân biệt rõ: chỉ Empty khi mọi request cần cho bộ lọc hiện tại đã thành công và không có item. Lỗi một lớp không được giả thành lớp rỗng; giữ tên lớp lỗi và Retry, không trình danh sách một phần như đầy đủ. 401 đi qua dọn phiên,403 thể hiện mất quyền và đồng bộ lại class list. Không tiếp tục hiển thị dữ liệu cũ của lớp mất quyền. Dùng generation/request guard hoặc AbortController; response của account/filter cũ bị bỏ. Cache chỉ dùng trong phiên theo userId/role/classId/type, hủy/clear khi logout/401/đổi account; không dùng cache như bằng chứng membership còn hiệu lực sau F5.

### 4. Thứ tự ổn định và đích mở nội dung

- Global Quizzes/Assignments: Deadline tăng dần, null cuối; bằng Deadline thì classId tăng, cuối cùng id giảm. Filter không thay dữ liệu gốc hoặc quy tắc trạng thái theo giờ server. Thứ tự này là quy ước hiển thị, không đổi thứ tự API theo lớp.
- Stream: chỉ Documents và Quiz/Assignment Published. Sắp occurredAt giảm; khi bằng nhau dùng kind theo thứ tự DOCUMENT, QUIZ, ASSIGNMENT; cùng kind dùng id giảm. Khóa item là kind:id; hai loại có cùng id không bị gộp. Tên lớp/tài nguyên không dùng làm identity.
- Target cấu trúc: `{kind, classId, resourceId}`. Đường dẫn frontend mục tiêu: `/classes/{classId}/documents?documentId={id}`, `/classes/{classId}/quizzes?quizId={id}`, `/classes/{classId}/assignments?assignmentId={id}`. STAB-08.01/02 đã bổ sung quizId/assignmentId: kiểm lại quyền và classId trước mở đúng mục, F5 giữ mục tiêu; mở link không tự bắt đầu Quiz/nộp bài/chấm điểm. Hồi quy tích hợp STAB-08.04 chưa chạy. documentId và target từ Stream thuộc STAB-09, chưa nhận đã triển khai.
- Chỉ chọn item hiện hữu, không tự start Quiz Attempt, nộp bài, chấm điểm hoặc tải file do mở link. Teacher/Student dùng đúng view hiện có theo vai trò; Document mở metadata/Preview hiện hành, không mở rộng tính năng đọc file. Mọi API đọc chi tiết/tải file kiểm lại quyền hiện tại và đối chiếu resource.classId với classId;404/403 hoặc mất quyền hiển thị phù hợp, không hiện metadata cũ. Không chấp nhận arbitrary URL hoặc lọc quyền chỉ ở client.

### 5. Đối chứng cần bàn giao cho các bước phụ thuộc

STAB-06.03 chỉ chứng minh schema/migration/legacy. STAB-08/09 phải bổ sung và nghiệm thu DTO+writer Publish theo hợp đồng trước khi dùng giờ Publish thật; sau đó kiểm Teacher/Student/ngoài lớp, Student vào muộn, Draft/Published, điểm0/null, deep-link/F5, C=0/1/nhiều, request count, lỗi một lớp/401/403, filter/account đổi nhanh và tie-break cùng timestamp/id. Những mục này chưa có kết quả runtime trong STAB-06.01; không đánh dấu AC global/Stream Đạt từ tài liệu thiết kế.

### Triển khai đã kiểm STAB-09.01 — 11/12/2026

QuizResponse và AssignmentResponse hiện trả `publishedAt: string | null` trên các endpoint create/read/list/publish/update theo quyền đang có. JPA ánh xạ hai cột nullable đã migrate từSTAB06; Publish hợp lệ ghi giờ server UTC tới microsecond trong transaction/rowlock hiện hành, lỗi/rollback không ghi giờ. Publish lại409 và không thay thời điểm; sửa Title/Deadline hoặc chấm/sửa điểm không đổi publishedAt. Request không tự đặt trường này; legacy vẫnNULL, không backfill.

[Hồ sơ09.01](../evidence/stabilization/STAB-09/STAB-09.01/run-01/report.md):308/308backend gồm9test mới,API29/29,restart8/8,Document3/3,frontend76/76/build. Đây là nghiệmthu metadata; UIStream/documentId/sort/race còn theo09.02..04. Các phần thiết kế STAB06 phía trên là lịch sử hợp đồng; không suy chúng đã được runtime kiểm tại ngày lập.

### Trạng thái triển khai STAB-09 đã chốt — 12/12/2026

STAB-09 đã đủ4/4 GATE. Stream frontend đọc ba nguồn Documents/Quizzes/Assignments có quyền trong lớp, lọc Published cho Quiz/Assignment, dùng Published/Created/Posted đúng hợp đồng và sort occurredAt giảm, kind DOCUMENT→QUIZ→ASSIGNMENT rồi id giảm. Target documentId/quizId/assignmentId mở đúng metadata/bài; F5 giữ item, không tự Start/Submit hoặc download. Document metadata tái dùng danh sách lớp đã kiểm quyền; nút Download kiểm lại quyền bằng endpoint hiện có.

Production cold load4GET gồm1shell+3source; warm Stream3GET, Retry chỉ nguồn lỗi. Legacy/tie/race/đổi account/quyền vừa mất đã kiểm. [Hồ sơ5Word](../evidence/stabilization/STAB-09/README.md), [hồi quy04](../evidence/stabilization/STAB-09/STAB-09.04/run-01/report.md):73browser,36readback,9Publish,88frontend/build. Nguồn metadata giờ server được lưu cho bước sau; Notifications producer/consumer và AC-NOTI chưa được nhận Đạt từ STAB-09. Các mục thiết kếSTAB06 phía trên giữ lịch sử hợp đồng.

## STAB-06.02 — Hợp đồng Notifications đã duyệt

Ngày 09/12/2026; đối chứng Spec STAB §6/7.3, AC-NOTI-01..06 và TC-STAB-NOTI-01..13. **Người giao việc đã duyệt cả4mục trong chat ngày09/12/2026; ghi nhận tại evidence/stabilization/STAB-06/STAB-06.02/run-02/approval.json. Đây là hợp đồng mục tiêu, chưa là API đang chạy. Migration chỉ thửDBriêng theo06.03, không tự ápDB người dùng.** Bản trình duyệt và điểm quyết định: [proposal](../evidence/stabilization/STAB-06/STAB-06.02/run-01/decision-proposal.md). Không sửa Spec hoặc thay expected của test bằng tài liệu này.

### 1. Sự kiện, identity và ranh giới transaction

| Thao tác thành công | type | Identity nghiệp vụ | Người nhận tại thời điểm sự kiện |
|---|---|---|---|
| Upload Document mới | DOCUMENT_UPLOADED | DOCUMENT/id/CREATED/1 | Student đang là thành viên và được đọc tài liệu |
| Publish Quiz lần đầu | QUIZ_PUBLISHED | QUIZ/id/PUBLISHED/1 | Student thành viên, Published và EligibilityPolicy hiện hành |
| Publish Assignment lần đầu | ASSIGNMENT_PUBLISHED | ASSIGNMENT/id/PUBLISHED/1 | Student thành viên có quyền đọc Assignment; không áp bộ lọc Quiz cho Student vào muộn |
| Điểm Assignment null → số, kể cả 0 | ASSIGNMENT_GRADED | SUBMISSION/id/GRADE_CHANGED/gradeRevision | Chỉ chủ Submission nếu vẫn có quyền hiện hành |
| Đổi điểm Assignment khác số cũ | ASSIGNMENT_GRADE_UPDATED | SUBMISSION/id/GRADE_CHANGED/gradeRevision | Chỉ chủ Submission nếu vẫn có quyền hiện hành |

Không có sự kiện từ Draft, sửa/thay Document cũ, join, submit/replace, feedback-only, lưu cùng điểm hoặc thao tác lỗi/rollback; không có người nhận Teacher. So sánh điểm sau validation/chuẩn hóa bằng giá trị số (BigDecimal.compareTo), không so scale hoặc dùng truthiness. Mỗi thay đổi điểm thật tăng submission.grade_revision dưới cùng khóa chấm hiện hành. Null→0→8→0 tạo ba revision khác nhau; 0 và 0.00 là cùng điểm. Submission cũ giữ revision=0; lần sửa điểm cũ đầu tiên sau nâng cấp có thể là GRADE_UPDATED/revision1, không ép phải có lịch sử GRADED/revision1.

eventId là UUID server tạo; uniqueness nghiệp vụ là (sourceType, sourceId, eventFamily, sourceVersion). Notification người nhận có id riêng và UNIQUE(eventId, recipientId). Không dedup bằng filename, score, thời gian hoặc title; hai tài nguyên độc lập cùng tên/điểm/timestamp vẫn là hai event. Replay identity đã commit trả lại event/recipient đã có, không đổi payload/occurredAt/readAt và **không quét lại thành viên để bổ sung người nhận mới**. Hai request Publish vẫn theo quy tắc409 hiện hành; unique là lớp bảo vệ bổ sung.

Business write, tăng revision, event và toàn bộ recipient cùng một transaction PostgreSQL. Lỗi ghi event/recipient làm rollback cả thao tác; không nhận business thành công rồi bỏ qua lỗi notification. Không thêm queue/outbox/background job trong đợt này. Event có thể có 0 recipient để giữ identity/snapshot rỗng; không phát sinh Teacher notification.

### 2. Cutoff và snapshot người nhận

Một notification_state duy nhất có activated_at nullable và bền vững. Migration06 tạo row id=1, activated_at=NULL: **chưa bật Notifications**. Chỉ khi producer/API ở STAB-10 sẵn sàng mới bật một lần bằng giờ DB server; không dùng giờ deploy/migration06, giờ đọc trang, env tạm hoặc mỗi lần restart. Trigger bảo vệ không cho đổi/reset giá trị đã bật; không có API bật/reset công khai. Trước kích hoạt không ghi event/recipient; không backfill khi bật, xem, replay hoặc restart. Một lần sửa điểm mới sau cutoff vẫn tạo event cho bài cũ nếu đủ quyền.

Producer giữ khóa shared trên row state trong transaction; kích hoạt cập nhật row đó và chờ các transaction đang giữ khóa. Giờ event/Publish và cutoff dùng clock_timestamp() PostgreSQL, UTC/microsecond, lấy tại điểm tuyến tính hóa sau khóa/validation, trước insert và commit; không dùng timestamp từ client hoặc giờ transaction bắt đầu trước khi chờ khóa. Khi state đã bật, yêu cầu occurredAt>=activatedAt. PublishedAt vẫn được ghi cho Publish mới khi Notifications chưa bật.

Recipient là snapshot Student thành viên tại sự kiện, joinedAt<=occurredAt và đúng quyền từng loại; Draft tạo trước join nhưng Publish sau join xét thời điểm Publish. Không thêm recipient khi người khác join sau. Đề xuất **khóa class trước resource rồi submission/membership** cho các nhánh upload/Publish/chấm và join/leave/remove/delete liên quan; đọc parentId không khóa, sau đó lấy khóa và kiểm lại mọi quyền/state. Join mới ghi joinedAt bằng giờ server sau khóa class, không backdate theo transaction-start. Giữ guard fileVersion/pending/stale/deadline và không đổi quy tắc leave hiện hành. Đây là thay đổi đồng bộ dùng chung cần duyệt; source hiện tại join chưa khóa class. Phải kiểm cạnh tranh join/Publish, leave/event và lock order ở STAB-10/12; thiết kế chưa chứng minh runtime.

### 3. API mục tiêu (tiền tố /api/v1)

| API | Hợp đồng và quyền |
|---|---|
| GET /notifications?limit=20&cursor=... | JWT bắt buộc. Student chỉ đọc recipient hiện tại; limit1..100, keyset occurredAt DESC rồi notification.id DESC. Cursor opaque được parse/validate và luôn lọc lại recipient server, không cho cursor đổi account. Response {items,unreadCount,nextCursor,serverTime}. Teacher200 với items=[],unreadCount=0,nextCursor=null. |
| PATCH /notifications/{id}/read | Chỉ chính recipient là Student. Body không nhận recipientId/readAt. Server set COALESCE(read_at,clock_timestamp()); gửi lại giữ timestamp lần đầu. Đọc một mục không đổi mục khác. ID không tồn tại404; ID người khác403; chưa login401; Teacher403. |
| GET /notifications/{id}/target | Chỉ recipient; kiểm lại tồn tại, class hiện hành, membership/EligibilityPolicy và owner Submission nếu là điểm. Còn quyền200 với {kind,classId,resourceId}; bị xóa404, mất quyền403, thông báo generic không tiết lộ metadata. ID của recipient khác403. |

Item có {id,type,occurredAt,readAt,read,targetState,title,className,target}; read=readAt!=null. Mục điểm có scoreBefore/scoreAfter chỉ khi còn quyền xem bài của mình. targetState=AVAILABLE hoặc UNAVAILABLE. List kiểm quyền hiện hành; khi mất quyền/xóa thì title generic "Content unavailable", className/target/score=null; không trả snapshot riêng tư, classId, file path, câu trả lời hoặc thông tin chủ bài khác. Generic row vẫn thuộc recipient, được đọc/mark-read và được tính unread; quyền sở hữu notification không tự cấp quyền đọc target. Teacher luôn empty, không lấy mock.

Click UI gọi PATCH read cho đúng id rồi resolve GET target; read đã lưu không rollback chỉ vì target không còn. Nếu PATCH lỗi thì báo lỗi/Retry, không giả đã lưu. Target mapping theo STAB-06.01, chỉ mở đúng item; không tự start attempt/nộp/chấm/tải file. Client chỉ xây route từ kind enum và id hợp lệ server, không nhận redirect URL tùy ý. API chi tiết/download vẫn phải kiểm quyền sau resolve để chặn race mất quyền.

401 dùng quy tắc dọn phiên hiện có;403 không logout nhầm. Frontend service/cache key gồm userId,role; logout/401/đổi account xóa dữ liệu/read-state và bỏ response cũ. Phân biệt Loading/Error/Retry với Empty; không realtime, email, push, mark-all hoặc Teacher events trong đợt này.

### 4. Điểm nối và kiểm chứng còn lại

- 06.03/04 chỉ schema/migration và harness, không thêm producer/API runtime hoặc nhận AC-NOTI Đạt. Schema định nghĩa trong ERD phải được duyệt trước.
- STAB-08/09 thêm JPA/DTO/writer publishedAt và deep-link, test transaction Publish/legacy; STAB-10 thực hiện producer/revision/lock-order/cutoff và API list/read/target; STAB-11 UI; STAB-12 hồi quy trọn luồng.
- TC-NOTI01/02/03/04/07/08/11: producer/quyền/0/null và snapshot ở10/12. TC05/06:06.04 chỉ DB rollback/unique/persist, producer/restart/business phải kiểm10/12. TC09/10/12/13: endpoint ở10 rồi browser/session/target/error ở11/12. Không tính review thiết kế là các TC đã chạy.

### Trạng thái triển khai & bàn giao STAB-10 — 20/12/2026

Backend Notifications (`com.learnclass.notification`, `DbClock`, `Submission.gradeRevision` và producer gắn tại `DocumentService.upload`, `QuizService.publish`, `AssignmentService.publish`, `SubmissionGradingService.grade`) đã hoàn tất kiểm chứng **6/6 GATE của STAB-10** (dừng chờ review chốt bước cuối `STAB-10.05`) và **sẵn sàng bàn giao API thật cho `STAB-11`**:

- **Ba endpoint `/api/v1` đúng hợp đồng:** `GET /api/v1/notifications?limit=20&cursor=...` (JWT bắt buộc, `limit` `1..100`, keyset `occurred_at DESC, notification.id DESC`, cursor opaque Base64URL luôn khóa theo phiên, `{items, unreadCount, nextCursor, serverTime}`, Teacher nhận `200` rỗng), `PATCH /api/v1/notifications/{id}/read` (chỉ chính Student recipient, bỏ qua `recipientId`/`readAt` từ body, idempotent bằng `COALESCE(read_at, clock_timestamp())` kèm short-circuit khi đã đọc, `401`/`403`/`404`), và `GET /api/v1/notifications/{id}/target` (dùng chung `evaluateTargetAccess` với `list`, kiểm `STUDENT` trước DB và kiểm membership lớp trước tồn tại tài nguyên để tránh oracle, `200 {kind, classId, resourceId}` / `403` / `404` generic, masking `UNAVAILABLE` / `"Content unavailable"` / `null`, không rollback `read_at`).
- **Đồng bộ khóa, đồng hồ và tin cậy:** Thứ tự khóa `class → resource → submission/membership`, một nguồn đồng hồ PostgreSQL `clock_timestamp()` UTC microsecond (`DbClock` + `NotificationEventStore` `FOR SHARE`), transaction nguyên tử, idempotent `INSERT ... ON CONFLICT DO NOTHING` không backfill người mới join, giữ trọn guard `AS-07/08` (`fileVersion`, pending/stale, pre-deadline, `0` khác `null`) và `QZ/AS Publish` (`409`).
- **Bằng chứng & ranh giới:** [Mục lục STAB-10](../evidence/stabilization/STAB-10/README.md), [hồi quy cuối STAB-10.05](../evidence/stabilization/STAB-10/STAB-10.05/run-01/report.md), [đối chiếu hợp đồng 1-1](../evidence/stabilization/STAB-10/STAB-10.05/run-01/contract-crosscheck.json): `mvn -B -o clean verify` **348/348 Đạt** (58 suite, 0 fail/error/skip, ORM validate 14 bảng/14 repo, `HHH90003004=false`), migration 2 đường (`schema.sql` sạch vs legacy 11 bảng `de88a1c` → `V001` + regrade `7.50→8.50`) **8/8 Đạt**, live API bàn giao **8/8 Đạt**, `secretScan=PASS`. **Lưu ý vận hành & ranh giới:** DB người dùng (`learnclass-postgres`:5432 / Postgres:5433) **chưa tự migrate và chưa bật `notification_state.activated_at`**; toàn bộ `AC-NOTI-01..06` và các biến thể giao diện/trình duyệt `NOTI-09/10/11/13` thuộc phạm vi `STAB-11`/`STAB-12`, chưa được nhận Đạt từ `STAB-10`. Các mục thiết kế STAB-06 phía trên được giữ nguyên lịch sử hợp đồng.

---

## PART-B — Hợp đồng API đợt Phần B (đã triển khai)

Nguồn: [Spec Phần B](part-b/spec.md) (`PB-D-01..04`). Hợp đồng được chốt ở Wave 0 (27/12/2026) và **đã triển khai đủ ở Wave 2 và Wave 3** (`PB-01..06`, chốt tại `b83ae9a`); `LP-02..04` mô tả ở mục `### LP` phía trên.

### 1. Nguồn dữ liệu thật cho `B07`, `B09`, `B10` và `G07` (Wave 2 & Wave 3D)

Tái sử dụng các endpoint REST đã kiểm quyền ở server, theo cùng mô hình fan-out có giới hạn đồng thời (`<= 4`) + `AbortController` + phân tách lỗi từng lớp của `STAB-08`/`STAB-09`:
- **`B07` (`/documents`):** `GET /classes` → `GET /classes/{classId}/documents`; tải file qua `GET /documents/{id}/download` (JWT). Không dùng dữ liệu mock.
- **`B09` (`/home`):** `GET /classes` → fan-out `documents` + `quizzes` + `assignments`.
  - *Recent Activity* (tối đa 15 mục): dùng đúng quy tắc `publishedAt ?? createdAt` (với nhãn `Published`/`Created`/`Posted`) và tie-break của `STAB-09`; Student chỉ thấy `PUBLISHED`.
  - *Upcoming Deadlines* (tối đa 6 mục): các Quiz/Assignment `PUBLISHED` có `deadline > serverTime` (sắp xếp `deadline ASC`); với Student loại mục đã `SUBMITTED`/`GRADED`.
- **`B10` (`/results`):**
  - *Student:* tái dùng `GET /classes` → `quizzes` (lọc `studentStatus == SUBMITTED`) + `assignments` (lọc `ownSubmission != null`: `SUBMITTED` → `Awaiting grade`, `GRADED` → điểm gồm `0.00`).
  - *Teacher:* tái dùng `GET /classes` → danh sách Quiz/Assignment `PUBLISHED` → gọi `GET /classes/{classId}/progress?type=quiz|assignment&id={itemId}` (từ **Wave 1 `LP-01..04`**) để lấy chính xác `stats.completed`, `stats.eligible`, `stats.average`. Không tự tính lại công thức ở client.
- **`G11` Preview TXT/PDF:** tái dùng `GET /documents/{id}/download` qua Axios `responseType: 'blob'` (mang JWT); không mở endpoint tải file công khai không token.

### 2. `G08` — Hide lớp cá nhân (Wave 3B, phụ thuộc `V002`)

| Method | Path | Quyền & Hành vi |
| :--- | :--- | :--- |
| GET | `/classes?includeHidden=false\|true` | Mặc định `includeHidden=false`: trả danh sách lớp người dùng có quyền nhưng **loại bỏ** các lớp đã bị chính người dùng đó ẩn trong `user_hidden_class`. Khi `includeHidden=true`: trả đầy đủ kèm trường boolean `hidden` (`true`/`false`) cho từng lớp. |
| POST | `/classes/{classId}/hide` | JWT bắt buộc. Người dùng phải là Teacher chủ lớp hoặc Student thành viên của `classId` (`403` nếu ngoài quyền, `404` nếu lớp không tồn tại). Idempotent (`ON CONFLICT DO NOTHING`), trả `204 No Content`. Chỉ ảnh hưởng bản thân người gọi. |
| DELETE | `/classes/{classId}/hide` | JWT bắt buộc. Cùng kiểm quyền thành viên/chủ lớp (`403`/`404`). Xóa dòng trong `user_hidden_class` nếu có (idempotent), trả `204 No Content`. |

*Lưu ý:* Việc ẩn lớp là tùy chọn hiển thị cá nhân, **không** thu hồi quyền truy cập trực tiếp `/classes/{classId}/*`, không ẩn dữ liệu với người khác và không ngăn `CL-05` xóa lớp rỗng (`user_hidden_class.class_id` dùng `ON DELETE CASCADE`).

### 3. Notifications mở rộng — Sự kiện Teacher & `Mark all as read` (Wave 3C, phụ thuộc `V002`)

Giữ nguyên 100% quy tắc `STAB-10` (write-once `notification_state.activated_at`, `DbClock` UTC microsecond, `FOR SHARE`, thứ tự khóa `class → resource → submission/membership`, không backfill, không gửi cho actor).

- **Bổ sung 2 sự kiện cho Teacher chủ lớp:**

| Thao tác thành công | `type` | Identity nghiệp vụ `(source_type, source_id, event_family, source_version)` | `target_type` / `target_id` | Người nhận |
|---|---|---|---|---|
| Student nộp Assignment lần đầu | `ASSIGNMENT_SUBMITTED` | `SUBMISSION / submission.id / SUBMITTED / 1` | `ASSIGNMENT / assignment.id` | Teacher chủ lớp (`clazz.teacherId`) |
| Student tham gia lớp bằng Join Code | `CLASS_MEMBER_JOINED` | `CLASS_MEMBER / member.id / JOINED / 1` | `CLASS / class.id` | Teacher chủ lớp (`clazz.teacherId`) |

- **Cập nhật quyền trên 3 endpoint hiện có + thêm 1 endpoint `read-all`:**
  - `GET /api/v1/notifications?limit=20&cursor=...`: hoạt động thống nhất cho cả **Student** và **Teacher** (trả các thông báo có `recipient_id = currentUser.id`; khi chưa có trả `items: [], unreadCount: 0, nextCursor: null`).
  - `PATCH /api/v1/notifications/{id}/read`: cho phép chính recipient (cả Student hoặc Teacher). ID người khác `403`, không tồn tại `404`, chưa login `401`.
  - `GET /api/v1/notifications/{id}/target`: cho phép chính recipient (Student hoặc Teacher). Với Teacher kiểm lại quyền chủ lớp & tài nguyên đích (`ASSIGNMENT` → `/classes/{classId}/assignments?assignmentId={resourceId}` mở Submissions; `CLASS` → `/classes/{classId}/members`); nếu lớp/bài không còn trả `404` generic và masking `"Content unavailable"`.
  - **`PATCH /api/v1/notifications/read-all`** *(mới)*: JWT bắt buộc (cả Student và Teacher). Body trống (bỏ qua mọi tham số `recipientId`/`readAt` từ client). Cập nhật `UPDATE notification SET read_at = clock_timestamp() WHERE recipient_id = :currentUserId AND read_at IS NULL` trong 1 transaction. Trả `200 OK` với `{ updatedCount, unreadCount: 0, serverTime }`. Không ghi đè `read_at` của thông báo đã đọc trước đó; không ảnh hưởng tài khoản khác.

### 4. Đối chiếu hợp đồng thực tế mốc bàn giao tuần 16 (`REL-01.03` — 28/12/2026)

- **Phạm vi đối chiếu:** toàn bộ 9 controller tại `backend/src/main/java/com/learnclass/**` (`AuthController`, `UserController`, `ClassController`, `DocumentController`, `QuizController`, `QuizAttemptController`, `AssignmentController`, `ProgressController`, `NotificationController` — tổng **51 endpoint** dưới `/api/v1`).
- **Điểm làm rõ đã đồng bộ từ Wave 1–3 (`PB-01..06`):**
  - `GET /api/v1/classes?includeHidden=false|true` trả `List<ClassListItemResponse>` có trường `boolean hidden` (giữ `@JsonInclude(NON_NULL)` không lộ `joinCode` cho Student); `POST /classes` và `PUT /classes/{id}` trả `ClassResponse` có `boolean hidden`; `GET /classes/{id}` giữ nguyên `ClassDetailResponse` (không đổi hợp đồng baseline).
  - `POST /api/v1/classes/{id}/hide` và `DELETE /api/v1/classes/{id}/hide` trả `204 No Content` (idempotent); `DELETE /api/v1/classes/{id}` (`CL-05`) giữ nguyên `200 OK` kèm `{"message":"Đã xóa lớp học"}` và tự dọn `user_hidden_class` qua `ON DELETE CASCADE`.
  - `GET /api/v1/classes/{classId}/progress?type=quiz|assignment&id={itemId}` là endpoint hợp nhất duy nhất cho cả Quiz và Assignment, trả object `stats { eligible, completed, incomplete, submitted, graded, average, max, min }` tính tại server (`BigDecimal HALF_UP` scale 2).
  - `GET /notifications`, `PATCH /notifications/{id}/read`, `GET /notifications/{id}/target` và `PATCH /notifications/read-all` hoạt động thống nhất cho cả Student và Teacher; không nhận `recipientId`/`readAt` từ client.
- **Kết quả kiểm đối chiếu:** `0` sai lệch giữa hợp đồng tài liệu và runtime đã nghiệm thu (`378/378` Backend tests, `158/158` Frontend tests, `QA-01` & `QA-02` Đạt). Chi tiết lưu tại `evidence/test-logs/sprint-3-rel-01/contract-sync-audit.json`.

### 5. Đối chiếu sau đợt khắc phục audit (`SUP-01..23` & `KD-01..13` — 29/12/2026)

- **Thay đổi hợp đồng so với mốc 28/12:** thêm `alreadyJoined` (`SUP-09`) và `hidden` (`KD-10`) cho `POST /classes/join`; `406`, `415`, `500 STORAGE_ERROR`, `503 SERVICE_UNAVAILABLE` (thu hẹp chỉ bắt lỗi hạ tầng/tạm thời của DB tại `KD-06`); thiếu tham số hoặc part trả `400` thay vì `500`; request quá cỡ tới 100 MB nhận `413`; chuẩn hóa tham số MIME như `text/plain; charset=utf-8` (`KD-02`) và làm sạch `originalFileName` (`KD-09`); mật khẩu mới giới hạn 72 byte UTF-8. Không thêm hoặc bớt endpoint (giữ nguyên **51 endpoint**).
- **Kiểm chứng tại mốc này** (`d1b3eb5`): 422/422 Backend, 185/185 Frontend. Số `378/378` và `158/158` ở trên là của mốc 28/12. Bằng chứng: [evidence/supervisor-audit-remediation.md](../evidence/supervisor-audit-remediation.md).

### 6. Đối chiếu sau đợt `KT-001..025` (29/12/2026)

- **Kiểm chứng:** nhánh `fix/kt-remediation`, commit nền `957cd10` cùng thay đổi Đợt 4: **437/437** Backend, **226/226** Frontend ở 3 múi giờ. Vẫn **51 endpoint**. Đợt 4 không đổi API. Bằng chứng: [evidence/kt-remediation.md](../evidence/kt-remediation.md).
