# FE-SET-01 — Nền tảng frontend dùng chung

[Danh mục kiểm thử UI](README.md) · [Plan FE-SET-01](../../../plans/ui/fe-set-01-foundation.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §2, §4, §5; [Spec](../../../Spec.md) §9.2, §9.5.

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-SET-01-01` | Đã dựng step 1-7 | Chạy `npm run build`; chạy grep glyph/emoji và grep chữ tiếng Việt trong `frontend/src` | Build thành công. Hai grep không trả kết quả (ngoài comment). |
| `TC-FE-SET-01-02` | Xóa file ảnh bất kỳ trong `public/assets` hoặc chưa có file | Mở trang có `AssetImage` | Hiện khung nét đứt đúng kích thước, không vỡ layout, không lỗi console chặn render. |
| `TC-FE-SET-01-03` | Chưa đăng nhập | Mở trực tiếp `/classes`, rồi `/khong-co` | Về `/login` rồi `/404`. |
| `TC-FE-SET-01-04` | Bật `prefers-reduced-motion: reduce` trong DevTools | Gọi hook `usePrefersReducedMotion` ở một trang thử | Trả `true`; thả về thì trả `false`. |
| `TC-FE-SET-01-05` | Từng modal ở ui-spec §4.6 | Mở, gõ 20 ký tự, `Tab` và `Shift+Tab` hết vòng, Escape, mở lại lần hai; giữ hộp thoại thay bài nộp mở hơn 6 giây | Focus không rời ô đang gõ, không ra ngoài modal, không nhảy khi polling, trả về nút đã mở. |
| `TC-FE-SET-01-06` | Trình soạn Quiz, form Assignment, modal tải nhiều file và xem trước | Cho hiện toast ngắn rồi toast dài, ở 1366×768 và 768 px | Toast không che nút hành động, nút đóng modal, thanh trên hay linh vật, và nằm trọn trong màn hình. |
| `TC-FE-SET-01-07` | Xóa bộ nhớ đệm, mở `/`, đăng nhập và các trang trong app | Xem tab Network; kiểm font của `Nguyễn Thị Ánh Tuyết, Đặng Hữu Phước` | Không có request ra ngoài máy chủ ứng dụng, không có lỗi `404`. Mọi ký tự dùng đúng hai font của app. |
