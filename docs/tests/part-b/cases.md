# Kịch bản kiểm thử sản phẩm — Đợt Phần B (`TC-PB-01`..`TC-PB-18`)

[Mục lục & Ma trận AC](README.md) · [Spec nguồn](../../part-b/spec.md) · [Plan](../../../plans/part-b/README.md) · [Kiến trúc Code Test](test-architecture.md) · [Kết quả hiện hành](results.md)

**18 TC bên dưới là kịch bản kiểm thử sản phẩm của Phần B** (Wave 1 sử dụng 5 TC gốc `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02` và `TC-FE-PRG-01-01..03`). File này chỉ giữ kịch bản và kết quả mong đợi. Kết quả thực tế của từng TC, GATE và AC ghi ở [results.md](results.md), gồm ngoại lệ của `GATE-PB-06-04` và `AC-PB-G02`.

## 1. Điều hướng 7 mục và Ba trang toàn cục (`PB-01`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-01` | Khách, Teacher A và Student S1; truy cập trực tiếp `/home`, `/documents`, `/results` khi chưa đăng nhập; sau đó đăng nhập và duyệt đủ 7 mục Sidebar bằng chuột & bàn phím. | Khách bị redirect `/login`. Sau đăng nhập đích mặc định là `/classes`. Sidebar đủ đúng 7 mục theo thứ tự `Home → Notifications → Classes → Documents → Quizzes → Assignments → Results`, active state (`aria-current="page"`) đúng, không redirect 3 trang này về `/classes`, route trong lớp giữ nguyên. |
| `TC-PB-02` | Teacher A (Lớp A, B), Student S1 (chỉ Lớp A), Teacher B (Lớp C có Doc riêng); mở `/documents`, lọc theo từng lớp, tải file, giả lập lỗi 1 lớp rồi bấm `Retry`; giữ response chậm khi đổi lớp/tài khoản. | S1 chỉ thấy tài liệu Lớp A (0 lộ Lớp B/C); tải file nhận `200` đúng bytes qua JWT; lọc lớp khớp; lỗi tải hiện banner tiếng Anh + `Retry` (không giả Empty/mock); response cũ không ghi đè bộ lọc hay tài khoản mới. |
| `TC-PB-03` | Teacher A đăng Doc mới, tạo Quiz Draft + Quiz Published, Assignment Published còn hạn và đã nộp bởi S1 (kèm 1 item legacy thiếu `publishedAt`); mở `/home` bằng Teacher A và S1, nhấn F5, bấm vào các mục. | Recent Activity hiện tối đa 15 mục mới nhất theo `publishedAt ?? createdAt` (legacy nhãn `Created`, S1 không thấy Draft, không dùng Deadline làm giờ đăng). Upcoming Deadlines hiện tối đa 6 mục Published còn hạn theo `serverTime` (S1 loại bài đã `SUBMITTED`/`GRADED`). Bấm mở đúng đích trong lớp. |
| `TC-PB-04` | Student S1 có Quiz `SUBMITTED` điểm `0`, Assignment `SUBMITTED` chưa chấm và Assignment `GRADED` điểm `8.5`; mở `/results`, lọc lớp và F5. | Hiện đủ 3 mục; Quiz hiện `0` (khác `—`), Assignment chưa chấm hiện `Awaiting grade`, Assignment đã chấm hiện `8.5`; giờ hiển thị `GMT+7`; bấm mở đúng bài trong lớp. |
| `TC-PB-05` | Teacher A có Quiz và Assignment Published gồm điểm `0`, `8`, bài chưa chấm, bài Missing và 1 học sinh vào sau hạn; mở `/results`, đối chiếu từng dòng với tab Progress (`LP-01..04`). | `completed / eligible` và `average` khớp 100% tab Progress (`LP-01..04`); bài chưa có điểm hiện `—`; bài có `0` và `8` cho `average = 4.00`; 0 tham chiếu `legacyOverviewService`/`mock/db.js`. |

