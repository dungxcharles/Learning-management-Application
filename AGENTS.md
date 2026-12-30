# LearnClass — Hướng dẫn làm việc với AI

Áp dụng từ gốc repo Git. AI là người triển khai chính cho phần việc được giao. Người phụ trách module của nhóm chốt các thay đổi nghiệp vụ hoặc hợp đồng dùng chung, review diff và quyết định merge.

## Bắt đầu một phiên

1. Đọc [CURRENT.md](CURRENT.md), kiểm tra nhánh và các thay đổi liên quan bằng `git status --short --branch` và `git diff`. Nếu phiên trước bị ngắt, đối chiếu mốc lưu trong CURRENT với diff và kết quả đã ghi trước khi tiếp tục. Giữ các chỉnh sửa đang có của nhóm.
2. Xác định yêu cầu hiện tại và mở đúng mốc từ [PLAN.md](PLAN.md). Việc tiếp theo trong CURRENT là thông tin bàn giao. Phạm vi thực hiện đến từ yêu cầu của người giao việc.
3. Đọc đúng đoạn trong [Spec.md](Spec.md) theo mã yêu cầu và tiêu chí nghiệm thu (AC). Chỉ mở tài liệu thiết kế, phần code và bài kiểm tra liên quan.
4. Trước khi sửa, xác định mã step, đầu ra và phạm vi được giao. Tra [bộ test theo case](docs/tests/README.md) và chọn các mã TC/AC áp dụng cho step.

## Nguồn tra cứu

| Khi cần | Mở |
|---|---|
| Hành vi, phân quyền, tiêu chí nghiệm thu | [Spec.md](Spec.md) |
| Thiết kế API và dữ liệu | [API](docs/api.md), [ERD](docs/erd.md). Đối chiếu với yêu cầu tương ứng trong Spec. |
| Giao diện & Wireframe | [Danh mục mockup](docs/mockups/README.md), [26 khung Wireframe](docs/frontend/wireframes-spec.md). Dùng ảnh/wireframe cho bố cục và dùng Spec cho hành vi. |
| Kịch bản QA và dữ liệu mẫu | [Tài liệu kiểm thử](docs/tests/README.md), [Kiểm thử & chống Drift FE](docs/frontend/testing-and-anti-drift-spec.md) và Spec §12 |
| Đặc tả UI/UX & SDD Frontend (6 bước: Flows, Wireframes, Design System, Component, Technical, Testing) | [docs/ui-spec.md](docs/ui-spec.md), [docs/frontend/README.md](docs/frontend/README.md), [plans/ui/README.md](plans/ui/README.md) |
| Tìm chức năng/component UI đã làm | [docs/ui-index.md](docs/ui-index.md), [docs/frontend/component-spec.md](docs/frontend/component-spec.md) |
| Lập kế hoạch, giao việc cho AI, quy ước làm việc nhóm | [Cách làm việc với AI](plans/ai-workflow.md), [TEAMWORK.md](TEAMWORK.md). Kiến trúc và bảo mật backend: tra [API](docs/api.md), [ERD](docs/erd.md) và Spec §4, §10. |

## Triển khai và bàn giao

