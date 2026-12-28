# PB-04 — G08: Hide lớp cá nhân, danh sách lớp ẩn & bố cục lớp

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/part-b/gates/pb-04-hide-classes.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec Phần B](../../docs/part-b/spec.md) §5 (`AC-PB-G08`), [API Contract](../../docs/api.md) §PART-B.2.
- **Cần trước:** [PB-03](pb-03-v002-migration.md).
- **Đầu ra:** Teacher & Student ẩn/hiện lớp theo tài khoản cá nhân lưu bền vững trong `user_hidden_class`, xem mục **Hidden classes** và cải thiện hiển thị `Description` / bố cục trên `/classes`.
- **Ước tính cơ sở:** 3–5 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Backend: `UserHiddenClass`, `UserHiddenClassId`, `UserHiddenClassRepository`, `ClassService`, `ClassController`, `ClassListItemResponse` & `ClassResponse` trong `backend/src/main/java/com/learnclass/classes/`
- Backend test: `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java`
- Frontend: `frontend/src/services/classService.js`, module pure-logic `frontend/src/services/classVisibility.js`, `frontend/src/pages/ClassListPage.jsx`, `frontend/src/styles/classNames.css`
- Frontend test: `frontend/test/classVisibility.test.js` + script trong `frontend/package.json`

Không làm Archive toàn lớp (`V003`), không thay đổi quyền truy cập trực tiếp `/classes/{id}/*`, không phá quy tắc tên lớp 150 ký tự (`STAB-05`) hay xóa lớp rỗng (`CL-05`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `PB-04.01` | Triển khai entity/repository `user_hidden_class` và 3 hành vi API: `GET /classes?includeHidden=false\|true` (thêm field `hidden` vào `ClassListItemResponse` & `ClassResponse`), `POST /classes/{id}/hide` (`204` idempotent), `DELETE /classes/{id}/hide` (`204` idempotent) kèm kiểm quyền `401`/`403`/`404`; viết `ClassVisibilityIntegrationTest.java`. | Ẩn lớp chỉ ảnh hưởng chính user gọi, người khác vẫn thấy; `CL-05` xóa lớp rỗng đã ẩn giữ nguyên `200 OK` và tự dọn `user_hidden_class`; 401/403/404 chuẩn hợp đồng. | `GATE-PB-04-01` |
| `PB-04.02` | Nối UI trên `ClassListPage.jsx` & `classService.js`: nút Hide/Unhide, mục/bộ lọc **Hidden classes**, hiển thị `Description` gọn không tràn (kèm tên lớp 150 ký tự), tách hàm thuần `classVisibility.js` và viết `classVisibility.test.js`. | Trạng thái ẩn giữ sau F5/relogin, xóa sạch khi đổi tài khoản; chuột & bàn phím dùng được ở `768`/`1280`. | `GATE-PB-04-02` |
| `PB-04.03` | Chạy full backend `mvn clean verify` (`ddl-auto=validate` 15 bảng), toàn bộ frontend tests + `npm run build`, và kiểm trình duyệt thật `TC-PB-12` cho Teacher A, Student S1, Student S2, Teacher B. | `TC-PB-12` Đạt 100%, 0 regression trên `CL-01..06`, `STAB-05` và `PB-01`. | `GATE-PB-04-03` |

Bước sau chỉ bắt đầu khi mọi GATE của bước trước đã Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **3/3 phép kiểm bắt buộc** (`GATE-PB-04-01`..`03`) trong [file test của task](../../docs/tests/part-b/gates/pb-04-hide-classes.md), đủ code test BE/FE mới, full suite xanh và bằng chứng trình duyệt thật.

## 4. Khi có vấn đề và bàn giao

Dừng tại step nếu phát hiện rò trạng thái ẩn giữa tài khoản hoặc lỗi xóa lớp rỗng `CL-05`; báo Supervisor theo [execution-rules.md](execution-rules.md). Cập nhật `docs/ui-index.md`, `evidence/ui.md`, `evidence/part-b.md`, [results.md](../../docs/tests/part-b/results.md) và [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
