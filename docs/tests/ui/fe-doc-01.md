# FE-DOC-01 — Tài liệu lớp học

[Danh mục kiểm thử UI](README.md) · [Plan FE-DOC-01](../../../plans/ui/fe-doc-01-documents.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) DOC-01..05, §5.3, §9.1 nhóm 5, mockup `02-documents.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-DOC-01-01` | Teacher trong lớp A | Đăng file `.pdf` hợp lệ; rồi file `.exe`; rồi file giả lập 11 MB | PDF lên danh sách. `.exe` và 11 MB báo lỗi, không có bản ghi mới. |
| `TC-FE-DOC-01-02` | Student trong lớp A | Mở Documents | Chỉ thấy Tải xuống, không có nút Đăng/Sửa/Xóa. |
| `TC-FE-DOC-01-03` | Teacher sửa tài liệu | Chỉ đổi Title, không chọn file | Title đổi, file cũ giữ nguyên. |
| `TC-FE-DOC-01-04` | Lớp B trống | Mở Documents | Hiện Empty State. |
| `TC-FE-DOC-01-05` | Teacher đang đăng tài liệu, mạng chậm | Bấm nền, Escape, Cancel; server trả `500`; rồi lặp lại với `413` | Modal không đóng khi đang gửi. Lỗi hiện trong modal, giữ tiêu đề, mô tả và file. Gửi lại chỉ tạo một bản ghi. |
| `TC-FE-DOC-01-06` | Teacher đăng tài liệu mới | Đứt mạng trước khi server nhận; rồi server đã lưu nhưng mất phản hồi | Báo tài liệu có thể đã được lưu, giữ modal, danh sách tải lại một lần, không tự gửi lại. |
| `TC-FE-DOC-01-07` | Teacher đang gửi một file; rồi 3 file có 1 file lỗi | Bấm Back của trình duyệt | Kết quả báo bằng toast (nhiều file: tổng số thành công và thất bại). Người dùng ở nguyên màn hình mới. |
| `TC-FE-DOC-01-08` | Có tài liệu PDF | Mở xem trước, chờ PDF tải xong, `Tab` hết vòng, bấm Escape | Focus ở nút đóng cả sau khi PDF tải xong. Nút đóng tới được bằng bàn phím. Đóng xong focus về nút đã mở. |
| `TC-FE-DOC-01-09` | Tài liệu đăng lúc `2026-12-31T17:30:00Z` | Mở danh sách ở 3 múi giờ của trình duyệt | Cột `Date posted (GMT+7)` luôn là `01/01/2027 00:30`. |
