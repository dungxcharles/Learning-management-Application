# Kịch bản đợt ổn định

[Ma trận AC](README.md) · [Nguồn kết quả mong đợi](../../stabilization/spec.md) · [Task](../../../plans/stabilization/README.md).

**43 TC bên dưới là kịch bản kiểm thử; trạng thái hiện hành xem [results](results.md).** TC-STAB-BASE-01 Đạt setup/khảo sát; AUTH-01..05 đã hồi quy Đạt ở STAB-02.04 trên cùng source/build. STAB-02 hoàn tất 4/4 GATE và đủ hồ sơ, AC-STAB-01/02 Đạt (2/20 AC). Các TC tính năng khác và 18 AC còn lại chưa nghiệm thu. Cột mong đợi là tiêu chí cần kiểm, không phải actual/PASS. API/migration mới được thiết kế ở STAB-06; dùng contract đã đối chiếu trước khi chuyển thành test code.

## 1. Baseline và dữ liệu

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-BASE-01 | Kiểm branch/HEAD/diff, PID/cổng/binary/DB thật. Chuẩn bị DB thử UTF-8, tài khoản/lớp/file riêng, build backend/frontend và proxy thử; tái hiện các lỗi B còn trong phạm vi. | Có identity/config và log kết nối đúng build; không đụng DB/server người dùng. Bảng trạng thái bug nền có tái hiện/không tái hiện/chưa kiểm kèm điều kiện. Gate setup không được ghi thành các bug đã PASS. |
| TC-STAB-DATA-01 | Trên DB thử sạch và bản sao fixture legacy, áp dụng migration Publish/Notification theo STAB-06; đối chiếu số bản ghi/quan hệ/file trước-sau, khởi động ORM validate. | Schema dùng được ở cả hai trường hợp, dữ liệu/quan hệ cũ giữ nguyên; legacy không biết giờ Publish không bị gán Deadline; DTO mới đáp ứng nguồn Stream. |
| TC-STAB-DATA-02 | Chốt identity/uniqueness/cutoff/read guard trong contract; thử rollback transaction, restart và sự kiện có cùng timestamp/score lặp. | Cutoff giữ bền qua restart, không có event giả từ rollback, uniqueness theo sự kiện/người nhận; không dùng score hoặc timestamp đơn độc để gộp các sự kiện khác nhau. Ghi cách kiểm trước task Notifications. |

## 2. Xác thực

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-AUTH-01 | Account thật; nhập đúng username/sai password rồi submit. | 401 AUTH_INVALID, không JWT; có lỗi chung tiếng Anh, username còn, hết loading, không điều hướng/reload mất lỗi. |
| TC-STAB-AUTH-02 | Nhập username không tồn tại và password bất kỳ hợp lệ. | Cùng thông báo chung như AUTH-01, không tiết lộ account tồn tại, không có phiên, form thử lại được. |
| TC-STAB-AUTH-03 | Sau AUTH-01, sửa thành credentials hợp lệ rồi submit. | Login thành công, hết lỗi cũ, tới Classes/vùng được phép theo luồng hiện hành, không bị interceptor chặn nhầm. |
| TC-STAB-AUTH-04 | Đang ở trang riêng, làm token hết hạn/vô hiệu rồi gọi API; độc lập thử API trả 403. | 401 phiên xóa session/private cache và về Login; 403 báo không có quyền nhưng không tự logout. Không biến lỗi phiên thành AUTH_INVALID trên form. |
| TC-STAB-AUTH-05 | Register trùng username có sẵn, thêm biến thể hoa/thường; trường khác hợp lệ. | 400 theo hợp đồng gốc, UI tiếng Anh đúng trường, giữ trường hợp lệ khác, không thêm User; validate trống/password mismatch vẫn đúng. |

