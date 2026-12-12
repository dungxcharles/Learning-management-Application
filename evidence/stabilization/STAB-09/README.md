# STAB-09 — Stream và giờ Publish thật

Nhánh `codex/stab08-global`, HEAD kiểm `348f35d` và diff được lưu theo từng bước. Giữ phần local STAB08; chưa commit/push.

| Bước | Trạng thái | Kết quả và hồ sơ |
|---|---|---|
| 09.01 | Đạt | Backend308/308 (gồm9 mới), API29/29, restart8/8, Document3/3, frontend76/76 vàbuild. [Word7trang](STAB-09.01/run-01/report.docx), [report](STAB-09.01/run-01/report.md), [kiểmtrang](STAB-09.01/run-01/document-validation.json), [chốt](STAB-09.01/run-01/handoff-validation.json). |
| 09.02 | Đạt | Stream API thật/target/quyền;73/73 browser,36/36 dữ liệu/source,88/88 frontend và build. [Word9trang](STAB-09.02/run-01/report.docx), [report](STAB-09.02/run-01/report.md), [kiểmtrang](STAB-09.02/run-01/document-validation.json), [chốt](STAB-09.02/run-01/handoff-validation.json). |
| 09.03 | Đạt |42/42browser,33/33readback,12/12Stream;source/build giữ. [Word9trang](STAB-09.03/run-01/report.docx), [report](STAB-09.03/run-01/report.md), [kiểmtrang](STAB-09.03/run-01/document-validation.json), [chốt](STAB-09.03/run-01/handoff-validation.json). |
| 09.04 | Đạt |73/73 browser,36/36 readback,9/9 Publish,88/88 frontend/build;12 view layout/24 kiểm nằm trong73. [Word11trang](STAB-09.04/run-01/report.docx), [report](STAB-09.04/run-01/report.md), [kiểm trang](STAB-09.04/run-01/document-validation.json), [chốt](STAB-09.04/run-01/handoff-validation.json). |

Tiến độ hiện hành **4/4 GATE**, toàn đợt **41/59 GATE,13/20 AC**. **AC-STAB-11 Đạt**: Stream thật/target/quyền, Publish/Created, thứ tự và race đã có kết quả. Năm Word hiện hành đều được kiểm mọi trang và gửi; báo cáo từng bước giữ tiến độ tại thời điểm bàn giao, không phải việc còn thiếu ở trạng thái hiện tại. Chưa triển khai STAB-10 hoặc commit/push.

Môi trường09 mới riêng: frontend15194/backend18094/proxy19094, DB learnclass_stab09_20261211 trênDocker15436; suite backend dùng learnclass_stab09_suite_20261211. QA08 và dữ liệu/file cũ được giữ. Ảnh01 là trình xem tài liệu từ log API/DB thật, không phải UI Stream. Probe chấm trước hạn400 đúng nghiệp vụ và logMavenWindows đã được giải thích/giữ nguyên bản gốc; không đổi expected sản phẩm.

Bổ sung09.02/run-02: [Word4trang](STAB-09.02/run-02/report.docx) đã kiểm/gửi; production5/5, cold4/warm3 GET đúng hợp đồng. Đính chính cách diễn giải shell-count probe của run-01; giữ nguyên Word9trang và toàn bộ kết quả gốc.09.03 tiếp tục sau bản bổ sung.

## Chốt STAB-09 — 12/12/2026

Bước04 đã chốt cùng Word11 trang. Test tay tại http://localhost:15196/ bằng tài khoản bạn đang tự thử; [hướng dẫn ở phần6 của báo cáo](STAB-09.04/run-01/report.md). QA09/QA08 và dữ liệu/file người dùng được giữ; proxy normal, QA logout, viewport reset. Một AttemptS1/Quiz6 được Start/Submit chủ động để kiểm điểm0 và khóa đáp án; hai Submission cũ giữNULL/8. [Đối chiếu cuối](STAB-09.04/run-01/readback-results.json), [runtime](STAB-09.04/run-01/runtime-handoff.json), [hash5Word](STAB-09.04/run-01/final-audit.json). Chưa xác nhận thay người dùng rằng đã test tay/duyệt mọi mục.