- **Khởi chạy trước khi kiểm ứng dụng.** AI xác minh cấu hình/tài nguyên, tự khởi động đủ database/backend/frontend và phụ thuộc cần thiết trong quyền đã được cho phép, kiểm đường chạy local rồi thao tác và lấy bằng chứng bằng trình duyệt trong chat. Ảnh UI trước sửa lấy khi môi trường đã sẵn sàng; nếu đổi cấu hình/setup phải lưu hiện trạng trước thay đổi. Giữ dữ liệu/server người dùng, không mở trùng tiến trình hay tự chuyển Full Access/desktop; thiếu công cụ hoặc quyền thì báo đúng chặn. Xem [trình tự chi tiết](plans/stabilization/evidence-rules.md#0-chuẩn-bị-môi-trường-rồi-thao-tác-trên-trình-duyệt-trong-chat).
- **Lưu ý DB & Notifications (sau đợt STAB & Phần B `V002`):** DB mới dùng `backend/src/main/resources/schema.sql` (**15 bảng**: 11 bảng MVP + 3 bảng Notifications `V001` + bảng `user_hidden_class` `V002`). DB dev cũ 11 bảng nâng cấp tuần tự qua `V001__stabilization_publish_notifications.sql` rồi `V002__part_b_hide_and_notifications.sql`; DB 14 bảng (sau STAB) nâng cấp lên 15 bảng qua `V002__part_b_hide_and_notifications.sql` (mọi migration chạy với `-v ON_ERROR_STOP=1 --single-transaction`). Để kiểm chứng Notifications live trên môi trường thử/dev mới, cần kiểm tra `notification_state.activated_at` (chỉ bật đúng 1 lần bằng `UPDATE notification_state SET activated_at = clock_timestamp() WHERE id = 1 AND activated_at IS NULL;` khi nằm trong phạm vi được phép) và đảm bảo Backend đang chạy đúng mã nguồn mới nhất (`ddl-auto=validate`).
- **Nghiệm thu từng step.** Sau khi thực hiện, xem diff và chạy các test hoặc phép kiểm áp dụng cho đầu ra của step. Với step tài liệu hay thiết kế, kiểm đầu ra theo tiêu chí của plan, chẳng hạn đối chiếu hợp đồng với Spec. Chỉ đánh dấu step đạt khi có kết quả thực tế khớp mong đợi. Trước khi đánh dấu case hoàn tất, chạy các test còn lại cần cho nghiệm thu cả case.
- **Báo cáo từng bước STAB:** với mọi step STAB thực hiện từ mốc người dùng duyệt 07/12/2026, làm theo [quy chuẩn báo cáo, ảnh trước–sau và CURRENT](plans/stabilization/evidence-rules.md). Mỗi step/lượt có report.md riêng, đủ ảnh trước–sau và log gốc, test thực tế, nhật ký evidence và bảng kết quả; cập nhật CURRENT tại các mốc quy định. Các step/lượt mới từ mốc bổ sung [báo cáo Word](plans/stabilization/evidence-rules.md#11-file-word-báo-cáo-sau-mỗi-step) có thêm report.docx cùng thư mục: nhúng ảnh lỗi/trước–sau, các bước xử lý và kết quả; kiểm từng trang, gửi link Word thực tế kèm ảnh chính và kết quả ngay trong chat. Chỉ qua step khi đủ cả test và bàn giao. Thiếu ảnh/bằng chứng hoặc gặp chặn thì dừng hỏi và chờ trả lời. Dùng [mẫu báo cáo](evidence/stabilization/templates/step-report.md); giữ lịch sử, không tạo ảnh hồi tố.
- **Làm UI prototype:** mở đúng step trong `plans/ui/`, đọc mục tương ứng của `docs/ui-spec.md`, chọn TC trong `docs/tests/ui/`. Mọi chữ hiển thị là tiếng Anh, **không dùng icon** (dùng `AssetImage`), không thêm dependency, chỉ import dữ liệu qua `src/services`. Cuối phiên ghi `evidence/ui.md` và cập nhật `docs/ui-index.md`.
- **Dừng và hỏi khi có vấn đề ảnh hưởng nghiệm thu.** Dừng tại step hiện tại nếu test không đạt, thiếu điều kiện để chạy phép kiểm bắt buộc, Spec và tài liệu thiết kế mâu thuẫn, hoặc cần quyết định về nghiệp vụ hay phạm vi. Báo mã step và TC/AC liên quan, kết quả mong đợi, kết quả thực tế hoặc điều kiện còn thiếu, rồi hỏi đúng quyết định cần từ người giao việc. Chờ trả lời trước khi tiếp tục step bị chặn hoặc chuyển sang step phụ thuộc. Giữ kết quả là Không đạt hoặc Chưa chạy cho đến khi kiểm chứng được.
- Nếu cùng làm trên một nhánh, ghi rõ phạm vi file đang xử lý trong bàn giao và đối chiếu các thay đổi liên quan trước khi sửa file dùng chung. Thay đổi API hoặc schema dùng chung cần cập nhật tài liệu tương ứng khi thuộc phạm vi được giao.
- **Lưu mốc để tiếp tục khi phiên bị ngắt.** Cập nhật [CURRENT.md](CURRENT.md) khi bắt đầu phần việc, sau khi có tiến triển đáng kể và trước thao tác chạy lâu. Ghi thời điểm, nhánh, case/step, phần đã làm hoặc còn dở và một `Next action` hoặc điều kiện chờ. Khi mở lại, kiểm tra trạng thái thực tế của thao tác đang chạy trước khi quyết định chạy lại.
- **Bàn giao cuối mỗi phiên.** Khi kết thúc hoặc chủ động dừng phiên, thêm một mục vào `evidence/sprint-N.md` cho sprint tương ứng hoặc `evidence/<mốc>.md` cho việc ngoài sprint. Ghi ngày giờ, nhánh, case/step đã làm, đầu ra, phép kiểm và kết quả, phần còn thiếu hoặc chưa chạy kèm lý do, và điều kiện để tiếp tục. Giữ các mục của phiên trước. Sau đó cập nhật CURRENT với trạng thái cuối phiên, liên kết evidence và một `Next action` hoặc điều kiện chờ. Xem [mẫu bàn giao](TEAMWORK.md).
