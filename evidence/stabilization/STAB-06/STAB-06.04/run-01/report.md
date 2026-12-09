# STAB-06.04 — Ràng buộc và restart

2026-12-09T19:36:02.225721+07:00, Codex. Nhánh feat/stabilization-navigation; HEAD7e8fccf, mốc06.03 đã push GitLab trước06.04. Lượt run-01, container/DB riêng, PostgreSQL16 UTF8, loopback15434; app thử18089. SourceJava/UI giữ nguyên.

[Word](report.docx), [kiểm trang/hash](document-validation.json).

## 1. Mục tiêu và phạm vi

GATE-STAB-06-04, TC-STAB-DATA-02 phần dữ liệu và review AC-NOTI-01..06. Kiểm transaction/identity/recipient/readAt/cutoff bền vững và bàn giao các kiểm tích hợp10/11/12. Đây là harness SQL trênDB thật, chưa nghiệm thu producer/endpoint/UI Notifications.

## 2. Hiện trạng trước

06.03 đã Đạt và push commit7e8fccf trước khi bắt đầu. Tạo container riêng có labelSTAB-06.04; chỉ bind127.0.0.1:15434. Canonical14bảng, cutoffNULL,0event/0notification; fixtureTeacher/S1/S2, hai Document cùng tên và hai Submission chưa chấm. Ảnh/query trước test đã lưu. App15186/18086 vàDocker5434 giữ nguyên.

## 3. Các bước đã xử lý

Viết và chạy47kiểmSQL: activationrollback/writeonce, gradeNULL→0→8→0/legacyrevision1, uniqueness, hai nguồn cùngscore/time/filename, hai connection cạnh tranh cùngidentity, rollbackPublish/grade và constraintnegative.

Kiểm readAtmột mục/COALESCE/idempotent và lọc recipient trongSQL. Lưu snapshot có9event,11recipient,1read; áp lại canonical không reset cutoff/readAt. Không coi patternSQL là endpointauthorization đã đạt.

Khởi động backend3lần vàrestartDBriêng một lần.9kiểmkhởi lạiĐạt; chạy4kiểm persistence sau cùngĐạt, toàn bộsnapshot trước–sau khớp, triggerwriteonce vẫn chặn reset.

Rà8mục authorization và lập matrix13TC để10/11/12kiểm runtime. Chụp ảnh sau; dừngapp/container/viewer thử, giữdata/volume vàappngười dùng. Tạo Word, render/xem từng trang vàcậpnhậtCURRENT/results/evidence.

## 4. Kết quả sau và ảnh

![Trước, GATE06-04: outputDB riêng14bảng, cutoffNULL/0event/0noti vàfixture. Browser trong chat, chưa chạy harness; metadata ảnh/viewport trongimage-manifest.json.](before.jpg)

Trước, GATE06-04: outputDB riêng14bảng, cutoffNULL/0event/0noti vàfixture. Browser trong chat, chưa chạy harness; metadata ảnh/viewport trongimage-manifest.json.

![Sau, GATE06-04:60/60 kiểmĐạt, mốcUTCcutoff/readAt giữ nguyên quaapp/DBrestart. Đây là ảnhoutputtest thật; không phải màn hình Notifications đã triển khai. Giữbitmap gốc.](after.jpg)

Sau, GATE06-04:60/60 kiểmĐạt, mốcUTCcutoff/readAt giữ nguyên quaapp/DBrestart. Đây là ảnhoutputtest thật; không phải màn hình Notifications đã triển khai. Giữbitmap gốc.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|SQL47/47|Rollback khôngđểevent/recipient; uniquePK/businessidentity/event-recipient;0→8→0 khônggộp, constraintnegativeđúngSQLSTATE.|Đạt|
|Cạnh tranh|Hai connection cùngidentity:1commit,1unique-reject; chỉ1event/recipient được giữ. Không chứngnhận racebusinessjoin/Publish.|Đạt|
|Read/cutoff|Một mụcđãđọc, mục khácgiữunread; timestampđọc đầu giữ nguyên, cutoffwriteonce vàcanonicalreapplykhôngreset.|Đạt|
|Restart9/9|3lầnstartbackend và1DBrestart thật; PID/postmastertime thayđổi, toàn bộsnapshot giữ nguyên.|Đạt|
|Persist4/4|Sau restart vẫn9event/11recipient/1read, snapshotkhớp vàresetcutoff bị chặn.|Đạt|
|Authorization|8mục review hợpđồng, matrix13TC rõ phầnchưa kiểm ở10/11/12; SQLkhôngthayAPI/producer.|Đạt thiết kế|
|Phạm vi/Git|06.03 đã push7e8fccf trước04;04chỉtest/docs, localchưa commit/push. App/DBngườidùnggiữ nguyên.|Đã đối chiếu|

Tổng60/60kiểm tựđộngĐạt:47SQL +9restart +4persistencerecheck. Mỗi kiểm cóexpected/actual vàSQL/loggốc;8reviewdesign khôngcộngthànhTCsảnphẩm. Trạngtháithử9event/11noti/1read làfixture, khôngphải dữliệungườidùng.

Chưa chạy TCNotifications trọnluồng, producer/API/UI hoặc fullsuiteBE/FE tại04. Grade/file/deadline vàrecipient/targetguard phảikiểm quaAPIthật ở10/11/12. Không tăng8/20ACsảnphẩm từharness.

### Từng kiểm đã thực hiện

