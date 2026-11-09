# CURRENT.md — Live Agent Work Tracker

**Purpose:** this file is the shared memory of the project. It records what agents have *done and decided* — not a diff of files. Any agent (or human) starting work must read this file first, and must append a new dated entry at the bottom describing its own work **in prose**: goal, what was done, key decisions and why, how it was verified, blockers, and the suggested next step. Do NOT write git-log-style "created/modified file X" lists here — `git log` already does that.

---

## Project snapshot (as of 2026-11-09)

- **Product:** LearnClass — teacher/student LMS web app. Single source of truth: `Spec.md` (Baseline v2.0; all § references point there). Planning method: `Skills/Plan_skill.md`; backend design follows `Skills/BE_architect.md`; security work follows `Skills/BE_Security_skill.md`.
- **Plan:** `PLAN.md` — skeleton plan with scope, repo tree, mockup workflow, and Sprint 1–3 action items.
- **UI references:** 9 demo screenshots in `docs/mockups/*.png` with screen→image mapping in `docs/mockups/README.md` (the original `demo.md` was deleted; the PNGs are canonical). Binding rule: images are layout-only references; spec wins on conflict (Spec §1.4).
- **Current state:** Phase 0 skeleton is built. No business logic exists yet. Next work is Sprint 1 (AU + CL + DOC).

## Architecture decisions taken so far (and why)

1. **One versioned monolith, not microservices.** Backend-architect skill says favor simplicity: 6-week MVP, ≤50 concurrent users (NFR-10) does not justify distributed complexity. Strict package-per-module boundaries keep the door open to split later: `com.learnclass.{config,common,user,classes,storage,document,quiz,assignment,progress}`.
2. **API under `/api/v1`** via `server.servlet.context-path` — URL versioning per architect skill; matches spec examples like `GET /api/v1/submissions/{id}/download` (§11 case 11).
3. **Schema owned by SQL, not Hibernate:** `ddl-auto: validate` + `backend/src/main/resources/schema.sql` containing all 11 tables from Spec §8.1 with every UNIQUE constraint (double-click/double-submit protection, §11 cases 1–2) and the JSONB `presentation_order` column (QZ-05). JPA entities will be written per module during sprints and must match this DDL.
4. **Docker only for PostgreSQL** (`docker-compose.yml`, postgres:16-alpine + healthcheck) per U-19/§13.2 — the apps run locally, not containerized.
5. **File storage:** uploads dir configurable (`app.storage.dir`, gitignored), files renamed to UUID on disk, 10 MB hard cap enforced both by Spring multipart limits and backend validation (§5.3, NFR-03).
6. **JWT + `token_version`** for instant revocation on logout/password change (U-12/U-20); all authorization — including file downloads — enforced in the backend filter chain (NFR-02).
7. **Frontend:** Vite + React 18 + Router + Axios, dev proxy `/api` → `localhost:8080`; shared axios client attaches the JWT and handles 401 (redirect to login) per §9.2; App.jsx documents the 10 screen groups to implement against the mockups.

## Work done by agents — narrative log

### 2026-11-09 — Planning session (Vibe agent)
- Read `Spec.md` (v2.0, 15 sections) end-to-end and `Skills/Plan_skill.md`; produced `PLAN.md` (approach, in/out scope, repo skeleton, sprint action items mapped to M1–M6, validation plan).
- Extracted the 9 base64 screenshots embedded in `demo.md` into `docs/mockups/*.png` (renamed by screen: `00-demo` … `08-progress-teacher`) and wrote `docs/mockups/README.md` with the screen→image mapping (original Vietnamese labels kept), the list of screens with no image (auth/profile/quiz editor → spec text only), the §1.4 binding rules, and later a note that `demo.md` was deleted so the PNGs are now canonical.
- After the human refactored paths (renamed `newSpec.md`→`Spec.md`, deleted `demo.md`, moved skills into `Skills/`), corrected every path reference in `PLAN.md` and `docs/mockups/README.md`; verified no stale `newSpec`/`demo.md`-as-source references remain.

### 2026-11-09 — Skeleton construction (Vibe agent, backend-architect skill)
- **Goal:** build the whole project skeleton only — no business logic.
- **Backend:** `backend/pom.xml` (Spring Boot 3.3.5, Java 17, web/security/data-jpa/validation/postgresql/jjwt 0.12.6); entry point `LearnClassApplication` with `@EnableScheduling` (needed later for the QZ-07 auto-submit job); `application.yml` (context-path `/api/v1`, env-based datasource, multipart caps 10MB/12MB, JWT + storage settings); `schema.sql` (11 tables per §8.1); module package dirs with `.gitkeep`; context-load test stub.
- **Frontend:** `frontend/` Vite scaffold (`package.json`, `vite.config.js` with `/api` proxy, `index.html` titled LearnClass, `main.jsx`, `App.jsx` route shell listing the 10 screen groups, `src/api/axios.js` shared client with JWT attach + 401 handling, `pages/` + `components/` dirs).
- **Docs:** `docs/erd.md` (Mermaid ERD of the 11 entities + §8.4 lifecycle/cleanup rules), `docs/api.md` (frozen §10.2 contract: error JSON shape, status codes, endpoint tables for AU/CL/DOC/QZ/AS/LP), `docs/tests/README.md` (test-case layout per §12 AC codes + seed data for the §12.7 demo).
- **Root:** `docker-compose.yml` (PostgreSQL 16 only).
- **PLAN.md updated:** Phase 0 checkboxes marked (skeleton, compose file, scaffolds, ERD+schema, api.md); one human step left open: each member runs `docker compose up -d`.
- **Verification:** file tree and `git status` inspected — all files present; pom.xml/package.json are standard scaffolds (no JVM/Node in this environment to machine-validate them; first `mvn compile` / `npm install` on a member machine will confirm).
- **Known limitations:** no controllers/services/entities yet (by design — that is Sprint 1+ work); `schema.sql` is not yet auto-applied at boot (`spring.sql.init.mode: never` — team to decide migration approach at kickoff).

## Next steps (suggested)

1. Sprint 1 per PLAN.md: AU (M3) + CL (M3) + storage service & DOC (M5), UI shell (M2) matched to `docs/mockups/`.
2. Decide boot-time schema application (run `schema.sql` on empty DB) — small decision, log it here when made.
3. M1 starts writing AC test cases into `docs/tests/*.md` from Spec §12.

---

## Agent log — append new entries below this line

*(Format: `### YYYY-MM-DD — <agent/task>` then prose: goal → what was done → decisions & why → verification → blockers → next step.)*
