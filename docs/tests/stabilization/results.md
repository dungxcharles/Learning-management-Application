# Kết quả nghiệm thu hiện hành — STAB

[Test theo task](README.md) · [Quy tắc thực hiện](../../../plans/stabilization/execution-rules.md) · [Evidence lịch sử](../../../evidence/stabilization.md)

Đây là nơi giữ kết quả hiện hành của bộ test. File test định nghĩa expected; evidence giữ actual và log từng lần. Chỉ cập nhật Đạt khi đủ mọi kiểm/biến thể bắt buộc và có bằng chứng đúng source/build. Không đạt/Chưa chạy/skipped đều không cho qua. Mỗi GATE phải có kết quả riêng trong evidence; cột tổng task không thay log đó.

Các lượt thực hiện từ mốc duyệt 07/12/2026 còn phải đủ [ảnh trước–sau, báo cáo từng bước và CURRENT](../../../plans/stabilization/evidence-rules.md). Dẫn tới report.md của đúng step/run ở cột bằng chứng. Test đã chạy đạt phải giữ kết quả thực; nếu thiếu ảnh/log hoặc bàn giao, ghi rõ phần thiếu và chưa chốt step/task Đạt. Cột Đã đạt chỉ đếm GATE đủ cả kiểm và bằng chứng. Dòng STAB-00 bên dưới là kết quả tài liệu trước mốc áp dụng quy chuẩn ảnh, không phải lượt ứng dụng mới có ảnh trước–sau.

