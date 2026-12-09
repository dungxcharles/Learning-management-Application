# STAB-03.03 — Pending, stale và thiếu file

Codex, 08/12/2026 17:48 UTC+07:00. STAB-03.03, run-01; feat/stabilization-navigation, HEAD 1f1c4a9 và diff local. STAB-02 đã push, phần STAB-03 chưa push.

[Word](report.docx), **4/4 trang đã kiểm bằng render nền**. **GATE-STAB-03-03 Đạt; taskSTAB-03 3/4GATE.** [Kiểm trang/hash](document-validation.json), [log headless](headless-conversion.txt). Không mở Word/desktop.

## 1. Mục tiêu và phạm vi

GATE-STAB-03-03 / TC-STAB-UI-09 / AC-STAB-13 theo Spec STAB §2 và AS-07/08. Kiểm upload đang xử lý, file đổi sau lần tải, validation, không có bài nộp và file tham chiếu không tồn tại; giữ việc tải lại đúng phiên bản và không ghi điểm ngoài yêu cầu.

## 2. Hiện trạng trước xử lý

STAB-03 hiện2/4GATE, source/bundle giữ nguyên từ bước01. Dùng lớp2/Studentfixture4, tạo bài5/submission4 V1 và bài6 không có submission qua API; deadline thật180giây. Teacher tảiV1 trước hạn. Giữ khóa DB đúng row bài5 và gửi toàn bộ uploadV2 thật trước hạn; processing registry thực ghi nhận pending, không mock response hoặc trạng thái.

## 3. Các bước thực hiện

1. Đọc CURRENT/test/diff, tạo fixture và lấy ảnh trước đổi phiên bản. Giữ khóa tạm chỉ bài5; API/browser quan sát uploadV2 thật đang chờ commit, score vẫnnull.

2. Sau Deadline thực, xác nhận UI khóa Score/Feedback/Save và API409SUBMISSION_PROCESSING. Release khóa, upload200 hoàn tất và fileVersion đổi; worker/connection test tự đóng.

3. Teacher thử lưu với V1 đã tải: API409SUBMISSION_CHANGED, UI xóa form/cache phiên bản cũ và yêu cầu tải lại. TảiV2 thật, so bytes/hash; validation7.125 vẫn bị chặn, score vẫnnull; thông báo nằm trong cột.

4. Kiểm bài6 không có submission. Với submissionfixture2, tạm trỏ stored_path sang UUID không tồn tại để kiểm404/toast/khóa chấm, rồi khôi phục đúng pointer và toàn row fingerprint; không thay file vật lý. Tạo Word và kiểm mọi trang bằng render nền.

## 4. Đối chiếu trước–sau

Pending sau hạn, TeacherA, bài5/Submissions,1920×1000,08/12/2026 khoảng17:43 UTC+07:00.

![Pending sau hạn, TeacherA, bài5/Submissions,1920×1000,08/12/2026 khoảng17:43 UTC+07:00.](pending-after-deadline.jpg)

BảnV1 cũ vẫn hiển thị nhưng uploadV2 đúng hạn đang xử lý; Score/Feedback/Save bị khóa. Thông báo nằm trong cột và API trả409, score vẫnnull. JPEG gốc giữ nguyên.

Sau uploadV2, Teacher dùng V1 đã tải; cùng role/fixture/viewport, khoảng17:44 UTC+07:00.

![Sau uploadV2, Teacher dùng V1 đã tải; cùng role/fixture/viewport, khoảng17:44 UTC+07:00.](after-stale-blocked.jpg)

UI hiển thị fileV2 và thông báo file đã đổi; form/cache V1 được xóa, Save bị khóa cho tới khi tải lại. API409SUBMISSION_CHANGED không ghi điểm. Word chỉ crop hiển thị, ảnh nhúng khớp gốc.

