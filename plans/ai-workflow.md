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
3. Nếu test không đạt, thiếu điều kiện kiểm bắt buộc hoặc cần làm rõ yêu cầu, dừng ở step đó. Báo vấn đề, nêu quyết định cần chốt và hỏi người giao việc. Ghi tình trạng chờ trong [CURRENT.md](../CURRENT.md) nếu bàn giao hoặc gián đoạn.

## Bàn giao và xác nhận

- Người phụ trách đối chiếu diff với yêu cầu đã giao, xem kết quả kiểm chứng và quyết định bước tiếp theo.
- AI cập nhật [CURRENT.md](../CURRENT.md) khi bàn giao. Nếu có kiểm chứng hoặc quyết định cần truy vết, ghi ngày, phạm vi, lệnh hoặc tài liệu đối chiếu, kết quả và giới hạn vào evidence của mốc.
- Mốc tài liệu đạt khi một phiên mới xác định được việc đang chờ từ CURRENT, một người review tìm được kết quả cũ từ evidence, và một phiên bị gián đoạn tìm được điều kiện để tiếp tục. Kiểm đường dẫn và diff để xác nhận phạm vi tài liệu.

Bằng chứng ở [evidence/ai-workflow.md](../evidence/ai-workflow.md).
