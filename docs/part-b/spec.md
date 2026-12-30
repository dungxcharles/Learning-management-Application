# LearnClass — Đặc tả triển khai Đợt Phần B & Tiền quyết (`PART-B v1.0`)

Ngày cập nhật: 27/12/2026. Phiên bản: `PART-B v1.0`. Nhánh: `feat/remaining`, nền `main` (`1c5194f` — đã hoàn tất Sprint 1–2, Sprint 3 `AS-07..10`/`QZ-11`/`LP-01`, toàn bộ `STAB-00..12` Phần A và CR chấm bài trực tiếp).

**Phần I (Mục 1–8) là toàn bộ yêu cầu và tiền quyết cần triển khai trong đợt này. Phần II (Mục 9) là các mục loại bỏ hoặc để sau, tuyệt đối chưa triển khai.** Các quyết định phạm vi `PB-D-01` đến `PB-D-04` đã được người phụ trách chốt ngày 27/12/2026.

Nguồn yêu cầu của đợt là `docs/part-b/spec.md`, bổ sung cho [Spec gốc](../../Spec.md) và [Spec STAB v1.1 Phần A](../stabilization/spec.md). Mọi quy tắc phân quyền, bảo mật file, Deadline server UTC, chấm điểm trực tiếp (`fileVersion` 64-hex) và write-once cutoff Notifications hiện hành tiếp tục áp dụng, trừ phần điều hướng Sidebar được cập nhật tường minh bởi quyết định `PB-D-02`. [Plan triển khai](../../plans/part-b/README.md), [Hợp đồng API](../api.md), [ERD & V002](../erd.md) và [Bộ test & GATE](../tests/part-b/README.md) đối chiếu trực tiếp các mã AC trong tài liệu này.

---

## PHẦN I. CẦN TRIỂN KHAI TRONG ĐỢT NÀY

### 0. Bảng quyết định phạm vi đã chốt (`PB-D-01`..`PB-D-04`)

| Mã | Quyết định đã chốt | Phạm vi / Tác động |
|---|---|---|
| **PB-D-01** | Triển khai tuần tự 3 Wave sau Wave 0 tài liệu: **Wave 1** (`LP-02..04`) → **Wave 2** (`PB-01` Sidebar 7 mục + `B07/B09/B10`, `PB-02` Polish `G01/G03/G04/G05/G11-nhẹ/G12-nhẹ/G13`) → **Wave 3** (`PB-03` migration `V002` gọn, `PB-04` `G08` Hide lớp cá nhân, `PB-05` Notifications mở rộng Teacher + `Mark all as read`, `PB-06` `G07/G06/G11/G02`). | Mọi case phải đạt đủ GATE & code test bắt buộc mới qua bước; không nhảy Wave. |
| **PB-D-02** | Khôi phục đầy đủ 7 mục Sidebar theo thứ tự: **Home → Notifications → Classes → Documents → Quizzes → Assignments → Results**. | Cập nhật `AC-NAV-01`/`AC-NAV-02` của STAB Phần A; bỏ redirect `/home`, `/documents`, `/results` về `/classes`. Trang mặc định sau đăng nhập giữ `/classes`. |
| **PB-D-03** | **LOẠI BỎ `G10`** (Student upload Document và xem danh sách Members). | Bảo toàn 100% ma trận quyền `Spec.md §4.2`, `U-14` và toàn bộ test `403` hiện hành. |
| **PB-D-04** | **Migration `V002` gọn:** chỉ thêm bảng `user_hidden_class` (`G08` Hide lớp cá nhân) và mở rộng `CHECK` constraint trên `notification_event` cho 2 sự kiện Teacher (`ASSIGNMENT_SUBMITTED`, `CLASS_MEMBER_JOINED`). | Dời `G09` (Stream Note/`@tag`/file bài đăng), `G12` phần nhiều file Assignment, Archive toàn lớp, chuyển đổi DOCX ngoài dependency và Notifications realtime/email/push sang `V003` / đợt sau. |

---

### 1. Tiền quyết MVP — Learning Progress Tracking (`LP-02`, `LP-03`, `LP-04`) [Wave 1]

