# FE-WEL-07 — Welcome: Lời chứng thực (marquee hai hàng ngược chiều)

[Danh mục kiểm thử UI](README.md) · [Plan FE-WEL-07](../../../plans/ui/fe-wel-07-testimonials.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../ui-spec.md) §6.1 FE-WEL-07, §4.5; [ui-sample-content](../../ui-sample-content.md).

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-07-01` | Mở `/`, cuộn tới khối ngay dưới Hero | Quan sát khoảng 30 giây | Hàng trên trôi sang trái, hàng dưới trôi sang phải, rất chậm (khoảng 30px mỗi giây hoặc chậm hơn), không dừng khựng. |
| `TC-FE-WEL-07-02` | Khối đang chạy | Theo dõi qua điểm hết vòng của mỗi hàng (hoặc tạm nhảy tới cuối bằng DevTools) | Không có khoảng trống hay nhảy giật ở điểm lặp. |
| `TC-FE-WEL-07-03` | Khối đang chạy | Rê chuột vào hàng trên, rồi rời đi | Hàng trên dừng khi rê chuột và chạy tiếp khi rời đi; hàng dưới không bị ảnh hưởng. |
| `TC-FE-WEL-07-04` | Bật `prefers-reduced-motion: reduce` | Tải lại `/` và xem khối | Không có chuyển động; mỗi hàng cuộn ngang được bằng chuột/bàn phím. |
| `TC-FE-WEL-07-05` | Mở `src/constants/sampleTestimonials.js` | Đếm mục và chạy grep chữ có dấu, tên trường/doanh nghiệp | Đúng 24 mục (12 teacher, 12 student); grep không thấy chữ có dấu; không có tên trường/doanh nghiệp. |
| `TC-FE-WEL-07-06` | Cửa sổ 768px | Cuộn qua khối | Không có thanh cuộn ngang của trang; thẻ không bị cắt chữ. |
| `TC-FE-WEL-07-07` | Mở `/` với tab Network | Cuộn qua khối | Không có request ảnh chân dung. Đủ 24 lời chứng thực, mỗi thẻ có chữ cái đầu tên, tương phản ít nhất 4.5:1. |
