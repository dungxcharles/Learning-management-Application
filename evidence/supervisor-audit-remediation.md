# Khắc phục phát hiện kiểm toán SUP-01..SUP-22

## Đợt 1 — SUP-01, SUP-02, SUP-03, SUP-04, SUP-06 — 2026-12-29 16:37 (UTC+07:00)

- **Nhánh:** `fix/supervisor-audit-remediation`, tách từ `main` `25f555f`. Chưa commit/push/merge.
- **Môi trường thử:** PostgreSQL 16.16 riêng (UTF-8, locale `C`), JDK 17, `ddl-auto=validate`, trình duyệt trong ứng dụng ở 1366×768 trên bản build production.
- **Không đổi:** `schema.sql`, `V001`, `V002`, `backend/pom.xml`, `frontend/package.json`.

### Kết quả trước và sau

| Mã | Trước sửa | Sau sửa |
|---|---|---|
| SUP-01 | 50 Attempt hết hạn cùng lúc, pool 10: chờ tới khoảng 30 giây, phần lớn request trả `401` hoặc `500`, chỉ 1–9/50 Attempt được nộp | Cùng kịch bản, cùng pool 10: 0 lỗi, chậm nhất 137 ms, 50/50 Attempt nộp đúng một lần |
| SUP-02 | 6/6 test tương tranh đỏ: token đã logout dùng lại được, tên hiển thị bị ghi đè | 6/6 xanh |
| SUP-03 | Content-Type sai, thiếu tham số hoặc part, multipart hỏng trả `500`; Accept lạ trả `401` | `415`, `400`, `400`, `406`; file quá 10 MB vẫn `413` |
| SUP-04 | Vùng nội dung trắng khi tải lớp gặp `500` | Màn hình lỗi có Retry; bấm lại khi backend hồi phục thì tải được. `/403` và `/404` vẫn như cũ |
| SUP-06 | Đề bài và nhận xét dồn thành một dòng | Giữ xuống dòng, thụt đầu dòng và ngắt từ dài |

### Phép kiểm

- Backend `mvn -B -o clean verify`: **403/403**, 0 fail/error/skip, `HHH90003004` = 0 (22 test mới).
- Frontend `npm run test:all`: **165/165**; `npm run build` đạt. Không có test tự động mới cho SUP-04 và SUP-06; hai mục này kiểm bằng trình duyệt.
- Console trình duyệt chỉ có 2 dòng `500` do chính phép thử SUP-04 tạo ra.
- Lỗi phát hiện khi kiểm trên JAR: đăng nhập sai với `Accept: application/xml` không ghi được body lỗi và để lại stack trace. Đã sửa bằng cách đặt JSON cho mọi handler, thêm test, rồi chạy lại full verify.
- Ảnh trình duyệt chụp trước khi sửa lỗi trên; phần sửa đó chỉ đổi `GlobalExceptionHandler` và một file test, không đổi frontend.

### Bằng chứng

- [SUP-01 trước và sau](test-logs/sup-remediation/dot-1/sup01-before-after.txt)
- [SUP-02 và SUP-03 trước và sau](test-logs/sup-remediation/dot-1/sup02-sup03-before-after.txt), [SUP-03 trên JAR](test-logs/sup-remediation/dot-1/sup03-live-jar.txt)
- [Backend verify](test-logs/sup-remediation/dot-1/backend-verify-summary.txt), [frontend test và build](test-logs/sup-remediation/dot-1/frontend-test-build.txt)
- SUP-04: [trước](test-logs/sup-remediation/dot-1/before-SUP-04-class-500-1366.jpg), [sau](test-logs/sup-remediation/dot-1/after-SUP-04-class-500-1366.jpg)
- SUP-06: [trước](test-logs/sup-remediation/dot-1/before-SUP-06-assignment-1366.jpg), [sau, cũng là kết quả Retry của SUP-04](test-logs/sup-remediation/dot-1/after-SUP-04-retry-SUP-06-assignment-1366.jpg)

### Còn mở

- **Phát hiện mới, chưa sửa (ngoài phạm vi Đợt 1):** khi backend không lấy được kết nối DB trong `JwtAuthFilter`, client nhận `401` thay vì `5xx`. Frontend coi `401` là hết phiên nên xóa JWT và bản nháp quiz. SUP-01 đã bỏ nguyên nhân cạn pool, nhưng DB ngừng hoạt động vẫn gây lỗi này.
- Đợt 2 và Đợt 3: chưa chạy.

### Dọn dẹp

- Đã xóa container `learnclass-sup-pg`, dừng backend, proxy và hai preview của phép thử, xóa file tạm. `learnclass-postgres`, `postgres-spring-boot` và `backend/uploads/` (146 mục) giữ nguyên.
- **Next action:** Dừng chờ duyệt Đợt 1 trước khi mở Đợt 2.
