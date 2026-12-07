# STAB-10 — Triển khai backend Notifications

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §6; §7.3; AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06.
- **Cần trước:** [STAB-06](../03-du-lieu-api/stab-06-hop-dong-va-migration.md), [STAB-09](../05-toan-cuc-stream/stab-09-stream.md)
- **Đầu ra:** Event/recipient/read state được lưu bền, API đúng quyền, không notification giả/trùng hoặc lịch sử tạo bù.
- **Ước tính cơ sở:** 8–14 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Backend Notification mới theo API/ERD đã chốt ở STAB-06
- Điểm tạo Document, Publish Quiz/Assignment và SubmissionGradingService
- Integration test/transaction/security trên DB thử riêng

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-10.01 | Triển khai lưu trữ/API list/read và authorization theo phiên. | Chỉ đọc/đánh dấu dữ liệu của chính người nhận; read state bền. | GATE-STAB-10-01 |
| STAB-10.02 | Gắn producer vào các thao tác thành công đúng loại và đúng người. | Document/Publish/chấm sửa điểm tạo đúng notification; không Draft/cùng điểm/feedback-only. | GATE-STAB-10-02 |
| STAB-10.03 | Hoàn thiện transaction, identity/dedup và kiểm rollback/replay/concurrent. | Không event giả, event độc lập không bị gộp, mỗi event/recipient tối đa một notification. | GATE-STAB-10-03 |
| STAB-10.04 | Kiểm cutoff/join/restart, Teacher empty và bảo vệ target. | Không backfill, chỉ người nhận đúng quyền; target mất quyền không lộ dữ liệu. | GATE-STAB-10-04, GATE-STAB-10-05 |
| STAB-10.05 | Chạy integration/security suite và DATA-02 trọn luồng trên DB thử. | Backend đạt toàn bộ gate; bàn giao API thật cho giao diện. | GATE-STAB-10-06 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **6/6 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/06-notifications/stab-10-notifications-backend.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

Gate backend phải chạy hết. Các biến thể browser NOTI-09/10/11/13 được định nghĩa riêng ở STAB-11; không dùng kết quả API thay bằng chứng click/layout/UI.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
