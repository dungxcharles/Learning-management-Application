# Báo cáo Step STAB-12.04 — Đối chiếu 20 AC Phần A, kiểm soát phạm vi Phần B & hợp đồng (`GATE-STAB-12-04`)

## 1. Thông tin định danh & phạm vi
- **Mã step / GATE:** `STAB-12.04` / `GATE-STAB-12-04` (`4/6 GATE` của `STAB-12`, toàn đợt `57/59 GATE`, chính thức chốt **20/20 AC Phần A Đạt**, đồng thời chưa chốt hoàn tất task `STAB-12` vì còn `STAB-12.05` & `STAB-12.06`).
- **Thời điểm thực hiện:** `2026-12-27 13:35–13:37 +07:00`.
- **Nhánh & commit:** `codex/stab09-complete`, `HEAD = c1f07e1` (`0` thay đổi mã nghiệp vụ; chưa commit/push/merge).

## 2. Hiện trạng trước kiểm toán
- Sau `STAB-12.03`, toàn đợt đạt `56/59 GATE` và `19/20 AC` (`AC-NAV-01` chờ đối chiếu truy vết cuối toàn luồng). Ảnh hiện trạng: `before-scope-snapshot.png` (**ảnh audit/cấu hình, KHÔNG phải UI ứng dụng**).

## 3. Kết quả kiểm toán 3 trục (`ac-20-traceability.json`, `part-b-scope-audit.json`, `contract-scope-audit.json`)
1. **Truy vết 20/20 AC Phần A & `NFR-STAB-01..04`:** Đối chiếu từng AC với đúng mã `TC-STAB-*` trong `STAB-12.01` (43/43 TC Đạt), suite/build `STAB-12.02` (`348/348` BE + `103/103` FE + build khớp byte) và chứng cứ trình duyệt thật 3 viewport `768`/`1105`/`1920` của `STAB-12.03` (11/11 Đạt). Chính thức chốt **`AC-NAV-01` = Đạt** (trọn luồng shell + Global + Stream + Notifications ở cả 3 viewport) → **20/20 AC Phần A Đạt**.
2. **Kiểm soát phạm vi Phần B (`B07`, `B09`, `B10`) & ngoài phạm vi:** Rà trực tiếp `Layout.jsx`, `routes.jsx`, `results.md`, `evidence/stabilization.md`: `B07` (`/documents`), `B09` (`/home`), `B10` (`/results`) có `0` mục sidebar, chỉ redirect qua auth guard về `/classes`, tuyệt đối không tính là PASS sửa lỗi; `NotificationBell.jsx` đã xóa; không tuyên bố hoàn tất `LP`, QA tải, `REL` hay backlog `G`.
3. **Rà hợp đồng API / ERD / UI index & vệ sinh tài liệu:** `schema.sql` đủ 14 bảng khớp `docs/erd.md`, `NotificationController.java` đủ 3 endpoint khớp `docs/api.md §STAB-06.02`, `docs/ui-index.md` khớp `NotificationsPage.jsx` & `notificationService.js`, `0` sai lệch hợp đồng. Đã chỉnh gọn 2 chi tiết văn bản từ review trước (`STAB-11` trong `results.md` thành `Đạt (đã review duyệt & commit tại c1f07e1)` và dòng container `learnclass-stab12-pg` trong `STAB-12/README.md` giữ mở cho `STAB-12.05 & review`).

