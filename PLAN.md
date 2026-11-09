# Plan — LearnClass MVP (skeleton for the whole project)

Source of truth: `Spec.md` (Baseline v2.0 — all § references below point to this file). UI reference: the 9 demo screenshots in `docs/mockups/` (mapping in `docs/mockups/README.md`). Planning method: `Skills/Plan_skill.md` (also available: `Skills/BE_architect.md`, `Skills/BE_Security_skill.md`).

## Approach

Build **LearnClass** as one repo containing two apps: a **Spring Boot 3 + PostgreSQL** backend (Spring Security + JWT with `token_version`, all authorization enforced server-side, including file downloads) and a **React (Vite) + Router + Axios** frontend. `docker-compose.yml` provisions **only PostgreSQL** (U-19). Implement the 6 spec modules (AU, CL, DOC, QZ, AS, LP) across the 3 sprints of §15, using the 11-table schema of §8.1 and the API contract of §10.2 as the single source of truth.

## Scope

- **In:** repo skeleton (`backend/`, `frontend/`, `docs/`, `docker-compose.yml`); UI reference images in `docs/mockups/`; DB schema + ERD (§8.1); REST API list + unified error JSON/HTTP codes (§10.2); all Must requirements AU-01…LP-04; shared rules — validation (§5.1), server-time UTC deadlines with 5s grace (§5.2), secure atomic file storage 10 MB (§5.3), lock/409 rules and concurrency cases (§11); 10 screen groups + mandatory UI states (§9); 3 sprints with the §13.1 member mapping; deliverables of §13.3 (source, ERD/API doc, test cases + seed data, install guide); UI reference images workflow (see "Design Mockups" below).
- **Out (§3.3):** AI features, email verification/OAuth/password reset, multi-teacher classes, in-browser file preview, question banks, multi-file submissions, leaderboards, notifications, mobile app, full-app Docker images / cloud deploy.

## Proposed skeleton

```
Learning_Management_App/
├── docker-compose.yml                # PostgreSQL only
├── Skills/                           # agent skills: Plan_skill.md, BE_architect.md, BE_Security_skill.md
├── backend/                          # Spring Boot 3, Java 17/21, jjwt
│   └── src/main/java/com/learnclass/
│       ├── config/                   # SecurityConfig, JWT filter, CORS
│       ├── common/                   # §10.2 error format, exceptions, validation
│       ├── user/                     # AU: auth, profile, token_version
│       ├── classes/                  # CL: class, join code, membership
│       ├── storage/                  # shared secure file service (§5.3)
│       ├── document/                 # DOC
│       ├── quiz/                     # QZ: CRUD, JSONB shuffle, attempt, @Scheduled auto-submit
│       ├── assignment/               # AS: CRUD, submission, grading
│       └── progress/                 # LP: statuses + stats
│   └── resources/                    # application.yml, schema
├── frontend/                         # React + Vite + Router + Axios
│   └── src/
│       ├── api/                      # axios instance + 401/403/409 interceptors
│       ├── pages/                    # auth, profile, classes, documents, quiz, assignment, progress
│       └── components/               # layout, modal, toast, status badges
└── docs/
    ├── mockups/                      # 9 demo screenshots (PNG) + README screen->image mapping
    ├── erd.md                        # ERD from §8.1
    ├── api.md                        # REST API list per §10.2
    └── tests/                        # test cases (AC-*) + seed data
```

## Design Mockups (UI reference images)

The visual reference for the frontend is the **9 demo screenshots stored as PNGs in `docs/mockups/`** — `00-demo.png`, `01-class-list.png`, `02-documents.png`, `03-assignment-create-teacher.png`, `04-assignment-student.png`, `05-quiz-take-student.png`, `06-grading-teacher.png`, `07-results-student.png`, `08-progress-teacher.png`. (They were originally embedded in `demo.md`, which has since been deleted — **these PNGs are now the canonical source**.) The full screen→image mapping (with the original Vietnamese labels) lives in `docs/mockups/README.md`. Rules and workflow for any agent working on UI:

1. **Use the images in `docs/mockups/`** as the pixel source of truth. Screens without an image (auth, profile, quiz editor) are built from spec §9.1 text only.
2. **Follow the mapping** in `docs/mockups/README.md`: one row per screen group → image file → implementing module/owner. Every agent must be able to find the right reference from this file alone.
3. **M2 (UI lead) goes first:** analyze the images, extract layout / spacing / color / typography, and build the shared shell (app layout, navigation, modal, toast, status badges, form styles) plus empty page skeletons matching §9.1.
4. **Module developers (M3–M6)** then implement each screen to match its reference image while honoring §9.2 UI states (loading / empty / validation / 401→login / 403 / 409-refresh), §9.3–9.4 interaction standards, and §9.5 responsive + accessibility (desktop-first ≥1280px, compatible ≥768px, Chrome/Edge/Firefox, `<label>` on every input, text+color badges — never color alone).
5. **Binding rules from §1.4:** images are **layout references only** — names, scores, dates and student counts shown in them are illustrative and must not be hard-coded. The product display name is fixed as **LearnClass**. Do **not** add features (AI, bell notifications, discussion board, standalone student dashboard) just because an icon appears in an image. Where an image conflicts with the spec, **the spec wins**; record any deviation in `docs/mockups/README.md`.

