# FE-WEL-06 — Welcome: Footer và ráp trang

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-06](../../../plans/ui/fe-wel-06-footer-assembly.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.1 FE-WEL-06, §4.6.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-06-01` | Mở `/` | Bấm lần lượt Features, Use cases, FAQ ở navbar | Cuộn mượt tới đúng khối, tiêu đề không bị che. |
| `TC-FE-WEL-06-02` | Cuộn từ đầu tới cuối | Quan sát thứ tự | Navbar, Hero, Testimonials, Switcher, Panels, Use cases, FAQ, Footer. |
| `TC-FE-WEL-06-03` | Cửa sổ 768px | Cuộn cả trang | Không có thanh cuộn ngang, chữ không bị cắt. |
| `TC-FE-WEL-06-04` | Bật reduced-motion | Cuộn cả trang | Mọi khối hiện ngay, không chuyển động. |
