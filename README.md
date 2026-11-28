# Learning Management System (LMS)

This repository contains the source code, project tracking, and documentation for a web-based Learning Management System. It is developed as the core project for the Software Engineering course at the School of Information and Communication Technology, Hanoi University of Science and Technology (HUST).

The platform is designed to connect Teachers and Students through a streamlined, easy-to-use interface for class management, material distribution, and automated assessment.

## 📦 Core Modules

The system is built around six primary functional modules:

*   **Authentication & Access Control:** Role-based accounts for Teachers and Students. Includes secure sign-in, profile management, and strict access gating based on user roles.
*   **Class Management:** Teachers can create classes and generate unique join codes. Students can join classes and view member rosters.
*   **Document Hub:** Teachers can upload, edit, replace, and delete course materials (PDF, DOCX, TXT). Access is restricted strictly to enrolled class members.
*   **Quiz Engine:** Automated quiz authoring with draft saving, time limits, deadlines, and question/option shuffling. Includes automatic grading and controlled result visibility.
*   **Assignments:** Teachers can distribute assignments with instructions and attachments. Students can submit and replace files before strict deadline cut-offs.
*   **Learning Progress & Grading:** Real-time dashboards tracking student submissions, quiz scores, and missing work. Teachers can manually grade assignments and provide feedback.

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

Áp dụng schema lần đầu (chỉ cần 1 lần cho DB mới, chạy lại được nhờ IF NOT EXISTS):

```bash
docker exec -i learnclass-postgres psql -U learnclass -d learnclass < backend/src/main/resources/schema.sql
```

Tạo database test tách biệt cho `mvn test` (chỉ cần 1 lần, không làm mất dữ liệu dev trong DB `learnclass`; `schema.sql` sẽ tự áp dụng khi chạy test):

```bash
docker exec -i learnclass-postgres psql -U learnclass -d postgres -c "CREATE DATABASE learnclass_test;"
```

### Bước 2 — Chạy Backend (terminal 1)

```bash
cd backend
mvn spring-boot:run
```

Backend chạy tại `http://localhost:8080/api/v1` — thấy log `Started LearnClassApplication` là OK.

### Bước 3 — Chạy Frontend (terminal 2)

```bash
cd frontend
npm install
npm run dev
```

Mở trình duyệt tại [http://localhost:5173/](http://localhost:5173/) — Vite tự động proxy `/api` sang backend ở port 8080.

### Đăng nhập thử

Tài khoản demo có sẵn trong DB dev hiện tại:

* **Giáo viên (Teacher):** `demo_teacher` / `demo123`
* **Sinh viên (Student):** `demo_student` / `demo123`

Nếu dùng DB mới (chưa có tài khoản demo), tự đăng ký tại trang **Đăng ký** (`/register`) — tạo 1 tài khoản Teacher và 1 tài khoản Student để thử đủ 2 vai trò.

* **Bảng điều khiển kiểm thử trạng thái & lỗi:** [http://localhost:5173/demo-states](http://localhost:5173/demo-states)

Chi tiết riêng về frontend xem tại [frontend/README.md](frontend/README.md).

---

**Clone the repository:**
```bash
git clone https://gitlab.com/charles-group8243745/learning-management-application.git

cd learning-management-application
```