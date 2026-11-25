# Sprint 2 — Bằng chứng và kết quả

Thêm mục mới ở **cuối** file cho mỗi phiên, giữ mục cũ. Theo mẫu trong [TEAMWORK.md](../TEAMWORK.md).

---

## QZ-01.01 — Ánh xạ Quiz theo lớp và trạng thái DRAFT

- **Ngày giờ, nhánh và người phụ trách:** 2026-11-25 17:46 (UTC+07:00), nhánh `feature/quiz` (chưa commit), module QZ (M4).
- **Case / step đã làm:** `QZ-01` / `QZ-01.01` (Ánh xạ entity `Quiz` theo bảng `quiz` trong `schema.sql`, quan hệ lớp `class_id` và trạng thái khởi tạo `DRAFT`).
- **Đầu ra / file liên quan:**
  - `backend/src/main/java/com/learnclass/quiz/QuizStatus.java` (`DRAFT`, `PUBLISHED`)
  - `backend/src/main/java/com/learnclass/quiz/Quiz.java` (entity 1:1 với bảng `quiz`, `status` mặc định `DRAFT`, `shuffleQuestions`/`shuffleOptions` mặc định `false`, các trường tùy chọn nullable)
  - `backend/src/main/java/com/learnclass/quiz/QuizRepository.java` (`findByClassIdOrderByCreatedAtDescIdDesc`, `findByClassIdAndStatusOrderByCreatedAtDescIdDesc`, `findByIdAndClassId`, `countByClassId`, `lockById`)
  - `backend/src/test/java/com/learnclass/quiz/QuizEntityMappingTest.java` (3 integration tests)
- **TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy:**
  - Đối chiếu `Spec.md` `QZ-01`, `AC-QZ-01`, `§8.1`, `§8.2` và `backend/src/main/resources/schema.sql`.
  - Lệnh: `mvn -f backend/pom.xml test` trên PostgreSQL 16 (`learnclass-postgres`, `localhost:5432`, `ddl-auto: validate`).
  - Lệnh: `git diff --check`.
- **Kết quả mong đợi / thực tế và trạng thái:**
  - Mong đợi: Hibernate `ddl-auto: validate` khớp bảng `quiz`; lưu Quiz nháp mặc định `DRAFT` với quan hệ `class_id`; FK từ chối `class_id` không tồn tại; query theo lớp trả đúng thứ tự `createdAt DESC, id DESC` và lọc đúng `status`; không hồi quy 108 test Sprint 1.
  - Thực tế: `mvn -f backend/pom.xml test` **111/111 PASS** (108 cũ + 3 mới trong `QuizEntityMappingTest`, 0 failures, 0 errors, 0 skipped — `BUILD SUCCESS`); `git diff --check` PASS.
  - Trạng thái step `QZ-01.01`: **PASS · Đạt**.
- **Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục:**
  - `TC-QZ-01-01` (nghiệm thu đầy đủ qua REST API cho Teacher/Student): **Chưa chạy** — cần các endpoint ở `QZ-01.02` (`POST /classes/{id}/quizzes`) và `QZ-01.03` (tách truy vấn Teacher/Student).
  - Điều kiện tiếp tục: Người phụ trách duyệt `QZ-01.01` và cho phép triển khai `QZ-01.02`.
- **Bằng chứng hoặc đường dẫn kết quả nếu có:** `backend/target/surefire-reports/com.learnclass.quiz.QuizEntityMappingTest.txt`.
