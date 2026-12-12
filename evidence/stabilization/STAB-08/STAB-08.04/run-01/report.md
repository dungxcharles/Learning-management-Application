# STAB-08.04 — Hồi quy tích hợp

Đạt 301/301 kiểm browser, 61/61 API và 29/29 đối chiếu dữ liệu; 76/76 frontend và build Đạt. Đã sửa lỗi tên lớp dài bị cắt trong thông báo lỗi bằng một dòng CSS được duyệt.

Codex; STAB-08.04/run-01; bắt đầu 2026-12-10T17:06:55.124858+07:00; kết thúc kiểm 2026-12-10T18:17:12.192345+07:00; UTC+07:00. Nhánh codex/stab08-global; HEAD 348f35d và diff CSS kèm hồ sơ. Không commit/push.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

STAB-08.04 kiểm tích hợp hai trang Quizzes và Assignments toàn cục: dữ liệu thật, bộ lọc lớp, sidebar, mở đúng bài và giữ nội dung sau F5. Đối chứng GATE-STAB-08-04, GLOBAL-01..05, NAV-01 phần trang global, CL-06, QZ-10 và NFR-STAB-03; chốt AC-STAB-08 và AC-AS-GLOBAL-01 khi đủ kiểm và bàn giao.

Điều kiện vào: STAB-06/07 và 08.01..03 đã Đạt. Kiểm lại 08.03/run-02 đạt 41 quan sát UI và 22 phép đo request, 16 unit/build; Word 16 trang đã được gửi trước khi mở bước 04. Bản báo cáo đó được giữ nguyên.

Môi trường QA mới riêng: frontend localhost:15192, backend 127.0.0.1:18092, proxy thử lỗi 19092 trong lúc kiểm, DB learnclass_stab08_recheck_20261210 trên Docker 15436. Giữ DB/file/phiên của người dùng và hai ghi chú vận hành local có sẵn. Không thêm API aggregate, sửa schema hoặc dependency.

Fixture: Teacher A/B, Teacher có 7 lớp, Student thành viên, Student không lớp và Student vào muộn; 8 user, 10 lớp, 5 Quiz và 8 Assignment. Student chính thuộc lớp 1/2; tên lớp 150 ký tự, tên bài 200 ký tự. Khóa đáp án dùng Quiz 1 còn hạn và Quiz 3 đã quá hạn, là hai bài khác nhau. Các thời điểm Deadline/joinedAt/serverTime được giữ trong fixture/API gốc.

## 2. Hiện trạng trước sửa

Trong lượt kiểm tích hợp, Teacher A mở Quizzes ở viewport 768 × 840, lớp B trả 503 có kiểm soát. Lớp B mang tên 150 ký tự B liên tiếp. Danh sách lớp A vẫn hiện nhưng tên lớp B trong thông báo lỗi tràn và bị cắt. Đây là lỗi ứng dụng thực tế, không phải lỗi phép đo.

Expected: đọc được trọn tên lớp lỗi trong khung. Actual: li rộng 613 px nhưng nội dung cuộn 1376 px; overflow-wrap đang normal. Root trang vẫn 753/753 px, vì vậy chỉ kiểm thanh cuộn trang sẽ bỏ sót lỗi này. Trước sửa có 170/171 kiểm browser Đạt, một kiểm Không đạt; giữ nguyên file kết quả và ảnh gốc.

Đã dừng theo AGENTS.md, gửi chẩn đoán và diff một dòng. Người dùng trả lời “Đồng ý sửa và kiểm lại”. Chỉ sau quyết định này mới sửa CSS và tiếp tục phép kiểm bị ảnh hưởng.

![Trước sửa; NFR-STAB-03/GLOBAL-05; Teacher A, Quizzes, lớp B lỗi 503, tên 150 ký tự; viewport 768 × 840; chữ tràn khung 613 px; chụp 2026-12-10T17:42:35.077779+07:00; ảnh gốc 753 × 824 px.](failure-long-class-label-768.jpg)

