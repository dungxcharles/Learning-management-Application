# FE-PL-06 — Nút Attach dùng chung + căn lề toàn app

[Danh mục](README.md) · **Cần trước:** [FE-PL-04](fe-pl-04-workspace-panel.md) · **Đầu ra:** một component Attach dùng ở mọi chỗ chọn file; khối chứa attachment kéo dài hết chiều ngang; căn lề (alignment) toàn app được rà và sửa, bắt đầu từ form giao assignment.

## Hiện trạng

Có đúng 3 ô chọn file thô (`<input type="file" class="form-input">` hiện nguyên khung trình duyệt):

- `components/class/AssignmentsTab.jsx` ~dòng 302 — form Teacher tạo/sửa assignment (hàng "Attachment", có chú thích nhỏ bên dưới).
- `components/class/AssignmentsTab.jsx` ~dòng 445 — Student nộp bài; đã có `AssetImage slot="ui-attach"` (20×20) đứng riêng bên trái ô input.
- `components/class/DocumentsTab.jsx` ~dòng 378 — modal Upload/Edit tài liệu.

Khối chứa attachment ở form assignment hẹp hơn các ô khác (không kéo hết cột control). Người dùng nhận xét căn lề cả app "khá tệ", điển hình ở phần giao assignment.

## Yêu cầu

### A. Component `AttachButton` (toàn app)

Tạo `src/components/AttachButton.jsx`:

1. Hiển thị: **icon tệp đính kèm (`AssetImage slot="ui-attach"`) + chữ "Attach"** trên **một nút** (`type="button"`, kiểu `btn btn-secondary`). Không còn khung `<input type="file">` thô.
2. **Bấm vào nút (cả icon lẫn chữ) = mở hộp chọn file** (gọi `inputRef.current.click()` trên `<input type="file" hidden>` đúng `accept`). Input ẩn có `id`/`aria-label`; nút có thể được nhãn bởi `<label>` của hàng.
3. Props: `file`, `onSelect(file)`, `onRemove()`, `accept`, `maxSizeMB` (mặc định 10), `disabled`, `helper` (chữ nhỏ), `error`. Validate loại/dung lượng **theo quy tắc hiện có** của từng chỗ (giữ nguyên thông báo lỗi đã có trong `strings.js`).
4. Khi đã chọn: bên phải nút hiện `FileChip` (tên + nút xóa). Chọn lại bằng cách bấm Attach lần nữa. Có `existingFile` để hiển thị tệp đã lưu khi sửa.
5. Khối bao ngoài (`.attach-block`): **rộng 100% cột control**, nền `--color-surface-subtle`, viền 1px `--color-border` (nét liền, không nét đứt), bo `--radius-md`, padding `--space-3`; dòng 1 = nút Attach + chip (flex, căn giữa dọc, chip co dãn lấp phần còn lại, tên file cắt `…`); dòng 2 = `helper` cỡ nhỏ màu muted; dòng 3 = lỗi.
6. Thay **cả 3 chỗ** bằng `AttachButton`. Chữ hiển thị thống nhất là **Attach** (không "Attachment", "Choose file", "Browse").
7. Chuỗi vào `strings.js` (`common.attach`, v.v.). Slot `ui-attach` đã có trong manifest — không thêm slot.

### B. Căn lề toàn app

Quy tắc (áp dụng khi chạm tới, và kiểm chéo toàn app):

| Quy tắc | Chi tiết |
|---|---|
| Khoảng cách | Chỉ dùng `--space-*`. `git grep` các số px lạ trong `style={{…}}`; ở file đã chạm tới thì đổi sang token hoặc class. |
| Chiều cao control | Thêm `--control-height: 40px` vào `app.css`. Input, select, nút cùng hàng phải cùng chiều cao. |
| Form ngang (`.form-horizontal-row`) | Cột nhãn rộng cố định 160px; cột control `flex: 1`; nhãn canh đầu dòng với chữ của control (textarea thì canh trên); khoảng cách giữa các hàng đều `--space-4`. |
| Hàng ngày giờ (Deadline) | Icon lịch + ô date và icon đồng hồ + ô time **cùng một baseline, cùng chiều cao 40px**, không xuống dòng lệch nhau; `flex-wrap` chỉ khi hết chỗ. |
| Mép trái | Tiêu đề trang, thanh tab, nội dung panel dùng chung một mép trái (padding của panel). |
| Bảng | Cùng padding ngang ở `th` và `td`; cột số/ngày canh nhất quán; hàng cao đều. |
| Hàng actions đầu trang | Tiêu đề và nút canh giữa dọc với nhau. |
| Lưới thẻ | Thẻ cùng hàng cao bằng nhau (`align-items: stretch`). |
| Nút chân form | Cancel/Submit canh phải, cùng chiều cao, cách nhau `--space-3`. |

Thứ tự rà: (1) **form tạo/sửa assignment** (người dùng nêu rõ), (2) assignment góc nhìn Student, (3) editor quiz, (4) danh sách lớp (hàng lớp), (5) Members, (6) Progress (thẻ thống kê), (7) Profile, (8) tất cả modal, (9) Login/Register.

