# STAB-06.03 — Migration dừng chờ ý kiến / run-01

2026-12-09T18:56:42.961769+07:00, Codex. Nhánh feat/stabilization-navigation, HEAD8dd8d3c với diff schema/migration/harness. DBclean/legacy/guard riêng, UTF8 trênDocker5434. GATE06-03 chưaĐạt.

[Word](report.docx), [validation](document-validation.json).

## 1. Mục tiêu/phạm vi

GATE-STAB-06-03, TC-STAB-DATA-01 phần DB: thử schema sạch và migration legacy, bảo toàn dữ liệu/quan hệ/file, ORMvalidate và đọc lại. Chỉ schema/harness; không producer/UI. Người giao việc đã duyệt4mục hợp đồng tại06.02/run-02.

## 2. Hiện trạng trước sửa

Clean0bảng; legacy11bảng với6User,3Class,3membership,1Document,2Quiz,1Question/4Option,1Attempt/1Answer,2Assignment/2Submission. Có điểm0 vàNULL, Draft/Published và4file thật. Rows/fileSHA đã lưu trước sửa; app15186/18086 dùngDBgốc giữ nguyên.

## 3. Các bước đã xử lý

Tạo3DBUTF8riêng, copy fixture từDBthử06, bổ sung các quan hệ còn thiếu/file và chuẩn hóa thời điểm/kích thướcfixture trước chụp ảnh.

Viết V001SQL one-time với advisory lock/preflight và nullablePublish, revision0,3bảngNotifications, constraint/index và trigger bảo vệ cutoff. Cập nhật canonicalschema choDBmới; không thêmdependency hoặcautoDDL.

Áp canonicalclean vàV001legacy trongsingletransaction; chạy verify_migration.py. 15/16kiểm đã chạyĐạt, dừng tạiSCHEMA-EQUIVALENCE Không đạt.

Chẩn đoán đọc-only filekết quả: khác duy nhấtnewline trongfunction protect_notification_state; cleanCRLF,legacyLF. Các phần còn lại khớp; chuẩn hóa newline để đối chiếu đọc-only cho thấy toàn bộ khớp. Chưa sửatest,source hoặcDB sau lỗi; chưa chạy tiếp.

## 4. Kết quả sau và ảnh

![Trước, GATE06-03: output fixture/query thực và snapshot trước migration. Viewport1280×720, chưa có trường/bảng mới.](before.jpg)

Trước, GATE06-03: output fixture/query thực và snapshot trước migration. Viewport1280×720, chưa có trường/bảng mới.

![Sau, GATE06-03: kết quả test và chẩn đoán thực,15/16đã chạyĐạt. Viewport tự trả726×660 ở lượt này; cùng nguồnDB/diff, không dùng cặp ảnh để nghiệm thu responsive. Giữ ảnh gốc.](after.jpg)

Sau, GATE06-03: kết quả test và chẩn đoán thực,15/16đã chạyĐạt. Viewport tự trả726×660 ở lượt này; cùng nguồnDB/diff, không dùng cặp ảnh để nghiệm thu responsive. Giữ ảnh gốc.

[AXtrước](before.ax.txt), [AXsau](after.ax.txt), [viewporttrước](before-viewport.json), [viewportsau](after-viewport.json), [legacytrước](legacy-before.json), [legacysau](legacy-after.json), [filetrước](files-before.json), [filesau](files-after.json).

## 5. Test và kết quả

|Mục|Expected/actual|Trạng thái|
|---|---|---|
|UTF8/apply|3DBUTF8; canonicalclean vàV001legacy áp thành công.|Đạt|
|Schema/legacy|2DB14bảng; publishedAt cũNULL/no-default, revision0, stateNULL/0event/0noti.|Đạt|
|Rows/file|Mọi giá trị11bảng vàfullrowhash giữ nguyên; quan hệ/FK giữ; SHA4file khớp.|Đạt|
|EQUIVALENCE|Expectedmetadata khớp. ActualkhácCRLF/LF trongfunction source; phầnkhác khớp.|Không đạt|
|Chẩn đoán|Đọc-only chuẩn hóaCRLF/LF cho thấy toàn bộkhớp; không đổi testgốc.|Đã xác minh|
|Guard/ORM/API|6kiểmreplay/wrongtype/latefailure vàORM/API chưa chạy sau lỗi.|Chưa chạy|
|06.04|Rollback/uniqueness/cutoff/readAt/restart harness chưa bắt đầu.|Chưa chạy|

15/16phép kiểm đã chạyĐạt,1Không đạt; script còn6phép chưa tới, ORM/API chưa chạy. Không nhậnGATE06-03 hoặc ACsảnphẩmĐạt. Loggốc migration-results.json vàclean/legacy-apply.txt.

Đây là khác biệt định dạngnewline, chưa phát hiện khác logic/constraint từ chẩn đoán đã làm. Điều đó không thay cho nghiệm thu; giữ lượt lỗi và chờ ý kiến.

[Kết quảgốc16kiểm](migration-results.json), [schema-difference](schema-difference.json), [diagnosis](diagnosis.json), [clean-apply](clean-apply.txt), [legacy-apply](legacy-apply.txt).

## 6. Kết luận, chặn và tiếp tục

STAB-06 vẫn2/4GATE;06.03 Không đạt/chờ quyết định,06.04 Chưa chạy. Không sửa comparator hoặc tự chạy tiếp sau lỗi.

Đề xuất: chuẩn hóa CRLF→LF chỉ khi so sánh mã hàm, giữ kiểm mọi cột/type/constraint/index/trigger. Sau khi được chốt, giữrun-01vàDB/file hiện tại, tạoDB/lượt mới để kiểm lại toàn bộ06.03 rồi mới06.04.

Cần người giao việc duyệt phương án sửa bộ so sánh newline. Giữ app15186/18086,DBgốc và dữ liệu cũ; đóngviewer tạm cuối lượt. Không commit/push.
