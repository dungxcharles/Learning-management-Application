# FE-AS-02 — Assignment (Teacher): danh sách bài nộp và chấm điểm

[Danh mục kiểm thử UI](README.md) · [Plan FE-AS-02](../../../plans/ui/fe-as-02-assignment-grading.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) AS-06..08, §9.4, mockup `06-grading-teacher.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-AS-02-01` | Assignment chưa tới Deadline | Mở bài nộp | Ô điểm bị khóa kèm lý do. |
| `TC-FE-AS-02-02` | Assignment quá hạn, có bài `Submitted` | Nhập 10.5; rồi 7.555; rồi 8.5 kèm nhận xét | Hai lần đầu báo lỗi. Lần ba lưu, trạng thái thành `Graded`. |
| `TC-FE-AS-02-03` | Bài đã `Graded` | Sửa điểm thành 0 | Lưu được, điểm hiển thị `0`. |
| `TC-FE-AS-02-04` | Có bài điểm 0, 6.67, 7.5, 10 và bài chưa chấm | Mở danh sách bài nộp rồi rời đi; mở lại, gõ `8.50`, chờ hơn 5 giây, lưu | Ô hiện `0`, `6.67`, `7.5`, `10` và ô trống. Chỉ mở ra thì không bị hỏi về thay đổi chưa lưu. Chữ `8.50` không bị polling đổi. Lưu xong ô hiện `8.5`. |
