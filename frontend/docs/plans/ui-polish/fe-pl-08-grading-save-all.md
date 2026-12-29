# FE-PL-08 — Chấm bài: box file bằng nhau, Save all

> **Đã được thay thế (29/12/2026):** nút **Save all** không còn trong sản phẩm. CR `1c5194f` chuyển sang chấm trực tiếp từng dòng (**Save Grade**) trong `AssignmentSubmissionsView.jsx`; `SUP-19` bổ sung hộp thoại hỏi trước khi rời màn hình lúc còn phần chưa lưu. `AssignmentGradingView.jsx` đã xóa. Nội dung dưới đây chỉ là lịch sử prototype.

[Danh mục](README.md) · **Cần trước:** [FE-PL-06](fe-pl-06-attach-alignment.md) (dùng quy tắc căn lề) · **Đầu ra:** bảng chấm tự luận đồng đều, một nút lưu cho cả lớp. Ảnh tham chiếu: `docs/mockups/06-grading-teacher.png`.

## Hiện trạng (đã kiểm)

`components/class/AssignmentGradingView.jsx`: bảng 7 cột (Student, Status, File, Submitted at, Score, Feedback, **Action**). Mỗi hàng có nút **Save** riêng gọi `assignmentService.gradeSubmission(asId, username, {grade, feedback})` rồi `loadData()` **tải lại toàn bộ** → hai vấn đề:

1. Lưu từng học sinh (không phải điều người dùng muốn).
2. **Bug mất dữ liệu:** `loadData()` dựng lại `gradeForms` từ server nên mọi điểm/feedback đang gõ dở ở hàng khác bị xóa khi lưu một hàng.

Cột File: `FileChip` là hộp co theo độ dài tên file nên các box **không bằng nhau**. Biến `isMissing` đã khai báo nhưng không dùng (hàng Missing vẫn nhập được).

## Yêu cầu

### A. Đồng đều giao diện

1. Cột File: ô có chiều rộng cố định (~220px). Box file **bằng nhau ở mọi hàng**: cùng rộng, cùng cao (`--control-height`), tên file cắt `…` (title có tên đầy đủ), nút tải bên phải box. Hàng không có file hiện **box rỗng cùng kích thước** với chữ "No file" màu muted (không phải `—` trơ trọi).
2. Ô Score: cùng một độ rộng (~96px) mọi hàng; ô Feedback: `flex: 1`, cùng chiều cao. Nhãn cột và nội dung canh theo quy tắc ở [FE-PL-06](fe-pl-06-attach-alignment.md).
3. Hàng `MISSING` (không có bài nộp): ô Score/Feedback bị `disabled`, không tính vào "lưu".
4. **Xóa cột Action** và nút Save từng hàng.

### B. Save all (FE-D-15)

1. Một nút chính **Save all** trong thanh cố định ở đáy khối (sticky, canh phải) kèm đếm "N unsaved changes". Không có nút Save ở nơi khác.
2. Theo dõi "đã đổi" từng hàng bằng cách so với giá trị đã lưu gần nhất (`savedForms`). Nút bị `disabled` khi không có thay đổi, khi chưa tới Deadline (giữ banner khóa hiện có `gradingLockedBeforeDeadline`), hoặc khi đang lưu.
3. Bấm Save all:
   - Kiểm **tất cả hàng đã đổi** trước: điểm 0–10, tối đa 2 số thập phân (dùng lại thông báo cũ trong `strings.js`); feedback không rỗng mà thiếu điểm → lỗi "Please enter a grade."; hàng chưa từng chấm và không đổi thì bỏ qua.
   - Có **bất kỳ** hàng lỗi → **không lưu hàng nào**, hiện lỗi ngay dưới ô sai, hiện tóm tắt trên thanh đáy ("Fix N rows before saving"), cuộn tới lỗi đầu tiên và focus ô đó.
   - Hợp lệ hết → **một** lệnh lưu cho toàn bộ hàng đã đổi, một toast ("Saved grades for N submissions."), cập nhật `savedForms` từ kết quả, **không** làm mất dữ liệu đang gõ (không refetch gây reset).
   - Chặn bấm đúp (nút Loading trong lúc lưu, ô input `disabled`).
