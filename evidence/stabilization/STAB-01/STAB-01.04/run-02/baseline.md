# Baseline đối chiếu — STAB-01.04 / run-02

Lượt kiểm lại run-02 ngày07/12/2026, cùng HEAD e556efb, source ứng dụng không đổi và JAR hash trùng. Fixture được kiểm lại28 API: ID/score/deadline/file giữ nguyên; bài đóng vẫn đóng, bài mở/Quiz vẫn trước hạn09/12. Các ảnh được dẫn từ run-01 là bằng chứng gốc được dùng lại theo quy chuẩn, không đổi nhãn thành ảnh mới hoặc ảnh sau sửa.

| Mục | Kiểm lại trực tiếp trong run-02 | Bằng chứng mới |
|---|---|---|
| B03 | Create Class vẫn thiếu chữ ở nhãn/nút; mở rồi Cancel | [Ảnh](B03-create-class.jpg), [DOM](B03.ax.txt) |
| B04 | Upload vẫn thiếu heading/nhãn Title/Description; mở rồi Cancel | [Ảnh modal đã hiển thị](B04-upload-settled.jpg), [DOM](B04.ax.txt) |
| B08 | Quizzes toàn cục rỗng, trong lớp có Draft/Published | [Toàn cục](B08-global.jpg), [Trong lớp](B08-class.jpg), [DOM lớp](B08-class.ax.txt) |
| B11 | Stream vẫn No posts yet khi API có dữ liệu lớp thật | [Ảnh](B11-stream.jpg), [DOM](B11.ax.txt) |
| B12 | Form vẫn thiếu tên riêng cho hai ô Deadline và GMT+7 | [Ảnh](B12-deadline.jpg), [DOM đủ cả2ô](B12.ax.txt) |
| NAV/Notifications | Menu cũ còn, panel Notifications empty | [Ảnh](NAV-notifications.jpg), [DOM](NAV.ax.txt) |
| B01/B02/B05/B06/B13 | Dùng lại kết quả tái hiện/ảnh gốc run-01 ở bảng dưới, cùng source/fixture, không tuyên bố chạy lại mọi thao tác | Xem từng hàng và giới hạn kiểm dưới đây |

Ảnh app mới ghi nhận viewport logic328×628, bitmap313×599; không dùng để nghiệm thu responsive768/1105/1920. Dùng lại bằng chứng responsive gốc B06/B13 tại768/1105/1920 có metadata tương ứng. B04-upload.jpg là lần chụp trước modal kịp hiện, giữ để truy vết; dùng B04-upload-settled.jpg cùng DOM làm kết quả cuối. Không tạo ảnh fix vì chưa sửa code.

Ảnh Classes TA trước/sau lượt kiểm: [trước](before-live-query.jpg), [sau](after-live-query.jpg); cùng màn hình/tài khoản/fixture, không thay đổi nghiệp vụ. [DOM/viewport trước](before-live-query.json), [sau](after-live-query.json).


