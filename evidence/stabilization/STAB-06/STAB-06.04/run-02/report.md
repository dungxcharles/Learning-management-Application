# STAB-06.04 — Kiểm ràng buộc và khởi động lại

Đã đạt 60/60 kiểm tự động của bước 06.04: 47 SQL, 9 restart và 4 kiểm đọc lại dữ liệu. Cutoff, thời điểm đã đọc và toàn bộ sự kiện/người nhận giữ nguyên sau khởi động lại. Bàn giao Word và đối chiếu đủ bốn bước trước khi chốt STAB-06.

Codex, 2026-12-10T00:42:10.554302+07:00. STAB-06.04/run-02; nhánh feat/stabilization-navigation, HEAD 827bc51. PostgreSQL 16 riêng trên loopback 15436; backend thử 18092 từ bản sao nguồn đã duyệt.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-06-04, TC-STAB-DATA-02 phần cơ sở dữ liệu. Kiểm transaction thật, identity/event/recipient, điểm 0→8→0, readAt, cutoff và độ bền qua restart. Chỉ dùng fixture/container thuộc đợt thử.

Bước 06.03/run-04 đã bàn giao Word 5/5 trang trước khi bắt đầu. Hợp đồng 01/02 giữ các quyết định đã duyệt; không bổ sung producer/API/UI Notifications hoặc chuyển STAB-07.

## 2. Hiện trạng trước kiểm

DB harness mới có 14 bảng canonical, state singleton với activated_at=NULL, 0 event và 0 notification. Fixture gồm 3 tài khoản thử, 2 lớp, 2 tài liệu cùng tên, 1 Quiz Draft, 1 Assignment Published và 2 Submission chưa chấm.

Lưu query/snapshot và ảnh trước khi chạy cases. Hai backend và frontend thử của bước 03 đã dừng; ứng dụng 15174/18080 và PostgreSQL 5433 đang dùng được giữ nguyên.

## 3. Các bước đã xử lý

1. Chạy nguyên bộ kiểm SQL hiện có, không đổi expected: activation rollback/write-once, grade NULL→0→8→0 và sửa bài legacy, uniqueness, cùng tên/điểm/timestamp, hai kết nối cạnh tranh, rollback Publish/grade và các constraint âm.

2. Kiểm đọc một mục, COALESCE/idempotent và mẫu lọc recipient trong SQL. Lưu snapshot 9 event, 11 recipient, 1 đã đọc. Áp lại canonical thành công, không reset cutoff hoặc readAt.

3. Khởi động app thử 3 lần và restart đúng container DB thử 1 lần. Kiểm PID/postmaster thay đổi và đối chiếu snapshot sau từng lần. Chạy 4 kiểm persistence cuối; dữ liệu và trigger giữ nguyên.

4. Đối chiếu 8 mục authorization thiết kế và matrix 13 TC; phần endpoint/producer/UI vẫn phải kiểm qua nghiệp vụ thật ở 10/11/12. Chụp ảnh sau từ kết quả thực, dừng tài nguyên thử thuộc lượt và tạo Word chạy nền.

## 4. Kết quả sau và ảnh đối chiếu

Cặp ảnh chụp từ trình duyệt trong chat, cùng viewport 1105×840. Trang hiển thị query/JSON thực của bộ kiểm DB; đây là bằng chứng test, không phải giao diện tính năng Notifications mới.

![Trước cases: canonical14 bảng, cutoff NULL, 0 event/0 recipient và fixture mới; rawquery tại environment-before.json.](before.jpg)

![Sau:47 SQL + 9 restart + 4 persistence = 60/60 Đạt; snapshot 9 event/11 recipient/1 read và cutoff/readAt giữ nguyên. RawSQL và JSON được lưu cạnh báo cáo.](after.jpg)

## 5. Bảng kiểm và kết quả thực tế

Mỗi kiểm tự động có expected/actual và mã riêng trong harness-results.json, restart-results.json hoặc persistence-results.json. Lỗi SQLSTATE được mong đợi trong các phép kiểm âm là kết quả kiểm, không bị bỏ qua.

Tổng 60 là các kiểm dữ liệu/restart của bước này. Các mục review thiết kế không cộng thành TC sản phẩm; chưa nhận DATA-02 toàn luồng hoặc AC Notifications từ kết quả SQL.

