# STAB-02.04 — Hồi quy xác thực

Codex, 08/12/2026 10:31 UTC+07:00. STAB-02.04, run-01; feat/stabilization-navigation, HEAD fbd3135 và diff local chưa commit.

[Word](report.docx), **4/4 trang đã kiểm bằng render nền**. **GATE-STAB-02-04 Đạt; STAB-02 hoàn tất 4/4 GATE; AC-STAB-01 và AC-STAB-02 Đạt.** [Kiểm trang/hash](document-validation.json), [log headless](headless-conversion.txt). Không mở Word hoặc điều khiển desktop của người dùng.

## 1. Mục tiêu và phạm vi

Hồi quy để chốt GATE-STAB-02-04, toàn task STAB-02 và AC-STAB-01/02 theo Spec STAB §1: AUTH-01..05, TC-FE-AUTH-01-01/03 và TC-AU-02-01/02. Kiểm login/logout/login, Profile cho Teacher và Student. Lượt này không sửa thêm mã ứng dụng; giữ các sửa Login, phiên/cache và Register của ba step trước.

Tập kiểm đã chọn trước khi chạy ở [environment-before.json](environment-before.json). Không đổi expected, dependency hoặc nguồn ứng dụng; dùng test hành vi Axios/cache/retry/logout đã bổ sung ở hai bước đầu, không viết thêm test chỉ lặp chuỗi implementation. [Manifest nguồn/build/ảnh](source-manifest.json) chứng minh source giữ nguyên và bundle trùng bản step03.

## 2. Hiện trạng trước kiểm

STAB-02.01..03 đã Đạt, task có 3/4 GATE. Xác minh lại frontend15174/backend18080 và DB UTF-8 learnclass_stab02_20261207 qua Docker5433; tái sử dụng dịch vụ. Tạo đúng một Student fixture qua API (User3→4) để tránh dùng Student có sẵn. Ảnh “trước” trong lượt này là trước kiểm/chuyển trạng thái, không phải tái hiện bug cũ chưa sửa.

Student fixture id4, username stab02_student_step04; credential chỉ giữ ở .tools ignored ngoài repo, không in vào bằng chứng. Student có sẵn và TeacherB/lớpB được bảo toàn. Probe chỉ đọc đầu lượt dùng nhầm tên quiz_attempts; đối chiếu schema sửa thành quiz_attempt trước snapshot chính thức, không gọi lỗi lệnh chẩn đoán này là lỗi sản phẩm. Không restart, reset hoặc đổi DB/server.

## 3. Các bước thực hiện

1. Đọc plan/Spec/test và diff; chọn tập hồi quy, nhận diện môi trường và fixture. Lưu source hash, trạng thái đầu và ảnh trước kiểm.

2. Trên browser trong chat, chạy hai lỗi Login rồi thử lại; kiểm cả hai vai trò, Profile/F5 và đăng xuất/đăng nhập lại; kiểm Register thường/hoa-thường, trống và mismatch.

3. Dùng API thật và harness tạm nhập API client hiện hành để đối chứng401/403, dọn cache và Sign out. Chạy auth, toàn bộ test frontend, build; kiểm DB/account ngoài fixture. Gỡ harness khỏi frontend.

4. Tạo báo cáo và Word, render đúng DOCX bằng LibreOffice headless trong container tạm không mạng; xem từng trang. Không mở Word hoặc điều khiển desktop người dùng.

Lệnh thực tế: trong frontend chạy `npm run test:auth`, `node --test test/*.test.js`, `npm run build` bằng Node24.22.3 đã nhận diện. API dùng proxy15174 và backend thật; 12 kịch bản gồm24request, token chỉ được đọc trong bộ nhớ. Logout làm tăng tokenVersion đúng hợp đồng để vô hiệu JWT cũ; không đổi password/Profile. Harness nhập client API thật, dùng dummy key s1:q0:a0 để kiểm cache riêng; đã gỡ frontend/stab04-session-check.html, giữ [source harness](browser-harness.html) làm bằng chứng.

## 4. Đối chiếu trước–sau

| Đối chiếu | Trước | Sau | Actual |
|---|---|---|---|
|401/session cache|[Ảnh](before-401-cache.jpg),[AX](before-401-cache.ax.txt)|[Login](auth04-401-login.jpg),[cache](after-401-cache.jpg),[AX](after-401-cache.ax.txt)|JWT/user/dummy draft true→false; preference true→true. Cùng TeacherA,DB,browser và973×827.|
|Sign out/cache|[Ảnh](before-logout-cache.jpg),[AX](before-logout-cache.ax.txt)|[Login](logout-login.jpg),[cache](after-logout-cache.jpg),[AX](after-logout-cache.ax.txt)|Sign out UI thật dọn phiên/cache; không mất preference. Cặp973×827.|
|Login trước–sau hồi quy|[Trước](before-login-regression.jpg)|[Sau](after-login-regression.jpg)|Trước/sau vòng kiểm đều Login logged out; không sửa mã UI mới.|
|Teacher Profile/F5|[Trước](teacher-profile-before-reload.jpg)|[Sau](teacher-profile-after-reload.jpg)|Giữ username/display name/Teacher/form hiện hành; chỉ xem, không submit.|

