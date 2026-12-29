# FE-PL-00 — Quyết định của vòng UI Polish (làm đầu tiên)

[Danh mục](README.md) · **Cần trước:** không · **Đầu ra:** các quyết định FE-D-10..16 được ghi **một nơi duy nhất, ngay trong file này**, và danh sách việc đồng bộ ra gốc repo trong [ROOT-SYNC.md](ROOT-SYNC.md).

> **Hết hiệu lực (ghi chú 29/12/2026).** Quy định "bảng dưới đây là nguồn đúng, ưu tiên hơn `Spec.md`" chỉ áp dụng trong vòng UI Polish và đã hết cùng vòng đó. Thứ tự nguồn hiện nay: `Spec.md` và các đặc tả bổ sung, sau đó [docs/ui-spec.md](../../../../docs/ui-spec.md), cuối cùng là mockup. Bảng đầy đủ các mã `FE-D` nằm ở ui-spec §2. Trạng thái sau khi đối chiếu code:
>
> - **Còn hiệu lực:** `FE-D-11` (Stream chỉ đọc), `FE-D-13` (khối nội dung), `FE-D-14` (màu điểm).
> - **Bị thay thế:** `FE-D-10` (nay là trang Notifications thật), `FE-D-12` (nay là sidebar 7 mục và menu tài khoản), `FE-D-15` (`Save all` đã thay bằng chấm từng dòng ở CR `1c5194f`), `FE-D-16` (không có route `/login/demo`, bố cục theo `FE-D-18`).
> - **Không áp dụng:** `FE-D-17` (phạm vi ghi của vòng).
>
> Nội dung dưới giữ nguyên để truy vết.

## Vì sao có case này

Vòng này người phụ trách UI/UX yêu cầu 7 thứ mà `Spec.md` / `docs/ui-spec.md` ở gốc repo hiện **cấm** hoặc đang ghi "Bỏ" (chuông thông báo, tab Bảng tin, sidebar tổng hợp…). AGENTS.md bắt agent dừng khi Spec mâu thuẫn.

Người phụ trách UI/UX (18/11/2026) đã chốt các thay đổi này. Vì **agent chỉ được ghi trong `frontend/`**, các quyết định **không** được sửa vào `Spec.md` ở gốc. Thay vào đó:

> **Trong vòng UI Polish, bảng dưới đây là nguồn đúng. Khi nó mâu thuẫn với `Spec.md`, `docs/ui-spec.md` hoặc `docs/mockups/README.md` ở gốc repo, làm theo bảng này.** Agent không dừng hỏi vì các mâu thuẫn đã liệt kê ở cột "Thay thế điều gì". Mâu thuẫn **khác** ngoài danh sách thì vẫn dừng và hỏi theo AGENTS.md.

Người phụ trách sẽ đưa chúng vào Spec gốc sau, theo [ROOT-SYNC.md](ROOT-SYNC.md). Agent **không** làm việc đó.

## Các quyết định

