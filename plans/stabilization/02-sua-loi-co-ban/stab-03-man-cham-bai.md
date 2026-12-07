# STAB-03 — Sửa bố cục màn chấm bài và tên file dài

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §2 — B13; §7.1; AC-STAB-13.
- **Cần trước:** [STAB-01](../01-chuan-bi/stab-01-moi-truong.md)
- **Đầu ra:** Tên file dài không che form, tải đúng file; trạng thái khóa/lỗi đọc được và quy tắc chấm không đổi.
- **Ước tính cơ sở:** 2–4 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/components/class/AssignmentSubmissionsView.jsx và CSS liên quan
- Service tải/chấm hiện hành chỉ khi có bằng chứng cần sửa; không đổi gate AS-07/08

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-03.01 | Sửa vùng tên/nút tải và layout; giữ cách xem tên đầy đủ. | Layout dùng được ở 768/1105/1920 và keyboard. | GATE-STAB-03-01 |
| STAB-03.02 | Kiểm/sửa phần trình bày trạng thái trước hạn và score/feedback. | Chấm 0 rồi 8 đúng dữ liệu, giữ validation và quyền. | GATE-STAB-03-02 |
| STAB-03.03 | Sửa vùng thông báo pending/stale/validation, giữ thao tác tải lại phiên bản hiện hành. | Lỗi không che form, không cho chấm nhầm file. | GATE-STAB-03-03 |
| STAB-03.04 | Chạy hồi quy Submission/Progress và build; ghi browser. | Đủ test B13 và chứng cứ tải/chấm hiện hành. | GATE-STAB-03-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-03-man-cham-bai.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