![Trước kiểm401](before-401-cache.jpg)

![Sau kiểm401](after-401-cache.jpg)

Ảnh nguyên gốc, không chỉnh nội dung. Screenshot khác trang có kích thước tự nhiên988×840 hoặc973×827; cặp đối chiếu chính cùng973×827. Harness là công cụ kết quả thực, không giả ảnh giao diện sản phẩm. Username/password bị che trong DOM/AX, nên không dùng placeholder để chứng nhận nội dung/độ dài mật khẩu. Ảnh form thật che password, giữ trường hợp lệ; source không đổi.

## 5. Kết quả kiểm

| Kiểm | Mong đợi | Actual | Kết quả |
|---|---|---|---|
| AUTH-01/02 | 401 chung, không mất form. | Cùng Invalid username or password.; giữ username, hết loading, thử lại được. | Đạt |
| AUTH-03 và hai vai trò | Credentials đúng vào Classes. | Teacher/Student username viết hoa vào đúng Classes; role/JWT đúng. | Đạt |
| AUTH-04 | 401 dọn phiên;403 giữ phiên. | 401 về Login, xóa JWT/user/draft;403 tiếng Anh, giữ cache và dùng lại Classes. | Đạt |
| AUTH-05 | Lỗi tiếng Anh đúng trường. | Duplicate thường/hoa-thường đúng Username; trống/mismatch đúng; giữ form. | 4/4 |
| Profile và Sign out | Vai trò/phiên và cache đúng. | Hai role có Profile, logout/login lại; Teacher F5 giữ Profile; Sign out dọn cache. | Đạt |
| API thật | Hợp đồng/quyền/DB đúng. | 12 kịch bản,24 request qua proxy; JWT cũ401 sau logout, phiên mới200. | 12/12 |
| Test frontend | Không fail/skipped. | Auth9/9 nằm trong toàn frontend64/64; test Axios/cache/retry/logout hiện có. | 64/64 |
| Build và dữ liệu | Build được, không thêm user trùng. | Build Đạt; User4→4 sau setup;1Class/0Attempt; account ngoài fixture không đổi. | Đạt |

Browser **14/14 biến thể** trong [actual](browser-results.json):

