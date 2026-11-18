# FE-PL-10 — Chuông thông báo cạnh user

[Danh mục](README.md) · **Cần trước:** [FE-PL-00](fe-pl-00-decisions.md) (FE-D-10), [FE-PL-04](fe-pl-04-workspace-panel.md) (`buildClassEvents`, `publishedAt`), [FE-PL-09](fe-pl-09-sidebar-aggregate.md) · **Đầu ra:** icon chuông cạnh khối user ở topbar; bấm hiện danh sách thông báo sắp theo thời gian (mới nhất trên). Tham chiếu bố cục: `docs/mockups/02-documents.png` (chuông đứng trước avatar + tên).

## Hiện trạng

`Layout.jsx` topbar chỉ có một link `topbar-user-profile` (avatar chữ cái + tên + vai trò) ở góc phải. Chưa có thông báo. Mock chưa có thực thể "notification" (và không cần): thông báo được **suy ra** từ sự kiện đang có trong mock.

## Yêu cầu

1. **Vị trí:** nút chuông ngay **bên trái** khối user trong `.app-topbar`, cùng chiều cao 40px, canh giữa dọc. Slot ảnh mới `ui-bell` (20×20, placeholder).
2. **Badge:** số chưa đọc (tối đa "9+") ở góc nút, nền `--color-accent`, chữ `--color-text-inverse`; ẩn khi 0. Kèm `aria-label` dạng "Notifications, 3 unread" (không chỉ dựa vào màu).
3. **Bấm chuông** mở panel thả xuống: rộng 360px, cao tối đa 420px cuộn dọc, neo mép phải dưới chuông, `role="dialog"`, `aria-label="Notifications"`. Đóng khi bấm ra ngoài / Esc / đổi route / chọn một thông báo; trả focus về chuông. Nút chuông có `aria-haspopup` và `aria-expanded`.
4. **Nội dung panel:** đầu panel "Notifications" + nút chữ **Mark all as read**. Danh sách **sắp theo thời gian giảm dần**. Mỗi dòng: một câu mô tả, dưới là thời gian tương đối ("2h ago", "Yesterday", ngày đầy đủ khi > 7 ngày; `title` chứa thời điểm đầy đủ). Chưa đọc: chữ đậm + chấm tròn CSS ở đầu dòng (hình CSS, không phải icon); đã đọc: chữ thường. Bấm dòng → đánh dấu đã đọc + điều hướng tới nơi liên quan + đóng panel.
5. **Rỗng:** "You're all caught up." (không ảnh).
6. **Sự kiện (suy ra, tối đa 30 mới nhất):**

| Vai trò | Sự kiện | Câu ví dụ | Điều hướng |
|---|---|---|---|
| Student | Tài liệu mới trong lớp mình | `New document in {Class}: {title}` | tab Documents của lớp |
| Student | Quiz Published | `New quiz in {Class}: {title}` | tab Quizzes |
| Student | Assignment Published | `New assignment in {Class}: {title}` | tab Assignments |
| Student | Bài của mình được chấm (`gradedAt`) | `Your assignment was graded in {Class}: {title}` | tab Assignments |
| Teacher | Học sinh nộp assignment (`submittedAt`) | `{Student} submitted {title} in {Class}` | tab Assignments |
| Teacher | Học sinh vào lớp (`joinedAt`) | `{Student} joined {Class}` | tab Members |

   Student chỉ thấy sự kiện từ lúc `joinedAt` của lớp đó (M9). Thời điểm: `uploadedAt` / `publishedAt` / `gradedAt` / `submittedAt` / `joinedAt`.
7. **Service** `src/services/notificationService.js`: `getNotifications()` (có độ trễ mock như service khác), `markAsRead(id)`, `markAllAsRead()`, `getUnreadCount()`. Dựng sự kiện bằng cách tái dùng `buildClassEvents` (case 04) và bổ sung các sự kiện chấm/nộp/vào lớp. Trạng thái đã đọc giữ trong bộ nhớ module theo `username` (mock reset khi tải lại trang là chấp nhận được). Id sự kiện ổn định (`<loại>:<id gốc>`) để đã-đọc không bị mất khi dựng lại.
8. Cập nhật số badge khi: tải Layout, đổi route, mở panel, và sau khi `markAsRead`. Không polling, không realtime.
9. Chuỗi vào `strings.js` dưới `notifications.*`.

## Steps

| Step | Việc | Kết quả để review |
|---|---|---|
| `FE-PL-10.01` | `notificationService` + id ổn định + trạng thái đã đọc | Gọi tay trả danh sách đúng thứ tự cho Teacher và Student. |
| `FE-PL-10.02` | Nút chuông + badge + panel + a11y | Mở/đóng đúng (click ngoài, Esc, đổi route). |
| `FE-PL-10.03` | Đánh dấu đã đọc + điều hướng + Mark all as read | Badge giảm đúng. |

## Không làm

Không email/push/realtime, không trang cài đặt thông báo, không lọc theo loại, không xóa thông báo, không nhắc hạn (reminder).

## Nghiệm thu (TC)

