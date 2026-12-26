# Báo cáo step `STAB-11.04` — Hồi quy tích hợp trọn bộ Notifications (`NOTI-01..13` + `NAV-01` + `NAV-04`) (`run-01`)

> **Thông tin phiên:** Thực hiện ngày `2026-12-23` (`16:48:30+07:00` → `16:59:27+07:00`) · Nhánh `codex/stab09-complete`, nền HEAD `c8d9a89` + mã `STAB-11.03` (**0 sửa mã nghiệp vụ trong `STAB-11.04`**; chưa commit/push/merge) · Backend JAR `bd90599f3d34cc21...` (`git diff a060f32 -- backend/` rỗng) · Frontend production bundle cuối `index-0g75rlNC.js` (`45d54bc5...`) / `index-Ct70UvH4.css` (`1ae190e3...`, khớp byte 100% với `STAB-11.03`) · Môi trường thử độc lập: Docker PostgreSQL 16 `learnclass-stab11-pg` (`127.0.0.1:15442`, DB UTF-8 sạch riêng `learnclass_stab11_04` khởi tạo `activated_at = NULL`, giữ nguyên `learnclass_stab11..11_03`), backend `127.0.0.1:18101` & frontend preview `127.0.0.1:15197` (đã dừng sạch sau kiểm).
> **Bản Word cùng thư mục:** [report.docx](report.docx) · [Xác thực Word & ảnh](document-validation.json) · [Ma trận 15 TC](tc-matrix-13.json) · [Mục lục STAB-11](../../README.md)

---

## 1. Step, mục tiêu, yêu cầu và phạm vi

- **Step & GATE bắt buộc:** `STAB-11.04` — chốt gate cuối **`GATE-STAB-11-06`** (*Trọn bộ Notifications tích hợp*) hoàn tất **6/6 GATE** của task `STAB-11` theo [plan STAB-11](../../../../../plans/stabilization/06-notifications/stab-11-notifications-giao-dien.md) và [checklist test STAB-11](../../../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md).
- **Đối chứng yêu cầu:** đủ 15 TC (`TC-STAB-NOTI-01..13`, `TC-STAB-NAV-01`, `TC-STAB-NAV-04`), [Spec STAB v1.1 §3, §6, §7.1](../../../../../docs/stabilization/spec.md), [Ma trận AC → TC](../../../../../docs/tests/stabilization/README.md).
- **Mục tiêu:** chạy lại toàn bộ bộ test frontend + `npm run build` cuối cùng; kiểm trình duyệt thật trên bản production build cuối cùng trên DB `learnclass_stab11_04` (khởi đầu `activated_at = NULL`) bao phủ cả phần UI chưa kiểm trên build cuối (`NOTI-06` cutoff/regrade `5→9`, `NOTI-07` `Snew` Draft trước join / Publish sau join, đa viewport `768px` / `1105px` / `1280px`) và hồi quy trọn luồng `NOTI-01..04, 08..13, NAV-01, NAV-04`; xác minh tính hợp lệ tái sử dụng bằng chứng backend-only `STAB-10` (`git diff a060f32 -- backend/` rỗng, JAR SHA-256 `bd90599f...` khớp tuyệt đối); cập nhật `docs/ui-index.md` và lập ma trận nghiệm thu 15 TC → chốt **`AC-NOTI-01..06` Đạt** (tổng **19/20 AC**; **`AC-NAV-01`** giữ ở mức *"Đạt shell, global và Notifications; chờ hồi quy cuối STAB-12"*).

---

## 2. Hiện trạng ban đầu trước khi chạy hồi quy cuối

Ghi nhận tại [before-environment.json](before-environment.json), [before-regression-audit.json](before-regression-audit.json) và [test-plan.json](test-plan.json):

- `STAB-11.01..03` đã đạt `5/6 GATE` (`GATE-STAB-11-01..05`).
- `git diff a060f32 -- backend/` hoàn toàn rỗng và JAR `bd90599f3d34cc21...` bất biến so với `STAB-10.05` → đủ điều kiện đối chứng tái sử dụng phần backend-only (`NOTI-05`, `NOTI-06` restart JVM+DB & trigger `23514`, `NOTI-07` biên microsecond `==` vs `+1µs`, `NOTI-12` full API matrix, `348/348` `mvn -B -o clean verify`).
- `NotificationBell.jsx` đã bị xóa ở `STAB-11.03`; bản build production cuối `index-0g75rlNC.js` / `index-Ct70UvH4.css` khớp byte 100% giữa `STAB-11.03` và `STAB-11.04`.

