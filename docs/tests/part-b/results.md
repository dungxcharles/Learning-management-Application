# Kết quả nghiệm thu hiện hành — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục test](README.md) · [Kiến trúc Code Test](test-architecture.md) · [Quy tắc thực hiện](../../../plans/part-b/execution-rules.md) · [Evidence lịch sử](../../../evidence/part-b.md)

Đây là bảng theo dõi kết quả hiện hành của toàn bộ **27 GATE bắt buộc** (Wave 1–3) và **23 AC** (`AC-LP-02..04` + 20 AC Phần B). Chỉ cập nhật **Đạt** khi đủ toàn bộ tầng kiểm thử bắt buộc (code test BE/FE, SQL harness nếu có, trình duyệt thật) và có bằng chứng đúng source/build. Không đạt, Chưa chạy hoặc skipped đều chặn việc qua task.

## 1. Kết quả theo task (27 GATE bắt buộc)

| Wave | Task / File GATE | Số GATE bắt buộc | Đã đạt | Trạng thái | Actual / Bằng chứng hoặc điều kiện còn thiếu |
|---|---|---:|---:|---|---|
| Wave 1 | [LP-02..LP-04 — Tiến độ Assignment & Thống kê Server](gates/wave1-lp-02-04.md) | 5 | 5 | Đạt (đã chốt `4e8e83d`) | **`5/5 GATE` Đạt (Supervisor đã chốt Wave 1 tại `4e8e83d`):** Backend `mvn -B -o clean verify` **362/362 PASS** (`ProgressStatsCalculatorTest` 3/3, `AssignmentProgressIntegrationTest` 7/7, `QuizProgressIntegrationTest` 7/7, `ddl-auto=validate`, `HHH90003004=0`), Frontend `test:progress` **7/7**, `test:all` **108/108**, `npm run build` sạch (`index-CNRYdY-E.js`), trình duyệt thật đạt trọn `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` (`1280px`/`768px`, `F5`, `0` console/pageerror). Bằng chứng: [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/). |
| Wave 2 | [PB-01 — Sidebar 7 mục & B07/B09/B10](gates/pb-01-nav-and-globals.md) | 4 | 4 | Đạt (chờ review chốt PB-01) | **`4/4 GATE` Đạt (`GATE-PB-01-01..04`):** Frontend `npm run test:overview` **22/22 PASS** (đủ 3 file test mới `overviewDocumentsData`/`overviewHomeData`/`overviewResultsData`), `npm run test:all` **123/123 PASS**, `npm run build` sạch (`index-BUC_J_qP.js`), `0` tham chiếu `legacyOverviewService`/`legacyStreamService`/`mock/db.js` trong trang & bundle sản phẩm, `0` sửa `backend/**` (dùng JAR Wave 1 `4d9084a8...`). Trình duyệt thật `TC-PB-01..05` Đạt cho Khách, Student S1, Teacher A ở `1280×900` & `768×900` (`0` tràn ngang, `0` console/pageerror, lỗi `500` 1 lớp + `Retry` chỉ 1 GET, `AbortController` hủy race `286ms`, đối chiếu 1-1 `/results` Teacher khớp `ProgressTab`, đã ghi số request đa lớp). Bằng chứng: [evidence/part-b.md](../../../evidence/part-b.md), [PB-01 logs & ảnh](../../../evidence/test-logs/part-b-pb-01/). |
| Wave 2 | [PB-02 — Gói UI/UX Polish](gates/pb-02-ui-polish.md) | 4 | 0 | Chưa chạy | Chờ Supervisor chốt `PB-01`. |
| Wave 3 | [PB-03 — Migration V002 gọn (15 bảng)](gates/pb-03-v002-migration.md) | 3 | 0 | Chưa chạy | Chờ hoàn tất `PB-02`. |
| Wave 3 | [PB-04 — G08 Hide lớp cá nhân & bố cục lớp](gates/pb-04-hide-classes.md) | 3 | 0 | Chưa chạy | Chờ hoàn tất `PB-03`. |
| Wave 3 | [PB-05 — Notifications mở rộng (Teacher + Read all)](gates/pb-05-notifications-ext.md) | 4 | 0 | Chưa chạy | Chờ hoàn tất `PB-03`. |
| Wave 3 | [PB-06 — G07, G06, G11 (Preview/Batch), G02 (390px)](gates/pb-06-ext-mobile.md) | 4 | 0 | Chưa chạy | Chờ hoàn tất `PB-04` và `PB-05`. |
| **Tổng** | **Wave 1–3 (`LP-02..04` + `PB-01..06`)** | **27** | **9** | **Đang thực hiện** | Wave 1 `5/5 GATE` đã chốt; Wave 2 `PB-01` `4/4 GATE` Đạt (chờ review); 18 GATE `PB-02..06` `Chưa chạy`. |

