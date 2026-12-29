# LearnClass — Roadmap

[Trạng thái hiện tại](CURRENT.md) · [Yêu cầu và tiêu chí nghiệm thu](Spec.md) · [Mốc tuần của nhóm](README.md)

| Mốc | Đầu ra | Kế hoạch |
|---|---|---|
| Chuẩn bị | Thống nhất cách giao việc, review và bàn giao cho AI | [Cách làm việc với AI](plans/ai-workflow.md) |
| Đợt ổn định STAB · 07/12/2026 | 7 chặng, STAB-00..12; mỗi task đủ test Đạt mới được qua, gặp chặn phải dừng hỏi | [Plan STAB](plans/stabilization/README.md) · [Spec bổ sung](docs/stabilization/spec.md) · [Test từng task](docs/tests/stabilization/README.md) |
| Đợt Phần B & Tiền quyết · 27/12/2026 | Wave 1 (`LP-02..04`) → Wave 2 (Sidebar 7 mục, `B07/B09/B10`, Polish) → Wave 3 (`V002` gọn: `G08`, Notifications mở rộng, `G07/G06/G11/G02`) | [Plan Phần B](plans/part-b/README.md) · [Spec Phần B](docs/part-b/spec.md) · [Test Phần B](docs/tests/part-b/README.md) |
| Đợt Hoàn Thiện UI/UX Desktop & Remark · 29/12/2026 | `RMK-01..05` (10 mục UI/UX Desktop từ [Remark.md](docs/remark-desktop/Remark.md) gồm Preview modal, `.visually-hidden`, bảng chấm bài, Breadcrumb, KPI Progress, Welcome/Stream/Register + `FUNC-01` Backend; bỏ `UI-08`, tạm hoãn Mobile/Tablet) | [Plan RMK v1.0](plans/remark-desktop/README.md) · [Spec RMK v1.0](docs/remark-desktop/spec.md) · [Test & 14 GATE](docs/tests/remark-desktop/README.md) |
| Sprint 1 · Tuần 10–11 | Đăng nhập, tạo hoặc tham gia lớp, đăng và tải tài liệu | [Sprint 1](plans/sprint-1/README.md) |
| Sprint 2 · Tuần 12–13 | Giao Quiz/Assignment, chấm tự động Quiz và nhận file bài nộp | [Sprint 2](plans/sprint-2/README.md) |
| Sprint 3 · Tuần 14–15 | Chấm Assignment, xem tiến độ và nghiệm thu MVP | [Sprint 3](plans/sprint-3/README.md) |
| Tuần 16 | Hoàn thiện và bàn giao sản phẩm | [REL-01](plans/sprint-3/rel-01-final-handover.md) |

Mở đúng sprint, chọn case theo cột **Cần trước**, rồi giao bằng mã step, chẳng hạn `AU-01.03`. Mỗi step có kết quả để review và mỗi case có điều kiện hoàn tất. Vai trò phụ trách xem Spec §13.1. Ghi mốc có thể tiếp tục trong [CURRENT.md](CURRENT.md) và bàn giao cuối phiên theo [TEAMWORK.md](TEAMWORK.md).

Tra [kịch bản kiểm thử theo case](docs/tests/README.md) để đối chiếu kết quả mong đợi. Các mã AC/NFR trong plan dẫn về Spec.
