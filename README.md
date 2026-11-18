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

## 🚀 Getting Started

### Chạy và Thử nghiệm Frontend (Quick Test)

Chi tiết đầy đủ xem tại [frontend/README.md](frontend/README.md).

```bash
cd frontend
npm install
npm run dev
```

* **Cổng chạy Localhost:** [http://localhost:5173/](http://localhost:5173/)
* **Đăng nhập nhanh 1-Click:** [http://localhost:5173/login/demo](http://localhost:5173/login/demo) (chọn Teacher hoặc Student)
* **Bảng điều khiển kiểm thử trạng thái & lỗi:** [http://localhost:5173/demo-states](http://localhost:5173/demo-states) (thử nghiệm 401, 403, 404, 409, Network Error, đổi vai trò)

**Tài khoản mẫu:**
* **Giáo viên:** `teacher_demo` / `Teacher123@`
* **Sinh viên:** `student1_demo` / `Student123@`

---

**Clone the repository:**
```bash
git clone https://gitlab.com/charles-group8243745/learning-management-application.git

cd learning-management-application
```