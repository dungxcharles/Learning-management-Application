# STAB-07.01 — Bốn mục sidebar và route

GATE-STAB-07-01 đạt:51/51 quan sát browser cho Teacher/Student, build thành công. Sidebar có Notifications, Classes, Quizzes, Assignments đúng thứ tự; Classes mặc định và active trong lớp. Các trang chưa nối dữ liệu hiện thông báo chờ, không dùng mock.

Codex; feat/stabilization-navigation, HEAD827bc51 và diff local; bắt đầu 2026-12-10T01:46:09.839841+07:00; kết thúc kiểm 2026-12-10T01:51:09.599401+07:00; QA localhost15190/backend18090/DBriêng15436.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

Thực hiện bước07.01 theo spec§3 và GATE-STAB-07-01, đối chứng TC-STAB-NAV-01 ở mức shell. Kiểm cả Teacher/Student bằng chuột và bàn phím, mặc định/active trong lớp và bốn route. Chưa nghiệm thu nội dung Global hoặc Notifications; chưa nhận AC-NAV-01 toàn luồng.

## 2. Hiện trạng trước sửa

Đã xác minh bản thử15190 trả200, backend18090 unauth trả401, nguồn ứng dụng chưa có diff trước bước. Sidebar cũ có Home/Classes/Documents/Quizzes/Results và Profile/Sign out ở footer. Notifications và Assignments chưa đăng ký route, đi đến404; Quizzes toàn cục dùng overviewService nhập mockDb.

Dùng s06_ta (Teacher) và s06_s1 (Student) trên DBfixture đãmigrate của STAB-06; không thay grade/file/metadata. Originlocalhost tách phiên127.0.0.1 của người dùng. Ảnh lấy trước thay đổi, không chụp hồi tố.

## 3. Thay đổi thực hiện

Layout.jsx: bốn liên kết theo thứ tự đã duyệt, brand vềClasses; active và aria-current=page cho route được chọn, Classes active trong /classes/*; bỏ footer cũ. Gỡ NotificationBell khỏi shell để không gọi dịch vụ mock trên header.

routes.jsx: đăng ký /notifications và /assignments dưới RequireAuth, Quizzes cùng dùng PendingFeaturePage; component mới có tiêu đề/trạng thái chờ rõ ràng và đường về Classes. Các trang trong lớp không đổi. View profile hiện vẫn là link header; account menu và logout được thực hiện ở07.03.

Không đổi backend/API/schema hoặc cài dependency. Ba redirectURL cũ thuộc bước07.02, chưa được chốt tại bước này.

## 4. Đối chiếu ảnh trước–sau

Cùng fixture, HEAD và viewport1105×840 cho từng cặp. Ảnh trong lớp chủ yếu đối chiếu sidebar/tab; logAX giữ trạng thái thực tế. Hai vai trò đều đã mở và kiểm đủ bốn route; ảnh global minh họa Student, expected/actual Teacher có trong log.

![Trước — Teacher, sidebar cũ và Profile/Sign out ở footer. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:46:29+07:00.](before-teacher.jpg)

![Sau — Teacher, đúng bốn mục và Classes mặc định. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:49:37+07:00.](after-teacher.jpg)

![Trước — Student trong lớp, sidebar cũ. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:46:41+07:00.](before-student-class.jpg)

![Sau — Student trong lớp, Classes được chọn; bốn tab lớp giữ nguyên. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:49:11+07:00.](after-student-class.jpg)

![Trước — URL Notifications chưa có, trả404. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:46:58+07:00.](before-notifications.jpg)

![Sau — Notifications mở trang chờ rõ ràng. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:48:47+07:00.](after-notifications.jpg)

![Trước — URL Assignments chưa có, trả404. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:46:59+07:00.](before-assignments.jpg)

![Sau — Assignments mở trang chờ rõ ràng. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:48:48+07:00.](after-assignments.jpg)

![Trước — Quizzes toàn cục gọi overviewService mock. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:46:47+07:00.](before-quizzes.jpg)

![Sau — Quizzes hiện trạng thái chờ, không dùng dữ liệu mock. Browser1105×840; ảnh gốc ghi lúc 2026-12-10T01:48:48+07:00.](after-quizzes.jpg)

## 5. Kiểm thử và kết quả

Tổngbrowser51/51, không có fail/skipped. Các log expected/actual ghi từng kiểm và timestamp; không dùng kết quả build để suy ra hành vi UI. Không chạy fullbackend vì không có thay đổi backend.

| Nhóm kiểm thực tế | Expected và Actual | Đạt |

|---|---|---|

| Sidebar/default/active/footer,2vai trò | Đúng4mục/thứ tự; login→Classes; activeClasses; không cònfooter. | 8/8 |

| Click bốn mục và active,2vai trò | Notifications/Classes/Quizzes/Assignments đúngroute; mỗi route activeđúng. | 16/16 |

| Ba trang chờ,2vai trò | Đúng tiêu đề và trạng thái chưa sẵn sàng; không404/mock. | 6/6 |

| Tab/Shift+Tab/Enter,2vai trò | Focus quaClasses→Quizzes→Assignments; quayNotifications; Entermởđúng4route. | 16/16 |

| Trong lớp,2vai trò | Classesactive; Student4tab,Teacher6tab đúngquyền. | 4/4 |

| Header | Không còn nút/panelNotificationBellmock. | 1/1 |

| Build vàdiff | npm runbuild thành công; gitdiff--check sạch. | Đạt |

## 6. Kết luận và tiếp tục

GATE-STAB-07-01 đạt trong phạm vi shell; taskSTAB-07 hiện1/4GATE. Toàn đợt30/59GATE,8/20ACgiữ nguyên. Không nhận hoàn tất trang Global/Notifications trước task08/11/12.

Không có chặn. Giữ bản thử và server người dùng, ảnh/log cũ; không commit/push. Tiếp tục07.02 sau khi Word của07.01 đã render/xem từng trang và gửi trong chat. Trong bước07.01 đã dùng trangLogin công khai để kiểm hai tài khoản thử; nghiệm thu Sign out/đổi tài khoản và vô hiệuJWT ở07.03.

[Plan STAB-07 và GATE01](../../../../../plans/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[Expected bắt buộc GATE01](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[51expected/actual, timestamp browser](browser-results.json)

[Nguồn/runtime trước kiểm](before.json)

[Nguồn/kết quả sau kiểm](after.json)

[Build frontend thực tế](frontend-build.txt)

[Diff mã nguồn](source.diff)

[UI gốc after-assignments.ax.txt](after-assignments.ax.txt)

[UI gốc after-notifications.ax.txt](after-notifications.ax.txt)

[UI gốc after-quizzes.ax.txt](after-quizzes.ax.txt)

[UI gốc after-student-class.ax.txt](after-student-class.ax.txt)

[UI gốc after-student.ax.txt](after-student.ax.txt)

[UI gốc after-teacher-class.ax.txt](after-teacher-class.ax.txt)

[UI gốc after-teacher.ax.txt](after-teacher.ax.txt)

[UI gốc before-assignments.ax.txt](before-assignments.ax.txt)

[UI gốc before-notifications.ax.txt](before-notifications.ax.txt)

[UI gốc before-quizzes.ax.txt](before-quizzes.ax.txt)

[UI gốc before-student-class.ax.txt](before-student-class.ax.txt)

[UI gốc before-student.ax.txt](before-student.ax.txt)

[UI gốc before-teacher-class.ax.txt](before-teacher-class.ax.txt)

[UI gốc before-teacher.ax.txt](before-teacher.ax.txt)

Kiểm Word: đã xem 12/12 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
