# STAB-06.02 — Hợp đồng Notifications / run-01

Ngày09/12/2026, Codex; bắt đầu sau bàn giao06.01 lúc18:16 UTC+7, thời điểm chốt hồ sơ trong final-audit.json. Nhánh feat/stabilization-navigation, HEAD8dd8d3c4c6b80268206fe89112532d7c76da7f72. GATE-STAB-06-02, TC-STAB-DATA-02 phần thiết kế, AC-NOTI-01..06. **Đang chờ quyết định hợp đồng; gate chưa Đạt.** [Word5trang đã render/xem5/5](report.docx), [validation/hash](document-validation.json), [bản đề xuất duyệt](decision-proposal.md).

## 1. Mục tiêu, yêu cầu và phạm vi

Thiết kế identity/recipient/read/cutoff/transaction, đối chiếu Spec và13TC Notifications. Chỉ bổ sung tài liệu API/ERD và hồ sơ; không sửa code/schema, không chạy migration hoặc producer. [Plan](../../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), [GATE02](../../../../../docs/tests/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md).

## 2. Hiện trạng trước sửa

DB thử learnclass_stab06_20261209 còn11bảng, chưa có published_at/grade_revision/cutoff/read_at/notification. Backend18086, frontend15186, Docker5434 giữ nguyên từ06.01. [Query schema thực](schema-before.txt), [API trước](api-before.md), [ERD trước](erd-before.md), [hash trước](before-source.json). Source join hiện chưa khóa class; schema chưa chứng minh snapshot recipient hoặc race nghiệp vụ.

![Schema trước thiết kế](before-notifications-design.jpg)

Ảnh chụp browser trong chat hiển thị output truy vấn thật trên DB riêng, không phải UI Notifications hoặc ảnh lỗi nghiệp vụ. [AX trước](before-notifications-design.ax.txt). Giữ ảnh gốc. Chụp18:22:41 UTC+7 ngày09/12; viewport726×660,DPR2, bitmap711×647 do vùng cuộn công cụ trả về. [Manifest ảnh/thời điểm/viewport/SHA](image-manifest.json).

## 3. Các bước đã xử lý

1. Chụp schema/snapshot tài liệu trước thay đổi, đối chiếu Spec và nguồn join/Publish/chấm.
2. Viết identity theo source/family/version; unique event-recipient, revision điểm và transaction nguyên tử; không dùng score/timestamp/filename để gộp.
3. Viết singleton cutoff bật một lần tại10, không backfill; đề xuất snapshot recipient và thứ tự khóa class trước resource/submission/membership để xử lý join/leave đồng thời.
4. Viết API list/read/target,403/401 và guard hiện hành, generic khi không còn quyền; ERD3bảng và migrationSQL có phiên bản, chưa thực thi.
5. Rà thiết kế, chụp tài liệu sau, tạo Word với ảnh trước–sau và nêu4quyết định để người giao việc duyệt. Không đánh dấu toàn gate từ review kỹ thuật.

## 4. Kết quả sau và ảnh đối chiếu

Phương án cụ thể trong [decision-proposal.md](decision-proposal.md). [API sau](api-after.md), [ERD sau](erd-after.md), [diff](source.diff), [manifest](source-manifest.json). Ảnh sau là nội dung **đề xuất**, chưa phải tính năng đã chạy.

![Đề xuất sau thiết kế](after-notifications-design.jpg)

[AX sau](after-notifications-design.ax.txt). Chụp18:27:05 UTC+7 ngày09/12; cùng viewport726×660,DPR2, bitmap726×660. Hai ảnh dùng cùng browser/tab nhưng bitmap phụ thuộc vùng trả về của công cụ; không resize/crop hoặc ghép để giả cùng UI. Bản Word nhúng cả hai ảnh gốc. Kết quả kiểm từng trang/hash tại [document-validation.json](document-validation.json).

## 5. Bảng kiểm và giới hạn

| Mục | Expected / actual | Trạng thái |
|---|---|---|
| Identity | source/family/version và event-recipient unique; hai sự kiện cùng điểm/giờ vẫn riêng | Đã đối chiếu thiết kế |
| Điểm | null→0→8→0 ba revision; cùng điểm/feedback-only/lỗi không event, legacy revision0 | Đã đối chiếu thiết kế |
| Recipient | Student hiện hành đúng quyền; điểm chỉ chủ bài; không Teacher/backfill/replay fan-out | Đã đối chiếu thiết kế |
| Snapshot | joinedAt<=event; class-first lock và giờ sau khóa; không đổi EligibilityPolicy/guard | Đề xuất cần duyệt và kiểm runtime10/12 |
| Cutoff | singleton bền vững, NULL ở06, bật một lần10, không reset/restart/backfill | Đề xuất cần duyệt; harness chưa chạy |
| Transaction | business/revision/event/recipient cùng transaction, rollback đồng bộ | Đã đối chiếu thiết kế; chưa chạy producer |
| Read/account | recipient server, readAt từng mục/idempotent, clear cache/account/response cũ | Đã đối chiếu thiết kế; API/UI chưa chạy |
| Target | kiểm quyền lại, generic khi unavailable, không lộ metadata/đáp án/path | Đề xuất cần duyệt; API/UI chưa chạy |
| Migration | SQLversioned,3bảng mới, legacyNULL/revision0, không DB người dùng/autoDDL | Đề xuất cần duyệt;06.03 Chưa chạy |
| TC/AC | Giữ expected13TC và6AC; phân rõ06harness,10producer/API,11UI,12hồi quy | Đã đối chiếu thiết kế, không nhận AC Đạt |
| Source | backend/frontend/schema không đổi trong lượt;11bảng trước–sau | Đã kiểm theo log hiện hành |
| Quyết định | Có người chốt/thời điểm/quyết định4mục trước migration | **Chưa có, chờ người giao việc** |

Log review và đối chứng tại [contract-review.json](contract-review.json), [test-results.txt](test-results.txt). Review tài liệu không thay cho test DB/endpoint/UI; không chạy fullsuiteBE/FE vì chưa sửa source ứng dụng. Kiểm Word từng trang trước khi gửi.

## 6. Kết luận, chặn và việc tiếp theo

**06.01 Đạt;06.02 đề xuất đã chuẩn bị, chờ duyệt; STAB-06 vẫn1/4GATE.** Không chuyển06.03/04. GATE02 yêu cầu “Lưu quyết định của người phụ trách cho hợp đồng dùng chung” và “Quyết định còn mở phải được hỏi và chốt, không tự điền để chạy migration”. Cần người giao việc chốt4mục trong proposal; chưa có quyết định thì giữ Chưa hoàn tất.

CURRENT/evidence/results ghi đúng trạng thái; gửi Word/ảnh chính và4mục duyệt trong chat. Không commit/push. Giữ bản thử15186/PID21960,18086/PID17596 và DB riêngDocker5434; WindowsPostgreSQL5432/PID7788 giữ nguyên. Viewer15187/PID21448 đã xác minh command line riêng của lượt này và dừng sau chụp ảnh; tab viewer đã đóng. Truy vấn tiến trình ở quyền mặc định không đủ quyền nên không kết luận từ output đó; đã kiểm lại với quyền thao tác local đã cho phép trước khi dừng đúng viewer. Dữ liệu/file cũ không thay đổi. Khi được duyệt, ghi người/thời điểm/phạm vi, nghiệm thu lạiGATE02 và bàn giao trước06.03; không xem sự đồng ý là migration đã Đạt.
