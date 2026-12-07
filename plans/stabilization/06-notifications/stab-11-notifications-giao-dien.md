# STAB-11 — Triển khai trang Notifications và tích hợp

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §3; §6; §7.1; AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06, AC-NAV-01, AC-NAV-03.
- **Cần trước:** [STAB-07](../04-dieu-huong/stab-07-sidebar-tai-khoan.md), [STAB-10](stab-10-notifications-backend.md)
- **Đầu ra:** Trang Notifications dùng API thật, click đúng mục/target, giữ đã đọc và không lẫn tài khoản; Teacher empty.
- **Ước tính cơ sở:** 3–5 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/services/notificationService.js và trang Notifications mới
- Layout/NotificationBell/App routes liên quan để thay nguồn mock
- Test service/state và browser Teacher/Student dùng API thật

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-11.01 | Nối list/mark-read thật qua service và render Notifications. | Các loại sự kiện, người nhận và unread đúng dữ liệu backend. | GATE-STAB-11-01 |
| STAB-11.02 | Hoàn thiện click/read/navigation, target mất quyền/xóa và account isolation. | Chỉ đúng mục thành read, F5/login giữ, account khác không thấy dữ liệu cũ. | GATE-STAB-11-02, GATE-STAB-11-03 |
| STAB-11.03 | Hoàn thiện Loading/Empty/Error/Retry và Teacher empty; bỏ panel mock. | Lỗi không bị trình bày như empty, Teacher không xuất hiện event ngoài phạm vi. | GATE-STAB-11-04, GATE-STAB-11-05 |
| STAB-11.04 | Chạy toàn bộ NOTI-01..13 qua mức phù hợp và kiểm sidebar/header tích hợp. | Giao diện và API thật có bằng chứng đầy đủ; bàn giao để hồi quy toàn đợt. | GATE-STAB-11-06 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **6/6 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/06-notifications/stab-11-notifications-giao-dien.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
