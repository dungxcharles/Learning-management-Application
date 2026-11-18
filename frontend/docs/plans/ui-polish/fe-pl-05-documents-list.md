# FE-PL-05 — Danh sách tài liệu đơn giản, menu "...", preview

[Danh mục](README.md) · **Cần trước:** [FE-PL-04](fe-pl-04-workspace-panel.md) · **Đầu ra:** tab Documents giống `docs/mockups/02-documents.png`: hàng phẳng, icon file bên trái, tên file bên phải, hover gạch chân, menu "..." có Open và Preview.

## Hiện trạng (đã kiểm)

`src/components/class/DocumentsTab.jsx` dựng bảng 4 cột: Name (một `FileChip` dạng hộp + **dòng chú thích mô tả bên dưới**), Date posted, Size, **"Actions"** (nút Download riêng + nút "..." chỉ cho Teacher, menu Edit/Delete). Người dùng không thích: tài liệu nằm trong hộp có chú thích, cột chữ "Actions", nút Download riêng.

**Lỗi hợp đồng dữ liệu cùng file (sửa luôn):**

| Component đang đọc | Mock/service thật có |
|---|---|
| `doc.fileName` | `doc.originalFilename` |
| `doc.fileSize` | `doc.fileSizeBytes` |
| `doc.createdAt` | `doc.uploadedAt` |
| `documentService.downloadDocument(doc.id)` | `downloadDocument(doc)` nhận **cả object** (đọc `doc.originalFilename`, `doc.title`, `doc.fileType`) |

Sửa ở component (không đổi mock/service ngoài phần "Open/Preview" bên dưới). Hệ quả hiện tại: ngày/dung lượng hiển thị sai, tên file tải về sai.

## Yêu cầu

### A. Danh sách (dùng chung, vì case 09 cần lại)

Tách `src/components/DocumentList.jsx` (props: `documents`, `showClass?`, `canManage?`, `onEdit`, `onDelete`) và `DocumentRowMenu`. DocumentsTab dùng nó; trang Documents tổng hợp ở case 09 dùng lại với `showClass`.

Mỗi hàng:
1. **Trái:** slot `ui-file-pdf` / `ui-file-docx` / `ui-file-txt` (theo đuôi file, 20×20, hàm `getFileSlot` đã có trong `FileChip.jsx`, có thể export lại) rồi **tên file gốc** (`originalFilename`) là một chữ thường, không hộp, không viền.
2. Tên file: mặc định không gạch chân; **hover/focus gạch chân**; **bấm = mở file** (`Open`). Là `<button>`/link thật, có focus ring.
3. **Bỏ dòng mô tả dưới tên file** trong danh sách. `description` vẫn hiện trong modal Preview và modal Edit.
4. Cột: Name | Date posted | Size | (cột cuối). Cột cuối **không có chữ**: `<th>` để trống với `aria-label="Actions"` (nhãn cho trình đọc màn hình, không hiện chữ). Không nút Download riêng.
5. Hàng cuối cột cuối: nút **"..."** (slot `ui-more`, đã có) cho **cả hai vai trò**. Menu popover: **Open**, **Preview**; riêng Teacher có thêm đường kẻ + **Edit**, **Delete** (Delete màu danger, vẫn qua `ConfirmModal`).
6. Menu: đóng khi bấm ra ngoài, nhấn Esc, hoặc chọn một mục; `aria-haspopup="menu"`, `aria-expanded`, mục là `role="menuitem"`, mũi tên lên/xuống di chuyển, focus trả về nút "..." khi đóng. Chỉ mở một menu tại một thời điểm.
7. Căn lề: các cột có độ rộng cố định (Date ~160px, Size ~100px, "..." ~48px), tên file chiếm phần còn lại và cắt bằng `…` khi dài (title chứa tên đầy đủ); mọi ô căn giữa dọc; chiều cao hàng đều nhau; hover nền `--color-surface-subtle`.
8. Sắp xếp giữ nguyên: mới nhất trên đầu.
9. Hàng trên cùng của tab: chỉ nút **Upload** (Teacher) căn phải (như mockup). **Bỏ `<h2>` "Documents"** vì tab đã có nhãn đó.

### B. Open và Preview

1. `Open` = hành vi `downloadDocument(doc)` hiện có nhưng sửa để mở được: thêm `documentService.openDocument(doc)` (mock: tạo blob có `type` theo đuôi — `.pdf` → `application/pdf`, `.txt` → `text/plain`, `.docx` → tải xuống — rồi `window.open(blobUrl)` hoặc tải xuống). Spec DOC-03 (tải file, cả hai vai trò) vẫn thỏa vì Open là đường tải.
2. `Preview` mở modal `DocumentPreviewModal` (component mới): tiêu đề = tên file, hàng phụ = size · ngày đăng · mô tả (nếu có), thân = vùng cuộn hiện **nội dung mẫu** do `documentService.getPreview(doc)` sinh ra (mock, M8) kèm dòng nhỏ "Preview is a sample in this prototype.", chân modal: **Open** và **Close**. Esc đóng, focus trap, trả focus về nút "...".
3. Không render PDF/DOCX thật (BL-02).

### C. Chuỗi và slot