Chi tiết 60 phép kiểm dưới đây ghi expected / actual. Với snapshot dài, bảng ghi kết quả đối chiếu; JSON gốc giữ toàn bộ giá trị trước và sau.

| Nhóm kiểm | Expected và actual | Kết quả |

|---|---|---|

| SQL ràng buộc và transaction | 47/47; trùng identity bị chặn, sự kiện độc lập giữ đủ, lỗi rollback | Đạt |

| Khởi động lại app/DB | 9/9; 3 lần start app và 1 restart container riêng; PID/postmaster đổi | Đạt |

| Đọc lại sau restart | 4/4; snapshot 9 event/11 người nhận/1 đã đọc khớp nguyên | Đạt |

| Cutoff và readAt | Mốc bật/đọc lần đầu giữ nguyên; reset bị chặn; canonical reapply không xóa dữ liệu | Đạt |

| Phân quyền thiết kế | 8 mục hợp đồng và matrix 13 TC được đối chiếu; runtime bàn giao 10/11/12 | Đạt thiết kế |

| Hồi quy từ bước 03 | Backend299/299, FE69/69/build, migration22/22 và ORM/API21/21 cùng nguồn | Đạt, dùng lại |

| Dữ liệu người dùng | 11 bảng trước–sau khớp; không migrate hoặc bật Notifications trên bản đang dùng | Đạt bảo toàn |

### Chi tiết phép kiểm

| Mã kiểm | Expected / actual | Kết quả |

|---|---|---|

| INITIAL-INACTIVE-EMPTY | 1\|t\|0\|0 / 1\|t\|0\|0 | Đạt |

| ACTIVATION-ROLLBACK | t / t | Đạt |

| ACTIVATED-ONCE | Đúng / Đúng | Đạt |

| SAME-CUTOFF-UPDATE-OK | 2026-12-09 17:39:13.088557+00 / 2026-12-09 17:39:13.088557+00 | Đạt |

| CUTOFF-RESET | Đúng / Đúng | Đạt |

| CUTOFF-CHANGE | Đúng / Đúng | Đạt |

| STATE-DELETE | Đúng / Đúng | Đạt |

| STATE-TRUNCATE | Đúng / Đúng | Đạt |

| STATE-ID | Đúng / Đúng | Đạt |

| FIRST-NULL-TO-ZERO | 0.00\|1 / 0.00\|1 | Đạt |

| UPDATE-ZERO-TO-EIGHT | 8.00\|2 / 8.00\|2 | Đạt |

| UPDATE-EIGHT-TO-ZERO | 0.00\|3 / 0.00\|3 | Đạt |

| GRADE-CYCLE-THREE-EVENTS | 1:0.00,2:8.00,3:0.00 / 1:0.00,2:8.00,3:0.00 | Đạt |

| INDEPENDENT-SAME-SCORE-SAME-TIME | 2\|1\|1 / 2\|1\|1 | Đạt |

| SAME-FILENAME-TWO-EVENTS | 2\|4 / 2\|4 | Đạt |

| DUPLICATE-EVENT-PK | Đúng / Đúng | Đạt |

| DUPLICATE-BUSINESS-IDENTITY | Đúng / Đúng | Đạt |

| DUPLICATE-EVENT-RECIPIENT | Đúng / Đúng | Đạt |

| SAME-SCORE-FEEDBACK-NO-EVENT | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| SAME-SCORE-NO-REVISION | 3 / 3 | Đạt |

| PUBLISH-ROLLBACK | DRAFT\|t\|0 / DRAFT\|t\|0 | Đạt |

| PUBLISH-ROLLBACK-NO-NOTI | 0 / 0 | Đạt |

| GRADE-ROLLBACK | 0.00\|3\|0 / 0.00\|3\|0 | Đạt |

| GRADE-ROLLBACK-NO-NOTI | 0 / 0 | Đạt |

| LEGACY-GRADED-REVISION-ONE | 8.00\|1 / 8.00\|1 | Đạt |

| SAME-GRADE-EVENT-REJECT | Đúng / Đúng | Đạt |

| FIRST-GRADE-BEFORE-NONNULL | Đúng / Đúng | Đạt |

| GRADE-OUT-OF-RANGE | Đúng / Đúng | Đạt |

| UNKNOWN-TYPE | Đúng / Đúng | Đạt |

| TARGET-TYPE-MISMATCH | Đúng / Đúng | Đạt |

| TARGET-ID-MISMATCH | Đúng / Đúng | Đạt |

