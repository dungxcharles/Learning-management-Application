# LearnClass UI — Danh sách ảnh, icon, video cần chuẩn bị

Nguồn: [ui-spec.md](ui-spec.md) §4.3. Model **không tự vẽ icon**; mọi chỗ trong bảng là `AssetImage` / `MediaSlot` trỏ tới đường dẫn dưới `frontend/public/assets/`. File chưa có thì hiện khung nét đứt đúng kích thước. Khi thả file vào đúng đường dẫn, không cần sửa code.

Gợi ý định dạng: icon `.svg` (đơn sắc để nền tint đổi màu được), minh họa `.svg` hoặc `.png`, video `.mp4` (H.264, không tiếng, ≤ 15 giây, ≤ 3 MB) kèm poster `.jpg`.

## Thương hiệu

| Slot | Đường dẫn | Kích thước | Dùng ở |
|---|---|---|---|
| `brand-logo` | `brand/logo.svg` | cao 28px | Navbar, header app, footer |
| `brand-mark` | `brand/logo-mark.svg` | 32 × 32 | Trang auth, thu gọn |
| favicon | `public/favicon.svg`, `public/favicon.ico` | — | Tab trình duyệt |

## Welcome

Khối lời chứng thực (`FE-WEL-07`) sử dụng bộ **24 ảnh chân dung thật** (`avatars/testimonials/01.jpg`..`24.jpg`) với fallback chữ cái đầu bằng CSS nếu ảnh lỗi.

| Slot | Đường dẫn | Kích thước | Ghi chú |
|---|---|---|---|
| `hero-chip-classes` `-documents` `-quizzes` `-assignments` `-grading` `-progress` | `hero/chip-<tên>.svg` | 24 × 24 | 6 chip đa sắc ở Hero |
| `avatar-testimonial-01`..`24` | `avatars/testimonials/01.jpg`..`24.jpg` | 48 × 48 | 24 ảnh avatar cho `TestimonialsMarquee` (port từ `UI-prototype_01`) |
| `media-intro` | `usecases/art-weekly.svg` | 16:9 (`type: 'image'`) | Minh họa khung `IntroVideo` trên Welcome v2 (không phụ thuộc `.mp4` thiếu, `0` 404) |
| `media-classes` `-documents` `-quizzes` `-assignments` `-progress` | `usecases/art-*.svg` | 16:10 (`type: 'image'`) | Minh họa tiếng Anh cho `TutorialRows` (trỏ tới SVG hiện hữu, `0` 404) |
| `card-create-join` `-documents` `-quiz-build` `-quiz-take` `-assignments` `-progress` | `cards/<tên>.svg` | 24 × 24 (nền tint 40 × 40) | 6 icon SVG đa sắc nâng cấp cho `FeaturesPanel` (0 chữ tiếng Việt) |
| `usecase-tab-weekly` `-quick` `-homework` `-exam` `-checkins` | `usecases/tab-<tên>.svg` | 20 × 20 | Icon từng tab |
| `usecase-art-weekly` `-quick` `-homework` `-exam` `-checkins` | `usecases/art-<tên>.svg` | 16:10 | Minh họa tiếng Anh (giữ bản chuẩn tiếng Anh, không lấy bản tiếng Việt của prototype) |

## Xác thực (Auth)

| Slot | Đường dẫn | Kích thước | Dùng ở |
|---|---|---|---|
| `auth-hero` | `auth/hero-a.jpg` | 2560 × 1440 | Ảnh nền toàn khung của `AuthSplitLayout` trên `/login` & `/register` (0 chữ trong ảnh) |
| `auth-field-user` `auth-field-lock` | `auth/field-user.svg`, `auth/field-lock.svg` | 16 × 16 | Icon trong ô nhập Username/Display Name và Password |

## Icon dùng trong app

Kích thước 16 × 16 hoặc 20 × 20, đơn sắc.

| Slot | Đường dẫn | Dùng ở |
|---|---|---|
| `ui-chevron-down` | `ui/chevron-down.svg` | FAQ, dropdown |
| `ui-copy` | `ui/copy.svg` | Nút copy Join Code |
| `ui-download` `ui-upload` | `ui/download.svg`, `ui/upload.svg` | Tài liệu, bài nộp |
| `ui-edit` `ui-trash` | `ui/edit.svg`, `ui/trash.svg` | Sửa, xóa |
| `ui-warning` `ui-check` `ui-close` | `ui/warning.svg`, `ui/check.svg`, `ui/close.svg` | Lỗi trường, toast, đóng modal |
| `ui-clock` | `ui/clock.svg` | Đồng hồ đếm ngược, deadline |
| `ui-file-pdf` `ui-file-docx` `ui-file-txt` | `ui/file-pdf.svg`, `ui/file-docx.svg`, `ui/file-txt.svg` | Loại file |

## Trạng thái rỗng và trang lỗi

| Slot | Đường dẫn | Kích thước |
|---|---|---|
| `empty-classes` `-documents` `-quizzes` `-assignments` `-members` `-progress` | `empty/<tên>.svg` | 160 × 160 |
| `system-403` `system-404` | `system/403.svg`, `system/404.svg` | 240 × 180 |

## Điều hướng và giao diện bám mockup (`FE-VIS`)

Icon 20 × 20, đơn sắc, thêm vào `src/assets/manifest.js` ở step `FE-VIS-01.01`.

| Slot | Đường dẫn | Dùng ở |
|---|---|---|
| `nav-classes` `nav-documents` `nav-quizzes` `nav-assignments` `nav-members` `nav-progress` | `nav/<tên>.svg` | Mục sidebar |
| `nav-profile` `nav-logout` | `nav/profile.svg`, `nav/logout.svg` | Cuối sidebar |
| `ui-back` | `ui/back.svg` | Nút quay lại ở `PageHeader` |
| `ui-more` | `ui/more.svg` | Nút menu thao tác trên hàng |
| `ui-calendar` | `ui/calendar.svg` | Deadline, ô chọn ngày |
| `ui-attach` | `ui/attach.svg` | Ô chọn file nộp bài |
| `ui-check-circle` | `ui/check-circle.svg` | Thẻ kết quả Quiz |
