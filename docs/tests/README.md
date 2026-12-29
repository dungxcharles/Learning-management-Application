# LearnClass — Bộ test case tham chiếu

**Trạng thái bàn giao:** Đã soạn 89 kịch bản cho 50 case trong plan. Các kịch bản đều **chưa chạy trên ứng dụng**.

[Spec và tiêu chí nghiệm thu](../../Spec.md) · [Roadmap](../../PLAN.md) · [Demo §12.7](e2e-demo.md) · [Ma trận §11 và NFR](coverage.md)

**Bộ bổ sung STAB (07/12/2026):** [Test theo từng task trong 7 chặng](stabilization/README.md), giữ 43 TC sản phẩm và ma trận 20 AC theo [đặc tả đã duyệt](../stabilization/spec.md). Mỗi task STAB-00..12 có file test và tập kiểm bắt buộc; chỉ đủ toàn bộ Đạt mới được qua. [Kết quả hiện hành](stabilization/results.md) phân biệt kiểm tài liệu với test ứng dụng (Chưa chạy). B07/B09/B10 rút khỏi đợt, không đánh dấu đã sửa.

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
| [CL-03 · Tham gia lớp bằng mã](sprint-1/cl-03.md) | 2 |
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
