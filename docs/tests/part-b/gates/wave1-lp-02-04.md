# Test Wave 1 — Tiến độ Assignment & Thống kê Server (`LP-02`, `LP-03`, `LP-04`)

[Plan LP-02](../../../../plans/sprint-3/lp-02-assignment-progress.md) · [Plan LP-03](../../../../plans/sprint-3/lp-03-completion-counts.md) · [Plan LP-04](../../../../plans/sprint-3/lp-04-score-statistics.md) · [Spec Phần B](../../../part-b/spec.md) · [API Contract](../../../api.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 5 phép kiểm (`GATE-LP-02-01`..`GATE-LP-04-02`) bên dưới. Đây là tầng kiểm chi tiết bổ sung theo hợp đồng `docs/api.md §LP` cho các TC gốc [lp-02.md](../../sprint-3/lp-02.md), [lp-03.md](../../sprint-3/lp-03.md), [lp-04.md](../../sprint-3/lp-04.md) và [fe-prg-01.md](../../ui/fe-prg-01.md). Phải đạt cả 5 GATE mới được mở Wave 2 (`PB-01`).

**Ranh giới:** Wave 1 chỉ chốt `LP-02`, `LP-03`, `LP-04`; không sửa `ResultsPage.jsx` hay Sidebar (`PB-01`).

## GATE-LP-02-01 — API tiến độ Assignment, quyền và lọc diện phải làm

- **Đối chứng:** `TC-LP-02-01`; `AC-LP-02`; `Spec.md §5.5, §8.3`.
- **Code test bắt buộc:** `backend/src/test/java/com/learnclass/progress/AssignmentProgressIntegrationTest.java`.
- **Cách kiểm:** Gọi `GET /api/v1/classes/{classId}/progress?type=assignment&id={assignmentId}` với khách, Teacher khác, Student, tham số sai/thiếu, lớp/bài Draft/khác lớp; dựng fixture gồm học sinh vào trước/đúng/sau hạn, `NOT_SUBMITTED`, `PROCESSING` (`onTimeProcessing=true`), `SUBMITTED`, `GRADED` (điểm `0` & sửa điểm `8→0`), `MISSING`.
- **Mong đợi để Đạt:** `401`/`403`/`400`/`404` chuẩn hợp đồng; kiểm quyền trước truy vấn item/roster; loại học sinh `joinedAt > currentDeadline`; phản ánh đúng 4 trạng thái + `PROCESSING`, `submittedAt`, `score` (`0.00` khác `null`), `feedback`, `gradedAt`; không trả `storedFilePath`.

## GATE-LP-02-02 — Giao diện ProgressTab nối endpoint Assignment thật

- **Đối chứng:** `TC-LP-02-01`; `AC-LP-02`.
- **Code test bắt buộc:** cập nhật `frontend/test/assignmentProgress.test.js`, `frontend/test/quizProgress.test.js` + `npm run test:progress` + `npm run build`.
- **Cách kiểm:** Kiểm chứng `progressService.js` gọi `GET /classes/{classId}/progress?type=assignment&id=...` thay cho ghép 2 API cũ; mở trình duyệt thật bằng Teacher A trên lớp có Assignment trước hạn, đang xử lý và sau hạn (đã chấm & sửa điểm).
- **Mong đợi để Đạt:** Bảng hiển thị đúng 4 trạng thái + đang xử lý, giờ `GMT+7` (test 3 múi giờ `TZ`), điểm `0.00` khác `—`, sửa điểm ở màn chấm bài phản ánh ngay ở Progress; luồng Quiz `LP-01` không hồi quy; 0 console/pageerror.

## GATE-LP-03-01 — Thống kê hoàn thành trên Server (`stats`) cho Quiz & Assignment

- **Đối chứng:** `TC-LP-03-01`, `TC-LP-03-02`; `AC-LP-03`; `Spec.md §5.5`.
- **Code test bắt buộc:** mở rộng `AssignmentProgressIntegrationTest.java` & `QuizProgressIntegrationTest.java`; cập nhật `frontend/test/assignmentProgress.test.js` & `quizProgress.test.js`.
- **Cách kiểm:**
  1. Quiz: 10 học sinh vào trước/đúng hạn + 1 học sinh vào sau hạn, 6 `SUBMITTED`, 1 `IN_PROGRESS` → gọi API progress.
  2. Assignment: 10 học sinh đủ điều kiện, 6 `Submission` đã lưu (gồm 2 `GRADED`), cộng 1 lượt nộp đầu đang xử lý (`onTimeProcessing=true`) → gọi API khi đang xử lý và sau khi commit thành công.
- **Mong đợi để Đạt:** Quiz trả `eligible=10, completed=6, incomplete=4, submitted=null, graded=null` (loại `IN_PROGRESS` & học sinh vào muộn). Assignment khi đang xử lý trả `completed=6, incomplete=4, submitted=6, graded=2`; sau khi lưu xong trả `completed=7, incomplete=3, submitted=7, graded=2`. UI hiển thị đúng 3 thẻ + dòng `Graded: X / Submitted: Y` khớp 100% server.

## GATE-LP-04-01 — Công thức điểm `BigDecimal HALF_UP`, điểm `0` và tập rỗng `null`

- **Đối chứng:** `TC-LP-04-01`, `TC-LP-04-02`; `AC-LP-04`; `NFR-08`; `Spec.md §11.12–13`.
- **Code test bắt buộc:** `backend/src/test/java/com/learnclass/progress/ProgressStatsCalculatorTest.java` + assertion trong `AssignmentProgressIntegrationTest.java` & `QuizProgressIntegrationTest.java`.
- **Cách kiểm:** Unit test + Integration test cho các bộ điểm: Assignment `[0, 8]` kèm 1 `SUBMITTED` chưa chấm + 1 `MISSING`; Quiz `[0, 6.67]` kèm 1 `IN_PROGRESS` + 1 `NOT_STARTED`; bài chưa có ai có điểm; biên làm tròn `HALF_UP` (`.005`).
- **Mong đợi để Đạt:** Assignment `[0, 8]` → `average=4.00, max=8.00, min=0.00`; Quiz `[0, 6.67]` → `average=3.34, max=6.67, min=0.00`; bài chưa có điểm → `average=null, max=null, min=null` và UI hiện `"—"` (không hiện `0`). Frontend đọc trực tiếp `stats` từ server.

## GATE-LP-04-02 — Hồi quy toàn diện Wave 1 & Kiểm trình duyệt chốt `LP-02..04`

- **Đối chứng:** `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03`.
- **Cách kiểm:** Chạy `mvn clean verify` toàn backend trên DB UTF-8 riêng (`ddl-auto=validate`), chạy toàn bộ frontend tests (`npm run test:all`) + `npm run build`, kiểm trình duyệt thật Teacher đổi bài qua lại giữa Quiz/Assignment (có điểm `0`, sửa điểm, bài chưa chấm, lớp rỗng).
- **Mong đợi để Đạt:** 100% BE/FE tests + build PASS (`0` fail/skip), trình duyệt thật khớp 100% API/DB, 0 console/pageerror; sẵn sàng mở `PB-01`.

## Ghi kết quả và xử lý lỗi

Ghi đầy đủ lệnh, kết quả đạt/tổng, môi trường DB thử và bằng chứng vào `evidence/sprint-3.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Không đạt hoặc Chưa chạy bất kỳ GATE nào thì dừng và hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
