# STAB-07.02 — URL cũ và nội dung trong lớp

GATE-STAB-07-02 đạt:33/33 kiểm browser,22/22 kiểmAPI và build thành công. /home,/documents,/results chuyển vềClasses sau đăng nhập; khách vẫn quaLogin. Tài liệu,Quiz,Assignment,kết quả và quyền trong lớp giữ nguyên.

Codex; feat/stabilization-navigation, HEAD827bc51 và diff local; bắt đầu2026-12-10T01:53:21.689206+07:00; kết thúc kiểm2026-12-10T02:02:57.526177+07:00; QA localhost15190 và guest.localhost15190; backend18090/DBthử15436.

[Báo cáo Word](report.docx).

## 1. Mục tiêu và phạm vi

Thực hiện07.02/GATE-STAB-07-02 theo TC-STAB-NAV-02 và spec§3.3. Chuyển baURLtoàn cục cũ dướiRequireAuth vềClasses; bảo toàn URL/tab trong lớp và quyền tài liệu/bài/kết quả. Không đổiAPI hoặc xóa dữ liệu để bỏ menu. Bước07.01 đã bàn giaoWord trước khi bắt đầu07.02.

## 2. Hiện trạng trước sửa

Sau07.01, sidebar đã đúng bốn mục nhưng /home,/documents,/results vẫn mở các component cũ. Đã chụp cảTeacher vàStudentSNEW ở baURL trước khi sửa routes. Khách guest.localhost là origin thử riêng, không có phiên; /home đưa tớiLogin.

Fixture dùng s06_ta, s06_s1 có điểm0/Quizattempt1, s06_snew chưa chấm và s06_sx ngoài lớp trênDBthử. Giữ phiên127.0.0.1 của người dùng; không reset/reseed/migrate hoặc thaygrade/file.

## 3. Thay đổi thực hiện

