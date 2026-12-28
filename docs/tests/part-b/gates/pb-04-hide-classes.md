# Test PB-04 — G08: Hide lớp cá nhân, danh sách lớp ẩn & bố cục lớp

[Plan PB-04](../../../../plans/part-b/pb-04-hide-classes.md) · [Spec Phần B](../../../part-b/spec.md) · [18 TC](../cases.md) · [Kiến trúc Code Test](../test-architecture.md) · [Kết quả](../results.md)

**Tập bắt buộc:** 3 phép kiểm (`GATE-PB-04-01`..`03`) bên dưới. Phải đạt cả 3 GATE cùng integration test BE, unit test FE và kiểm trình duyệt thật mới qua `PB-04`.

**Ranh giới:** Chỉ triển khai Hide lớp cá nhân (`user_hidden_class`) và bố cục/Description trên `/classes`; không làm Archive toàn lớp (`V003`).

## GATE-PB-04-01 — API `hide` / `unhide` / `includeHidden`, Quyền & Xóa lớp rỗng (`CL-05`)

- **Đối chứng:** `TC-PB-12` (API); `AC-PB-G08`; `CL-05`.
- **Code test bắt buộc:** `backend/src/test/java/com/learnclass/classes/ClassVisibilityIntegrationTest.java`.
- **Cách kiểm:** Kiểm qua HTTP thật: `POST /classes/{id}/hide` & `DELETE /classes/{id}/hide` gọi lặp 2 lần (idempotent `204`); khách (`401`), Teacher B ngoài lớp & S3 ngoài lớp (`403`), lớp không tồn tại (`404`); S1 ẩn Lớp A → `GET /classes` của S1 ẩn Lớp A, `includeHidden=true` trả đủ kèm `hidden=true`, S2 & Teacher A vẫn thấy Lớp A, S1 gọi `GET /classes/{id}` trực tiếp vẫn `200`; Teacher A ẩn lớp rỗng R rồi gọi `DELETE /classes/{R}` (`CL-05`).
- **Mong đợi để Đạt:** 100% assertion PASS; cách ly hoàn toàn giữa các tài khoản; xóa lớp rỗng đã ẩn giữ nguyên `200 OK` theo `CL-05` và tự dọn dòng trong `user_hidden_class`.

## GATE-PB-04-02 — Giao diện `/classes`, Hidden classes & Bố cục Description

- **Đối chứng:** `TC-PB-12` (FE logic & UI); `AC-PB-G08`; hồi quy `STAB-05` (tên lớp 150 ký tự).
- **Code test bắt buộc:** `frontend/test/classVisibility.test.js` (tách Active vs Hidden, toggle Hide/Unhide, dọn state khi đổi tài khoản) + `npm run test:classes`.
- **Cách kiểm:** Chạy unit test + kiểm trên `/classes` với tên lớp 150 ký tự không khoảng trắng và `Description` dài ở `768`/`1280`, thao tác chuột & bàn phím.
- **Mong đợi để Đạt:** Nút Hide/Unhide và mục **Hidden classes** hoạt động mượt, `Description` dài & tên 150 ký tự không tràn/che nút Enter hay mã lớp; đổi tài khoản không rò trạng thái lớp ẩn.

## GATE-PB-04-03 — Tích hợp Trình duyệt thật & Hồi quy toàn hệ thống

- **Đối chứng:** `TC-PB-12` (full flow); hồi quy `CL-01..06`, `STAB-05`, `PB-01`.
- **Cách kiểm:** Chạy `mvn clean verify` (`ddl-auto=validate` 15 bảng), chạy `npm run test:all` + `npm run build`; thực hiện trọn luồng trình duyệt thật `TC-PB-12` với Teacher A, S1, S2, Teacher B (bao gồm F5 và đăng xuất/đăng nhập lại).
- **Mong đợi để Đạt:** 100% BE/FE tests + build PASS, trình duyệt thật đạt trọn kịch bản `TC-PB-12` với 0 console/pageerror.

## Ghi kết quả và xử lý lỗi

Ghi kết quả từng GATE, lệnh test, ảnh đối chiếu vào `evidence/part-b.md`, `evidence/ui.md`, `docs/ui-index.md`, [results.md](../results.md) và `CURRENT.md`. Gặp lỗi hoặc mâu thuẫn → dừng hỏi Supervisor theo [execution-rules.md](../../../../plans/part-b/execution-rules.md).
