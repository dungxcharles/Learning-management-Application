# STAB-06.03 — Kiểm lại migration và hồi quy

Bước 06.03 đạt các kiểm trong phạm vi: backend 299/299, frontend 69/69, migration 22/22, ORM/API 21/21 và Student đọc lại dữ liệu cũ sau tải trang. Báo cáo này bàn giao trước khi kiểm lại 06.04; toàn STAB-06 chưa chốt lượt mới tại mốc này.

Codex, hoàn thiện báo cáo ngày 10/12/2026 (UTC+07:00); các kiểm thử chạy ngày 09/12. STAB-06.03/run-04, nhánh feat/stabilization-navigation, HEAD 827bc51. Bản sao backend có 173 file khớp nguồn; PostgreSQL 16 riêng tại cổng 15436, backend thử 18090/18091 và frontend 15190.

[Báo cáo Word](report.docx).

## 1. Mục tiêu, yêu cầu và phạm vi

GATE-STAB-06-03, TC-STAB-DATA-01 phần migration. Kiểm schema trên DB sạch/legacy, bảo toàn quan hệ/file và ORM/API; bổ sung hồi quy toàn backend/frontend trước khi chốt. Giữ ranh giới thiết kế/harness của STAB-06.

Người dùng đã đồng ý tiếp tục trên bản sao backend riêng sau lỗi khóa JAR ở run-03. Giữ nguyên mã Java/UI/SQL và expected; chỉ áp migration trên DB thử riêng.

## 2. Hiện trạng trước kiểm

Run-03 dừng ở Maven clean vì JAR ứng dụng đang chạy bị khóa; chưa có backend tests mới. Lượt đó và Word 4 trang được giữ nguyên. Bản sao src/pom173 file đã đối chiếu SHA trước khi chạy lại.

Năm DB UTF-8 và cổng 15436 thuộc container thử riêng. Trước migration, clean trống, legacy/guard có 11 bảng. Legacy có dữ liệu giả lập từ snapshot fixture công khai và 4 file mới; ảnh metadata trước lấy từ run-03, cùng DB/số bảng được kiểm lại, không gọi là ảnh mới.

## 3. Các bước đã xử lý

1. Ghi quyền tiếp tục, đối chiếu bản sao nguồn và dấu dữ liệu ứng dụng. Chạy mvn clean verify trên bản sao: 299/299 đạt, 0 lỗi và 0 bỏ qua và đóng gói thành công. Frontend 69/69 và build được dùng lại sau đối chiếu hash.

2. Chuẩn bị fixture legacy trên DB riêng. Áp canonical cho DB sạch và V001 một transaction cho legacy; kiểm đủ 22 mục, gồm schema tương đương, published_at nullable, revision 0, replay/wrongtype và lỗi DDL muộn rollback.

3. Dòng print tổng kết cuối bị lỗi bảng mã cp1252 sau khi 22 kết quả và manifest đã lưu. Giữ mã thoát1 gốc; xác minh lại 22 kết quả JSON đạt, schema 14 bảng và SHA, cấu hình UTF-8 cho launcher. Không áp lại migration hoặc sửa kết quả.

4. Khởi động hai backend mới với JPA validate. Kiểm 21 nhóm API/file, 6 phép đo nguồn nhiều lớp, và Student trên frontend thử. Tải lại, mở bài lại vẫn giữ 0.00/10, feedback và tên file; đã logout.

5. Đối chiếu 9 mục nguồn/Publish và 11 mục Notifications với API/ERD/quyết định 4 nhóm. Chưa triển khai producer/API/UI Notifications; các TC trọn luồng vẫn thuộc10/11/12.

## 4. Kết quả sau và ảnh đối chiếu

Ảnh trước hiển thị metadata DB thật trước kiểm. Ảnh sau là trang từ log/JSON kết quả thực, chưa phải UI Notifications. Ảnh Student là giao diện thật trên DB legacy đã migrate.