| EVENT-ZERO-REVISION | Đúng / Đúng | Đạt |

| SUBMISSION-NEGATIVE-REVISION | Đúng / Đúng | Đạt |

| DRAFT-PUBLISH-TIME-REJECT | Đúng / Đúng | Đạt |

| UNKNOWN-RECIPIENT-FK | Đúng / Đúng | Đạt |

| CLASS-DELETE-RETAINS-HISTORY | t\|1 / t\|1 | Đạt |

| RESOURCE-DELETE-RETAINS-HISTORY | 1\|2 / 1\|2 | Đạt |

| CONCURRENT-IDENTITY-ONE-COMMIT | 1 / 1 | Đạt |

| CONCURRENT-IDENTITY-UNIQUE-REJECT | 1 / 1 | Đạt |

| CONCURRENT-ONE-EVENT-RECIPIENT | 1\|1 / 1\|1 | Đạt |

| READ-IDEMPOTENT-FIRST-TIMESTAMP | 2026-12-09 17:39:24.022808+00 / 2026-12-09 17:39:24.022808+00 | Đạt |

| READ-ONLY-ONE-ITEM | 1 / 1 | Đạt |

| READ-ACCOUNT-SCOPE-PATTERN | 0 / 0 | Đạt |

| SECOND-ACCOUNT-UNREAD | 3 / 3 | Đạt |

| FINAL-COUNTS | 9\|11\|1 / 9\|11\|1 | Đạt |

| CANONICAL-REAPPLY-OK | 0 / 0 | Đạt |

| CANONICAL-REAPPLY-NO-CUTOFF-READ-RESET | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| APP-1-READY-ORM | Đúng / Đúng | Đạt |

| APP-1-STATE-UNCHANGED | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| APP-2-READY-ORM | Đúng / Đúng | Đạt |

| APP-2-STATE-UNCHANGED | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| APP-RESTART-NEW-PID | Đúng / Đúng | Đạt |

| DB-RESTART-NEW-POSTMASTER | Đúng / Đúng | Đạt |

| DB-RESTART-STATE-UNCHANGED | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| APP-3-READY-ORM | Đúng / Đúng | Đạt |

| APP-3-STATE-UNCHANGED | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| RESTART-STATE-EVENT-READAT | Snapshot đầy đủ khớp; xem JSON gốc / Snapshot đầy đủ khớp; xem JSON gốc | Đạt |

| RESTART-WRITEONCE-STILL-ENFORCED | Đúng / Đúng | Đạt |

| RESTART-CUTOFF-RESET-REJECT | Đúng / Đúng | Đạt |

| RESTART-ROW-COUNTS | 9\|11\|1 / 9\|11\|1 | Đạt |

## 6. Kết luận và tiếp tục

GATE 06-04 Đạt khi đủ Word đã render/xem từng trang, ảnh/log và bàn giao. Kết hợp review 01/02, bước 03 đã đạt và 60 kiểm của 04, STAB-06 đủ 4/4 GATE trong phạm vi thiết kế/migration/harness. Tổng đợt giữ 29/59 GATE và 8/20 AC; chưa nhận tiêu chí của phần tính năng chưa làm.

Giữ toàn bộ lượt cũ và lỗi công cụ đúng lịch sử. Dữ liệu/container/file thử được giữ để đối chiếu; các tiến trình thử được dừng sau kiểm. Bản ứng dụng và DB người dùng không bị migrate/reset.

Sau khi bàn giao báo cáo cuối, chờ người dùng xem/chốt bước chuyển tiếp. Không tự bắt đầu STAB-07 hoặc commit/push trong lượt này.

Bằng chứng gốc:

[47 kiểm SQL](harness-results.json)

[9 kiểm restart](restart-results.json)

[4 kiểm persistence](persistence-results.json)

[Snapshot trước restart](persistence-before.json)

[Snapshot sau restart](persistence-after.json)

[SQL gốc từng cases](sql-operations-cases.json)

[Danh tính tiến trình/restart](restart-identity.json)

[Authorization và matrix 13 TC](authorization-review.md)

[Tổng kết kết quả](result-summary.json)

[Nguồn và JAR đã kiểm](source-manifest.json)

[Bước03 đã bàn giao](../../STAB-06.03/run-04/report.docx)

Kiểm Word: đã xem 6/6 trang bản cuối; [hash/trang/ảnh/link](document-validation.json).
