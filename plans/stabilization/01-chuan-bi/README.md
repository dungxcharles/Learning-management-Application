# Chặng 1. Chuẩn bị và xác nhận lỗi

[Mục lục](../README.md) · [Test tương ứng](../../../docs/tests/stabilization/01-chuan-bi/README.md) · [Spec nguồn](../../../docs/stabilization/spec.md)

**Đầu ra của chặng:** Bản chạy xác định được nguồn, DB thử UTF-8 và dữ liệu thử tách biệt; có bảng lỗi nền thực tế.

| Thứ tự | Task | Đọc plan | Test bắt buộc |
|---|---|---|---|
| 1 | STAB-01 — Xác minh bản chạy và tái hiện lỗi | [Các step](stab-01-moi-truong.md) | [4 phép kiểm](../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md) |

Thực hiện theo thứ tự trong chặng và phụ thuộc của từng task. Chỉ qua chặng khi mọi task của chặng đủ test Đạt; không có Không đạt/Chưa chạy/skipped bắt buộc. Nếu có vấn đề, dừng và hỏi rồi chờ theo [quy tắc chung](../execution-rules.md). Kết quả và log ghi tại [bảng kết quả](../../../docs/tests/stabilization/results.md) và [evidence](../../../evidence/stabilization.md).
