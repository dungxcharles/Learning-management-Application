# SET-03 — Xác minh đường chạy backend và frontend

[Danh mục kiểm thử](../README.md) · [Plan SET-03](../../../plans/sprint-1/set-03-app-startup.md)

**Nguồn kết quả mong đợi** · [Spec.md](../../../Spec.md) §10.2, §13.2–13.3, plan SET-03.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-SET-03-01` | DB đã sẵn sàng theo SET-02 | Build và chạy backend/frontend bằng lệnh của repo, mở trình duyệt và gọi một route API hiện có qua frontend | Cả hai build và khởi động thành công. Request tới backend theo prefix dự án và nhận phản hồi đúng hợp đồng của route, có thể tái lập bằng hướng dẫn. |