![Trước, ảnh gốc run-03 ngày 09/12 khoảng 21:34; cùng DB/cổng/số bảng đã kiểm lại trong environment-before.json.](before.jpg)

![Sau: ảnh chụp ngày 10/12/2026 từ log/JSON kiểm ngày 09/12, ở viewport 1105 × 840. Ảnh đầu bị cắt bố cục được giữ riêng và không dùng chốt. Đủ 6 nhóm kết quả; log gốc lưu cạnh báo cáo.](after.jpg)

![Sau tải lại, Student S1 trên DB migrate vẫn thấy 0.00/10, feedback “Giữ điểm 0” và bài nộp cũ. Đã mở lại đúng bài sau F5.](browser-legacy-zero-reload.jpg)

## 5. Bảng kiểm và kết quả thực tế

Toàn bộ 22 migration và 21 ORM/API có expected/actual từng mã trong JSON gốc. JUnit giữ danh sách 299 test trong 48 suite; 6 mapping nằm trong 299, không cộng hai lần. Tải 4 file kiểm SHA với bytes fixture trước migration.

Quan sát browser lần đầu dùng AX diff không chứa cả cây; đã yêu cầu full AX và lưu ghi chú, không nhận probe đó là kết quả ứng dụng. Kết quả chốt dùng nội dung đầy đủ và ảnh sau tải lại.

| Kiểm | Expected và actual | Kết quả |

|---|---|---|

| Backend hồi quy | 299/299, 0 lỗi, 0 skipped; clean verify/build thành công | Đạt |

| Frontend hồi quy | 69/69 và build; cùng mã nguồn, log từ run-03 | Đạt |

| Migration sạch/legacy | 22/22, 14 bảng; dữ liệu, quan hệ và 4 file giữ nguyên | Đạt |

| ORM/API sau migrate | 21/21; 2 backend validate, quyền 403 và file SHA khớp | Đạt |

| Đọc nguồn C=0/1/2 | 6/6 phép đo; đúng1+C request; chưa là trang global mới | Đạt |

| Browser Student | Điểm 0, feedback và file đúng sau tải lại và mở lại bài | Đạt |

| Hợp đồng01/02 | 9 và 11 mục review thiết kế, 4 nhóm đã duyệt; không tính TC runtime | Đạt thiết kế |

| Bảo toàn bản đang dùng | 11 bảng khớp trước–sau; dữ liệu người dùng được giữ nguyên | Đạt |

## 6. Kết luận và tiếp tục

GATE 06-03 Đạt sau khi Word được render/xem từng trang và gửi. Run-03 lỗi JAR, các log/probe công cụ và mã thoát của print cuối giữ đúng lịch sử; không ghi đè thành chạy thành công.

Bước tiếp theo trong phạm vi được giao: kiểm lại 06.04 trên DB harness riêng, gồm 47 SQL, 9 restart và 4 persistence; tạo/kiểm/gửi Word rồi mới chốt toàn STAB-06. Chưa sang 07 hoặc commit/push.

Giữ ứng dụng 15174/18080 và DB 5433 của người dùng. Hai backend thử và frontend 15190 được dừng khi bàn giao 03 để chuẩn bị restart container riêng ở 04; dữ liệu/file thử giữ lại.

Bằng chứng gốc:

[JUnit299 test](junit-summary.json)

[Log backend đầy đủ đã loại secret](backend-full-verify.txt)

[Frontend và hash dùng lại](frontend-reuse.json)

[Migration22mục](migration-results.json)

[ORM/API21mục](orm-api-results.json)

[6 phép đo nguồn](composition-results.json)

[Review hợp đồng01/02](contracts-review.json)

[Browser và tải lại](browser-result.json)

[Ghi nhận lỗi xuất chữ](console-output-recovery.json)

[Bản sao173 file](isolated-source-proof.json)

[Quyền tiếp tục](authorization.json)

Kiểm Word: đã xem 5/5 trang bản cuối; [hash/trang/ảnh/link](document-validation.json).