4. Service: thêm **một** hàm `assignmentService.gradeSubmissions(asId, entries)`, `entries = [{ username, grade, feedback }]`, **nguyên tử** (kiểm hết rồi mới ghi hết; lỗi thì ném, không ghi gì). Sao chép đủ các kiểm tra của `gradeSubmission` hiện có (chỉ Teacher chủ lớp; chỉ sau Deadline; 0–10; 2 chữ số thập phân; 404/409 như cũ). Giữ nguyên `gradeSubmission` (TC cũ dùng).
5. Rời trang khi còn thay đổi chưa lưu (nút Back của `PageHeader`): hiện `ConfirmModal` "Discard unsaved grades?" (Cancel/Discard).
6. Sửa điểm sau khi đã chấm vẫn được (AS-08), cũng qua Save all.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-08.01` | Đồng đều box File/Score/Feedback, hàng Missing disabled, bỏ cột Action | Nhìn bảng: mọi box cùng kích thước. |
| `FE-PL-08.02` | `gradeSubmissions` (nguyên tử) trong service | Gọi với một entry sai → không entry nào được ghi. |
| `FE-PL-08.03` | Theo dõi thay đổi + Save all + lỗi tổng hợp + chống bấm đúp | Sửa 3 hàng, bấm một lần, cả 3 được lưu. |
| `FE-PL-08.04` | Cảnh báo rời trang khi chưa lưu; sửa bug mất dữ liệu | Gõ dở nhiều hàng, bấm Save all: không hàng nào mất chữ. |

## Không làm

Không thêm nhập điểm hàng loạt/CSV, không thêm cột điểm trung bình, không bỏ ô Feedback (Spec giữ Feedback), không mở khóa chấm trước Deadline.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-08-01 | Mở chấm assignment đã qua Deadline (`Programming Assignment 1`) | Mọi box file cùng rộng/cao; hàng không có file hiện box "No file" cùng cỡ |
| TC-FE-PL-08-02 | Tìm nút Save | Chỉ có **một** "Save all" ở đáy; không Save từng dòng; không cột Action |
| TC-FE-PL-08-03 | Nhập điểm 3 học sinh, bấm Save all | Một toast "Saved grades for 3 submissions."; 3 điểm hiện sau tải lại trang |
| TC-FE-PL-08-04 | Nhập 3 hàng, một hàng điểm 11 | Không hàng nào lưu; lỗi dưới ô sai; tóm tắt "Fix 1 row…"; focus vào ô lỗi |
| TC-FE-PL-08-05 | Gõ dở hàng A rồi lưu | Dữ liệu gõ dở hàng khác vẫn còn nguyên |
| TC-FE-PL-08-06 | Không đổi gì | Save all bị disabled |
| TC-FE-PL-08-07 | Assignment chưa tới Deadline | Banner khóa + Save all disabled + ô nhập disabled |
| TC-FE-PL-08-08 | Hàng Missing | Ô Score/Feedback disabled |
| TC-FE-PL-08-09 | Có thay đổi chưa lưu, bấm Back | Modal Discard unsaved grades? |
| TC-FE-PL-08-10 | Bấm Save all hai lần liên tiếp | Chỉ một lần lưu |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:46, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Đồng đều hóa toàn bộ các ô trong bảng chấm bài (`AssignmentGradingView.jsx`):
    - Cột File: ô rộng cố định 220px, box file cao 40px (`--control-height`), tên file cắt `…`, nút download bên phải; hàng không có file hiển thị box "No file" cùng kích thước.
    - Cột Score: rộng 110px, input cao 40px.
    - Cột Feedback: tự động co giãn (`flex: 1`), input cao 40px.
    - Hàng `MISSING`: disabled cả ô Score và ô Feedback.
    - Xóa hoàn toàn cột Action và nút Save riêng lẻ từng dòng.
  - Thêm phương thức `gradeSubmissions(asId, entries)` vào `assignmentService.js`, thực hiện kiểm tra toàn bộ dữ liệu trước khi ghi (nguyên tử), hỗ trợ cập nhật hàng loạt điểm và feedback.
  - Xây dựng thanh công cụ đáy cố định (sticky bottom bar): hiển thị số lượng thay đổi chưa lưu ("N unsaved changes") hoặc "All changes saved", nút chính "Save all" (disabled khi không có thay đổi, khi chưa qua deadline, hoặc khi đang lưu).
  - Kiểm tra tính hợp lệ toàn bảng trước khi lưu: nếu có bất kỳ dòng nào sai thì không lưu dòng nào, hiển thị lỗi dưới ô nhập, hiển thị thông báo tóm tắt "Fix N rows before saving", cuộn và focus tới ô lỗi đầu tiên.
  - Khắc phục triệt để bug mất dữ liệu gõ dở: cập nhật `savedForms` trực tiếp sau khi lưu thành công, không dùng refetch gây mất dữ liệu đang nhập dở ở các hàng khác.
  - Thêm `ConfirmModal` cảnh báo khi người dùng nhấn nút Back mà vẫn còn thay đổi chưa lưu ("Discard unsaved grades?").
  - Cập nhật `INDEX.md`.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/services/assignmentService.js` — gradeSubmissions — lưu điểm hàng loạt nguyên tử.
  - `src/components/class/AssignmentGradingView.jsx` — AssignmentGradingView — box đồng đều, Save all, cảnh báo discard.
  - `INDEX.md` — cập nhật trạng thái gradeSubmissions thành Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Focus vào ô lỗi đầu tiên kèm cuộn mượt (`scrollIntoView`) giúp người dùng dễ dàng phát hiện và sửa lỗi trong danh sách dài.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Tiến hành FE-PL-09 (Sidebar toàn cục & 4 trang tổng hợp).
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-08-01..10 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra màn hình chấm bài `Programming Assignment 1` tại `http://localhost:5173/classes/cls-a/assignments`.
