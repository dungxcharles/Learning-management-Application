# STAB-08.03 — Kết quả kiểm lại

Đạt 41/41 quan sát giao diện và 22/22 phép đo request; 16/16 unit và build Đạt. Không sửa source ứng dụng; chưa bắt đầu08.04.

Codex; run-02; bắt đầu 2026-12-10T16:41:31.057629+07:00; kết thúc kiểm 2026-12-10T16:58:56.776942+07:00; UTC+07:00. Nhánh codex/stab08-global; HEAD348f35d và hai ghi chú vận hành có sẵn.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và kết luận kiểm lại

STAB-08.03/run-02 Đạt 41/41 quan sát giao diện, 22/22 phép đo request, 7/7 unit overview và 9/9 Auth; build Đạt. Có63 mục trong browser-results.json vì 22 phép đo request được ghi cùng 41 quan sát UI, không cộng thành 85 mục độc lập.

Kiểm lại GATE-STAB-08-03 và TC-STAB-GLOBAL-05 theo yêu cầu mới, trước khi làm 08.04. Phạm vi gồm Loading/Empty/Error/Retry, 0/2/7 lớp, đổi bộ lọc/tài khoản, 403 thật và số request. Kết quả cũ run-01 được giữ; đây là lượt mới trên fixture mới.

Chỉ nghiệm thu bước 03. Hồi quy tích hợp, bố cục768/1105/1920, quyền/Deadline/khóa đáp án, Processing và điểm 0→8 sẽ được kiểm ở08.04 sau khi bàn giao Word này. Chưa bắt đầu STAB-09.

## 2. Hiện trạng và điều kiện trước kiểm

Nhánh codex/stab08-global, HEAD 348f35d48828710d870fc5f90c2e2f500266869f; giữ hai ghi chú localhost chưa commit. Mã ứng dụng được lưu bằng hash 243 file frontend/src, frontend/test và backend/src/main. Không sửa source trong lượt kiểm lại.

Dùng DB mới learnclass_stab08_recheck_20261210 trên container thử riêng 15436, schema 14 bảng; backend 18092, frontend 15192 và proxy 19092. Proxy chỉ giữ/gây lỗi mạng cho các GET classes/quizzes/assignments; mọi dữ liệu nghiệp vụ vẫn do backend thật trả về. Không gửi SQL ghi hoặc request thử tới DB/tài khoản người dùng.

Fixture mới: Teacher A sở hữu2 lớp có bài, Teacher B sở hữu lớp riêng, Teacher7 có 7 lớp rỗng; Student S1 tham gia2 lớp, Student0 không có lớp, hai Student riêng chỉ dùng gỡ membership để tái hiện403. Một Student late giữ cho08.04. Tạo lớp, bài, attempt và submission qua API thật; không gán trạng thái giả bằng SQL.

Trước F5, danh sách Teacher và Student đã đúng dữ liệu thật. Các ảnh Trước/Sau F5 dùng cùng vai trò, dữ liệu và source. Ảnh lỗi mạng, Loading và mất quyền là những tình huống được tạo có chủ đích để kiểm khả năng phục hồi, không mô tả thành lỗi ứng dụng mới.

## 3. Các bước kiểm đã thực hiện

1. Xác minh readiness frontend 200, backend/proxy 401 khi chưa có JWT. Tạo DB/fixture riêng, đăng nhập qua giao diện và lưu ảnh/AX trước kiểm. Chạy mới 16 unit và build trên đúng source.

2. Đo tải mới, đổi lọc và F5 ở tài khoản2 lớp và 7 lớp; tài khoản0 lớp phải hiện Empty thật. Với mỗi trang, gây503 một lớp: giữ kết quả thành công và tên lớp lỗi; Retry chỉ gọi lại phần lỗi. Gây lỗi GET classes: không hiện thành Empty, Retry tải lại thật.

3. Giữ response A thật, đổi lọc B rồi thả A; xác minh B giữ nguyên. Giữ dữ liệu Student S1, Sign out rồi login Student0 hoặc Teacher B và thả response cũ; không lộ dữ liệu/điểm/lớp tài khoản trước.

4. Giữ request trước khi chuyển tới backend, gỡ membership của đúng Student QA chưa có hoạt động rồi thả request. Backend trả 403 thật; giao diện cập nhật classes, bỏ lớp/bộ lọc cũ, giữ phiên và vẫn đúng sau F5.

