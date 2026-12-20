# STAB-10 — Triển khai backend Notifications

Nhánh `codex/stab09-complete`, nền HEAD `1e06b60` (làm việc trực tiếp trên nhánh, chưa commit/push/merge). Giữ nguyên lịch sử và báo cáo đã chốt của từng bước; không sửa ngược `STAB-10.01/run-01`.

| Bước | GATE | Trạng thái | Kết quả và hồ sơ |
|---|---|---|---|
| `STAB-10.01` | `GATE-STAB-10-01` | Đạt (đã được người phụ trách duyệt) | Tầng lưu trữ JPA `com.learnclass.notification` + `Submission.gradeRevision`, API `GET /api/v1/notifications` & `PATCH /api/v1/notifications/{id}/read`. Maven 327/327 (+19 mới, ORM validate 14 bảng), live API 18/18, post-restart/DB 6/6. [Word 5 trang](STAB-10.01/run-01/report.docx), [report](STAB-10.01/run-01/report.md), [kiểm Word](STAB-10.01/run-01/document-validation.json). |
| `STAB-10.02` | `GATE-STAB-10-02` | Đạt (dừng chờ review) | Gắn `NotificationProducer` (`FOR SHARE` + `clock_timestamp()`) vào `DocumentService.upload`, `QuizService.publish`, `AssignmentService.publish`, `SubmissionGradingService.grade` + tăng `grade_revision` theo `BigDecimal.compareTo` + cải thiện `markRead` short-circuit. `mvn -B -o clean verify` 336/336 (+9 mới, biên dịch sạch), live API nghiệp vụ thật 15/15 (`NOTI-01/02/03/04/08`), `secretScan=PASS`. [Word 5 trang](STAB-10.02/run-01/report.docx), [report](STAB-10.02/run-01/report.md), [kiểm Word](STAB-10.02/run-01/document-validation.json). |
| `STAB-10.03` | `GATE-STAB-10-03` | Chưa chạy | Chờ duyệt `STAB-10.02` (transaction fault-injection rollback, replay/concurrent dedup, lock order). |
| `STAB-10.04` | `GATE-STAB-10-04`, `GATE-STAB-10-05` | Chưa chạy | Chờ hoàn tất `STAB-10.03` (cutoff/join/restart đầy đủ, Teacher empty & `GET /notifications/{id}/target`). |
| `STAB-10.05` | `GATE-STAB-10-06` | Chưa chạy | Chờ hoàn tất `STAB-10.04` (hồi quy trọn luồng & bàn giao API cho `STAB-11`). |

- **Tiến độ hiện hành STAB-10:** **2/6 GATE Đạt** (`GATE-STAB-10-01` đã duyệt, `GATE-STAB-10-02` Đạt — dừng chờ review).
- **Toàn đợt STAB:** **43/59 GATE**, vẫn giữ **13/20 AC** (chưa chốt `AC-NOTI-01..06` hay phần trình duyệt `STAB-11`).
- **Tài nguyên thử độc lập:** `STAB-10.01` dùng container `learnclass-stab10-01-pg` (`127.0.0.1:15437`, đã dừng); `STAB-10.02` dùng container `learnclass-stab10-02-pg` (`127.0.0.1:15438`, bật cutoff đúng 1 lần trên `learnclass_stab10_02`, không bật trên DB người dùng). Toàn bộ dịch vụ/DB người dùng (`learnclass-postgres`:5432, Postgres:5433, backend:8080, frontend:5173, `backend/target`) giữ nguyên.
