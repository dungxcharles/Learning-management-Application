# Bằng chứng từng bước STAB

[Quy chuẩn báo cáo/ảnh/CURRENT](../../plans/stabilization/evidence-rules.md) · [Mẫu report.md](templates/step-report.md) · [Nhật ký và mục lục thực tế](../stabilization.md) · [Kết quả test](../../docs/tests/stabilization/results.md)

Thư mục này chứa báo cáo, ảnh trước–sau và log thực của từng step khi được giao thực hiện. Mẫu nằm trong `templates/`; không phải kết quả chạy. Chưa có báo cáo ở một step nghĩa là chưa có bằng chứng thực hiện theo chuẩn, không tự tạo report PASS để giữ chỗ.

## 1. Cách lưu

```text
evidence/stabilization/<TASK>/<STEP>/run-01/
```

Ví dụ tên: `STAB-03/STAB-03.01/run-01/`. Chỉ tạo thư mục lượt khi thực sự bắt đầu step. Sao nội dung mẫu thành `report.md`, điền metadata và các link theo vị trí báo cáo; lưu ảnh/log thật bên cạnh.

Từ mốc bổ sung [báo cáo Word sau mỗi step](../../plans/stabilization/evidence-rules.md#11-file-word-báo-cáo-sau-mỗi-step), tạo thêm `report.docx` cùng thư mục cho mỗi step/lượt mới. Bản Word có lỗi/hiện trạng, ảnh trước–sau được nhúng trực tiếp, các bước xử lý và kết quả; kiểm từng trang, đối chiếu với report.md/results rồi gửi link Word cùng ảnh chính và kết quả trong chat. CURRENT và nhật ký dẫn tới cả hai bản; không tạo DOCX trống hoặc đổi trạng thái lượt cũ để áp dụng hồi tố.

Mỗi báo cáo có sáu phần: mục tiêu, hiện trạng trước, thay đổi, kết quả sau, bảng test và kết luận. Mỗi ảnh được gắn TC/biến thể, điều kiện, thời điểm và nguồn/build tương ứng; giữ ảnh gốc. Với test yêu cầu nhiều viewport/vai trò, có đủ bằng chứng từng biến thể. Backend/tài liệu dùng ảnh màn hình kết quả thực và log/diff gốc theo quy chuẩn.

## 2. Kiểm lại và giữ lịch sử

Sau khi một lượt đã kết luận, lần sửa/kiểm lại dùng số `run` mới; giữ báo cáo, ảnh và log cũ. Lượt mới có thể tham chiếu lại ảnh trước gốc nếu còn đúng điều kiện, ghi rõ nguồn/lý do; không chụp lại sau sửa làm bằng chứng trước.

Nếu thiếu ảnh/log, không tái hiện được hoặc test không đạt, giữ trạng thái thực, ghi chặn và hỏi trước khi tiếp tục. Bằng chứng trước ngày duyệt 07/12/2026 ở nhật ký cũ vẫn là lịch sử; không tạo ảnh hồi tố.

## 3. Chỗ cập nhật kết quả

- `report.md`: actual từng test/biến thể, ảnh/log, thay đổi và kết luận của đúng step/lượt.
- [evidence/stabilization.md](../stabilization.md): ngày giờ, task/step/lượt, kết luận và link báo cáo; giữ lịch sử.
- [results.md](../../docs/tests/stabilization/results.md): kết quả nghiệm thu hiện hành và tiến độ task, dẫn tới báo cáo liên quan.
- [CURRENT.md](../../CURRENT.md): mốc đang làm/vừa xong, chặn và một Next action; không chép toàn bộ log.

Các đường dẫn trong ví dụ/mẫu chưa phải artifact. Khi bàn giao, chỉ dùng link tới file thật đã lưu và kiểm mở được.
