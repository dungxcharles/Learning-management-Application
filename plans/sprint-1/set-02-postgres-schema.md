# SET-02 — Khởi tạo PostgreSQL và quản lý schema

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) §8.1, §13.2, NFR-06. [ERD](../../docs/erd.md).
- **Cần trước:** [SET-01](set-01-local-environment.md)
- **Đầu ra:** PostgreSQL có schema nhất quán cho backend trên môi trường phát triển.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `SET-02.01` | Rà Compose, cấu hình datasource, schema SQL và ERD | Xác định điểm kết nối, volume và các khác biệt giữa schema dự kiến và hiện có. |
| `SET-02.02` | Chốt một cách áp dụng schema và cách cập nhật DB đã có | Ghi nơi quản lý DDL và thứ tự áp dụng theo cấu hình đang dùng. |
| `SET-02.03` | Khởi động PostgreSQL theo cấu hình của repo | Xác nhận DB healthy và kết nối qua thông số dành cho backend. |
| `SET-02.04` | Áp dụng schema vào DB sạch | Đối chiếu tên bảng, khóa ngoại, ràng buộc duy nhất và kiểu trường quan trọng với §8.1. |
| `SET-02.05` | Kiểm đường chạy lại và dữ liệu đã lưu sau lần khởi động lại | Xác nhận quy trình áp dụng lại có hành vi rõ ràng và không làm mất dữ liệu phát triển. |

## Điều kiện hoàn tất

Tạo được DB sạch, backend kết nối được và dữ liệu còn sau khi khởi động lại theo quy trình đã chốt.
