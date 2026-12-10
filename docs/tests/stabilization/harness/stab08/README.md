# Kiểm STAB-08

Unit: chạy `npm run test:overview` trong `frontend`. Kiểm fan-out tối đa bốn request, giữ lỗi khác danh sách rỗng, thứ tự, target và giá trị 0/null.

`verify_quizzes.py` chỉ dành môi trường thử riêng của lượt 10/12/2026: API 127.0.0.1:18091, DB `learnclass_stab08_20261210`; fixture và mật khẩu/token nằm trong `logs/stab08-20261210/private-state.json` bị Gitignore. Không áp script lên tài khoản người dùng. Script đăng nhập fixture, bắt đầu/nộp Quiz live khi cần (đáp án trống cho điểm0), kiểm danh sách/quyền/khóa đáp án và lưu response đã loại credential tại hồ sơ 08.01.

Lượt đầu đặt nhầm expected201 cho start attempt; hợp đồng trả200. Đã dừng hỏi, được người giao việc cho sửa và kiểm lại17/17 đạt. Log gốc/approval giữ ở [hồ sơ](../../../../../evidence/stabilization/STAB-08/STAB-08.01/run-01/report.md). Trình duyệt trong chat kiểm các vai trò, filter, F5 và đúng item; log từng thao tác trong browser-checks.json và các file AX, không suy UI từ API.

Khi chạy lại phải mở lượt evidence mới và kiểm thời hạn fixture; không ghi đè bằng chứng lịch sử. Source snapshot và SHA tại từng lượt để đối chiếu code lúc kiểm. Script hiện đóng băng đường dẫn lượt nguồn để truy nguyên; cần chọn đường dẫn mới trước lần kiểm tiếp theo.

## Assignments và mạng chậm

- `api_client.py` chỉ nhận runtime DB thử `learnclass_stab08_20261210`/backend18091. Mật khẩu/JWT nằm ngoài Git, log loại toàn bộ body đăng nhập và header Authorization.
- `verify_assignments.py` đối chiếu danh sách/quyền/trạng thái, ownSubmission và grade0/8. Đổi điểm chỉ với fileVersion nhận khi tải đúng file và sau Deadline. Các output cố định là lượt nguồn đã chốt; không chạy lại ghi đè.
- `processing_fixture.py` giữ tạm đúng hàng Assignment thử, gửi upload thật rồi chờ file control giải phóng; tự kết thúc sau120giây. Server phải báo Processing rồi Submitted, không gán trạng thái bằng SQL. Control/fixture cũ đã dùng xong; cần lượt/fixture mới để chạy lại.
- `network_proxy.mjs` là proxy local19091→18091, chỉ cho phép điều khiển GET classes/quizzes/assignments. Có thể tạo503 hoặc giữ request/phản hồi thật; không tạo dữ liệu nghiệp vụ giả. Log chỉ method/path/status/size/timing, không credential. `proxy_control.py` chọn tag riêng cho từng tình huống để đếm request.
- `membership_fixture.py` chỉ cho Student fixture không có hoạt động join/remove lớp A qua API; dùng tag mới để giữ log. Tái hiện403 từ backend thật bằng giữ request trước khi chuyển tiếp, gỡ membership rồi giải phóng. Không dùng503 để giả mất quyền.

Lượt08.03 đã tắt proxy và đưa frontend15191 về backend18091. Không bật lại fault controls khi người dùng test tay. [Báo cáo08.03](../../../../../evidence/stabilization/STAB-08/STAB-08.03/run-01/report.md) có37 quan sát browser,20 phép đo và log gốc; không nhận QA-02 từ số đo local.

### Tái kiểm bằng browser trong chat

1. Dựng môi trường/fixture mới, kiểm tên DB/cổng và lưu hiện trạng trước sửa. Không dùng tài khoản/ngữ liệu người dùng. Tạo Teacher A/B, Student, Student0lớp và Teacher7lớp riêng; published/draft/status theo các TC GLOBAL trong bộ test.
2. Với từng trang, đo tải mới All classes(1+C), đổi bộ lọc khi đã có class list(1), F5 một lớp(2),0lớp(1),7lớp(8). Ghi tag/request/timing thực tế; không suy hiệu năng dữ liệu lớn từ7lớp rỗng.
3. Gây503 một lớp rồi Retry: có Error/tên lớp lỗi và giữ kết quả thành công, chỉ thêm một request cho lớp lỗi, không nhân đôi item. Gây lỗi GET classes: không giả Empty, Retry gọi API thật.
4. Giữ phản hồi A thật ở proxy, đổi filter B, đợi B hiển thị rồi giải phóng A; kiểm B giữ nguyên. Lặp cả Quiz/Assignment. Ghi Loading và phản hồi bị hủy/bỏ qua; không reload để che mất race.
5. Giữ phản hồi của Student A, đăng xuất/đăng nhập C, mở global cho C rồi giải phóng A; không lộ tên bài/trạng thái/điểm của A. Lặp Quiz→Student0lớp và Assignment→Teacher B.
6. Dùng join/remove thật để tạo403 trong lúc tải, kiểm GET classes lại, bỏ lớp/bộ lọc đã mất quyền; xác nhận0lớp sau gỡ. Cuối lượt tắt proxy, mở lại đường trực tiếp, kiểm browser/HTTP, lưu báo cáo/Word và cập nhật CURRENT.
