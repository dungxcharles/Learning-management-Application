# STAB-07.03 — Chẩn đoán lỗi Profile, chưa áp bản sửa

Mong đợi sau Save Profile: STAB07 Student Updated. Thực tế input, header và GET /users/me đều STAB07 Student.

ProfilePage gọi authService.getCurrentUser() mỗi render. Hàm này JSON.parse cache và tạo object mới. useEffect phụ thuộc [currentUser], do đó sau khi gõ tên, effect lại lấy displayName cũ trong cache để ghi đè state form. Save Profile gửi tên cũ và có thể vẫn báo lưu thành công.

ProfilePage.jsx chưa thay đổi so với trước bước03. Đây là lỗi được phát hiện trong phép kiểm Profile bắt buộc; chưa kết luận lỗi do menu mới hoặc do API.

Đề xuất: giữ hàm/form/API hiện có, đổi dependency effect từ object sang currentUser?.id và currentUser?.displayName. Object mới cùng dữ liệu sẽ không reset ô đang nhập. Khi người dùng hoặc tên đã lưu thay đổi, form vẫn đồng bộ đúng. Bản diff đề xuất ở proposed-profile-fix.patch, chưa áp vào ứng dụng.

Theo AGENTS.md: “Dừng tại step hiện tại nếu test không đạt”. Đang chờ quyết định sửa và kiểm lại GATE-STAB-07-03/TC-STAB-NAV-03; chưa07.04/commit/push.
