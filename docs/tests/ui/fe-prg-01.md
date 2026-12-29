# FE-PRG-01 — Tiến độ học tập (Teacher)

[Danh mục kiểm thử UI](README.md) · [Plan FE-PRG-01](../../../plans/ui/fe-prg-01-progress.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) LP-01..04, §5.5, §9.1 nhóm 10, mockup `08-progress-teacher.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-PRG-01-01` | Assignment chưa chấm bài nào | Chọn bài đó | `Average`, `Highest`, `Lowest` đều `—`. |
| `TC-FE-PRG-01-02` | Assignment có một bài chấm 0 và một bài chấm 8 | Chọn bài đó | `Average` 4, `Highest` 8, `Lowest` 0. |
| `TC-FE-PRG-01-03` | Lớp chưa có học sinh hoặc chưa có Quiz | Mở tab | Hiện Empty State. |
| `TC-FE-PRG-01-04` | Đang xem số liệu | Polling mất mạng, `500`, `503`; mạng có lại; polling `403`, `404`; đổi bài khi phản hồi cũ chưa về | Lỗi tạm thời: giữ thẻ và bảng, có cảnh báo, tự mất khi tải được. `403`/`404`: xóa số liệu, hiện lỗi. Bài mới không hiện số liệu hay cảnh báo của bài cũ. |
| `TC-FE-PRG-01-05` | Số liệu 100 học sinh; điểm `10`, `6.67` và chưa có điểm; cả Quiz lẫn Assignment | Mở ở bề rộng 768, 1023, 1024, 1211, 1280, 1366, 1920 px | Không thẻ nào có `scrollWidth` lớn hơn `clientWidth`. Từ 1211 px đủ 6 thẻ một hàng và thanh tab không cuộn ngang. |
