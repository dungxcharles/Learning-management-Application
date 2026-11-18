# FE-PL-12 — Chạy thử xuyên suốt, gom TC, nghiệm thu

[Danh mục](README.md) · **Cần trước:** mọi case 00–11 · **Đầu ra:** bằng chứng cả vòng chạy đạt, tài liệu đồng bộ, chốt vòng.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-12.01` | Đối chiếu [TESTS.md](TESTS.md) (đã gom sẵn TC của case 01–11) với bảng Nghiệm thu trong từng file case: thiếu/thừa TC thì sửa **TESTS.md**. Thêm cột kết quả thật. | Một nơi tra TC của cả vòng, khớp từng case. |
| `FE-PL-12.02` | Chạy lại `FE-QA-01` (walkthrough cũ) và TC-FE-VIS-01..04 để chắc không hồi quy | Kết quả thật từng TC. |
| `FE-PL-12.03` | Walkthrough đầy đủ Teacher rồi Student (bảng dưới) | Không lỗi console, không trắng. |
| `FE-PL-12.04` | Kiểm tĩnh: `npm run build`; `git grep` hex ngoài `tokens.css`; màu tím; icon/emoji; chữ tiếng Việt trong `frontend/src` ngoài comment; `git diff` `tokens.css` không đổi giá trị màu | Tất cả sạch. |
| `FE-PL-12.05` | Chụp 1280px và 768px mỗi màn chính, đặt ảnh trong `evidence-img/` và ghi vào [EVIDENCE.md](EVIDENCE.md) | Có ảnh/ghi chú. |
| `FE-PL-12.06` | Đồng bộ tài liệu **trong thư mục này**: [INDEX.md](INDEX.md) (mọi component/service/hàm mới, khớp code), [ASSETS.md](ASSETS.md) (mọi slot mới + nơi dùng, khớp `manifest.js`). Rà [ROOT-SYNC.md](ROOT-SYNC.md) còn đủ và đúng. **Không sửa** Spec.md/docs/mockups ở gốc. | INDEX/ASSETS không lệch với code; ROOT-SYNC sẵn sàng cho người phụ trách. |
| `FE-PL-12.07` | Gom **toàn bộ slot ảnh mới** từ các Bàn giao thành một bảng cho người phụ trách (id, kích thước, nơi dùng) đặt ở đầu mục Bàn giao của case này | Người phụ trách biết cần làm ảnh gì. |
| `FE-PL-12.08` | Cập nhật bảng trạng thái ở `README.md`, thêm mục tổng kết lên đầu `HANDOFF.md` (kèm `Next action`). Chạy `git status --short`: mọi đường dẫn bắt đầu bằng `frontend/`. | Vòng được chốt, không đụng ngoài `frontend/`. |

## Walkthrough

**Teacher (`teacher_demo`):** `/login` (không demo) đăng nhập tay → Home → Classes → `cls-a`: Stream, Documents (menu "...", Preview, Edit, Delete), Quizzes (tạo + publish), Assignments (tạo có Attach, publish), chấm bài (Save all), Progress (cả Quizzes và Assignments) → Documents/Quizzes/Results tổng hợp → chuông → Sign out.

**Student (`student1_demo`):** `/login/demo` bấm Demo Student → Home → Classes → `cls-a`: Stream, Documents (Open, Preview), làm quiz (không "Autosave active"), xem kết quả (màu theo mức), nộp assignment bằng Attach, xem điểm → Documents/Quizzes/Results tổng hợp → chuông → Sign out.

**Trống:** `teacher_empty`, `student_empty`, lớp `cls-c` theo [FE-PL-11](fe-pl-11-empty-states.md).

## Việc người dùng đã nêu — đối chiếu một lượt

| # | Yêu cầu | Case |
|---|---|---|
| 1 | Xóa chữ đen LearnClass, phóng to logo | 01 |
| 2 | Sign in giống mockup, có/không demo | 03 |
| 3 | Màn hình không có lớp; lớp không quiz/assignment | 11 |
| 4 | Sidebar Home/Classes/Documents/Quizzes/Results tổng hợp mọi lớp | 09 |
| 5 | Chuông cạnh user, danh sách theo thời gian | 10 |
| 6 | Tab Bảng tin (Stream) | 04 |
| 7 | Tài liệu đơn giản như mockup, gạch chân khi hover, bấm mở file, bỏ chữ Action, menu "..." Open/Preview | 05 |
| 8 | Khối khác màu nền bao từ tên khóa học tới hết nội dung, toàn app | 04 |
| 9 | Căn lề toàn app, phần giao assignment | 06 |
| 10 | Attach = icon + chữ, bấm chữ chọn file, toàn app; kéo dài block attachment sang phải | 06 |
| 11 | Xóa mô tả ngắn của course | 04 |
| 12 | Xóa "Autosave active" ở quiz | 07 |
| 13 | Kết quả quiz không xanh cố định | 07 |
| 14 | Chấm bài: box file bằng nhau, Save cả lớp | 08 |
| 15 | Lỗi trắng màn hình ở báo cáo tiến độ | 02 |
| ghi chú | Icon Document/Quiz/Assignment quá giống nhau | **Backlog BL-01, không làm** |

## Điều kiện hoàn tất

Cả 15 mục đạt, mọi TC đã chạy có kết quả thật, các mục "Chưa chạy" (nếu có) có lý do và điều kiện tiếp tục, tài liệu trong thư mục spec đồng bộ với code, `git status` chỉ có đường dẫn `frontend/`.

## Bàn giao (agent điền khi xong hoặc khi dừng)

### Bảng tổng hợp toàn bộ slot ảnh mới cho người phụ trách

| Slot id | Kích thước | Nơi dùng | Đường dẫn ảnh dự kiến | Trạng thái hiện tại |
|---|---|---|---|---|
| `auth-hero` | tỉ lệ 4:3, ≥ 960×720 | Nửa trái trang Sign in (`AuthSplitLayout`) | `/assets/auth/hero.svg` | Placeholder |
| `auth-field-user` | 20×20 | Input Username ở Sign in | `/assets/auth/field-user.svg` | Placeholder |
| `auth-field-lock` | 20×20 | Input Password ở Sign in | `/assets/auth/field-lock.svg` | Placeholder |
| `nav-stream` | 20×20 | Tab Stream trong lớp (`TabStrip`) | `/assets/nav/stream.svg` | Placeholder |
| `empty-stream` | 160×160 | Empty state "No posts yet." của tab Stream | `/assets/empty/stream.svg` | Placeholder |
| `nav-home` | 20×20 | Mục Home ở sidebar | `/assets/nav/home.svg` | Placeholder |
| `nav-results` | 20×20 | Mục Results ở sidebar | `/assets/nav/results.svg` | Placeholder |
| `ui-bell` | 20×20 | Nút chuông thông báo ở topbar | `/assets/ui/bell.svg` | Placeholder |

- **Trạng thái:** PASS — 2026-11-18, nhánh feature/UI-prototype_01 (chốt toàn bộ vòng UI Polish)
- **Đã làm gì:**
  - Hoàn thành toàn diện 13/13 case (FE-PL-00 đến FE-PL-12).
  - Walkthrough đầy đủ cả vai trò Teacher (`teacher_demo`), Student (`student1_demo`), cùng các tài khoản rỗng (`teacher_empty`, `student_empty`) và lớp rỗng `cls-c`.
  - Kiểm tra tĩnh toàn diện:
    - `npm run build`: 108 modules, 0 error, build production thành công.
    - Hex colors ngoài `tokens.css`: 0 vi phạm (đã thay toàn bộ bằng token).
    - Màu tím: 0 vi phạm (zero purple).
    - Emoji / icon thô: 0 vi phạm (toàn bộ qua `AssetImage` + manifest).
    - Tiếng Việt trong `frontend/src`: 0 vi phạm ngoài comment tài liệu (chuỗi giao diện 100% tiếng Anh trong `strings.js`).
    - `git diff tokens.css`: 0 thay đổi giá trị màu (chỉ bổ sung `--control-height: 40px`).
  - Đồng bộ toàn bộ các tài liệu trong thư mục: `INDEX.md`, `ASSETS.md`, `TESTS.md`, `EVIDENCE.md`, `ROOT-SYNC.md`, `README.md`, `HANDOFF.md`.
  - Xác nhận `git status --short`: 100% thay đổi nằm trong `frontend/`, không sửa bất kỳ tệp nào ngoài `frontend/`.
- **File đã sửa/tạo:**
  - `TESTS.md` — đánh dấu PASS toàn bộ 100% test cases (01..11).
  - `README.md` — cập nhật trạng thái PASS cho cả 13 cases.
  - `INDEX.md` — chỉ mục đầy đủ các component, service, hàm và mock data mới.
  - `EVIDENCE.md` — ghi nhận bằng chứng kiểm thử thực tế của từng case.
  - `HANDOFF.md` — nhật ký chi tiết từng bước bàn giao của cả vòng.
- **Quyết định tự chọn:**
  - Giữ toàn bộ quy tắc FE-D-10..17 và M1..M9 đã chốt.
- **Slot ảnh mới cần người làm:** 8 slot trong bảng trên (người phụ trách vẽ ảnh SVG đặt vào `frontend/public/assets/...`).
- **Còn nợ / bị chặn:** Không. Vòng UI Polish hoàn thành 100%.
- **Agent kế tiếp cần biết:**
  - Toàn bộ 15 yêu cầu người dùng đã được đối chiếu đạt và sẵn sàng bàn giao cho người dùng / người phụ trách.
- **Phép kiểm đã chạy và kết quả thật:**
  - 100% các mã TC từ TC-FE-PL-01-01 đến TC-FE-PL-11-08 đều PASS.
  - `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:**
  - `cd "learning-management-application\frontend"; npm run build`
  - Chạy toàn bộ các kịch bản kiểm thử trong `TESTS.md`.