## 3. Thay đổi đã thực hiện

Thêm đúng một dòng trong frontend/src/styles/globalResources.css: .global-message li { overflow-wrap: anywhere; }. Trình duyệt được phép ngắt chuỗi tên lớp dài trong thông báo lỗi. Không sửa bộ lọc, cache, route, số request, quyền hoặc dữ liệu nghiệp vụ.

Đối chiếu 243 file nguồn trước/sau: một file CSS thay đổi, 242 file còn lại giữ nguyên. 123 file backend main và POM khớp JAR đang chạy; backend không đổi. Bản frontend sau sửa đã chạy lại toàn bộ 76 test và build. Asset cuối: index-rsuCwh51.css, index-RiW0YUC4.js.

Các phép đo công cụ được tách khỏi lỗi sản phẩm và giữ log: body chuẩn bị Quiz thiếu timeLimit trả 400; URL result thừa /result trả 404, sửa về endpoint hiện có /attempts/{id}; click giữa link nhiều dòng rơi vào khoảng trắng, kiểm lại bằng phần chữ và Enter; helper Login dùng nhầm trang đích; tag đếm request đầu Student chứa cả GET của My Classes; đo bảng trước khi tải xong sau chọn lớp; heading Sign in khác nút Sign In. Không đổi expected sản phẩm hoặc sửa ứng dụng để làm các probe này Đạt.

| Phần | Thực hiện | Bằng chứng |

|---|---|---|

| CSS | overflow-wrap: anywhere cho li trong thông báo lỗi | proposed-long-error-label-fix.patch |

| Quyết định | Người dùng đồng ý sửa và kiểm lại | approval.json |

| Source | 243 hash; đúng một CSS đổi; backend khớp | source-after.json |

| Dữ liệu QA | Upload thật Assignment 3; chấm bài 4 từ 0 lên 8 qua UI | processing-complete.json; browser-download-proof.json |

## 4. Kết quả sau và đối chiếu ảnh

Lặp đúng tình huống lỗi Teacher A/Quizzes/lớp B/768 × 840: tên 150 ký tự hiện đầy đủ, li 613/613 px, root 753/753 px. Bổ sung đủ 12 tổ hợp hai vai trò × hai trang × ba kích thước; tất cả khung lỗi vừa nội dung, Retry chỉ GET lớp lỗi. Với hai lớp: tải mới GET classes +2 GET tài nguyên =3; Retry =1. Số request này là các kiểm con đã nằm trong tổng browser, không cộng thêm lần nữa.

Ma trận bình thường trên CSS cuối gồm 12 tổ hợp Teacher/Student × Quizzes/Assignments ×768/1105/1920, đều chọn lớp A. Ảnh trước/sau dưới đây là trước/sau F5 trên cùng bản cuối, không gọi là ảnh sửa bug. Dữ liệu, filter, active sidebar, cột và đích liên kết giữ đúng; tên dài còn đầy đủ trong DOM, bảng có vùng cuộn ngang khi cần và root không tràn.

Upload Processing là nộp PDF thật, không gán trạng thái giả: giữ riêng hàng Assignment 3 của DB QA để request chờ; server trả PROCESSING, sau giải phóng trả 201 và SUBMITTED, score null. Ảnh lượt S1 chưa thể hiện đúng hàng bài nên đã loại khỏi chứng nhận hình ảnh, giữ log/API/AX. Cặp ảnh bổ sung dùng lượt nộp mới của Student Late trên cùng bài; ba bài/file trước giữ nguyên, cuối có 4 submission và 4 file. Đã xác minh transaction thử kết thúc. Chấm bài 4 qua UI: tải đúng PDF, SHA bytes khớp, nhập8 và lưu; Teacher, Student và Progress đều giữ 8 sau F5.

