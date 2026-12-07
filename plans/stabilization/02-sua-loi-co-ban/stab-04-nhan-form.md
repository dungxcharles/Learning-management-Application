# STAB-04 — Sửa nhãn Create Class, Document và Deadline

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-04-nhan-form.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §2 — B03/B04/B12; AC-STAB-03, AC-STAB-04, AC-STAB-12.
- **Cần trước:** [STAB-01](../01-chuan-bi/stab-01-moi-truong.md)
- **Đầu ra:** Heading/label/button hiển thị đầy đủ tiếng Anh, accessible name đúng; lưu form không đổi dữ liệu ngoài dự định.
- **Ước tính cơ sở:** 1–2 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/constants/strings.js
- frontend/src/pages/ClassListPage.jsx
- frontend/src/components/class/DocumentsTab.jsx, AssignmentsTab.jsx và control/modal dùng chung có liên quan

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-04.01 | Sửa nhãn/nút Create Class và liên kết label-input. | Create Class dùng được bằng keyboard, tạo đúng một lớp. | GATE-STAB-04-01 |
| STAB-04.02 | Sửa nhãn/nút Upload và Edit Document. | Hai form đọc được, upload/sửa metadata đúng. | GATE-STAB-04-02 |
| STAB-04.03 | Bổ sung nhãn riêng ngày/giờ và GMT+7 trong New/Edit Assignment. | Phân biệt ngày/giờ bằng keyboard; không đổi Deadline đã lưu. | GATE-STAB-04-03 |
| STAB-04.04 | Chạy hồi quy tạo lớp/tài liệu, kiểm deadline round-trip và build. | Đủ ba TC cùng thao tác lưu thành công thực tế. | GATE-STAB-04-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-04-nhan-form.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
