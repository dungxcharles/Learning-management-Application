# STAB-09.03 — Legacy, thứ tự và response cũ

Created/Published, tie-break và quyền khi chuyển lớp/tài khoản Đạt. 42/42 browser, 33/33 đối chiếu và 12/12 test Stream. Không đổi source ứng dụng.

Codex; run-01; 2026-12-12T00:13:50.504587+07:00; UTC+07:00. codex/stab 08-global, HEAD 348f35d và source 02 giữ nguyên.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

STAB-09.03 đối chứng GATE-STAB-09-03, STREAM-04 và phần response cũ/mất quyền của STREAM-03. Kiểm Created của legacy, Published thật, thứ tự bằng timestamp và chuyển lớp/tài khoản khi nguồn còn chậm.

Dùng production localhost 15196, cùng bundle đã kiểm ở09.02 run-02. Không sửa source ứng dụng ở bước 03: projection/sort/scope/AbortController của bước 02 đã đáp ứng các phép kiểm. Backend/JAR/schema và phần 08 giữ nguyên.

## 2. Hiện trạng trước kiểm

Quiz 1/Assignment 1 lớp 1 là legacy thật từ baseline trước writer, publishedAt vẫn NULL và createdAt khác Deadline. Trước kiểm đã lưu DOM/ảnh Student, API và hash source. Không gán lại publishedAt cho các bài này.

Tạo riêng lớp 5 S09 TIE Stream, hai Document, hai Quiz và hai Assignment có ID 6/7. Lưu timestamp API/DB và ảnh nguyên thủy trước khi đặt đúng sáu timestamp của fixture mới bằng nhau tới microsecond. Đây là điều kiện test tie, không phải sửa writer hoặc làm lại lịch sử Publish của bài cũ. Lớp Database/id 4 do người dùng thử được giữ nguyên.

![Trước fixture control; Teacher A/lớp 5; sáu mục mới có giờ upload/Publish riêng, sắp theo giờ thực. Ảnh browser gốc 1265 × 712 px; hash trong manifest.](before-teacher-tie-original-times.jpg)

## 3. Các thao tác và phép kiểm

1) Teacher/S1 đọc legacy và bài mới, kiểm nhãn/time trong DOM với metadata API, F5 rồi đọc lại. Legacy phải Created=createdAt và khác Deadline; bài mới phải dùng publishedAt. Không composer, textbox hoặc @tag.

2) Đặt timestamp của sáu mục mới lớp 5 bằng 2026-12-11T17:04:00.123456Z; đọc lại sáu API của hai vai trò. Kiểm thứ tự Document 7→Document 6→Quiz 7→Quiz 6→Assignment 7→Assignment 6, không gộp mục cùngID; F5/re-entry giữ nguyên.

3) Giữ response 200 thật của lớpA qua proxy; trong UI đi Classes→lớp rỗng, hoặc logout/login TeacherB. Chỉ đọc/assert DOM cuối sau khi log đã ghi response cũ được thả. Làm riêng Teacher/S1 và đổi tài khoản.

4) S0 chỉ tham gia tạm lớp 5; tạo lỗi 503 một nguồn để có bốn mục đang giữ. S0 rời đúng membership mới này bằng API thật, Retry phải 403 và bỏ cả nguồn đã tải; Back to Classes tải danh sách mới, old Document/F5 bị 403. Không xóa user, lớp hoặc tài nguyên.

## 4. Kết quả và ảnh sau

Legacy hai loại bài đúng Created, không giả Published; bài mới dùng giờ giao thật. Sáu timestamp bằng nhau giữ đủ sáu mục và đúng kind/ID, Teacher/S1 cùng thứ tự sauF 5. Timestamp giữ đủmicrosecond trong datetime.

Ba race được kiểm lại sau mốc release thực: response lớp/tài khoản cũ không thay URL, heading hoặc mục của lớp/tài khoản mới. S0 mất quyền không còn card cũ, vẫn giữ phiên đăng nhập; danh sách lớp bỏ lớp 5 và target cũ bị chặn.

Một probe harness ban đầu yêu cầu proxy phải ghi discarded bị sai giả định: Vite có thể nhận upstream 200 dù browser đã hủy. Giữ expected/actual gốc và ghi note; kiểm lại đúng hành vi sản phẩm sau khi quan sát release. Không đổi expected UI và không nhận Đạt từ việc chỉ bấm chuyển trang.

![Sau; Teacher A/lớp 1; bài mới Published, hai legacy cuối danh sách Created; ảnh toàn trang. Ảnh browser gốc 1265 × 1245 px; hash trong manifest.](after-teacher-legacy-full.jpg)

