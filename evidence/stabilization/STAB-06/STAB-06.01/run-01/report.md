# STAB-06.01 — Nguồn dữ liệu và Publish / run-01

- Ngày/thực hiện: 2026-12-09T18:13:12.079786+07:00, Codex; branch feat/stabilization-navigation, HEAD8dd8d3c4c6b80268206fe89112532d7c76da7f72.
- Mục tiêu GATE-STAB-06-01; đối chứng TC-STAB-DATA-01 (phần thiết kế), AC-STAB-08, AC-AS-GLOBAL-01, AC-STAB-11. Chưa nghiệm thu các AC global/Stream.
- Môi trường: backend18086/PID17596, frontend15186/PID21960, Docker5434, DBriêng learnclass_stab06_20261209 UTF8/11bảng. User test xong STAB-05 và giao bắt đầu06; [quyền/phạm vi](user-authorization.json).
- Nguồn/diff trước–sau: [API trước](api-before.md), [sau](api-after.md), [ERD trước](erd-before.md), [sau](erd-after.md), [diff](source.diff), [hash nguồn](source-manifest.json). Runtime hiện hành vẫn baseline, chưa thêm field/endpoint/schema vào ứng dụng.
- [Bản Word cho người giao việc](report.docx). [Kiểm Word4/4trang Đạt](document-validation.json), SHA256 khớp DOCX cuối; không sửa Word sau kiểm.

## 1. Mục tiêu, yêu cầu và phạm vi

Đối chiếu nguồn/DTO/quyền/route/thời gian; thiết kế publishedAt nullable, fallback Created và cách đọc global/Stream đúng quyền/sort/tie-break. [Plan](../../../../../plans/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), [test](../../../../../docs/tests/stabilization/03-du-lieu-api/stab-06-hop-dong-va-migration.md), [Spec §4–5/7.3](../../../../../docs/stabilization/spec.md). Chỉ sửa docs/api.md và docs/erd.md trong phần thiết kế; schema/migration và producers chờ các bước tương ứng. STAB-05 được người dùng xác nhận test thành công trước lượt này; giữ mọi dữ liệu/ghi chú local.

## 2. Hiện trạng trước sửa tài liệu

Quiz/Assignment hiện chỉ có createdAt/deadline/serverTime, không có publishedAt; Document cócreatedAt/updatedAt. Các danh sách theo lớp đã kiểm quyền. Source cho thấy frontend tab hiện dùng state nội bộ, chưa tiêu thụ query deep-link tới item.

Đã tự khởi động Docker/container hiện có sau khi kiểm trạng thái đang tắt; đóng gói backend skipTests thành công, tạo DBtest mới và khởi chạy hai cổng riêng. 41request fixture/đối chứng đúngstatus. Teacher thấyDraft/Published; S1 chỉPublished; Snew không thấyQuizđóngtrướcjoin nhưng vẫn đọc Assignment với studentStatus=null; TB/SX ngoài lớp nhận403. Các fixture chỉ được tạo/backdate trong DB mới, không viết DBcũ.

[API thực trước thiết kế](baseline-api.json), [request](api-requests.json), [fixture ID không secret](fixtures-public.json), [runtime](runtime.json), [HTTP startup](http-startup.json), [package](backend-package.txt), [đếm DBdev trước](dev-counts-before.txt).

![Nguồn trước thiết kế](before-contract.jpg)

Ảnh lấy từ browser hiển thị snapshot tài liệu/nguồn trước thay đổi, không phải UI tính năng mới hoặc fake API response. [DOM trước](before-contract.ax.txt), [viewport trước](before-viewport.json). Viewport1280×720; bitmap1265×712 do vùng cuộn, giữ ảnh gốc. Ảnh [Teacher trên app thật](baseline-teacher.jpg) chỉ xác nhận bản local/fixture, không thay bằng chứng source/query.

## 3. Các bước đã xử lý

1. Xác minh source/runtime/công cụ, bật môi trường riêng; ghi snapshot API/ERD/nguồn trước sửa và bộ fixture nguồn thật.
2. Đối chiếu class/Quiz/Assignment/Document DTO với service/controller và EligibilityPolicy; giữ khác biệt Quiz/Assignment của Student vào muộn.
3. Bổ sung API/ERD mục tiêu: publishedAt chỉ đọc vànullable cho legacy, giờUTCserver/microsecond, cùngtransactionPublish; khôngDEFAULT/backfillDeadline. Projection global/Stream giữ status/file/ownSubmission/0/null, targetcấu trúc; writer/DTO/deep-link phải triển khai/kiểm ở08/09 trước nghiệm thu tính năng.
4. Chọn fan-out API theo lớp 1+C mỗi trang, tối đa4đồng thời; đo C0/1/2 bằng API thực; ghi error/Retry/401/403, stale response/accountcache vàsorttie-break. Review9mục thiết kế; giữ source ứng dụng/schema không đổi.

