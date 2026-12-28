# LearnClass — Báo cáo tổng kết & Bàn giao dự án (Tuần 16 — `REL-01`)

[README gốc](../../README.md) · [Đặc tả MVP](../../Spec.md) · [Hướng dẫn dữ liệu mẫu Demo](demo-seed.md) · [Evidence Sprint 3](../../evidence/sprint-3.md)

---

## 1. Thông tin phiên bản bàn giao & Đội dự án

- **Sản phẩm:** LearnClass — Hệ thống Quản lý Học tập Web (Learning Management System)
- **Môn học:** Nhập môn Công nghệ Phần mềm — Trường Công nghệ Thông tin và Truyền thông (SoICT), Đại học Bách khoa Hà Nội (HUST)
- **Đội dự án (Global ICT Program IT-E7, lớp ICT-K69):** Lưu Thành Trung, Nguyễn Tiến Dũng, Nguyễn Khắc Khiêm, Vũ Sinh Hùng, Đinh Huy Nam Khánh, Trần Quang Thắng (phân công vai trò M1–M6 theo [Spec.md §13.1](../../Spec.md))
- **Nhánh / Mốc bàn giao:** nhánh `feat/remaining`, nền commit mã nguồn & kiểm thử đã chốt **`d0302fe`** (`feat: finalize QA-02`, sau `73783eb` `QA-01` & `b83ae9a` `PB-06`)
- **Ngày hoàn tất kiểm chứng bàn giao (`REL-01`):** `28/12/2026`
- **Công nghệ cốt lõi:** Java 17/21 · Spring Boot 3.x · Spring Security (JWT + `tokenVersion`) · Spring Data JPA / Hibernate (`ddl-auto=validate`) · PostgreSQL 16/18 (15 bảng) · React 18 · Vite 5 · React Router 6 · Axios (0 thư viện icon ngoài, 0 dependency test ngoài)

---

## 2. Đối chiếu 6 hạng mục bàn giao bắt buộc (`Spec.md §13.3`)

| # | Hạng mục theo `Spec.md §13.3` | Thành phần & Đường dẫn thực tế | Trạng thái |
|---:|---|---|---|
| 1 | Ứng dụng Web **LearnClass** hoàn chỉnh phục vụ Demo §12.7 | Backend Spring Boot ([backend/](../../backend/)) + Frontend React/Vite ([frontend/](../../frontend/)) — đã chạy thông suốt 8/8 bước Demo §12.7 trên trình duyệt thật | **Đạt** |
| 2 | Toàn bộ mã nguồn Backend, Frontend và `docker-compose.yml` | [backend/pom.xml](../../backend/pom.xml), [backend/src/](../../backend/src/), [frontend/package.json](../../frontend/package.json), [frontend/src/](../../frontend/src/), [docker-compose.yml](../../docker-compose.yml) | **Đạt** |
| 3 | Bản Đặc tả yêu cầu sản phẩm | [Spec.md](../../Spec.md) (Baseline v2.0 MVP) · [docs/stabilization/spec.md](../stabilization/spec.md) (`STAB v1.1`) · [docs/part-b/spec.md](../part-b/spec.md) (`PART-B v1.0`) | **Đạt** |
| 4 | Tài liệu Thiết kế hệ thống (ERD, REST API, UI Spec, Mockups) | [docs/erd.md](../erd.md) (15 bảng) · [docs/api.md](../api.md) (51 endpoints `/api/v1`) · [docs/ui-spec.md](../ui-spec.md) · [docs/ui-index.md](../ui-index.md) · [docs/mockups/README.md](../mockups/README.md) | **Đạt** |
| 5 | Bộ kịch bản kiểm thử, dữ liệu mẫu & báo cáo kết quả kiểm thử | [docs/tests/README.md](../tests/README.md) · [docs/tests/e2e-demo.md](../tests/e2e-demo.md) · [docs/handover/demo-seed.md](demo-seed.md) · [evidence/sprint-1.md](../../evidence/sprint-1.md) · [evidence/sprint-2.md](../../evidence/sprint-2.md) · [evidence/sprint-3.md](../../evidence/sprint-3.md) · [evidence/stabilization.md](../../evidence/stabilization.md) · [evidence/part-b.md](../../evidence/part-b.md) | **Đạt** |
| 6 | Tài liệu hướng dẫn cài đặt, khởi chạy, sử dụng & Báo cáo tổng kết | [README.md](../../README.md) · [frontend/README.md](../../frontend/README.md) · [docs/handover/final-report.md](final-report.md) (tài liệu này) | **Đạt** |

---

## 3. Tổng hợp kết quả nghiệm thu toàn dự án

### 3.1. Bộ kiểm thử tự động & Đóng gói bản cuối

