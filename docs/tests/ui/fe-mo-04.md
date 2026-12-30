# FE-MO-04 — Hiệu ứng con trỏ (`PointerFx`)

[Danh mục kiểm thử UI](README.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../ui-spec.md) §4.8, `FE-D-22`. Kết quả chạy: [evidence KT-017](../../../evidence/kt-remediation.md). Số dưới 50 thuộc bộ test ở nhánh `UI-prototype_01`, nơi hiệu ứng áp dụng cho mọi nút; không áp dụng ở bản này.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-MO-04-51` | Mở `/` bằng chuột | Rê chuột quanh nút **Get started** của Hero rồi rời ra | Nút dịch về phía con trỏ, không quá 18px ngang và 14px dọc; rời ra thì về chỗ cũ |
| `TC-FE-MO-04-52` | Mở `/` | Rê chuột lên thẻ ở khối Features rồi rời ra | Thẻ nghiêng nhẹ, rời ra thì phẳng lại |
| `TC-FE-MO-04-53` | Mở `/` | Rê chuột lên nút ở Navbar (`data-fx="off"`) | Không có hiệu ứng |
| `TC-FE-MO-04-54` | Đăng nhập | Rê chuột lên các nút ở `/classes`, trong bảng chấm bài, trong modal | Không nút nào dịch chuyển hay có vệt sáng |
| `TC-FE-MO-04-55` | Bật reduced-motion; lần sau dùng thiết bị cảm ứng | Rê hoặc chạm vào nút ở `/` | Không có hiệu ứng |
