# STAB-02.03 — Register trùng username

Codex, 08/12/2026 09:56 UTC+07:00. STAB-02.03, run-01; nhánh feat/stabilization-navigation, HEAD fbd3135 và diff local chưa commit.

[Word](report.docx), 4/4 trang đã xem. **GATE-STAB-02-03 Đạt; task STAB-02 hiện 3/4 GATE.** Theo yêu cầu mới của người dùng, báo cáo được tạo và kiểm bằng công cụ chạy nền, không mở Word hoặc điều khiển desktop. [Kiểm trang/hash bản cuối](document-validation.json), [log chuyển đổi headless](headless-conversion.txt).

## 1. Mục tiêu và phạm vi

Sửa B02 theo AC-STAB-02, GATE-STAB-02-03 và TC-STAB-AUTH-05: Register username trùng, kể cả khác hoa/thường, phải báo tiếng Anh tại Username; giữ trường hợp lệ và không thêm tài khoản. Kiểm trường trống và password mismatch. Chỉ sửa ánh xạ lỗi tại RegisterPage, không đổi API, backend, validation, schema hoặc dependency.

Nguồn: docs/stabilization/spec.md§1, plan/test STAB-02. Phạm vi sửa chỉ frontend/src/pages/RegisterPage.jsx; giữ toàn bộ diff cũ ở auth/Login/sessionStorage/package.json và hồ sơ trước. [Manifest source/build/ảnh](source-manifest.json) đối chiếu bản đã kiểm.

## 2. Hiện trạng trước sửa

Backend trả đúng 400 VALIDATION_ERROR với fieldErrors.username là “Tên đăng nhập đã tồn tại”. Register hiện nguyên thông báo này, trong khi STRINGS.auth.errors.usernameTaken đã có “Username is already taken.”. Browser đã lấy ảnh trước sửa cho cả username thường/viết hoa, trường trống và mismatch. Môi trường dùng lại frontend 15174, backend 18080, Docker5433 và DB riêng learnclass_stab02_20261207 UTF-8; không restart/reset. DB có 3 User và đúng 1 username tương ứng, fingerprint account giữ nguyên.

[API trước](api-register-before.json):4/4 đúng hợp đồng, User3→3, case-insensitive username count1 và account fingerprint không đổi. [Browser actual và giới hạn](browser-results.json). Các ảnh trước được lấy trước khi sửa RegisterPage, không chụp hồi tố.

## 3. Các bước xử lý

1. Đọc bàn giao/Spec/test, xác minh lại HTTP và DB; gọi bốn biến thể Register âm tính, lưu response không có password/token. Chụp ảnh browser thật trước sửa.

2. Trong nhánh 400 hiện có của RegisterPage, chỉ ánh xạ lỗi VALIDATION_ERROR với đúng thông báo trùng username sang chuỗi tiếng Anh có sẵn. Các lỗi và trường khác giữ cách xử lý hiện hành.

3. Kiểm lại browser: username thường/viết hoa, trường trống và mismatch; kiểm lỗi gắn đúng Username, display name/role và ô mật khẩu che được giữ. Chạy test auth, build và kiểm lại API/DB.

4. Tạo Word bằng python-docx, render headless trong container tạm Gotenberg/LibreOffice; không mở Word hoặc điều khiển desktop. Container không có mạng, chỉ đọc thư mục báo cáo/font và ghi PDF vào thư mục QA riêng.

Không thêm dependency hoặc test chỉ so chuỗi để lặp lại implementation; kiểm thay đổi UI này bằng browser thật, API/DB, test auth hiện có và build. Không tạo tài khoản thành công trong step03.

## 4. Đối chiếu trước–sau

| Biến thể | Trước | Sau | Actual |
|---|---|---|---|
| Username thường | [Ảnh](before-duplicate.jpg), [AX](before-duplicate.ax.txt) | [Ảnh](after-duplicate.jpg), [AX](after-duplicate.ax.txt), [snapshot an toàn](after-duplicate.json) | Lỗi tiếng Việt→Username is already taken.; đúng Username; display name/Teacher/ô mật khẩu che còn, Register dùng lại được. |
| Username hoa/thường | [Ảnh](before-case-variant.jpg), [AX](before-case-variant.ax.txt) | [Ảnh](after-case-variant.jpg), [AX](after-case-variant.ax.txt), [snapshot](after-case-variant.json) | STAB02_TEACHER_A nhận cùng lỗi tiếng Anh; không đổi User. |
| Trường trống | [Ảnh](before-empty.jpg), [AX](before-empty.ax.txt) | [Ảnh](after-empty.jpg), [AX](after-empty.ax.txt) | Validation Username/Display Name/Password tiếng Anh vẫn đúng. |
| Password mismatch | [Ảnh](before-mismatch.jpg), [AX](before-mismatch.ax.txt) | [Ảnh](after-mismatch.jpg), [AX](after-mismatch.ax.txt) | Passwords do not match. đúng trường Confirm Password; giữ trường hợp lệ. |

