# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-11-13 (UTC+07:00)
- **Nhánh làm việc:** `plan-and-setup`
- **Trạng thái:** Đã bàn giao roadmap, plan, bộ test tham chiếu và quy tắc cập nhật theo phiên. Chưa chạy các kịch bản trên ứng dụng.

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Bằng chứng rà soát và bàn giao bộ kiểm thử](evidence/test-design.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)

## Bàn giao
- SET-01.01: PASS - 2026-11-13 22:25:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0101---phiên-bản-khai-báo](evidence/sprint-1.md#set-0101---phiên-bản-khai-báo)
- SET-01.02: PASS - 2026-11-13 22:28:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0102---đối-chiếu-java--maven](evidence/sprint-1.md#set-0102---đối-chiếu-java--maven)
- SET-01.03: PASS - 2026-11-13 22:32:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0103---đối-chiếu-node--trình-quản-lý-gói](evidence/sprint-1.md#set-0103---đối-chiếu-node--trình-quản-lý-gói)
- SET-01.04: PASS - 2026-11-13 22:35:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0104---kiểm-tra-docker--compose](evidence/sprint-1.md#set-0104---kiểm-tra-docker--compose)
- SET-01.05: PASS - 2026-11-13 22:35:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#set-0105---kiểm-kê-biến-môi-trường--cấu-hình](evidence/sprint-1.md#set-0105---kiểm-kê-biến-môi-trường--cấu-hình)

**SET-01 HOÀN TẤT** — Đủ phiên bản công cụ + giá trị cấu hình (điều kiện hoàn tất case)

- SET-02.01: PASS - 2026-11-13 23:30:00 (UTC+07:00)
- SET-02.02: PASS - 2026-11-13 23:30:00 (UTC+07:00)
- SET-02.03: PASS - 2026-11-13 23:30:00 (UTC+07:00) (DB healthy, container: learnclass-postgres)
- SET-02.04: PASS - 2026-11-13 23:30:00 (UTC+07:00) (11 bảng đã tạo, 15 FK)
- SET-02.05: PASS - 2026-11-13 23:30:00 (UTC+07:00) (dữ liệu persistent sau restart)
  - Evidence: [evidence/sprint-1.md#set-02](evidence/sprint-1.md#set-02)

**SET-02 HOÀN TẤT**

- SET-03.01: PASS - 2026-11-13 23:40:00 (UTC+07:00)
- SET-03.02: PASS - 2026-11-13 23:40:00 (UTC+07:00) (backend port 8080, DB connected, HTTP 401)
- SET-03.03: PASS - 2026-11-13 23:40:00 (UTC+07:00) (npm install + build thành công)
- SET-03.04: PASS - 2026-11-13 23:40:00 (UTC+07:00) (frontend port 5173, proxy OK)
- SET-03.05: PASS - 2026-11-13 23:40:00 (UTC+07:00) (trình tự khởi động đã ghi)
  - Evidence: [evidence/sprint-1.md#set-03](evidence/sprint-1.md#set-03)

**SET-03 HOÀN TẤT**

- UI-01: PASS - 2026-11-14 00:05:00 (UTC+07:00)
  - Evidence: [evidence/sprint-1.md#ui-01](evidence/sprint-1.md#ui-01)
- STO-01: PASS - 2026-11-14 00:05:00 (UTC+07:00) (14 tests pass)
  - Evidence: [evidence/sprint-1.md#sto-01](evidence/sprint-1.md#sto-01)

**UI-01 + STO-01 HOÀN TẤT**

- FE-SET-01 đến FE-QA-01: PASS - 2026-11-14 18:00:00 (UTC+07:00)
  - Hoàn tất toàn bộ prototype UI frontend (Welcome landing page, Auth & Profile với Demo buttons, Classes & Members, Documents, Quizzes có đồng hồ đếm ngược/autosave/tự thu bài, Assignments có nộp bài/thay file/chấm điểm, Progress thống kê tiến độ, System states /403, /404, /demo-states).
  - Tuân thủ nghiêm ngặt DoD: Không icon/glyph (dùng AssetImage), không thêm dependency, toàn bộ hiển thị tiếng Anh qua constants/strings.js, dữ liệu qua mock in-memory DB và 6 domain services async (độ trễ 300-700ms, thực thi quy tắc 409).
  - Đã cập nhật đầy đủ bảng tra code docs/ui-index.md (56 mục) và ghi nhận kết quả kiểm thử trong evidence/ui.md.
  - Evidence: [evidence/ui.md](evidence/ui.md)

**FE-SET-01..FE-QA-01 (UI PROTOTYPE) HOÀN TẤT**

Next action: Sẵn sàng kết nối backend API thật hoặc nghiệm thu prototype giao diện.
