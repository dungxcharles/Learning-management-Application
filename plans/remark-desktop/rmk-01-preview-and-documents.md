# RMK-01 — Preview Tài Liệu Rộng Không Cuộn Kép & Preview Trên `/documents` (`UI-01`, `UI-05`, `UI-13` Docs)

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [GATE bắt buộc](../../docs/tests/remark-desktop/gates.md#rmk-01) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec RMK v1.0](../../docs/remark-desktop/spec.md) §1 (`AC-RMK-01`, `AC-RMK-02`); ảnh lỗi gốc: [UI-01-pdf-preview-desktop-500px.png](../../docs/remark-desktop/image/UI-01-pdf-preview-desktop-500px.png), [UI-05-global-documents-no-preview.png](../../docs/remark-desktop/image/UI-05-global-documents-no-preview.png).
- **Cần trước:** Nền `main` (`283431f`).
- **Đầu ra:** Modal Preview tài liệu PDF/TXT hiển thị rộng thoáng (`min(960px, 92vw)`, cao tối đa `88vh`), không cuộn kép, có nút `×` và thanh metadata 1 dòng; trang `/documents` có nút `Preview`; trong lớp, click tên file mở Preview trực tiếp thay vì tải thẳng.
- **Ước tính cơ sở:** 2–3 giờ.

## 1. Phạm vi

- CSS & Modal Preview: `frontend/src/styles/app.css` (hoặc `frontend/src/index.css` nếu điều chỉnh thứ tự cascade), `frontend/src/components/DocumentPreviewModal.jsx`
- Danh sách tài liệu trong lớp & toàn cục: `frontend/src/components/DocumentList.jsx`, `frontend/src/components/class/DocumentsTab.jsx`, `frontend/src/pages/OverviewDocumentsPage.jsx`
- Unit test FE: giữ xanh và mở rộng khi cần tại `frontend/test/documentPreviewAndBatch.test.js`, `frontend/test/overviewDocumentsData.test.js`

Không sửa backend, không sửa schema DB, không thêm thư viện PDF/DOCX ngoài, không chỉnh bố cục Mobile `390px` (tạm hoãn theo `RMK-D-04`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `RMK-01.01` | Sửa lỗi CSS cascade khiến `.modal { max-width: 500px }` (`index.css:302`) đè `.doc-preview-modal` / `.doc-preview-modal--wide` (`app.css:852–859`); nâng cấp layout `DocumentPreviewModal.jsx`: mở rộng modal PDF/TXT lên `min(960px, 92vw)` × `max-height: 88vh` dạng flex column không cuộn kép, thêm nút `×` ở header (`aria-label="Close preview"`), gom metadata thành thanh ngang 1 dòng gọn nhẹ, vùng PDF `<iframe>` / TXT `<pre>` co giãn `flex: 1; min-height: 0`, ghim cố định footer `Close` + `Download`. | Modal Preview PDF/TXT trên `1366×768` đạt bề rộng `>= 840px`, `0` cuộn kép, thanh công cụ PDF không bị bóp nát, nút `Close`/`Download`/`×` nhìn thấy ngay không phải cuộn; `.docx` vẫn hiện gọn hợp lý. | `GATE-RMK-01-01` |
| `RMK-01.02` | Tích hợp `DocumentPreviewModal` vào trang toàn cục `OverviewDocumentsPage.jsx` (`/documents`) với nút **Preview** (và click tên file mở Preview) bên cạnh nút **Download** cho cả Student & Teacher; bảo toàn hủy fetch qua `AbortController` và xử lý `403`/`404` không logout nhầm. | Từ `/documents`, Student & Teacher đều mở xem trước được `.pdf`, `.txt` và xem metadata `.docx` + tải file thật qua JWT. | `GATE-RMK-01-02` |
| `RMK-01.03` | Cập nhật `DocumentList.jsx` (`/classes/:id/documents`): bấm vào tên tài liệu mở trực tiếp `DocumentPreviewModal` (thay vì tải file thẳng); thao tác **Download** giữ nguyên ở menu 3 chấm (`⋮`) và nút trong modal; chạy hồi quy FE suite + build + kiểm trình duyệt thật. | Trải nghiệm xem tài liệu nhất quán giữa `/documents` và `/classes/:id/documents`, không phá menu 3 chấm / Edit / Delete của Teacher; `npm run test:all` + `npm run build` PASS. | `GATE-RMK-01-03` |

## 3. Điều kiện hoàn tất task

Đạt **3/3 GATE** (`GATE-RMK-01-01..03`) trong [gates.md](../../docs/tests/remark-desktop/gates.md#rmk-01), đủ `npm run test:documents` + `npm run test:overview` + `npm run test:all` + `npm run build`, ảnh đối chiếu sau sửa trên Desktop `1366×768` và `0` console/pageerror.

## 4. Khi có vấn đề và bàn giao

Dừng ngay nếu việc sửa CSS `.modal` làm méo kích thước các modal khác (Create/Edit Class, ConfirmModal, Upload Document). Cập nhật [results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md`, `evidence/ui.md`, [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
