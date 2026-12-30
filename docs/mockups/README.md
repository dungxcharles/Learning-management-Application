# UI Reference Mockups — screen → image mapping

Source: 9 screenshots extracted from `demo.md` (that file has since been deleted — **these PNGs are now the canonical UI reference**). Any agent building UI must match the corresponding image below; where an image conflicts with `Spec.md`, **the spec wins** (§1.4).

## Mapping

| File | Original label (from demo.md) | Meaning | Spec screen group (§9.1) |
| :--- | :--- | :--- | :--- |
| `00-demo.png` | *(unlabeled, under "**Demo**")* | Demo title / overview shot | — (reference only) |
| `01-class-list.png` | Màn hình danh sách lớp học | Class list screen | 3. Quản lý lớp (Teacher) / 4. Lớp học (Student) |
| `02-documents.png` | Màn hình hiển thị tài liệu lớp học | Class documents list | 5. Tài liệu (Chung) |
| `03-assignment-create-teacher.png` | Màn hình tạo bài tập cho giáo viên | Create assignment (Teacher) | 8. Assignment (Teacher) — create/edit form |
| `04-assignment-student.png` | Màn hình hiển thị bài tập cho học sinh/sinh viên | Assignment view (Student) | 9. Assignment (Student) |
| `05-quiz-take-student.png` | Màn hình làm quiz cho học sinh/sinh viên | Taking a quiz (Student) | 7. Quiz (Student) — làm bài |
| `06-grading-teacher.png` | Màn hình chấm bài tự luận cho giáo viên | Grading submissions (Teacher) | 8. Assignment (Teacher) — chấm điểm |
| `07-results-student.png` | Màn hình xem kết quả cho học sinh/sinh viên | View own results (Student) | 7. Quiz (Student) — xem điểm & chi tiết |
| `08-progress-teacher.png` | Màn hình theo dõi tiến độ học tập cho giáo viên | Learning progress (Teacher) | 10. Tiến độ (Teacher) |

## Screens with NO reference image

These must be built from the spec text (`Spec.md §9.1, §9.2`) and the ASCII wireframes in [docs/frontend/wireframes-spec.md](../frontend/wireframes-spec.md) (`WF-01..WF-26`, compiled `30/12/2026` from the approved wave specs): 0. Welcome (`WF-01`), 1. Public Auth (`WF-02..03`), 2. Profile (`WF-06`), Global workspace pages (`WF-07..12`), Class Stream & Members (`WF-14`, `WF-23`), 6. Quiz (Teacher) — list + question editor + attempts table (`WF-16..17`, `WF-19`), plus all modals/toasts/empty/loading/error states (`WF-25..26`).

## Binding rules (from Spec.md §1.4)

- Images are **layout references only** — names, scores, dates, student counts shown in them are illustrative; never hard-code them.
- **Colors are NOT taken from the images** (they are purple). Keep the current palette in `frontend/src/styles/tokens.css` (`FE-D-09`); see `docs/ui-spec.md` §6.7 for how each element of each image maps to LearnClass.
- Product display name is fixed as **LearnClass**.
- Do NOT add features (AI, discussion board, standalone student dashboard) just because an icon appears in an image. In-app Notifications and the read-only Stream tab were added later by approved specs ([STAB](../stabilization/spec.md), [Part B](../part-b/spec.md)), not because of the images.
- Target desktop ≥1280px, compatible ≥768px; Chrome/Edge/Firefox; `<label>` on every input; status badges use text + color (§9.5).

## Adding new reference images

`demo.md` no longer exists, so there is nothing to re-extract. If new screenshots are provided, drop the PNG files into this folder, add a row to the mapping table above, and note the change here.
