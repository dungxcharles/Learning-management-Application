# STAB-06.04 / run-03 — Kiểm lại bằng trình duyệt và chốt STAB-06

Kết quả: 23/23 kiểm browser đạt, 4/4 file tải thật khớp SHA-256. STAB-06 đủ 4/4 GATE trong phạm vi thiết kế hợp đồng, migration và harness. Lượt này kiểm lại trên ứng dụng thật; không sửa mã nghiệp vụ.

Codex | Bắt đầu 2026-12-10T01:02:17.142672+07:00 | Hoàn tất kiểm 2026-12-10T01:28:36.773561+07:00 (UTC+07:00) | feat/stabilization-navigation / 827bc51 | QA localhost:15190 → backend18090 → PostgreSQL15436.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

Theo yêu cầu dùng browser kiểm lại rồi kết luận hoàn thành hay chưa. Phạm vi: đọc dữ liệu cũ sau migration, phân biệt điểm 0/chưa chấm, tải file, F5, đổi tài khoản và quyền truy cập của Teacher, Student trong/ngoài lớp và khách. Áp dụng GATE-STAB-06-01..04 theo plan; không cộng các quan sát browser thành AC mới.

Các mốc thiết kế 06.01 (9 mục), 06.02 (11 mục và 4 nhóm quyết định đã duyệt), migration/ORM và harness đã có kết quả cùng nguồn. Notifications producer/API/UI và DATA-02 toàn luồng thuộc STAB-10/11/12; giao diện Global/Stream thuộc STAB-08/09.

## 2. Hiện trạng trước kiểm

Login trả 200, API chưa đăng nhập trả 401. Dùng origin localhost để tách phiên 127.0.0.1 của người dùng; viewport 1105×840. Fixture lớp STAB06 Source Contract, assignment2; s06_s1 có điểm0, s06_snew chưa chấm; s06_ta là Teacher, s06_sx chỉ thuộc lớp ngoài. Mật khẩu/JWT không đưa vào hồ sơ.

before.json ghi hai dòng bài nộp, bốn hash file, HEAD và diff trước kiểm; original-user-db-before.json ghi fingerprint11 bảng của DB người dùng. Ảnh Trước là trạng thái thật trước F5 hoặc trước mở URL ngoài quyền, không phải ảnh lỗi trước sửa.

## 3. Thực hiện và thay đổi

Lần lượt đăng nhập S1 → đọc/tải/F5 → đăng xuất; SNEW → đọc/tải/F5 → đăng xuất; Teacher → View Submissions/F5/Documents/tải → đăng xuất; SX → lớp thuộc quyền/URL ngoài quyền/Go to Home → đăng xuất; khách → URL lớp riêng. Bốn lần tải dùng sự kiện download thật của browser, đọc bytes file đã tải và đối chiếu SHA-256.

Không sửa grade, feedback, bài nộp hoặc tài liệu; không áp lại migration/seed/reset. Chỉ thêm ảnh, log, báo cáo và cập nhật chỉ mục/CURRENT. Logout thay token_version của tài khoản fixture theo hợp đồng; dữ liệu nghiệp vụ vẫn giữ nguyên.

Ghi chú công cụ: ban đầu bộ chờ Teacher dùng nhãn thẻ lớp của Student nên không khớp; đã đọc đầy đủ cây UI và chọn nhãn thực có Created/Code của Teacher. Đây là điều chỉnh locator quan sát, không phải sửa ứng dụng hoặc bỏ qua kết quả lỗi nghiệp vụ.

## 4. Ảnh trước–sau và kết quả UI

Cùng HEAD và fixture cho từng cặp. Browser được đặt viewport1105×840; hai ảnh S1 được công cụ lưu1090×829, các ảnh còn lại1105×840. Kích thước hai ảnh trong mỗi cặp khớp nhau; giữ nguyên ảnh gốc. Sau F5, ứng dụng về danh sách; đã bấm mở lại chi tiết/Submissions rồi mới đối chiếu. Ảnh Teacher ở vị trí cuộn ngang hiển thị điểm; nhận xét và trạng thái disabled được ghi trực tiếp trong AX/expected-actual đi kèm.

Các cặp dưới đây bao phủ S1, SNEW, Teacher và SX; ảnh cuối xác nhận khách. Không có thay đổi bố cục hoặc bugfix trong lượt này.

![Trước F5 — Student S1, điểm 0 và dữ liệu cũ. Ảnh gốc ghi lúc 2026-12-10T01:03:34+07:00; ảnh 1090×829 px; HEAD 827bc51.](before.jpg)

![Sau F5 và mở lại chi tiết — Student S1, dữ liệu giữ nguyên. Ảnh gốc ghi lúc 2026-12-10T01:08:44+07:00; ảnh 1090×829 px; HEAD 827bc51.](after.jpg)

