# Bộ kiểm thử nghiệm thu — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Spec Phần B](../../part-b/spec.md) · [Plan Phần B](../../../plans/part-b/README.md) · [Kiến trúc Code Test](test-architecture.md) · [18 TC Phần B](cases.md) · [Quy tắc dừng hỏi](../../../plans/part-b/execution-rules.md) · [Kết quả hiện hành](results.md)

## 1. Cách sử dụng

Mỗi task trong Wave 1–3 có một file GATE riêng trong [gates/](gates/) liệt kê các phép kiểm `GATE-*` bắt buộc, lớp code test tự động cần viết, cách chạy và mong đợi. **Phải đạt 100% GATE và mọi biến thể đã ghi mới được qua task.** Không đạt, Chưa chạy hoặc skipped đều chặn.

Toàn bộ 18 TC trong [cases.md](cases.md) (và các TC gốc `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03`) là nguồn kịch bản sản phẩm; file GATE phân việc kiểm theo step/task và quy định ranh giới không nhận PASS vượt cấp (ví dụ `PB-03` chỉ kiểm DB/harness, không nhận `AC-PB-G08` hay `AC-PB-NOTI-01/02`). Kết quả thực tế ghi tách riêng tại [results.md](results.md).

### Dữ liệu và môi trường thử chuẩn

- Dùng DB UTF-8 thử riêng (`template0`, `UTF8`, `LOCALE 'C'`), cổng thử riêng và thư mục upload thử riêng; **tuyệt đối giữ nguyên** `learnclass-postgres`, dữ liệu dev và server người dùng.
- Bộ tài khoản thử chuẩn: `Teacher A` (chủ Lớp A, Lớp B, Lớp rỗng R), `Teacher B` (chủ Lớp C ngoài quyền), `S1` & `S2` (thành viên Lớp A trước hạn), `Snew` (vào lớp sau hạn có kiểm soát `joinedAt`), `S3` (ngoài Lớp A).
- Bộ dữ liệu thử chuẩn: tên lớp 150 ký tự + `Description` dài, tài liệu `.pdf`, `.docx`, `.txt` (gồm chuỗi XSS `<script>alert(1)</script>`), file sai định dạng `.png` / quá 10 MB; Quiz/Assignment Draft & Published (gồm legacy `published_at IS NULL`), trước/sau hạn, điểm `null` / `0` / `6.67` / `8`, lượt nộp đang xử lý (`onTimeProcessing`).
- Browser kiểm đủ chuột + bàn phím (`Tab`, `Enter`, `Space`, `Escape`), `F5`, đăng xuất/đổi tài khoản, viewport `768`/`1105`/`1920` (bổ sung **`390×844`** ở `PB-06`).

## 2. Danh mục file GATE theo task

| Wave | Task / File GATE | Số GATE bắt buộc | Plan |
|---|---|---:|---|
| Wave 1 | [LP-02..LP-04 — Tiến độ Assignment & Thống kê Server](gates/wave1-lp-02-04.md) | 5 | [LP-02](../../../plans/sprint-3/lp-02-assignment-progress.md) · [LP-03](../../../plans/sprint-3/lp-03-completion-counts.md) · [LP-04](../../../plans/sprint-3/lp-04-score-statistics.md) |
| Wave 2 | [PB-01 — Sidebar 7 mục & B07/B09/B10](gates/pb-01-nav-and-globals.md) | 4 | [PB-01](../../../plans/part-b/pb-01-nav-and-globals.md) |
| Wave 2 | [PB-02 — Gói UI/UX Polish](gates/pb-02-ui-polish.md) | 4 | [PB-02](../../../plans/part-b/pb-02-ui-polish.md) |
| Wave 3 | [PB-03 — Migration V002 gọn (15 bảng)](gates/pb-03-v002-migration.md) | 3 | [PB-03](../../../plans/part-b/pb-03-v002-migration.md) |
| Wave 3 | [PB-04 — G08 Hide lớp cá nhân & bố cục lớp](gates/pb-04-hide-classes.md) | 3 | [PB-04](../../../plans/part-b/pb-04-hide-classes.md) |
| Wave 3 | [PB-05 — Notifications mở rộng (Teacher + Read all)](gates/pb-05-notifications-ext.md) | 4 | [PB-05](../../../plans/part-b/pb-05-notifications-ext.md) |
| Wave 3 | [PB-06 — G07, G06, G11 (Preview/Batch), G02 (390px)](gates/pb-06-ext-mobile.md) | 4 | [PB-06](../../../plans/part-b/pb-06-status-account-docs-mobile.md) |

**Tổng cộng:** **27 GATE bắt buộc** (`5` Wave 1 + `22` Wave 2–3).

## 3. Ma trận AC → TC → Task nghiệm thu

