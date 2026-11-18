# TESTS — UI Polish đợt 2

[Danh mục](README.md)

Gom từ bảng Nghiệm thu từng case (bảng trong file case là gốc). Điền kết quả thật: `PASS`, `FAIL`, hoặc `Chưa chạy (lý do)`.


## FE-PL-13 — Sidebar (app bar) cố định bên trái, không trôi khi cuộn

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-13-01 | 1280px, mở trang dài (hạ chiều cao cửa sổ hoặc nhiều dữ liệu), cuộn xuống cuối rồi lên đầu | Sidebar đứng yên ở mép trái, logo và mục không dịch chuyển dù chỉ 1px | PASS |
| TC-FE-PL-13-02 | Cuộn bằng bánh xe, bàn phím (Space/PageDown/End) và kéo thanh cuộn | Như trên | PASS |
| TC-FE-PL-13-03 | Nội dung chính ở 1280px | Không bị sidebar che; mép trái nội dung cách sidebar đúng một khoảng đều | PASS |
| TC-FE-PL-13-04 | Cửa sổ cao 500px | Danh sách mục cuộn riêng trong sidebar; logo, Profile, Sign out vẫn thấy | PASS |
| TC-FE-PL-13-05 | Topbar khi cuộn | Topbar đứng yên ở đầu vùng nội dung, không chồng lên sidebar | PASS |
| TC-FE-PL-13-06 | 1024px và 800px | 1024: sidebar cố định trái; 800: thanh ngang đứng yên ở đầu trang, không cuộn ngang cả trang | PASS |
| TC-FE-PL-13-07 | Đổi qua Classes, một lớp, Profile, trang tổng hợp | Sidebar không nhảy vị trí khi đổi trang | PASS |
| TC-FE-PL-13-08 | `git grep -n "overflow-x: hidden" frontend/src/styles/app.css` | Không còn trên `.app-container` hay tổ tiên của `.app-sidebar` | PASS |

## FE-PL-14 — Empty state "chưa có lớp": icon và chữ phóng to, đặt giữa màn hình

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-14-01 | Student chưa vào lớp nào, `/classes`, 1280×800 | Ảnh 240×240 + chữ "You have not joined any classes yet." nằm giữa vùng nội dung (ngang và dọc), chữ 20px đậm hơn trước, nút Join class dưới chữ | PASS |
| TC-FE-PL-14-02 | Teacher chưa có lớp, `/classes` | Như trên với "You have not created any classes yet." và nút Create class | PASS |
| TC-FE-PL-14-03 | Đo bằng DevTools: tâm khối so với tâm vùng trống dưới tiêu đề | Lệch ≤ 8px theo cả hai trục | PASS |
| TC-FE-PL-14-04 | Đổi cao cửa sổ 600 → 1000px | Khối luôn ở giữa; cửa sổ thấp thì panel cuộn, khối không bị cắt | PASS |
| TC-FE-PL-14-05 | 768px | Ảnh 180×180, vẫn giữa, không cuộn ngang | PASS |
| TC-FE-PL-14-06 | Empty state trong tab của lớp (`cls-c` Documents) | Giữ kiểu cũ (160px), không bị phóng to | PASS |
| TC-FE-PL-14-07 | Chuyển Loading → Empty | Không nhảy bố cục rõ rệt; không lỗi console | PASS |
| TC-FE-PL-14-08 | `git grep -n "style=" frontend/src/components/EmptyState.jsx` | Không còn style inline cho bố cục | PASS |

## FE-PL-15 — Sửa Sign in: ảnh hero là nền cả trang, thẻ đăng nhập đè lên nửa phải

| TC | Kiểm | Mong đợi | Kết quả |
|---|---|---|---|
| TC-FE-PL-15-01 | Mở `/login` ở 1280px | Một ảnh nền phủ kín khung; thẻ Sign in nằm ở **nửa phải của ảnh**, căn giữa dọc; nửa trái chỉ thấy ảnh (tên, khẩu hiệu, minh họa nằm trong ảnh); **không** có khối demo | PASS |
| TC-FE-PL-15-02 | Mở `/login/demo` | Giống TC-01 + khối demo, bấm Demo Teacher vào được `/classes` | PASS |
| TC-FE-PL-15-05 | 768px và 600px | 768: ảnh nền + thẻ ở nửa phải, không tràn; 600: bỏ ảnh nền, chỉ còn thẻ ở giữa | PASS |
| TC-FE-PL-15-08 | Đọc DOM `/login`; xóa file ảnh hero (để placeholder) | Không có chữ "LearnClass" hay khẩu hiệu do code render trên trang; placeholder phủ kín khung và thẻ vẫn ở nửa phải | PASS |
| TC-FE-PL-15-09 | Resize 1280 → 1024 → 800 | Thẻ luôn nằm trong nửa phải của khung ảnh, không bị cắt, không đè lên nửa trái | PASS |