![Trước sửa](before-duplicate.jpg)

![Sau sửa](after-duplicate.jpg)

Ảnh duplicate/case/mismatch cùng988×840; cặp empty cùng973×827. Cùng browser,fixture,role và điều kiện; không resize hoặc sửa nội dung ảnh. Giá trị Username/Password bị che trong scope DOM của công cụ: các số đo/equality từ snapshot cũ đọc placeholder, không phải dữ liệu bí mật thật. Giữ quan sát này ở after-duplicate-dom-redacted.json và các snapshot gốc; không dùng chúng để chứng nhận độ dài/nội dung mật khẩu. Nghiệm thu retention dựa ảnh thật, trường hiển thị an toàn, code không reset form và API/DB; mật khẩu luôn che.

## 5. Bảng kiểm và kết quả

| Kiểm | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|
| Username trùng | Lỗi tiếng Anh tại Username; giữ form. | Username is already taken.; display name/Teacher và ô mật khẩu che vẫn còn; Register dùng lại được. | Đạt |
| Khác hoa/thường | Cùng lỗi trùng; không thêm User. | STAB02_TEACHER_A bị chặn như tên thường; cùng thông báo tiếng Anh. | Đạt |
| Trường trống | Validation tiếng Anh còn đúng. | Username, Display Name, Password có lỗi đúng trường. | Đạt |
| Mismatch | Lỗi tại Confirm Password. | Passwords do not match.; giữ trường hợp lệ. | Đạt |
| API và DB | 400 theo hợp đồng; không đổi User. | 4/4 API đạt trước/sau; User 3→3, username chuẩn hóa có 1 bản ghi, fingerprint account không đổi. | 4/4 |
| Auth hồi quy | Test hiện có không lỗi. | 9/9 đạt, không fail/skipped. | 9/9 |
| Build FE | Build thành công. | Vite build đạt; cảnh báo chunk lớn đã ghi log. | Đạt |
| Phần chưa chạy | Giữ đúng phạm vi step. | Không sửa backend, không chạy full suite BE; toàn bộ hồi quy AUTH-01..05 còn ở step02.04. | Ghi rõ |

[API sau](api-register-after.json), [auth9/9](auth-regression.txt), [build](frontend-build.txt). Bốn request API ở mỗi lượt đều âm tính: duplicate thường, duplicate hoa/thường, trống, mismatch. DB User3→3, username chuẩn hóa1bản ghi, fingerprint account không đổi xuyên cả lượt trước–sau. Không chạy full backend suite vì không sửa backend;64/64 FE của step02 là lịch sử, lượt này chỉ chạy9auth và build theo phạm vi.

## 6. Kết luận và tiếp tục

**GATE-STAB-02-03 Đạt; STAB-02 đạt 3/4 GATE**, tổng đợt STAB 12/59 phép kiểm đã chốt (gồm tài liệu/setup, không phải tỷ lệ hoàn thành sản phẩm). Đã chuyển đổi đúng DOCX bằng LibreOffice headless trong container tạm Gotenberg, không mạng; rasterize bằng renderer 26.1205.12249 và Poppler đóng gói, xem đủ 4/4 trang ở 100 DPI. Sáu mục, bảng 4 cột và 2 ảnh gốc hiển thị đủ, không cắt/chồng/lỗi chữ; hash DOCX khớp bản đã render và không sửa sau kiểm. Chi tiết tại document-validation.json. CURRENT/results/evidence và UI index được đồng bộ; bàn giao trong chat kèm Word/report.md và ảnh chính. Còn STAB-02.04 (hồi quy AUTH-01..05, login/logout/login và Profile); toàn task/AC chưa nghiệm thu. Không commit/push hoặc thay dữ liệu/server; giữ form Register cho người dùng. Chưa bắt đầu step02.04.