---

## 3. Các bước đã thực hiện

1. **Chạy lại trọn bộ kiểm tự động & build cuối ([frontend-tests-build.txt](frontend-tests-build.txt), [frontend-tests-summary.json](frontend-tests-summary.json)):** **103/103** test frontend Đạt (`0 fail`, `0 skip`) + `npm run build` sạch khớp 100% SHA-256 bundle cuối.
2. **Dựng DB sạch `learnclass_stab11_04` (`activated_at = NULL`) và chạy hồi quy 3 pha trên production build cuối (`127.0.0.1:15197 → 18101`):**
   - **Phase 1 (`NOTI-06` Pre-cutoff → kích hoạt → 0 backfill):** tạo dữ liệu trước cutoff (`Pre-Cutoff Syllabus`, `Pre-Cutoff Quiz`, `Legacy Lab` chấm `5/10`) khi `activated_at = NULL` → xác nhận DB `0` event / `0` notification; bật `activated_at` 1 lần → Turn 1 trình duyệt `S1` thấy `All caught up` / `No notifications yet.` (`0` backfill).
   - **Phase 2 (`NOTI-06` regrade `5→9` + `NOTI-07` `Snew` + `NOTI-01..04, 08`):** sửa điểm `Legacy Lab` `5 → 9`; upload `Pre-Join Handout` và tạo Draft `Final Quiz` & `Final Lab` trước khi `Snew` join; cho `Snew` join (`0` backfill); Publish `Final Quiz` & `Final Lab`; upload & sửa metadata `Week 2 Notes` (`0` thêm); tạo & chấm `Grading Lab` `null → 0 → 8 → 0` + kiểm `0.00`/feedback-only/`11` (`400`, `0` thêm) → Turn 2 (`Snew`, `1280px`) & Turn 3 (`S1`, `1105px`).
   - **Phase 3 (`NOTI-09, 10, 11, 12, 13` + `NAV-01, NAV-04` + `768px`):** API kiểm cross-account `403`, xóa `Pre-Join Handout` (`404` download), xóa `S2` khỏi Lớp A (`403` download/quiz), JWT `S3` đã logout (`401`); Turn 4 (`S1` mở Doc chuột + Quiz bàn phím `quiz_attempt=0` + `404` giữ `Read` sau `F5` + `768px`); Turn 5 (`S1` Error `500` + bàn phím `Retry`, `S2` `403` mất lớp không logout, `Teacher Four` empty `0` DB rows + sidebar 4 mục chuột/bàn phím + `AccountMenu` 2 mục).
3. **Cập nhật `docs/ui-index.md`:** bổ sung mục `## STAB-11 — Trang Notifications & tích hợp` ghi rõ `NotificationsPage.jsx`, `notificationService.js`, `notificationData.js`, `notifications.css` và việc đã gỡ bỏ `NotificationBell.jsx` ở `STAB-11.03`.

---

## 4. Kết quả kiểm chứng trên bản production build cuối

- **Tự động & build:** **103/103** test frontend Đạt + `npm run build` sạch; **0** lỗi console, **0** pageerror, **0** tiếng Việt rò lên UI xuyên suốt 5 lượt trình duyệt ở đủ 3 viewport **`768×950`** (`rightEdge = 720.00px`), **`1105×900`** (`rightEdge = 1041.33px`) và **`1280×900`** ([browser-verification.json](browser-verification.json), [api-db-readback.json](api-db-readback.json), `secretScan=PASS`).

![Turn 1 — NOTI-06 0 backfill ngay sau bật cutoff](after-s1-noti06-zero-backfill.png)
*Hình 1 [Turn 1 — NOTI-06, 1280×900] — `S1` ngay sau kích hoạt cutoff: `All caught up` / `No notifications yet.` (0 backfill cho Doc/Quiz/Asg/Grade `5/10` tạo trước cutoff).*

