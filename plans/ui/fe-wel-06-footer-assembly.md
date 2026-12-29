# FE-WEL-06 — Welcome: Footer và ráp trang

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-06, §4.6.
- **Cần trước:** [FE-WEL-01](fe-wel-01-navbar-hero.md) đến [FE-WEL-05](fe-wel-05-faq.md) và [FE-WEL-07](fe-wel-07-testimonials.md)
- **Đầu ra:** Trang `/` hoàn chỉnh đúng thứ tự khối, neo hoạt động, footer.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-06.01` | Dựng `WelcomeFooter` (logo, mô tả, cột Product, cột Account, dòng bản quyền) | Liên kết đúng đích. |
| `FE-WEL-06.02` | Ráp `WelcomePage` đúng thứ tự: Navbar, Hero, Testimonials, Switcher, Panels, Use cases, FAQ, Footer (thứ tự này đã thay bằng Welcome v2, xem ui-spec §6.1); `useDocumentTitle('LearnClass')` | Tiêu đề tab là `LearnClass`. |
| `FE-WEL-06.03` | Thêm `scroll-margin-top` bù chiều cao navbar cho các `id` neo | Tiêu đề khối không bị navbar che. |
| `FE-WEL-06.04` | Quét toàn trang: không icon/emoji, không chữ ngoài `strings.js`, đủ reduced-motion | grep sạch. |

## Điều kiện hoàn tất

Cả trang khớp ui-spec §6.1, đạt ở 1280px và 768px, build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-06.md](../../docs/tests/ui/fe-wel-06.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