Ảnh/AX/JSON gốc: [V1 trước đổi](before-v1-opened.jpg), [pending trước hạn](pending-before-deadline.jpg), [pending sau hạn](pending-after-deadline.jpg), [stale bị chặn](after-stale-blocked.jpg), [sau tảiV2](after-v2-download.jpg), [validation](validation-readable.jpg), [không bài nộp](no-submission-blocked.jpg), [lỗi thiếu file](missing-file-error.jpg), [khôi phục](missing-file-restored.jpg). Viewport1920×1000, cùng lớp/role; không sửa nội dung ảnh. Pending/stale messageWithinCell=true; stale Save disabled, score/feedback đã xóa.

## 5. Kết quả kiểm

|Kiểm|Mong đợi|Actual|Kết quả|
|---|---|---|---|
| Pending thật | Sau hạn vẫn không chấm. | UploadV2 đang chờ rowlock fixture; API409SUBMISSION_PROCESSING, UI khóa, score null. | Đạt |
| StaleV1 | Chặn bản tải cũ, bắt tải lại. | API409SUBMISSION_CHANGED; UI xóa form/cacheV1, Save khóa, thông báo trong cột. | Đạt |
| TảiV2 | Đúng bytes và phiên bản mới. | Browserfile V2 khớp SHA256mới; version khácV1; tải xong form mở lại. | Đạt |
| Validation | Lỗi đọc được, không ghi điểm. | 7.125 báo đúng field; API400; score hiện hành vẫnnull, bài3 vẫn8. | Đạt |
| Không submission | Không cho chấm bài thiếu. | Bài6 có rowMissing, khôngfile/submissionId, No submission to grade., Save khóa. | Đạt |
| Thiếu file tham chiếu | Lỗi tải rõ, không mở chấm. | UUIDthiếu trả404, toast tiếngAnh; Save giữ khóa. Restore200 và toàn row fingerprint khớp; file vật lý giữ nguyên. | Đạt |
| Dọn harness | Không còn khóa/kết nối test. | Upload200, connectionstab03_pending_fixture=0; không đổi điểm/bài ngoài fixture. | Đạt |

[Fixture](fixture-and-baseline.json), [pending held](pending-held.json), [pendingAPItrước](pending-api-before.json)/[sau hạn](pending-api-after.json), [release/uploadV2](pending-released.json), [APIstate](api-state-check.json), [V2browser](v2-browser-download.json), [pendinglayout](pending-message-layout.json), [stalelayout](stale-message-layout.json), [thiếufile](missing-file-hide.json)/[restore](missing-file-restore.json), [source/build/ảnh](source-manifest.json), [harnesspending](pending-harness.py). File current-v2.pdf là browser tải thật, không phải PDF dựng để thay download.

Không sửa backend/service/source ở bước03; Progress6/6 và build bước01 vẫn khớp hash, chưa chạy lại trong bước này. Probe sau hạn ban đầu được gọi khi đồng hồ chưa qua hạn nên guard chưa chạy nghiệm thu; đã chờ hạn thật và lưu pending-api-after.json Đạt. Thiếu file được dựng bằng pointer test tạm, không xóa file vật lý. Hồi quy toàn task còn ởSTAB-03.04.

## 6. Kết luận và tiếp tục

GATE-STAB-03-03 Đạt sau kiểm Word và bàn giao; taskSTAB-03 hiện3/4GATE, AC-STAB-13 chưa chốt. Giữ app/DB/fixture; score submission4 vẫnnull, bài3 vẫn8; missing pointer đã khôi phục và không còn khóa test. Không commit/push STAB-03. Tiếp theo STAB-03.04: hồi quy toàn màn chấm/build/test, đối chiếu toànUI-07..09 và chốt task.

Đã kiểm từng trang Word bằng container LibreOffice headless đã pin, không mạng, mount report/font chỉ đọc; rasterize bằng renderer26.1205.12249 và Poppler đóng gói. DOCX giữ nguyên sau render, ảnh nhúng khớp JPEG gốc; source/build/ảnh khớp manifest. CURRENT/results/evidence/UI index đồng bộ; bàn giao Word/report.md và ảnh chính trong chat.
