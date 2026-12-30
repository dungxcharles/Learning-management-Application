# Đặc tả UI/UX — Hiệu ứng Jump & Fast Pop Spotlight từ Stream / Notifications (`FE-STR-01`)

- **Mã hạng mục:** `FE-STR-01` (Stream & Notification Jump-to-Item Spotlight)
- **Ngày chốt đặc tả:** `30/12/2026` (thuộc mốc `FE-SDD v2.2`, chốt trước khi triển khai `hooks/useItemSpotlight.js`)
- **Phạm vi áp dụng:**
  - `frontend/src/components/class/DocumentsTab.jsx`
  - `frontend/src/components/class/QuizzesTab.jsx`
  - `frontend/src/styles/classStream.css` (hoặc `app.css`)
  - `frontend/src/constants/strings.js`
- **Giữ nguyên không đổi:**
  - `frontend/src/services/streamData.js` (vẫn điều hướng đúng URL `/classes/:id/documents?documentId=:id`, `/classes/:id/quizzes?quizId=:id`, `/classes/:id/assignments?assignmentId=:id`).
  - **Assignment:** vẫn mở thẳng màn hình chi tiết / nộp bài / chấm bài như hiện tại.
- **Tài liệu liên quan:** [docs/ui-spec.md](ui-spec.md) (§4.4, §4.6, §6.7), `Spec.md` (`FE-D-02`, `FE-D-06`, `KT-024`, `STAB-11`).

---

## 1. Mục tiêu trải nghiệm

Khi người dùng bấm vào một mục **Document** hoặc **Quiz** từ tab **Stream** (hoặc trang **Notifications**):
- Thay vì chuyển sang một màn hình riêng cô lập, ứng dụng **mở thẳng tab Documents / Quizzes** hiển thị đầy đủ danh sách của lớp.
- Cuộn mượt đưa đúng hàng tài liệu / thẻ quiz mục tiêu vào giữa khung nhìn.
- Chạy hiệu ứng **Pop-in / Pop-out nhanh, dứt khoát (~1.15 giây tổng cộng)**: làm dịu nhẹ các mục xung quanh và bật nổi mục tiêu lên, giúp người dùng nhận diện ngay vị trí bài trong danh sách và thao tác trực tiếp (`Preview`, `Download`, `Start Quiz`, `View Results`, ...).

---

## 2. Đặc tả hành vi chi tiết

### 2.1. Nhịp thời gian & Hiệu ứng thị giác (Fast Pop-in / Pop-out)

| Giai đoạn | Thời lượng | Mục tiêu (Target Row / Card) | Các mục xung quanh (Siblings) |
|---|---:|---|---|
| **Trễ ban đầu (`idle`)** | `100ms` | Hiển thị bình thường (chưa có hiệu ứng, cuộn tới giữa màn hình) để tạo nhịp nghỉ trước khi bật | Bình thường (`opacity: 1`) |
| **Pop-in** | `240ms` (`cubic-bezier(0.22, 1, 0.36, 1)`) | **Quiz (`.list-row-card`):** phóng to & nhô lên `scale(1.025) translateY(-2px)`, nền `--color-accent-tint`, viền cam sắc nét (`--color-accent`) + `--shadow-md`. **Document (`<tr>` trong bảng):** không dùng `scale`/viền ngoài để tránh vỡ bảng; sáng mượt nền `--color-accent-tint` + **thanh nhấn dọc cam 2px bên trong mép trái** (`inset 2px 0 0 0 var(--color-accent)`) | Dịu nhẹ `opacity: 0.55` (Document) / `0.62` (Quiz) (`200ms ease-out`) |
| **Hold** | `650ms` | Giữ trạng thái nổi bật | Giữ độ dịu nhẹ |
| **Pop-out (thọt xuống / mờ về)** | `260ms` (`--ease-out`) | **Quiz:** hạ mượt về `scale(1) translateY(0)`; **Document:** rút mượt thanh nhấn trái và nền về mặc định | Trả mượt về `opacity: 1` |
| **Tổng thời lượng** | **`~1.25s`** | Kết thúc sạch, gỡ class spotlight và dọn query URL | Kết thúc sạch |

- **Ngắt sớm khi người dùng tương tác:** Nếu người dùng bấm hoặc focus vào bất kỳ phần tử nào khác trong danh sách trong lúc đang hold, hiệu ứng chuyển sang **Pop-out ngay lập tức** (không giữ cảm giác bị khóa).
- **Cuộn tới mục tiêu:** Ngay khi danh sách tải xong và phần tử mục tiêu có trong DOM, gọi `element.scrollIntoView({ behavior: prefersReduced ? 'auto' : 'smooth', block: 'center' })`.
- **Dọn URL sạch:** Sau khi spotlight hoàn tất (hoặc bị ngắt), xóa query `?documentId=...` / `?quizId=...` bằng `navigate(..., { replace: true })` để khi người dùng `F5` hoặc đổi thao tác không bị kích hoạt lại hiệu ứng ngoài ý muốn.

