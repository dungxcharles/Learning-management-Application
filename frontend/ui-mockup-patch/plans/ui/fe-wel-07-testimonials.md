# FE-WEL-07 — Welcome: Lời chứng thực (marquee hai hàng ngược chiều)

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-07, §4.5, `FE-D-08`; [ui-sample-content](../../docs/ui-sample-content.md); ảnh tham chiếu khối "được tin dùng" của tutorflow.io.
- **Cần trước:** [FE-WEL-01](fe-wel-01-navbar-hero.md)
- **Đầu ra:** Khối `#testimonials` giữa Hero và Feature switcher, hai hàng thẻ trôi ngược chiều rất chậm.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-07.01` | Tạo `src/constants/sampleTestimonials.js` chép nguyên 24 mục từ `docs/ui-sample-content.md` (`id, group, name, role, place, quote`), comment đầu file `SAMPLE CONTENT`; thêm tiêu đề và mô tả khối vào `strings.js` | Đủ 24 mục (12 `teacher`, 12 `student`), tên không dấu, không đổi chữ. |
| `FE-WEL-07.02` | Dựng `TestimonialCard`: vòng tròn chữ cái đầu bằng CSS (từ đầu + từ cuối của tên), tên, `role, place`, lời trích tối đa 4 dòng, rộng 320px | Không icon, không ảnh; các thẻ cao bằng nhau. |
| `FE-WEL-07.03` | Dựng `TestimonialsMarquee`: hai hàng, CSS keyframes, hàng trên sang trái 120 s, hàng dưới sang phải 140 s, nhân đôi danh sách để lặp liền mạch, mép mờ bằng `mask-image`, rê chuột thì tạm dừng | Điểm lặp không giật, không trống. |
| `FE-WEL-07.04` | Reduced-motion và truy cập: bản nhân đôi `aria-hidden`, `aria-labelledby`; khi giảm chuyển động thì tắt animation và cho cuộn ngang | Đạt khi bật tùy chọn hệ thống. |
| `FE-WEL-07.05` | Chèn vào `WelcomePage` giữa Hero và FeatureSwitcher; thêm dòng vào `docs/ui-index.md` | Neo `#features`, `#use-cases`, `#faq` vẫn cuộn đúng; navbar không đổi. |

## Điều kiện hoàn tất

Hai hàng chạy ngược chiều và chậm, không icon/ảnh mới, build đạt, `grep` trong `sampleTestimonials.js` không thấy chữ có dấu hay tên trường/doanh nghiệp. Chạy các TC ở [docs/tests/ui/fe-wel-07.md](../../docs/tests/ui/fe-wel-07.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md). Sau khi xong, chạy lại `TC-FE-WEL-06-02` (thứ tự khối) vì `FE-WEL-06` đã xong trước khi có khối này.
