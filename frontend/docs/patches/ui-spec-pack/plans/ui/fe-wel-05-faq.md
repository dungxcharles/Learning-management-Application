# FE-WEL-05 — Welcome: FAQ dạng accordion

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-05; ảnh tham chiếu "Bạn có thể làm gì với TutorFlow?".
- **Cần trước:** [FE-WEL-04](fe-wel-04-use-cases.md)
- **Đầu ra:** Khối `#faq` có 8 câu hỏi, bấm xổ câu trả lời chữ nhạt hơn.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-05.01` | Dựng `FaqItem` bằng `<button aria-expanded>`, chữ trả lời dùng `--color-text-muted` | Đọc được bằng bàn phím (Enter/Space). |
| `FE-WEL-05.02` | Dựng `Faq` với 8 câu theo ui-spec, ban đầu tất cả đóng, **mở một đóng các câu khác** | Chỉ một câu mở tại một thời điểm. |
| `FE-WEL-05.03` | Animation đổi chiều cao 250 ms, chevron dùng slot `ui-chevron-down` xoay khi mở | Không giật; không glyph. |
| `FE-WEL-05.04` | Giới hạn câu trả lời tối đa 2 dòng ở ≥ 1024px | Đúng ở 1280px. |

## Điều kiện hoàn tất

8 câu đúng chữ, accordion truy cập được bằng bàn phím, build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-05.md](../../docs/tests/ui/fe-wel-05.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
