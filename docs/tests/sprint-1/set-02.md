# SET-02 — Khởi tạo PostgreSQL và quản lý schema

[Danh mục kiểm thử](../README.md) · [Plan SET-02](../../../plans/sprint-1/set-02-postgres-schema.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) §8.1, §13.2, NFR-06.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-SET-02-01` | Có môi trường SET-01 và DB phát triển riêng | Khởi động PostgreSQL theo Compose, áp dụng quy trình schema đã thống nhất và kiểm cấu trúc DB | Backend dùng được thông số kết nối. Bảng, khóa ngoại, khóa duy nhất và kiểu dữ liệu khớp §8.1. |
| `TC-SET-02-02` | DB đã áp dụng schema và có bản ghi mẫu | Khởi động lại ứng dụng/DB với cấu hình lưu trữ đã chốt, đọc lại bản ghi | Dữ liệu còn nguyên. Ghi rõ trình tự áp dụng schema và khởi động lại. |