| Tầng kiểm thử | Lệnh chuẩn | Kết quả thực tế | Bằng chứng |
|---|---|---|---|
| **Backend Unit & Integration** | `mvn -B -o clean verify` (DB PostgreSQL UTF-8 15 bảng, `ddl-auto=validate`) | **374/374 PASS** (`0` fail, `0` error, `0` skip, 15/15 JPA repo, `HHH90003004=0`, JAR SHA-256 `7fb863b5...`) | [backend-qa01-full-verify.log](../../evidence/test-logs/sprint-3-qa-01/backend-qa01-full-verify.log) |
| **Frontend Unit Tests** | `npm run test:all` (Node built-in runner) | **155/155 PASS** (`0` fail, `0` skip; gồm 2 test mới đóng `DEF-QA01-01`) | [frontend-qa01-def01-after-test-build.log](../../evidence/test-logs/sprint-3-qa-01/frontend-qa01-def01-after-test-build.log) |
| **Frontend Production Build** | `npm run build` | **PASS** (`dist/assets/index-eUadEYqz.js` `574.54 kB`, `index-JuXRMxsL.css` `49.71 kB`) | [frontend-qa01-def01-after-test-build.log](../../evidence/test-logs/sprint-3-qa-01/frontend-qa01-def01-after-test-build.log) |
| **SQL Migration Harness (`V002`)** | `verify_v002_migration.py` & `verify_v002_constraints.py` | **27/27** + **37/37 PASS** (`clean` vs `V001 → V002` khớp 100%, `0` backfill) | [evidence/test-logs/part-b-pb-03/](../../evidence/test-logs/part-b-pb-03/) |
| **Reproducibility Dry-Run (`REL-01.02`)** | Áp `schema.sql` 15 bảng → bật `activated_at` → khởi chạy JAR (`ddl-auto=validate`) & FE build | **Đạt** (kiểm sống `register`/`login`/`classes`/`notifications` + serve `index.html` `200 OK`) | [reproducibility-dry-run.json](../../evidence/test-logs/sprint-3-rel-01/reproducibility-dry-run.json) |

### 3.2. Kết quả nghiệm thu theo đợt

| Giai đoạn / Phạm vi | Chỉ tiêu nghiệm thu | Kết quả | Bằng chứng chính |
|---|---|---|---|
| **MVP Sprint 1–3 (`QA-01`)** | 42 AC (`Spec.md §12.1–§12.6`), 14 tình huống đồng thời (`§11.1–§11.14`), 9 NFR (`NFR-01..09`), Demo E2E 8 bước (`§12.7`) | **42/42 AC**, **14/14 §11**, **9/9 NFR**, **8/8 bước Demo Đạt** (`U-17` xóa PDF A vật lý, BCrypt `$2a$`, `0` defect mở sau khi đóng `DEF-QA01-01`) | [ac-coverage-matrix.json](../../evidence/test-logs/sprint-3-qa-01/ac-coverage-matrix.json) · [concurrency-nfr-matrix.json](../../evidence/test-logs/sprint-3-qa-01/concurrency-nfr-matrix.json) · [e2e-demo-results.json](../../evidence/test-logs/sprint-3-qa-01/e2e-demo-results.json) |
| **Hiệu năng 50 người dùng (`QA-02` / `NFR-10`)** | 50 tài khoản đồng thời (`>= 500` API req, `p95 < 1.5 s`), truyền file `10,400,000` bytes đơn & 10 đồng thời (`p95 < 5.0 s`), đo trình duyệt đa lớp | **Đạt:** Pha 1 `626/626` (`0` lỗi, **`p95 = 50.90 ms`**, `max = 106.64 ms`, `1,607.61 RPS`); Pha 2 Download 10× **`p95 = 80.35 ms`**, Upload 10× **`p95 = 89.58 ms`** (`15/15` tệp 10.4 MB trên đĩa); Pha 3 UI `52/52` `200 OK` (API `max = 60.33 ms`, tải 10 MB `22.66 ms`); `0` lỗi backend | [phase1-50users-api.json](../../evidence/test-logs/sprint-3-qa-02/phase1-50users-api.json) · [phase2-10mb-transfer.json](../../evidence/test-logs/sprint-3-qa-02/phase2-10mb-transfer.json) · [phase3-browser-timing.json](../../evidence/test-logs/sprint-3-qa-02/phase3-browser-timing.json) |
| **Đợt ổn định `STAB v1.1`** | 59 GATE bắt buộc, 20 AC Phần A (`STAB-00` → `STAB-12`) | **59/59 GATE**, **20/20 AC Phần A Đạt** | [docs/tests/stabilization/results.md](../tests/stabilization/results.md) · [evidence/stabilization.md](../../evidence/stabilization.md) |
| **Đợt Phần B `PART-B v1.0`** | 27 GATE bắt buộc (Wave 1–3: `LP-02..04` + `PB-01..06`), 23 AC, Responsive 4 khung hình | **27/27 GATE**, **23/23 AC Đạt**; đo tự động **68/68** ô (12 nhóm màn hình × `390×844`/`768`/`1105`/`1920`, `0` tràn ngang) | [docs/tests/part-b/results.md](../tests/part-b/results.md) · [evidence/part-b.md](../../evidence/part-b.md) · [viewport-12x4-measurements.json](../../evidence/test-logs/part-b-pb-06/viewport-12x4-measurements.json) |