Khoảng trống hiện tại: Backend mới có `GET /classes/{classId}/progress?type=quiz&id={quizId}` (`LP-01`) trả roster Quiz, chưa có nhánh `type=assignment` và chưa có object `stats` tính từ server; Frontend đang tạm ghép 2 API của `AS-06` và tính trung bình bằng số thực JS (`Math.round(...)/100`). Hoàn tất `LP-02..04` trên server là tiền quyết bắt buộc cho `B10` (Results toàn cục Teacher) và `G07`.

| Mã AC | Điều kiện nghiệm thu (truy vết `Spec.md §7.6 & §12.6`) |
|---|---|
| **AC-LP-02** | Teacher chủ lớp gọi `GET /api/v1/classes/{classId}/progress?type=assignment&id={assignmentId}` thấy đúng danh sách học sinh thuộc diện phải làm (`joinedAt <= currentDeadline`) với 4 trạng thái `NOT_SUBMITTED`, `SUBMITTED`, `GRADED`, `MISSING` (cùng trạng thái tạm `PROCESSING` / cờ `onTimeProcessing` khi có lượt nộp đúng hạn đang xử lý), `submittedAt`, `score` (kể cả `0`), `feedback`, `gradedAt`. |
| **AC-LP-03** | Server tính và trả thống kê hoàn thành `stats` (`eligible`, `completed`, `incomplete`; riêng Assignment bổ sung `submitted`, `graded`) nhất quán với bảng chi tiết. Học sinh vào sau hạn bị loại khỏi mẫu số `eligible`. Lượt nộp Assignment đầu tiên đang xử lý (`onTimeProcessing = true`, chưa lưu `Submission`) chưa được tính vào `completed`/`submitted`; chỉ tăng sau khi lưu thành công. |
| **AC-LP-04** | Server tính `average`, `max`, `min` chỉ trên tập bài đã có điểm thực tế (`SUBMITTED` của Quiz; `GRADED` của Assignment — **bao gồm điểm `0`**). `average` tính bằng `BigDecimal` với `RoundingMode.HALF_UP` làm tròn 2 chữ số thập phân. Khi chưa có học sinh nào có điểm, cả 3 trường trả `null` và giao diện hiển thị `"—"` (không hiển thị `0`). |

Quy tắc cụ thể cần thực hiện cùng các AC:
- Kiểm quyền Teacher chủ lớp (`401` chưa login, `403` Teacher khác hoặc Student) **trước** truy vấn item/roster; sai/thiếu `type` hoặc `id` trả `400 VALIDATION_ERROR`; lớp mất hoặc bài không tồn tại/`DRAFT`/khác lớp trả `404 NOT_FOUND`.
- Không trả `storedFilePath`, mật khẩu/hash hay chi tiết câu hỏi/đáp án Quiz trong response progress.
- Thứ tự roster ổn định: `joinedAt ASC`, tie-break `studentId ASC`. Khi gia hạn Deadline hợp lệ (`AS-09`/`QZ-11`), mẫu số `eligible` tự tính lại theo Deadline hiện hành.
- Sửa điểm/nhận xét Assignment (`AS-08` hoặc CR `1c5194f`) phản ánh ngay ở cả bảng chi tiết lẫn thẻ `stats` ở lần tải tiếp theo.
- Frontend `progressService.js` và `ProgressTab.jsx` đọc trực tiếp `stats` từ server cho cả Quiz và Assignment (không tự tính lại công thức điểm trung bình ở client).

---

### 2. Thanh bên 7 mục và ba trang toàn cục (`B07`, `B09`, `B10`) [Wave 2 — `PB-01`]

Hiện trạng: `routes.jsx` đang redirect `/home`, `/documents`, `/results` về `/classes`; các file cũ `HomePage.jsx`, `OverviewDocumentsPage.jsx`, `ResultsPage.jsx` vẫn import `legacyOverviewService.js` đọc `mock/db.js`. Đợt này thay thế hoàn toàn bằng API thật theo mô hình `overviewService.js` (`STAB-08`/`STAB-09`) và `LP-01..04`.

#### 2.1. Thanh bên trái (cập nhật `AC-NAV-01` & `AC-NAV-02` theo `PB-D-02`)

**Teacher và Student có cùng 7 mục trên Sidebar theo đúng thứ tự dưới đây:**

