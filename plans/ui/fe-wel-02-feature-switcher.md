# FE-WEL-02 — Welcome: Feature switcher và gạch chân vẽ ra

> **Bị thay thế (29/12/2026).** Khối Feature switcher đã được thay bằng Figure showcase (`FE-WEL-11`, `FE-D-28`). Xem [ui-spec §6.1](../../docs/ui-spec.md) và [FE-WEL v2](../../docs/tests/ui/fe-wel-v2.md). Plan giữ để truy vết.

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §6.1 FE-WEL-02, §4.5; ảnh tham chiếu mục "tạo nội dung học tập".
- **Cần trước:** [FE-WEL-01](fe-wel-01-navbar-hero.md)
- **Đầu ra:** Khối `#features` có radio 5 mục, ô video bên phải, gạch chân cam chỉ vẽ ra khi cuộn tới.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-WEL-02.01` | Dựng component `DrawnUnderline` (SVG path, `stroke-dashoffset`, chỉ chạy một lần khi vào khung nhìn ≥ 40%, ẩn hẳn trước đó) | Gạch chân **không thấy** khi mới tải trang, vẽ ra 700 ms khi cuộn tới. |
| `FE-WEL-02.02` | Dựng `FeatureSwitcher` với nhãn `What can you do?` và 5 radio (`role="radiogroup"`, phím mũi tên) | Chọn bằng chuột và bàn phím đều đổi mục. |
| `FE-WEL-02.03` | Dựng khung phải: tiêu đề + mô tả theo bảng ui-spec §6.1, cross-fade 250 ms khi đổi | Chữ khớp bảng từng mục. |
| `FE-WEL-02.04` | Dựng `MediaSlot` video: muted, loop, playsInline, tự phát khi vào khung nhìn, dừng khi ra ngoài, có poster; thiếu file thì khung 16:10 ghi tên | Không có file vẫn đúng tỉ lệ 16:10. |
| `FE-WEL-02.05` | Reduced-motion: gạch chân hiện ngay, không cross-fade | Đạt khi bật tùy chọn hệ thống. |

## Điều kiện hoàn tất

Gạch chân không có từ đầu; đổi mục đủ 5 trường hợp; build đạt. Chạy các TC ở [docs/tests/ui/fe-wel-02.md](../../docs/tests/ui/fe-wel-02.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
