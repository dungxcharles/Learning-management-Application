# LearnClass — Roadmap

[Trạng thái hiện tại](CURRENT.md) · [Yêu cầu và tiêu chí nghiệm thu](Spec.md) · [Mốc tuần của nhóm](README.md)

| Mốc | Đầu ra | Kế hoạch |
|---|---|---|
| Chuẩn bị | Thống nhất cách giao việc, review và bàn giao cho AI | [Cách làm việc với AI](plans/ai-workflow.md) |
| Đợt ổn định STAB · 07/12/2026 | 7 chặng, STAB-00..12; mỗi task đủ test Đạt mới được qua, gặp chặn phải dừng hỏi | [Plan STAB](plans/stabilization/README.md) · [Spec bổ sung](docs/stabilization/spec.md) · [Test từng task](docs/tests/stabilization/README.md) |
| Đợt Phần B & Tiền quyết · 27/12/2026 | Wave 1 (`LP-02..04`) → Wave 2 (Sidebar 7 mục, `B07/B09/B10`, Polish) → Wave 3 (`V002` gọn: `G08`, Notifications mở rộng, `G07/G06/G11/G02`) | [Plan Phần B](plans/part-b/README.md) · [Spec Phần B](docs/part-b/spec.md) · [Test Phần B](docs/tests/part-b/README.md) |
| Đợt Hoàn Thiện UI/UX Desktop & Remark · 29/12/2026 | `RMK-01..05` (10 mục UI/UX Desktop từ [Remark.md](docs/remark-desktop/Remark.md) gồm Preview modal, `.visually-hidden`, bảng chấm bài, Breadcrumb, KPI Progress, Welcome/Stream/Register + `FUNC-01` Backend; bỏ `UI-08`, tạm hoãn Mobile/Tablet) | [Plan RMK v1.0](plans/remark-desktop/README.md) · [Spec RMK v1.0](docs/remark-desktop/spec.md) · [Test & 14 GATE](docs/tests/remark-desktop/README.md) |
| CR chấm điểm trực tiếp · 27/12/2026 | Teacher chấm và sửa điểm từng dòng, không cần tải file trước (`1c5194f`) | [Báo cáo](evidence/cr-grading-direct/report.md) |
| Khắc phục audit · 29/12/2026 | `SUP-01..23`: tải cao, tương tranh, mã lỗi API, phiên, dữ liệu đang nhập (`f6e72e6`, `9472e1c`, `69b4afa`) | [Evidence](evidence/supervisor-audit-remediation.md) |
| Kiểm định độc lập · 29/12/2026 | `KD-01..13`, evidence cũ ghi là `QA-01..13` (`d1b3eb5`) | [Evidence](evidence/supervisor-audit-remediation.md) · [bảng đối chiếu mã](#bí-danh-kd-0113) |
| Port giao diện · 29/12/2026 | Welcome v2, linh vật, hiệu ứng con trỏ từ nhánh `UI-prototype_01` (`c180cd0`) | [Đặc tả](docs/ui-spec.md) §4.7, §4.8, §6.1 · [Evidence](evidence/ui.md) |
| Khắc phục kiểm thử độc lập · 29/12/2026 | `KT-001..026`, `PM-01..10`, bốn đợt và một lượt bổ sung trên nhánh `fix/kt-remediation` | [Evidence và bảng trạng thái](evidence/kt-remediation.md) |
| Hoàn thiện UI v2.3, Spotlight & CRs · 30/12/2026 | Welcome v2.3 (6 video thật + 5 figure HTML/CSS + Mascot `#testimonials`), `FE-STR-01` Spotlight, `CR-DOC-ATTACH`, `CR-AS-SCORE-LABEL` và biên soạn bộ tài liệu tổng hợp SDD Frontend | [UI/UX Spec](docs/ui-spec.md) · [FE-SDD tổng hợp](docs/frontend/README.md) · [Evidence UI](evidence/ui.md) |
| Sprint 1 · Tuần 10–11 | Đăng nhập, tạo hoặc tham gia lớp, đăng và tải tài liệu | [Sprint 1](plans/sprint-1/README.md) |
| Sprint 2 · Tuần 12–13 | Giao Quiz/Assignment, chấm tự động Quiz và nhận file bài nộp | [Sprint 2](plans/sprint-2/README.md) |
| Sprint 3 · Tuần 14–15 | Chấm Assignment, xem tiến độ và nghiệm thu MVP | [Sprint 3](plans/sprint-3/README.md) |
| Tuần 16 | Hoàn thiện và bàn giao sản phẩm | [REL-01](plans/sprint-3/rel-01-final-handover.md) |

Mở đúng sprint, chọn case theo cột **Cần trước**, rồi giao bằng mã step, chẳng hạn `AU-01.03`. Mỗi step có kết quả để review và mỗi case có điều kiện hoàn tất. Vai trò phụ trách xem Spec §13.1. Ghi mốc có thể tiếp tục trong [CURRENT.md](CURRENT.md) và bàn giao cuối phiên theo [TEAMWORK.md](TEAMWORK.md).

## Bí danh `KD-01..13`

Đợt kiểm định độc lập ngày 29/12/2026 đánh số `QA-01..13`, trùng `QA-01` và `QA-02` của Sprint 3. Evidence, tên test và comment code cũ giữ nguyên; tài liệu hiện hành dùng `KD`. Không dùng `AUD` vì `AUD-01..10` đã là mã của đợt Zero-Trust Audit ngày 28/12/2026.

| Bí danh | Mã trong evidence cũ | Mức | Nội dung |
|---|---|---|---|
| `KD-01` | `QA-01` (29/12/2026) | P1 | Phiên cũ ghi được sau khi token bị thu hồi |
| `KD-02` | `QA-02` (29/12/2026) | P2 | MIME có tham số (`text/plain; charset=utf-8`) bị từ chối |
| `KD-03` | `QA-03` (29/12/2026) | P2 | Tab Members: dữ liệu lớp cũ, ngày theo múi giờ máy |
| `KD-04` | `QA-04` (29/12/2026) | P2 | Thông báo lưu hồ sơ biến mất ngay |
| `KD-05` | `QA-05` (29/12/2026) | P2 | Welcome không nhận biết hết phiên; chặn thêm đường dẫn chuyển hướng lạ |
| `KD-06` | `QA-06` (29/12/2026) | P2 | `503` trả cả cho lỗi lập trình SQL |
| `KD-07` | `QA-07` (29/12/2026) | P2 | Lỗi tải hiện nhầm trạng thái trống ở các tab lớp |
| `KD-08` | `QA-08` (29/12/2026) | P2 | Lưu Quiz gửi lại câu hỏi không đổi khi Quiz vừa khóa |
| `KD-09` | `QA-09` (29/12/2026) | P3 | Tên file gốc chưa được làm sạch |
| `KD-10` | `QA-10` (29/12/2026) | P3 | Trạng thái ẩn lớp khi tham gia lại (`hidden`) |
| `KD-11` | `QA-11` (29/12/2026) | P3 | Đăng xuất khi còn điểm chưa lưu |
| `KD-12` | `QA-12` (29/12/2026) | P3 | Nhãn `Correct`/`Incorrect` và chuỗi giao diện |
| `KD-13` | `QA-13` (29/12/2026) | P3 | Đồng bộ tài liệu |

`QA-01` và `QA-02` không kèm ngày luôn là hai case của Sprint 3: [nghiệm thu MVP](docs/tests/sprint-3/qa-01.md) và [hiệu năng](docs/tests/sprint-3/qa-02.md).

Tra [kịch bản kiểm thử theo case](docs/tests/README.md) để đối chiếu kết quả mong đợi. Các mã AC/NFR trong plan dẫn về Spec.
