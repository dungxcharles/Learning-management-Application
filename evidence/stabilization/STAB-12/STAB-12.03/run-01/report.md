# Báo cáo Step STAB-12.03 — Browser nghiệm thu đa vai trò & đa viewport `768`/`1105`/`1920` (`GATE-STAB-12-03`)

## 1. Thông tin định danh & phạm vi
- **Mã step / GATE:** `STAB-12.03` / `GATE-STAB-12-03` (`3/6 GATE` của `STAB-12`, toàn đợt `56/59 GATE`, vẫn giữ `19/20 AC` cho đến bước `12.04`).
- **Thời điểm thực hiện:** `2026-12-27 13:09–13:34 +07:00` (ghi nhận 2 mốc dừng-hỏi môi trường đã xử lý sạch: `blocker-docker.txt` & `blocker-chrome.txt`).
- **Nhánh & commit:** `codex/stab09-complete`, `HEAD = c1f07e1` (`0` thay đổi mã nghiệp vụ; JAR `bd90599f...` & production bundle `index-0g75rlNC.js`/`index-Ct70UvH4.css` khớp byte với `12.01`/`12.02`).
- **Môi trường cô lập:** DB UTF-8 riêng `127.0.0.1:15443/learnclass_stab12_03_browser`, backend `18102` & preview `15198` (đã dừng sạch sau kiểm); toàn bộ dịch vụ người dùng & container `STAB-10..11` nguyên vẹn.

## 2. Hiện trạng trước kiểm
- `before-environment.png` (`before-environment.json`, `test-plan.json`, ghi rõ ảnh log/cấu hình, **KHÔNG phải UI ứng dụng**). Trước bước này chưa có lượt đo trình duyệt nghiệm thu đầy đủ cả 3 viewport `768`, `1105`, `1920` kết hợp đủ 3 vai trò Khách/Ngoài quyền, Teacher, Student trên bản tích hợp cuối `c1f07e1`.

## 3. Các bước thực hiện & kết quả đo 3 viewport (`768`, `1105`, `1920`)
1. **Lượt 1 (`1920x1080` — Khách, Ngoài quyền `s3_stab1203`, Teacher Alpha):** 6/6 route chưa đăng nhập chuyển `/login`; `s3_stab1203` gọi `/classes/1` bị chặn `/403` không logout & `0` mục Lớp A; Teacher Alpha đo `maxRight <= 1656 <= 1920`, `horizontalWheelX = 0` trên `/classes` (2 tên lớp 150 ký tự), `/classes/2/documents` (bảng 1 dòng mở 3-dot đủ 4 mục không cắt), `/classes/1/stream` (`Legacy Created Quiz` hiện `Created`, ẩn Draft), `/quizzes`, `/assignments`, `/notifications` (rỗng sạch), và màn chấm bài 112 ký tự (`after-teacher-grading-1920.png`) + khóa trước hạn `Pre-Deadline Lock Lab`.
2. **Lượt 2 (`1105x900` — Teacher Alpha & Student `s1_stab1203`):** Toàn bộ màn hình đạt `maxRight <= 1081.33 <= 1105`, `horizontalWheelX = 0`; kiểm bàn phím Sidebar 4 mục (`Tab`+`Enter`), `/profile` tiếng Anh; Student `s1_stab1203` thấy rõ `0/10` khác `Submitted (—)` & `9/10`, click chuột `Kept Doc 1203` (`Classes` active) & bàn phím `Published Quiz 1203` (`quiz_attempt=0`), `F5` giữ `7 unread` (`after-s1-notifications-1105.png`).
3. **Lượt 3 (`768x900` — Guard `404`/`403`, Re-login, Lỗi `500` + `Retry` bàn phím & Race `2500ms`):** Toàn bộ màn hình đạt `maxRight = 752.67 <= 768`, `horizontalWheelX = 0`; `s1_stab1203` click Doc đã xóa (`404` + `"This content is no longer available."`), `s2_stab1203` bị xóa lớp (`403` + `"You no longer have permission to view this content."`, không logout, `after-s2-guard-403-768.png`), `s1_stab1203` re-login dính proxy `500` không giả Empty + `Tab`/`Enter` `Retry` phục hồi `6 unread` (`after-s1-retry-recovered-768.png`), và race `2500ms` `s1_stab1203` reload -> `Sign out` tức thì lúc `802ms` (`net::ERR_ABORTED`) -> Teacher Alpha chờ `3242ms` vẫn `0` rò dữ liệu (`after-teacher-race-clean-768.png`).

