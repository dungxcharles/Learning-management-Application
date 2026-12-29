# Kết quả nghiệm thu hiện hành — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục test](README.md) · [Kiến trúc Code Test](test-architecture.md) · [Quy tắc thực hiện](../../../plans/part-b/execution-rules.md) · [Evidence lịch sử](../../../evidence/part-b.md)

Đây là bảng theo dõi kết quả hiện hành của toàn bộ **27 GATE bắt buộc** (Wave 1–3) và **23 AC** (`AC-LP-02..04` + 20 AC Phần B). Chỉ cập nhật **Đạt** khi đủ toàn bộ tầng kiểm thử bắt buộc (code test BE/FE, SQL harness nếu có, trình duyệt thật) và có bằng chứng đúng source/build. Không đạt, Chưa chạy hoặc skipped đều chặn việc qua task.

> **Trạng thái chốt cuối (cập nhật 29/12/2026, sau kiểm toán `SUP-01..23`):** Wave 1–3 đã được người phụ trách chốt và merge vào `main` (`PB-06` tại `b83ae9a`, merge `283431f`). Kết quả: **26/27 GATE Đạt + `GATE-PB-06-04` Đạt có ngoại lệ**; **22/23 AC Đạt + `AC-PB-G02` Đạt có ngoại lệ**. Các cụm “Chờ review” còn trong bảng dưới là trạng thái tại lúc chạy, đã được thay bằng dòng này.
>
> **Đạt có ngoại lệ** nghĩa là phần lớn yêu cầu đã đạt, nhưng còn lỗi đã biết được người phụ trách chấp nhận tạm hoãn. Trạng thái này không tương đương với Đạt trọn vẹn. Xem [mục 3](#3-ngoại-lệ-ac-pb-g02-và-thay-đổi-fe-pl-08).

## 1. Kết quả theo task (27 GATE bắt buộc)

| Wave | Task / File GATE | Số GATE bắt buộc | Đã đạt | Trạng thái | Actual / Bằng chứng hoặc điều kiện còn thiếu |
|---|---|---:|---:|---|---|
| Wave 1 | [LP-02..LP-04 — Tiến độ Assignment & Thống kê Server](gates/wave1-lp-02-04.md) | 5 | 5 | Đạt (đã chốt `4e8e83d`) | **`5/5 GATE` Đạt (Supervisor đã chốt Wave 1 tại `4e8e83d`):** Backend `mvn -B -o clean verify` **362/362 PASS** (`ProgressStatsCalculatorTest` 3/3, `AssignmentProgressIntegrationTest` 7/7, `QuizProgressIntegrationTest` 7/7, `ddl-auto=validate`, `HHH90003004=0`), Frontend `test:progress` **7/7**, `test:all` **108/108**, `npm run build` sạch (`index-CNRYdY-E.js`), trình duyệt thật đạt trọn `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` (`1280px`/`768px`, `F5`, `0` console/pageerror). Bằng chứng: [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/). |
| Wave 2 | [PB-01 — Sidebar 7 mục & B07/B09/B10](gates/pb-01-nav-and-globals.md) | 4 | 4 | Đạt (đã chốt `4993a97`) | **`4/4 GATE` Đạt (Supervisor đã chốt `PB-01` tại `4993a97`):** Frontend `npm run test:overview` **22/22 PASS** (đủ 3 file test mới `overviewDocumentsData`/`overviewHomeData`/`overviewResultsData`), `npm run test:all` **123/123 PASS**, `npm run build` sạch (`index-BUC_J_qP.js`), `0` tham chiếu `legacyOverviewService`/`legacyStreamService`/`mock/db.js` trong trang & bundle sản phẩm, `0` sửa `backend/**` (dùng JAR Wave 1 `4d9084a8...`). Trình duyệt thật `TC-PB-01..05` Đạt cho Khách, Student S1, Teacher A ở `1280×900` & `768×900` (`0` tràn ngang, `0` console/pageerror, lỗi `500` 1 lớp + `Retry` chỉ 1 GET, `AbortController` hủy race `286ms`, đối chiếu 1-1 `/results` Teacher khớp `ProgressTab`, đã ghi số request đa lớp). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-01 logs & ảnh](../../../evidence/test-logs/part-b-pb-01/). |
| Wave 2 | [PB-02 — Gói UI/UX Polish](gates/pb-02-ui-polish.md) | 4 | 4 | Đạt (đã chốt Wave 2) | **`4/4 GATE` Đạt (Supervisor đã chốt `PB-02` & khép Wave 2):** Frontend `npm run test:polish` **12/12 PASS** (`documentAutofill`/`assignmentSavePublish`/`quizPresets`), `npm run test:auth` **9/9 PASS**, `npm run test:all` **135/135 PASS**, `npm run build` sạch (`index-BzWrwnh6.js`), `ZERO_VN_AUTH_ASSETS`, `0` Sample Content, `0` sửa `backend/**`. Trình duyệt thật `TC-PB-06..10` + hồi quy `STAB-02`/`AS-09`/`QZ-11` Đạt ở `1280×900` & `768×900` (`0` tràn ngang, `0` console/pageerror) cùng DB readback `0` bản ghi Assignment trùng (`2027-01-15 16:30:00.000000 UTC`). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-02 logs & ảnh](../../../evidence/test-logs/part-b-pb-02/). |
| Wave 3 | [PB-03 — Migration V002 gọn (15 bảng)](gates/pb-03-v002-migration.md) | 3 | 3 | Đạt (đã chốt `e472277`) | **`3/3 GATE` Đạt (Supervisor đã chốt `PB-03` tại `e472277`):** `V002__part_b_hide_and_notifications.sql` + `schema.sql` 15 bảng (`V001` bất biến SHA-256 `e92ec0e9...`), `verify_v002_migration.py` **27/27 PASS** (`clean` vs `V001→V002` `shape()` khớp 100%, hash 14 bảng & `activated_at` microsecond nguyên vẹn, `0` backfill, replay & late DDL rollback sạch), `verify_v002_constraints.py` **37/37 PASS**, Hibernate `ddl-auto=validate` sạch trên cả 2 DB 15 bảng, và full backend `mvn -B -o clean verify` **362/362 PASS**. Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-03 logs & JSON](../../../evidence/test-logs/part-b-pb-03/). |
| Wave 3 | [PB-04 — G08 Hide lớp cá nhân & bố cục lớp](gates/pb-04-hide-classes.md) | 3 | 3 | Đạt (đã chốt `d56b368`) | **`3/3 GATE` Đạt (Supervisor đã chốt `PB-04` tại `d56b368`):** Backend `ClassVisibilityIntegrationTest` **5/5 PASS** + full `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập **367/367 PASS** (`ddl-auto=validate` 15 JPA repo, `HHH90003004=0`, giữ nguyên `CL-05` `200 OK` + cascade `user_hidden_class`); Frontend `npm run test:classes` **4/4 PASS**, `npm run test:all` **139/139 PASS**, `npm run build` sạch (`index-BmrtVUcz.js`); Trình duyệt thật `TC-PB-12` Đạt cho S1, S2, Teacher B (`403` live HTTP), Teacher A ở `1280×900` & `768×900` (bàn phím/chuột, `F5`/relogin, cách ly tài khoản, 150 ký tự + `Description` gọn 0 tràn ngang, xóa lớp rỗng đã ẩn `200` + DB readback `0` dòng ẩn, `0` console error trong HUD). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-04 logs & ảnh](../../../evidence/test-logs/part-b-pb-04/). |
| Wave 3 | [PB-05 — Notifications mở rộng (Teacher + Read all)](gates/pb-05-notifications-ext.md) | 4 | 4 | Đạt (đã chốt `c33c75b`) | **`4/4 GATE` Đạt (Supervisor đã chốt `PB-05` tại `c33c75b`):** Targeted BE `PB-05.01` **7/7**, `PB-05.02` **45/45** (kèm 4 tệp test `STAB-10` cập nhật đúng `README.md §4` được Supervisor duyệt), `PB-05.03` **3/3**, full `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập **374/374 PASS** (`ddl-auto=validate` 15 JPA repo, `HHH90003004=0`, `0` fail/error/skip); Frontend `npm run test:notifications` **18/18 PASS**, `npm run test:all` **142/142 PASS**, `npm run build` sạch (`index-BJe1mZlF.js`); Trình duyệt thật `TC-PB-13` & `TC-PB-14` Đạt 19/19 bước ở `1280×900` & `768×900` (`500` giả lập + `Retry`, `F5`/relogin, cách ly S2 & Teacher B `403`, deep-link Teacher `members`/`assignments?assignmentId=1`, masking `404` giữ `Read`, bàn phím `Enter`, DB readback bảo toàn `T0` microsecond + thông báo mới sau `read-all` vẫn unread, `0` JS console/pageerror). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/). |
| Wave 3 | [PB-06 — G07, G06, G11 (Preview/Batch), G02 (390px)](gates/pb-06-ext-mobile.md) | 4 | 4 (1 có ngoại lệ) | Đạt có ngoại lệ (đã chốt `b83ae9a`) | **`GATE-PB-06-01..03` Đạt; `GATE-PB-06-04` Đạt có ngoại lệ ([mục 3](#3-ngoại-lệ-ac-pb-g02-và-thay-đổi-fe-pl-08)).** Kết quả đo tại lúc chạy (`GATE-PB-06-01..04`, thuần FE — `0` sửa `backend/**`): Frontend `npm run test:overview` **26/26** (gồm `globalStatusFilter.test.js` 4/4), `npm run test:auth` **10/10**, `npm run test:documents` **15/15** (gồm `documentPreviewAndBatch.test.js` 6/6), `npm run test:all` **153/153 PASS**, `npm run build` sạch (`index-YOgVs-3t.js`, `ZERO_HEX_PASS`); Hồi quy BE `mvn -B -o clean verify` **374/374 PASS** (`AuthLogoutIntegrationTest` 4/4, `ddl-auto=validate`, `HHH90003004=0`); Đo tự động 12 nhóm màn hình (`17` route) × 4 viewport (`390`/`768`/`1105`/`1920`) đạt **68/68 PASS** (`0` tràn ngang, `0` console/pageerror); Trình duyệt thật tương tác `TC-PB-15..18` Đạt **17/17 bước** (lọc trạng thái theo `serverTime` + `F5`, Switch account thu hồi `JWT1` trả `401`, `/profile` tiếng Anh `AU-05/06`, Preview `.txt` chống XSS / `.pdf` Blob URL / `.docx` metadata / `403` không logout / `404`, batch upload 2 hợp lệ + 1 `.png` lỗi riêng + DB readback, drawer `390×844` + `Escape`). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-06 logs, bảng 68 ô & ảnh](../../../evidence/test-logs/part-b-pb-06/). |
| **Tổng** | **Wave 1–3 (`LP-02..04` + `PB-01..06`)** | **27** | **27 (1 có ngoại lệ)** | **Đã chốt Wave 1–3, 1 ngoại lệ** | Wave 1 `5/5`, Wave 2 `8/8`, Wave 3 `PB-03..05` `10/10` Đạt; `PB-06` 3 GATE Đạt + `GATE-PB-06-04` Đạt có ngoại lệ. `QA-01`, `QA-02`, `REL-01` được nghiệm thu sau đó, kết quả ở [báo cáo tổng kết](../../handover/final-report.md). |

## 2. Nghiệm thu 23 AC ứng dụng (`LP-02..04` + Phần B)

| AC | Nhóm / Task | Trạng thái | Bằng chứng / Điều kiện |
|---|---|---|---|
| `AC-LP-02` | Wave 1 · `LP-02` | Đạt | Supervisor đã chốt Đạt (`GATE-LP-02-01` & `GATE-LP-02-02`, `TC-LP-02-01` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/)). |
| `AC-LP-03` | Wave 1 · `LP-03` | Đạt | Supervisor đã chốt Đạt (`4e8e83d`, `GATE-LP-03-01`, `TC-LP-03-01/02` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). |
| `AC-LP-04` | Wave 1 · `LP-04` | Đạt | Supervisor đã chốt Đạt (`4e8e83d`, `GATE-LP-04-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). |
| `AC-PB-NAV-01` | Wave 2 · `PB-01` | Đạt | Supervisor đã chốt Đạt (`4993a97`, `GATE-PB-01-01` & `TC-PB-01` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). |
| `AC-PB-NAV-02` | Wave 2 · `PB-01` | Đạt | Supervisor đã chốt Đạt (`4993a97`, `GATE-PB-01-01` & `TC-PB-01` — [evidence/part-b.md](../../../evidence/part-b.md)). |
| `AC-PB-B07` | Wave 2 · `PB-01` | Đạt | Supervisor đã chốt Đạt (`4993a97`, `GATE-PB-01-02` & `TC-PB-02` — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). |
| `AC-PB-B09` | Wave 2 · `PB-01` | Đạt | Supervisor đã chốt Đạt (`4993a97`, `GATE-PB-01-03` & `TC-PB-03` — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). |
| `AC-PB-B10` | Wave 2 · `PB-01` | Đạt | Supervisor đã chốt Đạt (`4993a97`, `GATE-PB-01-04` & `TC-PB-04/05` — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). |
| `AC-PB-POL-01` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-01` & `TC-PB-06` — [evidence/part-b.md](../../../evidence/part-b.md)). |
| `AC-PB-POL-02` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-01` & `TC-PB-06` — [evidence/part-b.md](../../../evidence/part-b.md)). |
| `AC-PB-POL-03` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-02` & `TC-PB-07` — [PB-02 logs](../../../evidence/test-logs/part-b-pb-02/)). |
| `AC-PB-POL-04` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-02` & `TC-PB-07` — [PB-02 logs](../../../evidence/test-logs/part-b-pb-02/)). |
| `AC-PB-POL-05` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-03` & `TC-PB-08` — [PB-02 logs](../../../evidence/test-logs/part-b-pb-02/)). |
| `AC-PB-POL-06` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-04` & `TC-PB-09` — [PB-02 logs](../../../evidence/test-logs/part-b-pb-02/)). |
| `AC-PB-POL-07` | Wave 2 · `PB-02` | Đạt | Supervisor đã chốt Đạt (`GATE-PB-02-04` & `TC-PB-10` — [PB-02 logs](../../../evidence/test-logs/part-b-pb-02/)). |
| `AC-PB-DB-01` | Wave 3 · `PB-03` | Đạt | Supervisor đã chốt Đạt (`e472277`, `GATE-PB-03-01..03` & `TC-PB-11` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-03 logs](../../../evidence/test-logs/part-b-pb-03/)). |
| `AC-PB-G08` | Wave 3 · `PB-04` | Đạt | Supervisor đã chốt Đạt (`d56b368`, `GATE-PB-04-01..03` & `TC-PB-12` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-04 logs & ảnh](../../../evidence/test-logs/part-b-pb-04/)). |
| `AC-PB-NOTI-01` | Wave 3 · `PB-05` | Đạt | Supervisor đã chốt Đạt (`c33c75b`, `GATE-PB-05-01/02/04` & `TC-PB-13` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/)). |
| `AC-PB-NOTI-02` | Wave 3 · `PB-05` | Đạt | Supervisor đã chốt Đạt (`c33c75b`, `GATE-PB-05-03/04` & `TC-PB-14` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/)). |
| `AC-PB-G07` | Wave 3 · `PB-06` | Đạt | `GATE-PB-06-01` & `TC-PB-15` Đạt (`globalStatusFilter.test.js` 4/4, `test:overview` 26/26, trình duyệt thật Student & Teacher kết hợp lọc lớp + `F5` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-06 logs](../../../evidence/test-logs/part-b-pb-06/)). Chờ review Supervisor. |
| `AC-PB-G06` | Wave 3 · `PB-06` | Đạt | `GATE-PB-06-02` & `TC-PB-16` Đạt (`test:auth` 10/10, `AuthLogoutIntegrationTest` 4/4, trình duyệt thật Switch account + probe `JWT1` trả `401` + `/profile` tiếng Anh `AU-05/06` — [live-switch-account-probe.json](../../../evidence/test-logs/part-b-pb-06/live-switch-account-probe.json)). Chờ review Supervisor. |
| `AC-PB-G11` | Wave 3 · `PB-06` | Đạt | `GATE-PB-06-03` & `TC-PB-17` Đạt (`documentPreviewAndBatch.test.js` 6/6, `test:documents` 15/15, trình duyệt thật Preview `.txt` chống XSS / `.pdf` Blob URL / `.docx` metadata / `403` không logout / `404` + batch upload 3 file kèm DB readback — [live-db-readback.json](../../../evidence/test-logs/part-b-pb-06/live-db-readback.json)). Chờ review Supervisor. |
| `AC-PB-G02` | Wave 3 · `PB-06` | **Đạt có ngoại lệ** | **Còn lỗi `UI-03`, `UI-06`, `UI-10` ở Mobile/Tablet, tạm hoãn theo `RMK-D-04`** ([mục 3](#3-ngoại-lệ-ac-pb-g02-và-thay-đổi-fe-pl-08), [Remark.md mục C](../../remark-desktop/Remark.md)). Phần đã đạt: Sidebar drawer `390×844` đóng/mở và `Escape`, không cuộn ngang ở cấp trang. Số đo gốc của `GATE-PB-06-04` & `TC-PB-18` (đo tự động **68/68** ô 12 nhóm màn hình × 4 viewport `390`/`768`/`1105`/`1920` `0` tràn ngang + trình duyệt thật Sidebar drawer `390×844` + `Escape` + ảnh host-verified — [viewport-12x4-measurements.json](../../../evidence/test-logs/part-b-pb-06/viewport-12x4-measurements.json), [browser-pb06-mobile-390.png](../../../evidence/test-logs/part-b-pb-06/browser-pb06-mobile-390.png)); phép đo này không phát hiện được nội dung bị cắt. |

## 3. Ngoại lệ `AC-PB-G02` và thay đổi `FE-PL-08`

### `AC-PB-G02` — Đạt có ngoại lệ (`SUP-05`)

- **Vì sao kết quả 68/68 ô không đủ để kết luận Đạt:** phép đo dùng `scrollWidth - innerWidth` ở gốc trang. Vùng nội dung ứng dụng (`.app-content-wrapper` trong `frontend/src/styles/app.css`) và trang Welcome (`.welcome-page` trong `frontend/src/index.css`, dưới `768px`) đặt `overflow-x: clip`. Phần tràn bị cắt trước khi làm tăng `scrollWidth`, nên hiệu số luôn bằng `0` kể cả khi nội dung bị mất. Số đo vẫn đúng với điều nó đo (trang không cuộn ngang), nhưng không chứng minh được vế “không cắt chữ” của AC.
- **Lỗi còn lại, quan sát trên trình duyệt thật** ở [Remark.md](../../remark-desktop/Remark.md), mục C.2:

| Mã | Màn hình | Lỗi | Ảnh |
|---|---|---|---|
| `UI-03` | Mobile `390×844`, card Assignment | Tràn, cắt badge `Published` và `Attachment` | [ảnh](../../remark-desktop/image/UI-03-mobile-assignment-card-clip.png) |
| `UI-06` | Tablet `768×1024`, thanh nav và tab lớp; Mobile, tab lớp | Cắt `Results`, thiếu logo, tab cắt còn `Pro`; tab đang mở nằm ngoài khung nhìn | [ảnh](../../remark-desktop/image/UI-06-tablet-nav-and-tabs-overflow.png) |
| `UI-10` | Mobile `390×844`, bảng `/results` | Ngắt giữa từ tên lớp, khuất cột điểm | [ảnh](../../remark-desktop/image/UI-10-mobile-results-wordbreak-and-hidden-scores.png) |

- **Quyết định:** cả ba lỗi (cùng phần Mobile của `UI-01`, `UI-04`, `UI-14`) được tạm hoãn theo `RMK-D-04` trong [Spec RMK v1.0](../../remark-desktop/spec.md). Chưa có bản sửa.
- **Khi mở lại:** đo khung từng phần tử (`getBoundingClientRect` so với khung chứa, `scrollWidth` so với `clientWidth` của chính phần tử) và xem ảnh, không dùng riêng `scrollWidth` của trang.

### `FE-PL-08` — “Save all” đã được thay thế

`FE-PL-08` của prototype (một nút **Save all** cho cả bảng, không có nút từng dòng) không còn là hành vi của sản phẩm. CR `1c5194f` ([báo cáo](../../../evidence/cr-grading-direct/report.md)) chuyển sang chấm trực tiếp, mỗi dòng một nút **Save Grade** trong `AssignmentSubmissionsView.jsx`. Điểm và nhận xét đang gõ được giữ riêng theo từng dòng nên không mất khi bảng tải lại; `SUP-19` bổ sung hộp thoại hỏi trước khi rời màn hình lúc còn phần chưa lưu ([evidence](../../../evidence/supervisor-audit-remediation.md)). Kết quả PASS cũ của `TC-FE-PL-08-01..10` chỉ có giá trị cho bản prototype.

## 4. Bổ sung sau khi chốt `PART-B`: tham gia lại lớp

| Mã | Kiểm | Kết quả |
|---|---|---|
| `AC-CL-03` (bổ sung) | `POST /classes/join` trả `alreadyJoined`: `false` khi vừa tạo membership, `true` khi đã là thành viên. Kịch bản: [`TC-CL-03-03..05`](../sprint-1/cl-03.md) | **Đạt** — `25f555f` + `SUP-09`, [evidence](../../../evidence/supervisor-audit-remediation.md) |
| `AC-PB-G08` (hồi quy) | Vào lớp mới sau khi rời hoặc bị xóa thì lớp hiện ở **Active classes**; nhập lại mã của lớp đang là thành viên thì giữ nguyên trạng thái Hidden | **Đạt** — `FUNC-01` (`f812fd9`), `SUP-09` |

## 5. Mẫu ghi kết quả chi tiết trong `evidence/part-b.md`

```text
Thời điểm / người thực hiện:
Task / step và GATE / TC / biến thể:
Branch / commit + diff / build:
Môi trường, DB thử và fixture:
Code test tự động đã thêm/chạy (lệnh + kết quả đạt/tổng):
Thao tác trình duyệt thật (vai trò, viewport, console/pageerror):
Expected / Actual:
Trạng thái: Đạt / Không đạt / Chưa chạy
Log / ảnh đối chiếu:
Tài nguyên thử đã dọn & tài nguyên người dùng bảo toàn:
```