Hai probe công cụ được giữ riêng: helper đăng nhập ban đầu tìm heading Classes thay vì heading My Classes hiện có; helper gỡ membership ban đầu đặt nhầm 204 trong khi ClassController quy định200. Đăng nhập và gỡ membership đã thực sự thành công. Đã đối chiếu source, giữ log gốc và đọc lại zero classes; không sửa source/expected sản phẩm và không tính hai probe thành case ứng dụng.

| Phần kiểm | Expected và actual | Bằng chứng |

|---|---|---|

| Source/config | 243 hash khớp trước/sau; chỉ đổi cấu hình của bản proxy QA. | before.json; source-and-test-final.json |

| Mất quyền | Hai GET thật trả 403 sau gỡ membership QA, danh sách mới 0 lớp. | permission-*-api.json; proxy-events.jsonl |

| Trạng thái phiên | Login mới qua UI, response tài khoản cũ bị hủy/bỏ qua. | browser-results.json; ảnh/AX account-race |

| Dọn fault controls | Cuối kiểm chuyển normal và releaseAll; QA giữ cho bước 04. | browser-summary.json; proxy-events.jsonl |

## 4. Ảnh đối chiếu của lượt kiểm mới

Các cặp chính dưới đây giữ ảnh gốc, không dựng lại UI hoặc ảnh hồi tố. Cùng component dùng cho hai trang; các biến thể còn lại, gồm Teacher Assignments, Student Quizzes, 0/7 lớp, lỗi lớp và 403 Quiz, có đủ ảnh/AX gốc trong browser-artifacts.json cùng thư mục.

Các tên fixture như A Graded hoặc A Processing là tên bài chuẩn bị cho bước 04; trong ảnh03, badge thể hiện trạng thái server hiện tại. Lượt03 không nhận nghiệm thu thao tác chấm điểm hoặc Processing từ tên bài.

![Trước F5; Teacher A; Quizzes hai lớp. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:47:33 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](before-teacher-quizzes.jpg)

![Sau F5; Teacher A; Quizzes hai lớp. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:48:50 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](after-teacher-quizzes.jpg)

![Trước F5; Student hai lớp; Assignments. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:51:47 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](before-student-assignments.jpg)

![Sau F5; Student hai lớp; Assignments. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:51:48 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](after-student-assignments.jpg)

![Trước Retry; Teacher A; một lớp trả 503 có chủ đích, lớp còn lại giữ dữ liệu thật. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:49:34 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](partial-error-quizzes.jpg)

![Sau Retry; chỉ gọi lại lớp lỗi, đủ dữ liệu và không nhân đôi. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:49:35 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này. Ảnh sau có vị trí cuộn khác; fixture và viewport giữ nguyên.](partial-recovered-quizzes.jpg)

![Trước đổi sang bộ lọc B; giữ phản hồi thật của lớp A, có Loading. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:50:06 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](filter-race-loading-assignments.jpg)

![Sau đổi sang B và thả A; chỉ dữ liệu B còn hiển thị. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:50:06 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](filter-race-after-assignments.jpg)

![Trước đổi tài khoản; phản hồi Quizzes của Student hai lớp đang được giữ. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:51:50 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](account-race-before-quizzes.jpg)

![Sau đổi sang Student0 và thả phản hồi cũ; không có dữ liệu tài khoản trước. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:51:52 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](account-race-after-quizzes.jpg)

![Trước gỡ membership QA; request Assignment thật đang được giữ. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:53:32 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](permission-assignments-before.jpg)

![Sau gỡ membership QA và backend 403 thật; lớp/bộ lọc cũ được dọn. GATE08-03/GLOBAL-05; ảnh gốc 924×827; 16:54:43 UTC+7 ngày 10/12/2026. Cùng source, không sửa ứng dụng trong lượt này.](permission-assignments-after.jpg)

## 5. Bảng test và kết quả thực tế

Không có mục bắt buộc03 bị bỏ hoặc skipped. Tập63 mục ghi expected, actual, thời điểm từng lần. Các phép kiểm 403 dùng backend thật, không dùng503 để giả mất quyền. Phép đo7 lớp chỉ là điều kiện local cụ thể, không chứng nhận hiệu năng QA-02.

