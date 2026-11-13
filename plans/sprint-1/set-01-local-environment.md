# SET-01 — Rà môi trường phát triển

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §13.2.
- **Cần trước:** Có bản sao repo và quyền đọc cấu hình dự án.
- **Đầu ra:** Danh sách công cụ và thông số đủ để mọi thành viên chạy cùng cấu hình.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `SET-01.01` | Đọc khai báo phiên bản trong Maven, frontend và Compose | Ghi các yêu cầu có sẵn và chỉ rõ giá trị cần chốt nếu tài liệu cho nhiều lựa chọn. |
| `SET-01.02` | Đối chiếu Java và Maven trên máy | Xác nhận phiên bản phù hợp với cấu hình backend hoặc ghi chênh lệch. |
| `SET-01.03` | Đối chiếu Node và trình quản lý gói của frontend | Xác nhận công cụ phù hợp với dự án và cơ chế khóa phiên bản hiện có. |
| `SET-01.04` | Kiểm tra Docker và Compose | Xác nhận công cụ nhận cấu hình Compose và ghi điều kiện để khởi động DB. |
| `SET-01.05` | Kiểm kê biến môi trường, cổng, thư mục lưu file và cách truyền cấu hình | Chốt danh sách giá trị mẫu có thể chia sẻ và các giá trị bí mật phải được cấp riêng. |

## Điều kiện hoàn tất

Có phiên bản thực tế của từng công cụ và các giá trị cấu hình cần cung cấp.
