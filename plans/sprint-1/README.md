# Sprint 1 — Nền tảng, xác thực, lớp và tài liệu

[Roadmap](../../PLAN.md) · [Trạng thái hiện tại](../../CURRENT.md) · [Spec](../../Spec.md)

**Đầu ra.** Teacher và Student đăng nhập, tạo hoặc vào lớp, đăng và tải tài liệu theo quyền.

**Đọc theo phạm vi.** §5.1, §5.3, §7.1–7.3, §9 và §12.1–12.3.

Sau khi xác minh đường chạy local, có thể triển khai kho file và khung giao diện song song. Sau AU-04, tách luồng tài khoản, lớp và tài liệu theo phụ thuộc trong bảng. Cột “Cần trước” ghi phụ thuộc trực tiếp. Vai trò phụ trách xem Spec §13.1.

| Case | Cần trước |
|---|---|
| [SET-01 · Rà môi trường phát triển](set-01-local-environment.md) | — |
| [SET-02 · Khởi tạo PostgreSQL và quản lý schema](set-02-postgres-schema.md) | [SET-01](set-01-local-environment.md) |
| [SET-03 · Xác minh đường chạy backend và frontend](set-03-app-startup.md) | [SET-02](set-02-postgres-schema.md) |
| [UI-01 · Layout, định tuyến và trạng thái dùng chung](ui-01-shared-ui.md) | [SET-03](set-03-app-startup.md) |
| [STO-01 · Dịch vụ lưu file dùng chung](sto-01-shared-file-storage.md) | [SET-03](set-03-app-startup.md) |
| [AU-01 · Đăng ký tài khoản](au-01-register.md) | [SET-03](set-03-app-startup.md), [UI-01](ui-01-shared-ui.md) |
| [AU-02 · Đăng nhập và cấp JWT](au-02-login.md) | [AU-01](au-01-register.md) |
| [AU-04 · Phân quyền tài nguyên ở backend](au-04-access-control.md) | [AU-02](au-02-login.md) |
| [AU-03 · Khôi phục phiên và đăng xuất](au-03-session-logout.md) | [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md) |
| [AU-05 · Xem và cập nhật hồ sơ](au-05-profile.md) | [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md) |
| [AU-06 · Đổi mật khẩu và thay phiên](au-06-change-password.md) | [AU-03](au-03-session-logout.md), [AU-05](au-05-profile.md) |
| [CL-01 · Tạo lớp và sinh mã tham gia](cl-01-create-class.md) | [AU-04](au-04-access-control.md), [UI-01](ui-01-shared-ui.md) |
| [CL-03 · Tham gia lớp bằng mã](cl-03-join-class.md) | [CL-01](cl-01-create-class.md), [AU-04](au-04-access-control.md) |
| [CL-02 · Danh sách, chi tiết và sửa lớp](cl-02-class-views.md) | [CL-01](cl-01-create-class.md), [CL-03](cl-03-join-class.md) |
| [CL-04 · Rời lớp và xóa thành viên](cl-04-leave-remove-member.md) | [CL-02](cl-02-class-views.md) |
| [CL-05 · Xóa lớp rỗng](cl-05-delete-class.md) | [CL-01](cl-01-create-class.md), [CL-02](cl-02-class-views.md), [CL-04](cl-04-leave-remove-member.md) |
| [DOC-01 · Đăng tài liệu lớp](doc-01-upload-document.md) | [CL-01](cl-01-create-class.md), [AU-04](au-04-access-control.md), [STO-01](sto-01-shared-file-storage.md), [UI-01](ui-01-shared-ui.md) |
| [DOC-02 · Xem danh sách tài liệu](doc-02-list-documents.md) | [DOC-01](doc-01-upload-document.md), [CL-02](cl-02-class-views.md) |
| [DOC-03 · Tải tài liệu qua API riêng tư](doc-03-download-document.md) | [DOC-01](doc-01-upload-document.md), [AU-04](au-04-access-control.md), [STO-01](sto-01-shared-file-storage.md) |
| [DOC-04 · Sửa tài liệu và thay file](doc-04-edit-document.md) | [DOC-01](doc-01-upload-document.md), [DOC-02](doc-02-list-documents.md), [DOC-03](doc-03-download-document.md) |
| [DOC-05 · Xóa tài liệu và thu hồi file](doc-05-delete-document.md) | [DOC-03](doc-03-download-document.md), [DOC-02](doc-02-list-documents.md), [DOC-04](doc-04-edit-document.md) |

## Hoàn tất sprint

Đối chiếu luồng đăng nhập → vào lớp → đăng và tải tài liệu. Ghi phần kiểm cạnh tranh cần chạy lại sau khi có luồng Quiz và Assignment.