| Thứ tự | Mục trên Sidebar | Route | Nội dung khi bấm |
|---:|---|---|---|
| 1 | Home | `/home` | Tổng hợp hoạt động gần đây và hạn sắp tới từ dữ liệu thật across các lớp được phép truy cập. |
| 2 | Notifications | `/notifications` | Trang thông báo thật (`STAB-11` + mở rộng Teacher/`Mark all as read` ở `PB-05`). |
| 3 | Classes | `/classes` | Danh sách lớp sở hữu / đã tham gia; giữ là **trang mặc định sau đăng nhập**. Active khi ở `/classes` hoặc `/classes/:id/*`. |
| 4 | Documents | `/documents` | Danh sách tài liệu toàn cục từ các lớp có quyền, có bộ lọc lớp thật và tải xuống qua API JWT. |
| 5 | Quizzes | `/quizzes` | Danh sách Quiz toàn cục (`STAB-08` + bộ lọc trạng thái nâng cao ở `PB-06`). |
| 6 | Assignments | `/assignments` | Danh sách Assignment toàn cục (`STAB-08` + bộ lọc trạng thái nâng cao ở `PB-06`). |
| 7 | Results | `/results` | Kết quả tổng hợp toàn cục: Student xem điểm cá nhân; Teacher xem thống kê hoàn thành và điểm trung bình từ nguồn `LP-01..04`. |

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| **AC-PB-NAV-01** | Sau đăng nhập, Sidebar hiển thị đúng 7 mục theo thứ tự `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`; mỗi mục mở đúng trang, có trạng thái đang chọn (`aria-current="page"`) và thao tác được bằng bàn phím. Trang mặc định sau đăng nhập vẫn là `/classes`. |
| **AC-PB-NAV-02** | Truy cập trực tiếp `/home`, `/documents`, `/results` khi chưa đăng nhập bị chuyển về `/login`; khi đã đăng nhập mở đúng trang với dữ liệu thật (không redirect về `/classes`, không đọc `legacyOverviewService.js` hay `mock/db.js`). Các đường dẫn trong lớp (`/classes/:id/*`) và quyền gốc giữ nguyên. |
| **AC-PB-B07** | `/documents` (Documents toàn cục) hiển thị tài liệu từ các lớp người dùng có quyền, có bộ lọc lớp thật, tải đúng file hiện hành qua API JWT (`GET /documents/{id}/download`) và mở đúng tài liệu trong lớp khi chọn. Phân biệt `Loading`, `Empty` và `Error + Retry`; không lộ tài liệu ngoài quyền. |
| **AC-PB-B09** | `/home` hiển thị hai khối dữ liệu thật: **Recent activity** (tối đa 15 mục mới nhất across các lớp theo quy tắc `publishedAt ?? createdAt` và tie-break của `STAB-09`, không hiện `DRAFT` cho Student, không dùng `Deadline` làm giờ đăng) và **Upcoming deadlines** (tối đa 6 mục `PUBLISHED` còn hạn theo `serverTime`, sắp xếp `deadline ASC`; Student loại bài đã `SUBMITTED`/`GRADED`). Bấm mỗi mục mở đúng đích trong lớp. |
| **AC-PB-B10** | `/results` có bộ lọc lớp thật và chuẩn giờ `GMT+7`. **Student** thấy các Quiz `SUBMITTED` và Assignment đã nộp (`Submitted` hiện `Awaiting grade`, `Graded` hiện điểm kể cả `0.00` — không nhầm `0` với chưa chấm). **Teacher** thấy các Quiz/Assignment `PUBLISHED` với `completed / eligible` và `average` khớp 100% nguồn `LP-01..04` (`—` khi chưa có điểm, `0.00` khi điểm `0`). |