## 3. Form, menu, tên dài và chấm bài

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-UI-01 | Teacher mở Create Class, đọc DOM/accessibility và dùng keyboard; tạo lớp hợp lệ. | Heading/nhãn/nút tiếng Anh đầy đủ, label đúng input, accessible name rõ, create thành công một lớp. |
| TC-STAB-UI-02 | Teacher mở Upload rồi Edit Document, kiểm label/heading, upload và sửa title không thay file. | Chữ/accessible name đúng cả hai modal; upload được, sửa metadata giữ bytes file cũ. |
| TC-STAB-UI-03 | New/Edit Assignment có Deadline lưu sẵn; dùng keyboard tới hai ô, lưu trường khác không đổi hạn; đọc lại API/DB fixture. | Ngày/giờ có tên riêng và GMT+7, thứ tự focus hợp lý; Deadline không đổi vì thêm nhãn hoặc round-trip. |
| TC-STAB-UI-04 | Teacher ở bảng một Document, bấm menu gần mép viewport rồi cuộn; lặp 2/nhiều dòng. | Menu đủ Download/Preview/Edit/Delete đúng quyền, không clip ở cả trên/dưới, bám nút hoặc đóng hợp lý khi cuộn; pointer bấm đúng lựa chọn. Không nghiệm thu Preview thật ở đây. |
| TC-STAB-UI-05 | Student mở menu cùng tài liệu, thao tác Arrow/Enter/Escape và focus; mở lớp 0 Document. | Chỉ hành động đọc/tải được phép, keyboard/Escape/focus đúng; lớp rỗng có Empty và không menu mồ côi. |
| TC-STAB-UI-06 | Tên lớp 150 ký tự và chuỗi liền dài hợp lệ; Teacher/Student ở 768/desktop, bấm Enter. | Không tràn/che thao tác/mã lớp, xem được tên đủ nếu rút gọn, vào đúng lớp; không đổi validation hoặc dữ liệu tên. |
| TC-STAB-UI-07 | Submission filename ≥111 ký tự hợp lệ; xem tại 768/1105/1920; click thực tế nút tải và Enter. | Tên/button không lấn Score/Feedback/Save, tên đủ truy cập được; tải đúng file hiện hành bằng chuột/keyboard, không focus nhầm Score. |
| TC-STAB-UI-08 | Assignment trước/sau hạn; tải file hiện hành rồi chấm 0→8; thử điểm -1/10.01/7.125 và Student/Teacher khác gọi API. | Khóa trước hạn, score/feedback hợp lệ lưu đúng và Student thấy bản mới; điểm sai 400, sai quyền 403; layout không bỏ qua gate. |
| TC-STAB-UI-09 | Dựng file đang xử lý, file đổi sau khi Teacher tải (stale 409), lỗi validation và lý do chưa có file. | Thông báo đọc được/không che vùng thao tác; chưa chấm khi pending/stale, tải lại đúng phiên bản mới theo AS-07/08; không đổi quyền hoặc dữ liệu điểm vì sửa CSS. |

## 4. Điều hướng và tài khoản

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-NAV-01 | Teacher/Student login, tab keyboard qua sidebar và mở từng mục; ở class detail và toàn cục. | Sidebar có đúng Notifications/Classes/Quizzes/Assignments theo thứ tự; không Home/Documents toàn cục/Results toàn cục hoặc Profile/Sign out ở chân sidebar. Notifications mở trang riêng, Quizzes/Assignments mở toàn cục. Active Classes khi ở trong lớp, active mục toàn cục khi ở trang tương ứng; mặc định Classes. Trang nghiệp vụ mới phải nối thật trước chốt toàn AC tại STAB-12. |
| TC-STAB-NAV-02 | Mở `/home`, `/documents`, `/results` khi đã/chưa login; mở trực tiếp file/bài/kết quả trong lớp. | Các route cũ không còn menu, đã login redirect Classes; chưa login qua auth guard. Routes trong lớp và 403/404 quyền gốc vẫn đúng; không xóa backend data để redirect. |
| TC-STAB-NAV-03 | Header account mở bằng chuột/keyboard; chọn View profile, sửa displayName và kiểm form đổi mật khẩu hiện có trên account thử. | Menu chỉ View profile/Sign out theo phạm vi, Profile/Password hoạt động như trước, không tự thêm Change account/dialog mới. |
| TC-STAB-NAV-04 | Sign out, thử JWT cũ gọi API riêng tư; login account khác, quay lại trang toàn cục/Notifications. | Token cũ bị từ chối, client session/cache riêng được xóa, về Login; account mới không thấy dữ liệu/account/read state cũ. |

