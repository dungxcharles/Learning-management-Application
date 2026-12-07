# Baseline trước sửa — STAB-01.04 / run-01

Ghi nhận từ browser local thật ngày07/12/2026; báo cáo hoàn thiện 2026-12-07 20:41 (UTC+07:00). Nhánh `feat/stabilization-navigation`, HEAD `e556efb26bc053382edc2e1c10de9619c04d2c7c`. Không sửa code.

| Mã | Điều kiện và thao tác | Actual / giới hạn | Ảnh gốc |
|---|---|---|---|
| B01 | TA, username đúng + mật khẩu sai → submit → chờ redirect | Tái hiện: form Login bị làm rỗng, không còn thông báo lỗi. Ảnh after-submit chỉ là trạng thái đang xử lý; kết quả cuối là after-redirect. | [B01-before-submit.jpg](B01-before-submit.jpg) · [B01-after-redirect.jpg](B01-after-redirect.jpg) |
| B02 | Đăng ký username stab01_ta đã có, các trường khác hợp lệ | Tái hiện: báo “Tên đăng nhập đã tồn tại” bằng tiếng Việt. Không thêm User. | [B02-before-register.jpg](B02-before-register.jpg) · [B02-after-register.jpg](B02-after-register.jpg) |
| B03 | TA → Classes → Create Class | Tái hiện: nhãn/nút trong form bị trống. Chỉ mở và hủy, không tạo lớp ngoài fixture. | [B03-create-class.jpg](B03-create-class.jpg) |
| B04 | TA → Main Class → Documents → Upload | Tái hiện: heading/Title/Description thiếu chữ. Edit chưa kiểm riêng vì menu bị cắt ở B05. | [B04-upload-form.jpg](B04-upload-form.jpg) |
| B05 | TA → lớp có đúng 1 Document → mở menu | Tái hiện: menu bị cắt bởi vùng bảng, chỉ Download nhìn thấy. Chưa kiểm mọi biến thể keyboard/scroll/Student/2-nhiều dòng của task sửa. | [B05-before-menu.jpg](B05-before-menu.jpg) · [B05-after-menu.jpg](B05-after-menu.jpg) |
| B06 | S1 → Classes, tên dài 150 ký tự, viewport CSS 768 | Tái hiện ở 768: title right=1292.23 vượt card right=720; title rộng1178.23, không có title tooltip. Ở desktop đã thấy ellipsis; không suy mọi kích thước đều lỗi. | [B06-classes-1105.jpg](B06-classes-1105.jpg) · [B06-student-768-verified.jpg](B06-student-768-verified.jpg) |
| B08 | TA → Quizzes toàn cục rồi Quizzes trong Main Class | Tái hiện: toàn cục trống/filter chỉ All classes, trong lớp có Draft và Published thật. Hai ảnh là đối chiếu hai route, không phải sửa trước–sau. | [B08-global-quizzes.jpg](B08-global-quizzes.jpg) · [B08-class-quizzes-real.jpg](B08-class-quizzes-real.jpg) |
| B11 | TA → Main Class → Stream khi đã có Document/Quiz Published/Assignment | Tái hiện: No posts yet dù dữ liệu lớp thật đã có. | [B11-stream-with-real-data.jpg](B11-stream-with-real-data.jpg) |
| B12 | TA → Assignments → New assignment | Tái hiện: hai ô ngày/giờ chưa có tên truy cập riêng, không chỉ rõ GMT+7 trên form. Chưa kiểm Edit/round-trip của task sửa. | [B12-assignment-deadline.jpg](B12-assignment-deadline.jpg) |
| B13 | TA → Assignment closed → Submissions, filename PDF dài, viewport CSS768/1105/1920 | Tái hiện: filename/nút tải lấn vùng Submitted at/Score/Feedback/Save. Dùng các ảnh fullpage làm bằng chứng chính; tải bytes qua API đúng cả3 file, chưa chứng nhận mouse/keyboard/focus của TC sửa. | [B13-fullpage-768.jpg](B13-fullpage-768.jpg) · [B13-fullpage-1920.jpg](B13-fullpage-1920.jpg) |

NAV/Notifications: sidebar hiện Home/Classes/Documents/Quizzes/Results, Profile/Sign out ở cuối; header Teacher có panel Notifications rỗng. Chưa có sidebar Notifications/Classes/Quizzes/Assignments như spec. [Ảnh](NAV-notifications-before.jpg), [AX Classes](teacher-classes.ax.txt).

B13 có thêm [1105](B13-fullpage-1105.jpg), [metadata CSS viewport](B13-viewport-metadata.json). Các ảnh `B13-submissions-*` là lịch sử lần chụp có crop/bitmap không khớp viewport yêu cầu, không dùng làm bằng chứng kích thước chính. Ảnh B06 bitmap753×882 được chụp khi CSS viewport768; không đổi nhãn thành bitmap768. [Manifest ảnh gốc](../../image-manifest.json) ghi kích thước thật, hash và thời gian sửa file (không coi thời gian sửa file là đồng hồ server).

Đây là khảo sát lỗi trước sửa, không phải kết quả đạt của AC sản phẩm. Các lần mở modal chỉ có một ảnh hiện trạng; không tạo ảnh sau sửa vì chưa sửa. Chưa chạy đầy đủ mọi TC AUTH/UI/NAV/NOTI hoặc 20 AC. B07/B09/B10 nằm ngoài đợt, không tính đã sửa.