Quy tắc cụ thể cần thực hiện cùng các AC:
- Mọi truy vấn đa lớp dùng chung cơ chế fan-out có giới hạn đồng thời (`<= 4`), `AbortController` và guard phiên `(userId, role, token)` để phản hồi cũ không bao giờ ghi đè bộ lọc mới hoặc rò dữ liệu khi đổi tài khoản.
- Khi 1 lớp lỗi trong lúc tải nhiều lớp: báo lỗi rõ bằng tiếng Anh + nút `Retry` chỉ tải lại phần lỗi (không biến màn hình thành Empty State giả và không fallback sang mock).
- Gỡ hoàn toàn import `legacyOverviewService.js` và `legacyStreamService.js` khỏi mọi trang sản phẩm; không để mã mock lọt vào bundle sản phẩm của 3 trang này.
- Với `B10` (Teacher): nghiêm cấm tự tính lại công thức `average`/`completed` ở client khác với `LP-01..04`.

---

### 3. Gói cải thiện UI/UX không đổi Schema (`G01`, `G03`, `G04`, `G05`, `G11-nhẹ`, `G12-nhẹ`, `G13`) [Wave 2 — `PB-02`]

Các cải thiện này xử lý trực tiếp nhóm polish đã ghi nhận trong báo cáo rà soát mà không thay đổi cấu trúc DB, không thay đổi phân quyền hay quy tắc khóa hiện hành.

| Mã AC | Nhóm gốc | Điều kiện nghiệm thu |
|---|---|---|
| **AC-PB-POL-01** | G01 | Bấm logo thương hiệu trên trang Welcome (`/`) hoặc khi đang ở cùng route sẽ cuộn về đầu trang (`top: 0`); cuộn mượt khi mặc định và cuộn tức thì khi bật `prefers-reduced-motion`. |
| **AC-PB-POL-02** | G03 | Nút CTA **Get started** trên trang Welcome điều hướng trực tiếp tới `/register`; giữ nguyên nút/liên kết **Sign in** tới `/login`. |
| **AC-PB-POL-03** | G04 | Hai trang `/login` và `/register` đồng bộ bố cục qua `AuthSplitLayout`; toàn bộ chữ hiển thị, nhãn trường, thông báo và artwork/chú thích đều 100% tiếng Anh theo `Spec.md §9.6` (không còn chữ tiếng Việt hiển thị trên UI). |
| **AC-PB-POL-04** | G05 | Trang `/register` có nút **Show / Hide** riêng cho cả `Password` và `Confirm password`, có `aria-label` & `aria-pressed` rõ ràng bằng tiếng Anh, dùng được bằng chuột & bàn phím, không làm mất giá trị đang gõ và không phá validation hay `STAB-02`. |
| **AC-PB-POL-05** | G11 (nhẹ) | Trong modal Upload/Edit Document: khi chọn file mới, tự động điền `Title` bằng tên file đã bỏ phần mở rộng **chỉ khi** `Title` đang trống hoặc chưa bị người dùng sửa tay; nếu người dùng đã nhập/sửa tay thì giữ nguyên. `DocumentPreviewModal` gỡ hoàn toàn nội dung giả `Sample Content`, chỉ hiện metadata trung thực + hành động mở/tải (trước khi Wave 3 bổ sung preview TXT/PDF thật). |
| **AC-PB-POL-06** | G12 (nhẹ) | Form tạo Assignment hỗ trợ nút **Save & Publish** gọi tuần tự tạo Draft rồi Publish; nếu Publish lỗi (ví dụ thiếu Deadline/Instructions), giữ đúng Draft vừa tạo và chuyển form sang chế độ sửa Draft đó kèm thông báo lỗi để sửa & Publish lại mà **không tạo bản ghi trùng**. Cải thiện nhóm nhập ngày/giờ Deadline rõ ràng `GMT+7`, giữ nguyên độ chính xác UTC microsecond và khóa `AS-09`. |
| **AC-PB-POL-07** | G13 | Form tạo/sửa Quiz có nhóm nút preset `Time Limit` phổ biến (`15`, `30`, `45`, `60`, `90` phút) điền nhanh vào ô nhập; vẫn cho nhập tay bất kỳ số nguyên `1..180` và bị vô hiệu hóa khi Quiz đã khóa `Time Limit` theo `QZ-11`. Card Quiz và Assignment hiển thị rõ nhãn múi giờ `GMT+7` cạnh Deadline. |

