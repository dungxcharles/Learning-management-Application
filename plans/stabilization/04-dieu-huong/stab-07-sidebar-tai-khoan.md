# STAB-07 — Đổi sidebar, header và menu tài khoản

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §3; AC-NAV-01, AC-NAV-02, AC-NAV-03.
- **Cần trước:** [STAB-02](../02-sua-loi-co-ban/stab-02-dang-nhap-dang-ky.md), [STAB-04](../02-sua-loi-co-ban/stab-04-nhan-form.md)
- **Đầu ra:** Khung điều hướng đúng bốn mục, account trên header, URL cũ chuyển đúng; không phá trang trong lớp.
- **Ước tính cơ sở:** 2–4 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/components/Layout.jsx, PageHeader.jsx, NotificationBell.jsx
- frontend/src/App.jsx, routing/auth guard và trang Profile hiện có
- CSS/menu tài khoản; chưa nghiệm thu nội dung global/Notifications mới

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-07.01 | Sửa sidebar/thứ tự/active/keyboard và đăng ký route trang. | Notifications/Classes/Quizzes/Assignments là bốn mục duy nhất; Classes mặc định. | GATE-STAB-07-01 |
| STAB-07.02 | Chuyển ba URL cũ qua auth guard về Classes, giữ route trong lớp. | Link lớp/tài liệu/bài/kết quả không hỏng. | GATE-STAB-07-02 |
| STAB-07.03 | Chuyển menu View profile/Sign out lên header, giữ Profile/password/logout. | Account menu dùng được bằng chuột/keyboard; JWT cũ vô hiệu sau logout. | GATE-STAB-07-03 |
| STAB-07.04 | Kiểm shell và cache phiên hiện có, build và bàn giao route cho 08/11. | Không mock Teacher bell hoặc dữ liệu phiên trước; không chốt AC trang mới sớm. | GATE-STAB-07-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/04-dieu-huong/stab-07-sidebar-tai-khoan.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

Tất cả GATE-STAB-07 phải đạt ở phạm vi shell đã ghi. Không coi NAV-01/NAV-04 hoàn tất trước kiểm tích hợp toàn cục và Notifications ở STAB-12.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
