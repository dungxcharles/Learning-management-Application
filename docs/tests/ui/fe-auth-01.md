# FE-AUTH-01 — Đăng nhập, đăng ký, demo, hồ sơ, đổi mật khẩu

[Danh mục kiểm thử UI](README.md) · [Plan FE-AUTH-01](../../../plans/ui/fe-auth-01-auth-profile.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) AU-01..06, §5.1, §9.1 nhóm 1-2; [ui-spec](../../../docs/ui-spec.md) §2 FE-D-07, §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-AUTH-01-01` | Có tài khoản seed | Đăng nhập đúng; rồi đăng nhập sai mật khẩu | Đúng thì vào `/classes`. Sai thì báo lỗi, không vào. |
| `TC-FE-AUTH-01-02` | Có một Teacher và một Student | Mở `/login`; đăng nhập lần lượt hai tài khoản | Không còn nút demo (`FE-D-07` hết hiệu lực). Mỗi lần vào đúng giao diện vai trò. |
| `TC-FE-AUTH-01-03` | Đã có username `student_demo` | Đăng ký trùng; bỏ trống; xác nhận mật khẩu sai | Mỗi lần báo lỗi đúng trường, dữ liệu hợp lệ ở trường khác giữ nguyên. |
| `TC-FE-AUTH-01-04` | Đã đăng nhập | Sửa Display Name 1 ký tự rồi 2 ký tự; đổi mật khẩu sai mật khẩu cũ | 1 ký tự bị chặn. 2 ký tự lưu được. Sai mật khẩu cũ báo lỗi. |
