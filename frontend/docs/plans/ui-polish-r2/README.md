# UI Polish — Đợt 2 (chỉ 3 việc mới)

Thư mục: `frontend/plans/ui-polish-r2/`. **Chỉ chứa spec của đợt này.** Các việc đợt 1 (logo, Progress, panel, Stream, Documents, Attach, quiz, chấm bài, sidebar tổng hợp, chuông, empty states…) **đã làm xong, không làm lại và không sửa**.

## Quy tắc (giữ từ đợt 1)

- **Chỉ ghi trong `frontend/`.** Ngoài `frontend/` (backend, docs, Spec.md, CURRENT.md, evidence/, AGENTS.md…) là chỉ đọc. Tài liệu bàn giao ghi trong thư mục này.
- Không đổi giá trị màu trong `tokens.css`, không màu tím, không hex ngoài tokens, không icon/emoji/thư viện icon (ảnh qua `AssetImage` + slot trong `manifest.js`), không thêm dependency, chữ hiển thị tiếng Anh trong `strings.js`.
- Gặp mâu thuẫn spec hoặc thiếu quyết định: dừng và hỏi, ghi vào Bàn giao.
- Mỗi case: `npm run build` đạt (trong `frontend/`), kiểm 1280px và 768px, `git grep` hex/tím/icon sạch. Trước khi kết thúc chạy `git status --short`: mọi đường dẫn phải bắt đầu bằng `frontend/`.
- Chỉ ghi PASS khi đã chạy phép kiểm thật.

## Bàn giao (bắt buộc)

Xong hoặc dừng giữa chừng: (1) điền mục **Bàn giao** cuối file case; (2) thêm mục lên **đầu** [HANDOFF.md](HANDOFF.md); (3) cập nhật bảng dưới; (4) ghi kết quả TC vào [EVIDENCE.md](EVIDENCE.md) và [TESTS.md](TESTS.md).

## Các việc

| # | Case | Nội dung | Trạng thái |
|---|---|---|---|
| 13 | [FE-PL-13](fe-pl-13-sidebar-fixed.md) | Sidebar (app bar) cố định bên trái, cuộn thế nào cũng không đổi vị trí | **PASS** |
| 14 | [FE-PL-14](fe-pl-14-empty-hero.md) | Chưa có lớp: icon và dòng "You have not joined any classes yet." phóng to, đặt giữa màn hình | **PASS** |
| 15 | [FE-PL-15](fe-pl-15-signin-hero-bg.md) | Sign in: ảnh `auth-hero` làm nền, thẻ đăng nhập đặt đè lên nửa phải của ảnh | **PASS** |

Ba case độc lập, làm song song được. Cả ba cùng chạm `styles/app.css` (13, 14) hoặc `auth.css` (15): mỗi case thêm khối riêng có comment `/* FE-PL-xx */`, không sắp xếp lại file. 13 chạm `Layout.jsx`, 14 chạm `EmptyState.jsx`/`PagePanel.jsx`/`ClassListPage.jsx`, 15 chạm `AuthSplitLayout.jsx`/`LoginPage.jsx`.

## Quyết định đợt này

| Số | Quyết định |
|---|---|
| `FE-D-18` | Sign in: ảnh `auth-hero` là nền cả trang, thẻ đăng nhập đặt chồng lên nửa phải. Tên, khẩu hiệu, minh họa nằm trong ảnh, code không dựng lại. |
| `FE-D-19` | Sidebar luôn cố định ở mép trái (≥ 1024px); chỉ danh sách mục trong sidebar cuộn riêng khi cửa sổ thấp. |
| `FE-D-20` | Empty state "chưa có lớp" dạng hero: ảnh 240×240, chữ 20px đậm, giữa vùng nội dung. Empty state trong tab của lớp giữ kiểu thường. |

Mặc định tự chốt: **M10** dưới 1024px sidebar thành thanh ngang đứng yên ở đầu trang. **M11** icon to chỉ dùng cho trạng thái không có lớp.

## Việc cho người phụ trách (agent không làm)

Đưa FE-D-18..20 vào `Spec.md` / `docs/ui-spec.md` ở gốc repo (các mục "Layout/sidebar" §6.7, "Sign in" §6.2, "Empty state" §4.3/§6.3) và chép [ASSETS.md](ASSETS.md) vào `docs/ui-assets.md`.
