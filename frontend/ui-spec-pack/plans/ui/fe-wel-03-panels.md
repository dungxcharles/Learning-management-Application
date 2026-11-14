# FE-WEL-03 — Welcome: Panel lợi ích và panel tính năng

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-03, §4.5; ảnh tham chiếu "Lợi ích nổi bật" và "Mọi thứ bạn có thể làm".
- **Cần trước:** [FE-WEL-02](fe-wel-02-feature-switcher.md)
- **Đầu ra:** Hai panel: khung cam vẽ ra quanh cụm từ, lưới 6 thẻ hiện lần lượt.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-03.01` | Dựng `DrawnBox` (SVG path hơi lệch tay, viền 2px, 800 ms, trễ 150 ms, một lần) | Khung không có từ đầu, vẽ ra khi cuộn tới. |
| `FE-WEL-03.02` | Dựng `BenefitsPanel` với 3 mục đánh số và khung cam quanh `Key benefits` | Chữ khớp ui-spec. |
| `FE-WEL-03.03` | Dựng `FeaturesPanel`: tiêu đề, khung cam quanh `LearnClass`, mô tả | Khung vẽ khi cuộn tới. |
| `FE-WEL-03.04` | Dựng lưới 3 × 2 `FeatureCard` (slot ảnh nền tint + tiêu đề + mô tả), hiện lần lượt cách nhau 120 ms | Thẻ mờ + lệch xuống trước khi cuộn tới. |
| `FE-WEL-03.05` | Reduced-motion: khung và thẻ hiện ngay | Đạt khi bật tùy chọn hệ thống. |

## Điều kiện hoàn tất

Không icon (chỉ slot ảnh), animation đúng một lần, build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-03.md](../../docs/tests/ui/fe-wel-03.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
