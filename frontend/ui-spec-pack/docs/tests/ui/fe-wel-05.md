# FE-WEL-05 — Welcome: FAQ dạng accordion

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-05](../../../plans/ui/fe-wel-05-faq.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.1 FE-WEL-05; ảnh tham chiếu "Bạn có thể làm gì với TutorFlow?".

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-05-01` | Khối đã hiện | Bấm câu 1, rồi câu 3 | Câu 1 đóng khi câu 3 mở. Chữ trả lời nhạt hơn chữ câu hỏi. |
| `TC-FE-WEL-05-02` | Bàn phím | Tab tới câu hỏi, nhấn Enter rồi Space | Mở/đóng đúng, `aria-expanded` đổi. |
| `TC-FE-WEL-05-03` | Cửa sổ 1280px | Mở câu trả lời dài nhất | Không quá 2 dòng. |