|Biến thể|Actual|Ảnh và AX gốc|
|---|---|---|
|AUTH-01|Sai mật khẩu: lỗi chung, giữ username và nút dùng lại được.|[auth01-wrong-password](auth01-wrong-password.jpg) / [AX](auth01-wrong-password.ax.txt)|
|AUTH-02|Username không tồn tại: cùng lỗi chung, giữ form.|[auth02-unknown-username](auth02-unknown-username.jpg) / [AX](auth02-unknown-username.ax.txt)|
|AUTH-03 / Teacher|Sửa credentials hợp lệ, username viết hoa vào Classes, hết lỗi.|[auth03-teacher-classes](auth03-teacher-classes.jpg) / [AX](auth03-teacher-classes.ax.txt)|
|AUTH-04 / 401|Logout API làm token vô hiệu; API riêng tư về Login, dọn JWT/user/draft, giữ preference.|[before-401-cache](before-401-cache.jpg) / [AX](before-401-cache.ax.txt), [auth04-401-login](auth04-401-login.jpg) / [AX](auth04-401-login.ax.txt), [after-401-cache](after-401-cache.jpg) / [AX](after-401-cache.ax.txt)|
|AUTH-04 / 403|API lớp ngoài quyền403; UI Access Forbidden tiếng Anh; JWT/user/draft còn, về Classes được.|[auth04-403-cache-preserved](auth04-403-cache-preserved.jpg) / [AX](auth04-403-cache-preserved.ax.txt), [auth04-403-ui](auth04-403-ui.jpg) / [AX](auth04-403-ui.ax.txt), [auth04-classes-after-403](auth04-classes-after-403.jpg) / [AX](auth04-classes-after-403.ax.txt)|
|AUTH-05 / duplicate|400, Username is already taken. đúng trường, giữ form.|[auth05-duplicate](auth05-duplicate.jpg) / [AX](auth05-duplicate.ax.txt)|
|AUTH-05 / case|Username viết hoa bị chặn như tên thường, giữ form.|[auth05-case-variant](auth05-case-variant.jpg) / [AX](auth05-case-variant.ax.txt)|
|AUTH-05 / empty|Validation Username/Display Name/Password tiếng Anh.|[auth05-empty](auth05-empty.jpg) / [AX](auth05-empty.ax.txt)|
|AUTH-05 / mismatch|Passwords do not match. tại Confirm Password.|[auth05-mismatch](auth05-mismatch.jpg) / [AX](auth05-mismatch.ax.txt)|
|Profile / reload|Teacher Profile đúng, F5 giữ dữ liệu và form hiện hành.|[teacher-profile-before-reload](teacher-profile-before-reload.jpg) / [AX](teacher-profile-before-reload.ax.txt), [teacher-profile-after-reload](teacher-profile-after-reload.jpg) / [AX](teacher-profile-after-reload.ax.txt)|
|Teacher / relogin|Đăng xuất→Login→đăng nhập lại→Classes/Profile đúng.|[teacher-signout-login](teacher-signout-login.jpg) / [AX](teacher-signout-login.ax.txt), [teacher-final-relogin](teacher-final-relogin.jpg) / [AX](teacher-final-relogin.ax.txt), [teacher-final-profile](teacher-final-profile.jpg) / [AX](teacher-final-profile.ax.txt)|
|Student / uppercase|Username viết hoa vào Classes, Join Class và Profile đúng Student.|[student-classes](student-classes.jpg) / [AX](student-classes.ax.txt), [student-profile](student-profile.jpg) / [AX](student-profile.ax.txt)|
|Student / relogin|Đăng xuất rồi đăng nhập lại vào Classes đúng vai trò.|[student-relogin](student-relogin.jpg) / [AX](student-relogin.ax.txt)|
|Sign out / cache|Sign out UI dọn JWT/user/draft và về Login; preference giữ.|[before-logout-cache](before-logout-cache.jpg) / [AX](before-logout-cache.ax.txt), [logout-login](logout-login.jpg) / [AX](logout-login.ax.txt), [after-logout-cache](after-logout-cache.jpg) / [AX](after-logout-cache.ax.txt)|

[API12/12](api-regression.json), [auth9/9](auth-regression.txt), [frontend64/64](frontend-regression.txt), [build](frontend-build.txt), [runtime cuối](runtime-final.json). Auth9 là tập con của64, không cộng thành73. API kiểm JWT claims đúng role/id/username/tokenVersion và được backend chấp nhận ở /users/me,/classes; logout200→JWTcũ401→login mới200. DB sau setup User4→4, Class1/Attempt0 không đổi; fingerprint account ngoài fixture và identity/password TeacherA giữ nguyên. Browser logout sau API tiếp tục bump version của fixture theo hợp đồng; không gọi đây là dữ liệu bất biến.

Không sửa backend, không chạy lại full suite BE hoặc nhận299/299 lịch sử là mới. Không chạy UI đổi password/Profile vì ngoài tập hồi quy đã chọn; chỉ kiểm trang, role và F5. Shell/điều hướng thuộc STAB-07 chưa nghiệm thu. Cảnh báo build chunk>500kB là advisory, build vẫn exit0.

## 6. Kết luận và tiếp tục

**GATE-STAB-02-04 Đạt; task STAB-02 hoàn tất 4/4 GATE; AC-STAB-01 và AC-STAB-02 Đạt.** Tổng đợt 13/59 phép kiểm đã chốt (gồm tài liệu/setup, không phải tỷ lệ sản phẩm); 2/20 AC ứng dụng đã đạt. Word đã chuyển đổi từ đúng DOCX cuối bằng container LibreOffice headless đã pin, không mạng, báo cáo/font mount chỉ đọc; rasterize bằng renderer26.1205.12249 và Poppler đóng gói, xem đủ 4/4 trang ở100DPI. Sáu mục, bảng4cột và2ảnh gốc đầy đủ, không cắt/chồng/lỗi glyph; hash DOCX khớp bản render, không sửa sau kiểm. CURRENT/results/evidence/UI index đồng bộ; bàn giao trong chat có Word/report.md và ảnh chính. [API harness nguồn](api-regression-harness.py) và mọi log/ảnh giữ cùng thư mục. Giữ dịch vụ/DB4User/1Class/0Attempt và tab Login logged out; không commit/push. Tiếp theo là STAB-03.01: khảo sát trước sửa rồi sửa bố cục tên/nút tải, kiểm768/1105/1920 và keyboard theo plan; chưa bắt đầu trong lượt này.