Quy tắc cụ thể cần thực hiện cùng các AC:
- Sửa `/login` và `/register` phải bảo toàn 100% các AC của `STAB-02` (`401 AUTH_INVALID` giữ form/username, phân biệt `401` hết phiên với `403`, lỗi trùng username tiếng Anh đúng trường).
- `Save & Publish` khi tạo Assignment phải chặn bấm đúp trong lúc đang gửi (`disabled` khi `submitting`) và lưu `draftId` ngay sau bước tạo Draft thành công để lần bấm lại gọi `PUT` + `POST /publish` trên đúng ID đó.
- Không sửa quy tắc lưu UTC hoặc làm tròn giây/microsecond của Deadline khi thêm nhãn `GMT+7`.

---

### 4. Migration `V002` gọn (15 bảng) [Wave 3 — `PB-03`]

Thiết kế tại [docs/erd.md §PART-B](../erd.md) theo quyết định `PB-D-04`: nâng cấp sạch từ 14 bảng (`V001`) lên **15 bảng** mà không ảnh hưởng dữ liệu cũ, không thêm bảng cho `G09`/`G12`.

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| **AC-PB-DB-01** | Tệp `backend/src/main/resources/db/migration/V002__part_b_hide_and_notifications.sql` và `backend/src/main/resources/schema.sql` (15 bảng) tạo cấu trúc tương đương 100% giữa hai đường (DB mới sạch từ `schema.sql` vs DB 14 bảng `V001` có dữ liệu thật + `activated_at` đã bật nâng cấp qua `V002` trong `--single-transaction`), vượt qua Hibernate `ddl-auto=validate`, bảo toàn 100% hàng/quan hệ/file cũ, giữ nguyên `notification_state.activated_at` tới microsecond và không tạo thông báo backfill. |

Quy tắc cụ thể cần thực hiện cùng AC:
- `V002` phải có kiểm tra baseline 14 bảng `V001` và từ chối chạy lặp (replay) trong cùng 1 transaction nguyên tử (nếu lỗi phải rollback sạch, không để nửa bảng/nửa constraint).
- `user_hidden_class` dùng `PRIMARY KEY (user_id, class_id)` và `class_id REFERENCES classes(id) ON DELETE CASCADE` để không cản `CL-05` xóa lớp rỗng.
- Mở rộng `CHECK` constraint của `notification_event` chỉ thêm đúng 2 nhánh hợp lệ (`ASSIGNMENT_SUBMITTED` và `CLASS_MEMBER_JOINED`), giữ nguyên 5 nhánh Student hiện có và từ chối mọi tổ hợp sai `source_type`/`event_family`/`target_type`/`score`.
- Không tự áp migration lên DB dev của người dùng; chỉ kiểm chứng trên DB UTF-8 riêng có tiền tố bảo vệ `learnclass_pb03_*`.

---

### 5. Hide lớp cá nhân và bố cục lớp (`G08`) [Wave 3 — `PB-04`]

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| **AC-PB-G08** | Cả Teacher và Student có thể **Hide** (ẩn cá nhân) và **Unhide** (hiện lại) một lớp mình có quyền truy cập. Trạng thái ẩn lưu bền vững trên server theo `(user_id, class_id)` (`user_hidden_class`), giữ sau `F5` và đăng nhập lại, **không ảnh hưởng** tới hiển thị của người dùng khác, không thu hồi tư cách thành viên hay quyền truy cập URL trực tiếp của lớp, và không cản `CL-05` xóa lớp rỗng. Trang `/classes` có mục/bộ lọc **Hidden classes** để xem và hiện lại lớp đã ẩn; thẻ lớp hiển thị gọn `Description` (xử lý văn bản dài không tràn, giữ nguyên quy tắc tên lớp 150 ký tự của `STAB-05`). |

Quy tắc cụ thể cần thực hiện cùng AC:
- `POST /api/v1/classes/{id}/hide` và `DELETE /api/v1/classes/{id}/hide` đều idempotent (`204 No Content`), kiểm quyền chủ lớp/thành viên (`401` chưa login, `403` ngoài lớp, `404` lớp không tồn tại).
- `GET /api/v1/classes` mặc định (`includeHidden=false`) trả lớp chưa ẩn; `GET /api/v1/classes?includeHidden=true` trả đầy đủ kèm trường `hidden: true|false`.
- Khi đổi tài khoản (`Sign out` / `Switch account`), state danh sách lớp và lớp ẩn phải được xóa sạch, không lộ danh sách của tài khoản trước.