Lượt cập nhật quy chuẩn được [kiểm ở mức tài liệu](../../../evidence/stabilization.md#stab-evidence-standard-20261207); không tạo kết quả ứng dụng hoặc báo cáo step hồi tố.

**Bàn giao test tay09/12/2026:** người dùng đã xác nhận test thành công STAB-05 và cho phép bắt đầu STAB-06 trong chat. Giữ [bộ hồ sơ/checklist lịch sử](../../../evidence/stabilization/handoffs/20261209-stub02-05-simple/report.md), không điền hồi tố từng ô test tay. STAB-06 chỉ nhận kết quả thực sự kiểm dưới đây.

## 1. Kết quả theo task

| Task | Số kiểm bắt buộc | Đã đạt | Trạng thái | Actual / bằng chứng hoặc điều kiện còn thiếu |
|---|---:|---:|---|---|
| [STAB-00](stab-00-chuan-bi-tai-lieu.md) | 5 | 5 | Đạt | Kiểm tài liệu 07/12/2026: cấu trúc, truy vết, ranh giới nghiệm thu và quy tắc dừng hỏi. [Actual từng GATE](../../../evidence/stabilization.md#stab-plan-20261207); không phải test ứng dụng. |
| [STAB-01](01-chuan-bi/stab-01-moi-truong.md) | 4 | 4 | Đạt | Run-02: đúng nguồn/tài nguyên, fixture, build/runtime/proxy/login và baseline có bằng chứng. [4 báo cáo từng step](../../../evidence/stabilization/STAB-01/README.md); run-01 giữ lịch sử, chưa sửa bug. |
| [STAB-02](02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md) | 4 | 4 | Đạt | GATE-STAB-02-01..04 và AUTH-01..05 Đạt, đủ hồ sơ: [step01](../../../evidence/stabilization/STAB-02/STAB-02.01/run-01/report.md), [step02](../../../evidence/stabilization/STAB-02/STAB-02.02/run-01/report.md), [step03](../../../evidence/stabilization/STAB-02/STAB-02.03/run-01/report.md), [step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md). Hồi quy step04: browser 14/14, API 12/12 (24 request),frontend 64/64 gồm 9 auth, build Đạt; Teacher/Student login/logout/login, Profile và 401/403/cache đúng; [Word 4/4 trang headless](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/document-validation.json), [bàn giao](../../../evidence/stabilization.md#stab02-step04-20261208). Source không đổi; User 4→4 sau thêm 1 Student fixture, account ngoài fixture giữ nguyên. Backend không đổi/full suite BE không chạy lại. |
| [STAB-03](02-sua-loi-co-ban/stab-03-man-cham-bai.md) | 4 | 4 | Đạt | GATE-STAB-03-01..04 và UI-07..09 Đạt, đủ hồ sơ: [step01](../../../evidence/stabilization/STAB-03/STAB-03.01/run-01/report.md), [step02](../../../evidence/stabilization/STAB-03/STAB-03.02/run-01/report.md), [step03](../../../evidence/stabilization/STAB-03/STAB-03.03/run-01/report.md), [step04](../../../evidence/stabilization/STAB-03/STAB-03.04/run-01/report.md). B13 được sửa trong nút tải; layout 768/1105/1920, chuột/Enter 6/6, bytes/version đúng; khóa chấm, 0→8/Student/Progress, quyền/validation và pending/stale/thiếu file Đạt. Hồi quy cuối frontend 64/64 (gồm 6 Progress), API 12/12 và build Đạt; [Word đã kiểm](../../../evidence/stabilization/STAB-03/STAB-03.04/run-01/document-validation.json). AC-STAB-13 Đạt. Backend/service không đổi; full suite BE không chạy lại. Dữ liệu test song song ngoài fixture đã được người dùng xác nhận và giữ nguyên. |
| [STAB-04](02-sua-loi-co-ban/stab-04-nhan-form.md) | 4 | 4 | Đạt | GATE01..04/UI-01..03 Đạt, [hồ sơ4bước/5Word17trang](../../../evidence/stabilization/STAB-04/README.md). [Hồi quy cuối](../../../evidence/stabilization/STAB-04/STAB-04.04/run-01/report.md): browser15/15,API/dữ liệu27/27,FE64/64(gồm4Documents),build; tạo/validation/Student/quyền/bytes/empty/Deadline đúng. Run-01 bước03 giữ chưa đạt, run-02 kiểm lại Đạt sau sửa cách nhập công cụ; log tạm đã gỡ. AC-STAB-03/04/12 Đạt, service/backend không đổi. |
| [STAB-05](02-sua-loi-co-ban/stab-05-menu-ten-lop.md) | 4 | 4 | Đạt | Đủ05.01..04 vàUI04..06; [hồ sơ](../../../evidence/stabilization/STAB-05/README.md). [05.04/run-02](../../../evidence/stabilization/STAB-05/STAB-05.04/run-02/report.md):menu24/24,6layout,4scroll,keyboard2vai trò,12list+12Enter/detail,API10/10 vàDocuments9/9/FE69/69/build dùng lại cùng mã;đã xóa đúngDoc20quaUI theo xác nhận,6/6nhóm sauxóa đạt,mọi dữliệu khác/24file giữ nguyên. [Word4/4trang](../../../evidence/stabilization/STAB-05/STAB-05.04/run-02/report.docx). AC05/06 Đạt;run-01 giữ lịch sử,API saiContent-Type500chưa sửa. |
| [STAB-06](03-du-lieu-api/stab-06-hop-dong-va-migration.md) | 4 | 4 | Đạt thiết kế + migration/harness; đã kiểm lại10/12 | Review01/02 đủ9+11mục và4nhómduyệt. [03/run-04](../../../evidence/stabilization/STAB-06/STAB-06.03/run-04/report.md): backend299/299,FE69/69/build cùng mã,migration22/22,ORM/API21/21,composition6/6,browser0/F5; [Word5trang](../../../evidence/stabilization/STAB-06/STAB-06.03/run-04/report.docx). [04/run-02](../../../evidence/stabilization/STAB-06/STAB-06.04/run-02/report.md):60/60=47SQL+9restart+4persist; [Word6trang](../../../evidence/stabilization/STAB-06/STAB-06.04/run-02/report.docx) đã xem đủ, [chốt kiểm](../../../evidence/stabilization/STAB-06/STAB-06.04/run-02/handoff-validation.json). Giữ lịch sử lỗi/newline/JAR/console vàảnh loại; không nhậnDATA-02trọnluồng/ACsảnphẩmmới. MốcGit827bc51đãpull; hồsơkiểmlạimớiđãpushtronggói07 tại4848f7c trênfeat/stab07-complete. Bổ sung [04/run-03 kiểm browser](../../../evidence/stabilization/STAB-06/STAB-06.04/run-03/report.md):23/23 Đạt,4/4downloadSHAkhớp; S1điểm0/SNEWchưachấm/Teacher/F5/SX403giữphiên/guestLogin đúng; [Word13trang](../../../evidence/stabilization/STAB-06/STAB-06.04/run-03/report.docx) đã xem13/13. Đã chốt06; không nhậnACmới. |
| [STAB-07](04-dieu-huong/stab-07-sidebar-tai-khoan.md) | 4 | 4 | Đạt GATE01..04 ở phạm vi shell | [01](../../../evidence/stabilization/STAB-07/STAB-07.01/run-01/report.md):51/51browser/build,Word12trang. [02](../../../evidence/stabilization/STAB-07/STAB-07.02/run-01/report.md):33/33browser,22/22API/build,Word12trang. [03](../../../evidence/stabilization/STAB-07/STAB-07.03/run-02/report.md):49/49browser,17/17API,9/9Auth/build,Word13/13trang;Profile/keyboard/logout/password/rotationĐạt. Giữrun01lỗiProfilevàcheckpointchờpasswordđúnglịchsử; [04](../../../evidence/stabilization/STAB-07/STAB-07.04/run-01/report.md): 120/120 browser, 37/37 API/dữ liệu, 69/69 frontend (0 fail/skip), build; Word 14/14 trang đã xem. Khôi phục tên thử, giữ dữ liệu cũ và lớp5; không đổi source trong04. AC-NAV-02/03 Đạt, chưa nhận NAV01/04 toàn luồng. |
| [STAB-08](05-toan-cuc-stream/stab-08-quizzes-assignments.md) | 4 | 4 | Đạt | 08.01..04 đủ kiểm và bàn giao. [Hồ sơ/Word](../../../evidence/stabilization/STAB-08/README.md). [04/run-01](../../../evidence/stabilization/STAB-08/STAB-08.04/run-01/report.md):301/301 browser,61/61 API +29/29 đối chiếu cuối,76/76 frontend/build;12 layout/F5 và12 error/Retry sau sửa CSS một dòng được duyệt; Word35/35 trang đã xem và gửi. [03/run-02](../../../evidence/stabilization/STAB-08/STAB-08.03/run-02/report.md) giữ41UI+22request,16unit/build và Word16trang. Giữ lỗi trước sửa; chưa09 hoặc NAV01 toàn luồng. |
| [STAB-09](05-toan-cuc-stream/stab-09-stream.md) | 4 | 4 | Đạt | [Hồ sơ5Word09](../../../evidence/stabilization/STAB-09/README.md).01:308backend/29API/8restart/3Document;02:73browser/36readback/88frontend/build và auditproduction5/5,cold4/warm3;03:42browser/33readback/12Stream; [04](../../../evidence/stabilization/STAB-09/STAB-09.04/run-01/report.md):73/73browser,36/36readback,9/9Publish,88/88frontend/build, [Word11trang](../../../evidence/stabilization/STAB-09/STAB-09.04/run-01/report.docx) đã kiểm/gửi;AC-STAB-11 Đạt. |
| [STAB-10](06-notifications/stab-10-notifications-backend.md) | 6 | 6 | Đạt (6/6 GATE — STAB-10.01..04 đã duyệt, STAB-10.05 Đạt, dừng chờ review chốt task backend) | [Mục lục STAB-10](../../../evidence/stabilization/STAB-10/README.md). `GATE-STAB-10-01`..`05` Đạt/đã duyệt ([10.01](../../../evidence/stabilization/STAB-10/STAB-10.01/run-01/report.md), [10.02](../../../evidence/stabilization/STAB-10/STAB-10.02/run-01/report.md), [10.03](../../../evidence/stabilization/STAB-10/STAB-10.03/run-01/report.md), [10.04](../../../evidence/stabilization/STAB-10/STAB-10.04/run-01/report.md)). `GATE-STAB-10-06` Đạt: [10.05 report](../../../evidence/stabilization/STAB-10/STAB-10.05/run-01/report.md), [Word 4 trang](../../../evidence/stabilization/STAB-10/STAB-10.05/run-01/report.docx), [kiểm Word/hash](../../../evidence/stabilization/STAB-10/STAB-10.05/run-01/document-validation.json), [migration](../../../evidence/stabilization/STAB-10/STAB-10.05/run-01/migration-validation.json), [đối chiếu hợp đồng](../../../evidence/stabilization/STAB-10/STAB-10.05/run-01/contract-crosscheck.json), [nhật ký](../../../evidence/stabilization.md#stab10-step05-20261220). `mvn -B -o clean verify` **348/348** (58 suite / 6 nhóm hồi quy, biên dịch sạch, ORM 14 bảng, `HHH90003004=false`), migration 2 đường `TC-STAB-DATA-02` (`schema.sql` 14 bảng vs legacy 11 bảng `de88a1c` → `V001` + regrade `7.50→8.50`) **8/8**, live STAB-11 API handoff **8/8**, đối chiếu hợp đồng 1-1 **10/10**, `secretScan=PASS`; cập nhật mục bàn giao STAB-10 trong `docs/api.md` & `docs/erd.md`; `schema.sql`/`V001`/`pom.xml` bất biến; 0 file Java nghiệp vụ bị sửa trong 10.05. `AC-NOTI-01..06` và biến thể UI/browser `NOTI-09/10/11/13` vẫn Chưa chạy (thuộc `STAB-11`/`STAB-12`). |
| [STAB-11](06-notifications/stab-11-notifications-giao-dien.md) | 6 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |
| [STAB-12](07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) | 6 | 0 | Chưa chạy | Chưa triển khai/chạy task trên ứng dụng; cần được giao code và đạt điều kiện vào. |

## 2. Nghiệm thu 20 AC ứng dụng

Các kết quả tài liệu STAB-00 không phải PASS sản phẩm. STAB-02..09 đủ 4/4 GATE mỗi task trong phạm vi đã ghi; STAB-10 đạt 6/6 GATE (`GATE-STAB-10-01`..`10-05` đã duyệt; `GATE-STAB-10-06` Đạt — dừng chờ review chốt task backend). **AC-STAB-01/02/03/04/05/06/08/11/12/13, AC-AS-GLOBAL-01 và AC-NAV-02/03 Đạt (13/20 AC); còn 7 AC chưa nghiệm thu.** Tổng 47/59 phép kiểm đã chốt gồm tài liệu/setup, không phải tỷ lệ hoàn thành sản phẩm.

| AC | Trạng thái | Bằng chứng / điều kiện |
|---|---|---|
| AC-STAB-01 | Đạt | AUTH-01..04 và toàn task STAB-02 đủ 4/4 GATE; [hồi quy step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md): hai lỗi Login, thử lại,401/403/cache, Teacher/Student login/logout/login và Profile đều Đạt; browser/API/test/build và Word đã kiểm đủ. |
| AC-STAB-02 | Đạt | AUTH-05 và toàn task STAB-02 đủ 4/4 GATE; [hồi quy step04](../../../evidence/stabilization/STAB-02/STAB-02.04/run-01/report.md): duplicate thường/hoa-thường tiếng Anh đúng Username, giữ form, không thêm User; trống/mismatch đúng. |
| AC-STAB-03 | Đạt | UI-01 / GATE-STAB-04-01: heading/label/nút tiếng Anh, htmlFor đúng, keyboard tạo lớp4, validation trống và F5 Đạt; [hồ sơ/Word](../../../evidence/stabilization/STAB-04/STAB-04.01/run-01/report.md). |
| AC-STAB-04 | Đạt | UI-02/GATE-STAB-04-02: hai modal đủ heading/Title/Description, accessibility và keyboard; upload thật, sửa metadata/F5 và bytes PDF giữ nguyên. [Report/Word4trang](../../../evidence/stabilization/STAB-04/STAB-04.02/run-01/report.md). |
| AC-STAB-05 | Đạt | Menu/keyboard/quyền/Empty đủGATE05-01/02 vàhồi quy05-04. 24/24lựa chọn,6layout,4scroll;Teacher/StudentArrow/Enter/Escape/focus đúng. Phép xóa cuối đãđạt trênQA20,sau tải lạiEmpty,[run-02](../../../evidence/stabilization/STAB-05/STAB-05.04/run-02/report.md),Word4/4trang và6/6kiểm DB/file. |
| AC-STAB-06 | Đạt | UI06/GATE05-03:hai tên150ký tự,có/khôngkhoảngtrắng,Teacher/Student ở768/1105/1920;12list+12Enter/detail đúng,validation/dữliệu tên giữ nguyên. Đã chốt hồi quy05-04 trênsource/assets khớp,[run-02](../../../evidence/stabilization/STAB-05/STAB-05.04/run-02/report.md). |
| AC-STAB-12 | Đạt | UI-03/GATE-STAB-04-03, [run-02](../../../evidence/stabilization/STAB-04/STAB-04.03/run-02/report.md): New/Edit có nhãn riêng và GMT+7, keyboard đúng; New lưuUTC đúng, Edit/F5 giữ Deadline tới microsecond.19/19đối chiếu và Word3trang Đạt. Run-01 vẫn giữ lịch sử chưa đạt. |
| AC-STAB-13 | Đạt | UI-07..09 và toàn STAB-03 đủ 4/4 GATE; [hồi quy bước04](../../../evidence/stabilization/STAB-03/STAB-03.04/run-01/report.md), [bốn báo cáo/Word](../../../evidence/stabilization/STAB-03/README.md). Tên file không che form, tải đúng bản, thông báo đọc được; giữ khóa trước hạn, tải trước chấm, điểm/quyền/validation và pending/stale. |
| AC-NAV-01 | Đạt shell và global; chưa chốt toàn AC | Bốn mục/thứ tự/active/keyboard/default đã kiểm ở07; global đã kiểm08; Notifications và hồi quy cuối chờ11/12. Không nhận TC-NAV-01/04 toàn luồng tại07. [Hồ sơ07](../../../evidence/stabilization/STAB-07/README.md). |
| AC-NAV-02 | Đạt | 07.02 và hồi quy07.04: ba URL cũ qua auth guard; hai vai trò, khách, route trong lớp, download/kết quả/403/404 đúng. [Hồ sơ07](../../../evidence/stabilization/STAB-07/README.md). |
| AC-NAV-03 | Đạt | 07.03/run-02 và07.04: menu chuột/keyboard, Profile lưu/header/F5, mật khẩu cũ và JWT cũ401, mật khẩu mới200; logout/login khác tài khoản không lẫn phiên. [Hồ sơ07](../../../evidence/stabilization/STAB-07/README.md). |
| AC-STAB-08 | Đạt | STAB-08 đủ4/4 GATE; [04](../../../evidence/stabilization/STAB-08/STAB-08.04/run-01/report.md): dữ liệu/quyền/link/F5, khóa đáp án/Deadline,12layout và lỗi/Retry bản cuối;301browser,61API+29đối chiếu,76frontend/build,Word35trang đã kiểm và gửi. |
| AC-AS-GLOBAL-01 | Đạt | STAB-08 đủ4/4 GATE; [04](../../../evidence/stabilization/STAB-08/STAB-08.04/run-01/report.md): các status gồm Processing thật,0 khác null,0→8/Student/Progress/F5,filter/target/quyền;frontend/API/browser vàWord35/35trang Đạt. |
| AC-STAB-11 | Đạt | STAB-09 đủ4/4 GATE và5Word đã kiểm/gửi; [hồ sơ09](../../../evidence/stabilization/STAB-09/README.md). Stream thật/Published,serverPublish/legacyCreated,target/quyền/F5/tie/race Đạt;04hồi quy73browser/36readback/9Publish/88frontend/build,Word11trang. Chưa nhận Notifications/NAV toàn luồng. |
| AC-NOTI-01 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-02 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-03 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-04 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-05 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |
| AC-NOTI-06 | Chưa chạy | Chưa triển khai và chưa có kết quả ứng dụng đợt STAB. |

## 3. Mẫu kết quả chi tiết trong evidence

```text
Thời điểm / người thực hiện:
Task/step và GATE/TC/biến thể:
Branch/commit + diff/build:
Môi trường và fixture/mốc thời gian:
Lệnh hoặc thao tác:
Expected:
Actual:
Trạng thái: Đạt / Không đạt / Chưa chạy
Log/ảnh:
Report.md và thư mục task/step/run:
Ảnh trước / ảnh sau và điều kiện đối chiếu:
Đủ điều kiện qua step chưa / phần thiếu:
CURRENT/results/evidence đã cập nhật:
Quyết định đang chờ hoặc kết quả kiểm lại sau quyết định:
```

Không ghi N/A để vượt kiểm bắt buộc. Nếu phạm vi cần đổi, hỏi và chờ yêu cầu được chốt rồi cập nhật spec/plan/test liên quan; không tự nới điều kiện. B07/B09/B10 chỉ ghi rút khỏi đợt ở spec, không tính là lỗi đã sửa.


### Lượt kiểm lại 10/12/2026 trước chốt STAB-06

06.03/run-04 Đạt backend299/299, migration22/22, ORM/API21/21, composition6/6 và browserStudent0/F5; FE69/69/build dùng lại cùng nguồn. [Word5trang](../../../evidence/stabilization/STAB-06/STAB-06.03/run-04/report.docx) đã xem đủ. 06.04/run-02 đã đạt60/60 và Word6/6trang đã xem; toànSTAB-06 đã đủ4/4GATE, chưa sang07. Giữ nguyên kết quả lịch sử và các lượt lỗi.
