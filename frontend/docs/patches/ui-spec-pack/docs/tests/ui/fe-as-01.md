# FE-AS-01 — Assignment (Teacher): danh sách, soạn, giao, khóa sửa, xóa

[Danh mục kiểm thử UI](README.md) · [Plan FE-AS-01](../../../plans/ui/fe-as-01-assignment-teacher.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) AS-01, AS-02, AS-09, AS-10, §8.3, §9.1 nhóm 8, mockup `03-assignment-create-teacher.png`.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-AS-01-01` | Assignment Draft | Giao khi thiếu Instructions; rồi đủ | Lần đầu báo lỗi. Lần sau thành `Published`. |
| `TC-FE-AS-01-02` | Assignment có bài nộp, chưa chấm | Sửa Instructions; rút ngắn Deadline; gia hạn Deadline | Hai thao tác đầu bị chặn. Gia hạn được. |
| `TC-FE-AS-01-03` | Assignment có bài đã chấm | Gia hạn Deadline; xóa | Cả hai bị chặn với lý do. |
