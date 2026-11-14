# FE-WEL-01 — Welcome: Navbar và Hero

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-01](../../../plans/ui/fe-wel-01-navbar-hero.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.1 FE-WEL-01, §4.5; ảnh tham chiếu hero của tutorflow.io.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-01-01` | Chưa đăng nhập | Mở `/`; bấm Sign in; quay lại, bấm Get started | Sang `/login` rồi `/register`. |
| `TC-FE-WEL-01-02` | Đã đăng nhập (demo) | Mở `/` | Navbar hiện Open app, bấm vào tới `/classes`. |
| `TC-FE-WEL-01-03` | Cửa sổ 1280px rồi 1023px | Quan sát Hero | 1280px thấy 6 chip nổi không đè chữ. 1023px chip ẩn. |
| `TC-FE-WEL-01-04` | Bật reduced-motion | Tải lại `/` | Chip không chuyển động. |
