# LearnClass — Bộ test case tham chiếu

**Trạng thái bàn giao (29/12/2026):** 92 kịch bản cho 50 case trong plan. Ứng dụng đã được nghiệm thu qua Sprint 1–3, `QA-01`, `QA-02`, `REL-01` và các đợt bổ sung; các file kịch bản giữ expected, kết quả thực tế nằm trong evidence:

| Phạm vi | Kết quả | Bằng chứng |
|---|---|---|
| MVP Sprint 1–3 (`QA-01`, `QA-02`) | 42/42 AC, 14/14 tình huống §11, 9/9 NFR-01..09, Demo 8/8 bước; `NFR-10` Đạt | [Sprint 1](../../evidence/sprint-1.md), [2](../../evidence/sprint-2.md), [3](../../evidence/sprint-3.md) |
| `STAB v1.1` (`STAB-00..12`) | 59/59 GATE, 20/20 AC, đã chốt | [results](stabilization/results.md) |
| `PART-B v1.0` (`LP-02..04`, `PB-01..06`) | 26/27 GATE và 22/23 AC Đạt; `GATE-PB-06-04` và `AC-PB-G02` **Đạt có ngoại lệ** | [results](part-b/results.md) |
| `RMK v1.0` (`RMK-01..05`) | 14/14 GATE, 11/11 AC, đã chốt | [results](remark-desktop/results.md) |
| Tham gia lại lớp (`25f555f`, `SUP-09`) | [`TC-CL-03-03..05`](sprint-1/cl-03.md) Đạt | [evidence](../../evidence/supervisor-audit-remediation.md) |
| Khắc phục audit `SUP-01..23` (`69b4afa`) | Backend 415/415, Frontend 178/178 | [evidence](../../evidence/supervisor-audit-remediation.md) |
| Kiểm định độc lập `KD-01..13`, evidence cũ ghi `QA-01..13` (`d1b3eb5`) | Backend 422/422, Frontend 185/185 | [evidence](../../evidence/supervisor-audit-remediation.md) · [đối chiếu mã](../../PLAN.md#bí-danh-kd-0113) |
| Port giao diện: Welcome v2, linh vật, hiệu ứng con trỏ (`c180cd0`) | Frontend 188/188 | [evidence](../../evidence/ui.md) · kịch bản [FE-WEL v2](ui/fe-wel-v2.md), [FE-MO-03](ui/fe-mo-03.md), [FE-MO-04](ui/fe-mo-04.md) |
| Khắc phục `KT-001..026`, `PM-01..10` (nhánh `fix/kt-remediation`, commit nền `cbc47ee` cùng thay đổi của lượt bổ sung) | Backend 437/437 (Đợt 4), Frontend 229/229 ở 3 múi giờ; trình duyệt: Đợt 4 578/579, lượt bổ sung FE-MO-03 12/12, FE-WEL v2 9/9. `PM-11` để mở | [evidence và bảng test theo mã](../../evidence/kt-remediation.md) |
| Đồng bộ `FE-SDD v2.2`, `FE-STR-01`, `CR-DOC-ATTACH` & `CR-AS-SCORE-LABEL` (`30–31/12/2026`) | Frontend **246/246 PASS** ở 3 múi giờ (`40` file test, gồm `itemSpotlight.test.js` và `specCompliance.test.js` khóa đồng bộ Spec ↔ Code) | [testing-and-anti-drift-spec.md](../frontend/testing-and-anti-drift-spec.md) · [evidence/ui.md](../../evidence/ui.md) |
| Microsoft Edge, Mozilla Firefox (Spec §9.5) | **Chưa chạy** | [lý do](../handover/final-report.md) |

[Spec và tiêu chí nghiệm thu](../../Spec.md) · [Roadmap](../../PLAN.md) · [Demo §12.7](e2e-demo.md) · [Ma trận §11 và NFR](coverage.md)

**Bộ bổ sung STAB (07/12/2026):** [Test theo từng task trong 7 chặng](stabilization/README.md), giữ 43 TC sản phẩm và ma trận 20 AC theo [đặc tả đã duyệt](../stabilization/spec.md). Mỗi task STAB-00..12 có file test và tập kiểm bắt buộc; chỉ đủ toàn bộ Đạt mới được qua. [Kết quả hiện hành](stabilization/results.md): đã chốt 59/59 GATE và 20/20 AC. B07/B09/B10 rút khỏi đợt này và được làm ở `PB-01`.

**Bộ bổ sung Phần B (`PART-B v1.0` · 27/12/2026):** [Bộ test & 27 GATE Phần B](part-b/README.md) theo [Spec Phần B](../part-b/spec.md) · [Kết quả hiện hành](part-b/results.md).

**Bộ bổ sung Hoàn thiện UI/UX Desktop & Remark (`RMK v1.0` · 29/12/2026):** [Bộ test & 14 GATE RMK v1.0](remark-desktop/README.md) · [Chi tiết 14 GATE](remark-desktop/gates.md) · [Kết quả hiện hành](remark-desktop/results.md) theo [Spec RMK v1.0](../remark-desktop/spec.md) và [Remark.md](../remark-desktop/Remark.md).

## Cách sử dụng

1. Tìm mã case trong danh mục rồi mở test tương ứng. Mỗi dòng có điều kiện chuẩn bị, thao tác và kết quả mong đợi theo Spec hiện tại. Case nền tảng, hiệu năng và bàn giao dùng điều khoản Spec hoặc đầu ra của plan khi không có mã AC riêng.
2. Dùng môi trường kiểm thử và dữ liệu độc lập cho từng biến thể. Teacher chủ lớp, Teacher ngoài lớp, Student A/B cùng lớp và Student ngoài lớp dùng tài khoản riêng. Chuẩn bị file PDF/DOCX/TXT hợp lệ, file lỗi, file A/B có nội dung khác nhau và mẫu ở hai phía giới hạn byte.
3. Với ca sát hạn, dùng mốc thời gian server có thể kiểm soát hoặc log server xác nhận thời điểm nhận. Ghi riêng thời điểm nhận đủ file và thời điểm lưu. Với ca đồng thời, ghi thứ tự xử lý thực tế và đọc lại trạng thái cuối. Khi không tái lập được mốc hoặc thứ tự, ghi chưa xác minh điều kiện đó.
4. Cuối phiên, ghi mã TC, phiên bản, môi trường, dữ liệu, kết quả thực tế và các ca còn thiếu kèm lý do vào `evidence/sprint-N.md`, rồi dẫn mục đó từ [CURRENT.md](../../CURRENT.md). Trạng thái sử dụng là Đạt, Không đạt hoặc Chưa chạy kèm lý do. Nếu API hiện có lệch Spec về ân hạn hoặc chấm bài, dùng Spec làm kết quả mong đợi và ghi chênh lệch.

## Danh mục theo sprint

### Sprint 1

| Case | Số kịch bản |
|---|---:|
| [AU-01 · Đăng ký tài khoản](sprint-1/au-01.md) | 2 |
| [AU-02 · Đăng nhập và cấp JWT](sprint-1/au-02.md) | 2 |
| [AU-03 · Khôi phục phiên và đăng xuất](sprint-1/au-03.md) | 2 |
| [AU-04 · Phân quyền tài nguyên ở backend](sprint-1/au-04.md) | 3 |
| [AU-05 · Xem và cập nhật hồ sơ](sprint-1/au-05.md) | 2 |
| [AU-06 · Đổi mật khẩu và thay phiên](sprint-1/au-06.md) | 2 |
| [CL-01 · Tạo lớp và sinh mã tham gia](sprint-1/cl-01.md) | 1 |
| [CL-02 · Danh sách, chi tiết và sửa lớp](sprint-1/cl-02.md) | 1 |
| [CL-03 · Tham gia lớp bằng mã](sprint-1/cl-03.md) | 5 |
| [CL-04 · Rời lớp và xóa thành viên](sprint-1/cl-04.md) | 2 |
| [CL-05 · Xóa lớp rỗng](sprint-1/cl-05.md) | 1 |
| [DOC-01 · Đăng tài liệu lớp](sprint-1/doc-01.md) | 1 |
| [DOC-02 · Xem danh sách tài liệu](sprint-1/doc-02.md) | 1 |
| [DOC-03 · Tải tài liệu qua API riêng tư](sprint-1/doc-03.md) | 1 |
| [DOC-04 · Sửa tài liệu và thay file](sprint-1/doc-04.md) | 1 |
| [DOC-05 · Xóa tài liệu và thu hồi file](sprint-1/doc-05.md) | 1 |
| [SET-01 · Rà môi trường phát triển](sprint-1/set-01.md) | 2 |
| [SET-02 · Khởi tạo PostgreSQL và quản lý schema](sprint-1/set-02.md) | 2 |
| [SET-03 · Xác minh đường chạy backend và frontend](sprint-1/set-03.md) | 1 |
| [STO-01 · Dịch vụ lưu file dùng chung](sprint-1/sto-01.md) | 2 |
| [UI-01 · Layout, định tuyến và trạng thái dùng chung](sprint-1/ui-01.md) | 3 |

### Sprint 2

| Case | Số kịch bản |
|---|---:|
| [AS-01 · Tạo Assignment nháp và đính kèm đề](sprint-2/as-01.md) | 1 |
| [AS-02 · Giao Assignment và mở đề cho Student](sprint-2/as-02.md) | 1 |
| [AS-03 · Nộp Assignment lần đầu](sprint-2/as-03.md) | 2 |
| [AS-04 · Thay file Assignment trước hạn](sprint-2/as-04.md) | 2 |
| [AS-05 · Xử lý hết hạn và trạng thái Missing](sprint-2/as-05.md) | 3 |
| [AS-06 · Teacher xem danh sách và tải bài nộp](sprint-2/as-06.md) | 1 |
| [CL-06 · Lọc bài theo thời điểm tham gia lớp](sprint-2/cl-06.md) | 2 |
| [QZ-01 · Tạo Quiz nháp](sprint-2/qz-01.md) | 1 |
| [QZ-02 · Soạn câu hỏi và lựa chọn](sprint-2/qz-02.md) | 2 |
| [QZ-03 · Giao Quiz](sprint-2/qz-03.md) | 2 |
| [QZ-04 · Bắt đầu và tiếp tục lượt Quiz](sprint-2/qz-04.md) | 2 |
| [QZ-05 · Trộn và giữ thứ tự đề](sprint-2/qz-05.md) | 1 |
| [QZ-06 · Autosave và khôi phục lượt làm](sprint-2/qz-06.md) | 2 |
| [QZ-07 · Hết giờ, ân hạn và tự thu](sprint-2/qz-07.md) | 2 |
| [QZ-08 · Nộp thủ công theo đáp án trên màn hình](sprint-2/qz-08.md) | 3 |
| [QZ-09 · Tính điểm Quiz dùng chung](sprint-2/qz-09.md) | 1 |
| [QZ-10 · Công bố điểm và chi tiết Quiz](sprint-2/qz-10.md) | 1 |

### Sprint 3

| Case | Số kịch bản |
|---|---:|
| [AS-07 · Chấm bài nộp hiện hành](sprint-3/as-07.md) | 4 |
| [AS-08 · Sửa điểm và nhận xét](sprint-3/as-08.md) | 2 |
| [AS-09 · Sửa Assignment và gia hạn theo trạng thái](sprint-3/as-09.md) | 3 |
| [AS-10 · Xóa Assignment chưa có Submission](sprint-3/as-10.md) | 2 |
| [LP-01 · Tiến độ theo từng Quiz](sprint-3/lp-01.md) | 1 |
| [LP-02 · Tiến độ theo từng Assignment](sprint-3/lp-02.md) | 1 |
| [LP-03 · Thống kê số học sinh hoàn thành](sprint-3/lp-03.md) | 2 |
| [LP-04 · Thống kê điểm trung bình, cao nhất, thấp nhất](sprint-3/lp-04.md) | 2 |
| [QA-01 · Rà nghiệm thu và giao diện MVP](sprint-3/qa-01.md) | 2 |
| [QA-02 · Xác nhận hiệu năng MVP](sprint-3/qa-02.md) | 2 |
| [QZ-11 · Sửa, xóa và gia hạn Quiz](sprint-3/qz-11.md) | 3 |
| [REL-01 · Bàn giao cuối tuần 16](sprint-3/rel-01.md) | 1 |