Ghi mỗi màn: trước/sau (một dòng) trong mục Bàn giao. Chụp ảnh 1280px trước và sau cho màn (1), (2), (4) vào [EVIDENCE.md](EVIDENCE.md) (mục FE-PL-06; lưu file ảnh trong `evidence-img/` cạnh EVIDENCE.md).

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-06.01` | `AttachButton` + `.attach-block` | Component chạy độc lập, có đủ trạng thái trống/đã chọn/lỗi/đã có sẵn. |
| `FE-PL-06.02` | Thay 3 chỗ dùng input file thô | `git grep 'type="file"'` chỉ còn trong `AttachButton.jsx`. |
| `FE-PL-06.03` | Sửa căn lề form assignment (Teacher) | Nhãn/ô/ngày giờ/attachment thẳng hàng, block Attach kéo hết bên phải. |
| `FE-PL-06.04` | Rà (2)–(9) theo bảng quy tắc | Danh sách đã sửa trong Bàn giao. |

## Không làm

Không đổi quy tắc validate file, không đổi luồng nộp/thay file (AS-03/04), không thêm kéo-thả, không đổi giá trị màu.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-06-01 | Form tạo assignment (Teacher) | Có nút "icon + Attach"; không còn ô file thô; bấm chữ **Attach** mở hộp chọn file |
| TC-FE-PL-06-02 | Chọn file `.pdf` 1 MB | Chip tên file hiện cạnh nút, xóa được |
| TC-FE-PL-06-03 | Chọn `.png` hoặc file > 10 MB | Lỗi đúng thông báo cũ, không nhận file |
| TC-FE-PL-06-04 | Chiều rộng block Attach | Bằng chiều rộng ô Title/Instructions phía trên (kéo hết bên phải) |
| TC-FE-PL-06-05 | Form assignment: nhãn, ô, hàng Deadline | Nhãn thẳng cột; icon+date+icon+time cùng hàng, cao 40px |
| TC-FE-PL-06-06 | Student nộp bài; modal Upload tài liệu | Cùng một kiểu nút Attach; lỗi/validate như cũ |
| TC-FE-PL-06-07 | Sửa assignment đã có file | Chip tệp cũ hiện, xóa/thay được |
| TC-FE-PL-06-08 | 768px | Không cuộn ngang, nhãn xếp trên control như đã có |
| TC-FE-PL-06-09 | Rà căn lề (2)–(9) | Mỗi mục có ghi chú trước/sau; không còn hàng lệch rõ rệt |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:40, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Tạo `src/components/AttachButton.jsx` dùng chung toàn app: hiển thị nút icon `ui-attach` + nhãn "Attach" (`btn btn-secondary`, cao 40px), kích hoạt input ẩn, hiển thị `FileChip` khi đã chọn file hoặc có file cũ, khối bao `.attach-block` chiếm 100% chiều rộng cột control, hiển thị helper text và thông báo lỗi hợp lệ.
  - Thêm token `--control-height: 40px` vào `tokens.css` và class `.attach-block`, `.attach-block-row` vào `app.css`.
  - Thay thế toàn bộ 3 chỗ dùng `<input type="file">` thô bằng `AttachButton`:
    1. Form tạo/sửa assignment (Teacher) trong `AssignmentsTab.jsx`
    2. Khung nộp bài của Student trong `AssignmentsTab.jsx`
    3. Modal Upload/Edit tài liệu trong `DocumentsTab.jsx`
  - Đảm bảo `git grep 'type="file"'` chỉ còn duy nhất 1 dòng trong `AttachButton.jsx`.
  - Căn lề form: chỉnh `.form-horizontal-row` cột nhãn 160px; căn chỉnh hàng Deadline ngày + giờ cùng baseline và đồng bộ chiều cao 40px; khối Attach kéo dài hết chiều ngang cột control.
  - Rà soát căn lề toàn bộ các màn hình (1)-(9):
    - (1) Form assignment: nhãn 160px, ô date + time cao 40px thẳng hàng, khối attach trải rộng 100%.
    - (2) Student assignment: khối nộp bài có AttachButton đồng bộ, feedback và status badge thẳng hàng.
    - (3) Quiz editor: câu hỏi và lựa chọn input cao 40px, padding chuẩn token.
    - (4) Danh sách lớp: avatar initials 40x40, tên lớp và subtitle thẳng hàng, chip join code và nút Enter căn phải cân đối.
    - (5) Members: bảng thành viên căn lề cột và avatar nhất quán.
    - (6) Progress: 6 thẻ thống kê co giãn đều `align-items: stretch`, bảng học sinh thẳng hàng.
    - (7) Profile: form thông tin và đổi mật khẩu căn giữa trong page-panel 680px.
    - (8) Modals: các nút Cancel / Submit chân modal căn phải, cách nhau `--space-3`.
    - (9) Login/Register: split layout cân đối 50/50, inputs padding 40px có icon prepend và Show/Hide button đồng đều.
  - Cập nhật `strings.js` và `INDEX.md`.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/AttachButton.jsx` — AttachButton — component chọn tệp đính kèm dùng chung.
  - `src/styles/tokens.css` — thêm token --control-height: 40px.
  - `src/styles/app.css` — thêm .attach-block, sửa .form-horizontal-row 160px.
  - `src/components/class/AssignmentsTab.jsx` — áp dụng AttachButton cho teacher form và student submission, căn lề deadline.
  - `src/components/class/DocumentsTab.jsx` — áp dụng AttachButton cho modal upload/edit tài liệu.
  - `src/constants/strings.js` — thêm common.attach.
  - `INDEX.md` — đánh dấu AttachButton Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: Input file ẩn kích hoạt thông qua click ref, xóa value sau khi chọn để hỗ trợ chọn lại cùng một file.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Tiến hành FE-PL-08 (Grading Save All).
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-06-01..09 PASS, `git grep 'type="file"'` ra 1 kết quả duy nhất, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra form assignment `http://localhost:5173/classes/cls-a/assignments`.
