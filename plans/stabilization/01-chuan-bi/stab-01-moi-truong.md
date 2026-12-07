# STAB-01 — Xác minh bản chạy và tái hiện lỗi

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §7.1–7.2; NFR-STAB-01, NFR-STAB-02, NFR-STAB-03, NFR-STAB-04.
- **Cần trước:** [STAB-00](../stab-00-chuan-bi-tai-lieu.md)
- **Đầu ra:** Bản chạy thử xác định được commit, cổng, proxy, DB; có fixtures và bảng lỗi nền để sửa đúng bản.
- **Ước tính cơ sở:** 2–4 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- Git/branch/build và tiến trình hiện có (đọc trước khi chạy)
- Cấu hình server thử, DB PostgreSQL UTF-8 và fixture thử riêng
- Bảng tái hiện lỗi và evidence; không đổi dữ liệu/server đang dùng

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-01.01 | Xác minh Git, bản chạy, PID/cổng và DB thực tế; ghi cấu hình không chứa secret. | Nhận diện được ứng dụng và tài nguyên cần giữ. | GATE-STAB-01-01 |
| STAB-01.02 | Chuẩn bị DB UTF-8 và tài khoản/lớp/file thử tách biệt; chốt cách dọn fixture. | Fixture kiểm quyền, trạng thái, thời gian và tên dài dùng được. | GATE-STAB-01-02 |
| STAB-01.03 | Build và khởi động bản thử trên cổng riêng; kiểm HTTP/API/proxy. | Backend/frontend nối đúng DB thử, không chiếm cổng server người dùng. | GATE-STAB-01-03 |
| STAB-01.04 | Tái hiện lỗi trong phạm vi và lưu baseline trước sửa. | Bảng từng lỗi/điều kiện, log/ảnh và giới hạn kiểm. | GATE-STAB-01-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/01-chuan-bi/stab-01-moi-truong.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

Gate này xác nhận setup và báo cáo hiện trạng, không đòi ứng dụng hết lỗi trước khi bắt đầu sửa.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
