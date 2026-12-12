# Khởi chạy local phục vụ kiểm tra bug

## 2026-12-06 15:45–15:50 (UTC+07:00)

- **Nhánh / người thực hiện:** `main`, HEAD `d2b6856`, Codex, một worker. Giữ các thay đổi bàn giao chưa commit từ phiên rà soát GitLab.
- **Yêu cầu / phạm vi:** khởi động ứng dụng và cung cấp localhost cho người dùng kiểm tra; tham chiếu `SET-03.01`..`SET-03.05`, `TC-SET-03-01`, Spec §10.2 và §13.2–13.3. Không triển khai AS-08 hay thay đổi code ứng dụng. File bàn giao phiên này: CURRENT.md và evidence này; dependency/build/log là file local được gitignore.
- **Công cụ:** Maven 3.9.9 có sẵn tại `C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.5\plugins\maven\lib\maven3\bin\mvn.cmd`; Java 25.0.1 tại `C:\Program Files\Java\jdk-25\bin\java.exe`. Pom vẫn compile release 17. Không cài Maven/JDK mới.
- **Database:** bật Docker Desktop; `docker compose up -d postgres`. Database dev `learnclass` ban đầu có 0 bảng; áp dụng `backend/src/main/resources/schema.sql` với `psql -v ON_ERROR_STOP=1` thành công, có 11 bảng. Không xóa/reset dữ liệu hoặc volume. Không chuẩn bị DB test.
- **Sự cố và quyết định:** lần khởi động backend PID 31964 trả lỗi PostgreSQL `28P01`, password authentication failed; Windows port 5432 thuộc `postgres` PID 7788. Dừng tại SET-03.02/TC-SET-03-01 và hỏi người dùng theo AGENTS. Người dùng chọn dùng Docker ở port 5434, giữ nguyên PostgreSQL Windows. Kiểm port 5434 chưa dùng rồi đặt `$env:DB_PORT='5434'`, chạy lại `docker compose up -d postgres`; container được recreate, volume giữ nguyên, schema vẫn 11 bảng.
- **Build:** `npm.cmd ci --no-audit --no-fund` PASS, cài 91 packages theo lockfile; `npm.cmd run build` PASS, 176 modules (cảnh báo chunk >500 kB). Backend: chạy Maven ở `backend` với `-B -DskipTests package` → BUILD SUCCESS; test được chủ động bỏ qua vì mục tiêu khởi chạy, không phải nghiệm thu lại toàn chức năng.
- **Server đang giữ chạy:** frontend Node PID **20992**, `node node_modules/vite/bin/vite.js --host localhost --port 5173 --strictPort`, working directory `frontend`; backend Java PID **9160**, `java -jar target/learnclass-backend-0.1.0-SNAPSHOT.jar`, working directory `backend`, env `DB_HOST=127.0.0.1`, `DB_PORT=5434`. Backend log xác nhận Hikari kết nối, Hibernate validate schema và `Started LearnClassApplication` lúc 15:49:53. Container `learnclass-postgres` publish host 5434 → container 5432.
- **URL:** giao diện `http://localhost:5173/`, đăng ký `http://localhost:5173/register`, API `http://localhost:8080/api/v1`; Vite proxy `/api` → backend 8080. DB không có tài khoản demo (0 users trước khi giao); người dùng tự đăng ký Teacher và Student.
- **Kiểm thực tế bằng HTTP:** root frontend và `/login` → 200. `GET /api/v1/users/me` trực tiếp 8080 và qua 5173 đều → 401 JSON `UNAUTHORIZED` đúng hợp đồng khi chưa đăng nhập. `POST /api/v1/auth/login` qua proxy với tài khoản không tồn tại → 401 JSON `AUTH_INVALID`, xác nhận đường frontend → backend → database hoạt động. Không tạo tài khoản hay dữ liệu mẫu.
- **Kết quả / giới hạn:** phần cấu hình/build/startup/HTTP của TC-SET-03-01 PASS. Browser walkthrough và các phép kiểm chức năng **Chưa chạy**, dành cho người dùng kiểm tra bug như yêu cầu; không chốt lại toàn case SET-03 hay các case nghiệp vụ. Không chạy backend suite trong phiên này. `git diff --check` PASS trước bàn giao; không commit/push.
- **Log:** `logs/frontend-20261206.log`, `logs/frontend-20261206-error.log`, `logs/backend-20261206-5434.log`, `logs/backend-20261206-5434-error.log`. Log lần backend thất bại: `logs/backend-20261206.log`. Các log được gitignore.
- **Điều kiện tiếp tục / chạy lại:** giữ dịch vụ đang chạy cho người dùng test. Trước khởi động lại, kiểm PID/cổng thực tế để tránh chạy trùng. Trong PowerShell ở root, đặt `$env:DB_PORT='5434'` trước `docker compose up -d postgres`; trước chạy backend đặt thêm `$env:DB_HOST='127.0.0.1'`. Biến môi trường chỉ được đặt trong tiến trình khởi chạy phiên này, không sửa cấu hình mặc định của repo. Frontend dùng `npm.cmd run dev -- --host localhost --strictPort` ở `frontend`. Nếu cần dừng, xác minh PID/cmdline hiện tại rồi dừng đúng hai tiến trình của dự án; không dừng PostgreSQL Windows. Việc triển khai tiếp theo vẫn là AS-08.01 khi được giao.


<a id="manual-stab07-20261210"></a>
## 2026-12-10T06:17:25.169277+07:00 — Mở bản STAB-07 để người dùng test tay

