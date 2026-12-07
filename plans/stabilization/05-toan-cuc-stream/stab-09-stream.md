# STAB-09 — Nối Stream và thời điểm Publish thật

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §5; §7.3; AC-STAB-11.
- **Cần trước:** [STAB-06](../03-du-lieu-api/stab-06-hop-dong-va-migration.md), [STAB-08](stab-08-quizzes-assignments.md)
- **Đầu ra:** Stream trong lớp phản ánh nội dung thật, giờ đăng/giao thực tế và nhãn Created cho legacy.
- **Ước tính cơ sở:** 3–5 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/services/streamService.js, frontend/src/components/class/StreamTab.jsx
- Backend Quiz/Assignment Publish và DTO theo hợp đồng STAB-06
- Test Publish/legacy/order/quyền liên quan

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-09.01 | Ghi/trả thời điểm Publish server cho nội dung mới theo hợp đồng. | Draft tạo cũ nhưng Publish mới có giờ giao đúng, không lấy Deadline. | GATE-STAB-09-01 |
| STAB-09.02 | Nối Documents và Quiz/Assignment Published vào Stream qua service. | Đúng nội dung/target trong lớp và phân quyền. | GATE-STAB-09-02 |
| STAB-09.03 | Xử lý legacy fallback, sort/tie-break và đổi lớp khi tải chậm. | Created được ghi rõ, thứ tự ổn định và không lộ response lớp cũ. | GATE-STAB-09-03 |
| STAB-09.04 | Chạy test Publish/service, browser và hồi quy lớp/Quiz/Assignment. | Đủ STREAM-01..04 và đầu vào Publish cho Notifications. | GATE-STAB-09-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/05-toan-cuc-stream/stab-09-stream.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
