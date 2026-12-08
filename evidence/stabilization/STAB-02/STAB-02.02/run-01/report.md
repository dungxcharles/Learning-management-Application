# STAB-02.02 — Phiên 401, phân quyền 403 và dọn cache

Codex, 08/12/2026 09:23 UTC+07:00. STAB-02.02, run-01. Nhánh feat/stabilization-navigation, HEAD fbd3135 và diff local chưa commit.

[Báo cáo Word](report.docx). **STAB-02.02 / GATE-STAB-02-02 Đạt** sau khi kiểm đủ5/5trang Word và hoàn tất hồ sơ. Task STAB-02 hiện **2/4 GATE**. [Kết quả kiểm trang, cấu trúc và hash](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-02-02, TC-STAB-AUTH-04, Spec §9.2 và STAB §1: 401 phiên phải dọn session/cache riêng rồi về Login; 403 báo không quyền và giữ phiên; AUTH_INVALID ở Login tiếp tục giữ form. Chỉ sửa frontend dọn phiên, không đổi API, schema, quyền hoặc backend.

Phạm vi source: frontend/src/api/axios.js, frontend/src/services/authService.js, helper mới sessionStorage.js và test/authErrorHandling.test.js. Giữ sửa Login/package.json và toàn bộ diff của lượt trước. Nguồn trước: fixture-inspect.json; nguồn sau/build/ảnh: [manifest](source-manifest.json). Không đổi Spec/expected, backend, API/schema hoặc quyền.

## 2. Hiện trạng trước sửa

Đã xác minh lại dịch vụ ngày 08/12: frontend 15174/PID 21344, backend 18080/PID 40512, Docker PostgreSQL 5433, DB riêng learnclass_stab02_20261207 UTF-8. Browser Teacher A vào Classes được. Trước sửa, 401 đã về Login và xóa JWT/user nhưng bản nháp Quiz riêng còn lại. Browser thấy dummyPrivateDraftPresent=true sau 401; ba test cache tái hiện lỗi, tổng 6/9 đạt.

Ảnh trước: [trang riêng](before-private-page.jpg), [Login sau401](before-401-login.jpg), [cache còn lại](before-401-cache-remained.jpg), [403](before-403-page.jpg). [Log tái hiện6/9](auth-before-fix.txt) giữ ba lỗi cache, không phải kết quả chốt. DB có1User lúc khảo sát; sau tạo fixtureB/lớp thấy3User/1Class, không xóa/đổi các bản ghi ngoài fixture. Chỉ2account có prefix stab02 được dùng trong kiểm.

## 3. Các bước xử lý

1. Lưu ảnh/AX thực trước sửa. Dùng tài khoản thử Teacher A và tạo Teacher B/lớp thử riêng để nhận 403 thật; vô hiệu phiên A bằng Logout API thông thường.
2. Thêm clearSessionStorage: xóa JWT, user cache và các khóa learnclass:quiz-draft:, giữ các khóa không thuộc phiên. Dùng chung tại interceptor 401 và authService.logout, gồm nhánh logout lỗi.
3. Giữ ngoại lệ Login AUTH_INVALID và nhánh 403; bổ sung ba test cache, tăng kiểm bảo toàn cache của Login/403. Chạy auth, hồi quy frontend, build và kiểm lại browser.
4. Trang harness chỉ đọc trạng thái thật và gọi client thật qua UI, không hiển thị secret; sau kiểm đã lưu source tại browser-harness.html trong evidence và gỡ khỏi frontend/test.

Harness source được giữ tại [browser-harness.html](browser-harness.html), dùng localStorage thật và client thật qua UI; ảnh không dựng từ log. Trước/sau401 dùng cùng key dummy riêng s1/q0/a0, không tạo hoặc thay đáp án Quiz thật. Khóa codex:stab02:unrelated-preference là đối chứng do lượt này tạo, được giữ qua401/logout. Không đọc/ghi secret vào DOM/evidence.

## 4. Kết quả sau và đối chiếu

| Biến thể | Trước | Sau | Actual |
|---|---|---|---|
| AUTH-04/401, cache | [Ảnh](before-401-cache-remained.jpg), [AX](before-401-cache-remained.ax.txt) | [Ảnh](after-401-cache-cleared.jpg), [AX](after-401-cache-cleared.ax.txt) | Cùng973×827, cùng TeacherA/DB/key; draft true→false,JWT/user false,preference true. Mốc09:12:53→09:17:04 UTC+07:00. |
| AUTH-04/401, route | [Login](before-401-login.jpg) | [Login](after-401-login.jpg) | Về Login, không biến lỗi phiên thành lỗi credentials trên form. |
| AUTH-04/403 | [403](before-403-page.jpg) | [403](after-403-page.jpg), [phiên giữ](after-403-session-kept.jpg) | Access Forbidden tiếng Anh; vào lại Classes không cần login. |
| AUTH-04/403, cache | [AX trước](before-403-storage.ax.txt) | [AX sau đầy đủ](after-403-storage-full.ax.txt) | API403 FORBIDDEN,JWT/user/dummy draft true; cùng fixture; ảnh sau kiểm phụ [storage](after-403-storage-full.jpg). |
| Sign out hồi quy | [Cache còn khi403](after-403-storage-full.jpg) | [Cache sau logout](after-logout-cache-cleared.jpg), [AX](after-logout-cache-cleared.ax.txt) | Nút Sign out thật;JWT/user/dummy draft false,preference true. |

![Cache trước sửa](before-401-cache-remained.jpg)

![Cache sau sửa](after-401-cache-cleared.jpg)

Một lần capture AX chỉ trả diff được giữ riêng trong after-403-storage.ax.txt, không dùng làm bản đầy đủ; đã chụp lại full AX. Một thao tác sửa password dùng typeText nên nối chuỗi thay vì thay giá trị; giữ ảnh/log after-login-retry-input-appended.*, không tính bug sản phẩm; đổi sang fill và xác nhận [login hợp lệ](after-login-retry.jpg). Một locator timeout khi điều hướng; đã kiểm trạng thái Login thực tế sau đó. [Tổng hợp browser](browser-results.json) ghi rõ nguồn và giới hạn.

## 5. Bảng test

| Mã/phạm vi | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|
| AUTH-04 / 401 | Dọn JWT, user, cache riêng; về Login. | API phiên vô hiệu 401; Login hiện; JWT/user/dummy draft=false; preference=true. | Đạt |
| AUTH-04 / 403 | Báo không quyền, giữ phiên/cache. | 403 FORBIDDEN; Access Forbidden; JWT/user/draft=true; quay lại Classes được. | Đạt |
| Login hồi quy | Lỗi chung tiếng Anh; đăng nhập hợp lệ được. | Sai password giữ username/lỗi; valid login tới Classes. Thao tác nhập nối chuỗi lỗi được giữ riêng, không tính bug. | Đạt |
| Sign out hồi quy | Dọn cache sau logout. | Nút Sign out về Login; JWT/user/dummy draft=false, preference=true. | Đạt |
| Auth tự động | Các test hành vi không lỗi. | Trước sửa6/9,3 lỗi cache; sau sửa9/9,0fail/skipped. | 9/9 |
| Frontend hồi quy | Không lỗi ở tập test hiện có. | 64/64 đạt,0fail/skipped;9auth+4documents+6progress+45quiz. | 64/64 |
| Build FE | Build thành công. | Vite thành công; cảnh báo chunk>500kB không chặn build. | Đạt |
| Backend suite | Theo phạm vi thay đổi. | Không sửa backend; không chạy lại full suite. API thật kiểm độc lập. | Chưa chạy |

[Auth sau sửa](auth-after-fix.txt), [frontend64/64](frontend-regression.txt), [build](frontend-build.txt). [Vô hiệu phiên trước](fixture-invalidate-before.json), [sau](fixture-invalidate-after.json) dùng Logout API thật và users/me401, không ghi token/password. [Fixture403](fixture-prepare403.json) ghi owner và classid; API403 và browser cùng khớp. Full backend suite không chạy vì không sửa backend; không nhận kết quả lịch sử là kết quả lượt này.

## 6. Kết luận và tiếp tục

**GATE-STAB-02-02 Đạt; task STAB-02 hiện2/4 GATE.** Đã mở đúng DOCX trong repo bằng Word, xuất PDF qua UI rồi dùng rasterizer đóng gói/Poppler để xem trực tiếp5/5trang: chữ/bảng/ảnh/chân trang đọc được, không cắt/chồng/mất ảnh, hai trang cuối đã kiểm. Ba ảnh nhúng khớp hash ảnh gốc; file mở được, đủ6mục, bảng4cột, link bằng chứng hiện hữu và không thấy JWT trong text. [document-validation.json](document-validation.json) ghi kết quả từng trang, hash DOCX/PDF, nguồn/build và giới hạn. PDF/ảnh trang/manifest QA giữ nội bộ tại `C:/LMS-SE/.tools/stab02-step02/`, không sửa DOCX sau render.

CURRENT/results/nhật ký evidence đồng bộ và bàn giao Word/ảnh chính trong chat. STAB-02.03..04 và toàn task/AC chưa nghiệm thu. Không commit/push hoặc dọn DB/fixture. [Kiểm runtime cuối09:35:21](runtime-final.json) xác nhậnfrontend200,API401 khi chưa login,đúng PID,Docker healthy và DB3User/1Class/0Attempt. Hai server/DB thử được dùng lại đúng cấu hình, không mở trùng; tab Login và Word bản cuối được giữ cho người dùng. Việc tiếp theo theo kế hoạch: STAB-02.03, Register trùng username.
