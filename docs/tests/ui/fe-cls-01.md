# FE-CLS-01 — Lớp học: danh sách, khung lớp, thành viên, rời/xóa

[Danh mục kiểm thử UI](README.md) · [Plan FE-CLS-01](../../../plans/ui/fe-cls-01-classes.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) CL-01..06, §9.1 nhóm 3-4, mockup `01-class-list.png`; [ui-spec](../../../docs/ui-spec.md) §5.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-CLS-01-01` | Teacher đăng nhập | Tạo lớp với tên hợp lệ; rồi để trống tên | Lớp mới có Join Code 6 ký tự. Để trống báo lỗi dưới trường. |
| `TC-FE-CLS-01-02` | Student chưa vào lớp B | Nhập mã lớp B bằng chữ thường; rồi nhập mã sai | Vào được lớp (mã chuẩn hóa). Mã sai báo lỗi. |
| `TC-FE-CLS-01-03` | Lớp A có học sinh đã làm bài | Teacher xóa học sinh đó; Student đó bấm Rời lớp | Cả hai báo `409` có lý do, tư cách thành viên giữ nguyên. |
| `TC-FE-CLS-01-04` | Lớp A có dữ liệu, lớp B trống | Teacher xóa lớp A rồi lớp B | Lớp A bị chặn với lý do. Lớp B xóa được. |
| `TC-FE-CLS-01-05` | Teacher ở lớp có mô tả | Mở Edit Class, sửa rồi đóng bằng Cancel, nền, Escape; mở lại; xóa hết mô tả và lưu; lưu khi server lỗi | Mở lại luôn thấy giá trị đã lưu. Mô tả rỗng lưu được. Lưu lỗi thì giữ nội dung đang sửa. |
| `TC-FE-CLS-01-06` | Có Join Code trên màn hình | Bấm sao chép khi được phép; bị từ chối; không có clipboard | Chỉ báo thành công sau khi ghi xong. Hai trường hợp sau báo lỗi, hướng dẫn chép thủ công. Console không có lỗi. |
| `TC-FE-CLS-01-07` | Đang gửi tạo/vào/xóa/sửa lớp | Bấm Back của trình duyệt | Không bị tự điều hướng. Lỗi báo bằng toast. Modal của lớp cũ không hiện ở lớp khác. |
| `TC-FE-CLS-01-08` | Teacher mở Edit Class, rồi mở Create Class | Lưu tên chỉ có khoảng trắng; tên 1–2 ký tự; tên 151 ký tự; tên 3 và 150 ký tự | Ba trường hợp đầu báo lỗi trong modal, không gửi request. Hai trường hợp sau lưu được. |
| `TC-FE-CLS-01-09` | Teacher tạo lớp | Server đã tạo nhưng mất phản hồi; đứt trước khi server nhận; server trả `500` | Hai trường hợp đầu báo lớp có thể đã được tạo, tải lại danh sách, giữ form, không tự gửi lại. `500` giữ thông báo lỗi cũ. |
| `TC-FE-CLS-01-10` | Lớp có `created_at` = `2026-12-31T17:30:00Z` | Mở `/classes` khi trình duyệt ở UTC, Asia/Ho_Chi_Minh, America/Los_Angeles | Luôn hiện `Created 01/01/2027 00:30 GMT+7`. Thẻ lớp không vỡ ở 1366×768. |