![Sau sửa; Teacher A, Quizzes, lớp B lỗi 503, viewport 768 × 840; tên 150 ký tự đầy đủ, li 613/613 px. Chụp bổ sung bằng frontend 15193 cùng source/backend/DB; ảnh Loading17:48 bị loại, bản gốc được giữ; chụp 2026-12-10T18:10:00.110962+07:00; ảnh gốc 753 × 824 px.](verified-after-css-768.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:09.548446+07:00; ảnh gốc 753 × 824 px.](final-normal-s1-quizzes-768-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:13.121094+07:00; ảnh gốc 753 × 824 px.](final-normal-s1-quizzes-768-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:16.699360+07:00; ảnh gốc 753 × 824 px.](final-normal-s1-assignments-768-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:20.084322+07:00; ảnh gốc 753 × 824 px.](final-normal-s1-assignments-768-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:25.672215+07:00; ảnh gốc 1105 × 840 px.](final-normal-s1-quizzes-1105-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:29.761968+07:00; ảnh gốc 1105 × 840 px.](final-normal-s1-quizzes-1105-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:33.487815+07:00; ảnh gốc 1090 × 829 px.](final-normal-s1-assignments-1105-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:37.970280+07:00; ảnh gốc 1090 × 829 px.](final-normal-s1-assignments-1105-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:40.933483+07:00; ảnh gốc 1920 × 840 px.](final-normal-s1-quizzes-1920-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, quizzes, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:43.873474+07:00; ảnh gốc 1920 × 840 px.](final-normal-s1-quizzes-1920-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:47.228909+07:00; ảnh gốc 1905 × 833 px.](final-normal-s1-assignments-1920-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Student S1, assignments, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:55:52.878529+07:00; ảnh gốc 1905 × 833 px.](final-normal-s1-assignments-1920-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:37.426614+07:00; ảnh gốc 753 × 824 px.](final-normal-ta-quizzes-768-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:40.657512+07:00; ảnh gốc 753 × 824 px.](final-normal-ta-quizzes-768-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:44.321142+07:00; ảnh gốc 753 × 824 px.](final-normal-ta-assignments-768-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 768 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:46.703382+07:00; ảnh gốc 753 × 824 px.](final-normal-ta-assignments-768-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:51.003739+07:00; ảnh gốc 1090 × 829 px.](final-normal-ta-quizzes-1105-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:56:54.050205+07:00; ảnh gốc 1090 × 829 px.](final-normal-ta-quizzes-1105-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:01.105620+07:00; ảnh gốc 1090 × 829 px.](final-normal-ta-assignments-1105-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 1105 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:06.564837+07:00; ảnh gốc 1090 × 829 px.](final-normal-ta-assignments-1105-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:12.768806+07:00; ảnh gốc 1920 × 840 px.](final-normal-ta-quizzes-1920-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, quizzes, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:19.267220+07:00; ảnh gốc 1920 × 840 px.](final-normal-ta-quizzes-1920-after.jpg)

![Trước F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:23.573124+07:00; ảnh gốc 1905 × 833 px.](final-normal-ta-assignments-1920-before.jpg)

![Sau F5; GLOBAL/NAV phần global; Teacher A, assignments, lớp 1, viewport 1920 × 840; cùng CSS cuối, dữ liệu/bộ lọc/link đúng; chụp 2026-12-10T17:57:27.018261+07:00; ảnh gốc 1905 × 833 px.](final-normal-ta-assignments-1920-after.jpg)

![Trong upload thật bổ sung; Student Late, Assignment 3, viewport 1920 × 840; Processing, điểm chưa chấm; cùng luồng đã kiểm S1, giữ bài/file cũ; chụp 2026-12-10T18:14:17.024733+07:00; ảnh gốc 1905 × 833 px.](verified-processing-late-pending.jpg)

![Sau upload201, giải phóng hàng thử và F5; cùng Student Late/Assignment 3/viewport 1920 × 840; Submitted, điểm chưa chấm; chụp 2026-12-10T18:14:40.316043+07:00; ảnh gốc 1905 × 833 px.](verified-processing-late-complete.jpg)