![Turn 2 — NOTI-07 Student New nhận Quiz/Asg Publish sau join, 0 backfill](after-snew-noti07-1280.png)
*Hình 2 [Turn 2 — NOTI-07, 1280×900] — `Student New`: nhận đủ `Final Quiz`, `Final Lab` (tạo Draft trước join, Publish sau join), `Week 2 Notes`, `Grading Lab` (`4 unread`); `0` backfill `Pre-Join Handout` / `Legacy Lab`.*

![Turn 3 — Hồi quy S1 đủ 9 sự kiện tại viewport 1105px](after-s1-regression-1105.png)
*Hình 3 [Turn 3 — NOTI-01..04/06/08, 1105×900] — `S1` đủ `9 unread` (3 dòng điểm tách biệt `8/10 → 0/10`, `0/10 → 8/10`, `0/10`, `Week 2 Notes`, `Final Lab`, `Final Quiz`, `Pre-Join Handout`, `Legacy Lab` `5/10 → 9/10`); `rightEdge = 1041.33px <= 1105px`.*

![Turn 4 — Sau mở Doc/Quiz/404 và F5 tại Tablet 768px](after-s1-tablet-768.png)
*Hình 4 [Turn 4 — NOTI-09/10, Tablet 768×950] — Sau click Doc chuột, mở Quiz bằng `Tab`+`Enter` (`quiz_attempt=0`), click mục `404` giữ `Read` và `F5`: bền vững `6 unread`, `rightEdge = 720.00px <= 768px`.*

![Turn 5 — Teacher Four empty và sidebar/header NAV-01](after-teacher-empty-nav01-1280.png)
*Hình 5 [Turn 5 — NOTI-11 & NAV-01, 1280×900] — Sau kiểm `S1` Error `500` + bàn phím `Retry` và `S2` `403` mất lớp: `Teacher Four` rỗng sạch (`0` hàng DB), sidebar 4 mục chuột & bàn phím, `AccountMenu` 2 mục, `0` chuông mock.*

---

## 5. Ma trận nghiệm thu trọn bộ 15 TC (`GATE-STAB-11-06`)

Chi tiết JSON tại [tc-matrix-13.json](tc-matrix-13.json):

