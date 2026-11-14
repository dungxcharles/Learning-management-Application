# FE-AS-03 — Assignment (Student): xem, nộp, thay file, xem điểm

[Danh mục kiểm thử UI](README.md) · [Plan FE-AS-03](../../../plans/ui/fe-as-03-assignment-student.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) AS-02..05, §9.4, mockup `04-assignment-student.png`; [ui-spec](../../../docs/ui-spec.md) §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-AS-03-01` | Assignment còn hạn, chưa nộp | Nộp `.pdf` hợp lệ; rồi chọn `.png` | PDF nộp được, trạng thái `Submitted`. `.png` báo lỗi. |
| `TC-FE-AS-03-02` | Đã nộp, còn hạn | Chọn file mới | Hiện cảnh báo thay thế; xác nhận thì ghi đè, `Submitted At` đổi. |
| `TC-FE-AS-03-03` | Đã quá hạn, không nộp | Mở chi tiết | Hiện `Missing`, điểm `—`, không còn nút nộp. |
| `TC-FE-AS-03-04` | Bài đã chấm | Mở chi tiết | Thấy điểm và Feedback. |