![Sau; Teacher A/lớp 5; sáu timestamp bằng nhau, Document rồi Quiz rồi Assignment, mỗi loại ID giảm; ảnh toàn trang. Ảnh browser gốc 1265 × 1004 px; hash trong manifest.](after-teacher-tie-full.jpg)

![Trước chuyển lớp; S1/lớp 1; source Quiz 200 đang giữ, Stream Loading. Ảnh browser gốc 904 × 743 px; hash trong manifest.](before-S1-observed-held.jpg)

![Sau khi log xác nhận response cũ đã thả; S1 vẫn ở lớp 3 rỗng, không item lớp 1. Ảnh browser gốc 904 × 743 px; hash trong manifest.](after-S1-observed-release.jpg)

![Trước mất quyền; S0/lớp 5; Partial và bốn mục từ nguồn thành công. Ảnh browser gốc 905 × 743 px; hash trong manifest.](before-permission-loss.jpg)

![Sau rời membership QA và Retry 403; không còn card cũ, có đường Back to Classes. Ảnh browser gốc 905 × 743 px; hash trong manifest.](after-permission-loss-cleared.jpg)

## 5. Bảng kiểm và kết quả

42/42 kiểm browser nghiệm thu, 33/33 đối chiếu API/DB/source/transport và 12/12 test Stream Đạt; không skip. Hash source và bundle giữ nguyên nên 88 test/build của 09.02 vẫn đúng cho bản chạy này; không nhận là đã chạy lại 88 trong 03.

Fixture QA gốc vẫn 0 QuizAttempt/2 Submission, điểm NULL và 8 giữ nguyên; năm file cũ giữ hash. Hai file tie mới được giữ; dữ liệu người dùng nằm ngoài tập fixture không bị reset hoặc cleanup.

| Biến thể | Expected | Actual | Kết quả |

|---|---|---|---|

| Legacy/mới | Created vsPublished đúng nguồn | Teacher/S1/F5 đúng | Đạt |

| Tie 6 mục | Kind rồiID giảm; không gộp | Hai vai trò/F5 đúng | Đạt |

| Race lớp | Response cũ không ghi đè lớp mới | Teacher/S1 sau release | Đạt |

| Race account | TA cũ không hiện ởTB | TB chỉ 3 mục riêng | Đạt |

| Vừa mất quyền | 403 bỏ dữ liệu cũ và target | S0 Retry/list/target/F5 đúng | Đạt |

| Dữ liệu/source | Giữ file/điểm/quyền/source | 33/33; 12/12 unit | Đạt |

## 6. Kết luận và cách test tay

GATE-STAB-09-03 Đạt kỹ thuật; chỉ chốt sau khi Word được render, xem mọi trang và gửi trong chat. Sau bàn giao 03: STAB 09 đạt 3/4 GATE, toàn đợt 40/59 GATE và 12/20 AC; chưa chốt AC-STAB-11 trước hồi quy 09.04.

Test tay: vào Stream lớp 1, hai bài legacy cuối danh sách có Created; Published mới không dùng Deadline. Vào S09 TIE Stream, sáu mục cùng giờ vẫn theo Document→Quiz→Assignment, mỗi loại ID 7 trướcID 6; F5 không đảo. Đổi lớp bằng Classes, không thấy nội dung lớp cũ. Ca tải chậm/mất quyền dùng fixture/proxy QA đã có log, không cần dừng server của người dùng.

Next action:09.04 hồi quy Publish/service/browser, lớp/Quiz/Assignment và khóa đáp án, Deadline. Giữ server/DB/files và các báo cáo đã gửi; không commit/push/merge hoặc triển khaiSTAB 10.

[Plan/expected](../../../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md)

[Test-plan trước kiểm](test-plan.json)

[42 kiểm nghiệm thu và probe gốc](browser-results.json)

[Phân loại probe](transport-probe-note.json)

[33 đối chiếu dữ liệu/source/transport](readback-results.json)

[API đọc lại](readback-api.json)

[Timestamp gốc trước fixture control](tie-original-db.json)

[Chỉ sáu timestamp mới được control](tie-controlled-db.json)

[Membership QA được rời](permission-loss.json)

[Proxy raw](proxy-results.json)

[12 test Stream](stream-tests.txt)

[Source/bundle/file cuối](source-after.json)

[Ảnh gốc manifest](image-manifest.json)

[Student legacy toàn trang](after-student-legacy-full.jpg)

[Student tie toàn trang](after-student-tie-full.jpg)

[Teacher race saurelease](after-TA-observed-release.jpg)

[Account race saurelease](after-account-observed-release.jpg)

Kiểm Word: đã xem 9/9 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
