# STAB-06 — DB verification harness

Nguồn: [plan06](../../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), [gate06](../../03-du-lieu-api/stab-06-hop-dong-va-migration.md), API/ERD mụcSTAB-06.01/02. Hợp đồng4mục đã được người giao việc duyệt trongchat09/12/2026; [quyết định](../../../../../evidence/stabilization/STAB-06/STAB-06.02/run-02/approval.json).

## Trạng thái hiện tại

Đã kiểm lại đủ STAB-06 ngày10/12/2026. [06.03/run-04](../../../../../evidence/stabilization/STAB-06/STAB-06.03/run-04/report.md) đạt22migration/21ORM-API/299backend/69frontend cùngnguồn/6composition vàStudent0sauF5; Word5/5trang. [06.04/run-02](../../../../../evidence/stabilization/STAB-06/STAB-06.04/run-02/report.md) đạt60/60(47SQL+9restart+4persistence),Word6/6trang. Các script/hợp đồng/expected giữ nguyên; launcher chọn container riêng qua tham số helper và UTF-8 cho output. Lỗi console cuối sau22check được lưu nguyên, không áp lại migration để thay kết quả.

Lượt mới dùng containerlearnclass-stab06-harness-final-20261209,loopback15436 và5DBprefixđượcguard; không dùng DBngười dùng. Lượt harness đãdừng các worker riêng; app15190/18090 vàcontainer15436 được mởlại đểkiểm browser/testtay sauđó, dữliệu giữlại. Mốc06.03/04cũ đãpushtrênGitLab; hồsơkiểmlạimới đãpushtronggói07 trênfeat/stab07-complete tại4848f7c. Không nhậnACNotifications hoặcDATA-02trọnluồng từharness; xem matrix13TCbàn giao10/11/12.

## Phạm vi và cách vận hành

- `db_tools.py` chỉ nhận DB tên`learnclass_stab06_{clean,legacy,guard,harness}_*`; từ chối DBứngdụng/người dùng. PostgreSQL16 container hiện có; psql, không thêm dependencyPython/app.
- Chuẩn bị3DBUTF8riêng: clean0bảng, legacy11bảng có fixture hợp lệ vàfilesnapshot, guard11bảng trống. Không áp lênDB đangdùng. Không tựdrop/reset khi tênđãcó.
- `verify_migration.py` áp canonical schema trênclean, V001trênlegacy bằng `psql -X -v ON_ERROR_STOP=1 --single-transaction`. Kiểmrows/fullrowhash, quan hệ quaFK, SHAfile, nullablePublish/legacyrevision0/inactive state và tương đươngmetadata. Sau đó mới tới testreplay/baselinewrongtype/DDLlatefailure rollback.
- SQLV001 là one-time, không phải idempotentDDL: gửi lại phải bị từ chối và không đổiDB. Snapshot và ghiSQLSHA/DB/time vàoevidence. Canonicalschema dànhDBmới; không dùng nó nângDBlegacy. App giữsql.init.mode=never vàhibernate.validate, không tựmigrate.
- Các bước runtime ở10/12 phải bổ sung producer/JPA/DTO/API, authorization và concurrency. Schema không tự kiểm người nhậnStudent/cutoff/permissiontarget; harness06 không nhậnAC NotificationsĐạt.

Lệnh sau chỉ là hướng dẫn cho lượt mới được phép; chỉ chạy trênDB/lượtthửmới trongphạmviđượcgiao:

```powershell
python docs/tests/stabilization/harness/stab06/verify_migration.py `
  --clean learnclass_stab06_clean_NEW `
  --legacy learnclass_stab06_legacy_NEW `
  --guard learnclass_stab06_guard_NEW `
  --storage <fixture-storage> --evidence <new-run-directory>
```

DB/harnesskhácphiên phải đặt suffixmới, lưuđủbefore/after. Không lấy kết quảDBđãmigrate để giảbefore. Nếu testkhôngđạt, dừng vàhỏi; giữ kết quảgốc.

## Harness06.04 trên database/container riêng

`verify_constraints.py` chỉ nhận DBprefix`learnclass_stab06_harness_` vàcontainerprefix`learnclass-stab06-harness-`; không tựrestart dịchvụ hoặc auto tạofixture. Chuẩn bịcanonical14bảng,stateNULL/0event/0noti vàfixtureTeacher1,Student2/3,class1/2,Document1/2cùngtên,Quiz1Draft,Assignment1Published,Submission1/2chưachấm. Fixtureharness làSQLthử, khôngproducer/API đangchạy; khôngdùng tài khoản/dữliệungườidùng.

Lượt09/12dùngcontainer`learnclass-stab06-harness-20261209` cólabel`learnclass.task=STAB-06.04`, DB`learnclass_stab06_harness_20261209`, PostgreSQL16bindriêng127.0.0.1:15434. Appharness18089dùngjarbaseline,JPAvalidate/SQLinitnever. Restart chỉđúng dịchvụthuộclượt này; giữDocker5434 vàapp15186/18086.

```powershell
python -B docs/tests/stabilization/harness/stab06/verify_constraints.py `
  --db learnclass_stab06_harness_20261209 `
  --container learnclass-stab06-harness-20261209 `
  --phase cases --evidence <new-run-directory>

# Sau cases Đạt, lưucheckpoint/PID/cấu hình, xác minh ownership rồi
# restart app/container thử riêng; không reset/drop/recreate database.

python -B docs/tests/stabilization/harness/stab06/verify_constraints.py `
  --db learnclass_stab06_harness_20261209 `
  --container learnclass-stab06-harness-20261209 `
  --phase persistence --evidence <same-run-directory>
```

Cases kiểm47mụcSQL:activationrollback/writeonce,grade0→8→0 vàlegacyrevision1,uniquePK/businessidentity/event-recipient,cùngfilename/timestamp/scorekhônggộpsựkiệnđộclập,2connectioncạnhtranhidentity,rollbackPublish/grade,typedtarget/score/revision/FK,persistreadAtmộtmục vàSQL-initreapplykhôngreset. Pha persistence đối chiếu nguyênsnapshotcutoff/event/recipient/readAttrướcvàsaukhởilại. LưuSQLgốc/SQLSTATE/counter/vàJSONcủamỗikiểm, giữnegativeexpectedrejectionriêngvớitestKhôngđạt.

Authorization runtime chưađượcnghiệmthu từSQL. Ownerfilter/readAt/targetredaction/Teacherempty/recipienteligibility vàbusinessjoin/Publishrace phải kiểm10/11/12; [review/matrix13TC](../../../../../evidence/stabilization/STAB-06/STAB-06.04/run-01/authorization-review.md) phânrõphầnDBvàphầnchưachạy. KhôngmarkDATA-02trọnluồng hoặcACNotificationsĐạt chỉtừschema/harness.
