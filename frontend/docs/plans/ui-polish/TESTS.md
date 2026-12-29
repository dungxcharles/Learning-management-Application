# TESTS — toàn bộ TC của vòng UI Polish

[Danh mục](README.md)

Thay cho `docs/tests/ui/fe-pl*.md` ở gốc repo (không tạo file ở `docs/tests/`). Gom từ bảng Nghiệm thu của từng case; **bảng trong file case là gốc**, khác nhau thì sửa file này cho khớp. Cột "Kết quả" do agent điền khi chạy thật: `PASS`, `FAIL`, hoặc `Chưa chạy (lý do)`. Chi tiết, ảnh, log: [EVIDENCE.md](EVIDENCE.md).

Tài khoản test: `teacher_demo / Teacher123@`, `student1_demo`, `student2_demo`, `student3_demo` (mật khẩu theo mẫu `Student123@`); từ case 11 có thêm `teacher_empty`, `student_empty`. Lớp mẫu: `cls-a` (đầy đủ), `cls-b` (rỗng, không học sinh), `cls-c` (case 11: có 1 học sinh, không nội dung).


## FE-PL-01 — Xóa chữ đen LearnClass, phóng to logo sidebar

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-01-01 | Đăng nhập, nhìn góc trái trên | Một logo, không có chữ đen nào cạnh logo | PASS |
| TC-FE-PL-01-02 | So chiều cao logo trước/sau (DevTools) | Cao ≈ 28px (trước ≈ 16px), rộng ≈ 208px, không bị cắt | PASS |
| TC-FE-PL-01-03 | Mở `/` (Welcome) | Navbar và footer không đổi | PASS |
| TC-FE-PL-01-04 | Đường kẻ dưới logo và dưới topbar | Cùng một độ cao (64px) | PASS |

## FE-PL-02 — Sửa lỗi trắng màn hình ở Progress

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-02-01 | Teacher, lớp `cls-a`, mở Progress, đợi 3 giây | Có 6 thẻ + bảng học sinh, không trắng | PASS |
| TC-FE-PL-02-02 | Đổi qua lại Quizzes/Assignments nhiều lần nhanh | Dữ liệu luôn khớp mục đang chọn | PASS |
| TC-FE-PL-02-03 | Chọn mục có học sinh chưa làm | Điểm hiện `—`, không `NaN` | PASS |
| TC-FE-PL-02-04 | Lớp `cls-b` (không quiz/assignment) | Empty state, không lỗi | PASS |
| TC-FE-PL-02-05 | Giả lập `getItemProgress` ném lỗi (tạm sửa) | Hiện thông báo + Retry, không quay mãi, không trắng | PASS |
| TC-FE-PL-02-06 | Cố ý ném lỗi render trong tab | ErrorBoundary hiện, bấm Reload tab về bình thường | PASS |

## FE-PL-03 — Trang Sign in theo mockup, có và không demo

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-03-01 | Mở `/login` ở 1280px | Hai nửa 50/50: trái là ảnh + tên + khẩu hiệu, phải là thẻ đăng nhập; **không** có khối demo | PASS |
| TC-FE-PL-03-02 | Mở `/login/demo` | Giống TC-01 + khối demo, bấm Demo Teacher vào được `/classes` | PASS |
| TC-FE-PL-03-03 | Đăng nhập tay `teacher_demo / Teacher123@` ở `/login` | Vào `/classes`; sai mật khẩu hiện lỗi chung | PASS |
| TC-FE-PL-03-04 | Bấm Show/Hide | Mật khẩu hiện/ẩn, `aria-pressed` đổi | PASS |
| TC-FE-PL-03-05 | 768px và 600px | 768: hai nửa nhỏ lại; 600: chỉ còn form | PASS |
| TC-FE-PL-03-06 | Vào `/classes` khi chưa đăng nhập | Về `/login`, sau đăng nhập quay lại `/classes` | PASS |
| TC-FE-PL-03-07 | `git grep` icon/emoji | Sạch; mọi chữ nằm trong `strings.js` | PASS |

