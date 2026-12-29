# RMK-05 — Sửa Lỗi Biên `FUNC-01` Backend & Nghiệm Thu Hồi Quy Desktop Toàn Cục

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [GATE bắt buộc](../../docs/tests/remark-desktop/gates.md#rmk-05) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec RMK v1.0](../../docs/remark-desktop/spec.md) §5 (`AC-RMK-10`, `AC-RMK-11`); ảnh lỗi gốc: [FUNC-01-rejoin-hidden-class-stays-hidden.png](../../docs/remark-desktop/image/FUNC-01-rejoin-hidden-class-stays-hidden.png).
- **Cần trước:** [RMK-04](rmk-04-desktop-polish.md).
- **Đầu ra:** Sửa triệt để lỗi biên `FUNC-01` trong `ClassService` kèm integration test mới, vượt qua toàn bộ hồi quy sạch Backend (`mvn -B -o clean verify`) + Frontend (`npm run test:all` + `npm run build`) và kiểm chứng trình duyệt thật trước–sau đối chiếu toàn bộ ảnh lỗi Desktop trong `docs/remark-desktop/image/`.
- **Ước tính cơ sở:** 2–3 giờ.

## 1. Phạm vi

- Backend: `backend/src/main/java/com/learnclass/classes/ClassService.java` (`leaveClass` & `removeMember`)
- Integration test Backend: mở rộng `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java` (hoặc `ClassLeaveRemoveIntegrationTest.java`) với các test tái hiện đầy đủ `FUNC-01`:
  1. Student ẩn lớp → `POST /classes/{id}/leave` → `POST /classes/join` lại → lớp xuất hiện ngay trong `GET /classes` mặc định (`hidden=false`) và bảng `user_hidden_class` có `0` dòng thừa của student đó.
  2. Student ẩn lớp → Teacher gọi `DELETE /classes/{id}/members/{studentId}` → Student `POST /classes/join` lại → lớp xuất hiện ngay trong `GET /classes` mặc định (`hidden=false`).
  3. Student ẩn lớp và có hoạt động trong lớp → `leaveClass` / `removeMember` trả `409` → transaction rollback sạch, bản ghi `user_hidden_class` của Student vẫn giữ nguyên; đồng thời trạng thái ẩn của Teacher/Student khác không bị tác động.
- Hồi quy tổng thể & kiểm trình duyệt thật Desktop (`1366×768` và `1920×1080`) toàn bộ 11 AC (`AC-RMK-01..11`).

Không sửa `schema.sql`, `V001`, `V002`, `pom.xml`, `frontend/package.json` dependencies; giữ nguyên thứ tự khóa `classes → class_member` (`STAB-10.03`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `RMK-05.01` | Bổ sung `userHiddenClassRepository.deleteByUserIdAndClassId(membership.getStudentId(), clazz.getId());` ngay sau khi xóa `class_member` (trong cùng `@Transactional`, giữ nguyên thứ tự khóa `classes → class_member`) tại `ClassService.leaveClass()` và `ClassService.removeMember()`. | Mã nguồn gọn sạch đúng 2 điểm, bảo toàn thứ tự khóa & kiểm quyền hiện hữu. | `GATE-RMK-05-01` |
| `RMK-05.02` | Viết integration test trong `ClassVisibilityIntegrationTest.java` phủ đủ 3 nhánh (`leave -> rejoin`, `removeMember -> rejoin`, `409 rollback & isolation`); chạy targeted test rồi chạy full Backend `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập. | Targeted test PASS 100%; full Backend `mvn -B -o clean verify` đạt `>= 380` tests PASS (`0` fail/error/skip, `ddl-auto=validate` 15 bảng, `HHH90003004=0`). | `GATE-RMK-05-02` |
| `RMK-05.03` | Chạy hồi quy Frontend `npm run test:all` + `npm run build`, sau đó chạy live test trình duyệt thật trọn gói trên bản build mới ở Desktop `1366×768` & `1920×1080` (bao gồm tái hiện lại kịch bản `FUNC-01` trên UI: ẩn → rời → vào lại → hiện ngay ở `Active classes` và đối chiếu tất cả ảnh trước–sau với `image/`), dọn sạch môi trường thử. | Toàn bộ `AC-RMK-01..11` đạt 100%, `0` console error / `0` pageerror / `0` HTTP 5xx, đủ bộ ảnh đối chiếu sau sửa trong `evidence/test-logs/remark-desktop/`. | `GATE-RMK-05-03` |

## 3. Điều kiện hoàn tất task & khép đợt `RMK v1.0`

Đạt **3/3 GATE** (`GATE-RMK-05-01..03`) trong [gates.md](../../docs/tests/remark-desktop/gates.md#rmk-05) và tổng cộng **14/14 GATE**, **11/11 AC** của toàn đợt `RMK v1.0`. Cập nhật đầy đủ [results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md`, `evidence/ui.md`, `docs/ui-index.md`, [CURRENT.md](../../CURRENT.md), dọn sạch tài nguyên thử và dừng chờ Supervisor review trước khi commit/push/merge.

## 4. Khi có vấn đề và bàn giao

Dừng ngay tại step nếu phát hiện bất kỳ test hồi quy nào thất bại hoặc có dấu hiệu deadlock/lỗi khóa. Không tự commit/push/merge.