## 2. Gói UI/UX Polish không đổi Schema (`PB-02`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-06` | Trình duyệt ở `/` (chưa đăng nhập); cuộn xuống cuối trang Welcome rồi bấm logo (thử cả chế độ thường và `prefers-reduced-motion`); bấm **Get started** và **Sign in**. | Bấm logo cuộn về đầu trang (mượt mặc định, tức thì khi bật reduced motion). **Get started** mở `/register`; **Sign in** mở `/login`. |
| `TC-PB-07` | Mở `/login` và `/register`; kiểm tra bố cục, ngôn ngữ và artwork; tại `/register` nhập `Password` & `Confirm password`, bật/tắt Show/Hide bằng chuột và bàn phím; chạy lại sai mật khẩu Login và trùng username Register. | Layout 2 trang đồng bộ, 100% chữ & artwork tiếng Anh. Hai nút Show/Hide độc lập có `aria-label`/`aria-pressed`, không mất text đang gõ; toàn bộ `STAB-02` (`401 AUTH_INVALID`, trùng username tiếng Anh) vẫn Đạt. |
| `TC-PB-08` | Teacher A mở Upload/Edit Document: chọn `Chapter_01.pdf` khi Title trống → sửa tay Title thành `Custom Title` → chọn `Chapter_02.pdf`; mở Preview modal của 1 tài liệu. | Lần 1 tự điền `Chapter_01`; lần 2 giữ nguyên `Custom Title` (không ghi đè). Preview modal không còn chữ `Sample Content` giả, chỉ hiện metadata trung thực + nút Open/Download. |
| `TC-PB-09` | Teacher A mở form tạo Assignment: bấm **Save & Publish** khi thiếu Deadline (hoặc gây lỗi Publish) → điền Deadline hợp lệ → bấm lại **Save & Publish**; đối chiếu DB/API. | Lần 1 tạo đúng 1 Draft, hiện lỗi và chuyển form sang chế độ sửa chính Draft đó; lần 2 Publish chính Draft đó thành công, DB chỉ có **1** Assignment (0 trùng lặp), Deadline lưu đúng UTC microsecond và giữ khóa `AS-09`. |
| `TC-PB-10` | Teacher A tạo/sửa Quiz (0 Attempt và >= 1 Attempt): bấm preset `30` phút, nhập tay `75` phút, thử đổi preset ở Quiz đã có Attempt; kiểm card Quiz và Assignment. | Preset điền nhanh đúng số phút; nhập tay `1..180` bình thường; Quiz có Attempt vẫn khóa `Time Limit` theo `QZ-11`. Card Quiz/Assignment hiển thị rõ nhãn `GMT+7` cạnh Deadline. |

## 3. Dữ liệu và Migration `V002` gọn (`PB-03`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-11` | Tạo 3 DB UTF-8 disposable (`clean`, `legacy` 14 bảng `V001` có dữ liệu thật + `activated_at` đã bật, `guard`); chạy harness `verify_v002_migration.py` & `verify_v002_constraints.py`, khởi động `ddl-auto=validate` và `mvn clean verify`. | Cấu trúc 15 bảng/cột/constraint/index/trigger khớp 100% giữa `clean` và `legacy → V002`; dữ liệu cũ & `activated_at` microsecond nguyên vẹn; 0 backfill; replay/fault đều rollback sạch; 2 nhánh `CHECK` mới và `ON DELETE CASCADE` đúng; `ddl-auto=validate` và full backend suite PASS. |

## 4. Hide lớp cá nhân và Bố cục lớp (`PB-04`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-12` | Teacher A (lớp rỗng R, lớp A có S1 & S2), Teacher B ngoài lớp; S1 Hide Lớp A (F5 + relogin), kiểm S2 & Teacher A; Teacher B gọi Hide Lớp A; Teacher A Hide lớp rỗng R rồi xóa lớp R (`CL-05`); S1 mở Hidden classes và Unhide. | S1 không thấy Lớp A ở danh sách chính, thấy ở Hidden classes và Unhide được, bền sau F5/relogin; S2 & Teacher A không bị ảnh hưởng; Teacher B bị `403`; Teacher A xóa lớp rỗng R đã ẩn thành công (`200 OK` theo `CL-05`); `Description` dài & tên 150 ký tự hiển thị gọn không tràn ở `768`/`1280`. |

