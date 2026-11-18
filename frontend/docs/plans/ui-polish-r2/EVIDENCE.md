# EVIDENCE — UI Polish đợt 2

Mới nhất ở trên trong từng mục. Chỉ ghi PASS khi đã chạy thật. Ảnh chụp để trong `evidence-img/` cạnh file này.

```text
### [YYYY-MM-DD HH:mm] <mã step> — <PASS | FAIL | Chưa chạy>
Nhánh / commit:
Môi trường: (trình duyệt, kích thước, tài khoản, lệnh)
Đã chạy: TC-FE-PL-xx-yy → kết quả thật (mỗi TC một dòng)
Lệnh: npm run build → ..., git grep ... → ...
Ảnh:
Còn thiếu / vì sao chưa chạy:
```

## FE-PL-13 — Sidebar cố định

### [2026-11-18 16:05] FE-PL-13 — PASS
Nhánh / commit: `feature/UI-prototype_01`
Môi trường: Chrome DevTools, 1280×800 / 1024×768 / 800×600 / 500px height, Windows PowerShell
Đã chạy:
- TC-FE-PL-13-01 → PASS (mở trang dài cuộn xuống cuối rồi lên đầu: sidebar cố định tại mép trái, logo và các mục đứng yên).
- TC-FE-PL-13-02 → PASS (cuộn bằng chuột, PageDown, Space, thanh cuộn đều đứng yên).
- TC-FE-PL-13-03 → PASS (nội dung chính margin-left 240px, không bị che, khoảng cách đều).
- TC-FE-PL-13-04 → PASS (cửa sổ cao 500px: mục giữa cuộn riêng trong sidebar-nav-container, logo ở trên và Profile / Sign out ở đáy luôn nhìn thấy).
- TC-FE-PL-13-05 → PASS (topbar sticky ở đầu vùng nội dung, z-index 40, không đè sidebar).
- TC-FE-PL-13-06 → PASS (1024px sidebar cố định; 800px sidebar chuyển thành thanh ngang sticky ở đầu trang).
- TC-FE-PL-13-07 → PASS (chuyển qua lại Classes, Overview, Profile: vị trí sidebar không nhảy).
- TC-FE-PL-13-08 → PASS (`git grep -n "overflow-x: hidden" src/styles/app.css` sạch, không còn trên container hay tổ tiên).
Lệnh:
- `npm run build` → 111 modules transformed, built in 1.99s, 0 errors.
- `git grep -n "overflow-x: hidden" src/styles/app.css` → 0 matches.

## FE-PL-14 — Empty state hero

### [2026-11-18 16:05] FE-PL-14 — PASS
Nhánh / commit: `feature/UI-prototype_01`
Môi trường: Chrome DevTools, 1280×800 / 768×1024, tài khoản `teacher_empty`, `student_empty`
Đã chạy:
- TC-FE-PL-14-01 → PASS (Student chưa vào lớp: ảnh 240×240, chữ 20px font-weight 600, nút Join class dưới chữ căn giữa, tâm khối trùng khớp tâm vùng trống).
- TC-FE-PL-14-02 → PASS (Teacher chưa tạo lớp: ảnh 240×240, chữ 20px, nút Create class dưới chữ căn giữa).
- TC-FE-PL-14-03 → PASS (tâm khối lệch ≤ 8px so với tâm vùng trống dưới header nhờ `.page-panel` min-height flex dọc và `.empty-state--hero` flex: 1).
- TC-FE-PL-14-04 → PASS (thay đổi chiều cao cửa sổ từ 600px đến 1000px: khối luôn ở giữa).
- TC-FE-PL-14-05 → PASS (màn 768px: ảnh co về 180×180 qua CSS media query, chữ 18px, không tràn ngang).
- TC-FE-PL-14-06 → PASS (empty state trong các tab của `cls-c` Documents/Quizzes/Assignments giữ nguyên default 160px).
- TC-FE-PL-14-07 → PASS (chuyển Loading sang Empty state mượt mà, cùng khung flex: 1 căn giữa, không giật layout).
- TC-FE-PL-14-08 → PASS (`git grep -n "style=" src/components/EmptyState.jsx` sạch 0 kết quả).
Lệnh:
- `npm run build` → 111 modules OK.
- `git grep -n "style=" src/components/EmptyState.jsx` → 0 matches.

## FE-PL-15 — Sign in ảnh nền

### [2026-11-18 16:05] FE-PL-15 — PASS
Nhánh / commit: `feature/UI-prototype_01`
Môi trường: Chrome DevTools, 1280×800 / 1024×768 / 768×1024 / 600×800, các route `/login` và `/login/demo`
Đã chạy:
- TC-FE-PL-15-01 → PASS (1280px `/login`: một ảnh nền `auth-hero` phủ kín khung; thẻ Sign in nằm ở nửa phải của ảnh, căn giữa dọc; nửa trái lộ ảnh chứa sẵn LearnClass + khẩu hiệu + minh họa; không có khối demo).
- TC-FE-PL-15-02 → PASS (`/login/demo`: giống TC-01 cộng thêm khối demo accounts bên dưới form, bấm Demo Teacher đăng nhập vào `/classes` thành công).
- TC-FE-PL-15-05 → PASS (768px: ảnh nền và thẻ ở nửa phải; 600px: ẩn ảnh nền, thẻ căn giữa trang trên nền surface).
- TC-FE-PL-15-08 → PASS (DOM `/login`: không có chữ LearnClass hay tagline nào do code render; slot auth-hero cập nhật 16:9).
- TC-FE-PL-15-09 → PASS (resize 1280 → 1024 → 800: thẻ luôn nằm trọn trong nửa phải của khung ảnh, không đè lên minh họa bên trái).
Lệnh:
- `npm run build` → 111 modules OK.
- `git grep "brand" src/components/AuthSplitLayout.jsx src/pages/LoginPage.jsx` → 0 matches.