![Trước thao tác đổi điểm; Teacher A, bài 4/S1; điểm 0 sau tải file thật; chụp 2026-12-10T17:36:31.795659+07:00; ảnh gốc 1105 × 840 px.](teacher-grade0-before-ui-update.jpg)

![Sau Save Grade và F5; Teacher A, cùng bài 4/S1; điểm 8; chụp 2026-12-10T17:38:17.780209+07:00; ảnh gốc 1105 × 840 px.](teacher-grade8-after-ui-update-f5.jpg)

![Trước Teacher lưu8; Student S1, Assignments toàn cục; bài 4 điểm 0; chụp 2026-12-10T17:36:30.419434+07:00; ảnh gốc 1090 × 829 px.](student-global-before-grade8.jpg)

![Sau Teacher lưu8 và F5; Student S1, cùng bài 4; 8/10; chụp 2026-12-10T17:38:22.134173+07:00; ảnh gốc 1090 × 829 px.](student-global-after-grade8.jpg)

![Trước đổi điểm; Teacher A, Progress bài 4; Student S1 điểm 0; chụp 2026-12-10T17:28:27.058221+07:00; ảnh gốc 1090 × 829 px.](teacher-progress-grade0.jpg)

![Sau đổi điểm và F5; Teacher A, cùng Progress bài 4; Student S1 điểm 8; chụp 2026-12-10T17:38:19.092784+07:00; ảnh gốc 1090 × 829 px.](teacher-progress-grade8.jpg)

![QZ-10; Student S1, Quiz 1 chưa Deadline; score 0, khóa Review và câu hỏi; chụp 2026-12-10T17:23:38.087175+07:00; ảnh gốc 1090 × 829 px.](student-quiz-answers-locked.jpg)

![QZ-10; Student S1, Quiz 3 đã Deadline+5s; mở Review/câu hỏi; khác Quiz 1, không phải cặp đổi thời gian cùng bài; chụp 2026-12-10T17:23:40.603068+07:00; ảnh gốc 1090 × 829 px.](student-quiz-answers-unlocked.jpg)

## 5. Bảng test và kết quả thực tế

301/301 kiểm browser hiện hành Đạt. Tổng này gồm 171 mã kiểm ban đầu được kiểm lại khi bị ảnh hưởng, các ma trận sau CSS và kiểm đường chạy trực tiếp cuối; kết quả lỗi trước sửa vẫn nằm ở file lịch sử riêng. API hồi quy61/61 và đối chiếu dữ liệu29/29 Đạt (21 kiểm trước ảnh bổ sung, 8 kiểm sau lượt nộp Late). Full frontend 76/76, zero fail/skip/cancel; build Đạt.

Full frontend bao gồm Quiz, Progress, Auth, Documents và overview. Không có aggregate backend mới nên không có API suite cho aggregate. Không chạy lại toàn bộ 299 test backend lịch sử; backend không đổi và API/runtime hiện hành đã kiểm theo phạm vi bước 04.

Không còn kiểm bắt buộc bị bỏ qua trong GATE08-04. GLOBAL-05 race/account/0, 2, 7 lớp được kiểm ở 03/run-02 trước bàn giao; CSS mới chỉ tác động wrap thông báo lỗi, đã kiểm lại error/Retry và layout/F5 đủ 12 biến thể. Không suy kết quả QA-02 hiệu năng tải lớn từ số request này.

| Nhóm kiểm | Expected và actual đã xác minh | Kết quả |

|---|---|---|

| GLOBAL-01/02 | TeacherA/B chỉ lớp sở hữu; Student không Draft/đáp án kín; tên/lớp/Deadline/status/link đúng API | Đạt |

| GLOBAL-03/04 | NotSubmitted → Processing thật → Submitted, Graded, Missing; 0 khác null; 0 → 8/F5/Progress | Đạt |

| GLOBAL-05 | Loading/Error khác Empty theo03; 12 error/Retry sau CSS, tải đầu 3, Retry 1, không mất lớp tốt | Đạt |

