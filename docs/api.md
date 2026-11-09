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
