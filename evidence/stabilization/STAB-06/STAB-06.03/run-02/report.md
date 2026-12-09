# STAB-06.03 — Kiểm lại migration

2026-12-09T19:12:15.361667+07:00, Codex. Nhánh feat/stabilization-navigation; HEAD8dd8d3c và diff schema/V001/harness. Run-02, DBclean/legacy/guard_20261209_r2 riêng, UTF8. App thử18087/18088/15188; app cũ15186/18086 giữ nguyên.

[Word](report.docx), [kiểm trang/hash](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-06-03, TC-STAB-DATA-01 phần DB: hai đường tạo sạch/nâng cấp legacy bảo toàn dữ liệu, quan hệ và file, Hibernate validate thành công, ứng dụng đọc lại. Người giao việc cho phép sửa comparator newline và tiếp06.04 nếu đạt; sau đó yêu cầu commit/push06.03 trước06.04.

## 2. Hiện trạng trước

Run-01 dừng ở15/16 do CRLF/LF trong mã hàm. Lượt mới tạo3DBUTF8, clean0bảng, legacy/guard11bảng, cùng fixture6User/3Class/2Quiz/2Assignment/2Submission, các quan hệ và4file. Lưu snapshot/ảnh trước; giữ run-01 vàDB lỗi.

## 3. Các bước đã xử lý

Chỉ chuẩn hóa CRLF→LF trong function source của phép so sánh; lưu catalog gốc, giữ kiểm tên/logic/cột/type/default/constraint/index/trigger. Schema/V001 không đổi để né lỗi.

Áp canonical vàV001 trênDBmới; chạy đủ22kiểm, gồm gửi lại migration, sai kiểu và lỗi DDL giữa chừng với rollback nguyên tử. Dữ liệu11bảng vàSHA4file khớp trước–sau.

Khởi động2backend với Hibernate validate vàsql.init=never; kiểm21mục ORM/API/file,0/null, quyền403 và4downloadSHA. Chạy6testmapping có sẵn trênDBSQL-init riêng.

Browser thật đăng nhậpStudent quafrontend15188, mở lớp/bài cũ và xác nhận0.00/10, feedback/file; logout, lưu ảnh/AX. Tạo báo cáo, kiểm từng trang, cập nhậtCURRENT/results/evidence rồi commit/push trước06.04.

## 4. Kết quả sau và ảnh

![Trước, GATE06-03/run-02: comparator chưa sửa,DBmới chưa migrate; snapshot/fixture và quyền xử lý đã lưu. Browser trong chat.](before.jpg)

Trước, GATE06-03/run-02: comparator chưa sửa,DBmới chưa migrate; snapshot/fixture và quyền xử lý đã lưu. Browser trong chat.

![Sau:22/22migration,21/21ORM/API/file Đạt trênDBmới. Đây là output kiểm thực, không phải UI Notifications.](after.jpg)

Sau:22/22migration,21/21ORM/API/file Đạt trênDBmới. Đây là output kiểm thực, không phải UI Notifications.

![Đối chứng bổ sung: StudentS1 trênDBlegacy nâng cấp, bài Assignment giữ0.00/10 và feedback/file cũ. ẢnhUI không thay cho kiểmDB/guard/rollback.](browser-legacy-zero.jpg)

Đối chứng bổ sung: StudentS1 trênDBlegacy nâng cấp, bài Assignment giữ0.00/10 và feedback/file cũ. ẢnhUI không thay cho kiểmDB/guard/rollback.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|Migration|22/22; clean/legacy14bảng;NULLPublish/revision0/cutoffNULL; catalog khớp sau normalize chỉ newline.|Đạt|
|Bảo toàn|Mọi giá trị/fullrowhash11bảng,FK vàSHA4file khớp trước–sau migration.|Đạt|
|Failure paths|Replay/wrongtype/lateDDLerror đều bị từ chối và rollback đúng; không bỏ test.|Đạt|
|ORM/API|21/21 gồm2backend validate,login/readback,0/null,ngoài lớp403 và4fileAPI khớpSHA.|Đạt|
|Spring init|6/6testmapping hiện có; schema function được SpringSQL-init đọc vàJPAvalidate.|Đạt|
|Browser|Student đọc đúng bài,0.00/10/feedback/file sau migration,đãlogout.|Đạt|
|Ranh giới|Chưaproducer/API/UI Notifications, chưafullBE/FE; khôngmigrateDB người dùng.|Đã đối chiếu|

22/22 migration,21/21ORM/API,6/6mapping và1luồngbrowserĐạt. RuntimeJar giữJava/DTObaseline, SHA D54C4FCB…881; JPA validate ánh xạ hiện có, trường/schema mới kiểm bằngcatalog. Không nhậnAC global/Stream/Notifications từ bước này.

Maven offline thiếu gói test nên chưa chạy; bổ sung đúng gói rồi6/6Đạt. Probe đọc log đầu gõ sai hoa/thường tênapp, đã đối chiếu source/log và sửa probe, giữ kết quảgốc. Không sửaexpected/logic/schema.

### Từng phép kiểm thực tế

|Mã|Kết quả|
|---|---|
|UTF8|Đạt|
|CLEAN-APPLY|Đạt|
|LEGACY-APPLY|Đạt|
|CLEAN-TABLES|Đạt|
|CLEAN-INACTIVE|Đạt|
|CLEAN-NULL-PUBLISH|Đạt|
|CLEAN-PUBLISH-NO-DEFAULT|Đạt|
|LEGACY-TABLES|Đạt|
|LEGACY-INACTIVE|Đạt|
|LEGACY-NULL-PUBLISH|Đạt|
|LEGACY-PUBLISH-NO-DEFAULT|Đạt|
|LEGACY-ROW-VALUES|Đạt|
|LEGACY-ALL-COLUMNS|Đạt|
|LEGACY-FILES|Đạt|
|LEGACY-REVISIONS|Đạt|
|SCHEMA-EQUIVALENCE|Đạt|
|REPLAY-REJECT|Đạt|
|REPLAY-ATOMIC|Đạt|
|WRONG-TYPE-REJECT|Đạt|
|WRONG-TYPE-ATOMIC|Đạt|
|LATE-DDL-FAILURE-REJECT|Đạt|
|LATE-DDL-ALL-ROLLED-BACK|Đạt|
|clean-ORM-VALIDATE|Đạt|
|clean-AUTH-GUARD|Đạt|
|legacy-ORM-VALIDATE|Đạt|
|legacy-AUTH-GUARD|Đạt|
|CLEAN-REGISTER|Đạt|
|CLEAN-LOGIN|Đạt|
|CLEAN-CLASSES|Đạt|
|LEGACY-LOGIN-ta|Đạt|
|LEGACY-LOGIN-s1|Đạt|
|LEGACY-LOGIN-snew|Đạt|
|LEGACY-LOGIN-sx|Đạt|
|LEGACY-TEACHER-CLASSES|Đạt|
|LEGACY-STUDENT-ZERO|Đạt|
|LEGACY-STUDENT-NULL|Đạt|
|LEGACY-OUTSIDE-documents|Đạt|
|LEGACY-OUTSIDE-quizzes|Đạt|
|LEGACY-OUTSIDE-assignments|Đạt|
|LEGACY-FILE-9b8db923-1f84-4f2f-be57-b2cc07a90e18|Đạt|
|LEGACY-FILE-11111111-1111-4111-8111-111111111111.txt|Đạt|
|LEGACY-FILE-22222222-2222-4222-8222-222222222222.txt|Đạt|
|LEGACY-FILE-33333333-3333-4333-8333-333333333333.txt|Đạt|

[Migration22kiểm](migration-results.json) · [ORM/API21kiểm](orm-api-results.json) · [Mapping6kiểm](junit-summary.json) · [LogMaven](maven-log-sanitized.txt) · [Ghi chú công cụ](environment-notes.txt) · [Quyền xử lý](authorization.json) · [Báo cáo kỹ thuật](report.md) ·

## 6. Kết luận và tiếp tục

GATE06-03 Đạt khi đủ ảnh/log, Word đãrender/xem vàbàn giao. STAB-06 đạt3/4GATE; DATA-01 phầnDB Đạt, AC sản phẩm chưa tăng. Run-01 giữ đúng lịch sử lỗi.

Theo chỉ dẫn mới: commit vàpush phần đã hoàn tất đến06.03 trênnhánh hiện tại, giữ ghi chúlocalkhác vàWordlock; push thành công mới06.04. Đến06.04 chỉharnessDB rollback/identity/readAt/cutoff/restart vàđiểm nối10/12.