Unit mới 16/16 =7 overview và 9 Auth, 0 fail/cancelled/skipped; build thành công với bundle index-B1rDc-e9.js. Chưa chạy full suite frontend/backend ở bước 03; bộ hồi quy áp dụng sẽ chạy mới ở08.04.

| Nhóm kiểm giao diện | Actual | Đạt / tổng |

|---|---|---|

| Hai vai trò và dữ liệu thật | Teacher/Student, cả hai trang; list/filter/F5, không Draft/lớp ngoài quyền. | 6/6 |

| Partial error và Retry | Tên lớp lỗi, giữ lớp thành công, không nhân đôi; cả hai trang. | 6/6 |

| Classes error và Retry | Lỗi khác Empty và Retry tải classes/resources thật, hai trang. | 4/4 |

| Filter race và Loading | Giữ A thật, đổi B rồi thả A; B giữ nguyên, hai trang. | 8/8 |

| 0 và 7 lớp | Số options đúng; Empty thật và không fallback mock. | 4/4 |

| Account race | Đổi account khi giữ response Student; chỉ dữ liệu account mới. | 6/6 |

| 403 thật và F5 | Hai request-held, hai403, hai bộ lọc đã dọn vàF5 giữ phiên. | 7/7 |

| Tổng quan sát UI | Không có case ứng dụng Không đạt. | 41/41 |

| Đo trên mỗi trang | Expected và actual | Số phép đo |

|---|---|---|

| 2 lớp: tải mới/lọc/F5 lọc | 3 /1 /2 request. | 3×2 |

| 7 lớp: tải mới/lọc/F5 lọc | 8 /1 /2 request. | 3×2 |

| 0 lớp: tải mới | 1 request classes, 0 request tài nguyên. | 1×2 |

| Partial: tải lỗi/Retry | 3 request ban đầu; Retry thêm đúng 1 lớp lỗi. | 2×2 |

| Classes error/Retry | 1 request lỗi; Retry3 request cho2 lớp. | 2×2 |

| Tổng phép đo | Từng tag/path/count có log gốc. | 22/22 |

## 6. Kết luận và bước tiếp theo

GATE-STAB-08-03 Đạt ở lượt kiểm mới. Không phát hiện lỗi ứng dụng trong tập kiểm bắt buộc của bước 03. Đủ điều kiện làm 08.04 sau khi Word đã được render, xem từng trang, kiểm link/hash/secret và gửi cùng ảnh chính trong chat.

Giữ nguyên run-01 và mọi log/probe của run-02. Môi trường QA15192/18092/proxy 19092 và DB mới được giữ để tiếp bước 04; fault controls đang normal. Không khôi phục server/PID cũ theo lịch sử hoặc chạy lại seed trên DB mới đã có.

Tiến độ STAB-08 vẫn3/4 GATE cho tới khi08.04 đủ test/bằng chứng/Word; toàn đợt 36/59 GATE, 10/20 AC. Chưa chốt AC-STAB-08/AC-AS-GLOBAL-01 từ bước 03 và chưa triển khai09. Không commit/push trong lượt này.

[Plan và phạm vi](../../../../../plans/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md)

[Expected GATE08-03/04](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-08-quizzes-assignments.md)

[Nguồn trước kiểm](before.json)

[41 quan sát và22 phép đo](browser-results.json)

[22 phép đo request](request-measurements.json)

[Log proxy gốc](proxy-events.jsonl)

[Tóm tắt browser](browser-summary.json)

[Toàn bộ ảnh vàAX](browser-artifacts.json)

[Fixture thật](fixture.json)

[API tạo fixture](fixture-api-requests.json)

[API quyền Quiz](permission-quizzes-api.json)

[Đọc lại membership Quiz](permission-quizzes-state-readback.json)

[API quyền Assignment](permission-assignments-api.json)

[Hai probe công cụ](tool-observation-notes.json)

[16 unit tests](unit-tests.txt)

[Build mới](build.txt)

[Nguồn và kết quả cuối](source-and-test-final.json)

[Chỉ đổi cấu hình proxy thử](proxy-adaptation.diff)

[Viewport mặc định939×840; bitmap924×827](browser-environment.json)

Kiểm Word: đã xem 16/16 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
