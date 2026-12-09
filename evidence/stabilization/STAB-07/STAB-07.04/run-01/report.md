# STAB-07.04 — Hồi quy và chốt điều hướng

Đạt 120/120 kiểm browser, 37/37 API và dữ liệu, 69/69 test frontend cùng build. Không sửa mã ứng dụng trong lượt hồi quy; đủ 4/4 GATE của STAB-07 ở phạm vi shell.

Codex; run-01; bắt đầu 2026-12-10T02:50:01.295221+07:00; kết thúc kiểm ứng dụng 2026-12-10T03:06:12.216562+07:00; UTC+07:00. Nhánh feat/stabilization-navigation; HEAD 827bc5193f8a0dc7b0f8302ac03e0a353bd33a11 và diff local đã có.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-07-04 kiểm hồi quy khung điều hướng sau ba bước trước: Teacher/Student ở 768, 1105 và 1920 px; tên dài, tab lớp và quyền; chuyển tài khoản, cache phiên, URL cũ và không có chuông thông báo mock trên header. Đối chứng TC-STAB-NAV-01/04 ở mức shell và NFR-STAB-03/04.

Điều kiện vào: Word cuối 07.03/run-02 đã được kiểm 13/13 trang và gửi trong chat trước khi bắt đầu 04. Thao tác đổi mật khẩu do người dùng thực hiện đã được xác minh: JWT cũ 401, mật khẩu cũ 401, mật khẩu mới 200; 49/49 browser, 17/17 API và 9/9 Auth của 03 Đạt.

Nguồn: plan STAB-07, spec STAB v1.1 §3 và bộ test theo task. Bước 04 không sửa mã ứng dụng. Không nghiệm thu nội dung thật của Quizzes/Assignments toàn cục, Stream hoặc Notifications ở bước này.

## 2. Hiện trạng trước kiểm hồi quy

Frontend 15190 và backend 18090 đã sẵn sàng (frontend 200; users/me không JWT 401). DB thử learnclass_stab06_legacy_final_20261209 chạy qua Docker 15436. Môi trường người dùng 15174/18080/5433 được giữ nguyên.

Dùng đúng hai tài khoản tổng hợp Teacher id 8 và Student id 9. Qua API tạo lớp 5 STAB07 Shell Regression, cho Student id 9 tham gia; tạm đặt displayName mỗi người 100 ký tự. Các lớp 1..4 đã có trước bước 04 và không bị thay đổi. Lớp5 trống, vì vậy ba danh sách tài liệu/Quiz/Assignment phải trả mảng rỗng thật.

Ở từng vai trò/kích thước: vào lớp 5/Documents, mở Account menu, lưu ảnh và accessibility snapshot trước F5. Mong đợi bốn mục đúng thứ tự, Classes active, menu chỉ View profile/Sign out, không footer Profile/Sign out và không tràn ngang gốc. Những điều kiện này đã đúng trước F5; đây là bước hồi quy, không phải ảnh của lỗi mới.

## 3. Thao tác kiểm và bàn giao route

Giữ nguyên 102 file frontend/src so với mốc đầu 04. Chạy lại toàn bộ test frontend và build; thao tác trực tiếp trình duyệt để kiểm các tab, keyboard và phân quyền; F5 rồi lặp quan sát trên cùng fixture. Không đổi API, schema, dependency hoặc backend.

Sau kiểm, API đã khôi phục tên STAB07 Teacher Updated và STAB07 Student Updated. Giữ lớp 5 và tư cách thành viên để test tay, không xóa dữ liệu. Mật khẩu Teacher mới được giữ; Student vẫn dùng mật khẩu ban đầu.

Hai phép dò công cụ được lưu riêng: JSON.stringify nhầm thứ tự khóa của object thành khác giá trị; bộ so sánh được sửa sang so sánh sâu, vẫn giữ thứ tự array. Phép dò cuối đọc thuộc tính HTML value thiếu (null) thay vì DOM input.value; kiểm DOM xác nhận Username rỗng. Không sửa source hay expected của ứng dụng và không đưa hai phép dò này vào 120 case ứng dụng.