![Trước F5 — Student SNEW, bài chưa chấm và file riêng. Ảnh gốc ghi lúc 2026-12-10T01:09:31+07:00; ảnh 1105×840 px; HEAD 827bc51.](snew-before.jpg)

![Sau F5 — Student SNEW vẫn chưa chấm, không lẫn điểm S1. Ảnh gốc ghi lúc 2026-12-10T01:16:45+07:00; ảnh 1105×840 px; HEAD 827bc51.](snew-after.jpg)

![Trước F5 — Teacher xem hai bài nộp, điểm 0 và ô chưa chấm. Ảnh gốc ghi lúc 2026-12-10T01:18:13+07:00; ảnh 1105×840 px; HEAD 827bc51.](teacher-before.jpg)

![Sau F5 — Teacher mở lại Submissions, các giá trị giữ nguyên. Ảnh gốc ghi lúc 2026-12-10T01:18:14+07:00; ảnh 1105×840 px; HEAD 827bc51.](teacher-after.jpg)

![Trước mở URL trực tiếp — SX chỉ thấy lớp thuộc quyền. Ảnh gốc ghi lúc 2026-12-10T01:20:51+07:00; ảnh 1105×840 px; HEAD 827bc51.](outside-before.jpg)

![Sau mở URL lớp ngoài quyền — 403 Access Forbidden. Ảnh gốc ghi lúc 2026-12-10T01:21:56+07:00; ảnh 1105×840 px; HEAD 827bc51.](outside-after.jpg)

![Sau đăng xuất — khách mở URL lớp riêng được đưa tới Login. Ảnh gốc ghi lúc 2026-12-10T01:21:58+07:00; ảnh 1105×840 px; HEAD 827bc51.](guest-login.jpg)

## 5. Bảng kiểm và kết quả thực tế

23 mục dưới đây đều đã thao tác trên browser, expected=actual; chi tiết gốc và timestamp giữ trong browser-results.json.

| Mục / mã quan sát | Expected và Actual đã khớp | Kết quả |

|---|---|---|

| 1. S1 đăng nhập<br>S1-LOGIN | Student vào đúng lớp thử. | Đạt |

| 2. S1 đọc bài đã chấm<br>S1-READ-ZERO-FEEDBACK-FILES | Điểm 0.00, nhận xét Giữ điểm 0, đề và bài nộp đúng. | Đạt |

| 3. S1 tải đề<br>S1-DOWNLOAD-ATTACHMENT | Đề bài cũ.txt tải thật; SHA-256 khớp file gốc. | Đạt |

| 4. S1 F5<br>S1-RELOAD-PRESERVES-DATA | Mở lại chi tiết: điểm 0, nhận xét và file giữ nguyên. | Đạt |

| 5. S1 tải bài nộp<br>S1-DOWNLOAD-SUBMISSION | Bài điểm không.txt tải thật; SHA-256 khớp. | Đạt |

| 6. S1 đăng xuất<br>S1-LOGOUT | Quay về Login. | Đạt |

| 7. SNEW đăng nhập<br>SNEW-LOGIN | Vào bằng tài khoản Student chưa chấm. | Đạt |

| 8. SNEW và tách tài khoản<br>SNEW-UNGRADED-AND-ACCOUNT-ISOLATION | Điểm là —, đúng Chưa chấm.txt; không hiện bài/điểm S1. | Đạt |

| 9. SNEW F5<br>SNEW-RELOAD-PRESERVES-NULL | Điểm vẫn chưa chấm, file vẫn đúng. | Đạt |

| 10. SNEW tải bài nộp<br>SNEW-DOWNLOAD-OWN-SUBMISSION | Chưa chấm.txt tải thật; SHA-256 khớp. | Đạt |

| 11. SNEW đăng xuất<br>SNEW-LOGOUT | Quay về Login. | Đạt |

| 12. Teacher đăng nhập<br>TEACHER-LOGIN | Có lớp và các thao tác Teacher. | Đạt |

| 13. Teacher đọc bài nộp<br>TEACHER-ROWS-AND-VALUES | Hai Student: S1=0.00, SNEW=trống; nhận xét S1 đúng. | Đạt |

| 14. Teacher khóa Save Grade<br>TEACHER-DOWNLOAD-GUARD | Cả hai nút lưu bị khóa trước khi tải bài tương ứng. | Đạt |

| 15. Teacher F5<br>TEACHER-RELOAD-VALUES | Mở lại Submissions: 0.00 và ô trống vẫn phân biệt đúng. | Đạt |

| 16. Teacher đọc tài liệu<br>TEACHER-DOCUMENT-READBACK | Documents hiện tài liệu đã có sau migration. | Đạt |