---

### 6. Notifications mở rộng — Sự kiện Teacher & `Mark all as read` [Wave 3 — `PB-05`]

Kế thừa toàn bộ kiến trúc `STAB-10`/`STAB-11` (`DbClock` UTC microsecond, `FOR SHARE notification_state`, khóa thứ tự `class → resource → submission/membership`, write-once `activated_at`, transaction nguyên tử, idempotent `ON CONFLICT DO NOTHING`, masking `UNAVAILABLE`).

| Mã AC | Điều kiện nghiệm thu |
|---|---|
| **AC-PB-NOTI-01** | Khi Notifications đã bật (`activated_at IS NOT NULL`), **Teacher chủ lớp** nhận thông báo in-app cho đúng 2 sự kiện mới: (1) Student nộp Assignment lần đầu thành công (`ASSIGNMENT_SUBMITTED`, mở đích trang Submissions của Assignment), (2) Student tham gia lớp bằng Join Code thành công (`CLASS_MEMBER_JOINED`, mở đích tab Members của lớp). Không gửi thông báo cho thao tác do chính Teacher thực hiện, không gửi khi thay file Assignment hay join lặp idempotent, không gửi khi lỗi/rollback, không gửi bù dữ liệu trước cutoff. Teacher đánh dấu đọc (`PATCH /{id}/read`) và mở đích (`GET /{id}/target`) theo đúng quyền chủ lớp. |
| **AC-PB-NOTI-02** | Cả Student và Teacher có nút **Mark all as read** trên `/notifications` gọi `PATCH /api/v1/notifications/read-all`. Thao tác chỉ cập nhật các mục chưa đọc của **chính tài khoản hiện tại** (`COALESCE(read_at, clock_timestamp())`), **không** ghi đè `read_at` của các mục đã đọc từ trước, **không** tác động tới tài khoản khác, bền vững sau `F5`/đăng nhập lại; khi API lỗi hiển thị thông báo tiếng Anh và giữ nguyên trạng thái chưa đọc. |

Quy tắc cụ thể cần thực hiện cùng AC:
- Identity nghiệp vụ chống trùng: `(SUBMISSION, submission.id, SUBMITTED, 1)` và `(CLASS_MEMBER, member.id, JOINED, 1)`. Hai học sinh khác nhau nộp cùng 1 bài hoặc tham gia cùng 1 lớp là các `submission.id` / `member.id` khác nhau → mỗi học sinh tạo 1 sự kiện riêng cho Teacher.
- Bảo toàn 100% hành vi Student Notifications của `STAB-10/11` (`DOCUMENT_UPLOADED`, `QUIZ_PUBLISHED`, `ASSIGNMENT_PUBLISHED`, `ASSIGNMENT_GRADED`, `ASSIGNMENT_GRADE_UPDATED`).
- Khi tài nguyên đích (Assignment hoặc lớp) đã bị xóa hoặc Teacher mất quyền: `GET /notifications` và `GET /notifications/{id}/target` tiếp tục masking `targetState = "UNAVAILABLE"`, `title = "Content unavailable"`, trả `404`/`403` generic và không rollback `read_at`.
- `PATCH /api/v1/notifications/read-all` bỏ qua mọi `recipientId`/`readAt` từ client; trả `{ updatedCount, unreadCount: 0, serverTime }`.

---

### 7. Nhóm trạng thái nâng cao (`G07`), Tài khoản (`G06`), Preview/Batch Documents (`G11`) & Mobile 390px (`G02`) [Wave 3 — `PB-06`]

