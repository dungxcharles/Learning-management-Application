# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-22 (UTC+07:00)
- **Nhánh làm việc:** `feature/docs` (đã merge vào `main`, push GitLab — main = feature/docs = `d4ee2f5`)
- **Trạng thái:** Sprint 1 hoàn tất. Đang bắt đầu Sprint 2.

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)
- [Tổng kết Sprint 1 (đầy đủ chi tiết)](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22)

## Sprint 1 — Tổng quan (HOÀN TẤT)

**19/19 case PASS** — SET-01..03 (môi trường, DB, chạy app), UI-01 + STO-01 (khung UI, kho file), AU-01..06 (xác thực JWT + profile), CL-01..05 (lớp học), DOC-01..05 (tài liệu) — backend + frontend đều nối API thật.

- **Chỉ số:** `mvn test` 108/108 (2 lượt xanh) · `npm run build` PASS · unit test 4/4 · live curl 18 bước · browser acceptance đạt (người duyệt xác nhận).
- **3 bug browser acceptance** (MIME upload, file 0 byte UX, menu cắt dòng cuối) — đã fix, commit `d4ee2f5`, chi tiết trong evidence.
- Chi tiết từng case, lịch sử nhánh, bàn giao kỹ thuật: [evidence/sprint-1.md — Tổng kết](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22) và [evidence/ui.md](evidence/ui.md).

## Sprint 2 — Mục tiêu & việc tiếp theo

**Đầu ra sprint** (theo `plans/sprint-2/README.md`): Teacher giao được Quiz và Assignment; Student làm được Quiz chấm tự động và nộp file Assignment.

**Lộ trình case:** QZ-01 (tạo Quiz DRAFT) → QZ-02 (câu hỏi) → QZ-03 (publish) → QZ-04..QZ-10 (làm bài, autosave, tự thu, điểm, kết quả) → AS-01..AS-06 (Assignment) → CL-06 (lọc bài theo thời điểm tham gia).

**Bàn giao kỹ thuật bắt buộc từ Sprint 1** (chi tiết trong evidence tổng kết):
- QZ-04/AS-03: PESSIMISTIC_WRITE lock dòng `class_member` trước khi ghi attempt/submission (CL-04.03).
- QZ-01/AS-01: lock dòng `classes` trước khi insert (CL-05.02 — DOC-01 đã làm mẫu).
- Chạy lại kiểm tra cạnh tranh CL-04.05/CL-05.02 khi có luồng QZ/AS.

**Việc con người còn treo:** nhóm duyệt các sửa đổi `Spec.md` (FE-D-01..09) và `AGENTS.md` — không giao agent.

## Next action

QZ-01 (backend: POST /classes/{id}/quizzes tạo Quiz DRAFT + GET danh sách/chi tiết, Student không thấy DRAFT) — prompt đã viết, đang chờ giao agent.
