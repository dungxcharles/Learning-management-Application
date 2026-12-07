# STAB-00 — Chuẩn bị spec, plan và test

[Mục lục plan](README.md) · [Test bắt buộc của task](../../docs/tests/stabilization/stab-00-chuan-bi-tai-lieu.md) · [Quy tắc thực hiện](execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../docs/stabilization/spec.md), Phần A và Phần B; Toàn bộ 20 AC ở mức tài liệu.
- **Cần trước:** Bộ AC đã được duyệt.
- **Đầu ra:** Bộ tài liệu có thể giao theo mã task/step, mỗi task có test và điều kiện dừng rõ ràng.

## 1. Phạm vi

- docs/stabilization/spec.md và bản Word v1.1 (đối chiếu, không đổi phạm vi)
- plans/stabilization/
- docs/tests/stabilization/
- PLAN.md, docs/tests/README.md, CURRENT.md, evidence/stabilization.md

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-00.01 | Đối chiếu spec v1.1 và giữ phạm vi được duyệt. | 20 AC, 43 TC gốc không mất hoặc đổi ý nghĩa. | GATE-STAB-00-01 |
| STAB-00.02 | Tách 7 thư mục plan và test tương ứng; kiểm mọi task/step có phép kiểm. | Mục lục, ma trận và liên kết đủ từ task tới test. | GATE-STAB-00-02 |
| STAB-00.03 | Rà phụ thuộc, ranh giới nghiệm thu và quy tắc dừng hỏi. | Không có vòng phụ thuộc hoặc task chỉ được qua bằng cách bỏ test. | GATE-STAB-00-03 |
| STAB-00.04 | Kiểm diff, nguồn không đổi, ghi bằng chứng và mốc bàn giao. | Đầu ra chỉ là tài liệu, người tiếp tục tìm được đúng bước. | GATE-STAB-00-04, GATE-STAB-00-05 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **5/5 phép kiểm bắt buộc** trong [file test của task](../../docs/tests/stabilization/stab-00-chuan-bi-tai-lieu.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

Đây là gate tài liệu. Đạt STAB-00 không chứng minh bất kỳ AC ứng dụng đã đạt.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](evidence-rules.md) và dùng [mẫu report.md sáu phần](../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../evidence/stabilization.md), cập nhật [CURRENT](../../CURRENT.md) và [bảng kết quả](../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
