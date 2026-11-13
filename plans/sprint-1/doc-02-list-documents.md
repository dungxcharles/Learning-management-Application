# DOC-02 — Xem danh sách tài liệu

[Sprint 1](README.md)

- **Nguồn:** [Spec](../../Spec.md) DOC-02, AC-DOC-02. [API](../../docs/api.md) · [ERD](../../docs/erd.md) · [Mockup](../../docs/mockups/README.md).
- **Cần trước:** [DOC-01](doc-01-upload-document.md), [CL-02](cl-02-class-views.md)
- **Đầu ra:** Danh sách tài liệu mới nhất trước cho thành viên lớp.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `DOC-02.01` | Truy vấn theo lớp sau khi kiểm quyền | Không trả tài liệu của lớp khác. |
| `DOC-02.02` | Ánh xạ tên file, dung lượng, định dạng và ngày đăng | UI nhận đủ thông tin theo DOC-02. |
| `DOC-02.03` | Dựng danh sách và trạng thái tải/rỗng | Teacher và Student có cùng danh sách, thao tác hiển thị theo quyền. |
| `DOC-02.04` | Đối chiếu thứ tự và metadata với dữ liệu đã đăng | Bản ghi mới hơn hiển thị trước. |

## Điều kiện hoàn tất

Teacher chủ lớp và Student thuộc lớp thấy đúng metadata và đúng phạm vi lớp.