## 4. Bảng truy vết 20/20 AC Phần A trên bản cuối `c1f07e1`
| Mã AC | Mã TC-STAB | Bằng chứng trên bản tích hợp cuối (`STAB-12.01..03`) | Kết quả |
|---|---|---|---|
| `AC-STAB-01` | `TC-STAB-AUTH-01, TC-STAB-AUTH-02, TC-STAB-AUTH-03, TC-STAB-AUTH-04` | STAB-12.01/run-01/after-auth-nav02-classes-1280.png, STAB-12.02 (test:auth=9/9), STAB-12.03 BA-01/BA-02 | **Đạt** |
| `AC-STAB-02` | `TC-STAB-AUTH-05` | STAB-12.01/run-01/api-db-readback.json, STAB-12.01/run-01/browser-verification.json | **Đạt** |
| `AC-STAB-03` | `TC-STAB-UI-01` | STAB-12.01/run-01/browser-verification.json, STAB-12.03/run-01/browser-acceptance-matrix.json (BA-03/04) | **Đạt** |
| `AC-STAB-04` | `TC-STAB-UI-02` | STAB-12.01/run-01/api-db-readback.json, STAB-12.02 (test:documents=9/9) | **Đạt** |
| `AC-STAB-05` | `TC-STAB-UI-04, TC-STAB-UI-05` | STAB-12.01/run-01/phase3-guards.json, STAB-12.03/run-01/viewport-measurements.json (1-row 3-dot at 1920 & 1105) | **Đạt** |
| `AC-STAB-06` | `TC-STAB-UI-06` | STAB-12.01/run-01/after-auth-nav02-classes-1280.png, after-tablet-768-classes.png, STAB-12.03 BA-04 (1920/1105/768) | **Đạt** |
| `AC-STAB-08` | `TC-STAB-GLOBAL-01, TC-STAB-GLOBAL-02, TC-STAB-GLOBAL-03, TC-STAB-GLOBAL-04, TC-STAB-GLOBAL-05` | STAB-12.01/run-01/tc-matrix-43.json, STAB-12.02 (test:overview=7/7, test:quiz=45/45), STAB-12.03 BA-06/07 | **Đạt** |
| `AC-AS-GLOBAL-01` | `TC-STAB-GLOBAL-01, TC-STAB-GLOBAL-02, TC-STAB-GLOBAL-03, TC-STAB-GLOBAL-04, TC-STAB-GLOBAL-05` | STAB-12.01/run-01/tc-matrix-43.json, STAB-12.02 (test:overview=7/7), STAB-12.03 BA-06/07 (0/10 vs Submitted) | **Đạt** |
| `AC-STAB-11` | `TC-STAB-STREAM-01, TC-STAB-STREAM-02, TC-STAB-STREAM-03, TC-STAB-STREAM-04` | STAB-12.01/run-01/tc-matrix-43.json, STAB-12.02 (test:stream=12/12), STAB-12.03 BA-06/07 (1920/1105/768) | **Đạt** |
| `AC-STAB-12` | `TC-STAB-UI-03` | STAB-12.01/run-01/api-db-readback.json, STAB-12.01/run-01/browser-verification.json | **Đạt** |
| `AC-STAB-13` | `TC-STAB-UI-07, TC-STAB-UI-08, TC-STAB-UI-09` | STAB-12.01/run-01/after-grading-long-filename-1280.png, STAB-12.03/run-01/after-teacher-grading-1920.png (BA-05) | **Đạt** |
| `AC-NAV-01` | `TC-STAB-NAV-01` | STAB-12.01/run-01/tc-matrix-43.json, STAB-12.02 (103/103 FE), STAB-12.03 BA-03/06/07/08/11 (768/1105/1920) — CHỐT ĐẠT TOÀN LUỒNG | **Đạt** |
| `AC-NAV-02` | `TC-STAB-NAV-02` | STAB-12.01/run-01/after-auth-nav02-classes-1280.png, STAB-12.03 BA-01 | **Đạt** |
| `AC-NAV-03` | `TC-STAB-NAV-03` | STAB-12.01/run-01/phase3-guards.json, STAB-12.03 BA-03 | **Đạt** |
| `AC-NOTI-01` | `TC-STAB-NOTI-01, TC-STAB-NOTI-02, TC-STAB-NOTI-03, TC-STAB-NOTI-04, TC-STAB-NOTI-08` | STAB-12.01/run-01/after-s1-noti-flow-1280.png, STAB-12.02 (348/348 BE + 15/15 test:notifications), STAB-12.03 BA-08 | **Đạt** |
| `AC-NOTI-02` | `TC-STAB-NOTI-06, TC-STAB-NOTI-07, TC-STAB-DATA-02` | STAB-12.01/run-01/migration-validation.json, restart-persistence.json, STAB-12.02 (348/348 BE) | **Đạt** |
| `AC-NOTI-03` | `TC-STAB-NOTI-09, TC-STAB-NOTI-13` | STAB-12.01/run-01/after-noti13-recovered-1280.png, STAB-12.03/run-01/after-s1-notifications-1105.png, after-s1-retry-recovered-768.png | **Đạt** |
| `AC-NOTI-04` | `TC-STAB-NOTI-10` | STAB-12.01/run-01/phase3-guards.json, STAB-12.03/run-01/after-s2-guard-403-768.png (BA-09) | **Đạt** |
| `AC-NOTI-05` | `TC-STAB-NOTI-05, TC-STAB-NOTI-08, TC-STAB-NOTI-12, TC-STAB-NAV-04` | STAB-12.01/run-01/api-db-readback.json, STAB-12.02 (348/348 BE), STAB-12.03/run-01/after-teacher-race-clean-768.png (BA-10) | **Đạt** |
| `AC-NOTI-06` | `TC-STAB-NOTI-11, TC-STAB-NOTI-13` | STAB-12.01/run-01/after-teacher-empty-noti11-1280.png, STAB-12.03/run-01/after-teacher-race-clean-768.png (BA-06/10) | **Đạt** |

## 5. Ảnh đối chiếu trước–sau & tệp gốc
- `before-scope-snapshot.png` & `after-ac-scope-audit.png` (**ảnh tổng hợp audit, KHÔNG phải UI ứng dụng**).
- Tệp dữ liệu gốc: `ac-20-traceability.json`, `part-b-scope-audit.json`, `contract-scope-audit.json`, `before-environment.json`, `test-plan.json`, `document-validation.json`.

## 6. Kết luận nghiệm thu & điểm dừng chờ review
- **Kết luận `GATE-STAB-12-04`:** **Đạt** (**20/20 AC Phần A Đạt**, `4/4 NFR` Đạt, Phần B `B07/B09/B10` kiểm soát sạch, `0` lệch hợp đồng, `secretScan=PASS`).
- **Tiến độ hiện hành:** `STAB-12` đạt **4/6 GATE** (`GATE-STAB-12-01..04`), toàn đợt **57/59 GATE**, **20/20 AC Đạt**. **Chưa chốt hoàn tất task `STAB-12` hay chốt toàn đợt** vì còn 2 gate bắt buộc cuối (`STAB-12.05` dọn môi trường thử & `STAB-12.06` bàn giao review).
- **Next action:** **DỪNG CHỜ REVIEW** của người phụ trách cho `STAB-12.03` và `STAB-12.04` trước khi nhận chỉ thị sang `STAB-12.05` & `STAB-12.06`.
