# LearnClass — Hướng dẫn làm việc nhóm với Codex

Dùng hướng dẫn này khi nhận một phần việc hoặc bàn giao cho thành viên tiếp theo. Mỗi lượt làm việc đi từ trạng thái hiện tại đến một step có đầu ra và phép kiểm rõ ràng.

## 1. Đọc CURRENT để biết đang ở đâu

Mở [CURRENT.md](CURRENT.md), đọc phần **Hiện hành** và **Next action** (lịch sử các mốc trước nằm ở [evidence/current-archive.md](evidence/current-archive.md)). Xác định case và step đang làm, kết quả đã có và vấn đề còn chờ. Nếu phiên trước bị ngắt, kiểm tra diff và trạng thái thao tác ghi trong CURRENT trước khi tiếp tục hoặc chạy lại. Nếu step trước chưa đạt và là điều kiện của phần mình, trao đổi với người phụ trách trước khi bắt đầu.

Trong repo, dùng `git status --short --branch` để xác nhận đang ở đúng nhánh và nhận biết những thay đổi sẵn có. Nếu cùng làm trên một nhánh, xem phạm vi file người khác đang xử lý trước khi sửa file dùng chung.

## 2. Mở plan và chuẩn bị việc sẽ giao

1. Mở [PLAN.md](PLAN.md), đi vào đúng sprint và mở file của case. Cột **Cần trước** chỉ các case phụ thuộc. Trong file case, đọc **Việc thực hiện**, **Kết quả để review** của step cần làm và **Điều kiện hoàn tất** của cả case.
2. Mở [bộ test theo case](docs/tests/README.md), chọn mã test áp dụng cho đầu ra của step. Đối chiếu kết quả mong đợi với [Spec.md](Spec.md). Với step thiết kế hoặc tài liệu, dùng phép đối chiếu trong plan, ví dụ so sánh trường API và lỗi theo Spec.
3. Chuẩn bị phần giao việc gồm mã step, mục tiêu, phạm vi file hoặc module và cách xác nhận. Dùng một step có đầu ra kiểm được để người phụ trách dễ review.

## 3. Giao step cho Codex hoặc agent

Mở Codex trong repo. Điền mẫu dưới đây bằng thông tin từ step vừa chọn.

```text
Đọc AGENTS.md và CURRENT.md trước.
Mở PLAN.md, tìm [sprint], case [mã case] và thực hiện step [mã step].

Đầu ra cần bàn giao: [ghi theo cột Kết quả để review].
Phạm vi được giao: [file/module và giới hạn].
Nguồn yêu cầu: [mục Spec, mã AC hoặc NFR].
Phép kiểm cần chạy: [mã TC và điều kiện chuẩn bị, hoặc phép kiểm của step].

Lưu mốc trong CURRENT.md trước khi chạy lâu và khi có tiến triển đáng kể.
Kiểm diff, chạy phép kiểm đã chọn và báo trạng thái step.
Cuối phiên ghi evidence, gồm kết quả thực tế và phần còn thiếu, rồi cập nhật CURRENT.md.
Nếu test lỗi, thiếu điều kiện bắt buộc hoặc tài liệu mâu thuẫn,
dừng ở step này và hỏi mình trước khi làm tiếp phần phụ thuộc.
```

Quy tắc của agent nằm trong [AGENTS.md](AGENTS.md). [Quy trình giao việc cho AI](plans/ai-workflow.md) mô tả cách nghiệm thu từng step.

## 4. Review và chốt kết quả

Thành viên phụ trách xem diff, xác nhận đúng phạm vi và đối chiếu bằng chứng agent đưa ra. Với test chạy trên ứng dụng, ghi lệnh hoặc thao tác đã chạy, môi trường, mã TC và kết quả thực tế. Với phép kiểm tài liệu, ghi phần đã đối chiếu và kết quả.

| Trạng thái | Khi dùng | Việc tiếp theo |
|---|---|---|
| **PASS · Đạt** | Tất cả phép kiểm bắt buộc cho step đã thực hiện và kết quả khớp mong đợi. | Ghi bằng chứng và xác định step tiếp theo theo plan. |
| **FAIL · Không đạt** | Có phép kiểm cho kết quả khác mong đợi. | Dừng step, ghi cách tái hiện và hỏi người giao việc trước khi tiếp tục phần phụ thuộc. |
| **Chưa chạy** | Thiếu môi trường, dữ liệu, tính năng phụ thuộc hoặc điều kiện để thực hiện phép kiểm bắt buộc. | Ghi rõ điều kiện còn thiếu và hỏi để chốt cách tiếp tục. |

Chỉ chốt **PASS cho cả case** khi các step đã đạt và toàn bộ test áp dụng cho case đã chạy đạt. Nếu Spec, plan và API mâu thuẫn hoặc cần quyết định nghiệp vụ, báo đúng điểm mâu thuẫn và chờ người phụ trách xác nhận trước khi tiếp tục.

## 5. Lưu mốc và bàn giao theo phiên