### 2.2. Hành vi theo từng loại tài nguyên

1. **Document (`/classes/:id/documents?documentId=:id`):**
   - Hiển thị danh sách `DocumentsTab` bình thường (không chuyển sang màn hình tách biệt).
   - **Không tự động tải file blob** khi mở link (giữ nguyên nguyên tắc bảo mật chỉ tải khi người dùng chủ động bấm `Preview` hoặc `Download`).
   - Nếu `documentId` tồn tại trong lớp → cuộn tới + chạy Fast Pop Spotlight trên đúng hàng tài liệu đó (cả Teacher và Student).
   - Nếu `documentId` không hợp lệ hoặc tài liệu đã bị xóa / không thuộc lớp → hiển thị thanh cảnh báo `role="alert"` rõ ràng phía trên danh sách (`This document is no longer available in this class.`) kèm nút đóng; vẫn cho xem các tài liệu còn lại.

2. **Quiz (`/classes/:id/quizzes?quizId=:id`):**
   - Hiển thị danh sách `QuizzesTab` bình thường (không tự động vào làm bài hay kích hoạt đồng hồ đếm ngược).
   - Nếu `quizId` tồn tại trong lớp → cuộn tới + chạy Fast Pop Spotlight trên đúng thẻ Quiz đó (người dùng thấy ngay badge trạng thái, hạn nộp và nút `Start Quiz` / `Continue` / `View Results` / `Edit`).
   - Nếu `quizId` không hợp lệ hoặc quiz đã bị xóa / không thuộc lớp → hiển thị thanh cảnh báo `role="alert"` rõ ràng phía trên danh sách (`This quiz is no longer available in this class.`) kèm nút đóng.

3. **Assignment (`/classes/:id/assignments?assignmentId=:id`):**
   - **Giữ nguyên hành vi hiện tại** (mở thẳng chi tiết bài tập / khung nộp bài / chấm bài vì cần nhiều không gian thao tác).

### 2.3. Truy cập, Reduced-motion & Quy tắc kỹ thuật

- **`prefers-reduced-motion: reduce`:** Tắt hoàn toàn `transform: scale(...)` và transition động; cuộn tức thì (`behavior: 'auto'`), chỉ tô viền nhấn `--color-accent` + nền `--color-accent-tint` tĩnh trong `800ms` rồi gỡ ngay.
- **Không tràn ngang (`>= 768px`):** Container danh sách / bảng phải xử lý `overflow-x: clip` (hoặc đặt `box-shadow` & `outline` gọn trong padding) sao cho `scale(1.015)` không làm xuất hiện thanh cuộn ngang (`scrollWidth <= clientWidth`).
- **Chuẩn màu & chữ (`KT-024`, `FE-D-02`, `FE-D-06`):**
  - 100% màu dùng CSS token trong `tokens.css` (0 mã `#hex`, `rgb()`, `rgba()`).
  - 100% chuỗi thông báo tiếng Anh lấy từ `STRINGS` (`constants/strings.js`).
  - Không thêm dependency mới.

---

## 3. Tiêu chí nghiệm thu (Acceptance Criteria)

| Mã AC | Tiêu chí kiểm tra |
|---|---|
| `AC-FE-STR-01-01` | Bấm vào bài **Document** từ Stream/Notifications → mở tab Documents, cuộn tới đúng hàng, chạy Pop-in (`220ms`) → Hold (`700ms`) → Pop-out (`250ms`) (tổng ~1.15s), không tự tải file blob. |
| `AC-FE-STR-01-02` | Bấm vào bài **Quiz** từ Stream/Notifications → mở tab Quizzes, cuộn tới đúng thẻ, chạy cùng nhịp Fast Pop Spotlight (~1.15s), không tự bắt đầu làm bài. |
| `AC-FE-STR-01-03` | Các mục xung quanh chỉ giảm `opacity` nhẹ rồi trả lại `1` sau ~1.15s; không giật cột bảng, không phát sinh thanh cuộn ngang ở `768px`, `1280px`, `1366px`. |
| `AC-FE-STR-01-04` | Link trỏ tới `documentId` hoặc `quizId` đã bị xóa / sai lớp hiện thông báo `role="alert"` rõ ràng (`STAB-11`). |
| `AC-FE-STR-01-05` | Với `prefers-reduced-motion: reduce`: không zoom/nhảy, chỉ cuộn tức thì và tô viền tĩnh rồi tắt. |
| `AC-FE-STR-01-06` | `npm run test:all` (bao gồm `sourceRules.test.js` kiểm `KT-024`) và `npm run build` đều PASS 100%. |
