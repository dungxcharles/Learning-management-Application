# LearnClass — Trạng thái hiện tại

- **Cập nhật:** 2026-12-06 16:40 (UTC+07:00)
- **Nhánh làm việc:** `review/as08-lp01-fullstack-audit` (tách từ `8a7d19f` khi Git sạch; `main` vẫn ở `d2b6856`)
- **Trạng thái:** Sprint 1 + Sprint 2 HOÀN TẤT. Sprint 3: `AS-07`–`AS-10`, `QZ-11` và **LP-01 PASS**. Lượt rà AS-08 đến LP-01 đã sửa 3 lỗi; full backend mới nhất **299/299 PASS**, FE **55/55 PASS**, build/package và browser hồi quy PASS. Local5173 đã nạp bản sửa, login/API PASS; dữ liệu cũ giữ nguyên. [Chốt lượt rà](evidence/sprint-3.md#rà-as-08-đến-lp-01--backend-database-và-frontend-2026-12-06-1640-utc0700).

## Ngữ cảnh cần đọc

- [Roadmap và danh mục sprint](PLAN.md)
- [Danh mục kiểm thử theo case](docs/tests/README.md)
- [Cách giao việc cho AI](plans/ai-workflow.md)
- [Tổng kết Sprint 1](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22) · [Tổng kết Sprint 2](evidence/sprint-2.md#sprint-2--tổng-kết-chuyển-từ-currentmd-2026-12-02)

## Sprint 1 — HOÀN TẤT

19/19 case (SET-01..03, UI-01, STO-01, AU-01..06, CL-01..05, DOC-01..05) — backend + frontend nối API thật, browser acceptance đạt. Chi tiết: [evidence/sprint-1.md — Tổng kết](evidence/sprint-1.md#sprint-1--tổng-kết-chuyển-từ-currentmd-2026-11-22).

## Sprint 2 — HOÀN TẤT (2026-12-02)

- **Quiz (`QZ-01`..`QZ-10`)** + 2 điều chỉnh UX hậu baseline — FINAL SIGN-OFF PASS.
- **Assignment (`AS-01`..`AS-06`)** — nộp/thay file đúng hạn, trạng thái Processing/Missing, danh sách và tải bài nộp của Teacher.
- **`CL-06`** — lọc bài theo thời điểm tham gia lớp: tiêu chí dùng chung `EligibilityPolicy` (`joined_at <= deadline`) cho cả Quiz và Assignment; Student vào muộn không bị tính thiếu bài đã đóng trước lúc vào, tài liệu vẫn tải được theo quyền.
- **Chỉ số:** backend **258/258 PASS** (verify độc lập trên `main` sau merge) · FE `test:documents` 4/4, `test:quiz` 43/43, `build` PASS · nghiệm thu trình duyệt và demo chốt sprint do người phụ trách xác nhận PASS.
- Chi tiết từng case, môi trường chạy test và bàn giao kỹ thuật cho Sprint 3: [evidence/sprint-2.md — Tổng kết Sprint 2](evidence/sprint-2.md#sprint-2--tổng-kết-chuyển-từ-currentmd-2026-12-02).

## Sprint 3 — Mục tiêu & việc tiếp theo

**Đầu ra sprint** (theo `plans/sprint-3/README.md`): chấm/sửa điểm Assignment, khóa sửa và xóa Assignment, thống kê tiến độ, sửa/gia hạn Quiz đã khóa, nghiệm thu tổng thể và bàn giao cuối.

**Đã hoàn thành:** `AS-07` (chấm bài lần đầu), `AS-08` (sửa điểm/nhận xét), `AS-09` (sửa Assignment theo trạng thái) và `AS-10` (xóa Assignment chưa có bài nộp) — PASS. [Evidence AS-08](evidence/sprint-3.md#as-08--sửa-điểm-và-nhận-xét-2026-12-05-1410-utc0700) · [Chốt AS-09](evidence/sprint-3.md#as-09--chốt-nghiệm-thu-2026-12-05-1720-utc0700) · [Chốt AS-10](evidence/sprint-3.md#as-10--chốt-nghiệm-thu-2026-12-05-2012-utc0700).

**Gate AS-08 khi chốt ban đầu:** Backend `mvn clean test` **259/259 PASS**; targeted integration **6/6 PASS** sau sửa fixture test; FE `test:progress` **2/2**, `test:documents` **4/4**, `test:quiz` **43/43**, build và `git diff --check` **PASS**. Browser `TC-FE-AS-02-01/02/03`, `TC-AS-08-01/02`, `AC-AS-08`/`NFR-08` **PASS** với đối chiếu Student/Tiến độ tại điểm `0` và `8`. [Log](evidence/test-logs/sprint-3-as-08/) ghi cả lần integration lỗi fixture ban đầu và lần chạy lại đạt. Ba fixture đã dọn, `learnclass_test` sạch (users/classes/assignment/submission = 0/0/0/0); server thử 18080/15174 đã dừng.

**Git AS-08:** các thay đổi đã được commit trên nhánh `feat/sprint3-as08-update-grade`: backend `com.learnclass.assignment` và integration test; frontend bảng chấm, Tab Tiến độ, adapter/service/test tiến độ, cấu hình proxy thử; `docs/api.md`, `docs/ui-index.md`, evidence/log và `CURRENT.md`. `main` giữ nguyên tại `d2b6856`.

**AS-09.01–.04 PASS:** đã đối chiếu bảng quyền sửa với Spec/TC; backend khóa Assignment trước khi xét Submission/Graded, khóa Instructions/file khi có bài nộp và khóa Deadline khi có điểm (kể cả `0`). Hỗ trợ thay/bỏ file an toàn giao dịch; người giao việc đã xác nhận cho gia hạn bài hết hạn nhưng chưa chấm để mở lại nộp và tính lại diện phải làm. Rà cuối đã sửa Instructions rỗng sau Submission trả đúng 409.

**Gate AS-09 khi chốt `7524e90`:** `mvn clean test` **263/263 PASS**, 0 failures/errors/skipped (17:18:25); trong đó integration sửa Assignment **15/15**, hồi quy sửa điểm AS-08 **6/6**. FE `test:progress` **2/2**, `test:documents` **4/4**, `test:quiz` **43/43**, `build` và `git diff --check` **PASS**. [Lệnh, kết quả và lịch sử lỗi môi trường](evidence/sprint-3.md#as-09--chốt-nghiệm-thu-2026-12-05-1720-utc0700) · [log cuối backend](evidence/test-logs/sprint-3-as-09/backend-full-final.txt).

**AS-09.05 PASS:** form Teacher phản ánh trường khóa/lý do, hỗ trợ bỏ file đề và tải lại sau 409. Browser `TC-FE-AS-01-02`, phần Deadline của `TC-FE-AS-01-03`, sửa/bỏ file ở 0 Submission và tải lại sau 409 **PASS**. Thay file qua browser bị công cụ gián đoạn trước khi chọn file; thao tác thay/rollback đã kiểm bằng integration. Phần xóa Assignment đã kiểm ở AS-10 bên dưới. [Chi tiết UI](evidence/ui.md#as-09--browser-sửa-assignment-theo-trạng-thái-2026-12-05-1707-utc0700). Fixture/file đã dọn, server thử 18080/15174 và DB test đã dừng; DB cuối phiên users/classes/assignment/submission = **0/0/0/0**.

**Lưu ý ngoài gate:** checker cấu trúc context báo ba link `Skills/...` trong `AGENTS.md:22` không có file đích từ trước; [log](evidence/test-logs/sprint-3-as-08/context-check.txt). Quy tắc chung này đang chờ nhóm duyệt.

**Rà sâu AS-08/AS-09 — PASS sau sửa:** xác nhận và sửa hai lỗi: tham số `deadline`/`removeAttachment` sai định dạng trả 500 (nay 400 `VALIDATION_ERROR` + fieldErrors), và giờ nộp Tiến độ theo múi giờ máy (nay GMT+7 cố định). Ba test cạnh tranh HTTP nộp/sửa/chấm/gia hạn, rollback bỏ file và test tham số **PASS**. Targeted backend **28/28**, full `mvn clean test` **268/268** (0 failures/errors/skipped, 17:37:01), FE progress **3/3**, documents **4/4**, quiz **43/43**, build và diff check **PASS**. Không phát hiện thêm lỗi trong phạm vi đã rà; không chạy lại browser ở lượt này. [Chi tiết và lệnh/log trước-sau](evidence/sprint-3.md#rà-sâu-as-08-và-as-09--sửa-hai-lỗi-bổ-sung-2026-12-05-1737-utc0700). DB test sạch **0/0/0/0**, PostgreSQL thử đã dừng.

**AS-10.01–.04 PASS:** API xóa thật chỉ cho chủ lớp khi 0 Submission, chặn cả bài chưa chấm/điểm `0`; cùng khóa với nộp bài, xóa không tạo bài/file mồ côi. File đề chỉ dọn sau commit, rollback giữ file cũ. Gate theo step **2/2 → 4/4 → 6/6 PASS**, full backend **274/274** (0 failures/errors/skipped), FE progress **3/3**, documents **4/4**, quiz **43/43**, build và diff check PASS. Test Quiz đầu lỗi vì chờ cứng 80 ms, đã sửa test bằng scheduler inject sẵn rồi chạy lại đạt. Browser xác nhận/hủy, xóa Draft/Published, chặn bài đã nộp/điểm 0 và modal cũ sau Student nộp **PASS**. [Lệnh/log và nghiệm thu](evidence/sprint-3.md#as-10--chốt-nghiệm-thu-2026-12-05-2012-utc0700) · [UI](evidence/ui.md#as-10--xác-nhận-xóa-và-tải-lại-sau-409-2026-12-05-2012-utc0700). Tab/fixture/file/server thử đã dọn, DB sạch **0/0/0/0**, PostgreSQL thử đã dừng; file trạng thái chứa token test đã xóa.

**QZ-11.01–.06 PASS:** sửa toàn bộ/xóa khi 0 Attempt kể cả sau hạn; có Attempt khóa cấu trúc/xóa nhưng sửa Title/Description và gia hạn khi còn mở. Cùng khóa với Start; gia hạn khóa Attempt đang mở, cập nhật EET tới min(hạn mới, Start+Limit), giữ nguyên SUBMITTED. UI khóa có lý do, GMT+7 giữ chính xác hạn không đổi, DELETE thật và tải lại sau 409. Student vào muộn thấy bản mở lại hợp lệ; kết quả/chi tiết dùng hạn hiện hành. Targeted theo step **4/4 → 13/13 → 13/13 → 23/23 PASS**; full cuối `mvn clean test` **285/285 PASS**, 0 failures/errors/skipped (00:40:11). FE progress **3/3**, documents **4/4**, quiz **45/45**, build và browser teacher/student PASS. Lượt full đầu lỗi 14 test do fixture Result cũ; đã thêm teardown, kiểm riêng **4/4 PASS**, DB sạch rồi full lại đạt. [Chốt case và toàn bộ lệnh/log](evidence/sprint-3.md#qz-11--chốt-nghiệm-thu-2026-12-06-0041-utc0700) · [UI](evidence/ui.md#qz-11--editor-xóa-và-student-sau-gia-hạn-2026-12-06-0031-utc0700).

**Môi trường cuối QZ-11:** đã dọn tab, fixture, backend 18111/Vite 15175 và token state. DB riêng `learnclass_qz11_20261206` sạch 7 bảng rồi đã xóa; `learnclass_test` vẫn **3 User/1 Quiz/0 Attempt**, PostgreSQL có sẵn PID 36812/port 5433 giữ chạy. Phiên sau cần DB test riêng trước chạy test; không dùng/xóa dữ liệu có sẵn. [Log dọn và đối chiếu](evidence/test-logs/sprint-3-qz-11/db-final-cleanup.txt).

**Rà sâu AS-07/08/09/10 và QZ-11 — PASS sau sửa:** tái hiện lỗi 409 giả ở cả Assignment/Quiz khi gửi lại Deadline API có phần nano giây sau first Submission/Attempt; PostgreSQL làm tròn micro giây khiến hạn không đổi bị coi là rút ngắn. Đã chuẩn hóa Deadline tại create/update trước so sánh/lưu, cập nhật API. Hai test tái hiện FAIL trước → PASS sau; thêm tổng **7 integration** về round-trip Deadline, create/persist, rollback grade sau flush, gia hạn chờ khóa tới quá hạn và HTTP trọn luồng TC-AS-07-03 (pending → stale → tải lại/chấm đúng file). Targeted **54/54** và TC-AS-07-03 **1/1 PASS**; full bản cuối `mvn clean test` **292/292 PASS**, 0 failures/errors/skipped, kết thúc **01:15:54**. FE progress **3/3**, documents **4/4**, quiz **45/45**, build/diff check PASS; không sửa FE hay chạy lại browser. Không còn phát hiện chưa xử lý trong phạm vi đã rà/kiểm. [Kết luận, phạm vi và log trước/sau](evidence/sprint-3.md#rà-sprint-3--chốt-sau-sửa-2026-12-06-0116-utc0700).

**Môi trường cuối lượt rà:** 10 bảng audit đều 0, 8 file fixture còn lại đã xác minh UUID trong log full hiện tại rồi dọn đúng từng file, còn 0. DB riêng `learnclass_s3audit_20261206` đã xóa; `learnclass_test` vẫn **3 User/1 Quiz/0 Attempt**, PostgreSQL PID36812/port5433 giữ chạy. Tạo DB test mới bằng `-T template0 -E UTF8 --locale=C` để tránh kế thừa WIN1252. [Log dọn cuối](evidence/test-logs/sprint-3-completed-review/cleanup-final.txt).

**LP-01.01–.04 PASS:** Teacher chủ lớp đọc Quiz Published theo đúng lớp, roster thành viên hiện tại với Joined At ≤ Deadline hiện hành, dùng trạng thái và tự thu của Quiz. Browser Chrome xác nhận trước hạn/chờ tự thu/Submitted, điểm0 khác thiếu điểm, selector Draft bị ẩn, đổi Quiz, Assignment hiện hành, empty/error/Retry. Full `mvn clean test` **297/297 PASS**, 0 failures/errors/skipped lúc15:35:02; FE progress6/documents4/quiz45 và build PASS, package cuối PASS. Fixture/tab/server riêng/token state đã dọn, 10 bảng DB riêng đều0 rồi drop, 8 file test đã xác minh trong log rồi dọn từng file. DB có sẵn vẫn3 User/1 Quiz/0 Attempt. [Evidence](evidence/sprint-3.md#lp-01--chốt-nghiệm-thu-2026-12-06-1540-utc0700).

**Rà AS-08 đến LP-01 — PASS sau sửa (16:40):** phát hiện/sửa JSON timeLimit thập phân bị Jackson cắt phần lẻ (2 HTTP regression FAIL trước → PASS sau), bảng chấm Loading mãi với mạng>5s, và phản hồi mở Assignment cũ ghi đè form mới. Browser cùng độ trễ6s xác nhận cả hai sửa FE, grade0→8→0/feedback đồng nhất Student/Progress, giữ form B/Create, lưu Title bài đã chấm và reload/khóa đúng sau409 khi Student vừa nộp. Full `mvn clean test` **299/299**, 0 failures/errors/skipped (16:22:02); FE progress6/documents4/quiz45/build, package và diff check PASS. Kiểm schema/constraint/index và7 phép kiểm dữ liệu trên hai DB có sẵn đều0 vi phạm. Hai DB audit đều11 bảng0 rồi drop, dọn file/token/tab/server thử; native3 User/1 Quiz và Docker5 User/1 Assignment/1 Submission giữ nguyên. Browser lượt này tập trung lỗi mới/hồi quy liên quan, không chạy lại toàn bộ browser AS-10/QZ-11/LP-01. [Lệnh/kết quả/giới hạn](evidence/sprint-3.md#rà-as-08-đến-lp-01--backend-database-và-frontend-2026-12-06-1640-utc0700) · [logs](evidence/test-logs/as08-lp01-fullstack-audit/).

**Lộ trình còn lại:** `LP-02`..`LP-04` (thống kê tiến độ) → `QA-01`/`QA-02` (nghiệm thu tổng thể) → `REL-01` (bàn giao cuối).

**Lưu ý bàn giao từ Sprint 2** (chi tiết trong evidence tổng kết): LP dùng `EligibilityPolicy` với Deadline hiện hành và loại Student vào muộn khỏi mẫu số "Cần hoàn thành"; `LP-01` gọi `QuizAutoSubmitService` trên đường đọc Teacher; `QZ-11` cho phép sửa Quiz 0 attempt kể cả sau hạn.

## Chạy thử local — đã khôi phục sau gián đoạn

- Mở `http://localhost:5173`; backend port8080 PID15532 (launcher39404), frontend PID43520. Đã nạp LP-01 và ba sửa của lượt audit, kiểm Teacher đăng nhập/danh sách lớp qua proxy5173 đều200; JSON fractional trả400 BAD_REQUEST, không ghi dữ liệu. Backend dùng DB Docker **`jdbc:postgresql://[::1]:5433/learnclass`**. IPv4 `127.0.0.1:5433` là cụm PostgreSQL test riêng, không có DB `learnclass`; dùng nhầm điểm này gây 500 ở đăng ký/đăng nhập. Giữ cả hai cụm và dữ liệu hiện có.
- Khởi động backend local trên máy này bằng [script đã xác minh](C:/LMS-SE/.tools/start-learnclass-docker-ipv6.ps1) sau khi kiểm tra chưa có backend chạy; script chọn rõ DB Docker IPv6. Runtime state ở `C:\LMS-SE\.tools\learnclass-runtime.json`, log hiện tại ở `backend/logs/local-run-as08-lp01-audit.out.log`. Docker trước/sau restart đều5 User/1 lớp/0 Quiz/0 Attempt/1 Assignment/1 Submission. Test integration dùng DB riêng/`TEST_DB_NAME` và host IPv4. [Kiểm runtime cuối](evidence/test-logs/as08-lp01-fullstack-audit/local-runtime.txt).
- Đã tạo tài khoản Student `lc_trial_mxaqxfq4`; kiểm lại Register → Login → Profile → Reload → Logout → Login đều PASS; DB có đúng 1 tài khoản này và tài khoản cũ vẫn còn. Không ghi mật khẩu/token vào repo. [Bằng chứng và lệnh đối chiếu](evidence/test-logs/local-auth-recovery-2026-12-06/checks.txt) · [UI](evidence/ui.md#khôi-phục-đăng-kýđăng-nhập-local-2026-12-06-0928-utc0700).

- Browser trong chat **đã khôi phục sau mở lại ứng dụng**. Đã đọc được tab5173/login, bấm Sign up thấy form Register rồi Back về Sign in và giữ tab cho người dùng. Dùng `cua.getTab({url:'http://localhost:5173/login'},{browser:'iab'})` khi tiếp tục từ trang này. Nguyên nhân nội bộ của lỗi unavailable trước đó chưa được xác định. [Log khôi phục](evidence/test-logs/browser-connection-recovery-2026-12-06.txt).

## Next action

Triển khai `LP-02.01` (tiến độ theo từng Assignment) trên nhánh mới từ nhánh review hiện tại; đọc đúng plan/Spec/TC và kiểm Git trước khi sửa. Tạo DB test UTF-8 riêng, giữ nguyên hai cụm DB và app5173 đang chạy.