## 5. Trang toàn cục

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-GLOBAL-01 | Teacher A có nhiều lớp với Quiz Draft/Published; Teacher B có lớp khác; mở Quizzes, filter và chọn item. | Chỉ lớp sở hữu, tên/lớp/Deadline/status thật, filter thật; đúng Quiz mở trong đúng lớp, F5 khớp trang lớp. |
| TC-STAB-GLOBAL-02 | Student có Quiz Published còn hạn/đã nộp và Quiz bị loại do joinedAt, thêm Draft và lớp ngoài quyền. | Quy tắc list/CL-06 như trong lớp, score/status server, không Draft/lớp ngoài quyền/đáp án kín trước thời điểm mở; link đúng item. |
| TC-STAB-GLOBAL-03 | Teacher mở Assignments với Draft/Published ở các lớp sở hữu và lớp Teacher khác. | Danh sách thật, filter lớp, title/deadline/status đúng, không lớp khác; link mở đúng bài, không nhóm trạng thái nâng cao. |
| TC-STAB-GLOBAL-04 | Student có bài Not Submitted/Processing/Submitted/Graded/Missing theo fixture hợp lệ, grade 0 rồi 8; mở toàn cục và F5. | Chỉ bài Published được phép, trạng thái/score cá nhân đúng như trong lớp; 0 khác null, sửa điểm cập nhật; không thống kê Teacher/Results toàn cục cũ. |
| TC-STAB-GLOBAL-05 | Tài khoản 0 lớp, nhiều lớp; mạng lỗi rồi Retry; làm chậm response A rồi đổi filter B/account C; ghi số request. | Empty chỉ khi thật sự rỗng, có Loading/Error/Retry, không fallback mock; response cũ không ghi đè B/C và không lẫn dữ liệu. Báo số request/điều kiện, không tự kết luận đạt QA-02. |

## 6. Stream

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-STREAM-01 | Lớp có Documents và Quiz/Assignment Draft/Published; mở Stream ở Teacher/Student. | Có nội dung thật được phép và link đúng item; Student không Draft; không No posts nếu có item hợp lệ. |
| TC-STAB-STREAM-02 | Quiz tạo cũ nhưng Publish sau tài liệu mới; Assignment Publish kế tiếp; F5. | Sắp theo giờ upload/Publish thực mới nhất trước, không dùng createdAt của Draft mới hay Deadline để giả giờ giao. |
| TC-STAB-STREAM-03 | Student ngoài lớp, Student bị loại theo quy tắc bài và user vừa mất quyền; đổi lớp khi request chậm. | Stream/link tuân theo cùng quyền hiện hành, không lộ nội dung hoặc response lớp trước; không thêm quyền Student. |
| TC-STAB-STREAM-04 | Legacy Published thiếu publishedAt có createdAt khác Deadline; dữ liệu mới có giờ Publish. | Legacy dùng fallback có nhãn Created, không suy đoán/ghi Published giả; bài mới dùng giờ thực. Sort ổn định theo contract; không composer/note/@tag. |

## 7. Notifications