| NAV-01 phần global | Sidebar chuột/keyboard, filter và item Enter, URL đúng bài/lớp, F5 giữ mục | Đạt |

| CL-06 | Student vào muộn không thấy/không mở hoặc start Quiz cũ; Assignment cũ đọc được, không bắt nộp/không Missing | Đạt |

| QZ-10/Deadline | Quiz 1 score 0 nhưng khóa câu hỏi/Review trước hạn; Quiz 3 mở sau hạn+5s; start Quiz 4 quá hạn bị 400 | Đạt |

| Quyền/URL sai | Draft 404, sai Teacher/nonmember 403, id thiếu 404 và class/item lệch không lộ nội dung; guest về Login | Đạt |

| NFR tên dài | 150/200 ký tự; 2 vai trò ×2 trang ×3 width; root không tràn, lỗi tên dài đã wrap | Đạt |

| Khóa hồi quy | Quiz đã có attempt 409; Assignment đã chấm 0 khóa Deadline 409; nộp quá hạn400 | Đạt |

| Nguồn/dữ liệu | 243 hash/1 CSS; 2 attempt, 4 submission/file sau hai lượt upload mới; ba file trước lượt Late giữ nguyên, không còn lock thử | 29/29 |

| Frontend/build | 76 test gồm quiz/progress và các module liên quan; build asset cuối đã sinh | 76/76 |

| Đường chạy cuối | Frontend 200, API qua Vite trực tiếp 401 khi guest; Teacher/Student/F5/Logout browser | Đạt |

| Vai trò | Trang | Viewport | Bộ lọc, link, cột, root và F5 |

|---|---|---|---|

| Student S1 | quizzes | 768 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Student S1 | assignments | 768 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Student S1 | quizzes | 1105 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Student S1 | assignments | 1105 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Student S1 | quizzes | 1920 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Student S1 | assignments | 1920 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | quizzes | 768 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | assignments | 768 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | quizzes | 1105 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | assignments | 1105 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | quizzes | 1920 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Teacher A | assignments | 1920 × 840 | Đạt; lớp 1, đúng tập bài và active sidebar |

| Vai trò/trang | Viewport | li scroll/client | GET đầu/Retry |

|---|---|---|---|

| ta/quizzes | 768 | 613/613 px | 3/1; Đạt |

| ta/assignments | 768 | 613/613 px | 3/1; Đạt |

| ta/quizzes | 1105 | 678/678 px | 3/1; Đạt |

| ta/assignments | 1105 | 678/678 px | 3/1; Đạt |

| ta/quizzes | 1920 | 1028/1028 px | 3/1; Đạt |

| ta/assignments | 1920 | 1028/1028 px | 3/1; Đạt |

| s1/quizzes | 768 | 613/613 px | 3/1; Đạt |

| s1/assignments | 768 | 613/613 px | 3/1; Đạt |

| s1/quizzes | 1105 | 678/678 px | 3/1; Đạt |

| s1/assignments | 1105 | 678/678 px | 3/1; Đạt |

| s1/quizzes | 1920 | 1028/1028 px | 3/1; Đạt |

| s1/assignments | 1920 | 1028/1028 px | 3/1; Đạt |

## 6. Kết luận, chặn và tiếp tục

GATE-STAB-08-04 Đạt về kiểm thử; lỗi ứng dụng được phát hiện đã sửa đúng bản vá được duyệt và kiểm lại đủ biến thể. Hồ sơ giữ lỗi thật trước sửa, quyết định, ảnh trước–sau và log gốc. Chỉ nhận bàn giao hoàn chỉnh khi Word đã render/xem từng trang và gửi kèm ảnh chính trong chat; kết quả kiểm tài liệu nằm ở document-validation.json và handoff-validation.json.

Sau bàn giao này, STAB-08 đủ 4/4 GATE; AC-STAB-08 và AC-AS-GLOBAL-01 Đạt. Toàn đợt 37/59 GATE và 12/20 AC. NAV-01 toàn luồng và Notifications vẫn chờ các task tiếp theo, không nhận chúng từ phần global của08.

