# STAB-06 — Thiết kế hợp đồng và migration

Đã hoàn tất và chốt sau kiểm browser ngày 10/12/2026, đủ **4/4 GATE** trong phạm vi thiết kế/migration/harness. Lượt mới06.04/run-03 đạt **23/23** quan sát browser và **4/4** file tải thật khớp SHA-256; [Word13trang](STAB-06.04/run-03/report.docx), [report](STAB-06.04/run-03/report.md), [kiểm13/13trang](STAB-06.04/run-03/document-validation.json), [chốt](STAB-06.04/run-03/handoff-validation.json). STAB-07 đã hoàn thành sau mốc06; xem [hồ sơ07](../STAB-07/README.md). Producer/API/UI Notifications và DATA-02 toàn luồng vẫn được nghiệm thu ở STAB-10/11/12.

| Bước | Kết quả hiện hành | Hồ sơ bàn giao |
|---|---|---|
| 06.01 | 9 mục review nguồn/Publish; đo nguồn C=0/1/2 được kiểm lại6/6 ở03 | [Word](STAB-06.01/run-01/report.docx), [report](STAB-06.01/run-01/report.md), [review mới](STAB-06.03/run-04/contracts-review.json) |
| 06.02 | 11 mục thiết kế; bốn nhóm quyết định đã duyệt, giữ nguyên hợp đồng | [Quyết định](STAB-06.02/run-02/approval.json), [Word](STAB-06.02/run-02/report.docx), [report](STAB-06.02/run-02/report.md) |
| 06.03 | Backend299/299, frontend69/69/build cùng nguồn, migration22/22, ORM/API21/21, composition6/6 và Student0/F5 | [Word5trang](STAB-06.03/run-04/report.docx), [report](STAB-06.03/run-04/report.md), [kiểm5/5](STAB-06.03/run-04/document-validation.json) |
| 06.04 | 60/60 gồm47SQL,9restart và4persistence; cutoff/readAt/snapshot bền vững | [Word6trang](STAB-06.04/run-02/report.docx), [report](STAB-06.04/run-02/report.md), [kiểm6/6](STAB-06.04/run-02/document-validation.json), [chốt bốn GATE](STAB-06.04/run-02/handoff-validation.json) |

Bản đang dùng của người dùng: frontend15174/backend18080, PostgreSQL5433; dữ liệu giữ nguyên. Bản thử đã được mở lại để test tay: frontend15190/backend18090/container15436 giữ chạy; dữ liệu/file thử giữ lại. [Đối chiếu sau browser](STAB-06.04/run-03/after.json): dữ liệu nghiệp vụ và11bảng DB người dùng không đổi; QA localhost đã logout/đóng tab. Không áp migration hoặc bật Notifications trên DB người dùng. Nhánh/HEAD đã kiểm: feat/stabilization-navigation,827bc51; hồ sơ kiểm lại mới đã được push cùng gói07 trên feat/stab07-complete tại4848f7c.

## Lịch sử để đối chiếu

- [06.02/run-01 chờ duyệt](STAB-06.02/run-01/report.md) đã được tiếp bằng quyết định ởrun-02.
- [06.03/run-01 lỗi so sánh CRLF/LF](STAB-06.03/run-01/report.md) và [run-02 đã đạt lần trước](STAB-06.03/run-02/report.md) giữ nguyên.
- [06.03/run-03 bị khóa JAR](STAB-06.03/run-03/report.docx) giữ đúng trạng thái lúc dừng; người dùng đã đồng ý chuyển kiểm sang bản sao riêng ởrun-04.
- Run-04 lưu riêng [lỗi xuất dòng print cuối](STAB-06.03/run-04/console-output-recovery.json), [probe quan sát browser](STAB-06.03/run-04/browser-observation-notes.json) và [ảnh đầu không dùng chốt](STAB-06.03/run-04/after-initial-layout.jpg). Không ghi đè các quan sát này thành thành công.
- [06.04/run-01 đạt lần trước](STAB-06.04/run-01/report.docx) giữ nguyên. Run-02 giữ kết quả60/60; lượt kiểm browser hiện hành làrun-03.