| Mã TC | Chuẩn bị / thao tác | Kết quả mong đợi |
|---|---|---|
| TC-STAB-NOTI-01 | S1/S2 là thành viên, S3 ngoài lớp; sau cutoff Teacher upload Document thành công; rồi F5. | Một notification unread/sự kiện/người nhận đúng quyền, S3 không có; đọc từ server, không tự sinh lại mỗi lần xem. |
| TC-STAB-NOTI-02 | Tạo Draft Quiz/Assignment rồi Publish sau cutoff; độc lập thử Publish lỗi. | Draft/Publish lỗi không có notification, Publish thành công có đúng loại và target cho Student đúng phạm vi. |
| TC-STAB-NOTI-03 | Sau hạn, chấm submission chưa có điểm thành 0 rồi sửa 8 rồi 0 trên fixture hợp lệ. | Null→0 là chấm lần đầu; 0→8→0 là hai lần sửa khác nhau, mỗi sự kiện có notification riêng cho chủ bài; không gộp vì score quay lại 0. |
| TC-STAB-NOTI-04 | Lưu lại cùng score, chỉ sửa feedback; thử chấm sai/đang pending/stale. | Không notification khi score không đổi, feedback-only hoặc chấm thất bại; dữ liệu/409 theo AS vẫn đúng. |
| TC-STAB-NOTI-05 | Rollback transaction tạo tài liệu/Publish/chấm; replay hoặc xử lý đồng thời một identity sự kiện đã commit. | Rollback không để notification giả; một event commit có tối đa một notification/người nhận. Hai tài nguyên tạo độc lập vẫn là hai event, không dedup bằng filename. |
| TC-STAB-NOTI-06 | Có dữ liệu/sự kiện trước feature cutoff; bật tính năng, đọc/restart. Sửa điểm mới cho bài cũ sau cutoff. | Không backfill sự kiện cũ khi xem/restart; cutoff không reset. Sự kiện sửa điểm mới vẫn notify dù bài được tạo trước cutoff. |
| TC-STAB-NOTI-07 | Tạo Quiz Draft trước joinedAt của Snew; Publish sau khi Snew join. Thêm Document/sự kiện cũ trước join; thử biên joinedAt bằng thời điểm event kiểm soát. | Không tạo bù event trước join; event mới khi đã là thành viên và đúng quyền có notification, không dựa vào ngày tạo Draft để loại nhầm. |
| TC-STAB-NOTI-08 | S1 và S2 cùng lớp; chấm/sửa điểm bài S1, tạo tài liệu lớp B. | Chỉ S1 nhận điểm của mình, S2 không có; không thông báo nội dung ngoài quyền/lớp. |
| TC-STAB-NOTI-09 | S1 có hai unread; click một, F5 và logout/login; login S2 trên cùng trình duyệt. | Chỉ mục đã click thành read và giữ trên server; mục kia unread, S2 không thấy nội dung/read state S1. |
| TC-STAB-NOTI-10 | Click notification có target còn quyền; độc lập xóa Document hợp lệ hoặc mất tư cách lớp rồi mở lại. | Còn quyền mở đúng item; không còn thì thông báo phù hợp, không hiển thị dữ liệu cấm/không bypass download guard. |
| TC-STAB-NOTI-11 | Teacher mở Notifications; Student join, submit và replace hợp lệ; Teacher tự upload/Publish/chấm. | Teacher truy cập trang được nhưng empty; không event Teacher từ submit/replace/join/tự tạo, không panel mock hồi sinh các event này. |
| TC-STAB-NOTI-12 | Chưa login gọi list/read; S2 gọi mark-read/id của S1 và cố gửi recipientId khác phiên. | 401 chưa login, 403 ngoài quyền theo hợp đồng được chốt; không đọc hoặc đổi readAt của S1, người nhận lấy từ phiên server. |
| TC-STAB-NOTI-13 | Mở Notifications khi chậm/mất mạng/lỗi server, sau đó Retry; Teacher với danh sách rỗng hợp lệ. | Loading/Error có thể phân biệt Empty và Retry chạy thật; không lấy mock/khẳng định rỗng khi lỗi. Không yêu cầu realtime/email/push hoặc mark-all trong test này. |

## 8. Ghi kết quả

Trong evidence ghi từng TC hoặc tập biến thể thực sự chạy: source/build, DB/server thử, fixture/mốc thời gian, lệnh hoặc thao tác, expected/actual, trạng thái và đường dẫn log/ảnh. Không điền PASS trước khi chạy. Dừng task bị chặn theo AGENTS; giữ dữ liệu/server người dùng và chỉ dọn fixture có nhận diện.
