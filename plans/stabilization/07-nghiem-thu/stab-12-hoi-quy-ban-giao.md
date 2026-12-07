# STAB-12 — Nghiệm thu toàn đợt và bàn giao

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/07-nghiem-thu/stab-12-hoi-quy-ban-giao.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), Toàn bộ Phần A; Phần B để sau; Toàn bộ 20 AC và NFR-STAB-01..04.
- **Cần trước:** [STAB-02](../02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md), [STAB-03](../02-sua-loi-co-ban/stab-03-man-cham-bai.md), [STAB-04](../02-sua-loi-co-ban/stab-04-nhan-form.md), [STAB-05](../02-sua-loi-co-ban/stab-05-menu-ten-lop.md), [STAB-06](../03-du-lieu-api/stab-06-hop-dong-va-migration.md), [STAB-07](../04-dieu-huong/stab-07-sidebar-tai-khoan.md), [STAB-08](../05-toan-cuc-stream/stab-08-quizzes-assignments.md), [STAB-09](../05-toan-cuc-stream/stab-09-stream.md), [STAB-10](../06-notifications/stab-10-notifications-backend.md), [STAB-11](../06-notifications/stab-11-notifications-giao-dien.md)
- **Đầu ra:** Bản cuối đủ test và 20 AC có bằng chứng; các mục để sau được giữ ngoài phạm vi, có bàn giao review.
- **Ước tính cơ sở:** 6–10 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Bản code cuối của STAB-02..11 và toàn bộ bộ test STAB
- docs/ui-index.md, API/ERD nếu còn lệch; results.md, CURRENT và evidence
- Fixture/file/server thử có nhận diện; không đụng dữ liệu/server người dùng

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-12.01 | Chạy lại toàn bộ 43 TC trên bản tích hợp cuối. | Mỗi TC đủ biến thể và actual/log đúng build. | GATE-STAB-12-01 |
| STAB-12.02 | Chạy test backend/frontend và build cuối theo bộ lệnh đã xác minh. | Suite đạt, không bỏ test để làm xanh. | GATE-STAB-12-02 |
| STAB-12.03 | Kiểm browser Teacher/Student/ngoài quyền, keyboard, kích thước và lỗi mạng. | Có chứng cứ UI thật cho NAV/global/Stream/Notifications/form/chấm bài. | GATE-STAB-12-03 |
| STAB-12.04 | Đối chiếu từng AC và kiểm phạm vi Phần B. | Đủ 20 AC đạt; B07/B09/B10 không bị ghi đã sửa. | GATE-STAB-12-04 |
| STAB-12.05 | Dọn đúng fixture/file/server thử, kiểm tài nguyên người dùng còn nguyên. | Không để dữ liệu test lẫn hoặc xóa nhầm dữ liệu có sẵn. | GATE-STAB-12-05 |
| STAB-12.06 | Review diff, cập nhật danh mục/tài liệu, results/CURRENT/evidence và bàn giao. | Người phụ trách có thể review; không tự merge/push. | GATE-STAB-12-06 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **6/6 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/07-nghiem-thu/stab-12-hoi-quy-ban-giao.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

Chỉ STAB-12 mới chốt cả đợt. Nếu một TC/biến thể hoặc gate còn Không đạt/Chưa chạy thì đợt chưa đạt, dù các task trước đã đạt.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
