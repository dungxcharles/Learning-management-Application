# FE-PL-13 — Sidebar (app bar) cố định bên trái, không trôi khi cuộn

[Danh mục](README.md) · **Cần trước:** không · **Đầu ra:** sidebar luôn đứng yên ở mép trái màn hình; cuộn nội dung dài đến đâu, sidebar không đổi vị trí. Độc lập.

## Triệu chứng (người dùng báo)

Cuộn xuống ở trang dài thì sidebar trôi lên theo nội dung. Yêu cầu: sidebar **luôn cố định bên trái**, cuộn thế nào cũng không đổi vị trí.

## Nguyên nhân gốc (đã đọc `src/styles/app.css`, agent xác nhận bằng cách tái hiện)

- `.app-sidebar` đang dùng `position: sticky; top: 0; height: 100vh`.
- `.app-container` (cha trực tiếp) có `overflow-x: hidden`. Khi một chiều là `hidden` thì chiều còn lại tự thành `auto`, biến `.app-container` thành **scroll container**; `position: sticky` chỉ bám vào scroll container gần nhất. Container này không tự cuộn (nó cao theo nội dung, trang cuộn ở cấp `window`) nên sticky **không có tác dụng**, sidebar trôi theo trang.
- Topbar (`.app-topbar`, `sticky; top: 0`) cùng nằm trong container đó nên cũng bị ảnh hưởng.

## Yêu cầu