**Trong phiên.** Cập nhật [CURRENT.md](CURRENT.md) khi bắt đầu phần việc, sau khi có tiến triển đáng kể hoặc trước thao tác chạy lâu. Ghi ngắn thời điểm, nhánh, case/step, phần đã làm, phần đang dở và một việc tiếp theo hoặc điều kiện chờ. Khi phiên bị ngắt, người tiếp tục đọc mốc này rồi kiểm tra diff và kết quả thực tế trước khi chạy lại thao tác.

**Cuối phiên hoặc khi chủ động dừng.** Thêm một mục vào `evidence/sprint-N.md` của sprint đang làm hoặc `evidence/<mốc>.md` cho việc ngoài sprint. Một mục có thể ghi nhiều step. Giữ lịch sử các phiên trước và dùng mẫu sau.

```text
Ngày giờ, nhánh và người phụ trách: [...]
Case / step đã làm: [...]
Đầu ra / file liên quan: [...]
TC/AC hoặc phép kiểm, lệnh hay thao tác đã chạy: [...]
Kết quả mong đợi / thực tế và trạng thái: [...]
Phần còn thiếu hoặc chưa chạy, lý do và điều kiện để tiếp tục: [...]
Bằng chứng hoặc đường dẫn kết quả nếu có: [...]
```

Sau khi ghi evidence, cập nhật **CURRENT.md** với trạng thái cuối phiên, liên kết đến mục evidence và một **Next action** hoặc điều kiện cần chờ. Người tiếp theo mở lại CURRENT, tìm đúng step trong plan và kiểm tra phụ thuộc trước khi giao việc.

### Bổ sung cho các step đợt STAB

Khi cần chạy ứng dụng, AI tự chuẩn bị cấu hình, khởi động đủ dịch vụ và kiểm bản local trước; sau đó dùng trình duyệt trong chat để thao tác và lấy bằng chứng theo [trình tự môi trường/browser](plans/stabilization/evidence-rules.md#0-chuẩn-bị-môi-trường-rồi-thao-tác-trên-trình-duyệt-trong-chat). Giữ tài nguyên người dùng và chỉ dùng quyền đã được cho phép.

Áp dụng [quy chuẩn báo cáo từng bước](plans/stabilization/evidence-rules.md) được người dùng duyệt 07/12/2026: mỗi step/lượt có [báo cáo sáu phần](evidence/stabilization/templates/step-report.md), ảnh trước–sau và log gốc, bảng test thực tế và kết luận. Lưu tại `evidence/stabilization/<TASK>/<STEP>/run-nn/`; [nhật ký](evidence/stabilization.md) dẫn tới từng báo cáo. Lượt kiểm lại giữ số run mới, không ghi đè bằng chứng cũ.

Từ mốc bổ sung [báo cáo Word](plans/stabilization/evidence-rules.md#11-file-word-báo-cáo-sau-mỗi-step), mỗi step/lượt mới có thêm `report.docx` bên cạnh `report.md`, trình bày lỗi/hiện trạng, nhúng ảnh trước–sau, các bước xử lý và kết quả test. Kiểm từng trang rồi gửi ngay trong chat link Word, ảnh đối chiếu chính và kết quả; CURRENT/evidence dẫn tới cả hai bản. Đây là điều kiện bàn giao của lượt mới, không đổi nghiệm thu lượt cũ.

CURRENT cập nhật khi bắt đầu step, sau ghi nhận trước sửa, trước thao tác chạy lâu, sau test, khi chặn và cuối phiên. Ghi mã step, tiến độ test, link báo cáo, phần còn dở/tài nguyên đang chạy và một Next action. Chỉ qua bước khi đủ test, ảnh/log, báo cáo, evidence/results và CURRENT; thiếu điều kiện phải dừng hỏi rồi chờ trả lời. Bằng chứng lịch sử trước mốc duyệt giữ nguyên, không tạo ảnh hồi tố.

## Ví dụ nhận case đăng ký tài khoản

Nếu CURRENT ghi tiếp tục `AU-01.03`, mở [plan AU-01](plans/sprint-1/au-01-register.md). Giao agent phần kiểm tra trường bắt buộc, vai trò và mật khẩu xác nhận. Trong [test AU-01](docs/tests/sprint-1/au-01.md), dùng các biến thể thiếu trường và mật khẩu xác nhận sai của `TC-AU-01-02`, đồng thời đối chiếu vai trò hợp lệ theo Spec §5.1 và AU-01.

Khi các phép kiểm cho step đạt, ghi mốc có thể tiếp tục từ `AU-01.04` trong CURRENT. Cuối phiên, lưu kết quả kiểm của `AU-01.03` trong evidence và dẫn lại từ CURRENT. Đến bước nghiệm thu cả case, chạy đầy đủ `TC-AU-01-01` và `TC-AU-01-02`, gồm đăng ký hợp lệ, username trùng và kiểm tra phản hồi không chứa mật khẩu hay hash.
