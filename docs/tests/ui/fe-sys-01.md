# FE-SYS-01 — Trạng thái hệ thống, trang 403/404, bảng demo-states

[Danh mục kiểm thử UI](README.md) · [Plan FE-SYS-01](../../../plans/ui/fe-sys-01-system-states.md)

**Nguồn kết quả mong đợi** · [Spec](../../../Spec.md) §9.2; [ui-spec](../../../docs/ui-spec.md) §5, §6.3, §6.4.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-SYS-01-01` | Đăng nhập Student | Mở trực tiếp `/classes/<id>/members` của Teacher | Tới trang 403. |
| `TC-FE-SYS-01-02` | Ở `/demo-states` | Bấm lần lượt mô phỏng 401, 403, 409 | 401 về `/login`. 403 tới trang 403. 409 hiện thông báo và dữ liệu làm mới. |
| `TC-FE-SYS-01-03` | Đã thao tác nhiều | Bấm Reset demo data | Dữ liệu về seed ban đầu. |