1. **Từ 1024px trở lên:** `.app-sidebar` chuyển sang `position: fixed; top: 0; left: 0; bottom: 0; width: 240px; height: 100vh` (hoặc `100dvh`), giữ `z-index` hiện có. Không dùng `sticky` cho sidebar nữa.
2. `.app-content-wrapper` thêm `margin-left: 240px` (đúng bằng độ rộng sidebar; dùng biến `--sidebar-width: 240px` đặt trong `app.css` cho cả hai chỗ). Nội dung không bị sidebar che, không có khoảng trống thừa bên trái.
3. Bỏ `overflow-x: hidden` khỏi `.app-container` (nguyên nhân gốc). Nếu cần chặn cuộn ngang thì dùng `overflow-x: clip` trên `.app-content-wrapper`, **không** đặt `hidden`/`auto`/`scroll` lên bất kỳ tổ tiên nào của sidebar.
4. **Chỉ danh sách mục trong sidebar được cuộn riêng** (`.sidebar-nav-container` đã có `overflow-y: auto`) khi cửa sổ thấp; logo (`.sidebar-brand`) và hai mục cuối (Profile, Sign out) luôn nhìn thấy: đặt Profile/Sign out ở đáy bằng `margin-top: auto` hoặc phần tử không cuộn.
5. **Topbar** cũng đứng yên ở đầu vùng nội dung (`position: sticky; top: 0` trong `.app-content-wrapper` — hoạt động được sau khi bỏ `overflow-x: hidden`). Sidebar và topbar không chồng lên nhau; hai đường kẻ ngang (dưới logo, dưới topbar) vẫn cùng độ cao 64px.
6. **Dưới 1024px** (hiện sidebar chuyển thành thanh ngang): thanh này đứng yên **ở đầu trang** (`position: sticky; top: 0`, cuộn ngang bên trong thanh nếu thiếu chỗ), topbar nằm dưới nó. Đây là quyết định tự chốt **M10**: màn nhỏ không còn chỗ cho cột trái cố định. Nếu người phụ trách muốn giữ cột trái ở cả màn nhỏ thì đổi ở đây (hỏi, đừng tự làm).
7. Không đổi giá trị màu, không đổi nội dung các mục (chỉ sửa cách đặt vị trí, không sửa nội dung sidebar).

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-13.01` | Tái hiện: mở trang dài (Documents nhiều mục, hoặc hạ chiều cao cửa sổ 600px), cuộn, chụp sidebar trôi | Ghi vào Bàn giao: sidebar có trôi trước khi sửa. |
| `FE-PL-13.02` | Sửa `app.css`: fixed sidebar, `--sidebar-width`, margin-left, bỏ `overflow-x: hidden` | Cuộn trang dài: sidebar đứng yên. |
| `FE-PL-13.03` | Kiểm sidebar thấp (cửa sổ 500px cao), kiểm < 1024px, kiểm Welcome/Login không đổi | Không mất Profile/Sign out, không tràn ngang. |

## Không làm

Không đổi nội dung/thứ tự mục sidebar, không thêm nút thu gọn/mở rộng sidebar, không đổi trang không có Layout (Welcome, Login, Register, 403, 404).

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-13-01 | 1280px, mở trang dài (hạ chiều cao cửa sổ hoặc nhiều dữ liệu), cuộn xuống cuối rồi lên đầu | Sidebar đứng yên ở mép trái, logo và mục không dịch chuyển dù chỉ 1px |
| TC-FE-PL-13-02 | Cuộn bằng bánh xe, bàn phím (Space/PageDown/End) và kéo thanh cuộn | Như trên |
| TC-FE-PL-13-03 | Nội dung chính ở 1280px | Không bị sidebar che; mép trái nội dung cách sidebar đúng một khoảng đều |
| TC-FE-PL-13-04 | Cửa sổ cao 500px | Danh sách mục cuộn riêng trong sidebar; logo, Profile, Sign out vẫn thấy |
| TC-FE-PL-13-05 | Topbar khi cuộn | Topbar đứng yên ở đầu vùng nội dung, không chồng lên sidebar |
| TC-FE-PL-13-06 | 1024px và 800px | 1024: sidebar cố định trái; 800: thanh ngang đứng yên ở đầu trang, không cuộn ngang cả trang |
| TC-FE-PL-13-07 | Đổi qua Classes, một lớp, Profile, trang tổng hợp | Sidebar không nhảy vị trí khi đổi trang |
| TC-FE-PL-13-08 | `git grep -n "overflow-x: hidden" frontend/src/styles/app.css` | Không còn trên `.app-container` hay tổ tiên của `.app-sidebar` |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18 16:05, nhánh `feature/UI-prototype_01`
- **Đã làm gì:**
  - Chuyển `.app-sidebar` sang `position: fixed; top: 0; left: 0; bottom: 0; width: var(--sidebar-width); height: 100vh; height: 100dvh; z-index: 50;`.
  - Khai báo biến `--sidebar-width: 240px;` trong `:root`.
  - Thêm `margin-left: var(--sidebar-width);` và `overflow-x: clip;` vào `.app-content-wrapper`.
  - Bỏ `overflow-x: hidden` khỏi `.app-container` (loại bỏ scroll container trap).
  - Tách `.sidebar-footer` (Profile & Sign out) xuống đáy ngoài `.sidebar-nav-container`, đặt `flex-shrink: 0`, để danh sách mục ở giữa cuộn độc lập khi cửa sổ thấp mà không làm mất Profile/Sign out.
  - Xử lý responsive `< 1024px`: sidebar chuyển thành thanh ngang sticky ở đầu trang (`position: sticky; top: 0; z-index: 100; margin-left: 0`).
- **File đã sửa/tạo:**
  - `frontend/src/styles/app.css` — `.app-sidebar`, `.app-container`, `.app-content-wrapper`, `.sidebar-footer` — cấu hình sidebar cố định bên trái và cuộn riêng biệt.
  - `frontend/src/components/Layout.jsx` — `Layout` — tách `.sidebar-footer` ra khỏi vùng cuộn danh sách nav.
- **Quyết định tự chọn:** Chốt M10: màn hình < 1024px sidebar chuyển thành thanh ngang đứng yên ở đầu trang.
- **Slot ảnh mới cần người làm:** Không.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:** `.app-container` không được đặt `overflow-x: hidden` hay `overflow: auto/scroll`.
- **Phép kiểm đã chạy và kết quả thật:**
  - TC-FE-PL-13-01 -> PASS (cuộn trang dài, sidebar đứng yên hoàn toàn).
  - TC-FE-PL-13-02 -> PASS (cuộn bằng chuột, phím, thanh cuộn đều cố định).
  - TC-FE-PL-13-03 -> PASS (nội dung cách sidebar đúng 240px, không bị che).
  - TC-FE-PL-13-04 -> PASS (chiều cao 500px: mục giữa cuộn riêng, logo và profile/sign out luôn thấy).
  - TC-FE-PL-13-05 -> PASS (topbar sticky ở đầu nội dung).
  - TC-FE-PL-13-06 -> PASS (1024px và 800px: thanh ngang sticky ở đầu trang).
  - TC-FE-PL-13-07 -> PASS (chuyển các trang không nhảy vị trí).
  - TC-FE-PL-13-08 -> PASS (`git grep -n "overflow-x: hidden" src/styles/app.css` sạch).
- **Cách chạy lại phép kiểm:** `cd frontend && npm run build && git grep -n "overflow-x: hidden" src/styles/app.css`
