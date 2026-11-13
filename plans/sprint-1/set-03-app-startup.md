# SET-03 — Xác minh đường chạy backend và frontend

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §10.2, §13.2–13.3.
- **Cần trước:** [SET-02](set-02-postgres-schema.md)
- **Đầu ra:** Đường khởi chạy có thể lặp lại cho DB, backend và frontend.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `SET-03.01` | Đối chiếu cấu hình backend và proxy frontend | Chốt URL gốc, cổng và prefix API dùng khi phát triển. |
| `SET-03.02` | Build và khởi động backend với DB đã chuẩn bị | Ghi nhận ứng dụng khởi động, kết nối DB và xử lý được request đã có. |
| `SET-03.03` | Cài phụ thuộc và build frontend theo công cụ đã chốt | Xác nhận kết quả build và lệnh chạy local. |
| `SET-03.04` | Khởi động frontend và kiểm đường gọi API qua proxy | Phân biệt lỗi định tuyến, lỗi phiên và lỗi kết nối bằng phản hồi thực tế. |
| `SET-03.05` | Ghi trình tự khởi động và cách nhận biết từng dịch vụ đã sẵn sàng | Nhóm có chỉ dẫn tối thiểu để lặp lại trên máy khác. |

## Điều kiện hoàn tất

Hai ứng dụng build và khởi động được, trình duyệt gọi được backend qua URL API của dự án.
