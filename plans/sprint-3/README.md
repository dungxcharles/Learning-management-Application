# Sprint 3 — Chấm điểm, tiến độ và nghiệm thu

[Roadmap](../../PLAN.md) · [Trạng thái hiện tại](../../CURRENT.md) · [Spec](../../Spec.md)

**Đầu ra.** Teacher chấm và xem tiến độ từng bài. MVP được nghiệm thu và chuẩn bị bàn giao tuần 16.

**Đọc theo phạm vi.** §5.5, AS-07 đến AS-10, QZ-11, §7.6, §9, §10.1, §11–12 và §13.3.

Nhánh chấm/sửa Assignment và nhánh sửa/gia hạn Quiz có thể làm song song. Hoàn thành các nguồn trạng thái trước khi tổng hợp thống kê và nghiệm thu. Cột “Cần trước” ghi phụ thuộc trực tiếp. Vai trò phụ trách xem Spec §13.1.

| Case | Cần trước |
|---|---|
| [AS-07 · Chấm bài nộp hiện hành](as-07-grade-submission.md) | [AS-06](../sprint-2/as-06-teacher-submissions.md), [AS-04](../sprint-2/as-04-replace-submission.md), [AS-05](../sprint-2/as-05-submission-deadline.md) |
| [AS-08 · Sửa điểm và nhận xét](as-08-update-grade.md) | [AS-07](as-07-grade-submission.md) |
| [AS-09 · Sửa Assignment và gia hạn theo trạng thái](as-09-assignment-edit-locks.md) | [AS-07](as-07-grade-submission.md), [AS-04](../sprint-2/as-04-replace-submission.md) |
| [AS-10 · Xóa Assignment chưa có Submission](as-10-delete-assignment.md) | [AS-03](../sprint-2/as-03-first-submission.md), [AS-06](../sprint-2/as-06-teacher-submissions.md) |
| [QZ-11 · Sửa, xóa và gia hạn Quiz](qz-11-quiz-edit-locks.md) | [QZ-04](../sprint-2/qz-04-start-resume-attempt.md), [QZ-07](../sprint-2/qz-07-auto-submit.md), [QZ-10](../sprint-2/qz-10-quiz-results.md), [CL-06](../sprint-2/cl-06-late-join-access.md) |
| [LP-01 · Tiến độ theo từng Quiz](lp-01-quiz-progress.md) | [QZ-10](../sprint-2/qz-10-quiz-results.md), [QZ-11](qz-11-quiz-edit-locks.md), [CL-06](../sprint-2/cl-06-late-join-access.md) |
| [LP-02 · Tiến độ theo từng Assignment](lp-02-assignment-progress.md) | [AS-06](../sprint-2/as-06-teacher-submissions.md), [AS-08](as-08-update-grade.md), [AS-09](as-09-assignment-edit-locks.md), [CL-06](../sprint-2/cl-06-late-join-access.md) |
| [LP-03 · Thống kê số học sinh hoàn thành](lp-03-completion-counts.md) | [LP-01](lp-01-quiz-progress.md), [LP-02](lp-02-assignment-progress.md) |
| [LP-04 · Thống kê điểm trung bình, cao nhất, thấp nhất](lp-04-score-statistics.md) | [LP-03](lp-03-completion-counts.md) |
| [QA-01 · Rà nghiệm thu và giao diện MVP](qa-01-acceptance-coverage.md) | [CL-05](../sprint-1/cl-05-delete-class.md), [DOC-05](../sprint-1/doc-05-delete-document.md), [AU-06](../sprint-1/au-06-change-password.md), [AS-10](as-10-delete-assignment.md), [QZ-11](qz-11-quiz-edit-locks.md), [LP-04](lp-04-score-statistics.md) |
| [QA-02 · Xác nhận hiệu năng MVP](qa-02-performance-acceptance.md) | [QA-01](qa-01-acceptance-coverage.md) |
| [REL-01 · Bàn giao cuối tuần 16](rel-01-final-handover.md) | [QA-01](qa-01-acceptance-coverage.md), [QA-02](qa-02-performance-acceptance.md) |

## Hoàn tất sprint

Đối chiếu kết quả của các case QA. Tuần 16 hoàn thiện danh mục bàn giao theo REL-01.
