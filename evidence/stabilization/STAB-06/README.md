# STAB-06 — Thiết kế hợp đồng và migration

STAB-05 đã được người dùng test/chốt. STAB-06 hoàn tất4/4GATE;06.03run-02Đạt sau xử lýnewline đượcduyệt,06.04Đạt60/60kiểmSQL/restart. ChỉDBcopyriêng đãmigrate, app/DBngười dùng giữ nguyên; chưa nghiệm thu AC mới.

| Step | Trạng thái | Báo cáo |
|---|---|---|
|06.01|Đạt thiết kế nguồn/Publish,9/9 review,41request baseline và6phép đoAPI|[Word](STAB-06.01/run-01/report.docx), [report.md](STAB-06.01/run-01/report.md), [kiểm4trang](STAB-06.01/run-01/document-validation.json)|
|06.02|Đạt; người giao việc đã duyệt4nhóm; giữrun-01chờduyệt đúng lịch sử|[Quyết định](STAB-06.02/run-02/approval.json), [Word4trang](STAB-06.02/run-02/report.docx), [kiểm4/4](STAB-06.02/run-02/document-validation.json), [report](STAB-06.02/run-02/report.md)|
|06.03|Đạt/run-02;22/22migration,21/21ORM/API,6/6mapping,1browser;giữrun-01lỗi|[Word5trang](STAB-06.03/run-02/report.docx), [kiểm5/5](STAB-06.03/run-02/document-validation.json), [report](STAB-06.03/run-02/report.md)|
|06.04|Đạt60/60(47SQL+9restart+4persist),8reviewdesign;runtimeNotificationschưanghiệmthu|[Word4trang](STAB-06.04/run-01/report.docx), [kiểm4/4](STAB-06.04/run-01/document-validation.json), [report](STAB-06.04/run-01/report.md), [matrix13TC](STAB-06.04/run-01/authorization-review.md)|

Bản thử [15186](http://127.0.0.1:15186/),backend18086,DBriênglearnclass_stab06_20261209 trênDocker5434; giữDB/filecũ. 03đãcommit/pushGitLab7e8fccf trước04;04đãcommit/push498b518 saulượtkiểm vàGitLabremoteđãkhớpHEAD. Word/ảnh trước–sau là bằng chứng tài liệu/nguồn, không phải UI tính năng mới đã triển khai.