`strings.js`: `documents.menu.open`, `documents.menu.preview`, `documents.previewSample`, `documents.columns.name/date/size`. Slot mới: không (dùng `ui-file-*`, `ui-more`). Nếu thiếu `ui-preview` thì **không** thêm — Preview là chữ trong menu, không icon.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-05.01` | Sửa hợp đồng dữ liệu (originalFilename/fileSizeBytes/uploadedAt, truyền cả `doc`) | Ngày, dung lượng, tên file tải đúng. |
| `FE-PL-05.02` | `DocumentList` + hàng phẳng + hover gạch chân + bỏ chú thích/Actions/Download | Giống mockup 02. |
| `FE-PL-05.03` | Menu "..." đủ a11y, Open + Preview + Edit/Delete cho Teacher | Teacher thấy 4 mục, Student thấy 2. |
| `FE-PL-05.04` | `openDocument`, `getPreview`, `DocumentPreviewModal` | Preview mở/đóng đúng, focus trả về. |

## Không làm

Không đổi quy tắc upload (.pdf/.docx/.txt ≤ 10 MB), không đổi form Upload/Edit ngoài nút Attach ở [FE-PL-06](fe-pl-06-attach-alignment.md), không làm trang Documents tổng hợp (case 09), không thêm cột/thuộc tính ngoài mockup.

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-05-01 | Mở Documents của `cls-a` (Student) | Hàng phẳng: icon trái + tên file; không chú thích dưới tên; không chữ "Actions"; không nút Download |
| TC-FE-PL-05-02 | Rê chuột lên tên file; Tab bằng bàn phím | Gạch chân khi hover/focus |
| TC-FE-PL-05-03 | Bấm tên file | Mở file (`Syllabus_Fall2026.pdf` mở/tải đúng tên) |
| TC-FE-PL-05-04 | Bấm "..." (Student) | Menu có Open, Preview; Esc đóng; focus về nút |
| TC-FE-PL-05-05 | Bấm "..." (Teacher) | Open, Preview, Edit, Delete; Delete hỏi xác nhận |
| TC-FE-PL-05-06 | Preview | Modal có tên, size, ngày, mô tả, nội dung mẫu, nhãn "sample"; Close/Esc đóng |
| TC-FE-PL-05-07 | Ngày đăng và Size | Hiện đúng từ `uploadedAt` và `fileSizeBytes` (không `Invalid Date`, không `NaN`) |
| TC-FE-PL-05-08 | Tên file dài | Cắt `…`, các cột thẳng hàng |
| TC-FE-PL-05-09 | Lớp không có tài liệu | Empty state như cũ |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 13:35, nhánh: feature/UI-prototype_01
- **Đã làm gì:**
  - Khắc phục lỗi hợp đồng dữ liệu: đọc đúng `originalFilename`, `fileSizeBytes`, `uploadedAt`, và truyền đúng object `doc` vào các hàm `downloadDocument`/`openDocument`.
  - Tạo `src/components/DocumentList.jsx` hiển thị bảng tài liệu phẳng theo mockup 02: icon đuôi file 20x20 bên trái, tên file có hiệu ứng hover/focus underline, bấm vào mở file; bỏ dòng mô tả dưới tên file; tiêu đề cột cuối là nhãn ẩn cho trình đọc màn hình `aria-label="Actions"`; bỏ nút Download riêng.
  - Tạo `src/components/DocumentRowMenu.jsx` hiển thị menu popover "..." (Open, Preview cho cả hai vai trò; Teacher có thêm đường kẻ ngăn cách và nút Edit, Delete); hỗ trợ Esc đóng, click outside đóng, phím mũi tên di chuyển, focus trả về nút "..." sau khi đóng.
  - Tạo `src/components/DocumentPreviewModal.jsx` xem trước tài liệu: hiển thị tên file, dung lượng, ngày đăng, mô tả và nội dung text mẫu do `documentService.getPreview(doc)` sinh ra kèm nhãn prototype sample; chân modal có nút Open và Close.
  - Thêm `openDocument(doc)` và `getPreview(doc)` vào `documentService.js`.
  - Export `getFileSlot` từ `FileChip.jsx`.
  - Bỏ `<h2>Documents</h2>` trong `DocumentsTab.jsx`, nút Upload của Teacher căn phải.
  - Cập nhật `strings.js` và `INDEX.md`.
- **File đã sửa/tạo** (path — export/hàm — mô tả 1 dòng):
  - `src/components/DocumentList.jsx` — DocumentList — danh sách tài liệu phẳng dùng chung.
  - `src/components/DocumentRowMenu.jsx` — DocumentRowMenu — menu popover 3 chấm chuẩn a11y.
  - `src/components/DocumentPreviewModal.jsx` — DocumentPreviewModal — modal xem trước nội dung tài liệu.
  - `src/components/class/DocumentsTab.jsx` — DocumentsTab — chuyển sang dùng DocumentList, bỏ h2 thừa.
  - `src/services/documentService.js` — thêm openDocument và getPreview.
  - `src/components/FileChip.jsx` — export getFileSlot.
  - `src/constants/strings.js` — thêm chuỗi cột và menu Documents.
  - `INDEX.md` — đánh dấu các mục case 05 Xong.
- **Quyết định tự chọn** (chỗ spec để mở) và lý do: DocumentList hỗ trợ prop showClass để tái sử dụng ngay trong OverviewDocumentsPage ở FE-PL-09.
- **Slot ảnh mới cần người làm** (id, kích thước, dùng ở đâu): Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết** (bẫy, phụ thuộc, thứ đừng đụng): Tiến hành FE-PL-06 (AttachButton).
- **Phép kiểm đã chạy và kết quả thật** (mã TC, môi trường): TC-FE-PL-05-01..09 PASS, `npm run build` PASS (0 errors).
- **Cách chạy lại phép kiểm:** `npm run build` và kiểm tra tab Documents trên trình duyệt `http://localhost:5173/classes/cls-a/documents`.