| TC | Kiểm | Mong đợi |
|---|---|---|
| TC-FE-PL-10-01 | Student đăng nhập | Chuông nằm ngay trái khối user, có badge > 0 |
| TC-FE-PL-10-02 | Mở panel | Sắp theo thời gian, **mới nhất trên cùng**; chưa đọc đậm + chấm |
| TC-FE-PL-10-03 | Bấm một thông báo | Chuyển đúng tab của lớp, thông báo thành đã đọc, badge −1, panel đóng |
| TC-FE-PL-10-04 | Mark all as read | Badge ẩn, mọi dòng chữ thường |
| TC-FE-PL-10-05 | Teacher publish quiz Draft; đăng nhập Student | Có "New quiz in …" trên cùng |
| TC-FE-PL-10-06 | Student nộp assignment; đăng nhập Teacher | Có "… submitted …" |
| TC-FE-PL-10-07 | Teacher chấm bài (Save all); đăng nhập Student | Có "Your assignment was graded …" |
| TC-FE-PL-10-08 | Student vào lớp bằng mã mới | Không thấy sự kiện trước `joinedAt` của lớp đó |
| TC-FE-PL-10-09 | Esc, bấm ra ngoài, đổi route | Panel đóng, focus về chuông |
| TC-FE-PL-10-10 | Tài khoản không có thông báo | "You're all caught up.", không badge |

## Bàn giao (agent điền khi xong hoặc khi dừng)

- **Trạng thái:** PASS — 2026-11-18, nhánh làm việc hiện tại
- **Đã làm gì:**
  - Tạo service `src/services/notificationService.js`: Suy ra danh sách thông báo (tối đa 30 mới nhất) từ các thực thể trong mock database cho cả Teacher và Student; theo dõi trạng thái đã đọc trong bộ nhớ module theo từng `username` với id ổn định (`<loại>:<id gốc>`); lọc sự kiện của Student chỉ từ sau thời điểm `joinedAt` của lớp.
  - Tạo component `src/components/NotificationBell.jsx`:
    - Nút chuông cạnh khối user profile ở topbar (cao 40px, canh giữa dọc, slot `ui-bell`).
    - Badge hiển thị số lượng chưa đọc (tối đa "9+"), nền `--color-accent`, chữ `--color-text-inverse`, ẩn khi unread = 0, có `aria-label` dạng "Notifications, 3 unread" (hoặc "Notifications").
    - Panel thả xuống 360px rộng, max 420px cao cuộn dọc, neo mép phải dưới chuông, `role="dialog"`, `aria-label="Notifications"`, hỗ trợ đóng khi click outside, phím Esc, đổi route và trả focus về nút chuông.
    - Tiêu đề "Notifications" + nút chữ "Mark all as read".
    - Danh sách thông báo sắp theo thời gian giảm dần (mới nhất trên cùng), mỗi dòng có mô tả + thời gian tương đối (title có ngày giờ đầy đủ); thông báo chưa đọc có chữ đậm và chấm tròn CSS (không dùng icon); bấm dòng chuyển tới đúng tab của lớp và đánh dấu đã đọc.
    - Trạng thái rỗng: "You're all caught up."
  - Tích hợp `NotificationBell` vào `src/components/Layout.jsx` trong `.app-topbar`.
  - Bổ sung chuỗi `STRINGS.notifications.*` vào `src/constants/strings.js`.
  - Cập nhật `INDEX.md`.
- **File đã sửa/tạo:**
  - `src/services/notificationService.js` — export `notificationService` với `getNotifications`, `markAsRead`, `markAllAsRead`, `getUnreadCount`.
  - `src/components/NotificationBell.jsx` — component chuông thông báo, badge và panel thả xuống.
  - `src/components/Layout.jsx` — tích hợp `NotificationBell` vào topbar cạnh user profile.
  - `src/styles/app.css` — thêm gap cho `.app-topbar`.
  - `src/constants/strings.js` — thêm chuỗi `STRINGS.notifications.*`.
- **Quyết định tự chọn:**
  - Đóng panel khi đổi route để tránh che khuất nội dung trang mới.
  - Chấm tròn unread được tạo bằng CSS thuần (border-radius 50%, background accent) tuân thủ triệt để BL-01.
- **Slot ảnh mới cần người làm:**
  - `ui-bell` (20×20, icon chuông thông báo) — đang dùng placeholder.
- **Còn nợ / bị chặn:** Không.
- **Agent kế tiếp cần biết:**
  - Bước tiếp theo là `FE-PL-11` (Trạng thái rỗng và tài khoản thử nghiệm).
- **Phép kiểm đã chạy và kết quả thật:**
  - `npm run build`: Exit code 0 (108 modules transformed, 0 lỗi).
  - Test `notificationService` trên dữ liệu thực: PASS (Student 10 notifs, Teacher 6 notifs; mark 1 giảm đúng 1; mark all giảm về 0; Teacher publish quiz mới lập tức đẩy thông báo mới lên đầu cho Student; tài liệu trước `joinedAt` bị loại trừ chính xác).
- **Cách chạy lại phép kiểm:**
  - `cd "learning-management-application\frontend"; npm run build`
  - Chạy script kiểm tra `notificationService`: `cd "learning-management-application\frontend"; node -e "<script>"`
