# STAB-06.02 — Phương án Notifications để duyệt

Ngày 09/12/2026. Trạng thái: **đề xuất đã viết, chờ người giao việc chốt**. Chưa sửa database hoặc code ứng dụng. Phần còn lại của STAB-06 chỉ được làm sau khi chốt hợp đồng này.

## 1. Dữ liệu sẽ bổ sung

Thêm giờ Publish nullable cho Quiz/Assignment; dữ liệu cũ giữ trống, không lấy Deadline làm giờ giao. Thêm số phiên bản lần đổi điểm cho Submission. Thêm3bảng: trạng thái kích hoạt tính năng, sự kiện thành công, và thông báo riêng của từng người nhận. Tổng14bảng, giữ11bảng/dữ liệu/file hiện hành.

Migration dùng SQL có phiên bản, không thêm thư viện quản lý migration và không tự chạy lúc mở app. 06.03 thử cả database sạch và legacy riêng; không áp lên database đang dùng của bạn. 06.04 thử rollback, chống trùng, lưu trạng thái đọc và cutoff qua restart.

**Cần chốt1:** đồng ý cấu trúc này và cách quản lý migration bằng SQL có kiểm chứng.

## 2. Bật một lần khi tính năng đã sẵn sàng

Migration ở06 chưa bật Notifications. Đến STAB-10, sau khi phần tạo/đọc thông báo hoạt động, mới ghi thời điểm kích hoạt bằng giờ server một lần. Thời điểm này lưu trong database, không đổi khi F5 hoặc restart. Không tạo bù thông báo từ dữ liệu cũ hoặc khi có thành viên mới.

Một bài Assignment cũ vẫn có thông báo khi được sửa điểm mới sau kích hoạt. Teacher mở trang Notifications được nhưng empty. Không gửi thông báo từ join, nộp/thay file, Draft hoặc thao tác lỗi.

**Cần chốt2:** bật tại STAB-10, không bật ngay khi migration06 và không backfill lịch sử.

## 3. Chống trùng và ghi nhận đúng thành viên

Mỗi sự kiện có identity theo tài nguyên và phiên bản, mỗi người nhận có tối đa một thông báo cho sự kiện đó. Điểm null→0→8→0 tạo ba sự kiện riêng. Lưu lại cùng điểm hoặc chỉ đổi feedback không có sự kiện. Hai tài liệu trùng tên hoặc hai sự kiện cùng giờ vẫn tách riêng.

Lưu nội dung/điểm và thông báo cùng một transaction: thành công cùng nhau hoặc rollback cùng nhau. Gửi lại sự kiện đã có không thêm người vừa join vào danh sách người nhận cũ.

Để tránh race join/leave đúng lúc Publish/upload/chấm, đề xuất thống nhất thứ tự khóa class trước tài nguyên và Submission/membership, lấy giờ sau khóa. Code hiện tại chưa có đầy đủ cơ chế này; STAB-10 phải bổ sung và kiểm cạnh tranh, giữ nguyên guard Deadline/fileVersion/pending/stale. Đây là thay đổi dùng chung cần review kỹ.

**Cần chốt3:** identity/transaction/snapshot như trên; cho phép sửa đồng bộ khóa trong các luồng liên quan ở STAB-10. Rủi ro cần kiểm là chờ khóa/deadlock và lỗi ghi thông báo làm rollback thao tác gốc; không thêm queue hoặc dịch vụ mới.

## 4. Đọc thông báo và mở đúng nội dung

Ba API: lấy danh sách, đánh dấu một mục đã đọc, kiểm quyền và tìm đích mở. Người nhận luôn lấy từ phiên đăng nhập server. Bấm một mục chỉ lưu readAt của mục đó; F5/đăng nhập lại vẫn giữ. Khi đổi tài khoản phải dọn dữ liệu và bỏ phản hồi cũ.

Nếu target bị xóa hoặc mất quyền, giữ một dòng generic “Content unavailable”, không trả tên lớp/nội dung/điểm/đích riêng tư. Người nhận vẫn đánh dấu dòng đó đã đọc được. Giải quyết đích sau khi đánh dấu đọc; target không còn không làm mất trạng thái đã đọc. Mở đúng item trong lớp, không tự bắt đầu Quiz hoặc tải file. API chi tiết/download kiểm quyền lại.

**Cần chốt4:** API list/read/target và cách xử lý nội dung không còn quyền như trên. Đợt này không thêm realtime/email/push/mark-all hoặc thông báo Teacher.

## 5. Trình tự sau khi được duyệt

1. Chốt06.02 sau khi ghi nhận quyết định; không dùng sự đồng ý thay kết quả test.
2. Làm06.03 migration/schema trên DB sạch và legacy riêng, kiểm counts/quan hệ/file/ORM; báo cáo Word và ảnh/log trước–sau.
3. Làm06.04 harness DB thật, kiểm rollback/uniqueness/cutoff/readAt/restart; đủ4/4GATE mới chốt STAB-06.
4. Producer/API ở10, UI ở11, hồi quy tích hợp ở12. publishedAt writer/DTO và deep-link phải hoàn tất ở08/09 trước nghiệm thu global/Stream. Chưa thực hiện các phần này trong06.

API và ERD chi tiết đã ghi tại docs/api.md và docs/erd.md, mục STAB-06.02; snapshot nằm cùng hồ sơ này. Thiết kế không đổi Spec hoặc expected của13TC Notifications. Các TC sản phẩm và migration hiện **Chưa chạy**.

## Quyết định

Người chốt: chờ người giao việc. Thời điểm: chưa có. Kết quả: **CHƯA DUYỆT**. Nếu duyệt cả4mục, có thể trả lời “Đồng ý4mục, tiếp tục06.03”; nếu cần đổi, nêu số mục và nội dung.
