# FE-AUTH-01 — Đăng nhập, đăng ký, demo, hồ sơ, đổi mật khẩu

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) AU-01..06, §5.1, §9.1 nhóm 1-2; [ui-spec](../../docs/ui-spec.md) §2 FE-D-07, §6.4.
- **Cần trước:** [FE-SET-01](fe-set-01-foundation.md)
- **Đầu ra:** Các trang `/login`, `/register`, `/profile` chạy bằng mock.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-AUTH-01.01` | Dựng form Đăng nhập có `<label>`, lỗi dưới trường, Loading chống bấm đúp; sai mật khẩu hiện lỗi `401` | Đúng tài khoản seed vào `/classes`. |
| `FE-AUTH-01.02` | Thêm nút **Demo as Teacher** và **Demo as Student** | Một cú bấm vào thẳng đúng vai trò. |
| `FE-AUTH-01.03` | Dựng form Đăng ký (username, password, confirm, display name, role) theo §5.1; trùng username, hai mật khẩu lệch, sai định dạng đều báo lỗi đúng trường | Đăng ký xong chuyển sang đăng nhập. |
| `FE-AUTH-01.04` | Dựng `/profile`: xem username/role, sửa Display Name (2–100 ký tự), form đổi mật khẩu | Không sửa được username/role. |
| `FE-AUTH-01.05` | Nút Đăng xuất ở header xóa phiên; mọi `401` về `/login` | F5 khi đang đăng nhập vẫn giữ phiên. |

## Điều kiện hoàn tất

AC-AU-01..06 đạt ở mức giao diện, chữ tiếng Anh, build đạt. Chạy các TC ở [docs/tests/ui/fe-auth-01.md](../../docs/tests/ui/fe-auth-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