## 4. Bảng kiểm chứng Browser nghiệm thu (`GATE-STAB-12-03`)
| Mã | Vai trò / Phạm vi | Viewport | Kết quả thực tế | Kết quả |
|---|---|---|---|---|
| `BA-01` | Khách chưa đăng nhập | `1920x1080` | 6/6 route chuyển sạch về /login, 0 lộ dữ liệu | **Đạt** |
| `BA-02` | Ngoài quyền (S3 Lớp B) | `1920x1080` | Chuyển /403 (Access Forbidden), giữ phiên S3; 0 mục Lớp A trên cả 3 trang | **Đạt** |
| `BA-03` | Teacher — Shell & Profile | `1920 / 1105` | 4 mục đúng thứ tự, Tab+Enter mở đủ 4 trang, AccountMenu 2 mục, /profile tiếng Anh | **Đạt** |
| `BA-04` | Teacher — Lớp tên dài & Doc 1 dòng | `1920 / 1105` | 150-char wrap gọn; 3-dot 1 dòng (Download/Preview/Edit/Delete) hiện trọn vẹn trong viewport | **Đạt** |
| `BA-05` | Teacher — Chấm bài & Khóa trước hạn | `1920x1080` | 0 chồng lấn (after-teacher-grading-1920.png); Pre-Deadline hiện 'Grading opens after the assignment deadline has passed.' | **Đạt** |
| `BA-06` | Teacher — Global, Stream & Empty Noti | `1920 / 1105 / 768` | Filter + F5 giữ nguyên; Legacy Created Quiz hiện Created; Teacher /notifications trống sạch (DB=0) | **Đạt** |
| `BA-07` | Student S1 — Global & Stream (0 khác null) | `1105 / 768` | Graded Zero Lab 0/10, Pre-Deadline Submitted (—), Legacy 9/10; F5 giữ nguyên; click mở đúng bài | **Đạt** |
| `BA-08` | Student S1 — Notifications chuột, phím, F5 & re-login | `1105 / 768` | Classes active, quiz_attempt=0, F5 giữ 7 unread; sau xóa Doc (404) & re-login giữ 6 unread (DB=3R/6U) | **Đạt** |
| `BA-09` | Target Guard 404 (S1) & 403 (S2) | `768x900` | S1: 'This content is no longer available.' (404); S2: 'You no longer have permission to view this content.' (403, giữ phiên, 4 unread); direct download/quiz 404/403 | **Đạt** |
| `BA-10` | Mạng lỗi 500 + Retry bàn phím & Race 2500ms | `768x900` | 500 hiện alert + Retry -> Enter phục hồi 6 unread; S1 abort lúc 802ms -> Teacher chờ 3242ms vẫn 0 rò rỉ | **Đạt** |
| `BA-11` | Responsive 3 kích thước & chất lượng UI | `768 / 1105 / 1920` | 100% màn hình maxRight <= innerWidth, horizontalWheelX = 0, 0 console/pageerror | **Đạt** |

## 5. Đối chiếu ảnh trước–sau & tài liệu đính kèm
- `before-environment.png`: Cấu hình trước kiểm (**ảnh log/cấu hình, KHÔNG phải UI ứng dụng**).
- `after-teacher-grading-1920.png`: UI thật `1920x1080` màn chấm bài tên file 112 ký tự (0 chồng lấn, 0 tràn ngang).
- `after-s1-notifications-1105.png`: UI thật `1105x900` `/notifications` của `s1_stab1203` sau chuột/bàn phím & `F5` (`7 unread`, đủ 3 dòng điểm `null->0->8->0`).
- `after-s2-guard-403-768.png`: UI thật `768x900` `/notifications` của `s2_stab1203` mất lớp (`403` không logout, `Content unavailable`, banner tiếng Anh).
- `after-s1-retry-recovered-768.png`: UI thật `768x900` phục hồi `6 unread` sau lỗi `500` & bàn phím `Retry` + re-login.
- `after-teacher-race-clean-768.png`: UI thật `768x900` Teacher Alpha trống sạch sau race `2500ms` (`net::ERR_ABORTED`, `0` rò rỉ).
- Dữ liệu gốc: `browser-acceptance-matrix.json`, `viewport-measurements.json`, `api-db-readback.json`, `source-manifest.json`, `document-validation.json`.

## 6. Kết luận nghiệm thu
- **Kết luận `GATE-STAB-12-03`:** **Đạt (11/11 hạng mục Browser nghiệm thu Đạt ở đủ 3 viewport `768`/`1105`/`1920` & 3 góc độ vai trò; 0 tràn ngang, 0 console/pageerror, `secretScan=PASS`)**.
- **Tiến độ sau `STAB-12.03`:** `STAB-12` đạt **3/6 GATE**, toàn đợt **56/59 GATE**, vẫn giữ **19/20 AC** để chốt `AC-NAV-01` & đối chiếu 20 AC tại bước `STAB-12.04`.