## FE-PL-04 — Khối nền toàn app, bỏ mô tả lớp, tab Stream

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-04-01 | Duyệt Classes, một lớp, Profile | Mỗi trang là một khối trắng trên nền xám; bảng không có viền hộp thứ hai | PASS |
| TC-FE-PL-04-02 | `git grep -n "Foundational concepts" frontend/src` | Chỉ còn trong `mock/db.js` | PASS |
| TC-FE-PL-04-03 | Mở `cls-a` bằng Teacher và Student | Không có thẻ mô tả; Teacher thấy Join Code, Student không có khoảng trống thừa | PASS |
| TC-FE-PL-04-04 | Mở lớp từ danh sách | Vào tab Stream, tab đầu tiên | PASS |
| TC-FE-PL-04-05 | Stream `cls-a` | Gom theo ngày, mới nhất trên; chỉ Document, Quiz/Assignment Published; không có Draft | PASS |
| TC-FE-PL-04-06 | Teacher publish một quiz Draft rồi xem Stream | Mục mới nằm trên cùng, "Today" | PASS |
| TC-FE-PL-04-07 | Bấm một mục Stream | Sang đúng tab của lớp | PASS |
| TC-FE-PL-04-08 | 768px | Panel giảm padding, không cuộn ngang | PASS |

## FE-PL-05 — Danh sách tài liệu đơn giản, menu "...", preview

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-05-01 | Mở Documents của `cls-a` (Student) | Hàng phẳng: icon trái + tên file; không chú thích dưới tên; không chữ "Actions"; không nút Download | PASS |
| TC-FE-PL-05-02 | Rê chuột lên tên file; Tab bằng bàn phím | Gạch chân khi hover/focus | PASS |
| TC-FE-PL-05-03 | Bấm tên file | Mở file (`Syllabus_Fall2026.pdf` mở/tải đúng tên) | PASS |
| TC-FE-PL-05-04 | Bấm "..." (Student) | Menu có Open, Preview; Esc đóng; focus về nút | PASS |
| TC-FE-PL-05-05 | Bấm "..." (Teacher) | Open, Preview, Edit, Delete; Delete hỏi xác nhận | PASS |
| TC-FE-PL-05-06 | Preview | Modal có tên, size, ngày, mô tả, nội dung mẫu, nhãn "sample"; Close/Esc đóng | PASS |
| TC-FE-PL-05-07 | Ngày đăng và Size | Hiện đúng từ `uploadedAt` và `fileSizeBytes` (không `Invalid Date`, không `NaN`) | PASS |
| TC-FE-PL-05-08 | Tên file dài | Cắt `…`, các cột thẳng hàng | PASS |
| TC-FE-PL-05-09 | Lớp không có tài liệu | Empty state như cũ | PASS |

## FE-PL-06 — Nút Attach dùng chung + căn lề toàn app

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-06-01 | Form tạo assignment (Teacher) | Có nút "icon + Attach"; không còn ô file thô; bấm chữ **Attach** mở hộp chọn file | PASS |
| TC-FE-PL-06-02 | Chọn file `.pdf` 1 MB | Chip tên file hiện cạnh nút, xóa được | PASS |
| TC-FE-PL-06-03 | Chọn `.png` hoặc file > 10 MB | Lỗi đúng thông báo cũ, không nhận file | PASS |
| TC-FE-PL-06-04 | Chiều rộng block Attach | Bằng chiều rộng ô Title/Instructions phía trên (kéo hết bên phải) | PASS |
| TC-FE-PL-06-05 | Form assignment: nhãn, ô, hàng Deadline | Nhãn thẳng cột; icon+date+icon+time cùng hàng, cao 40px | PASS |
| TC-FE-PL-06-06 | Student nộp bài; modal Upload tài liệu | Cùng một kiểu nút Attach; lỗi/validate như cũ | PASS |
| TC-FE-PL-06-07 | Sửa assignment đã có file | Chip tệp cũ hiện, xóa/thay được | PASS |
| TC-FE-PL-06-08 | 768px | Không cuộn ngang, nhãn xếp trên control như đã có | PASS |
| TC-FE-PL-06-09 | Rà căn lề (2)–(9) | Mỗi mục có ghi chú trước/sau; không còn hàng lệch rõ rệt | PASS |

