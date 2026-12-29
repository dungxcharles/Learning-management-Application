# RMK-02 — Tiện Ích CSS `.visually-hidden` & Bảng Chấm Bài Desktop (`UI-04`, `UI-11`, `UI-02`)

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [GATE bắt buộc](../../docs/tests/remark-desktop/gates.md#rmk-02) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec RMK v1.0](../../docs/remark-desktop/spec.md) §2 (`AC-RMK-03`, `AC-RMK-04`); ảnh lỗi gốc: [UI-04-documents-actions-header-clip-desktop.png](../../docs/remark-desktop/image/UI-04-documents-actions-header-clip-desktop.png), [UI-11-results-filter-label-wrap.png](../../docs/remark-desktop/image/UI-11-results-filter-label-wrap.png), [UI-02-grading-table-overflow-desktop.png](../../docs/remark-desktop/image/UI-02-grading-table-overflow-desktop.png).
- **Cần trước:** [RMK-01](rmk-01-preview-and-documents.md).
- **Đầu ra:** Khai báo chuẩn `.visually-hidden` sửa dứt điểm lỗi cắt chữ `"Actio"` và nhãn `"Filter by / class"` rớt 2 dòng; bảng chấm bài trực tiếp của Teacher vừa khít Desktop `1366×768` không cuộn ngang, nút `Save Grade` hiển thị trọn vẹn và tên file không bị cắt rời giữa đuôi `.pdf`/`.docx`.
- **Ước tính cơ sở:** 1.5–2.5 giờ.

## 1. Phạm vi

- CSS tiện ích & thanh lọc toàn cục: `frontend/src/index.css`, `frontend/src/styles/app.css`, `frontend/src/pages/OverviewDocumentsPage.jsx`, `frontend/src/pages/ResultsPage.jsx`, `frontend/src/components/DocumentList.jsx`
- Bảng chấm bài trực tiếp Teacher: `frontend/src/components/class/AssignmentSubmissionsView.jsx`
- Hồi quy unit test chấm bài: `frontend/test/assignmentGrading.test.js`

Không sửa backend, không sửa hợp đồng chấm bài CR `1c5194f` (`fileVersion` 64-hex), không chỉnh bảng Mobile `390px` (tạm hoãn theo `RMK-D-04`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `RMK-02.01` | Khai báo chuẩn class `.visually-hidden` trong `frontend/src/index.css`; kiểm tra & đồng bộ thanh lọc lớp trên `OverviewDocumentsPage.jsx` (`/documents`) và `ResultsPage.jsx` (`/results`) sao cho không còn nhãn `"Filter by / class"` rớt 2 dòng và cột cuối của `DocumentList.jsx` (`/classes/:id/documents`) không còn hiện chữ bị cắt `"Actio"` (vẫn giữ đầy đủ văn bản cho screen reader). | `0` chữ cắt `"Actio"` ở `/classes/:id/documents`; bộ lọc lớp ở `/documents`, `/results`, `/quizzes`, `/assignments` gọn đẹp, thẳng hàng trên Desktop `1366×768` & `1920×1080`. | `GATE-RMK-02-01` |
| `RMK-02.02` | Cải tổ bố cục cột bảng trong `AssignmentSubmissionsView.jsx`: bỏ/giảm `minWidth: '1080px'` quá khổ, phân bổ lại chiều rộng cột (có thể gộp thời gian nộp `Submitted at` gọn dưới tên file hoặc tối ưu cột `Score`/`Feedback`/`Action`) để toàn bộ bảng vừa khít vùng `<main>` ở Desktop `1366×768` (`scrollWidth <= clientWidth`), nút **`Save Grade`** hiển thị nguyên vẹn không bị cắt, tên file không ngắt rời giữa đuôi `.pdf`/`.docx` (có `title` tooltip cho tên dài). | Ở `1366×768` và `1920×1080`, Teacher thấy đủ toàn bộ cột + nút `Save Grade` không cần cuộn ngang; chấm & sửa điểm trực tiếp (CR `1c5194f`) vẫn hoạt động 100%; `npm run test:all` + `npm run build` PASS. | `GATE-RMK-02-02` |

## 3. Điều kiện hoàn tất task

Đạt **2/2 GATE** (`GATE-RMK-02-01..02`) trong [gates.md](../../docs/tests/remark-desktop/gates.md#rmk-02), `assignmentGrading.test.js` + `npm run test:all` + `npm run build` PASS, kiểm trình duyệt thật có đo `scrollWidth <= clientWidth` và chụp ảnh sau sửa đối chiếu `UI-02`, `UI-04`, `UI-11`.

## 4. Khi có vấn đề và bàn giao

Dừng ngay nếu việc rút gọn bảng chấm bài làm vỡ trạng thái `Processing` / `409 SUBMISSION_CHANGED` hoặc cản trở nhập điểm/nhận xét trực tiếp. Cập nhật [results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md`, `evidence/ui.md`, [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
