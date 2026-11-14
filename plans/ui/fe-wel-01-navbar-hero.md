# FE-WEL-01 — Welcome: Navbar và Hero

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-01, §4.5; ảnh tham chiếu hero của tutorflow.io.
- **Cần trước:** [FE-SET-01](fe-set-01-foundation.md)
- **Đầu ra:** Route `/` hiển thị Navbar dính đầu trang và Hero có chip nổi.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-01.01` | Tạo `WelcomePage` ở `/` với các khối rỗng có `id` neo; đã đăng nhập thì navbar hiện **Open app** | Mở `/` thấy khung trang; chưa có chữ cứng ngoài `strings.js`. |
| `FE-WEL-01.02` | Dựng `WelcomeNavbar`: logo slot, 3 liên kết cuộn mượt, nút Sign in tới `/login` | Bấm liên kết cuộn đúng khối (khi khối đã có); không có Pricing/Contact/ngôn ngữ. |
| `FE-WEL-01.03` | Dựng Hero: tiêu đề có từ `one place` tô cam, mô tả, nút Get started tới `/register` | Chữ khớp ui-spec §6.1 từng ký tự. |
| `FE-WEL-01.04` | Dựng 6 `FloatingChip` (slot icon + chữ), nghiêng cố định, nổi 6–9 s; hai chip mờ; ẩn dưới 1024px | Chip không đè lên chữ ở 1280px; ẩn đúng ở 1023px. |
| `FE-WEL-01.05` | Tắt chuyển động khi `prefers-reduced-motion` | Chip đứng yên ở vị trí cuối. |

## Điều kiện hoàn tất

Hero khớp ảnh tham chiếu về bố cục, không icon, chữ đúng spec, build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-01.md](../../docs/tests/ui/fe-wel-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
