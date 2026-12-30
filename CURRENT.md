# Trạng thái hiện tại

Lịch sử các mốc trước nằm nguyên văn ở [evidence/current-archive.md](evidence/current-archive.md). Kế hoạch: [PLAN.md](PLAN.md). Yêu cầu: [Spec.md](Spec.md).

## Hiện hành — Làm sạch `feat/final-look-ui` & đồng bộ `main` (31/12/2026 00:07 GMT+7)

- **Nhánh:** `feat/final-look-ui` (nền `ec3ee91`, gộp `main` @ `f2b02da` chứa `CR-DOC-ATTACH` và `CR-AS-SCORE-LABEL`).
- **Đã làm:** giữ Welcome v2.3 (6 video `.mp4` + poster thật, `MediaSlot` tối giản, 5 figure nâng cấp, mốc Mascot `#testimonials`), Stream Spotlight (`FE-STR-01`), `specCompliance.test.js` (`DRIFT-07..13`) và bộ 6 tài liệu tổng hợp `docs/frontend/*`; hoàn nguyên 100% `backend/**` về đúng `main` (`0` file diff), hoàn nguyên đánh số `KT-001..026`, xóa 24 ảnh chân dung không nguồn gốc giữ `D5`/`KT-006`, đính chính ngày biên soạn tổng hợp `30/12/2026` trong `docs/frontend/*`, gộp `ui-spec-stream-spotlight.md` vào [docs/ui-spec.md](docs/ui-spec.md) §4.6, gỡ 2 component chết (`DocumentLinkedView.jsx`, `QuizLinkedView.jsx`), và thêm refetch 1 lần cùng 5 unit test cho `FE-STR-01` ([itemSpotlightLogic.js](frontend/src/hooks/itemSpotlightLogic.js), [itemSpotlight.test.js](frontend/test/itemSpotlight.test.js)).
- **Kết quả:** Frontend **246/246 PASS** (40 file test, gồm `sourceRules.test.js` 10/10 và `specCompliance.test.js` 7/7) ở 3 múi giờ (`UTC`, `Asia/Ho_Chi_Minh`, `America/Los_Angeles`); `npm run build` **PASS** (`0` chunk mock); `git diff --check` **PASS**. Kiểm Chromium live trên cụm cô lập (`1280×800`) **PASS** cho Welcome v2.3 (6 video + poster `200`/`206`, `0` ảnh chân dung `/assets/avatars/`, Mascot hiện tại `#testimonials`, `0` console error); phần đăng nhập lại luồng trong app bỏ qua theo quyết định người dùng. Backend không đổi mã nguồn so với `main`, giữ `437/437`.
- **Bằng chứng:** [evidence/ui.md](evidence/ui.md) (mục `2026-12-31 00:07`).
- **Môi trường:** container `learnclass-flui-verify-pg`, Backend `18111`, Vite `5180` và thư mục tạm đã dọn sạch. Không đụng container hay server có sẵn (`learnclass-postgres:5432`).

## Việc còn mở

- `PM-11`: **Để mở, cần quyết định thiết kế** (`D12`: không đổi bảng màu ở nhánh này). Ở Welcome, chữ cam đạt 2.80:1 trên nền trắng và 2.05:1 trên vệt nền đậm nhất; nhãn cam đậm 3.26:1; chữ trắng trên nút cam 2.80:1. Ngưỡng là 3:1 với chữ lớn, 4.5:1 với chữ thường.
- `FE-D-08`: thay hoặc gỡ lời chứng thực mẫu trước khi công khai.
- Microsoft Edge và Mozilla Firefox: Chưa chạy.
- `UI-03`, `UI-06`, `UI-10` và phần Mobile tạm hoãn theo `RMK-D-04`, gồm trang Documents của Teacher tràn ngang ở 390 px.

## Next action

Merge nhánh `feat/final-look-ui` vào `main` (và kiểm tay nhanh luồng Stream Spotlight sau đăng nhập trên môi trường thật nếu muốn trước buổi thuyết trình).
