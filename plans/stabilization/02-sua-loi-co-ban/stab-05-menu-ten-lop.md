# STAB-05 — Sửa menu Document và tên lớp dài

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-05-menu-ten-lop.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §2 — B05/B06; AC-STAB-05, AC-STAB-06.
- **Cần trước:** [STAB-04](stab-04-nhan-form.md)
- **Đầu ra:** Menu không bị clip và dùng được bằng keyboard; tên lớp dài không che thao tác.
- **Ước tính cơ sở:** 3–5 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- frontend/src/components/DocumentRowMenu.jsx và CSS/container liên quan
- frontend/src/pages/ClassListPage.jsx và card/list lớp

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-05.01 | Sửa vị trí/container menu cho một dòng và mép viewport. | Mọi lựa chọn đúng quyền đều thấy và click đúng. | GATE-STAB-05-01 |
| STAB-05.02 | Hoàn thiện keyboard/Escape/focus và trạng thái bảng rỗng. | Student không có thao tác Teacher; không menu mồ côi. | GATE-STAB-05-02 |
| STAB-05.03 | Sửa co giãn/rút gọn và cách xem tên lớp đầy đủ. | Tên 150 ký tự không tràn, vào đúng lớp. | GATE-STAB-05-03 |
| STAB-05.04 | Kiểm browser các kích thước và hồi quy Document/build. | Đủ biến thể menu/tên dài và hành vi cũ đạt. | GATE-STAB-05-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/02-sua-loi-co-ban/stab-05-menu-ten-lop.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