## 5. Notifications mở rộng (`PB-05`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-13` | DB đã bật `activated_at` 1 lần; Teacher A có Lớp A, S1 chưa vào lớp, S2 đã vào lớp; S1 join Lớp A (và thử join lặp), S2 nộp Assignment lần đầu (và thử thay file), mô phỏng lỗi rollback khi nộp; Teacher A mở `/notifications` và click mở đích (kèm kiểm khi bài/lớp đã xóa). | Teacher A nhận đúng **1** `CLASS_MEMBER_JOINED` cho S1 và **1** `ASSIGNMENT_SUBMITTED` cho S2; join lặp, thay file, rollback và thao tác của chính Teacher không sinh thông báo; bấm mục mở đúng `/classes/{id}/members` hoặc Submissions; khi tài nguyên bị xóa hiện masking `Content unavailable` (`404`) và giữ `Read`. |
| `TC-PB-14` | S1 có 1 mục đã đọc trước đó (`read_at = T0`) + 3 mục chưa đọc; S2 có 2 mục chưa đọc; S1 bấm **Mark all as read** (thử trước với API lỗi `500`, sau đó thành công), F5, đối chiếu DB & S2; kiểm tương tự trên Teacher A. | API `500` hiện lỗi tiếng Anh, giữ nguyên 3 unread. Thành công: 3 unread của S1 thành Read (`unreadCount = 0`), mục cũ giữ nguyên `read_at = T0`, 2 mục của S2 vẫn Unread, bền sau F5/relogin; thông báo mới phát sinh sau đó vẫn là Unread. |

## 6. Trạng thái nâng cao, Tài khoản, Preview/Batch & Mobile 390px (`PB-06`)

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| `TC-PB-15` | Lớp A & B có Quiz/Assignment ở các trạng thái Draft, Published còn hạn (chưa làm/đã nộp), quá hạn (chưa nộp/có bài chờ chấm/đã chấm); lọc theo từng nhóm trạng thái kết hợp lọc lớp trên `/quizzes` & `/assignments` bằng Student và Teacher. | Các nhóm `Upcoming`, `Past due`, `Submitted / Returned`, `Ready to grade`, `Draft` khớp 100% trạng thái & `serverTime` (không phụ thuộc đồng hồ máy client), giữ đúng sau F5. |
| `TC-PB-16` | Student S1 đang đăng nhập (`JWT1` + cache phiên S1); mở menu tài khoản → bấm **Switch account** → thử dùng `JWT1` gọi API riêng tư → đăng nhập Teacher A; đổi Display Name & Password trên `/profile`. | `JWT1` bị `401`, storage/cache S1 bị dọn sạch, đăng nhập Teacher A không thấy dữ liệu S1; đổi hồ sơ & mật khẩu hoạt động đúng `AU-05/06`. |
| `TC-PB-17` | Teacher A có file `.txt` chứa `<script>alert(1)</script>`, file `.pdf`, file `.docx` và 1 file `.png`/quá 10 MB; mở Preview modal từng loại; chọn đồng thời 3 file (2 hợp lệ + 1 lỗi) để upload nhiều Documents. | `.txt` hiện text thật đã escape (không thực thi script), `.pdf` render PDF thật qua blob JWT (revoke ObjectURL khi đóng), `.docx` hiện metadata + nút Download (0 sample giả). Batch upload lưu 2 file hợp lệ và báo lỗi riêng file sai mà không bỏ dở 2 file kia. |
| `TC-PB-18` | Mở lần lượt đủ 12 nhóm màn hình (`/`, `/login`, `/register`, `/home`, `/notifications`, `/classes`, `/classes/:id/*`, `/documents`, `/quizzes`, `/assignments`, `/results`, `/profile`) ở viewport `390×844`, đối chiếu lại `768`, `1105`, `1920`; mở/đóng Sidebar drawer bằng chuột & bàn phím (`Escape`). | Mọi màn hình đạt `scrollWidth <= innerWidth` (0 tràn ngang), Sidebar drawer đóng/mở mượt, header/footer không đè/cắt chữ, bảng cuộn ngang trong `.table-card`, 0 console/pageerror và không vỡ bố cục desktop/tablet đã nghiệm thu. |

## 7. Ghi kết quả

Ghi kết quả thực tế từng TC và GATE (thời điểm, nhánh/commit, môi trường/DB thử, lệnh/thao tác, expected/actual, trạng thái và đường dẫn log/ảnh) vào [evidence/part-b.md](../../../evidence/part-b.md) (hoặc `evidence/sprint-3.md` cho Wave 1) và cập nhật [results.md](results.md). Không điền Đạt trước khi chạy thực tế.