Chỉ sửa routes.jsx trong bước này: thay HomePage,OverviewDocumentsPage,ResultsPage bằng Navigate to=/classes với replace, vẫn đặt dướiRequireAuth. Bỏ importcomponent toàn cục cũ không còn dùng. Route /classes/:id/*, component trong lớp, API/service download giữ nguyên từnghash.

Ghi chú quan sát: hai probe dùng chuỗi AX có một khoảng trắng không khớp định dạng UI có khoảng trắng quanh dấu hai chấm/dấu gạch. Giữ nguyên hai logprobe ban đầu; kiểm lại đầy đủ bằng giá trị điểm0/chưa chấm sau chuẩn hóa khoảng trắng, không sửaứngdụng hoặc expected nghiệp vụ.

Một lần chuyểnURL ngay sau nhấnSignIn đã xảy ra trước khi Login hoàn tất, vẫn cònSNEW; đã kiểm tên tài khoản đang hiển thị, loginS1 lại và chờClasses rồi mới kiểm kết quả. Những lần login tiếp theo đều chờURL hoàn tất; không kết luận đây là lỗi cacheứngdụng.

## 4. Đối chiếu ảnh trước–sau

Cùng vai trò/fixture trong từng cặp; ảnh phiên chính1105×840, ảnh tabguest1280×720; Teacher vàSNEW mỗi người có baảnhURL cũ trước, mộtảnhClasses đại diện kết quả sau. Ảnh sau riêng từngURL vàAXđầy đủ vẫn giữ cạnhreport; bảngbrowser ghi đủ sáutrường hợp đãlogin và batrường hợpguest.

Các màn hình trong lớp được kiểm riêng bằng browser vàAPI, không suy quyền từ ảnhredirect. Ảnh/log thực tế của tài liệu,Quiz,kết quả,bài nộp,403/404 có trong liên kết cuối báo cáo.

![Trước — Teacher mở/home: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:45+07:00.](before-teacher-home.jpg)

![Trước — Teacher mở/documents: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:46+07:00.](before-teacher-documents.jpg)

![Trước — Teacher mở/results: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:47+07:00.](before-teacher-results.jpg)

![Sau — Teacher mở/results được đưa vềClasses. /home và/documents cũng cùng kết quả theo log từngURL. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T02:00:01+07:00.](after-teacher-results.jpg)

![Trước — Student SNEW mở/home: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:49+07:00.](before-student-home.jpg)

![Trước — Student SNEW mở/documents: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:50+07:00.](before-student-documents.jpg)

![Trước — Student SNEW mở/results: vẫn còn trang toàn cục cũ. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:54:51+07:00.](before-student-results.jpg)

![Sau — Student SNEW mở/results được đưa vềClasses. /home và/documents cũng cùng kết quả theo log từngURL. Ảnh gốc1105×840px; ảnh gốc ghi lúc 2026-12-10T01:55:57+07:00.](after-student-results.jpg)

![Trước — khách mở/home đã được đưa tớiLogin. Ảnh gốc1280×720px; ảnh gốc ghi lúc 2026-12-10T01:55:15+07:00.](before-guest.jpg)

![Sau — khách mở baURLcũ vẫn quaauthguard tớiLogin. Ảnh gốc1280×720px; ảnh gốc ghi lúc 2026-12-10T01:56:01+07:00.](after-guest.jpg)

## 5. Kiểm thử và kết quả

Tổngbrowser33/33 vàAPI22/22 đều đạt; hai probe định dạng công cụ được lưu riêng, không ghi đè log gốc. QuizResultStudent hiển thị điểm0 của fixture; Teacher đọc đúngattempts06_s1. Không sửa dữ liệu để làm đẹp kết quả. Không chạy fullbackend trong bướcfrontend này.

| Nhóm kiểm | Expected và Actual | Đạt |

|---|---|---|

| RedirectTeacher/Student | Sáu lần mởURLcũ vềClasses; danh sách đúng lớp vànút theo vai trò. | 12/12 |

| Guest vàauthguard | BaURL→Login; không có dữ liệu lớp riêng. | 6/6 |

| Nội dung trong lớp | Student:document,Quiz,chưachấm,kết quảQuiz,điểm0; Teacher:Quiz,kết quả,document,Submissions; tảifileSHAkhớp. | 10/10 |

| 403/404/giữphiên | SXkhông được vàoDocuments/Quizzes/Assignments; lớp999999→404;403giữphiên. | 5/5 |

| APIđộc lập | 4login; quyềnTeacher/S1;fileHTTP/bytes;SX/SNEW403;404/401đúng. | 22/22 |

| Build và bảo toàn source | Build thành công; component vàservice trong lớp khớp nguồn trước bước. | Đạt |

## 6. Kết luận và tiếp tục

GATE-STAB-07-02 đạt; task07 hiện2/4GATE, toàn đợt31/59GATE. AC-NAV-02 được đối chứng, chốt mức task sau hồi quy07.04; sốAC hiện giữ8/20.

Không có lỗi ứng dụng/chặn nghiệm thu trong phạm vi bước02. Giữ dịch vụ/testfixture và hồ sơ cũ; chưacommit/push. Render/xem từng trangWord và gửi trongchat, sau đó tiếp tục07.03 menu tài khoản. Các trangGlobal/Notifications vẫn ở phạm vi chờ08/11/12.

[GATE02 và expected](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[33expected/actual browser](browser-results.json)

[22expected/actual API](api-results.json)

[Nguồn/runtime trước sửa](before.json)

[Bảo toàn component/service trong lớp](source-preservation.json)

[Build thực tế](frontend-build.txt)

[Diff nguồn](source.diff)

[Download thật: bytes/hash](download-document.json)

[Hai chuỗi dò AX sai khoảng trắng, bản gốc1](observation-probe-initial.json)

[Hai chuỗi dò AX sai khoảng trắng, bản gốc2](observation-probe-zero.json)

[Tổng kết browser và chờ login hoàn tất](browser-summary.json)

[Trong lớp internal-student-assignment](internal-student-assignment.jpg)

[Trong lớp internal-student-document](internal-student-document.jpg)

[Trong lớp internal-student-quiz](internal-student-quiz.jpg)

[Trong lớp internal-student-result](internal-student-result.jpg)

[Trong lớp internal-student-zero](internal-student-zero.jpg)

[Trong lớp internal-teacher-document](internal-teacher-document.jpg)

[Trong lớp internal-teacher-results](internal-teacher-results.jpg)

[Trong lớp internal-teacher-submissions](internal-teacher-submissions.jpg)

[Quyền outside-assignments.ax](outside-assignments.ax.txt)

[Quyền outside-documents.ax](outside-documents.ax.txt)

[Quyền outside-quizzes.ax](outside-quizzes.ax.txt)

[404 lớp không tồn tại](missing-class.jpg)

[Kết quả Quiz Student thực tế](internal-student-result.ax.txt)

[Kết quả Quiz Teacher thực tế](internal-teacher-results.ax.txt)

[Bài nộp điểm0 thực tế](internal-student-zero.ax.txt)

Kiểm Word: đã xem 12/12 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