## 2. Nghiệm thu 23 AC ứng dụng (`LP-02..04` + Phần B)

| AC | Nhóm / Task | Trạng thái | Bằng chứng / Điều kiện |
|---|---|---|---|
| `AC-LP-02` | Wave 1 · `LP-02` | Đạt | Supervisor đã chốt Đạt (`GATE-LP-02-01` & `GATE-LP-02-02`, `TC-LP-02-01` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/)). |
| `AC-LP-03` | Wave 1 · `LP-03` | Đạt | Supervisor đã chốt Đạt (`4e8e83d`, `GATE-LP-03-01`, `TC-LP-03-01/02` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). |
| `AC-LP-04` | Wave 1 · `LP-04` | Đạt | Supervisor đã chốt Đạt (`4e8e83d`, `GATE-LP-04-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). |
| `AC-PB-NAV-01` | Wave 2 · `PB-01` | Đạt | `GATE-PB-01-01` & `TC-PB-01` Đạt trình duyệt thật (Sidebar 7 mục đúng thứ tự, `aria-current="page"`, chuột & `Tab`/`Enter`, mặc định `/classes` — [evidence/part-b.md](../../../evidence/part-b.md), [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). Chờ review Supervisor. |
| `AC-PB-NAV-02` | Wave 2 · `PB-01` | Đạt | `GATE-PB-01-01` & `TC-PB-01` Đạt (Khách `/home`/`/documents`/`/results` → `/login`; sau login mở đúng dữ liệu thật, `0` import mock — [evidence/part-b.md](../../../evidence/part-b.md)). Chờ review Supervisor. |
| `AC-PB-B07` | Wave 2 · `PB-01` | Đạt | `GATE-PB-01-02` & `TC-PB-02` Đạt (`overviewDocumentsData.test.js` 6/6, trình duyệt thật tải JWT `200` `101 B`, lọc lớp, lỗi 1 lớp + `Retry` chỉ 1 GET, `AbortController` `286ms`, 0 lộ lớp ngoài quyền — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). Chờ review Supervisor. |
| `AC-PB-B09` | Wave 2 · `PB-01` | Đạt | `GATE-PB-01-03` & `TC-PB-03` Đạt (`overviewHomeData.test.js` 4/4 gồm 3 `TZ`, trình duyệt thật Recent activity `Created`/`Published`/`Posted` + 0 Draft + Upcoming deadlines theo `serverTime` loại bài S1 đã nộp + `F5` + điều hướng đúng đích — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). Chờ review Supervisor. |
| `AC-PB-B10` | Wave 2 · `PB-01` | Đạt | `GATE-PB-01-04` & `TC-PB-04/05` Đạt (`overviewResultsData.test.js` 5/5 gồm 3 `TZ` & kiểm 0 import mock; trình duyệt thật S1 `0.00`/`Awaiting grade`/`8.50`/`10.00` `GMT+7`; Teacher khớp 1-1 `ProgressTab` `LP-01..04`, `0` tính lại ở client — [PB-01 logs](../../../evidence/test-logs/part-b-pb-01/)). Chờ review Supervisor. |
| `AC-PB-POL-01` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-01` & `TC-PB-06`. |
| `AC-PB-POL-02` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-01` & `TC-PB-06`. |
| `AC-PB-POL-03` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-02` & `TC-PB-07`. |
| `AC-PB-POL-04` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-02` & `TC-PB-07`. |
| `AC-PB-POL-05` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-03` & `TC-PB-08`. |
| `AC-PB-POL-06` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-04` & `TC-PB-09`. |
| `AC-PB-POL-07` | Wave 2 · `PB-02` | Chưa chạy | Chờ `GATE-PB-02-04` & `TC-PB-10`. |
| `AC-PB-DB-01` | Wave 3 · `PB-03` | Chưa chạy | Chờ `GATE-PB-03-01..03` & `TC-PB-11`. |
| `AC-PB-G08` | Wave 3 · `PB-04` | Chưa chạy | Chờ `GATE-PB-04-01..03` & `TC-PB-12`. |
| `AC-PB-NOTI-01` | Wave 3 · `PB-05` | Chưa chạy | Chờ `GATE-PB-05-01/02/04` & `TC-PB-13`. |
| `AC-PB-NOTI-02` | Wave 3 · `PB-05` | Chưa chạy | Chờ `GATE-PB-05-03/04` & `TC-PB-14`. |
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
