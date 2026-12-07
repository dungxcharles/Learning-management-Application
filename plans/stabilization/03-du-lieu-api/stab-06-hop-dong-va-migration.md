# STAB-06 — Thiết kế hợp đồng và thử migration

[Mục lục plan](../README.md) · [Test bắt buộc của task](../../../docs/tests/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md) · [Quy tắc thực hiện](../execution-rules.md)

- **Nguồn:** [Spec STAB v1.1](../../../docs/stabilization/spec.md), §4–6; §7.3; AC-STAB-08, AC-AS-GLOBAL-01, AC-STAB-11, AC-NOTI-01, AC-NOTI-02, AC-NOTI-03, AC-NOTI-04, AC-NOTI-05, AC-NOTI-06.
- **Cần trước:** [STAB-01](../01-chuan-bi/stab-01-moi-truong.md)
- **Đầu ra:** Hợp đồng có thể triển khai và schema bảo toàn legacy; quyết định dùng chung được chốt trước phần phụ thuộc.
- **Ước tính cơ sở:** 4–7 giờ; đánh giá lại nếu có điều kiện mới.

## 1. Phạm vi

- docs/api.md, docs/erd.md và thiết kế migration liên quan
- backend/src/main/resources/schema.sql và migration mới theo cách quản lý schema được chốt
- DB/harness thử riêng; chưa triển khai producers hoặc giao diện Notifications

Chỉ triển khai phần được giao trong Phần A của spec. Đọc diff liên quan trước khi sửa; giữ thay đổi local của nhóm. Nhãn/thông báo UI dùng tiếng Anh; dữ liệu qua service thật, giữ quyền/Deadline/file/điểm hiện hành.

## 2. Các bước và phép kiểm

| Step | Việc thực hiện | Kết quả để review | Test bắt buộc trước khi qua step |
|---|---|---|---|
| STAB-06.01 | Đối chiếu API hiện có, thiết kế metadata Publish, DTO và cách lấy danh sách toàn cục. | Tái dùng đúng API/quyền, có cách đo request và sort/tie-break rõ. | GATE-STAB-06-01 |
| STAB-06.02 | Thiết kế Notification identity/recipient/read/cutoff/transaction; trình quyết định hợp đồng dùng chung cần chốt. | API/ERD ghi đủ quy tắc; nếu chưa chốt thì dừng ở đây, chưa chạy bước phụ thuộc. | GATE-STAB-06-02 |
| STAB-06.03 | Viết và thử migration/schema trên DB sạch và legacy riêng. | Schema hợp lệ, quan hệ/file cũ còn nguyên, ORM validate thành công. | GATE-STAB-06-03 |
| STAB-06.04 | Kiểm constraint/cutoff/rollback bằng harness DB theo hợp đồng; bàn giao điểm nối. | Có kết quả mức dữ liệu và danh sách test tích hợp phải chạy ở 10/12. | GATE-STAB-06-04 |

Các bước gồm cả triển khai và kiểm đầu ra của bước đó. Mở file test để xem đầy đủ dữ liệu, thao tác và expected; không chỉ kiểm tên mã. Bước sau chỉ bắt đầu khi các phép kiểm của bước trước Đạt.

## 3. Điều kiện hoàn tất task

Phải đạt **4/4 phép kiểm bắt buộc** trong [file test của task](../../../docs/tests/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), đủ mọi biến thể, có actual và log/ảnh đúng source/build. Không được có Không đạt, Chưa chạy hoặc skipped trong tập bắt buộc. Kiểm lại các step và các test bị ảnh hưởng nếu code thay đổi sau kết quả trước đó.

STAB-06 chỉ nghiệm thu thiết kế và dữ liệu/harness. DATA-02 còn phần luồng nghiệp vụ ở STAB-10/12; không ghi TC đó đạt toàn bộ chỉ từ gate này.

### 3.1. Báo cáo và ảnh trước–sau của từng step

Mỗi step thực hiện từ mốc duyệt quy chuẩn phải theo [quy chuẩn báo cáo/ảnh/CURRENT](../evidence-rules.md) và dùng [mẫu report.md sáu phần](../../../evidence/stabilization/templates/step-report.md). Lưu đúng `evidence/stabilization/<TASK>/<STEP>/run-nn/`; thu ảnh/log trước khi sửa và đối chiếu ảnh/log sau trên cùng điều kiện, đủ các biến thể bắt buộc. Backend/tài liệu dùng ảnh kết quả thực cùng output/diff gốc. Giữ lượt cũ khi kiểm lại.

Chỉ được qua step khi đủ test Đạt, ảnh/log bắt buộc, báo cáo, nhật ký evidence, bảng kết quả và CURRENT đã cập nhật. Test đã đạt nhưng thiếu bằng chứng thì chưa chốt step/task. CURRENT cập nhật lúc bắt đầu, sau ghi nhận hiện trạng, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Thiếu bằng chứng hoặc có khó khăn ảnh hưởng nghiệm thu: dừng hỏi và chờ trả lời trước khi tiếp tục. Không tạo ảnh hồi tố cho các lượt lịch sử.

## 4. Khi có vấn đề và bàn giao

Dừng tại step đang làm nếu test không đạt, thiếu điều kiện kiểm, mâu thuẫn spec/tài liệu, có khó khăn chưa giải quyết được trong phạm vi đã chốt hoặc cần quyết định về nghiệp vụ/hợp đồng dùng chung. Báo mã step/test/AC, expected/actual, ảnh hưởng và phương án; hỏi người giao việc, ghi CURRENT/evidence và **chờ trả lời trước khi chạy tiếp**. Không đổi expected, bỏ test hoặc nhảy task để né chặn.

Khi có quyết định, chỉ thực hiện phần đã được chốt rồi chạy lại test liên quan; sự đồng ý không thay kết quả test. Ghi bàn giao vào [evidence](../../../evidence/stabilization.md), cập nhật [CURRENT](../../../CURRENT.md) và [bảng kết quả](../../../docs/tests/stabilization/results.md). Không tự commit/push/merge.
