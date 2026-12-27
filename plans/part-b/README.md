# Plan triển khai Đợt Phần B & Tiền quyết (`PART-B v1.0`)

[Spec Phần B](../../docs/part-b/spec.md) · [Test & GATE theo task](../../docs/tests/part-b/README.md) · [Kiến trúc Code Test](../../docs/tests/part-b/test-architecture.md) · [Quy tắc thực hiện](execution-rules.md) · [Kết quả hiện hành](../../docs/tests/part-b/results.md) · [CURRENT](../../CURRENT.md)

Chỉ triển khai **Phần I** của [Spec Phần B](../../docs/part-b/spec.md) (`PB-D-01`..`PB-D-04`). **Phần II** (`G10` loại bỏ; `G09`, `G12` nhiều file, Archive toàn lớp, DOCX preview, Realtime/Email/Push để sau) tuyệt đối không triển khai trong đợt này.

## 1. Cách đọc và thực hiện

1. Đọc [CURRENT.md](../../CURRENT.md), mở đúng Wave và file task bên dưới, đối chiếu [Spec Phần B](../../docs/part-b/spec.md), [API Contract](../../docs/api.md) và [ERD & V002](../../docs/erd.md).
2. Mở song song **file GATE của task** trong `docs/tests/part-b/gates/` và [kiến trúc Code Test](../../docs/tests/part-b/test-architecture.md) để nắm rõ các class/file test bắt buộc phải viết và các test cũ bị ảnh hưởng.
3. Thực hiện từng step theo đúng thứ tự; đủ GATE + code test tự động + kiểm trình duyệt thật + bằng chứng mới qua step/case.
4. Gặp test lỗi, thiếu điều kiện hoặc mâu thuẫn tài liệu thì dừng, ghi hiện trạng và hỏi Supervisor theo [execution-rules.md](execution-rules.md). Không tự bỏ test hoặc nhảy Wave.

## 2. Bốn Wave thực thi (kèm Nghiệm thu cuối)

| Wave | Task | Đầu ra | Ước tính cơ sở |
|---|---|---|---|
| **Wave 0 — Spec & Hợp đồng** | Tài liệu `PART-B v1.0` *(Đã hoàn tất)* | Spec, API §LP & §PART-B, ERD `V002`, Plans, Test Architecture, 7 file GATE, 18 TC, Harness `V002`. | Tài liệu |
| **Wave 1 — Tiền quyết MVP** | `LP-02`, `LP-03`, `LP-04` | API `GET /classes/{id}/progress` thống nhất cho Quiz & Assignment kèm `stats` tính trên server (`BigDecimal HALF_UP`); làm nguồn sự thật cho `B10` và `G07`. | 8–14 giờ |
| **Wave 2 — Toàn cục & Polish** | `PB-01`, `PB-02` | Sidebar 7 mục, nối API thật cho `/home`, `/documents`, `/results` (bỏ sạch `legacyOverviewService`/`mockDb`); hoàn tất gói Polish không đổi schema. | 10–16 giờ |
| **Wave 3 — `V002` gọn & Mở rộng** | `PB-03`, `PB-04`, `PB-05`, `PB-06` | Migration `V002` (15 bảng) kiểm 2 đường, `G08` Hide lớp cá nhân, Notifications mở rộng (Teacher + `Mark all as read`), `G07`, `G06`, `G11` (Preview TXT/PDF & multi-upload), `G02` Mobile `390px`. | 18–30 giờ |
| **Nghiệm thu cuối (MVP + Phần B)** | `QA-01`, `QA-02`, `REL-01` | Hồi quy tổng thể toàn sản phẩm, đo tải `NFR-10` (50 concurrent users) và bàn giao tuần 16. | 8–14 giờ |

## 3. Danh mục task, phụ thuộc và GATE bắt buộc

| Task / Plan | Cần trước | AC / Nguồn | GATE & Test bắt buộc | Ước tính cơ sở |
|---|---|---|---|---|
| [LP-02 · Tiến độ Assignment](../sprint-3/lp-02-assignment-progress.md) | Wave 0 (`docs/api.md` §LP) | `AC-LP-02`, §5.5, §8.3 | [2 GATE](../../docs/tests/part-b/gates/wave1-lp-02-04.md) · `TC-LP-02-01` | 3–5 giờ |
| [LP-03 · Thống kê hoàn thành](../sprint-3/lp-03-completion-counts.md) | `LP-01`, `LP-02` | `AC-LP-03`, §5.5 | [1 GATE](../../docs/tests/part-b/gates/wave1-lp-02-04.md) · `TC-LP-03-01/02` | 2–4 giờ |
| [LP-04 · Thống kê điểm số](../sprint-3/lp-04-score-statistics.md) | `LP-03` | `AC-LP-04`, `NFR-08`, §11.12–13 | [2 GATE](../../docs/tests/part-b/gates/wave1-lp-02-04.md) · `TC-LP-04-01/02`, `TC-FE-PRG-01-01..03` | 3–5 giờ |
| [PB-01 · Sidebar 7 mục & B07/B09/B10](pb-01-nav-and-globals.md) | `LP-04` | `AC-PB-NAV-01/02`, `AC-PB-B07/B09/B10` | [4 GATE](../../docs/tests/part-b/gates/pb-01-nav-and-globals.md) · `TC-PB-01..05` | 6–10 giờ |
| [PB-02 · Gói UI/UX Polish](pb-02-ui-polish.md) | `PB-01` | `AC-PB-POL-01..07` | [4 GATE](../../docs/tests/part-b/gates/pb-02-ui-polish.md) · `TC-PB-06..10` | 4–6 giờ |
| [PB-03 · Migration V002 gọn (15 bảng)](pb-03-v002-migration.md) | `PB-02` | `AC-PB-DB-01` | [3 GATE](../../docs/tests/part-b/gates/pb-03-v002-migration.md) · `TC-PB-11` | 3–5 giờ |
| [PB-04 · G08 Hide lớp cá nhân & bố cục lớp](pb-04-hide-classes.md) | `PB-03` | `AC-PB-G08` | [3 GATE](../../docs/tests/part-b/gates/pb-04-hide-classes.md) · `TC-PB-12` | 3–5 giờ |
| [PB-05 · Notifications mở rộng (Teacher + Read all)](pb-05-notifications-ext.md) | `PB-03` | `AC-PB-NOTI-01/02` | [4 GATE](../../docs/tests/part-b/gates/pb-05-notifications-ext.md) · `TC-PB-13..14` | 5–8 giờ |
| [PB-06 · G07, G06, G11 (Preview/Batch), G02 (390px)](pb-06-status-account-docs-mobile.md) | `PB-04`, `PB-05` | `AC-PB-G07/G06/G11/G02` | [4 GATE](../../docs/tests/part-b/gates/pb-06-ext-mobile.md) · `TC-PB-15..18` | 7–12 giờ |

Tổng cộng **27 GATE bắt buộc** cho toàn bộ Wave 1–3 (`5` GATE Wave 1 `LP-02..04` + `22` GATE Wave 2–3 `PB-01..06`). Kết quả hiện hành theo dõi tại [docs/tests/part-b/results.md](../../docs/tests/part-b/results.md).
