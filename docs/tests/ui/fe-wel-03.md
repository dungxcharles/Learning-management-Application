# FE-WEL-03 — Welcome: Panel lợi ích và panel tính năng

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-03](../../../plans/ui/fe-wel-03-panels.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.1 FE-WEL-03, §4.5; ảnh tham chiếu "Lợi ích nổi bật" và "Mọi thứ bạn có thể làm".

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-03-01` | Ở đầu trang | Kiểm hai khung cam và 6 thẻ bằng DevTools | Khung chưa vẽ, thẻ chưa hiện. |
| `TC-FE-WEL-03-02` | Cuộn tới panel | Quan sát | Khung cam vẽ quanh `Key benefits`. Khi tới panel dưới, khung vẽ quanh `LearnClass`, 6 thẻ hiện lần lượt từ trái sang phải. |
| `TC-FE-WEL-03-03` | Cuộn đi rồi lên lại | Quan sát | Không chạy lại hiệu ứng. |
| `TC-FE-WEL-03-04` | Cửa sổ 768px | Xem lưới thẻ | Lưới co lại 2 cột hoặc 1 cột, không tràn ngang. |
