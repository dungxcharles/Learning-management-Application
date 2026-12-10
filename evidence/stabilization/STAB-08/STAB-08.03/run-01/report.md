# Báo cáo STAB-08.03 — Lỗi tải, phản hồi cũ và số request

run-01 · 2026-12-10T07:45:06.556614+07:00 · codex/stab08-global · nền 523d42f + snapshot/SHA. Môi trường thử 15191/18091, DB riêng Docker5434; proxy19091 chỉ trong thời gian kiểm, đã tắt.

[Word](report.docx), [kiểm trang/hash](document-validation.json).

## 1. Mục tiêu và phạm vi

Đã đạt 37 kiểm browser, 20 phép đo request, 7 unit overview, 9 Auth và build. Đối chứng GATE-STAB-08-03 / GLOBAL-05: hai trang phân biệt trạng thái tải, Retry đúng phần lỗi và không lẫn dữ liệu cũ.

Phạm vi kết thúc ở08.03 theo yêu cầu người giao việc; không thực hiện08.04 hoặc nhận AC toàn task. Mã nguồn/backend và dữ liệu test tay được giữ theo phạm vi đã ghi.

## 2. Hiện trạng trước

Trước sửa, lỗi một lớp chưa nêu tên lớp lỗi. Khi quyền bị gỡ thật trong lúc tải, frontend nhận403 nhưng bộ lọc vẫn giữ option lớp cũ; ảnh/AX/API nguồn được lưu trước khi sửa.

Fixture riêng gồm Teacher A hai lớp, Teacher B, Student S1, Student EMPTY và Teacher PERF bảy lớp rỗng. Các ảnh trước/sau dùng cùng vai trò/lớp và tình huống; lượt kiểm403 tạo lại membership rồi gỡ qua API, không thay dữ liệu người dùng.

## 3. Các bước đã xử lý

Nêu tên lớp lỗi; Retry chỉ phần lỗi. Khi403, bỏ dữ liệu cũ, làm mới classes và xóa filter đã mất quyền; payload sai class giữ thành lỗi rõ ràng.

Tách service prototype của các trang đã bỏ route; trang global hoạt động chỉ gọi API thật, fan-out tối đa bốn request.

Giữ request/phản hồi thật để kiểm Loading, đổi filter/account và thu hồi membership. Ghi nguyên proxy log, AX và số request; không tạo dữ liệu nghiệp vụ giả.

Tắt proxy kiểm mạng, đưa frontend thử về backend trực tiếp; kiểm browser và HTTP/API lại. Lưu source và báo cáo trước bàn giao GitLab.

## 4. Kết quả sau và ảnh

![Trước — lỗi một lớp chỉ có thông báo chung, chưa ghi rõ lớp cần Retry.](before.jpg)

Trước — lỗi một lớp chỉ có thông báo chung, chưa ghi rõ lớp cần Retry.

![Sau — lỗi lớp Algebra được ghi rõ, vẫn giữ Quiz Biology đã tải thành công.](after.jpg)

Sau — lỗi lớp Algebra được ghi rõ, vẫn giữ Quiz Biology đã tải thành công.

![Sau — Assignments cũng phân biệt kết quả một phần và nêu đúng lớp lỗi.](assignments-partial-error.jpg)

Sau — Assignments cũng phân biệt kết quả một phần và nêu đúng lớp lỗi.

![Sau — Retry gọi lại đúng lớp lỗi; đủ bảy Assignment thật, không nhân đôi.](assignments-retry-recovered.jpg)

Sau — Retry gọi lại đúng lớp lỗi; đủ bảy Assignment thật, không nhân đôi.

![Kiểm Loading — giữ phản hồi A thật, không hiển thị Empty hoặc dữ liệu lớp B cũ.](quizzes-loading.jpg)

Kiểm Loading — giữ phản hồi A thật, không hiển thị Empty hoặc dữ liệu lớp B cũ.

![Kiểm đổi filter — chọn Biology rồi giải phóng phản hồi Algebra cũ; vẫn chỉ hai bài Biology.](assignments-filter-race-safe.jpg)

Kiểm đổi filter — chọn Biology rồi giải phóng phản hồi Algebra cũ; vẫn chỉ hai bài Biology.

![Kiểm đổi tài khoản — phản hồi Student S1 cũ không ghi đè tài khoản EMPTY, không lộ điểm0.](quizzes-new-account-safe.jpg)

Kiểm đổi tài khoản — phản hồi Student S1 cũ không ghi đè tài khoản EMPTY, không lộ điểm0.

![Kiểm đổi tài khoản — Teacher B chỉ có bài lớp mình, không lộ bài/điểm8 từ phản hồi S1 cũ.](assignments-new-account-safe.jpg)

Kiểm đổi tài khoản — Teacher B chỉ có bài lớp mình, không lộ bài/điểm8 từ phản hồi S1 cũ.

![Trước — 403 hiện như lỗi tải; AX vẫn có option Algebra dù API xác nhận tài khoản đã0lớp.](before-revoked.jpg)

