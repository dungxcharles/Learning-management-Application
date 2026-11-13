# SET-01 — Rà môi trường phát triển

[Danh mục kiểm thử](../README.md) · [Plan SET-01](../../../plans/sprint-1/set-01-local-environment.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) §13.2, plan SET-01.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-SET-01-01` | Có checkout sạch và máy thành viên | Đọc yêu cầu trong manifest, so sánh kết quả kiểm phiên bản Java, Maven, Node, trình quản lý gói, Docker và Compose | Ghi từng phiên bản thực tế và điểm lệch. Các lựa chọn còn mở trong §13.2 cần được nhóm chốt. |
| `TC-SET-01-02` | Có cấu hình mẫu và biến môi trường | Đối chiếu cổng, datasource, JWT và thư mục file với hướng dẫn local | Liệt kê cấu hình cần cấp và xác nhận tài liệu dùng chung không chứa bí mật. |