---

## 4. Minh bạch phạm vi: Hạng mục `Chưa chạy` & Ngoài phạm vi / Dời `V003`

### 4.1. Hạng mục `Chưa chạy` do giới hạn môi trường kiểm thử
- **Trình duyệt theo `Spec.md §9.5`:**
  - **Chromium / Built-in Webview:** **Đạt** (đã kiểm xuyên suốt `STAB`, `PB-01..06`, `QA-01`, `QA-02`).
  - **Microsoft Edge:** **`Chưa chạy`** — môi trường kiểm thử Linux không có gói nhị phân `msedge`/`microsoft-edge`.
  - **Mozilla Firefox:** **`Chưa chạy`** — máy chủ Linux có `/usr/bin/firefox` nhưng công cụ trình duyệt tự động trong quy trình kiểm thử chỉ chạy trên động cơ Chromium webview, chưa chạy lượt kiểm hồi quy tự động trên Firefox.
- **Lưu ý điều kiện mạng `QA-02` (`NFR-10`):** Các phép đo thực hiện trên loopback `127.0.0.1` (~0 ms độ trễ mạng); trên mạng LAN/WAN thực tế (ví dụ `100 Mbps`, truyền thuần `10.4 MB` mất tối thiểu `~0.83 s`), độ trễ ứng dụng `<= 90 ms` vẫn còn biên độ an toàn rất lớn dưới ngưỡng `5.0 s`.

### 4.2. Các tính năng nằm ngoài phạm vi bàn giao (hoặc dời `V003`)
- **Đã loại bỏ có chủ đích:** `G10` (cho phép Student upload Document & xem danh sách Members — loại bỏ theo quyết định `PB-D-03` tại [docs/part-b/spec.md](../part-b/spec.md) để bảo toàn 100% ma trận phân quyền `Spec.md §4.2` & `U-14` cùng toàn bộ test `403`).
- **Dời sang phiên bản sau (`V003` — không thuộc phạm vi MVP / `PART-B v1.0`):**
  - `G09` (đăng Note, `@tag`, đính kèm file bài đăng trên Stream và thông báo từ bài đăng/tag — cần thiết kế bảng & phân quyền riêng ở `V003`).
  - `G12` đính kèm **nhiều file** trên một Assignment (hiện hỗ trợ 1 file đề + 1 bài nộp hiện hành thay thế nguyên tử).
  - Archive toàn lớp cho mọi thành viên (hiện hỗ trợ **Hide/Unhide cá nhân `G08`** qua bảng `user_hidden_class`).
  - Xem trước `.docx` trực tiếp trong trình duyệt (hiện `.txt` & `.pdf` xem trước trực tiếp qua JWT; `.docx` hiển thị metadata trung thực + nút tải xuống).
  - Thông báo Realtime (WebSocket/SSE), Email, Push Notification, xóa thông báo, hoặc backfill thông báo trước mốc `notification_state.activated_at`.
  - Xóa tài khoản người dùng (`Spec.md §8.4`).

---

## 5. Hướng dẫn nhanh chạy Demo 8 bước & Tra cứu bằng chứng

1. **Khởi chạy hệ thống:** làm theo 3 bước trong [README.md](../../README.md) (`docker compose up -d postgres` → áp `schema.sql` 15 bảng & bật `activated_at` 1 lần → chạy Backend `mvn spring-boot:run` & Frontend `npm run dev`).
2. **Chuẩn bị dữ liệu & Demo 8 bước:** làm theo [docs/handover/demo-seed.md](demo-seed.md) và [docs/tests/e2e-demo.md](../tests/e2e-demo.md).
3. **Thư mục bằng chứng gốc:**
   - Tổng hợp Sprint 1–3, `QA-01`, `QA-02`, `REL-01`: [evidence/sprint-1.md](../../evidence/sprint-1.md), [evidence/sprint-2.md](../../evidence/sprint-2.md), [evidence/sprint-3.md](../../evidence/sprint-3.md)
   - Đợt STAB & CR chấm bài trực tiếp: [evidence/stabilization.md](../../evidence/stabilization.md), [evidence/cr-grading-direct/report.md](../../evidence/cr-grading-direct/report.md)
   - Đợt Phần B (`PB-01..06`): [evidence/part-b.md](../../evidence/part-b.md)
   - Nhật ký kiểm chứng giao diện: [evidence/ui.md](../../evidence/ui.md)
   - Log & JSON kiểm chứng chi tiết từng đợt: `evidence/test-logs/sprint-3-lp-02/`, `sprint-3-lp-03-04/`, `part-b-pb-01..06/`, `sprint-3-qa-01/`, `sprint-3-qa-02/`, `sprint-3-rel-01/`