Trước — 403 hiện như lỗi tải; AX vẫn có option Algebra dù API xác nhận tài khoản đã0lớp.

![Sau — 403 thật làm tải lại classes; bỏ lớp mất quyền, thông báo quyền thay đổi và Empty đúng server.](after-revoked.jpg)

Sau — 403 thật làm tải lại classes; bỏ lớp mất quyền, thông báo quyền thay đổi và Empty đúng server.

![Kiểm nhiều lớp — Teacher PERF có7 lớp rỗng; chỉ Empty sau đủ7 lượt đọc thành công, tổng8 request.](quizzes-seven-classes.jpg)

Kiểm nhiều lớp — Teacher PERF có7 lớp rỗng; chỉ Empty sau đủ7 lượt đọc thành công, tổng8 request.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|GLOBAL-05 / Loading,Empty|0 lớp:1 GET;7 lớp rỗng:8 GET, chỉ Empty sau mọi request thành công. Loading khác Error/Empty.|Đạt|
|Lỗi và Retry|Hai trang: lỗi GET classes hoặc một lớp có thông báo/Retry thật; lớp lỗi được nêu tên, không mock.|Đạt|
|Retry một phần|C=2: tải mới3 request, Retry thêm đúng1 cho lớp lỗi; dữ liệu thành công giữ nguyên, không nhân đôi.|Đạt|
|Đổi filter / response cũ|Giữ phản hồi A đã đọc thật từ backend, chuyển B rồi giải phóng A; hai trang giữ đúng B.|Đạt|
|Đổi account / response cũ|Giữ dữ liệu S1, logout/login EMPTY hoặcTeacher B rồi giải phóng; không lộ bài/trạng thái/điểm cũ.|Đạt|
|403 thật|Gỡ membership qua API lúc request chờ; classes được đọc lại, lớp/filter mất quyền biến mất; không có item cũ.|Đạt|
|Browser / số request|37/37 browser;20/20 phép đo, tổng62 GET trong ma trận; C7 quan sát tối đa4 resource request đồng thời.|Đạt|
|Unit / Auth / build|7/7 overview +9/9 Auth; build cuối và diff check Đạt. Không sửa/chạy lại suite backend.|Đạt|
|Môi trường cuối|Proxy tắt, frontend15191→18091; browser và HTTP/API đúng. App test tay15190/18090 giữ cùng PID.|Đạt|
|GATE-STAB-08-03|Đủ biến thể và bằng chứng; chốt sau kiểm mọi trang Word cuối.|Đạt|

Đếm GET danh sách nghiệp vụ tại proxy, tách khỏi auth/bootstrap: cold All=1+C; cached filter=1; F5 một lớp=2; C0=1; C7=8. Bảy lớp PERF không có bài: số đo này không chứng nhận dữ liệu lớn, thời gian vẽ UI hay QA-02.

Tất cả phản hồi thành công là từ backend thật. Proxy chỉ tạo lỗi kết nối503 hoặc giữ/chuyển tiếp phản hồi;403 được tạo bằng thu hồi quyền thật. Zero pending held responses khi tắt proxy. Loading/race guard đã hình thành ở08.01;08.03 kiểm chứng dưới độ trễ, không gọi chúng là bug được sửa hồi tố.

Ảnh gốc và kích thước/SHA ở image-metadata.json. Viewport kiểm1105×800, một số bitmap có kích thước khác do công cụ trả về; không dùng để chốt responsive. 08.04 (tích hợp/deep-link/hồi quy Quiz-Progress/Deadline và các kích thước) chưa chạy theo yêu cầu dừng.

Source trước sửa đối chiếu snapshot08.02; source sau có SHA256/Git blob và ZIP. Không có aggregate backend, dependency mới, reset/migration DB cũ hoặc Full Access/desktop. Hai tài khoản/lớp của nguồn test tay không dùng làm fixture nghiệm thu.



[Browser](browser-checks.json) · [Ma trận request](request-metrics.json) · [Proxy gốc](proxy-original.jsonl) · [Tổng hợp mạng](network-summary.json) · [Thu hồi quyền Quiz](membership-after-quizzes-remove.json) · [Thu hồi quyền Assignment](membership-after-assignments-remove.json) · [Runtime cuối](runtime-final.json) · [HTTP trực tiếp](direct-runtime-ready.json) · [Source](source-files.json) · [Unit](unit-tests.txt) · [Auth](auth-tests.txt) · [Build](build.txt) · 

## 6. Kết luận và tiếp tục

STAB-08.03 Đạt sau kiểm chất lượng Word. STAB-08 đạt3/4 bước; tổng36/59 GATE của đợt, AC vẫn10/20. Không nhận AC-STAB-08/AC-AS-GLOBAL-01 hoặc NAV01 toàn luồng trước08.04.

Theo yêu cầu mới: commit/push toàn bộ phần đến08.03, xác minh GitLab rồi dừng. Bàn giao08.04 ở CURRENT; không chuyển sang bước này trong lượt hiện tại.