| Số | Quyết định | Thay thế điều gì (ở gốc repo, chỉ đọc) |
|---|---|---|
| `FE-D-10` | **Chuông thông báo trong app**, chỉ đọc: danh sách sự kiện sắp theo thời gian (mới nhất trên cùng), badge số chưa đọc, "Mark all as read". Không email, không push, không realtime, không cài đặt thông báo. | `Spec.md` §1.4 dòng "Không bổ sung AI, hệ thống thông báo (quả chuông)…" — bỏ riêng vế "quả chuông". `docs/ui-spec.md` §6.7 dòng "Biểu tượng chuông \| Bỏ" → "Giữ, theo FE-D-10". Out of Scope "Email/Push notification" **giữ nguyên**. |
| `FE-D-11` | **Tab Stream (Bảng tin) chỉ đọc** trong lớp: dòng thời gian những gì giáo viên đã gửi (tài liệu, quiz, assignment đã Published), mới nhất trên cùng, gom theo ngày, giống Microsoft Teams. **Không** bình luận, thảo luận, đăng bài tự do. Thứ tự tab: Stream, Documents, Quizzes, Assignments, Members, Progress (Members/Progress chỉ Teacher). | `Spec.md` §3.3 Out of Scope ô "Lớp học" có "bảng tin lớp" → hiểu là "bảng tin **thảo luận** (đăng bài tự do, bình luận)". `docs/ui-spec.md` §6.7 dòng "Tab Bảng tin \| Bỏ" → "Giữ dạng chỉ đọc". |
| `FE-D-12` | **Sidebar toàn cục**: Home, Classes, Documents, Quizzes, Results (trang tổng hợp từ **tất cả lớp** của người dùng), cuối sidebar Profile, Sign out. **Bỏ nhóm "Current Class"**; điều hướng trong lớp chỉ bằng thanh tab. Home chỉ có Recent activity và Upcoming deadlines (không biểu đồ, không thống kê). | `docs/ui-spec.md` §6.7 phần Layout/sidebar; `Spec.md` §9.1. Dòng cấm "dashboard học sinh độc lập" **giữ nguyên**. |
| `FE-D-13` | **Khối nội dung (`page-panel`)**: nền trang xám (`--color-surface`), mọi trang app đặt nội dung trong một khối trắng (`--color-bg`) bao từ tiêu đề trang đến hết nội dung. | `docs/ui-spec.md` §4.4. |
| `FE-D-14` | **Màu điểm theo mức**: ≥ 8.0 `--color-success`, 5.0–7.99 `--color-warning`, < 5.0 `--color-danger`, chưa có điểm trung tính. Khung banner kết quả trung tính. | `docs/ui-spec.md` §6.7 mục kết quả quiz. |
| `FE-D-15` | **Chấm bài lưu cả bảng một lần** ("Save all"), kiểm hợp lệ tất cả trước, có lỗi thì không lưu dòng nào. Bỏ nút Save từng học sinh. | `docs/ui-spec.md` §6.7 mục chấm bài. AS-07/08 giữ nguyên quy tắc điểm (0–10, tối đa 2 số thập phân, khóa trước Deadline). |
| `FE-D-16` | **Sign in có hai biến thể**: `/login` (không demo) và `/login/demo` (có khối demo account). Bố cục chia đôi theo `docs/mockups/00-demo.png`. | `docs/ui-spec.md` §6.2. |
| `FE-D-17` | **Phạm vi ghi của vòng**: chỉ `frontend/`. Tài liệu vòng này (ASSETS, INDEX, TESTS, EVIDENCE, HANDOFF) nằm trong thư mục spec; không ghi `CURRENT.md`, `evidence/`, `docs/`, `Spec.md` ở gốc. | Quy trình bàn giao cũ trong `AGENTS.md` (ghi `evidence/…`, `CURRENT.md`) — **chỉ áp dụng khác đi ở vòng này**. |

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-00.01` | Đọc bảng trên và [README](README.md) (quy tắc chung, mặc định M1–M9, backlog). Chạy `git status --short --branch`, xác nhận đang ở nhánh làm việc và cây sạch hoặc chỉ có thay đổi của chính vòng này. | Ghi nhánh + commit hiện tại vào Bàn giao. |
| `FE-PL-00.02` | Xác nhận mọi tham chiếu "chỉ đọc" mở được: `../../../AGENTS.md`, `../../../docs/mockups/*.png`, `../../../docs/ui-spec.md`. Thiếu file nào thì ghi vào Bàn giao (không tạo mới ở gốc). | Danh sách file tham chiếu có/không. |
| `FE-PL-00.03` | Mở [ROOT-SYNC.md](ROOT-SYNC.md), kiểm các dòng đã khớp với bảng quyết định trên; chỉ sửa **trong ROOT-SYNC.md** nếu lệch. | ROOT-SYNC khớp bảng. |
| `FE-PL-00.04` | Thêm mục đầu tiên vào [HANDOFF.md](HANDOFF.md) (kể cả khi chưa có code nào đổi): "FE-PL-00 xong, bắt đầu từ case 01/02/03/07". | HANDOFF có mục mới. |

## Không làm

Không sửa **bất kỳ** file nào ngoài `frontend/`. Không sửa mã nguồn ở case này. Không thêm quyết định ngoài bảng (cần thêm → hỏi người phụ trách, ghi vào Bàn giao).

## Nghiệm thu

- `git status --short` không có đường dẫn nào ngoài `frontend/`.
- Bảng quyết định ở đây và bảng trong ROOT-SYNC.md khớp nhau từng dòng.
- HANDOFF.md có mục FE-PL-00.

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18, nhánh: feature/UI-prototype_01
- **Đã làm gì:** Kiểm tra toàn bộ quy tắc FE-D-10..17, kiểm tra git status chỉ thay đổi trong frontend/, kiểm tra các file tham chiếu read-only ngoài frontend/ đều tồn tại, kiểm tra ROOT-SYNC.md khớp bảng quyết định, khởi tạo nhật ký bàn giao trong HANDOFF.md.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `frontend/patches/frontend/plans/ui-polish/fe-pl-00-decisions.md` — ghi nhận bàn giao FE-PL-00.
  - `frontend/patches/frontend/plans/ui-polish/HANDOFF.md` — thêm mục bàn giao FE-PL-00.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Tuân thủ nghiêm ngặt FE-D-10..17, chỉ ghi trong `frontend/`.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): 8 slot trong ASSETS.md (đều đã ghi nhận).
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Tiến hành các case độc lập: 01 (brand), 02 (progress fix), 03 (signin), 07 (quiz score). Lưu ý 02 và 04 cùng sửa `ClassDetailPage.jsx`, làm 02 trước 04.
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): git status xác nhận sạch ngoài frontend; tham chiếu read-only AGENTS.md, ui-spec.md, mockups đều tồn tại.
- **Cách chạy lại phép kiểm:** `git status --short --branch` và `Test-Path` tới các file tham chiếu.
