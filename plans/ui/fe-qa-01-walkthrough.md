# FE-QA-01 — Chạy thử xuyên suốt và hoàn thiện bảng tra

[Danh mục plan UI](README.md)

- **Nguồn:** [ui-spec](../../docs/ui-spec.md) §7, §8; [Spec](../../Spec.md) §12.7 (kịch bản demo).
- **Cần trước:** Tất cả case FE-* khác
- **Đầu ra:** Bản prototype bấm đi được từ Welcome đến mọi màn hình, `ui-index.md` đầy đủ.

## Các step

| Step | Việc thực hiện | Kết quả để review |
|---|---|---|
| `FE-QA-01.01` | Chạy kịch bản Teacher: Welcome, Sign in, tạo lớp, đăng tài liệu, soạn và giao Quiz, tạo và giao Assignment, xem tiến độ | Không có màn hình nào đứt luồng. |
| `FE-QA-01.02` | Chạy kịch bản Student: Welcome, Demo as Student, nhập mã lớp, tải tài liệu, làm Quiz, nộp Assignment, xem kết quả và điểm | Không có màn hình nào đứt luồng. |
| `FE-QA-01.03` | Quét tổng: grep icon/emoji/glyph, chữ tiếng Việt, import trái quy tắc; kiểm 1280px, 768px, reduced-motion | Sạch. |
| `FE-QA-01.04` | Rà `docs/ui-index.md` và `docs/ui-assets.md`: mọi export, mọi slot đang dùng đều có dòng; kiểm một số export bằng `grep` | Đủ và khớp code. |

## Điều kiện hoàn tất

Hai kịch bản chạy hết, quét tổng sạch, ui-index khớp code, evidence đủ. Chạy các TC ở [docs/tests/ui/fe-qa-01.md](../../docs/tests/ui/fe-qa-01.md), cập nhật [ui-index](../../docs/ui-index.md) và [evidence/ui.md](../../evidence/ui.md).