Ghi nhận từ browser local thật ngày07/12/2026; báo cáo hoàn thiện 2026-12-07 20:41 (UTC+07:00). Nhánh `feat/stabilization-navigation`, HEAD `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Không sửa code.

| Mã | Điều kiện và thao tác | Actual / giới hạn | Ảnh gốc |
|---|---|---|---|
| B01 | TA, username đúng + mật khẩu sai → submit → chờ redirect | Tái hiện: form Login bị làm rỗng, không còn thông báo lỗi. Ảnh after-submit chỉ là trạng thái đang xử lý; kết quả cuối là after-redirect. | [B01-before-submit.jpg](../run-01/B01-before-submit.jpg) · [B01-after-redirect.jpg](../run-01/B01-after-redirect.jpg) |
| B02 | Đăng ký username stab01_ta đã có, các trường khác hợp lệ | Tái hiện: báo “Tên đăng nhập đã tồn tại” bằng tiếng Việt. Không thêm User. | [B02-before-register.jpg](../run-01/B02-before-register.jpg) · [B02-after-register.jpg](../run-01/B02-after-register.jpg) |
| B03 | TA → Classes → Create Class | Tái hiện: nhãn/nút trong form bị trống. Chỉ mở và hủy, không tạo lớp ngoài fixture. | [B03-create-class.jpg](../run-01/B03-create-class.jpg) |
| B04 | TA → Main Class → Documents → Upload | Tái hiện: heading/Title/Description thiếu chữ. Edit chưa kiểm riêng vì menu bị cắt ở B05. | [B04-upload-form.jpg](../run-01/B04-upload-form.jpg) |
| B05 | TA → lớp có đúng 1 Document → mở menu | Tái hiện: menu bị cắt bởi vùng bảng, chỉ Download nhìn thấy. Chưa kiểm mọi biến thể keyboard/scroll/Student/2-nhiều dòng của task sửa. | [B05-before-menu.jpg](../run-01/B05-before-menu.jpg) · [B05-after-menu.jpg](../run-01/B05-after-menu.jpg) |
| B06 | S1 → Classes, tên dài 150 ký tự, viewport CSS 768 | Tái hiện ở 768: title right=1292.23 vượt card right=720; title rộng1178.23, không có title tooltip. Ở desktop đã thấy ellipsis; không suy mọi kích thước đều lỗi. | [B06-classes-1105.jpg](../run-01/B06-classes-1105.jpg) · [B06-student-768-verified.jpg](../run-01/B06-student-768-verified.jpg) |
| B08 | TA → Quizzes toàn cục rồi Quizzes trong Main Class | Tái hiện: toàn cục trống/filter chỉ All classes, trong lớp có Draft và Published thật. Hai ảnh là đối chiếu hai route, không phải sửa trước–sau. | [B08-global-quizzes.jpg](../run-01/B08-global-quizzes.jpg) · [B08-class-quizzes-real.jpg](../run-01/B08-class-quizzes-real.jpg) |
| B11 | TA → Main Class → Stream khi đã có Document/Quiz Published/Assignment | Tái hiện: No posts yet dù dữ liệu lớp thật đã có. | [B11-stream-with-real-data.jpg](../run-01/B11-stream-with-real-data.jpg) |
| B12 | TA → Assignments → New assignment | Tái hiện: hai ô ngày/giờ chưa có tên truy cập riêng, không chỉ rõ GMT+7 trên form. Chưa kiểm Edit/round-trip của task sửa. | [B12-assignment-deadline.jpg](../run-01/B12-assignment-deadline.jpg) |
| B13 | TA → Assignment closed → Submissions, filename PDF dài, viewport CSS768/1105/1920 | Tái hiện: filename/nút tải lấn vùng Submitted at/Score/Feedback/Save. Dùng các ảnh fullpage làm bằng chứng chính; tải bytes qua API đúng cả3 file, chưa chứng nhận mouse/keyboard/focus của TC sửa. | [B13-fullpage-768.jpg](../run-01/B13-fullpage-768.jpg) · [B13-fullpage-1920.jpg](../run-01/B13-fullpage-1920.jpg) |

NAV/Notifications: sidebar hiện Home/Classes/Documents/Quizzes/Results, Profile/Sign out ở cuối; header Teacher có panel Notifications rỗng. Chưa có sidebar Notifications/Classes/Quizzes/Assignments như spec. [Ảnh](../run-01/NAV-notifications-before.jpg), [AX Classes](../run-01/teacher-classes.ax.txt).

B13 có thêm [1105](../run-01/B13-fullpage-1105.jpg), [metadata CSS viewport](../run-01/B13-viewport-metadata.json). Các ảnh `B13-submissions-*` là lịch sử lần chụp có crop/bitmap không khớp viewport yêu cầu, không dùng làm bằng chứng kích thước chính. Ảnh B06 bitmap753×882 được chụp khi CSS viewport768; không đổi nhãn thành bitmap768. [Manifest ảnh gốc](../run-01/../../image-manifest.json) ghi kích thước thật, hash và thời gian sửa file (không coi thời gian sửa file là đồng hồ server).

Đây là khảo sát lỗi trước sửa, không phải kết quả đạt của AC sản phẩm. Các lần mở modal chỉ có một ảnh hiện trạng; không tạo ảnh sau sửa vì chưa sửa. Chưa chạy đầy đủ mọi TC AUTH/UI/NAV/NOTI hoặc 20 AC. B07/B09/B10 nằm ngoài đợt, không tính đã sửa.