| 17. Teacher tải tài liệu<br>TEACHER-DOWNLOAD-DOCUMENT | stab06-source.txt tải thật; SHA-256 khớp. | Đạt |

| 18. Teacher đăng xuất<br>TEACHER-LOGOUT | Quay về Login. | Đạt |

| 19. Student ngoài lớp<br>OUTSIDE-LOGIN-CLASS-LIST | Chỉ thấy lớp riêng; lớp Source Contract không hiện. | Đạt |

| 20. URL trực tiếp ngoài quyền<br>OUTSIDE-DIRECT-CLASS-403 | Đến /403, Access Forbidden; không lộ nội dung lớp. | Đạt |

| 21. 403 giữ phiên<br>OUTSIDE-403-KEEPS-SESSION | Go to Home trở lại danh sách lớp của SX, không bị logout. | Đạt |

| 22. SX đăng xuất<br>OUTSIDE-LOGOUT | Quay về Login. | Đạt |

| 23. Khách vào URL riêng<br>GUEST-DIRECT-CLASS-LOGIN | Được chuyển tới Login, không thấy dữ liệu lớp. | Đạt |

| Phép kiểm | Kết quả |

|---|---|

| Nguồn/build để dùng lại hồi quy | 173 file backend, 101 file frontend, 5 file schema/harness/hợp đồng và JAR khớp hash; diff app rỗng. |

| Hồi quy có sẵn, không chạy lại | Backend299/299; frontend69/69 và build; migration22/22; ORM/API21/21; composition6/6; SQL/restart/persistence60/60. |

| Dữ liệu sau browser | Hai bài nộp giữ điểm/feedback/tên file; bốn file storage giữ SHA; fingerprint11 bảng DB người dùng không đổi. |

| Tài nguyên cuối lượt | Bản thử15190/18090/15436 giữ chạy; bản người dùng15174/18080/5433 giữ nguyên. HTTPfrontend200 và APIunauth401 ở cả hai. QA đã logout/đóng tab/reset viewport. |

## 6. Kết luận, chặn và tiếp tục

Chốt kỹ thuật: STAB-06 hoàn thành, đủ 4/4 GATE và lượt browser23/23 đạt. Không còn kiểm bắt buộc thiếu trong phạm vi STAB-06. Báo cáo Word của lượt này được render headless và kiểm từng trang trước khi bàn giao; kết quả/hash ở document-validation.json.

Toàn đợt vẫn29/59 kiểm theo plan và8/20AC sản phẩm; chưa nhận nghiệm thu Notifications/Global/Stream. Lượt này chưa triển khai STAB-07, chưa commit/push. Giữ tất cả lịch sử run cũ, file thử và dịch vụ cho người dùng test tay.

Next action: bàn giao kết luận và Word trong chat; chờ được giao STAB-07. Không yêu cầu người dùng duyệt lại các quyết định đã có.

[23 expected/actual và thời điểm thực tế](browser-results.json)

[Trước kiểm browser](before.json)

[Sau kiểm, dữ liệu và runtime](after.json)

[Chứng minh nguồn/build để dùng lại hồi quy](reuse-proof.json)

[Ảnh gốc: thời điểm, kích thước, hash](image-manifest.json)

[Tóm tắt thao tác browser](browser-summary.json)

[Tải thật: attachment](download-attachment.json)

[Tải thật: s1-submission](download-s1-submission.json)

[Tải thật: snew](download-snew.json)

[Tải thật: document](download-document.json)

[UI gốc s1-before.ax.txt](s1-before.ax.txt)

[UI gốc s1-reload.ax.txt](s1-reload.ax.txt)

[UI gốc snew-before.ax.txt](snew-before.ax.txt)

[UI gốc snew-after.ax.txt](snew-after.ax.txt)

[UI gốc teacher-before.ax.txt](teacher-before.ax.txt)

[UI gốc teacher-after.ax.txt](teacher-after.ax.txt)

[UI gốc outside-before.ax.txt](outside-before.ax.txt)

[UI gốc outside-after.ax.txt](outside-after.ax.txt)

[UI gốc guest-login.ax.txt](guest-login.ax.txt)

[06.03: hồi quy và migration đã đạt](../../STAB-06.03/run-04/report.md)

[06.04: 60 phép kiểm SQL/restart/persistence](../run-02/report.md)

[Bốn GATE đã kiểm](../run-02/handoff-validation.json)

[Plan và phạm vi STAB-06](../../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md)

Kiểm Word: đã xem 13/13 trang bản cuối, [hash/trang/ảnh/link](document-validation.json).

[Chốt 4/4 GATE và lượt browser](handoff-validation.json). [Ghi chú công cụ đóng gói](tool-execution-notes.json); không có lỗi kiểm ứng dụng trong23mục.