| Route / phần | Kết quả hiện tại | Bàn giao |

|---|---|---|

| /classes và /classes/:id/* | Danh sách lớp và các tab hiện có; Classes active. | Giữ các luồng tài liệu/bài/kết quả trong lớp. |

| /home, /documents, /results | Có phiên → /classes; khách → Login qua RequireAuth. | Đã kiểm hai vai trò và khách. |

| /profile và header | ProfilePage hiện có; AccountMenu có View profile, Sign out. | Đã sửa dependency effect ở 03 theo duyệt của người dùng. |

| /quizzes, /assignments | PendingFeaturePage; thông báo chưa có chức năng, không dữ liệu giả. | STAB-08 nối danh sách/dữ liệu thật. |

| /notifications | PendingFeaturePage; không mount NotificationBell mock trên header. | STAB-10/11 triển khai; STAB-12 kiểm tích hợp. |

| Stream trong lớp | Chỉ kiểm tab/route/quyền ở04. | Nội dung Stream thuộc STAB-09; chưa nhận PASS sản phẩm. |

## 4. Kết quả sau và ảnh đối chiếu

Sau F5, cả sáu tổ hợp vai trò/kích thước đều giữ tên dài và role đúng, Classes active, Documents được chọn, không tràn ngang gốc và menu nằm trong viewport. Teacher có thêm Members/Progress; Student chỉ có Stream/Documents/Quizzes/Assignments. Chuông thông báo mock không xuất hiện.

Các cặp dưới đây là trước/sau F5 trên cùng mã nguồn, lớp và tên thử. Viewport là window.innerWidth kiểm thực; kích thước JPEG ghi riêng vì vùng chụp có thể khác vùng cửa sổ. Thời gian là thời điểm lưu ảnh gốc. Ảnh 1920 cho ngữ cảnh toàn màn hình; có thể mở file gốc để phóng lớn, các giá trị đầy đủ nằm trong browser-results.json.

![Trước F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 768×840; ảnh gốc 753×824; lưu ảnh 10/12 02:58:20 UTC+7. Menu nằm trong màn hình, Classes active.](before-teacher-768.jpg)

![Sau F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 768×840; ảnh gốc 753×824; lưu ảnh 10/12 02:58:21 UTC+7. Menu nằm trong màn hình, Classes active.](after-teacher-768.jpg)

![Trước F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1105×840; ảnh gốc 1105×840; lưu ảnh 10/12 02:59:52 UTC+7. Menu nằm trong màn hình, Classes active.](before-teacher-1105.jpg)

![Sau F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1105×840; ảnh gốc 1105×840; lưu ảnh 10/12 02:59:53 UTC+7. Menu nằm trong màn hình, Classes active.](after-teacher-1105.jpg)

![Trước F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1920×840; ảnh gốc 1920×840; lưu ảnh 10/12 03:00:02 UTC+7. Menu nằm trong màn hình, Classes active.](before-teacher-1920.jpg)

![Sau F5; GATE-STAB-07-04; Teacher id 8, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1920×840; ảnh gốc 1920×840; lưu ảnh 10/12 03:00:02 UTC+7. Menu nằm trong màn hình, Classes active.](after-teacher-1920.jpg)

![Trước F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 768×840; ảnh gốc 753×824; lưu ảnh 10/12 03:00:54 UTC+7. Menu nằm trong màn hình, Classes active.](before-student-768.jpg)

![Sau F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 768×840; ảnh gốc 753×824; lưu ảnh 10/12 03:00:55 UTC+7. Menu nằm trong màn hình, Classes active.](after-student-768.jpg)

![Trước F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1105×840; ảnh gốc 1105×840; lưu ảnh 10/12 03:01:07 UTC+7. Menu nằm trong màn hình, Classes active.](before-student-1105.jpg)

![Sau F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1105×840; ảnh gốc 1105×840; lưu ảnh 10/12 03:01:08 UTC+7. Menu nằm trong màn hình, Classes active.](after-student-1105.jpg)

![Trước F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1920×840; ảnh gốc 1920×840; lưu ảnh 10/12 03:01:16 UTC+7. Menu nằm trong màn hình, Classes active.](before-student-1920.jpg)

![Sau F5; GATE-STAB-07-04; Student id 9, lớp 5 Documents, tên 100 ký tự; viewport yêu cầu 1920×840; ảnh gốc 1920×840; lưu ảnh 10/12 03:01:17 UTC+7. Menu nằm trong màn hình, Classes active.](after-student-1920.jpg)

## 5. Bảng test và kết quả thực tế

Tất cả biến thể bắt buộc của GATE04 đã chạy và Đạt; không có case ứng dụng bị bỏ hoặc skipped. Browser 120 mục và API/dữ liệu 37 mục là hai bộ kết quả riêng, không coi số request là số case.

69/69 test frontend Đạt, 0 fail, 0 skipped; npm run build Đạt, bundle index-B66MW0Au.js. Full suite backend không chạy lại trong 04 vì không có thay đổi backend; kết quả299/299 của STAB-06 là lịch sử riêng.

| Nhóm / thao tác | Expected và actual | Kết quả |

|---|---|---|

| 6 tổ hợp × trước/sau F5 | 12 objectcheck: width, name/title100, bốn mục/thứ tự/active, menu/footer/overflow/tab đúng. | 12/12 |

| Tab/quyền theo vai trò | 6 bộ quyền; 30 lần mở tab (Teacher 6, Student 4 ở 3 cỡ), đúng route/active/không overflow. | 36/36 |

| Route global và classlist | 18 lần mở ba trang chờ đúng nhãn/active;6 lần classlist chỉ chứa lớp 5. | 24/24 |

| Keyboard sidebar | Tab, Shift+Tab, Enter tới bốn mục ở6 tổ hợp, route/active đúng. | 24/24 |

| Đổi tài khoản hai chiều | Teacher→Student và ngược lại: đúng header/role và Profile của người hiện tại. | 4/4 |

| Legacy/403/404 | 6 redirect có phiên,6 route lớp sai quyền 403,2 GoHome giữ phiên,1 lớp thiếu404. | 15/15 |

| Khách và logout cuối | 4 route bảo vệ tới Login;1 logout cuối không header, Username rỗng. | 5/5 |

| Tổng browser | 120 mục với actual chi tiết và thời gian trong JSON. | 120/120 |

| Nhóm API / integrity | Expected và actual | Kết quả |

|---|---|---|

| Hai vai trò, 13 mục/người | Login/name/classlist/detail/joinCode/ba list rỗng/roster403 hoặc200/lớp sai quyền/restore tên/GETme đúng. | 26/26 |

| Bảo toàn dữ liệu/file | 14 bảng QA ngoài fixture,11 bảng DB gốc và 4 file gốc có SHA không đổi. | 3/3 |

| Nguồn và mock header | 102 file nguồn trùng mốc trước; backend diff rỗng; 4 kiểm import ở Layout/AccountMenu/Pending/routes Đạt. | 6/6 |

| Frontend test và build | 69 test, 0 fail/skip; build thành công. | 2/2 |

| Tổng API và integrity | 37 mục, không có mục chưa chạy. | 37/37 |

## 6. Kết luận và cách test tay

GATE-STAB-07-04 Đạt. Toàn STAB-07 đủ 4/4 GATE ở phạm vi khung điều hướng, URL cũ và tài khoản. AC-NAV-02/03 đủ bằng chứng; AC-NAV-01 và TC-NAV-01/04 toàn luồng còn chờ nội dung global/Notifications và tích hợp STAB-12. Tổng tiến độ đợt 33/59 GATE, 10/20 AC sản phẩm; hai con số có phạm vi khác nhau.

Test tay: mở http://localhost:15190/login, dùng tài khoản thử hiện hành lưu riêng ngoài repo. Bấm bốn mục sidebar bằng chuột và Tab/Enter; mở lớp STAB07 Shell Regression, chuyển từng tab; thu nhỏ cửa sổ và F5. Teacher phải thấy Members/Progress, Student không thấy. Ba trang toàn cục hiện thông báo chưa có chức năng là đúng phạm vi07.

Bấm tên/ảnh đại diện ở góc trên: kiểm View profile và Sign out; thử ArrowUp/Down/Home/End/Escape và trả focus. Trong Profile đổi tên rồi Save: tên phải đổi ngay trên header và giữ sau F5. Kiểm mật khẩu hiện hành khi cần, không dùng lại mật khẩu Teacher cũ. Logout rồi login vai trò khác: header/Profile/lớp phải là tài khoản mới.

Mở /home, /documents, /results khi đã login: phải về Classes; khi logout: phải vào Login. Lớp không có quyền phải 403 và GoHome giữ phiên; lớp không tồn tại 404. Đây là hướng dẫn lặp thủ công, không điền thay kết quả nghiệm thu của người dùng.

QA đã logout, reset viewport và đóng các tab tự tạo; các tab, dịch vụ và dữ liệu của người dùng giữ nguyên. Lớp5/join giữ để test; hai tên đã khôi phục. Không còn chặn kiểm thử bắt buộc của 07. Chưa commit/push và chưa triển khai 08; bàn giao báo cáo Word sau khi kiểm từng trang.

[Plan và phạm vi](../../../../../plans/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[GATE và expected](../../../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md)

[Spec STAB §3](../../../../../docs/stabilization/spec.md)

[Điều kiện vào và source hash](before.json)

[Bàn giao Word03 trước04](../../STAB-07.03/run-02/handoff-checkpoint.json)

[120 mục browser](browser-results.json)

[Tóm tắt browser và dọn phiên](browser-summary.json)

[37 mục API/dữ liệu](api-results.json)

[Log69 frontend tests](frontend-tests.txt)

[Log build](frontend-build.txt)

[Nguồn và dữ liệu cuối](source-and-data-final.json)

[Fixture mới](fixture-prepare.json)

[Tên đã khôi phục](fixture-restored.json)

[14 bảng trước](legacy-before.json)

[14 bảng sau](legacy-after.json)

[11 bảng DB gốc trước](original-user-db-before.json)

[Phép dò thứ tự khóa](observation-comparator-order.json)

[Phép dò DOM value](observation-empty-attribute.json)

[Ảnh403 Student](student-403.jpg)

[Ảnh403 Teacher](teacher-403.jpg)

[Ảnh404](missing-class-404.jpg)

[Khách qua authguard](guest-guard.jpg)

[Logout cuối](final-login.jpg)

[before-teacher-768 AX](before-teacher-768.ax.txt)

[after-teacher-768 AX](after-teacher-768.ax.txt)

[before-teacher-1105 AX](before-teacher-1105.ax.txt)

[after-teacher-1105 AX](after-teacher-1105.ax.txt)

[before-teacher-1920 AX](before-teacher-1920.ax.txt)

[after-teacher-1920 AX](after-teacher-1920.ax.txt)

[before-student-768 AX](before-student-768.ax.txt)

[after-student-768 AX](after-student-768.ax.txt)

[before-student-1105 AX](before-student-1105.ax.txt)

[after-student-1105 AX](after-student-1105.ax.txt)

[before-student-1920 AX](before-student-1920.ax.txt)

[after-student-1920 AX](after-student-1920.ax.txt)

Kiểm Word: đã xem 14/14 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).
