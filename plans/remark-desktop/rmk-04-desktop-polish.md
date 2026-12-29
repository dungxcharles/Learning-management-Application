# RMK-04 — Trau Chuốt Desktop: Welcome, Stream/Cards/Results, Register & Pluralization (`UI-07`, `UI-13`, `UI-14`)

[Mục lục plan](README.md) · [Spec RMK v1.0](../../docs/remark-desktop/spec.md) · [GATE bắt buộc](../../docs/tests/remark-desktop/gates.md#rmk-04) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec RMK v1.0](../../docs/remark-desktop/spec.md) §4 (`AC-RMK-07`, `AC-RMK-08`, `AC-RMK-09`); ảnh lỗi gốc: [UI-07-welcome-hero-pill-overlap-and-dup-logo.png](../../docs/remark-desktop/image/UI-07-welcome-hero-pill-overlap-and-dup-logo.png), [UI-13-stream-same-badge-colors.png](../../docs/remark-desktop/image/UI-13-stream-same-badge-colors.png), [UI-14-register-form-validation-and-password-clip.png](../../docs/remark-desktop/image/UI-14-register-form-validation-and-password-clip.png), [UI-14-quizzes-pluralization-1-questions.png](../../docs/remark-desktop/image/UI-14-quizzes-pluralization-1-questions.png).
- **Cần trước:** [RMK-03](rmk-03-breadcrumb-and-progress.md).
- **Đầu ra:** Trang Welcome sạch lỗi chồng pill/lặp logo/ảnh rỗng; Stream, Classes và Results có màu badge và dấu hiệu bấm được rõ ràng; form `/register` và nhãn số ít/số nhiều ở Quizzes sắc nét trên Desktop `1366×768` & `1920×1080`.
- **Ước tính cơ sở:** 2–3 giờ.

## 1. Phạm vi

- Welcome: `frontend/src/components/welcome/WelcomeNavbar.jsx`, `WelcomeHero.jsx`, `FloatingChip.jsx`, `frontend/src/components/AssetImage.jsx`, `frontend/src/index.css` (`UI-07`)
- Stream, Classes & Results affordance: `frontend/src/components/class/StreamTab.jsx`, `frontend/src/pages/ClassListPage.jsx`, `frontend/src/pages/ResultsPage.jsx`, `frontend/src/styles/app.css` (`UI-13`)
- Register & Pluralization: `frontend/src/pages/RegisterPage.jsx`, `frontend/src/styles/auth.css`, `frontend/src/components/class/QuizzesTab.jsx`, helper số ít/số nhiều + unit test `frontend/test/formatCount.test.js` (hoặc mở rộng `frontend/test/quizPresets.test.js`) (`UI-14`)

Không sửa backend, không thêm dependency/icon ngoài, không chỉnh header Mobile (tạm hoãn theo `RMK-D-04`), không sửa modal `Join Class` (`UI-08` đã bỏ theo `RMK-D-02`).

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| `RMK-04.01` | Sửa `UI-07` trên trang Welcome (`/`): chỉnh tọa độ/khoảng cách pill nổi `"Progress"` (và kiểm mọi `FloatingChip`) sao cho không giao cắt `<h1>` ở `1366×768` & `1920×1080`; bỏ chữ `"LearnClass"` bị lặp bên cạnh ảnh `brand-logo` ở `WelcomeNavbar.jsx` (giữ hành vi bấm logo cuộn `top: 0` của `PB-02`); kiểm `AssetImage.jsx` / các component Welcome để loại bỏ hoàn toàn 12 thẻ `<img src="">` (`naturalWidth === 0`). | Hero sạch đẹp, `0` giao cắt `<h1>`, logo navbar không lặp chữ, `0` thẻ `<img>` rỗng trong DOM trang `/`. | `GATE-RMK-04-01` |
| `RMK-04.02` | Sửa `UI-13` trên Desktop: (1) Phân biệt 3 màu badge rõ ràng cho `Document`, `Quiz`, `Assignment` trên `StreamTab.jsx` (dùng CSS token `var(--*)`), tạo style link rõ ràng cho nút `View`, bỏ gạch chân cả khối mô tả/ngày khi hover; (2) Bỏ gạch chân toàn bộ mô tả & ngày tạo khi hover thẻ lớp trên `ClassListPage.jsx`; (3) Tạo style link/hover rõ ràng cho tiêu đề có thể bấm trên `ResultsPage.jsx`. | Nhìn vào Stream/Classes/Results nhận biết ngay loại mục và đâu là phần tử bấm được; không phá layout tên lớp 150 ký tự của `STAB-05` hay ẩn/hiện lớp `PB-04`. | `GATE-RMK-04-02` |
| `RMK-04.03` | Sửa `UI-14`: (1) Trên `RegisterPage.jsx` & `auth.css`, tăng `padding-right` ô Password/Confirm Password để placeholder không dính nút `Show`/`Hide`, tách màu `"Already have an account?"` (xám muted) + `"Sign In"` (cam) đồng nhất `/login`, gọn khoảng cách thông báo lỗi (bảo toàn 100% `STAB-02` & `G05`); (2) Chuẩn hóa số ít/số nhiều (`1 question` / `2 questions`, `1 attempt` / `2 attempts`) trên `QuizzesTab.jsx` kèm unit test; chạy `npm run test:all` + `npm run build`. | Form `/register` sắc nét, không đè placeholder, đồng bộ `/login`; nhãn `1 question` / `1 attempt` chính xác; `npm run test:all` + `npm run build` PASS. | `GATE-RMK-04-03` |

## 3. Điều kiện hoàn tất task

Đạt **3/3 GATE** (`GATE-RMK-04-01..03`) trong [gates.md](../../docs/tests/remark-desktop/gates.md#rmk-04), có unit test cho pluralization, toàn bộ suite FE + `npm run build` PASS, ảnh đối chiếu sau sửa cho `UI-07`, `UI-13`, `UI-14`.

## 4. Khi có vấn đề và bàn giao

Dừng ngay nếu sửa `/register` ảnh hưởng bất kỳ test nào của `STAB-02` (`npm run test:auth`) hoặc sửa `WelcomeHero`/`AssetImage` gây vỡ ảnh ở các trang khác. Cập nhật [results.md](../../docs/tests/remark-desktop/results.md), `evidence/remark-desktop.md`, `evidence/ui.md`, [CURRENT.md](../../CURRENT.md). Không tự commit/push/merge.