|Mã|Expected/actual|Kết quả|
|---|---|---|
|INITIAL-INACTIVE-EMPTY|1 / t / 0 / 0|Đạt|
|ACTIVATION-ROLLBACK|t|Đạt|
|ACTIVATED-ONCE|True|Đạt|
|SAME-CUTOFF-UPDATE-OK|2026-12-09 12:23:28.762605+00|Đạt|
|CUTOFF-RESET|True|Đạt|
|CUTOFF-CHANGE|True|Đạt|
|STATE-DELETE|True|Đạt|
|STATE-TRUNCATE|True|Đạt|
|STATE-ID|True|Đạt|
|FIRST-NULL-TO-ZERO|0.00 / 1|Đạt|
|UPDATE-ZERO-TO-EIGHT|8.00 / 2|Đạt|
|UPDATE-EIGHT-TO-ZERO|0.00 / 3|Đạt|
|GRADE-CYCLE-THREE-EVENTS|1:0.00,2:8.00,3:0.00|Đạt|
|INDEPENDENT-SAME-SCORE-SAME-TIME|2 / 1 / 1|Đạt|
|SAME-FILENAME-TWO-EVENTS|2 / 4|Đạt|
|DUPLICATE-EVENT-PK|True|Đạt|
|DUPLICATE-BUSINESS-IDENTITY|True|Đạt|
|DUPLICATE-EVENT-RECIPIENT|True|Đạt|
|SAME-SCORE-FEEDBACK-NO-EVENT|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|SAME-SCORE-NO-REVISION|3|Đạt|
|PUBLISH-ROLLBACK|DRAFT / t / 0|Đạt|
|PUBLISH-ROLLBACK-NO-NOTI|0|Đạt|
|GRADE-ROLLBACK|0.00 / 3 / 0|Đạt|
|GRADE-ROLLBACK-NO-NOTI|0|Đạt|
|LEGACY-GRADED-REVISION-ONE|8.00 / 1|Đạt|
|SAME-GRADE-EVENT-REJECT|True|Đạt|
|FIRST-GRADE-BEFORE-NONNULL|True|Đạt|
|GRADE-OUT-OF-RANGE|True|Đạt|
|UNKNOWN-TYPE|True|Đạt|
|TARGET-TYPE-MISMATCH|True|Đạt|
|TARGET-ID-MISMATCH|True|Đạt|
|EVENT-ZERO-REVISION|True|Đạt|
|SUBMISSION-NEGATIVE-REVISION|True|Đạt|
|DRAFT-PUBLISH-TIME-REJECT|True|Đạt|
|UNKNOWN-RECIPIENT-FK|True|Đạt|
|CLASS-DELETE-RETAINS-HISTORY|t / 1|Đạt|
|RESOURCE-DELETE-RETAINS-HISTORY|1 / 2|Đạt|
|CONCURRENT-IDENTITY-ONE-COMMIT|1|Đạt|
|CONCURRENT-IDENTITY-UNIQUE-REJECT|1|Đạt|
|CONCURRENT-ONE-EVENT-RECIPIENT|1 / 1|Đạt|
|READ-IDEMPOTENT-FIRST-TIMESTAMP|2026-12-09 12:24:36.198127+00|Đạt|
|READ-ONLY-ONE-ITEM|1|Đạt|
|READ-ACCOUNT-SCOPE-PATTERN|0|Đạt|
|SECOND-ACCOUNT-UNREAD|3|Đạt|
|FINAL-COUNTS|9 / 11 / 1|Đạt|
|CANONICAL-REAPPLY-OK|0|Đạt|
|CANONICAL-REAPPLY-NO-CUTOFF-READ-RESET|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|APP-1-READY-ORM|True|Đạt|
|APP-1-CUTOFF-READ-UNCHANGED|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|APP-2-READY-ORM|True|Đạt|
|APP-2-CUTOFF-READ-UNCHANGED|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|APP-RESTART-NEW-PROCESS|True|Đạt|
|DB-RESTART-NEW-POSTMASTER|True|Đạt|
|DB-RESTART-CUTOFF-READ-UNCHANGED|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|APP-3-READY-ORM|True|Đạt|
|APP-3-CUTOFF-READ-UNCHANGED|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|RESTART-STATE-EVENT-READAT|SnapshotJSON/giátrị đầyđủkhớp; xemloggốc theomã.|Đạt|
|RESTART-WRITEONCE-STILL-ENFORCED|True|Đạt|
|RESTART-CUTOFF-RESET-REJECT|True|Đạt|
|RESTART-ROW-COUNTS|9 / 11 / 1|Đạt|


[47kiểmSQL](harness-results.json) · [9kiểmrestart](restart-results.json) · [4kiểmpersist](persistence-results.json) · [SQLgốc](sql-operations-cases.json) · [Snapshottrước](persistence-before.json) · [Snapshotsau](persistence-after.json) · [Authorization/matrix](authorization-review.md) · [GitLab03](git-publication.json) · [Runtimecuối](runtime-final.json) · [Báocáokỹthuật](report.md) ·

## 6. Kết luận và tiếp tục

GATE06-04 Đạt kỹthuật; chốt toànSTAB-06 ở4/4GATE khi đủWord/ảnh/log/bàn giao vàCURRENT/results được cậpnhật. Toànđợt29/59GATE thiết kế/setup/triển khai,8/20ACgiữ nguyên.

06.03 đã commit/push7e8fccf theo yêu cầu trước04. Phần04 hiệnlocal, chưacommit/push. Chưa bắtđầuSTAB-07; việc kếtiếp là chờngười giao việcreview/giao chặngNavigation.

Ứngdụng15186/18086 vàdatabaseDocker5434/Windows5432 giữchạy. Harnesscontainerđãdừng,volume/DB/file/logđốichứng giữlại; app18089/test03/viewerđãdừng vàtabviewerđóng. KhôngmigrateDBngườidùng hoặcbậttínhnăngNotifications trênbản họđangdùng.
