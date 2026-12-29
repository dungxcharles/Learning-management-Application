# FE-VIS-01 — Khung ứng dụng: sidebar, topbar và thành phần dùng chung

[Danh mục kiểm thử UI](README.md) · [Plan FE-VIS-01](../../../plans/ui/fe-vis-01-app-shell.md)

**Nguồn kết quả mong đợi** · [ui-spec](../../../docs/ui-spec.md) §4.4, §6.7, `FE-D-09`; mọi ảnh trong `docs/mockups/` (khung chung).

| Mã kiểm thử | Chuẩn bị | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| `TC-FE-VIS-01-01` | Đăng nhập Teacher (demo) | Mở `/classes` | Thấy sidebar trái và topbar; không ảnh đại diện; topbar hiện chữ cái đầu, tên và `Teacher`. |
| `TC-FE-VIS-01-02` | Teacher rồi Student đang ở trong lớp A | Quan sát sidebar và thanh tab | Sidebar luôn đủ 7 mục, không có nhóm theo lớp. Tab của Teacher: Stream, Documents, Quizzes, Assignments, Members, Progress. Student không có Members, Progress. |
| `TC-FE-VIS-01-03` | Đang ở một mục sidebar | Quan sát và điều hướng bằng Tab | Mục hiện hành có nền tint, chữ đậm, thanh accent trái; focus bàn phím nhìn rõ. |
| `TC-FE-VIS-01-04` | Repo sau khi làm | So `tokens.css` với bản trước; `grep` hex ngoài tokens.css; tìm màu tím | `tokens.css` không đổi giá trị màu; không có mã màu mới ngoài tokens.css; không có màu tím. |
| `TC-FE-VIS-01-05` | Cửa sổ 1023px và 768px | Mở `/classes` | Sidebar thành thanh ngang cuộn được; không có thanh cuộn ngang của trang. |
| `TC-FE-VIS-01-06` | Chưa đăng nhập | Mở `/`, `/login`, `/register` | Bố cục như trước khi làm case này. |
