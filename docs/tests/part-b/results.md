# Kết quả nghiệm thu hiện hành — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục test](README.md) · [Kiến trúc Code Test](test-architecture.md) · [Quy tắc thực hiện](../../../plans/part-b/execution-rules.md) · [Evidence lịch sử](../../../evidence/part-b.md)

Đây là bảng theo dõi kết quả hiện hành của toàn bộ **27 GATE bắt buộc** (Wave 1–3) và **23 AC** (`AC-LP-02..04` + 20 AC Phần B). Chỉ cập nhật **Đạt** khi đủ toàn bộ tầng kiểm thử bắt buộc (code test BE/FE, SQL harness nếu có, trình duyệt thật) và có bằng chứng đúng source/build. Không đạt, Chưa chạy hoặc skipped đều chặn việc qua task.

## 1. Kết quả theo task (27 GATE bắt buộc)

| Wave | Task / File GATE | Số GATE bắt buộc | Đã đạt | Trạng thái | Actual / Bằng chứng hoặc điều kiện còn thiếu |
|---|---|---:|---:|---|---|
| Wave 1 | [LP-02..LP-04 — Tiến độ Assignment & Thống kê Server](gates/wave1-lp-02-04.md) | 5 | 5 | Đạt (đã chốt `4e8e83d`) | **`5/5 GATE` Đạt (Supervisor đã chốt Wave 1 tại `4e8e83d`):** Backend `mvn -B -o clean verify` **362/362 PASS** (`ProgressStatsCalculatorTest` 3/3, `AssignmentProgressIntegrationTest` 7/7, `QuizProgressIntegrationTest` 7/7, `ddl-auto=validate`, `HHH90003004=0`), Frontend `test:progress` **7/7**, `test:all` **108/108**, `npm run build` sạch (`index-CNRYdY-E.js`), trình duyệt thật đạt trọn `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` (`1280px`/`768px`, `F5`, `0` console/pageerror). Bằng chứng: [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/). |
| Wave 2 | [PB-01 — Sidebar 7 mục & B07/B09/B10](gates/pb-01-nav-and-globals.md) | 4 | 4 | Đạt (đã chốt `4993a97`) | **`4/4 GATE` Đạt (Supervisor đã chốt `PB-01` tại `4993a97`):** Frontend `npm run test:overview` **22/22 PASS** (đủ 3 file test mới `overviewDocumentsData`/`overviewHomeData`/`overviewResultsData`), `npm run test:all` **123/123 PASS**, `npm run build` sạch (`index-BUC_J_qP.js`), `0` tham chiếu `legacyOverviewService`/`legacyStreamService`/`mock/db.js` trong trang & bundle sản phẩm, `0` sửa `backend/**` (dùng JAR Wave 1 `4d9084a8...`). Trình duyệt thật `TC-PB-01..05` Đạt cho Khách, Student S1, Teacher A ở `1280×900` & `768×900` (`0` tràn ngang, `0` console/pageerror, lỗi `500` 1 lớp + `Retry` chỉ 1 GET, `AbortController` hủy race `286ms`, đối chiếu 1-1 `/results` Teacher khớp `ProgressTab`, đã ghi số request đa lớp). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-01 logs & ảnh](../../../evidence/test-logs/part-b-pb-01/). |
| Wave 2 | [PB-02 — Gói UI/UX Polish](gates/pb-02-ui-polish.md) | 4 | 4 | Đạt (đã chốt Wave 2) | **`4/4 GATE` Đạt (Supervisor đã chốt `PB-02` & khép Wave 2):** Frontend `npm run test:polish` **12/12 PASS** (`documentAutofill`/`assignmentSavePublish`/`quizPresets`), `npm run test:auth` **9/9 PASS**, `npm run test:all` **135/135 PASS**, `npm run build` sạch (`index-BzWrwnh6.js`), `ZERO_VN_AUTH_ASSETS`, `0` Sample Content, `0` sửa `backend/**`. Trình duyệt thật `TC-PB-06..10` + hồi quy `STAB-02`/`AS-09`/`QZ-11` Đạt ở `1280×900` & `768×900` (`0` tràn ngang, `0` console/pageerror) cùng DB readback `0` bản ghi Assignment trùng (`2027-01-15 16:30:00.000000 UTC`). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-02 logs & ảnh](../../../evidence/test-logs/part-b-pb-02/). |
| Wave 3 | [PB-03 — Migration V002 gọn (15 bảng)](gates/pb-03-v002-migration.md) | 3 | 3 | Đạt (đã chốt `e472277`) | **`3/3 GATE` Đạt (Supervisor đã chốt `PB-03` tại `e472277`):** `V002__part_b_hide_and_notifications.sql` + `schema.sql` 15 bảng (`V001` bất biến SHA-256 `e92ec0e9...`), `verify_v002_migration.py` **27/27 PASS** (`clean` vs `V001→V002` `shape()` khớp 100%, hash 14 bảng & `activated_at` microsecond nguyên vẹn, `0` backfill, replay & late DDL rollback sạch), `verify_v002_constraints.py` **37/37 PASS**, Hibernate `ddl-auto=validate` sạch trên cả 2 DB 15 bảng, và full backend `mvn -B -o clean verify` **362/362 PASS**. Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-03 logs & JSON](../../../evidence/test-logs/part-b-pb-03/). |
| Wave 3 | [PB-04 — G08 Hide lớp cá nhân & bố cục lớp](gates/pb-04-hide-classes.md) | 3 | 3 | Đạt (đã chốt `d56b368`) | **`3/3 GATE` Đạt (Supervisor đã chốt `PB-04` tại `d56b368`):** Backend `ClassVisibilityIntegrationTest` **5/5 PASS** + full `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập **367/367 PASS** (`ddl-auto=validate` 15 JPA repo, `HHH90003004=0`, giữ nguyên `CL-05` `200 OK` + cascade `user_hidden_class`); Frontend `npm run test:classes` **4/4 PASS**, `npm run test:all` **139/139 PASS**, `npm run build` sạch (`index-BmrtVUcz.js`); Trình duyệt thật `TC-PB-12` Đạt cho S1, S2, Teacher B (`403` live HTTP), Teacher A ở `1280×900` & `768×900` (bàn phím/chuột, `F5`/relogin, cách ly tài khoản, 150 ký tự + `Description` gọn 0 tràn ngang, xóa lớp rỗng đã ẩn `200` + DB readback `0` dòng ẩn, `0` console error trong HUD). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-04 logs & ảnh](../../../evidence/test-logs/part-b-pb-04/). |
| Wave 3 | [PB-05 — Notifications mở rộng (Teacher + Read all)](gates/pb-05-notifications-ext.md) | 4 | 4 | Đạt (chờ review) | **`4/4 GATE` Đạt (`GATE-PB-05-01..04`):** Targeted BE `PB-05.01` **7/7**, `PB-05.02` **45/45** (kèm 4 tệp test `STAB-10` cập nhật đúng `README.md §4` được Supervisor duyệt), `PB-05.03` **3/3**, full `mvn -B -o clean verify` trên DB UTF-8 15 bảng cô lập **374/374 PASS** (`ddl-auto=validate` 15 JPA repo, `HHH90003004=0`, `0` fail/error/skip); Frontend `npm run test:notifications` **18/18 PASS**, `npm run test:all` **142/142 PASS**, `npm run build` sạch (`index-BJe1mZlF.js`); Trình duyệt thật `TC-PB-13` & `TC-PB-14` Đạt 19/19 bước ở `1280×900` & `768×900` (`500` giả lập + `Retry`, `F5`/relogin, cách ly S2 & Teacher B `403`, deep-link Teacher `members`/`assignments?assignmentId=1`, masking `404` giữ `Read`, bàn phím `Enter`, DB readback bảo toàn `T0` microsecond + thông báo mới sau `read-all` vẫn unread, `0` JS console/pageerror). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/). |
| Wave 3 | [PB-06 — G07, G06, G11 (Preview/Batch), G02 (390px)](gates/pb-06-ext-mobile.md) | 4 | 0 | Chưa chạy | Chờ Supervisor chốt `PB-05`. |
| **Tổng** | **Wave 1–3 (`LP-02..04` + `PB-01..06`)** | **27** | **23** | **Đang thực hiện** | Wave 1 `5/5 GATE` đã chốt; Wave 2 `8/8 GATE` đã chốt; Wave 3 `PB-03` & `PB-04` `6/6 GATE` đã chốt, `PB-05` `4/4 GATE` chờ review; 4 GATE còn lại (`PB-06`) `Chưa chạy`. |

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
| `AC-PB-NOTI-01` | Wave 3 · `PB-05` | Đạt | `GATE-PB-05-01/02/04` & `TC-PB-13` Đạt (`TeacherNotificationIntegrationTest` 4/4, `com.learnclass.notification.*Test` 45/45, `mvn -B -o clean verify` 374/374, `test:notifications` 18/18, trình duyệt thật `1280×900`/`768×900` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/)). Chờ review Supervisor. |
| `AC-PB-NOTI-02` | Wave 3 · `PB-05` | Đạt | `GATE-PB-05-03/04` & `TC-PB-14` Đạt (`NotificationMarkAllReadIntegrationTest` 3/3, `mvn -B -o clean verify` 374/374, `test:notifications` 18/18, trình duyệt thật `500`+`Retry`/F5/relogin/cách ly S2 + DB readback bảo toàn `T0` microsecond & thông báo mới sau `read-all` vẫn unread — [evidence/part-b.md](../../../evidence/part-b.md), [PB-05 logs & ảnh](../../../evidence/test-logs/part-b-pb-05/)). Chờ review Supervisor. |
| `AC-PB-G07` | Wave 3 · `PB-06` | Chưa chạy | Chờ `GATE-PB-06-01` & `TC-PB-15`. |
| `AC-PB-G06` | Wave 3 · `PB-06` | Chưa chạy | Chờ `GATE-PB-06-02` & `TC-PB-16`. |
| `AC-PB-G11` | Wave 3 · `PB-06` | Chưa chạy | Chờ `GATE-PB-06-03` & `TC-PB-17`. |
| `AC-PB-G02` | Wave 3 · `PB-06` | Chưa chạy | Chờ `GATE-PB-06-04` & `TC-PB-18`. |

## 3. Mẫu ghi kết quả chi tiết trong `evidence/part-b.md`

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
