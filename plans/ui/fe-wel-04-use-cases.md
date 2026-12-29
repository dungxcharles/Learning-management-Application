# FE-WEL-04 — Welcome: Ứng dụng của app (use cases)

> **Bị thay thế (29/12/2026).** Khối Use cases đã được gộp vào Figure showcase (`FE-WEL-11`, `FE-D-28`). Xem [ui-spec §6.1](../../docs/ui-spec.md) và [FE-WEL v2](../../docs/tests/ui/fe-wel-v2.md). Plan giữ để truy vết.

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-04; ảnh tham chiếu "Nền tảng giảng dạy thế hệ mới".
- **Cần trước:** [FE-WEL-03](fe-wel-03-panels.md)
- **Đầu ra:** Khối `#use-cases` có 5 tab bên trái và nội dung + ô minh họa bên phải.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-04.01` | Dựng `UseCases` với `role="tablist"`, 5 tab có slot icon, tab đầu chọn sẵn | Phím mũi tên đổi tab. |
| `FE-WEL-04.02` | Dựng khung phải: câu mở đầu, 3 ý chấm cam bằng CSS, ô minh họa 16:10 (`AssetImage`) | Chữ khớp bảng ui-spec. |
| `FE-WEL-04.03` | Cross-fade 250 ms khi đổi tab | Không nhảy layout khi đổi. |
| `FE-WEL-04.04` | Dòng cuối `Not sure LearnClass fits your class?` + liên kết **Get started** tới `/register` | Liên kết đúng. |
| `FE-WEL-04.05` | Dưới 1024px xếp tab phía trên, nội dung phía dưới | Không tràn ngang ở 768px. |

## Điều kiện hoàn tất

5 tab đúng nội dung, không icon thật, build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-04.md](../../docs/tests/ui/fe-wel-04.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
