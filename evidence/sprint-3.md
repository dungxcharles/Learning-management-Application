# Sprint 3 — Evidence

## AS-07 — Chấm bài nộp hiện hành (2026-12-01 14:52 UTC+07:00)

- **Nhánh và phạm vi:** `feature/docs`, một worker; thực hiện lần lượt `AS-07.01`–`AS-07.06`, chấm lần đầu. Giữ các thay đổi AS-01–06 của nhóm. Sửa điểm/nhận xét thuộc AS-08; CL-06 do người khác phụ trách sau AS-10.
- **Đầu ra:** File tải có mã phiên bản không tiết lộ đường dẫn; API chấm yêu cầu mã đã tải, quyền Teacher chủ lớp, bài đã nộp và giờ server qua Deadline. Đồng bộ với registry lượt nộp đúng hạn và khóa Assignment trong giao dịch; từ chối khi file đang xử lý, file thay hoặc đã chấm. Kiểm điểm/Feedback, lưu `score`, `feedback`, `gradedAt`; Student đọc kết quả của chính mình. Form Teacher khóa theo điều kiện, báo lý do và tải lại sau 409.
- **File:** `backend/src/main/java/com/learnclass/assignment/{AssignmentController,AssignmentDownload,AssignmentResponse,AssignmentService,GradeRequest,GradeResponse,Submission,SubmissionFileVersion,SubmissionGradeCoordinator,SubmissionGradePolicy,SubmissionGradingService,SubmissionProcessingRegistry,SubmissionService,TeacherSubmissionResponse}.java`; `backend/src/test/java/com/learnclass/assignment/{SubmissionGradePolicyTest,SubmissionIntegrationTest,SubmissionProcessingRegistryTest,TeacherSubmissionIntegrationTest}.java`; `frontend/src/components/class/{AssignmentSubmissionsView,AssignmentsTab}.jsx`, `frontend/src/services/assignmentService.js`, `frontend/src/constants/strings.js`, `docs/api.md`, `docs/ui-index.md`, `CURRENT.md`, evidence này và `evidence/ui.md`.
- **Kiểm theo step:** `AS-07.01` đối chiếu hợp đồng/Spec và diff check PASS; `AS-07.02/04` unit **2/2 PASS**; `AS-07.03` test thay B cùng tên A, đang xử lý và sau commit **PASS**; sau khi giới hạn khóa theo Assignment/Student, test cạnh tranh cùng bài và bài khác **3/3 PASS**; `AS-07.05/06` integration liên quan **6/6 PASS** và frontend build PASS.
- **TC-AS-07-01–04 / AC-AS-07: PASS integration và unit.** Lưu 0, 10, 7.12 trên các Submission riêng và Student đọc đúng; 7.125, ngoài khoảng và Feedback quá dài trả lỗi validation; đúng Deadline, chưa có Submission và sai quyền không ghi điểm; không token 401, Teacher ngoài lớp/Student 403. File B đúng hạn đang xử lý và màn hình A sau khi B commit đều trả 409, điểm giữ nguyên; tải lại B chấm thành công. Bài đã chấm bị từ chối sửa trong AS-07.
- **Kiểm toàn bộ:** `mvn test` trên `learnclass_test` và `target/test-uploads` **239/239 PASS hai lượt liên tiếp** sau thay đổi khóa; `npm run build` **PASS** (Vite cảnh báo chunk lớn hơn 500 kB); `git diff --check` **PASS** với cảnh báo LF/CRLF. Lượt full 238/238 trước thay đổi khóa chỉ là lịch sử, không tính thay hai lượt cuối.
- **Browser:** `TC-FE-AS-02-01/02` và `TC-FE-AS-03-04` **PASS**; phần chấm lần đầu của `TC-FE-VIS-03-03` **PASS**: đã quan sát khóa trước hạn, báo lỗi 10.5 và 7.555, file cũ 409 yêu cầu tải lại, lưu 8.5 và Feedback, Student thấy `Graded`, 8.50 và nhận xét. Thời điểm/Deadline fixture được điều chỉnh trong `learnclass_test` để dựng tình huống; có kiểm file thay được nhận trước Deadline. Chi tiết [UI](ui.md#as-07--nghiệm-thu-chấm-lần-đầu-2026-12-01-1452-utc0700).
- **Chưa thực hiện:** `TC-FE-AS-02-03` sửa điểm về 0 **Chưa chạy — chờ AS-08**; không tính phần sửa điểm vào AS-07. Dữ liệu và file thử AS-07 đã dọn, server thử 18080/15174 đã dừng; không khởi động lại server người dùng 8080/5173. Next action: nhóm review AS-07 trước khi giao AS-08.

## Rà AS-01 đến AS-07 — mốc AS-07.03 (2026-12-01 15:42 UTC+07:00)

- Nhánh `feature/docs`, một worker. Điều phối lượt nộp và chấm theo `AS-07.03`: test file B đến đúng hạn, chờ khóa qua Deadline và từ chối chấm file A **PASS** trong nhóm 7/7; unit registry sau đổi tên **3/3 PASS**. File liên quan: `SubmissionProcessingRegistry.java`, `SubmissionGradeCoordinator.java`, `SubmissionIntegrationTest.java`, `SubmissionProcessingRegistryTest.java`.
- Phiên rà đang dừng ở mục 2 (`AS-05.03`, `AS-06.02`) do test đồng thời **1 FAIL/8**; chưa chạy lại toàn bộ backend hai lượt hay build. Chi tiết và điều kiện tiếp tục: [Sprint 2](sprint-2.md#rà-assignment--dừng-tại-mục-2-2026-12-01-1542-utc0700). Giữ nguyên kết quả nghiệm thu AS-07 của phiên trước như lịch sử.

## Bàn giao AS-07 từ Sprint 2 — lịch sử

- Sau AS-05, bàn giao AS-07 dùng lại registry theo dõi lượt nộp đúng hạn và xem xét triển khai chia sẻ nếu chạy nhiều instance.
- Khi kết thúc AS-06, phần nhập/lưu điểm và Feedback của `TC-FE-VIS-03-03` **Chưa chạy — chờ AS-07/08**; Next action khi đó là nhóm review AS-06 trước khi giao AS-07. Kết quả chấm lần đầu được ghi ở mục AS-07 phía trên; phần sửa điểm chờ AS-08.

## Sắp xếp evidence và bàn giao (2026-12-01 16:43 UTC+07:00)

- Nhánh `feature/docs`, một worker. Tách nội dung AS-07 khỏi `evidence/sprint-2.md` sang evidence Sprint 3, giữ kết quả AS-01–06 và lịch sử nghiệm thu; cập nhật liên kết và Next action trong `CURRENT.md`.
- Kiểm tra tài liệu và `git diff --check`; không chạy test ứng dụng vì phiên này chỉ sắp xếp bàn giao. Next action của phần rà: chờ quyết định xử lý phép kiểm mục 2 đang lỗi, sau đó tiếp tục theo thứ tự đã giao.

## Rà AS-01 đến AS-07 — mục 2 đã xử lý xong (2026-12-01 23:34 UTC+07:00)

- Nhánh `feature/assignments` (commit `1cac2eb`), một worker. Mục 2 (`AS-05.03`, `AS-06.02`) đã **ĐẠT**: nguyên nhân đỏ là lỗi harness test (`@SpyBean` trên Spring Data JDK proxy → `callRealMethod()` ném `MockitoException: Cannot call abstract real method`), không phải bug ứng dụng; đã thay bằng query JPQL tương đương qua `EntityManager` và chờ upload commit xong trước teardown (hết FK/rác). Chi tiết: [Sprint 2](sprint-2.md#rà-assignment--mục-2-xử-lý-xong-test-xanh-2026-12-01-2334-utc0700).
- Kiểm toàn bộ: `mvn clean test` **242/242 PASS** và `mvn test` **242/242 PASS** (hai lượt liên tiếp, `BUILD SUCCESS`, `learnclass_test` sạch 0 dòng sau mỗi lượt); FE `test:documents` **4/4**, `test:quiz` **43/43**, `build` **PASS**. Cách chạy: JDK 17 (máy mặc định Java 25) hoặc thêm `-DargLine="-Dnet.bytebuddy.experimental=true"`.
- Mục 3–6: **Chưa chạy — chờ người giao việc gửi danh sách mục 3–6** (không được lưu trong repo). Browser acceptance "gửi lại sau lỗi tạm thời / tải phiên bản file mới": chưa chạy (cần server người dùng). Giữ nguyên kết quả nghiệm thu AS-07 của phiên trước như lịch sử.
