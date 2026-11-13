# STO-01 — Dịch vụ lưu file dùng chung

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §5.3, §8.4, NFR-03, NFR-05. [ERD](../../docs/erd.md).
- **Cần trước:** [SET-03](set-03-app-startup.md)
- **Đầu ra:** Lưu, đọc, thay và xóa file nội bộ dùng chung cho DOC và AS.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `STO-01.01` | Tách bộ quy tắc kiểm file dùng chung và danh sách định dạng theo module | Có giới hạn byte, điều kiện file rỗng, phần mở rộng và MIME. |
| `STO-01.02` | Quy định metadata file và đường dẫn nội bộ | Tên UUID trên ổ đĩa, tên gốc và kích thước được lưu cho lần tải xuống. |
| `STO-01.03` | Ghi file mới vào kho và xác nhận ghi hoàn tất trước khi đổi metadata | DB chỉ trỏ đến file đã ghi thành công. |
| `STO-01.04` | Thiết kế điểm cập nhật metadata trong giao dịch và dọn file mới khi lưu DB thất bại | Metadata và file đang dùng được bảo toàn khi thay lỗi. |
| `STO-01.05` | Thu hồi truy cập và dọn file cũ sau khi commit | Luồng đọc chỉ tìm file hiện hành qua API có kiểm quyền. |
| `STO-01.06` | Xác định cách ghi nhận lỗi dọn file và xử lý lại | Có cách tìm file mồ côi mà không xóa nhầm file còn được tham chiếu. |

## Điều kiện hoàn tất

File chỉ tải qua API được phép, lần thay thất bại giữ file cũ và file hết hiệu lực bị thu hồi theo Spec.
