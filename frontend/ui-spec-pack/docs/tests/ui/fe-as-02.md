# FE-AS-02 — Assignment (Teacher): danh sách bài nộp và chấm điểm

[Danh mục kiểm thử UI](README.md) · [Plan FE-AS-02](../../../plans/ui/fe-as-02-assignment-grading.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) AS-06..08, §9.4, mockup `06-grading-teacher.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-AS-02-01` | Assignment chưa tới Deadline | Mở bài nộp | Ô điểm bị khóa kèm lý do. |
| `TC-FE-AS-02-02` | Assignment quá hạn, có bài `Submitted` | Nhập 10.5; rồi 7.555; rồi 8.5 kèm nhận xét | Hai lần đầu báo lỗi. Lần ba lưu, trạng thái thành `Graded`. |
| `TC-FE-AS-02-03` | Bài đã `Graded` | Sửa điểm thành 0 | Lưu được, điểm hiển thị `0.00`. |
