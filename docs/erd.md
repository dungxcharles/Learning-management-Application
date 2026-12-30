# LearnClass — ERD & Data Model (Spec.md §8.1, Baseline v2.0)

Canonical DDL: `backend/src/main/resources/schema.sql` (**15 tables** hiện hành = 11 bảng baseline MVP + 3 bảng Notifications `V001` + bảng `user_hidden_class` `V002`; `UNIQUE`, `CHECK`, `TRIGGER` và JSONB `presentation_order`). Database chỉ ép một phần quy tắc; độ dài tối thiểu, định dạng, khoảng giá trị và số đáp án đúng do service kiểm, xem [bảng ràng buộc](#ràng-buộc-ở-database-và-ở-service). Sơ đồ dưới đây vẽ đủ 15 bảng đang chạy. Các phần STAB-06 và `V002` phía sau ghi lại quá trình thiết kế; câu “chưa triển khai” trong đó là trạng thái tại ngày lập.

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
    users ||--o{ notification_event : "acts (actor_id)"
    classes |o--o{ notification_event : "class_id, SET NULL on delete"
    notification_event ||--o{ notification : "UNIQUE(event_id,recipient_id)"
    users ||--o{ notification : "receives (recipient_id)"
    users ||--o{ user_hidden_class : "hides (user_id)"
    classes ||--o{ user_hidden_class : "class_id, CASCADE on delete"

    users {
        bigint id PK
        varchar username UK "max 30, lowercase by service"
        varchar password_hash "BCrypt, never via API"
        varchar display_name
        varchar role "CHECK TEACHER|STUDENT"
        int token_version "default 1, U-12/U-20"
        timestamptz created_at
    }
    classes {
        bigint id PK
        varchar name
        varchar description
        char join_code UK "char(6), format by service"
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
        bigint file_size "NOT NULL, 10 MB limit by service"
        timestamptz created_at
        timestamptz updated_at
    }
    quiz {
        bigint id PK
        bigint class_id FK
        varchar title
        varchar description
        varchar status "CHECK DRAFT|PUBLISHED"
        timestamptz deadline "nullable, required at publish by service"
        int time_limit "nullable, 1..180 min by service"
        boolean shuffle_questions
        boolean shuffle_options
        timestamptz created_at
        timestamptz published_at "V001, nullable, CHECK only when PUBLISHED"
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
        boolean is_correct "exactly 1 per question at publish, by service"
    }
    quiz_attempt {
        bigint id PK
        bigint quiz_id FK
        bigint student_id FK
        timestamptz start_time
        timestamptz effective_end_time "min(deadline, start+limit)"
        timestamptz submit_time
        varchar status "CHECK IN_PROGRESS|SUBMITTED"
        numeric score "numeric(4,2), NULL vs 0.00 §5.4, 0..10 by service"
        jsonb presentation_order "fixed shuffle QZ-05"
        unique quiz_id_student_id
    }
    quiz_answer {
        bigint id PK
        bigint attempt_id FK
        bigint question_id FK
        bigint selected_option_id FK "nullable"
        timestamptz updated_at
        unique attempt_id_question_id
    }
    assignment {
        bigint id PK
        bigint class_id FK
        varchar title
        varchar instructions "nullable, required at publish by service"
        varchar status "CHECK DRAFT|PUBLISHED"
        timestamptz deadline "nullable, required at publish by service"
        varchar attachment_original_name "nullable"
        varchar attachment_stored_path "nullable"
        bigint attachment_size "nullable, 10 MB limit by service"
        timestamptz created_at
        timestamptz published_at "V001, nullable, CHECK only when PUBLISHED"
    }
    submission {
        bigint id PK
        bigint assignment_id FK
        bigint student_id FK
        varchar original_file_name
        varchar stored_file_path
        varchar content_type
        bigint file_size "NOT NULL, 10 MB limit by service"
        timestamptz submitted_at
        numeric score "numeric(4,2), NULL=ungraded, 0..10 by service"
        varchar feedback
        timestamptz graded_at
        bigint grade_revision "V001, default 0, CHECK >=0"
        unique assignment_id_student_id
    }
    notification_state {
        smallint id PK "CHECK id=1"
        timestamptz activated_at "write-once by trigger, NULL = off"
    }
    notification_event {
        uuid id PK
        varchar source_type "CHECK DOCUMENT|QUIZ|ASSIGNMENT|SUBMISSION|CLASS_MEMBER"
        bigint source_id "CHECK >0"
        varchar event_family "CHECK CREATED|PUBLISHED|GRADE_CHANGED|SUBMITTED|JOINED"
        bigint source_version "CHECK >=1"
        varchar type "CHECK 7 types"
        bigint class_id FK "nullable"
        bigint actor_id FK
        varchar target_type "CHECK DOCUMENT|QUIZ|ASSIGNMENT|CLASS"
        bigint target_id "CHECK >0"
        varchar title
        timestamptz occurred_at
        numeric score_before "CHECK 0..10, grade events only"
        numeric score_after "CHECK 0..10, grade events only"
        unique source_type_id_family_version
    }
    notification {
        bigint id PK
        uuid event_id FK
        bigint recipient_id FK
        timestamptz read_at "NULL=unread"
        timestamptz created_at
        unique event_id_recipient_id
    }
    user_hidden_class {
        bigint user_id PK,FK
        bigint class_id PK,FK
        timestamptz hidden_at
    }
```

`notification_state` là bảng một dòng, không có khóa ngoại nên đứng riêng trong sơ đồ. `source_id` và `target_id` của `notification_event` là tham chiếu theo loại, không phải khóa ngoại.

## Ràng buộc ở database và ở service

Đối chiếu `schema.sql` với `pg_constraint` của database thật ngày 29/12/2026 (`KT-024`). Ngoài kiểu dữ liệu, độ dài tối đa của `VARCHAR`, `NOT NULL`, khóa chính và khóa ngoại, database chỉ có các ràng buộc ở cột giữa. Ghi thẳng vào database bằng SQL sẽ không bị chặn bởi các quy tắc ở cột phải.

| Bảng | Database ép (`CHECK`, `UNIQUE`, trigger) | Chỉ kiểm ở service (Spec §5) |
|---|---|---|
| `users` | `UNIQUE(username)`; `role` là `TEACHER` hoặc `STUDENT` | `username` 4–30 ký tự, đúng định dạng và lưu chữ thường; mật khẩu; tên hiển thị tối thiểu 2 ký tự |
| `classes` | `UNIQUE(join_code)`; `join_code` kiểu `CHAR(6)` | Mã chỉ gồm `A-Z0-9`; tên lớp tối thiểu 3 ký tự; chủ lớp phải là Teacher |
| `class_member` | `UNIQUE(class_id, student_id)` | Thành viên phải là Student |
| `document` | Không có | Loại file, dung lượng 1 byte đến 10 MB, tiêu đề tối thiểu 3 ký tự |
| `quiz` | `status`; `published_at` chỉ có khi `PUBLISHED` | `time_limit` 1–180 và `deadline` bắt buộc khi giao; khóa sửa/xóa khi đã có Attempt |
| `question`, `question_option` | Không có | Đúng 4 lựa chọn và đúng 1 đáp án đúng khi giao |
| `quiz_attempt` | `status`; `UNIQUE(quiz_id, student_id)` | `score` 0–10; `effective_end_time`; cấu trúc `presentation_order` |
| `quiz_answer` | `UNIQUE(attempt_id, question_id)` | Câu hỏi thuộc đề và lựa chọn thuộc câu hỏi |
| `assignment` | `status`; `published_at` chỉ có khi `PUBLISHED` | `instructions`, `deadline` bắt buộc khi giao; file đề PDF/DOCX tối đa 10 MB |
| `submission` | `UNIQUE(assignment_id, student_id)`; `grade_revision >= 0` | `score` 0–10 và tối đa 2 chữ số thập phân; file PDF/DOCX tối đa 10 MB |
| `notification_state` | `id = 1`; trigger cấm xóa, cấm `TRUNCATE` và cấm sửa `activated_at` sau khi bật | Không có |
| `notification_event` | `source_id > 0`, `target_id > 0`, `source_version >= 1`; bộ loại–nguồn–đích khớp nhau; **điểm 0–10** và chỉ có ở sự kiện điểm; `UNIQUE(source_type, source_id, event_family, source_version)` | Người nhận đúng lớp, thời điểm bật thông báo |
| `notification` | `UNIQUE(event_id, recipient_id)` | Chỉ người nhận đọc được |
| `user_hidden_class` | Khóa chính `(user_id, class_id)` | Người dùng thuộc lớp |

Cột `NUMERIC(4,2)` nhận tới `99.99`, nên không thay được cho kiểm tra 0–10. Khóa ngoại có `ON DELETE`: `question`, `question_option`, `quiz_answer.attempt_id` và `user_hidden_class.class_id` xóa theo (`CASCADE`); `notification_event.class_id` về `NULL`. Các khóa ngoại khác chặn xóa.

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

## STAB-06.02 — ERD Notifications đã duyệt trước migration

Nguồn AC-NOTI-01..06, API mục STAB-06.02. Người giao việc duyệt cả4mục trong chat ngày09/12/2026; xem evidence/stabilization/STAB-06/STAB-06.02/run-02/approval.json. **Schema/API chưa triển khai tại mốc duyệt**. Target14bảng =11baseline +3bảng dưới; thêm published_at nullable của06.01 và submission.grade_revision BIGINT NOT NULL DEFAULT0 CHECK>=0. Không thay PK/FK/file pointer/score cũ; không suy hoặc tạo lịch sử từ dữ liệu legacy.

| Bảng | Trường và ràng buộc mục tiêu |
|---|---|
| notification_state | id SMALLINT PRIMARY KEY CHECK(id=1); activated_at TIMESTAMPTZ NULL. Migration tạo đúng singleton rowNULL; trigger cấm DELETE và cấm sửa id/activated_at sau khi đã bật (trừ update cùng giá trị). NULL→timestamp chỉ một lần bằng thao tác vận hành có kiểm soát ở STAB-10. |
| notification_event | id UUID PK; source_type VARCHAR(16); source_id BIGINT>0; event_family VARCHAR(16); source_version BIGINT>=1; type VARCHAR(32); class_id BIGINT NULL FK classes ON DELETE SET NULL; actor_id BIGINT NOT NULL FK users; target_type VARCHAR(16); target_id BIGINT>0; title VARCHAR(255) NOT NULL; occurred_at TIMESTAMPTZ NOT NULL; score_before/score_after NUMERIC(4,2) NULL. UNIQUE(source_type,source_id,event_family,source_version). |
| notification | id BIGINT GENERATED ALWAYS AS IDENTITY PK; event_id UUID NOT NULL FK notification_event; recipient_id BIGINT NOT NULL FK users; read_at TIMESTAMPTZ NULL; created_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(). UNIQUE(event_id,recipient_id). |

```mermaid
erDiagram
    users ||--o{ notification : receives
    users ||--o{ notification_event : actor
    classes o|--o{ notification_event : context
    notification_event ||--o{ notification : delivered_to
    notification_state {
        smallint id PK "singleton 1"
        timestamptz activated_at "NULL until enabled once"
    }
    notification_event {
        uuid id PK
        varchar source_type "business identity part 1"
        bigint source_id "part 2"
        varchar event_family "part 3"
        bigint source_version "part 4"
        timestamptz occurred_at
    }
    notification {
        bigint id PK
        uuid event_id FK
        bigint recipient_id FK
        timestamptz read_at "NULL unread"
    }
```

### Constraint, index và lifecycle dự kiến

- CHECK type/source/family/target khớp: DOCUMENT_UPLOADED↔DOCUMENT/CREATED/version1/targetDOCUMENT; QUIZ_PUBLISHED↔QUIZ/PUBLISHED/version1/targetQUIZ; ASSIGNMENT_PUBLISHED↔ASSIGNMENT/PUBLISHED/version1/targetASSIGNMENT; hai type điểm↔SUBMISSION/GRADE_CHANGED/revision>=1/targetASSIGNMENT. Với ba loại đầu target_id=source_id; điểm target_id là assignment của submission, cần kiểm trong service/transaction.
- Điểm chỉ0..10; non-grade cả hai NULL. GRADED cần score_before NULL và score_after NOT NULL; UPDATED cần cả hai NOT NULL và khác nhau. Legacy có điểm/revision0 được UPDATED/revision1; không giả tạo event chấm lần đầu.
- Không có FK đa hình source_id/target_id: nguồn có thể bị xóa hợp lệ, giữ lịch sử nhưng read/target luôn guard. class_id ON DELETE SET NULL không cản xóa lớp rỗng; không cascade event khi xóa Document/Quiz/Assignment. Không có account deletion trong MVP; không thêm endpoint purge. Thông tin snapshot không được trả nếu đã mất quyền.
- Index notification(recipient_id,id DESC), notification(recipient_id,read_at) và notification_event(occurred_at DESC,id) phục vụ list/count; sort cuối dùng event.occurred_at,notification.id. Unique index identity/event-recipient là bắt buộc; xem EXPLAIN trước tối ưu thêm, không claim index đơn lẻ loại được mọi sort.
- DB CHECK không chứng minh recipient là Student hoặc đúng lớp, cutoff hoặc snapshot nguyên tử liên bảng. Producer/service phải kiểm; harness06.04 chỉ thử constraint/transaction, API/producer10/12 phải kiểm các quyền này.
- Cùng transaction giữ business write, revision, event và recipients; state row FOR SHARE phối hợp activation UPDATE; class→resource→submission/membership phối hợp event với join/leave. Nguồn hiện tại chưa có toàn bộ khóa này, cần sửa/test trong10, không coi schema là đã giải quyết race.

### Quản lý migration đề xuất

Không thêm Flyway/Liquibase hay dependency ở bước này. Sau duyệt06.02,06.03 tạo SQL versioned `backend/src/main/resources/db/migration/V001__stabilization_publish_notifications.sql` và cập nhật canonical schema.sql cho DB sạch. Áp SQL một lần bằng psql ON_ERROR_STOP và single transaction trên DB riêng có snapshot; dùng transaction advisory lock và kiểm điều kiện baseline để lỗi/rollback rõ nếu DB không đúng, không nuốt lỗi bằng IF NOT EXISTS cho schema sai. Không tự migrate DB người dùng hoặc auto-DDL lúc app startup; ghi phiên bản/SHA/DB trong log vận hành, không thêm bảng migration thứ15 trong đề xuất này.

Migration legacy: thêm published_at NULL không DEFAULT/backfill, grade_revision=0 cho row cũ; tạo3bảng trống trừ state singletonNULL. Không sinh event/recipient từ score/createdAt. Kiểm hai đường DBsạch/legacy UTF8, counts/FK/file SHA trước–sau, JPA validate baseline và read API; phần publishedAt writer/JPA mới phải được bổ sung cùng feature08/09. Nếu yêu cầu JPA validate phát hiện mapping bổ sung cần thiết, dừng báo đúng sai khác, không đổi guard/test.

Kích hoạt Notifications chỉ ở10 khi producer/API đã sẵn sàng, bằng clock_timestamp() một lần; rollback transaction không để event giả; replay không mở rộng recipient. Bản ghi cutoff/readAt phải sống qua app restart và restart DB thử riêng. Không reset cutoff để chạy lại test trên DB đang dùng; tạo fixture/DB mới.

### Kết quả thử06.03/run-01 ngày09/12/2026

Canonical schema vàV001 đã được viết theo hợp đồng; chỉ áp trênclean/legacyDBriêng, chưa ápDBứngdụng/người dùng. HaiDBđều14bảng, legacygiữNULLPublish/revision0/cutoffNULL và mọi giá trị/quan hệ/file. GATE06-03 **chưaĐạt**:15/16kiểm đã chạyĐạt; metadata khác duy nhấtCRLF/LF trong mã hàmprotect_notification_state. Chẩn đoán đọc-only normalize khớp, chưa sửacomparator/rerun. ORM/API,6kiểmguard/replay/late-rollback và06.04chưa chạy. Xem [report](../evidence/stabilization/STAB-06/STAB-06.03/run-01/report.md); chờ ý kiến người giao việc trước phần tiếp.


### Kết quả kiểm lại06.03/run-02 ngày09/12/2026

Người giao việc đã duyệt normalizeCRLF/LF trongcomparator vàkiểmlạitoàn06.03. Đã dùngDBmới,giữrun-01:22/22migration,21/21ORM/API,6/6mapping vàbrowserStudent0.00/10Đạt;Word5trangđãxemđủ. Khôngđổischema/V001đểnénewline;giữmọikiểmcấutrúc/cột/logic. [Report](../evidence/stabilization/STAB-06/STAB-06.03/run-02/report.md). GATE06-03Đạt;chưa06.04/producer/API/UI mới. DBcũgiữnguyên,cutofftrênDBmigratevẫnNULL,khôngbackfill. Người giao việc yêu cầucommit/pushmốcnàytrước06.04.


### Nghiệm thu06.04 ngày09/12/2026 — chỉ dữ liệu/harness

Sau khi06.03Đạt vàcommit/push7e8fccf,06.04dùngcontainer/DBUTF8riêng15434:47/47SQLconstraint/rollback/unique/readAt/cutoff,9/9app-DBrestart và4/4persistencerecheckĐạt. Snapshot9event/11recipient/1read giữnguyên qua3lầnkhởiđộngapp và1DBrestart;cutoffwriteoncevẫnngănreset,canonicalreapplykhôngresetdata. Đây làfixtureSQL,khôngproducer/endpoint/UIruntime. [Report/Word](../evidence/stabilization/STAB-06/STAB-06.04/run-01/report.md), [authorizationreview/matrix13TC](../evidence/stabilization/STAB-06/STAB-06.04/run-01/authorization-review.md). STAB-06Đạt4/4GATE,khôngnhậnDATA-02trọnluồng hoặcACNotificationsĐạt;nghiệpvụ/quyền/target/cache/failureUIphảikiểm10/11/12. CutofftrênDBharnessđượcbậtchỉđểkiểm,tínhnăngbảnngườidùngchưabật/migrate;containerthửdừngvàgiữvolume.

### Nghiệm thu STAB-10 ngày 20/12/2026 — ánh xạ JPA, migration 2 đường và bàn giao backend cho STAB-11

Toàn bộ schema 14 bảng (`schema.sql` và `V001__stabilization_publish_notifications.sql` giữ nguyên tuyệt đối SHA-256 đã chốt ở STAB-06, không thêm dependency mới trong `pom.xml`) đã được nghiệm thu trên mã backend STAB-10 hoàn chỉnh tại [STAB-10.05/run-01](../evidence/stabilization/STAB-10/STAB-10.05/run-01/report.md) ([chi tiết migration](../evidence/stabilization/STAB-10/STAB-10.05/run-01/migration-validation.json), [đối chiếu hợp đồng](../evidence/stabilization/STAB-10/STAB-10.05/run-01/contract-crosscheck.json)):

- **Kiểm 2 đường trên DB UTF-8 `LOCALE 'C'` riêng (`learnclass-stab10-05-pg`, `127.0.0.1:15441`) — 8/8 Đạt (`TC-STAB-DATA-02`):** Đường 1 (`learnclass_stab10_05_fresh` từ `schema.sql`) và Đường 2 (`learnclass_stab10_05_legacy` từ 11 bảng gốc commit `de88a1c` kèm dữ liệu & file legacy thật, nâng cấp một lần qua `V001` bằng `psql -X -v ON_ERROR_STOP=1 --single-transaction`) đạt **100% tương đồng cấu trúc** (14 bảng, toàn bộ cột/kiểu/null/default, 54 constraint, 35 index, 2 trigger `guard_notification_state_row`/`guard_notification_state_truncate`, hàm `protect_notification_state` sau chuẩn hóa CRLF→LF theo quy tắc đã duyệt ở STAB-06.03). Dữ liệu & SHA-256 file legacy bảo toàn 100%, `published_at = NULL` (0 backfill), `submission.grade_revision = 0`, `notification_state = (1, NULL)`, `0` event/notification.
- **Hibernate `ddl-auto=validate` & regrade bài cũ sau cutoff:** JAR STAB-10 khởi động sạch với `ddl-auto=validate` (14/14 JPA repository hợp lệ, 0 lỗi schema) trên cả hai DB; đọc API legacy `200` (`publishedAt = null`, notifications rỗng); sau khi bật cutoff một lần trên `learnclass_stab10_05_legacy` và sửa điểm submission legacy `7.50 → 8.50`, DB và API ghi nhận đúng `grade_revision = 1` và 1 event `ASSIGNMENT_GRADE_UPDATED` (`scoreBefore = 7.50`, `scoreAfter = 8.50`, không tạo giả `ASSIGNMENT_GRADED`).
- **Hồi quy & ranh giới bàn giao:** `mvn -B -o clean verify` **348/348 Đạt** (58 suite, 0 fail/error/skip, `HHH90003004=false`), live API bàn giao **8/8 Đạt**, `secretScan=PASS`; khóa `FOR SHARE`, thứ tự khóa `class → resource → submission/membership`, `clock_timestamp()` UTC microsecond và trigger write-once (`ERRCODE 23514` sống qua restart JVM + Docker PostgreSQL ở `STAB-10.04`) đã chứng minh runtime. **DB ứng dụng/người dùng chưa tự migrate và chưa bật cutoff**; `AC-NOTI-01..06` và kiểm thử giao diện/trình duyệt `NOTI-09/10/11/13` thuộc `STAB-11`/`STAB-12`.

---

## PART-B — ERD & Migration `V002` gọn (đã triển khai)

Nguồn: [Spec Phần B](part-b/spec.md) (`PB-D-04`) và [docs/api.md §PART-B](api.md). Thiết kế chốt ở Wave 0 (27/12/2026), **đã triển khai ở `PB-03` (`e472277`)**: `schema.sql` có đủ 15 bảng và có file `V002__part_b_hide_and_notifications.sql`. `G08` dùng bảng này từ `PB-04`, Notifications mở rộng từ `PB-05`.

Sau `V002`: **15 bảng** = 14 bảng của `V001` + 1 bảng mới `user_hidden_class` + mở rộng `CHECK` constraint trên `notification_event`. **Không** thay đổi bất kỳ PK/FK/dữ liệu cũ nào và **không** thêm bảng cho `G09` hay nhiều file `G12` (để sau ở `V003`).

### 1. Bảng mới thứ 15: `user_hidden_class` (`G08`)

| Cột | Kiểu & Ràng buộc | Ghi chú |
|---|---|---|
| `user_id` | `BIGINT NOT NULL REFERENCES users(id)` | Người dùng ẩn lớp (Teacher hoặc Student) |
| `class_id` | `BIGINT NOT NULL REFERENCES classes(id) ON DELETE CASCADE` | Lớp được ẩn; `ON DELETE CASCADE` đảm bảo không cản `CL-05` xóa lớp rỗng |
| `hidden_at` | `TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()` | Thời điểm ẩn theo giờ DB server UTC |
| **PK** | `PRIMARY KEY (user_id, class_id)` | Mỗi người dùng ẩn 1 lớp tối đa 1 dòng (idempotent) |

Index hỗ trợ: `idx_user_hidden_class_class_id ON user_hidden_class(class_id)` (hỗ trợ xóa lớp nhanh); khóa chính `(user_id, class_id)` phục vụ trực tiếp truy vấn danh sách lớp theo `user_id`.

```mermaid
erDiagram
    users ||--o{ user_hidden_class : "hides"
    classes ||--o{ user_hidden_class : "hidden_by"
    user_hidden_class {
        bigint user_id PK,FK
        bigint class_id PK,FK
        timestamptz hidden_at
    }
```

### 2. Mở rộng `CHECK` constraint của `notification_event` (`Notifications mở rộng`)

Không thêm cột mới vào `notification_event` hay `notification`. Migration `V002__part_b_hide_and_notifications.sql` chỉ `DROP CONSTRAINT` + `ADD CONSTRAINT` trên bảng `notification_event` để bổ sung 2 nhánh hợp lệ cho Teacher bên cạnh 5 nhánh Student hiện có:
- `type = 'ASSIGNMENT_SUBMITTED'` ↔ `source_type = 'SUBMISSION' AND event_family = 'SUBMITTED' AND source_version = 1 AND target_type = 'ASSIGNMENT' AND score_before IS NULL AND score_after IS NULL`
- `type = 'CLASS_MEMBER_JOINED'` ↔ `source_type = 'CLASS_MEMBER' AND event_family = 'JOINED' AND source_version = 1 AND target_type = 'CLASS' AND score_before IS NULL AND score_after IS NULL`

### 3. Quy tắc kiểm migration `V002` (bắt buộc ở `PB-03`)

- Tệp migration: `backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql` (chạy `--single-transaction -v ON_ERROR_STOP=1`, có kiểm tra điều kiện tiên quyết đã có 14 bảng `V001`) + đồng bộ `backend/src/main/resources/schema.sql` thành 15 bảng.
- Kiểm 2 đường trên DB UTF-8 riêng: (1) DB mới sạch từ `schema.sql` vs (2) DB 14 bảng `V001` có dữ liệu thật & `notification_state.activated_at` đã bật → nâng cấp qua `V002`.
- Kết quả bắt buộc: cấu trúc 15 bảng/constraint/index/trigger khớp 100%, Hibernate `ddl-auto=validate` sạch, bảo toàn 100% hàng dữ liệu cũ, `notification_state.activated_at` không đổi tới microsecond và **0** thông báo backfill.

### 4. Kết quả kiểm chứng `PB-03` (`V002` gọn — 15 bảng, 2026-12-27)

- **SHA-256 kiểm chứng:** `V002__part_b_hide_and_notifications.sql` = `c4bc4e4d9bdbfc0726667a2d64fc646bd5a25114c1b1fa62914c18d2ddf2e8eb`, `schema.sql` (15 bảng) = `baa7c1cf08cd416ebc97b39ce0ac0e47ca35500b7701b0c57145741befc55774`, `V001__stabilization_publish_notifications.sql` bất biến = `e92ec0e92679109ab929b401bea36ff23c2a03e95c3a0919192531b5d53be8a7`.
- **Harness 2 đường (`GATE-PB-03-02`):** `docs/tests/part-b/harness/v002/verify_v002_migration.py` đạt **27/27 PASS** trên 3 DB UTF-8 cô lập (`learnclass_pb03_clean_run1`, `learnclass_pb03_legacy_run1`, `learnclass_pb03_guard_run1`): đúng 15 `BASE TABLE`, `shape()` (columns/constraints/indexes/triggers/functions) khớp 100% (raw catalog `59834` byte trùng từng byte), dữ liệu & MD5/SHA-256 14 bảng cũ + `notification_state.activated_at` (`2026-12-14 15:00:00.987654+07`) nguyên vẹn tới microsecond, `0` backfill (`notification_event=2`, `notification=3`), `user_hidden_class=0`, replay lần 2 bị từ chối và xung đột DDL muộn (`idx_user_hidden_class_class_id`) trên `guard` rollback 100%.
- **Ràng buộc SQL, Hibernate `ddl-auto=validate` & Full Backend Suite (`GATE-PB-03-03`):** `verify_v002_constraints.py` đạt **37/37 PASS** (PK `23505`, `ON CONFLICT DO NOTHING`, `ON DELETE CASCADE` khi xóa lớp rỗng `CL-05`, 2 nhánh Teacher `ASSIGNMENT_SUBMITTED` & `CLASS_MEMBER_JOINED` hợp lệ & từ chối mọi biến thể sai `23514`, bảo toàn 5 nhánh Student cũ và trigger write-once `notification_state`); Hibernate `ddl-auto=validate` khởi động sạch trên cả 2 DB 15 bảng (`clean` và `legacy`); full backend `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập đạt **362/362 PASS** (`0` fail/error/skip, `HHH90003004=0`).
- **Ranh giới:** Chỉ chốt `AC-PB-DB-01` (`PB-03`); chưa bao gồm API/producer `PB-04` (`G08`) hay `PB-05` (`Notifications mở rộng`). Bằng chứng lưu tại `evidence/test-logs/part-b-pb-03/`.

### 5. Đối chiếu ERD & Schema thực tế mốc bàn giao tuần 16 (`REL-01.03` — 28/12/2026)

- **15 bảng thực tế trong `backend/src/main/resources/schema.sql`:** `users`, `classes`, `class_member`, `document`, `quiz`, `question`, `question_option`, `quiz_attempt`, `quiz_answer`, `assignment`, `submission`, `notification_state`, `notification_event`, `notification`, `user_hidden_class`.
- **Ánh xạ ORM & runtime đã chốt toàn bộ Wave 3 (`PB-04` `d56b368`, `PB-05` `c33c75b`, `QA-01`, `QA-02`):** 15/15 JPA repository (gồm `UserHiddenClass` / `UserHiddenClassRepository` và đủ 7 loại `NotificationType` khớp 100% `ck_notification_event_identity` & `ck_notification_event_scores`) đều vượt qua Hibernate `spring.jpa.hibernate.ddl-auto=validate` (`0` lỗi schema, `HHH90003004=0`).
- **Đường nâng cấp dữ liệu đã kiểm chứng:** DB mới áp trực tiếp `schema.sql` (15 bảng); DB 11 bảng áp `V001` → `V002`; DB 14 bảng áp `V002` (`--single-transaction -v ON_ERROR_STOP=1`). `0` sai lệch giữa ERD, `schema.sql`, `V001`/`V002` và runtime (`evidence/test-logs/sprint-3-rel-01/contract-sync-audit.json`).
