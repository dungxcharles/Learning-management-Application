# 🎓 LearnClass Frontend — Testing & Development Guide

Hệ thống giao diện người dùng (Frontend) của nền tảng quản lý học tập **LearnClass**, xây dựng bằng **React**, **Vite**, và hệ thống thiết kế chuẩn Design Tokens (Zero hardcoded colors, 100% SVG Vector Icons).

---

## 🚀 Khởi chạy nhanh (Quick Start)

Nếu máy chủ dev chưa chạy, mở terminal tại thư mục `frontend`:

```bash
cd frontend
npm install
npm run dev
```

> **Cổng Localhost mặc định:** [http://localhost:5173/](http://localhost:5173/)

Để kiểm tra bản đóng gói sản phẩm (Production Build):
```bash
npm run build
```

---

## 🔑 Tài khoản thử nghiệm (Test Accounts)

Hệ thống tích hợp sẵn Mock Database với đầy đủ dữ liệu mô phỏng cho cả 2 vai trò **Giáo viên (Teacher)** và **Sinh viên (Student)**.

| Vai trò | Username | Mật khẩu | Mục đích kiểm thử |
| :--- | :--- | :--- | :--- |
| **Teacher (Giáo viên)** | `teacher_demo` | `Teacher123@` | Quản lý lớp, tạo bài tập, tải tài liệu, chấm điểm |
| **Student (Sinh viên)** | `student1_demo` | `Student123@` | Tham gia lớp, nộp bài tập, làm bài kiểm tra quiz |
| **Student 2** | `student2_demo` | `Student123@` | Thử nghiệm nộp bài song song |
| **Teacher (Rỗng)** | `teacher_empty` | `Teacher123@` | Kiểm thử trạng thái chưa có lớp (Empty State) |
| **Student (Rỗng)** | `student_empty` | `Student123@` | Kiểm thử trạng thái chưa tham gia lớp nào |

> 💡 **Đăng nhập siêu tốc (1-Click Demo Login):**  
> Truy cập [http://localhost:5173/login/demo](http://localhost:5173/login/demo) — chỉ cần bấm nút **"Login as Teacher"** hoặc **"Login as Student"** là vào thẳng hệ thống, không cần gõ mật khẩu.

---

## 📍 Danh sách đường dẫn Localhost chi tiết (Feature URLs)

Teamate có thể click trực tiếp các liên kết dưới đây để kiểm thử từng tính năng cụ thể:

### 1. Xác thực & Đăng nhập (Authentication)
* **Trang chào mừng (Landing Page):** [http://localhost:5173/](http://localhost:5173/)
* **Trang đăng nhập chuẩn (Full-screen 1920x1080 Hero & Kính mờ):** [http://localhost:5173/login](http://localhost:5173/login)
* **Trang đăng nhập nhanh (1-Click Demo):** [http://localhost:5173/login/demo](http://localhost:5173/login/demo)
* **Trang đăng ký tài khoản mới:** [http://localhost:5173/register](http://localhost:5173/register)
* **Hồ sơ cá nhân & Đổi mật khẩu:** [http://localhost:5173/profile](http://localhost:5173/profile) *(Yêu cầu đăng nhập)*

### 2. Quản lý Lớp học & Nội dung (Classrooms & Workspaces)
* **Danh sách lớp học (Class List):** [http://localhost:5173/classes](http://localhost:5173/classes)
  * *Teacher:* Xem danh sách lớp, tạo lớp mới, lấy mã tham gia (Join Code).
  * *Student:* Tham gia lớp bằng mã mời.
* **Chi tiết lớp học Lập trình Web (Class Detail):** [http://localhost:5173/classes/cls-a](http://localhost:5173/classes/cls-a)
  * Tab **Bảng tin (Stream):** Đăng thông báo, thảo luận.
  * Tab **Tài liệu (Documents):** Tải lên, tải về, xem tài liệu lớp học.
  * Tab **Bài tập (Assignments):** Giao bài, nộp bài tập, chấm điểm sinh viên.
  * Tab **Kiểm tra (Quizzes):** Tạo bài kiểm tra trắc nghiệm, làm bài thi trực tuyến.
  * Tab **Tiến độ (Progress):** Theo dõi mức độ hoàn thành bài và phổ điểm.
* **Chi tiết lớp học Cơ sở dữ liệu:** [http://localhost:5173/classes/cls-b](http://localhost:5173/classes/cls-b)

### 3. Trung tâm tổng quan & Kết quả học tập (Overview Hubs)
* **Bảng điều khiển học tập (Home Dashboard):** [http://localhost:5173/home](http://localhost:5173/home)
* **Kho tài liệu tổng hợp (All Documents):** [http://localhost:5173/documents](http://localhost:5173/documents)
* **Kho bài kiểm tra tổng hợp (All Quizzes):** [http://localhost:5173/quizzes](http://localhost:5173/quizzes)
* **Bảng điểm & kết quả bài thi (Results):** [http://localhost:5173/results](http://localhost:5173/results)

### 4. Kiểm thử các trạng thái hệ thống & Xử lý lỗi (Error & State Testing Hub)
* 🎛️ **Bảng điều khiển trạng thái mẫu (Demo States Control Panel):** [http://localhost:5173/demo-states](http://localhost:5173/demo-states)  
  *(Trang trung tâm cho phép chuyển đổi tài khoản, đăng xuất, và mô phỏng tức thì tất cả các mã phản hồi HTTP)*
* **401 Unauthorized (Chưa xác thực / Hết phiên):** [http://localhost:5173/401](http://localhost:5173/401)
* **403 Forbidden (Từ chối truy cập / Sai quyền vai trò):** [http://localhost:5173/403](http://localhost:5173/403)
* **404 Not Found (Không tìm thấy tài nguyên):** [http://localhost:5173/404](http://localhost:5173/404)
* **409 Conflict (Xung đột dữ liệu / Sửa đồng thời):** [http://localhost:5173/409](http://localhost:5173/409)
* **Network Error (Mất kết nối máy chủ):** [http://localhost:5173/network-error](http://localhost:5173/network-error)

---

## 🎨 Điểm nhấn giao diện (UI Polish)
- **Hình nền Hero Đăng nhập:** Thiết kế vector độ phân giải `1920 × 1080`, hiển thị full-screen tràn viền mượt mà trên mọi kích thước màn hình.
- **Card Đăng nhập Frosted Glass:** Hiệu ứng kính mờ `backdrop-filter: blur(20px)` tinh tế, góc bo `12px` nhẹ nhàng, padding rộng rãi thoáng mắt.
- **Biểu tượng Vector đồng bộ:** 100% icon SVG được quản lý qua `AssetImage` và `manifest.js`, tuyệt đối không dùng emoji hay icon font.
- **Màu sắc chuẩn Design Tokens:** Hệ thống màu cam thương hiệu kết hợp trung tính xám, tuân thủ độ tương phản WCAG 2.1 AA.

---

## 📁 Cấu trúc tài liệu Frontend (`frontend/docs/`)
Toàn bộ tài liệu, kế hoạch và ảnh mockup đặc thù của giao diện được gom gọn trong `frontend/docs/`:
- **`docs/plans/`:** Kế hoạch tinh chỉnh giao diện (`ui-polish`, `ui-polish-r2`).
- **`docs/patches/`:** Đặc tả giao diện gốc (`ui-spec-pack`), ảnh mockup màn hình (`ui-mockup-patch`), và tính năng bổ sung (`ui-testimonials-patch`).