- User yêu cầu mởserver/gửilocalhost trước bước mới. Branchfeat/stab07-complete/HEAD523d42f;khôngsửamãứngdụng/Spec/test hoặctriểnkhai08,khôngcommit/push.
- Trước: khôngbackend/frontendchạy,DockerEnginetắt,WindowsPostgreSQL5432/PID7664giữnguyên. C:/LMS-SE/.tools/stab07vàDB15436tronghandoffnguồnkhôngcótrênmáynày. BậtDockerDesktopbằngCLI,containerlearnclass-postgrescóvolume5434giữnguyên;khôngdùng5432củaWindows.
- TạoDBUTF8copyriênglearnclass_manual_stab07_20261210từDBfixturelearnclass_stab06_legacy_20261209_r2,copy4filevàothưmụcmanualignored. Khôngthaydata/schemaDBgốc;khôngchạymigration/autoDDL. JAR D54C4FCB…881cóJavađồngnhấtsourceHEAD(backendJava khôngđổitừ8dd),sqlinitnever/Hibernatevalidate;frontendViteđọcmãmới07.
- Giữchạybackend18090/PID15084vàfrontend15190/PID18256,chỉnghe127.0.0.1. Khởiđầuđãđiềuchỉnhhostbindingvàrestartchính2processvừa tạo trước bàn giao,khôngđụngprocessngườidùng. URL http://localhost:15190/.
- Kiểm mới:frontend200,unauthbackend401;loginTeacherTA/StudentS1vàclasslistquaAPIproxyđều200,Teacher2lớp/Student1lớp. BrowsertrongchatđãloginTeacher,thấy4navNotifications/Classes/Quizzes/Assignmentsvà2lớp;giữtabClassesđểusertest. Logs/setup/runtime/ready/ảnhAX tronglogs/manual-stab07-20261210/ignored. Tệptàikhoảnthửchỉởlocalignored,khôngđưamậtkhẩu/JWTvàobáocáo.
- Chưachạyfullsuite/buildmới/hồiquySTAB;đây làstartuprequest,khôngnghiệmthuGATEmới. Các trangglobal/Notificationscònlàtrangchờđúngphạmvi07;08chưa triểnkhai. UsercóthểtestProfile/navigation/lớpvànghiệpvụhiệnhành;giữmọifile/recordhọtạothêm,khôngresetDBcopy.
- Bàn giao:CURRENTđãcậpnhậtruntimehiệnhành/điềukiệnchờ;giữserver/DB/tabchouser,khôngmởdesktop/FullAccess. Nextaction:chờtesttayvàchỉdẫntiếp,khôngtựlàm08.

## 2026-12-10T10:26:43.381202+07:00 — Mở lại localhost5173 trên codex/stab08-global

- Phạm vi: khởi chạy theo yêu cầu, không triển khai hoặc nghiệm thu STAB-08.04. Nhánh codex/stab08-global, HEAD348f35d.
- Hiện trạng: frontend5173 đã có PID30972/đúng Vite của repo vàHTTP200, nhưng proxy API500 do backend tắt. DockerDesktop ban đầu tắt, đã bật bằng CLI; dùng lại learnclass-postgres đanghealthy trên5433. Không khởi động thêm frontend.
- Đã bật backend8080/PID28056 bằng Java21, JAR của bản sao build đã kiểm;123 file backend/src/main vàPOM khớp repo. Database learnclass_stab02_20261207, file storage logs/stab-02-20261207/uploads giữ nguyên. Hibernate chỉvalidate, SQL init never, không seed/reset/migrate hay đổi dữ liệu.
- Kiểm thực tế cuối: GET / và /login qua5173 trả200; GET /api/v1/users/me qua8080 vàproxy5173 trả401 đúng khi khôngJWT. Số hàng User/Class/Document/Assignment/Submission trước/sau không đổi; 25 file được tham chiếu đã xác minh tồn tại trước chạy. Backend khởi động chậm hơn35giây; giữ đúng PID và chờ, không chạy bản thứ hai.
- Log/metadata runtime local giữ ở logs/localhost-5173-20261210/ (ignored; không đưa secret vào hồ sơ). Giữ app chạy cho người dùng. Không kiểm UI bằng browser hoặc chạy lại toàn bộ test trong lượt vận hành này; không chốt08.04, không commit/push.

## STAB-09 hoàn tất — 2026-12-12T11:33:42.331823+07:00

Bước09.04 Đạt73/73browser,36/36API/DB/file/source,9/9Publish targeted và88/88frontend/build;12viewlayout/24assertion nằm trong73. Word11/11trang đã kiểm/gửi,đủ5Word cho09.01..04 gồm02bổsungproduction. Hồ sơ `evidence/stabilization/STAB-09/README.md`;09đạt4/4,AC-STAB-11 Đạt,toànđợt41/59GATE và13/20AC.

Source03/04 giữ;currentbranchcodex/stab08-global/HEAD348f35d cùngdiff08/09. FixtureQA có1AttemptQuiz6 mới doStart/Submit chủđộng,2Submission giữNULL/8;titleDoc6đãkhôi phục,8file vàDatabase4/Doc5củauser giữ. Ghi nhận riêngprobeAX-spacing,giữraw;không đổiexpected sảnphẩm. QA logout,tabQA đóng,viewportreset,proxynormal;giữruntimeQA08/09 vàdữliệu. Testtay tại http://localhost:15196/;chưa10/commit/push vàkhông ghiuserđãduyệt tay.