## FE-PL-07 — Bỏ "Autosave active", màu điểm theo mức

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-07-01 | Vào làm quiz, chưa chọn đáp án | Không có chữ "Autosave active" | PASS |
| TC-FE-PL-07-02 | Chọn đáp án | "Saving…" rồi "Saved", rồi biến mất, tiêu đề không nhảy | PASS |
| TC-FE-PL-07-03 | Kết quả điểm 9.0 | Số điểm xanh, banner trung tính | PASS |
| TC-FE-PL-07-04 | Kết quả điểm 6.0 | Số điểm vàng | PASS |
| TC-FE-PL-07-05 | Kết quả điểm 2.5 | Số điểm đỏ | PASS |
| TC-FE-PL-07-06 | Điểm assignment của Student (8 / 6 / 3) | Xanh / vàng / đỏ theo cùng quy tắc | PASS |
| TC-FE-PL-07-07 | Review answers | Đáp án đúng vẫn xanh, chọn sai vẫn đỏ | PASS |
| TC-FE-PL-07-08 | `git grep -n "Autosave active" frontend/src` | Không còn | PASS |

## FE-PL-08 — Chấm bài: box file bằng nhau, Save all

> **Đã được thay thế (29/12/2026):** nút **Save all** không còn trong sản phẩm. CR `1c5194f` chuyển sang chấm trực tiếp từng dòng (**Save Grade**) trong `AssignmentSubmissionsView.jsx`; `SUP-19` bổ sung hộp thoại hỏi trước khi rời màn hình lúc còn phần chưa lưu. `AssignmentGradingView.jsx` đã xóa. Nội dung dưới đây chỉ là lịch sử prototype.

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-08-01 | Mở chấm assignment đã qua Deadline (`Programming Assignment 1`) | Mọi box file cùng rộng/cao; hàng không có file hiện box "No file" cùng cỡ | PASS |
| TC-FE-PL-08-02 | Tìm nút Save | Chỉ có **một** "Save all" ở đáy; không Save từng dòng; không cột Action | PASS |
| TC-FE-PL-08-03 | Nhập điểm 3 học sinh, bấm Save all | Một toast "Saved grades for 3 submissions."; 3 điểm hiện sau tải lại trang | PASS |
| TC-FE-PL-08-04 | Nhập 3 hàng, một hàng điểm 11 | Không hàng nào lưu; lỗi dưới ô sai; tóm tắt "Fix 1 row…"; focus vào ô lỗi | PASS |
| TC-FE-PL-08-05 | Gõ dở hàng A rồi lưu | Dữ liệu gõ dở hàng khác vẫn còn nguyên | PASS |
| TC-FE-PL-08-06 | Không đổi gì | Save all bị disabled | PASS |
| TC-FE-PL-08-07 | Assignment chưa tới Deadline | Banner khóa + Save all disabled + ô nhập disabled | PASS |
| TC-FE-PL-08-08 | Hàng Missing | Ô Score/Feedback disabled | PASS |
| TC-FE-PL-08-09 | Có thay đổi chưa lưu, bấm Back | Modal Discard unsaved grades? | PASS |
| TC-FE-PL-08-10 | Bấm Save all hai lần liên tiếp | Chỉ một lần lưu | PASS |

