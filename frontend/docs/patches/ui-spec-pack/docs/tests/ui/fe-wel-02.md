# FE-WEL-02 — Welcome: Feature switcher và gạch chân vẽ ra

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-02](../../../plans/ui/fe-wel-02-feature-switcher.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §6.1 FE-WEL-02, §4.5; ảnh tham chiếu mục "tạo nội dung học tập".

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-02-01` | Mở `/` ở đầu trang | Chưa cuộn, kiểm khối Features bằng DevTools | Gạch chân chưa hiển thị (dashoffset đầy). |
| `TC-FE-WEL-02-02` | Cuộn tới khối Features | Quan sát; cuộn đi rồi lên lại | Gạch chân vẽ ra đúng một lần, không vẽ lại. |
| `TC-FE-WEL-02-03` | Khối đã hiện | Chọn từng radio bằng chuột; rồi dùng phím mũi tên | Tiêu đề, mô tả, ô video đổi đúng 5 mục. |
| `TC-FE-WEL-02-04` | Chưa có file video | Chọn từng mục | Khung 16:10 nét đứt ghi `Video: <tên>`. |
