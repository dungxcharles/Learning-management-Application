# LearnClass — REST API Contract (Spec.md §10.2, Baseline v2.0) — FROZEN for all members

Base path: `/api/v1` (backend context-path). Content type `application/json`, except uploads (`multipart/form-data`) and downloads (`application/octet-stream`).

## Conventions (binding, Spec §10.2)

- Success: `200 OK` / `201 Created`.
- `400` validation / bad file / `DEADLINE_EXCEEDED` · `401` missing/expired/revoked JWT · `403` wrong role or not class owner/member · `404` not found · `409` business lock (CL-04/CL-05, QZ-11, AS-09/AS-10, §11 races) · `413` file > 10 MB.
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

`POST /classes/{id}/quizzes` is owner-only (acquires `PESSIMISTIC_WRITE` lock on `classes` per `CL-05.02`). It accepts JSON `{ title, description?, deadline?, timeLimit?, shuffleQuestions?, shuffleOptions? }`: only `title` (3–200 chars after trim) is required for `DRAFT`; `description` (≤ 5,000 chars) and `timeLimit` (1–180 minutes when provided) are validated, and `shuffleQuestions`/`shuffleOptions` default to `false`. On `201 Created`, it returns `{ id, classId, title, description, status: "DRAFT", deadline, timeLimit, shuffleQuestions, shuffleOptions, questionCount, createdAt }`.

`GET /classes/{id}/quizzes` returns the class's quizzes ordered by `createdAt DESC, id DESC`. The class owner sees both `DRAFT` and `PUBLISHED` quizzes enriched with `attemptCount`, `isLocked` (`attemptCount > 0`), and `serverTime` (single grouped query); enrolled Student members see only `PUBLISHED` quizzes enriched with their own attempt summary (`studentStatus`: `NOT_STARTED` | `IN_PROGRESS` | `SUBMITTED` | `EXPIRED`, `attemptId`, `score`, `effectiveEndTime`, `serverTime` via a single batch query). Unauthenticated requests return `401`, non-members/other Teachers receive `403`, and missing classes return `404`. Per `CL-06` (§5.5, U-08), a Student's list also hides `PUBLISHED` quizzes whose `deadline` is before that Student's `joined_at` (`joined_at <= deadline` stays eligible, so a Student who joined before the deadline keeps seeing the closed quiz).

`GET /quizzes/{id}` returns the same role-enriched `QuizResponse` for the class owner (`DRAFT` and `PUBLISHED`) or an enrolled Student member (`PUBLISHED` only; opening a `DRAFT` quiz as a Student returns `404`). Non-members/other Teachers receive `403`, unauthenticated requests return `401`, and missing quizzes return `404`. Per `CL-06` (§5.5), a Student member whose `joined_at` is after the quiz `deadline` receives `403 QUIZ_NOT_ELIGIBLE` with the same errorCode/message as `POST /quizzes/{id}/attempts`, so direct links cannot bypass the list filter.

`PUT /quizzes/{id}` updates quiz metadata (`title`, `description`, `deadline`, `timeLimit`, `shuffleQuestions`, `shuffleOptions`) for the Teacher class owner when unlocked (0 attempts; returns `409 QUIZ_LOCKED` if ≥ 1 attempt exists, with partial locked edits/extensions handled in `QZ-11`). On `DRAFT`, only `title` (3–200 chars) is required; on unlocked `PUBLISHED`, future `deadline` and `timeLimit` (1–180) remain required. Returns `200 OK` with `QuizResponse` (including `questionCount`).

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
| POST | `/assignments/{id}/submission` | AS-03/04 upload/replace (multipart pdf/docx ≤10MB, before deadline; atomic replace) |
| GET | `/assignments/{id}/submissions` | AS-06 teacher list (eligible students + statuses) |
| GET | `/submissions/{id}/download` | §11 case 11: student may download ONLY own submission, else 403 |
| PUT | `/submissions/{id}/grade` | AS-07/08 grade (score 0–10 2dp + feedback); only after deadline & only if submitted |

### LP — progress (teacher of class only)
| Method | Path | Summary |
| :--- | :--- | :--- |
| GET | `/classes/{id}/progress?type=quiz&id={quizId}` | LP-01 + LP-03/04 stats |
| GET | `/classes/{id}/progress?type=assignment&id={assignmentId}` | LP-02 + LP-03/04 stats |

Stats response: `{ eligible: N, completed: X, incomplete: Y, graded?: X, submitted?: Y, average, max, min }` — average/max/min are `null` when nothing scored (LP-04, §11 case 12 → UI shows "—").