| TC | AC liên quan | Kết quả | Bằng chứng đối chứng khớp source/build |
|---|---|---|---|
| `TC-STAB-NOTI-01` | `AC-NOTI-01` | **Đạt** | `STAB-11.04` Phase 2/Turn 3 (upload + edit Doc = 1 dòng) + `STAB-11.01` + `STAB-10.02/05` |
| `TC-STAB-NOTI-02` | `AC-NOTI-01` | **Đạt** | `STAB-11.04` Phase 2/Turn 2–3 (Draft & Publish lỗi `400` = 0; Publish hợp lệ hiện Quiz/Asg) + `STAB-11.01` |
| `TC-STAB-NOTI-03` | `AC-NOTI-01` | **Đạt** | `STAB-11.04` Phase 2/Turn 3 (`Grading Lab` `null→0→8→0` hiện 3 dòng riêng) + `STAB-11.01` |
| `TC-STAB-NOTI-04` | `AC-NOTI-01` | **Đạt** | `STAB-11.04` Phase 2 (`0.00`, feedback-only, score `11` `400` = `0` thêm) + `STAB-11.01` |
| `TC-STAB-NOTI-05` | `AC-NOTI-05` | **Đạt** | Backend-only (rollback/replay/concurrent dedup/lock order): `STAB-10.03` & `STAB-10.05` (`348/348`, `backend/**` bất biến từ `a060f32`, JAR `bd90599f...` khớp tuyệt đối) |
| `TC-STAB-NOTI-06` | `AC-NOTI-02` | **Đạt** | `STAB-11.04` Phase 1–2/Turn 1 & 3 (0 backfill trên UI `All caught up`, regrade bài cũ `5→9`) + `STAB-10.04` (restart JVM+PG & trigger `23514`) |
| `TC-STAB-NOTI-07` | `AC-NOTI-02` | **Đạt** | `STAB-11.04` Phase 2/Turn 2 (`Snew` 0 backfill trước join, nhận Quiz/Asg Publish sau join) + `STAB-10.04` (biên microsecond `==` vs `+1µs`) |
| `TC-STAB-NOTI-08` | `AC-NOTI-01`, `AC-NOTI-05` | **Đạt** | `STAB-11.04` Phase 2/Turn 3 & 5 (`S1=9`, `S2=5` 0 điểm, `S3=0`, `Teacher=0`) + `STAB-11.01` |
| `TC-STAB-NOTI-09` | `AC-NOTI-03` | **Đạt** | `STAB-11.04` Turn 4 (chuột/bàn phím mark-read, `F5`, DB `S1=3R/6U`) + `STAB-11.02` (`Sign out`/re-login, race `3000ms` `api_aborted`) |
| `TC-STAB-NOTI-10` | `AC-NOTI-04` | **Đạt** | `STAB-11.04` Phase 3/Turn 4–5 (Doc/Quiz đích, `quiz_attempt=0`, `404` xóa Doc & `403` mất lớp không logout/giữ `Read`/banner tiếng Anh/direct `404`/`403`) + `STAB-11.02` |
| `TC-STAB-NOTI-11` | `AC-NOTI-06` | **Đạt** | `STAB-11.04` Turn 5 (`Teacher Four` empty `No notifications yet.`, `0` DB rows, `0` chuông mock) + `STAB-11.03` + `STAB-10.04` |
| `TC-STAB-NOTI-12` | `AC-NOTI-05` | **Đạt** | `STAB-11.04` Phase 3 (cross-account `S2→S1` `403`) + `STAB-10.01/04/05` full API/cursor/authz matrix |
| `TC-STAB-NOTI-13` | `AC-NOTI-03`, `AC-NOTI-06` | **Đạt** | `STAB-11.04` Turn 5 (`500` không giả Empty + bàn phím `Retry`) + `STAB-11.03` (`Loading` `6000ms`, `PATCH 500` + `Retry`, race `S1→Teacher`) |
| `TC-STAB-NAV-01` | `AC-NAV-01` (Notifications) | **Đạt** | `STAB-11.04` Turn 5 & `STAB-11.03` Turn 1 (4 mục sidebar chuột & bàn phím, active rõ, `AccountMenu` 2 mục, `0` chuông mock; toàn `AC-NAV-01` chốt ở `STAB-12`) |
| `TC-STAB-NAV-04` | `AC-NOTI-05`, `AC-NAV-03` | **Đạt** | `STAB-11.04` Phase 3 (JWT đã logout trả `401`) + `STAB-11.02/11.03` slow-switch `api_aborted` 0 rò rỉ |

---

## 6. Kết luận và bước tiếp theo

- **Kết quả step `STAB-11.04` (`GATE-STAB-11-06`):** **ĐẠT** trọn bộ **15/15 TC** (`TC-STAB-NOTI-01..13` + `TC-STAB-NAV-01` + `TC-STAB-NAV-04`), **103/103** unit test frontend, production build cuối bất biến, đa viewport `768px`/`1105px`/`1280px` không tràn ngang, `0` console/pageerror, `secretScan=PASS`.
- **Tiến độ chốt task `STAB-11`:** **6/6 GATE Đạt** (dừng chờ review chốt task); toàn đợt **53/59 GATE**; nghiệm thu **19/20 AC Đạt** — chốt **`AC-NOTI-01..06` Đạt**, và cập nhật **`AC-NAV-01`** thành *"Đạt shell, global và Notifications; chờ hồi quy cuối STAB-12"*.
- **Tài nguyên:** backend `18101` và preview `15197` đã dừng sạch; giữ mở `learnclass-stab11-pg` (`127.0.0.1:15442`) hỗ trợ review; toàn bộ dịch vụ/DB người dùng (`5433` PID `7208`, `5432`, `8080`, `5173`, `backend/target`), container `STAB-10.01..05` và `backend/**` giữ nguyên hoàn toàn. Chưa commit/push/merge, chưa sang `STAB-12`.
- **Việc tiếp theo (`Next action`):** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-11.03` và `STAB-11.04` để chốt hoàn tất task `STAB-11`.
