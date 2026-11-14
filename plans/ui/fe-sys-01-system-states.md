# FE-SYS-01 — Trạng thái hệ thống, trang 403/404, bảng demo-states

[Danh mục plan UI](README.md)

- **Nguồn:** [Spec](../../Spec.md) §9.2; [ui-spec](../../docs/ui-spec.md) §5, §6.3, §6.4.
- **Cần trước:** [FE-SET-01](fe-set-01-foundation.md)
- **Đầu ra:** Trang `/403`, `/404`, xử lý `401/403/409`, trang `/demo-states` để mô phỏng.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-SYS-01.01` | Trang `/403` (`You don't have permission to access this.`) và `/404`, mỗi trang có slot ảnh `system-403`/`system-404` và nút quay về | Hiển thị đúng khi sai vai trò hoặc đường dẫn lạ. |
| `FE-SYS-01.02` | Bộ chặn lỗi dùng chung: `401` xóa phiên rồi về `/login`; `403` tới trang 403; `409` hiện toast giải thích + tự làm mới dữ liệu | Áp dụng ở mọi service. |
| `FE-SYS-01.03` | Trang `/demo-states` (chỉ DEV): nút mô phỏng `401`, `403`, `409`, lỗi mạng, và nút **Reset demo data** | Mỗi nút gây đúng trạng thái. |

## Điều kiện hoàn tất

Mọi trạng thái §9.2 bấm ra được, build đạt. Chạy các TC ở [docs/tests/ui/fe-sys-01.md](../../docs/tests/ui/fe-sys-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
