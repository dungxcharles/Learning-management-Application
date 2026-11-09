# LearnClass — Test Cases & Seed Data (QA: M1, from Spec.md §12)

Layout: one file per module, named after the acceptance criteria it covers. Write Given/When/Then exactly as in Spec §12; each row must cite its AC code.

```
docs/tests/
├── au.md        # AC-AU-01 … AC-AU-06   (§12.1)
├── cl.md        # AC-CL-01 … AC-CL-06   (§12.2)
├── doc.md       # AC-DOC-01 … AC-DOC-05 (§12.3)
├── qz.md        # AC-QZ-01 … AC-QZ-11   (§12.4)
├── as.md        # AC-AS-01 … AC-AS-10   (§12.5)
├── lp.md        # AC-LP-01 … AC-LP-04   (§12.6)
├── e2e-demo.md  # §12.7 end-to-end demo script (teacher + 2 students)
└── edge.md      # §11 concurrency/edge cases 1–14 + NFR checks (NFR-01…10)
```

## Seed data (for demo §12.7)

- 1 teacher account, 2 student accounts (Student A, Student B).
- 1 class with join code; A and B joined (B joins AFTER quiz A deadline to demo CL-06/LP-03).
- 1 PDF document; 1 quiz (3 questions, shuffle on, short time limit/deadline for demo); 1 assignment with DOCX attachment and a 1–2 minute deadline for the grading demo.
- Submissions: A submits PDF then replaces it before deadline; B never submits → `Missing`.
