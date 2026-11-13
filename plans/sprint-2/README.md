# Sprint 2 — Quiz và Assignment

[Roadmap](../../PLAN.md) · [Trạng thái hiện tại](../../CURRENT.md) · [Spec](../../Spec.md)

**Đầu ra.** Teacher giao được Quiz và Assignment. Student làm được Quiz chấm tự động và nộp được file Assignment.

**Đọc theo phạm vi.** §5.2, §5.3, §5.5, §7.4–7.5, §9.3–9.4, §11 và §12.4–12.5.

Quiz và Assignment có thể triển khai song song sau khi dùng được xác thực, lớp và kho file. CL-06 nối hai luồng sau khi có các màn hình và API liên quan. Cột “Cần trước” ghi phụ thuộc trực tiếp. Vai trò phụ trách xem Spec §13.1.

| Case | Cần trước |
|---|---|
| [QZ-01 · Tạo Quiz nháp](qz-01-draft-quiz.md) | [CL-02](../sprint-1/cl-02-class-views.md), [AU-04](../sprint-1/au-04-access-control.md), [UI-01](../sprint-1/ui-01-shared-ui.md) |
| [QZ-02 · Soạn câu hỏi và lựa chọn](qz-02-quiz-questions.md) | [QZ-01](qz-01-draft-quiz.md) |
| [QZ-03 · Giao Quiz](qz-03-publish-quiz.md) | [QZ-02](qz-02-quiz-questions.md) |
| [QZ-04 · Bắt đầu và tiếp tục lượt Quiz](qz-04-start-resume-attempt.md) | [QZ-03](qz-03-publish-quiz.md), [CL-04](../sprint-1/cl-04-leave-remove-member.md) |
| [QZ-05 · Trộn và giữ thứ tự đề](qz-05-shuffle-presentation.md) | [QZ-04](qz-04-start-resume-attempt.md) |
| [QZ-06 · Autosave và khôi phục lượt làm](qz-06-autosave-recovery.md) | [QZ-05](qz-05-shuffle-presentation.md) |
| [QZ-09 · Tính điểm Quiz dùng chung](qz-09-score-quiz.md) | [QZ-05](qz-05-shuffle-presentation.md) |
| [QZ-08 · Nộp thủ công theo đáp án trên màn hình](qz-08-manual-submit.md) | [QZ-06](qz-06-autosave-recovery.md), [QZ-09](qz-09-score-quiz.md) |
| [QZ-07 · Hết giờ, ân hạn và tự thu](qz-07-auto-submit.md) | [QZ-06](qz-06-autosave-recovery.md), [QZ-08](qz-08-manual-submit.md), [QZ-09](qz-09-score-quiz.md) |
| [QZ-10 · Công bố điểm và chi tiết Quiz](qz-10-quiz-results.md) | [QZ-07](qz-07-auto-submit.md), [QZ-08](qz-08-manual-submit.md) |
| [AS-01 · Tạo Assignment nháp và đính kèm đề](as-01-draft-assignment.md) | [CL-02](../sprint-1/cl-02-class-views.md), [AU-04](../sprint-1/au-04-access-control.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md), [UI-01](../sprint-1/ui-01-shared-ui.md) |
| [AS-02 · Giao Assignment và mở đề cho Student](as-02-publish-assignment.md) | [AS-01](as-01-draft-assignment.md) |
| [AS-03 · Nộp Assignment lần đầu](as-03-first-submission.md) | [AS-02](as-02-publish-assignment.md), [CL-04](../sprint-1/cl-04-leave-remove-member.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md) |
| [AS-04 · Thay file Assignment trước hạn](as-04-replace-submission.md) | [AS-03](as-03-first-submission.md), [STO-01](../sprint-1/sto-01-shared-file-storage.md) |
| [AS-05 · Xử lý hết hạn và trạng thái Missing](as-05-submission-deadline.md) | [AS-04](as-04-replace-submission.md) |
| [CL-06 · Lọc bài theo thời điểm tham gia lớp](cl-06-late-join-access.md) | [CL-03](../sprint-1/cl-03-join-class.md), [DOC-03](../sprint-1/doc-03-download-document.md), [QZ-04](qz-04-start-resume-attempt.md), [AS-02](as-02-publish-assignment.md), [AS-03](as-03-first-submission.md) |
| [AS-06 · Teacher xem danh sách và tải bài nộp](as-06-teacher-submissions.md) | [AS-05](as-05-submission-deadline.md), [CL-06](cl-06-late-join-access.md), [AU-04](../sprint-1/au-04-access-control.md) |

## Hoàn tất sprint

Demo một Quiz được chấm và một Assignment nộp thành công. Đối chiếu các AC liên quan, gồm mốc nhận file, ân hạn Quiz và quyền của học sinh vào muộn.