Môi trường test tay giữ chạy tại http://localhost:15192/ đi thẳng backend 18092, DB/file QA trên 15436 giữ nguyên. Chỉ proxy lỗi 19092 và frontendQA cũ được dừng theo PID/command line đã xác minh. QA đã logout, đóng tab riêng và reset viewport; không thao tác tab người dùng. Tài khoản thử nằm ngoài repo trong C:/LMS-SE/.tools/stab08-recheck-20261210/manual-test-accounts.txt; không đưa mật khẩu/JWT vào báo cáo.

Cách thử nhanh: đăng nhập Teacher A, mở sidebar Quizzes/Assignments, lọc lớp A rồi Enter vào bài và F5. Student S1 chỉ thấy Published; bài Graded có 8/10, Submitted để—, Missing đúng bài hết hạn. Bài mang chữ Processing hiện đã nộp xong nên là Submitted. Quiz 1 còn hạn hiện khóa Review; Quiz 3 đã đóng mở Review; Quiz 4 hết hạn không cho bắt đầu. Deadline là thời gian thực: sau 20:46 GMT+7 ngày10/12/2026, các bài tương lai cũng hết hạn; không dùng trạng thái đã đổi theo thời gian để phủ nhận ảnh kiểm trước đó.

Next action: người dùng xem Word và thử tay để xác nhận bàn giao STUB08. Chưa bắt đầu STUB09; không commit/push/merge trong lượt kiểm này.

[Plan và phạm vi](../../../../../plans/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md)

[Expected của bốn GATE](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md)

[Spec nghiệm thu](../../../../../docs/stabilization/spec.md)

[Kiểm lại03 đã bàn giao](../../STAB-08.03/run-02/report.md)

[Kế hoạch ghi trước kiểm](test-plan.json)

[Nguồn trước kiểm](before.json)

[Chẩn đoán lỗi thật](diagnosis.md)

[Quyết định người dùng](approval.json)

[Diff CSS một dòng](proposed-long-error-label-fix.patch)

[171 kiểm trước sửa, giữ lịch sử lỗi](browser-results-before-css-fix.json)

[301 kiểm browser hiện hành](browser-results.json)

[Tóm tắt số kiểm không cộng trùng](test-summary.json)

[61 kiểm API hồi quy](api-regression-results.json)

[29 kiểm đối chiếu dữ liệu](final-readback-results.json)

[Nguồn và hash cuối](source-after.json)

[Toàn bộ ảnh/AX và cặp ma trận](browser-artifacts.md)

[12 layout/F5 bản cuối](final-normal-matrix.json)

[12 lỗi/Retry bản cuối](post-css-error-matrix.json)

[Request proxy gốc](proxy-events-final.jsonl)

[Processing thật hoàn tất](processing-complete.json)

[Tải file thật qua browser](browser-download-proof.json)

[File sau kiểm](storage-after.json)

[Fixture và Deadline thật](fixture-after.json)

[Full frontend sau CSS](frontend-tests-after-css.txt)

[Build cuối](build-after-css.txt)

[Probe chuẩn bị fixture](fixture-preparation-note.json)

[Probe phạm vi đếm request](request-count-scope-note.json)

[Probe bảng đang tải](final-normal-loading-probe.json)

[Probe nhãn heading](final-logout-label-probe.json)

[Runtime trực tiếp cuối](runtime-final.json)

[Logout/viewport/tab cleanup](browser-cleanup.json)

[Đối chiếu ảnh lỗi bổ sung](photo-evidence-verification.json)

[Ảnh Processing bị loại và cặp mới](processing-photo-evidence-note.json)

[Lượt upload Late thật và bốn file cuối](processing-photo-complete.json)

[Đối chiếu bốn file cuối](storage-after-photo.json)

Kiểm Word: đã xem 35/35 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
