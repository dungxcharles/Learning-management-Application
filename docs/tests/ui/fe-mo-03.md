# FE-MO-03 — Linh vật mèo cam

[Danh mục kiểm thử UI](README.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../ui-spec.md) §4.7, `FE-D-25`, `FE-D-36`. Kết quả chạy: [evidence KT-017, PM-06 và PM-09](../../../evidence/kt-remediation.md).

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-MO-03-51` | Đăng nhập, mở một trang trong ứng dụng | Đổi khung: 1024×768, 1366×768, 1024×580; rồi 390, 600, 768, 1023 (cao 768) và 1366×579 | Ba khung đầu: linh vật và nút **Hide** nằm trong sidebar. Các khung còn lại: không có linh vật, không có nút Hide/Show, bấm `Tab` không gặp chúng |
| `TC-FE-MO-03-52` | Lớp có nhiều tài liệu, Quiz, Assignment, thành viên | Mở mọi trang bằng Teacher và Student ở các khung trên, cuộn đầu, giữa và cuối trang | 0 phần tử bấm được bị linh vật, nút Hide/Show hoặc nhãn hiệu ứng đè |
| `TC-FE-MO-03-53` | — | Mở `/login`, `/register`, `/403`, `/404`; vào làm một Quiz | Không có linh vật |
| `TC-FE-MO-03-54` | — | Mở `/` ở 390, 900, 1366 px; xem ở đầu trang (Hero & IntroVideo), cuộn xuống `#testimonials`, rồi cuộn ngược lên Hero | Ở Hero & IntroVideo: linh vật ẩn hoàn toàn. Khi cuộn chạm `#testimonials`: linh vật bò lững thững từ mép phải vào (`stroll-in`, 2,2s) rồi ngồi cố định ở góc dưới bên phải. Cuộn ngược lên: quay mặt bò ra mép phải (`stroll-out`, 1,7s) rồi ẩn. Với `prefers-reduced-motion`: hiện/ẩn tức thì không animation |
| `TC-FE-MO-03-55` | Cửa sổ 1366px | Bấm **Hide**, đổi khung 1000 → 390 → 1366, chuyển trang; bấm **Show mascot** | Vẫn giữ lựa chọn Hide; bấm Show thì hiện lại. Không lỗi console |
| `TC-FE-MO-03-56` | Teacher, 1366px | Bấm **Save & Publish** với bài mới, rồi với một bài nháp có sẵn; đang chạy hiệu ứng thì thu cửa sổ còn 900px rồi mở lại | Mỗi lần giao thành công có hiệu ứng kèm nhãn `Assigned!` đúng một lần. Thu nhỏ thì dừng ngay; mở lại không phát bù |
| `TC-FE-MO-03-57` | Student, 1366px | Nộp Assignment; bấm Escape | Hiệu ứng kèm nhãn `Turned in!`; Escape đóng nhãn |
| `TC-FE-MO-03-58` | Bật `prefers-reduced-motion: reduce` | Mở `/home` | Linh vật đứng yên, 0 animation chạy |
| `TC-FE-MO-03-59` | Teacher, 1366px | Tạo bài mới, bấm **Save Draft**; mở lại bài nháp, sửa, bấm **Save Draft**; làm cho lệnh giao bài lỗi rồi bấm **Save & Publish**; sửa một bài đã giao, bấm **Save Changes** | Chỉ có thông báo lưu hoặc báo lỗi. Không có hiệu ứng, không có nhãn `Assigned!` |

Số dưới 50 thuộc bộ test ở nhánh `origin/feature/UI-prototype_01`, không chép sang vì mô tả cả phần chưa port. Code còn dẫn ba mã sau nên giữ nghĩa ở đây:

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-MO-03-17` | Linh vật đang nhìn theo con trỏ | Đưa con trỏ ra xa dần | Qua 430px mới thôi nhìn theo; dao động quanh 400px không gây nhấp nháy |
| `TC-FE-MO-03-21` | Mở một hộp thoại | Rê con trỏ lại gần linh vật | Không phản ứng khi hộp thoại đang mở |
| `TC-FE-MO-03-24` | Thiết bị cảm ứng | Chạm quanh linh vật, cuộn trang | Cuộn bình thường, không có trạng thái nhìn theo |
