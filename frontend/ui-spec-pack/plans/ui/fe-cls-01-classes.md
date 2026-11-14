# FE-CLS-01 — Lớp học: danh sách, khung lớp, thành viên, rời/xóa

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) CL-01..06, §9.1 nhóm 3-4, mockup `01-class-list.png`; [ui-spec](../../docs/ui-spec.md) §5.
- **Cần trước:** [FE-AUTH-01](fe-auth-01-auth-profile.md)
- **Đầu ra:** `/classes` và khung lớp có tab theo vai trò, quy tắc 409 bấm ra được.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-CLS-01.01` | Dựng `/classes`: Teacher thấy lớp sở hữu + nút Tạo lớp (modal); Student thấy lớp đã tham gia + nút Nhập mã | Đúng theo vai trò; Empty State khi chưa có lớp. |
| `FE-CLS-01.02` | Modal tạo lớp (Class Name bắt buộc, Description tùy chọn) và modal nhập Join Code (chuẩn hóa chữ hoa, báo mã sai/đã ở trong lớp) | Lỗi dưới trường; thành công cập nhật danh sách. |
| `FE-CLS-01.03` | Dựng khung lớp `ClassDetailPage` với tab theo vai trò (§5); Teacher thấy Join Code kèm nút Copy (slot `ui-copy`) và sửa tên/mô tả | Student không thấy danh sách học sinh khác. |
| `FE-CLS-01.04` | Tab Members (Teacher): danh sách `Display Name`, `Username`, `Joined At`, nút Xóa thành viên qua `ConfirmModal` | Xóa học sinh đã làm bài/đã nộp báo `409` và làm mới. |
| `FE-CLS-01.05` | Student: nút Rời lớp; Teacher: nút Xóa lớp. Chặn bằng `409` + lý do khi lớp/học sinh còn dữ liệu | Lớp B (trống) xóa được, lớp A không. |

## Điều kiện hoàn tất

CL-01..05 đạt ở mức giao diện, Empty/Loading/409 hiển thị đúng, build đạt. Chạy các TC ở [docs/tests/ui/fe-cls-01.md](../../docs/tests/ui/fe-cls-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