## Action Items

### Phase 0 — Foundation (Sprint 1 start)

- [x] Create repo skeleton (`docker-compose.yml`, `backend/`, `frontend/`, `docs/`) — done; GitLab feature-branch + MR flow per §13.2 remains a team process
- [x] Create `docker-compose.yml` (PostgreSQL 16 + healthcheck)  
- [ ] Each member: run `docker compose up -d` and verify the connection locally
- [x] Scaffold Spring Boot 3 project (`backend/pom.xml`, `LearnClassApplication`, `application.yml`) and React+Vite app (`frontend/`) with Router/Axios
- [x] Build ERD (`docs/erd.md`) + DB schema (`backend/src/main/resources/schema.sql`) from §8.1: 11 tables, all `UNIQUE` constraints (`username`, `join_code`, `(class_id,student_id)`, `(quiz_id,student_id)`, `(attempt_id,question_id)`, `(assignment_id,student_id)`), JSONB `presentation_order`; JPA entities land with each module in Sprints 1–3
- [x] Write the REST API list doc (`docs/api.md`) per §10.2 (endpoints + error JSON + status codes) — frozen for all members
- [x] Extract the 9 demo screenshots into `docs/mockups/` and write the screen→image mapping (`docs/mockups/README.md`) — done at planning time; `demo.md` has since been removed, the PNGs are canonical
- [ ] M2: build the shared layout shell (layout, nav, modal, toast, badges, form styles) from the `docs/mockups/` references (see "Design Mockups")

### Sprint 1 — AU + CL + DOC (M3, M5; UI M2)

- [ ] Implement AU-01…06: register/login, BCrypt, JWT with `tokenVersion`, logout & change-password invalidation, profile (display name only)
- [ ] Implement CL-01…06: class CRUD, 6-char join code, join/leave/remove with CL-04 `409` re-check, empty-only class delete CL-05
- [ ] Build shared file-storage service: UUID rename, 10 MB cap, extension+MIME check (DOC: pdf/docx/txt; AS: pdf/docx), atomic replace, JWT-gated download, delete old physical file (U-16/17)
- [ ] Implement DOC-01…05 + frontend screens 1–5 (match `docs/mockups/` references)

### Sprint 2 — QZ + AS core (M4, M5)

- [ ] QZ authoring: DRAFT/PUBLISHED, 4-option questions, publish validation (QZ-01…03)
- [ ] QZ taking: 1 attempt per student (unique + transaction lock), JSONB shuffle fixed per attempt, autosave + localStorage, countdown to `min(deadline, start+limit)`, manual submit, `HALF_UP` 2-dp scoring, `@Scheduled` auto-submit on expiry (QZ-04…09)
- [ ] QZ results: hide answers until deadline for students, teacher full view, edit locks + deadline extension QZ-10…11
- [ ] AS: authoring/publish/attachment (AS-01…02), student submit/replace before deadline, `Missing` after (AS-03…05), teacher submission list + download (AS-06)
- [ ] Frontend screens 6–9 with §9.3–9.4 interactions (match `docs/mockups/` references)

### Sprint 3 — Grading, LP, hardening (M6 + all)

- [ ] AS grading AS-07/08 (only after deadline, only for submitted work) and edit locks AS-09/10
- [ ] LP-01…04: per-activity progress table, eligible = `joined_at ≤ deadline`, stats over scored work only, `"—"` vs `0` (AC-LP-04)
- [ ] Enforce §11 concurrency cases in transactions (`409` re-checks, unique constraints, 5s grace, atomic file replace)
- [ ] Apply §9.2 UI states (loading/empty/validation/401→login/403/409-refresh), responsive ≥768px, text+color badges (§9.5)

### Validation

- [ ] Visual QA: compare each of the 10 screen groups (§9.1) against its reference image in `docs/mockups/` at 1280px and 768px on Chrome/Edge/Firefox (§9.5); spec wins on any conflict (§1.4)
- [ ] Write test cases from every AC in §12 + seed data; run the §12.7 end-to-end demo script; run negative/concurrency tests (§11: double-join, double-start, 0-score, cross-URL access `403`, >10 MB `413`); performance smoke test — 50 concurrent users, API < 1.5 s, 10 MB file < 5 s (NFR-10)

## Open Questions

- None blocking. Non-blocking assumption: UI kit (Tailwind/MUI/AntD) chosen by M2 at Sprint 1 kickoff, as §13.2 allows; sprint dates follow README (Sprints at weeks 10–15, handover week 16).
