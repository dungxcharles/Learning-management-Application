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

Khối lời chứng thực (`FE-WEL-07`, `FE-WEL-16`, `FE-D-35`) sử dụng 24 ảnh avatar thật (`avatar-testimonial-01..24`, cắt vuông phần trên 44×44, fallback vòng tròn chữ cái đầu 6 màu tint khi lỗi tải ảnh).

| Slot | Đường dẫn | Kích thước | Ghi chú |
|---|---|---|---|
| `hero-chip-classes` `-documents` `-quizzes` `-assignments` `-grading` `-progress` | `hero/chip-<tên>.svg` | 24 × 24 | 6 chip đa sắc ở Hero |
| `media-intro` | `media/intro/intro.mp4` + `media/intro/poster.jpg` | 16:9 (`type: 'video'`, 1920×1080, 60fps, ~5.64 MB) | Video giới thiệu thực tế 6 phân cảnh trên `IntroVideo` (player tối giản không controls mặc định) |
| `media-classes` `-documents` `-quizzes` `-assignments` `-progress` | `media/features/<tên>.mp4` + `media/features/<tên>.jpg` | 16:10 (`type: 'video'`, 1280×800, ~0.54–1.21 MB) | 5 video thao tác thực tế cho `TutorialRows` (player tối giản hover-scrub + click pause/play) |
| `avatar-testimonial-01` .. `avatar-testimonial-24` | `avatars/testimonials/01.jpg` .. `24.jpg` | 44 × 44 (`type: 'image'`) | 24 ảnh avatar cho khối Testimonials (01..12 giáo viên, 13..24 học sinh), có fallback vòng tròn initials |
| `card-create-join` `-documents` `-quiz-build` `-quiz-take` `-assignments` `-progress` | `cards/<tên>.svg` | 24 × 24 (nền tint 40 × 40) | 6 icon SVG đa sắc nâng cấp cho `FeaturesPanel` (0 chữ tiếng Việt) |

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

## Font (`public/assets/fonts/`, khai báo ở `src/styles/fonts.css`)

| Font | File | Nguồn và phiên bản | Giấy phép |
|---|---|---|---|
| Plus Jakarta Sans, trục `wght` 200–800 | `PlusJakartaSans-Variable.woff2` | Kho chính thức [tokotype/PlusJakartaSans](https://github.com/tokotype/PlusJakartaSans), `fonts/webfonts/PlusJakartaSans[wght].woff2` tại commit `18d1cd2f7ea10481919d2f05c1f7064b7307fc26`, font v2.071; glyph và bảng ký tự trùng bản phát hành 2.7.1. SHA-256 `49c62cf1fb70f225ea113361f0134a48858c3a7d0175173aa3e38a0c6c8539d2` | SIL OFL 1.1, `PlusJakartaSans-OFL.txt` |
| JetBrains Mono 500, 600, 700 | `JetBrainsMono-Medium.woff2`, `-SemiBold.woff2`, `-Bold.woff2` | Gói phát hành chính thức [JetBrains/JetBrainsMono v2.304](https://github.com/JetBrains/JetBrainsMono/releases/tag/v2.304), thư mục `fonts/webfonts/` | SIL OFL 1.1, `JetBrainsMono-OFL.txt` |

Cả hai font có đủ chữ tiếng Việt. File được chép nguyên, không cắt bớt ký tự.