[Đối chiếu9mục và phép đo thực](contract-review.json). Helper chạy trong quyền mặc định không kết nối được localhost, chưa gửi được request; chạy lại đúng helper với quyền local đã được người dùng cho phép thì đạt, không thay timeout/expected hoặc sửa app để né kết quả.

## 4. Kết quả sau và ảnh đối chiếu

Có hợp đồng mục tiêu đầy đủ cho nguồn/quyền/Publish/global/Stream; API đang chạy chưa cópublishedAt. Metadata mới/nulllegacy không được quảng bá như đã triển khai. Chưa đổi backend/frontend/schema, chưa thử migration. GATE06.01 chỉ thiết kế/đối chiếu; DATA01/AC chưaPASS toàn tính năng.

![Tài liệu sau thiết kế](after-contract.jpg)

[DOM sau](after-contract.ax.txt), [viewport sau](after-viewport.json). Cùng công cụ/viewport1280×720 và cùng nguồnbaselineHEAD; ảnh sau1280×720 không có phần cuộn như ảnh trước. Đối chiếu sự thay đổi tài liệu, không suy hai ảnh là trước/sau fix một màn hình nghiệp vụ. Ảnh giữnguyên vàđượcnhúng trongWord.

## 5. Bảng kiểm

| Mục | Expected và actual | Kết quả |
|---|---|---|
| SOURCE01 | NguồnDTO/quyền đúng vai trò; API Teacher/S1/Snew/ngoài lớp đã đối chiếu | Đạt |
| SOURCE02 | C0/1/2 cần1/2/3GET mỗi trang; cảQuiz/Assignment đều khớp phép đo | Đạt |
| SOURCE03 | Projection đủfield/className/target, giữ0/null/ownSubmission, khôngroster/đápán | Đạt thiết kế |
| PUBLISH01 | ServerUTC/microsecond/cùngtransaction; rollback/repeat/edit không đổi giờ đúng | Đạt thiết kế, writer chưa chạy |
| LEGACY01 | nullable/noDEFAULT, không backfill đoán; Created chỉ ở projection | Đạt thiết kế, migration chưa chạy |
| SORT01 | Global deadline/classId/id; Stream occurredAt/kind/id; kind:id không gộp | Đạt thiết kế |
| TARGET01 | Targetclass/type/id, guard chi tiết/file; khôngtựstart/nộp/chấm | Đạt thiết kế, deep-link chưa chạy |
| ASYNC01 | ErrorkhácEmpty/Retry, cachephiên/responsecũ khônglẫnaccount | Đạt thiết kế, globalUI chưa chạy |
| SCOPE01 | gitdiffbackend/frontendrỗng; baseline schema/JPA không đổi | Đạt |

Kết quả gốc trongcontract-review.json; chưa chạy/suyPASS fullBE hoặcTCglobal/Stream. Package gốcskipTests chỉ phục vụ startup. Word phải render/kiểm từng trang trước khi chốt toàn step.

## 6. Kết luận, chặn và tiếp tục

**GATE-STAB-06-01 Đạt; STAB-06 có1/4GATE hoàn tất.** Đối chiếu kỹ thuật9/9 Đạt, Word4/4trang đã render/xem bằng nền và đúnghash. Báo cáo/ảnh/log/results/evidence/CURRENT cập nhật; bàn giao trong chat có Word và ảnh chính trước06.02. Hợp đồngNotifications còn quyết định mở phải trình vàchờchốt trước06.03.

Giữ bản thử15186/18086 vàDBriêng cho việc kiểm tiếp. Viewer15187/PID21448 chỉ đọc snapshot tronglogs/stab06-20261209/views, không phục vụsecret vàsẽ dọn sau lượt. Không commit/push hoặc mởWord/desktop. Dữ liệu/file cũ giữ nguyên; kiểm quyềnDB/cổng/PID thật trước thao tác lần sau. Plan/dữ liệu vẫn chờgate06.02 trướcmigration/producers.
