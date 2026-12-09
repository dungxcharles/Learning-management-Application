# LearnClass — ERD & Data Model (Spec.md §8.1, Baseline v2.0)

Canonical DDL: `backend/src/main/resources/schema.sql` (11 tables, all UNIQUE constraints, JSONB `presentation_order`). This document is the design view.

## Entity relationship diagram

```mermaid
erDiagram
    users ||--o{ classes : "teaches (teacher_id)"
    users ||--o{ class_member : "joins (student_id)"
    classes ||--o{ class_member : has
    classes ||--o{ document : has
    classes ||--o{ quiz : has
    classes ||--o{ assignment : has
    quiz ||--o{ question : has
    question ||--o{ question_option : has
    quiz ||--o{ quiz_attempt : "UNIQUE(quiz_id,student_id)"
    users ||--o{ quiz_attempt : "1 attempt max"
    quiz_attempt ||--o{ quiz_answer : "UNIQUE(attempt_id,question_id)"
    question ||--o{ quiz_answer : references
    question_option ||--o{ quiz_answer : "selected_option_id"
    assignment ||--o{ submission : "UNIQUE(assignment_id,student_id)"
    users ||--o{ submission : "1 current submission"

    users {
        bigint id PK
        varchar username UK "lowercase"
        varchar password_hash "BCrypt, never via API"
        varchar display_name
        varchar role "TEACHER|STUDENT"
        int token_version "default 1, U-12/U-20"
        timestamptz created_at
    }
    classes {
        bigint id PK
        varchar name
        varchar description
        char join_code UK "^[A-Z0-9]{6}$"
        bigint teacher_id FK
        timestamptz created_at
    }
    class_member {
        bigint id PK
        bigint class_id FK
        bigint student_id FK
        timestamptz joined_at "eligible rule §5.5"
        unique class_id_student_id
    }
    document {
        bigint id PK
        bigint class_id FK
        varchar title
        varchar description
        varchar original_file_name
        varchar stored_file_path "UUID on disk §5.3"
        varchar content_type
        bigint file_size "<=10485760"
        timestamptz created_at
        timestamptz updated_at
    }
    quiz {
        bigint id PK
        bigint class_id FK
        varchar title
        varchar description
        varchar status "DRAFT|PUBLISHED"
        timestamptz deadline
        int time_limit "1..180 min"
        boolean shuffle_questions
        boolean shuffle_options
        timestamptz created_at
    }
    question {
        bigint id PK
        bigint quiz_id FK
        varchar content
        int order_index
    }
    question_option {
        bigint id PK
        bigint question_id FK
        varchar content
        boolean is_correct "exactly 1 per question at publish"
    }
    quiz_attempt {
        bigint id PK
        bigint quiz_id FK
        bigint student_id FK
        timestamptz start_time
        timestamptz effective_end_time "min(deadline, start+limit)"
        timestamptz submit_time
        varchar status "IN_PROGRESS|SUBMITTED"
        numeric score "NULL vs 0.00 §5.4"
        jsonb presentation_order "fixed shuffle QZ-05"
        unique quiz_id_student_id
    }
    quiz_answer {
        bigint id PK
        bigint attempt_id FK
        bigint question_id FK
        bigint selected_option_id FK
        timestamptz updated_at
        unique attempt_id_question_id
    }
    assignment {
        bigint id PK
        bigint class_id FK
        varchar title
        varchar instructions "required when PUBLISHED"
        varchar status "DRAFT|PUBLISHED"
        timestamptz deadline
        varchar attachment_original_name "nullable"
        varchar attachment_stored_path
        bigint attachment_size
        timestamptz created_at
    }
    submission {
        bigint id PK
        bigint assignment_id FK
        bigint student_id FK
        varchar original_file_name
        varchar stored_file_path
        varchar content_type
        bigint file_size
        timestamptz submitted_at
        numeric score "NULL=ungraded"
        varchar feedback
        timestamptz graded_at
        unique assignment_id_student_id
    }
```

## Lifecycle rules (Spec §8.4)

- `users`: no account deletion in MVP.
- `classes`: hard delete only when empty — 0 members, 0 documents, 0 quizzes (incl. drafts), 0 assignments (CL-05). Never cascade.
- `class_member`: hard delete on leave/remove when student has no attempt & no submission (CL-04).
- `document`: delete physical file from disk right after the DB transaction commits (§5.3, U-16/17); same on atomic file replace.
- `quiz` / `assignment`: hard delete only with 0 attempts / 0 submissions (QZ-11, AS-10); deleting an assignment also deletes its attachment file.


## STAB-06.01 — Mô hình mục tiêu cho thời điểm Publish

Thiết kế ngày09/12/2026 theo Spec STAB §5/7.3, chưa thay canonical schema11bảng hoặc ORM đang chạy. Hợp đồng API mục tiêu xem docs/api.md, mục STAB-06.01; phần migration chỉ thực hiện sau quyết định dùng chung ở STAB-06.02.

| Bảng | Trường thêm | Kiểu/ràng buộc mục tiêu | Dữ liệu đang có |
|---|---|---|---|
| quiz | published_at | TIMESTAMPTZ NULL, không DEFAULT; giá trị chỉ thuộc bản Published | GiữNULL cho mọi hàng legacy |
| assignment | published_at | TIMESTAMPTZ NULL, không DEFAULT; giá trị chỉ thuộc bản Published | GiữNULL cho mọi hàng legacy |

```mermaid
erDiagram
    quiz {
        bigint id PK
        bigint class_id FK
        varchar status
        timestamptz deadline
        timestamptz created_at
        timestamptz published_at "nullable legacy; server on first publish"
    }
    assignment {
        bigint id PK
        bigint class_id FK
        varchar status
        timestamptz deadline
        timestamptz created_at
        timestamptz published_at "nullable legacy; server on first publish"
    }
```

Ràng buộc dự kiến `published_at IS NULL OR status='PUBLISHED'` cho từng bảng: Draft không có giờ Publish, Published cũ được phép thiếu lịch sử. Không ràng buộc published_at=deadline, không cập nhật created_at/graded_at hoặc backfill giờ Publish khi migrate. Không thay PK/FK/unique/current file pointers. Chỉ đề xuất index `(class_id,status,published_at DESC,id DESC)` khi EXPLAIN/số đo cho thấy cần; baseline fan-out dùng API/index theo lớp hiện có.

Đồng hồ ghi server UTC, độ chính xác microsecond, thời điểm bất biến sau lần Publish thành công đầu tiên. Bổ sung schema không tự tạo producer/writer: cần ánh xạ JPA/DTO và cập nhật transaction Publish trong phần code phụ thuộc trước nghiệm thu08/09. Migration sạch/legacy phải có snapshot trước–sau số hàng/quan hệ/file, ORM validate và xác nhận legacy published_at vẫnNULL. Chưa chạy các phép đó trong06.01.

Projection Stream dùng `publishedAt ?? createdAt` và nhãn Created khi thiếu publishedAt; Document tiếp tục lấy created_at hiện hành. Deadline chỉ quyết định thời hạn/eligibility theo server. Sort tie-break rõ theo docs/api.md, không dùng tên hoặc Deadline thay giờ đăng/giao.
