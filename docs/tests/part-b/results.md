# Kết quả nghiệm thu hiện hành — Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Mục lục test](README.md) · [Kiến trúc Code Test](test-architecture.md) · [Quy tắc thực hiện](../../../plans/part-b/execution-rules.md) · [Evidence lịch sử](../../../evidence/part-b.md)

Đây là bảng theo dõi kết quả hiện hành của toàn bộ **27 GATE bắt buộc** (Wave 1–3) và **23 AC** (`AC-LP-02..04` + 20 AC Phần B). Chỉ cập nhật **Đạt** khi đủ toàn bộ tầng kiểm thử bắt buộc (code test BE/FE, SQL harness nếu có, trình duyệt thật) và có bằng chứng đúng source/build. Không đạt, Chưa chạy hoặc skipped đều chặn việc qua task.

## 1. Kết quả theo task (27 GATE bắt buộc)

| Wave | Task / File GATE | Số GATE bắt buộc | Đã đạt | Trạng thái | Actual / Bằng chứng hoặc điều kiện còn thiếu |
|---|---|---:|---:|---|---|
| Wave 1 | [LP-02..LP-04 — Tiến độ Assignment & Thống kê Server](gates/wave1-lp-02-04.md) | 5 | 5 | Đạt (chờ review chốt Wave 1) | **`5/5 GATE` Đạt (`GATE-LP-02-01/02` đã chốt; `GATE-LP-03-01`, `GATE-LP-04-01/02` Đạt):** Backend `mvn -B -o clean verify` **362/362 PASS** (`ProgressStatsCalculatorTest` 3/3, `AssignmentProgressIntegrationTest` 7/7, `QuizProgressIntegrationTest` 7/7, `ddl-auto=validate`, `HHH90003004=0`), Frontend `test:progress` **7/7**, `test:all` **108/108**, `npm run build` sạch (`index-CNRYdY-E.js`), trình duyệt thật đạt trọn `TC-LP-02-01`, `TC-LP-03-01/02`, `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` (`1280px`/`768px`, `F5`, `0` console/pageerror). Bằng chứng: [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/). |
| Wave 2 | [PB-01 — Sidebar 7 mục & B07/B09/B10](gates/pb-01-nav-and-globals.md) | 4 | 0 | Chưa chạy | Chờ Supervisor duyệt chốt Wave 1 (`LP-02..04`). |
| Wave 2 | [PB-02 — Gói UI/UX Polish](gates/pb-02-ui-polish.md) | 4 | 0 | Chưa chạy | Chờ hoàn tất `PB-01`. |
| Wave 3 | [PB-03 — Migration V002 gọn (15 bảng)](gates/pb-03-v002-migration.md) | 3 | 0 | Chưa chạy | Chờ hoàn tất `PB-02`. |
| Wave 3 | [PB-04 — G08 Hide lớp cá nhân & bố cục lớp](gates/pb-04-hide-classes.md) | 3 | 0 | Chưa chạy | Chờ hoàn tất `PB-03`. |
| Wave 3 | [PB-05 — Notifications mở rộng (Teacher + Read all)](gates/pb-05-notifications-ext.md) | 4 | 0 | Chưa chạy | Chờ hoàn tất `PB-03`. |
| Wave 3 | [PB-06 — G07, G06, G11 (Preview/Batch), G02 (390px)](gates/pb-06-ext-mobile.md) | 4 | 0 | Chưa chạy | Chờ hoàn tất `PB-04` và `PB-05`. |
| **Tổng** | **Wave 1–3 (`LP-02..04` + `PB-01..06`)** | **27** | **5** | **Đang thực hiện** | Wave 1 đạt `5/5 GATE` (chờ review chốt); 22 GATE Wave 2–3 `Chưa chạy`. |

## 2. Nghiệm thu 23 AC ứng dụng (`LP-02..04` + Phần B)

| AC | Nhóm / Task | Trạng thái | Bằng chứng / Điều kiện |
|---|---|---|---|
| `AC-LP-02` | Wave 1 · `LP-02` | Đạt | Supervisor đã chốt Đạt (`GATE-LP-02-01` & `GATE-LP-02-02`, `TC-LP-02-01` — [evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-02 logs](../../../evidence/test-logs/sprint-3-lp-02/)). |
| `AC-LP-03` | Wave 1 · `LP-03` | Đạt | `GATE-LP-03-01` Đạt, `TC-LP-03-01/02` Đạt BE/FE/trình duyệt thật ([evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). Chờ review Supervisor. |
| `AC-LP-04` | Wave 1 · `LP-04` | Đạt | `GATE-LP-04-01` & `GATE-LP-04-02` Đạt, `TC-LP-04-01/02` & `TC-FE-PRG-01-01..03` Đạt BE/FE/trình duyệt thật ([evidence/sprint-3.md](../../../evidence/sprint-3.md), [LP-03/04 logs](../../../evidence/test-logs/sprint-3-lp-03-04/)). Chờ review Supervisor. |
| `AC-PB-NAV-01` | Wave 2 · `PB-01` | Chưa chạy | Chờ `GATE-PB-01-01` & `TC-PB-01`. |
| `AC-PB-NAV-02` | Wave 2 · `PB-01` | Chưa chạy | Chờ `GATE-PB-01-01` & `TC-PB-01`. |
| `AC-PB-B07` | Wave 2 · `PB-01` | Chưa chạy | Chờ `GATE-PB-01-02` & `TC-PB-02`. |
| `AC-PB-B09` | Wave 2 · `PB-01` | Chưa chạy | Chờ `GATE-PB-01-03` & `TC-PB-03`. |
| `AC-PB-B10` | Wave 2 · `PB-01` | Chưa chạy | Chờ `GATE-PB-01-04` & `TC-PB-04/05`. |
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
