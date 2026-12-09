# STAB-06 — DB verification harness

Nguồn: [plan06](../../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), [gate06](../../03-du-lieu-api/stab-06-hop-dong-va-migration.md), API/ERD mụcSTAB-06.01/02. Hợp đồng4mục đã được người giao việc duyệt trongchat09/12/2026; [quyết định](../../../../../evidence/stabilization/STAB-06/STAB-06.02/run-02/approval.json).

## Trạng thái hiện tại

06.03/run-02Đạt sau khi người giao việc duyệt normalizeCRLF→LF riêngfunctionsource trong comparator; vẫnso logic/cột/type/default/constraint/index/trigger. Giữcataloggốc vàrun-01lỗi. Migration22/22,ORM/API21/21,mapping6/6,browser1/1Đạt trênDBmới. [Report](../../../../../evidence/stabilization/STAB-06/STAB-06.03/run-02/report.md), [Word5trang](../../../../../evidence/stabilization/STAB-06/STAB-06.03/run-02/report.docx). Tiếpcommit/push trước06.04 theo user;06.04 chưa chạy.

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
