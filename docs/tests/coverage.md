# Ma trận kiểm thử xuyên module

[Nguồn Spec](../../Spec.md) · [Danh mục kiểm thử](README.md)

## Ngoại lệ và thao tác đồng thời (§11)

| Tình huống | Phạm vi | Case tham chiếu |
|---|---|---|
| §11.1 | Hai yêu cầu vào lớp | [CL-03](sprint-1/cl-03.md) |
| §11.2 | Hai yêu cầu bắt đầu Quiz | [QZ-04](sprint-2/qz-04.md) |
| §11.3 | Sửa đề cùng lúc bắt đầu | [QZ-11](sprint-3/qz-11.md) |
| §11.4 | Xóa Assignment cùng lúc nộp | [AS-10](sprint-3/as-10.md) |
| §11.5 | Xóa thành viên cùng lúc có Attempt hoặc Submission | [CL-04](sprint-1/cl-04.md) |
| §11.6 | Autosave/nộp sát hạn và nhiều tab | [QZ-06](sprint-2/qz-06.md), [QZ-07](sprint-2/qz-07.md), [QZ-08](sprint-2/qz-08.md) |
| §11.7 | Mất kết nối sau nộp | [QZ-08](sprint-2/qz-08.md) |
| §11.8 | Đóng trình duyệt trước tự thu | [QZ-07](sprint-2/qz-07.md) |
| §11.9 | Nộp đúng hạn còn đang lưu hoặc upload gián đoạn | [AS-03](sprint-2/as-03.md), [AS-04](sprint-2/as-04.md), [AS-07](sprint-3/as-07.md) |
| §11.10 | JWT hết hạn khi upload | [AU-04](sprint-1/au-04.md) |
| §11.11 | Student ngoài quyền tải bài | [AS-06](sprint-2/as-06.md) |
| §11.12 | Chưa có điểm thống kê | [LP-04](sprint-3/lp-04.md) |
| §11.13 | Điểm 0 | [LP-04](sprint-3/lp-04.md), [AS-07](sprint-3/as-07.md) |
| §11.14 | Gia hạn Quiz đang diễn ra | [QZ-11](sprint-3/qz-11.md) |

## Yêu cầu phi chức năng (§10.1)

| Yêu cầu | Phạm vi | Case tham chiếu |
|---|---|---|
| NFR-01 | BCrypt và không trả mật khẩu/hash | [AU-01](sprint-1/au-01.md) |
| NFR-02 | JWT, tokenVersion và quyền tài nguyên | [AU-03](sprint-1/au-03.md), [AU-04](sprint-1/au-04.md), [DOC-03](sprint-1/doc-03.md) |
| NFR-03 | Định dạng và giới hạn file | [STO-01](sprint-1/sto-01.md), [DOC-01](sprint-1/doc-01.md), [AS-01](sprint-2/as-01.md) |
| NFR-04 | Chống bản ghi trùng và chấm khi trộn | [CL-03](sprint-1/cl-03.md), [QZ-04](sprint-2/qz-04.md), [QZ-05](sprint-2/qz-05.md), [AS-03](sprint-2/as-03.md) |
| NFR-05 | Giữ file và metadata cũ khi thay lỗi | [STO-01](sprint-1/sto-01.md), [DOC-04](sprint-1/doc-04.md), [AS-04](sprint-2/as-04.md) |
| NFR-06 | Dữ liệu bền sau reload và khởi động lại | [SET-02](sprint-1/set-02.md), [QZ-06](sprint-2/qz-06.md) |
| NFR-07 | Kiểm hạn dựa trên giờ server | [QZ-07](sprint-2/qz-07.md), [AS-05](sprint-2/as-05.md) |
| NFR-08 | Điểm và trạng thái nhất quán | [AS-08](sprint-3/as-08.md), [LP-04](sprint-3/lp-04.md) |
| NFR-09 | Giao diện theo vai trò và xác nhận | [UI-01](sprint-1/ui-01.md) |
| NFR-10 | Tải đồng thời và ngưỡng phản hồi | [QA-02](sprint-3/qa-02.md) |
