# Chuẩn bị — Cách làm việc với AI

## Phạm vi

Thiết lập cách nhóm giao việc, để AI triển khai chính và để người phụ trách review từng phần. Phạm vi trên nhánh này tại thời điểm thiết lập là tài liệu điều phối. Việc triển khai hoặc chạy Java, frontend, PostgreSQL hay Docker thuộc phần kỹ thuật được giao sau.

## Giao việc

Mỗi việc cần một kết quả có thể review. Có thể giao ngay trong chat hoặc issue GitLab bằng mẫu ngắn sau.

```text
Mục tiêu và đầu ra:
Mã yêu cầu hoặc tiêu chí nghiệm thu:
Phạm vi file/module và các giới hạn:
Mã step cần làm:
Mã TC/AC hoặc phép kiểm áp dụng:
```

Ví dụ khi bắt đầu Sprint 1, giao riêng luồng đăng ký theo `AU-01` và `AC-AU-01`, chỉ rõ tầng cần sửa và yêu cầu báo kết quả kiểm tra hợp lệ, trùng username và mật khẩu xác nhận. Khi nhận việc, AI đọc [CURRENT.md](../CURRENT.md) và đúng mốc trước khi sửa.

## Nghiệm thu từng step

1. Mở plan của case và [bộ test tham chiếu](../docs/tests/README.md). Chọn phép kiểm phù hợp với đầu ra của step và đối chiếu kết quả mong đợi với [Spec.md](../Spec.md).
2. Thực hiện step, chạy phép kiểm và ghi mã TC/AC, kết quả mong đợi, kết quả thực tế và bằng chứng. Chỉ chuyển sang step phụ thuộc khi phép kiểm bắt buộc đã đạt. Khi chốt case, kiểm đủ các TC áp dụng cho cả case.
3. Nếu test không đạt, thiếu điều kiện kiểm bắt buộc hoặc cần làm rõ yêu cầu, dừng ở step đó. Báo vấn đề, nêu quyết định cần chốt và hỏi người giao việc. Lưu tình trạng chờ theo quy tắc bàn giao cuối phiên.

## Bàn giao và xác nhận

- Người phụ trách đối chiếu diff với yêu cầu đã giao, xem kết quả kiểm chứng và quyết định bước tiếp theo.
- Trong phiên, AI lưu mốc trong [CURRENT.md](../CURRENT.md) khi bắt đầu, khi có tiến triển đáng kể và trước thao tác chạy lâu. Khi tiếp tục phiên bị ngắt, đối chiếu mốc với diff và trạng thái thực tế.
- Cuối phiên hoặc khi chủ động dừng, thêm mục evidence theo sprint hoặc mốc, ghi kết quả đã xác minh và phần còn thiếu kèm lý do, rồi cập nhật CURRENT với liên kết đến evidence và một việc tiếp theo hoặc điều kiện chờ. Dùng [mẫu bàn giao](../TEAMWORK.md).
- Mốc tài liệu đạt khi một phiên mới xác định được việc đang chờ từ CURRENT, một người review tìm được kết quả cũ từ evidence, và một phiên bị gián đoạn tìm được điều kiện để tiếp tục. Kiểm đường dẫn và diff để xác nhận phạm vi tài liệu.

Bằng chứng ở [evidence/ai-workflow.md](../evidence/ai-workflow.md).
