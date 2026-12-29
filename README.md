# Learning Management System (LMS)

This repository contains the source code, project tracking, and documentation for a web-based Learning Management System. It is developed as the core project for the Software Engineering course at the School of Information and Communication Technology, Hanoi University of Science and Technology (HUST).

The platform is designed to connect Teachers and Students through a streamlined, easy-to-use interface for class management, material distribution, and automated assessment.

## 📦 Core Modules

The system is built around six primary functional modules:

*   **Authentication & Access Control:** Role-based accounts for Teachers and Students. Includes secure sign-in, profile management, and strict access gating based on user roles.
*   **Class Management:** Teachers can create classes, generate unique join codes, and view/manage member rosters. Students can join classes using a join code (per `U-14`, students do not see other students' rosters).
*   **Document Hub:** Teachers can upload (single or batch), edit, replace, and delete course materials (PDF, DOCX, TXT ≤ 10 MB). Access is restricted strictly to enrolled class members; `.txt` and `.pdf` support authenticated in-app preview.
*   **Quiz Engine:** Automated quiz authoring with draft saving, time limit presets (1–180 min), deadlines (`GMT+7`), and question/option shuffling. Includes autosave, server-side auto-submit, and controlled result visibility (`QZ-10`).
*   **Assignments:** Teachers can distribute assignments (`Save & Publish`) with instructions and optional PDF/DOCX attachments. Students can submit and atomically replace files before strict server-side deadline cut-offs.
*   **Learning Progress, Grading & Notifications:** Real-time progress dashboards (`LP-01..04`, server-computed `BigDecimal` stats), direct assignment grading (`AS-07/08`), personal class hiding (`G08`), global overview hubs (`/home`, `/documents`, `/quizzes`, `/assignments`, `/results`), and transactional in-app notifications for both Students and Teachers (`Mark all as read`).

## 🛤️ Agile Roadmap & Sprints

Development is managed using an Iterative and Incremental Agile framework. All task tracking, issue assignments, and version control are handled directly via GitLab Issue Boards.

*   **Sprint 1 (Weeks 10–11): Foundations** 
    *   Setup user roles, authentication, class creation, and document sharing.
    *   *Goal: Demo-ready flow from sign-in to downloading a class document.*
*   **Sprint 2 (Weeks 12–13): Assessment Delivery** 
    *   Implement Quiz and Assignment authoring, publishing, taking, and submitting.
    *   *Goal: Demo one automatically graded Quiz and one submitted Assignment.*
*   **Sprint 3 (Weeks 14–15): Grading & MVP Acceptance** 
    *   Finalize manual grading workflows, progress statistics, and system-wide business rules (e.g., late joiners, class deletion).
    *   *Goal: Fully functional MVP ready for end-to-end testing.*
*   **Week 16: Final Handover**
    *   Documentation freeze, final acceptance testing, and formal product handover.

## 👨‍💻 Development Team

*   **Lưu Thành Trung**
*   **Nguyễn Tiến Dũng**
*   **Nguyễn Khắc Khiêm**
*   **Vũ Sinh Hùng**
*   **Đinh Huy Nam Khánh**
*   **Trần Quang Thắng**

*Global ICT Program (IT-E7), Class ICT-K69*

## 🚀 Getting Started — Cách chạy dự án

Dự án gồm 3 thành phần chạy cùng lúc: **PostgreSQL (Docker)**, **Backend (Spring Boot)**, **Frontend (React + Vite)**.

### Yêu cầu trước khi chạy

* Docker Desktop (chỉ dùng để chạy PostgreSQL, app không bị container hóa)
* JDK 17+ và Maven
* Node.js 18+ và npm

### Bước 1 — Khởi động Database

```bash
docker compose up -d postgres
docker compose ps        # chờ trạng thái "healthy" (container: learnclass-postgres)
```

Áp dụng schema / nâng cấp DB theo đúng hiện trạng máy của bạn (schema sản phẩm hiện tại gồm **15 bảng**):

* **Trường hợp 1 — DB mới (chưa có bảng):** áp dụng `schema.sql` (đủ **15 bảng** hiện hành, chạy lại được nhờ `IF NOT EXISTS`):

```bash
docker exec -i learnclass-postgres psql -U learnclass -d learnclass < backend/src/main/resources/schema.sql
```

* **Trường hợp 2 — DB dev cũ 11 bảng (trước đợt STAB):** nâng cấp tuần tự `V001` (11 → 14 bảng) rồi `V002` (14 → 15 bảng), mỗi tệp chạy trong 1 giao dịch nguyên tử, giữ nguyên dữ liệu hiện có:

```bash
docker exec -i learnclass-postgres psql -U learnclass -d learnclass -v ON_ERROR_STOP=1 --single-transaction < backend/src/main/resources/db/migration/V001__stabilization_publish_notifications.sql
docker exec -i learnclass-postgres psql -U learnclass -d learnclass -v ON_ERROR_STOP=1 --single-transaction < backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql
```

* **Trường hợp 3 — DB 14 bảng (đã áp `V001` sau đợt STAB):** nâng cấp lên **15 bảng** (`user_hidden_class` + mở rộng `CHECK` cho sự kiện Teacher trên `notification_event`) trong 1 giao dịch duy nhất:

```bash
docker exec -i learnclass-postgres psql -U learnclass -d learnclass -v ON_ERROR_STOP=1 --single-transaction < backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql
```

* **Kích hoạt Notifications 1 lần (write-once cutoff):** mặc định `notification_state.activated_at` là `NULL` để không tạo thông báo bù cho dữ liệu cũ; chạy đúng 1 lần lệnh sau để bắt đầu sinh thông báo cho các sự kiện mới (sau khi bật, trigger DB không cho sửa hoặc xóa lại):

```bash
docker exec -i learnclass-postgres psql -U learnclass -d learnclass -c "UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL;"
```

Tạo database test tách biệt cho `mvn verify` / `mvn test` (chỉ cần 1 lần, không làm mất dữ liệu dev trong DB `learnclass`; `schema.sql` 15 bảng sẽ tự áp dụng khi chạy test):

```bash
docker exec -i learnclass-postgres psql -U learnclass -d postgres -c "CREATE DATABASE learnclass_test TEMPLATE template0 ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';"
```

### Bước 2 — Chạy Backend (terminal 1)

*(Sau khi pull code mới hoặc nâng cấp DB, hãy khởi động lại Backend để đảm bảo chạy đúng bản mới nhất. Hibernate mặc định chạy `ddl-auto=validate` kiểm khớp 15 bảng.)*

* **Lưu ý bảo mật `JWT_SECRET`:** Khi không đặt biến môi trường `JWT_SECRET`, Backend tự sinh một khóa ký 256-bit ngẫu nhiên trong bộ nhớ (`SecureRandom`) cho phiên JVM hiện tại (không dùng khóa cứng mặc định; mọi phiên đăng nhập cũ sẽ hết hiệu lực sau khi khởi động lại Backend). Khi cần giữ phiên đăng nhập qua lần khởi động lại hoặc triển khai thực tế, hãy đặt biến môi trường `JWT_SECRET` tối thiểu **32 byte** (ví dụ `export JWT_SECRET="$(openssl rand -hex 32)"`) trước khi chạy Backend.

```bash
cd backend
mvn spring-boot:run
```

Backend chạy tại `http://localhost:8080/api/v1` — thấy log `Started LearnClassApplication` là OK.

* **Chỉ chạy MỘT Backend cho mỗi database.** Backend ghi nhớ các yêu cầu lưu/nộp Quiz và nộp file đang xử lý trong bộ nhớ của chính tiến trình đó (`QuizAttemptInFlightTracker`, `SubmissionProcessingRegistry`). Chạy từ hai Backend trên cùng database thì bài đến đúng hạn có thể bị tự thu, hoặc giáo viên chấm được trước khi file nộp đúng hạn lưu xong (`QZ-07`, `QZ-10`, `AS-07`). Khi cập nhật phiên bản, dừng tiến trình cũ rồi mới bật tiến trình mới. Muốn chạy nhiều Backend phải chuyển trạng thái này sang nơi dùng chung (ví dụ database) trước.
* **Cấu hình khi nhiều người dùng cùng lúc:** `DB_POOL_MAX_SIZE` đặt số kết nối DB tối đa của Backend (mặc định **30**), phải nhỏ hơn `max_connections` của PostgreSQL (mặc định 100).
* **Giới hạn upload:** mỗi file tối đa 10 MB, mỗi request 12 MB. Request vượt mức nhận `413`; `max-swallow-size: 100MB` cho phép server đọc bỏ phần thừa để client nhận được lỗi này. Request trên 100 MB bị ngắt kết nối.

### Bước 3 — Chạy Frontend (terminal 2)

```bash
cd frontend
npm install
npm run dev
```

Mở trình duyệt tại [http://localhost:5173/](http://localhost:5173/) — Vite tự động proxy `/api` sang backend ở port 8080.

### Đăng nhập & Dữ liệu mẫu Demo

* **Tự tạo tài khoản mới trên DB sạch:** mở trang **Register** (`/register`) để đăng ký tối thiểu 1 tài khoản **Teacher** và 2 tài khoản **Student** (chi tiết kịch bản 8 bước Demo & hướng dẫn tạo dữ liệu mẫu xem tại [docs/handover/demo-seed.md](docs/handover/demo-seed.md) và [docs/tests/e2e-demo.md](docs/tests/e2e-demo.md)).
* Chi tiết riêng về frontend xem tại [frontend/README.md](frontend/README.md).

### Kiểm thử & Build tiêu chuẩn

```bash
# Backend: toàn bộ 437 unit + integration tests (cần PostgreSQL UTF-8 learnclass_test) và đóng gói JAR
cd backend && mvn -B clean verify

# Frontend: toàn bộ 229 unit tests (Node built-in runner) và đóng gói production build
cd frontend && npm run test:all && npm run build
```

**Bản được kiểm (29/12/2026):** nhánh `fix/kt-remediation`, commit nền `cbc47ee` cùng thay đổi của lượt bổ sung `PM-08..10`. Gồm MVP, `STAB v1.1`, `PART-B v1.0`, `RMK v1.0`, tham gia lại lớp, `SUP-01..23`, `KD-01..13` (evidence cũ ghi `QA-01..13`), Welcome v2 và linh vật. Backend **437/437** (JDK 17, PostgreSQL 16; chạy ở Đợt 4, sau đó Backend không đổi), Frontend **229/229** ở UTC, Asia/Ho_Chi_Minh và America/Los_Angeles; 50 học sinh cùng lúc hết giờ Quiz: phản hồi chậm nhất 184 ms ([evidence](evidence/kt-remediation.md)). Microsoft Edge và Mozilla Firefox **Chưa chạy**. Giao diện Mobile/Tablet còn lỗi đã biết, tạm hoãn theo `RMK-D-04`. Chi tiết: [báo cáo tổng kết](docs/handover/final-report.md).

**Đo hiệu năng** (ngưỡng 1,5 giây của `NFR-10`): test thường chỉ in số đo; muốn bắt lỗi theo ngưỡng thì chạy riêng, xem [QA-02](docs/tests/sprint-3/qa-02.md).

## 📋 Danh mục bàn giao tuần 16 (`Spec.md §13.3`)

| # | Hạng mục bàn giao (`Spec.md §13.3`) | Đường dẫn trong repo |
|---|---|---|
| 1 | Ứng dụng Web LearnClass hoàn chỉnh phục vụ Demo §12.7 | [backend/](backend/) · [frontend/](frontend/) |
| 2 | Mã nguồn Backend, Frontend và `docker-compose.yml` | [docker-compose.yml](docker-compose.yml) · [backend/pom.xml](backend/pom.xml) · [frontend/package.json](frontend/package.json) |
| 3 | Đặc tả yêu cầu sản phẩm (MVP + STAB + Phần B + RMK) | [Spec.md](Spec.md) · [docs/stabilization/spec.md](docs/stabilization/spec.md) · [docs/part-b/spec.md](docs/part-b/spec.md) · [docs/remark-desktop/spec.md](docs/remark-desktop/spec.md) |
| 4 | Tài liệu Thiết kế hệ thống (ERD, REST API, UI Spec, Mockups) | [docs/erd.md](docs/erd.md) · [docs/api.md](docs/api.md) · [docs/ui-spec.md](docs/ui-spec.md) · [docs/mockups/README.md](docs/mockups/README.md) |
| 5 | Bộ kịch bản kiểm thử, dữ liệu mẫu & bằng chứng nghiệm thu | [docs/tests/README.md](docs/tests/README.md) · [docs/tests/e2e-demo.md](docs/tests/e2e-demo.md) · [docs/handover/demo-seed.md](docs/handover/demo-seed.md) · [evidence/sprint-3.md](evidence/sprint-3.md) · [evidence/remark-desktop.md](evidence/remark-desktop.md) · [evidence/supervisor-audit-remediation.md](evidence/supervisor-audit-remediation.md) |
| 6 | Hướng dẫn cài đặt/chạy & Báo cáo tổng kết dự án | [README.md](README.md) · [frontend/README.md](frontend/README.md) · [docs/handover/final-report.md](docs/handover/final-report.md) |

---

**Clone the repository:**
```bash
git clone https://gitlab.com/charles-group8243745/learning-management-application.git

cd learning-management-application
```