| Mã AC | Nhóm gốc | Điều kiện nghiệm thu |
|---|---|---|
| **AC-PB-G07** | G07 | Trên `/quizzes` và `/assignments`, người dùng lọc được theo nhóm trạng thái nâng cao tính từ dữ liệu và giờ server (không dùng đồng hồ máy client), kết hợp với bộ lọc lớp và giữ đúng sau `F5`: **Student** gồm `All`, `Upcoming` (chưa làm/chưa nộp và còn hạn), `Past due` (quá hạn chưa làm/chưa nộp), `Submitted / Returned` (đã nộp/đã chấm); **Teacher** gồm `All`, `Upcoming` (Published còn hạn), `Ready to grade` (Assignment Published quá hạn có bài `SUBMITTED` chưa chấm hoặc cần chấm), `Draft`, `Past due` (Published đã qua hạn). |
| **AC-PB-G06** | G06 | Menu tài khoản trên header có thêm lựa chọn **Switch account**: thực hiện đăng xuất an toàn theo `AU-03` (gọi API tăng `tokenVersion`, gọi `clearSessionStorage` xóa sạch JWT/user/quiz-draft/cache phiên rồi điều hướng `/login`), tuyệt đối không lưu song song nhiều JWT và không rò dữ liệu tài khoản cũ. Luồng cập nhật hồ sơ và đổi mật khẩu trên `/profile` có thông báo tiếng Anh rõ ràng, giữ nguyên `AU-05`/`AU-06`. |
| **AC-PB-G11** | G11 (trung bình) | `DocumentPreviewModal` tải file thật qua `GET /api/v1/documents/{id}/download` có JWT: hiển thị nội dung văn bản thật cho `.txt` (escape an toàn chống XSS, có cuộn và xử lý lỗi tải/Retry), hiển thị PDF thật qua `Blob URL` cho `.pdf` (thu hồi `URL.revokeObjectURL` khi đóng modal/unmount), và hiển thị metadata trung thực + nút **Download / Open** cho `.docx` (không nội dung mẫu giả, không thêm thư viện chuyển đổi DOCX ngoài). Modal Upload Document hỗ trợ chọn nhiều file (`.pdf`/`.docx`/`.txt`, mỗi file `<= 10 MB`) trong một lần hoặc bấm **Attach** nhiều lần nối tiếp (cộng dồn tệp hợp lệ; tệp không hợp lệ giữ nguyên danh sách cũ và báo lỗi ngay bên dưới; bỏ qua tệp trùng `name + size + lastModified`; khóa **Attach** khi đang hiện kết quả upload; riêng **Edit Document** giữ cơ chế thay thế 1 tệp — chi tiết tại `docs/ui-spec.md §4.6`, `CR-DOC-ATTACH`) và tải lên tuần tự qua endpoint hiện có, hiển thị kết quả thành công/thất bại độc lập từng file. |
| **AC-PB-G02** | G02 | Toàn bộ 12 nhóm màn hình chính (`/`, `/login`, `/register`, `/home`, `/notifications`, `/classes`, `/classes/:id/*`, `/documents`, `/quizzes`, `/assignments`, `/results`, `/profile`) hoạt động chuẩn ở viewport mobile **`390×844`** (bên cạnh `768`, `1105`, `1920`): Sidebar chuyển thành drawer/menu đóng mở được bằng chuột & bàn phím (`Escape` đóng, focus hợp lý), header/footer không cắt/đè chữ, bảng cuộn ngang trong `.table-card`, **`document.documentElement.scrollWidth <= window.innerWidth`** (0 tràn ngang toàn trang). |

Quy tắc cụ thể cần thực hiện cùng các AC:
- `G07`: không tạo thêm mock hay tự đoán trạng thái nộp bài của Student trên máy client; với `Ready to grade` của Teacher trên `/assignments`, lấy số liệu chính xác từ API server (`LP-02..04` hoặc submissions count) và kiểm soát số request.
- `G11`: khi preview `.txt` gặp file lỗi quyền `403` (vừa bị xóa khỏi lớp) hoặc `404` (file vừa bị xóa) phải hiển thị thông báo lỗi tiếng Anh phù hợp, không logout nhầm khi `403`.
- `G02`: mọi điều chỉnh CSS chỉ dùng design token `var(--*)` hiện có, không phá bố cục `768`/`1105`/`1920` đã nghiệm thu ở `STAB-03`, `STAB-05`, `STAB-08`, `STAB-12`.

---

### 8. Điều kiện triển khai và nghiệm thu chung

