# STAB-06.02 — Chốt hợp đồng / run-02

2026-12-09T18:46:27.069416+07:00, Codex. Nhánh feat/stabilization-navigation; HEAD8dd8d3c. Lượt run-02; baseline DB riêng11bảng, app15186/18086, Docker5434.

## 1. Mục tiêu/phạm vi

Chốt GATE-STAB-06-02 theo quyết định mới của người giao việc. Đối chiếu TC-STAB-DATA-02 phần thiết kế và AC-NOTI-01..06; chưa nghiệm thu producer/endpoint/UI.

## 2. Hiện trạng ban đầu

Run-01 đã rà11mục hợp đồng nhưng còn chờ duyệt4nhóm. Lượt cũ giữ nguyên; chưa thay schema, chưa có thông báo runtime.

## 3. Các bước đã xử lý

Lưu lời duyệt trực tiếp trong chat: “Tôi duyệt cả 4 mục bạn tiếp tục đi”, người chốt là người giao việc; ghi recordedAt và SHA proposal trong approval.json.

Đối chiếu lại11mục với phương án đã duyệt; API/ERD chỉ cập nhật trạng thái duyệt, không đổi nội dung4quyết định hoặc Spec/expected.

Chụp trước–sau hồ sơ bằng browser trong chat, lưu snapshot và tạo báo cáo Word cho lượt chốt. Chỉ bắt đầu migration sau khi đủ bàn giao06.02.

## 4. Kết quả sau và ảnh

![Trước: hồ sơ chưa ghi nhận quyết định; source API/ERD và review run-01, không phải màn hình Notifications.](before.jpg)

Trước: hồ sơ chưa ghi nhận quyết định; source API/ERD và review run-01, không phải màn hình Notifications.

![Sau: ghi nhận lời duyệt4mục trong approval.json và API/ERD; schema/API runtime chưa thay đổi. Cùng browser/viewport1280×720; bitmap trước1280×720, sau1280×720.](after.jpg)

Sau: ghi nhận lời duyệt4mục trong approval.json và API/ERD; schema/API runtime chưa thay đổi. Cùng browser/viewport1280×720; bitmap trước1280×720, sau1280×720.

## 5. Kiểm và kết quả

|Mục|Expected/actual|Kết quả|
|---|---|---|
|1|Nhóm1 được chốt đúng proposal; không mở rộng phạm vi.|Đạt|
|2|Nhóm2 được chốt đúng proposal; không mở rộng phạm vi.|Đạt|
|3|Nhóm3 được chốt đúng proposal; không mở rộng phạm vi.|Đạt|
|4|Nhóm4 được chốt đúng proposal; không mở rộng phạm vi.|Đạt|
|Review|11mục thiết kế đã đối chiếu; quyết định đã có nguồn/người/thời điểm.|Đạt|
|History|Run-01 giữ nguyên; không nhận migration/producer/AC đã đạt.|Đạt|

GATE06-02 Đạt thiết kế và quyết định sau khi hồ sơ được render/kiểm/bàn giao. Đây là6mục kiểm hồ sơ, không phải6TC sản phẩm. Source ứng dụng/schema chưa thay đổi.

Word cuối được render không mạng, input/font readonly; kiểm từng trang và SHA tại document-validation.json.

[Word](report.docx), [validation](document-validation.json), [approval](approval.json), [review](contract-review.json).

## 6. Kết luận và tiếp tục

STAB-06.02 Đạt; STAB-06 đạt2/4GATE sau bàn giao, còn migration06.03 và harness06.04. Không nâng AC sản phẩm từ quyết định thiết kế.

Tiếp06.03 trên DB sạch/legacy riêng, bảo toàn counts/quan hệ/file và ORMvalidate. Giữ app15186/18086/DB cũ; viewer15187 dùng ảnh tạm. Không commit/push.
