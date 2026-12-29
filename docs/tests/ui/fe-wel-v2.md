# FE-WEL v2 — Trang Welcome đang chạy

[Danh mục kiểm thử UI](README.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../ui-spec.md) §6.1 (`FE-WEL-08` đến `FE-WEL-16`, `FE-MO-02`, `FE-VIS-05`), `FE-D-26` đến `FE-D-35`. Kết quả chạy: [evidence KT-018](../../../evidence/kt-remediation.md).

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-WEL-V2-01` | Mở `/` | Đọc thứ tự khối từ trên xuống | Navbar, Hero, Intro, Testimonials, Figure showcase, Statement 1, Benefits, Statement 2, Features, Tutorials, FAQ, Footer. Không còn Feature switcher, Use cases và neo `#use-cases` |
| `TC-FE-WEL-V2-02` | Chưa đăng nhập, rồi đã đăng nhập | Bấm Features, Tutorials, FAQ ở Navbar; bấm Sign in, Sign up, Get started; đăng nhập rồi mở lại `/` | Cuộn tới đúng khối; tới `/login`, `/register`. Đã đăng nhập thì chỉ có **Open app**, tới `/classes` |
| `TC-FE-WEL-V2-03` | 1366×768, rồi 900×768 | Cuộn qua Intro | 1366: khung lớn dần đến kín màn hình. 900: khung 16:9 tĩnh. Chưa có video thì hiện hình minh họa, không vỡ khung |
| `TC-FE-WEL-V2-04` | 1366×768, rồi 900×768 | Cuộn qua Figure showcase; focus nút bước rồi bấm phím mũi tên | 1366: ghim lại và qua đủ 5 bước, phím mũi tên đổi bước. 900: 5 bước xếp dọc |
| `TC-FE-WEL-V2-05` | Trình duyệt có WebGL, rồi chặn WebGL | Mở `/` | Có WebGL: canvas phủ nền. Không có: không còn canvas, nền tĩnh, đủ nội dung, không lỗi console |
| `TC-FE-WEL-V2-06` | Bật reduced-motion | Mở `/`, cuộn hết trang | Mọi chữ và thẻ hiện ngay, không animation nào chạy, Intro và Figure showcase không ghim |
| `TC-FE-WEL-V2-07` | 390, 768, 1024, 1366 px | Cuộn hết trang | Trang không tràn ngang; nút và liên kết không bị linh vật che ở đầu và cuối trang |
| `TC-FE-WEL-V2-08` | Mở `/` | Đếm nội dung, mở từng câu FAQ | 24 lời chứng thực dùng chữ cái đầu tên, 6 thẻ tính năng, 5 hướng dẫn, 8 câu hỏi; mở một câu thì câu khác đóng. Không nhắc tính năng ngoài phạm vi (`FE-D-04`) |
| `TC-FE-WEL-V2-09` | Tab Network | Tải `/`, cuộn hết trang | 0 request ra ngoài, 0 ảnh chân dung, 0 file `404` |