#### 8.1. Yêu cầu phi chức năng (`NFR-PB-01`..`NFR-PB-04`)
- **NFR-PB-01 (Dữ liệu thật & trạng thái lỗi):** Mọi màn hình sản phẩm dùng 100% API thật; phân biệt `Loading`, `Empty` và `Error + Retry`; tuyệt đối không fallback `mock/db.js`.
- **NFR-PB-02 (Bảo toàn bảo mật & nghiệp vụ gốc):** Giữ nguyên ma trận phân quyền `Spec.md §4.2` (không làm `G10`), kiểm hạn theo giờ server UTC, `fileVersion` chấm bài trực tiếp (`1c5194f`), điểm `0` khác `null`, và thu hồi JWT theo `AU-03`/`AU-06`.
- **NFR-PB-03 (Ngôn ngữ, UI & ràng buộc kỹ thuật):** 100% chữ giao diện tiếng Anh, không dùng thư viện icon (dùng `AssetImage`), không mã màu hex cứng ngoài token, không thêm dependency mới vào `backend/pom.xml` hay `frontend/package.json` khi chưa được người phụ trách duyệt.
- **NFR-PB-04 (Chống race & kiểm soát tải):** Mọi màn hình đa lớp (`Home`, `Documents`, `Results`, `Quizzes`, `Assignments`) phải dùng `AbortController` + guard phiên/bộ lọc để phản hồi cũ không đè dữ liệu mới, và ghi lại số request khi kiểm chứng.

#### 8.2. Chuẩn bị môi trường, kiểm thử & bằng chứng
- Kiểm branch, `HEAD`, `diff`, cổng và DB thực tế trước khi chạy. Luôn dùng DB thử UTF-8 tách biệt hoàn toàn với DB dev người dùng (`learnclass-postgres`).
- Mỗi case phải hoàn thành đủ **4 tầng kiểm thử** theo [kiến trúc code test](../tests/part-b/test-architecture.md) (Backend Unit/Integration, SQL Harness cho `PB-03`, Frontend Pure-Logic Unit `node --test`, và kiểm trình duyệt thật) mới được đánh dấu **Đạt**. Test tự động xanh không thay thế kiểm trình duyệt thật.
- Trạng thái chỉ dùng **Đạt**, **Không đạt** hoặc **Chưa chạy** kèm lý do. Gặp lỗi test, thiếu điều kiện hoặc mâu thuẫn tài liệu: **dừng ngay tại step và hỏi Supervisor** theo [quy tắc thực hiện](../../plans/part-b/execution-rules.md).

---

## PHẦN II. LOẠI BỎ & ĐỂ SAU — NGOÀI PHẠM VI ĐỢT NÀY

### 9. Danh mục tuyệt đối KHÔNG triển khai trong đợt này

| Mã / Nhóm | Trạng thái | Lý do / Quyết định |
|---|---|---|
| **G10** | **Loại bỏ** (`PB-D-03`) | Student upload Document & xem danh sách Members trái ma trận phân quyền `Spec.md §4.2` & `U-14`; giữ nguyên toàn bộ test `403`. |
| **G09** | **Để sau (`V003`)** (`PB-D-04`) | Note, `@tag`, file bài đăng trong Stream và thông báo từ bài đăng/tag đòi hỏi thiết kế bảng & phân quyền riêng ở `V003`. |
| **G12 (nhiều file)** | **Để sau (`V003`)** (`PB-D-04`) | Nhiều file đính kèm Assignment hoặc nhiều file Submission ảnh hưởng trực tiếp cơ chế `fileVersion` 1-1 của `AS-07/08` & CR `1c5194f`. |
| **G08 (Archive lớp)** | **Để sau (`V003`)** (`PB-D-04`) | Đợt này chỉ triển khai Hide lớp cá nhân theo `user_hidden_class`, không đổi vòng đời nộp bài/chấm bài của cả lớp. |
| **G11 (DOCX preview)** | **Để sau** | Render nội dung `.docx` trong trình duyệt cần thư viện chuyển đổi ngoài ràng buộc dependency hiện tại. |
| **Notifications nâng cao** | **Để sau** | Realtime (WebSocket/SSE), Email, Push, xóa thông báo, hoặc backfill dữ liệu cũ trước cutoff. |
| **QA-01, QA-02, REL-01** | **Sau Wave 3** | Thực hiện sau khi hoàn tất toàn bộ Wave 1–3 để nghiệm thu tổng thể MVP + Phần B, đo tải 50 người dùng (`NFR-10`) và bàn giao tuần 16. |