| AC đang áp dụng | TC đối chứng | Task nghiệm thu |
|---|---|---|
| `AC-LP-02` | `TC-LP-02-01` | Wave 1 (`LP-02`) |
| `AC-LP-03` | `TC-LP-03-01`, `TC-LP-03-02` | Wave 1 (`LP-03`) |
| `AC-LP-04` | `TC-LP-04-01`, `TC-LP-04-02`, `TC-FE-PRG-01-01..03` | Wave 1 (`LP-04`) |
| `AC-PB-NAV-01` | `TC-PB-01` | `PB-01` |
| `AC-PB-NAV-02` | `TC-PB-01` | `PB-01` |
| `AC-PB-B07` | `TC-PB-02` | `PB-01` |
| `AC-PB-B09` | `TC-PB-03` | `PB-01` |
| `AC-PB-B10` | `TC-PB-04`, `TC-PB-05` | `PB-01` (cần `LP-02..04`) |
| `AC-PB-POL-01` | `TC-PB-06` | `PB-02` |
| `AC-PB-POL-02` | `TC-PB-06` | `PB-02` |
| `AC-PB-POL-03` | `TC-PB-07` | `PB-02` |
| `AC-PB-POL-04` | `TC-PB-07` | `PB-02` |
| `AC-PB-POL-05` | `TC-PB-08` | `PB-02` |
| `AC-PB-POL-06` | `TC-PB-09` | `PB-02` |
| `AC-PB-POL-07` | `TC-PB-10` | `PB-02` |
| `AC-PB-DB-01` | `TC-PB-11` | `PB-03` |
| `AC-PB-G08` | `TC-PB-12` | `PB-04` |
| `AC-PB-NOTI-01` | `TC-PB-13` | `PB-05` |
| `AC-PB-NOTI-02` | `TC-PB-14` | `PB-05` |
| `AC-PB-G07` | `TC-PB-15` | `PB-06` |
| `AC-PB-G06` | `TC-PB-16` | `PB-06` |
| `AC-PB-G11` | `TC-PB-17` | `PB-06` |
| `AC-PB-G02` | `TC-PB-18` | `PB-06` |

## 4. Ma trận Test Cũ Bị Ảnh Hưởng (Regression Impact Control)

Khi triển khai Phần B theo các quyết định đã chốt (`PB-D-01..04`), Agent Dev **chỉ được cập nhật đúng phần kỳ vọng thay đổi** dưới đây và **nghiêm cấm làm yếu hoặc xóa các assertion bảo mật/phân quyền**:

| Task | Test cũ bị ảnh hưởng | Được phép cập nhật (theo quyết định đã chốt) | CẤM thay đổi / Phải bảo toàn 100% |
|---|---|---|---|
| **Wave 1 (`LP-02..04`)** | `QuizProgressIntegrationTest.java`; `frontend/test/assignmentProgress.test.js`, `quizProgress.test.js` | Bổ sung assertion kiểm trường `stats` từ server (`eligible`, `completed`, `incomplete`, `average`, `max`, `min`, `submitted`, `graded`) và nguồn gọi API progress Assignment mới. | Giữ nguyên mọi assertion `401`/`403`/`404`/`400`, lọc `joinedAt <= deadline`, lazy auto-submit Quiz, giữ điểm `0` khác `null`, và test 3 múi giờ `TZ`. |
| **`PB-01`** | Kịch bản đối chiếu `STAB-07` (`TC-STAB-NAV-01/02`) | Cập nhật kỳ vọng Sidebar thành 7 mục (`PB-D-02`) và 3 route `/home`, `/documents`, `/results` mở trang thật thay vì redirect `/classes`. | Giữ nguyên đích mặc định `/classes` sau login, auth guard `401` khi chưa đăng nhập, toàn bộ route trong lớp và kiểm quyền `403`/`404`. |
| **`PB-05`** | `NotificationTargetGuardAndTeacherEmptyIntegrationTest.java`, `NotificationStorageAndApiIntegrationTest.java` (dòng 252–253), `NotificationProducerIntegrationTest.java` (dòng 433, 469–470), `NotificationCutoffAndMembershipIntegrationTest.java` (dòng 358–359, 380), `NotificationReliabilityAndConcurrencyIntegrationTest.java` (dòng 355, 374, 395, 414, 465–466, 485–486, 630–631); `frontend/test/notificationData.test.js` | Cập nhật đúng phần kỳ vọng Teacher nay nhận 2 event `ASSIGNMENT_SUBMITTED` (nộp lần đầu) & `CLASS_MEMBER_JOINED` (join mới sau cutoff) (`PB-D-04`) và gọi được `PATCH /{id}/read` (ID không tồn tại trả `404`), `GET /{id}/target`, `PATCH /read-all`; bổ sung lọc `source_type` tại 4 câu SQL đếm event rollback (`355, 374`: `DOCUMENT`; `395, 414`: `QUIZ`/`ASSIGNMENT`) và `AND event_family = 'GRADE_CHANGED'` tại 3 câu SQL đếm event chấm điểm. | **Cấm bỏ** các assertion: Teacher không nhận thông báo cho thao tác do chính mình làm (upload/Publish/chấm), không nhận khi Student thay file hoặc join lặp, ID thông báo của người khác (`s1Noti`) vẫn `403` và giữ nguyên `read_at`, không nhận lớp Teacher khác (`403`), masking `Content unavailable`, không lộ dữ liệu ngoài quyền, không backfill trước cutoff cho `s1`/`s2`/`snew`, và toàn bộ assertion rollback (`document=0`, `status='DRAFT'`, `published_at IS NULL`, `notification(s1,s2)=0`, `filesBefore==after`)/`grade_revision`/score. |
| **Toàn đợt** | Mọi test `403` Student upload Doc / xem Members (`ClassViewsIntegrationTest`, `DocumentUploadIntegrationTest`, `JwtAuthFilterIntegrationTest`) | **Không được sửa** (`PB-D-03` loại bỏ `G10`). | 100% ma trận quyền `Spec.md §4.2` & `U-14`. |

## 5. Phần không nghiệm thu trong đợt này

`G10` (loại bỏ), `G09` (Stream Note/`@tag`), `G12` nhiều file Assignment, Archive toàn lớp, DOCX preview, Notifications Realtime/Email/Push không có GATE/TC và không được đánh dấu Đạt. `QA-01`, `QA-02`, `REL-01` thực hiện sau khi hoàn tất toàn bộ 27 GATE ở bảng trên.