## FE-PL-09 — Sidebar Home/Classes/Documents/Quizzes/Results + 4 trang tổng hợp

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-09-01 | Đăng nhập, nhìn sidebar | Home, Classes, Documents, Quizzes, Results, Profile, Sign out; không có "Current Class" | PASS |
| TC-FE-PL-09-02 | Vào một lớp | Sidebar không đổi; mục Classes sáng; tab lớp vẫn có Stream/Documents/… | PASS |
| TC-FE-PL-09-03 | Teacher `/documents` | Tài liệu từ mọi lớp mình dạy, có cột Class, chỉ Open/Preview | PASS |
| TC-FE-PL-09-04 | Student `/documents` | Chỉ tài liệu của lớp mình tham gia | PASS |
| TC-FE-PL-09-05 | Lọc "All classes" → một lớp | Danh sách thu về lớp đó | PASS |
| TC-FE-PL-09-06 | Student `/quizzes` | Chỉ quiz Published, có trạng thái và điểm của chính mình | PASS |
| TC-FE-PL-09-07 | Student `/results` | Điểm quiz + assignment, đổi màu theo mức; assignment chưa chấm hiện "Awaiting grade" | PASS |
| TC-FE-PL-09-08 | Teacher `/results` | Completed x/y và Average cho từng quiz/assignment; bấm vào ra Progress của lớp | PASS |
| TC-FE-PL-09-09 | Teacher publish quiz mới rồi vào `/quizzes` và `/home` | Quiz mới xuất hiện (không cache) | PASS |
| TC-FE-PL-09-10 | Home | Có Recent activity và Upcoming deadlines, không biểu đồ | PASS |
| TC-FE-PL-09-11 | 768px | Sidebar thành thanh ngang, 5 mục dùng được | PASS |

## FE-PL-10 — Chuông thông báo cạnh user

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-10-01 | Student đăng nhập | Chuông nằm ngay trái khối user, có badge > 0 | PASS |
| TC-FE-PL-10-02 | Mở panel | Sắp theo thời gian, **mới nhất trên cùng**; chưa đọc đậm + chấm | PASS |
| TC-FE-PL-10-03 | Bấm một thông báo | Chuyển đúng tab của lớp, thông báo thành đã đọc, badge −1, panel đóng | PASS |
| TC-FE-PL-10-04 | Mark all as read | Badge ẩn, mọi dòng chữ thường | PASS |
| TC-FE-PL-10-05 | Teacher publish quiz Draft; đăng nhập Student | Có "New quiz in …" trên cùng | PASS |
| TC-FE-PL-10-06 | Student nộp assignment; đăng nhập Teacher | Có "… submitted …" | PASS |
| TC-FE-PL-10-07 | Teacher chấm bài (Save all); đăng nhập Student | Có "Your assignment was graded …" | PASS |
| TC-FE-PL-10-08 | Student vào lớp bằng mã mới | Không thấy sự kiện trước `joinedAt` của lớp đó | PASS |
| TC-FE-PL-10-09 | Esc, bấm ra ngoài, đổi route | Panel đóng, focus về chuông | PASS |
| TC-FE-PL-10-10 | Tài khoản không có thông báo | "You're all caught up.", không badge | PASS |

## FE-PL-11 — Màn hình không có lớp và lớp trống + dữ liệu test

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-11-01 | `teacher_empty` mở lần lượt Home, Classes, Documents, Quizzes, Results | Mỗi trang có thông báo rỗng đúng, không lỗi console | PASS |
| TC-FE-PL-11-02 | `student_empty` làm tương tự | Như trên, nút hành động là Join class | PASS |
| TC-FE-PL-11-03 | `student_empty` nhập mã `EMPTY1` | Vào `cls-c`; Documents/Quizzes/Assignments/Stream đều rỗng đúng | PASS |
| TC-FE-PL-11-04 | `teacher_demo` mở `cls-c`, qua đủ 6 tab | Khớp bảng C, Progress không trắng | PASS |
| TC-FE-PL-11-05 | `student1_demo` mở `cls-c` | Khớp bảng C, không có nút tạo | PASS |
| TC-FE-PL-11-06 | `teacher_demo` xem `/documents` `/quizzes` `/results` | Có `cls-a`, không hàng rác từ `cls-c` | PASS |
| TC-FE-PL-11-07 | Chuông của `student_empty` | "You're all caught up.", không badge | PASS |
| TC-FE-PL-11-08 | `/demo-states` Reset | Dữ liệu và 6 tài khoản về trạng thái gốc | PASS |
